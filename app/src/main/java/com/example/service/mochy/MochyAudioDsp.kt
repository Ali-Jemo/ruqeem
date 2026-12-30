package com.example.service.mochy

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import com.example.domain.MochySpatialMode
import java.io.EOFException
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ProtocolException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

// ============================================================================
// Parametric EQ Data Models & RBJ Cookbook Biquads
// ============================================================================

enum class MochyFilterType {
    /** Peaking EQ */
    PK,
    /** Low-Shelf filter */
    LSC,
    /** High-Shelf filter */
    HSC,
    /** Low-Pass filter with Q */
    LPQ,
    /** High-Pass filter with Q */
    HPQ,
}

data class MochyEqBand(
    val frequency: Double,
    val gain: Double,
    val q: Double = 1.41,
    val filterType: MochyFilterType = MochyFilterType.PK,
    val enabled: Boolean = true,
)

data class MochyParametricEq(
    val preamp: Double,
    val bands: List<MochyEqBand>,
)

data class MochyReverbRuntimeParams(
    val enabled: Boolean = false,
    val mix: Float = 0.5f,
    val roomSize: Float = 0.55f,
    val damping: Float = 0.45f,
    val wet: Float = 0.6f,
    val dry: Float = 1f,
    val width: Float = 1f,
    val preDelayMs: Float = 12f,
    val lowCutHz: Float = 180f,
)

data class MochySpatialRuntimeParams(
    val enabled: Boolean = false,
    val mode: MochySpatialMode = MochySpatialMode.CROSSFEED,
    val cutoffHz: Float = 700f,
    val feedDb: Float = 4.5f,
    val speakerAngle: Float = 30f,
    val amount: Float = 1f,
    val surround: Boolean = false,
    val mono: Boolean = false,
)

data class MochyEightDRuntimeParams(
    val enabled: Boolean = false,
    val rotationSpeedHz: Float = 0.15f,
    val depth: Float = 0.85f,
)

data class MochyLoudnessRuntimeParams(
    val enabled: Boolean = false,
    val boostDb: Float = 3.5f,
    val compression: Float = 0.30f,
    val normalize: Boolean = true,
    val trackBoostDb: Float = 0f,
    val trackLinearGain: Float = 1f,
)

/**
 * RBJ Audio EQ Cookbook biquads shared by both the real-time audio thread and the
 * Equalizer response curve graph, ensuring the UI plots the exact transfer function
 * heard in playback. Coefficients are normalized (a0 = 1), packed as [b0, b1, b2, a1, a2].
 */
object MochyBiquad {

    const val STRIDE = 5
    const val MAX_GAIN_DB = 12.0

    fun coefficients(band: MochyEqBand, sampleRate: Int, out: DoubleArray, offset: Int = 0) =
        coefficients(band.filterType, band.frequency, band.gain, band.q, sampleRate, out, offset)

    fun coefficients(
        type: MochyFilterType,
        frequency: Double,
        gainDb: Double,
        quality: Double,
        sampleRate: Int,
        out: DoubleArray,
        offset: Int = 0,
    ) {
        val nyquistSafe = frequency.coerceIn(10.0, sampleRate * 0.49)
        val omega = 2.0 * PI * nyquistSafe / sampleRate
        val sinW = sin(omega)
        val cosW = cos(omega)
        val q = quality.coerceIn(0.05, 30.0)
        val alpha = sinW / (2.0 * q)
        val a = 10.0.pow(gainDb / 40.0)

        val b0: Double
        val b1: Double
        val b2: Double
        val a0: Double
        val a1: Double
        val a2: Double
        when (type) {
            MochyFilterType.PK -> {
                b0 = 1.0 + alpha * a
                b1 = -2.0 * cosW
                b2 = 1.0 - alpha * a
                a0 = 1.0 + alpha / a
                a1 = -2.0 * cosW
                a2 = 1.0 - alpha / a
            }
            MochyFilterType.LSC -> {
                val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
                b0 = a * ((a + 1.0) - (a - 1.0) * cosW + twoSqrtAAlpha)
                b1 = 2.0 * a * ((a - 1.0) - (a + 1.0) * cosW)
                b2 = a * ((a + 1.0) - (a - 1.0) * cosW - twoSqrtAAlpha)
                a0 = (a + 1.0) + (a - 1.0) * cosW + twoSqrtAAlpha
                a1 = -2.0 * ((a - 1.0) + (a + 1.0) * cosW)
                a2 = (a + 1.0) + (a - 1.0) * cosW - twoSqrtAAlpha
            }
            MochyFilterType.HSC -> {
                val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
                b0 = a * ((a + 1.0) + (a - 1.0) * cosW + twoSqrtAAlpha)
                b1 = -2.0 * a * ((a - 1.0) + (a + 1.0) * cosW)
                b2 = a * ((a + 1.0) + (a - 1.0) * cosW - twoSqrtAAlpha)
                a0 = (a + 1.0) - (a - 1.0) * cosW + twoSqrtAAlpha
                a1 = 2.0 * ((a - 1.0) - (a + 1.0) * cosW)
                a2 = (a + 1.0) - (a - 1.0) * cosW - twoSqrtAAlpha
            }
            MochyFilterType.LPQ -> {
                b0 = (1.0 - cosW) / 2.0
                b1 = 1.0 - cosW
                b2 = (1.0 - cosW) / 2.0
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW
                a2 = 1.0 - alpha
            }
            MochyFilterType.HPQ -> {
                b0 = (1.0 + cosW) / 2.0
                b1 = -(1.0 + cosW)
                b2 = (1.0 + cosW) / 2.0
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW
                a2 = 1.0 - alpha
            }
        }
        out[offset] = b0 / a0
        out[offset + 1] = b1 / a0
        out[offset + 2] = b2 / a0
        out[offset + 3] = a1 / a0
        out[offset + 4] = a2 / a0
    }

    /** Exact magnitude in dB at [frequency] for packed coefficients at [offset]. */
    fun magnitudeDb(c: DoubleArray, offset: Int, frequency: Double, sampleRate: Int): Double {
        val w = 2.0 * PI * frequency / sampleRate
        return magnitudeDb(c, offset, cos(w), cos(2.0 * w))
    }

    /** Fast magnitude in dB using precomputed cos(w) and cos(2w) for multi-band curve plotting. */
    fun magnitudeDb(c: DoubleArray, offset: Int, cos1: Double, cos2: Double): Double {
        val b0 = c[offset]
        val b1 = c[offset + 1]
        val b2 = c[offset + 2]
        val a1 = c[offset + 3]
        val a2 = c[offset + 4]
        val num = b0 * b0 + b1 * b1 + b2 * b2 + 2.0 * (b0 * b1 + b1 * b2) * cos1 + 2.0 * b0 * b2 * cos2
        val den = 1.0 + a1 * a1 + a2 * a2 + 2.0 * (a1 + a1 * a2) * cos1 + 2.0 * a2 * cos2
        return 10.0 * log10(max(num, 1e-20) / max(den, 1e-20))
    }

    /** Whether a band alters audio output (0 dB peak/shelf is identity). */
    fun isAudible(band: MochyEqBand): Boolean = band.enabled && when (band.filterType) {
        MochyFilterType.LPQ, MochyFilterType.HPQ -> true
        else -> abs(band.gain) >= 0.05
    }
}

/**
 * Evaluates the combined dB magnitude curve of a list of [MochyEqBand]s over log-spaced frequencies.
 * Precomputes cos(w) and cos(2w) once for zero-allocation UI curve rendering & auto-preamp math.
 */
class MochyResponseCurve(val frequencies: DoubleArray, private val sampleRate: Int = 48_000) {
    private val cos1 = DoubleArray(frequencies.size) { cos(2.0 * PI * frequencies[it] / sampleRate) }
    private val cos2 = DoubleArray(frequencies.size) { cos(4.0 * PI * frequencies[it] / sampleRate) }
    private val scratch = DoubleArray(MochyBiquad.STRIDE)

    fun accumulate(band: MochyEqBand, into: DoubleArray) {
        if (!MochyBiquad.isAudible(band)) return
        MochyBiquad.coefficients(band, sampleRate, scratch)
        for (i in frequencies.indices) {
            into[i] += MochyBiquad.magnitudeDb(scratch, 0, cos1[i], cos2[i])
        }
    }

    fun response(
        bands: List<MochyEqBand>,
        into: DoubleArray = DoubleArray(frequencies.size),
    ): DoubleArray {
        into.fill(0.0)
        for (i in bands.indices) {
            accumulate(bands[i], into)
        }
        return into
    }

    companion object {
        fun logSpaced(count: Int, from: Double = 20.0, to: Double = 20_000.0): DoubleArray {
            if (count <= 1) return doubleArrayOf(from)
            val lo = log10(from)
            val hi = log10(to)
            return DoubleArray(count) { 10.0.pow(lo + (hi - lo) * it / (count - 1)) }
        }
    }
}

// ============================================================================
// Transparent 5ms Lookahead Peak Limiter
// ============================================================================

/**
 * Transparent 5ms lookahead stereo/multichannel peak limiter with 25ms hold (longer than a 40 Hz
 * bass cycle to prevent intermodulation buzz) and fast 16-bit PCM block passthrough when resting.
 */
class MochyPeakLimiter {

    var latencyFrames = 0
        private set

    private var channels = 0
    private var window = 0
    private var holdFrames = 0
    private var releaseStep = 0.0

    private var delay = DoubleArray(0)
    private var delayPos = 0

    // Identical delay line in raw 16-bit PCM for zero-math block copy while resting
    private var pcmDelay = ByteArray(0)
    private var inPcm = false

    // Monotonic queue of minimum required gain within the lookahead window
    private var minGain = DoubleArray(0)
    private var minFrame = LongArray(0)
    private var minHead = 0
    private var minSize = 0

    // Moving average of window gains to transform instant dips into click-free ramps
    private var held = DoubleArray(0)
    private var heldPos = 0
    private var heldSum = 0.0
    private var heldOnes = 0

    private var envelope = 1.0
    private var holdLeft = 0
    private var frame = 0L

    fun configure(sampleRate: Int, channels: Int) {
        this.channels = channels
        latencyFrames = (sampleRate * LOOKAHEAD_SECONDS).toInt().coerceAtLeast(1)
        window = latencyFrames + 1
        holdFrames = (sampleRate * HOLD_SECONDS).toInt()
        releaseStep = 1.0 - exp(-1.0 / (RELEASE_SECONDS * sampleRate))
        delay = DoubleArray(latencyFrames * channels)
        pcmDelay = ByteArray(latencyFrames * channels * 2)
        minGain = DoubleArray(window)
        minFrame = LongArray(window)
        held = DoubleArray(window)
        reset()
    }

