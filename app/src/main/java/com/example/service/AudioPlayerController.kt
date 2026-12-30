package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import androidx.annotation.OptIn
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import com.example.R
import com.example.data.local.AudioStudioStore
import com.example.data.remote.MochyOnlineSearchEngine
import com.example.data.remote.NetworkClients
import com.example.data.seed.RaqeemAudioCatalog
import com.example.data.seed.RaqeemStaticData
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.service.mochy.MochyChunkedStreamDataSource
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
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.pow

enum class AudioRepeatMode(val labelAr: String, val shortBadge: String, val totalPlays: Int) {
    OFF("بدون تكرار", "١×", 1),
    REPEAT_ALL("تكرار القائمة", "الكل", 1),
    THREE("تكرار ٣ مرات", "٣×", 3),
    FIVE("تكرار ٥ مرات", "٥×", 5),
    INFINITE("تكرار مستمر", "∞", Int.MAX_VALUE);

    fun next(): AudioRepeatMode = when (this) {
        OFF -> REPEAT_ALL
        REPEAT_ALL -> INFINITE
        INFINITE -> THREE
        THREE -> FIVE
        FIVE -> OFF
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
    val playbackSpeed: Float = 1.0f,
    val pitchSemitones: Float = 0f,
    val preservePitch: Boolean = true,
    val skipSilence: Boolean = false,
    val sleepAtEndOfTrack: Boolean = false,
    val sleepTimerPaused: Boolean = false,
    val sleepTimerTotalSec: Int = 0,
    val holdSpeedFactor: Float? = null,
    val codecBadge: String? = null,
    val bitrateKbps: Int? = null,
    val artworkUrl: String? = null,
    val isOnlineStream: Boolean = false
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
    val shuffleEnabled: Boolean = false,
    val manualQueueIds: Set<String> = emptySet(),
    val autoplayStartIndex: Int = -1,
    val historyTracks: List<AudioTrackItem> = emptyList()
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
                    enableBackgroundService = true,
                    onTrackPlayed = { track ->
                        ioScope.launch { store.recordTrackPlayed(track) }
                    }
                ).also { instance = it }
            }
        }
    }
}

/**
 * Mochy-Class Media3 ExoPlayer Controller for Raqeem:
 * - Lazy Media3 ExoPlayer backed by OkHttp + 1MB MochyChunkedStreamDataSource (anti-throttling)
 * - Direct DefaultAudioSink injection of the 5-stage pure-Kotlin Mochy Audio DSP chain
 * - Automatic YouTube InnerTube stream resolution with one-shot 403/410 refresh & loudness normalization
 * - Queue management (Next/Previous/Shuffle/Up-Next/Add-to-End/Move/Remove/Radio Autoplay/History)
 * - Speed (0.25x..2.0x), Pitch (-12..+12 semitones), Hold-Speed scrub (2x/0.5x), Skip Silence
 * - Upgraded Mochy Sleep Timer (countdown, pause/resume, ±1 min live adjust, stop-at-end-of-track)
 * - Modern API 26+ AudioFocus + mosque-safe ACTION_AUDIO_BECOMING_NOISY auto-pause
 * - 100% Robolectric safe: never eagerly initializes MediaCodec/ExoPlayer in constructor
 */
