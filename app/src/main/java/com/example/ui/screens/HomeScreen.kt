package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Filter9Plus
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import androidx.compose.material3.Slider
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.core.view.WindowCompat
import android.app.Activity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.DailyFardLogEntity
import com.example.data.seed.DuasCatalog
import com.example.data.seed.QuranCatalog
import com.example.data.seed.RaqeemStaticData
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackItem
import com.example.domain.BlockSize
import com.example.domain.CityLocation
import com.example.domain.CustomBlockPlugin
import com.example.domain.DailyWirdProgress
import com.example.domain.HomeBackdropStyle
import com.example.domain.HomeBlockConfig
import com.example.domain.HomeLayoutPreset
import com.example.domain.HomeUsageProfile
import com.example.domain.PrayerName
import com.example.domain.QuickToolTarget
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.RaqeemBlockIds
import com.example.domain.SmartHomeRankingEngine
import com.example.domain.UiSurfaceStyle
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.service.AudioQueueState
import com.example.ui.LivePrayerUiState
import com.example.ui.components.AdaptiveMetrics
import com.example.ui.components.DailyWirdRoutineCard
import com.example.ui.components.FloatingHomeEditDock
import com.example.ui.components.LocalAdaptiveMetrics
import com.example.ui.components.LocalOverlayBackdropState
import com.example.ui.components.SmartHomeSuggestionCard
import com.example.ui.components.UpgradedHomeCustomizerSheet
import com.example.ui.components.backdropBlurSource
import com.example.ui.components.rememberBackdropBlurState
import com.example.ui.components.FluidTapHalo
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.HeroSanctuaryArtOverlay
import com.example.ui.components.OfflineCityPickerDialog
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.UnifiedSearchSheet
import com.example.ui.components.formatCountdownHmsAr
import com.example.ui.components.resolveCornerRadius
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LocalUiSurfaceStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar
import kotlin.math.roundToInt

private data class DailyVerseItem(
    val textAr: String,
    val refAr: String
)

private val dailyVerses: List<DailyVerseItem> =
    RaqeemBlockCatalog.dailyVerses.map { (text, ref) -> DailyVerseItem(text, ref) }

private val homeBlockTintSwatches: List<Pair<String, Long?>> = listOf(
    "افتراضي" to null,
    "زمردي" to 0xFF0D7A5FL,
    "أزرق سماوي" to 0xFF1D5D9BL,
    "ذهبي دافئ" to 0xFFB88424L,
    "عنّابي هادئ" to 0xFF9C3D54L,
    "بنفسجي ليلي" to 0xFF6D3C87L,
    "أردوازي" to 0xFF2C3E50L
)

private sealed interface BentoRow {
    val key: String

    data class Full(val block: HomeBlockConfig, val index: Int) : BentoRow {
        override val key = "full_${block.id}"
    }

    data class PairRow(
        val first: HomeBlockConfig,
        val firstIndex: Int,
        val second: HomeBlockConfig?,
        val secondIndex: Int?
    ) : BentoRow {
        override val key = "pair_${first.id}_${second?.id ?: "empty"}"
    }
}