    fun reset() {
        delay.fill(0.0)
        delayPos = 0
        inPcm = false
        minHead = 0
        minSize = 0
        held.fill(1.0)
        heldPos = 0
        heldSum = window.toDouble()
        heldOnes = window
        envelope = 1.0
        holdLeft = 0
        frame = 0
    }

    val isResting: Boolean get() = envelope == 1.0 && heldOnes == window

    /** Limits the first [frames] frames of [buffer] in-place; output is delayed by [latencyFrames]. */
    fun process(buffer: DoubleArray, frames: Int) {
        if (channels == 0) return
        if (inPcm) pcmToDoubles()
        if (envelope == 1.0 && heldOnes == window && peak(buffer, frames) <= CEILING) {
            delayOnly(buffer, frames)
            return
        }
        var i = 0
        for (f in 0 until frames) {
            var peak = 0.0
            for (c in 0 until channels) peak = max(peak, abs(buffer[i + c]))
            val needed = if (peak > CEILING) CEILING / peak else 1.0
            if (needed < 1.0) holdLeft = holdFrames else if (holdLeft > 0) holdLeft--
            val recovered = envelope + (1.0 - envelope) * releaseStep
            val resting = when {
                holdLeft > 0 -> envelope
                recovered > 1.0 - SETTLED -> 1.0
                else -> recovered
            }
            envelope = minOf(needed, resting)

            val gain = smooth(lowestInWindow(envelope))
            for (c in 0 until channels) {
                val d = delayPos + c
                val late = delay[d]
                delay[d] = buffer[i + c]
                buffer[i + c] = late * gain
            }
            delayPos += channels
            if (delayPos == delay.size) delayPos = 0
            i += channels
            frame++
        }
    }

    private fun peak(buffer: DoubleArray, frames: Int): Double {
        var peak = 0.0
        for (i in 0 until frames * channels) peak = max(peak, abs(buffer[i]))
        return peak
    }

    private fun delayOnly(buffer: DoubleArray, frames: Int) {
        var i = 0
        for (f in 0 until frames) {
            for (c in 0 until channels) {
                val d = delayPos + c
                val late = delay[d]
                delay[d] = buffer[i]
                buffer[i] = late
                i++
            }
            delayPos += channels
            if (delayPos == delay.size) delayPos = 0
        }
        frame += frames
        minSize = 0
    }

    /** Fast block-copy 16-bit PCM delay when EQ is flat and limiter is resting. */
    fun delayPcm(input: ByteBuffer, out: ByteBuffer) {
        if (!inPcm) doublesToPcm()
        val frameBytes = (2 * channels).coerceAtLeast(2)
        val bytes = (input.remaining() / frameBytes) * frameBytes
        if (bytes <= 0) {
            input.position(input.limit())
            return
        }
        val heldBytes = pcmDelay.size
        if (bytes >= heldBytes) {
            out.put(pcmDelay)
            val end = input.limit()
            input.limit(input.position() + bytes - heldBytes)
            out.put(input)
            input.limit(end)
            input.get(pcmDelay)
        } else {
            out.put(pcmDelay, 0, bytes)
            System.arraycopy(pcmDelay, bytes, pcmDelay, 0, heldBytes - bytes)
            input.get(pcmDelay, heldBytes - bytes, bytes)
        }
        frame += bytes / (2 * channels)
        minSize = 0
    }

    private fun doublesToPcm() {
        val pcm = ByteBuffer.wrap(pcmDelay).order(ByteOrder.nativeOrder())
        for (k in delay.indices) {
            var d = delayPos + k
            if (d >= delay.size) d -= delay.size
            pcm.putShort(toPcm16(delay[d]))
        }
        inPcm = true
    }

    private fun pcmToDoubles() {
        val pcm = ByteBuffer.wrap(pcmDelay).order(ByteOrder.nativeOrder())
        for (k in delay.indices) delay[k] = pcm.getShort() / 32768.0
        delayPos = 0
        inPcm = false
    }

    private fun lowestInWindow(value: Double): Double {
        while (minSize > 0 && minFrame[minHead] <= frame - window) {
            minHead = if (minHead + 1 == window) 0 else minHead + 1
            minSize--
        }
        while (minSize > 0) {
            var back = minHead + minSize - 1
            if (back >= window) back -= window
            if (minGain[back] < value) break
            minSize--
        }
        var slot = minHead + minSize
        if (slot >= window) slot -= window
        minGain[slot] = value
        minFrame[slot] = frame
        minSize++
        return minGain[minHead]
    }

    private fun smooth(gain: Double): Double {
        val oldest = held[heldPos]
        if (oldest == 1.0) heldOnes--
        if (gain == 1.0) heldOnes++
        heldSum += gain - oldest
        held[heldPos] = gain
        heldPos = if (heldPos + 1 == window) 0 else heldPos + 1
        if (heldOnes == window) {
            heldSum = window.toDouble()
            return 1.0
        }
        return heldSum / window
    }

    companion object {
        private const val LOOKAHEAD_SECONDS = 0.005
        private const val HOLD_SECONDS = 0.025
        private const val RELEASE_SECONDS = 0.15
        private const val CEILING = 1.0
        private const val SETTLED = 1e-6
        private const val BOOST_ROOM_DB = 4.0

        /** Headroom the limiter transparently absorbs without sounding squashed at [frequency] Hz. */
        fun boostRoomDb(frequency: Double): Double =
            BOOST_ROOM_DB + 3.0 * max(0.0, log2(frequency / 1000.0))
    }
}

// ============================================================================
// Lock-Free Audio Tap & Real-Time 2048-Point Radix-2 FFT Spectrum Analyzer
// ============================================================================

/**
 * Lock-free mono ring buffer tapped directly from the Media3 DSP output.
 * Zero RECORD_AUDIO permission required and zero CPU overhead when no UI visualizer is observing.
 */
object MochyAudioTap {

    private const val RING_SIZE = 1 shl 15
    private const val MASK = RING_SIZE - 1
    private const val PLAYBACK_LAG_SECONDS = 0.2

    private val ring = FloatArray(RING_SIZE)

    @Volatile
    private var writeIndex = 0L

    @Volatile
    var sampleRate = 44_100
        private set

    @Volatile
    private var owner = 0

    @Volatile
    private var lastWriteNanos = 0L

    @Volatile
    var listeners = 0
        private set

    fun listen() {
        synchronized(this) { listeners++ }
    }

    fun stopListening() {
        synchronized(this) { listeners = max(0, listeners - 1) }
    }

    val wanted: Boolean get() = listeners > 0

    val isLive: Boolean get() = System.nanoTime() - lastWriteNanos < 400_000_000L

    /** Audio thread entry point: folds interleaved samples into the mono ring buffer. */
    fun write(writer: Int, samples: DoubleArray, frames: Int, channels: Int, rate: Int) {
        if (frames <= 0 || channels <= 0) return
        val now = System.nanoTime()
        if (owner != writer) {
            if (now - lastWriteNanos < 300_000_000L) return
            owner = writer
        }
        lastWriteNanos = now
        sampleRate = rate
        var w = writeIndex
        var i = 0
        val inv = 1.0 / channels
        repeat(frames) {
            var sum = 0.0
            for (c in 0 until channels) sum += samples[i + c]
            ring[(w and MASK.toLong()).toInt()] = (sum * inv).toFloat()
            w++
            i += channels
        }
        writeIndex = w
    }

    /** Copies the newest [count] lag-compensated samples into [into], oldest first. */
    fun read(into: FloatArray, count: Int = into.size): Boolean {
        val safeCount = count.coerceIn(0, into.size)
        if (safeCount == 0 || !isLive) return false
        val lag = (sampleRate * PLAYBACK_LAG_SECONDS).toLong()
        val end = writeIndex - lag
        if (end < safeCount) return false
        var r = end - safeCount
        for (i in 0 until safeCount) {
            into[i] = ring[(r and MASK.toLong()).toInt()]
            r++
        }
        return true
    }

    /** Returns instantaneous RMS level (0..1) of the most recently heard samples. */
    fun level(scratch: FloatArray): Float {
        if (scratch.isEmpty() || !read(scratch)) return 0f
        var sum = 0.0
        for (v in scratch) sum += v * v
        return sqrt(sum / scratch.size).toFloat().coerceIn(0f, 1f)
    }
}

/**
 * Computes a smoothed log-frequency spectrum (dB) on the UI frame clock using a
 * zero-allocation 2048-point Hann-windowed radix-2 Cooley-Tukey FFT.
 */
class MochySpectrumAnalyzer(private val bands: DoubleArray) {
    private val size = 2048
    private val samples = FloatArray(size)
    private val re = DoubleArray(size)
    private val im = DoubleArray(size)
    private val window = DoubleArray(size) { 0.5 - 0.5 * cos(2.0 * PI * it / (size - 1)) }
    val levels = FloatArray(bands.size) { -90f }

    /** Updates [levels] in dB; returns false and decays smoothly when audio is silent/idle. */
    fun update(): Boolean {
        if (bands.isEmpty()) return false
        val live = MochyAudioTap.read(samples)
        if (!live) {
            for (i in levels.indices) levels[i] = max(-90f, levels[i] - 2.5f)
            return false
        }
        for (i in 0 until size) {
            re[i] = samples[i] * window[i]
            im[i] = 0.0
        }
        fft(re, im)
        val rate = MochyAudioTap.sampleRate.toDouble()
        val binHz = rate / size
        val norm = 2.0 / (size * 0.5)
        for (b in bands.indices) {
            val lo = if (b == 0) bands[0] / 1.12 else sqrt(bands[b - 1] * bands[b])
            val hi = if (b == bands.lastIndex) bands[b] * 1.12 else sqrt(bands[b] * bands[b + 1])
            var from = (lo / binHz).toInt().coerceIn(1, size / 2 - 1)
            val to = (hi / binHz).toInt().coerceIn(from, size / 2 - 1)
            var peak = 0.0
            while (from <= to) {
                val m = sqrt(re[from] * re[from] + im[from] * im[from]) * norm
                if (m > peak) peak = m
                from++
            }
            val db = (20.0 * log10(max(peak, 1e-6))).toFloat()
            levels[b] = if (db > levels[b]) {
                levels[b] + (db - levels[b]) * 0.6f
            } else {
                max(db, levels[b] - 1.6f)
            }
        }
        return true
    }

