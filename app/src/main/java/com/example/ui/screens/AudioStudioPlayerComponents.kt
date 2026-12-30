package com.example.ui.screens

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AudioEqPreset
import com.example.domain.AudioTrackItem
import com.example.domain.SyncedTextLine
import com.example.domain.toArabicDigits
import com.example.service.AudioFxState
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.screens.mochy.MochyAmbientColors
import com.example.ui.screens.mochy.MochyArtworkImage
import com.example.ui.screens.mochy.MochyLikeBurstOverlay
import com.example.ui.screens.mochy.ToneDeep
import com.example.ui.screens.mochy.ToneMelt
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

// Isolated API 31 bridge so Android 7–11 (minSdk 24) never resolves android.graphics.RenderEffect.
@RequiresApi(Build.VERSION_CODES.S)
private object SaturationRenderEffectApi31 {
    fun forSaturation(saturation: Float): ComposeRenderEffect {
        val matrix = ColorMatrix().apply { setSaturation(saturation) }
        return RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(matrix)).asComposeRenderEffect()
    }
}

private const val VinylDegreesPerSecond = 30f // 1 full revolution every 12 seconds
private const val MeltStepCount = 12

// =========================================================================
// Shared Interactive Cover Gesture Container (All 5 Cover Styles)
//   - Horizontal swipe-to-skip (Next / Previous)
//   - Double-tap-to-like with exact finger tap Offset heart burst
//   - Long-press -> Player Studio
// =========================================================================

@Composable
private fun MochyCoverGestureContainer(
    accentColor: Color,
    onDoubleTapLike: () -> Unit,
    onSwipeNext: () -> Unit,
    onSwipePrevious: () -> Unit,
    onLongPressStudio: () -> Unit,
    modifier: Modifier = Modifier,
    swipeThresholdDp: Float = 72f,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.(dragOffsetX: () -> Float, swipeThresholdPx: Float) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { swipeThresholdDp.dp.toPx() }

    val latestOnDoubleTapLike by rememberUpdatedState(onDoubleTapLike)
    val latestOnSwipeNext by rememberUpdatedState(onSwipeNext)
    val latestOnSwipePrevious by rememberUpdatedState(onSwipePrevious)
    val latestOnLongPressStudio by rememberUpdatedState(onLongPressStudio)

    var likeBurstTrigger by remember { mutableIntStateOf(0) }
    var likeBurstOrigin by remember { mutableStateOf<Offset?>(null) }
    val dragOffsetX = remember { Animatable(0f) }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tapOffset ->
                        likeBurstOrigin = tapOffset
                        likeBurstTrigger += 1
                        latestOnDoubleTapLike()
                    },
                    onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        latestOnLongPressStudio()
                    }
                )
            }
            .pointerInput(swipeThresholdPx) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val offset = dragOffsetX.value
                        if (abs(offset) >= swipeThresholdPx) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (offset < 0f) {
                                latestOnSwipeNext()
                            } else {
                                latestOnSwipePrevious()
                            }
                        }
                        scope.launch {
                            dragOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.70f, stiffness = 360f)
                            )
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f)
                            )
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val next = (dragOffsetX.value + dragAmount * 0.88f).coerceIn(
                                -swipeThresholdPx * 2.0f,
                                swipeThresholdPx * 2.0f
                            )
                            dragOffsetX.snapTo(next)
                        }
                    }
                )
            },
        contentAlignment = contentAlignment
    ) {
        content({ dragOffsetX.value }, swipeThresholdPx)

        // Exact tap-location heart burst sits cleanly above the artwork stage
        MochyLikeBurstOverlay(
            burstTrigger = likeBurstTrigger,
            accentColor = accentColor,
            burstOrigin = likeBurstOrigin,
            modifier = Modifier.matchParentSize()
        )
    }
}

// =========================================================================
// Mochy Flagship Cover Stage 1: Full-Bleed Edge-to-Edge Cover with Melt
// =========================================================================

/**
 * Mochy Flagship Edge-to-Edge Cover Stage:
 * - Fills top edge-to-edge behind status bar (`y = 0`) to caller-provided height (~60% screen).
 * - Scales gently (`1.04f` playing / `1.0f` paused) and subtly desaturates (`0.84f`) when paused.
 * - Dissolves cleanly at the bottom via `DstIn` alpha fade + 12-step cubic S-curve melt veil
 *   (theme-adaptive for both Dark Ambient and Light `THEME_SOLID` backdrops).
 * - Horizontal swipe skips Previous/Next with parallax, double-tap bursts hearts at tap `Offset`,
 *   and long-press opens Player Studio.
 */
