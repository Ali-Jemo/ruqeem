package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.FloatingSanctuaryAudioPill
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.components.calculateAdaptiveMetrics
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
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RakaatCounterScreen
import com.example.ui.screens.RamadanImsakiyahScreen
import com.example.ui.screens.RaqeemAudioStudioScreen
import com.example.ui.screens.SectionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.screens.VisitorGuideScreen
import com.example.ui.theme.RaqeemTheme
import com.example.ui.theme.ThemeMode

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
    data class Duas(val initialFilter: String = "all") : SubRoute
    data class DuaReader(val duaId: String) : SubRoute
    data class Adhkar(val initialTab: Int = 0) : SubRoute
    data object Qibla : SubRoute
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
    data object AudioStudio : SubRoute
}

@Composable
fun RaqeemApp(viewModel: RaqeemViewModel) {
    val prayerState by viewModel.livePrayerState.collectAsStateWithLifecycle()
    val homeBlocks by viewModel.homeBlocks.collectAsStateWithLifecycle()
    val settings = prayerState.settings
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val favoriteDuaIds by viewModel.favoriteDuaIds.collectAsStateWithLifecycle()
    val favoriteDhikrIds by viewModel.favoriteDhikrIds.collectAsStateWithLifecycle()
    val customTasbeeh by viewModel.customTasbeehList.collectAsStateWithLifecycle()
    val completedKhatmahJuz by viewModel.completedKhatmahJuz.collectAsStateWithLifecycle()
    val personalAdhkar by viewModel.personalAdhkarList.collectAsStateWithLifecycle()
    val todayFardLog by viewModel.todayFardLog.collectAsStateWithLifecycle()
    val qadaDebt by viewModel.qadaDebt.collectAsStateWithLifecycle()
    val cachedSurahCount by viewModel.cachedSurahCount.collectAsStateWithLifecycle()
    val surahState by viewModel.surahState.collectAsStateWithLifecycle()
    val aladhanCheckState by viewModel.aladhanCheckState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val audioStudioPrefs by viewModel.audioStudioPrefs.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(RaqeemTab.HOME) }
    val subStack = remember { mutableStateListOf<SubRoute>() }

    fun pushSub(route: SubRoute) {
        subStack.add(route)
    }

    fun replaceTopSub(route: SubRoute) {
        if (subStack.isNotEmpty()) {
            subStack[subStack.lastIndex] = route
        } else {
            subStack.add(route)
        }
    }

    fun popSub() {
        if (subStack.isNotEmpty()) {
            subStack.removeAt(subStack.lastIndex)
        }
    }

    RaqeemTheme(
        themeMode = settings.themeMode,
        paletteStyle = settings.paletteStyle,
        surfaceStyle = settings.uiSurfaceStyle
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val metrics = remember(maxWidth) { calculateAdaptiveMetrics(maxWidth) }
            val activeSub = subStack.lastOrNull()

            AnimatedContent(
                targetState = activeSub,
                transitionSpec = {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(110))
                },
                label = "root_subscreen_transition"
            ) { sub ->
                if (sub != null) {
                    when (sub) {
                        SubRoute.Quran -> Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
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
                                onBack = ::popSub,
                                onOpenSurah = { pushSub(SubRoute.SurahReader(it)) },
                                onLoadSurah = viewModel::loadSurah,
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

                        is SubRoute.SurahReader -> SurahReaderScreen(
                            surahNumber = sub.surahNumber,
                            surahState = surahState,
                            fontSizeSp = settings.quranFontSizeSp,
                            selectedReciter = settings.selectedReciter,
                            audioState = audioState,
                            sleepTimerRemainingFlow = viewModel.sleepTimerRemainingSec,
                            onLoadSurah = viewModel::loadSurah,
                            onNavigateSurah = { nextSurah -> replaceTopSub(SubRoute.SurahReader(nextSurah)) },
                            onBack = ::popSub,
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

                        is SubRoute.Duas -> Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                            DuasScreen(
                                metrics = metrics,
                                favoriteIds = favoriteDuaIds,
                                duaFontSizeSp = settings.duaFontSizeSp,
                                initialCategoryFilter = sub.initialFilter,
                                onBack = ::popSub,
                                onOpenDua = { pushSub(SubRoute.DuaReader(it)) },
                                onToggleFavorite = viewModel::toggleFavoriteDua,
                                onFontSizeChange = viewModel::setDuaFontSize
                            )
                        }

                        is SubRoute.DuaReader -> DuaReaderScreen(
                            duaId = sub.duaId,
                            fontSizeSp = settings.duaFontSizeSp,
                            isFavorite = favoriteDuaIds.contains(sub.duaId),
                            onBack = ::popSub,
                            onToggleFavorite = { viewModel.toggleFavoriteDua(sub.duaId) },
                            onFontSizeChange = viewModel::setDuaFontSize
                        )

                        is SubRoute.Adhkar -> AdhkarScreen(
                            initialTab = sub.initialTab,
                            favoriteDhikrIds = favoriteDhikrIds,
                            personalAdhkar = personalAdhkar,
                            onBack = ::popSub,
                            onToggleFavoriteDhikr = viewModel::toggleFavoriteDhikr,
                            onAddPersonalDhikr = viewModel::addPersonalDhikr,
                            onUpdatePersonalDhikrCount = viewModel::updatePersonalDhikrCount,
                            onDeletePersonalDhikr = viewModel::deletePersonalDhikr
                        )

                        SubRoute.Qibla -> QiblaScreen(
                            settings = settings,
                            metrics = metrics,
                            onBack = ::popSub
                        )

                        SubRoute.PrayerTimes -> PrayerTimesScreen(
                            prayerState = prayerState,
                            remainingSecondsFlow = viewModel.remainingSeconds,
                            audioState = audioState,
                            aladhanCheckState = aladhanCheckState,
                            onBack = ::popSub,
                            onSelectCity = viewModel::selectCity,
                            onUpdateGps = viewModel::updateFromGps,
                            onSelectMethod = viewModel::selectCalculationMethod,
                            onToggleAdhan = viewModel::setAdhanToggle,
                            onSelectMuezzin = viewModel::selectMuezzin,
                            onPreviewMuezzin = { key, url, title ->
                                viewModel.audioController.playUrl(key, url, title)
                            },
                            onVerifyAladhan = viewModel::verifyTodayTimingsOnline,
                            onClearAladhanCheck = viewModel::clearAladhanCheck
                        )

                        SubRoute.RakaatCounter -> RakaatCounterScreen(onBack = ::popSub)

                        SubRoute.Tasbeeh -> TasbeehScreen(
                            dailyTotal = settings.dailyTasbeehTotal,
                            customTasbeehList = customTasbeeh,
                            onBack = ::popSub,
                            onIncrementDaily = { viewModel.incrementDailyTasbeeh(1) },
                            onResetDaily = viewModel::resetDailyTasbeeh,
                            onAddCustomTasbeeh = viewModel::addCustomTasbeeh,
                            onUpdateCustomCount = viewModel::updateCustomTasbeehCount,
                            onDeleteCustomTasbeeh = viewModel::deleteCustomTasbeeh
                        )

                        SubRoute.Calendar -> CalendarScreen(
                            prayerState = prayerState,
                            onBack = ::popSub,
                            onHijriOffsetChange = viewModel::setHijriOffset
                        )

                        SubRoute.VisitorGuide -> VisitorGuideScreen(
                            settings = settings,
                            onBack = ::popSub,
                            onSaveWalkSteps = viewModel::updateWalkSteps
                        )

                        SubRoute.MediaGallery -> MediaGalleryScreen(
                            audioState = audioState,
                            onBack = ::popSub,
                            onPlayAudio = { key, url, title ->
                                viewModel.audioController.playUrl(key, url, title)
                            },
                            onOpenAudioStudio = { pushSub(SubRoute.AudioStudio) }
                        )

                        SubRoute.Khatmah -> KhatmahScreen(
                            completedJuz = completedKhatmahJuz,
                            fatihaParticipations = settings.fatihaParticipations,
                            onBack = ::popSub,
                            onToggleJuz = viewModel::toggleKhatmahJuz,
                            onResetKhatmah = viewModel::resetKhatmah,
                            onParticipateFatiha = viewModel::participateFatiha,
                            onOpenSurah = { pushSub(SubRoute.SurahReader(it)) }
                        )

                        SubRoute.Faraidi -> FaraidiScreen(
                            todayFardLog = todayFardLog,
                            todayTimings = prayerState.todayTimings,
                            qadaDebt = qadaDebt,
                            onBack = ::popSub,
                            onToggleFard = viewModel::toggleTodayFard,
                            onAdjustQada = { f, d, a, m, i, fast ->
                                viewModel.adjustQadaDebt(f, d, a, m, i, fast)
                            }
                        )

                        SubRoute.HajjPortal -> HajjPortalScreen(onBack = ::popSub)

                        SubRoute.RamadanImsakiyah -> RamadanImsakiyahScreen(
                            settings = settings,
                            onBack = ::popSub
                        )

                        SubRoute.BlockStore -> BlockStoreScreen(
                            prayerState = prayerState,
                            todayFardLog = todayFardLog,
                            activeBlocks = homeBlocks,
                            customBlocks = settings.customBlocks,
                            desktopWidgetTheme = settings.desktopWidgetTheme,
                            desktopWidgetStyles = settings.desktopWidgetStyles,
                            onBack = ::popSub,
                            onSelectDesktopWidgetTheme = viewModel::setDesktopWidgetTheme,
                            onUpdateDesktopWidgetStyle = viewModel::updateDesktopWidgetStyle,
                            onToggleBuiltInBlock = viewModel::toggleHomeBlock,
                            onCycleBlockSize = viewModel::cycleHomeBlockSize,
                            onCreateCustomBlock = viewModel::createCustomBlock,
                            onDeleteCustomBlock = viewModel::deleteCustomBlock
                        )

                        SubRoute.AudioStudio -> RaqeemAudioStudioScreen(
                            audioState = audioState,
                            timelineFlow = viewModel.audioController.timeline,
                            queueFlow = viewModel.audioController.queue,
                            fxFlow = viewModel.audioController.fxEngine.state,
                            sleepTimerRemainingFlow = viewModel.sleepTimerRemainingSec,
                            studioPrefs = audioStudioPrefs,
                            onBack = ::popSub,
                            onPlayTrack = { track, q -> viewModel.audioController.playTrack(track, q) },
                            onPlayQueueIndex = { idx -> viewModel.audioController.playTrackAtIndex(idx) },
                            onEnqueueNext = { track -> viewModel.audioController.enqueueNext(track) },
                            onRemoveFromQueue = { idx -> viewModel.audioController.removeFromQueue(idx) },
                            onTogglePauseResume = { viewModel.audioController.togglePauseResume() },
                            onNextTrack = { viewModel.audioController.nextTrack() },
                            onPreviousTrack = { viewModel.audioController.previousTrack() },
                            onToggleShuffle = { viewModel.audioController.toggleShuffle() },
                            onCycleRepeat = { viewModel.audioController.cycleRepeatMode() },
                            onCycleSpeed = { viewModel.audioController.cyclePlaybackSpeed() },
                            onSeekTo = { ms -> viewModel.audioController.seekTo(ms) },
                            onSetSleepTimer = { mins -> viewModel.audioController.setSleepTimer(mins) },
                            onSelectSkin = viewModel::setAudioPlayerSkin,
                            onSelectEqPreset = viewModel::selectAudioEqPreset,
                            onBandGainChange = viewModel::setAudioBandGain,
                            onBassChange = viewModel::setAudioBassStrength,
                            onReverbToggle = viewModel::setAudioReverbEnabled,
                            onToggleFavoriteTrack = viewModel::toggleFavoriteAudioTrack,
                            onImportLocalTracks = viewModel::importLocalAudioTracks,
                            onRemoveLocalTrack = viewModel::removeLocalAudioTrack
                        )
                    }
                } else {
                    val tabContent: @Composable (Modifier) -> Unit = { contentModifier ->
                        Box(modifier = contentModifier) {
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = {
                                    fadeIn(tween(130)) togetherWith fadeOut(tween(90))
                                },
                                label = "tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    RaqeemTab.HOME -> HomeScreen(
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
                                        onOpenQibla = { pushSub(SubRoute.Qibla) },
                                        onOpenRakaat = { pushSub(SubRoute.RakaatCounter) },
                                        onOpenTasbeeh = { pushSub(SubRoute.Tasbeeh) },
                                        onOpenCalendar = { pushSub(SubRoute.Calendar) },
                                        onOpenKhatmah = { pushSub(SubRoute.Khatmah) },
                                        onOpenFaraidi = { pushSub(SubRoute.Faraidi) },
                                        onOpenMedia = { pushSub(SubRoute.MediaGallery) },
                                        onOpenVisitorGuide = { pushSub(SubRoute.VisitorGuide) }
                                    )

                                    RaqeemTab.SECTIONS -> SectionsScreen(
                                        metrics = metrics,
                                        themeMode = settings.themeMode,
                                        onOpenQuran = { pushSub(SubRoute.Quran) },
                                        onOpenDuas = { filter -> pushSub(SubRoute.Duas(filter)) },
                                        onOpenAdhkar = { initialTab -> pushSub(SubRoute.Adhkar(initialTab)) },
                                        onOpenTasbeeh = { pushSub(SubRoute.Tasbeeh) },
                                        onOpenRakaat = { pushSub(SubRoute.RakaatCounter) },
                                        onOpenCalendar = { pushSub(SubRoute.Calendar) },
                                        onOpenPrayerTimes = { pushSub(SubRoute.PrayerTimes) },
                                        onOpenQibla = { pushSub(SubRoute.Qibla) },
                                        onOpenKhatmah = { pushSub(SubRoute.Khatmah) },
                                        onOpenMedia = { pushSub(SubRoute.MediaGallery) },
                                        onOpenFaraidi = { pushSub(SubRoute.Faraidi) },
                                        onOpenBlockStore = { pushSub(SubRoute.BlockStore) },
                                        onOpenHajj = { pushSub(SubRoute.HajjPortal) },
                                        onOpenRamadan = { pushSub(SubRoute.RamadanImsakiyah) },
                                        onOpenVisitorGuide = { pushSub(SubRoute.VisitorGuide) },
                                        onOpenAudioStudio = { pushSub(SubRoute.AudioStudio) }
                                    )

                                    RaqeemTab.FAVORITES -> FavoritesScreen(
                                        bookmarks = bookmarks,
                                        favoriteDuaIds = favoriteDuaIds,
                                        favoriteDhikrIds = favoriteDhikrIds,
                                        onOpenSurah = { pushSub(SubRoute.SurahReader(it)) },
                                        onDeleteBookmark = viewModel::deleteBookmark,
                                        onOpenDua = { pushSub(SubRoute.DuaReader(it)) },
                                        onRemoveFavoriteDua = viewModel::toggleFavoriteDua,
                                        onOpenAdhkar = { pushSub(SubRoute.Adhkar(0)) },
                                        onRemoveFavoriteDhikr = viewModel::toggleFavoriteDhikr
                                    )

                                    RaqeemTab.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        cachedSurahCount = cachedSurahCount,
                                        onOpenPrayerTimes = { pushSub(SubRoute.PrayerTimes) },
                                        onSelectCity = viewModel::selectCity,
                                        onToggleAutoLocation = viewModel::setAutoUpdateLocation,
                                        onThemeChange = viewModel::setThemeMode,
                                        onPaletteChange = viewModel::setPaletteStyle,
                                        onSurfaceStyleChange = viewModel::setUiSurfaceStyle,
                                        onFontPresetChange = viewModel::setFontPreset,
                                        onMethodChange = viewModel::selectCalculationMethod,
                                        onHijriOffsetChange = viewModel::setHijriOffset,
                                        onClearCache = viewModel::clearCachedSurahs
                                    )
                                }
                            }
                        }
                    }

                    if (metrics.useNavigationRail) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NavigationRail(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .statusBarsPadding(),
                                containerColor = MaterialTheme.colorScheme.background,
                                header = {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    ) {
                                        RubElHizbEmblem(
                                            color = MaterialTheme.colorScheme.primary,
                                            size = 28.dp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "رقيم",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            ) {
                                RaqeemTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelAr
                                            )
                                        },
                                        label = { Text(tab.labelAr) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.routeId}")
                                    )
                                }
                            }
                            VerticalDivider(
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = if (currentTab == RaqeemTab.HOME) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing
                            ) { innerPadding ->
                                tabContent(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                )
                            }
                        }
                    } else {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = if (currentTab == RaqeemTab.HOME) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                            bottomBar = {
                                Column {
                                    FloatingSanctuaryAudioPill(
                                        audioState = audioState,
                                        sleepTimerRemainingFlow = viewModel.sleepTimerRemainingSec,
                                        onTogglePauseResume = { viewModel.audioController.togglePauseResume() },
                                        onStop = { viewModel.audioController.stop() },
                                        onOpenStudio = { pushSub(SubRoute.AudioStudio) }
                                    )
                                    RaqeemBottomNavBar(
                                        currentTab = currentTab,
                                        onSelectTab = { currentTab = it }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            tabContent(
                                Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RaqeemBottomNavBar(
    currentTab: RaqeemTab,
    onSelectTab: (RaqeemTab) -> Unit
) {
    Column {
        HorizontalDivider(
            thickness = 0.65.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            RaqeemTab.entries.forEach { tab ->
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
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_${tab.routeId}")
                )
            }
        }
    }
}
