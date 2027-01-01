package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RaqeemRepository
import com.example.data.local.AudioStudioStore
import com.example.data.local.CustomTasbeehEntity
import com.example.data.local.DailyFardLogEntity
import com.example.data.local.KhatmahJuzEntity
import com.example.data.local.PersonalDhikrEntity
import com.example.data.local.QadaDebtEntity
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.RaqeemDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.remote.AladhanApiService
import com.example.data.remote.AladhanVerificationResult
import com.example.data.remote.QuranApiService
import com.example.data.seed.QuranCatalog
import com.example.domain.AudioEqPreset
import com.example.domain.AudioPlayerSkin
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackItem
import com.example.domain.MochyBackgroundStyle
import com.example.domain.MochyBottomBarStyle
import com.example.domain.MochyCoverStyle
import com.example.domain.MochyReverbPreset
import com.example.domain.MochySeekBarStyle
import com.example.domain.MochySpatialMode
import com.example.domain.MochyTransportLayout
import com.example.domain.TrackPlaybackTuning
import com.example.domain.AyahItem
import com.example.domain.BlockSize
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.CustomBlockPlugin
import com.example.domain.DesktopWidgetStyleConfig
import com.example.domain.DesktopWidgetTheme
import com.example.domain.FontSizePreset
import com.example.domain.HijriCalendarEngine
import com.example.domain.HijriDate
import com.example.domain.HomeBackdropStyle
import com.example.domain.HomeBlockConfig
import com.example.domain.HomeFeatureKey
import com.example.domain.SmartHomeRankingEngine
import com.example.domain.HomeLayoutPreset
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerTimings
import com.example.domain.QuranReciter
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.RaqeemBlockIds
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.service.AdhanAudioCache
import com.example.service.AdhanScheduler
import com.example.service.AudioPlaybackState
import com.example.service.AudioPlayerController
import com.example.service.RaqeemAudioRuntime
import androidx.compose.runtime.Immutable
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import com.example.widget.RaqeemWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Immutable
data class RaqeemThemeConfig(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val paletteStyle: PaletteStyle = PaletteStyle.EMERALD_ISLAMIC,
    val surfaceStyle: UiSurfaceStyle = UiSurfaceStyle.SOFT_NEUMORPH,
    val blurQualityMode: com.example.domain.BlurQualityMode = com.example.domain.BlurQualityMode.AUTO,
    val hapticsEnabled: Boolean = true,
    val keepScreenOnWhileReading: Boolean = true
)

sealed interface SurahContentState {
    data object Idle : SurahContentState
    data class Loading(val surahNumber: Int) : SurahContentState
    data class Success(val surahNumber: Int, val ayahs: List<AyahItem>) : SurahContentState
    data class Error(val surahNumber: Int, val message: String) : SurahContentState
}

sealed interface AladhanCheckState {
    data object Idle : AladhanCheckState
    data object Loading : AladhanCheckState
    data class Success(val result: AladhanVerificationResult) : AladhanCheckState
    data class Error(val message: String) : AladhanCheckState
}

@Immutable
data class LivePrayerUiState(
    val settings: UserSettings = UserSettings(),
    val todayTimings: PrayerTimings = PrayerTimeCalculator.calculateForDate(
        Calendar.getInstance(), 32.6160, 44.0249, 3.0, CalculationMethod.JAFARI
    ),
    val nextPrayer: PrayerName = PrayerName.MAGHRIB,
    val remainingSeconds: Int = 3600,
    val intervalTotalSeconds: Int = 7200,
    val hijriDate: HijriDate = HijriCalendarEngine.fromGregorian(Calendar.getInstance(), 0),
    val gregorianDateAr: String = HijriCalendarEngine.formatGregorianAr(Calendar.getInstance()),
    val currentHour24: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
)

class RaqeemViewModel(application: Application) : AndroidViewModel(application) {

    private val database by lazy { RaqeemDatabase.getInstance(application) }
    private val repository by lazy {
        RaqeemRepository(
            dao = database.raqeemDao(),
            settingsStore = SettingsDataStore(application),
            quranApiProvider = { QuranApiService.create() },
            aladhanApiProvider = { AladhanApiService.create() },
            offlineContext = application,
            database = database
        )
    }

    private val audioStudioStore by lazy { AudioStudioStore(application) }

