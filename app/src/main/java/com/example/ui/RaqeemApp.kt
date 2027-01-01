package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.seed.RaqeemAudioCatalog
import com.example.service.AudioPlaybackState
import com.example.ui.components.AdaptiveMetrics
import com.example.ui.components.BackdropCaptureZone
import com.example.ui.components.FloatingSanctuaryAudioPill
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.LocalAdaptiveMetrics
import com.example.ui.components.LocalAmbientBackdropState
import com.example.ui.components.LocalOverlayBackdropState
import com.example.ui.components.RaqeemAmbientBackdropCanvas
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.components.backdropBlurSource
import com.example.ui.components.calculateAdaptiveMetrics
import com.example.ui.components.raqeemBackdropBlur
import com.example.ui.components.rememberAmbientBackdropState
import com.example.ui.components.rememberBackdropBlurState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.BlockStoreScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DuaReaderScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.FaraidiScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HajjPortalScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KhatmahScreen
import com.example.ui.screens.MediaGalleryScreen
import com.example.ui.screens.MushafReaderScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RakaatCounterScreen
import com.example.ui.screens.RamadanImsakiyahScreen
import com.example.ui.screens.RaqeemAudioStudioScreen
import com.example.ui.screens.SectionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.domain.PrayerName
import com.example.ui.screens.TasbeehScreen
import com.example.ui.screens.VisitorGuideScreen
import com.example.ui.screens.onboarding.RaqeemOnboardingScreen
import com.example.ui.theme.RaqeemTheme