    private fun fft(re: DoubleArray, im: DoubleArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = re[i]
                re[i] = re[j]
                re[j] = tr
                val ti = im[i]
                im[i] = im[j]
                im[j] = ti
            }
        }
        var len = 2
        while (len <= n) {
            val ang = -2.0 * PI / len
            val wr = cos(ang)
            val wi = sin(ang)
            var i = 0
            while (i < n) {
                var cr = 1.0
                var ci = 0.0
                val half = len / 2
                for (k in 0 until half) {
                    val ur = re[i + k]
                    val ui = im[i + k]
                    val vr = re[i + k + half] * cr - im[i + k + half] * ci
                    val vi = re[i + k + half] * ci + im[i + k + half] * cr
                    re[i + k] = ur + vr
                    im[i + k] = ui + vi
                    re[i + k + half] = ur - vr
                    im[i + k + half] = ui - vi
                    val nr = cr * wr - ci * wi
                    ci = cr * wi + ci * wr
                    cr = nr
                }
                i += len
            }
            len = len shl 1
        }
    }
}

// ============================================================================
// Stage 1: 64-Bit Parametric Equalizer + Peak Limiter + Live Spectrum Tap
// ============================================================================

/**
 * 64-bit floating-point RBJ biquad cascade over 16-bit PCM (1..8 channels) with 30ms click-free
 * crossfading between EQ profiles, transparent 5ms lookahead peak limiting, and live spectrum tap.
 */
@UnstableApi
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class MochyParametricEqProcessor : AudioProcessor {

    private var pendingFormat = AudioProcessor.AudioFormat.NOT_SET
    private var sampleRate = 0
    private var channels = 0

    @Volatile
    private var design: MochyParametricEq? = null

    @Volatile
    private var designVersion = 0
    private var builtVersion = -1

    private var bank: FilterBank? = null
    private var fadingFrom: FilterBank? = null
    private var fading = false
    private var fadePos = 0
    private var fadeLength = 0
    private var snapNextDesign = true

    private var work = DoubleArray(0)
    private var fadeWork = DoubleArray(0)
    private var pcm = ShortArray(0)
    private val limiter = MochyPeakLimiter()

    private var buffer: ByteBuffer = EMPTY_BUFFER
    private var outputBuffer: ByteBuffer = EMPTY_BUFFER
    private var inputEnded = false
    private var tailPending = false
    private val tapId = System.identityHashCode(this)

    fun applyProfile(parametricEq: MochyParametricEq) {
        design = parametricEq
        designVersion++
    }

    fun disable() {
        design = null
        designVersion++
    }

    fun isEnabled(): Boolean = design != null

    override fun configure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount !in 1..8) {
            pendingFormat = AudioProcessor.AudioFormat.NOT_SET
            return AudioProcessor.AudioFormat.NOT_SET
        }
        pendingFormat = inputAudioFormat
        return inputAudioFormat
    }

    override fun isActive(): Boolean = pendingFormat != AudioProcessor.AudioFormat.NOT_SET

    override fun queueInput(inputBuffer: ByteBuffer) {
        val bytes = inputBuffer.remaining()
        if (bytes == 0) {
            if (tailPending) drainTail()
            return
        }
        if (channels == 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }
        syncDesign()
        if (bank == null && !fading && limiter.isResting && !MochyAudioTap.wanted) {
            limiter.delayPcm(inputBuffer, replaceOutputBuffer(bytes))
            outputBuffer.flip()
            return
        }
        val frames = bytes / (2 * channels)
        if (frames <= 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }
        val count = frames * channels
        ensureWork(count)
        val scale = 1.0 / 32768.0
        inputBuffer.order(ByteOrder.nativeOrder())
        inputBuffer.asShortBuffer().get(pcm, 0, count)
        inputBuffer.position(inputBuffer.position() + count * 2)
        for (i in 0 until count) work[i] = pcm[i] * scale
        render(frames, replaceOutputBuffer(count * 2))
    }

    private fun render(frames: Int, out: ByteBuffer) {
        syncDesign()
        val count = frames * channels
        if (fading) {
            System.arraycopy(work, 0, fadeWork, 0, count)
            fadingFrom?.process(fadeWork, frames)
        }
        bank?.process(work, frames)
        if (fading) mixFade(frames)
        limiter.process(work, frames)

        if (MochyAudioTap.wanted) {
            MochyAudioTap.write(tapId, work, frames, channels, sampleRate)
        }

        for (i in 0 until count) pcm[i] = toPcm16(work[i])
        out.asShortBuffer().put(pcm, 0, count)
        out.position(out.position() + count * 2)
        out.flip()
    }

    private fun drainTail() {
        tailPending = false
        val frames = limiter.latencyFrames
        val count = frames * channels
        ensureWork(count)
        work.fill(0.0, 0, count)
        render(frames, replaceOutputBuffer(count * 2))
    }

    private fun ensureWork(count: Int) {
        if (work.size >= count) return
        work = DoubleArray(count)
        fadeWork = DoubleArray(count)
        pcm = ShortArray(count)
    }

    private fun mixFade(frames: Int) {
        var i = 0
        val length = fadeLength.toDouble()
        for (f in 0 until frames) {
            val g = if (fadePos >= fadeLength) 1.0 else fadePos / length
            for (c in 0 until channels) {
                work[i] = fadeWork[i] + (work[i] - fadeWork[i]) * g
                i++
            }
            if (fadePos < fadeLength) fadePos++
        }
        if (fadePos >= fadeLength) {
            fading = false
            fadingFrom = null
        }
    }

    private fun syncDesign() {
        val version = designVersion
        if (version == builtVersion) return
        builtVersion = version
        val next = design?.let { FilterBank.build(it, sampleRate, channels) }
        next?.adoptState(bank)
        if (snapNextDesign) {
            snapNextDesign = false
            bank = next
            fading = false
            fadingFrom = null
            return
        }
        if (bank == null && next == null) return
        fadingFrom = bank
        fading = true
        fadePos = 0
        fadeLength = (sampleRate * FADE_SECONDS).toInt().coerceAtLeast(1)
        bank = next
    }

    private fun replaceOutputBuffer(size: Int): ByteBuffer {
        if (buffer.capacity() < size) {
            buffer = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder())
        } else {
            buffer.clear()
        }
        outputBuffer = buffer
        return buffer
    }

    override fun queueEndOfStream() {
        if (inputEnded) return
        inputEnded = true
        tailPending = channels > 0
    }

    override fun getOutput(): ByteBuffer {
        val out = outputBuffer
        outputBuffer = EMPTY_BUFFER
        return out
    }

    override fun isEnded(): Boolean = inputEnded && !tailPending && outputBuffer === EMPTY_BUFFER

    override fun flush() {
        outputBuffer = EMPTY_BUFFER
        inputEnded = false
        tailPending = false
        val format = pendingFormat
        if (format != AudioProcessor.AudioFormat.NOT_SET &&
            (format.sampleRate != sampleRate || format.channelCount != channels)
        ) {
            sampleRate = format.sampleRate
            channels = format.channelCount
            bank = null
            builtVersion = -1
            limiter.configure(sampleRate, channels)
        }
        bank?.reset()
        limiter.reset()
        fading = false
        fadingFrom = null
        if (bank == null) snapNextDesign = true
    }

    override fun reset() {
        flush()
        pendingFormat = AudioProcessor.AudioFormat.NOT_SET
        sampleRate = 0
        channels = 0
        bank = null
        builtVersion = -1
        snapNextDesign = true
    }

    private class FilterBank(
        private val count: Int,
        private val channels: Int,
        private val coefficients: DoubleArray,
        private val gain: Double,
    ) {
        private val state = DoubleArray(count * channels * 4)

        fun process(buffer: DoubleArray, frames: Int) {
            for (k in 0 until count) {
                val o = k * MochyBiquad.STRIDE
                val b0 = coefficients[o]
                val b1 = coefficients[o + 1]
                val b2 = coefficients[o + 2]
                val a1 = coefficients[o + 3]
                val a2 = coefficients[o + 4]
                for (c in 0 until channels) {
                    val s = (k * channels + c) * 4
                    var x1 = state[s]
                    var x2 = state[s + 1]
                    var y1 = state[s + 2]
                    var y2 = state[s + 3]
                    var i = c
                    for (f in 0 until frames) {
                        val x = buffer[i]
                        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
                        x2 = x1
                        x1 = x
                        y2 = y1
                        y1 = y
                        buffer[i] = y
                        i += channels
                    }
                    state[s] = x1
                    state[s + 1] = x2
                    state[s + 2] = y1
                    state[s + 3] = y2
                }
            }
            if (gain != 1.0) {
                for (i in 0 until frames * channels) buffer[i] *= gain
            }
        }

        fun adoptState(previous: FilterBank?) {
            if (previous == null || previous.channels != channels) return
            val shared = minOf(count, previous.count) * channels * 4
            System.arraycopy(previous.state, 0, state, 0, shared)
        }

        fun reset() = state.fill(0.0)

        companion object {
            fun build(eq: MochyParametricEq, sampleRate: Int, channels: Int): FilterBank? {
                if (sampleRate <= 0 || channels <= 0) return null
                val bands = eq.bands.filter { MochyBiquad.isAudible(it) && it.frequency < sampleRate / 2.0 }
                val gain = 10.0.pow(eq.preamp / 20.0)
                if (bands.isEmpty() && gain == 1.0) return null
                val coefficients = DoubleArray(bands.size * MochyBiquad.STRIDE)
                bands.forEachIndexed { index, band ->
                    MochyBiquad.coefficients(band, sampleRate, coefficients, index * MochyBiquad.STRIDE)
                }
                return FilterBank(bands.size, channels, coefficients, gain)
            }
        }
    }

    companion object {
        private const val FADE_SECONDS = 0.03
        private val EMPTY_BUFFER: ByteBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder())
    }
}

// ============================================================================
// Stage 2: Spatial Audio (BS2B Headphone Crossfeed + Virtual Speakers + Mono)
// ============================================================================

/**
 * Pure-Kotlin headphone spatializer: Bauer Stereophonic-to-Binaural (BS2B) crossfeed,
 * Brown & Duda spherical-head Virtual Speakers, surround-to-binaural fold-down, and Mono downmix.
 */
