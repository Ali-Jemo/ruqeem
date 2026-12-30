package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.service.AudioRepeatMode
import com.example.service.AudioTimelineState
import com.example.ui.theme.LocalUiSurfaceStyle
import kotlinx.coroutines.flow.StateFlow

/**
 * GPU-cached Adaptive Surface Bevel:
 * - Soft Neumorph mode ([flat] = false): dual-light porcelain bevel with luminous specular top-start
 *   highlight and subtle ambient cast edge (zero Gaussian blur lag).
 * - Crisp Flat mode ([flat] = true): ultra-clean architectural flat surface with refined hairline border.
 */
fun Modifier.softNeumorphBevel(
    cornerRadius: Dp = 22.dp,
    surfaceColor: Color,
    isDark: Boolean,
    accentRim: Color? = null,
    flat: Boolean = false
): Modifier = this.drawWithCache {
    val radiusPx = cornerRadius.toPx()
    val corner = CornerRadius(radiusPx, radiusPx)

    if (flat) {
        val hairlinePx = 0.9.dp.toPx()
        val flatBorderColor = accentRim?.copy(alpha = if (isDark) 0.42f else 0.36f)
            ?: if (isDark) Color.White.copy(alpha = 0.09f) else Color(0xFF0A4736).copy(alpha = 0.11f)
        onDrawBehind {
            drawRoundRect(color = surfaceColor, cornerRadius = corner)
            drawRoundRect(
                color = flatBorderColor,
                topLeft = Offset(hairlinePx / 2f, hairlinePx / 2f),
                size = Size(size.width - hairlinePx, size.height - hairlinePx),
                cornerRadius = corner,
                style = Stroke(width = hairlinePx)
            )
        }
    } else {
        val strokePx = 1.25.dp.toPx()
        val outerShadowOffset = 2.dp.toPx()

        val topLight = if (isDark) Color.White.copy(alpha = 0.11f) else Color.White.copy(alpha = 0.94f)
        val bottomShadow = if (isDark) Color.Black.copy(alpha = 0.52f) else Color(0xFF0A4736).copy(alpha = 0.10f)
        val midBevel = accentRim?.copy(alpha = if (isDark) 0.22f else 0.16f)
            ?: if (isDark) Color.White.copy(alpha = 0.04f) else Color(0xFF0D7A5F).copy(alpha = 0.06f)

        val sheenBrush = Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.04f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.14f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.72f),
                    surfaceColor.copy(alpha = 0.0f),
                    Color(0xFF0A5C44).copy(alpha = 0.025f)
                )
            },
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )

        val rimBrush = Brush.linearGradient(
            colors = listOf(topLight, midBevel, bottomShadow),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )

        val castShadowColor = if (isDark) Color.Black.copy(alpha = 0.34f) else Color(0xFF083E2E).copy(alpha = 0.06f)

        onDrawBehind {
            drawRoundRect(
                color = castShadowColor,
                topLeft = Offset(0f, outerShadowOffset),
                size = Size(size.width, size.height),
                cornerRadius = corner
            )
            drawRoundRect(
                color = surfaceColor,
                cornerRadius = corner
            )
            drawRoundRect(
                brush = sheenBrush,
                cornerRadius = corner
            )
            drawRoundRect(
                brush = rimBrush,
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = corner,
                style = Stroke(width = strokePx)
            )
        }
    }
}

/**
 * GPU-cached Recessed / Inset Well (supports Soft Neumorph and Crisp Flat modes).
 */