@Composable
fun MochyEdgeToEdgeCoverStage(
    track: AudioTrackItem,
    isPlaying: Boolean,
    ambientColors: MochyAmbientColors,
    onDoubleTapLike: () -> Unit,
    onSwipeNext: () -> Unit,
    onSwipePrevious: () -> Unit,
    modifier: Modifier = Modifier,
    onLongPressStudio: () -> Unit = {},
    isLightSolidBackdrop: Boolean = false,
    lightSurfaceColor: Color = Color.Transparent
) {
    val playScale = animateFloatAsState(
        targetValue = if (isPlaying) 1.04f else 1.0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "mochyEdgeScale"
    )
    val saturation = animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.84f,
        animationSpec = tween(durationMillis = 420),
        label = "mochyEdgeSaturation"
    )

    MochyCoverGestureContainer(
        accentColor = ambientColors.primaryAccent(),
        onDoubleTapLike = onDoubleTapLike,
        onSwipeNext = onSwipeNext,
        onSwipePrevious = onSwipePrevious,
        onLongPressStudio = onLongPressStudio,
        swipeThresholdDp = 76f,
        modifier = modifier.fillMaxWidth()
    ) { dragOffsetX, swipeThresholdPx ->
        // Artwork container with smooth lower DstIn alpha dissolve
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val dx = dragOffsetX()
                    translationX = dx * 0.42f
                    alpha = (1f - (abs(dx) / (swipeThresholdPx * 4.2f)).coerceIn(0f, 0.28f))
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.Black,
                            0.56f to Color.Black,
                            0.74f to Color.Black.copy(alpha = 0.74f),
                            0.88f to Color.Black.copy(alpha = 0.28f),
                            1.0f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
        ) {
            MochyArtworkImage(
                track = track,
                contentDescription = track.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = playScale.value
                        scaleX = s
                        scaleY = s
                        // Inner parallax relative to drag for silky tactile depth
                        translationX = dragOffsetX() * 0.20f
                        val sat = saturation.value
                        renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sat < 0.995f) {
                            SaturationRenderEffectApi31.forSaturation(sat)
                        } else {
                            null
                        }
                    }
            )

            // Soft desaturation veil fallback for API 24–30 when paused
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = ((1f - saturation.value) / 0.16f).coerceIn(0f, 1f) * 0.20f
                        }
                        .background(Color(0xFF16191D))
                )
            }
        }

        // Top subtle contrast veil for status bar & floating player handle
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = if (isLightSolidBackdrop) 0.18f else 0.28f),
                        0.20f to Color.Transparent,
                        1.0f to Color.Transparent
                    )
                )
        )

        // Smooth 12-step cubic S-curve lower melt into backdrop (light-safe on THEME_SOLID)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val meltColor = if (isLightSolidBackdrop && lightSurfaceColor != Color.Transparent) {
                        lightSurfaceColor
                    } else {
                        ambientColors.tone(ToneMelt)
                    }
                    val deepColor = if (isLightSolidBackdrop && lightSurfaceColor != Color.Transparent) {
                        lightSurfaceColor
                    } else {
                        ambientColors.tone(ToneDeep)
                    }
                    val glareBoost = if (isLightSolidBackdrop) 0f else ambientColors.glare().coerceIn(0f, 1f)
                    val peakAlpha = if (isLightSolidBackdrop) 0.84f else (0.64f + 0.22f * glareBoost)
                    val stops = Array(MeltStepCount + 2) { idx ->
                        if (idx <= MeltStepCount) {
                            val t = idx.toFloat() / MeltStepCount.toFloat()
                            val yStop = 0.50f + 0.44f * t
                            val smooth = t * t * (3f - 2f * t)
                            yStop to meltColor.copy(alpha = peakAlpha * smooth)
                        } else {
                            1.0f to deepColor.copy(alpha = if (isLightSolidBackdrop) 0.96f else 0.86f)
                        }
                    }
                    val meltBrush = Brush.verticalGradient(*stops)
                    onDrawBehind {
                        drawRect(brush = meltBrush)
                    }
                }
        )
    }
}

// =========================================================================
// Mochy Flagship Cover Stage 2: Crisp 22dp Borderless Squared Album Card
// =========================================================================

/**
 * Mochy Flagship Squared Cover Card:
 * - Crisp `RoundedCornerShape(22.dp)` borderless album artwork centered cleanly in the upper stage.
 * - Shrinks smoothly to `0.92f` when paused and blooms to `1.0f` when playing.
 * - Horizontal swipe-to-skip with fluid tilt, exact-tap-location heart burst, and long-press Studio.
 */