@OptIn(UnstableApi::class)
class AudioPlayerController(
    context: Context? = null,
    private val onListeningSecondsCommit: ((Long) -> Unit)? = null,
    private val enableBackgroundService: Boolean = false,
    private val onTrackPlayed: ((AudioTrackItem) -> Unit)? = null
) {
    private val appContext: Context? = context?.applicationContext
    private val audioManager: AudioManager? =
        appContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    val fxEngine = AudioFxEngine()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val playbackGeneration = AtomicLong(0L)

    // Lazily created on first startInternalPlayback() so Robolectric unit tests never trigger MediaCodec init.
    private var exoPlayer: ExoPlayer? = null
    private var activePlayerGeneration: Long = -1L
    private var activePrepareJob: Job? = null
    private var radioFetchJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var timelinePollJob: Job? = null
    private var volumeRampJob: Job? = null
    private var remainingRepeatsForCurrentTrack: Int = 0
    private var activeOnCompleted: (() -> Unit)? = null
    private var activeIsLiveStream: Boolean = false
    private var activeYouTubeVideoId: String? = null
    private var youtubeRetryAttemptedForGen: Boolean = false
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
                    exoPlayer?.let { rampPlayerVolume(it, targetVolume = 0.22f, durationMs = 220L) }
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    if (pausedByTransientFocusLoss && _state.value.isPaused) {
                        pausedByTransientFocusLoss = false
                        togglePauseResume()
                    } else {
                        exoPlayer?.let { rampPlayerVolume(it, targetVolume = 1.0f, durationMs = 260L) }
                    }
                }
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            val myGen = activePlayerGeneration
            if (myGen != playbackGeneration.get()) return
            val player = exoPlayer ?: return

            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    val cur = _state.value
                    if (cur.activeKey != null) {
                        _state.value = cur.copy(
                            isPlaying = false,
                            isPaused = !player.playWhenReady,
                            isBuffering = true
                        )
                    }
                }
                Player.STATE_READY -> {
                    val sessionId = player.audioSessionId
                    fxEngine.attachToSession(if (sessionId != C.AUDIO_SESSION_ID_UNSET && sessionId > 0) sessionId else 1)
                    updateMetadataFromFormat(player.audioFormat)

                    val rawDuration = player.duration
                    val durationMs = if (rawDuration != C.TIME_UNSET && rawDuration > 0L) rawDuration else 0L
                    val positionMs = player.currentPosition.coerceAtLeast(0L)
                    val isLive = activeIsLiveStream || player.isCurrentMediaItemLive || durationMs <= 0L
                    _timeline.value = AudioTimelineState(
                        positionMs = if (isLive) 0L else positionMs,
                        durationMs = if (isLive) 0L else durationMs,
                        isLiveStream = isLive
                    )

                    if (player.playWhenReady) {
                        _state.value = _state.value.copy(
                            isPlaying = true,
                            isPaused = false,
                            isBuffering = false,
                            errorMessage = null
                        )
                        startTimelinePolling()
                    } else {
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            isPaused = true,
                            isBuffering = false
                        )
                    }
                }
                Player.STATE_ENDED -> {
                    handlePlaybackCompleted(myGen, player)
                }
                Player.STATE_IDLE -> Unit
            }
        }

        override fun onTracksChanged(tracks: Tracks) {
            if (activePlayerGeneration != playbackGeneration.get()) return
            updateMetadataFromFormat(exoPlayer?.audioFormat)
        }

        override fun onPlayerError(error: PlaybackException) {
            val myGen = activePlayerGeneration
            if (myGen != playbackGeneration.get()) return

            val ytId = activeYouTubeVideoId
            if (ytId != null && !youtubeRetryAttemptedForGen && isHttpExpiredError(error)) {
                youtubeRetryAttemptedForGen = true
                retryExpiredYouTubeStream(myGen, ytId)
                return
            }

            stopTimelinePolling()
            unregisterNoisyReceiver()
            abandonAudioFocus()
            runCatching {
                exoPlayer?.stop()
                exoPlayer?.clearMediaItems()
            }
            _state.value = _state.value.copy(
                isPlaying = false,
                isPaused = false,
                isBuffering = false,
                activeKey = null,
                holdSpeedFactor = null,
                errorMessage = "تعذر تشغيل الصوت. تحقق من اتصال الإنترنت أو صلاحية الملف."
            )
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

    // ========================================================================
    // Queue & Playback Entry Points
    // ========================================================================

    /**
     * Studio Queue API: Explicitly plays (or restarts) a track within a queue and keeps
     * Now Playing, Synced Text, and Listening History synchronized.
     */
    fun playTrack(track: AudioTrackItem, queueTracks: List<AudioTrackItem> = listOf(track)) {
        val safeQueue = if (queueTracks.any { it.id == track.id }) queueTracks else listOf(track) + queueTracks
        val index = safeQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        _queue.value = _queue.value.copy(
            tracks = safeQueue,
            currentIndex = index,
            manualQueueIds = emptySet(),
            autoplayStartIndex = -1
        )
        startInternalPlayback(
            key = track.id,
            url = track.streamUrl,
            titleAr = track.titleAr,
            artistAr = track.artistAr,
            isLiveStream = track.isLiveStream,
            track = track,
            onCompleted = { advanceQueueOnTrackCompleted() }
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
            track = track,
            onCompleted = { advanceQueueOnTrackCompleted() }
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
        val nextAutoplay = if (q.autoplayStartIndex >= insertAt) q.autoplayStartIndex + 1 else q.autoplayStartIndex
        _queue.value = q.copy(
            tracks = list,
            manualQueueIds = q.manualQueueIds + track.id,
            autoplayStartIndex = nextAutoplay
        )
    }

    fun addToQueueEnd(track: AudioTrackItem) {
        val q = _queue.value
        if (q.tracks.isEmpty()) {
            playTrack(track, listOf(track))
            return
        }
        val list = q.tracks.toMutableList()
        list.add(track)
        _queue.value = q.copy(
            tracks = list,
            manualQueueIds = q.manualQueueIds + track.id
        )
    }

    fun removeFromQueue(index: Int) {
        val q = _queue.value
        if (index !in q.tracks.indices) return
        val removed = q.tracks[index]
        val list = q.tracks.toMutableList()
        list.removeAt(index)

        val removingCurrent = index == q.currentIndex
        val newCurrent = when {
            list.isEmpty() -> -1
            index < q.currentIndex -> q.currentIndex - 1
            removingCurrent -> q.currentIndex.coerceAtMost(list.lastIndex)
            else -> q.currentIndex
        }
        val nextManual = if (list.any { it.id == removed.id }) q.manualQueueIds else q.manualQueueIds - removed.id
        val nextAutoplay = when {
            q.autoplayStartIndex < 0 || list.isEmpty() -> -1
            index < q.autoplayStartIndex -> (q.autoplayStartIndex - 1).coerceAtLeast(0)
            q.autoplayStartIndex >= list.size -> -1
            else -> q.autoplayStartIndex
        }

        _queue.value = q.copy(
            tracks = list,
            currentIndex = newCurrent,
            manualQueueIds = nextManual,
            autoplayStartIndex = nextAutoplay
        )

        if (list.isEmpty()) {
            stop()
        } else if (removingCurrent && newCurrent in list.indices) {
            playTrackAtIndex(newCurrent)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val q = _queue.value
        if (fromIndex !in q.tracks.indices || toIndex !in q.tracks.indices || fromIndex == toIndex) return
        val list = q.tracks.toMutableList()
        val moved = list.removeAt(fromIndex)
        list.add(toIndex, moved)

        val newCurrent = when {
            q.currentIndex == fromIndex -> toIndex
            fromIndex < q.currentIndex && toIndex >= q.currentIndex -> q.currentIndex - 1
            fromIndex > q.currentIndex && toIndex <= q.currentIndex -> q.currentIndex + 1
            else -> q.currentIndex
        }
        val nextAutoplay = when {
            q.autoplayStartIndex < 0 -> -1
            fromIndex < q.autoplayStartIndex && toIndex >= q.autoplayStartIndex ->
                (q.autoplayStartIndex - 1).coerceAtLeast(0)
            fromIndex >= q.autoplayStartIndex && toIndex < q.autoplayStartIndex ->
                (q.autoplayStartIndex + 1).coerceAtMost(list.lastIndex)
            q.autoplayStartIndex >= list.size -> -1
            else -> q.autoplayStartIndex
        }
        _queue.value = q.copy(
            tracks = list,
            currentIndex = newCurrent,
            autoplayStartIndex = nextAutoplay
        )
    }

    fun clearQueueHistory() {
        _queue.value = _queue.value.copy(historyTracks = emptyList())
    }

    /**
     * Starts an Autoplay Radio runway seeded from [track]: fetches related YouTube tracks via
     * [MochyOnlineSearchEngine.fetchRelatedRadioTracks] for online tracks, or mixes curated
     * catalog tracks for Quran/local items, and appends them as the Autoplay runway.
     */
    fun startRadioFromTrack(track: AudioTrackItem) {
        radioFetchJob?.cancel()
        val currentQueue = _queue.value
        if (currentQueue.currentTrack?.id != track.id || !_state.value.isActive) {
            playTrack(track, listOf(track))
        }
        val seedId = track.id
        val videoId = extractYouTubeVideoId(track, track.streamUrl)
        radioFetchJob = scope.launch {
            val related = withContext(Dispatchers.IO) {
                if (videoId != null) {
                    runCatching {
                        MochyOnlineSearchEngine.fetchRelatedRadioTracks(videoId, limit = 20)
                    }.getOrDefault(emptyList())
                } else {
                    buildCuratedCatalogRadio(track)
                }
            }
            if (related.isEmpty()) return@launch
            val latest = _queue.value
            if (latest.tracks.none { it.id == seedId }) return@launch
            val existingIds = latest.tracks.mapTo(HashSet(latest.tracks.size)) { it.id }
            val unique = related.filter { existingIds.add(it.id) }
            if (unique.isEmpty()) return@launch
            val autoplayIdx = if (latest.autoplayStartIndex >= 0) latest.autoplayStartIndex else latest.tracks.size
            _queue.value = latest.copy(
                tracks = latest.tracks + unique,
                autoplayStartIndex = autoplayIdx
            )
        }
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
        val currentPos = exoPlayer?.currentPosition?.takeIf { it >= 0L } ?: _timeline.value.positionMs
        if (currentPos > 4_000L && !_timeline.value.isLiveStream) {
            seekTo(0L)
            return
        }
        if (q.tracks.size <= 1) {
            seekTo(0L)
            return
        }
        val prevIdx = if (q.currentIndex > 0) q.currentIndex - 1 else q.tracks.lastIndex
        playTrackAtIndex(prevIdx)
    }

    fun toggleShuffle() {
        _queue.value = _queue.value.copy(shuffleEnabled = !_queue.value.shuffleEnabled)
    }

    fun seekTo(positionMs: Long) {
        val player = exoPlayer ?: return
        if (_timeline.value.isLiveStream) return
        val knownDuration = player.duration
            .takeIf { it != C.TIME_UNSET && it > 0L }
            ?: _timeline.value.durationMs
        val clamped = if (knownDuration > 0L) {
            positionMs.coerceIn(0L, knownDuration)
        } else {
            positionMs.coerceAtLeast(0L)
        }
        runCatching {
            player.seekTo(clamped)
            _timeline.value = _timeline.value.copy(positionMs = clamped)
        }
    }

    fun seekByDeltaMs(deltaMs: Long) {
        if (_timeline.value.isLiveStream) return
        val player = exoPlayer
        val currentPos = player?.currentPosition?.takeIf { it >= 0L } ?: _timeline.value.positionMs
        val knownDuration = player?.duration
            ?.takeIf { it != C.TIME_UNSET && it > 0L }
            ?: _timeline.value.durationMs
        val target = if (knownDuration > 0L) {
            (currentPos + deltaMs).coerceIn(0L, knownDuration)
        } else {
            (currentPos + deltaMs).coerceAtLeast(0L)
        }
        seekTo(target)
    }

    /**
     * Backward-compatible URL playback used by Quran reader, Surah/Mushaf reader, Prayer Times,
     * and Media Gallery. Tapping the same active key toggles pause/resume cleanly.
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
        _queue.value = _queue.value.copy(
            tracks = listOf(syntheticTrack),
            currentIndex = 0,
            manualQueueIds = emptySet(),
            autoplayStartIndex = -1
        )
        startInternalPlayback(
            key = key,
            url = url,
            titleAr = titleAr,
            artistAr = syntheticTrack.artistAr,
            isLiveStream = syntheticTrack.isLiveStream,
            track = syntheticTrack,
            onCompleted = onCompleted
        )
    }

    // ========================================================================
    // Internal Media3 ExoPlayer Preparation & Streaming Pipeline
    // ========================================================================

    private fun startInternalPlayback(
        key: String,
        url: String,
        titleAr: String,
        artistAr: String,
        isLiveStream: Boolean,
        track: AudioTrackItem?,
        onCompleted: (() -> Unit)?
    ) {
        val myGen = playbackGeneration.incrementAndGet()
        activePrepareJob?.cancel()

        val current = _state.value
        pausedByTransientFocusLoss = false
        activeOnCompleted = onCompleted
        activeIsLiveStream = isLiveStream
        youtubeRetryAttemptedForGen = false
        stopTimelinePolling()

        // Immediately silence any prior item so old audio never bleeds during async YouTube resolution
        runCatching {
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
        }
        fxEngine.setTrackLoudnessDb(null)

        remainingRepeatsForCurrentTrack = when (current.repeatMode) {
            AudioRepeatMode.OFF, AudioRepeatMode.REPEAT_ALL -> 0
            AudioRepeatMode.THREE -> 2
            AudioRepeatMode.FIVE -> 4
            AudioRepeatMode.INFINITE -> Int.MAX_VALUE
        }

        val ytVideoId = extractYouTubeVideoId(track, url)
        activeYouTubeVideoId = ytVideoId

        if (track != null) {
            recordHistoryTrack(track)
            onTrackPlayed?.invoke(track)
        }

        _timeline.value = AudioTimelineState(positionMs = 0L, durationMs = 0L, isLiveStream = isLiveStream)
        _state.value = current.copy(
            isPlaying = false,
            isPaused = false,
            isBuffering = true,
            activeKey = key,
            titleAr = titleAr,
            artistAr = artistAr,
            errorMessage = null,
            holdSpeedFactor = null,
            codecBadge = track?.codecBadge,
            bitrateKbps = track?.bitrateKbps,
            artworkUrl = track?.artworkUrl,
            isOnlineStream = ytVideoId != null || url.startsWith("http", ignoreCase = true)
        )
        notifyBackgroundService()

        activePrepareJob = scope.launch {
            val resolved = withContext(Dispatchers.IO) {
                resolvePlaybackSource(key = key, rawUrl = url, videoId = ytVideoId)
            }
            if (playbackGeneration.get() != myGen) return@launch

            if (resolved == null) {
                abandonAudioFocus()
                unregisterNoisyReceiver()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = if (ytVideoId != null) {
                        "تعذر استخراج رابط الصوت من الإنترنت حالياً."
                    } else {
                        "تعذر تشغيل الملف الصوتي حالياً."
                    }
                )
                return@launch
            }

            if (resolved.isLocalOffline) {
                activeYouTubeVideoId = null
            }

            if (!requestAudioFocus()) {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "تعذر الحصول على أولوية الصوت حالياً."
                )
                return@launch
            }

            val player = ensureExoPlayer()
            val ctx = appContext
            if (player == null || ctx == null) {
                abandonAudioFocus()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "تعذر تهيئة مشغّل الصوت حالياً."
                )
                return@launch
            }

            registerNoisyReceiver()
            fxEngine.setTrackLoudnessDb(resolved.loudnessDb)
            if (resolved.codecBadge != null || resolved.bitrateKbps != null) {
                _state.value = _state.value.copy(
                    codecBadge = resolved.codecBadge ?: _state.value.codecBadge,
                    bitrateKbps = resolved.bitrateKbps ?: _state.value.bitrateKbps
                )
            }
            if (resolved.durationHintMs > 0L && !isLiveStream) {
                _timeline.value = _timeline.value.copy(durationMs = resolved.durationHintMs)
            }

            val mediaSource = runCatching {
                buildMediaSource(
                    ctx = ctx,
                    resolvedUrl = resolved.url,
                    mimeType = resolved.mimeType,
                    userAgent = resolved.userAgent,
                    contentLength = resolved.contentLength
                )
            }.getOrNull()

            if (mediaSource == null) {
                abandonAudioFocus()
                unregisterNoisyReceiver()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "تعذر تحضير البث الصوتي."
                )
                return@launch
            }

            activePlayerGeneration = myGen
            runCatching {
                volumeRampJob?.cancel()
                applyCurrentPlaybackParameters(player)
                player.skipSilenceEnabled = _state.value.skipSilence
                player.volume = 0.05f
                player.setMediaSource(mediaSource)
                player.prepare()
                player.playWhenReady = true
                rampPlayerVolume(player, targetVolume = 1.0f, durationMs = 110L)
            }.onFailure {
                stopTimelinePolling()
                unregisterNoisyReceiver()
                abandonAudioFocus()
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

    private fun retryExpiredYouTubeStream(myGen: Long, videoId: String) {
        val resumePosMs = (exoPlayer?.currentPosition ?: _timeline.value.positionMs).coerceAtLeast(0L)
        _state.value = _state.value.copy(isPlaying = false, isBuffering = true, errorMessage = null)

        activePrepareJob?.cancel()
        activePrepareJob = scope.launch {
            val refreshed = withContext(Dispatchers.IO) {
                runCatching {
                    MochyOnlineSearchEngine.resolveStream(videoId, forceRefresh = true)
                }.getOrNull()
            }
            if (playbackGeneration.get() != myGen) return@launch

            val player = exoPlayer
            val ctx = appContext
            if (refreshed == null || player == null || ctx == null) {
                stopTimelinePolling()
                unregisterNoisyReceiver()
                abandonAudioFocus()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "انتهت صلاحية رابط البث وتعذر تحديثه."
                )
                return@launch
            }

            fxEngine.setTrackLoudnessDb(refreshed.loudnessDb)
            _state.value = _state.value.copy(
                codecBadge = refreshed.codecBadge.takeIf { it.isNotBlank() } ?: _state.value.codecBadge,
                bitrateKbps = refreshed.bitrateKbps.takeIf { it > 0 } ?: _state.value.bitrateKbps
            )
            val mediaSource = buildMediaSource(
                ctx = ctx,
                resolvedUrl = refreshed.streamUrl,
                mimeType = refreshed.mimeType,
                userAgent = refreshed.userAgent,
                contentLength = refreshed.contentLength
            )
            runCatching {
                applyCurrentPlaybackParameters(player)
                player.skipSilenceEnabled = _state.value.skipSilence
                player.volume = 1.0f
                player.setMediaSource(mediaSource, resumePosMs)
                player.prepare()
                player.playWhenReady = true
            }.onFailure {
                stopTimelinePolling()
                unregisterNoisyReceiver()
                abandonAudioFocus()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "تعذر إعادة الاتصال بالبث الصوتي."
                )
            }
        }
    }

    private fun ensureExoPlayer(): ExoPlayer? {
        exoPlayer?.let { return it }
        val ctx = appContext ?: return null
        NetworkClients.init(ctx)

        val renderersFactory = object : DefaultRenderersFactory(ctx) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(false)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .setAudioProcessors(arrayOf(fxEngine.dspChain))
                    .build()
            }
        }

        val defaultDataSourceFactory = DefaultDataSource.Factory(
            ctx,
            MochyChunkedStreamDataSource.Factory(
                OkHttpDataSource.Factory(NetworkClients.okHttpClient),
                MochyChunkedStreamDataSource.DEFAULT_CHUNK_BYTES
            )
        )
        val mediaSourceFactory = DefaultMediaSourceFactory(defaultDataSourceFactory)

        val media3AudioAttributes = Media3AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .setUsage(C.USAGE_MEDIA)
            .build()

        val player = ExoPlayer.Builder(ctx, renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(media3AudioAttributes, /* handleAudioFocus = */ false)
            .setHandleAudioBecomingNoisy(false)
            .build()

        player.addListener(playerListener)
        applyCurrentPlaybackParameters(player)
        player.skipSilenceEnabled = _state.value.skipSilence
        exoPlayer = player
        return player
    }

    private fun buildMediaSource(
        ctx: Context,
        resolvedUrl: String,
        mimeType: String? = null,
        userAgent: String? = null,
        contentLength: Long? = null
    ): MediaSource {
        NetworkClients.init(ctx)
        val okHttpFactory = OkHttpDataSource.Factory(NetworkClients.okHttpClient).apply {
            if (!userAgent.isNullOrBlank()) {
                setUserAgent(userAgent)
            }
        }
        val chunkedFactory = MochyChunkedStreamDataSource.Factory(
            upstream = okHttpFactory,
            chunkBytes = MochyChunkedStreamDataSource.DEFAULT_CHUNK_BYTES,
            contentLengthResolver = contentLength?.takeIf { it > 0L }?.let { len -> { len } }
        )
        val dataSourceFactory = DefaultDataSource.Factory(ctx, chunkedFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
        val itemBuilder = MediaItem.Builder().setUri(Uri.parse(resolvedUrl))

        val cleanMime = mimeType?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT)
        when (cleanMime) {
            "application/vnd.apple.mpegurl", "application/x-mpegurl" ->
                itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            "application/dash+xml" ->
                itemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
        }
        return mediaSourceFactory.createMediaSource(itemBuilder.build())
    }

    private suspend fun resolvePlaybackSource(
        key: String,
        rawUrl: String,
        videoId: String?
    ): ResolvedPlaybackSource? {
        val ctx = appContext
        if (ctx != null) {
            val offlineAudio = OfflineAudioDownloadManager.resolvePlaybackUrl(ctx, key, rawUrl)
            if (offlineAudio != rawUrl && (offlineAudio.startsWith("file:") || offlineAudio.startsWith("content:"))) {
                return ResolvedPlaybackSource(url = offlineAudio, isLocalOffline = true)
            }
            if (videoId == null) {
                val cachedAdhan = RaqeemStaticData.muezzins
                    .firstOrNull { it.previewStreamUrl == rawUrl }
                    ?.let { AdhanAudioCache.resolvePlaybackUrl(ctx, it) }
                if (cachedAdhan != null) {
                    return ResolvedPlaybackSource(
                        url = cachedAdhan,
                        isLocalOffline = cachedAdhan.startsWith("file:") || cachedAdhan.startsWith("content:")
                    )
                }
            }
        }

        if (videoId != null) {
            val resolved = runCatching {
                MochyOnlineSearchEngine.resolveStream(videoId, forceRefresh = false)
            }.getOrNull() ?: return null
            return ResolvedPlaybackSource(
                url = resolved.streamUrl,
                mimeType = resolved.mimeType,
                userAgent = resolved.userAgent,
                contentLength = resolved.contentLength,
                loudnessDb = resolved.loudnessDb,
                codecBadge = resolved.codecBadge.takeIf { it.isNotBlank() },
                bitrateKbps = resolved.bitrateKbps.takeIf { it > 0 },
                durationHintMs = resolved.durationSec.takeIf { it > 0 }?.toLong()?.times(1000L) ?: 0L,
                isLocalOffline = false
            )
        }

        if (rawUrl.isBlank()) return null
        return ResolvedPlaybackSource(
            url = rawUrl,
            isLocalOffline = rawUrl.startsWith("file:") || rawUrl.startsWith("content:")
        )
    }

    private fun handlePlaybackCompleted(myGen: Long, player: ExoPlayer) {
        val st = _state.value

        // 1. Sleep-at-end-of-track pauses cleanly instead of repeating or advancing
        if (st.sleepAtEndOfTrack) {
            stopTimelinePolling()
            unregisterNoisyReceiver()
            abandonAudioFocus()
            runCatching {
                player.playWhenReady = false
                player.pause()
                player.seekTo(0L)
            }
            _timeline.value = _timeline.value.copy(positionMs = 0L)
            _state.value = st.copy(
                isPlaying = false,
                isPaused = true,
                isBuffering = false,
                sleepAtEndOfTrack = false,
                holdSpeedFactor = null
            )
            return
        }

        // 2. Single-track repeats (3x, 5x, Infinite)
        val shouldRepeatTrack = st.repeatMode == AudioRepeatMode.INFINITE || remainingRepeatsForCurrentTrack > 0
        if (shouldRepeatTrack) {
            if (st.repeatMode != AudioRepeatMode.INFINITE) {
                remainingRepeatsForCurrentTrack = (remainingRepeatsForCurrentTrack - 1).coerceAtLeast(0)
            }
            runCatching {
                player.seekTo(0L)
                player.playWhenReady = true
                player.play()
            }
            return
        }

        // 3. Hand off to completion callback (queue advance or Quran continuous Ayah recitation)
        val callback = activeOnCompleted
        activeOnCompleted = null
        stopTimelinePolling()
        callback?.invoke()

        // If callback did NOT launch a next track, settle cleanly to idle
        if (playbackGeneration.get() == myGen) {
            unregisterNoisyReceiver()
            abandonAudioFocus()
            runCatching {
                player.stop()
                player.clearMediaItems()
            }
            _state.value = _state.value.copy(
                isPlaying = false,
                isPaused = false,
                isBuffering = false,
                activeKey = null,
                titleAr = "",
                artistAr = "",
                holdSpeedFactor = null
            )
        }
    }

    private fun advanceQueueOnTrackCompleted() {
        val latest = _queue.value
        val repeatAll = _state.value.repeatMode == AudioRepeatMode.REPEAT_ALL
        if (latest.tracks.size == 1 && repeatAll) {
            playTrackAtIndex(0)
            return
        }
        val nextIdx = computeNextIndex(latest, forceWrap = repeatAll)
        if (nextIdx != null) {
            playTrackAtIndex(nextIdx)
        }
    }

    // ========================================================================
    // Transport Controls (Play / Pause / Resume / Interruptions)
    // ========================================================================

    fun pause() {
        val current = _state.value
        if (current.isPlaying) {
            togglePauseResume()
        } else if (current.isBuffering) {
            pausedByTransientFocusLoss = false
            runCatching {
                exoPlayer?.playWhenReady = false
                exoPlayer?.pause()
            }
            stopTimelinePolling()
            unregisterNoisyReceiver()
            abandonAudioFocus()
            _state.value = current.copy(
                isPlaying = false,
                isPaused = true,
                isBuffering = false,
                holdSpeedFactor = null
            )
        }
    }

    fun resume() {
        if (_state.value.isPaused) {
            togglePauseResume()
        }
    }

    fun togglePauseResume() {
        val player = exoPlayer ?: return
        val current = _state.value
        if (current.isBuffering) return
        runCatching {
            if (current.isPlaying) {
                pausedByTransientFocusLoss = false
                stopTimelinePolling()
                unregisterNoisyReceiver()
                _state.value = current.copy(isPlaying = false, isPaused = true, holdSpeedFactor = null)
                applyCurrentPlaybackParameters(player)
                rampPlayerVolume(player, targetVolume = 0f, durationMs = 95L) {
                    runCatching {
                        player.playWhenReady = false
                        player.pause()
                        player.volume = 1.0f
                    }
                    abandonAudioFocus()
                }
            } else if (current.isPaused) {
                if (!requestAudioFocus()) return
                registerNoisyReceiver()
                applyCurrentPlaybackParameters(player)
                volumeRampJob?.cancel()
                player.volume = 0.04f
                player.playWhenReady = true
                player.play()
                _state.value = current.copy(isPlaying = true, isPaused = false)
                notifyBackgroundService()
                startTimelinePolling()
                rampPlayerVolume(player, targetVolume = 1.0f, durationMs = 120L)
            }
        }
    }

    private fun rampPlayerVolume(
        player: ExoPlayer,
        targetVolume: Float,
        durationMs: Long,
        onComplete: (() -> Unit)? = null
    ) {
        volumeRampJob?.cancel()
        val clampedTarget = targetVolume.coerceIn(0f, 1f)
        val startVolume = runCatching { player.volume }.getOrDefault(1f).coerceIn(0f, 1f)
        if (durationMs <= 16L || kotlin.math.abs(clampedTarget - startVolume) < 0.01f) {
            runCatching { player.volume = clampedTarget }
            onComplete?.invoke()
            return
        }
        volumeRampJob = scope.launch {
            val steps = (durationMs / 16L).toInt().coerceIn(3, 18)
            val stepDelayMs = (durationMs / steps).coerceAtLeast(10L)
            for (i in 1..steps) {
                val t = i.toFloat() / steps.toFloat()
                // Smooth cubic ease-in-out curve for click-free audio envelope
                val eased = t * t * (3f - 2f * t)
                val nextVol = (startVolume + (clampedTarget - startVolume) * eased).coerceIn(0f, 1f)
                runCatching { player.volume = nextVol }
                delay(stepDelayMs)
            }
            runCatching { player.volume = clampedTarget }
            onComplete?.invoke()
        }
    }

    private fun notifyBackgroundService() {
        if (!enableBackgroundService) return
        val ctx = appContext ?: return
        RaqeemMediaService.startOrSync(ctx)
    }

    private fun pauseFromSystemInterruption(transientLoss: Boolean) {
        val player = exoPlayer
        val current = _state.value
        if (!current.isPlaying && !current.isBuffering) return
        runCatching {
            volumeRampJob?.cancel()
            player?.volume = 1.0f
            player?.playWhenReady = false
            player?.pause()
            pausedByTransientFocusLoss = transientLoss
            stopTimelinePolling()
            unregisterNoisyReceiver()
            if (!transientLoss) {
                abandonAudioFocus()
            }
            _state.value = current.copy(
                isPlaying = false,
                isPaused = true,
                isBuffering = false,
                holdSpeedFactor = null
            )
        }
    }

    // ========================================================================
    // Repeat, Speed, Pitch, Hold-Speed Scrub & Skip Silence
    // ========================================================================

    fun cycleRepeatMode() {
        setRepeatMode(_state.value.repeatMode.next())
    }

    fun setRepeatMode(mode: AudioRepeatMode) {
        remainingRepeatsForCurrentTrack = when (mode) {
            AudioRepeatMode.OFF, AudioRepeatMode.REPEAT_ALL -> 0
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
        setPlaybackSpeed(next)
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 2.0f)
        _state.value = _state.value.copy(playbackSpeed = clamped)
        exoPlayer?.let { applyCurrentPlaybackParameters(it) }
    }

    fun setPitchSemitones(semitones: Float) {
        val clamped = semitones.coerceIn(-12f, 12f)
        _state.value = _state.value.copy(pitchSemitones = clamped)
        exoPlayer?.let { applyCurrentPlaybackParameters(it) }
    }

    fun setPreservePitch(preserve: Boolean) {
        _state.value = _state.value.copy(preservePitch = preserve)
        exoPlayer?.let { applyCurrentPlaybackParameters(it) }
    }

    fun applyTrackTuning(speed: Float, pitchSemitones: Float, preservePitch: Boolean) {
        _state.value = _state.value.copy(
            playbackSpeed = speed.coerceIn(0.25f, 2.0f),
            pitchSemitones = pitchSemitones.coerceIn(-12f, 12f),
            preservePitch = preservePitch
        )
        exoPlayer?.let { applyCurrentPlaybackParameters(it) }
    }

    /** Mochy hold-to-scrub speed (e.g. hold Next = 2.0x, hold Prev = 0.5x). */
    fun startHoldSpeed(factor: Float) {
        val clamped = factor.coerceIn(0.25f, 4.0f)
        _state.value = _state.value.copy(holdSpeedFactor = clamped)
        exoPlayer?.let { applyCurrentPlaybackParameters(it) }
    }

    fun endHoldSpeed() {
        if (_state.value.holdSpeedFactor == null) return
        _state.value = _state.value.copy(holdSpeedFactor = null)
        exoPlayer?.let { applyCurrentPlaybackParameters(it) }
    }

    fun setSkipSilence(enabled: Boolean) {
        _state.value = _state.value.copy(skipSilence = enabled)
        runCatching { exoPlayer?.skipSilenceEnabled = enabled }
    }

    private fun applyCurrentPlaybackParameters(player: ExoPlayer) {
        val st = _state.value
        val effectiveSpeed = (st.holdSpeedFactor ?: st.playbackSpeed).coerceIn(0.25f, 4.0f)
        val actualPitch = if (st.preservePitch) {
            2f.pow(st.pitchSemitones / 12f).coerceIn(0.5f, 2.0f)
        } else {
            effectiveSpeed.coerceIn(0.25f, 4.0f)
        }
        runCatching {
            player.playbackParameters = PlaybackParameters(effectiveSpeed, actualPitch)
        }
    }

    // ========================================================================
    // Upgraded Mochy Sleep Timer
    // ========================================================================

    fun setSleepTimer(minutes: Int) {
        val safeMinutes = minutes.coerceAtLeast(0)
        setSleepTimerSeconds(safeMinutes * 60)
    }

    fun setSleepTimerSeconds(totalSeconds: Int) {
        sleepTimerJob?.cancel()
        val safeSec = totalSeconds.coerceAtLeast(0)
        if (safeSec == 0) {
            clearSleepTimerState()
            return
        }
        _sleepTimerRemainingSec.value = safeSec
        _state.value = _state.value.copy(
            sleepTimerMinutes = (safeSec + 59) / 60,
            sleepTimerTotalSec = safeSec,
            sleepAtEndOfTrack = false,
            sleepTimerPaused = false
        )
        launchSleepTimerCountdown()
    }

    fun setSleepAtEndOfTrack(enabled: Boolean) {
        if (enabled) {
            sleepTimerJob?.cancel()
            _sleepTimerRemainingSec.value = 0
            _state.value = _state.value.copy(
                sleepAtEndOfTrack = true,
                sleepTimerMinutes = 0,
                sleepTimerTotalSec = 0,
                sleepTimerPaused = false
            )
        } else {
            _state.value = _state.value.copy(sleepAtEndOfTrack = false)
        }
    }

    fun togglePauseSleepTimer() {
        if (_sleepTimerRemainingSec.value <= 0) return
        val nextPaused = !_state.value.sleepTimerPaused
        _state.value = _state.value.copy(sleepTimerPaused = nextPaused)
        if (!nextPaused && sleepTimerJob?.isActive != true) {
            launchSleepTimerCountdown()
        }
    }

    fun adjustSleepTimerMinutes(deltaMinutes: Int) {
        if (deltaMinutes == 0) return
        val currentRemaining = _sleepTimerRemainingSec.value
        if (currentRemaining <= 0 && !_state.value.sleepTimerPaused) {
            if (deltaMinutes > 0) setSleepTimerSeconds(deltaMinutes * 60)
            return
        }
        val nextSec = currentRemaining + deltaMinutes * 60
        if (nextSec <= 0) {
            sleepTimerJob?.cancel()
            clearSleepTimerState()
            if (_state.value.isPlaying) {
                pause()
            } else {
                stop(resetTimer = true)
            }
        } else {
            _sleepTimerRemainingSec.value = nextSec
            val nextTotal = maxOf(_state.value.sleepTimerTotalSec, nextSec)
            _state.value = _state.value.copy(
                sleepTimerMinutes = (nextSec + 59) / 60,
                sleepTimerTotalSec = nextTotal
            )
            if (!_state.value.sleepTimerPaused && sleepTimerJob?.isActive != true) {
                launchSleepTimerCountdown()
            }
        }
    }

    private fun launchSleepTimerCountdown() {
        sleepTimerJob?.cancel()
        sleepTimerJob = scope.launch {
            while (_sleepTimerRemainingSec.value > 0) {
                delay(1000L)
                if (_state.value.sleepTimerPaused) continue
                val next = (_sleepTimerRemainingSec.value - 1).coerceAtLeast(0)
                _sleepTimerRemainingSec.value = next
                if (next > 0) {
                    val mins = (next + 59) / 60
                    if (mins != _state.value.sleepTimerMinutes) {
                        _state.value = _state.value.copy(sleepTimerMinutes = mins)
                    }
                }
            }
            clearSleepTimerState()
            if (_state.value.isPlaying) {
                pause()
            } else {
                stop(resetTimer = true)
            }
        }
    }

    private fun clearSleepTimerState() {
        _sleepTimerRemainingSec.value = 0
        _state.value = _state.value.copy(
            sleepTimerMinutes = 0,
            sleepTimerTotalSec = 0,
            sleepAtEndOfTrack = false,
            sleepTimerPaused = false
        )
    }

    // ========================================================================
    // Stop & Destroy Lifecycle
    // ========================================================================

    fun stop(resetTimer: Boolean = false) {
        playbackGeneration.incrementAndGet()
        activePrepareJob?.cancel()
        radioFetchJob?.cancel()
        volumeRampJob?.cancel()
        activeOnCompleted = null
        activeYouTubeVideoId = null
        activeIsLiveStream = false
        remainingRepeatsForCurrentTrack = 0
        pausedByTransientFocusLoss = false
        stopTimelinePolling()
        unregisterNoisyReceiver()
        abandonAudioFocus()
        fxEngine.setTrackLoudnessDb(null)
        fxEngine.release()
        runCatching {
            exoPlayer?.volume = 1.0f
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
        }
        if (resetTimer) {
            sleepTimerJob?.cancel()
            _sleepTimerRemainingSec.value = 0
        }
        _timeline.value = AudioTimelineState()
        val current = _state.value
        _state.value = AudioPlaybackState(
            repeatMode = current.repeatMode,
            sleepTimerMinutes = if (resetTimer) 0 else current.sleepTimerMinutes,
            playbackSpeed = current.playbackSpeed,
            pitchSemitones = current.pitchSemitones,
            preservePitch = current.preservePitch,
            skipSilence = current.skipSilence,
            sleepAtEndOfTrack = if (resetTimer) false else current.sleepAtEndOfTrack,
            sleepTimerPaused = if (resetTimer) false else current.sleepTimerPaused,
            sleepTimerTotalSec = if (resetTimer) 0 else current.sleepTimerTotalSec
        )
    }

    /**
     * Permanently tears down the controller and its coroutine scope (called from ViewModel.onCleared).
     */
    fun destroy() {
        playbackGeneration.incrementAndGet()
        activePrepareJob?.cancel()
        radioFetchJob?.cancel()
        volumeRampJob?.cancel()
        activeOnCompleted = null
        activeYouTubeVideoId = null
        remainingRepeatsForCurrentTrack = 0
        pausedByTransientFocusLoss = false
        stopTimelinePolling()
        sleepTimerJob?.cancel()
        unregisterNoisyReceiver()
        abandonAudioFocus()
        runCatching { fxEngine.release() }
        val playerToRelease = exoPlayer
        exoPlayer = null
        if (playerToRelease != null) {
            runCatching {
                playerToRelease.removeListener(playerListener)
                playerToRelease.stop()
                playerToRelease.release()
            }
        }
        scope.cancel()
    }

    // ========================================================================
    // Timeline Polling, Queue Helpers & AudioFocus Plumbing
    // ========================================================================

    private fun startTimelinePolling() {
        timelinePollJob?.cancel()
        timelinePollJob = scope.launch {
            while (_state.value.isPlaying) {
                val player = exoPlayer
                val cur = _timeline.value
                val needsUiTimeline = !cur.isLiveStream && _timeline.subscriptionCount.value > 0
                val stepMs = if (needsUiTimeline) 250L else 1000L
                if (player != null) {
                    if (needsUiTimeline) {
                        runCatching {
                            val pos = player.currentPosition.coerceAtLeast(0L)
                            val rawDur = player.duration
                            val dur = if (rawDur != C.TIME_UNSET && rawDur > 0L) rawDur else cur.durationMs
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

    private fun recordHistoryTrack(track: AudioTrackItem) {
        val q = _queue.value
        val updated = (listOf(track) + q.historyTracks.filterNot { it.id == track.id }).take(MAX_HISTORY_TRACKS)
        _queue.value = q.copy(historyTracks = updated)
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

    private fun buildCuratedCatalogRadio(seed: AudioTrackItem): List<AudioTrackItem> {
        val pool = when (seed.category) {
            AudioTrackCategory.QURAN_SURAH -> {
                val reciterMix = RaqeemAudioCatalog.studioReciters
                    .firstOrNull { seed.artistAr.contains(it.nameAr) || seed.id.contains("_${it.id}_") }
                    ?.let { RaqeemAudioCatalog.fullSurahTracksForReciter(it).shuffled().take(12) }
                    .orEmpty()
                RaqeemAudioCatalog.quranSurahTracks + reciterMix
            }
            AudioTrackCategory.ADHAN_MAQAM -> RaqeemAudioCatalog.adhanTracks
            AudioTrackCategory.LIVE_RADIO -> RaqeemAudioCatalog.liveRadioTracks
            else -> RaqeemAudioCatalog.allBuiltInTracks.filterNot { it.isLiveStream }
        }
        return pool
            .filterNot { it.id == seed.id }
            .distinctBy { it.id }
            .shuffled()
            .take(16)
    }

    private fun extractYouTubeVideoId(track: AudioTrackItem?, url: String): String? {
        track?.videoId?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        if (url.startsWith(MOCHY_YT_SCHEME, ignoreCase = true)) {
            return url.substring(MOCHY_YT_SCHEME.length).trim().takeIf { it.isNotEmpty() }
        }
        return null
    }

    private fun isHttpExpiredError(error: PlaybackException): Boolean {
        var cause: Throwable? = error
        while (cause != null) {
            if (cause is HttpDataSource.InvalidResponseCodeException) {
                if (cause.responseCode == 403 || cause.responseCode == 410) return true
            }
            cause = cause.cause
        }
        return error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
    }

    private fun updateMetadataFromFormat(format: Format?) {
        if (format == null) return
        val cur = _state.value
        val badge = cur.codecBadge ?: extractCodecBadge(format)
        val bitrate = cur.bitrateKbps ?: extractBitrateKbps(format)
        if (badge != cur.codecBadge || bitrate != cur.bitrateKbps) {
            _state.value = cur.copy(codecBadge = badge, bitrateKbps = bitrate)
        }
    }

    private fun extractCodecBadge(format: Format): String? {
        val mime = format.sampleMimeType?.lowercase(Locale.ROOT) ?: return null
        return when {
            mime.contains("opus") -> "OPUS"
            mime.contains("flac") -> "FLAC"
            mime.contains("mpeg") -> "MP3"
            mime.contains("mp4a") || mime.contains("aac") -> "AAC"
            mime.contains("vorbis") -> "OGG"
            mime.contains("raw") || mime.contains("wav") -> "PCM"
            mime.contains("ac3") || mime.contains("eac3") -> "AC3"
            else -> null
        }
    }

    private fun extractBitrateKbps(format: Format): Int? {
        val bps = when {
            format.bitrate != Format.NO_VALUE && format.bitrate > 0 -> format.bitrate
            format.averageBitrate != Format.NO_VALUE && format.averageBitrate > 0 -> format.averageBitrate
            else -> return null
        }
        return (bps / 1000).takeIf { it > 0 }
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

    private data class ResolvedPlaybackSource(
        val url: String,
        val mimeType: String? = null,
        val userAgent: String? = null,
        val contentLength: Long? = null,
        val loudnessDb: Float? = null,
        val codecBadge: String? = null,
        val bitrateKbps: Int? = null,
        val durationHintMs: Long = 0L,
        val isLocalOffline: Boolean = false
    )

    private companion object {
        const val MOCHY_YT_SCHEME = "mochy://yt/"
        const val MAX_HISTORY_TRACKS = 50
    }
}