@UnstableApi
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class MochySpatialProcessor(
    private val paramsProvider: () -> MochySpatialRuntimeParams,
) : AudioProcessor {

    private var pendingFormat = AudioProcessor.AudioFormat.NOT_SET
    private var pendingSurround = false
    private var sampleRate = 0
    private var inChannels = 0
    private var surround = false
    internal val requiresDownmix: Boolean get() = surround

    private var buffer: ByteBuffer = EMPTY_BUFFER
    private var outputBuffer: ByteBuffer = EMPTY_BUFFER
    private var inPcm = ShortArray(0)
    private var outPcm = ShortArray(0)
    private var inputEnded = false

    private var amount = 0f
    private var monoAmount = 0f
    private var frame = FloatArray(0)
    private var crossfeed: Crossfeed? = null
    private var head: HeadRenderer? = null
    private var headAngle = Float.NaN

    override fun configure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        val params = paramsProvider()
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) return notSet()
        return when (inputAudioFormat.channelCount) {
            2 -> {
                pendingSurround = false
                pendingFormat = inputAudioFormat
                inputAudioFormat
            }
            in 3..8 -> if (params.surround) {
                pendingSurround = true
                pendingFormat = inputAudioFormat
                AudioProcessor.AudioFormat(inputAudioFormat.sampleRate, 2, C.ENCODING_PCM_16BIT)
            } else {
                notSet()
            }
            else -> notSet()
        }
    }

    private fun notSet(): AudioProcessor.AudioFormat {
        pendingFormat = AudioProcessor.AudioFormat.NOT_SET
        return AudioProcessor.AudioFormat.NOT_SET
    }

    override fun isActive(): Boolean = pendingFormat != AudioProcessor.AudioFormat.NOT_SET

    fun canBypass(): Boolean {
        if (surround || inChannels == 0) return false
        val params = paramsProvider()
        val target = if (params.enabled) params.amount.coerceIn(0f, 1f) else 0f
        return target == 0f && amount == 0f && !params.mono && monoAmount == 0f
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val bytes = inputBuffer.remaining()
        if (bytes == 0) return
        if (inChannels == 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }
        val frames = bytes / (2 * inChannels)
        val params = paramsProvider()
        val scale = 1f / 32768f

        if (surround) {
            val renderer = head ?: HeadRenderer(sampleRate, surroundAzimuths(inChannels)).also { head = it }
            val gain = surroundGain(inChannels)
            val mono = params.mono
            val inCount = frames * inChannels
            val outCount = frames * 2
            if (inPcm.size < inCount) inPcm = ShortArray(inCount)
            if (outPcm.size < outCount) outPcm = ShortArray(outCount)
            inputBuffer.order(ByteOrder.nativeOrder())
            inputBuffer.asShortBuffer().get(inPcm, 0, inCount)
            inputBuffer.position(inputBuffer.position() + inCount * 2)
            val out = replaceOutputBuffer(frames * 4)
            var inIdx = 0
            var outIdx = 0
            for (f in 0 until frames) {
                for (c in 0 until inChannels) frame[c] = inPcm[inIdx++] * scale
                renderer.render(frame)
                var l = renderer.left * gain
                var r = renderer.right * gain
                if (mono) {
                    val m = (l + r) * 0.5f
                    l = m
                    r = m
                }
                outPcm[outIdx++] = toSoftPcm(l)
                outPcm[outIdx++] = toSoftPcm(r)
            }
            out.asShortBuffer().put(outPcm, 0, outCount)
            out.position(outCount * 2)
            out.flip()
            return
        }

        val target = if (params.enabled) params.amount.coerceIn(0f, 1f) else 0f
        val monoTarget = if (params.mono) 1f else 0f
        val out = replaceOutputBuffer(bytes)
        if (target == 0f && amount == 0f && monoTarget == 0f && monoAmount == 0f) {
            out.put(inputBuffer)
            out.flip()
            return
        }
        val count = frames * 2
        if (inPcm.size < count) inPcm = ShortArray(count)
        inputBuffer.order(ByteOrder.nativeOrder())
        inputBuffer.asShortBuffer().get(inPcm, 0, count)
        inputBuffer.position(inputBuffer.position() + count * 2)
        val step = 1f / (sampleRate * TOGGLE_SECONDS)
        var idx = 0
        when (params.mode) {
            MochySpatialMode.CROSSFEED -> {
                val cf = crossfeed?.takeIf { it.matches(params.cutoffHz, params.feedDb) }
                    ?: Crossfeed(sampleRate, params.cutoffHz, params.feedDb, crossfeed).also { crossfeed = it }
                for (f in 0 until frames) {
                    var l = inPcm[idx] * scale
                    var r = inPcm[idx + 1] * scale
                    monoAmount = glide(monoAmount, monoTarget, step)
                    if (monoAmount > 0f) {
                        val m = (l + r) * 0.5f
                        l += (m - l) * monoAmount
                        r += (m - r) * monoAmount
                    }
                    amount = glide(amount, target, step)
                    cf.process(l, r)
                    inPcm[idx] = toSoftPcm(l + (cf.left - l) * amount)
                    inPcm[idx + 1] = toSoftPcm(r + (cf.right - r) * amount)
                    idx += 2
                }
            }
            MochySpatialMode.SPEAKERS -> {
                val angle = params.speakerAngle.coerceIn(5f, 90f)
                val renderer = head?.takeIf { headAngle == angle }
                    ?: HeadRenderer(sampleRate, floatArrayOf(-angle, angle)).also {
                        head = it
                        headAngle = angle
                    }
                for (f in 0 until frames) {
                    var l = inPcm[idx] * scale
                    var r = inPcm[idx + 1] * scale
                    monoAmount = glide(monoAmount, monoTarget, step)
                    if (monoAmount > 0f) {
                        val m = (l + r) * 0.5f
                        l += (m - l) * monoAmount
                        r += (m - r) * monoAmount
                    }
                    amount = glide(amount, target, step)
                    frame[0] = l
                    frame[1] = r
                    renderer.render(frame)
                    inPcm[idx] = toSoftPcm(l + (renderer.left * SPEAKER_GAIN - l) * amount)
                    inPcm[idx + 1] = toSoftPcm(r + (renderer.right * SPEAKER_GAIN - r) * amount)
                    idx += 2
                }
            }
        }
        out.asShortBuffer().put(inPcm, 0, count)
        out.position(count * 2)
        out.flip()
    }

    private fun glide(value: Float, target: Float, step: Float): Float =
        if (target > value) minOf(target, value + step) else maxOf(target, value - step)

    private fun replaceOutputBuffer(size: Int): ByteBuffer {
        if (buffer.capacity() < size) {
            buffer = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder())
        } else {
            buffer.clear()
        }
        outputBuffer = buffer
        return buffer
    }

    override fun queueEndOfStream() {
        inputEnded = true
    }

    override fun getOutput(): ByteBuffer {
        val out = outputBuffer
        outputBuffer = EMPTY_BUFFER
        return out
    }

    override fun isEnded(): Boolean = inputEnded && outputBuffer === EMPTY_BUFFER

    override fun flush() {
        outputBuffer = EMPTY_BUFFER
        inputEnded = false
        val format = pendingFormat
        if (format != AudioProcessor.AudioFormat.NOT_SET) {
            if (format.sampleRate != sampleRate || format.channelCount != inChannels || pendingSurround != surround) {
                sampleRate = format.sampleRate
                inChannels = format.channelCount
                surround = pendingSurround
                frame = FloatArray(inChannels)
                crossfeed = null
                head = null
                headAngle = Float.NaN
            }
        }
        crossfeed?.clear()
        head?.clear()
        val params = paramsProvider()
        amount = if (params.enabled) params.amount.coerceIn(0f, 1f) else 0f
        monoAmount = if (params.mono) 1f else 0f
    }

    override fun reset() {
        flush()
        pendingFormat = AudioProcessor.AudioFormat.NOT_SET
        sampleRate = 0
        inChannels = 0
        surround = false
    }

    private class Crossfeed(sampleRate: Int, private val cutoff: Float, private val feed: Float, previous: Crossfeed?) {
        private val a0Lo: Float
        private val b1Lo: Float
        private val a0Hi: Float
        private val a1Hi: Float
        private val b1Hi: Float
        private val gain: Float
        private var loL: Float = previous?.loL ?: 0f
        private var loR: Float = previous?.loR ?: 0f
        private var hiL: Float = previous?.hiL ?: 0f
        private var hiR: Float = previous?.hiR ?: 0f
        private var asisL: Float = previous?.asisL ?: 0f
        private var asisR: Float = previous?.asisR ?: 0f
        var left = 0f
            private set
        var right = 0f
            private set

        init {
            val fc = cutoff.coerceIn(300f, 2000f).toDouble()
            val fd = feed.coerceIn(1f, 15f).toDouble()
            val gbLo = fd * -5.0 / 6.0 - 3.0
            val gbHi = fd / 6.0 - 3.0
            val gLo = 10.0.pow(gbLo / 20.0)
            val gHi = 1.0 - 10.0.pow(gbHi / 20.0)
            val fcHi = fc * 2.0.pow((gbLo - 20.0 * log10(gHi)) / 12.0)
            val xLo = exp(-2.0 * PI * fc / sampleRate)
            b1Lo = xLo.toFloat()
            a0Lo = (gLo * (1.0 - xLo)).toFloat()
            val xHi = exp(-2.0 * PI * fcHi / sampleRate)
            b1Hi = xHi.toFloat()
            a0Hi = (1.0 - gHi * (1.0 - xHi)).toFloat()
            a1Hi = (-xHi).toFloat()
            gain = (1.0 / (1.0 - gHi + gLo)).toFloat()
        }

        fun matches(cutoff: Float, feed: Float) = this.cutoff == cutoff && this.feed == feed

        fun process(l: Float, r: Float) {
            loL = a0Lo * l + b1Lo * loL
            loR = a0Lo * r + b1Lo * loR
            hiL = a0Hi * l + a1Hi * asisL + b1Hi * hiL
            hiR = a0Hi * r + a1Hi * asisR + b1Hi * hiR
            asisL = l
            asisR = r
            left = (hiL + loR) * gain
            right = (hiR + loL) * gain
        }

        fun clear() {
            loL = 0f
            loR = 0f
            hiL = 0f
            hiR = 0f
            asisL = 0f
            asisR = 0f
        }
    }

    private class HeadRenderer(sampleRate: Int, private val azimuths: FloatArray) {
        private val n = azimuths.size
        private val line = Array(n) { FloatArray(DELAY_SIZE) }
        private var write = 0
        private val delay = FloatArray(n * 2)
        private val b0 = FloatArray(n * 2)
        private val b1 = FloatArray(n * 2)
        private val a1 = FloatArray(n * 2)
        private val x1 = FloatArray(n * 2)
        private val y1 = FloatArray(n * 2)
        private val weight = FloatArray(n)
        var left = 0f
            private set
        var right = 0f
            private set

        init {
            val w0 = SPEED_OF_SOUND / HEAD_RADIUS
            val k = 2.0 * sampleRate
            val raw = DoubleArray(n * 2)
            for (s in 0 until n) {
                val az = azimuths[s]
                weight[s] = when {
                    az.isNaN() -> 0.5f
                    abs(az) < 1f -> 0.71f
                    else -> 1f
                }
                for (ear in 0..1) {
                    val i = s * 2 + ear
                    if (az.isNaN()) {
                        val wc = 2.0 * PI * 120.0
                        val normLfe = wc + k
                        b0[i] = (wc / normLfe).toFloat()
                        b1[i] = (wc / normLfe).toFloat()
                        a1[i] = ((wc - k) / normLfe).toFloat()
                        continue
                    }
                    val earAz = if (ear == 0) -90.0 else 90.0
                    val theta = Math.toRadians(abs(wrap(az - earAz)))
                    val alpha = (1.0 + ALPHA_MIN / 2.0) + (1.0 - ALPHA_MIN / 2.0) * cos(theta / THETA_MIN * PI)
                    val norm = 2.0 * w0 + k
                    b0[i] = ((2.0 * w0 + alpha * k) / norm).toFloat()
                    b1[i] = ((2.0 * w0 - alpha * k) / norm).toFloat()
                    a1[i] = ((2.0 * w0 - k) / norm).toFloat()
                    raw[i] = if (theta < PI / 2.0) {
                        -HEAD_RADIUS / SPEED_OF_SOUND * cos(theta)
                    } else {
                        HEAD_RADIUS / SPEED_OF_SOUND * (theta - PI / 2.0)
                    }
                }
            }
            val earliest = raw.minOrNull() ?: 0.0
            for (i in 0 until n * 2) {
                val target = if (azimuths[i / 2].isNaN()) 0.0 else raw[i]
                delay[i] = ((target - earliest) * sampleRate).toFloat().coerceIn(0f, (DELAY_SIZE - 2).toFloat())
            }
        }

        fun render(frame: FloatArray) {
            var l = 0f
            var r = 0f
            for (s in 0 until n) {
                line[s][write] = frame[s]
                for (ear in 0..1) {
                    val i = s * 2 + ear
                    val d = delay[i]
                    val whole = d.toInt()
                    val frac = d - whole
                    var p0 = write - whole
                    if (p0 < 0) p0 += DELAY_SIZE
                    val p1 = if (p0 == 0) DELAY_SIZE - 1 else p0 - 1
                    val x = line[s][p0] + (line[s][p1] - line[s][p0]) * frac
                    val y = b0[i] * x + b1[i] * x1[i] - a1[i] * y1[i]
                    x1[i] = x
                    y1[i] = y
                    if (ear == 0) l += y * weight[s] else r += y * weight[s]
                }
            }
            write = if (write + 1 == DELAY_SIZE) 0 else write + 1
            left = l
            right = r
        }

        fun clear() {
            line.forEach { it.fill(0f) }
            x1.fill(0f)
            y1.fill(0f)
        }

        private fun wrap(deg: Double): Double {
            var d = deg % 360.0
            if (d > 180.0) d -= 360.0
            if (d < -180.0) d += 360.0
            return d
        }

        companion object {
            private const val DELAY_SIZE = 256
            private const val HEAD_RADIUS = 0.0875
            private const val SPEED_OF_SOUND = 343.0
            private const val ALPHA_MIN = 0.1
            private const val THETA_MIN = 150.0 * PI / 180.0
        }
    }

    companion object {
        private val EMPTY_BUFFER: ByteBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder())
        private const val TOGGLE_SECONDS = 0.15f
        private const val SPEAKER_GAIN = 0.6f
        private const val KNEE = 0.9f

        private fun surroundGain(channels: Int): Float = when {
            channels <= 4 -> 0.70f
            channels <= 6 -> 0.55f
            else -> 0.48f
        }

        private fun surroundAzimuths(channels: Int): FloatArray = when (channels) {
            3 -> floatArrayOf(-30f, 30f, 0f)
            4 -> floatArrayOf(-30f, 30f, -110f, 110f)
            5 -> floatArrayOf(-30f, 30f, 0f, -110f, 110f)
            6 -> floatArrayOf(-30f, 30f, 0f, Float.NaN, -110f, 110f)
            7 -> floatArrayOf(-30f, 30f, 0f, Float.NaN, 180f, -90f, 90f)
            else -> floatArrayOf(-30f, 30f, 0f, Float.NaN, -150f, 150f, -90f, 90f)
        }

        private fun toSoftPcm(sample: Float): Short {
            val a = abs(sample)
            val shaped = if (a <= KNEE) sample else {
                (KNEE + (1f - KNEE) * tanh((a - KNEE) / (1f - KNEE))) * if (sample < 0f) -1f else 1f
            }
            return (shaped * 32767f).roundToInt().coerceIn(-32768, 32767).toShort()
        }
    }
}