@Composable
fun MochySquaredCoverStage(
    track: AudioTrackItem,
    isPlaying: Boolean,
    accentColor: Color,
    onDoubleTapLike: () -> Unit,
    onSwipeNext: () -> Unit,
    onSwipePrevious: () -> Unit,
    modifier: Modifier = Modifier,
    onLongPressStudio: () -> Unit = {},
    isLightSolidBackdrop: Boolean = false
) {
    val cardScale = animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.92f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 280f),
        label = "mochySquaredScale"
    )
    val auraStrength = animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.40f,
        animationSpec = tween(durationMillis = 420),
        label = "mochySquaredAura"
    )
    val cardShape = remember { RoundedCornerShape(22.dp) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val cardSize = minOf(maxWidth, maxHeight).coerceIn(160.dp, 360.dp)

        MochyCoverGestureContainer(
            accentColor = accentColor,
            onDoubleTapLike = onDoubleTapLike,
            onSwipeNext = onSwipeNext,
            onSwipePrevious = onSwipePrevious,
            onLongPressStudio = onLongPressStudio,
            modifier = Modifier.size(cardSize)
        ) { dragOffsetX, swipeThresholdPx ->
            // Soft ambient glow halo behind the floating cover card
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = cardScale.value * 1.16f
                        scaleX = s
                        scaleY = s
                        translationX = dragOffsetX() * 0.42f
                        translationY = 10.dp.toPx()
                        alpha = auraStrength.value * if (isLightSolidBackdrop) 0.45f else 1f
                    }
                    .drawWithCache {
                        val radius = size.maxDimension * 0.56f
                        val auraBrush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.34f),
                                accentColor.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = radius
                        )
                        onDrawBehind {
                            drawCircle(brush = auraBrush, radius = radius)
                        }
                    }
            )

            // Crisp borderless 22.dp rounded cover art
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val dx = dragOffsetX()
                        val dragDip = 1f - (abs(dx) / (swipeThresholdPx * 18f)).coerceIn(0f, 0.05f)
                        val s = cardScale.value * dragDip
                        scaleX = s
                        scaleY = s
                        translationX = dx
                        rotationZ = (dx / 44f).coerceIn(-7.5f, 7.5f)
                    }
                    .shadow(
                        elevation = if (isPlaying) 20.dp else 9.dp,
                        shape = cardShape,
                        ambientColor = if (isLightSolidBackdrop) Color.Black.copy(alpha = 0.35f) else accentColor,
                        spotColor = if (isLightSolidBackdrop) Color.Black.copy(alpha = 0.35f) else accentColor
                    )
                    .clip(cardShape)
            ) {
                MochyArtworkImage(
                    track = track,
                    contentDescription = track.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

// =========================================================================
// Skin 1: Spinning Theme-Adaptive Vinyl Disc with Animated Brass Tonearm
// =========================================================================

/**
 * Skin 1: Mochy-inspired Spinning Obsidian Vinyl Disc with animated metallic tonearm.
 * Responsive to available stage height so it never clips on compact phones, with full swipe,
 * exact-offset double-tap heart burst, and long-press Player Studio gestures.
 */
@Composable
fun VinylDiscPlayerSkin(
    track: AudioTrackItem,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onDoubleTapLike: () -> Unit = {},
    onSwipeNext: () -> Unit = {},
    onSwipePrevious: () -> Unit = {},
    onLongPressStudio: () -> Unit = {}
) {
    val secondary = MaterialTheme.colorScheme.secondary
    val metallicLight = remember(secondary) { lerp(secondary, Color.White, 0.34f) }
    val metallicAntique = secondary
    val discInner = remember(accentColor) { lerp(Color(0xFF0A0D10), accentColor, 0.18f) }
    val discMid = remember(accentColor) { lerp(Color(0xFF07090C), accentColor, 0.08f) }
    val spindleBg = remember(accentColor) { lerp(Color(0xFF080A0D), accentColor, 0.14f) }

    val discAngle = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (isActive) {
            withInfiniteAnimationFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    discAngle.floatValue = (discAngle.floatValue + dt * VinylDegreesPerSecond) % 360f
                }
                lastNanos = now
            }
        }
    }

    val tonearmAngleState = animateFloatAsState(
        targetValue = if (isPlaying) 24f else 4f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
        label = "tonearm_swing"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val stageSize = minOf(maxWidth, maxHeight).coerceIn(176.dp, 308.dp)
        val haloSize = stageSize * 0.94f
        val discSize = stageSize * 0.84f
        val labelSize = discSize * 0.42f
        val spindleSize = (discSize * 0.075f).coerceIn(12.dp, 18.dp)
        val armW = stageSize * 0.31f
        val armH = stageSize * 0.49f

        MochyCoverGestureContainer(
            accentColor = accentColor,
            onDoubleTapLike = onDoubleTapLike,
            onSwipeNext = onSwipeNext,
            onSwipePrevious = onSwipePrevious,
            onLongPressStudio = onLongPressStudio,
            modifier = Modifier.size(stageSize)
        ) { dragOffsetX, _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val dx = dragOffsetX()
                        translationX = dx * 0.75f
                        rotationZ = (dx / 55f).coerceIn(-6f, 6f)
                    },
                contentAlignment = Alignment.Center
            ) {
                // Soft theme-adaptive ambient halo behind the vinyl
                Box(
                    modifier = Modifier
                        .size(haloSize)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    accentColor.copy(alpha = if (isPlaying) 0.32f else 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Rotating Vinyl Record — GPU-only rotationZ + drawWithCache grooves
                Box(
                    modifier = Modifier
                        .size(discSize)
                        .graphicsLayer {
                            rotationZ = discAngle.floatValue
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithCache {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val maxR = size.minDimension / 2f
                                val discBrush = Brush.radialGradient(
                                    colors = listOf(discInner, discMid, Color(0xFF040608)),
                                    center = Offset(cx, cy),
                                    radius = maxR
                                )
                                val rimStroke = Stroke(width = 1.6.dp.toPx())
                                val grooveStroke = Stroke(width = 0.8.dp.toPx())
                                val arcStroke = Stroke(width = (maxR * 0.11f).coerceAtLeast(8.dp.toPx()), cap = StrokeCap.Round)
                                val rimRadius = maxR - 2.dp.toPx()
                                val grooveRadii = FloatArray(11) { i ->
                                    maxR * (0.48f + ((i + 1).toFloat() / 11f) * 0.46f)
                                }
                                val arcTopLeft = Offset(cx - maxR * 0.78f, cy - maxR * 0.78f)
                                val arcSize = Size(maxR * 1.56f, maxR * 1.56f)

                                onDrawBehind {
                                    drawCircle(brush = discBrush, radius = maxR)
                                    drawCircle(
                                        color = metallicLight.copy(alpha = 0.55f),
                                        radius = rimRadius,
                                        style = rimStroke
                                    )
                                    for (idx in grooveRadii.indices) {
                                        val grooveNum = idx + 1
                                        drawCircle(
                                            color = if (grooveNum % 3 == 0) metallicLight.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f),
                                            radius = grooveRadii[idx],
                                            style = grooveStroke
                                        )
                                    }
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.12f),
                                        startAngle = -55f,
                                        sweepAngle = 38f,
                                        useCenter = false,
                                        topLeft = arcTopLeft,
                                        size = arcSize,
                                        style = arcStroke
                                    )
                                }
                            }
                    )

                    // Center artwork label medallion
                    Box(
                        modifier = Modifier
                            .size(labelSize)
                            .clip(CircleShape)
                            .border(2.dp, metallicLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        MochyArtworkImage(
                            track = track,
                            contentDescription = track.titleAr,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .size(spindleSize)
                                .clip(CircleShape)
                                .background(spindleBg)
                                .border(1.8.dp, metallicLight, CircleShape)
                        )
                    }
                }

                // Animated Metallic Brass Tonearm (GPU-only rotationZ + cached geometry)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = stageSize * 0.04f, top = stageSize * 0.03f)
                        .size(armW, armH)
                        .graphicsLayer {
                            rotationZ = tonearmAngleState.value
                        }
                        .drawWithCache {
                            val pivot = Offset(size.width * 0.76f, size.height * 0.12f)
                            val elbow = Offset(size.width * 0.56f, size.height * 0.68f)
                            val head = Offset(size.width * 0.30f, size.height * 0.86f)
                            val pivotRadius = (size.width * 0.12f).coerceIn(7.dp.toPx(), 12.dp.toPx())
                            val pivotBrush = Brush.radialGradient(
                                listOf(metallicLight, metallicAntique),
                                center = pivot,
                                radius = pivotRadius * 1.2f
                            )
                            val armStroke1 = (size.width * 0.042f).coerceIn(2.5.dp.toPx(), 4.dp.toPx())
                            val armStroke2 = (size.width * 0.048f).coerceIn(3.dp.toPx(), 4.5.dp.toPx())
                            val headW = (size.width * 0.15f).coerceIn(10.dp.toPx(), 14.dp.toPx())
                            val headH = (size.width * 0.11f).coerceIn(7.dp.toPx(), 10.dp.toPx())
                            val headTopLeft = Offset(head.x - headW / 2f, head.y - headH / 2f)
                            val headSize = Size(headW, headH)
                            val headRadius = CornerRadius(3.dp.toPx())

                            onDrawBehind {
                                drawCircle(brush = pivotBrush, radius = pivotRadius, center = pivot)
                                drawLine(color = metallicLight, start = pivot, end = elbow, strokeWidth = armStroke1, cap = StrokeCap.Round)
                                drawLine(color = metallicAntique, start = elbow, end = head, strokeWidth = armStroke2, cap = StrokeCap.Round)
                                drawRoundRect(color = accentColor, topLeft = headTopLeft, size = headSize, cornerRadius = headRadius)
                            }
                        }
                )
            }
        }
    }
}