enum class RaqeemTab(
    val routeId: String,
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("tab_home", "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    SECTIONS("tab_sections", "الأقسام", Icons.Filled.GridView, Icons.Outlined.GridView),
    FAVORITES("tab_favorites", "المفضلة", Icons.Filled.Star, Icons.Outlined.StarBorder),
    SETTINGS("tab_settings", "الإعدادات", Icons.Filled.Settings, Icons.Outlined.Settings)
}

sealed interface SubRoute {
    data object Quran : SubRoute
    data class SurahReader(val surahNumber: Int) : SubRoute
    data class MushafReader(val initialPage: Int = 1) : SubRoute
    data class Duas(val initialFilter: String = "all") : SubRoute
    data class DuaReader(val duaId: String) : SubRoute
    data class Adhkar(val initialTab: Int = 0) : SubRoute
    data class Qibla(val destinationId: String? = null) : SubRoute
    data object PrayerTimes : SubRoute
    data object RakaatCounter : SubRoute
    data object Tasbeeh : SubRoute
    data object Calendar : SubRoute
    data object VisitorGuide : SubRoute
    data object MediaGallery : SubRoute
    data object Khatmah : SubRoute
    data object Faraidi : SubRoute
    data object HajjPortal : SubRoute
    data object RamadanImsakiyah : SubRoute
    data object BlockStore : SubRoute
    data class AudioStudio(
        val initialTab: Int = 0,
        val initialQuery: String = "",
        val autoFocusSearch: Boolean = false,
        val startExpanded: Boolean = false
    ) : SubRoute
}

/**
 * Root shell with scoped StateFlow collection:
 * Only [RaqeemViewModel.themeConfig] is observed at the root, while every tab and sub-route
 * collects strictly the Room/DataStore flows it renders. Eliminates startup SQLite storms
 * and cross-screen recompositions across all 18 sub-routes and main navigation tabs.
 */
@Composable
fun RaqeemApp(
    viewModel: RaqeemViewModel,
    openAudioStudioSignal: Int = 0,
    launchDestinationRequest: Pair<String, Int>? = null
) {
    val themeConfig by viewModel.themeConfig.collectAsStateWithLifecycle()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(RaqeemTab.HOME) }
    val subStack = remember { mutableStateListOf<SubRoute>() }

    val pushSub: (SubRoute) -> Unit = remember(subStack, viewModel) {
        { route: SubRoute ->
            if (subStack.lastOrNull() != route) {
                subStack.add(route)
                viewModel.recordSubRouteVisit(route)
            }
        }
    }
    val replaceTopSub: (SubRoute) -> Unit = remember(subStack) {
        { route: SubRoute ->
            if (subStack.isNotEmpty()) {
                subStack[subStack.lastIndex] = route
            } else {
                subStack.add(route)
            }
        }
    }
    val popSub: () -> Unit = remember(subStack) {
        {
            if (subStack.isNotEmpty()) {
                subStack.removeAt(subStack.lastIndex)
            }
        }
    }

    LaunchedEffect(openAudioStudioSignal) {
        if (openAudioStudioSignal > 0 && subStack.lastOrNull() !is SubRoute.AudioStudio) {
            subStack.add(SubRoute.AudioStudio(startExpanded = true))
        }
    }

    LaunchedEffect(launchDestinationRequest) {
        val dest = launchDestinationRequest?.first ?: return@LaunchedEffect
        val targetRoute: SubRoute? = when (dest) {
            com.example.MainActivity.DEST_PRAYER_TIMES -> SubRoute.PrayerTimes
            com.example.MainActivity.DEST_MUSHAF -> {
                val lastSurah = viewModel.settings.value.lastReadSurah
                val startPage = com.example.data.seed.QuranCatalog.surahByNumber(lastSurah).startPage
                SubRoute.MushafReader(startPage)
            }
            com.example.MainActivity.DEST_FARAIDI -> SubRoute.Faraidi
            com.example.MainActivity.DEST_TASBEEH -> SubRoute.Tasbeeh
            com.example.MainActivity.DEST_CALENDAR -> SubRoute.Calendar
            else -> null
        }
        if (targetRoute != null) {
            currentTab = RaqeemTab.HOME
            pushSub(targetRoute)
        }
    }

    BackHandler(enabled = subStack.isNotEmpty()) {
        popSub()
    }

    val rootView = androidx.compose.ui.platform.LocalView.current
    val isReaderActive = subStack.lastOrNull().let {
        it is SubRoute.SurahReader || it is SubRoute.MushafReader || it is SubRoute.DuaReader
    }
    androidx.compose.runtime.DisposableEffect(rootView, isReaderActive, themeConfig.keepScreenOnWhileReading) {
        val shouldKeepOn = isReaderActive && themeConfig.keepScreenOnWhileReading
        rootView.keepScreenOn = shouldKeepOn
        onDispose {
            rootView.keepScreenOn = false
        }
    }

    RaqeemTheme(
        themeMode = themeConfig.themeMode,
        paletteStyle = themeConfig.paletteStyle,
        surfaceStyle = themeConfig.surfaceStyle,
        blurQualityMode = themeConfig.blurQualityMode,
        hapticsEnabled = themeConfig.hapticsEnabled
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val fontScale = LocalDensity.current.fontScale
            val metrics = remember(maxWidth, maxHeight, fontScale) {
                calculateAdaptiveMetrics(maxWidth = maxWidth, maxHeight = maxHeight, fontScale = fontScale)
            }
            val ambientBackdropState = rememberAmbientBackdropState()
            val activeSub = subStack.lastOrNull()

            Box(modifier = Modifier.fillMaxSize()) {
                RaqeemAmbientBackdropCanvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .backdropBlurSource(ambientBackdropState)
                )

                CompositionLocalProvider(
                    LocalAdaptiveMetrics provides metrics,
                    LocalAmbientBackdropState provides ambientBackdropState
                ) {
                    AnimatedContent(
                        targetState = onboardingCompleted,
                        transitionSpec = {
                            fadeIn(tween(280)) togetherWith fadeOut(tween(200))
                        },
                        label = "root_onboarding_gate"
                    ) { completed ->
                        when (completed) {
                            null -> {
                                // Brief (~15ms) DataStore read over live ambient backdrop — zero flicker
                                Box(modifier = Modifier.fillMaxSize())
                            }
                            false -> {
                                val onboardingSettings by viewModel.settings.collectAsStateWithLifecycle()
                                val onboardingAudioState by viewModel.audioState.collectAsStateWithLifecycle()
                                RaqeemOnboardingScreen(
                                    settings = onboardingSettings,
                                    audioState = onboardingAudioState,
                                    metrics = metrics,
                                    onSelectCity = viewModel::selectCity,
                                    onUpdateGpsLocation = viewModel::updateFromGps,
                                    onSelectCalculationMethod = viewModel::selectCalculationMethod,
                                    onTogglePrimaryAdhans = { enabled ->
                                        viewModel.setAdhanToggle(PrayerName.FAJR, enabled)
                                        viewModel.setAdhanToggle(PrayerName.DHUHR, enabled)
                                        viewModel.setAdhanToggle(PrayerName.MAGHRIB, enabled)
                                    },
                                    onSelectMuezzin = viewModel::selectMuezzin,
                                    onPreviewMuezzin = viewModel::previewOnboardingMuezzin,
                                    onStopAudioPreview = viewModel::stopOnboardingPreviewAudio,
                                    onSelectReciter = { reciter -> viewModel.selectReciter(reciter) },
                                    onSelectDailyQuranGoal = viewModel::setDailyQuranPageGoal,
                                    onSelectThemeMode = viewModel::setThemeMode,
                                    onSelectPaletteStyle = viewModel::setPaletteStyle,
                                    onSelectSurfaceStyle = viewModel::setUiSurfaceStyle,
                                    onSelectFontPreset = viewModel::setFontPreset,
                                    onToggleSmartHomeOrdering = viewModel::setSmartHomeOrderingEnabled,
                                    onComplete = viewModel::completeOnboarding
                                )
                            }
                            true -> {
                                AnimatedContent(
                                    targetState = activeSub,
                                    transitionSpec = {
                                        fadeIn(tween(150)) togetherWith fadeOut(tween(110))
                                    },
                                    label = "root_subscreen_transition"
                                ) { sub ->
                                    if (sub != null) {
                                        val showSubFloatingPill = sub !is SubRoute.AudioStudio && sub !is SubRoute.SurahReader
                                        val subOverlayBlur = rememberBackdropBlurState(
                                            blurRadius = 22.dp,
                                            captureZone = BackdropCaptureZone.BOTTOM_STRIP,
                                            bottomStripHeight = 148.dp
                                        )
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .backdropBlurSource(subOverlayBlur, enabled = showSubFloatingPill)
                                            ) {
                                                SubRouteHost(
                                                    sub = sub,
                                                    viewModel = viewModel,
                                                    metrics = metrics,
                                                    pushSub = pushSub,
                                                    replaceTopSub = replaceTopSub,
                                                    popSub = popSub
                                                )
                                            }
                                            if (showSubFloatingPill) {
                                                CompositionLocalProvider(LocalOverlayBackdropState provides subOverlayBlur) {
                                                    IsolatedFloatingAudioPillHost(
                                                        viewModel = viewModel,
                                                        onOpenStudio = { pushSub(SubRoute.AudioStudio(startExpanded = true)) },
                                                        modifier = Modifier
                                                            .align(Alignment.BottomCenter)
                                                            .navigationBarsPadding()
                                                            .widthIn(max = metrics.floatingPillMaxWidth)
                                                            .padding(bottom = 10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        MainTabsShell(
                                            currentTab = currentTab,
                                            themeConfig = themeConfig,
                                            metrics = metrics,
                                            viewModel = viewModel,
                                            onSelectTab = { currentTab = it },
                                            pushSub = pushSub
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
}

@Composable
private fun SubRouteHost(
    sub: SubRoute,
    viewModel: RaqeemViewModel,
    metrics: AdaptiveMetrics,
    pushSub: (SubRoute) -> Unit,
    replaceTopSub: (SubRoute) -> Unit,
    popSub: () -> Unit
) {
    when (sub) {
        SubRoute.Quran -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
            val surahState by viewModel.surahState.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                QuranScreen(
                    metrics = metrics,
                    lastReadSurah = settings.lastReadSurah,
                    lastReadAyah = settings.lastReadAyah,
                    bookmarks = bookmarks,
                    surahState = surahState,
                    fontSizeSp = settings.quranFontSizeSp,
                    selectedReciter = settings.selectedReciter,
                    audioState = audioState,
                    sleepTimerRemainingFlow = viewModel.sleepTimerRemainingSec,
                    onBack = popSub,
                    onOpenSurah = { pushSub(SubRoute.SurahReader(it)) },
                    onOpenMushaf = { page -> pushSub(SubRoute.MushafReader(page)) },
                    onLoadSurah = { num, force -> viewModel.loadSurah(num, force) },
                    onDeleteBookmark = viewModel::deleteBookmark,
                    onFontSizeChange = viewModel::setQuranFontSize,
                    onSelectReciter = { reciter, surahNum ->
                        viewModel.selectReciter(reciter, surahNum)
                    },
                    onBookmarkAyah = viewModel::addBookmark,
                    onSaveLastRead = viewModel::saveLastRead,
                    onPlayAudio = { key, url, title, onDone ->
                        viewModel.audioController.playUrl(key, url, title, onDone)
                    },
                    onTogglePauseResume = { viewModel.audioController.togglePauseResume() },
                    onStopAudio = { viewModel.audioController.stop() },
                    onCycleRepeat = { viewModel.audioController.cycleRepeatMode() },
                    onSetSleepTimer = { viewModel.audioController.setSleepTimer(it) },
                    onCycleSpeed = { viewModel.audioController.cyclePlaybackSpeed() }
                )
            }
        }

        is SubRoute.SurahReader -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val surahState by viewModel.surahState.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
            val bookmarkedAyahsForSurah = remember(bookmarks, sub.surahNumber) {
                bookmarks.asSequence()
                    .filter { it.surahNumber == sub.surahNumber }
                    .map { it.ayahNumber }
                    .toSet()
            }
            SurahReaderScreen(
                surahNumber = sub.surahNumber,
                surahState = surahState,
                fontSizeSp = settings.quranFontSizeSp,
                selectedReciter = settings.selectedReciter,
                audioState = audioState,
                sleepTimerRemainingFlow = viewModel.sleepTimerRemainingSec,
                bookmarkedAyahNumbers = bookmarkedAyahsForSurah,
                onLoadSurah = { num, force -> viewModel.loadSurah(num, force) },
                onNavigateSurah = { nextSurah -> replaceTopSub(SubRoute.SurahReader(nextSurah)) },
                onOpenMushafPage = { page -> pushSub(SubRoute.MushafReader(page)) },
                onBack = popSub,
                onFontSizeChange = viewModel::setQuranFontSize,
                onSelectReciter = { reciter ->
                    viewModel.selectReciter(reciter, sub.surahNumber)
                },
                onBookmarkAyah = viewModel::addBookmark,
                onSaveLastRead = viewModel::saveLastRead,
                onPlayAudio = { key, url, title, onDone ->
                    viewModel.audioController.playUrl(key, url, title, onDone)
                },
                onTogglePauseResume = { viewModel.audioController.togglePauseResume() },
                onStopAudio = { viewModel.audioController.stop() },
                onCycleRepeat = { viewModel.audioController.cycleRepeatMode() },
                onSetSleepTimer = { viewModel.audioController.setSleepTimer(it) },
                onCycleSpeed = { viewModel.audioController.cyclePlaybackSpeed() }
            )
        }

        is SubRoute.MushafReader -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
            val bookmarkedKeys = remember(bookmarks) {
                bookmarks.asSequence().map { "${it.surahNumber}_${it.ayahNumber}" }.toSet()
            }
            MushafReaderScreen(
                initialPage = sub.initialPage,
                fontSizeSp = settings.quranFontSizeSp,
                selectedReciter = settings.selectedReciter,
                audioState = audioState,
                initialPaperThemeId = settings.mushafPaperThemeId,
                onPaperThemeChange = viewModel::setMushafPaperTheme,
                bookmarkedAyahKeys = bookmarkedKeys,
                onBack = popSub,
                onOpenSurahListMode = { surahNum ->
                    replaceTopSub(SubRoute.SurahReader(surahNum))
                },
                onFontSizeChange = viewModel::setQuranFontSize,
                onBookmarkAyah = viewModel::addBookmark,
                onSaveLastRead = viewModel::saveLastRead,
                onPlayAudio = { key, url, title, onDone ->
                    viewModel.audioController.playUrl(key, url, title, onDone)
                },
                onTogglePauseResume = { viewModel.audioController.togglePauseResume() },
                onStopAudio = { viewModel.audioController.stop() },
                onLogWirdPage = { viewModel.logDailyQuranPages(1) }
            )
        }

        is SubRoute.Duas -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val favoriteDuaIds by viewModel.favoriteDuaIds.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val studioPrefs by viewModel.audioStudioPrefs.collectAsStateWithLifecycle()
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                DuasScreen(
                    metrics = metrics,
                    favoriteIds = favoriteDuaIds,
                    duaFontSizeSp = settings.duaFontSizeSp,
                    initialCategoryFilter = sub.initialFilter,
                    onBack = popSub,
                    onOpenDua = { pushSub(SubRoute.DuaReader(it)) },
                    onToggleFavorite = viewModel::toggleFavoriteDua,
                    onFontSizeChange = viewModel::setDuaFontSize,
                    audioState = audioState,
                    customPlaylists = studioPrefs.customPlaylists,
                    onPlayAudioQueue = { track, queue ->
                        viewModel.playAudioTrackWithResume(track, queue)
                        pushSub(SubRoute.AudioStudio(startExpanded = true))
                    },
                    onTogglePauseAudio = { viewModel.audioController.togglePauseResume() },
                    onOpenAudioStudio = { tabIdx -> pushSub(SubRoute.AudioStudio(initialTab = tabIdx)) },
                    onAddTrackToPlaylist = viewModel::addTrackToAudioPlaylist,
                    onCreatePlaylistWithTracks = viewModel::createAudioPlaylistWithTracks
                )
            }
        }

        is SubRoute.DuaReader -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val favoriteDuaIds by viewModel.favoriteDuaIds.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val studioPrefs by viewModel.audioStudioPrefs.collectAsStateWithLifecycle()
            DuaReaderScreen(
                duaId = sub.duaId,
                fontSizeSp = settings.duaFontSizeSp,
                isFavorite = favoriteDuaIds.contains(sub.duaId),
                onBack = popSub,
                onToggleFavorite = { viewModel.toggleFavoriteDua(sub.duaId) },
                onFontSizeChange = viewModel::setDuaFontSize,
                initialPaperStyleId = settings.duaPaperStyleId,
                onPaperStyleChange = viewModel::setDuaPaperStyle,
                audioState = audioState,
                onPlayDuaAudio = { track ->
                    val queue = if (com.example.data.seed.RaqeemAudioCatalog.duaZiyaratTracks.any { it.id == track.id }) {
                        com.example.data.seed.RaqeemAudioCatalog.duaZiyaratTracks
                    } else {
                        listOf(track) + com.example.data.seed.RaqeemAudioCatalog.duaZiyaratTracks
                    }
                    viewModel.playAudioTrackWithResume(track, queue)
                },
                onTogglePauseDuaAudio = { viewModel.audioController.togglePauseResume() },
                onOpenAudioStudio = { pushSub(SubRoute.AudioStudio(startExpanded = true)) },
                customPlaylists = studioPrefs.customPlaylists,
                onAddTrackToPlaylist = viewModel::addTrackToAudioPlaylist,
                onCreatePlaylistWithTracks = viewModel::createAudioPlaylistWithTracks
            )
        }

        is SubRoute.Adhkar -> {
            val favoriteDhikrIds by viewModel.favoriteDhikrIds.collectAsStateWithLifecycle()
            val personalAdhkar by viewModel.personalAdhkarList.collectAsStateWithLifecycle()
            AdhkarScreen(
                initialTab = sub.initialTab,
                favoriteDhikrIds = favoriteDhikrIds,
                personalAdhkar = personalAdhkar,
                onBack = popSub,
                onToggleFavoriteDhikr = viewModel::toggleFavoriteDhikr,
                onAddPersonalDhikr = viewModel::addPersonalDhikr,
                onUpdatePersonalDhikrCount = viewModel::updatePersonalDhikrCount,
                onDeletePersonalDhikr = viewModel::deletePersonalDhikr,
                onEditPersonalDhikr = viewModel::editPersonalDhikr
            )
        }

        is SubRoute.Qibla -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            QiblaScreen(
                settings = settings,
                metrics = metrics,
                initialDestinationId = sub.destinationId,
                onBack = popSub
            )
        }

        SubRoute.PrayerTimes -> {
            val prayerState by viewModel.livePrayerState.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val aladhanCheckState by viewModel.aladhanCheckState.collectAsStateWithLifecycle()
            val todayFardLog by viewModel.todayFardLog.collectAsStateWithLifecycle()
            val qadaDebt by viewModel.qadaDebt.collectAsStateWithLifecycle()
            PrayerTimesScreen(
                prayerState = prayerState,
                remainingSecondsFlow = viewModel.remainingSeconds,
                audioState = audioState,
                aladhanCheckState = aladhanCheckState,
                onBack = popSub,
                onSelectCity = viewModel::selectCity,
                onUpdateGps = viewModel::updateFromGps,
                onSelectMethod = viewModel::selectCalculationMethod,
                onToggleAdhan = viewModel::setAdhanToggle,
                onSelectMuezzin = viewModel::selectMuezzin,
                onPreviewMuezzin = { key, url, title ->
                    viewModel.audioController.playUrl(key, url, title)
                },
                onVerifyAladhan = viewModel::verifyTodayTimingsOnline,
                onClearAladhanCheck = viewModel::clearAladhanCheck,
                todayFardLog = todayFardLog,
                qadaDebt = qadaDebt,
                onToggleFard = viewModel::toggleTodayFard,
                onSetPreAdhanMinutes = viewModel::setPreAdhanMinutes,
                onAdjustQada = viewModel::adjustQadaDebt,
                onOpenFaraidi = { pushSub(SubRoute.Faraidi) }
            )
        }

        SubRoute.RakaatCounter -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            RakaatCounterScreen(
                onBack = popSub,
                savedCustomPrayersJson = settings.customRakaatPrayersJson,
                onSaveCustomPrayersJson = viewModel::saveCustomRakaatPrayersJson,
                onOpenTasbeeh = { pushSub(SubRoute.Tasbeeh) },
                onOpenTaqibat = { pushSub(SubRoute.Duas("taqibat")) }
            )
        }

        SubRoute.Tasbeeh -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val customTasbeeh by viewModel.customTasbeehList.collectAsStateWithLifecycle()
            TasbeehScreen(
                dailyTotal = settings.dailyTasbeehTotal,
                customTasbeehList = customTasbeeh,
                onBack = popSub,
                onIncrementDaily = { viewModel.incrementDailyTasbeeh(1) },
                onResetDaily = viewModel::resetDailyTasbeeh,
                onAddCustomTasbeeh = viewModel::addCustomTasbeeh,
                onUpdateCustomCount = viewModel::updateCustomTasbeehCount,
                onDeleteCustomTasbeeh = viewModel::deleteCustomTasbeeh,
                initialPresetId = settings.activeTasbeehPresetId,
                initialCount = settings.activeTasbeehCount,
                initialZahraStage = settings.activeZahraStage,
                onSaveTasbeehState = viewModel::saveActiveTasbeehState
            )
        }

        SubRoute.Calendar -> {
            val prayerState by viewModel.livePrayerState.collectAsStateWithLifecycle()
            CalendarScreen(
                prayerState = prayerState,
                onBack = popSub,
                onHijriOffsetChange = viewModel::setHijriOffset,
                onOpenPrayerTimes = { pushSub(SubRoute.PrayerTimes) }
            )
        }

        SubRoute.VisitorGuide -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            VisitorGuideScreen(
                settings = settings,
                onBack = popSub,
                onSaveWalkSteps = viewModel::updateWalkSteps,
                onOpenDua = { duaId -> pushSub(SubRoute.DuaReader(duaId)) },
                onOpenQiblaDestination = { destId -> pushSub(SubRoute.Qibla(destId)) }
            )
        }

        SubRoute.MediaGallery -> {
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            MediaGalleryScreen(
                audioState = audioState,
                onBack = popSub,
                onPlayAudio = { key, url, title ->
                    viewModel.audioController.playUrl(key, url, title)
                },
                onOpenAudioStudio = { pushSub(SubRoute.AudioStudio()) }
            )
        }

        SubRoute.Khatmah -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val completedKhatmahJuz by viewModel.completedKhatmahJuz.collectAsStateWithLifecycle()
            KhatmahScreen(
                completedJuz = completedKhatmahJuz,
                fatihaParticipations = settings.fatihaParticipations,
                onBack = popSub,
                onToggleJuz = viewModel::toggleKhatmahJuz,
                onResetKhatmah = viewModel::resetKhatmah,
                onParticipateFatiha = viewModel::participateFatiha,
                onOpenSurah = { pushSub(SubRoute.SurahReader(it)) }
            )
        }

        SubRoute.Faraidi -> {
            val prayerState by viewModel.livePrayerState.collectAsStateWithLifecycle()
            val todayFardLog by viewModel.todayFardLog.collectAsStateWithLifecycle()
            val recentFardLogs by viewModel.recentDailyFardLogs.collectAsStateWithLifecycle()
            val qadaDebt by viewModel.qadaDebt.collectAsStateWithLifecycle()
            FaraidiScreen(
                todayFardLog = todayFardLog,
                todayTimings = prayerState.todayTimings,
                qadaDebt = qadaDebt,
                onBack = popSub,
                onToggleFard = viewModel::toggleTodayFard,
                onAdjustQada = { f, d, a, m, i, fast ->
                    viewModel.adjustQadaDebt(f, d, a, m, i, fast)
                },
                recentFardLogs = recentFardLogs
            )
        }

        SubRoute.HajjPortal -> HajjPortalScreen(onBack = popSub)

        SubRoute.RamadanImsakiyah -> {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            RamadanImsakiyahScreen(
                settings = settings,
                onBack = popSub
            )
        }

        SubRoute.BlockStore -> {
            val prayerState by viewModel.livePrayerState.collectAsStateWithLifecycle()
            val todayFardLog by viewModel.todayFardLog.collectAsStateWithLifecycle()
            val homeBlocks by viewModel.homeBlocks.collectAsStateWithLifecycle()
            BlockStoreScreen(
                prayerState = prayerState,
                todayFardLog = todayFardLog,
                activeBlocks = homeBlocks,
                customBlocks = prayerState.settings.customBlocks,
                desktopWidgetTheme = prayerState.settings.desktopWidgetTheme,
                desktopWidgetStyles = prayerState.settings.desktopWidgetStyles,
                onBack = popSub,
                onSelectDesktopWidgetTheme = viewModel::setDesktopWidgetTheme,
                onUpdateDesktopWidgetStyle = viewModel::updateDesktopWidgetStyle,
                onToggleBuiltInBlock = viewModel::toggleHomeBlock,
                onCycleBlockSize = viewModel::cycleHomeBlockSize,
                onCreateCustomBlock = viewModel::createCustomBlock,
                onDeleteCustomBlock = viewModel::deleteCustomBlock
            )
        }

        is SubRoute.AudioStudio -> {
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val audioStudioPrefs by viewModel.audioStudioPrefs.collectAsStateWithLifecycle()
            RaqeemAudioStudioScreen(
                audioState = audioState,
                timelineFlow = viewModel.audioController.timeline,
                queueFlow = viewModel.audioController.queue,
                fxFlow = viewModel.audioController.fxEngine.state,
                sleepTimerRemainingFlow = viewModel.sleepTimerRemainingSec,
                studioPrefs = audioStudioPrefs,
                parametricBandsProvider = { viewModel.audioController.fxEngine.currentParametricBands() },
                onBack = popSub,
                onPlayTrack = { track, q -> viewModel.audioController.playTrack(track, q) },
                onPlayQueueIndex = { idx -> viewModel.audioController.playTrackAtIndex(idx) },
                onEnqueueNext = { track -> viewModel.audioController.enqueueNext(track) },
                onAddToQueueEnd = { track -> viewModel.audioController.addToQueueEnd(track) },
                onRemoveFromQueue = { idx -> viewModel.audioController.removeFromQueue(idx) },
                onMoveQueueItem = { from, to -> viewModel.audioController.moveQueueItem(from, to) },
                onClearQueueHistory = { viewModel.audioController.clearQueueHistory() },
                onStartRadio = { track -> viewModel.audioController.startRadioFromTrack(track) },
                onTogglePauseResume = { viewModel.audioController.togglePauseResume() },
                onNextTrack = { viewModel.audioController.nextTrack() },
                onPreviousTrack = { viewModel.audioController.previousTrack() },
                onToggleShuffle = { viewModel.audioController.toggleShuffle() },
                onCycleRepeat = { viewModel.audioController.cycleRepeatMode() },
                onCycleSpeed = { viewModel.audioController.cyclePlaybackSpeed() },
                onSeekTo = { ms -> viewModel.audioController.seekTo(ms) },
                onSeekByDeltaMs = { delta -> viewModel.audioController.seekByDeltaMs(delta) },
                onStartHoldSpeed = { factor -> viewModel.audioController.startHoldSpeed(factor) },
                onEndHoldSpeed = { viewModel.audioController.endHoldSpeed() },
                onSetSleepTimer = { mins -> viewModel.audioController.setSleepTimer(mins) },
                onSetSleepTimerSeconds = { sec -> viewModel.audioController.setSleepTimerSeconds(sec) },
                onSetSleepAtEndOfTrack = { enabled -> viewModel.audioController.setSleepAtEndOfTrack(enabled) },
                onTogglePauseSleepTimer = { viewModel.audioController.togglePauseSleepTimer() },
                onAdjustSleepTimerMinutes = { delta -> viewModel.audioController.adjustSleepTimerMinutes(delta) },
                onSelectSkin = viewModel::setAudioPlayerSkin,
                onSelectCoverStyle = viewModel::setMochyCoverStyle,
                onSelectBackgroundStyle = viewModel::setMochyBackgroundStyle,
                onSelectSeekBarStyle = viewModel::setMochySeekBarStyle,
                onSelectTransportLayout = viewModel::setMochyTransportLayout,
                onSelectBottomBarStyle = viewModel::setMochyBottomBarStyle,
                onSelectEqPreset = viewModel::selectAudioEqPreset,
                onBandGainChange = viewModel::setAudioBandGain,
                onBassChange = viewModel::setAudioBassStrength,
                onPreampChange = viewModel::setAudioPreamp,
                onReverbToggle = viewModel::setAudioReverbEnabled,
                onSelectReverbPreset = viewModel::setAudioReverbPreset,
                onLoudnessChange = viewModel::setAudioLoudness,
                onSpatialChange = viewModel::setAudioSpatial,
                onEightDToggle = viewModel::setAudioEightD,
                onSkipSilenceToggle = viewModel::setAudioSkipSilence,
                onNormalizeToggle = viewModel::setAudioNormalize,
                onToggleDspMaster = { viewModel.audioController.fxEngine.toggleDspMaster() },
                onPlaybackSpeedChange = viewModel::setAudioPlaybackSpeed,
                onPitchSemitonesChange = viewModel::setAudioPitchSemitones,
                onPreservePitchToggle = viewModel::setAudioPreservePitch,
                onApplySlowedReverbPreset = viewModel::applySlowedReverbPreset,
                onSaveTrackTuning = viewModel::saveTrackPlaybackTuning,
                onToggleFavoriteTrack = viewModel::toggleFavoriteAudioTrack,
                onToggleFavoriteTrackItem = viewModel::toggleFavoriteAudioTrackItem,
                onSaveOnlineTrackMetadata = viewModel::saveOnlineTrackMetadata,
                onImportLocalTracks = viewModel::importLocalAudioTracks,
                onRemoveLocalTrack = viewModel::removeLocalAudioTrack,
                onSaveSearchQuery = viewModel::saveAudioSearchQuery,
                onRemoveSearchQuery = viewModel::removeAudioSearchQuery,
                onClearSearchHistory = viewModel::clearAudioSearchHistory,
                onClearListeningHistory = viewModel::clearAudioListeningHistory,
                onCreatePlaylist = viewModel::createAudioPlaylist,
                onCreatePlaylistWithTracks = viewModel::createAudioPlaylistWithTracks,
                onRenamePlaylist = viewModel::renameAudioPlaylist,
                onDeletePlaylist = viewModel::deleteAudioPlaylist,
                onAddTrackToPlaylist = viewModel::addTrackToAudioPlaylist,
                onRemoveTrackFromPlaylist = viewModel::removeTrackFromAudioPlaylist,
                onUpdatePlaylistDetails = viewModel::updateAudioPlaylistDetails,
                onDuplicatePlaylist = viewModel::duplicateAudioPlaylist,
                onMoveTrackInPlaylist = viewModel::moveTrackInAudioPlaylist,
                onSetAbPointA = { ms -> viewModel.audioController.setAbPointA(ms) },
                onSetAbPointB = { ms -> viewModel.audioController.setAbPointB(ms) },
                onNudgeAbPointA = { delta -> viewModel.audioController.nudgeAbPointA(delta) },
                onNudgeAbPointB = { delta -> viewModel.audioController.nudgeAbPointB(delta) },
                onSetAbTargetRepeats = { count -> viewModel.audioController.setAbTargetRepeats(count) },
                onClearAbLoop = { viewModel.audioController.clearAbLoop() },
                onAddAudioBookmark = viewModel::addAudioBookmark,
                onDeleteAudioBookmark = viewModel::deleteAudioBookmark,
                onSetCrossfadeSeconds = viewModel::setAudioCrossfadeSeconds,
                onOpenDuaReader = { duaId -> pushSub(SubRoute.DuaReader(duaId)) },
                onOpenSurahReader = { surahNum -> pushSub(SubRoute.SurahReader(surahNum)) },
                initialTabIndex = sub.initialTab,
                initialSearchQuery = sub.initialQuery,
                autoFocusSearch = sub.autoFocusSearch,
                startPlayerExpanded = sub.startExpanded
            )
        }
    }
}

