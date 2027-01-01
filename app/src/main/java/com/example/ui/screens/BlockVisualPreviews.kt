package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.DailyFardLogEntity
import com.example.domain.BlockOrigin
import com.example.domain.BuiltInBlockMeta
import com.example.domain.CustomBlockPlugin
import com.example.domain.DesktopWidgetSize
import com.example.domain.DesktopWidgetStyleConfig
import com.example.domain.DesktopWidgetTheme
import com.example.domain.PrayerName
import com.example.domain.RaqeemBlockIds
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import androidx.compose.ui.graphics.luminance
import com.example.ui.LivePrayerUiState
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalPaletteStyle
import com.example.ui.theme.PaletteStyle
import com.example.widget.DesktopWidgetType
import kotlin.math.roundToInt

data class DesktopPreviewPalette(
    val bgStart: Color,
    val bgEnd: Color,
    val borderColor: Color,
    val cellColor: Color,
    val pillBg: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accentText: Color,
    val swatchColor: Color
) {
    val bgBrush: Brush get() = Brush.linearGradient(listOf(bgStart, bgEnd))
}

fun previewPaletteFor(
    theme: DesktopWidgetTheme,
    activePalette: PaletteStyle = PaletteStyle.EMERALD_ISLAMIC,
    isDark: Boolean = false
): DesktopPreviewPalette = when (theme) {
    DesktopWidgetTheme.APP_THEME_SYNC -> if (isDark) {
        DesktopPreviewPalette(
            bgStart = lerp(Color(0xFF0D1116), activePalette.heroDeep, 0.55f),
            bgEnd = lerp(Color(0xFF131A20), activePalette.heroMid, 0.45f),
            borderColor = activePalette.swatchSecondary.copy(alpha = 0.42f),
            cellColor = Color(0x1AFFFFFF),
            pillBg = activePalette.swatchPrimary.copy(alpha = 0.28f),
            primaryText = Color(0xFFF5F7F8),
            secondaryText = Color(0xFFAEB8C2),
            accentText = lerp(activePalette.swatchSecondary, Color.White, 0.24f),
            swatchColor = activePalette.heroMid
        )
    } else {
        DesktopPreviewPalette(
            bgStart = Color(0xFFFFFFFF),
            bgEnd = lerp(Color.White, activePalette.swatchPrimary, 0.08f),
            borderColor = activePalette.swatchPrimary.copy(alpha = 0.32f),
            cellColor = activePalette.swatchPrimary.copy(alpha = 0.09f),
            pillBg = activePalette.swatchPrimary.copy(alpha = 0.16f),
            primaryText = Color(0xFF101916),
            secondaryText = Color(0xFF586A64),
            accentText = activePalette.swatchPrimary,
            swatchColor = activePalette.swatchPrimary
        )
    }
    DesktopWidgetTheme.OBSIDIAN_GLASS -> DesktopPreviewPalette(
        bgStart = Color(0xFF0D1115),
        bgEnd = Color(0xFF171D22),
        borderColor = Color(0x38FFFFFF),
        cellColor = Color(0x18FFFFFF),
        pillBg = Color(0x282DD49A),
        primaryText = Color(0xFFF1F4F6),
        secondaryText = Color(0xFF9BA6B0),
        accentText = Color(0xFF2DD49A),
        swatchColor = Color(0xFF14191F)
    )
    DesktopWidgetTheme.EMERALD_AURA -> DesktopPreviewPalette(
        bgStart = Color(0xFF08241E),
        bgEnd = Color(0xFF124337),
        borderColor = Color(0x4DE8C06A),
        cellColor = Color(0x1AFFFFFF),
        pillBg = Color(0x2EE8C06A),
        primaryText = Color(0xFFF3F7F5),
        secondaryText = Color(0xFFA5C5BB),
        accentText = Color(0xFFE8C06A),
        swatchColor = Color(0xFF0E3A2F)
    )
    DesktopWidgetTheme.LIGHT_MARBLE -> DesktopPreviewPalette(
        bgStart = Color(0xFFFFFFFF),
        bgEnd = Color(0xFFF2F8F5),
        borderColor = Color(0x380A7A59),
        cellColor = Color(0x140A7A59),
        pillBg = Color(0x1E0A7A59),
        primaryText = Color(0xFF0F1B17),
        secondaryText = Color(0xFF5A6D66),
        accentText = Color(0xFF0A7A59),
        swatchColor = Color(0xFFFFFFFF)
    )
    DesktopWidgetTheme.TWILIGHT_AMBER -> DesktopPreviewPalette(
        bgStart = Color(0xFF121B29),
        bgEnd = Color(0xFF3A262F),
        borderColor = Color(0x52F3BA69),
        cellColor = Color(0x1AFFFFFF),
        pillBg = Color(0x2BF3BA69),
        primaryText = Color(0xFFF8F3EC),
        secondaryText = Color(0xFFC2B5AD),
        accentText = Color(0xFFF3BA69),
        swatchColor = Color(0xFF2D2130)
    )
}