// =========================================================================
// Skin 2: Editorial Sanctuary Poster Skin (Clean Art + Spectrum, No Duplicate Text)
// =========================================================================

/**
 * Skin 2: Editorial Sanctuary Poster Skin.
 * Clean visual artwork poster with subtle category badge & live audio spectrum (zero duplicate
 * title/artist text since MochySongInfoRow displays metadata below). Supports swipe, double-tap
 * exact-offset like burst, and long-press Studio.
 */
@Composable
fun SanctuaryPosterSkin(
    track: AudioTrackItem,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    fftLevels: FloatArray? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onDoubleTapLike: () -> Unit = {},
    onSwipeNext: () -> Unit = {},
    onSwipePrevious: () -> Unit = {},
    onLongPressStudio: () -> Unit = {}
) {
    val secondary = MaterialTheme.colorScheme.secondary
    val metallicLight = remember(secondary) { lerp(secondary, Color.White, 0.34f) }
    val deepScrim = remember(accentColor) { lerp(Color(0xFF06080B), accentColor, 0.24f) }
    val posterShape = remember { RoundedCornerShape(22.dp) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val posterSize = minOf(maxWidth, maxHeight).coerceIn(170.dp, 356.dp)

        MochyCoverGestureContainer(
            accentColor = accentColor,
            onDoubleTapLike = onDoubleTapLike,
            onSwipeNext = onSwipeNext,
            onSwipePrevious = onSwipePrevious,
            onLongPressStudio = onLongPressStudio,
            modifier = Modifier.size(posterSize)
        ) { dragOffsetX, _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val dx = dragOffsetX()
                        translationX = dx * 0.85f
                        rotationZ = (dx / 46f).coerceIn(-7f, 7f)
                    }
                    .shadow(
                        elevation = if (isPlaying) 18.dp else 8.dp,
                        shape = posterShape,
                        ambientColor = accentColor,
                        spotColor = accentColor
                    )
                    .clip(posterShape)
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(metallicLight.copy(alpha = 0.62f), accentColor.copy(alpha = 0.36f))
                        ),
                        shape = posterShape
                    )
            ) {
                MochyArtworkImage(
                    track = track,
                    contentDescription = track.titleAr,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to deepScrim.copy(alpha = 0.22f),
                                0.55f to Color.Transparent,
                                1.0f to deepScrim.copy(alpha = 0.72f)
                            )
                        )
                )

                // Subtle top category / live glass badge
                Surface(
                    shape = CircleShape,
                    color = deepScrim.copy(alpha = 0.68f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .border(0.75.dp, metallicLight.copy(alpha = 0.48f), CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (track.isLiveStream) Icons.Filled.Radio else Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = metallicLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (track.isLiveStream) "بث مباشر ٢٤/٧" else track.category.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Bottom live spectrum bar ribbon (clean visual feedback without duplicating title/artist)
                StudioSpectrumCanvas(
                    isPlaying = isPlaying,
                    barCount = 24,
                    liveBands = fftLevels,
                    primaryBarColor = lerp(accentColor, Color.White, 0.44f),
                    secondaryBarColor = metallicLight,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                        .height(24.dp)
                )
            }
        }
    }
}

