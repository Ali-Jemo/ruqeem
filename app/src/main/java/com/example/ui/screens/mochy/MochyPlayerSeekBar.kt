package com.example.ui.screens.mochy

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.MochySeekBarStyle
import com.example.domain.toArabicDigits
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sign
import kotlin.math.sin

// =========================================================================
// Constants & Motion Curves (Faithful to Mochy SeekBarStyles & ProgressSlider)
// =========================================================================

private const val WaveSpeedMillis = 1_400
private val WaveLength = 22.dp
private val WaveAmplitude = 3.5.dp

private const val LoadingSweepMillis = 1_500
private const val LoadingSweepLength = 0.34f
private const val LoadingSweepPeak = 0.70f
private val LoadingSweepEasing = CubicBezierEasing(0.45f, 0f, 0.25f, 1f)

private val SeekBarExpandSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 520f)
private val SeekStretchSnapSpring = spring<Float>(dampingRatio = 0.45f, stiffness = 420f)
private val SeekStretchMax = 18.dp
private const val RubberBandGive = 0.55f

private val TimeDrop = 3.5.dp
private const val TimeGrow = 0.08f
private const val TimeRestAlpha = 0.80f

private const val SeekLandedToleranceMs = 1_500L
private const val PendingSeekTimeoutMs = 1_600L
private const val FillOmega = 52f
private const val SettledFraction = 0.0002f
private const val SettledSpeed = 0.002f

private enum class WavyThumbShape { ROUND, LINE }

// =========================================================================
// Public Time Formatter (Arabic-Indic digits)
// =========================================================================

/**
 * Formats audio timestamps in Arabic-Indic digits (`٠..٩`) as `MM:SS` or `H:MM:SS`
 * with an optional leading minus sign (`-MM:SS`) for remaining duration display.
 */
fun formatMochyTimeAr(ms: Long, prefixMinus: Boolean = false): String {
    val totalSec = (ms / 1_000L).coerceAtLeast(0L)
    val hours = totalSec / 3_600L
    val minutes = (totalSec % 3_600L) / 60L
    val seconds = totalSec % 60L
    val raw = if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
    val arabic = toArabicDigits(raw)
    return if (prefixMinus) "-$arabic" else arabic
}

// =========================================================================
// Public Interactive Mochy SeekBar (Drag + Tap + Rubber-Band + LTR Timeline)
// =========================================================================