// ============================================================================
// Stage 3: Pure-Kotlin Jezar Freeverb Room Acoustics
// ============================================================================

/**
 * Jezar Freeverb stereo room acoustics (8 damped combs -> 4 allpasses per side, stereo spread 23)
 * with pre-delay, input low-cut filter (keeps bass punch dry), smooth per-buffer gain gliding,
 * soft-knee output saturation, and zero-copy bypass when off.
 */
@UnstableApi
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class MochyReverbProcessor(
    private val paramsProvider: () -> MochyReverbRuntimeParams,
) : AudioProcessor {

    private var pendingFormat = AudioProcessor.AudioFormat.NOT_SET
    private var sampleRate = 0
    private var channels = 0

    private var buffer: ByteBuffer = EMPTY_BUFFER
    private var outputBuffer: ByteBuffer = EMPTY_BUFFER
    private var pcm = ShortArray(0)
    private var inputEnded = false

    private var combsL: Array<Comb> = emptyArray()
    private var combsR: Array<Comb> = emptyArray()
    private var allpassL: Array<Allpass> = emptyArray()
    private var allpassR: Array<Allpass> = emptyArray()
    private var preDelay = FloatArray(1)
    private var preDelayIndex = 0
    private var lowCutState = 0f
    private var lowCutInput = 0f

    private var amount = 0f
    private var wet1 = 0f
    private var wet2 = 0f
    private var dryGain = 1f
    private var mix = 0f
    private var roomEmpty = true

    override fun configure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount !in 1..2) {
            pendingFormat = AudioProcessor.AudioFormat.NOT_SET
            return AudioProcessor.AudioFormat.NOT_SET
        }
        pendingFormat = inputAudioFormat
        return inputAudioFormat
    }

    override fun isActive(): Boolean = pendingFormat != AudioProcessor.AudioFormat.NOT_SET

    fun canBypass(): Boolean {
        if (channels == 0 || paramsProvider().enabled || amount != 0f) return false
        if (!roomEmpty) clearRoom()
        return true
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val bytes = inputBuffer.remaining()
        if (bytes == 0) return
        if (channels == 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }
        val params = paramsProvider()
        val target = if (params.enabled) 1f else 0f
        val out = replaceOutputBuffer(bytes)
        if (target == 0f && amount == 0f) {
            if (!roomEmpty) clearRoom()
            out.put(inputBuffer)
            out.flip()
            return
        }
        roomEmpty = false
        val frames = bytes / (2 * channels)
        if (frames <= 0) {
            inputBuffer.position(inputBuffer.limit())
            out.flip()
            return
        }
        val count = frames * channels
        if (pcm.size < count) pcm = ShortArray(count)
        inputBuffer.order(ByteOrder.nativeOrder())
        inputBuffer.asShortBuffer().get(pcm, 0, count)
        inputBuffer.position(inputBuffer.position() + count * 2)

        val feedback = params.roomSize.coerceIn(0f, 1f) * SCALE_ROOM + OFFSET_ROOM
        val damp = params.damping.coerceIn(0f, 1f) * SCALE_DAMP
        for (c in combsL) c.set(feedback, damp)
        for (c in combsR) c.set(feedback, damp)
        val delayFrames = (params.preDelayMs.coerceIn(0f, MAX_PRE_DELAY_MS) / 1000f * sampleRate)
            .roundToInt()
            .coerceIn(0, preDelay.size - 1)
        val lowCut = exp(-2.0 * PI * params.lowCutHz.coerceIn(10f, 2000f) / sampleRate).toFloat()

        val width = params.width.coerceIn(0f, 1f)
        val wetLevel = params.wet.coerceIn(0f, 1f) * SCALE_WET
        val targetWet1 = wetLevel * (width / 2f + 0.5f)
        val targetWet2 = wetLevel * ((1f - width) / 2f)
        val targetDry = params.dry.coerceIn(0f, 1f)
        val targetMix = params.mix.coerceIn(0f, 1f)

        val step = 1f / frames
        val toggleStep = 1f / (sampleRate * TOGGLE_SECONDS)
        val dWet1 = (targetWet1 - wet1) * step
        val dWet2 = (targetWet2 - wet2) * step
        val dDry = (targetDry - dryGain) * step
        val dMix = (targetMix - mix) * step

        val scale = 1f / 32768f
        var idx = 0
        for (f in 0 until frames) {
            val inL = pcm[idx] * scale
            val inR = if (channels == 2) pcm[idx + 1] * scale else inL

            amount = if (target > amount) minOf(target, amount + toggleStep) else maxOf(target, amount - toggleStep)
            wet1 += dWet1
            wet2 += dWet2
            dryGain += dDry
            mix += dMix

            val send = (inL + inR) * FIXED_GAIN
            preDelay[preDelayIndex] = send
            var read = preDelayIndex - delayFrames
            if (read < 0) read += preDelay.size
            preDelayIndex = if (preDelayIndex + 1 == preDelay.size) 0 else preDelayIndex + 1
            val delayed = preDelay[read]
            lowCutState = lowCut * (lowCutState + delayed - lowCutInput)
            lowCutInput = delayed
            val input = lowCutState + ANTI_DENORMAL

            var accL = 0f
            var accR = 0f
            for (c in combsL) accL += c.process(input)
            for (a in allpassL) accL = a.process(accL)
            if (channels == 2) {
                for (c in combsR) accR += c.process(input)
                for (a in allpassR) accR = a.process(accR)
            }

            val g = amount * mix
            if (channels == 2) {
                val roomL = accL * wet1 + accR * wet2 + inL * dryGain
                val roomR = accR * wet1 + accL * wet2 + inR * dryGain
                pcm[idx] = toSoftPcm(inL + (roomL - inL) * g)
                pcm[idx + 1] = toSoftPcm(inR + (roomR - inR) * g)
                idx += 2
            } else {
                val room = accL * (wet1 + wet2) + inL * dryGain
                pcm[idx] = toSoftPcm(inL + (room - inL) * g)
                idx++
            }
        }
        wet1 = targetWet1
        wet2 = targetWet2
        dryGain = targetDry
        mix = targetMix
        out.asShortBuffer().put(pcm, 0, count)
        out.position(count * 2)
        out.flip()
    }

    private fun clearRoom() {
        combsL.forEach { it.clear() }
        combsR.forEach { it.clear() }
        allpassL.forEach { it.clear() }
        allpassR.forEach { it.clear() }
        preDelay.fill(0f)
        lowCutState = 0f
        lowCutInput = 0f
        roomEmpty = true
    }

    private fun build(rate: Int) {
        val k = rate / 44_100f
        combsL = Array(COMB_TUNING.size) { Comb((COMB_TUNING[it] * k).roundToInt()) }
        combsR = Array(COMB_TUNING.size) { Comb(((COMB_TUNING[it] + STEREO_SPREAD) * k).roundToInt()) }
        allpassL = Array(ALLPASS_TUNING.size) { Allpass((ALLPASS_TUNING[it] * k).roundToInt()) }
        allpassR = Array(ALLPASS_TUNING.size) { Allpass(((ALLPASS_TUNING[it] + STEREO_SPREAD) * k).roundToInt()) }
        preDelay = FloatArray((rate * MAX_PRE_DELAY_MS / 1000f).roundToInt() + 2)
        preDelayIndex = 0
        roomEmpty = false
        clearRoom()
    }

    private fun replaceOutputBuffer(size: Int): ByteBuffer {
        if (buffer.capacity() < size) {
            buffer = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder())
        } else {
            buffer.clear()
        }
        outputBuffer = buffer
        return buffer
    }

    override fun queueEndOfStream() {
        inputEnded = true
    }

    override fun getOutput(): ByteBuffer {
        val out = outputBuffer
        outputBuffer = EMPTY_BUFFER
        return out
    }

    override fun isEnded(): Boolean = inputEnded && outputBuffer === EMPTY_BUFFER

    override fun flush() {
        outputBuffer = EMPTY_BUFFER
        inputEnded = false
        val format = pendingFormat
        if (format != AudioProcessor.AudioFormat.NOT_SET &&
            (format.sampleRate != sampleRate || format.channelCount != channels)
        ) {
            sampleRate = format.sampleRate
            channels = format.channelCount
            build(sampleRate)
        } else {
            clearRoom()
        }
        val params = paramsProvider()
        amount = if (params.enabled) 1f else 0f
        val width = params.width.coerceIn(0f, 1f)
        val wetLevel = params.wet.coerceIn(0f, 1f) * SCALE_WET
        wet1 = wetLevel * (width / 2f + 0.5f)
        wet2 = wetLevel * ((1f - width) / 2f)
        dryGain = params.dry.coerceIn(0f, 1f)
        mix = params.mix.coerceIn(0f, 1f)
    }

    override fun reset() {
        flush()
        pendingFormat = AudioProcessor.AudioFormat.NOT_SET
        sampleRate = 0
        channels = 0
    }

    private class Comb(size: Int) {
        private val line = FloatArray(size.coerceAtLeast(1))
        private var index = 0
        private var store = 0f
        private var feedback = 0.84f
        private var damp1 = 0.2f
        private var damp2 = 0.8f

        fun set(feedback: Float, damp: Float) {
            this.feedback = feedback
            damp1 = damp
            damp2 = 1f - damp
        }

        fun process(input: Float): Float {
            val output = line[index]
            store = output * damp2 + store * damp1
            line[index] = input + store * feedback
            index = if (index + 1 == line.size) 0 else index + 1
            return output
        }

        fun clear() {
            line.fill(0f)
            store = 0f
        }
    }

    private class Allpass(size: Int) {
        private val line = FloatArray(size.coerceAtLeast(1))
        private var index = 0

        fun process(input: Float): Float {
            val buffered = line[index]
            line[index] = input + buffered * 0.5f
            index = if (index + 1 == line.size) 0 else index + 1
            return buffered - input
        }

        fun clear() = line.fill(0f)
    }

    companion object {
        private val EMPTY_BUFFER: ByteBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder())
        private val COMB_TUNING = intArrayOf(1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617)
        private val ALLPASS_TUNING = intArrayOf(556, 441, 341, 225)
        private const val STEREO_SPREAD = 23
        private const val FIXED_GAIN = 0.015f
        private const val SCALE_WET = 3f
        private const val SCALE_DAMP = 0.4f
        private const val SCALE_ROOM = 0.28f
        private const val OFFSET_ROOM = 0.7f
        private const val MAX_PRE_DELAY_MS = 150f
        private const val TOGGLE_SECONDS = 0.15f
        private const val ANTI_DENORMAL = 1e-18f
        private const val KNEE = 0.89f

        private fun toSoftPcm(sample: Float): Short {
            val a = abs(sample)
            val shaped = if (a <= KNEE) sample else {
                val over = (a - KNEE) / (1f - KNEE)
                (KNEE + (1f - KNEE) * tanh(over)) * if (sample < 0f) -1f else 1f
            }
            return (shaped * 32767f).roundToInt().coerceIn(-32768, 32767).toShort()
        }
    }
}

