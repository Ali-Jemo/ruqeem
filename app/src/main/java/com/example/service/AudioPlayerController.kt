package com.example.service

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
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
    val errorMessage: String? = null,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.OFF,
    val sleepTimerMinutes: Int = 0,
    val playbackSpeed: Float = 1.0f
) {
    val isActive: Boolean get() = isPlaying || isPaused || isBuffering
}

/**
 * Off-main-thread MediaPlayer controller with atomic generation guards so rapid track
 * switching never freezes the UI thread or leaves overlapping audio streams behind.
 */
class AudioPlayerController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val ioAudioDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val playbackGeneration = AtomicLong(0L)

    @Volatile
    private var mediaPlayer: MediaPlayer? = null
    private var sleepTimerJob: Job? = null
    private var remainingRepeatsForCurrentTrack: Int = 0
    private var activeOnCompleted: (() -> Unit)? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val _sleepTimerRemainingSec = MutableStateFlow(0)
    val sleepTimerRemainingSec: StateFlow<Int> = _sleepTimerRemainingSec.asStateFlow()

    fun playUrl(key: String, url: String, titleAr: String, onCompleted: (() -> Unit)? = null) {
        val current = _state.value
        if (current.activeKey == key && (current.isPlaying || current.isPaused)) {
            togglePauseResume()
            return
        }

        val myGen = playbackGeneration.incrementAndGet()
        val preservedRepeat = current.repeatMode
        val preservedSleep = current.sleepTimerMinutes
        val preservedSpeed = current.playbackSpeed

        activeOnCompleted = onCompleted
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
            errorMessage = null,
            repeatMode = preservedRepeat,
            sleepTimerMinutes = preservedSleep,
            playbackSpeed = preservedSpeed
        )

        scope.launch {
            val preparedPlayer = withContext(ioAudioDispatcher) {
                releasePlayerSync()
                if (playbackGeneration.get() != myGen) return@withContext null
                runCatching {
                    MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .build()
                        )
                        setDataSource(url)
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
                applyPlaybackSpeed(player, _state.value.playbackSpeed)
                runCatching { player.start() }
                _state.value = _state.value.copy(
                    isPlaying = true,
                    isPaused = false,
                    isBuffering = false
                )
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
                    releasePlayerAsync()
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isPaused = false,
                        isBuffering = false,
                        activeKey = null,
                        titleAr = ""
                    )
                    callback?.invoke()
                }
            }
            preparedPlayer.setOnErrorListener { _, _, _ ->
                if (playbackGeneration.get() != myGen) return@setOnErrorListener true
                releasePlayerAsync()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPaused = false,
                    isBuffering = false,
                    activeKey = null,
                    errorMessage = "تعذر تشغيل الصوت. تحقق من اتصال الإنترنت."
                )
                true
            }
            runCatching { preparedPlayer.prepareAsync() }.onFailure {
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

    fun togglePauseResume() {
        val mp = mediaPlayer ?: return
        val current = _state.value
        if (current.isBuffering) return
        runCatching {
            if (current.isPlaying) {
                mp.pause()
                _state.value = current.copy(isPlaying = false, isPaused = true)
            } else if (current.isPaused) {
                applyPlaybackSpeed(mp, current.playbackSpeed)
                mp.start()
                _state.value = current.copy(isPlaying = true, isPaused = false)
            }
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
        releasePlayerAsync()
        if (resetTimer) {
            sleepTimerJob?.cancel()
            _sleepTimerRemainingSec.value = 0
        }
        val current = _state.value
        _state.value = AudioPlaybackState(
            repeatMode = current.repeatMode,
            sleepTimerMinutes = if (resetTimer) 0 else current.sleepTimerMinutes,
            playbackSpeed = current.playbackSpeed
        )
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
