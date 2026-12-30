package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.service.AudioRepeatMode
import com.example.service.AudioTimelineState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalUiSurfaceStyle
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Resolves the effective corner radius for the active [UiSurfaceStyle].
 */
fun UiSurfaceStyle.resolveCornerRadius(base: Dp): Dp = when (this) {
    UiSurfaceStyle.ARCHITECTURAL_SHARP -> (base * 0.42f).coerceAtLeast(6.dp)
    UiSurfaceStyle.PILLOW_PLUSH -> (base * 1.24f).coerceAtMost(32.dp)
    else -> base
}

/**
 * GPU-cached Adaptive Surface Renderer supporting all 7 Raqeem visual styles:
 * Soft Neumorph, Crisp Flat, Frosted Glass, Neon Aura, Royal Ornate, Architectural Sharp, and Pillow Plush.
 */
fun Modifier.softNeumorphBevel(
    cornerRadius: Dp = 22.dp,
    surfaceColor: Color,
    isDark: Boolean,
    accentRim: Color? = null,
    flat: Boolean = false,
    style: UiSurfaceStyle = if (flat) UiSurfaceStyle.CRISP_FLAT else UiSurfaceStyle.SOFT_NEUMORPH,
    primaryAccent: Color = Color(0xFF0A7A59),
    secondaryAccent: Color = Color(0xFFB88A36)
): Modifier = this.drawWithCache {
    val effectiveCorner = style.resolveCornerRadius(cornerRadius)
    val radiusPx = effectiveCorner.toPx()
    val corner = CornerRadius(radiusPx, radiusPx)
    val goldLight = Color(0xFFDFBC74)
    val goldAntique = Color(0xFFB88A36)

    when (style) {
        UiSurfaceStyle.CRISP_FLAT -> {
            val hairlinePx = 0.9.dp.toPx()
            val flatBorderColor = accentRim?.copy(alpha = if (isDark) 0.42f else 0.36f)
                ?: if (isDark) Color.White.copy(alpha = 0.10f) else primaryAccent.copy(alpha = 0.14f)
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
        }

        UiSurfaceStyle.FROSTED_GLASS -> {
            val strokePx = 1.dp.toPx()
            val glassFill = surfaceColor.copy(alpha = if (isDark) 0.70f else 0.80f)
            val topGloss = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = if (isDark) 0.11f else 0.72f),
                    0.42f to Color.White.copy(alpha = if (isDark) 0.02f else 0.12f),
                    1.0f to Color.Transparent
                )
            )
            val glassRim = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.32f else 0.95f),
                    (accentRim ?: primaryAccent).copy(alpha = if (isDark) 0.24f else 0.22f),
                    Color.White.copy(alpha = if (isDark) 0.08f else 0.45f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            onDrawBehind {
                drawRoundRect(color = glassFill, cornerRadius = corner)
                drawRoundRect(brush = topGloss, cornerRadius = corner)
                drawRoundRect(
                    brush = glassRim,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = corner,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.NEON_AURA -> {
            val strokePx = 1.35.dp.toPx()
            val auraGlow = Brush.radialGradient(
                colors = listOf(
                    (accentRim ?: primaryAccent).copy(alpha = if (isDark) 0.18f else 0.10f),
                    secondaryAccent.copy(alpha = if (isDark) 0.06f else 0.03f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.18f, size.height * 0.12f),
                radius = size.maxDimension * 0.75f
            )
            val neonRim = Brush.linearGradient(
                colors = listOf(
                    (accentRim ?: primaryAccent).copy(alpha = if (isDark) 0.78f else 0.62f),
                    secondaryAccent.copy(alpha = if (isDark) 0.62f else 0.45f),
                    (accentRim ?: primaryAccent).copy(alpha = if (isDark) 0.42f else 0.34f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            onDrawBehind {
                drawRoundRect(color = surfaceColor, cornerRadius = corner)
                drawRoundRect(brush = auraGlow, cornerRadius = corner)
                drawRoundRect(
                    brush = neonRim,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = corner,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.ROYAL_ORNATE -> {
            val strokePx = 1.2.dp.toPx()
            val goldWash = Brush.linearGradient(
                colors = listOf(
                    goldLight.copy(alpha = if (isDark) 0.08f else 0.09f),
                    Color.Transparent,
                    goldAntique.copy(alpha = if (isDark) 0.05f else 0.04f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            val goldRim = Brush.linearGradient(
                colors = listOf(
                    goldLight.copy(alpha = if (isDark) 0.72f else 0.80f),
                    goldAntique.copy(alpha = if (isDark) 0.55f else 0.62f),
                    goldLight.copy(alpha = if (isDark) 0.68f else 0.75f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            val showCorners = size.minDimension >= 48.dp.toPx()
            val dotInset = 9.dp.toPx()
            val dotRadius = 1.8.dp.toPx()
            val dotColor = goldLight.copy(alpha = if (isDark) 0.55f else 0.65f)
            onDrawBehind {
                drawRoundRect(color = surfaceColor, cornerRadius = corner)
                drawRoundRect(brush = goldWash, cornerRadius = corner)
                drawRoundRect(
                    brush = goldRim,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = corner,
                    style = Stroke(width = strokePx)
                )
                if (showCorners) {
                    drawCircle(color = dotColor, radius = dotRadius, center = Offset(dotInset, dotInset))
                    drawCircle(color = dotColor, radius = dotRadius, center = Offset(size.width - dotInset, dotInset))
                    drawCircle(color = dotColor, radius = dotRadius, center = Offset(dotInset, size.height - dotInset))
                    drawCircle(color = dotColor, radius = dotRadius, center = Offset(size.width - dotInset, size.height - dotInset))
                }
            }
        }

        UiSurfaceStyle.ARCHITECTURAL_SHARP -> {
            val strokePx = 1.35.dp.toPx()
            val frameColor = (accentRim ?: primaryAccent).copy(alpha = if (isDark) 0.44f else 0.36f)
            val stripeW = 2.8.dp.toPx()
            val showAccentBar = size.minDimension >= 50.dp.toPx()
            val barColor = (accentRim ?: primaryAccent).copy(alpha = if (isDark) 0.80f else 0.75f)
            onDrawBehind {
                drawRoundRect(color = surfaceColor, cornerRadius = corner)
                if (showAccentBar) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(size.width - stripeW - strokePx, radiusPx * 0.6f),
                        size = Size(stripeW, (size.height - radiusPx * 1.2f).coerceAtLeast(8f)),
                        cornerRadius = CornerRadius(stripeW / 2f, stripeW / 2f)
                    )
                }
                drawRoundRect(
                    color = frameColor,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = corner,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.PILLOW_PLUSH -> {
            val strokePx = 0.9.dp.toPx()
            val plushTint = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(
                        primaryAccent.copy(alpha = 0.08f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.12f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.75f),
                        primaryAccent.copy(alpha = 0.03f),
                        secondaryAccent.copy(alpha = 0.04f)
                    )
                }
            )
            val plushRim = (accentRim ?: primaryAccent).copy(alpha = if (isDark) 0.24f else 0.18f)
            onDrawBehind {
                drawRoundRect(color = surfaceColor, cornerRadius = corner)
                drawRoundRect(brush = plushTint, cornerRadius = corner)
                drawRoundRect(
                    color = plushRim,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = corner,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.SOFT_NEUMORPH -> {
            val strokePx = 1.dp.toPx()

            val topLight = if (isDark) Color.White.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.92f)
            val bottomShadow = if (isDark) Color.Black.copy(alpha = 0.42f) else primaryAccent.copy(alpha = 0.14f)
            val midBevel = accentRim?.copy(alpha = if (isDark) 0.24f else 0.18f)
                ?: if (isDark) Color.White.copy(alpha = 0.05f) else primaryAccent.copy(alpha = 0.08f)

            val sheenBrush = Brush.linearGradient(
                colors = if (isDark) {
                    listOf(
                        Color.White.copy(alpha = 0.035f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.10f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.60f),
                        surfaceColor.copy(alpha = 0.0f),
                        primaryAccent.copy(alpha = 0.025f)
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

            onDrawBehind {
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
}

/**
 * GPU-cached Recessed / Inset Well supporting all 7 Raqeem visual styles.
 */
fun Modifier.softNeumorphInset(
    cornerRadius: Dp = 18.dp,
    wellColor: Color,
    isDark: Boolean,
    flat: Boolean = false,
    style: UiSurfaceStyle = if (flat) UiSurfaceStyle.CRISP_FLAT else UiSurfaceStyle.SOFT_NEUMORPH,
    primaryAccent: Color = Color(0xFF0A7A59),
    secondaryAccent: Color = Color(0xFFB88A36)
): Modifier = this.drawWithCache {
    val effectiveCorner = style.resolveCornerRadius(cornerRadius)
    val radiusPx = effectiveCorner.toPx()
    val corner = CornerRadius(radiusPx, radiusPx)

    when (style) {
        UiSurfaceStyle.CRISP_FLAT, UiSurfaceStyle.ARCHITECTURAL_SHARP -> {
            val hairlinePx = if (style == UiSurfaceStyle.ARCHITECTURAL_SHARP) 1.2.dp.toPx() else 0.85.dp.toPx()
            val borderColor = if (style == UiSurfaceStyle.ARCHITECTURAL_SHARP) {
                primaryAccent.copy(alpha = if (isDark) 0.36f else 0.28f)
            } else if (isDark) {
                Color.White.copy(alpha = 0.08f)
            } else {
                primaryAccent.copy(alpha = 0.11f)
            }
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
        }

        UiSurfaceStyle.FROSTED_GLASS -> {
            val hairlinePx = 0.9.dp.toPx()
            val glassWell = wellColor.copy(alpha = if (isDark) 0.58f else 0.68f)
            val rim = Color.White.copy(alpha = if (isDark) 0.20f else 0.72f)
            onDrawBehind {
                drawRoundRect(color = glassWell, cornerRadius = corner)
                drawRoundRect(
                    color = rim,
                    topLeft = Offset(hairlinePx / 2f, hairlinePx / 2f),
                    size = Size(size.width - hairlinePx, size.height - hairlinePx),
                    cornerRadius = corner,
                    style = Stroke(width = hairlinePx)
                )
            }
        }

        UiSurfaceStyle.NEON_AURA -> {
            val strokePx = 1.dp.toPx()
            val rimBrush = Brush.horizontalGradient(
                listOf(
                    primaryAccent.copy(alpha = if (isDark) 0.45f else 0.32f),
                    secondaryAccent.copy(alpha = if (isDark) 0.38f else 0.26f)
                )
            )
            onDrawBehind {
                drawRoundRect(color = wellColor, cornerRadius = corner)
                drawRoundRect(
                    brush = rimBrush,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = corner,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.ROYAL_ORNATE -> {
            val strokePx = 1.dp.toPx()
            val goldRim = Color(0xFFB88A36).copy(alpha = if (isDark) 0.42f else 0.38f)
            onDrawBehind {
                drawRoundRect(color = wellColor, cornerRadius = corner)
                drawRoundRect(
                    color = goldRim,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = corner,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.SOFT_NEUMORPH, UiSurfaceStyle.PILLOW_PLUSH -> {
            val strokePx = 1.dp.toPx()
            val innerTopShadow = if (isDark) Color.Black.copy(alpha = 0.45f) else primaryAccent.copy(alpha = 0.12f)
            val innerBottomLight = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.88f)

            val depthGradient = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color.Black.copy(alpha = 0.20f), Color.Transparent)
                } else {
                    listOf(primaryAccent.copy(alpha = 0.045f), Color.Transparent)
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
}

/**
 * Tactile circular medallion supporting all 7 Raqeem visual styles.
 */
fun Modifier.softNeumorphCircle(
    fillColor: Color,
    isDark: Boolean,
    accentRim: Color? = null,
    flat: Boolean = false,
    style: UiSurfaceStyle = if (flat) UiSurfaceStyle.CRISP_FLAT else UiSurfaceStyle.SOFT_NEUMORPH,
    primaryAccent: Color = Color(0xFF0A7A59),
    secondaryAccent: Color = Color(0xFFB88A36)
): Modifier = this.drawWithCache {
    when (style) {
        UiSurfaceStyle.CRISP_FLAT -> {
            val strokePx = 1.dp.toPx()
            val flatRim = accentRim?.copy(alpha = if (isDark) 0.32f else 0.26f)
                ?: if (isDark) Color.White.copy(alpha = 0.10f) else primaryAccent.copy(alpha = 0.14f)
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
        }

        UiSurfaceStyle.FROSTED_GLASS -> {
            val strokePx = 1.dp.toPx()
            val glassFill = fillColor.copy(alpha = if (isDark) 0.76f else 0.84f)
            val rimBrush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.38f else 0.92f),
                    (accentRim ?: primaryAccent).copy(alpha = 0.25f)
                )
            )
            onDrawBehind {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = glassFill, radius = radius, center = center)
                drawCircle(
                    brush = rimBrush,
                    radius = radius - strokePx / 2f,
                    center = center,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.NEON_AURA -> {
            val strokePx = 1.4.dp.toPx()
            val neonRim = Brush.linearGradient(
                colors = listOf(
                    (accentRim ?: primaryAccent).copy(alpha = 0.82f),
                    secondaryAccent.copy(alpha = 0.65f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            onDrawBehind {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = fillColor, radius = radius, center = center)
                drawCircle(
                    brush = neonRim,
                    radius = radius - strokePx / 2f,
                    center = center,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.ROYAL_ORNATE -> {
            val strokePx = 1.3.dp.toPx()
            val goldRim = Brush.linearGradient(
                colors = listOf(Color(0xFFDFBC74), Color(0xFFB88A36), Color(0xFFDFBC74)),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
            onDrawBehind {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = fillColor, radius = radius, center = center)
                drawCircle(
                    brush = goldRim,
                    radius = radius - strokePx / 2f,
                    center = center,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.ARCHITECTURAL_SHARP -> {
            val strokePx = 1.4.dp.toPx()
            val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            val frameColor = (accentRim ?: primaryAccent).copy(alpha = if (isDark) 0.55f else 0.44f)
            onDrawBehind {
                drawRoundRect(color = fillColor, cornerRadius = corner)
                drawRoundRect(
                    color = frameColor,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = corner,
                    style = Stroke(width = strokePx)
                )
            }
        }

        UiSurfaceStyle.SOFT_NEUMORPH, UiSurfaceStyle.PILLOW_PLUSH -> {
            val strokePx = 1.1.dp.toPx()
            val topLight = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.92f)
            val bottomShadow = if (isDark) Color.Black.copy(alpha = 0.45f) else primaryAccent.copy(alpha = 0.16f)

            val rimBrush = Brush.linearGradient(
                colors = listOf(
                    topLight,
                    accentRim?.copy(alpha = if (isDark) 0.24f else 0.18f) ?: Color.Transparent,
                    bottomShadow
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )

            val highlightSheen = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.08f else 0.48f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.30f, size.height * 0.26f),
                radius = size.minDimension * 0.65f
            )

            onDrawBehind {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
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
}

/**
 * Convenience Adaptive Card automatically respecting [LocalUiSurfaceStyle] (all 7 styles) & active Palette.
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
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val surfaceStyle = LocalUiSurfaceStyle.current
    val resolvedCorner = surfaceStyle.resolveCornerRadius(cornerRadius)
    val shape = remember(resolvedCorner) { RoundedCornerShape(resolvedCorner) }
    val bevelMod = Modifier.softNeumorphBevel(
        cornerRadius = cornerRadius,
        surfaceColor = surfaceColor,
        isDark = isDark,
        accentRim = accentRim,
        style = surfaceStyle,
        primaryAccent = colorScheme.primary,
        secondaryAccent = colorScheme.secondary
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
            modifier = modifier.pressBounce(interactionSource, pressedScale = 0.982f)
        ) {
            Box(modifier = bevelMod) {
                content()
            }
        }
    } else {
        Surface(
            shape = shape,
            color = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = modifier
        ) {
            Box(modifier = bevelMod) {
                content()
            }
        }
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
 * Mochy-Grade Floating Sanctuary Mini-Player Pill:
 * - Adapts automatically to Emerald Islamic & Lapis Sumerian palettes (Light & Dark)
 * - Clean single-clip 20.dp glass surface with 0.8.dp specular hairline rim
 * - Unobscured 46.dp squircle artwork with tiny corner live-equalizer badge
 * - Zero-overlap frameless LTR controls (Play/Pause, Next, Close) leaving full width for Arabic titles
 * - Cleanly inset LTR rounded-cap hairline progress bar (never cuts into curved corners)
 * - Supports inner-content horizontal swipe-to-skip and vertical swipe-up to open Full Player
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
    val colorScheme = MaterialTheme.colorScheme
    val primary = colorScheme.primary
    val secondary = colorScheme.secondary
    val isDark = colorScheme.background.luminance() < 0.3f

    val pillShape = remember { RoundedCornerShape(20.dp) }
    val pillStart = if (isDark) {
        lerp(Color(0xFF0E1418), primary, 0.24f).copy(alpha = 0.94f)
    } else {
        lerp(Color(0xFF062A20), primary, 0.68f).copy(alpha = 0.96f)
    }
    val pillEnd = if (isDark) {
        lerp(Color(0xFF141E22), primary, 0.40f).copy(alpha = 0.95f)
    } else {
        lerp(primary, Color(0xFF0A4736), 0.25f).copy(alpha = 0.96f)
    }
    val accentTint = lerp(Color.White, secondary, 0.30f)
    val rimBrush = remember(secondary) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.26f),
                secondary.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f)
            )
        )
    }

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 64.dp.toPx() }
    val swipeUpThresholdPx = with(density) { 36.dp.toPx() }
    val dragX = remember { Animatable(0f) }
    val dragUpY = remember { Animatable(0f) }

    val latestNext by rememberUpdatedState(onNextTrack)
    val latestPrev by rememberUpdatedState(onPreviousTrack)
    val latestOpen by rememberUpdatedState(onOpenStudio)
    val pillInteraction = remember { MutableInteractionSource() }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(spring(dampingRatio = 0.78f, stiffness = 360f)) { it } + fadeIn(tween(180)),
        exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(140)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .graphicsLayer {
                        translationY = dragUpY.value * 0.45f
                    }
                    .pressBounce(pillInteraction, pressedScale = 0.98f)
                    .shadow(
                        elevation = if (isDark) 12.dp else 8.dp,
                        shape = pillShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.24f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.24f)
                    )
                    .clip(pillShape)
                    .background(Brush.horizontalGradient(listOf(pillStart, pillEnd)))
                    .border(0.85.dp, rimBrush, pillShape)
                    .clickable(
                        enabled = onOpenStudio != null,
                        interactionSource = pillInteraction,
                        indication = null,
                        onClick = { onOpenStudio?.invoke() }
                    )
                    .let { mod ->
                        if (onNextTrack != null || onPreviousTrack != null) {
                            mod.pointerInput(swipeThresholdPx) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        val dx = dragX.value
                                        if (abs(dx) >= swipeThresholdPx) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            if (dx < 0f) latestNext?.invoke() else latestPrev?.invoke()
                                        }
                                        scope.launch {
                                            dragX.animateTo(0f, spring(dampingRatio = 0.74f, stiffness = 420f))
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            dragX.animateTo(0f, spring(dampingRatio = 0.74f, stiffness = 420f))
                                        }
                                    },
                                    onHorizontalDrag = { change, amount ->
                                        change.consume()
                                        scope.launch {
                                            val clamped = (dragX.value + amount * 0.85f).coerceIn(
                                                -swipeThresholdPx * 1.4f,
                                                swipeThresholdPx * 1.4f
                                            )
                                            dragX.snapTo(clamped)
                                        }
                                    }
                                )
                            }
                        } else {
                            mod
                        }
                    }
                    .let { mod ->
                        if (onOpenStudio != null) {
                            mod.pointerInput(swipeUpThresholdPx) {
                                detectVerticalDragGestures(
                                    onVerticalDrag = { change, amount ->
                                        val next = (dragUpY.value + amount).coerceIn(-swipeUpThresholdPx * 1.8f, 0f)
                                        if (next < 0f || amount < 0f) {
                                            change.consume()
                                            scope.launch { dragUpY.snapTo(next) }
                                        }
                                    },
                                    onDragEnd = {
                                        val shouldExpand = dragUpY.value <= -swipeUpThresholdPx
                                        scope.launch {
                                            dragUpY.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 440f))
                                        }
                                        if (shouldExpand) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            latestOpen?.invoke()
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            dragUpY.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 440f))
                                        }
                                    }
                                )
                            }
                        } else {
                            mod
                        }
                    }
                    .testTag("floating_audio_pill")
            ) {
                // Main inner content row (shifts gently on horizontal swipe-to-skip)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val dx = dragX.value
                            translationX = dx
                            alpha = (1f - (abs(dx) / (swipeThresholdPx * 2.6f)).coerceIn(0f, 0.35f))
                        }
                        .padding(start = 9.dp, end = 8.dp, top = 6.dp, bottom = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Unobscured 46.dp squircle artwork + subtle corner live-equalizer indicator
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f)),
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
                            if (audioState.isBuffering) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.38f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else if (audioState.isPlaying) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(3.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.62f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FluidWaveformBars(
                                        isPlaying = true,
                                        barColor = accentTint,
                                        modifier = Modifier.size(width = 11.dp, height = 10.dp)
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

                    // Generous Title & Artist metadata
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = audioState.titleAr.ifBlank { "استوديو رقيم الصوتي" },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.basicMarquee(initialDelayMillis = 2800, velocity = 28.dp)
                        )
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
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                                color = Color.White.copy(alpha = 0.78f),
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
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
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
                    }

                    // Clean ZERO-OVERLAP Mochy Controls (LTR audio order, Box targets instead of colliding M3 IconButtons)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val playInteraction = remember { MutableInteractionSource() }
                            val playPressed by playInteraction.collectIsPressedAsState()
                            val playScale by animateFloatAsState(
                                targetValue = if (playPressed) 0.86f else 1f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
                                label = "floatingPillPlayScale"
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .clickable(
                                        interactionSource = playInteraction,
                                        indication = null,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTogglePauseResume()
                                        }
                                    )
                                    .testTag("floating_audio_play_pause_btn")
                            ) {
                                AnimatedContent(
                                    targetState = audioState.isPlaying,
                                    transitionSpec = {
                                        (scaleIn(initialScale = 0.6f, animationSpec = spring(0.6f, 480f)) + fadeIn(tween(110))) togetherWith
                                            (scaleOut(targetScale = 0.6f, animationSpec = tween(90)) + fadeOut(tween(90)))
                                    },
                                    label = "floatingPillPlaySwap"
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (playing) "إيقاف مؤقت" else "استئناف التشغيل",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(21.dp)
                                            .graphicsLayer {
                                                scaleX = playScale
                                                scaleY = playScale
                                            }
                                    )
                                }
                            }

                            if (onNextTrack != null) {
                                val nextInteraction = remember { MutableInteractionSource() }
                                val nextPressed by nextInteraction.collectIsPressedAsState()
                                val nextScale by animateFloatAsState(
                                    targetValue = if (nextPressed) 0.86f else 1f,
                                    animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
                                    label = "floatingPillNextScale"
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = nextInteraction,
                                            indication = null,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onNextTrack()
                                            }
                                        )
                                        .testTag("floating_audio_next_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipNext,
                                        contentDescription = "التالي",
                                        tint = Color.White.copy(alpha = 0.92f),
                                        modifier = Modifier
                                            .size(22.dp)
                                            .graphicsLayer {
                                                scaleX = nextScale
                                                scaleY = nextScale
                                            }
                                    )
                                }
                            }

                            val closeInteraction = remember { MutableInteractionSource() }
                            val closePressed by closeInteraction.collectIsPressedAsState()
                            val closeScale by animateFloatAsState(
                                targetValue = if (closePressed) 0.84f else 1f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
                                label = "floatingPillCloseScale"
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = closeInteraction,
                                        indication = null,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onStop()
                                        }
                                    )
                                    .testTag("floating_audio_stop_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إيقاف الصوت",
                                    tint = Color.White.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .size(17.dp)
                                        .graphicsLayer {
                                            scaleX = closeScale
                                            scaleY = closeScale
                                        }
                                )
                            }
                        }
                    }
                }

                // Cleanly inset LTR rounded-cap hairline progress bar (never cuts across rounded corners!)
                if (timelineFlow != null) {
                    IsolatedMiniPillProgressBar(
                        timelineFlow = timelineFlow,
                        accentColor = accentTint,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 3.dp)
                            .height(2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IsolatedMiniPillProgressBar(
    timelineFlow: StateFlow<AudioTimelineState>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    val progress = if (timeline.isLiveStream) 1f else timeline.progressFraction.coerceIn(0f, 1f)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier = modifier) {
            val y = size.height / 2f
            val stroke = size.height
            drawLine(
                color = Color.White.copy(alpha = 0.16f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            if (progress > 0.005f) {
                drawLine(
                    color = accentColor.copy(alpha = 0.94f),
                    start = Offset(0f, y),
                    end = Offset(size.width * progress, y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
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
