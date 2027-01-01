package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalUiSurfaceStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RaqeemAsyncImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    val request = remember(resId, context) {
        ImageRequest.Builder(context)
            .data(resId)
            .allowRgb565(true)
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

/**
 * GPU-cached procedural Islamic 8-pointed star lattice built ONCE per size into a single Path.
 * Eliminates per-frame Path allocations for silky 60/120Hz scrolling on all Android devices.
 */
fun Modifier.islamicLatticeBackground(
    patternColor: Color,
    cellSizeDp: Dp = 52.dp
): Modifier = this.drawWithCache {
    val cellPx = cellSizeDp.toPx()
    if (cellPx <= 0f) {
        onDrawBehind {}
    } else {
        val cols = (size.width / cellPx).toInt() + 2
        val rows = (size.height / cellPx).toInt() + 2
        val stroke = Stroke(width = 1.dp.toPx())
        val r = cellPx * 0.28f
        val d = r * 0.707f
        val combinedPath = Path().apply {
            for (row in 0 until rows) {
                val xOffset = if (row % 2 == 1) cellPx / 2f else 0f
                val cy = row * cellPx
                for (col in 0 until cols) {
                    val cx = col * cellPx + xOffset
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()

                    moveTo(cx - d, cy - d)
                    lineTo(cx + d, cy - d)
                    lineTo(cx + d, cy + d)
                    lineTo(cx - d, cy + d)
                    close()
                }
            }
        }
        onDrawBehind {
            drawPath(combinedPath, color = patternColor, style = stroke)
        }
    }
}

/**
 * Illuminated Surah Title Cartouche reminiscent of classic Andalusian/Baghdadi Mushaf headers.
 */
@Composable
fun IlluminatedSurahBanner(
    surahNameAr: String,
    revelationTypeAr: String,
    ayahCount: Int,
    juzNumber: Int,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.secondary
    val surface = MaterialTheme.colorScheme.surface
    val bannerShape = remember { RoundedCornerShape(22.dp) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .raqeemBackdropBlur(
                shape = bannerShape,
                tintColor = primary,
                tintAlpha = 0.16f
            )
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.10f),
                        gold.copy(alpha = 0.14f),
                        primary.copy(alpha = 0.10f)
                    )
                )
            )
            .islamicLatticeBackground(patternColor = gold.copy(alpha = 0.08f), cellSizeDp = 40.dp)
            .padding(vertical = 16.dp, horizontal = 18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                RubElHizbEmblem(color = gold, size = 20.dp)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "سورة $surahNameAr",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = primary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.width(12.dp))
                RubElHizbEmblem(color = gold, size = 20.dp)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    revelationTypeAr,
                    "${toArabicDigits(ayahCount)} آية",
                    "الجزء ${toArabicDigits(juzNumber)}"
                ).forEach { badge ->
                    Box(
                        modifier = Modifier
                            .raqeemBackdropBlur(
                                shape = RoundedCornerShape(12.dp),
                                tintColor = surface,
                                tintAlpha = 0.65f
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RaqeemSubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    showBackButton: Boolean = true,
    actions: @Composable () -> Unit = {}
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .raqeemBackdropBlur(
                shape = RoundedCornerShape(0.dp),
                tintColor = MaterialTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.78f else 0.84f,
                preferOverlaySource = false
            )
    ) {
        CenterAlignedTopAppBar(
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            navigationIcon = {
                if (showBackButton) {
                    RaqeemBlurIconButton(
                        onClick = onBack,
                        size = 40.dp,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            },
            actions = { actions() },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
fun IslamicSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            RubElHizbEmblem(
                color = MaterialTheme.colorScheme.secondary,
                size = 18.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            RaqeemBlurButton(
                onClick = onActionClick,
                accent = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(20.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Custom Canvas 8-pointed Islamic geometric star (Rub el Hizb) ornament.
 */
@Composable
fun RubElHizbEmblem(
    color: Color,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val r = this.size.minDimension * 0.44f
                val stroke = Stroke(width = this.size.minDimension * 0.08f)
                val centerRadius = this.size.minDimension * 0.12f
                val starPath = Path().apply {
                    for (angleDeg in floatArrayOf(0f, 45f)) {
                        for (i in 0 until 4) {
                            val rad = ((angleDeg + i * 90f) * PI / 180.0).toFloat()
                            val x = cx + r * cos(rad)
                            val y = cy + r * sin(rad)
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                }
                onDrawBehind {
                    drawPath(starPath, color = color, style = stroke)
                    drawCircle(color = color, radius = centerRadius, center = Offset(cx, cy))
                }
            }
    )
}

@Composable
fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTagName: String,
    onClick: () -> Unit,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    val surfaceStyle = LocalUiSurfaceStyle.current
    val shape = RoundedCornerShape(surfaceStyle.resolveCornerRadius(22.dp))
    val interactionSource = remember { MutableInteractionSource() }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .pressBounce(interactionSource, pressedScale = 0.97f)
            .testTag(testTagName),
        shape = shape,
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .raqeemBackdropBlur(
                    shape = shape,
                    tintColor = MaterialTheme.colorScheme.surface,
                    tintAlpha = if (isDark) 0.74f else 0.78f,
                    preferOverlaySource = false
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .raqeemBackdropBlur(
                                shape = RoundedCornerShape(14.dp),
                                tintColor = accentColor,
                                tintAlpha = 0.14f,
                                preferOverlaySource = false
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    if (!badgeText.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .raqeemBackdropBlur(
                                    shape = RoundedCornerShape(10.dp),
                                    tintColor = accentColor,
                                    tintAlpha = 0.14f,
                                    preferOverlaySource = false
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

fun formatCountdownHmsAr(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    val raw = "%02d:%02d:%02d".format(h, m, s)
    return toArabicDigits(raw)
}

/**
 * Ultra-clean architectural divider fusing a subtle Mesopotamian stepped line
 * with a central 8-point Shamash/Rub-el-Hizb diamond. Restrained and minimalist.
 */
@Composable
fun SumerianSteppedDivider(
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.outlineVariant,
    accentColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .drawWithCache {
                val midY = size.height / 2f
                val midX = size.width / 2f
                val stepW = 14.dp.toPx()
                val stepH = 3.dp.toPx()
                val stroke = Stroke(width = 1.dp.toPx())

                val steppedLines = Path().apply {
                    moveTo(0f, midY)
                    lineTo(midX - stepW * 2.2f, midY)
                    lineTo(midX - stepW * 1.7f, midY - stepH)
                    lineTo(midX - stepW * 0.9f, midY - stepH)
                    lineTo(midX - stepW * 0.65f, midY)

                    moveTo(size.width, midY)
                    lineTo(midX + stepW * 2.2f, midY)
                    lineTo(midX + stepW * 1.7f, midY - stepH)
                    lineTo(midX + stepW * 0.9f, midY - stepH)
                    lineTo(midX + stepW * 0.65f, midY)
                }

                val d = 3.8.dp.toPx()
                val diamond = Path().apply {
                    moveTo(midX, midY - d)
                    lineTo(midX + d, midY)
                    lineTo(midX, midY + d)
                    lineTo(midX - d, midY)
                    close()
                }
                onDrawBehind {
                    drawPath(steppedLines, color = lineColor, style = stroke)
                    drawPath(diamond, color = accentColor)
                }
            }
    )
}

/**
 * Borderless Liquid-Glass circular icon medallion for the Sections hub (الأقسام).
 */
@Composable
fun SectionCircleIconTile(
    title: String,
    icon: ImageVector,
    tintBg: Color,
    iconColor: Color,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val surfaceStyle = LocalUiSurfaceStyle.current
    val interactionSource = remember { MutableInteractionSource() }
    val circleShape = if (surfaceStyle == UiSurfaceStyle.ARCHITECTURAL_SHARP) RoundedCornerShape(14.dp) else CircleShape

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(surfaceStyle.resolveCornerRadius(18.dp)),
        color = Color.Transparent,
        modifier = modifier
            .pressBounce(interactionSource, pressedScale = 0.93f)
            .testTag(testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            val badgeAlpha = if (isDark) 0.78f else 0.84f
            val compositedTileBg = com.example.ui.theme.RaqeemContrastEngine.resolveCompositedSurface(
                surfaceColor = tintBg.copy(alpha = badgeAlpha),
                backdropColor = colorScheme.background
            )
            val safeIconTint = com.example.ui.theme.RaqeemContrastEngine.ensureReadableAccent(
                accent = iconColor,
                backgroundColor = compositedTileBg,
                minRatio = com.example.ui.theme.RaqeemContrastEngine.WCAG_AA_LARGE
            )
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .raqeemBackdropBlur(
                        shape = circleShape,
                        tintColor = tintBg,
                        tintAlpha = badgeAlpha,
                        preferOverlaySource = false
                    )
                    .softNeumorphCircle(
                        fillColor = tintBg,
                        isDark = isDark,
                        accentRim = safeIconTint,
                        style = surfaceStyle,
                        primaryAccent = colorScheme.primary,
                        secondaryAccent = colorScheme.secondary,
                        backdropBlurred = true
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = safeIconTint,
                    modifier = Modifier.size(25.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 16.sp,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Borderless Liquid-Glass grouped rounded settings container automatically reflecting all 7 Raqeem surface styles.
 */
@Composable
fun GroupedSettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val surfaceStyle = LocalUiSurfaceStyle.current
    val resolvedCorner = surfaceStyle.resolveCornerRadius(22.dp)
    val shape = remember(resolvedCorner) { RoundedCornerShape(resolvedCorner) }
    val cardAlpha = if (isDark) 0.82f else 0.86f
    val compositedBg = com.example.ui.theme.RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = colorScheme.surface.copy(alpha = cardAlpha),
        backdropColor = colorScheme.background
    )
    Surface(
        shape = shape,
        color = Color.Transparent,
        contentColor = colorScheme.onSurface,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = colorScheme.surface,
                tintAlpha = cardAlpha,
                preferOverlaySource = false,
                specularHighlight = surfaceStyle != UiSurfaceStyle.FROSTED_GLASS
            )
            .softNeumorphBevel(
                cornerRadius = 22.dp,
                surfaceColor = colorScheme.surface,
                isDark = isDark,
                style = surfaceStyle,
                primaryAccent = colorScheme.primary,
                secondaryAccent = colorScheme.secondary,
                backdropBlurred = true
            )
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides colorScheme.onSurface,
            com.example.ui.theme.LocalSurfaceBackdropColor provides compositedBg
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

/**
 * Single row inside GroupedSettingsCard with >= 56.dp accessible touch target.
 */
@Composable
fun SettingsRowItem(
    title: String,
    icon: ImageVector,
    subtitle: String? = null,
    valueText: String? = null,
    testTagName: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val rowModifier = Modifier
        .fillMaxWidth()
        .let { m -> if (testTagName != null) m.testTag(testTagName) else m }

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            } else if (!valueText.isNullOrBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = Color.Transparent,
            modifier = rowModifier
        ) {
            rowContent()
        }
    } else {
        Box(modifier = rowModifier) {
            rowContent()
        }
    }
}