// =========================================================================
// Skin 3: Studio Spectrum Waveform Visualizer Skin (Live FFT + Responsive)
// =========================================================================

/**
 * Skin 3: Studio Spectrum Waveform Visualizer Skin.
 * Responsive to available stage height so it never clips on compact screens, with full swipe,
 * exact-offset double-tap heart burst, and long-press Player Studio gestures.
 */
@Composable
fun WaveformStudioSkin(
    track: AudioTrackItem,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    fftLevels: FloatArray? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onDoubleTapLike: () -> Unit = {},
    onSwipeNext: () -> Unit = {},
    onSwipePrevious: () -> Unit = {},
    onLongPressStudio: () -> Unit = {}
) {
    val secondary = MaterialTheme.colorScheme.secondary
    val metallicLight = remember(secondary) { lerp(secondary, Color.White, 0.34f) }
    val gradTop = remember(accentColor) { lerp(Color(0xFF0A0F14), accentColor, 0.38f) }
    val gradMid = remember(accentColor) { lerp(Color(0xFF070B0F), accentColor, 0.24f) }
    val gradBottom = remember(accentColor) { lerp(Color(0xFF050709), accentColor, 0.12f) }
    val cardShape = remember { RoundedCornerShape(22.dp) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val cardWidth = maxWidth.coerceAtMost(360.dp)
        val cardHeight = minOf(maxHeight, 296.dp).coerceAtLeast(180.dp)
        val medallionSize = (cardHeight * 0.39f).coerceIn(66.dp, 118.dp)
        val spectrumHeight = (cardHeight * 0.23f).coerceIn(36.dp, 64.dp)
        val innerPad = if (cardHeight < 225.dp) 14.dp else 18.dp

        MochyCoverGestureContainer(
            accentColor = accentColor,
            onDoubleTapLike = onDoubleTapLike,
            onSwipeNext = onSwipeNext,
            onSwipePrevious = onSwipePrevious,
            onLongPressStudio = onLongPressStudio,
            modifier = Modifier.size(width = cardWidth, height = cardHeight)
        ) { dragOffsetX, _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val dx = dragOffsetX()
                        translationX = dx * 0.80f
                        rotationZ = (dx / 50f).coerceIn(-6f, 6f)
                    }
                    .clip(cardShape)
                    .background(Brush.verticalGradient(listOf(gradTop, gradMid, gradBottom)))
                    .border(
                        width = 1.dp,
                        color = metallicLight.copy(alpha = 0.45f),
                        shape = cardShape
                    )
                    .padding(innerPad)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = metallicLight,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "موجات استوديو رقيم",
                                style = MaterialTheme.typography.labelMedium,
                                color = metallicLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isPlaying) "يعمل الآن" else "جاهز",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(medallionSize)
                            .clip(CircleShape)
                            .border(2.2.dp, metallicLight, CircleShape)
                    ) {
                        MochyArtworkImage(
                            track = track,
                            contentDescription = track.titleAr,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    StudioSpectrumCanvas(
                        isPlaying = isPlaying,
                        barCount = 28,
                        liveBands = fftLevels,
                        primaryBarColor = lerp(accentColor, Color.White, 0.42f),
                        secondaryBarColor = metallicLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(spectrumHeight)
                    )
                }
            }
        }
    }
}