// ============================================================================
// Stage 4: Smooth 8D Auto-Panning Processor
// ============================================================================

/**
 * Smooth equal-power stereo 8D auto-panning processor with block-amortized trig and zero-copy bypass.
 */
@UnstableApi
class MochyEightDProcessor(
    private val paramsProvider: () -> MochyEightDRuntimeParams,
) : BaseAudioProcessor() {

    private var sampleRate = 0
    private var phase = 0.0
    private var smoothedEnabled = 0f
    private var smoothedDepth = 0f
    private var pcm = ShortArray(0)

    fun canBypass(): Boolean = sampleRate <= 0 || (!paramsProvider().enabled && smoothedEnabled == 0f)

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount != 2) {
            sampleRate = 0
            return AudioProcessor.AudioFormat.NOT_SET
        }
        sampleRate = inputAudioFormat.sampleRate
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val input = inputBuffer.order(ByteOrder.nativeOrder())
        val byteCount = input.remaining()
        if (byteCount == 0) return
        if (sampleRate <= 0) {
            val output = replaceOutputBuffer(byteCount)
            output.put(input)
            output.flip()
            return
        }

        val settings = paramsProvider()
        val targetEnabled = if (settings.enabled) 1f else 0f
        if (targetEnabled == 0f && smoothedEnabled == 0f) {
            val output = replaceOutputBuffer(byteCount)
            output.put(input)
            output.flip()
            return
        }

        val targetDepth = settings.depth.coerceIn(0f, 1f)
        val speed = settings.rotationSpeedHz.coerceIn(0.05f, 0.5f).toDouble()
        val smoothingStep = 1f / (sampleRate * SMOOTHING_SECONDS).coerceAtLeast(1f)
        val output = replaceOutputBuffer(byteCount).order(ByteOrder.nativeOrder())
        val frameCount = byteCount / STEREO_FRAME_BYTES
        val sampleCount = frameCount * 2
        if (pcm.size < sampleCount) pcm = ShortArray(sampleCount)
        input.asShortBuffer().get(pcm, 0, sampleCount)
        input.position(input.position() + sampleCount * 2)
        val phaseStep = TWO_PI * speed / sampleRate

        var idx = 0
        var frame = 0
        while (frame < frameCount) {
            val block = min(TRIG_BLOCK_FRAMES, frameCount - frame)
            val pan = sin(phase) * smoothedDepth
            val theta = (pan + 1.0) * PI / 4.0
            val gainLeft = cos(theta)
            val gainRight = sin(theta)
            for (b in 0 until block) {
                smoothedEnabled = approach(smoothedEnabled, targetEnabled, smoothingStep)
                smoothedDepth = approach(smoothedDepth, targetDepth, smoothingStep)
                val left = pcm[idx].toInt()
                val right = pcm[idx + 1].toInt()
                val processedLeft = left + (left * gainLeft - left) * smoothedEnabled
                val processedRight = right + (right * gainRight - right) * smoothedEnabled
                pcm[idx] = processedLeft.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                pcm[idx + 1] = processedRight.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                idx += 2
            }
            phase = (phase + phaseStep * block) % TWO_PI
            frame += block
        }
        output.asShortBuffer().put(pcm, 0, sampleCount)
        output.position(sampleCount * 2)
        output.put(input)
        output.flip()
    }

    override fun onFlush() {
        phase = 0.0
        smoothedEnabled = 0f
        smoothedDepth = paramsProvider().depth.coerceIn(0f, 1f)
    }

    override fun onReset() {
        sampleRate = 0
        phase = 0.0
        smoothedEnabled = 0f
        smoothedDepth = 0f
    }

    private fun approach(current: Float, target: Float, step: Float): Float = when {
        current < target -> min(target, current + step)
        current > target -> max(target, current - step)
        else -> current
    }

    private companion object {
        const val STEREO_FRAME_BYTES = 4
        const val TRIG_BLOCK_FRAMES = 16
        const val SMOOTHING_SECONDS = 0.01f
        const val TWO_PI = 2.0 * PI
    }
}

// ============================================================================
// Stage 5: Stereo-Linked Loudness Compressor + Per-Track Normalization + Limiter
// ============================================================================

