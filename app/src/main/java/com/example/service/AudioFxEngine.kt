package com.example.service

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import androidx.compose.runtime.Immutable
import com.example.domain.AudioEqPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

@Immutable
data class AudioFxState(
    val hardwareAttached: Boolean = false,
    val preset: AudioEqPreset = AudioEqPreset.QURAN_CLARITY,
    val bandGainsDb: List<Float> = AudioEqPreset.QURAN_CLARITY.bandGainsDb,
    val bandLabels: List<String> = listOf("٦٠ هرتز", "٢٣٠ هرتز", "٩١٠ هرتز", "٣.٦ ك", "١٤ ك"),
    val bassStrength: Int = AudioEqPreset.QURAN_CLARITY.defaultBassStrength, // 0..1000
    val reverbEnabled: Boolean = AudioEqPreset.QURAN_CLARITY.defaultReverbEnabled
)

/**
 * Hardware Android AudioFX Engine (Equalizer + BassBoost + Sanctuary PresetReverb).
 * Safely attaches to any active MediaPlayer audioSessionId and gracefully degrades on
 * devices/emulators that restrict native DSP effects.
 */
class AudioFxEngine {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var presetReverb: PresetReverb? = null
    private var attachedSessionId: Int = -1

    private val _state = MutableStateFlow(AudioFxState())
    val state: StateFlow<AudioFxState> = _state.asStateFlow()

    @Synchronized
    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0) return
        if (audioSessionId == attachedSessionId && equalizer != null) {
            applyCurrentStateToHardware()
            return
        }
        releaseHardwareOnly()
        attachedSessionId = audioSessionId

        val eq = runCatching {
            Equalizer(0, audioSessionId).apply { enabled = true }
        }.getOrNull()
        val bass = runCatching {
            BassBoost(0, audioSessionId).apply { enabled = true }
        }.getOrNull()
        val reverb = runCatching {
            PresetReverb(0, audioSessionId).apply { enabled = _state.value.reverbEnabled }
        }.getOrNull()

        equalizer = eq
        bassBoost = bass
        presetReverb = reverb

        val labels = if (eq != null) {
            runCatching {
                val count = eq.numberOfBands.toInt().coerceIn(1, 5)
                (0 until count).map { idx ->
                    val hz = eq.getCenterFreq(idx.toShort()) / 1000
                    if (hz >= 1000) "${(hz / 1000f * 10).roundToInt() / 10f} ك" else "$hz هرتز"
                }
            }.getOrDefault(_state.value.bandLabels)
        } else {
            _state.value.bandLabels
        }

        _state.value = _state.value.copy(
            hardwareAttached = eq != null || bass != null,
            bandLabels = labels
        )
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun applyPreset(preset: AudioEqPreset) {
        val nextBands = if (preset == AudioEqPreset.CUSTOM) {
            _state.value.bandGainsDb
        } else {
            preset.bandGainsDb
        }
        _state.value = _state.value.copy(
            preset = preset,
            bandGainsDb = nextBands,
            bassStrength = if (preset == AudioEqPreset.CUSTOM) _state.value.bassStrength else preset.defaultBassStrength,
            reverbEnabled = if (preset == AudioEqPreset.CUSTOM) _state.value.reverbEnabled else preset.defaultReverbEnabled
        )
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun setBandGainDb(bandIndex: Int, gainDb: Float) {
        val current = _state.value.bandGainsDb.toMutableList()
        if (bandIndex !in current.indices) return
        current[bandIndex] = gainDb.coerceIn(-12f, 12f)
        _state.value = _state.value.copy(
            preset = AudioEqPreset.CUSTOM,
            bandGainsDb = current
        )
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun setBassStrength(strength: Int) {
        _state.value = _state.value.copy(
            bassStrength = strength.coerceIn(0, 1000)
        )
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun setReverbEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(reverbEnabled = enabled)
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun restorePreferences(preset: AudioEqPreset, bassStrength: Int, reverbEnabled: Boolean) {
        val bands = if (preset == AudioEqPreset.CUSTOM) _state.value.bandGainsDb else preset.bandGainsDb
        _state.value = _state.value.copy(
            preset = preset,
            bandGainsDb = bands,
            bassStrength = bassStrength.coerceIn(0, 1000),
            reverbEnabled = reverbEnabled
        )
        applyCurrentStateToHardware()
    }

    private fun applyCurrentStateToHardware() {
        val st = _state.value
        equalizer?.let { eq ->
            runCatching {
                val range = eq.bandLevelRange
                val minMb = range[0].toInt()
                val maxMb = range[1].toInt()
                val numBands = eq.numberOfBands.toInt()
                for (i in 0 until numBands) {
                    val gainDb = st.bandGainsDb.getOrElse(i) { 0f }
                    val targetMb = (gainDb * 100f).roundToInt().coerceIn(minMb, maxMb).toShort()
                    eq.setBandLevel(i.toShort(), targetMb)
                }
                eq.enabled = true
            }
        }
        bassBoost?.let { bass ->
            runCatching {
                if (bass.strengthSupported) {
                    bass.setStrength(st.bassStrength.coerceIn(0, 1000).toShort())
                }
                bass.enabled = st.bassStrength > 0
            }
        }
        presetReverb?.let { rev ->
            runCatching {
                rev.preset = if (st.reverbEnabled) PresetReverb.PRESET_LARGEHALL else PresetReverb.PRESET_NONE
                rev.enabled = st.reverbEnabled
            }
        }
    }

    @Synchronized
    fun release() {
        releaseHardwareOnly()
        attachedSessionId = -1
        _state.value = _state.value.copy(hardwareAttached = false)
    }

    private fun releaseHardwareOnly() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { presetReverb?.release() }
        equalizer = null
        bassBoost = null
        presetReverb = null
    }
}
