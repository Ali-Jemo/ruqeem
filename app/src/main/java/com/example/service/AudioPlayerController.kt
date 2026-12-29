package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.AudioStudioStore
import com.example.data.seed.RaqeemStaticData
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

enum class AudioRepeatMode(val labelAr: String, val shortBadge: String, val totalPlays: Int) {
    OFF("بدون تكرار", "١×", 1),
    THREE("تكرار ٣ مرات", "٣×", 3),
    FIVE("تكرار ٥ مرات", "٥×", 5),
    INFINITE("تكرار مستمر", "∞", Int.MAX_VALUE);

    fun next(): AudioRepeatMode = when (this) {
        OFF -> THREE
        THREE -> FIVE
        FIVE -> INFINITE
        INFINITE -> OFF
    }
}

@Immutable
data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isBuffering: Boolean = false,
    val activeKey: String? = null,
    val titleAr: String = "",
    val artistAr: String = "",
    val errorMessage: String? = null,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.OFF,
    val sleepTimerMinutes: Int = 0,
    val playbackSpeed: Float = 1.0f
) {
    val isActive: Boolean get() = isPlaying || isPaused || isBuffering
}

@Immutable
data class AudioTimelineState(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isLiveStream: Boolean = false
) {
    val progressFraction: Float
        get() = if (isLiveStream || durationMs <= 0L) 0f else (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

@Immutable
data class AudioQueueState(
    val tracks: List<AudioTrackItem> = emptyList(),
    val currentIndex: Int = -1,
    val shuffleEnabled: Boolean = false
) {
    val currentTrack: AudioTrackItem?
        get() = tracks.getOrNull(currentIndex)
}

/**
 * Process-scoped holder so Audio Studio & Quran playback survives Activity lifecycle changes
 * and stays seamlessly synchronized with RaqeemMediaService lockscreen/Bluetooth controls.
 */
object RaqeemAudioRuntime {
    @Volatile
    private var instance: AudioPlayerController? = null

    fun getOrCreate(context: Context): AudioPlayerController {
        return instance ?: synchronized(this) {
            instance ?: run {
                val appCtx = context.applicationContext
                val store = AudioStudioStore(appCtx)
                val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                AudioPlayerController(
                    context = appCtx,
                    onListeningSecondsCommit = { deltaSec ->
                        ioScope.launch { store.addListeningSeconds(deltaSec) }
                    },
                    enableBackgroundService = true
                ).also { instance = it }
            }
        }
    }
}

/**
 * Mochy-Class Off-main-thread MediaPlayer Controller for Raqeem:
 * - Atomic generation guards for instant glitch-free track switching
 * - Queue management (Next/Previous/Shuffle/Up-Next) & live timeline scrubbing
 * - Supports both HTTPS Islamic streams and local device SAF content:// audio URIs
 * - Attached hardware AudioFxEngine (5-band Equalizer, BassBoost, Sanctuary Reverb)
 * - Modern API 26+ AudioFocus + mosque-safe ACTION_AUDIO_BECOMING_NOISY auto-pause
 * - Automatic Foreground MediaSession synchronization for uninterrupted background playback
 */
class AudioPlayerController(
    context: Context? = null,
    private val onListeningSecondsCommit: ((Long) -> Unit)? = null,
    private val enableBackgroundService: Boolean = false
) {
    private val appContext: Context? = context?.applicationContext
    private val audioManager: AudioManager? =
        appContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    val fxEngine = AudioFxEngine()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val ioAudioDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val playbackGeneration = AtomicLong(0L)

    @Volatile
    private var mediaPlayer: MediaPlayer? = null
    private var sleepTimerJob: Job? = null
    private var timelinePollJob: Job? = null
    private var remainingRepeatsForCurrentTrack: Int = 0
    private var activeOnCompleted: (() -> Unit)? = null
    private var pausedByTransientFocusLoss: Boolean = false
    private var noisyReceiverRegistered: Boolean = false
    private var focusRequest: AudioFocusRequest? = null
    private var accumulatedListenMs: Long = 0L

    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .build()

    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                scope.launch {
                    pauseFromSystemInterruption(transientLoss = false)
                }
            }
        }
    }

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        scope.launch {
            when (focusChange) {
                AudioManager.AUDIOFOCUS_LOSS -> {
                    pausedByTransientFocusLoss = false
                    pauseFromSystemInterruption(transientLoss = false)
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    pauseFromSystemInterruption(transientLoss = true)
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    runCatching { mediaPlayer?.setVolume(0.22f, 0.22f) }
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    runCatching { mediaPlayer?.setVolume(1.0f, 1.0f) }
                    if (pausedByTransientFocusLoss && _state.value.isPaused) {
                        pausedByTransientFocusLoss = false
                        togglePauseResume()
                    }
                }
            }
        }
    }

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val _sleepTimerRemainingSec = MutableStateFlow(0)
    val sleepTimerRemainingSec: StateFlow<Int> = _sleepTimerRemainingSec.asStateFlow()

    private val _timeline = MutableStateFlow(AudioTimelineState())
    val timeline: StateFlow<AudioTimelineState> = _timeline.asStateFlow()

    private val _queue = MutableStateFlow(AudioQueueState())
    val queue: StateFlow<AudioQueueState> = _queue.asStateFlow()

    /**
     * Studio Queue API: Plays a track within a queue and keeps Now Playing + Synced Text synced.
     */
    fun playTrack(track: AudioTrackItem, queueTracks: List<AudioTrackItem> = listOf(track)) {
        val safeQueue = if (queueTracks.any { it.id == track.id }) queueTracks else listOf(track) + queueTracks
        val index = safeQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        _queue.value = _queue.value.copy(tracks = safeQueue, currentIndex = index)
        startInternalPlayback(
            key = track.id,
            url = track.streamUrl,
            titleAr = track.titleAr,
            artistAr = track.artistAr,
            isLiveStream = track.isLiveStream,
            onCompleted = {
                val q = _queue.value
                if (q.tracks.size > 1) {
                    val nextIdx = computeNextIndex(q)
                    if (nextIdx != null) {
                        playTrackAtIndex(nextIdx)
                    }
                }
            }
        )
    }

    fun playTrackAtIndex(index: Int) {
        val q = _queue.value
        val track = q.tracks.getOrNull(index) ?: return
        _queue.value = q.copy(currentIndex = index)
        startInternalPlayback(
            key = track.id,
            url = track.streamUrl,
            titleAr = track.titleAr,
            artistAr = track.artistAr,
            isLiveStream = track.isLiveStream,
            onCompleted = {
                val latest = _queue.value
                val nextIdx = computeNextIndex(latest)
                if (nextIdx != null) {
                    playTrackAtIndex(nextIdx)
                }
            }
        )
    }

    fun enqueueNext(track: AudioTrackItem) {
        val q = _queue.value
        if (q.tracks.isEmpty()) {
            playTrack(track, listOf(track))
            return
        }
        val list = q.tracks.toMutableList()
        val insertAt = (q.currentIndex + 1).coerceIn(0, list.size)
        list.add(insertAt, track)
        _queue.value = q.copy(tracks = list)
    }

    fun removeFromQueue(index: Int) {
        val q = _queue.value
        if (index !in q.tracks.indices) return
        val list = q.tracks.toMutableList()
        list.removeAt(index)
        val newCurrent = when {
            list.isEmpty() -> -1
            index < q.currentIndex -> q.currentIndex - 1
            index == q.currentIndex -> q.currentIndex.coerceAtMost(list.lastIndex)
            else -> q.currentIndex
        }
        _queue.value = q.copy(tracks = list, currentIndex = newCurrent)
        if (list.isEmpty()) stop()
    }

    fun nextTrack() {
        val q = _queue.value
        if (q.tracks.size <= 1) return
        val nextIdx = computeNextIndex(q, forceWrap = true) ?: return
        playTrackAtIndex(nextIdx)
    }

    fun previousTrack() {
        val q = _queue.value
        if (q.tracks.isEmpty()) return
        // If more than 4 seconds into track, restart current track first (standard music player UX)
        if (_timeline.value.positionMs > 4_000L && !_timeline.value.isLiveStream) {
            seekTo(0L)
            return
        }
        if (q.tracks.size <= 1) return
        val prevIdx = if (q.currentIndex > 0) q.currentIndex - 1 else q.tracks.lastIndex
        playTrackAtIndex(prevIdx)
    }

    fun toggleShuffle() {
        _queue.value = _queue.value.copy(shuffleEnabled = !_queue.value.shuffleEnabled)
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        if (_timeline.value.isLiveStream) return
        val clamped = positionMs.coerceIn(0L, _timeline.value.durationMs.coerceAtLeast(1L))
        runCatching {
            mp.seekTo(clamped.toInt())
            _timeline.value = _timeline.value.copy(positionMs = clamped)
        }
    }

    /**
     * Backward-compatible URL playback used by Quran reader, Prayer Times, and Media Gallery.
     * Also populates the active studio queue track so tapping the floating mini-player opens Studio cleanly.
     */
    fun playUrl(key: String, url: String, titleAr: String, onCompleted: (() -> Unit)? = null) {
        val current = _state.value
        if (current.activeKey == key && (current.isPlaying || current.isPaused)) {
            togglePauseResume()
            return
        }
        val syntheticTrack = AudioTrackItem(
            id = key,
            titleAr = titleAr,
            artistAr = "رقيم — مكتبة التلاوة والأذان",
            subtitleAr = "تشغيل مباشر",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = url,
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            isLiveStream = url.contains("radio", ignoreCase = true)
        )
        _queue.value = _queue.value.copy(tracks = listOf(syntheticTrack), currentIndex = 0)
        startInternalPlayback(
            key = key,
            url = url,
            titleAr = titleAr,
            artistAr = syntheticTrack.artistAr,
            isLiveStream = syntheticTrack.isLiveStream,
            onCompleted = onCompleted
        )
    }

    private fun startInternalPlayback(
        key: String,
        url: String,
        titleAr: String,
        artistAr: String,
        isLiveStream: Boolean,
        onCompleted: (() -> Unit)?
    ) {
        val current = _state.value
        if (current.activeKey == key && (current.isPlaying || current.isPaused)) {
            togglePauseResume()
            return
        }

        val myGen = playbackGeneration.incrementAndGet()
        val preservedRepeat = current.repeatMode
        val preservedSleep = current.sleepTimerMinutes
        val preservedSpeed = current.playbackSpeed

        pausedByTransientFocusLoss = false
        activeOnCompleted = onCompleted
        stopTimelinePolling()
        _timeline.value = AudioTimelineState(positionMs = 0L, durationMs = 0L, isLiveStream = isLiveStream)

        remainingRepeatsForCurrentTrack = when (preservedRepeat) {
            AudioRepeatMode.OFF -> 0
            AudioRepeatMode.THREE -> 2
            AudioRepeatMode.FIVE -> 4
            AudioRepeatMode.INFINITE -> Int.MAX_VALUE
        }

        _state.value = AudioPlaybackState(
            isPlaying = false,
            isPaused = false,
            isBuffering = true,
            activeKey = key,
            titleAr = titleAr,
            artistAr = artistAr,
            errorMessage = null,
            repeatMode = preservedRepeat,
            sleepTimerMinutes = preservedSleep,
            playbackSpeed = preservedSpeed
        )
        notifyBackgroundService()

        scope.launch {
            val preparedPlayer = withContext(ioAudioDispatcher) {
                releasePlayerSync()
                if (playbackGeneration.get() != myGen) return@withContext null
                val resolvedUrl = appContext?.let { ctx ->
                    val offlineAudio = OfflineAudioDownloadManager.resolvePlaybackUrl(ctx, key, url)
                    if (offlineAudio != url) {
                        offlineAudio
                    } else {
                        RaqeemStaticData.muezzins.firstOrNull { it.previewStreamUrl == url }
                            ?.let { AdhanAudioCache.resolvePlaybackUrl(ctx, it) }
                            ?: url
                    }
                } ?: url
                runCatching {
                    MediaPlayer().apply {
                        setAudioAttributes(audioAttributes)
                        if ((resolvedUrl.startsWith("content://") || resolvedUrl.startsWith("file://")) && appContext != null) {
                            setDataSource(appContext, Uri.parse(resolvedUrl))
                        } else {
                            setDataSource(resolvedUrl)
                        }
                    }
                }.getOrNull()
            }

            if (playbackGeneration.get() != myGen) {
                if (preparedPlayer != null) {
                    scope.launch(ioAudioDispatcher) {
                        runCatching { preparedPlayer.release() }
                    }
                }
                return@launch
            }

            if (preparedPlayer == null) {
                abandonAudioFocus()
                unregisterNoisyReceiver()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "تعذر تشغيل الملف الصوتي حالياً."
                )
                return@launch
            }

            mediaPlayer = preparedPlayer
            preparedPlayer.setOnPreparedListener { player ->
                if (playbackGeneration.get() != myGen) {
                    scope.launch(ioAudioDispatcher) { runCatching { player.release() } }
                    return@setOnPreparedListener
                }
                if (!requestAudioFocus()) {
                    releasePlayerAsync()
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isPaused = false,
                        isBuffering = false,
                        activeKey = null,
                        errorMessage = "تعذر الحصول على أولوية الصوت حالياً."
                    )
                    return@setOnPreparedListener
                }
                registerNoisyReceiver()
                val sessionId = player.audioSessionId
                scope.launch(ioAudioDispatcher) {
                    if (playbackGeneration.get() == myGen) {
                        fxEngine.attachToSession(sessionId)
                    }
                }
                applyPlaybackSpeed(player, _state.value.playbackSpeed)
                val duration = runCatching { player.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                _timeline.value = AudioTimelineState(
                    positionMs = 0L,
                    durationMs = if (isLiveStream) 0L else duration,
                    isLiveStream = isLiveStream || duration <= 0L
                )
                runCatching {
                    player.setVolume(1.0f, 1.0f)
                    player.start()
                }
                _state.value = _state.value.copy(
                    isPlaying = true,
                    isPaused = false,
                    isBuffering = false
                )
                startTimelinePolling()
            }
            preparedPlayer.setOnCompletionListener { player ->
                if (playbackGeneration.get() != myGen) return@setOnCompletionListener
                val mode = _state.value.repeatMode
                val shouldRepeat = mode == AudioRepeatMode.INFINITE || remainingRepeatsForCurrentTrack > 0
                if (shouldRepeat) {
                    if (mode != AudioRepeatMode.INFINITE) {
                        remainingRepeatsForCurrentTrack = (remainingRepeatsForCurrentTrack - 1).coerceAtLeast(0)
                    }
                    runCatching {
                        player.seekTo(0)
                        player.start()
                    }
                } else {
                    val callback = activeOnCompleted
                    activeOnCompleted = null
                    stopTimelinePolling()
                    unregisterNoisyReceiver()
                    abandonAudioFocus()
                    releasePlayerAsync()
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isPaused = false,
                        isBuffering = false,
                        activeKey = null,
                        titleAr = "",
                        artistAr = ""
                    )
                    callback?.invoke()
                }
            }
            preparedPlayer.setOnErrorListener { _, _, _ ->
                if (playbackGeneration.get() != myGen) return@setOnErrorListener true
                stopTimelinePolling()
                unregisterNoisyReceiver()
                abandonAudioFocus()
                releasePlayerAsync()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "تعذر تشغيل الصوت. تحقق من اتصال الإنترنت أو صلاحية الملف."
                )
                true
            }
            runCatching { preparedPlayer.prepareAsync() }.onFailure {
                stopTimelinePolling()
                unregisterNoisyReceiver()
                abandonAudioFocus()
                releasePlayerAsync()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "تعذر تحضير البث الصوتي."
                )
            }
        }
    }

    fun pause() {
        if (_state.value.isPlaying) {
            togglePauseResume()
        }
    }

    fun resume() {
        if (_state.value.isPaused) {
            togglePauseResume()
        }
    }

    fun togglePauseResume() {
        val mp = mediaPlayer ?: return
        val current = _state.value
        if (current.isBuffering) return
        runCatching {
            if (current.isPlaying) {
                pausedByTransientFocusLoss = false
                mp.pause()
                stopTimelinePolling()
                unregisterNoisyReceiver()
                abandonAudioFocus()
                _state.value = current.copy(isPlaying = false, isPaused = true)
            } else if (current.isPaused) {
                if (!requestAudioFocus()) return
                registerNoisyReceiver()
                applyPlaybackSpeed(mp, current.playbackSpeed)
                mp.setVolume(1.0f, 1.0f)
                mp.start()
                _state.value = current.copy(isPlaying = true, isPaused = false)
                notifyBackgroundService()
                startTimelinePolling()
            }
        }
    }

    private fun notifyBackgroundService() {
        if (!enableBackgroundService) return
        val ctx = appContext ?: return
        RaqeemMediaService.startOrSync(ctx)
    }

    private fun pauseFromSystemInterruption(transientLoss: Boolean) {
        val mp = mediaPlayer ?: return
        val current = _state.value
        if (!current.isPlaying) return
        runCatching {
            mp.pause()
            pausedByTransientFocusLoss = transientLoss
            stopTimelinePolling()
            unregisterNoisyReceiver()
            if (!transientLoss) {
                abandonAudioFocus()
            }
            _state.value = current.copy(isPlaying = false, isPaused = true)
        }
    }

    fun cycleRepeatMode() {
        setRepeatMode(_state.value.repeatMode.next())
    }

    fun setRepeatMode(mode: AudioRepeatMode) {
        remainingRepeatsForCurrentTrack = when (mode) {
            AudioRepeatMode.OFF -> 0
            AudioRepeatMode.THREE -> 2
            AudioRepeatMode.FIVE -> 4
            AudioRepeatMode.INFINITE -> Int.MAX_VALUE
        }
        _state.value = _state.value.copy(repeatMode = mode)
    }

    fun cyclePlaybackSpeed() {
        val current = _state.value.playbackSpeed
        val next = when {
            current < 0.9f -> 1.0f
            current < 1.15f -> 1.25f
            else -> 0.75f
        }
        _state.value = _state.value.copy(playbackSpeed = next)
        mediaPlayer?.let { mp ->
            if (_state.value.isPlaying) {
                applyPlaybackSpeed(mp, next)
            }
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        val safeMinutes = minutes.coerceAtLeast(0)
        _state.value = _state.value.copy(sleepTimerMinutes = safeMinutes)
        if (safeMinutes == 0) {
            _sleepTimerRemainingSec.value = 0
            return
        }
        _sleepTimerRemainingSec.value = safeMinutes * 60
        sleepTimerJob = scope.launch {
            while (_sleepTimerRemainingSec.value > 0) {
                delay(1000L)
                val next = (_sleepTimerRemainingSec.value - 1).coerceAtLeast(0)
                _sleepTimerRemainingSec.value = next
            }
            stop(resetTimer = true)
        }
    }

    fun stop(resetTimer: Boolean = false) {
        playbackGeneration.incrementAndGet()
        activeOnCompleted = null
        remainingRepeatsForCurrentTrack = 0
        pausedByTransientFocusLoss = false
        stopTimelinePolling()
        unregisterNoisyReceiver()
        abandonAudioFocus()
        scope.launch(ioAudioDispatcher) { fxEngine.release() }
        releasePlayerAsync()
        if (resetTimer) {
            sleepTimerJob?.cancel()
            _sleepTimerRemainingSec.value = 0
        }
        _timeline.value = AudioTimelineState()
        val current = _state.value
        _state.value = AudioPlaybackState(
            repeatMode = current.repeatMode,
            sleepTimerMinutes = if (resetTimer) 0 else current.sleepTimerMinutes,
            playbackSpeed = current.playbackSpeed
        )
    }

    /**
     * Permanently tears down the controller and its coroutine scope (called from ViewModel.onCleared).
     */
    fun destroy() {
        playbackGeneration.incrementAndGet()
        activeOnCompleted = null
        remainingRepeatsForCurrentTrack = 0
        pausedByTransientFocusLoss = false
        stopTimelinePolling()
        sleepTimerJob?.cancel()
        unregisterNoisyReceiver()
        abandonAudioFocus()
        val playerToRelease = mediaPlayer
        mediaPlayer = null
        scope.cancel()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { fxEngine.release() }
            if (playerToRelease != null) {
                runCatching { playerToRelease.stop() }
                runCatching { playerToRelease.release() }
            }
        }
    }

    private fun startTimelinePolling() {
        timelinePollJob?.cancel()
        timelinePollJob = scope.launch {
            while (_state.value.isPlaying) {
                val mp = mediaPlayer
                val cur = _timeline.value
                val needsUiTimeline = !cur.isLiveStream && _timeline.subscriptionCount.value > 0
                val stepMs = if (needsUiTimeline) 250L else 1000L
                if (mp != null) {
                    if (needsUiTimeline) {
                        runCatching {
                            val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                            val dur = mp.duration.toLong().coerceAtLeast(0L)
                            if (dur > 0L && (pos != cur.positionMs || dur != cur.durationMs)) {
                                _timeline.value = cur.copy(positionMs = pos, durationMs = dur)
                            }
                        }
                    }
                    accumulatedListenMs += stepMs
                    if (accumulatedListenMs >= 10_000L) {
                        val deltaSec = accumulatedListenMs / 1000L
                        accumulatedListenMs %= 1000L
                        onListeningSecondsCommit?.invoke(deltaSec)
                    }
                }
                delay(stepMs)
            }
        }
    }

    private fun stopTimelinePolling() {
        timelinePollJob?.cancel()
        timelinePollJob = null
        if (accumulatedListenMs >= 2_000L) {
            val deltaSec = accumulatedListenMs / 1000L
            accumulatedListenMs = 0L
            onListeningSecondsCommit?.invoke(deltaSec)
        }
    }

    private fun computeNextIndex(q: AudioQueueState, forceWrap: Boolean = false): Int? {
        if (q.tracks.size <= 1) return null
        if (q.shuffleEnabled) {
            val candidates = q.tracks.indices.filter { it != q.currentIndex }
            return candidates.randomOrNull()
        }
        val next = q.currentIndex + 1
        return when {
            next < q.tracks.size -> next
            forceWrap -> 0
            else -> null
        }
    }

    private fun requestAudioFocus(): Boolean {
        val am = audioManager ?: return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(audioAttributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
                .also { focusRequest = it }
            am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        }
    }

    private fun registerNoisyReceiver() {
        val ctx = appContext ?: return
        if (noisyReceiverRegistered) return
        runCatching {
            ContextCompat.registerReceiver(
                ctx,
                noisyReceiver,
                IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            noisyReceiverRegistered = true
        }
    }

    private fun unregisterNoisyReceiver() {
        val ctx = appContext ?: return
        if (!noisyReceiverRegistered) return
        runCatching { ctx.unregisterReceiver(noisyReceiver) }
        noisyReceiverRegistered = false
    }

    private fun releasePlayerAsync() {
        val toRelease = mediaPlayer
        mediaPlayer = null
        if (toRelease != null) {
            scope.launch(ioAudioDispatcher) {
                runCatching { toRelease.stop() }
                runCatching { toRelease.release() }
            }
        }
    }

    private fun releasePlayerSync() {
        val toRelease = mediaPlayer
        mediaPlayer = null
        if (toRelease != null) {
            runCatching { toRelease.stop() }
            runCatching { toRelease.release() }
        }
    }

    private fun applyPlaybackSpeed(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = player.playbackParams
                params.speed = speed.coerceIn(0.75f, 1.5f)
                player.playbackParams = params
            }
        }
    }
}