@Composable
fun MochyInteractiveSeekBar(
    style: MochySeekBarStyle,
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isLiveStream: Boolean,
    enabled: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    labelColor: Color,
    onSeekCommit: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val latestDurationMs by rememberUpdatedState(durationMs)
    val latestPositionMs by rememberUpdatedState(positionMs)
    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val latestIsLive by rememberUpdatedState(isLiveStream)
    val latestOnSeekCommit by rememberUpdatedState(onSeekCommit)

    var isPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var pendingSeekMs by remember { mutableStateOf<Long?>(null) }
    var showRemainingTime by remember { mutableStateOf(false) }

    val stretchPx = remember { mutableFloatStateOf(0f) }
    val stretchSettle = remember { arrayOfNulls<Job>(1) }
    val fill = remember { SeekFillState() }

    val interactive = enabled && !isLiveStream && durationMs > 0L
    val held = isPressed || isDragging

    // Clear pending seek once ExoPlayer catches up or track duration changes.
    LaunchedEffect(positionMs, pendingSeekMs) {
        val pending = pendingSeekMs ?: return@LaunchedEffect
        if (abs(positionMs - pending) < SeekLandedToleranceMs) {
            pendingSeekMs = null
        }
    }
    LaunchedEffect(durationMs, isLiveStream) {
        pendingSeekMs = null
    }
    LaunchedEffect(pendingSeekMs) {
        if (pendingSeekMs == null) return@LaunchedEffect
        delay(PendingSeekTimeoutMs)
        pendingSeekMs = null
    }

    // Critically damped fill follower — glides playback smoothly without parent recomposition.
    LaunchedEffect(fill) {
        fill.follow(
            target = {
                when {
                    latestIsLive -> 1f
                    isDragging -> dragFraction.coerceIn(0f, 1f)
                    else -> {
                        val dur = latestDurationMs
                        if (dur <= 0L) {
                            0f
                        } else {
                            val pos = (pendingSeekMs ?: latestPositionMs).coerceIn(0L, dur)
                            (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                        }
                    }
                }
            },
            moving = { latestIsPlaying || isDragging },
            instant = { isDragging }
        )
    }

    val expandState = animateFloatAsState(
        targetValue = if (held) 1f else 0f,
        animationSpec = SeekBarExpandSpring,
        label = "mochySeekExpand"
    )

    // Quantized timestamps so labels only recompose once per second (or while scrubbing).
    val displayedPositionMs by remember {
        derivedStateOf {
            val dur = latestDurationMs
            val pos = latestPositionMs.coerceAtLeast(0L)
            when {
                latestIsLive -> pos
                isDragging && dur > 0L -> (dragFraction * dur).toLong().coerceIn(0L, dur)
                pendingSeekMs != null -> pendingSeekMs!!.coerceIn(0L, dur.coerceAtLeast(0L))
                else -> pos
            }
        }
    }

    val elapsedText by remember {
        derivedStateOf {
            val sec = displayedPositionMs / 1_000L
            formatMochyTimeAr(sec * 1_000L)
        }
    }

    val endText by remember {
        derivedStateOf {
            val dur = latestDurationMs
            when {
                latestIsLive -> ""
                dur <= 0L -> formatMochyTimeAr(0L)
                showRemainingTime -> {
                    val remSec = (dur - displayedPositionMs).coerceAtLeast(0L) / 1_000L
                    formatMochyTimeAr(remSec * 1_000L, prefixMinus = true)
                }
                else -> formatMochyTimeAr(dur)
            }
        }
    }

    // Standard audio timelines flow Left -> Right even inside Arabic RTL screens.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .onSizeChanged { fill.widthPx = it.width.toFloat() }
                    .pointerInput(interactive) {
                        if (!interactive) return@pointerInput
                        val reachPx = SeekStretchMax.toPx()
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val width = size.width.toFloat().coerceAtLeast(1f)
                            stretchSettle[0]?.cancel()
                            stretchPx.floatValue = 0f

                            val startPos = down.position
                            val initialFraction = (startPos.x / width).coerceIn(0f, 1f)
                            var lockedHorizontal = false
                            var cancelledByVertical = false
                            var atEdge = false
                            var lastBucket = Int.MIN_VALUE

                            isPressed = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                            var pointerReleased = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                    ?: break

                                if (!change.pressed) {
                                    if (change.changedToUpIgnoreConsumed()) {
                                        pointerReleased = true
                                    }
                                    break
                                }

                                if (change.isConsumed && !lockedHorizontal) {
                                    cancelledByVertical = true
                                    break
                                }

                                val dx = change.position.x - startPos.x
                                val dy = change.position.y - startPos.y

                                if (!lockedHorizontal) {
                                    val absDx = abs(dx)
                                    val absDy = abs(dy)
                                    if (absDy > touchSlop && absDy > absDx * 1.4f) {
                                        cancelledByVertical = true
                                        break
                                    }
                                    if (absDx >= touchSlop * 0.45f) {
                                        lockedHorizontal = true
                                        isDragging = true
                                    }
                                }

                                if (lockedHorizontal) {
                                    val x = change.position.x
                                    val frac = (x / width).coerceIn(0f, 1f)
                                    dragFraction = frac

                                    if (change.positionChanged()) {
                                        change.consume()
                                    }

                                    val bucket = (frac * 20f).toInt()
                                    if (lastBucket != Int.MIN_VALUE && bucket != lastBucket) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    lastBucket = bucket

                                    val over = when {
                                        x > width -> x - width
                                        x < 0f -> x
                                        else -> 0f
                                    }
                                    val hitEdge = over != 0f
                                    if (hitEdge && !atEdge) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    atEdge = hitEdge
                                    stretchPx.floatValue = rubberBand(over, reachPx)
                                }
                            }

                            val committedFraction = if (lockedHorizontal) dragFraction else initialFraction
                            isDragging = false
                            isPressed = false

                            val dur = latestDurationMs
                            if (pointerReleased && !cancelledByVertical && dur > 0L) {
                                val targetMs = (committedFraction * dur).toLong().coerceIn(0L, dur)
                                pendingSeekMs = targetMs
                                latestOnSeekCommit(targetMs)
                            }

                            val fromStretch = stretchPx.floatValue
                            if (fromStretch != 0f) {
                                stretchSettle[0] = scope.launch {
                                    animate(
                                        initialValue = fromStretch,
                                        targetValue = 0f,
                                        animationSpec = SeekStretchSnapSpring
                                    ) { value, _ ->
                                        stretchPx.floatValue = value
                                    }
                                }
                            }
                        }
                    }
                    .graphicsLayer {
                        val s = stretchPx.floatValue
                        if (s == 0f || size.width <= 0f) return@graphicsLayer
                        val pull = (abs(s) / SeekStretchMax.toPx()).coerceIn(0f, 1f)
                        scaleX = (size.width + abs(s)) / size.width
                        scaleY = 1f - 0.16f * pull
                        transformOrigin = TransformOrigin(if (s > 0f) 0f else 1f, 0.5f)
                    }
            ) {
                MochySeekBarCanvas(
                    style = style,
                    fractionProvider = { fill.fraction },
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    animateWave = isPlaying,
                    active = held,
                    loading = isBuffering,
                    clockRunning = true,
                    expandProvider = { expandState.value }
                )
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
            ) {
                Text(
                    text = if (isBuffering && durationMs <= 0L && !isLiveStream) "جاري التحميل…" else elapsedText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = labelColor,
                    maxLines = 1,
                    modifier = Modifier.timeLabelLift(
                        expand = expandState,
                        pivotX = 0f,
                        stretched = { minOf(stretchPx.floatValue, 0f) }
                    )
                )

                if (isLiveStream) {
                    LiveStreamBadge(
                        activeColor = activeColor,
                        labelColor = labelColor
                    )
                } else {
                    val toggleInteraction = remember { MutableInteractionSource() }
                    Text(
                        text = endText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = labelColor,
                        maxLines = 1,
                        modifier = Modifier
                            .timeLabelLift(
                                expand = expandState,
                                pivotX = 1f,
                                stretched = { maxOf(stretchPx.floatValue, 0f) }
                            )
                            .clickable(
                                interactionSource = toggleInteraction,
                                indication = null,
                                enabled = durationMs > 0L
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showRemainingTime = !showRemainingTime
                            }
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                    )
                }
            }
        }
    }
}

