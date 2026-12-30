package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.HomeBackdropStyle
import com.example.domain.PrayerName

private data class SkyAtmospherePalette(
    val topGlow: Color,
    val secondaryGlow: Color,
    val orbColor: Color,
    val isNightOrDawn: Boolean
)

/**
 * High-performance GPU-cached atmospheric header backdrop.
 * Zero continuous 60fps redraws — instant, silky scrolling on every Android device.
 */
@Composable
fun LivingAtmosphereBackdrop(
    backdropStyle: HomeBackdropStyle,
    nextPrayer: PrayerName,
    currentHour24: Int,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val primaryColor = MaterialTheme.colorScheme.primary
    val isDarkBg = bgColor.luminance() < 0.35f

    Crossfade(
        targetState = backdropStyle,
        animationSpec = tween(260),
        label = "living_backdrop_crossfade",
        modifier = modifier
    ) { style ->
        when (style) {
            HomeBackdropStyle.LIVE_PRAYER_SKY -> LivePrayerSkyCanvas(
                nextPrayer = nextPrayer,
                currentHour24 = currentHour24,
                bgColor = bgColor,
                primaryColor = primaryColor,
                isDarkBg = isDarkBg
            )

            HomeBackdropStyle.SANCTUARY_AMBIENT -> AmbientPhotoBackdrop(
                drawableRes = R.drawable.img_hero_sanctuary_1798542810713,
                bgColor = bgColor,
                isDarkBg = isDarkBg
            )

            HomeBackdropStyle.KAABA_AMBIENT -> AmbientPhotoBackdrop(
                drawableRes = R.drawable.img_wallpaper_kaaba_1798542810704,
                bgColor = bgColor,
                isDarkBg = isDarkBg
            )

            HomeBackdropStyle.QUIET_MINIMAL -> QuietMinimalAura(
                primaryColor = primaryColor,
                bgColor = bgColor
            )
        }
    }
}

@Composable
private fun LivePrayerSkyCanvas(
    nextPrayer: PrayerName,
    currentHour24: Int,
    bgColor: Color,
    primaryColor: Color,
    isDarkBg: Boolean
) {
    val activePalette = com.example.ui.theme.LocalPaletteStyle.current
    val palette = remember(nextPrayer, currentHour24, isDarkBg, primaryColor, activePalette) {
        when {
            currentHour24 in 4..6 || nextPrayer == PrayerName.FAJR -> SkyAtmospherePalette(
                topGlow = if (isDarkBg) androidx.compose.ui.graphics.lerp(activePalette.heroDeep, Color(0xFF172844), 0.35f) else activePalette.heroDeep,
                secondaryGlow = if (isDarkBg) androidx.compose.ui.graphics.lerp(activePalette.heroMid, Color(0xFF282B58), 0.35f) else activePalette.heroMid,
                orbColor = Color(0xFFEBD9A8),
                isNightOrDawn = true
            )
            currentHour24 in 7..13 -> SkyAtmospherePalette(
                topGlow = if (isDarkBg) activePalette.heroDeep else activePalette.heroMid,
                secondaryGlow = if (isDarkBg) activePalette.heroMid else activePalette.heroBright,
                orbColor = Color(0xFFF5D78A),
                isNightOrDawn = false
            )
            currentHour24 in 14..16 -> SkyAtmospherePalette(
                topGlow = if (isDarkBg) androidx.compose.ui.graphics.lerp(activePalette.heroDeep, Color(0xFF4F3B20), 0.35f) else activePalette.heroMid,
                secondaryGlow = if (isDarkBg) activePalette.heroMid else activePalette.heroBright,
                orbColor = Color(0xFFF4C56A),
                isNightOrDawn = false
            )
            currentHour24 in 17..19 || nextPrayer == PrayerName.MAGHRIB -> SkyAtmospherePalette(
                topGlow = if (isDarkBg) androidx.compose.ui.graphics.lerp(activePalette.heroDeep, Color(0xFF4D2A3D), 0.35f) else activePalette.heroDeep,
                secondaryGlow = if (isDarkBg) activePalette.heroMid else activePalette.heroMid,
                orbColor = Color(0xFFF6C386),
                isNightOrDawn = true
            )
            else -> SkyAtmospherePalette(
                topGlow = androidx.compose.ui.graphics.lerp(activePalette.heroDeep, Color(0xFF0A101A), 0.32f),
                secondaryGlow = activePalette.heroMid,
                orbColor = Color(0xFFEFE4C4),
                isNightOrDawn = true
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val verticalBrush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to palette.topGlow,
                        0.58f to palette.secondaryGlow,
                        1.00f to bgColor
                    )
                )
                val orbCenter = Offset(w * 0.20f, h * 0.20f)
                val orbBrush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbColor.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = orbCenter,
                    radius = w * 0.55f
                )
                val baselineY = h * 0.72f
                val horizonPath = Path().apply {
                    moveTo(0f, baselineY + 26.dp.toPx())
                    lineTo(0f, baselineY)
                    lineTo(w * 0.35f, baselineY)
                    lineTo(w * 0.355f, baselineY - 22.dp.toPx())
                    lineTo(w * 0.37f, baselineY - 22.dp.toPx())
                    lineTo(w * 0.375f, baselineY)
                    lineTo(w * 0.42f, baselineY)
                    cubicTo(w * 0.44f, baselineY - 20.dp.toPx(), w * 0.56f, baselineY - 20.dp.toPx(), w * 0.58f, baselineY)
                    lineTo(w * 0.625f, baselineY)
                    lineTo(w * 0.63f, baselineY - 22.dp.toPx())
                    lineTo(w * 0.645f, baselineY - 22.dp.toPx())
                    lineTo(w * 0.65f, baselineY)
                    lineTo(w, baselineY)
                    lineTo(w, baselineY + 26.dp.toPx())
                    close()
                }

                onDrawBehind {
                    drawRect(brush = verticalBrush)
                    drawCircle(brush = orbBrush, radius = w * 0.55f, center = orbCenter)
                    drawPath(path = horizonPath, color = Color.White.copy(alpha = 0.06f))
                }
            }
    )
}

@Composable
private fun AmbientPhotoBackdrop(
    drawableRes: Int,
    bgColor: Color,
    isDarkBg: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
    ) {
        RaqeemAsyncImage(
            resId = drawableRes,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (isDarkBg) 0.45f else 0.35f }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color(0xFF06523C).copy(alpha = 0.72f),
                            0.62f to Color(0xFF0A7A59).copy(alpha = 0.55f),
                            1.00f to bgColor
                        )
                    )
                )
        )
    }
}

@Composable
private fun QuietMinimalAura(
    primaryColor: Color,
    bgColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .background(bgColor)
            .drawWithCache {
                val brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.14f),
                        primaryColor.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.90f
                )
                onDrawBehind {
                    drawCircle(brush = brush, radius = size.width * 0.90f, center = Offset(size.width * 0.5f, 0f))
                }
            }
    )
}
