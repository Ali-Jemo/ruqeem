package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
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
import androidx.media3.exoplayer.DefaultLoadControl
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
import com.example.domain.AbLoopState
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
    val isOnlineStream: Boolean = false,
    val isReconnecting: Boolean = false,
    val isWaitingForNetwork: Boolean = false,
    val retryAttempt: Int = 0,
    val isOfflineSource: Boolean = false,
    val abLoop: AbLoopState = AbLoopState(),
    val crossfadeSeconds: Int = 0,
    val statusNoticeAr: String? = null
) {
    val isActive: Boolean get() = isPlaying || isPaused || isBuffering || isReconnecting || isWaitingForNetwork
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
                    },
                    onPositionCheckpoint = { trackId, posMs, durMs ->
                        ioScope.launch { store.saveTrackResumePosition(trackId, posMs, durMs) }
                    }
                ).also { instance = it }
            }
        }
    }
}

/**
 * Resilient Mochy-Class Media3 ExoPlayer Controller for Raqeem:
 * - Lazy Media3 ExoPlayer backed by long-timeout streamingOkHttpClient + tuned DefaultLoadControl
 * - Selective MochyChunkedStreamDataSource strictly for YouTube/googlevideo adaptive URLs
 *   (Quran MP3s, Duas, Adhan, and 24/7 Live Radio use clean direct HTTP streaming)
 * - WAKE_MODE_NETWORK + ConnectivityManager auto-reconnect + 3-stage backoff retry with position restore
 * - Smart YouTube client failure rotation, fallback mirror support, and next-track pre-resolving
 * - A-B Loop memorization engine, smooth crossfade transitions, and last-position checkpoints
 * - 100% Robolectric safe: never eagerly initializes MediaCodec/ExoPlayer in constructor
 */