// =========================================================================
// Public Preview Track (for Player Studio Style Selector Cards)
// =========================================================================

@Composable
fun MochySeekBarPreviewTrack(
    style: MochySeekBarStyle,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        MochySeekBarCanvas(
            style = style,
            fractionProvider = { 0.58f },
            activeColor = activeColor,
            inactiveColor = inactiveColor,
            animateWave = true,
            active = false,
            loading = false,
            clockRunning = true,
            modifier = modifier
        )
    }
}

// =========================================================================
// Core 4-Style Canvas Renderer (Zero-Recomposition 60/120Hz Draw Phase)
// =========================================================================

@Composable
private fun MochySeekBarCanvas(
    style: MochySeekBarStyle,
    fractionProvider: () -> Float,
    activeColor: Color,
    inactiveColor: Color,
    animateWave: Boolean,
    active: Boolean,
    loading: Boolean,
    clockRunning: Boolean,
    modifier: Modifier = Modifier,
    expandProvider: (() -> Float)? = null
) {
    val wavy = style == MochySeekBarStyle.WAVY_ROUND || style == MochySeekBarStyle.WAVY_LINE

    val ownExpand = animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = SeekBarExpandSpring,
        label = "mochyOwnSeekExpand"
    )
    val expand = expandProvider ?: { ownExpand.value }

    // Wave flattens cleanly whenever paused, held/dragged, or buffering.
    val waveScaleState = animateFloatAsState(
        targetValue = if (animateWave && !active && !loading) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "mochySeekWaveScale"
    )
    val loadingAlphaState = animateFloatAsState(
        targetValue = if (loading) 1f else 0f,
        animationSpec = tween(durationMillis = if (loading) 320 else 220),
        label = "mochySeekLoadingAlpha"
    )

    val needsClock by remember(wavy, animateWave, active, loading) {
        derivedStateOf {
            (wavy && waveScaleState.value > 0f) ||
                (wavy && animateWave && !active && !loading) ||
                loading ||
                loadingAlphaState.value > 0f
        }
    }

    val clockMs = remember { mutableLongStateOf(0L) }
    val waveCache = remember { WavyPathCache() }

    LaunchedEffect(needsClock, clockRunning) {
        if (!needsClock || !clockRunning) return@LaunchedEffect
        clockMs.longValue = System.nanoTime() / 1_000_000L
        while (true) {
            withFrameMillis { clockMs.longValue = it }
        }
    }

    val trackHeight: Dp = when (style) {
        MochySeekBarStyle.CAPSULE -> 16.dp
        MochySeekBarStyle.WAVY_ROUND, MochySeekBarStyle.WAVY_LINE -> 20.dp
        MochySeekBarStyle.PLAIN -> 16.dp
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeight)
    ) {
        val fraction = fractionProvider().coerceIn(0f, 1f)
        val open = expand()
        val waveScale = waveScaleState.value
        val loadingAlpha = loadingAlphaState.value
        val phase = if (wavy && waveScale > 0f) {
            (clockMs.longValue % WaveSpeedMillis) / WaveSpeedMillis.toFloat()
        } else {
            0f
        }

        when (style) {
            MochySeekBarStyle.CAPSULE -> {
                drawCapsuleTrack(
                    fraction = fraction,
                    open = open,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor
                )
            }

            MochySeekBarStyle.PLAIN -> {
                drawPlainTrack(
                    fraction = fraction,
                    open = open,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor
                )
            }

            MochySeekBarStyle.WAVY_ROUND -> {
                drawWavyTrack(
                    cache = waveCache,
                    fraction = fraction,
                    open = open,
                    phase = phase,
                    waveScale = waveScale,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    thumb = WavyThumbShape.ROUND
                )
            }

            MochySeekBarStyle.WAVY_LINE -> {
                drawWavyTrack(
                    cache = waveCache,
                    fraction = fraction,
                    open = open,
                    phase = phase,
                    waveScale = waveScale,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    thumb = WavyThumbShape.LINE
                )
            }
        }

        if (loadingAlpha > 0.005f) {
            val sweepT = (clockMs.longValue % LoadingSweepMillis) / LoadingSweepMillis.toFloat()
            drawLoadingSweep(
                progress = LoadingSweepEasing.transform(sweepT),
                color = activeColor,
                alpha = loadingAlpha,
                thickness = if (style == MochySeekBarStyle.CAPSULE) capsuleBarThickness(open) else null
            )
        }
    }
}