fun Modifier.softNeumorphInset(
    cornerRadius: Dp = 18.dp,
    wellColor: Color,
    isDark: Boolean,
    flat: Boolean = false
): Modifier = this.drawWithCache {
    val radiusPx = cornerRadius.toPx()
    val corner = CornerRadius(radiusPx, radiusPx)

    if (flat) {
        val hairlinePx = 0.85.dp.toPx()
        val borderColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF0A4736).copy(alpha = 0.09f)
        onDrawBehind {
            drawRoundRect(color = wellColor, cornerRadius = corner)
            drawRoundRect(
                color = borderColor,
                topLeft = Offset(hairlinePx / 2f, hairlinePx / 2f),
                size = Size(size.width - hairlinePx, size.height - hairlinePx),
                cornerRadius = corner,
                style = Stroke(width = hairlinePx)
            )
        }
    } else {
        val strokePx = 1.15.dp.toPx()
        val innerTopShadow = if (isDark) Color.Black.copy(alpha = 0.50f) else Color(0xFF0A4736).copy(alpha = 0.11f)
        val innerBottomLight = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.90f)

        val depthGradient = Brush.verticalGradient(
            colors = if (isDark) {
                listOf(Color.Black.copy(alpha = 0.24f), Color.Transparent)
            } else {
                listOf(Color(0xFF0A4736).copy(alpha = 0.045f), Color.Transparent)
            },
            startY = 0f,
            endY = size.height * 0.45f
        )

        val rimBrush = Brush.linearGradient(
            colors = listOf(innerTopShadow, Color.Transparent, innerBottomLight),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )

        onDrawBehind {
            drawRoundRect(color = wellColor, cornerRadius = corner)
            drawRoundRect(brush = depthGradient, cornerRadius = corner)
            drawRoundRect(
                brush = rimBrush,
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = corner,
                style = Stroke(width = strokePx)
            )
        }
    }
}

/**
 * Tactile circular medallion (supports Soft Neumorph and Crisp Flat modes).
 */
fun Modifier.softNeumorphCircle(
    fillColor: Color,
    isDark: Boolean,
    accentRim: Color? = null,
    flat: Boolean = false
): Modifier = this.drawWithCache {
    if (flat) {
        val strokePx = 1.dp.toPx()
        val flatRim = accentRim?.copy(alpha = if (isDark) 0.30f else 0.24f)
            ?: if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF084232).copy(alpha = 0.10f)
        onDrawBehind {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = fillColor, radius = radius, center = center)
            drawCircle(
                color = flatRim,
                radius = radius - strokePx / 2f,
                center = center,
                style = Stroke(width = strokePx)
            )
        }
    } else {
        val strokePx = 1.35.dp.toPx()
        val shadowOffset = 2.5.dp.toPx()
        val topLight = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.95f)
        val bottomShadow = if (isDark) Color.Black.copy(alpha = 0.55f) else Color(0xFF084232).copy(alpha = 0.12f)
        val castShadow = if (isDark) Color.Black.copy(alpha = 0.36f) else Color(0xFF084232).copy(alpha = 0.08f)

        val rimBrush = Brush.linearGradient(
            colors = listOf(
                topLight,
                accentRim?.copy(alpha = if (isDark) 0.25f else 0.18f) ?: Color.Transparent,
                bottomShadow
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )

        val highlightSheen = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.09f else 0.55f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.30f, size.height * 0.26f),
            radius = size.minDimension * 0.65f
        )

        onDrawBehind {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = castShadow,
                radius = radius,
                center = Offset(center.x, center.y + shadowOffset)
            )
            drawCircle(color = fillColor, radius = radius, center = center)
            drawCircle(brush = highlightSheen, radius = radius, center = center)
            drawCircle(
                brush = rimBrush,
                radius = radius - strokePx / 2f,
                center = center,
                style = Stroke(width = strokePx)
            )
        }
    }
}

/**
 * Convenience Adaptive Card automatically respecting [LocalUiSurfaceStyle] (Soft Neumorph vs Crisp Flat).
 */
@Composable
fun SoftNeumorphCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    accentRim: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val isFlat = LocalUiSurfaceStyle.current == UiSurfaceStyle.CRISP_FLAT
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val bevelMod = Modifier.softNeumorphBevel(
        cornerRadius = cornerRadius,
        surfaceColor = surfaceColor,
        isDark = isDark,
        accentRim = accentRim,
        flat = isFlat
    )

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = shape,
            color = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = modifier
                .pressBounce(interactionSource, pressedScale = 0.982f)
                .then(bevelMod),
            content = content
        )
    } else {
        Surface(
            shape = shape,
            color = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = modifier.then(bevelMod),
            content = content
        )
    }
}

/**
 * Event-driven concentric liquid halo. Fires for 440ms on tap and consumes ZERO CPU when idle.
 */