fun resolvedPreviewPalette(
    theme: DesktopWidgetTheme,
    style: DesktopWidgetStyleConfig,
    activePalette: PaletteStyle = PaletteStyle.EMERALD_ISLAMIC,
    isDark: Boolean = false
): DesktopPreviewPalette {
    val base = previewPaletteFor(theme, activePalette, isDark)
    val customTint = style.bgTintHex?.let { Color(it) }
    val customAccent = style.accentHex?.let { Color(it) } ?: base.accentText
    val alpha = style.opacity.coerceIn(0.25f, 1.0f)

    val startRgb = if (customTint != null) lerp(base.bgStart, customTint, 0.72f) else base.bgStart
    val endRgb = if (customTint != null) lerp(base.bgEnd, customTint, 0.50f) else base.bgEnd

    return base.copy(
        bgStart = startRgb.copy(alpha = alpha),
        bgEnd = endRgb.copy(alpha = (alpha * 0.96f).coerceIn(0.22f, 1.0f)),
        accentText = customAccent,
        pillBg = customAccent.copy(alpha = 0.22f),
        borderColor = if (style.accentHex != null) customAccent.copy(alpha = 0.55f) else base.borderColor
    )
}

/**
 * Interactive Phone Home Screen Stage that previews any Desktop Widget live
 * over a realistic twilight wallpaper with spring-physics dragging, animated corner
 * resizing, and live color/opacity customization.
 */