/**
 * Live PCM FFT / Harmonic Spectrum Canvas.
 * When [liveBands] provides normalized `0f..1f` FFT magnitudes during playback, bars animate with
 * real audio frequencies using studio fast-attack / smooth-release damping; otherwise smoothly
 * falls back to calm harmonic waves (playing) or resting idle heights (paused).
 */
@Composable
internal fun StudioSpectrumCanvas(
    isPlaying: Boolean,
    barCount: Int,
    modifier: Modifier = Modifier,
    liveBands: FloatArray? = null,
    primaryBarColor: Color = lerp(MaterialTheme.colorScheme.primary, Color.White, 0.40f),
    secondaryBarColor: Color = lerp(MaterialTheme.colorScheme.secondary, Color.White, 0.34f)
) {
    // Keep State reference and read strictly inside Canvas draw phase — ZERO recompositions at 60/120Hz!
    val phaseState = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "studio_wave")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
    } else {
        null
    }

    val playWeightState = animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 340),
        label = "studio_wave_energy"
    )
    val latestLiveBands = rememberUpdatedState(liveBands)
    val smoothedLevels = remember(barCount) { FloatArray(barCount) { 0.18f } }

    Canvas(modifier = modifier) {
        val phase = phaseState?.value ?: 0f
        val playWeight = playWeightState.value
        val gap = 4.dp.toPx()
        val totalGaps = gap * (barCount - 1)
        val barW = ((size.width - totalGaps) / barCount).coerceAtLeast(2.dp.toPx())
        val midY = size.height / 2f
        val corner = CornerRadius(barW / 2f, barW / 2f)

        val bands = latestLiveBands.value
        var hasLiveEnergy = false
        if (isPlaying && bands != null && bands.isNotEmpty()) {
            for (bIdx in bands.indices) {
                if (bands[bIdx] > 0.015f) {
                    hasLiveEnergy = true
                    break
                }
            }
        }

        val bandLastIndex = (bands?.size ?: 1) - 1
        val barDenom = (barCount - 1).coerceAtLeast(1).toFloat()

        for (i in 0 until barCount) {
            val centerFactor = 1f - abs((i - barCount / 2f) / (barCount / 2f)) * 0.42f
            val restFraction = 0.15f + 0.13f * centerFactor
            val activeFraction = when {
                hasLiveEnergy && bands != null -> {
                    val samplePos = (i.toFloat() / barDenom) * bandLastIndex.coerceAtLeast(0)
                    val lo = samplePos.toInt().coerceIn(0, bandLastIndex.coerceAtLeast(0))
                    val hi = (lo + 1).coerceAtMost(bandLastIndex.coerceAtLeast(0))
                    val frac = samplePos - lo
                    val fftSample = (bands[lo] + (bands[hi] - bands[lo]) * frac).coerceIn(0f, 1f)
                    (0.14f + 0.86f * fftSample * (0.72f + 0.28f * centerFactor)).coerceIn(0.14f, 1f)
                }

                isPlaying -> {
                    val wave = 0.5f + 0.5f * sin(phase + i * 0.58f)
                    val harmonic = 0.5f + 0.5f * sin(phase * 1.7f - i * 0.35f)
                    (0.20f + 0.78f * (wave * 0.65f + harmonic * 0.35f) * centerFactor).coerceIn(0.15f, 1f)
                }

                else -> restFraction
            }

            val prev = smoothedLevels[i]
            val current = if (isPlaying) {
                val smoothAlpha = if (activeFraction > prev) 0.55f else 0.24f
                prev + (activeFraction - prev) * smoothAlpha
            } else {
                restFraction + (prev - restFraction) * playWeight
            }
            smoothedLevels[i] = current

            val barH = size.height * current
            val left = i * (barW + gap)
            val isAccentSecondary = i % 4 == 0
            drawRoundRect(
                color = if (isAccentSecondary) secondaryBarColor else primaryBarColor,
                topLeft = Offset(left, midY - barH / 2f),
                size = Size(barW, barH),
                cornerRadius = corner
            )
        }
    }
}