@Composable
fun FluidTapHalo(
    triggerKey: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
            )
        }
    }

    if (progress.value < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val p = progress.value
            val alpha = (1f - p) * 0.45f
            val r1 = size.minDimension * (0.34f + 0.16f * p)
            val r2 = size.minDimension * (0.28f + 0.21f * p)
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = r1,
                style = Stroke(width = 2.5.dp.toPx() * (1f - p * 0.5f))
            )
            drawCircle(
                color = color.copy(alpha = alpha * 0.65f),
                radius = r2,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}

/**
 * Soothing 4-bar fluid audio waveform. Runs ONLY while [isPlaying] is true.
 */
@Composable
fun FluidWaveformBars(
    isPlaying: Boolean,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    if (!isPlaying) {
        Canvas(modifier = modifier.width(21.dp).height(18.dp)) {
            val barW = 3.dp.toPx()
            val gap = 3.dp.toPx()
            val corner = CornerRadius(barW / 2f, barW / 2f)
            val idleColor = barColor.copy(alpha = 0.7f)
            val heights = floatArrayOf(0.34f, 0.68f, 0.50f, 0.28f)
            for (i in 0..3) {
                val h = size.height * heights[i]
                drawRoundRect(
                    color = idleColor,
                    topLeft = Offset(i * (barW + gap), (size.height - h) / 2f),
                    size = Size(barW, h),
                    cornerRadius = corner
                )
            }
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "fluid_audio_bars")
    val b1 = transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar1"
    )
    val b2 = transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar2"
    )
    val b3 = transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar3"
    )
    val b4 = transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(470, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar4"
    )

    // Reads animated floats strictly inside the Draw phase — zero recomposition or layout passes!
    Canvas(modifier = modifier.width(21.dp).height(18.dp)) {
        val barW = 3.dp.toPx()
        val gap = 3.dp.toPx()
        val corner = CornerRadius(barW / 2f, barW / 2f)
        val minH = 4.dp.toPx()
        val fractions = floatArrayOf(b1.value, b2.value, b3.value, b4.value)
        for (i in 0..3) {
            val h = (size.height * fractions[i]).coerceAtLeast(minH)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(i * (barW + gap), (size.height - h) / 2f),
                size = Size(barW, h),
                cornerRadius = corner
            )
        }
    }
}

fun formatSleepTimerMmSsAr(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return toArabicDigits("%02d:%02d".format(m, s))
}

/**
 * Mochy-Inspired Floating Sanctuary Mini-Player Pill:
 * - Adapts automatically to both Emerald Islamic and Lapis Sumerian palettes (Light & Dark)
 * - Displays track artwork + live waveform overlay, marquee-safe title/artist, repeat & sleep badges
 * - Supports horizontal swipe to skip Previous/Next, Play/Pause, Next, Stop, and tap to open Audio Studio
 * - Renders an isolated thin bottom progress hairline so timeline ticks never recompose parent screens
 */