private fun capsuleBarThickness(open: Float): Dp = (7f + 7f * open).dp

private fun heldThinStroke(open: Float): Dp = (4f + 2f * open).dp

private fun DrawScope.drawCapsuleTrack(
    fraction: Float,
    open: Float,
    activeColor: Color,
    inactiveColor: Color
) {
    val h = capsuleBarThickness(open).toPx()
    val halfH = (h / 2f).coerceAtMost(size.width * 0.5f)
    val y = size.height / 2f
    val rightEnd = (size.width - halfH).coerceAtLeast(halfH)

    drawLine(
        color = inactiveColor,
        start = Offset(halfH, y),
        end = Offset(rightEnd, y),
        strokeWidth = h,
        cap = StrokeCap.Round
    )
    val activeEnd = (halfH + (rightEnd - halfH) * fraction).coerceAtLeast(halfH)
    drawLine(
        color = activeColor,
        start = Offset(halfH, y),
        end = Offset(activeEnd, y),
        strokeWidth = h,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawPlainTrack(
    fraction: Float,
    open: Float,
    activeColor: Color,
    inactiveColor: Color
) {
    val y = size.height / 2f
    val stroke = heldThinStroke(open).toPx()
    val thumbRadius = (7f + 1.5f * open).dp.toPx()
    val inset = 8.dp.toPx().coerceAtMost(size.width * 0.5f)
    val endX = (size.width - inset).coerceAtLeast(inset)
    val x = inset + (endX - inset) * fraction

    drawLine(
        color = inactiveColor,
        start = Offset(inset, y),
        end = Offset(endX, y),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = activeColor,
        start = Offset(inset, y),
        end = Offset(x, y),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = activeColor,
        radius = thumbRadius,
        center = Offset(x, y)
    )
}

private fun DrawScope.drawWavyTrack(
    cache: WavyPathCache,
    fraction: Float,
    open: Float,
    phase: Float,
    waveScale: Float,
    activeColor: Color,
    inactiveColor: Color,
    thumb: WavyThumbShape
) {
    val y = size.height / 2f
    val stroke = heldThinStroke(open).toPx()
    val wavelength = WaveLength.toPx()
    val amplitude = WaveAmplitude.toPx() * waveScale

    val thumbGap = when (thumb) {
        WavyThumbShape.ROUND -> 9.dp.toPx()
        WavyThumbShape.LINE -> 7.dp.toPx()
    }
    val startX = when (thumb) {
        WavyThumbShape.ROUND -> 9.dp.toPx()
        WavyThumbShape.LINE -> 3.dp.toPx()
    }.coerceAtMost(size.width * 0.5f)
    val endX = (size.width - thumbGap).coerceAtLeast(startX)
    val usable = (endX - startX).coerceAtLeast(0f)
    val x = startX + usable * fraction
    val activeSpan = x - startX

    if (activeSpan > 0.5f) {
        if (amplitude <= 0.05f) {
            drawLine(
                color = activeColor,
                start = Offset(startX, y),
                end = Offset(x, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        } else {
            val step = 0.75.dp.toPx()
            cache.ensure(size.width, y, wavelength, amplitude, step)
            val strokeStyle = cache.strokeFor(stroke)
            if (activeSpan <= stroke * 4f) {
                drawPath(
                    path = cache.buildSegment(startX, x, y, wavelength, amplitude, phase, step),
                    color = activeColor,
                    style = strokeStyle
                )
            } else {
                val shiftPx = ((phase * 2f) % 1f).let { if (it < 0f) it + 1f else it } * wavelength
                val clipLeft = startX + stroke
                val clipRight = x - stroke
                clipRect(clipLeft, 0f, clipRight, size.height) {
                    translate(left = -shiftPx) {
                        drawPath(path = cache.path, color = activeColor, style = strokeStyle)
                    }
                }
                drawPath(
                    path = cache.buildSegment(startX, startX + stroke * 2f, y, wavelength, amplitude, phase, step),
                    color = activeColor,
                    style = strokeStyle
                )
                drawPath(
                    path = cache.buildSegment(x - stroke * 2f, x, y, wavelength, amplitude, phase, step),
                    color = activeColor,
                    style = strokeStyle
                )
            }
        }
    }

    val inactiveStart = (x + thumbGap).coerceAtMost(size.width)
    val inactiveEnd = (size.width - stroke * 0.5f).coerceAtLeast(0f)
    if (inactiveStart < inactiveEnd) {
        drawLine(
            color = inactiveColor,
            start = Offset(inactiveStart, y),
            end = Offset(inactiveEnd, y),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }

    when (thumb) {
        WavyThumbShape.ROUND -> {
            drawCircle(
                color = activeColor,
                radius = (7f + 2f * open).dp.toPx(),
                center = Offset(x, y)
            )
        }

        WavyThumbShape.LINE -> {
            drawLine(
                color = activeColor,
                start = Offset(x, y - size.height / 2.4f),
                end = Offset(x, y + size.height / 2.4f),
                strokeWidth = (4f + 1f * open).dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawLoadingSweep(
    progress: Float,
    color: Color,
    alpha: Float,
    thickness: Dp?
) {
    val y = size.height / 2f
    val stroke = thickness?.toPx() ?: 4.dp.toPx()
    val inset = if (thickness != null) stroke / 2f else 0f
    val length = size.width * LoadingSweepLength
    val centre = -length / 2f + (size.width + length) * progress
    val from = centre - length / 2f
    val to = centre + length / 2f
    val start = from.coerceAtLeast(inset)
    val end = to.coerceAtMost(size.width - inset)
    if (end <= start) return

    drawLine(
        brush = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.5f to color.copy(alpha = color.alpha * LoadingSweepPeak * alpha),
            1f to Color.Transparent,
            startX = from,
            endX = to
        ),
        start = Offset(start, y),
        end = Offset(end, y),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
}

/**
 * Caches a static multi-period sine path so 60/120Hz wave playback shifts along X via
 * [translate] rather than reconstructing vertices every frame.
 */
private class WavyPathCache {
    val path = Path()
    private val tipPath = Path()
    private var cachedWidth = -1f
    private var cachedY = -1f
    private var cachedWavelength = -1f
    private var cachedAmplitude = -1f
    private var cachedStep = -1f
    private var cachedStrokeWidth = -1f
    var strokeStyle = Stroke(width = 1f, cap = StrokeCap.Round)
        private set

    fun strokeFor(width: Float): Stroke {
        if (abs(width - cachedStrokeWidth) > 0.05f) {
            cachedStrokeWidth = width
            strokeStyle = Stroke(width = width, cap = StrokeCap.Round)
        }
        return strokeStyle
    }

    fun ensure(width: Float, y: Float, wavelength: Float, amplitude: Float, step: Float) {
        if (abs(width - cachedWidth) < 0.5f &&
            abs(y - cachedY) < 0.5f &&
            abs(wavelength - cachedWavelength) < 0.5f &&
            abs(amplitude - cachedAmplitude) < 0.05f &&
            abs(step - cachedStep) < 0.05f
        ) return

        cachedWidth = width
        cachedY = y
        cachedWavelength = wavelength
        cachedAmplitude = amplitude
        cachedStep = step

        path.reset()
        val span = width + wavelength + step
        val twoPiOverWave = (2.0 * PI / wavelength).toFloat()
        path.moveTo(0f, y)
        var px = step
        while (px < span) {
            path.lineTo(px, y + sin(px * twoPiOverWave) * amplitude)
            px += step
        }
        path.lineTo(span, y + sin(span * twoPiOverWave) * amplitude)
    }

    fun buildSegment(
        fromX: Float,
        toX: Float,
        y: Float,
        wavelength: Float,
        amplitude: Float,
        phase: Float,
        step: Float
    ): Path {
        tipPath.reset()
        val twoPiOverWave = (2.0 * PI / wavelength).toFloat()
        val phaseRad = phase * 4f * PI.toFloat()
        tipPath.moveTo(fromX, y + sin(fromX * twoPiOverWave + phaseRad) * amplitude)
        var px = fromX + step
        while (px < toX) {
            tipPath.lineTo(px, y + sin(px * twoPiOverWave + phaseRad) * amplitude)
            px += step
        }
        tipPath.lineTo(toX, y + sin(toX * twoPiOverWave + phaseRad) * amplitude)
        return tipPath
    }
}

// =========================================================================
// Helper Components & Physics (Live Badge, Time Lift, Rubber Band, SeekFill)
// =========================================================================

@Composable
private fun LiveStreamBadge(
    activeColor: Color,
    labelColor: Color
) {
    val pulse = rememberInfiniteTransition(label = "liveDotPulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveDotAlpha"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "بث مباشر",
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            ),
            color = labelColor.copy(alpha = 0.92f),
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(7.dp)
                .graphicsLayer { alpha = dotAlpha }
                .clip(CircleShape)
                .background(activeColor)
        )
    }
}

private fun Modifier.timeLabelLift(
    expand: State<Float>,
    pivotX: Float,
    stretched: () -> Float
): Modifier = graphicsLayer {
    val open = expand.value
    translationX = stretched()
    translationY = TimeDrop.toPx() * open
    val s = 1f + TimeGrow * open
    scaleX = s
    scaleY = s
    alpha = TimeRestAlpha + (1f - TimeRestAlpha) * open
    transformOrigin = TransformOrigin(pivotX, 0.5f)
}

private fun rubberBand(over: Float, reach: Float): Float {
    if (over == 0f || reach <= 0f) return 0f
    val d = abs(over)
    return sign(over) * (1f - 1f / (d * RubberBandGive / reach + 1f)) * reach
}

@Stable
private class SeekFillState {
    var fraction by mutableFloatStateOf(0f)
        private set

    var widthPx = 0f

    private var shown = 0f
    private var velocity = 0f

    suspend fun follow(
        target: () -> Float,
        moving: () -> Boolean,
        instant: () -> Boolean
    ) {
        shown = target()
        velocity = 0f
        fraction = shown
        while (true) {
            snapshotFlow { moving() || abs(target() - shown) > SettledFraction }.first { it }
            var lastNanos = 0L
            while (true) {
                val settled = withFrameNanos { now ->
                    val dt = if (lastNanos == 0L) {
                        1f / 120f
                    } else {
                        ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    }
                    lastNanos = now
                    val to = target()
                    if (instant()) {
                        shown = to
                        velocity = 0f
                        fraction = to
                        false
                    } else {
                        step(to, dt)
                        !moving() && abs(to - shown) < SettledFraction && abs(velocity) < SettledSpeed
                    }
                }
                if (settled) {
                    shown = target()
                    velocity = 0f
                    fraction = shown
                    break
                }
            }
        }
    }

    private fun step(to: Float, dt: Float) {
        val y = shown - to
        val e = exp(-FillOmega * dt)
        val tmp = (velocity + FillOmega * y) * dt
        shown = to + (y + tmp) * e
        velocity = (velocity - FillOmega * tmp) * e
        val minStep = if (widthPx > 0f) 0.25f / widthPx else 0f
        if (abs(shown - fraction) >= minStep) {
            fraction = shown
        }
    }
}