@Composable
private fun MainTabsShell(
    currentTab: RaqeemTab,
    themeConfig: RaqeemThemeConfig,
    metrics: AdaptiveMetrics,
    viewModel: RaqeemViewModel,
    onSelectTab: (RaqeemTab) -> Unit,
    pushSub: (SubRoute) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val overlayBlur = rememberBackdropBlurState(
        blurRadius = 22.dp,
        isDark = isDark,
        captureZone = BackdropCaptureZone.BOTTOM_STRIP,
        bottomStripHeight = 220.dp
    )

    if (metrics.useNavigationRail) {
        Row(modifier = Modifier.fillMaxSize()) {
            NavigationRail(
                modifier = Modifier
                    .fillMaxHeight()
                    .raqeemBackdropBlur(
                        shape = RoundedCornerShape(0.dp),
                        tintColor = MaterialTheme.colorScheme.surface,
                        tintAlpha = if (isDark) 0.80f else 0.86f,
                        preferOverlaySource = false
                    )
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                containerColor = Color.Transparent,
                header = {
                    if (!metrics.isShortHeight) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            RubElHizbEmblem(
                                color = MaterialTheme.colorScheme.primary,
                                size = 26.dp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "رقيم",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (metrics.isShortHeight) 2.dp else 6.dp)
                ) {
                    RaqeemTab.entries.forEachIndexed { idx, tab ->
                        if (idx == 2) {
                            NavigationRailItem(
                                selected = false,
                                onClick = { pushSub(SubRoute.AudioStudio()) },
                                icon = {
                                    CenterAudioTabEmblem(audioStateFlow = viewModel.audioState)
                                },
                                label = {
                                    Text(
                                        text = "الصوتيات",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_audio_studio")
                            )
                        }
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.labelAr
                                )
                            },
                            label = {
                                Text(
                                    text = tab.labelAr,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier.testTag("nav_${tab.routeId}")
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .backdropBlurSource(overlayBlur)
                ) {
                    TabContentHost(
                        currentTab = currentTab,
                        themeConfig = themeConfig,
                        metrics = metrics,
                        viewModel = viewModel,
                        pushSub = pushSub,
                        modifier = Modifier
                            .fillMaxSize()
                            .let { if (currentTab == RaqeemTab.HOME) it else it.statusBarsPadding() }
                    )
                }
                CompositionLocalProvider(LocalOverlayBackdropState provides overlayBlur) {
                    IsolatedFloatingAudioPillHost(
                        viewModel = viewModel,
                        onOpenStudio = { pushSub(SubRoute.AudioStudio(startExpanded = true)) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .widthIn(max = metrics.floatingPillMaxWidth)
                            .padding(bottom = 10.dp)
                    )
                }
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .backdropBlurSource(overlayBlur)
            ) {
                TabContentHost(
                    currentTab = currentTab,
                    themeConfig = themeConfig,
                    metrics = metrics,
                    viewModel = viewModel,
                    pushSub = pushSub,
                    modifier = Modifier
                        .fillMaxSize()
                        .let { if (currentTab == RaqeemTab.HOME) it else it.statusBarsPadding() }
                )
            }
            CompositionLocalProvider(LocalOverlayBackdropState provides overlayBlur) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    IsolatedFloatingAudioPillHost(
                        viewModel = viewModel,
                        onOpenStudio = { pushSub(SubRoute.AudioStudio(startExpanded = true)) }
                    )
                    RaqeemBottomNavBar(
                        currentTab = currentTab,
                        metrics = metrics,
                        audioStateFlow = viewModel.audioState,
                        onSelectTab = onSelectTab,
                        onOpenAudioStudio = { pushSub(SubRoute.AudioStudio()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun IsolatedFloatingAudioPillHost(
    viewModel: RaqeemViewModel,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val queue by viewModel.audioController.queue.collectAsStateWithLifecycle()
    val currentTrack = queue.currentTrack
    FloatingSanctuaryAudioPill(
        audioState = audioState,
        sleepTimerRemainingFlow = viewModel.sleepTimerRemainingSec,
        onTogglePauseResume = { viewModel.audioController.togglePauseResume() },
        onStop = { viewModel.audioController.stop() },
        onOpenStudio = onOpenStudio,
        modifier = modifier,
        timelineFlow = viewModel.audioController.timeline,
        artworkRes = currentTrack?.artworkRes,
        artworkUrl = audioState.artworkUrl ?: currentTrack?.artworkUrl,
        onNextTrack = if (queue.tracks.size > 1) {
            { viewModel.audioController.nextTrack() }
        } else {
            null
        },
        onPreviousTrack = if (queue.tracks.size > 1) {
            { viewModel.audioController.previousTrack() }
        } else {
            null
        }
    )
}

@Composable
private fun TabContentHost(
    currentTab: RaqeemTab,
    themeConfig: RaqeemThemeConfig,
    metrics: AdaptiveMetrics,
    viewModel: RaqeemViewModel,
    pushSub: (SubRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
                fadeIn(tween(130)) togetherWith fadeOut(tween(90))
            },
            label = "tab_crossfade"
        ) { tab ->
            when (tab) {
                RaqeemTab.HOME -> {
                    val prayerState by viewModel.livePrayerState.collectAsStateWithLifecycle()
                    val homeBlocks by viewModel.homeBlocks.collectAsStateWithLifecycle()
                    val todayFardLog by viewModel.todayFardLog.collectAsStateWithLifecycle()
                    val completedKhatmahJuz by viewModel.completedKhatmahJuz.collectAsStateWithLifecycle()
                    val dailyWirdProgress by viewModel.dailyWirdProgress.collectAsStateWithLifecycle()
                    HomeScreen(
                        prayerState = prayerState,
                        remainingSecondsFlow = viewModel.remainingSeconds,
                        homeBlocks = homeBlocks,
                        metrics = metrics,
                        todayFardLog = todayFardLog,
                        completedKhatmahCount = completedKhatmahJuz.size,
                        onSelectCity = viewModel::selectCity,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSelectBackdrop = viewModel::setBackdropStyle,
                        onMoveBlock = viewModel::moveHomeBlock,
                        onCycleBlockSize = viewModel::cycleHomeBlockSize,
                        onToggleBlock = viewModel::toggleHomeBlock,
                        onUpdateBlockStyle = viewModel::updateHomeBlockStyle,
                        onRemoveBlock = viewModel::removeHomeBlock,
                        onResetLayout = viewModel::resetHomeLayout,
                        onOpenBlockStore = { pushSub(SubRoute.BlockStore) },
                        onToggleFard = viewModel::toggleTodayFard,
                        onIncrementTasbeeh = { viewModel.incrementDailyTasbeeh(1) },
                        onResetTasbeeh = viewModel::resetDailyTasbeeh,
                        onIncrementSalawat = { viewModel.incrementSalawat(1) },
                        onResetSalawat = viewModel::resetSalawat,
                        onIncrementCustomBlock = viewModel::incrementCustomBlockCounter,
                        onResetCustomBlock = viewModel::resetCustomBlockCounter,
                        onOpenPrayerTimes = { pushSub(SubRoute.PrayerTimes) },
                        onOpenQuran = { pushSub(SubRoute.Quran) },
                        onOpenSurah = { pushSub(SubRoute.SurahReader(it)) },
                        onOpenDuas = { filter -> pushSub(SubRoute.Duas(filter)) },
                        onOpenDua = { pushSub(SubRoute.DuaReader(it)) },
                        onOpenAdhkar = { pushSub(SubRoute.Adhkar(0)) },
                        onOpenQibla = { pushSub(SubRoute.Qibla()) },
                        onOpenRakaat = { pushSub(SubRoute.RakaatCounter) },
                        onOpenTasbeeh = { pushSub(SubRoute.Tasbeeh) },
                        onOpenCalendar = { pushSub(SubRoute.Calendar) },
                        onOpenKhatmah = { pushSub(SubRoute.Khatmah) },
                        onOpenFaraidi = { pushSub(SubRoute.Faraidi) },
                        onOpenMedia = { pushSub(SubRoute.MediaGallery) },
                        onOpenVisitorGuide = { pushSub(SubRoute.VisitorGuide) },
                        onOpenAudioStudio = { pushSub(SubRoute.AudioStudio()) },
                        audioStateFlow = viewModel.audioState,
                        audioQueueFlow = viewModel.audioController.queue,
                        audioStudioPrefsFlow = viewModel.audioStudioPrefs,
                        onOpenAudioSearch = { query, autoFocus ->
                            pushSub(
                                SubRoute.AudioStudio(
                                    initialTab = 1,
                                    initialQuery = query,
                                    autoFocusSearch = autoFocus
                                )
                            )
                        },
                        onOpenAudioFullPlayer = {
                            pushSub(SubRoute.AudioStudio(startExpanded = true))
                        },
                        onPlayQuickAudioTrack = { track, list ->
                            viewModel.audioController.playTrack(track, list)
                        },
                        onToggleAudioPauseResume = {
                            viewModel.audioController.togglePauseResume()
                        },
                        onNextAudioTrack = {
                            viewModel.audioController.nextTrack()
                        },
                        dailyWirdProgress = dailyWirdProgress,
                        onOpenMushafPage = { page -> pushSub(SubRoute.MushafReader(page)) },
                        onLogWirdQuranPage = viewModel::logDailyQuranPages,
                        onSetWirdQuranGoal = viewModel::setDailyQuranPageGoal,
                        onToggleWirdMorningAdhkar = viewModel::toggleDailyAdhkarMorning,
                        onToggleWirdEveningAdhkar = viewModel::toggleDailyAdhkarEvening,
                        onOpenAdhkarTab = { tab -> pushSub(SubRoute.Adhkar(tab)) },
                        onMoveBlockToTop = viewModel::moveHomeBlockToTop,
                        onToggleBlockPinned = viewModel::toggleHomeBlockPinned,
                        onRestoreBlocksSnapshot = viewModel::restoreHomeBlocksSnapshot,
                        onSetSmartOrderingEnabled = viewModel::setSmartHomeOrderingEnabled,
                        onApplyLayoutPreset = viewModel::applyHomeLayoutPreset,
                        onDismissSmartSuggestion = viewModel::dismissSmartHomeSuggestion,
                        onResetSmartLearning = viewModel::resetHomeUsageProfile
                    )
                }

                RaqeemTab.SECTIONS -> SectionsScreen(
                    metrics = metrics,
                    themeMode = themeConfig.themeMode,
                    onOpenQuran = { pushSub(SubRoute.Quran) },
                    onOpenMushaf = {
                        val lastSurah = viewModel.settings.value.lastReadSurah
                        val startPage = com.example.data.seed.QuranCatalog.surahByNumber(lastSurah).startPage
                        pushSub(SubRoute.MushafReader(startPage))
                    },
                    onOpenDuas = { filter -> pushSub(SubRoute.Duas(filter)) },
                    onOpenAdhkar = { initialTab -> pushSub(SubRoute.Adhkar(initialTab)) },
                    onOpenTasbeeh = { pushSub(SubRoute.Tasbeeh) },
                    onOpenRakaat = { pushSub(SubRoute.RakaatCounter) },
                    onOpenCalendar = { pushSub(SubRoute.Calendar) },
                    onOpenPrayerTimes = { pushSub(SubRoute.PrayerTimes) },
                    onOpenQibla = { pushSub(SubRoute.Qibla()) },
                    onOpenKhatmah = { pushSub(SubRoute.Khatmah) },
                    onOpenMedia = { pushSub(SubRoute.MediaGallery) },
                    onOpenFaraidi = { pushSub(SubRoute.Faraidi) },
                    onOpenBlockStore = { pushSub(SubRoute.BlockStore) },
                    onOpenHajj = { pushSub(SubRoute.HajjPortal) },
                    onOpenRamadan = { pushSub(SubRoute.RamadanImsakiyah) },
                    onOpenVisitorGuide = { pushSub(SubRoute.VisitorGuide) },
                    onOpenAudioStudio = { pushSub(SubRoute.AudioStudio()) }
                )

                RaqeemTab.FAVORITES -> {
                    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
                    val favoriteDuaIds by viewModel.favoriteDuaIds.collectAsStateWithLifecycle()
                    val favoriteDhikrIds by viewModel.favoriteDhikrIds.collectAsStateWithLifecycle()
                    val audioStudioPrefs by viewModel.audioStudioPrefs.collectAsStateWithLifecycle()
                    val favoriteAudioTracks = remember(
                        audioStudioPrefs.favoriteTrackIds,
                        audioStudioPrefs.localTracks,
                        audioStudioPrefs.savedOnlineTracks
                    ) {
                        audioStudioPrefs.favoriteTrackIds.mapNotNull { id ->
                            RaqeemAudioCatalog.resolveTrackById(id)
                                ?: audioStudioPrefs.localTracks.firstOrNull { it.id == id }
                                ?: audioStudioPrefs.savedOnlineTracks.firstOrNull { it.id == id }
                        }
                    }
                    FavoritesScreen(
                        bookmarks = bookmarks,
                        favoriteDuaIds = favoriteDuaIds,
                        favoriteDhikrIds = favoriteDhikrIds,
                        onOpenSurah = { pushSub(SubRoute.SurahReader(it)) },
                        onDeleteBookmark = viewModel::deleteBookmark,
                        onOpenDua = { pushSub(SubRoute.DuaReader(it)) },
                        onRemoveFavoriteDua = viewModel::toggleFavoriteDua,
                        onOpenAdhkar = { pushSub(SubRoute.Adhkar(0)) },
                        onRemoveFavoriteDhikr = viewModel::toggleFavoriteDhikr,
                        favoriteAudioTracks = favoriteAudioTracks,
                        onPlayFavoriteAudio = { track ->
                            viewModel.audioController.playTrack(track, favoriteAudioTracks)
                            pushSub(SubRoute.AudioStudio(startExpanded = true))
                        },
                        onRemoveFavoriteAudio = viewModel::toggleFavoriteAudioTrack
                    )
                }

                RaqeemTab.SETTINGS -> {
                    val settings by viewModel.settings.collectAsStateWithLifecycle()
                    val cachedSurahCount by viewModel.cachedSurahCount.collectAsStateWithLifecycle()
                    SettingsScreen(
                        settings = settings,
                        cachedSurahCount = cachedSurahCount,
                        onOpenPrayerTimes = { pushSub(SubRoute.PrayerTimes) },
                        onSelectCity = viewModel::selectCity,
                        onToggleAutoLocation = viewModel::setAutoUpdateLocation,
                        onThemeChange = viewModel::setThemeMode,
                        onPaletteChange = viewModel::setPaletteStyle,
                        onSurfaceStyleChange = viewModel::setUiSurfaceStyle,
                        onBlurQualityModeChange = viewModel::setBlurQualityMode,
                        onFontPresetChange = viewModel::setFontPreset,
                        onMethodChange = viewModel::selectCalculationMethod,
                        onHijriOffsetChange = viewModel::setHijriOffset,
                        onClearCache = viewModel::clearCachedSurahs,
                        onBackdropChange = viewModel::setBackdropStyle,
                        onReciterChange = { viewModel.selectReciter(it) },
                        onKeepScreenOnChange = viewModel::setKeepScreenOnWhileReading,
                        onHapticsEnabledChange = viewModel::setHapticsEnabled,
                        onShowPrayerSecondsChange = viewModel::setShowPrayerSeconds,
                        onResetAppearance = viewModel::resetAppearanceDefaults,
                        onReplayOnboarding = viewModel::replayOnboarding,
                        onOpenAudioLab = { pushSub(SubRoute.AudioStudio(initialTab = 3)) },
                        onOpenBlockStore = { pushSub(SubRoute.BlockStore) },
                        onOpenMediaGallery = { pushSub(SubRoute.MediaGallery) },
                        onExportBackupJson = viewModel::exportBackupJson,
                        onInspectBackupJson = viewModel::inspectBackupJson,
                        onRestoreBackupJson = viewModel::restoreBackupJson
                    )
                }
            }
        }
    }
}

@Composable
private fun CenterAudioTabEmblem(
    audioStateFlow: StateFlow<AudioPlaybackState>
) {
    // Only recompose when play/pause flips — never on 250ms position or buffer updates
    val isLive by remember(audioStateFlow) {
        audioStateFlow.map { it.isPlaying }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = audioStateFlow.value.isPlaying)
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val primary = colorScheme.primary
    val secondary = colorScheme.secondary

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 46.dp, height = 30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(
                if (isLive) {
                    Brush.horizontalGradient(listOf(primary.copy(alpha = 0.92f), secondary.copy(alpha = 0.86f)))
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.78f),
                            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.58f else 0.68f)
                        )
                    )
                }
            )
    ) {
        if (isLive) {
            FluidWaveformBars(
                isPlaying = true,
                barColor = Color.White,
                modifier = Modifier.size(width = 16.dp, height = 14.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = "الصوتيات",
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun RaqeemBottomNavBar(
    currentTab: RaqeemTab,
    metrics: AdaptiveMetrics,
    audioStateFlow: StateFlow<AudioPlaybackState>,
    onSelectTab: (RaqeemTab) -> Unit,
    onOpenAudioStudio: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    // Observe strictly distinct play/pause boolean so audio seek/buffer ticks never recompose all 5 tabs
    val isAudioPlaying by remember(audioStateFlow) {
        audioStateFlow.map { it.isPlaying }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = audioStateFlow.value.isPlaying)
    val labelStyle = if (metrics.isNarrowPhone || metrics.isLargeFont) {
        MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
    } else {
        MaterialTheme.typography.labelSmall
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .raqeemBackdropBlur(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                tintColor = MaterialTheme.colorScheme.surface,
                tintAlpha = if (isDark) 0.82f else 0.88f,
                preferOverlaySource = true
            )
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            RaqeemTab.entries.forEachIndexed { idx, tab ->
                // Center flagship Audio Studio tab right in the prime thumb slot of Raqeem!
                if (idx == 2) {
                    val audioAccentColor = if (isAudioPlaying) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    NavigationBarItem(
                        selected = false,
                        onClick = onOpenAudioStudio,
                        icon = {
                            CenterAudioTabEmblem(audioStateFlow = audioStateFlow)
                        },
                        label = {
                            Text(
                                text = "الصوتيات",
                                style = labelStyle,
                                fontWeight = if (isAudioPlaying) FontWeight.Bold else FontWeight.Medium,
                                color = audioAccentColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = audioAccentColor,
                            selectedTextColor = audioAccentColor,
                            unselectedIconColor = audioAccentColor,
                            unselectedTextColor = audioAccentColor,
                            indicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("nav_tab_audio_studio")
                    )
                }

                val selected = currentTab == tab
                NavigationBarItem(
                    selected = selected,
                    onClick = { if (!selected) onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.labelAr
                        )
                    },
                    label = {
                        Text(
                            text = tab.labelAr,
                            style = labelStyle,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier.testTag("nav_${tab.routeId}")
                )
            }
        }
    }
}