@Composable
fun FloatingSanctuaryAudioPill(
    audioState: AudioPlaybackState,
    sleepTimerRemainingFlow: StateFlow<Int>? = null,
    onTogglePauseResume: () -> Unit,
    onStop: () -> Unit,
    onOpenStudio: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    timelineFlow: StateFlow<AudioTimelineState>? = null,
    artworkRes: Int? = null,
    artworkUrl: String? = null,
    onNextTrack: (() -> Unit)? = null,
    onPreviousTrack: (() -> Unit)? = null
) {
    val visible = audioState.isActive
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val pillStart = if (isDark) {
        lerp(Color(0xFF0E1318), primary, 0.34f)
    } else {
        lerp(Color(0xFF06231B), primary, 0.72f)
    }
    val pillEnd = if (isDark) {
        lerp(Color(0xFF141B22), primary, 0.50f)
    } else {
        primary
    }
    val accentTint = lerp(Color.White, secondary, 0.32f)
    val interactionSource = remember { MutableInteractionSource() }
    val context = LocalContext.current

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(spring(dampingRatio = 0.78f, stiffness = 360f)) { it } + fadeIn(tween(180)),
        exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(140)),
        modifier = modifier
    ) {
        Surface(
            onClick = { onOpenStudio?.invoke() },
            enabled = onOpenStudio != null,
            interactionSource = interactionSource,
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            shadowElevation = if (isDark) 8.dp else 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .pressBounce(interactionSource, pressedScale = 0.975f)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.horizontalGradient(listOf(pillStart, pillEnd)))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.28f), secondary.copy(alpha = 0.32f))
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .let { mod ->
                    if (onNextTrack != null || onPreviousTrack != null) {
                        mod.pointerInput(onNextTrack, onPreviousTrack) {
                            var dragTotal = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { dragTotal = 0f },
                                onHorizontalDrag = { _, dragAmount -> dragTotal += dragAmount },
                                onDragEnd = {
                                    if (dragTotal > 68f) {
                                        onNextTrack?.invoke()
                                    } else if (dragTotal < -68f) {
                                        onPreviousTrack?.invoke()
                                    }
                                    dragTotal = 0f
                                }
                            )
                        }
                    } else {
                        mod
                    }
                }
                .testTag("floating_audio_pill")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val effectiveArt = artworkUrl?.takeIf { it.isNotBlank() } ?: artworkRes
                            if (effectiveArt != null) {
                                val req = remember(effectiveArt, context) {
                                    ImageRequest.Builder(context)
                                        .data(effectiveArt)
                                        .crossfade(120)
                                        .build()
                                }
                                AsyncImage(
                                    model = req,
                                    contentDescription = audioState.titleAr,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.36f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (audioState.isBuffering) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        FluidWaveformBars(
                                            isPlaying = audioState.isPlaying,
                                            barColor = accentTint
                                        )
                                    }
                                }
                            } else if (audioState.isBuffering) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                FluidWaveformBars(
                                    isPlaying = audioState.isPlaying,
                                    barColor = accentTint
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = when {
                                        audioState.isBuffering -> "جاري التحضير..."
                                        audioState.isPaused -> "متوقف مؤقتاً"
                                        audioState.artistAr.isNotBlank() -> audioState.artistAr
                                        else -> "يعمل الآن"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentTint,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (audioState.repeatMode != AudioRepeatMode.OFF) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Repeat,
                                            contentDescription = null,
                                            tint = Color(0xFFFFE599),
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = audioState.repeatMode.shortBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFFE599),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (sleepTimerRemainingFlow != null && audioState.sleepTimerMinutes > 0) {
                                    IsolatedSleepTimerChip(
                                        sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                                        tint = accentTint
                                    )
                                }
                            }
                            Text(
                                text = audioState.titleAr.ifBlank { "استوديو رقيم الصوتي" },
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onTogglePauseResume,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.20f))
                                .testTag("floating_audio_play_pause_btn")
                        ) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "استئناف التشغيل",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (onNextTrack != null) {
                            IconButton(
                                onClick = onNextTrack,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.13f))
                                    .testTag("floating_audio_next_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipNext,
                                    contentDescription = "التالي",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onStop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.11f))
                                .testTag("floating_audio_stop_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = "إيقاف الصوت",
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                if (timelineFlow != null) {
                    IsolatedMiniPillProgressBar(
                        timelineFlow = timelineFlow,
                        accentColor = accentTint
                    )
                }
            }
        }
    }
}

@Composable
private fun IsolatedMiniPillProgressBar(
    timelineFlow: StateFlow<AudioTimelineState>,
    accentColor: Color
) {
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    val progress = if (timeline.isLiveStream) 1f else timeline.progressFraction
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .background(Color.White.copy(alpha = 0.14f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(2.5.dp)
                .background(accentColor.copy(alpha = 0.92f))
        )
    }
}

@Composable
fun IsolatedSleepTimerChip(
    sleepTimerRemainingFlow: StateFlow<Int>,
    tint: Color = Color(0xFFA7F7DB),
    bgColor: Color = Color.White.copy(alpha = 0.16f)
) {
    val remSec by sleepTimerRemainingFlow.collectAsStateWithLifecycle()
    if (remSec <= 0) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 1.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Bedtime,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(10.dp)
        )
        Text(
            text = formatSleepTimerMmSsAr(remSec),
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.Bold
        )
    }
}