private fun packBlocksIntoBentoRows(
    blocks: List<HomeBlockConfig>,
    pairMediumBlocks: Boolean = false
): List<BentoRow> {
    val rows = mutableListOf<BentoRow>()
    var i = 0
    while (i < blocks.size) {
        val current = blocks[i]
        val canPairCurrent = current.size == BlockSize.COMPACT || (pairMediumBlocks && current.size != BlockSize.EXPANDED)
        if (canPairCurrent) {
            val next = blocks.getOrNull(i + 1)
            val canPairNext = next != null && (next.size == BlockSize.COMPACT || (pairMediumBlocks && next.size != BlockSize.EXPANDED))
            if (next != null && canPairNext) {
                rows.add(BentoRow.PairRow(current, i, next, i + 1))
                i += 2
            } else if (current.size == BlockSize.COMPACT) {
                rows.add(BentoRow.PairRow(current, i, null, null))
                i += 1
            } else {
                rows.add(BentoRow.Full(current, i))
                i += 1
            }
        } else {
            rows.add(BentoRow.Full(current, i))
            i += 1
        }
    }
    return rows
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    prayerState: LivePrayerUiState,
    remainingSecondsFlow: StateFlow<Int>,
    homeBlocks: List<HomeBlockConfig>,
    metrics: AdaptiveMetrics,
    todayFardLog: DailyFardLogEntity,
    completedKhatmahCount: Int,
    onSelectCity: (CityLocation) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSelectBackdrop: (HomeBackdropStyle) -> Unit,
    onMoveBlock: (String, Int) -> Unit,
    onCycleBlockSize: (String) -> Unit,
    onToggleBlock: (String, BlockSize) -> Unit,
    onUpdateBlockStyle: (String, Float, Long?) -> Unit,
    onRemoveBlock: (String) -> Unit,
    onResetLayout: () -> Unit,
    onOpenBlockStore: () -> Unit,
    onToggleFard: (PrayerName) -> Unit,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onIncrementSalawat: () -> Unit,
    onResetSalawat: () -> Unit,
    onIncrementCustomBlock: (String) -> Unit,
    onResetCustomBlock: (String) -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenDuas: (String) -> Unit,
    onOpenDua: (String) -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenRakaat: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenKhatmah: () -> Unit,
    onOpenFaraidi: () -> Unit,
    onOpenMedia: () -> Unit,
    onOpenVisitorGuide: () -> Unit,
    onOpenAudioStudio: () -> Unit = {},
    audioStateFlow: StateFlow<AudioPlaybackState>? = null,
    audioQueueFlow: StateFlow<AudioQueueState>? = null,
    audioStudioPrefsFlow: StateFlow<AudioStudioPreferences>? = null,
    onOpenAudioSearch: (String, Boolean) -> Unit = { _, _ -> onOpenAudioStudio() },
    onOpenAudioFullPlayer: () -> Unit = onOpenAudioStudio,
    onPlayQuickAudioTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit = { _, _ -> onOpenAudioStudio() },
    onToggleAudioPauseResume: () -> Unit = {},
    onNextAudioTrack: () -> Unit = {},
    dailyWirdProgress: DailyWirdProgress = DailyWirdProgress(0, 0, 4, false, false, 0),
    onOpenMushafPage: (Int) -> Unit = { onOpenQuran() },
    onLogWirdQuranPage: (Int) -> Unit = {},
    onSetWirdQuranGoal: (Int) -> Unit = {},
    onToggleWirdMorningAdhkar: () -> Unit = {},
    onToggleWirdEveningAdhkar: () -> Unit = {},
    onOpenAdhkarTab: (Int) -> Unit = { onOpenAdhkar() },
    onMoveBlockToTop: (String) -> Unit = {},
    onToggleBlockPinned: (String) -> Unit = {},
    onRestoreBlocksSnapshot: (List<HomeBlockConfig>) -> Unit = {},
    onSetSmartOrderingEnabled: (Boolean) -> Unit = {},
    onApplyLayoutPreset: (HomeLayoutPreset) -> Unit = {},
    onDismissSmartSuggestion: (String) -> Unit = {},
    onResetSmartLearning: () -> Unit = {}
) {
    var showCityPicker by remember { mutableStateOf(false) }
    var showMoreOptionsSheet by remember { mutableStateOf(false) }
    var showCustomizerSheet by remember { mutableStateOf(false) }
    var showUnifiedSearch by remember { mutableStateOf(false) }
    var showCountdownPrimary by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var editSnapshotBlocks by remember { mutableStateOf<List<HomeBlockConfig>?>(null) }
    var lastHiddenBlock by remember { mutableStateOf<Pair<String, String>?>(null) }
    var stylingBlockId by remember { mutableStateOf<String?>(null) }

    val enterEditMode: () -> Unit = {
        if (!isEditMode) {
            editSnapshotBlocks = homeBlocks
            lastHiddenBlock = null
            isEditMode = true
        }
    }
    val exitEditModeSave: () -> Unit = {
        isEditMode = false
        editSnapshotBlocks = null
        lastHiddenBlock = null
    }
    val exitEditModeCancel: () -> Unit = {
        val snap = editSnapshotBlocks
        if (snap != null && snap != homeBlocks) {
            onRestoreBlocksSnapshot(snap)
        }
        isEditMode = false
        editSnapshotBlocks = null
        lastHiddenBlock = null
    }

    // Accidental-tap safeguard: pressing system Back immediately exits Edit Mode cleanly
    BackHandler(enabled = isEditMode) {
        exitEditModeSave()
    }

    val dayOfWeek = remember { Calendar.getInstance().get(Calendar.DAY_OF_WEEK) }
    val dayOfYear = remember(prayerState.currentHour24) { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val nowEpochDay = remember(prayerState.currentHour24) { SmartHomeRankingEngine.localEpochDay() }
    val smartOrderingEnabled = prayerState.settings.smartHomeOrderingEnabled
    val usageProfile = prayerState.settings.homeUsageProfile

    val todayDua = remember(dayOfWeek) {
        DuasCatalog.duaForDayOfWeek(dayOfWeek)
    }
    val todayVerse = remember(dayOfYear) {
        dailyVerses[dayOfYear % dailyVerses.size]
    }
    val lastSurahMeta = remember(prayerState.settings.lastReadSurah) {
        QuranCatalog.surahByNumber(prayerState.settings.lastReadSurah)
    }

    // Filter out PRAYER_HERO and QUICK_ACTIONS from the lower sheet since Zone 1 Sanctuary Header renders them natively
    val rawSheetBlocks = remember(homeBlocks) {
        homeBlocks.filter {
            it.enabled && it.id != RaqeemBlockIds.PRAYER_HERO && it.id != RaqeemBlockIds.QUICK_ACTIONS
        }
    }
    // Apply Smart Adaptive Ordering outside Edit Mode (inside Edit Mode, show exact manual order for calm editing)
    val rankedResult = remember(rawSheetBlocks, usageProfile, smartOrderingEnabled, isEditMode, nowEpochDay, prayerState.currentHour24) {
        SmartHomeRankingEngine.rankHomeBlocks(
            sheetBlocks = rawSheetBlocks,
            profile = usageProfile,
            smartEnabled = smartOrderingEnabled && !isEditMode,
            nowEpochDay = nowEpochDay,
            hourOfDay = prayerState.currentHour24
        )
    }
    val sheetBlocks = rankedResult.orderedBlocks
    val leadPromotedBlockId = remember(rankedResult) {
        rankedResult.orderedBlocks.firstOrNull { !it.pinned && it.id in rankedResult.smartPromotionReasons }?.id
    }
    val bentoRows = remember(sheetBlocks, metrics.homeBlockColumns) {
        packBlocksIntoBentoRows(sheetBlocks, pairMediumBlocks = metrics.homeBlockColumns >= 2)
    }
    val smartSuggestion = remember(homeBlocks, usageProfile, smartOrderingEnabled, nowEpochDay, prayerState.currentHour24) {
        SmartHomeRankingEngine.findSmartBlockSuggestion(
            allConfiguredBlocks = homeBlocks,
            profile = usageProfile,
            smartEnabled = smartOrderingEnabled,
            nowEpochDay = nowEpochDay,
            hourOfDay = prayerState.currentHour24
        )
    }
    val prioritizeAudioHub = remember(usageProfile, smartOrderingEnabled, nowEpochDay, prayerState.currentHour24) {
        SmartHomeRankingEngine.shouldPrioritizeAudioHub(
            profile = usageProfile,
            smartEnabled = smartOrderingEnabled,
            nowEpochDay = nowEpochDay,
            hourOfDay = prayerState.currentHour24
        )
    }
    val topHabits = remember(usageProfile, nowEpochDay, prayerState.currentHour24) {
        SmartHomeRankingEngine.topUsedFeatures(
            profile = usageProfile,
            nowEpochDay = nowEpochDay,
            hourOfDay = prayerState.currentHour24,
            limit = 3
        )
    }
    val resolveBlockTitle: (String) -> String = remember(prayerState.settings.customBlocks) {
        { id ->
            RaqeemBlockCatalog.findBuiltIn(id)?.titleAr
                ?: prayerState.settings.customBlocks.firstOrNull { it.id == id }?.titleAr
                ?: "بطاقة"
        }
    }
    val handleRemoveBlock: (String) -> Unit = { blockId ->
        lastHiddenBlock = blockId to resolveBlockTitle(blockId)
        onRemoveBlock(blockId)
    }

    val renderState = remember(
        prayerState,
        showCountdownPrimary,
        todayFardLog,
        completedKhatmahCount,
        lastSurahMeta,
        todayDua,
        todayVerse
    ) {
        HomeBlockRenderState(
            prayerState = prayerState,
            showCountdownPrimary = showCountdownPrimary,
            todayFardLog = todayFardLog,
            completedKhatmahCount = completedKhatmahCount,
            lastSurahName = lastSurahMeta.nameAr,
            lastSurahNumber = lastSurahMeta.number,
            lastAyahNumber = prayerState.settings.lastReadAyah,
            todayDuaId = todayDua.id,
            todayDuaTitle = todayDua.titleAr,
            todayVerseText = todayVerse.textAr,
            todayVerseRef = todayVerse.refAr
        )
    }

    val callbacks = remember(
        onToggleFard, onIncrementTasbeeh, onResetTasbeeh, onIncrementSalawat, onResetSalawat,
        onIncrementCustomBlock, onResetCustomBlock, onOpenPrayerTimes, onOpenQuran, onOpenSurah,
        onOpenDuas, onOpenDua, onOpenAdhkar, onOpenQibla, onOpenRakaat, onOpenTasbeeh,
        onOpenCalendar, onOpenKhatmah, onOpenFaraidi, onOpenMedia, onOpenVisitorGuide
    ) {
        HomeBlockCallbacks(
            onTogglePrimaryMetric = { showCountdownPrimary = !showCountdownPrimary },
            onToggleFard = onToggleFard,
            onIncrementTasbeeh = onIncrementTasbeeh,
            onResetTasbeeh = onResetTasbeeh,
            onIncrementSalawat = onIncrementSalawat,
            onResetSalawat = onResetSalawat,
            onIncrementCustomBlock = onIncrementCustomBlock,
            onResetCustomBlock = onResetCustomBlock,
            onOpenPrayerTimes = onOpenPrayerTimes,
            onOpenQuran = onOpenQuran,
            onOpenSurah = onOpenSurah,
            onOpenDuas = onOpenDuas,
            onOpenDua = onOpenDua,
            onOpenAdhkar = onOpenAdhkar,
            onOpenQibla = onOpenQibla,
            onOpenRakaat = onOpenRakaat,
            onOpenTasbeeh = onOpenTasbeeh,
            onOpenCalendar = onOpenCalendar,
            onOpenKhatmah = onOpenKhatmah,
            onOpenFaraidi = onOpenFaraidi,
            onOpenMedia = onOpenMedia,
            onOpenVisitorGuide = onOpenVisitorGuide
        )
    }

    val listState = rememberLazyListState()
    val heroCoversStatusBar by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex == 0 }
    }
    val statusView = LocalView.current
    val isDarkMode = MaterialTheme.colorScheme.background.luminance() < 0.3f
    if (!statusView.isInEditMode) {
        DisposableEffect(statusView, isDarkMode, heroCoversStatusBar) {
            val window = (statusView.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, statusView)
                    .isAppearanceLightStatusBars = !isDarkMode && !heroCoversStatusBar
            }
            onDispose {
                val exitWindow = (statusView.context as? Activity)?.window
                if (exitWindow != null) {
                    WindowCompat.getInsetsController(exitWindow, statusView)
                        .isAppearanceLightStatusBars = !isDarkMode
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = metrics.contentMaxWidth)
                .testTag("home_scroll_list"),
            contentPadding = PaddingValues(
                bottom = when {
                    isEditMode && metrics.useNavigationRail -> 196.dp
                    isEditMode -> 252.dp
                    metrics.useNavigationRail -> 104.dp
                    else -> 142.dp
                }
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // =========================================================================
            // ZONE 1: Compact Rich Emerald Sanctuary Header + Seamless Rounded Sheet Cap
            // =========================================================================
            item(key = "sanctuary_header") {
                EmeraldSanctuaryHeader(
                    prayerState = prayerState,
                    remainingSecondsFlow = remainingSecondsFlow,
                    showCountdownPrimary = showCountdownPrimary,
                    isEditMode = isEditMode,
                    smartOrderingEnabled = smartOrderingEnabled,
                    usageProfile = usageProfile,
                    nowEpochDay = nowEpochDay,
                    todayDuaId = todayDua.id,
                    todayDuaTitle = todayDua.titleAr,
                    onTogglePrimaryMetric = { showCountdownPrimary = !showCountdownPrimary },
                    onToggleEditMode = { if (isEditMode) exitEditModeSave() else enterEditMode() },
                    onOpenCustomizer = { showCustomizerSheet = true },
                    onOpenMoreOptions = { showMoreOptionsSheet = true },
                    onOpenCalendar = onOpenCalendar,
                    onOpenQibla = onOpenQibla,
                    onOpenPrayerTimes = onOpenPrayerTimes,
                    onOpenQuran = onOpenQuran,
                    onOpenRakaat = onOpenRakaat,
                    onOpenDuas = onOpenDuas,
                    onOpenDua = onOpenDua,
                    onOpenTasbeeh = onOpenTasbeeh,
                    onOpenAdhkar = onOpenAdhkar,
                    onOpenAudioStudio = onOpenAudioStudio,
                    onOpenUnifiedSearch = { showUnifiedSearch = true },
                    onResumeMushaf = { onOpenMushafPage(lastSurahMeta.startPage) }
                )
            }

            // =========================================================================
            // ZONE 2: Clean White/Emerald Sheet Content
            // =========================================================================

            // Compact 5-Prayer Daily Strip Card (1 tap -> full Prayer Times)
            item(key = "five_prayers_strip") {
                CompactFivePrayersStrip(
                    prayerState = prayerState,
                    onOpenPrayerTimes = onOpenPrayerTimes,
                    modifier = Modifier.padding(horizontal = metrics.horizontalPadding)
                )
            }

            // Smart Zone 2 Priority: if Audio Studio is user's primary habit, surface Audio Hub first
            if (prioritizeAudioHub) {
                item(key = "home_audio_hub_showcase") {
                    HomeAudioShowcaseCard(
                        audioStateFlow = audioStateFlow,
                        audioQueueFlow = audioQueueFlow,
                        audioStudioPrefsFlow = audioStudioPrefsFlow,
                        onOpenAudioStudio = onOpenAudioStudio,
                        onOpenAudioSearch = onOpenAudioSearch,
                        onOpenAudioFullPlayer = onOpenAudioFullPlayer,
                        onPlayQuickAudioTrack = onPlayQuickAudioTrack,
                        onToggleAudioPauseResume = onToggleAudioPauseResume,
                        onNextAudioTrack = onNextAudioTrack,
                        modifier = Modifier.padding(horizontal = metrics.horizontalPadding)
                    )
                }
                item(key = "home_daily_wird_routine") {
                    DailyWirdRoutineCard(
                        progress = dailyWirdProgress,
                        onLogQuranPage = onLogWirdQuranPage,
                        onSetQuranPageGoal = onSetWirdQuranGoal,
                        onToggleMorningAdhkar = onToggleWirdMorningAdhkar,
                        onToggleEveningAdhkar = onToggleWirdEveningAdhkar,
                        onOpenMushaf = { onOpenMushafPage(lastSurahMeta.startPage) },
                        onOpenFaraidi = onOpenFaraidi,
                        onOpenAdhkar = onOpenAdhkar,
                        onOpenTasbeeh = onOpenTasbeeh,
                        modifier = Modifier.padding(horizontal = metrics.horizontalPadding)
                    )
                }
            } else {
                // Guided Daily Worship Routine (Wird & Streaks — collapsed by default for visual calm)
                item(key = "home_daily_wird_routine") {
                    DailyWirdRoutineCard(
                        progress = dailyWirdProgress,
                        onLogQuranPage = onLogWirdQuranPage,
                        onSetQuranPageGoal = onSetWirdQuranGoal,
                        onToggleMorningAdhkar = onToggleWirdMorningAdhkar,
                        onToggleEveningAdhkar = onToggleWirdEveningAdhkar,
                        onOpenMushaf = { onOpenMushafPage(lastSurahMeta.startPage) },
                        onOpenFaraidi = onOpenFaraidi,
                        onOpenAdhkar = onOpenAdhkar,
                        onOpenTasbeeh = onOpenTasbeeh,
                        modifier = Modifier.padding(horizontal = metrics.horizontalPadding)
                    )
                }

                // Smart Interactive Audio Studio & Universal Search Showcase (organic flagship discovery!)
                item(key = "home_audio_hub_showcase") {
                    HomeAudioShowcaseCard(
                        audioStateFlow = audioStateFlow,
                        audioQueueFlow = audioQueueFlow,
                        audioStudioPrefsFlow = audioStudioPrefsFlow,
                        onOpenAudioStudio = onOpenAudioStudio,
                        onOpenAudioSearch = onOpenAudioSearch,
                        onOpenAudioFullPlayer = onOpenAudioFullPlayer,
                        onPlayQuickAudioTrack = onPlayQuickAudioTrack,
                        onToggleAudioPauseResume = onToggleAudioPauseResume,
                        onNextAudioTrack = onNextAudioTrack,
                        modifier = Modifier.padding(horizontal = metrics.horizontalPadding)
                    )
                }
            }

            // Gentle 1-tap Smart Suggestion when user heavily uses a feature whose card is hidden
            if (smartSuggestion != null && !isEditMode) {
                item(key = "smart_suggestion_${smartSuggestion.blockId}") {
                    SmartHomeSuggestionCard(
                        suggestion = smartSuggestion,
                        onAddBlock = {
                            onToggleBlock(smartSuggestion.blockId, smartSuggestion.defaultSize)
                        },
                        onDismiss = { onDismissSmartSuggestion(smartSuggestion.blockId) },
                        modifier = Modifier.padding(horizontal = metrics.horizontalPadding)
                    )
                }
            }

            // Reassuring Edit Mode Guide Strip (actual Done/Cancel controls stay pinned in FloatingHomeEditDock below!)
            item(key = "home_edit_toolbar") {
                AnimatedVisibility(
                    visible = isEditMode,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = metrics.horizontalPadding)
                            .testTag("home_edit_toolbar_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "أنت في وضع ترتيب الواجهة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    onClick = exitEditModeSave,
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_edit_done_btn")
                                ) {
                                    Text(
                                        text = "إنهاء وحفظ",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                            Text(
                                text = "رتّب البطاقات بالأسهم أو ثبّت المهمة بالدبوس. للخروج في أي لحظة اضغط «إنهاء وحفظ» بالأسفل أو زر الرجوع.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    StudioToolChip(
                                        label = "قالب مبسّط لكبار السن",
                                        icon = Icons.Filled.AutoAwesome,
                                        highlighted = true,
                                        tag = "studio_elderly_preset_btn",
                                        onClick = { onApplyLayoutPreset(HomeLayoutPreset.ELDERLY_CALM) }
                                    )
                                }
                                item {
                                    StudioToolChip(
                                        label = "إضافة / إخفاء البطاقات",
                                        icon = Icons.Filled.Add,
                                        highlighted = false,
                                        tag = "studio_add_block_btn",
                                        onClick = { showCustomizerSheet = true }
                                    )
                                }
                                item {
                                    StudioToolChip(
                                        label = "استوديو سطح المكتب",
                                        icon = Icons.Filled.Widgets,
                                        highlighted = false,
                                        tag = "studio_desktop_btn",
                                        onClick = onOpenBlockStore
                                    )
                                }
                                item {
                                    StudioToolChip(
                                        label = "استعادة الافتراضي",
                                        icon = Icons.Filled.RestartAlt,
                                        highlighted = false,
                                        tag = "studio_reset_btn",
                                        onClick = onResetLayout
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Clean Section Header for Zone 3: My Daily Cards & Smart Ordering Indicator
            if (bentoRows.isNotEmpty() && !isEditMode) {
                item(key = "home_daily_cards_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = metrics.horizontalPadding)
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.78f))
                            )
                            Text(
                                text = "بطاقاتي ووردي اليومي",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (smartOrderingEnabled) {
                                Surface(
                                    onClick = { showCustomizerSheet = true },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_smart_order_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "الترتيب الذكي مفعّل",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = "ذكي",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                        Surface(
                            onClick = enterEditMode,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "ترتيب البطاقات",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "ترتيب",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Empty-blocks helpful prompt if user hid every card
            if (bentoRows.isEmpty()) {
                item(key = "empty_blocks_card") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = metrics.horizontalPadding)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "لا توجد بطاقات مفعّلة حالياً",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "أضف البطاقات التي تهمك مثل متابعة القرآن، فرائضي، الفاتحة، أو آية اليوم.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { showCustomizerSheet = true }) {
                                    Text("إضافة بطاقات")
                                }
                                OutlinedButton(onClick = onResetLayout) {
                                    Text("الافتراضي")
                                }
                            }
                        }
                    }
                }
            }

            // Modular Bento Block Rows (fast, zero-jank, instant reorder/resize/style)
            items(
                items = bentoRows,
                key = { it.key },
                contentType = { row ->
                    when (row) {
                        is BentoRow.Full -> "full_${row.block.id}"
                        is BentoRow.PairRow -> "pair_${row.first.size.id}"
                    }
                }
            ) { row ->
                Box(modifier = Modifier.padding(horizontal = metrics.horizontalPadding)) {
                    when (row) {
                        is BentoRow.Full -> {
                            EditableBlockWrapper(
                                config = row.block,
                                isEditMode = isEditMode,
                                canMoveUp = row.index > 0,
                                canMoveDown = row.index < sheetBlocks.lastIndex,
                                onMoveUp = { onMoveBlock(row.block.id, -1) },
                                onMoveDown = { onMoveBlock(row.block.id, +1) },
                                onCycleSize = { onCycleBlockSize(row.block.id) },
                                onOpenStyleEditor = { stylingBlockId = row.block.id },
                                onRemove = { handleRemoveBlock(row.block.id) },
                                positionIndex = row.index,
                                blockTitle = resolveBlockTitle(row.block.id),
                                smartReasonBadge = if (row.block.id == leadPromotedBlockId) {
                                    rankedResult.smartPromotionReasons[row.block.id]
                                } else {
                                    null
                                },
                                onMoveToTop = { onMoveBlockToTop(row.block.id) },
                                onTogglePin = { onToggleBlockPinned(row.block.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RenderHomeBlock(
                                    config = row.block,
                                    state = renderState,
                                    callbacks = callbacks
                                )
                            }
                        }

                        is BentoRow.PairRow -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                EditableBlockWrapper(
                                    config = row.first,
                                    isEditMode = isEditMode,
                                    canMoveUp = row.firstIndex > 0,
                                    canMoveDown = row.firstIndex < sheetBlocks.lastIndex,
                                    onMoveUp = { onMoveBlock(row.first.id, -1) },
                                    onMoveDown = { onMoveBlock(row.first.id, +1) },
                                    onCycleSize = { onCycleBlockSize(row.first.id) },
                                    onOpenStyleEditor = { stylingBlockId = row.first.id },
                                    onRemove = { handleRemoveBlock(row.first.id) },
                                    positionIndex = row.firstIndex,
                                    blockTitle = resolveBlockTitle(row.first.id),
                                    smartReasonBadge = if (row.first.id == leadPromotedBlockId) {
                                        rankedResult.smartPromotionReasons[row.first.id]
                                    } else {
                                        null
                                    },
                                    onMoveToTop = { onMoveBlockToTop(row.first.id) },
                                    onTogglePin = { onToggleBlockPinned(row.first.id) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RenderHomeBlock(
                                        config = row.first,
                                        state = renderState,
                                        callbacks = callbacks
                                    )
                                }

                                if (row.second != null && row.secondIndex != null) {
                                    EditableBlockWrapper(
                                        config = row.second,
                                        isEditMode = isEditMode,
                                        canMoveUp = row.secondIndex > 0,
                                        canMoveDown = row.secondIndex < sheetBlocks.lastIndex,
                                        onMoveUp = { onMoveBlock(row.second.id, -1) },
                                        onMoveDown = { onMoveBlock(row.second.id, +1) },
                                        onCycleSize = { onCycleBlockSize(row.second.id) },
                                        onOpenStyleEditor = { stylingBlockId = row.second.id },
                                        onRemove = { handleRemoveBlock(row.second.id) },
                                        positionIndex = row.secondIndex,
                                        blockTitle = resolveBlockTitle(row.second.id),
                                        smartReasonBadge = if (row.second.id == leadPromotedBlockId) {
                                            rankedResult.smartPromotionReasons[row.second.id]
                                        } else {
                                            null
                                        },
                                        onMoveToTop = { onMoveBlockToTop(row.second.id) },
                                        onTogglePin = { onToggleBlockPinned(row.second.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RenderHomeBlock(
                                            config = row.second,
                                            state = renderState,
                                            callbacks = callbacks
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Clean Footer: Soft-Neumorphic Desktop Widget Studio + Quick Home Customizer
            item(key = "home_studio_footer") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = metrics.horizontalPadding, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SoftNeumorphCard(
                        onClick = onOpenBlockStore,
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_block_store")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Widgets,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "استوديو البلوكنات وسطح المكتب",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ويدجتات حقيقية لسطح مكتب الهاتف",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    SoftNeumorphCard(
                        onClick = { showCustomizerSheet = true },
                        cornerRadius = 22.dp,
                        surfaceColor = MaterialTheme.colorScheme.primaryContainer,
                        accentRim = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_footer_customize_btn")
                    ) {
                        Box(
                            modifier = Modifier.padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "تخصيص البطاقات",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Always-reachable Floating Bottom Edit Dock: zero scrolling back up to tap "Done",
        // 1-tap Cancel/Revert for accidental taps, and inline Undo for hidden cards!
        FloatingHomeEditDock(
            visible = isEditMode,
            hasUnsavedChanges = editSnapshotBlocks != null && editSnapshotBlocks != homeBlocks,
            smartOrderingEnabled = smartOrderingEnabled,
            lastHiddenBlockTitle = lastHiddenBlock?.second,
            useNavigationRail = metrics.useNavigationRail,
            onDone = exitEditModeSave,
            onCancelAndRevert = exitEditModeCancel,
            onUndoLastHide = {
                val hiddenId = lastHiddenBlock?.first
                if (hiddenId != null) {
                    val defaultSize = RaqeemBlockCatalog.findBuiltIn(hiddenId)?.defaultSize ?: BlockSize.STANDARD
                    onToggleBlock(hiddenId, defaultSize)
                    lastHiddenBlock = null
                }
            },
            onOpenCustomizer = { showCustomizerSheet = true },
            onToggleSmartOrdering = { onSetSmartOrderingEnabled(!smartOrderingEnabled) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // =========================================================================
    // Upgraded Elderly-Friendly Customizer Bottom Sheet (Smart Ordering + Presets + Pin)
    // =========================================================================
    if (showCustomizerSheet) {
        UpgradedHomeCustomizerSheet(
            homeBlocks = homeBlocks,
            customBlocks = prayerState.settings.customBlocks,
            smartOrderingEnabled = smartOrderingEnabled,
            topHabits = topHabits,
            totalInteractions = usageProfile.totalInteractions,
            isEditMode = isEditMode,
            onToggleSmartOrdering = onSetSmartOrderingEnabled,
            onResetSmartLearning = onResetSmartLearning,
            onApplyPreset = { preset ->
                onApplyLayoutPreset(preset)
                showCustomizerSheet = false
            },
            onToggleEditMode = {
                if (isEditMode) exitEditModeSave() else enterEditMode()
                showCustomizerSheet = false
            },
            onToggleBlock = onToggleBlock,
            onTogglePinBlock = onToggleBlockPinned,
            onMoveBlockToTop = onMoveBlockToTop,
            onMoveBlock = onMoveBlock,
            onCycleBlockSize = onCycleBlockSize,
            onResetLayout = onResetLayout,
            onOpenBlockStore = {
                showCustomizerSheet = false
                onOpenBlockStore()
            },
            onDismiss = { showCustomizerSheet = false }
        )
    }

    // =========================================================================
    // Quick Options Bottom Sheet (⋯ Button: City, Theme, Backdrop, Customize)
    // =========================================================================
    if (showMoreOptionsSheet) {
        HomeQuickOptionsSheet(
            cityNameAr = prayerState.settings.cityNameAr,
            currentTheme = prayerState.settings.themeMode,
            currentBackdrop = prayerState.settings.backdropStyle,
            onOpenCityPicker = {
                showMoreOptionsSheet = false
                showCityPicker = true
            },
            onSelectTheme = onSetThemeMode,
            onSelectBackdrop = onSelectBackdrop,
            onStartInlineEdit = {
                showMoreOptionsSheet = false
                enterEditMode()
            },
            onOpenCustomizer = {
                showMoreOptionsSheet = false
                showCustomizerSheet = true
            },
            onDismiss = { showMoreOptionsSheet = false }
        )
    }

    // Offline 7,200+ Iraqi & Global City Picker Dialog
    if (showCityPicker) {
        OfflineCityPickerDialog(
            selectedCityId = prayerState.settings.cityId,
            onSelectCity = onSelectCity,
            onDismiss = { showCityPicker = false }
        )
    }

    // Per-block Opacity & Color Dialog
    val editingBlock = remember(stylingBlockId, homeBlocks) {
        stylingBlockId?.let { id -> homeBlocks.firstOrNull { it.id == id } }
    }
    if (editingBlock != null) {
        val blockTitle = remember(editingBlock.id, prayerState.settings.customBlocks) {
            RaqeemBlockCatalog.findBuiltIn(editingBlock.id)?.titleAr
                ?: prayerState.settings.customBlocks.firstOrNull { it.id == editingBlock.id }?.titleAr
                ?: "تخصيص البطاقة"
        }
        HomeBlockStyleDialog(
            title = blockTitle,
            initialOpacity = editingBlock.opacity,
            initialTintHex = editingBlock.tintHex,
            onDismiss = { stylingBlockId = null },
            onApply = { opacity, tintHex ->
                onUpdateBlockStyle(editingBlock.id, opacity, tintHex)
                stylingBlockId = null
            }
        )
    }

    // Unified Offline Search Sheet (Quran Surahs & 6,236 Ayahs, Duas, Ziyarat, Adhkar, Tools)
    if (showUnifiedSearch) {
        UnifiedSearchSheet(
            onDismiss = { showUnifiedSearch = false },
            onOpenTool = { target ->
                showUnifiedSearch = false
                when (target) {
                    QuickToolTarget.MUSHAF -> onOpenMushafPage(lastSurahMeta.startPage)
                    QuickToolTarget.QURAN -> onOpenQuran()
                    QuickToolTarget.PRAYER_TIMES -> onOpenPrayerTimes()
                    QuickToolTarget.QIBLA -> onOpenQibla()
                    QuickToolTarget.TASBEEH -> onOpenTasbeeh()
                    QuickToolTarget.RAKAAT -> onOpenRakaat()
                    QuickToolTarget.FARAIDI -> onOpenFaraidi()
                    QuickToolTarget.KHATMAH -> onOpenKhatmah()
                    QuickToolTarget.ADHKAR -> onOpenAdhkar()
                    QuickToolTarget.DUAS -> onOpenDuas("all")
                    QuickToolTarget.AUDIO_STUDIO -> onOpenAudioStudio()
                    QuickToolTarget.CALENDAR -> onOpenCalendar()
                    QuickToolTarget.VISITOR_GUIDE -> onOpenVisitorGuide()
                }
            },
            onOpenMushafPage = { page ->
                showUnifiedSearch = false
                onOpenMushafPage(page)
            },
            onOpenSurah = { surahNum ->
                showUnifiedSearch = false
                onOpenSurah(surahNum)
            },
            onOpenDua = { duaId ->
                showUnifiedSearch = false
                onOpenDua(duaId)
            },
            onOpenAdhkarTab = { tab ->
                showUnifiedSearch = false
                onOpenAdhkarTab(tab)
            }
        )
    }
}

/**
 * Zone 1: Haqibat Al-Mu'min-inspired 2-Zone Emerald Sanctuary Header.
 * Crisp atmospheric emerald banner + Top bar (Customize / Hijri Date / More)
 * + Compact single-row Prayer Glass Card with Qibla Pin
 * + Compact horizontal Glass Shortcut Strip ending in "تخصيص الواجهة"
 * + Daily Worship Pills Row starting with pure white "أعمال اليوم ‹"
 * + Seamless rounded sheet top cap with centered pill drag handle.
 */
@Composable
private fun EmeraldSanctuaryHeader(
    prayerState: LivePrayerUiState,
    remainingSecondsFlow: StateFlow<Int>,
    showCountdownPrimary: Boolean,
    isEditMode: Boolean,
    smartOrderingEnabled: Boolean,
    usageProfile: HomeUsageProfile,
    nowEpochDay: Long,
    todayDuaId: String,
    todayDuaTitle: String,
    onTogglePrimaryMetric: () -> Unit,
    onToggleEditMode: () -> Unit,
    onOpenCustomizer: () -> Unit,
    onOpenMoreOptions: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenRakaat: () -> Unit,
    onOpenDuas: (String) -> Unit,
    onOpenDua: (String) -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenAudioStudio: () -> Unit = {},
    onOpenUnifiedSearch: () -> Unit = {},
    onResumeMushaf: () -> Unit = onOpenQuran
) {
    val nextPrayerMinutes = prayerState.todayTimings.minutesFor(prayerState.nextPrayer)
    val isNightPrayer = prayerState.nextPrayer == PrayerName.FAJR ||
        prayerState.nextPrayer == PrayerName.MAGHRIB ||
        prayerState.nextPrayer == PrayerName.ISHA

    val backdropDrawable = when (prayerState.settings.backdropStyle) {
        HomeBackdropStyle.SANCTUARY_AMBIENT -> R.drawable.img_hero_sanctuary_1798542810713
        HomeBackdropStyle.KAABA_AMBIENT -> R.drawable.img_wallpaper_kaaba_1798542810704
        else -> null
    }

    val activePalette = com.example.ui.theme.LocalPaletteStyle.current
    val gradientColors = remember(prayerState.settings.backdropStyle, prayerState.currentHour24, activePalette) {
        val deep = activePalette.heroDeep
        val mid = activePalette.heroMid
        val bright = activePalette.heroBright
        when (prayerState.settings.backdropStyle) {
            HomeBackdropStyle.QUIET_MINIMAL -> listOf(deep, mid, bright)
            HomeBackdropStyle.SANCTUARY_AMBIENT, HomeBackdropStyle.KAABA_AMBIENT -> listOf(
                deep.copy(alpha = 0.80f),
                mid.copy(alpha = 0.72f),
                bright.copy(alpha = 0.80f)
            )
            HomeBackdropStyle.LIVE_PRAYER_SKY -> when (prayerState.currentHour24) {
                in 4..6 -> listOf(
                    androidx.compose.ui.graphics.lerp(deep, Color(0xFF0E1B33), 0.28f),
                    mid,
                    bright
                )
                in 17..19 -> listOf(
                    androidx.compose.ui.graphics.lerp(deep, Color(0xFF331824), 0.24f),
                    mid,
                    androidx.compose.ui.graphics.lerp(bright, Color(0xFF8C5328), 0.16f)
                )
                in 20..23, in 0..3 -> listOf(
                    androidx.compose.ui.graphics.lerp(deep, Color(0xFF05080F), 0.42f),
                    androidx.compose.ui.graphics.lerp(mid, Color(0xFF09101C), 0.26f),
                    mid
                )
                else -> listOf(deep, mid, bright)
            }
        }
    }

    val baseShortcuts = remember(onResumeMushaf, onOpenQuran, onOpenAudioStudio, onOpenRakaat, onOpenDuas, onOpenTasbeeh, onOpenCalendar, onOpenPrayerTimes, onOpenCustomizer) {
        listOf(
            HeaderShortcutItem("المصحف الشريف", Icons.AutoMirrored.Filled.MenuBook, "shortcut_quran", onResumeMushaf),
            HeaderShortcutItem("مواقيت الصلاة", Icons.Filled.Schedule, "shortcut_timings", onOpenPrayerTimes),
            HeaderShortcutItem("الأدعية", Icons.Filled.AutoStories, "shortcut_duas") { onOpenDuas("all") },
            HeaderShortcutItem("المسبحة", Icons.Filled.TouchApp, "shortcut_tasbeeh", onOpenTasbeeh),
            HeaderShortcutItem("استوديو الصوت", Icons.Filled.GraphicEq, "shortcut_audio_studio", onOpenAudioStudio),
            HeaderShortcutItem("عداد الركع", Icons.Filled.Filter9Plus, "shortcut_rakaat", onOpenRakaat),
            HeaderShortcutItem("التقويم الهجري", Icons.Filled.CalendarMonth, "shortcut_calendar", onOpenCalendar),
            HeaderShortcutItem("تخصيص الواجهة", Icons.Filled.Edit, "shortcut_customize", onOpenCustomizer)
        )
    }
    // Smart adaptive shortcut ordering: top-used daily tools rise naturally to the front!
    val shortcuts = remember(baseShortcuts, usageProfile, smartOrderingEnabled, nowEpochDay, prayerState.currentHour24) {
        SmartHomeRankingEngine.rankHeaderShortcuts(
            items = baseShortcuts,
            tagOf = { it.tag },
            profile = usageProfile,
            smartEnabled = smartOrderingEnabled,
            nowEpochDay = nowEpochDay,
            hourOfDay = prayerState.currentHour24
        )
    }

    val heroOverlayBlur = rememberBackdropBlurState(
        blurRadius = 20.dp,
        isDark = true,
        vibrancy = 1.16f
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        // Hero Backdrop Capture Layer: bakes static sanctuary photo once, 0ms cost during Home scrolling!
        Box(
            modifier = Modifier
                .matchParentSize()
                .backdropBlurSource(
                    state = heroOverlayBlur,
                    staticContentKey = Pair(backdropDrawable, gradientColors)
                )
        ) {
            if (backdropDrawable != null) {
                RaqeemAsyncImage(
                    resId = backdropDrawable,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(gradientColors))
            )
            HeroSanctuaryArtOverlay(modifier = Modifier.matchParentSize())
        }

        CompositionLocalProvider(
            LocalOverlayBackdropState provides heroOverlayBlur,
            com.example.ui.theme.LocalSurfaceBackdropColor provides activePalette.heroMid,
            androidx.compose.material3.LocalContentColor provides Color.White
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Clean Top Bar: Customize Pill | Hijri Date | More Options (⋯)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onToggleEditMode,
                    shape = CircleShape,
                    color = if (isEditMode) Color(0xFFF6F8F7) else Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_edit_layout_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Filled.Check else Icons.Filled.Tune,
                            contentDescription = if (isEditMode) "إنهاء التعديل" else "تخصيص الواجهة",
                            tint = if (isEditMode) activePalette.heroDeep else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isEditMode) "تم" else "تخصيص",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isEditMode) activePalette.heroDeep else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    onClick = onOpenCalendar,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_hijri_header")
                ) {
                    Text(
                        text = "${toArabicDigits(prayerState.hijriDate.day)} ${prayerState.hijriDate.monthNameAr} ${toArabicDigits(prayerState.hijriDate.year)} هـ",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenUnifiedSearch,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("home_unified_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "البحث الشامل بدون إنترنت",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenMoreOptions,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("home_more_options_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreHoriz,
                            contentDescription = "خيارات سريعة",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 2. Sculpted Translucent Prayer Glass Card + Neumorphic Circular Progress Dial + Qibla Pin
            val prayerElapsedProgress = remember(prayerState.remainingSeconds, prayerState.intervalTotalSeconds) {
                val total = prayerState.intervalTotalSeconds.coerceAtLeast(1).toFloat()
                (1f - prayerState.remainingSeconds / total).coerceIn(0.06f, 0.96f)
            }
            var metricTapTrigger by remember { mutableStateOf(0) }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_prayer_pill")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                metricTapTrigger += 1
                                onTogglePrimaryMetric()
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Sculpted Circular Prayer Progress Dial (Neumorph Dial + Ronas Timer Ring)
                        Box(
                            modifier = Modifier.size(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            FluidTapHalo(
                                triggerKey = metricTapTrigger,
                                color = Color(0xFFE6CC87),
                                modifier = Modifier.fillMaxSize()
                            )
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 3.2.dp.toPx()
                                val inset = stroke / 2f + 2.dp.toPx()
                                val arcSize = androidx.compose.ui.geometry.Size(
                                    size.width - inset * 2f,
                                    size.height - inset * 2f
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.13f),
                                    radius = size.minDimension / 2f - 4.dp.toPx()
                                )
                                drawArc(
                                    color = Color.White.copy(alpha = 0.20f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = Color(0xFFE6CC87),
                                    startAngle = -90f,
                                    sweepAngle = 360f * prayerElapsedProgress,
                                    useCenter = false,
                                    topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Icon(
                                imageVector = if (isNightPrayer) Icons.Filled.NightsStay else Icons.Filled.WbSunny,
                                contentDescription = null,
                                tint = Color(0xFFE6CC87),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "صلاة ${prayerState.nextPrayer.titleAr} في ${prayerState.settings.cityNameAr}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.90f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IsolatedPrayerPrimaryValue(
                                    remainingSecondsFlow = remainingSecondsFlow,
                                    showCountdownPrimary = showCountdownPrimary,
                                    nextPrayerMinutes = nextPrayerMinutes,
                                    showSeconds = prayerState.settings.showPrayerSeconds
                                )
                                IsolatedPrayerSecondaryBadge(
                                    remainingSecondsFlow = remainingSecondsFlow,
                                    showCountdownPrimary = showCountdownPrimary,
                                    nextPrayerMinutes = nextPrayerMinutes
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    // Iconic Antique-Gold & Emerald Qibla Pin (1 tap -> Qibla Compass)
                    Surface(
                        onClick = onOpenQibla,
                        shape = RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp,
                            bottomStart = 24.dp,
                            bottomEnd = 6.dp
                        ),
                        color = Color(0xFFD6B05A),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("home_qibla_pin")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = "اتجاه القبلة",
                                tint = Color(0xFF0A3226),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            // 3. Compact Horizontal Glass Shortcut Bar (scrolls horizontally, ends with "تخصيص الواجهة")
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.13f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(shortcuts, key = { it.tag }) { item ->
                        Surface(
                            onClick = item.onClick,
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag(item.tag)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 4. Daily Worship Pills Row (Calm Warm-Paper "أعمال اليوم ‹" + translucent glass pills)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "pill_daily_acts") {
                    Surface(
                        onClick = { onOpenDuas("months") },
                        shape = CircleShape,
                        color = Color(0xFFF6F8F7),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_pill_acts")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "أعمال اليوم",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldDeep,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                item(key = "pill_today_dua") {
                    SanctuaryGlassPill(
                        label = todayDuaTitle,
                        tag = "home_pill_today_dua",
                        onClick = { onOpenDua(todayDuaId) }
                    )
                }

                item(key = "pill_tawassul") {
                    SanctuaryGlassPill(
                        label = "دعاء التوسل",
                        tag = "home_pill_tawassul",
                        onClick = { onOpenDuas("famous") }
                    )
                }

                item(key = "pill_adhkar") {
                    SanctuaryGlassPill(
                        label = "الأذكار اليومية",
                        tag = "home_pill_adhkar",
                        onClick = onOpenAdhkar
                    )
                }

                item(key = "pill_day_tasbeeh") {
                    SanctuaryGlassPill(
                        label = "تسبيح يوم ${prayerState.hijriDate.dayOfWeekAr}",
                        tag = "home_pill_day_tasbeeh",
                        onClick = onOpenTasbeeh
                    )
                }
            }

            // 5. Seamless Rounded Sheet Cap rising into Zone 2 (with subtle centered pill handle)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.94f))
                    .padding(top = 10.dp, bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
                )
            }
        }
        }
    }
}

private data class HeaderShortcutItem(
    val label: String,
    val icon: ImageVector,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun SanctuaryGlassPill(
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.17f),
        modifier = Modifier
            .testTag(tag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp)
        )
    }
}

/**
 * Isolated leaf composable collecting remainingSecondsFlow ONLY when needed
 * so 1-second ticks NEVER recompose HomeScreen or LazyColumn!
 */
@Composable
private fun IsolatedPrayerPrimaryValue(
    remainingSecondsFlow: StateFlow<Int>,
    showCountdownPrimary: Boolean,
    nextPrayerMinutes: Int,
    showSeconds: Boolean = true
) {
    val text = if (showCountdownPrimary) {
        val rem by remainingSecondsFlow.collectAsStateWithLifecycle()
        if (showSeconds) {
            formatCountdownHmsAr(rem)
        } else {
            val safe = rem.coerceAtLeast(0)
            val h = safe / 3600
            val m = (safe % 3600) / 60
            toArabicDigits("%02d:%02d".format(h, m))
        }
    } else {
        formatMinutes12hAr(nextPrayerMinutes)
    }
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        ),
        color = Color.White,
        maxLines = 1
    )
}

@Composable
private fun IsolatedPrayerSecondaryBadge(
    remainingSecondsFlow: StateFlow<Int>,
    showCountdownPrimary: Boolean,
    nextPrayerMinutes: Int
) {
    val badgeText = if (showCountdownPrimary) {
        formatMinutes12hAr(nextPrayerMinutes)
    } else {
        val rem by remainingSecondsFlow.collectAsStateWithLifecycle()
        val h = rem / 3600
        val m = (rem % 3600) / 60
        if (h > 0) "بعد ${toArabicDigits(h)} س ${toArabicDigits(m)} د"
        else "بعد ${toArabicDigits(m)} د"
    }
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.94f),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

/**
 * Tactile adaptive 5-Prayer Track reflecting all 7 Raqeem surface styles and 12 color themes.
 */
@Composable
private fun CompactFivePrayersStrip(
    prayerState: LivePrayerUiState,
    onOpenPrayerTimes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val wellColor = if (isDark) colorScheme.surface else colorScheme.surfaceVariant
    val activePillColor = if (isDark) colorScheme.primaryContainer else colorScheme.surface

    val fivePrayerTimes = remember(prayerState.todayTimings) {
        listOf(
            PrayerName.FAJR to prayerState.todayTimings.fajrMinutes,
            PrayerName.DHUHR to prayerState.todayTimings.dhuhrMinutes,
            PrayerName.ASR to prayerState.todayTimings.asrMinutes,
            PrayerName.MAGHRIB to prayerState.todayTimings.maghribMinutes,
            PrayerName.ISHA to prayerState.todayTimings.ishaMinutes
        )
    }

    val surfaceStyle = LocalUiSurfaceStyle.current
    val outerCorner = surfaceStyle.resolveCornerRadius(22.dp)
    Surface(
        onClick = onOpenPrayerTimes,
        shape = RoundedCornerShape(outerCorner),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_all_timings_link")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .softNeumorphInset(
                    cornerRadius = 22.dp,
                    wellColor = wellColor,
                    isDark = isDark,
                    style = surfaceStyle,
                    primaryAccent = colorScheme.primary,
                    secondaryAccent = colorScheme.secondary
                )
                .padding(horizontal = 7.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val stripMetrics = LocalAdaptiveMetrics.current
            val prayerTitleStyle = if (stripMetrics.isNarrowPhone || stripMetrics.isLargeFont) {
                MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
            } else {
                MaterialTheme.typography.labelSmall
            }
            val prayerTimeStyle = if (stripMetrics.isNarrowPhone || stripMetrics.isLargeFont) {
                MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp)
            } else {
                MaterialTheme.typography.labelLarge
            }
            fivePrayerTimes.forEach { (prayer, mins) ->
                val isNext = prayer == prayerState.nextPrayer
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (isNext) {
                                Modifier.softNeumorphBevel(
                                    cornerRadius = 16.dp,
                                    surfaceColor = activePillColor,
                                    isDark = isDark,
                                    accentRim = colorScheme.primary,
                                    style = surfaceStyle,
                                    primaryAccent = colorScheme.primary,
                                    secondaryAccent = colorScheme.secondary
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = prayer.titleAr,
                        style = prayerTitleStyle,
                        color = if (isNext) colorScheme.primary else colorScheme.onSurface.copy(alpha = 0.78f),
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatMinutes12hAr(mins).substringBefore(" "),
                        style = prayerTimeStyle,
                        color = if (isNext) colorScheme.primary else colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeQuickOptionsSheet(
    cityNameAr: String,
    currentTheme: ThemeMode,
    currentBackdrop: HomeBackdropStyle,
    onOpenCityPicker: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectBackdrop: (HomeBackdropStyle) -> Unit,
    onStartInlineEdit: () -> Unit,
    onOpenCustomizer: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "خيارات الواجهة السريعة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // City Row
            Surface(
                onClick = onOpenCityPicker,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_city_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("المدينة الحالية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(cityNameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("تغيير", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }

            // Theme Picker Row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مظهر التطبيق", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val modes = listOf(
                        Triple(ThemeMode.LIGHT, "نهاري", Icons.Filled.LightMode),
                        Triple(ThemeMode.DARK, "ليلي", Icons.Filled.DarkMode),
                        Triple(ThemeMode.AMOLED, "أموليد", Icons.Filled.NightsStay),
                        Triple(ThemeMode.SYSTEM, "تلقائي", Icons.Filled.Brightness4)
                    )
                    modes.forEach { (mode, label, icon) ->
                        val picked = currentTheme == mode
                        Surface(
                            onClick = { onSelectTheme(mode) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_opt_${mode.name}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Backdrop Picker Row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("خلفية الواجهة العلوية", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HomeBackdropStyle.entries, key = { it.id }) { style ->
                        val picked = currentBackdrop == style
                        Surface(
                            onClick = { onSelectBackdrop(style) },
                            shape = CircleShape,
                            color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("backdrop_opt_${style.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (picked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = style.titleAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (picked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Customize Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onStartInlineEdit,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تعديل مباشر")
                }
                Button(
                    onClick = onOpenCustomizer,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("إدارة البطاقات")
                }
            }
        }
    }
}

@Composable
private fun HomeBlockStyleDialog(
    title: String,
    initialOpacity: Float,
    initialTintHex: Long?,
    onDismiss: () -> Unit,
    onApply: (Float, Long?) -> Unit
) {
    var opacity by remember(initialOpacity) { mutableFloatStateOf(initialOpacity) }
    var tintHex by remember(initialTintHex) { mutableStateOf(initialTintHex) }
    val opacityPct = (opacity * 100f).roundToInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تخصيص «$title»") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("شفافية البطاقة", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "${toArabicDigits(opacityPct)}٪",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = opacity,
                        onValueChange = { opacity = it.coerceIn(0.25f, 1.0f) },
                        valueRange = 0.25f..1.0f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_block_opacity_slider")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("لون وصبغة البطاقة", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(homeBlockTintSwatches) { (label, hex) ->
                            val picked = tintHex == hex
                            val swatch = hex?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceVariant
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { tintHex = hex }
                                    .testTag("home_block_tint_${hex ?: "default"}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(swatch),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (picked) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = label,
                                            tint = if (hex == null) MaterialTheme.colorScheme.onSurface else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(opacity, tintHex) }) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = { onApply(0.92f, null) }) {
                Text("افتراضي")
            }
        }
    )
}

@Composable
private fun StudioToolChip(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Smart Flagship Audio & Universal Search Hub right on Raqeem's Main Home Screen:
 * - Organic, utility-first showcase so every user discovers the Audio Studio immediately on launch
 * - Embedded interactive search bar pill (1 tap -> Audio Studio Search with keyboard focused)
 * - 1-tap universal topic chips (لطميات، مواليد، قصائد، باسم الكربلائي، سور القرآن، أدعية، بودكاست)
 * - Adapts live between Quick-Resume recent track and Active Now-Playing controls without recomposing HomeScreen
 */
@Composable
private fun HomeAudioShowcaseCard(
    audioStateFlow: StateFlow<AudioPlaybackState>?,
    audioQueueFlow: StateFlow<AudioQueueState>?,
    audioStudioPrefsFlow: StateFlow<AudioStudioPreferences>?,
    onOpenAudioStudio: () -> Unit,
    onOpenAudioSearch: (String, Boolean) -> Unit,
    onOpenAudioFullPlayer: () -> Unit,
    onPlayQuickAudioTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onToggleAudioPauseResume: () -> Unit,
    onNextAudioTrack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val audioState = if (audioStateFlow != null) {
        audioStateFlow.collectAsStateWithLifecycle().value
    } else {
        AudioPlaybackState()
    }
    val queue = if (audioQueueFlow != null) {
        audioQueueFlow.collectAsStateWithLifecycle().value
    } else {
        AudioQueueState()
    }
    val studioPrefs = if (audioStudioPrefsFlow != null) {
        audioStudioPrefsFlow.collectAsStateWithLifecycle().value
    } else {
        AudioStudioPreferences()
    }

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val primary = colorScheme.primary
    val secondary = colorScheme.secondary
    val context = LocalContext.current

    val homeTopics = remember {
        listOf(
            "لطميات حسينية",
            "مواليد أهل البيت",
            "باسم الكربلائي",
            "قصائد حسينية",
            "سورة الكهف",
            "دعاء كميل",
            "محاضرات دينية",
            "بودكاست عربي"
        )
    }

    val recentTrack = remember(studioPrefs.recentTracks, studioPrefs.savedOnlineTracks) {
        studioPrefs.recentTracks.firstOrNull()?.track ?: studioPrefs.savedOnlineTracks.firstOrNull()
    }

    SoftNeumorphCard(
        cornerRadius = 22.dp,
        surfaceColor = colorScheme.surface,
        accentRim = primary.copy(alpha = if (isDark) 0.22f else 0.14f),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_audio_showcase_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            primary.copy(alpha = if (isDark) 0.08f else 0.045f),
                            Color.Transparent,
                            secondary.copy(alpha = if (isDark) 0.05f else 0.025f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header Row: Waveform Emblem + Title + Open Studio Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            primary.copy(alpha = if (isDark) 0.20f else 0.12f),
                                            secondary.copy(alpha = if (isDark) 0.14f else 0.08f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            FluidWaveformBars(
                                isPlaying = audioState.isPlaying,
                                barColor = primary,
                                modifier = Modifier.size(width = 18.dp, height = 15.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "استوديو الصوت والبحث الشامل",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "قصائد • لطميات • مواليد • تلاوات • بودكاست",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenAudioStudio,
                        shape = CircleShape,
                        color = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.72f else 0.92f),
                        modifier = Modifier.testTag("home_audio_open_studio_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "الاستوديو",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = primary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Embedded Interactive Universal Search Bar Pill (1 tap -> Search with keyboard focused!)
                Surface(
                    onClick = { onOpenAudioSearch("", true) },
                    shape = CircleShape,
                    color = colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("home_audio_search_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث صوتي شامل",
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "ابحث عن قصيدة، لطمية، مولد، سورة، أو بودكاست...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 1-Tap Universal Discovery Topic Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    contentPadding = PaddingValues(horizontal = 1.dp)
                ) {
                    items(homeTopics, key = { "home_audio_topic_$it" }) { topic ->
                        Surface(
                            onClick = { onOpenAudioSearch(topic, false) },
                            shape = CircleShape,
                            color = colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Smart Context Footer: Live Now-Playing Strip OR Quick-Resume Recent Track
                val activeTrack = queue.currentTrack
                if (audioState.isActive) {
                    val effectiveArt = (audioState.artworkUrl ?: activeTrack?.artworkUrl)?.takeIf { it.isNotBlank() }
                        ?: activeTrack?.artworkRes
                    Surface(
                        onClick = onOpenAudioFullPlayer,
                        shape = RoundedCornerShape(15.dp),
                        color = primary.copy(alpha = if (isDark) 0.16f else 0.09f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_audio_live_strip")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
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
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = audioState.titleAr.ifBlank { activeTrack?.titleAr.orEmpty() },
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmiriFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (audioState.isPlaying) {
                                        "يعمل الآن • ${audioState.artistAr.ifBlank { "اضغط لفتح المشغّل" }}"
                                    } else {
                                        "متوقف مؤقتاً • اضغط للمتابعة"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(primary)
                                            .clickable(onClick = onToggleAudioPauseResume)
                                    ) {
                                        Icon(
                                            imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                            tint = colorScheme.onPrimary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    if (queue.tracks.size > 1) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .clickable(onClick = onNextAudioTrack)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.SkipNext,
                                                contentDescription = "التالي",
                                                tint = colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (recentTrack != null) {
                    val resumeArt: Any = recentTrack.artworkUrl?.takeIf { it.isNotBlank() } ?: recentTrack.artworkRes
                    Surface(
                        onClick = {
                            onPlayQuickAudioTrack(recentTrack, listOf(recentTrack))
                            onOpenAudioFullPlayer()
                        },
                        shape = RoundedCornerShape(15.dp),
                        color = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.42f else 0.50f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colorScheme.surface)
                            ) {
                                val req = remember(resumeArt, context) {
                                    ImageRequest.Builder(context)
                                        .data(resumeArt)
                                        .crossfade(120)
                                        .build()
                                }
                                AsyncImage(
                                    model = req,
                                    contentDescription = recentTrack.titleAr,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = "تابع الاستماع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = recentTrack.titleAr,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmiriFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(primary.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "تشغيل",
                                    tint = primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