// =========================================================================
// Synchronized Follow-Along Arabic Text / Lyrics Card
// =========================================================================

/**
 * Synchronized Follow-Along Arabic Text / Lyrics View (inspired by Mochy Music).
 * Automatically highlights the current verse/phrase and lets users tap any line to seek!
 */
@Composable
fun SyncedTextLyricsCard(
    lines: List<SyncedTextLine>,
    progressFraction: Float,
    canSeek: Boolean,
    onSeekToFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
    darkOverlayMode: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val activeIdx = lines.indexOfLast { progressFraction >= it.fraction - 0.02f }.coerceAtLeast(0)
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val titleColor = if (darkOverlayMode) Color.White else accentColor
    val hintColor = if (darkOverlayMode) Color.White.copy(alpha = 0.68f) else MaterialTheme.colorScheme.onSurfaceVariant
    val activeTextColor = if (darkOverlayMode) Color.White else accentColor
    val inactiveTextColor = if (darkOverlayMode) Color.White.copy(alpha = 0.56f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
    val noteActiveColor = if (darkOverlayMode) lerp(secondaryColor, Color.White, 0.32f) else secondaryColor
    val activeLineTint = if (darkOverlayMode) accentColor.copy(alpha = 0.24f) else accentColor.copy(alpha = 0.13f)

    val cardContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "النص المتزامن",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                if (canSeek) {
                    Text(
                        text = "اضغط أي سطر للانتقال إليه",
                        style = MaterialTheme.typography.labelSmall,
                        color = hintColor
                    )
                }
            }

            if (lines.isEmpty()) {
                Text(
                    text = "استمتع بالاستماع — يدعم هذا المقطع الصوت النقي ومختبر المعادل الصوتي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = hintColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            } else {
                lines.forEachIndexed { idx, line ->
                    val isCurrent = idx == activeIdx
                    val bg by animateColorAsState(
                        targetValue = if (isCurrent) activeLineTint else Color.Transparent,
                        label = "lyric_bg_$idx"
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = canSeek) { onSeekToFraction(line.fraction) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = line.textAr,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = if (isCurrent) 21.sp else 18.sp,
                                    lineHeight = 32.sp
                                ),
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) activeTextColor else inactiveTextColor
                            )
                            if (!line.noteAr.isNullOrBlank()) {
                                Text(
                                    text = line.noteAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) noteActiveColor else hintColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (darkOverlayMode) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Black.copy(alpha = 0.28f),
            modifier = modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            cardContent()
        }
    } else {
        SoftNeumorphCard(
            cornerRadius = 22.dp,
            modifier = modifier.fillMaxWidth()
        ) {
            cardContent()
        }
    }
}