/**
 * Stereo-linked dynamic compressor + makeup boost + `-0.5 dBFS` soft-knee peak limiter +
 * per-track loudness normalization (attenuation for hot tracks and gentle up-to-+3 dB boost
 * for quiet tracks). Runs last in the chain so it also catches reverb/8D peaks cleanly.
 */
@UnstableApi
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class MochyLoudnessProcessor(
    private val paramsProvider: () -> MochyLoudnessRuntimeParams,
) : AudioProcessor {

    @Volatile
    var currentReductionDb: Float = 0f
        private set

    private var pendingFormat = AudioProcessor.AudioFormat.NOT_SET
    private var sampleRate = 0
    private var channels = 0

    private var buffer: ByteBuffer = EMPTY_BUFFER
    private var outputBuffer: ByteBuffer = EMPTY_BUFFER
    private var pcm = ShortArray(0)
    private var inputEnded = false

    private var amount = 0f
    private var envelope = 0f
    private var gain = 1f
    private var normGain = 1f
    private var limiterGain = 1f
    private var attack = 0f
    private var release = 0f
    private var limiterRelease = 0f

    override fun configure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount !in 1..2) {
            pendingFormat = AudioProcessor.AudioFormat.NOT_SET
            return AudioProcessor.AudioFormat.NOT_SET
        }
        pendingFormat = inputAudioFormat
        return inputAudioFormat
    }

    override fun isActive(): Boolean = pendingFormat != AudioProcessor.AudioFormat.NOT_SET

    private fun computeTargetNormGain(params: MochyLoudnessRuntimeParams): Float {
        if (!params.normalize) return 1f
        val linear = params.trackLinearGain.coerceIn(0.03f, 1f)
        val boostDb = params.trackBoostDb.coerceIn(0f, 3f)
        val boost = if (boostDb > 0.01f) 10f.pow(boostDb / 20f) else 1f
        return linear * boost
    }

    fun canBypass(): Boolean {
        if (channels == 0) return false
        val params = paramsProvider()
        if (params.enabled || amount != 0f) return false
        val targetNorm = computeTargetNormGain(params)
        if (abs(targetNorm - 1f) > 0.001f || abs(normGain - 1f) > 0.001f) return false
        if (currentReductionDb != 0f) currentReductionDb = 0f
        normGain = 1f
        return true
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val bytes = inputBuffer.remaining()
        if (bytes == 0) return
        if (channels == 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }
        val params = paramsProvider()
        val target = if (params.enabled) 1f else 0f
        val targetNormGain = computeTargetNormGain(params)
        val normActive = abs(targetNormGain - 1f) > 0.001f || abs(normGain - 1f) > 0.001f
        val out = replaceOutputBuffer(bytes)
        if (target == 0f && amount == 0f && !normActive) {
            currentReductionDb = 0f
            normGain = 1f
            out.put(inputBuffer)
            out.flip()
            return
        }

        val frames = bytes / (2 * channels)
        if (frames <= 0) {
            inputBuffer.position(inputBuffer.limit())
            out.flip()
            return
        }
        val count = frames * channels
        if (pcm.size < count) pcm = ShortArray(count)
        inputBuffer.order(ByteOrder.nativeOrder())
        inputBuffer.asShortBuffer().get(pcm, 0, count)
        inputBuffer.position(inputBuffer.position() + count * 2)
        val scale = 1f / 32768f

        // Pure track normalization path (when Loudness Boost FX is off)
        if (target == 0f && amount == 0f) {
            currentReductionDb = 0f
            val normStep = (targetNormGain - normGain) / frames.coerceAtLeast(1)
            var idx = 0
            if (channels == 2) {
                for (f in 0 until frames) {
                    normGain += normStep
                    var l = pcm[idx] * scale * normGain
                    var r = pcm[idx + 1] * scale * normGain
                    val peakOut = max(abs(l), abs(r)) * limiterGain
                    limiterGain = if (peakOut > CEILING) limiterGain * CEILING / peakOut
                    else limiterGain + (1f - limiterGain) * limiterRelease
                    l *= limiterGain
                    r *= limiterGain
                    pcm[idx] = toSoftPcm(l)
                    pcm[idx + 1] = toSoftPcm(r)
                    idx += 2
                }
            } else {
                for (f in 0 until frames) {
                    normGain += normStep
                    var l = pcm[idx] * scale * normGain
                    val peakOut = abs(l) * limiterGain
                    limiterGain = if (peakOut > CEILING) limiterGain * CEILING / peakOut
                    else limiterGain + (1f - limiterGain) * limiterRelease
                    l *= limiterGain
                    pcm[idx] = toSoftPcm(l)
                    idx++
                }
            }
            normGain = targetNormGain
            out.asShortBuffer().put(pcm, 0, count)
            out.position(count * 2)
            out.flip()
            return
        }

        val compression = params.compression.coerceIn(0f, 1f)
        val threshold = -10f - 24f * compression
        val slope = 1f - 1f / (1f + 3f * compression)
        val makeup = -threshold * slope * 0.5f * (if (compression > 0f) 1f else 0f)
        val boost = params.boostDb.coerceIn(0f, 12f)
        val toggleStep = 1f / (sampleRate * TOGGLE_SECONDS)

        var deepest = 1f
        var mostReduction = 0f
        var f = 0
        var idx = 0
        while (f < frames) {
            val block = minOf(BLOCK, frames - f)
            val levelDb = 20f * log10(max(envelope, 1e-6f))
            val reduction = if (compression > 0f && levelDb > threshold) (threshold - levelDb) * slope else 0f
            if (reduction < mostReduction) mostReduction = reduction
            val targetGain = 10f.pow((boost + makeup + reduction) / 20f)
            val gainStep = (targetGain - gain) / block
            val normStep = (targetNormGain - normGain) / block
            for (b in 0 until block) {
                normGain += normStep
                val rawL = pcm[idx] * scale
                val rawR = if (channels == 2) pcm[idx + 1] * scale else rawL
                val inL = rawL * normGain
                val inR = rawR * normGain
                val peakIn = max(abs(inL), abs(inR))
                envelope = if (peakIn > envelope) {
                    envelope + (peakIn - envelope) * attack
                } else {
                    envelope + (peakIn - envelope) * release
                }
                gain += gainStep
                amount = if (target > amount) minOf(target, amount + toggleStep) else maxOf(target, amount - toggleStep)

                var l = inL * gain
                var r = inR * gain
                val peakOut = max(abs(l), abs(r)) * limiterGain
                limiterGain = if (peakOut > CEILING) limiterGain * CEILING / peakOut
                else limiterGain + (1f - limiterGain) * limiterRelease
                if (limiterGain < deepest) deepest = limiterGain
                l *= limiterGain
                r *= limiterGain

                pcm[idx] = toSoftPcm(inL + (l - inL) * amount)
                if (channels == 2) {
                    pcm[idx + 1] = toSoftPcm(inR + (r - inR) * amount)
                    idx += 2
                } else {
                    idx++
                }
            }
            f += block
        }
        currentReductionDb = (mostReduction + 20f * log10(max(deepest, 1e-6f))) * amount
        out.asShortBuffer().put(pcm, 0, count)
        out.position(count * 2)
        out.flip()
    }

    private fun replaceOutputBuffer(size: Int): ByteBuffer {
        if (buffer.capacity() < size) {
            buffer = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder())
        } else {
            buffer.clear()
        }
        outputBuffer = buffer
        return buffer
    }

    override fun queueEndOfStream() {
        inputEnded = true
    }

    override fun getOutput(): ByteBuffer {
        val out = outputBuffer
        outputBuffer = EMPTY_BUFFER
        return out
    }

    override fun isEnded(): Boolean = inputEnded && outputBuffer === EMPTY_BUFFER

    override fun flush() {
        outputBuffer = EMPTY_BUFFER
        inputEnded = false
        val format = pendingFormat
        if (format != AudioProcessor.AudioFormat.NOT_SET) {
            sampleRate = format.sampleRate
            channels = format.channelCount
            attack = 1f - exp(-1f / (0.008f * sampleRate))
            release = 1f - exp(-1f / (0.18f * sampleRate))
            limiterRelease = 1f - exp(-1f / (0.08f * sampleRate))
        }
        val params = paramsProvider()
        amount = if (params.enabled) 1f else 0f
        envelope = 0f
        limiterGain = 1f
        gain = 10f.pow(params.boostDb.coerceIn(0f, 12f) / 20f)
        normGain = computeTargetNormGain(params)
        currentReductionDb = 0f
    }

    override fun reset() {
        flush()
        pendingFormat = AudioProcessor.AudioFormat.NOT_SET
        sampleRate = 0
        channels = 0
    }

    companion object {
        private val EMPTY_BUFFER: ByteBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder())
        private const val BLOCK = 32
        private const val TOGGLE_SECONDS = 0.15f
        private const val CEILING = 0.944f // -0.5 dBFS
        private const val KNEE = 0.95f

        private fun toSoftPcm(sample: Float): Short {
            val a = abs(sample)
            val shaped = if (a <= KNEE) sample else {
                (KNEE + (1f - KNEE) * tanh((a - KNEE) / (1f - KNEE))) * if (sample < 0f) -1f else 1f
            }
            return (shaped * 32767f).roundToInt().coerceIn(-32768, 32767).toShort()
        }
    }
}

// ============================================================================
// Composite 5-Stage Zero-Copy Bypass AudioProcessor Chain
// ============================================================================

/**
 * Single composite Media3 [AudioProcessor] injected into [androidx.media3.exoplayer.audio.DefaultAudioSink]
 * that chains Parametric EQ -> Spatial -> Freeverb Reverb -> 8D Panning -> Loudness/Normalization,
 * bypassing inactive downstream stages with zero extra buffer copies.
 */
