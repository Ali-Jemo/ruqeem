package com.example.service

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import androidx.annotation.OptIn
import androidx.compose.runtime.Immutable
import androidx.media3.common.util.UnstableApi
import com.example.domain.AudioEqPreset
import com.example.domain.AudioStudioPreferences
import com.example.domain.MochyReverbPreset
import com.example.domain.MochySpatialMode
import com.example.service.mochy.MochyAudioFxChainProcessor
import com.example.service.mochy.MochyBiquad
import com.example.service.mochy.MochyEightDProcessor
import com.example.service.mochy.MochyEightDRuntimeParams
import com.example.service.mochy.MochyEqBand
import com.example.service.mochy.MochyFilterType
import com.example.service.mochy.MochyLoudnessProcessor
import com.example.service.mochy.MochyLoudnessRuntimeParams
import com.example.service.mochy.MochyParametricEq
import com.example.service.mochy.MochyParametricEqProcessor
import com.example.service.mochy.MochyPeakLimiter
import com.example.service.mochy.MochyResponseCurve
import com.example.service.mochy.MochyReverbProcessor
import com.example.service.mochy.MochyReverbRuntimeParams
import com.example.service.mochy.MochySpatialProcessor
import com.example.service.mochy.MochySpatialRuntimeParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

@Immutable
data class AudioFxState(
    val hardwareAttached: Boolean = false,
    val preset: AudioEqPreset = AudioEqPreset.QURAN_CLARITY,
    val bandGainsDb: List<Float> = AudioEqPreset.QURAN_CLARITY.bandGainsDb,
    val bandLabels: List<String> = listOf("٦٠ هرتز", "٢٣٠ هرتز", "٩١٠ هرتز", "٣.٦ ك", "١٤ ك"),
    val bassStrength: Int = AudioEqPreset.QURAN_CLARITY.defaultBassStrength, // 0..1000
    val reverbEnabled: Boolean = AudioEqPreset.QURAN_CLARITY.defaultReverbEnabled,
    val dspActive: Boolean = true,
    val preampDb: Float = 0f,
    val autoPreamp: Boolean = true,
    val reverbPreset: MochyReverbPreset = MochyReverbPreset.OFF,
    val loudnessEnabled: Boolean = false,
    val loudnessBoostDb: Float = 3.5f,
    val loudnessCompression: Float = 0.30f,
    val spatialEnabled: Boolean = false,
    val spatialMode: MochySpatialMode = MochySpatialMode.CROSSFEED,
    val eightDEnabled: Boolean = false,
    val monoAudio: Boolean = false,
    val normalizeAudio: Boolean = true,
    val trackLoudnessBoostDb: Float = 0f
)

/**
 * Mochy-grade Pure-Kotlin AudioFX Engine wired directly into Media3 ExoPlayer's DefaultAudioSink:
 * - 64-bit RBJ Parametric EQ (5 graphic bands + 85Hz Low-Shelf Bass Boost + smart auto-preamp + 5ms lookahead limiter)
 * - BS2B Headphone Crossfeed, Virtual Speakers, and Mono fold-down
 * - Jezar Freeverb Room Acoustics (Studio, Room, Sanctuary Hall, Open Courtyard, Dreamy)
 * - Smooth 8D Auto-Panning
 * - Stereo-Linked Loudness Compressor + Per-Track Loudness Normalization
 * - Optional Android AudioFX hardware fallback kept disabled when pure-Kotlin DSP is active so EQ is never double-applied.
 */
@OptIn(UnstableApi::class)
class AudioFxEngine {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var presetReverb: PresetReverb? = null
    private var attachedSessionId: Int = -1

    @Volatile
    private var reverbRuntime: MochyReverbRuntimeParams = MochyReverbRuntimeParams()

    @Volatile
    private var spatialRuntime: MochySpatialRuntimeParams = MochySpatialRuntimeParams()

    @Volatile
    private var eightDRuntime: MochyEightDRuntimeParams = MochyEightDRuntimeParams()

    @Volatile
    private var loudnessRuntime: MochyLoudnessRuntimeParams = MochyLoudnessRuntimeParams()

    @Volatile
    private var trackPositiveBoostDb: Float = 0f

    @Volatile
    private var trackLinearGain: Float = 1f

    private val headroomCurve = MochyResponseCurve(MochyResponseCurve.logSpaced(128, 20.0, 20_000.0))
    private val headroomBoostRoom = DoubleArray(headroomCurve.frequencies.size) {
        MochyPeakLimiter.boostRoomDb(headroomCurve.frequencies[it])
    }
    private val headroomScratch = DoubleArray(headroomCurve.frequencies.size)