// =========================================================================
// Hardware Audio Lab & Equalizer Panel (Theme-Adaptive for Emerald & Lapis)
// =========================================================================

/**
 * Hardware Audio Lab & Equalizer Panel (5-band EQ, Islamic acoustic presets, Bass Boost,
 * Sanctuary Reverb, and real Listening Statistics).
 */
@Composable
fun AudioLabEqualizerPanel(
    fxState: AudioFxState,
    totalListeningSeconds: Long,
    localTrackCount: Int,
    favoritesCount: Int,
    onSelectPreset: (AudioEqPreset) -> Unit,
    onBandGainChange: (Int, Float) -> Unit,
    onBassChange: (Int) -> Unit,
    onReverbToggle: (Boolean) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val primary = MaterialTheme.colorScheme.primary
    val statsCardSurface = lerp(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.primaryContainer,
        if (isDark) 0.45f else 0.55f
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Acoustic Presets Row
        SoftNeumorphCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = primary)
                        Column {
                            Text(
                                text = "الأوضاع الصوتية الذكية",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = fxState.preset.subtitleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (fxState.hardwareAttached) primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (fxState.hardwareAttached) "DSP نشط" else "جاهز عند التشغيل",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (fxState.hardwareAttached) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AudioEqPreset.entries, key = { it.id }) { preset ->
                        val selected = fxState.preset == preset
                        Surface(
                            onClick = { onSelectPreset(preset) },
                            shape = CircleShape,
                            color = if (selected) primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.testTag("eq_preset_${preset.id}")
                        ) {
                            Text(
                                text = preset.labelAr,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5-Band Interactive Equalizer
        SoftNeumorphCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "معادل الترددات الخماسي (5-Band EQ)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                fxState.bandGainsDb.forEachIndexed { idx, gainDb ->
                    val label = fxState.bandLabels.getOrElse(idx) { "${idx + 1}" }
                    val gainSign = if (gainDb > 0.05f) "+" else ""
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(56.dp)
                        )
                        Slider(
                            value = gainDb,
                            onValueChange = { onBandGainChange(idx, it) },
                            valueRange = -12f..12f,
                            colors = SliderDefaults.colors(
                                thumbColor = primary,
                                activeTrackColor = primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$gainSign${toArabicDigits(gainDb.roundToInt())} dB",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = primary,
                            modifier = Modifier.width(48.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        // Bass Boost + Sanctuary Hall Reverb
        SoftNeumorphCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تعزيز الجهير (Bass Boost)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${toArabicDigits((fxState.bassStrength / 10f).roundToInt())}٪",
                        style = MaterialTheme.typography.labelLarge,
                        color = primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = fxState.bassStrength.toFloat(),
                    onValueChange = { onBassChange(it.roundToInt()) },
                    valueRange = 0f..1000f,
                    colors = SliderDefaults.colors(
                        thumbColor = primary,
                        activeTrackColor = primary
                    ),
                    modifier = Modifier.testTag("eq_bass_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(primary.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SpatialAudioOff,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "الصدى المحيطي",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "يضيف امتداداً صوتياً دافئاً وعمقاً محيطياً للمقاطع الصوتية",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = fxState.reverbEnabled,
                        onCheckedChange = onReverbToggle,
                        modifier = Modifier.testTag("eq_reverb_switch")
                    )
                }
            }
        }

        // Listening Stats Summary Card
        SoftNeumorphCard(
            cornerRadius = 22.dp,
            surfaceColor = statsCardSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val mins = (totalListeningSeconds / 60L).toInt()
                AudioStatPill(
                    icon = Icons.Filled.Headphones,
                    value = "${toArabicDigits(mins)} د",
                    label = "وقت الاستماع"
                )
                AudioStatPill(
                    icon = Icons.Filled.MusicNote,
                    value = toArabicDigits(localTrackCount),
                    label = "ملفاتي المحلية"
                )
                AudioStatPill(
                    icon = Icons.Filled.GraphicEq,
                    value = toArabicDigits(favoritesCount),
                    label = "المفضلة الصوتية"
                )
            }
        }
    }
}

@Composable
private fun AudioStatPill(
    icon: ImageVector,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
