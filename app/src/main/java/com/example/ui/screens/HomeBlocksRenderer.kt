package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.local.DailyFardLogEntity
import com.example.data.seed.RaqeemStaticData
import com.example.domain.BlockSize
import com.example.domain.CustomBlockPlugin
import com.example.domain.HijriCalendarEngine
import com.example.domain.HomeBlockConfig
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.RaqeemBlockIds
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import com.example.service.ExportUtils
import com.example.ui.LivePrayerUiState
import com.example.ui.components.AnimatedEmeraldProgressBar
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.HeroSanctuaryArtOverlay
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RollingValueText
import com.example.ui.components.formatCountdownHmsAr
import com.example.ui.components.pressBounce
import com.example.domain.UiSurfaceStyle
import com.example.ui.components.resolveCornerRadius
import com.example.ui.components.softNeumorphBevel
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalUiSurfaceStyle
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import java.util.Calendar

private val LocalBlockStyle = compositionLocalOf<Pair<Float, Long?>> { 0.92f to null }

@Immutable
data class HomeBlockCallbacks(
    val onTogglePrimaryMetric: () -> Unit,
    val onToggleFard: (PrayerName) -> Unit,
    val onIncrementTasbeeh: () -> Unit,
    val onResetTasbeeh: () -> Unit,
    val onIncrementSalawat: () -> Unit,
    val onResetSalawat: () -> Unit,
    val onIncrementCustomBlock: (String) -> Unit,
    val onResetCustomBlock: (String) -> Unit,
    val onOpenPrayerTimes: () -> Unit,
    val onOpenQuran: () -> Unit,
    val onOpenSurah: (Int) -> Unit,
    val onOpenDuas: (String) -> Unit,
    val onOpenDua: (String) -> Unit,
    val onOpenAdhkar: () -> Unit,
    val onOpenQibla: () -> Unit,
    val onOpenRakaat: () -> Unit,
    val onOpenTasbeeh: () -> Unit,
    val onOpenCalendar: () -> Unit,
    val onOpenKhatmah: () -> Unit,
    val onOpenFaraidi: () -> Unit,
    val onOpenMedia: () -> Unit,
    val onOpenVisitorGuide: () -> Unit
)

@Immutable
data class HomeBlockRenderState(
    val prayerState: LivePrayerUiState,
    val showCountdownPrimary: Boolean,
    val todayFardLog: DailyFardLogEntity,
    val completedKhatmahCount: Int,
    val lastSurahName: String,
    val lastSurahNumber: Int,
    val lastAyahNumber: Int,
    val todayDuaId: String,
    val todayDuaTitle: String,
    val todayVerseText: String,
    val todayVerseRef: String
)

/**
 * Elderly-friendly, zero-conflict Edit Mode wrapper for every Home block:
 * displays clear card title + rank badge, instant ↑/↓ reorder, 1-tap Jump-to-Top,
 * Pin/Lock toggle (protects from smart re-ordering), 1-tap resize, color/opacity picker,
 * and hide button — with generous 48.dp+ touch targets and zero scroll conflict.
 */