@Composable
fun DesktopWidgetPhoneStage(
    selectedWidget: DesktopWidgetType,
    widgetTheme: DesktopWidgetTheme,
    widgetStyle: DesktopWidgetStyleConfig,
    prayerState: LivePrayerUiState,
    todayFardLog: DailyFardLogEntity,
    onResizeWidget: (DesktopWidgetSize) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val activePalette = LocalPaletteStyle.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val targetPalette = remember(widgetTheme, widgetStyle, activePalette, isDark) {
        resolvedPreviewPalette(widgetTheme, widgetStyle, activePalette, isDark)
    }

    // Smooth color & alpha transitions when user tweaks swatches or opacity slider
    val animBgStart by animateColorAsState(targetPalette.bgStart, tween(240), label = "w_bg_start")
    val animBgEnd by animateColorAsState(targetPalette.bgEnd, tween(240), label = "w_bg_end")
    val animAccent by animateColorAsState(targetPalette.accentText, tween(240), label = "w_accent")
    val animBorder by animateColorAsState(targetPalette.borderColor, tween(240), label = "w_border")
    val animPill by animateColorAsState(targetPalette.pillBg, tween(240), label = "w_pill")

    val animatedPalette = targetPalette.copy(
        bgStart = animBgStart,
        bgEnd = animBgEnd,
        accentText = animAccent,
        borderColor = animBorder,
        pillBg = animPill
    )

    // Interactive drag state with elastic spring snap-back
    var isDragging by remember(selectedWidget.id) { mutableStateOf(false) }
    var rawDragOffset by remember(selectedWidget.id) { mutableStateOf(Offset.Zero) }
    val animatedOffset by animateOffsetAsState(
        targetValue = if (isDragging) rawDragOffset else Offset.Zero,
        animationSpec = if (isDragging) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        },
        label = "widget_drag_spring"
    )

    // Interactive corner resize state
    var isResizing by remember(selectedWidget.id) { mutableStateOf(false) }
    var resizeDeltaY by remember(selectedWidget.id) { mutableFloatStateOf(0f) }

    val baseWidthFraction = when (widgetStyle.size) {
        DesktopWidgetSize.COMPACT -> 0.72f
        DesktopWidgetSize.STANDARD -> 1.0f
        DesktopWidgetSize.LARGE -> 1.0f
    }
    val baseMinHeight = when (widgetStyle.size) {
        DesktopWidgetSize.COMPACT -> 118.dp
        DesktopWidgetSize.STANDARD -> 136.dp
        DesktopWidgetSize.LARGE -> 174.dp
    }

    val liveWidthFraction by animateFloatAsState(
        targetValue = if (isResizing) {
            (baseWidthFraction + (resizeDeltaY / 360f)).coerceIn(0.68f, 1.0f)
        } else {
            baseWidthFraction
        },
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 260f),
        label = "widget_width_spring"
    )
    val liveMinHeight by animateDpAsState(
        targetValue = if (isResizing) {
            (baseMinHeight.value + (resizeDeltaY / 2.2f)).coerceIn(112f, 192f).dp
        } else {
            baseMinHeight
        },
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 260f),
        label = "widget_height_spring"
    )

    val liftScale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.045f
            isResizing -> 1.02f
            else -> 1.0f
        },
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 320f),
        label = "widget_lift_scale"
    )
    val tiltAngle by animateFloatAsState(
        targetValue = if (isDragging) (rawDragOffset.x / 32f).coerceIn(-2.5f, 2.5f) else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "widget_drag_tilt"
    )
    val gridOverlayAlpha by animateFloatAsState(
        targetValue = if (isDragging || isResizing) 0.55f else 0f,
        animationSpec = tween(220),
        label = "launcher_grid_alpha"
    )

    val opacityPercent = (widgetStyle.opacity * 100f).roundToInt()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(318.dp)
            .clip(RoundedCornerShape(28.dp))
    ) {
        // Realistic phone wallpaper backdrop
        RaqeemAsyncImage(
            resId = R.drawable.img_block_night_sky_1798548561786,
            contentDescription = "معاينة سطح مكتب الهاتف",
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x45070B0E), Color(0x22070B0E), Color(0x75070B0E))
                    )
                )
        )

        // Launcher Alignment Dot-Grid (fades in smoothly during drag or resize)
        if (gridOverlayAlpha > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = 6
                val rows = 5
                val stepX = size.width / (cols + 1)
                val stepY = size.height / (rows + 1)
                for (r in 1..rows) {
                    for (c in 1..cols) {
                        drawCircle(
                            color = Color.White.copy(alpha = gridOverlayAlpha * 0.45f),
                            radius = 2.6.dp.toPx(),
                            center = Offset(stepX * c, stepY * r)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mock Android status bar + live gesture hint & specs badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0x66000000)
                ) {
                    Text(
                        text = when {
                            isDragging -> "أفلت ليثبت البلوك بسلاسة"
                            isResizing -> "اسحب الزاوية لتغيير الحجم"
                            else -> "اسحب البلوك أو زاويته للتجربة"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.94f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0x66000000)
                ) {
                    Text(
                        text = "${widgetStyle.size.cellsLabel} • ${toArabicDigits(opacityPercent)}٪",
                        style = MaterialTheme.typography.labelSmall,
                        color = animAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Draggable & Resizable Live Desktop Widget Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(liveWidthFraction)
                        .graphicsLayer {
                            translationX = animatedOffset.x
                            translationY = animatedOffset.y
                            scaleX = liftScale
                            scaleY = liftScale
                            rotationZ = tiltAngle
                        }
                        .pointerInput(selectedWidget.id) {
                            detectDragGestures(
                                onDragStart = {
                                    isDragging = true
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onDragEnd = {
                                    isDragging = false
                                    rawDragOffset = Offset.Zero
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                onDragCancel = {
                                    isDragging = false
                                    rawDragOffset = Offset.Zero
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    rawDragOffset = Offset(
                                        x = (rawDragOffset.x + dragAmount.x).coerceIn(-90f, 90f),
                                        y = (rawDragOffset.y + dragAmount.y).coerceIn(-46f, 46f)
                                    )
                                }
                            )
                        }
                        .testTag("desktop_stage_draggable_widget")
                ) {
                    AnimatedContent(
                        targetState = selectedWidget,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = spring(0.75f, 340f))) togetherWith
                                (fadeOut(tween(130)) + scaleOut(targetScale = 0.96f))
                        },
                        label = "desktop_widget_preview_swap"
                    ) { widgetType ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = liveMinHeight)
                                .clip(RoundedCornerShape(24.dp))
                                .background(animatedPalette.bgBrush)
                                .padding(
                                    horizontal = if (widgetStyle.size == DesktopWidgetSize.COMPACT) 12.dp else 14.dp,
                                    vertical = if (widgetStyle.size == DesktopWidgetSize.LARGE) 18.dp else 13.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when (widgetType) {
                                DesktopWidgetType.PRAYER -> DesktopPrayerLiveMock(prayerState, animatedPalette)
                                DesktopWidgetType.TASBEEH -> DesktopTasbeehLiveMock(prayerState.settings.dailyTasbeehTotal, animatedPalette)
                                DesktopWidgetType.FARAIDI -> DesktopFaraidiLiveMock(todayFardLog, animatedPalette)
                                DesktopWidgetType.AYAH -> DesktopAyahLiveMock(animatedPalette)
                                DesktopWidgetType.HIJRI_WISDOM -> DesktopHijriWisdomLiveMock(prayerState, animatedPalette)
                            }
                        }
                    }

                    // Interactive Corner Resize Handle (drag vertically or tap to cycle size with spring bounce)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .minimumInteractiveComponentSize()
                            .pointerInput(selectedWidget.id, widgetStyle.size) {
                                detectDragGestures(
                                    onDragStart = {
                                        isResizing = true
                                        resizeDeltaY = 0f
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDragEnd = {
                                        val delta = resizeDeltaY
                                        isResizing = false
                                        resizeDeltaY = 0f
                                        val target = when {
                                            delta > 28f -> when (widgetStyle.size) {
                                                DesktopWidgetSize.COMPACT -> DesktopWidgetSize.STANDARD
                                                DesktopWidgetSize.STANDARD -> DesktopWidgetSize.LARGE
                                                DesktopWidgetSize.LARGE -> DesktopWidgetSize.LARGE
                                            }
                                            delta < -28f -> when (widgetStyle.size) {
                                                DesktopWidgetSize.LARGE -> DesktopWidgetSize.STANDARD
                                                DesktopWidgetSize.STANDARD -> DesktopWidgetSize.COMPACT
                                                DesktopWidgetSize.COMPACT -> DesktopWidgetSize.COMPACT
                                            }
                                            else -> widgetStyle.size.next()
                                        }
                                        if (target != widgetStyle.size) {
                                            onResizeWidget(target)
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    },
                                    onDragCancel = {
                                        isResizing = false
                                        resizeDeltaY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        resizeDeltaY = (resizeDeltaY + dragAmount.y).coerceIn(-120f, 120f)
                                    }
                                )
                            }
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onResizeWidget(widgetStyle.size.next())
                            }
                            .testTag("desktop_stage_resize_handle"),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(animAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInFull,
                                contentDescription = "سحب أو ضغط لتغيير حجم البلوك",
                                tint = Color(0xFF0A0F12),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            // Subtle Phone Launcher App Dock Silhouette (gives unmistakable Desktop context)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (idx == 1) animAccent.copy(alpha = 0.48f)
                                else Color.White.copy(alpha = 0.16f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopPrayerLiveMock(prayerState: LivePrayerUiState, palette: DesktopPreviewPalette) {
    val nextMins = prayerState.todayTimings.minutesFor(prayerState.nextPrayer)
    val prayers = listOf(
        PrayerName.FAJR to prayerState.todayTimings.fajrMinutes,
        PrayerName.DHUHR to prayerState.todayTimings.dhuhrMinutes,
        PrayerName.ASR to prayerState.todayTimings.asrMinutes,
        PrayerName.MAGHRIB to prayerState.todayTimings.maghribMinutes,
        PrayerName.ISHA to prayerState.todayTimings.ishaMinutes
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(prayerState.settings.cityNameAr, color = palette.accentText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(prayerState.hijriDate.shortAr(), color = palette.secondaryText, fontSize = 10.sp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("صلاة ${prayerState.nextPrayer.titleAr} القادمة", color = palette.primaryText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.pillBg)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(formatMinutes12hAr(nextMins), color = palette.accentText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(palette.cellColor)
                .padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            prayers.forEach { (prayer, mins) ->
                val isNext = prayer == prayerState.nextPrayer
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(prayer.titleAr, color = if (isNext) palette.accentText else palette.secondaryText, fontSize = 9.sp, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal)
                    Text(
                        formatMinutes12hAr(mins).substringBefore(" "),
                        color = if (isNext) palette.accentText else palette.primaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopTasbeehLiveMock(count: Int, palette: DesktopPreviewPalette) {
    val phrase = when ((count / 33) % 3) {
        0 -> "سبحان الله"
        1 -> "الحمد لله"
        else -> "الله أكبر"
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(phrase, color = palette.accentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.cellColor)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("تصفير", color = palette.secondaryText, fontSize = 10.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(toArabicDigits(count), color = palette.primaryText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("الدورة الحالية ${toArabicDigits(count % 33)} / ٣٣", color = palette.secondaryText, fontSize = 10.sp)
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.pillBg)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text("+١ سبّح", color = palette.accentText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DesktopFaraidiLiveMock(log: DailyFardLogEntity, palette: DesktopPreviewPalette) {
    val list = listOf(
        "الفجر" to log.fajrDone,
        "الظهر" to log.dhuhrDone,
        "العصر" to log.asrDone,
        "المغرب" to log.maghribDone,
        "العشاء" to log.ishaDone
    )
    val done = list.count { it.second }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("فرائضي اليوم", color = palette.primaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.pillBg)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text("${toArabicDigits(done)} / ٥", color = palette.accentText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            list.forEach { (label, isDone) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isDone) palette.pillBg else palette.cellColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isDone) "✓" else "○", color = if (isDone) palette.accentText else palette.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(label, color = if (isDone) palette.primaryText else palette.secondaryText, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun DesktopAyahLiveMock(palette: DesktopPreviewPalette) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("رقيم • آية اليوم", color = palette.accentText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.pillBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("آية أخرى ↻", color = palette.accentText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
            color = palette.primaryText,
            fontFamily = AmiriFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "سورة الرعد • ٢٨",
            color = palette.secondaryText,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DesktopHijriWisdomLiveMock(prayerState: LivePrayerUiState, palette: DesktopPreviewPalette) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .width(72.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.cellColor)
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(toArabicDigits(prayerState.hijriDate.day), color = palette.accentText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(prayerState.hijriDate.monthNameAr, color = palette.primaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("${toArabicDigits(prayerState.hijriDate.year)} هـ", color = palette.secondaryText, fontSize = 9.sp)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("حكمة اليوم", color = palette.accentText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("↻", color = palette.accentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "«قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ»",
                color = palette.primaryText,
                fontFamily = AmiriFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Text("نهج البلاغة • الحكمة ٨١", color = palette.secondaryText, fontSize = 10.sp)
        }
    }
}

@DrawableRes
private fun artworkForBlockId(blockId: String): Int = when (blockId) {
    RaqeemBlockIds.PRAYER_HERO,
    RaqeemBlockIds.HIJRI_MOMENT,
    RaqeemBlockIds.FARAIDI_TRACKER -> R.drawable.img_block_night_sky_1798548561786

    RaqeemBlockIds.CONTINUE_READING,
    RaqeemBlockIds.DAILY_AYAH,
    RaqeemBlockIds.KHATMAH_PROGRESS,
    RaqeemBlockIds.FATIHA_CAMPAIGN -> R.drawable.img_wallpaper_quran_1798542812053

    RaqeemBlockIds.QIBLA_GLANCE,
    RaqeemBlockIds.QUICK_ACTIONS -> R.drawable.img_wallpaper_kaaba_1798542810704

    RaqeemBlockIds.IMAM_ALI_WISDOM,
    RaqeemBlockIds.ARBAEEN_STEPS,
    RaqeemBlockIds.DUA_FARAJ_BLOCK -> R.drawable.img_wallpaper_shrine_1798542814551

    else -> R.drawable.img_hero_sanctuary_1798542810713
}

/**
 * Rich visual preview banner for each Block in the Block Gallery so users see
 * the block's actual visual identity and artwork at a glance — not text-only cards.
 */
@Composable
fun BlockGalleryVisualPreview(
    meta: BuiltInBlockMeta,
    prayerState: LivePrayerUiState,
    modifier: Modifier = Modifier
) {
    val isOfficial = meta.origin == BlockOrigin.OFFICIAL
    val artRes = artworkForBlockId(meta.id)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
    ) {
        RaqeemAsyncImage(
            resId = artRes,
            contentDescription = meta.titleAr,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x88090D10), Color(0x66090D10), Color(0xCC090D10))
                    )
                )
        )

        // Floating Publisher / Category Badge (Top Start)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0x800B1014)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isOfficial) Icons.Filled.Verified else Icons.Filled.Groups,
                        contentDescription = null,
                        tint = Color(0xFF2DD49A),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = meta.authorAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color(0x66000000)
            ) {
                Text(
                    text = meta.categoryAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        // Miniature Live Visual Mockup of the Block Centered Inside the Banner
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            MiniBlockVisualSnippet(meta.id, prayerState)
        }
    }
}

@Composable
private fun MiniBlockVisualSnippet(blockId: String, prayerState: LivePrayerUiState) {
    val glassShape = RoundedCornerShape(15.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(glassShape)
            .background(Color(0xA60E1318))
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        when (blockId) {
            RaqeemBlockIds.PRAYER_HERO -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("صلاة ${prayerState.nextPrayer.titleAr}", color = Color(0xFF2DD49A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(prayerState.settings.cityNameAr, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
                }
                Text(
                    formatMinutes12hAr(prayerState.todayTimings.minutesFor(prayerState.nextPrayer)),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            RaqeemBlockIds.QUICK_ACTIONS -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(
                    "القرآن" to Icons.Filled.MenuBook,
                    "القبلة" to Icons.Filled.Explore,
                    "الأدعية" to Icons.Filled.AutoStories,
                    "المسبحة" to Icons.Filled.TouchApp
                ).forEach { (label, icon) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(icon, contentDescription = null, tint = Color(0xFF2DD49A), modifier = Modifier.size(14.dp))
                        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            RaqeemBlockIds.CONTINUE_READING -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("سورة يس", color = Color.White, fontFamily = AmiriFontFamily, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("الآية ١٢ • العودة الفورية للتلاوة", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
                }
                Text("أكمل ‹", color = Color(0xFF2DD49A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            RaqeemBlockIds.MINI_TASBEEH -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.TouchApp, contentDescription = null, tint = Color(0xFF2DD49A), modifier = Modifier.size(18.dp))
                    Text("سبحان الله", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text("٣٣ / ٣٣", color = Color(0xFF2DD49A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            RaqeemBlockIds.HIJRI_MOMENT -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = Color(0xFFE8C06A), modifier = Modifier.size(18.dp))
                    Text(prayerState.hijriDate.formattedAr(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            RaqeemBlockIds.FARAIDI_TRACKER -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("الفجر" to true, "الظهر" to true, "العصر" to true, "المغرب" to false, "العشاء" to false).forEach { (name, done) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(if (done) Color(0xFF2DD49A) else Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                        }
                        Text(name, color = Color.White.copy(alpha = if (done) 1f else 0.65f), fontSize = 10.sp)
                    }
                }
            }

            RaqeemBlockIds.DAILY_AYAH -> Text(
                text = "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
                color = Color.White,
                fontFamily = AmiriFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            RaqeemBlockIds.FATIHA_CAMPAIGN -> Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.VolunteerActivism, contentDescription = null, tint = Color(0xFF2DD49A), modifier = Modifier.size(18.dp))
                Text("إهداء سورة الفاتحة لموتى المؤمنين", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            RaqeemBlockIds.QIBLA_GLANCE -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Explore, contentDescription = null, tint = Color(0xFFE8C06A), modifier = Modifier.size(18.dp))
                    Text("زاوية القبلة الدقيقة", color = Color.White, fontSize = 12.sp)
                }
                Text("١٩٢°", color = Color(0xFFE8C06A), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            RaqeemBlockIds.IMAM_ALI_WISDOM -> Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.FormatQuote, contentDescription = null, tint = Color(0xFFE8C06A), modifier = Modifier.size(18.dp))
                Text("«قيمةُ كلِّ امرئٍ ما يُحسِنُهُ»", color = Color.White, fontFamily = AmiriFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            RaqeemBlockIds.SALAWAT_COUNTER -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("اللهم صلِّ على محمد وآل محمد", color = Color.White, fontFamily = AmiriFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("+١", color = Color(0xFF2DD49A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            RaqeemBlockIds.KHATMAH_PROGRESS -> Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تقدّم الختمة", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("١٢ / ٣٠ جزءاً", color = Color(0xFF2DD49A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2DD49A))
                    )
                }
            }

            RaqeemBlockIds.ARBAEEN_STEPS -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.DirectionsWalk, contentDescription = null, tint = Color(0xFF2DD49A), modifier = Modifier.size(18.dp))
                    Text("خطوات الزائر في المسير", color = Color.White, fontSize = 12.sp)
                }
                Text("١٢,٤٠٠", color = Color(0xFF2DD49A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            RaqeemBlockIds.DUA_FARAJ_BLOCK -> Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFFE8C06A), modifier = Modifier.size(16.dp))
                Text("اللّهُمّ كُنْ لِوَلِيّكَ الحُجّةِ بنِ الحَسَن...", color = Color.White, fontFamily = AmiriFontFamily, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            else -> Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF2DD49A), modifier = Modifier.size(16.dp))
                Text("معرض خلفيات العتبات والقرآن عالية الدقة", color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun CustomBlockVisualHeader(plugin: CustomBlockPlugin) {
    val accent = Color(plugin.accentHex)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.85f), Color(0xFF10151A))
                )
            )
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(plugin.authorAr, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(
                text = plugin.titleAr,
                color = Color.White,
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (plugin.hasCounter) {
            Surface(
                shape = CircleShape,
                color = Color(0x55000000),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Text(
                    text = "${toArabicDigits(plugin.counterValue)} / ${toArabicDigits(plugin.targetCount)}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