    val audioController: AudioPlayerController = RaqeemAudioRuntime.getOrCreate(application)
    val audioState: StateFlow<AudioPlaybackState> = audioController.state
    val sleepTimerRemainingSec: StateFlow<Int> = audioController.sleepTimerRemainingSec
    val audioStudioPrefs: StateFlow<AudioStudioPreferences> = audioStudioStore.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AudioStudioPreferences()
    )

    private val todayDateKey: String
        get() {
            val cal = Calendar.getInstance()
            return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

    private val yesterdayDateKey: String
        get() {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

    private fun fardDoneCount(log: DailyFardLogEntity): Int =
        listOf(log.fajrDone, log.dhuhrDone, log.asrDone, log.maghribDone, log.ishaDone).count { it }

    val settings: StateFlow<UserSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    // Narrow theme slice so non-theme changes (ticks, tasbeeh, audio, bookmarks)
    // never recompose the root RaqeemTheme or app shell.
    val themeConfig: StateFlow<RaqeemThemeConfig> = settings
        .map {
            RaqeemThemeConfig(
                themeMode = it.themeMode,
                paletteStyle = it.paletteStyle,
                surfaceStyle = it.uiSurfaceStyle,
                blurQualityMode = it.blurQualityMode,
                hapticsEnabled = it.hapticsEnabled,
                keepScreenOnWhileReading = it.keepScreenOnWhileReading
            )
        }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RaqeemThemeConfig()
        )

    // Tri-state onboarding gate: null while DataStore loads first frame (prevents flicker for returning users)
    val onboardingCompleted: StateFlow<Boolean?> = repository.settingsFlow
        .map<UserSettings, Boolean?> { it.hasCompletedOnboarding }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> by lazy {
        repository.bookmarksFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    val favoriteDuaIds: StateFlow<Set<String>> by lazy {
        repository.favoriteDuaIdsFlow
            .map { it.toSet() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptySet()
            )
    }

    val favoriteDhikrIds: StateFlow<Set<String>> by lazy {
        repository.favoriteDhikrIdsFlow
            .map { it.toSet() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptySet()
            )
    }

    val customTasbeehList: StateFlow<List<CustomTasbeehEntity>> by lazy {
        repository.customTasbeehFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    val completedKhatmahJuz: StateFlow<Set<Int>> by lazy {
        repository.khatmahJuzFlow
            .map { list -> list.filter { it.isCompleted }.map { it.juzNumber }.toSet() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptySet()
            )
    }

    val personalAdhkarList: StateFlow<List<PersonalDhikrEntity>> by lazy {
        repository.personalAdhkarFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    private val _minuteTick = MutableStateFlow(System.currentTimeMillis() / 60_000L)
    private val _remainingSeconds = MutableStateFlow(3600)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val todayFardLog: StateFlow<DailyFardLogEntity> = _minuteTick
        .map { todayDateKey }
        .distinctUntilChanged()
        .flatMapLatest { dateKey ->
            repository.observeDailyFard(dateKey).map { it ?: DailyFardLogEntity(dateKey = dateKey) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyFardLogEntity(dateKey = todayDateKey)
        )

    val recentDailyFardLogs: StateFlow<List<DailyFardLogEntity>> by lazy {
        repository.observeRecentDailyFard(14)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    val qadaDebt: StateFlow<QadaDebtEntity> by lazy {
        repository.qadaDebtFlow
            .map { it ?: QadaDebtEntity() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = QadaDebtEntity()
            )
    }

    val cachedSurahCount: StateFlow<Int> by lazy {
        repository.cachedSurahCountFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    }

    val dailyWirdProgress: StateFlow<com.example.domain.DailyWirdProgress> = combine(
        settings,
        todayFardLog
    ) { s, fard ->
        val today = todayDateKey
        val activeStreak = if (s.lastWirdCompletedDateKey == today || s.lastWirdCompletedDateKey == yesterdayDateKey) {
            s.dailyWirdStreakDays
        } else {
            0
        }
        com.example.domain.DailyWirdProgress(
            fardDoneCount = fardDoneCount(fard),
            quranPagesRead = s.effectiveQuranPagesRead(today),
            quranPageGoal = s.dailyQuranPageGoal,
            adhkarMorningDone = s.effectiveAdhkarMorningDone(today),
            adhkarEveningDone = s.effectiveAdhkarEveningDone(today),
            tasbeehCount = s.dailyTasbeehTotal,
            streakDays = activeStreak,
            bestStreakDays = s.bestWirdStreakDays
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = com.example.domain.DailyWirdProgress(
            fardDoneCount = 0,
            quranPagesRead = 0,
            quranPageGoal = 4,
            adhkarMorningDone = false,
            adhkarEveningDone = false,
            tasbeehCount = 0
        )
    )

    val livePrayerState: StateFlow<LivePrayerUiState> = combine(settings, _minuteTick) { userSettings, _ ->
        val now = Calendar.getInstance()
        val timings = PrayerTimeCalculator.calculateForDate(
            calendar = now,
            latitude = userSettings.latitude,
            longitude = userSettings.longitude,
            timeZoneOffsetHours = userSettings.timeZoneOffsetHours,
            method = userSettings.calculationMethod
        )
        val (nextPrayer, remaining, totalInterval) = PrayerTimeCalculator.nextPrayerInfo(now, timings)
        _remainingSeconds.value = remaining
        LivePrayerUiState(
            settings = userSettings,
            todayTimings = timings,
            nextPrayer = nextPrayer,
            remainingSeconds = remaining,
            intervalTotalSeconds = totalInterval,
            hijriDate = HijriCalendarEngine.fromGregorian(now, userSettings.hijriOffsetDays),
            gregorianDateAr = HijriCalendarEngine.formatGregorianAr(now),
            currentHour24 = now.get(Calendar.HOUR_OF_DAY)
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LivePrayerUiState()
        )

    private val _homeBlocksOverride = MutableStateFlow<List<HomeBlockConfig>?>(null)

    val homeBlocks: StateFlow<List<HomeBlockConfig>> = combine(settings, _homeBlocksOverride) { s, override ->
        override ?: s.homeBlocks
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RaqeemBlockCatalog.defaultHomeLayout()
    )

    private val _surahState = MutableStateFlow<SurahContentState>(SurahContentState.Idle)
    val surahState: StateFlow<SurahContentState> = _surahState.asStateFlow()
    private var lastLoadedReciterId: String? = null
    private var eqPersistJob: Job? = null

    private val _aladhanCheckState = MutableStateFlow<AladhanCheckState>(AladhanCheckState.Idle)
    val aladhanCheckState: StateFlow<AladhanCheckState> = _aladhanCheckState.asStateFlow()

    // Lightweight per-feature throttle (20s) so rapid counter taps count as one session, not 33 writes
    private val lastUsageRecordAtMs = java.util.concurrent.ConcurrentHashMap<String, Long>()

    init {
        // Lifecycle-aware, wall-clock aligned 1Hz countdown ticker: runs ONLY while a countdown UI
        // is actively collecting, consuming 0% CPU and 0 wakeups while backgrounded.
        viewModelScope.launch {
            _remainingSeconds.subscriptionCount
                .map { it > 0 }
                .distinctUntilChanged()
                .collectLatest { hasSubscribers ->
                    if (!hasSubscribers) return@collectLatest
                    _minuteTick.value = System.currentTimeMillis() / 60_000L
                    while (true) {
                        val sleepMs = (1000L - (System.currentTimeMillis() % 1000L)).coerceAtLeast(50L)
                        delay(sleepMs)
                        val nextRem = (_remainingSeconds.value - 1).coerceAtLeast(0)
                        _remainingSeconds.value = nextRem
                        val nowMin = System.currentTimeMillis() / 60_000L
                        if (nowMin != _minuteTick.value || nextRem == 0) {
                            _minuteTick.value = nowMin
                        }
                    }
                }
        }
        // Silently warm the user's last-read Surah from Room into RAM and cache selected Muezzin MP3 offline
        // Deferred briefly after first frame so cold start devotes 100% of CPU & flash I/O to initial display.
        viewModelScope.launch(Dispatchers.IO) {
            delay(450L)
            val initialSettings = runCatching { repository.settingsFlow.first() }.getOrNull() ?: return@launch
            repository.prewarmSurah(initialSettings.lastReadSurah)
            AdhanAudioCache.refreshCachedState(getApplication())
            AdhanAudioCache.ensureCached(getApplication(), initialSettings.selectedMuezzinId)
        }
        // Only reschedule Adhan alarms off the Main thread when prayer-timing or alarm settings actually change
        viewModelScope.launch(Dispatchers.IO) {
            delay(350L)
            settings
                .map { s ->
                    val alarmKey = "${s.cityId}|${s.latitude}|${s.longitude}|${s.timeZoneOffsetHours}|${s.calculationMethod.id}|${s.adhanFajr}|${s.adhanDhuhr}|${s.adhanAsr}|${s.adhanMaghrib}|${s.adhanIsha}|${s.selectedMuezzinId}|${s.preAdhanMinutes}"
                    alarmKey to s
                }
                .distinctUntilChanged { old, new -> old.first == new.first }
                .collect { (_, s) ->
                    val timings = PrayerTimeCalculator.calculateForDate(
                        Calendar.getInstance(),
                        s.latitude,
                        s.longitude,
                        s.timeZoneOffsetHours,
                        s.calculationMethod
                    )
                    AdhanScheduler.scheduleDailyPrayers(getApplication(), s, timings)
                }
        }
        // Only refresh Android home screen widgets off the Main thread when widget-visible data changes
        viewModelScope.launch(Dispatchers.IO) {
            delay(400L)
            settings
                .map { s ->
                    "${s.cityId}|${s.calculationMethod.id}|${s.hijriOffsetDays}|${s.dailyTasbeehTotal}|${s.preAdhanMinutes}|${s.dailyWirdStreakDays}|${s.desktopWidgetTheme.id}|${s.desktopWidgetStyles}|${s.paletteStyle.name}|${s.themeMode.name}" to s
                }
                .distinctUntilChanged { old, new -> old.first == new.first }
                .collect { (_, s) ->
                    RaqeemWidgetUpdater.refreshAll(getApplication(), s)
                }
        }
        // Restore persisted Audio Studio Mochy DSP / EQ / Reverb / Spatial / 8D / Pitch preferences
        viewModelScope.launch(Dispatchers.IO) {
            delay(300L)
            runCatching {
                val prefs = audioStudioStore.preferencesFlow.first()
                audioController.fxEngine.restoreFullPreferences(prefs)
                audioController.setSkipSilence(prefs.skipSilence)
                audioController.setPreservePitch(prefs.preservePitch)
                audioController.setPitchSemitones(prefs.pitchSemitones)
                audioController.setCrossfadeSeconds(prefs.crossfadeSeconds)
            }
        }
    }

    fun loadSurah(surahNumber: Int, forceReload: Boolean = false, reciterOverride: QuranReciter? = null) {
        val reciter = reciterOverride ?: settings.value.selectedReciter
        val current = _surahState.value
        if (!forceReload &&
            current is SurahContentState.Success &&
            current.surahNumber == surahNumber &&
            lastLoadedReciterId == reciter.id
        ) {
            return
        }
        viewModelScope.launch {
            if (current !is SurahContentState.Success || current.surahNumber != surahNumber) {
                _surahState.value = SurahContentState.Loading(surahNumber)
            }
            val result = repository.loadSurahAyahs(surahNumber, reciter, forceReload = forceReload)
            _surahState.value = result.fold(
                onSuccess = {
                    lastLoadedReciterId = reciter.id
                    SurahContentState.Success(surahNumber, it)
                },
                onFailure = { SurahContentState.Error(surahNumber, it.message ?: "تعذر تحميل السورة") }
            )
            repository.updateLastRead(surahNumber, 1)
        }
    }

    fun clearCachedSurahs() {
        viewModelScope.launch { repository.clearCachedSurahs() }
    }

    fun verifyTodayTimingsOnline() {
        val currentSettings = settings.value
        viewModelScope.launch {
            _aladhanCheckState.value = AladhanCheckState.Loading
            val result = repository.verifyTimingsOnline(
                latitude = currentSettings.latitude,
                longitude = currentSettings.longitude,
                method = currentSettings.calculationMethod
            )
            _aladhanCheckState.value = result.fold(
                onSuccess = { AladhanCheckState.Success(it) },
                onFailure = {
                    AladhanCheckState.Error("تعذر الاتصال بخدمة Aladhan حالياً. محرك المواقيت المحلي يعمل بكامل دقته دون إنترنت.")
                }
            )
        }
    }

    fun clearAladhanCheck() {
        _aladhanCheckState.value = AladhanCheckState.Idle
    }

    fun selectReciter(reciter: QuranReciter, currentSurahNumber: Int? = null) {
        viewModelScope.launch {
            repository.updateReciter(reciter)
            if (currentSurahNumber != null) {
                loadSurah(currentSurahNumber, forceReload = false, reciterOverride = reciter)
            }
        }
    }

    fun saveLastRead(surahNumber: Int, ayahNumber: Int) {
        recordFeatureUse(HomeFeatureKey.QURAN, weight = 1.2, throttleMs = 30_000L)
        viewModelScope.launch { repository.updateLastRead(surahNumber, ayahNumber) }
    }

    fun addBookmark(surahNumber: Int, ayahNumber: Int, textPreview: String) {
        val surahName = QuranCatalog.surahByNumber(surahNumber).nameAr
        viewModelScope.launch {
            repository.addBookmark(surahNumber, surahName, ayahNumber, textPreview)
        }
    }

    fun deleteBookmark(id: Int) {
        viewModelScope.launch { repository.deleteBookmark(id) }
    }

    fun toggleFavoriteDua(duaId: String) {
        recordFeatureUse(HomeFeatureKey.DUAS, weight = 0.85, throttleMs = 15_000L)
        val isFav = favoriteDuaIds.value.contains(duaId)
        viewModelScope.launch { repository.toggleFavoriteDua(duaId, isFav) }
    }

    fun toggleFavoriteDhikr(dhikrId: String) {
        recordFeatureUse(HomeFeatureKey.ADHKAR, weight = 0.85, throttleMs = 15_000L)
        val isFav = favoriteDhikrIds.value.contains(dhikrId)
        viewModelScope.launch { repository.toggleFavoriteDhikr(dhikrId, isFav) }
    }

    fun toggleKhatmahJuz(juzNumber: Int) {
        recordFeatureUse(HomeFeatureKey.KHATMAH, weight = 1.2, throttleMs = 15_000L)
        val currentlyDone = completedKhatmahJuz.value.contains(juzNumber)
        viewModelScope.launch {
            repository.setKhatmahJuzCompleted(juzNumber, !currentlyDone)
        }
    }

    fun resetKhatmah() {
        viewModelScope.launch { repository.resetKhatmah() }
    }

    fun participateFatiha() {
        recordFeatureUse(HomeFeatureKey.FATIHA, weight = 1.2, throttleMs = 20_000L)
        viewModelScope.launch { repository.incrementFatihaParticipations() }
    }

    fun addPersonalDhikr(titleAr: String, textAr: String, targetCount: Int) {
        viewModelScope.launch {
            repository.savePersonalDhikr(
                PersonalDhikrEntity(
                    titleAr = titleAr.trim(),
                    textAr = textAr.trim(),
                    targetCount = targetCount.coerceIn(1, 10000)
                )
            )
        }
    }

    fun updatePersonalDhikrCount(entity: PersonalDhikrEntity, newCount: Int) {
        viewModelScope.launch {
            repository.savePersonalDhikr(entity.copy(currentCount = newCount.coerceAtLeast(0)))
        }
    }

    fun deletePersonalDhikr(id: Int) {
        viewModelScope.launch { repository.deletePersonalDhikr(id) }
    }

    fun toggleTodayFard(prayer: PrayerName) {
        recordFeatureUse(HomeFeatureKey.FARAIDI, throttleMs = 15_000L)
        val current = todayFardLog.value
        val updated = when (prayer) {
            PrayerName.FAJR -> current.copy(fajrDone = !current.fajrDone)
            PrayerName.DHUHR -> current.copy(dhuhrDone = !current.dhuhrDone)
            PrayerName.ASR -> current.copy(asrDone = !current.asrDone)
            PrayerName.MAGHRIB -> current.copy(maghribDone = !current.maghribDone)
            PrayerName.ISHA -> current.copy(ishaDone = !current.ishaDone)
            else -> current
        }
        viewModelScope.launch {
            repository.saveDailyFard(updated)
            repository.syncDailyWirdStreak(todayDateKey, yesterdayDateKey, fardDoneCount(updated))
            RaqeemWidgetUpdater.refreshAll(getApplication(), settings.value)
        }
    }

    fun setPreAdhanMinutes(minutes: Int) {
        viewModelScope.launch { repository.updatePreAdhanMinutes(minutes) }
    }

    fun setDailyQuranPageGoal(goalPages: Int) {
        viewModelScope.launch { repository.updateDailyQuranPageGoal(goalPages) }
    }

    fun logDailyQuranPages(deltaPages: Int = 1) {
        recordFeatureUse(HomeFeatureKey.QURAN, throttleMs = 15_000L)
        viewModelScope.launch {
            repository.logDailyQuranPages(
                deltaPages = deltaPages,
                todayKey = todayDateKey,
                yesterdayKey = yesterdayDateKey,
                fardDoneCount = fardDoneCount(todayFardLog.value)
            )
        }
    }

    fun toggleDailyAdhkarMorning() {
        recordFeatureUse(HomeFeatureKey.ADHKAR, throttleMs = 15_000L)
        viewModelScope.launch {
            repository.toggleDailyAdhkarMorning(
                todayKey = todayDateKey,
                yesterdayKey = yesterdayDateKey,
                fardDoneCount = fardDoneCount(todayFardLog.value)
            )
        }
    }

    fun toggleDailyAdhkarEvening() {
        recordFeatureUse(HomeFeatureKey.ADHKAR, throttleMs = 15_000L)
        viewModelScope.launch {
            repository.toggleDailyAdhkarEvening(
                todayKey = todayDateKey,
                yesterdayKey = yesterdayDateKey,
                fardDoneCount = fardDoneCount(todayFardLog.value)
            )
        }
    }

    fun adjustQadaDebt(
        fajrDelta: Int = 0,
        dhuhrDelta: Int = 0,
        asrDelta: Int = 0,
        maghribDelta: Int = 0,
        ishaDelta: Int = 0,
        fastingDelta: Int = 0
    ) {
        val current = qadaDebt.value
        val updated = current.copy(
            fajrMissed = (current.fajrMissed + fajrDelta).coerceAtLeast(0),
            dhuhrMissed = (current.dhuhrMissed + dhuhrDelta).coerceAtLeast(0),
            asrMissed = (current.asrMissed + asrDelta).coerceAtLeast(0),
            maghribMissed = (current.maghribMissed + maghribDelta).coerceAtLeast(0),
            ishaMissed = (current.ishaMissed + ishaDelta).coerceAtLeast(0),
            fastingMissed = (current.fastingMissed + fastingDelta).coerceAtLeast(0)
        )
        viewModelScope.launch { repository.saveQadaDebt(updated) }
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch { repository.updateCity(city) }
    }

    fun updateFromGps(lat: Double, lon: Double, resolvedCityName: String?) {
        val tzHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
        val name = resolvedCityName?.takeIf { it.isNotBlank() } ?: "موقعي الحالي (GPS)"
        viewModelScope.launch {
            repository.updateGpsLocation(name, lat, lon, tzHours)
        }
    }

    fun selectCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { repository.updateCalculationMethod(method) }
    }

    fun setHijriOffset(offset: Int) {
        viewModelScope.launch { repository.updateHijriOffset(offset) }
    }

    fun setAdhanToggle(prayer: PrayerName, enabled: Boolean) {
        viewModelScope.launch { repository.updateAdhanToggle(prayer, enabled) }
    }

    fun selectMuezzin(muezzinId: String) {
        viewModelScope.launch {
            repository.updateMuezzin(muezzinId)
            launch(Dispatchers.IO) {
                AdhanAudioCache.ensureCached(getApplication(), muezzinId)
            }
        }
    }

    fun setQuranFontSize(sp: Float) {
        viewModelScope.launch { repository.updateQuranFontSize(sp) }
    }

    fun setDuaFontSize(sp: Float) {
        viewModelScope.launch { repository.updateDuaFontSize(sp) }
    }

    fun setFontPreset(preset: FontSizePreset) {
        viewModelScope.launch { repository.updateFontPreset(preset) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun setPaletteStyle(style: PaletteStyle) {
        viewModelScope.launch { repository.updatePaletteStyle(style) }
    }

    fun setUiSurfaceStyle(style: UiSurfaceStyle) {
        viewModelScope.launch { repository.updateUiSurfaceStyle(style) }
    }

    fun setBlurQualityMode(mode: com.example.domain.BlurQualityMode) {
        viewModelScope.launch { repository.updateBlurQualityMode(mode) }
    }

    fun setKeepScreenOnWhileReading(enabled: Boolean) {
        viewModelScope.launch { repository.updateKeepScreenOnWhileReading(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateHapticsEnabled(enabled) }
    }

    fun setShowPrayerSeconds(enabled: Boolean) {
        viewModelScope.launch { repository.updateShowPrayerSeconds(enabled) }
    }

    fun resetAppearanceDefaults() {
        viewModelScope.launch { repository.resetAppearanceDefaults() }
    }

    fun completeOnboarding(selectedGoals: Set<com.example.domain.OnboardingFocusGoal> = emptySet()) {
        viewModelScope.launch {
            if (selectedGoals.isNotEmpty()) {
                val nowEpochDay = com.example.domain.SmartHomeRankingEngine.localEpochDay()
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                repository.updateSmartHomeOrderingEnabled(true)
                selectedGoals.forEach { goal ->
                    when (goal) {
                        com.example.domain.OnboardingFocusGoal.QURAN_DAILY -> {
                            repository.recordHomeFeatureUsage(HomeFeatureKey.QURAN.id, nowEpochDay, hour, 4.0)
                            repository.recordHomeFeatureUsage(HomeFeatureKey.KHATMAH.id, nowEpochDay, hour, 2.5)
                        }
                        com.example.domain.OnboardingFocusGoal.DUAS_ZIYARAT -> {
                            repository.recordHomeFeatureUsage(HomeFeatureKey.DUAS.id, nowEpochDay, hour, 4.0)
                            repository.recordHomeFeatureUsage(HomeFeatureKey.AUDIO_STUDIO.id, nowEpochDay, hour, 2.5)
                            if (audioStudioPrefs.value.customPlaylists.isEmpty()) {
                                val starter = com.example.data.seed.RaqeemAudioCatalog.starterPlaylistTemplates.firstOrNull()
                                if (starter != null) {
                                    audioStudioStore.createPlaylistWithTracks(
                                        nameAr = starter.titleAr,
                                        descriptionAr = starter.subtitleAr,
                                        initialTracks = starter.tracks
                                    )
                                }
                            }
                        }
                        com.example.domain.OnboardingFocusGoal.PRAYER_ADHAN -> {
                            repository.recordHomeFeatureUsage(HomeFeatureKey.PRAYER_TIMES.id, nowEpochDay, hour, 4.0)
                            repository.recordHomeFeatureUsage(HomeFeatureKey.FARAIDI.id, nowEpochDay, hour, 2.5)
                            repository.recordHomeFeatureUsage(HomeFeatureKey.QIBLA.id, nowEpochDay, hour, 2.0)
                            repository.updatePreAdhanMinutes(10)
                        }
                        com.example.domain.OnboardingFocusGoal.SENIOR_COMFORT -> {
                            repository.updateFontPreset(FontSizePreset.EXTRA_LARGE)
                            repository.updateKeepScreenOnWhileReading(true)
                            repository.updateHapticsEnabled(true)
                            repository.recordHomeFeatureUsage(HomeFeatureKey.QURAN.id, nowEpochDay, hour, 3.0)
                            repository.recordHomeFeatureUsage(HomeFeatureKey.DUAS.id, nowEpochDay, hour, 3.0)
                            repository.recordHomeFeatureUsage(HomeFeatureKey.TASBEEH.id, nowEpochDay, hour, 2.5)
                        }
                    }
                }
            }
            if (audioState.value.activeKey?.startsWith("onboarding_muezzin_") == true) {
                audioController.stop()
            }
            repository.updateHasCompletedOnboarding(true)
            val current = settings.value
            val timings = PrayerTimeCalculator.calculateForDate(
                Calendar.getInstance(),
                current.latitude,
                current.longitude,
                current.timeZoneOffsetHours,
                current.calculationMethod
            )
            AdhanScheduler.scheduleDailyPrayers(getApplication(), current, timings)
            RaqeemWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun previewOnboardingMuezzin(muezzin: com.example.domain.MuezzinItem) {
        val previewKey = "onboarding_muezzin_${muezzin.id}"
        if (audioState.value.activeKey == previewKey && audioState.value.isPlaying) {
            audioController.stop()
            return
        }
        val track = AudioTrackItem(
            id = previewKey,
            titleAr = muezzin.nameAr,
            artistAr = muezzin.originAr,
            subtitleAr = "معاينة صوت الأذان",
            category = com.example.domain.AudioTrackCategory.ADHAN_MAQAM,
            streamUrl = muezzin.previewStreamUrl,
            artworkRes = com.example.R.drawable.img_hero_sanctuary_1798542810713
        )
        audioController.playTrack(track, listOf(track))
    }

    fun stopOnboardingPreviewAudio() {
        if (audioState.value.activeKey?.startsWith("onboarding_muezzin_") == true) {
            audioController.stop()
        }
    }

    fun replayOnboarding() {
        viewModelScope.launch {
            repository.updateHasCompletedOnboarding(false)
        }
    }

    fun setMushafPaperTheme(themeId: String) {
        viewModelScope.launch { repository.updateMushafPaperTheme(themeId) }
    }

    fun setDuaPaperStyle(styleId: String) {
        viewModelScope.launch { repository.updateDuaPaperStyle(styleId) }
    }

    fun saveActiveTasbeehState(presetId: String, count: Int, zahraStage: Int) {
        viewModelScope.launch { repository.updateActiveTasbeehState(presetId, count, zahraStage) }
    }

    fun saveCustomRakaatPrayersJson(json: String) {
        viewModelScope.launch { repository.updateCustomRakaatPrayersJson(json) }
    }

    fun editPersonalDhikr(entity: PersonalDhikrEntity, titleAr: String, textAr: String, targetCount: Int) {
        viewModelScope.launch {
            repository.savePersonalDhikr(
                entity.copy(
                    titleAr = titleAr.trim(),
                    textAr = textAr.trim(),
                    targetCount = targetCount.coerceIn(1, 10000)
                )
            )
        }
    }

    suspend fun exportBackupJson(): String {
        val json = repository.exportLocalBackupJson(settings.value, audioStudioPrefs.value)
        repository.updateLastBackupTimestamp(System.currentTimeMillis())
        return json
    }

    suspend fun inspectBackupJson(rawJson: String): Result<com.example.data.local.RaqeemBackupSummary> =
        repository.inspectLocalBackupJson(rawJson)

    suspend fun restoreBackupJson(rawJson: String): Result<com.example.data.local.RaqeemBackupSummary> {
        val result = repository.restoreLocalBackupJson(rawJson, audioStudioStore)
        if (result.isSuccess) {
            _homeBlocksOverride.value = null
            RaqeemWidgetUpdater.refreshAll(getApplication())
        }
        return result
    }

    fun setAutoUpdateLocation(enabled: Boolean) {
        viewModelScope.launch { repository.updateAutoUpdateLocation(enabled) }
    }

    fun incrementDailyTasbeeh(delta: Int = 1) {
        recordFeatureUse(HomeFeatureKey.TASBEEH, throttleMs = 20_000L)
        viewModelScope.launch {
            repository.incrementDailyTasbeeh(delta)
            repository.syncDailyWirdStreak(todayDateKey, yesterdayDateKey, fardDoneCount(todayFardLog.value))
        }
    }

    fun resetDailyTasbeeh() {
        viewModelScope.launch { repository.resetDailyTasbeeh() }
    }

    fun addCustomTasbeeh(titleAr: String, phraseAr: String, targetCount: Int) {
        viewModelScope.launch {
            repository.saveCustomTasbeeh(
                CustomTasbeehEntity(
                    titleAr = titleAr.trim(),
                    phraseAr = phraseAr.trim(),
                    targetCount = targetCount.coerceIn(1, 10000)
                )
            )
        }
    }

    fun updateCustomTasbeehCount(entity: CustomTasbeehEntity, newCount: Int) {
        viewModelScope.launch {
            repository.saveCustomTasbeeh(entity.copy(currentCount = newCount))
        }
    }

    fun deleteCustomTasbeeh(id: Int) {
        viewModelScope.launch { repository.deleteCustomTasbeeh(id) }
    }

    fun updateWalkSteps(steps: Int) {
        viewModelScope.launch { repository.updateWalkSteps(steps) }
    }

    fun setBackdropStyle(style: HomeBackdropStyle) {
        viewModelScope.launch { repository.updateBackdropStyle(style) }
    }

    private fun currentBlocks(): List<HomeBlockConfig> =
        _homeBlocksOverride.value ?: settings.value.homeBlocks

    private fun commitHomeBlocks(updated: List<HomeBlockConfig>) {
        _homeBlocksOverride.value = updated
        viewModelScope.launch {
            repository.updateHomeBlocks(updated)
        }
    }

    fun moveHomeBlock(blockId: String, delta: Int) {
        val current = currentBlocks().toMutableList()
        val sheetIndices = current.mapIndexedNotNull { index, cfg ->
            if (cfg.enabled && cfg.id != RaqeemBlockIds.PRAYER_HERO && cfg.id != RaqeemBlockIds.QUICK_ACTIONS) index else null
        }
        val posInSheet = sheetIndices.indexOfFirst { current[it].id == blockId }
        if (posInSheet == -1) return
        val targetPosInSheet = (posInSheet + delta).coerceIn(0, sheetIndices.lastIndex)
        if (posInSheet == targetPosInSheet) return
        val fromIdx = sheetIndices[posInSheet]
        val toIdx = sheetIndices[targetPosInSheet]
        val item = current.removeAt(fromIdx)
        current.add(toIdx, item)
        commitHomeBlocks(current)
    }

    fun cycleHomeBlockSize(blockId: String) {
        val meta = RaqeemBlockCatalog.findBuiltIn(blockId)
        val updated = currentBlocks().map { cfg ->
            if (cfg.id == blockId) {
                var next = cfg.size.nextSize()
                if (meta != null && !meta.supportsCompact && next == BlockSize.COMPACT) {
                    next = BlockSize.STANDARD
                }
                cfg.copy(size = next)
            } else {
                cfg
            }
        }
        commitHomeBlocks(updated)
    }

    fun removeHomeBlock(blockId: String) {
        val updated = currentBlocks().map { cfg ->
            if (cfg.id == blockId) cfg.copy(enabled = false) else cfg
        }
        commitHomeBlocks(updated)
    }

    fun toggleHomeBlock(blockId: String, defaultSize: BlockSize) {
        val current = currentBlocks().toMutableList()
        val idx = current.indexOfFirst { it.id == blockId }
        if (idx >= 0) {
            val existing = current[idx]
            current[idx] = existing.copy(enabled = !existing.enabled)
        } else {
            current.add(HomeBlockConfig(id = blockId, size = defaultSize, enabled = true))
        }
        commitHomeBlocks(current)
    }

    fun moveHomeBlockToTop(blockId: String) {
        val current = currentBlocks().toMutableList()
        val sheetIndices = current.mapIndexedNotNull { index, cfg ->
            if (cfg.enabled && cfg.id != RaqeemBlockIds.PRAYER_HERO && cfg.id != RaqeemBlockIds.QUICK_ACTIONS) index else null
        }
        val posInSheet = sheetIndices.indexOfFirst { current[it].id == blockId }
        if (posInSheet <= 0) return
        val fromIdx = sheetIndices[posInSheet]
        val toIdx = sheetIndices.first()
        val item = current.removeAt(fromIdx)
        current.add(toIdx, item)
        commitHomeBlocks(current)
    }

    fun toggleHomeBlockPinned(blockId: String) {
        val updated = currentBlocks().map { cfg ->
            if (cfg.id == blockId) cfg.copy(pinned = !cfg.pinned) else cfg
        }
        commitHomeBlocks(updated)
    }

    fun restoreHomeBlocksSnapshot(snapshot: List<HomeBlockConfig>) {
        commitHomeBlocks(snapshot)
    }

    fun applyHomeLayoutPreset(preset: HomeLayoutPreset) {
        commitHomeBlocks(preset.buildLayout())
        setSmartHomeOrderingEnabled(preset.enablesSmartOrdering)
    }

    fun setSmartHomeOrderingEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSmartHomeOrderingEnabled(enabled)
        }
    }

    fun dismissSmartHomeSuggestion(blockId: String) {
        viewModelScope.launch {
            repository.dismissSmartHomeSuggestion(blockId)
        }
    }

    fun resetHomeUsageProfile() {
        lastUsageRecordAtMs.clear()
        viewModelScope.launch {
            repository.resetHomeUsageProfile()
        }
    }

    fun recordFeatureUse(
        featureKey: HomeFeatureKey,
        weight: Double = 1.0,
        throttleMs: Long = 10_000L
    ) {
        recordRawFeatureUse(featureKey.id, weight, throttleMs)
    }

    fun recordBlockUse(
        blockId: String,
        weight: Double = 1.0,
        throttleMs: Long = 15_000L
    ) {
        if (blockId.isBlank()) return
        recordRawFeatureUse("block_$blockId", weight, throttleMs)
    }

    fun recordSubRouteVisit(route: SubRoute) {
        val key = when (route) {
            SubRoute.Quran, is SubRoute.SurahReader, is SubRoute.MushafReader -> HomeFeatureKey.QURAN
            SubRoute.PrayerTimes -> HomeFeatureKey.PRAYER_TIMES
            is SubRoute.Duas, is SubRoute.DuaReader -> HomeFeatureKey.DUAS
            SubRoute.Tasbeeh -> HomeFeatureKey.TASBEEH
            is SubRoute.AudioStudio -> HomeFeatureKey.AUDIO_STUDIO
            SubRoute.RakaatCounter -> HomeFeatureKey.RAKAAT
            SubRoute.Calendar -> HomeFeatureKey.CALENDAR
            is SubRoute.Qibla -> HomeFeatureKey.QIBLA
            SubRoute.Faraidi -> HomeFeatureKey.FARAIDI
            SubRoute.Khatmah -> HomeFeatureKey.KHATMAH
            is SubRoute.Adhkar -> HomeFeatureKey.ADHKAR
            SubRoute.MediaGallery -> HomeFeatureKey.MEDIA
            SubRoute.VisitorGuide, SubRoute.HajjPortal -> HomeFeatureKey.VISITOR_GUIDE
            else -> null
        }
        if (key != null) {
            recordFeatureUse(key, weight = 1.0, throttleMs = 8_000L)
        }
    }

    private fun recordRawFeatureUse(featureId: String, weight: Double, throttleMs: Long) {
        val nowMs = System.currentTimeMillis()
        val prevMs = lastUsageRecordAtMs[featureId] ?: 0L
        if (throttleMs > 0L && (nowMs - prevMs) < throttleMs) return
        lastUsageRecordAtMs[featureId] = nowMs
        val cal = Calendar.getInstance()
        val epochDay = SmartHomeRankingEngine.localEpochDay(nowMs)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordHomeFeatureUsage(
                featureId = featureId,
                nowEpochDay = epochDay,
                hourOfDay = hour,
                weight = weight
            )
        }
    }

    fun resetHomeLayout() {
        commitHomeBlocks(RaqeemBlockCatalog.defaultHomeLayout())
    }

    fun createCustomBlock(plugin: CustomBlockPlugin) {
        val updatedPlugins = settings.value.customBlocks.filterNot { it.id == plugin.id } + plugin
        val updatedBlocks = currentBlocks().filterNot { it.id == plugin.id } +
            HomeBlockConfig(id = plugin.id, size = BlockSize.STANDARD, enabled = true)
        _homeBlocksOverride.value = updatedBlocks
        viewModelScope.launch {
            repository.updateCustomBlocks(updatedPlugins)
            repository.updateHomeBlocks(updatedBlocks)
        }
    }

    fun deleteCustomBlock(pluginId: String) {
        val updatedPlugins = settings.value.customBlocks.filterNot { it.id == pluginId }
        val updatedBlocks = currentBlocks().filterNot { it.id == pluginId }
        _homeBlocksOverride.value = updatedBlocks
        viewModelScope.launch {
            repository.updateCustomBlocks(updatedPlugins)
            repository.updateHomeBlocks(updatedBlocks)
        }
    }

    fun incrementCustomBlockCounter(pluginId: String) {
        recordBlockUse(pluginId, throttleMs = 20_000L)
        val updated = settings.value.customBlocks.map { p ->
            if (p.id == pluginId) p.copy(counterValue = p.counterValue + 1) else p
        }
        viewModelScope.launch { repository.updateCustomBlocks(updated) }
    }

    fun resetCustomBlockCounter(pluginId: String) {
        val updated = settings.value.customBlocks.map { p ->
            if (p.id == pluginId) p.copy(counterValue = 0) else p
        }
        viewModelScope.launch { repository.updateCustomBlocks(updated) }
    }

    fun incrementSalawat(delta: Int = 1) {
        recordFeatureUse(HomeFeatureKey.SALAWAT, throttleMs = 20_000L)
        viewModelScope.launch { repository.incrementSalawat(delta) }
    }

    fun resetSalawat() {
        viewModelScope.launch { repository.resetSalawat() }
    }

    fun updateHomeBlockStyle(blockId: String, opacity: Float, tintHex: Long?) {
        val updated = currentBlocks().map { cfg ->
            if (cfg.id == blockId) {
                cfg.copy(opacity = opacity.coerceIn(0.25f, 1.0f), tintHex = tintHex)
            } else {
                cfg
            }
        }
        commitHomeBlocks(updated)
    }

    fun setDesktopWidgetTheme(theme: DesktopWidgetTheme) {
        viewModelScope.launch {
            repository.updateDesktopWidgetTheme(theme)
            RaqeemWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun updateDesktopWidgetStyle(widgetId: String, style: DesktopWidgetStyleConfig) {
        val nextMap = settings.value.desktopWidgetStyles.toMutableMap()
        nextMap[widgetId] = style.copy(opacity = style.opacity.coerceIn(0.25f, 1.0f))
        viewModelScope.launch {
            repository.updateDesktopWidgetStyles(nextMap)
            RaqeemWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun setAudioPlayerSkin(skin: AudioPlayerSkin) {
        viewModelScope.launch {
            audioStudioStore.setPlayerSkin(skin)
            audioStudioStore.setPlayerAppearance(coverStyle = MochyCoverStyle.fromLegacySkin(skin))
        }
    }

    fun setMochyCoverStyle(style: MochyCoverStyle) {
        viewModelScope.launch {
            audioStudioStore.setPlayerSkin(style.toLegacySkin())
            audioStudioStore.setPlayerAppearance(coverStyle = style)
        }
    }

    fun setMochyBackgroundStyle(style: MochyBackgroundStyle) {
        viewModelScope.launch { audioStudioStore.setPlayerAppearance(backgroundStyle = style) }
    }

    fun setMochySeekBarStyle(style: MochySeekBarStyle) {
        viewModelScope.launch { audioStudioStore.setPlayerAppearance(seekBarStyle = style) }
    }

    fun setMochyTransportLayout(layout: MochyTransportLayout) {
        viewModelScope.launch { audioStudioStore.setPlayerAppearance(transportLayout = layout) }
    }

    fun setMochyBottomBarStyle(style: MochyBottomBarStyle) {
        viewModelScope.launch { audioStudioStore.setPlayerAppearance(bottomBarStyle = style) }
    }

    private fun persistEqDebounced() {
        eqPersistJob?.cancel()
        eqPersistJob = viewModelScope.launch(Dispatchers.IO) {
            delay(280L)
            val fx = audioController.fxEngine.state.value
            audioStudioStore.setEqFullSettings(
                preset = fx.preset,
                customBandsDb = fx.bandGainsDb,
                bassStrength = fx.bassStrength,
                reverbEnabled = fx.reverbEnabled,
                reverbPreset = fx.reverbPreset,
                preampDb = fx.preampDb,
                autoPreamp = fx.autoPreamp
            )
            audioStudioStore.setAudioFxSettings(
                loudnessEnabled = fx.loudnessEnabled,
                loudnessBoostDb = fx.loudnessBoostDb,
                loudnessCompression = fx.loudnessCompression,
                spatialEnabled = fx.spatialEnabled,
                spatialMode = fx.spatialMode,
                eightDEnabled = fx.eightDEnabled,
                monoAudio = fx.monoAudio,
                skipSilence = audioController.state.value.skipSilence,
                normalizeAudio = fx.normalizeAudio
            )
        }
    }

    fun selectAudioEqPreset(preset: AudioEqPreset) {
        audioController.fxEngine.applyPreset(preset)
        persistEqDebounced()
    }

    fun setAudioBandGain(bandIndex: Int, gainDb: Float) {
        audioController.fxEngine.setBandGainDb(bandIndex, gainDb)
        persistEqDebounced()
    }

    fun setAudioBassStrength(strength: Int) {
        audioController.fxEngine.setBassStrength(strength)
        persistEqDebounced()
    }

    fun setAudioPreamp(preampDb: Float, autoPreamp: Boolean) {
        audioController.fxEngine.setPreamp(preampDb, autoPreamp)
        persistEqDebounced()
    }

    fun setAudioReverbEnabled(enabled: Boolean) {
        audioController.fxEngine.setReverbEnabled(enabled)
        persistEqDebounced()
    }

    fun setAudioReverbPreset(preset: MochyReverbPreset) {
        audioController.fxEngine.setReverbPreset(preset)
        persistEqDebounced()
    }

    fun setAudioLoudness(enabled: Boolean, boostDb: Float, compression: Float) {
        audioController.fxEngine.setLoudness(enabled, boostDb, compression)
        persistEqDebounced()
    }

    fun setAudioSpatial(enabled: Boolean, mode: MochySpatialMode, mono: Boolean) {
        audioController.fxEngine.setSpatial(enabled, mode, mono)
        persistEqDebounced()
    }

    fun setAudioEightD(enabled: Boolean) {
        audioController.fxEngine.setEightD(enabled)
        persistEqDebounced()
    }

    fun setAudioNormalize(enabled: Boolean) {
        audioController.fxEngine.setNormalizeAudio(enabled)
        persistEqDebounced()
    }

    fun setAudioSkipSilence(enabled: Boolean) {
        audioController.setSkipSilence(enabled)
        persistEqDebounced()
    }

    fun setAudioPlaybackSpeed(speed: Float) {
        audioController.setPlaybackSpeed(speed)
    }

    fun setAudioPitchSemitones(semitones: Float) {
        audioController.setPitchSemitones(semitones)
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.setPitchSettings(
                preservePitch = audioController.state.value.preservePitch,
                pitchSemitones = semitones
            )
        }
    }

    fun setAudioPreservePitch(preserve: Boolean) {
        audioController.setPreservePitch(preserve)
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.setPitchSettings(
                preservePitch = preserve,
                pitchSemitones = audioController.state.value.pitchSemitones
            )
        }
    }

    fun applySlowedReverbPreset() {
        audioController.applyTrackTuning(speed = 0.85f, pitchSemitones = -2.0f, preservePitch = false)
        audioController.fxEngine.setReverbPreset(MochyReverbPreset.DREAMY)
        persistEqDebounced()
    }

    fun saveTrackPlaybackTuning(trackId: String, tuning: TrackPlaybackTuning?) {
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.setTrackTuning(trackId, tuning)
        }
    }

    fun toggleFavoriteAudioTrack(trackId: String) {
        viewModelScope.launch { audioStudioStore.toggleFavorite(trackId) }
    }

    fun toggleFavoriteAudioTrackItem(track: AudioTrackItem) {
        viewModelScope.launch {
            if (track.isOnlineYouTube) {
                audioStudioStore.saveOnlineTrack(track)
            }
            audioStudioStore.toggleFavorite(track.id)
        }
    }

    fun saveOnlineTrackMetadata(track: AudioTrackItem) {
        if (track.isOnlineYouTube) {
            viewModelScope.launch(Dispatchers.IO) { audioStudioStore.saveOnlineTrack(track) }
        }
    }

    fun importLocalAudioTracks(tracks: List<AudioTrackItem>) {
        viewModelScope.launch { audioStudioStore.addLocalTracks(tracks) }
    }

    fun removeLocalAudioTrack(trackId: String) {
        viewModelScope.launch { audioStudioStore.removeLocalTrack(trackId) }
    }

    fun saveAudioSearchQuery(query: String) {
        viewModelScope.launch(Dispatchers.IO) { audioStudioStore.addSearchQuery(query) }
    }

    fun removeAudioSearchQuery(query: String) {
        viewModelScope.launch(Dispatchers.IO) { audioStudioStore.removeSearchQuery(query) }
    }

    fun clearAudioSearchHistory() {
        viewModelScope.launch(Dispatchers.IO) { audioStudioStore.clearSearchHistory() }
    }

    fun clearAudioListeningHistory() {
        viewModelScope.launch(Dispatchers.IO) { audioStudioStore.clearListeningHistory() }
    }

    fun createAudioPlaylist(nameAr: String, descriptionAr: String = "") {
        viewModelScope.launch(Dispatchers.IO) { audioStudioStore.createPlaylist(nameAr, descriptionAr) }
    }

    fun createAudioPlaylistWithTracks(
        nameAr: String,
        descriptionAr: String = "",
        initialTracks: List<AudioTrackItem>
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.createPlaylistWithTracks(nameAr, descriptionAr, initialTracks)
        }
    }

    fun renameAudioPlaylist(playlistId: String, newNameAr: String) {
        viewModelScope.launch(Dispatchers.IO) { audioStudioStore.renamePlaylist(playlistId, newNameAr) }
    }

    fun deleteAudioPlaylist(playlistId: String) {
        viewModelScope.launch(Dispatchers.IO) { audioStudioStore.deletePlaylist(playlistId) }
    }

    fun addTrackToAudioPlaylist(playlistId: String, track: AudioTrackItem) {
        viewModelScope.launch(Dispatchers.IO) {
            if (track.isOnlineYouTube) audioStudioStore.saveOnlineTrack(track)
            audioStudioStore.addTrackToPlaylist(playlistId, track)
        }
    }

    fun removeTrackFromAudioPlaylist(playlistId: String, trackId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun updateAudioPlaylistDetails(playlistId: String, nameAr: String, descriptionAr: String) {
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.updatePlaylistDetails(playlistId, nameAr, descriptionAr)
        }
    }

    fun duplicateAudioPlaylist(playlistId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.duplicatePlaylist(playlistId)
        }
    }

    fun moveTrackInAudioPlaylist(playlistId: String, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.moveTrackInPlaylist(playlistId, fromIndex, toIndex)
        }
    }

    fun addAudioBookmark(trackId: String, trackTitleAr: String, positionMs: Long, noteAr: String) {
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.addAudioBookmark(trackId, trackTitleAr, positionMs, noteAr)
        }
    }

    fun deleteAudioBookmark(bookmarkId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.deleteAudioBookmark(bookmarkId)
        }
    }

    fun setAudioCrossfadeSeconds(seconds: Int) {
        audioController.setCrossfadeSeconds(seconds)
        viewModelScope.launch(Dispatchers.IO) {
            audioStudioStore.setCrossfadeSeconds(seconds)
        }
    }

    fun playAudioTrackWithResume(track: AudioTrackItem, queue: List<AudioTrackItem> = listOf(track)) {
        recordFeatureUse(HomeFeatureKey.AUDIO_STUDIO, weight = 1.2, throttleMs = 20_000L)
        val savedPos = audioStudioPrefs.value.trackResumePositionsMs[track.id] ?: 0L
        audioController.playTrack(track, queue, startPositionMs = savedPos)
    }

    override fun onCleared() {
        super.onCleared()
        eqPersistJob?.cancel()
        // Audio playback is owned by process-scoped RaqeemAudioRuntime + RaqeemMediaService
        // so Quran & Audio Studio continue smoothly in the background when leaving the Activity.
    }
}