@Composable
fun EditableBlockWrapper(
    config: HomeBlockConfig,
    isEditMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onCycleSize: () -> Unit,
    onOpenStyleEditor: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    positionIndex: Int = 0,
    blockTitle: String = "",
    smartReasonBadge: String? = null,
    onMoveToTop: () -> Unit = {},
    onTogglePin: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val isCompact = config.size == BlockSize.COMPACT

    Column(
        modifier = modifier
            .then(
                if (isEditMode) {
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            if (config.pinned) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                            }
                        )
                        .padding(6.dp)
                } else {
                    Modifier
                }
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (!isEditMode && !smartReasonBadge.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f),
                modifier = Modifier.testTag("smart_reason_badge_${config.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = smartReasonBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (isEditMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Clear title & rank row so elderly users immediately know which card they are moving
                if (blockTitle.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = toArabicDigits(positionIndex + 1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = blockTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!isCompact && config.pinned) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "مثبّت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Controls bar: Move (Up / Down / Jump-to-Top) + Pin / Color / Resize / Hide
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onMoveUp()
                            },
                            enabled = canMoveUp,
                            modifier = Modifier.testTag("block_up_${config.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = "تحريك لأعلى",
                                tint = if (canMoveUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onMoveDown()
                            },
                            enabled = canMoveDown,
                            modifier = Modifier.testTag("block_down_${config.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowDownward,
                                contentDescription = "تحريك لأسفل",
                                tint = if (canMoveDown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (!isCompact && canMoveUp && positionIndex >= 2) {
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onMoveToTop()
                                },
                                modifier = Modifier.testTag("block_top_${config.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerticalAlignTop,
                                    contentDescription = "نقل للمقدمة",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePin()
                            },
                            modifier = Modifier.testTag("block_pin_${config.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = if (config.pinned) "إلغاء تثبيت البطاقة" else "تثبيت البطاقة في مكانها",
                                tint = if (config.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (!isCompact) {
                            IconButton(
                                onClick = onOpenStyleEditor,
                                modifier = Modifier.testTag("block_style_${config.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Palette,
                                    contentDescription = "تخصيص اللون والشفافية",
                                    tint = config.tintHex?.let { Color(it) } ?: MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCycleSize()
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("block_resize_${config.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = if (isCompact) 7.dp else 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AspectRatio,
                                    contentDescription = "تغيير الحجم",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                if (!isCompact) {
                                    Text(
                                        text = config.size.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRemove()
                            },
                            modifier = Modifier.testTag("block_remove_${config.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "إخفاء البطاقة",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        content()
    }
}

@Composable
fun RenderHomeBlock(
    config: HomeBlockConfig,
    state: HomeBlockRenderState,
    callbacks: HomeBlockCallbacks
) {
    val context = LocalContext.current
    val customPlugin = remember(config.id, state.prayerState.settings.customBlocks) {
        state.prayerState.settings.customBlocks.firstOrNull { it.id == config.id }
    }

    CompositionLocalProvider(LocalBlockStyle provides (config.opacity to config.tintHex)) {
        if (customPlugin != null) {
            CustomPluginBlockCard(
                plugin = customPlugin,
                size = config.size,
                onIncrement = {
                    triggerHaptic(context, 14L)
                    callbacks.onIncrementCustomBlock(customPlugin.id)
                },
                onReset = { callbacks.onResetCustomBlock(customPlugin.id) }
            )
            return@CompositionLocalProvider
        }

        when (config.id) {
            RaqeemBlockIds.PRAYER_HERO -> PrayerHeroBlock(
                prayerState = state.prayerState,
                size = config.size,
                showCountdownPrimary = state.showCountdownPrimary,
                onTogglePrimaryMetric = callbacks.onTogglePrimaryMetric,
                onOpenCalendar = callbacks.onOpenCalendar,
                onOpenPrayerTimes = callbacks.onOpenPrayerTimes
            )

            RaqeemBlockIds.QUICK_ACTIONS -> QuickActionsBlock(
                size = config.size,
                todayDuaTitle = state.todayDuaTitle,
                dayOfWeekAr = state.prayerState.hijriDate.dayOfWeekAr,
                callbacks = callbacks,
                todayDuaId = state.todayDuaId
            )

            RaqeemBlockIds.CONTINUE_READING -> ContinueReadingBlock(
                size = config.size,
                lastSurahName = state.lastSurahName,
                lastSurahNumber = state.lastSurahNumber,
                lastAyahNumber = state.lastAyahNumber,
                completedKhatmahCount = state.completedKhatmahCount,
                onOpenSurah = callbacks.onOpenSurah
            )

            RaqeemBlockIds.MINI_TASBEEH -> InteractiveMiniTasbeehBlock(
                size = config.size,
                count = state.prayerState.settings.dailyTasbeehTotal,
                onTap = {
                    triggerHaptic(context, 14L)
                    callbacks.onIncrementTasbeeh()
                },
                onReset = callbacks.onResetTasbeeh,
                onOpenFull = callbacks.onOpenTasbeeh
            )

            RaqeemBlockIds.HIJRI_MOMENT -> HijriMomentBlock(
                size = config.size,
                prayerState = state.prayerState,
                onOpenCalendar = callbacks.onOpenCalendar
            )

            RaqeemBlockIds.FARAIDI_TRACKER -> FaraidiTrackerBlock(
                size = config.size,
                todayFardLog = state.todayFardLog,
                context = context,
                onToggleFard = callbacks.onToggleFard,
                onOpenFaraidi = callbacks.onOpenFaraidi
            )

            RaqeemBlockIds.DAILY_AYAH -> DailyAyahBlock(
                size = config.size,
                textAr = state.todayVerseText,
                refAr = state.todayVerseRef
            )

            RaqeemBlockIds.FATIHA_CAMPAIGN -> FatihaCampaignBlock(
                size = config.size,
                participations = state.prayerState.settings.fatihaParticipations,
                onOpenKhatmah = callbacks.onOpenKhatmah
            )

            RaqeemBlockIds.WALLPAPERS_STRIP -> WallpapersStripBlock(
                onOpenMedia = callbacks.onOpenMedia
            )

            RaqeemBlockIds.QIBLA_GLANCE -> QiblaGlanceBlock(
                size = config.size,
                prayerState = state.prayerState,
                onOpenQibla = callbacks.onOpenQibla
            )

            RaqeemBlockIds.IMAM_ALI_WISDOM -> ImamAliWisdomBlock(
                size = config.size
            )

            RaqeemBlockIds.SALAWAT_COUNTER -> SalawatCounterBlock(
                size = config.size,
                count = state.prayerState.settings.salawatTotal,
                onTap = {
                    triggerHaptic(context, 14L)
                    callbacks.onIncrementSalawat()
                },
                onReset = callbacks.onResetSalawat
            )

            RaqeemBlockIds.KHATMAH_PROGRESS -> KhatmahProgressBlock(
                size = config.size,
                completedJuz = state.completedKhatmahCount,
                onOpenKhatmah = callbacks.onOpenKhatmah
            )

            RaqeemBlockIds.ARBAEEN_STEPS -> ArbaeenStepsBlock(
                size = config.size,
                steps = state.prayerState.settings.savedWalkSteps,
                onOpenVisitorGuide = callbacks.onOpenVisitorGuide
            )

            RaqeemBlockIds.DUA_FARAJ_BLOCK -> DuaFarajBlock(
                size = config.size,
                onOpenDuas = { callbacks.onOpenDuas("famous") }
            )
        }
    }
}

@Composable
private fun BlockCardSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val (rawOpacity, tintHex) = LocalBlockStyle.current
    val colorScheme = MaterialTheme.colorScheme
    val baseSurface = colorScheme.surface
    val isDark = colorScheme.background.luminance() < 0.3f
    val surfaceStyle = LocalUiSurfaceStyle.current
    val bgColor = remember(baseSurface, rawOpacity, tintHex) {
        val rgb = if (tintHex != null) lerp(baseSurface, Color(tintHex), 0.20f) else baseSurface
        rgb.copy(alpha = rawOpacity.coerceIn(0.25f, 1.0f))
    }
    val accentRim = remember(tintHex) { tintHex?.let { Color(it) } }
    val resolvedCorner = surfaceStyle.resolveCornerRadius(22.dp)
    val shape = RoundedCornerShape(resolvedCorner)
    val bevelMod = Modifier.softNeumorphBevel(
        cornerRadius = 22.dp,
        surfaceColor = bgColor,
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
            modifier = modifier.pressBounce(interactionSource, pressedScale = 0.985f)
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

@Composable
private fun PrayerHeroBlock(
    prayerState: LivePrayerUiState,
    size: BlockSize,
    showCountdownPrimary: Boolean,
    onTogglePrimaryMetric: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenPrayerTimes: () -> Unit
) {
    val (rawOpacity, tintHex) = LocalBlockStyle.current
    val nextPrayerMinutes = prayerState.todayTimings.minutesFor(prayerState.nextPrayer)
    val rawProgress = remember(prayerState.remainingSeconds, prayerState.intervalTotalSeconds) {
        val total = prayerState.intervalTotalSeconds.coerceAtLeast(1).toFloat()
        (1f - (prayerState.remainingSeconds / total)).coerceIn(0.05f, 0.98f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 220f),
        label = "prayer_hero_progress"
    )

    val heroStart = remember(tintHex, rawOpacity) {
        val base = if (tintHex != null) lerp(EmeraldDeep, Color(tintHex), 0.55f) else EmeraldDeep
        base.copy(alpha = rawOpacity.coerceIn(0.4f, 1.0f))
    }
    val heroEnd = remember(tintHex, rawOpacity) {
        val base = if (tintHex != null) lerp(EmeraldPrimary, Color(tintHex), 0.45f) else Color(0xFF0E8F68)
        base.copy(alpha = rawOpacity.coerceIn(0.4f, 1.0f))
    }
    val animHeroStart by animateColorAsState(heroStart, tween(240), label = "hero_grad_start")
    val animHeroEnd by animateColorAsState(heroEnd, tween(240), label = "hero_grad_end")
    val heroBrush = Brush.linearGradient(listOf(animHeroStart, animHeroEnd))

    if (size == BlockSize.COMPACT) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(heroBrush)
                .clickable(onClick = onOpenPrayerTimes)
                .padding(16.dp)
                .testTag("home_prayer_pill")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "صلاة ${prayerState.nextPrayer.titleAr}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatMinutes12hAr(nextPrayerMinutes),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "بعد ${formatCountdownHmsAr(prayerState.remainingSeconds)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1
                )
            }
        }
        return
    }

    val fivePrayerTimes = remember(prayerState.todayTimings) {
        listOf(
            PrayerName.FAJR to prayerState.todayTimings.fajrMinutes,
            PrayerName.DHUHR to prayerState.todayTimings.dhuhrMinutes,
            PrayerName.ASR to prayerState.todayTimings.asrMinutes,
            PrayerName.MAGHRIB to prayerState.todayTimings.maghribMinutes,
            PrayerName.ISHA to prayerState.todayTimings.ishaMinutes
        )
    }

    // Single Iconic Emerald Sanctuary Card (Magnific-style vector geometry + calm live motion)
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(heroBrush)
        ) {
            // Subtle bespoke Islamic geometric vector art & breathing luminous orb
            HeroSanctuaryArtOverlay(modifier = Modifier.matchParentSize())

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Meta Row: Live Next Prayer Pill + Hijri Date Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PulsingLiveDot(color = Color(0xFF7CF0C7), size = 6.dp)
                            Text(
                                text = "صلاة ${prayerState.nextPrayer.titleAr} القادمة",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val hijriInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onOpenCalendar,
                        interactionSource = hijriInteraction,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .pressBounce(hijriInteraction, 0.95f)
                            .testTag("home_hijri_header")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "التقويم الهجري",
                                tint = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${toArabicDigits(prayerState.hijriDate.day)} ${prayerState.hijriDate.monthNameAr} ${toArabicDigits(prayerState.hijriDate.year)} هـ",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.94f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Center Primary Time / Countdown Focus with Spring Tap Bounce & Slide Swap
                val clockInteraction = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressBounce(clockInteraction, 0.97f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = clockInteraction,
                            indication = null,
                            onClick = onTogglePrimaryMetric
                        )
                        .padding(vertical = 4.dp)
                        .testTag("home_prayer_pill"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnimatedContent(
                        targetState = showCountdownPrimary,
                        transitionSpec = {
                            (slideInVertically(tween(220)) { it / 3 } + fadeIn(tween(200))) togetherWith
                                (slideOutVertically(tween(150)) { -it / 3 } + fadeOut(tween(130)))
                        },
                        label = "hero_time_swap"
                    ) { countdown ->
                        Text(
                            text = if (countdown) {
                                formatCountdownHmsAr(prayerState.remainingSeconds)
                            } else {
                                formatMinutes12hAr(nextPrayerMinutes)
                            },
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = if (size == BlockSize.EXPANDED) 48.sp else 40.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }

                    Text(
                        text = if (showCountdownPrimary) {
                            "موعد الأذان ${formatMinutes12hAr(nextPrayerMinutes)}  •  اضغط للتبديل"
                        } else {
                            "المتبقي ${formatCountdownHmsAr(prayerState.remainingSeconds)}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.90f),
                        fontWeight = FontWeight.Medium
                    )

                    // Subtle Luminous Progress Track
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .width(164.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }

                // Integrated Frosted 5-Prayer Strip inside the Hero Card
                if (size == BlockSize.EXPANDED) {
                    val stripInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onOpenPrayerTimes,
                        interactionSource = stripInteraction,
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.13f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressBounce(stripInteraction, 0.985f)
                            .testTag("home_all_timings_link")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            fivePrayerTimes.forEach { (prayer, mins) ->
                                val isNext = prayer == prayerState.nextPrayer
                                val pillBg by animateColorAsState(
                                    targetValue = if (isNext) Color.White else Color.Transparent,
                                    animationSpec = tween(240),
                                    label = "strip_pill_bg_${prayer.key}"
                                )
                                val pillScale by animateFloatAsState(
                                    targetValue = if (isNext) 1.03f else 1f,
                                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
                                    label = "strip_pill_scale_${prayer.key}"
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .graphicsLayer {
                                            scaleX = pillScale
                                            scaleY = pillScale
                                        }
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(pillBg)
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = prayer.titleAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isNext) EmeraldPrimary else Color.White.copy(alpha = 0.78f),
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        text = formatMinutes12hAr(mins).substringBefore(" "),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isNext) EmeraldDeep else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class QuickActionSpec(
    val title: String,
    val icon: ImageVector,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun QuickActionsBlock(
    size: BlockSize,
    todayDuaTitle: String,
    dayOfWeekAr: String,
    callbacks: HomeBlockCallbacks,
    todayDuaId: String
) {
    val actions = remember(callbacks) {
        listOf(
            QuickActionSpec("القرآن", Icons.Filled.MenuBook, "ribbon_quran", callbacks.onOpenQuran),
            QuickActionSpec("القبلة", Icons.Filled.Explore, "ribbon_qibla", callbacks.onOpenQibla),
            QuickActionSpec("الأدعية", Icons.Filled.AutoStories, "ribbon_duas") { callbacks.onOpenDuas("all") },
            QuickActionSpec("المسبحة", Icons.Filled.TouchApp, "ribbon_tasbeeh", callbacks.onOpenTasbeeh)
        )
    }

    if (size == BlockSize.COMPACT) {
        BlockCardSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                actions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { action ->
                            Surface(
                                onClick = action.onClick,
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(action.tag)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = action.icon,
                                        contentDescription = action.title,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = action.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // Unified Pure-White Worship Dock Card (tactile spring circles + clean daily row)
    BlockCardSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                actions.forEach { action ->
                    val itemInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = action.onClick,
                        interactionSource = itemInteraction,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .pressBounce(itemInteraction, pressedScale = 0.92f)
                            .testTag(action.tag)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = action.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = action.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (size == BlockSize.EXPANDED) {
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        val actsInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { callbacks.onOpenDuas("months") },
                            interactionSource = actsInteraction,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .pressBounce(actsInteraction, 0.95f)
                                .testTag("home_pill_acts")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "أعمال اليوم",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    item {
                        WorshipPill(label = todayDuaTitle, tag = "home_pill_dua") { callbacks.onOpenDua(todayDuaId) }
                    }
                    item {
                        WorshipPill(label = "زيارة يوم $dayOfWeekAr", tag = "home_pill_ziyarah") { callbacks.onOpenDuas("ziyarat") }
                    }
                    item {
                        WorshipPill(label = "الأذكار", tag = "home_pill_adhkar", onClick = callbacks.onOpenAdhkar)
                    }
                    item {
                        WorshipPill(label = "عداد الركع", tag = "ribbon_rakaat", onClick = callbacks.onOpenRakaat)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorshipPill(label: String, tag: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        modifier = Modifier
            .pressBounce(interactionSource, 0.95f)
            .testTag(tag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun ContinueReadingBlock(
    size: BlockSize,
    lastSurahName: String,
    lastSurahNumber: Int,
    lastAyahNumber: Int,
    completedKhatmahCount: Int,
    onOpenSurah: (Int) -> Unit
) {
    BlockCardSurface(
        onClick = { onOpenSurah(lastSurahNumber) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_continue_reading")
    ) {
        if (size == BlockSize.COMPACT) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "متابعة التلاوة",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "سورة $lastSurahName",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "الآية ${toArabicDigits(lastAyahNumber)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val ratio = (completedKhatmahCount / 30f).coerceIn(0f, 1f)
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressRing(
                        progress = ratio,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        progressColor = MaterialTheme.colorScheme.primary,
                        size = 50.dp,
                        strokeWidth = 3.5.dp
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "متابعة التلاوة",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "سورة $lastSurahName",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الآية ${toArabicDigits(lastAyahNumber)} • ختمتك ${toArabicDigits(completedKhatmahCount)} من ٣٠ جزءاً",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "أكمل",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "فتح السورة",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (size == BlockSize.EXPANDED) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AnimatedEmeraldProgressBar(
                            progress = ratio,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            fillColor = MaterialTheme.colorScheme.primary,
                            height = 6.dp
                        )
                        Text(
                            text = "نسبة إنجاز الختمة ${toArabicDigits((ratio * 100).toInt())}٪",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveMiniTasbeehBlock(
    size: BlockSize,
    count: Int,
    onTap: () -> Unit,
    onReset: () -> Unit,
    onOpenFull: () -> Unit
) {
    val phrase = remember(count) {
        when ((count / 33) % 3) {
            0 -> "سبحان الله"
            1 -> "الحمد لله"
            else -> "الله أكبر"
        }
    }

    BlockCardSurface(
        onClick = onTap,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("block_mini_tasbeeh")
    ) {
        if (size == BlockSize.COMPACT) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "المسبحة",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = toArabicDigits(count),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$phrase • المس للعدّ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "المسبحة الفورية • $phrase",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${toArabicDigits(count)} تسبيحة اليوم",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اضغط على البطاقة للتسبيح السريع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onReset) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "تصفير",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onOpenFull,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "المزيد",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HijriMomentBlock(
    size: BlockSize,
    prayerState: LivePrayerUiState,
    onOpenCalendar: () -> Unit
) {
    val nextOccasion = remember(prayerState.hijriDate) {
        HijriCalendarEngine.occasionsForMonth(prayerState.hijriDate.month)
            .firstOrNull { it.hijriDay >= prayerState.hijriDate.day }
            ?: HijriCalendarEngine.occasionsForMonth((prayerState.hijriDate.month % 12) + 1).firstOrNull()
    }

    BlockCardSurface(
        onClick = onOpenCalendar,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("block_hijri_moment")
    ) {
        if (size == BlockSize.COMPACT) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = prayerState.hijriDate.monthNameAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = toArabicDigits(prayerState.hijriDate.day),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = nextOccasion?.titleAr ?: prayerState.hijriDate.dayOfWeekAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = prayerState.hijriDate.formattedAr(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = nextOccasion?.let { "المناسبة القادمة: ${it.titleAr}" } ?: prayerState.gregorianDateAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "التقويم",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FaraidiTrackerBlock(
    size: BlockSize,
    todayFardLog: DailyFardLogEntity,
    context: Context,
    onToggleFard: (PrayerName) -> Unit,
    onOpenFaraidi: () -> Unit
) {
    val fivePrayers = listOf(
        PrayerName.FAJR to todayFardLog.fajrDone,
        PrayerName.DHUHR to todayFardLog.dhuhrDone,
        PrayerName.ASR to todayFardLog.asrDone,
        PrayerName.MAGHRIB to todayFardLog.maghribDone,
        PrayerName.ISHA to todayFardLog.ishaDone
    )
    val doneCount = fivePrayers.count { it.second }

    if (size == BlockSize.COMPACT) {
        BlockCardSurface(
            onClick = onOpenFaraidi,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_open_faraidi")
        ) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "فرائضي",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${toArabicDigits(doneCount)} / ٥",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (doneCount == 5) "أتممت صلواتك اليوم" else "توثيق الصلوات والفوائت",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        return
    }

    BlockCardSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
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
                    Text(
                        text = "فرائضي اليوم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (doneCount == 5) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        RollingValueText(
                            text = if (doneCount == 5) "أتممتها ✓" else "${toArabicDigits(doneCount)} / ٥",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (doneCount == 5) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = "قضاء الفوائت ‹",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenFaraidi)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("home_open_faraidi")
                )
            }

            AnimatedEmeraldProgressBar(
                progress = doneCount / 5f,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                fillColor = MaterialTheme.colorScheme.primary,
                height = 4.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                fivePrayers.forEach { (prayer, isDone) ->
                    val interaction = remember { MutableInteractionSource() }
                    val bubbleBg by animateColorAsState(
                        targetValue = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        animationSpec = tween(220),
                        label = "fard_bubble_${prayer.key}"
                    )
                    val bubbleScale by animateFloatAsState(
                        targetValue = if (isDone) 1.06f else 1f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 360f),
                        label = "fard_scale_${prayer.key}"
                    )
                    Surface(
                        onClick = {
                            triggerHaptic(context, 16L)
                            onToggleFard(prayer)
                        },
                        interactionSource = interaction,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .pressBounce(interaction, 0.90f)
                            .testTag("home_fard_${prayer.key}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .graphicsLayer {
                                        scaleX = bubbleScale
                                        scaleY = bubbleScale
                                    }
                                    .clip(CircleShape)
                                    .background(bubbleBg),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = isDone,
                                    transitionSpec = {
                                        (scaleIn(spring(0.5f, 380f)) + fadeIn(tween(140))) togetherWith
                                            (scaleOut(tween(110)) + fadeOut(tween(110)))
                                    },
                                    label = "fard_check_${prayer.key}"
                                ) { checked ->
                                    if (checked) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "أديت",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.outline)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = prayer.titleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isDone) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyAyahBlock(
    size: BlockSize,
    textAr: String,
    refAr: String
) {
    val context = LocalContext.current
    BlockCardSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (size == BlockSize.COMPACT) 14.dp else 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "آية اليوم",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = {
                        ExportUtils.sharePlainText(
                            context = context,
                            title = "آية اليوم — تطبيق رقيم",
                            text = "﴿ $textAr ﴾\n— $refAr\nعبر تطبيق رقيم"
                        )
                    },
                    modifier = Modifier.testTag("home_share_daily_verse")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "مشاركة الآية",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = "﴿ $textAr ﴾",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = when (size) {
                        BlockSize.COMPACT -> 18.sp
                        BlockSize.STANDARD -> 24.sp
                        BlockSize.EXPANDED -> 27.sp
                    },
                    lineHeight = when (size) {
                        BlockSize.COMPACT -> 28.sp
                        BlockSize.STANDARD -> 40.sp
                        BlockSize.EXPANDED -> 45.sp
                    }
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                )
                Text(
                    text = refAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                )
            }
        }
    }
}

@Composable
private fun FatihaCampaignBlock(
    size: BlockSize,
    participations: Int,
    onOpenKhatmah: () -> Unit
) {
    BlockCardSurface(
        onClick = onOpenKhatmah,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_fatiha_activity_card")
    ) {
        if (size == BlockSize.COMPACT) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "سورة الفاتحة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${toArabicDigits(participations)} إهداء",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "شارك بالختمة",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolunteerActivism,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "قراءة سورة الفاتحة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "أهدِ ثوابها لموتى المؤمنين • ${toArabicDigits(participations)} مشاركة لك",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "فتح الختمات",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WallpapersStripBlock(onOpenMedia: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "خلفيات الهاتف",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "عرض الكل ‹",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenMedia)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("home_wallpapers_more")
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(RaqeemStaticData.wallpapers, key = { it.id }) { wp ->
                Box(
                    modifier = Modifier
                        .width(126.dp)
                        .aspectRatio(0.72f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenMedia)
                        .testTag("home_wallpaper_${wp.id}")
                ) {
                    RaqeemAsyncImage(
                        resId = wp.drawableRes,
                        contentDescription = wp.titleAr,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xBF000000))
                                )
                            )
                            .padding(10.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = wp.titleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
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

@Composable
private fun QiblaGlanceBlock(
    size: BlockSize,
    prayerState: LivePrayerUiState,
    onOpenQibla: () -> Unit
) {
    val bearing = remember(prayerState.settings.latitude, prayerState.settings.longitude) {
        PrayerTimeCalculator.calculateBearing(
            prayerState.settings.latitude,
            prayerState.settings.longitude,
            21.4225,
            39.8262
        ).toInt()
    }

    BlockCardSurface(onClick = onOpenQibla, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "اتجاه القبلة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = "${toArabicDigits(bearing)}°",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (size == BlockSize.COMPACT) prayerState.settings.cityNameAr else "اضغط لفتح البوصلة والواقع المعزز من ${prayerState.settings.cityNameAr}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ImamAliWisdomBlock(size: BlockSize) {
    val context = LocalContext.current
    val dayIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    var offset by remember { mutableIntStateOf(0) }
    val item = RaqeemBlockCatalog.imamAliWisdoms[(dayIndex + offset) % RaqeemBlockCatalog.imamAliWisdoms.size]

    BlockCardSurface(
        onClick = { offset++ },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("block_imam_ali_wisdom")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FormatQuote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "حكمة من نهج البلاغة • مجتمع النجف",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        ExportUtils.sharePlainText(
                            context = context,
                            title = "حكمة من نهج البلاغة",
                            text = "«${item.first}»\n— ${item.second}\nعبر بلوك المجتمع في تطبيق رقيم"
                        )
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "مشاركة الحكمة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = "«${item.first}»",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = if (size == BlockSize.EXPANDED) 24.sp else 20.sp,
                    lineHeight = 32.sp
                ),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${item.second} • اضغط لحكمة أخرى",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SalawatCounterBlock(
    size: BlockSize,
    count: Int,
    onTap: () -> Unit,
    onReset: () -> Unit
) {
    BlockCardSurface(
        onClick = onTap,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("block_salawat_counter")
    ) {
        if (size == BlockSize.COMPACT) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "الصلوات المحمدية",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = toArabicDigits(count),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "اللهم صلِّ على محمد وآل محمد",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "حملة الصلوات • بلوك مجتمعي",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "اللهم صلِّ على محمد وآل محمد",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 20.sp),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "العدد اليوم: ${toArabicDigits(count)} • المس البطاقة للإضافة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onReset) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تصفير", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun KhatmahProgressBlock(
    size: BlockSize,
    completedJuz: Int,
    onOpenKhatmah: () -> Unit
) {
    val ratio = (completedJuz / 30f).coerceIn(0f, 1f)
    BlockCardSurface(onClick = onOpenKhatmah, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "الختمة القرآنية",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${toArabicDigits(completedJuz)} / ٣٠ جزءاً",
                style = if (size == BlockSize.COMPACT) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio.coerceAtLeast(0.04f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Composable
private fun ArbaeenStepsBlock(
    size: BlockSize,
    steps: Int,
    onOpenVisitorGuide: () -> Unit
) {
    BlockCardSurface(onClick = onOpenVisitorGuide, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "خطوات المسير",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Filled.DirectionsWalk,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = toArabicDigits(steps),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (size == BlockSize.COMPACT) "دليل الزائر" else "اضغط لفتح دليل زائر الأربعين والمواكب",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DuaFarajBlock(size: BlockSize, onOpenDuas: () -> Unit) {
    BlockCardSurface(onClick = onOpenDuas, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "دعاء الفرج • مجتمع رقيم",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "اللّهُمّ كُنْ لِوَلِيّكَ الحُجّةِ بنِ الحَسَن صَلَواتُكَ عَلَيهِ وَعَلى آبائِهِ في هذِهِ السّاعَةِ وَفي كُلّ ساعَةٍ وَلِيّاً وَحافِظاً وَقائِداً وَناصِراً وَدَليلاً وَعَيناً حَتّى تُسْكِنَهُ أَرْضَكَ طَوْعاً وَتُمَتّعَهُ فيها طَويلاً.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = if (size == BlockSize.EXPANDED) 22.sp else 19.sp,
                    lineHeight = 32.sp
                ),
                maxLines = if (size == BlockSize.COMPACT) 3 else 6,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CustomPluginBlockCard(
    plugin: CustomBlockPlugin,
    size: BlockSize,
    onIncrement: () -> Unit,
    onReset: () -> Unit
) {
    val accent = Color(plugin.accentHex)
    BlockCardSurface(
        onClick = if (plugin.hasCounter) onIncrement else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_block_${plugin.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plugin.authorAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (plugin.hasCounter) {
                    IconButton(onClick = onReset) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "تصفير",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = plugin.titleAr,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = if (size == BlockSize.COMPACT) 19.sp else 22.sp
                ),
                fontWeight = FontWeight.Bold
            )

            if (plugin.bodyAr.isNotBlank()) {
                Text(
                    text = plugin.bodyAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (size == BlockSize.COMPACT) 2 else 5,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (plugin.hasCounter) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${toArabicDigits(plugin.counterValue)} / ${toArabicDigits(plugin.targetCount)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "زيادة",
                                tint = accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "إضافة",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