    private val eqProcessor = MochyParametricEqProcessor()
    private val spatialProcessor = MochySpatialProcessor { spatialRuntime }
    private val reverbProcessor = MochyReverbProcessor { reverbRuntime }
    private val eightDProcessor = MochyEightDProcessor { eightDRuntime }
    private val loudnessProcessor = MochyLoudnessProcessor { loudnessRuntime }

    /**
     * Composite Media3 AudioProcessor passed directly to ExoPlayer's DefaultAudioSink.
     */
    val dspChain: MochyAudioFxChainProcessor = MochyAudioFxChainProcessor(
        eq = eqProcessor,
        spatial = spatialProcessor,
        reverb = reverbProcessor,
        eightD = eightDProcessor,
        loudness = loudnessProcessor
    )

    /** Live loudness compressor/limiter gain reduction in dB (0 or negative) for UI meters. */
    val currentLoudnessReductionDb: Float
        get() = loudnessProcessor.currentReductionDb

    private val _state = MutableStateFlow(AudioFxState())
    val state: StateFlow<AudioFxState> = _state.asStateFlow()

    init {
        syncDspFromState()
    }

    @Synchronized
    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0) return

        // When ExoPlayer pure-Kotlin DSP is active, keep Android hardware effects disabled to avoid double-EQ.
        if (_state.value.dspActive) {
            releaseHardwareOnly()
            attachedSessionId = audioSessionId
            if (!_state.value.hardwareAttached) {
                _state.value = _state.value.copy(hardwareAttached = true)
            }
            syncDspFromState()
            return
        }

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
        val current = _state.value
        val nextBands = if (preset == AudioEqPreset.CUSTOM) current.bandGainsDb else preset.bandGainsDb
        val nextBass = if (preset == AudioEqPreset.CUSTOM) current.bassStrength else preset.defaultBassStrength
        val nextReverbEnabled = if (preset == AudioEqPreset.CUSTOM) current.reverbEnabled else preset.defaultReverbEnabled
        val nextReverbPreset = if (preset == AudioEqPreset.CUSTOM) current.reverbPreset else preset.defaultReverbPreset

        _state.value = current.copy(
            preset = preset,
            bandGainsDb = nextBands,
            bassStrength = nextBass,
            reverbEnabled = nextReverbEnabled,
            reverbPreset = nextReverbPreset
        )
        syncDspFromState()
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
        syncDspFromState()
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun setBassStrength(strength: Int) {
        _state.value = _state.value.copy(
            bassStrength = strength.coerceIn(0, 1000)
        )
        syncDspFromState()
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun setReverbEnabled(enabled: Boolean) {
        val current = _state.value
        val nextPreset = if (enabled) {
            current.reverbPreset.takeIf { it != MochyReverbPreset.OFF } ?: MochyReverbPreset.SANCTUARY_HALL
        } else {
            MochyReverbPreset.OFF
        }
        _state.value = current.copy(
            reverbEnabled = enabled,
            reverbPreset = nextPreset
        )
        syncDspFromState()
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun setPreamp(preampDb: Float, autoPreamp: Boolean) {
        _state.value = _state.value.copy(
            preampDb = preampDb.coerceIn(-12f, 12f),
            autoPreamp = autoPreamp
        )
        syncDspFromState()
    }

    @Synchronized
    fun setReverbPreset(preset: MochyReverbPreset) {
        _state.value = _state.value.copy(
            reverbPreset = preset,
            reverbEnabled = preset != MochyReverbPreset.OFF
        )
        syncDspFromState()
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun setLoudness(enabled: Boolean, boostDb: Float, compression: Float) {
        _state.value = _state.value.copy(
            loudnessEnabled = enabled,
            loudnessBoostDb = boostDb.coerceIn(0f, 12f),
            loudnessCompression = compression.coerceIn(0f, 1f)
        )
        syncDspFromState()
    }

    @Synchronized
    fun setSpatial(enabled: Boolean, mode: MochySpatialMode, mono: Boolean) {
        _state.value = _state.value.copy(
            spatialEnabled = enabled,
            spatialMode = mode,
            monoAudio = mono
        )
        syncDspFromState()
    }

    @Synchronized
    fun setEightD(enabled: Boolean) {
        _state.value = _state.value.copy(eightDEnabled = enabled)
        syncDspFromState()
    }

    @Synchronized
    fun setNormalizeAudio(enabled: Boolean) {
        _state.value = _state.value.copy(normalizeAudio = enabled)
        syncDspFromState()
    }

    /**
     * Master A/B DSP bypass toggle so users can instantly compare raw audio vs full 5-stage DSP.
     */
    @Synchronized
    fun setDspMasterEnabled(enabled: Boolean) {
        if (_state.value.dspActive == enabled) return
        _state.value = _state.value.copy(dspActive = enabled)
        syncDspFromState()
    }

    @Synchronized
    fun toggleDspMaster(): Boolean {
        val next = !_state.value.dspActive
        setDspMasterEnabled(next)
        return next
    }

    /**
     * Applies per-track loudness normalization from YouTube's reported [loudnessDb]
     * (positive = louder than target -> attenuate cleanly; negative = quieter -> lift up to +3 dB).
     * Passing null resets track normalization to unity (0 dB).
     */
    @Synchronized
    fun setTrackLoudnessDb(loudnessDb: Float?) {
        val gainDb = if (loudnessDb != null && loudnessDb.isFinite()) -loudnessDb else 0f
        val appliedUiDb: Float
        if (abs(gainDb) < 0.05f) {
            trackLinearGain = 1f
            trackPositiveBoostDb = 0f
            appliedUiDb = 0f
        } else if (gainDb < 0f) {
            val clampedAtten = gainDb.coerceAtLeast(-15f)
            trackLinearGain = 10.0.pow(clampedAtten / 20.0).toFloat().coerceIn(0.03f, 1f)
            trackPositiveBoostDb = 0f
            appliedUiDb = clampedAtten
        } else {
            val clampedBoost = gainDb.coerceIn(0f, 3f)
            trackLinearGain = 1f
            trackPositiveBoostDb = clampedBoost
            appliedUiDb = clampedBoost
        }
        _state.value = _state.value.copy(trackLoudnessBoostDb = appliedUiDb)
        syncDspFromState()
    }

    @Synchronized
    fun restorePreferences(preset: AudioEqPreset, bassStrength: Int, reverbEnabled: Boolean) {
        val current = _state.value
        val bands = if (preset == AudioEqPreset.CUSTOM) current.bandGainsDb else preset.bandGainsDb
        val nextReverbPreset = if (reverbEnabled) {
            current.reverbPreset.takeIf { it != MochyReverbPreset.OFF }
                ?: preset.defaultReverbPreset.takeIf { it != MochyReverbPreset.OFF }
                ?: MochyReverbPreset.SANCTUARY_HALL
        } else {
            MochyReverbPreset.OFF
        }
        _state.value = current.copy(
            preset = preset,
            bandGainsDb = bands,
            bassStrength = bassStrength.coerceIn(0, 1000),
            reverbEnabled = reverbEnabled,
            reverbPreset = nextReverbPreset
        )
        syncDspFromState()
        applyCurrentStateToHardware()
    }

    @Synchronized
    fun restoreFullPreferences(prefs: AudioStudioPreferences) {
        val bands = if (prefs.eqPreset == AudioEqPreset.CUSTOM && prefs.customBandGainsDb.size == BAND_FREQUENCIES_HZ.size) {
            prefs.customBandGainsDb.map { it.coerceIn(-12f, 12f) }
        } else {
            prefs.eqPreset.bandGainsDb
        }
        val resolvedReverbPreset = when {
            prefs.reverbPreset != MochyReverbPreset.OFF -> prefs.reverbPreset
            prefs.reverbEnabled -> prefs.eqPreset.defaultReverbPreset.takeIf { it != MochyReverbPreset.OFF }
                ?: MochyReverbPreset.SANCTUARY_HALL
            else -> MochyReverbPreset.OFF
        }
        _state.value = _state.value.copy(
            preset = prefs.eqPreset,
            bandGainsDb = bands,
            bassStrength = prefs.bassStrength.coerceIn(0, 1000),
            reverbEnabled = resolvedReverbPreset != MochyReverbPreset.OFF,
            reverbPreset = resolvedReverbPreset,
            preampDb = prefs.preampDb.coerceIn(-12f, 12f),
            autoPreamp = prefs.autoPreamp,
            loudnessEnabled = prefs.loudnessEnabled,
            loudnessBoostDb = prefs.loudnessBoostDb.coerceIn(0f, 12f),
            loudnessCompression = prefs.loudnessCompression.coerceIn(0f, 1f),
            spatialEnabled = prefs.spatialEnabled,
            spatialMode = prefs.spatialMode,
            eightDEnabled = prefs.eightDEnabled,
            monoAudio = prefs.monoAudio,
            normalizeAudio = prefs.normalizeAudio
        )
        syncDspFromState()
        applyCurrentStateToHardware()
    }

    /**
     * Returns the exact active parametric biquad bands (5 graphic peaking bands + 85Hz Low-Shelf Bass Boost)
     * so the Equalizer Graph UI plots the exact transfer function running on the DSP thread.
     */
    fun currentParametricBands(): List<MochyEqBand> = buildParametricBands(_state.value)

    private fun buildParametricBands(st: AudioFxState): List<MochyEqBand> {
        val list = ArrayList<MochyEqBand>(BAND_FREQUENCIES_HZ.size + 1)
        for (i in BAND_FREQUENCIES_HZ.indices) {
            val gain = st.bandGainsDb.getOrElse(i) { 0f }.toDouble().coerceIn(-12.0, 12.0)
            list.add(
                MochyEqBand(
                    frequency = BAND_FREQUENCIES_HZ[i],
                    gain = gain,
                    q = GRAPHIC_BAND_Q,
                    filterType = MochyFilterType.PK,
                    enabled = true
                )
            )
        }
        val bass = st.bassStrength.coerceIn(0, 1000)
        if (bass > 0) {
            list.add(
                MochyEqBand(
                    frequency = BASS_SHELF_HZ,
                    gain = (bass / 1000.0) * MAX_BASS_SHELF_DB,
                    q = BASS_SHELF_Q,
                    filterType = MochyFilterType.LSC,
                    enabled = true
                )
            )
        }
        return list
    }

    private fun computeAutoHeadroomDb(audibleBands: List<MochyEqBand>): Double {
        if (audibleBands.isEmpty()) return 0.0
        val response = headroomCurve.response(audibleBands, headroomScratch)
        var over = 0.0
        for (i in response.indices) {
            over = max(over, response[i] - headroomBoostRoom[i])
        }
        return -over
    }

    private fun syncDspFromState() {
        val st = _state.value

        if (!st.dspActive) {
            eqProcessor.disable()
            reverbRuntime = MochyReverbRuntimeParams(enabled = false)
            spatialRuntime = MochySpatialRuntimeParams(enabled = false, mono = false)
            eightDRuntime = MochyEightDRuntimeParams(enabled = false)
            loudnessRuntime = MochyLoudnessRuntimeParams(
                enabled = false,
                normalize = false,
                trackBoostDb = 0f,
                trackLinearGain = 1f
            )
            return
        }

        // 1. Parametric EQ (5 bands + 85Hz Low-Shelf bass boost + smart auto-preamp headroom)
        val allBands = buildParametricBands(st)
        val audibleBands = allBands.filter(MochyBiquad::isAudible)
        val headroomDb = if (st.autoPreamp) computeAutoHeadroomDb(audibleBands) else 0.0
        val effectivePreampDb = st.preampDb.toDouble().coerceIn(-12.0, 12.0) + headroomDb
        if (audibleBands.isEmpty() && abs(effectivePreampDb) < 0.05) {
            eqProcessor.disable()
        } else {
            eqProcessor.applyProfile(MochyParametricEq(preamp = effectivePreampDb, bands = audibleBands))
        }

        // 2. Jezar Freeverb Room Acoustics
        val revPreset = if (st.reverbEnabled) {
            st.reverbPreset.takeIf { it != MochyReverbPreset.OFF } ?: MochyReverbPreset.SANCTUARY_HALL
        } else {
            MochyReverbPreset.OFF
        }
        reverbRuntime = MochyReverbRuntimeParams(
            enabled = revPreset != MochyReverbPreset.OFF,
            mix = revPreset.mix,
            roomSize = revPreset.roomSize,
            damping = revPreset.damping,
            wet = revPreset.wet,
            dry = 1f,
            width = revPreset.width,
            preDelayMs = revPreset.preDelayMs,
            lowCutHz = revPreset.lowCutHz
        )

        // 3. Spatial (BS2B Crossfeed / Virtual Speakers / Mono fold-down)
        spatialRuntime = MochySpatialRuntimeParams(
            enabled = st.spatialEnabled,
            mode = st.spatialMode,
            cutoffHz = 700f,
            feedDb = 4.5f,
            speakerAngle = 30f,
            amount = 1f,
            surround = false,
            mono = st.monoAudio
        )

        // 4. 8D Auto-Panning
        eightDRuntime = MochyEightDRuntimeParams(
            enabled = st.eightDEnabled,
            rotationSpeedHz = 0.15f,
            depth = 0.85f
        )

        // 5. Loudness Compressor + Per-Track Normalization + Peak Limiter
        loudnessRuntime = MochyLoudnessRuntimeParams(
            enabled = st.loudnessEnabled,
            boostDb = st.loudnessBoostDb.coerceIn(0f, 12f),
            compression = st.loudnessCompression.coerceIn(0f, 1f),
            normalize = st.normalizeAudio,
            trackBoostDb = trackPositiveBoostDb,
            trackLinearGain = trackLinearGain
        )
    }

    private fun applyCurrentStateToHardware() {
        val st = _state.value
        if (st.dspActive) return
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

    companion object {
        val BAND_FREQUENCIES_HZ = doubleArrayOf(60.0, 230.0, 910.0, 3600.0, 14000.0)
        private const val GRAPHIC_BAND_Q = 1.0
        private const val BASS_SHELF_HZ = 85.0
        private const val MAX_BASS_SHELF_DB = 7.0
        private const val BASS_SHELF_Q = 0.707
    }
}