@OptIn(UnstableApi::class)
class AudioPlayerController(
    context: Context? = null,
    private val onListeningSecondsCommit: ((Long) -> Unit)? = null,
    private val enableBackgroundService: Boolean = false,
    private val onTrackPlayed: ((AudioTrackItem) -> Unit)? = null,
    private val onPositionCheckpoint: ((trackId: String, positionMs: Long, durationMs: Long) -> Unit)? = null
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
    private var preResolveJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var timelinePollJob: Job? = null
    private var volumeRampJob: Job? = null
    private var remainingRepeatsForCurrentTrack: Int = 0
    private var activeOnCompleted: (() -> Unit)? = null
    private var activeIsLiveStream: Boolean = false
    private var activeYouTubeVideoId: String? = null
    private var activeYouTubeClientName: String? = null
    private var activeTrack: AudioTrackItem? = null
    private var activeRawUrl: String = ""
    private var activeKeyInternal: String = ""
    private var retryAttemptsForGen: Int = 0
    private var triedFallbackUrlForGen: Boolean = false
    private var consecutiveQueueFailureSkips: Int = 0
    private var pendingNetworkRecoveryPosMs: Long = 0L
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var crossfadeOutTriggeredForGen: Boolean = false
    private var preResolvedNextTrackId: String? = null
    private var lastCheckpointMs: Long = 0L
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
                        retryAttemptsForGen = 0
                        consecutiveQueueFailureSkips = 0
                        unregisterNetworkRecoveryCallback()
                        _state.value = _state.value.copy(
                            isPlaying = true,
                            isPaused = false,
                            isBuffering = false,
                            isReconnecting = false,
                            isWaitingForNetwork = false,
                            retryAttempt = 0,
                            errorMessage = null,
                            statusNoticeAr = null
                        )
                        startTimelinePolling()
                        scheduleNextTrackPreResolve()
                    } else {
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            isPaused = true,
                            isBuffering = false,
                            isReconnecting = false,
                            isWaitingForNetwork = false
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
            handleRecoverablePlaybackError(myGen, error)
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
    fun playTrack(
        track: AudioTrackItem,
        queueTracks: List<AudioTrackItem> = listOf(track),
        startPositionMs: Long = 0L
    ) {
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
            startPositionMs = startPositionMs,
            onCompleted = { advanceQueueOnTrackCompleted() }
        )
    }

    fun playTrackAtIndex(index: Int, startPositionMs: Long = 0L) {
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
            startPositionMs = startPositionMs,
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
        startPositionMs: Long = 0L,
        onCompleted: (() -> Unit)?
    ) {
        // Persist checkpoint of the outgoing track before switching
        commitCurrentPositionCheckpoint()

        val myGen = playbackGeneration.incrementAndGet()
        activePrepareJob?.cancel()
        preResolveJob?.cancel()
        unregisterNetworkRecoveryCallback()

        val current = _state.value
        pausedByTransientFocusLoss = false
        activeOnCompleted = onCompleted
        activeIsLiveStream = isLiveStream
        activeTrack = track
        activeRawUrl = url
        activeKeyInternal = key
        activeYouTubeClientName = null
        retryAttemptsForGen = 0
        triedFallbackUrlForGen = false
        crossfadeOutTriggeredForGen = false
        preResolvedNextTrackId = null
        lastCheckpointMs = 0L
        stopTimelinePolling()

        // Immediately silence any prior item so old audio never bleeds during async resolution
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

        val safeStartMs = if (isLiveStream) 0L else startPositionMs.coerceAtLeast(0L)
        _timeline.value = AudioTimelineState(positionMs = safeStartMs, durationMs = 0L, isLiveStream = isLiveStream)
        _state.value = current.copy(
            isPlaying = false,
            isPaused = false,
            isBuffering = true,
            isReconnecting = false,
            isWaitingForNetwork = false,
            retryAttempt = 0,
            activeKey = key,
            titleAr = titleAr,
            artistAr = artistAr,
            errorMessage = null,
            statusNoticeAr = null,
            holdSpeedFactor = null,
            codecBadge = track?.codecBadge,
            bitrateKbps = track?.bitrateKbps,
            artworkUrl = track?.artworkUrl,
            isOnlineStream = ytVideoId != null || url.startsWith("http", ignoreCase = true),
            isOfflineSource = false,
            abLoop = AbLoopState()
        )
        notifyBackgroundService()

        activePrepareJob = scope.launch {
            val resolved = withContext(Dispatchers.IO) {
                resolvePlaybackSource(key = key, rawUrl = url, videoId = ytVideoId, forceRefresh = false)
            }
            if (playbackGeneration.get() != myGen) return@launch

            if (resolved == null) {
                if (!isNetworkAvailable() && (ytVideoId != null || url.startsWith("http", ignoreCase = true))) {
                    enterWaitingForNetwork(myGen, safeStartMs)
                    return@launch
                }
                if (trySkipFailedTrackInQueue(myGen)) return@launch
                abandonAudioFocus()
                unregisterNoisyReceiver()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    isReconnecting = false,
                    isWaitingForNetwork = false,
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
            activeYouTubeClientName = resolved.clientName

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
            _state.value = _state.value.copy(
                codecBadge = resolved.codecBadge ?: _state.value.codecBadge,
                bitrateKbps = resolved.bitrateKbps ?: _state.value.bitrateKbps,
                isOfflineSource = resolved.isLocalOffline,
                isOnlineStream = !resolved.isLocalOffline
            )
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
            val fadeInMs = if (_state.value.crossfadeSeconds > 0 && !isLiveStream) {
                (_state.value.crossfadeSeconds * 450L).coerceIn(250L, 1800L)
            } else {
                110L
            }
            runCatching {
                volumeRampJob?.cancel()
                applyCurrentPlaybackParameters(player)
                player.skipSilenceEnabled = _state.value.skipSilence
                player.volume = 0.05f
                if (safeStartMs > 0L) {
                    player.setMediaSource(mediaSource, safeStartMs)
                } else {
                    player.setMediaSource(mediaSource)
                }
                player.prepare()
                player.playWhenReady = true
                rampPlayerVolume(player, targetVolume = 1.0f, durationMs = fadeInMs)
            }.onFailure {
                handleRecoverablePlaybackError(myGen, null)
            }
        }
    }

    /**
     * Multi-stage playback recovery engine:
     * 1. If device lost network on an online stream -> enter WAITING_FOR_NETWORK and auto-resume on reconnect.
     * 2. Up to 3 exponential-backoff retries preserving exact playback position (rotating YouTube clients or fallback mirrors).
     * 3. If still unplayable inside a multi-track queue -> gracefully skip to the next track instead of killing the playlist.
     */
    private fun handleRecoverablePlaybackError(myGen: Long, error: PlaybackException?) {
        if (playbackGeneration.get() != myGen) return
        val resumePosMs = if (activeIsLiveStream) 0L else {
            (exoPlayer?.currentPosition?.takeIf { it > 0L } ?: _timeline.value.positionMs).coerceAtLeast(0L)
        }
        val isOnline = _state.value.isOnlineStream && !_state.value.isOfflineSource

        // 1. Offline detection -> wait for connectivity instead of failing hard
        if (isOnline && !isNetworkAvailable()) {
            enterWaitingForNetwork(myGen, resumePosMs)
            return
        }

        // 2. Exponential-backoff retry with YouTube client rotation / fallback URL
        if (retryAttemptsForGen < MAX_AUTO_RETRIES) {
            retryAttemptsForGen += 1
            val attempt = retryAttemptsForGen
            val ytId = activeYouTubeVideoId
            if (ytId != null) {
                MochyOnlineSearchEngine.reportStreamFailure(ytId, activeYouTubeClientName)
            }
            val backoffMs = when (attempt) {
                1 -> 900L
                2 -> 2_200L
                else -> 4_200L
            }
            stopTimelinePolling()
            _state.value = _state.value.copy(
                isPlaying = false,
                isPaused = false,
                isBuffering = true,
                isReconnecting = true,
                isWaitingForNetwork = false,
                retryAttempt = attempt,
                errorMessage = null,
                statusNoticeAr = "جاري إعادة الاتصال تلقائياً (المحاولة $attempt من $MAX_AUTO_RETRIES)..."
            )
            notifyBackgroundService()

            activePrepareJob?.cancel()
            activePrepareJob = scope.launch {
                delay(backoffMs)
                if (playbackGeneration.get() != myGen) return@launch
                if (isOnline && !isNetworkAvailable()) {
                    enterWaitingForNetwork(myGen, resumePosMs)
                    return@launch
                }
                reconnectCurrentTrack(myGen, resumePosMs, forceRefreshYouTube = true)
            }
            return
        }

        // 3. All retries exhausted -> if part of a queue, skip safely to the next track
        if (trySkipFailedTrackInQueue(myGen)) {
            return
        }

        stopTimelinePolling()
        unregisterNoisyReceiver()
        unregisterNetworkRecoveryCallback()
        abandonAudioFocus()
        runCatching {
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
        }
        _state.value = _state.value.copy(
            isPlaying = false,
            isPaused = false,
            isBuffering = false,
            isReconnecting = false,
            isWaitingForNetwork = false,
            activeKey = null,
            holdSpeedFactor = null,
            statusNoticeAr = null,
            errorMessage = if (error != null && isHttpExpiredError(error)) {
                "انتهت صلاحية رابط البث وتعذر تحديثه. جرّب إعادة التشغيل."
            } else {
                "تعذر تشغيل الصوت بعد عدة محاولات. تحقق من اتصال الإنترنت."
            }
        )
    }

    private suspend fun reconnectCurrentTrack(
        myGen: Long,
        resumePosMs: Long,
        forceRefreshYouTube: Boolean
    ) {
        val ytId = activeYouTubeVideoId
        val fallbackUrl = activeTrack?.fallbackStreamUrl?.takeIf { it.isNotBlank() }
        val useFallback = ytId == null && fallbackUrl != null && !triedFallbackUrlForGen
        val candidateUrl = if (useFallback) {
            triedFallbackUrlForGen = true
            fallbackUrl!!
        } else {
            activeRawUrl
        }

        val resolved = withContext(Dispatchers.IO) {
            resolvePlaybackSource(
                key = activeKeyInternal,
                rawUrl = candidateUrl,
                videoId = ytId,
                forceRefresh = forceRefreshYouTube,
                excludeYouTubeClient = activeYouTubeClientName
            )
        }
        if (playbackGeneration.get() != myGen) return

        val player = ensureExoPlayer()
        val ctx = appContext
        if (resolved == null || player == null || ctx == null) {
            handleRecoverablePlaybackError(myGen, null)
            return
        }

        activeYouTubeClientName = resolved.clientName
        fxEngine.setTrackLoudnessDb(resolved.loudnessDb)
        _state.value = _state.value.copy(
            codecBadge = resolved.codecBadge ?: _state.value.codecBadge,
            bitrateKbps = resolved.bitrateKbps ?: _state.value.bitrateKbps,
            isOfflineSource = resolved.isLocalOffline
        )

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
            handleRecoverablePlaybackError(myGen, null)
            return
        }

        activePlayerGeneration = myGen
        runCatching {
            applyCurrentPlaybackParameters(player)
            player.skipSilenceEnabled = _state.value.skipSilence
            player.volume = 1.0f
            if (resumePosMs > 0L && !activeIsLiveStream) {
                player.setMediaSource(mediaSource, resumePosMs)
            } else {
                player.setMediaSource(mediaSource)
            }
            player.prepare()
            player.playWhenReady = true
        }.onFailure {
            handleRecoverablePlaybackError(myGen, null)
        }
    }

    private fun enterWaitingForNetwork(myGen: Long, resumePosMs: Long) {
        pendingNetworkRecoveryPosMs = resumePosMs
        stopTimelinePolling()
        runCatching {
            exoPlayer?.playWhenReady = false
            exoPlayer?.pause()
        }
        _state.value = _state.value.copy(
            isPlaying = false,
            isPaused = false,
            isBuffering = false,
            isReconnecting = false,
            isWaitingForNetwork = true,
            errorMessage = null,
            statusNoticeAr = "انقطع الإنترنت — سيُستأنف التشغيل تلقائياً فور عودة الاتصال"
        )
        notifyBackgroundService()
        registerNetworkRecoveryCallback(myGen)
    }

    private fun registerNetworkRecoveryCallback(myGen: Long) {
        val ctx = appContext ?: return
        unregisterNetworkRecoveryCallback()
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                scope.launch {
                    if (playbackGeneration.get() != myGen) return@launch
                    if (!_state.value.isWaitingForNetwork) return@launch
                    unregisterNetworkRecoveryCallback()
                    retryAttemptsForGen = 0
                    _state.value = _state.value.copy(
                        isWaitingForNetwork = false,
                        isReconnecting = true,
                        isBuffering = true,
                        statusNoticeAr = "عاد الاتصال — جاري استئناف التشغيل..."
                    )
                    delay(500L)
                    if (playbackGeneration.get() != myGen) return@launch
                    reconnectCurrentTrack(myGen, pendingNetworkRecoveryPosMs, forceRefreshYouTube = false)
                }
            }
        }
        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching {
            cm.registerNetworkCallback(req, cb)
            networkCallback = cb
        }
    }

    private fun unregisterNetworkRecoveryCallback() {
        val cb = networkCallback ?: return
        networkCallback = null
        val ctx = appContext ?: return
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        runCatching { cm.unregisterNetworkCallback(cb) }
    }

    private fun isNetworkAvailable(): Boolean {
        val ctx = appContext ?: return true
        return runCatching {
            val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
            val active = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(active) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(true)
    }

    private fun trySkipFailedTrackInQueue(myGen: Long): Boolean {
        val q = _queue.value
        if (q.tracks.size <= 1 || consecutiveQueueFailureSkips >= MAX_CONSECUTIVE_QUEUE_SKIPS) {
            return false
        }
        val nextIdx = computeNextIndex(q, forceWrap = false) ?: return false
        consecutiveQueueFailureSkips += 1
        val failedTitle = _state.value.titleAr
        playTrackAtIndex(nextIdx)
        _state.value = _state.value.copy(
            statusNoticeAr = "تعذر تشغيل «$failedTitle» — تم الانتقال تلقائياً للمقطع التالي"
        )
        return playbackGeneration.get() != myGen
    }

    private fun scheduleNextTrackPreResolve() {
        val q = _queue.value
        val nextIdx = computeNextIndex(q, forceWrap = _state.value.repeatMode == AudioRepeatMode.REPEAT_ALL) ?: return
        val nextTrack = q.tracks.getOrNull(nextIdx) ?: return
        if (nextTrack.id == preResolvedNextTrackId) return
        val nextYtId = extractYouTubeVideoId(nextTrack, nextTrack.streamUrl) ?: return
        preResolvedNextTrackId = nextTrack.id
        preResolveJob?.cancel()
        preResolveJob = scope.launch(Dispatchers.IO) {
            MochyOnlineSearchEngine.preResolveStream(nextYtId)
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

        // Generous weak-network buffer (25s min / 90s max) with fast 1.8s initial playback start
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                25_000, // minBufferMs
                90_000, // maxBufferMs
                1_800,  // bufferForPlaybackMs
                4_000   // bufferForPlaybackAfterRebufferMs
            )
            .setBackBuffer(15_000, true)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val directHttpFactory = OkHttpDataSource.Factory(NetworkClients.streamingOkHttpClient)
        val defaultDataSourceFactory = DefaultDataSource.Factory(ctx, directHttpFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(defaultDataSourceFactory)

        val media3AudioAttributes = Media3AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .setUsage(C.USAGE_MEDIA)
            .build()

        val player = ExoPlayer.Builder(ctx, renderersFactory)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(media3AudioAttributes, /* handleAudioFocus = */ false)
            .setHandleAudioBecomingNoisy(false)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        player.addListener(playerListener)
        applyCurrentPlaybackParameters(player)
        player.skipSilenceEnabled = _state.value.skipSilence
        exoPlayer = player
        return player
    }

    private fun isYouTubeAdaptiveStreamUrl(url: String): Boolean {
        val lower = url.lowercase(Locale.ROOT)
        return (lower.contains("googlevideo.com/") || lower.contains("videoplayback")) &&
            !lower.contains(".m3u8")
    }

    private fun buildMediaSource(
        ctx: Context,
        resolvedUrl: String,
        mimeType: String? = null,
        userAgent: String? = null,
        contentLength: Long? = null
    ): MediaSource {
        NetworkClients.init(ctx)
        val okHttpFactory = OkHttpDataSource.Factory(NetworkClients.streamingOkHttpClient).apply {
            if (!userAgent.isNullOrBlank()) {
                setUserAgent(userAgent)
            }
        }
        // Only apply 1MB Range-chunking anti-throttling to YouTube googlevideo URLs.
        // Standard Quran MP3s, Duas, Adhan, and Live Radios stream directly without Range incompatibilities.
        val upstreamFactory = if (isYouTubeAdaptiveStreamUrl(resolvedUrl)) {
            MochyChunkedStreamDataSource.Factory(
                upstream = okHttpFactory,
                chunkBytes = MochyChunkedStreamDataSource.DEFAULT_CHUNK_BYTES,
                contentLengthResolver = contentLength?.takeIf { it > 0L }?.let { len -> { len } }
            )
        } else {
            okHttpFactory
        }
        val dataSourceFactory = DefaultDataSource.Factory(ctx, upstreamFactory)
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
        videoId: String?,
        forceRefresh: Boolean = false,
        excludeYouTubeClient: String? = null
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
                MochyOnlineSearchEngine.resolveStream(
                    videoId = videoId,
                    forceRefresh = forceRefresh,
                    excludeClient = excludeYouTubeClient
                )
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
                isLocalOffline = false,
                clientName = resolved.clientName
            )
        }

        if (rawUrl.startsWith(MOCHY_SEARCH_SCHEME, ignoreCase = true)) {
            val query = rawUrl.substring(MOCHY_SEARCH_SCHEME.length).trim()
            val resolved = runCatching {
                MochyOnlineSearchEngine.resolveSearchQueryStream(
                    query = query,
                    forceRefresh = forceRefresh,
                    excludeClient = excludeYouTubeClient
                )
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
                isLocalOffline = false,
                clientName = resolved.clientName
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
        } else if (current.isBuffering || current.isReconnecting || current.isWaitingForNetwork) {
            pausedByTransientFocusLoss = false
            activePrepareJob?.cancel()
            unregisterNetworkRecoveryCallback()
            runCatching {
                exoPlayer?.playWhenReady = false
                exoPlayer?.pause()
            }
            commitCurrentPositionCheckpoint()
            stopTimelinePolling()
            unregisterNoisyReceiver()
            abandonAudioFocus()
            _state.value = current.copy(
                isPlaying = false,
                isPaused = true,
                isBuffering = false,
                isReconnecting = false,
                isWaitingForNetwork = false,
                statusNoticeAr = null,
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
        val current = _state.value
        if (current.isBuffering || current.isReconnecting || current.isWaitingForNetwork) {
            pause()
            return
        }
        val player = exoPlayer ?: run {
            // If paused after a network drop without an active player, reconnect seamlessly
            if (current.isPaused && activeTrack != null) {
                playTrack(activeTrack!!, _queue.value.tracks, startPositionMs = _timeline.value.positionMs)
            }
            return
        }
        runCatching {
            if (current.isPlaying) {
                pausedByTransientFocusLoss = false
                commitCurrentPositionCheckpoint()
                stopTimelinePolling()
                unregisterNoisyReceiver()
                _state.value = current.copy(isPlaying = false, isPaused = true, holdSpeedFactor = null)
                applyCurrentPlaybackParameters(player)
                rampPlayerVolume(player, targetVolume = 0f, durationMs = 80L) {
                    if (!_state.value.isPlaying) {
                        runCatching {
                            player.playWhenReady = false
                            player.pause()
                            player.volume = 1.0f
                        }
                        abandonAudioFocus()
                    }
                }
            } else if (current.isPaused) {
                if (!requestAudioFocus()) return
                registerNoisyReceiver()
                applyCurrentPlaybackParameters(player)
                volumeRampJob?.cancel()
                player.volume = 0.04f
                player.playWhenReady = true
                player.play()
                _state.value = current.copy(isPlaying = true, isPaused = false, errorMessage = null, statusNoticeAr = null)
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

    // ========================================================================
    // A-B Loop Memorization Engine & Smooth Crossfade Control
    // ========================================================================

    fun setAbPointA(positionMs: Long? = null) {
        if (_timeline.value.isLiveStream) return
        val pos = (positionMs ?: currentPositionSafeMs()).coerceAtLeast(0L)
        val prev = _state.value.abLoop
        val keepB = prev.pointBMs?.takeIf { it > pos + 500L }
        _state.value = _state.value.copy(
            abLoop = prev.copy(pointAMs = pos, pointBMs = keepB, completedRepeats = 0)
        )
    }

    fun setAbPointB(positionMs: Long? = null) {
        if (_timeline.value.isLiveStream) return
        val pos = (positionMs ?: currentPositionSafeMs()).coerceAtLeast(0L)
        val prev = _state.value.abLoop
        val startA = (prev.pointAMs ?: (pos - 5_000L).coerceAtLeast(0L)).coerceAtMost((pos - 500L).coerceAtLeast(0L))
        if (pos <= startA + 500L) return
        _state.value = _state.value.copy(
            abLoop = prev.copy(pointAMs = startA, pointBMs = pos, completedRepeats = 0)
        )
        // Jump immediately to A to begin looping
        seekTo(startA)
    }

    fun nudgeAbPointA(deltaMs: Long) {
        val prev = _state.value.abLoop
        val curA = prev.pointAMs ?: return
        val dur = _timeline.value.durationMs
        val maxA = (prev.pointBMs?.minus(600L) ?: dur).coerceAtLeast(0L)
        val nextA = (curA + deltaMs).coerceIn(0L, maxA)
        _state.value = _state.value.copy(abLoop = prev.copy(pointAMs = nextA))
    }

    fun nudgeAbPointB(deltaMs: Long) {
        val prev = _state.value.abLoop
        val curB = prev.pointBMs ?: return
        val minB = (prev.pointAMs ?: 0L) + 600L
        val dur = _timeline.value.durationMs.takeIf { it > minB } ?: (curB + 10_000L)
        val nextB = (curB + deltaMs).coerceIn(minB, dur)
        _state.value = _state.value.copy(abLoop = prev.copy(pointBMs = nextB))
    }

    fun setAbTargetRepeats(targetRepeats: Int) {
        val safe = targetRepeats.coerceAtLeast(0) // 0 = infinite
        _state.value = _state.value.copy(
            abLoop = _state.value.abLoop.copy(targetRepeats = safe, completedRepeats = 0)
        )
    }

    fun clearAbLoop() {
        if (_state.value.abLoop.pointAMs == null && _state.value.abLoop.pointBMs == null) return
        _state.value = _state.value.copy(abLoop = AbLoopState())
    }

    fun setCrossfadeSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(0, 8)
        _state.value = _state.value.copy(crossfadeSeconds = clamped)
    }

    private fun currentPositionSafeMs(): Long =
        exoPlayer?.currentPosition?.takeIf { it >= 0L } ?: _timeline.value.positionMs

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
        commitCurrentPositionCheckpoint()
        playbackGeneration.incrementAndGet()
        activePrepareJob?.cancel()
        radioFetchJob?.cancel()
        preResolveJob?.cancel()
        volumeRampJob?.cancel()
        unregisterNetworkRecoveryCallback()
        activeOnCompleted = null
        activeYouTubeVideoId = null
        activeYouTubeClientName = null
        activeTrack = null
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
            crossfadeSeconds = current.crossfadeSeconds,
            sleepAtEndOfTrack = if (resetTimer) false else current.sleepAtEndOfTrack,
            sleepTimerPaused = if (resetTimer) false else current.sleepTimerPaused,
            sleepTimerTotalSec = if (resetTimer) 0 else current.sleepTimerTotalSec
        )
    }

    /**
     * Permanently tears down the controller and its coroutine scope (called from ViewModel.onCleared).
     */
    fun destroy() {
        commitCurrentPositionCheckpoint()
        playbackGeneration.incrementAndGet()
        activePrepareJob?.cancel()
        radioFetchJob?.cancel()
        preResolveJob?.cancel()
        volumeRampJob?.cancel()
        unregisterNetworkRecoveryCallback()
        activeOnCompleted = null
        activeYouTubeVideoId = null
        activeYouTubeClientName = null
        activeTrack = null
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
    // Timeline Polling, A-B Loop Monitor, Crossfade, Queue Helpers & AudioFocus
    // ========================================================================

    private fun startTimelinePolling() {
        timelinePollJob?.cancel()
        timelinePollJob = scope.launch {
            while (_state.value.isPlaying) {
                val player = exoPlayer
                val cur = _timeline.value
                val st = _state.value
                val abActive = st.abLoop.isActive
                val needsFastTick = abActive || (!cur.isLiveStream && (_timeline.subscriptionCount.value > 0 || st.crossfadeSeconds > 0))
                val stepMs = when {
                    abActive -> 140L
                    needsFastTick -> 250L
                    else -> 1000L
                }
                if (player != null) {
                    if (!cur.isLiveStream) {
                        runCatching {
                            val pos = player.currentPosition.coerceAtLeast(0L)
                            val rawDur = player.duration
                            val dur = if (rawDur != C.TIME_UNSET && rawDur > 0L) rawDur else cur.durationMs
                            if (dur > 0L && (pos != cur.positionMs || dur != cur.durationMs)) {
                                _timeline.value = cur.copy(positionMs = pos, durationMs = dur)
                            }

                            // 1. A-B Loop enforcement
                            val ab = _state.value.abLoop
                            if (ab.isActive && ab.pointAMs != null && ab.pointBMs != null && pos >= ab.pointBMs) {
                                val nextDone = ab.completedRepeats + 1
                                if (ab.targetRepeats > 0 && nextDone >= ab.targetRepeats) {
                                    _state.value = _state.value.copy(abLoop = AbLoopState())
                                } else {
                                    _state.value = _state.value.copy(abLoop = ab.copy(completedRepeats = nextDone))
                                    player.seekTo(ab.pointAMs)
                                    _timeline.value = _timeline.value.copy(positionMs = ab.pointAMs)
                                }
                            }

                            // 2. Smooth Crossfade fade-out approaching track end (when queue continues and A-B loop is off)
                            val fadeSec = _state.value.crossfadeSeconds
                            if (fadeSec > 0 && !ab.isActive && dur > fadeSec * 2_500L && !crossfadeOutTriggeredForGen) {
                                val remainingMs = dur - pos
                                val fadeWindowMs = fadeSec * 1_000L
                                val hasNext = computeNextIndex(_queue.value, forceWrap = _state.value.repeatMode == AudioRepeatMode.REPEAT_ALL) != null
                                if (hasNext && remainingMs in 200L..fadeWindowMs && remainingRepeatsForCurrentTrack == 0 && _state.value.repeatMode != AudioRepeatMode.INFINITE) {
                                    crossfadeOutTriggeredForGen = true
                                    rampPlayerVolume(player, targetVolume = 0.08f, durationMs = remainingMs.coerceAtLeast(300L))
                                }
                            }

                            // 3. Periodic position checkpoint every ~12s for long tracks (> 90s)
                            if (dur >= 90_000L && kotlin.math.abs(pos - lastCheckpointMs) >= 12_000L) {
                                lastCheckpointMs = pos
                                val key = _state.value.activeKey
                                if (!key.isNullOrBlank()) {
                                    onPositionCheckpoint?.invoke(key, pos, dur)
                                }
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

    private fun commitCurrentPositionCheckpoint() {
        val key = _state.value.activeKey ?: return
        val tl = _timeline.value
        if (tl.isLiveStream || tl.durationMs < 90_000L) return
        val pos = exoPlayer?.currentPosition?.takeIf { it >= 0L } ?: tl.positionMs
        onPositionCheckpoint?.invoke(key, pos, tl.durationMs)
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
            AudioTrackCategory.DUA_ZIYARAT -> RaqeemAudioCatalog.duaZiyaratTracks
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
        val isLocalOffline: Boolean = false,
        val clientName: String? = null
    )

    private companion object {
        const val MOCHY_YT_SCHEME = "mochy://yt/"
        const val MOCHY_SEARCH_SCHEME = "mochy://search/"
        const val MAX_HISTORY_TRACKS = 50
        const val MAX_AUTO_RETRIES = 3
        const val MAX_CONSECUTIVE_QUEUE_SKIPS = 2
    }
}