@UnstableApi
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class MochyAudioFxChainProcessor(
    val eq: MochyParametricEqProcessor,
    val spatial: MochySpatialProcessor,
    val reverb: MochyReverbProcessor,
    val eightD: MochyEightDProcessor,
    val loudness: MochyLoudnessProcessor,
) : AudioProcessor {

    private var activeMask = 0
    private var pendingMask = 0
    private var configuredOutput = AudioProcessor.AudioFormat.NOT_SET
    private var passthroughBuffer: ByteBuffer = EMPTY_BUFFER
    private var outputBuffer: ByteBuffer = EMPTY_BUFFER
    private var inputEnded = false

    override fun configure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        var fmt = inputAudioFormat
        var mask = 0

        fun tryConfigure(bit: Int, processor: AudioProcessor) {
            val out = try {
                processor.configure(fmt)
            } catch (_: AudioProcessor.UnhandledAudioFormatException) {
                AudioProcessor.AudioFormat.NOT_SET
            }
            if (out != AudioProcessor.AudioFormat.NOT_SET && processor.isActive()) {
                mask = mask or bit
                fmt = out
            }
        }

        tryConfigure(BIT_EQ, eq)
        tryConfigure(BIT_SPATIAL, spatial)
        tryConfigure(BIT_REVERB, reverb)
        tryConfigure(BIT_EIGHT_D, eightD)
        tryConfigure(BIT_LOUDNESS, loudness)

        pendingMask = mask
        configuredOutput = if (mask != 0) fmt else AudioProcessor.AudioFormat.NOT_SET
        return configuredOutput
    }

    override fun isActive(): Boolean = pendingMask != 0

    override fun queueInput(inputBuffer: ByteBuffer) {
        val bytes = inputBuffer.remaining()
        if (bytes == 0) {
            if (inputEnded && (activeMask and BIT_EQ) != 0 && !eq.isEnded()) {
                eq.queueInput(inputBuffer)
                val tail = eq.getOutput()
                if (tail.hasRemaining()) {
                    outputBuffer = runDownstream(tail, ownedStart = true)
                }
            }
            return
        }

        var cur = inputBuffer
        var owned = false

        if ((activeMask and BIT_EQ) != 0) {
            eq.queueInput(cur)
            cur = eq.getOutput()
            owned = true
            if (!cur.hasRemaining()) {
                outputBuffer = EMPTY_BUFFER
                return
            }
        }

        outputBuffer = runDownstream(cur, owned)
    }

    private fun runDownstream(start: ByteBuffer, ownedStart: Boolean): ByteBuffer {
        var cur = start
        var owned = ownedStart

        if ((activeMask and BIT_SPATIAL) != 0 && (spatial.requiresDownmix || !spatial.canBypass())) {
            spatial.queueInput(cur)
            cur = spatial.getOutput()
            owned = true
        }
        if ((activeMask and BIT_REVERB) != 0 && !reverb.canBypass()) {
            reverb.queueInput(cur)
            cur = reverb.getOutput()
            owned = true
        }
        if ((activeMask and BIT_EIGHT_D) != 0 && !eightD.canBypass()) {
            eightD.queueInput(cur)
            cur = eightD.getOutput()
            owned = true
        }
        if ((activeMask and BIT_LOUDNESS) != 0 && !loudness.canBypass()) {
            loudness.queueInput(cur)
            cur = loudness.getOutput()
            owned = true
        }

        if (!owned) {
            val size = cur.remaining()
            if (passthroughBuffer.capacity() < size) {
                passthroughBuffer = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder())
            } else {
                passthroughBuffer.clear()
            }
            passthroughBuffer.put(cur)
            passthroughBuffer.flip()
            return passthroughBuffer
        }
        return cur
    }

    override fun queueEndOfStream() {
        if (inputEnded) return
        inputEnded = true
        if ((activeMask and BIT_EQ) != 0) eq.queueEndOfStream()
        if ((activeMask and BIT_SPATIAL) != 0) spatial.queueEndOfStream()
        if ((activeMask and BIT_REVERB) != 0) reverb.queueEndOfStream()
        if ((activeMask and BIT_EIGHT_D) != 0) eightD.queueEndOfStream()
        if ((activeMask and BIT_LOUDNESS) != 0) loudness.queueEndOfStream()
    }

    override fun getOutput(): ByteBuffer {
        val out = outputBuffer
        outputBuffer = EMPTY_BUFFER
        return out
    }

    override fun isEnded(): Boolean =
        inputEnded && ((activeMask and BIT_EQ) == 0 || eq.isEnded()) && outputBuffer === EMPTY_BUFFER

    override fun flush() {
        outputBuffer = EMPTY_BUFFER
        inputEnded = false
        activeMask = pendingMask
        if ((activeMask and BIT_EQ) != 0) eq.flush()
        if ((activeMask and BIT_SPATIAL) != 0) spatial.flush()
        if ((activeMask and BIT_REVERB) != 0) reverb.flush()
        if ((activeMask and BIT_EIGHT_D) != 0) eightD.flush()
        if ((activeMask and BIT_LOUDNESS) != 0) loudness.flush()
    }

    override fun reset() {
        outputBuffer = EMPTY_BUFFER
        inputEnded = false
        activeMask = 0
        pendingMask = 0
        configuredOutput = AudioProcessor.AudioFormat.NOT_SET
        eq.reset()
        spatial.reset()
        reverb.reset()
        eightD.reset()
        loudness.reset()
    }

    private companion object {
        private val EMPTY_BUFFER: ByteBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder())
        private const val BIT_EQ = 1 shl 0
        private const val BIT_SPATIAL = 1 shl 1
        private const val BIT_REVERB = 1 shl 2
        private const val BIT_EIGHT_D = 1 shl 3
        private const val BIT_LOUDNESS = 1 shl 4
    }
}

// ============================================================================
// Mochy 1MB Chunked Range Reader for Anti-Throttling *.googlevideo.com Streams
// ============================================================================

/**
 * Fetches `*.googlevideo.com` audio streams in bounded 1MB HTTP range chunks while presenting a
 * single continuous [DataSource] stream to ExoPlayer, preventing YouTube bandwidth throttling and
 * seamlessly recovering from mid-range socket drops. Non-googlevideo URIs pass straight through.
 */
@UnstableApi
class MochyChunkedStreamDataSource(
    private val upstream: DataSource,
    chunkBytes: Long = DEFAULT_CHUNK_BYTES,
    private val contentLengthResolver: ((Uri) -> Long?)? = null,
) : DataSource {

    private var baseSpec: DataSpec? = null
    private var passthrough = false
    private val ranges = StreamRangeReader(
        chunkBytes = chunkBytes.coerceAtLeast(64L * 1024L),
        openRange = { position, length ->
            upstream.open(checkNotNull(baseSpec).buildUpon().setPosition(position).setLength(length).build())
        },
        readRange = upstream::read,
        closeRange = upstream::close,
    )

    internal data class ResolvedLength(val bytes: Long)

    override fun addTransferListener(transferListener: TransferListener) {
        upstream.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        baseSpec = dataSpec
        val total = totalLength(dataSpec.uri)
            ?: (dataSpec.customData as? ResolvedLength)?.bytes
            ?: if (isGoogleVideoHost(dataSpec.uri)) contentLengthResolver?.invoke(dataSpec.uri)?.takeIf { it > 0L } else null
        if (total == null || dataSpec.position > total) {
            passthrough = true
            return upstream.open(dataSpec)
        }
        passthrough = false
        return ranges.open(dataSpec.position, dataSpec.length, total)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
        if (passthrough) upstream.read(buffer, offset, length) else ranges.read(buffer, offset, length)

    override fun getUri(): Uri? = upstream.uri ?: baseSpec?.uri

    override fun getResponseHeaders(): Map<String, List<String>> = upstream.responseHeaders

    override fun close() {
        try {
            if (passthrough) upstream.close() else ranges.close()
        } finally {
            baseSpec = null
            passthrough = false
        }
    }

    class Factory(
        private val upstream: DataSource.Factory,
        private val chunkBytes: Long = DEFAULT_CHUNK_BYTES,
        private val contentLengthResolver: ((Uri) -> Long?)? = null,
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource =
            MochyChunkedStreamDataSource(upstream.createDataSource(), chunkBytes, contentLengthResolver)
    }

    internal class StreamRangeReader(
        private val chunkBytes: Long,
        private val openRange: (Long, Long) -> Unit,
        private val readRange: (ByteArray, Int, Int) -> Int,
        private val closeRange: () -> Unit,
    ) {
        private companion object {
            const val MAX_READ_ATTEMPTS = 3
        }

        private var position = 0L
        private var remaining = 0L
        private var rangeRemaining = 0L
        private var opened = false

        fun open(start: Long, length: Long, total: Long): Long {
            position = start
            remaining = if (length < 0L) total - start else minOf(length, total - start)
            if (remaining > 0L) openNext()
            return remaining
        }

        private fun openNext() {
            close()
            rangeRemaining = minOf(chunkBytes, remaining)
            opened = true
            openRange(position, rangeRemaining)
        }

        fun read(buffer: ByteArray, offset: Int, length: Int): Int {
            if (length == 0) return 0
            if (remaining == 0L) return -1
            repeat(MAX_READ_ATTEMPTS) { attempt ->
                if (rangeRemaining == 0L) openNext()
                val count = try {
                    readRange(buffer, offset, minOf(length.toLong(), rangeRemaining).toInt())
                } catch (error: IOException) {
                    if (attempt == MAX_READ_ATTEMPTS - 1 || !error.canResumeRead()) throw error
                    -1
                }
                if (count >= 0) {
                    position += count
                    rangeRemaining -= count
                    remaining -= count
                    return count
                }
                rangeRemaining = 0L
            }
            throw EOFException("Stream stopped at byte $position with $remaining bytes remaining")
        }

        private fun IOException.canResumeRead(): Boolean {
            if (Thread.currentThread().isInterrupted) return false
            for (cause in generateSequence<Throwable>(this) { it.cause }) {
                when (cause) {
                    is SocketTimeoutException, is EOFException, is ProtocolException, is SocketException -> return true
                    is InterruptedIOException -> return false
                }
            }
            return false
        }

        fun close() {
            if (opened) {
                opened = false
                closeRange()
            }
        }
    }

    companion object {
        const val DEFAULT_CHUNK_BYTES = 1024L * 1024L

        private fun isGoogleVideoHost(uri: Uri): Boolean = runCatching {
            val host = uri.takeIf { it.isHierarchical }?.host ?: return@runCatching false
            host == "googlevideo.com" || host.endsWith(".googlevideo.com")
        }.getOrDefault(false)

        private fun totalLength(uri: Uri): Long? = runCatching {
            if (!isGoogleVideoHost(uri)) return@runCatching null
            uri.getQueryParameter("clen")?.toLongOrNull()?.takeIf { it > 0L }
        }.getOrNull()
    }
}

/** Round to nearest 16-bit PCM integer instead of truncating toward zero (avoids quiet-passage grit). */
internal fun toPcm16(sample: Double): Short =
    Math.round(sample * 32768.0).coerceIn(-32768L, 32767L).toShort()
