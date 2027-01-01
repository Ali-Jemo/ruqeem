package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.BlurQualityMode
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.CustomBlockPlugin
import com.example.domain.DesktopWidgetStyleConfig
import com.example.domain.DesktopWidgetTheme
import com.example.domain.FontSizePreset
import com.example.domain.HomeBackdropStyle
import com.example.domain.HomeBlockConfig
import com.example.domain.HomeUsageProfile
import com.example.domain.PrayerName
import com.example.domain.QuranReciter
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "raqeem_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class SettingsDataStore(context: Context) {
    private val appContext = context.applicationContext

    // Memoize JSON-backed preference blobs by raw JSON string so rapid counter taps
    // (Tasbeeh, Salawat, Walk Steps) never re-parse JSON or allocate fresh Lists/Maps.
    @Volatile private var cachedBlocksPair: Pair<String?, List<HomeBlockConfig>>? = null
    @Volatile private var cachedCustomPair: Pair<String?, List<CustomBlockPlugin>>? = null
    @Volatile private var cachedWidgetStylesPair: Pair<String?, Map<String, DesktopWidgetStyleConfig>>? = null
    @Volatile private var cachedUsageProfilePair: Pair<String?, HomeUsageProfile>? = null

    private fun decodeBlocksCached(raw: String?): List<HomeBlockConfig> {
        val prev = cachedBlocksPair
        if (prev != null && prev.first == raw) return prev.second
        val parsed = RaqeemBlockCatalog.decodeLayout(raw)
        cachedBlocksPair = raw to parsed
        return parsed
    }

    private fun decodeCustomPluginsCached(raw: String?): List<CustomBlockPlugin> {
        val prev = cachedCustomPair
        if (prev != null && prev.first == raw) return prev.second
        val parsed = RaqeemBlockCatalog.decodeCustomPlugins(raw)
        cachedCustomPair = raw to parsed
        return parsed
    }

    private fun decodeDesktopStylesCached(raw: String?): Map<String, DesktopWidgetStyleConfig> {
        val prev = cachedWidgetStylesPair
        if (prev != null && prev.first == raw) return prev.second
        val parsed = RaqeemBlockCatalog.decodeDesktopStyles(raw)
        cachedWidgetStylesPair = raw to parsed
        return parsed
    }

    private fun decodeUsageProfileCached(raw: String?): HomeUsageProfile {
        val prev = cachedUsageProfilePair
        if (prev != null && prev.first == raw) return prev.second
        val parsed = HomeUsageProfile.decodeJson(raw)
        cachedUsageProfilePair = raw to parsed
        return parsed
    }

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TZ_OFFSET = doublePreferencesKey("tz_offset")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val ADHAN_FAJR = booleanPreferencesKey("adhan_fajr")
        val ADHAN_DHUHR = booleanPreferencesKey("adhan_dhuhr")
        val ADHAN_ASR = booleanPreferencesKey("adhan_asr")
        val ADHAN_MAGHRIB = booleanPreferencesKey("adhan_maghrib")
        val ADHAN_ISHA = booleanPreferencesKey("adhan_isha")
        val MUEZZIN_ID = stringPreferencesKey("muezzin_id")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val QURAN_FONT_SP = floatPreferencesKey("quran_font_sp")
        val DUA_FONT_SP = floatPreferencesKey("dua_font_sp")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PALETTE_STYLE = stringPreferencesKey("palette_style")
        val UI_SURFACE_STYLE = stringPreferencesKey("ui_surface_style")
        val BLUR_QUALITY_MODE = stringPreferencesKey("blur_quality_mode")
        val AUTO_UPDATE_LOC = booleanPreferencesKey("auto_update_location")
        val FATIHA_COUNT = intPreferencesKey("fatiha_participations")
        val DAILY_TASBEEH = intPreferencesKey("daily_tasbeeh")
        val WALK_STEPS = intPreferencesKey("walk_steps")
        val BACKDROP_STYLE = stringPreferencesKey("backdrop_style")
        val HOME_BLOCKS_JSON = stringPreferencesKey("home_blocks_json")
        val CUSTOM_BLOCKS_JSON = stringPreferencesKey("custom_blocks_json")
        val SALAWAT_TOTAL = intPreferencesKey("salawat_total")
        val DESKTOP_WIDGET_THEME = stringPreferencesKey("desktop_widget_theme")
        val DESKTOP_WIDGET_STYLES_JSON = stringPreferencesKey("desktop_widget_styles_json")
        val KEEP_SCREEN_ON_READING = booleanPreferencesKey("keep_screen_on_reading")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SHOW_PRAYER_SECONDS = booleanPreferencesKey("show_prayer_seconds")
        val MUSHAF_PAPER_THEME = stringPreferencesKey("mushaf_paper_theme")
        val DUA_PAPER_STYLE = stringPreferencesKey("dua_paper_style")
        val ACTIVE_TASBEEH_PRESET = stringPreferencesKey("active_tasbeeh_preset")
        val ACTIVE_TASBEEH_COUNT = intPreferencesKey("active_tasbeeh_count")
        val ACTIVE_ZAHRA_STAGE = intPreferencesKey("active_zahra_stage")
        val CUSTOM_RAKAAT_PRAYERS_JSON = stringPreferencesKey("custom_rakaat_prayers_json")
        val PRE_ADHAN_MINUTES = intPreferencesKey("pre_adhan_minutes")
        val DAILY_QURAN_PAGE_GOAL = intPreferencesKey("daily_quran_page_goal")
        val DAILY_WIRD_DATE_KEY = stringPreferencesKey("daily_wird_date_key")
        val DAILY_QURAN_PAGES_READ = intPreferencesKey("daily_quran_pages_read")
        val DAILY_ADHKAR_MORNING_DONE = booleanPreferencesKey("daily_adhkar_morning_done")
        val DAILY_ADHKAR_EVENING_DONE = booleanPreferencesKey("daily_adhkar_evening_done")
        val DAILY_WIRD_STREAK_DAYS = intPreferencesKey("daily_wird_streak_days")
        val BEST_WIRD_STREAK_DAYS = intPreferencesKey("best_wird_streak_days")
        val LAST_WIRD_COMPLETED_DATE_KEY = stringPreferencesKey("last_wird_completed_date_key")
        val SMART_HOME_ORDERING_ENABLED = booleanPreferencesKey("smart_home_ordering_enabled")
        val HOME_USAGE_PROFILE_JSON = stringPreferencesKey("home_usage_profile_json")
        val LAST_BACKUP_AT_MILLIS = longPreferencesKey("last_backup_at_millis")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    val settingsFlow: Flow<UserSettings> = appContext.dataStore.data.map { prefs ->
        UserSettings(
            cityId = prefs[Keys.CITY_ID] ?: "karbala",
            cityNameAr = prefs[Keys.CITY_NAME] ?: "كربلاء المقدسة",
            latitude = prefs[Keys.LATITUDE] ?: 32.6160,
            longitude = prefs[Keys.LONGITUDE] ?: 44.0249,
            timeZoneOffsetHours = prefs[Keys.TZ_OFFSET] ?: 3.0,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD] ?: CalculationMethod.JAFARI.id),
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET] ?: 0,
            adhanFajr = prefs[Keys.ADHAN_FAJR] ?: true,
            adhanDhuhr = prefs[Keys.ADHAN_DHUHR] ?: true,
            adhanAsr = prefs[Keys.ADHAN_ASR] ?: false,
            adhanMaghrib = prefs[Keys.ADHAN_MAGHRIB] ?: true,
            adhanIsha = prefs[Keys.ADHAN_ISHA] ?: false,
            selectedMuezzinId = prefs[Keys.MUEZZIN_ID] ?: "alkafeel",
            selectedReciter = QuranReciter.fromId(prefs[Keys.RECITER_ID] ?: QuranReciter.ABDUL_BASIT.id),
            lastReadSurah = prefs[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_AYAH] ?: 1,
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SP] ?: 24f,
            duaFontSizeSp = prefs[Keys.DUA_FONT_SP] ?: 22f,
            themeMode = runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name) }
                .getOrDefault(ThemeMode.LIGHT),
            paletteStyle = runCatching {
                PaletteStyle.valueOf(prefs[Keys.PALETTE_STYLE] ?: PaletteStyle.EMERALD_ISLAMIC.name)
            }.getOrDefault(PaletteStyle.EMERALD_ISLAMIC),
            uiSurfaceStyle = UiSurfaceStyle.fromId(prefs[Keys.UI_SURFACE_STYLE] ?: UiSurfaceStyle.SOFT_NEUMORPH.id),
            blurQualityMode = BlurQualityMode.fromId(prefs[Keys.BLUR_QUALITY_MODE] ?: BlurQualityMode.AUTO.id),
            autoUpdateLocation = prefs[Keys.AUTO_UPDATE_LOC] ?: true,
            fatihaParticipations = prefs[Keys.FATIHA_COUNT] ?: 0,
            dailyTasbeehTotal = prefs[Keys.DAILY_TASBEEH] ?: 0,
            savedWalkSteps = prefs[Keys.WALK_STEPS] ?: 0,
            backdropStyle = HomeBackdropStyle.fromId(prefs[Keys.BACKDROP_STYLE] ?: HomeBackdropStyle.QUIET_MINIMAL.id),
            homeBlocks = decodeBlocksCached(prefs[Keys.HOME_BLOCKS_JSON]),
            customBlocks = decodeCustomPluginsCached(prefs[Keys.CUSTOM_BLOCKS_JSON]),
            salawatTotal = prefs[Keys.SALAWAT_TOTAL] ?: 0,
            desktopWidgetTheme = DesktopWidgetTheme.fromId(prefs[Keys.DESKTOP_WIDGET_THEME] ?: DesktopWidgetTheme.LIGHT_MARBLE.id),
            desktopWidgetStyles = decodeDesktopStylesCached(prefs[Keys.DESKTOP_WIDGET_STYLES_JSON]),
            keepScreenOnWhileReading = prefs[Keys.KEEP_SCREEN_ON_READING] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            showPrayerSeconds = prefs[Keys.SHOW_PRAYER_SECONDS] ?: true,
            mushafPaperThemeId = prefs[Keys.MUSHAF_PAPER_THEME] ?: "MADINAH_PARCHMENT",
            duaPaperStyleId = prefs[Keys.DUA_PAPER_STYLE] ?: "WARM_CREAM",
            activeTasbeehPresetId = prefs[Keys.ACTIVE_TASBEEH_PRESET] ?: "zahra",
            activeTasbeehCount = prefs[Keys.ACTIVE_TASBEEH_COUNT] ?: 0,
            activeZahraStage = (prefs[Keys.ACTIVE_ZAHRA_STAGE] ?: 0).coerceIn(0, 2),
            customRakaatPrayersJson = prefs[Keys.CUSTOM_RAKAAT_PRAYERS_JSON] ?: "",
            preAdhanMinutes = (prefs[Keys.PRE_ADHAN_MINUTES] ?: 0).coerceIn(0, 30),
            dailyQuranPageGoal = (prefs[Keys.DAILY_QURAN_PAGE_GOAL] ?: 4).coerceIn(1, 30),
            dailyWirdDateKey = prefs[Keys.DAILY_WIRD_DATE_KEY] ?: "",
            dailyQuranPagesRead = (prefs[Keys.DAILY_QURAN_PAGES_READ] ?: 0).coerceAtLeast(0),
            dailyAdhkarMorningDone = prefs[Keys.DAILY_ADHKAR_MORNING_DONE] ?: false,
            dailyAdhkarEveningDone = prefs[Keys.DAILY_ADHKAR_EVENING_DONE] ?: false,
            dailyWirdStreakDays = (prefs[Keys.DAILY_WIRD_STREAK_DAYS] ?: 0).coerceAtLeast(0),
            bestWirdStreakDays = (prefs[Keys.BEST_WIRD_STREAK_DAYS] ?: 0).coerceAtLeast(0),
            lastWirdCompletedDateKey = prefs[Keys.LAST_WIRD_COMPLETED_DATE_KEY] ?: "",
            smartHomeOrderingEnabled = prefs[Keys.SMART_HOME_ORDERING_ENABLED] ?: true,
            homeUsageProfile = decodeUsageProfileCached(prefs[Keys.HOME_USAGE_PROFILE_JSON]),
            lastBackupAtMillis = (prefs[Keys.LAST_BACKUP_AT_MILLIS] ?: 0L).coerceAtLeast(0L),
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false
        )
    }.distinctUntilChanged()

    suspend fun updateCity(city: CityLocation) {
        appContext.dataStore.edit {
            it[Keys.CITY_ID] = city.id
            it[Keys.CITY_NAME] = city.nameAr
            it[Keys.LATITUDE] = city.latitude
            it[Keys.LONGITUDE] = city.longitude
            it[Keys.TZ_OFFSET] = city.timeZoneOffsetHours
        }
    }

    suspend fun updateGpsLocation(nameAr: String, lat: Double, lon: Double, tzOffset: Double) {
        appContext.dataStore.edit {
            it[Keys.CITY_ID] = "gps"
            it[Keys.CITY_NAME] = nameAr
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.TZ_OFFSET] = tzOffset
        }
    }

    suspend fun updateCalculationMethod(method: CalculationMethod) {
        appContext.dataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun updateHijriOffset(offset: Int) {
        appContext.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun updateAdhanToggle(prayer: PrayerName, enabled: Boolean) {
        appContext.dataStore.edit {
            when (prayer) {
                PrayerName.FAJR -> it[Keys.ADHAN_FAJR] = enabled
                PrayerName.DHUHR -> it[Keys.ADHAN_DHUHR] = enabled
                PrayerName.ASR -> it[Keys.ADHAN_ASR] = enabled
                PrayerName.MAGHRIB -> it[Keys.ADHAN_MAGHRIB] = enabled
                PrayerName.ISHA -> it[Keys.ADHAN_ISHA] = enabled
                else -> Unit
            }
        }
    }

    suspend fun updateMuezzin(muezzinId: String) {
        appContext.dataStore.edit { it[Keys.MUEZZIN_ID] = muezzinId }
    }

    suspend fun updateReciter(reciter: QuranReciter) {
        appContext.dataStore.edit { it[Keys.RECITER_ID] = reciter.id }
    }

    suspend fun updateLastRead(surahNumber: Int, ayahNumber: Int) {
        appContext.dataStore.edit {
            it[Keys.LAST_SURAH] = surahNumber
            it[Keys.LAST_AYAH] = ayahNumber
        }
    }

    suspend fun updateQuranFontSize(sp: Float) {
        appContext.dataStore.edit { it[Keys.QURAN_FONT_SP] = sp.coerceIn(18f, 38f) }
    }

    suspend fun updateDuaFontSize(sp: Float) {
        appContext.dataStore.edit { it[Keys.DUA_FONT_SP] = sp.coerceIn(16f, 36f) }
    }

    suspend fun updateFontPreset(preset: FontSizePreset) {
        appContext.dataStore.edit {
            it[Keys.QURAN_FONT_SP] = preset.quranSp
            it[Keys.DUA_FONT_SP] = preset.duaSp
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        appContext.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updatePaletteStyle(style: PaletteStyle) {
        appContext.dataStore.edit { it[Keys.PALETTE_STYLE] = style.name }
    }

    suspend fun updateUiSurfaceStyle(style: UiSurfaceStyle) {
        appContext.dataStore.edit { it[Keys.UI_SURFACE_STYLE] = style.id }
    }

    suspend fun updateBlurQualityMode(mode: BlurQualityMode) {
        appContext.dataStore.edit { it[Keys.BLUR_QUALITY_MODE] = mode.id }
    }

    suspend fun updateKeepScreenOnWhileReading(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.KEEP_SCREEN_ON_READING] = enabled }
    }

    suspend fun updateHapticsEnabled(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun updateShowPrayerSeconds(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.SHOW_PRAYER_SECONDS] = enabled }
    }

    suspend fun resetAppearanceDefaults() {
        appContext.dataStore.edit {
            it[Keys.THEME_MODE] = ThemeMode.LIGHT.name
            it[Keys.PALETTE_STYLE] = PaletteStyle.EMERALD_ISLAMIC.name
            it[Keys.UI_SURFACE_STYLE] = UiSurfaceStyle.SOFT_NEUMORPH.id
            it[Keys.BLUR_QUALITY_MODE] = BlurQualityMode.AUTO.id
            it[Keys.BACKDROP_STYLE] = HomeBackdropStyle.QUIET_MINIMAL.id
            it[Keys.QURAN_FONT_SP] = FontSizePreset.DEFAULT.quranSp
            it[Keys.DUA_FONT_SP] = FontSizePreset.DEFAULT.duaSp
        }
    }

    suspend fun updateAutoUpdateLocation(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.AUTO_UPDATE_LOC] = enabled }
    }

    suspend fun incrementFatihaParticipations() {
        appContext.dataStore.edit {
            val current = it[Keys.FATIHA_COUNT] ?: 0
            it[Keys.FATIHA_COUNT] = current + 1
        }
    }

    suspend fun incrementDailyTasbeeh(delta: Int = 1) {
        appContext.dataStore.edit {
            val current = it[Keys.DAILY_TASBEEH] ?: 0
            it[Keys.DAILY_TASBEEH] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun resetDailyTasbeeh() {
        appContext.dataStore.edit { it[Keys.DAILY_TASBEEH] = 0 }
    }

    suspend fun updateWalkSteps(steps: Int) {
        appContext.dataStore.edit { it[Keys.WALK_STEPS] = steps.coerceAtLeast(0) }
    }

    suspend fun updateBackdropStyle(style: HomeBackdropStyle) {
        appContext.dataStore.edit { it[Keys.BACKDROP_STYLE] = style.id }
    }

    suspend fun updateHomeBlocks(blocks: List<HomeBlockConfig>) {
        appContext.dataStore.edit { it[Keys.HOME_BLOCKS_JSON] = RaqeemBlockCatalog.encodeLayout(blocks) }
    }

    suspend fun updateSmartHomeOrderingEnabled(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.SMART_HOME_ORDERING_ENABLED] = enabled }
    }

    suspend fun recordHomeFeatureUsage(
        featureId: String,
        nowEpochDay: Long,
        hourOfDay: Int,
        weight: Double = 1.0
    ) {
        appContext.dataStore.edit { prefs ->
            val current = decodeUsageProfileCached(prefs[Keys.HOME_USAGE_PROFILE_JSON])
            val next = current.recordUse(
                featureId = featureId,
                nowEpochDay = nowEpochDay,
                hourOfDay = hourOfDay,
                weight = weight
            )
            val encoded = next.encodeJson()
            cachedUsageProfilePair = encoded to next
            prefs[Keys.HOME_USAGE_PROFILE_JSON] = encoded
        }
    }

    suspend fun dismissSmartHomeSuggestion(blockId: String) {
        appContext.dataStore.edit { prefs ->
            val current = decodeUsageProfileCached(prefs[Keys.HOME_USAGE_PROFILE_JSON])
            val next = current.dismissSuggestion(blockId)
            val encoded = next.encodeJson()
            cachedUsageProfilePair = encoded to next
            prefs[Keys.HOME_USAGE_PROFILE_JSON] = encoded
        }
    }

    suspend fun resetHomeUsageProfile() {
        appContext.dataStore.edit { prefs ->
            val encoded = HomeUsageProfile.EMPTY.encodeJson()
            cachedUsageProfilePair = encoded to HomeUsageProfile.EMPTY
            prefs[Keys.HOME_USAGE_PROFILE_JSON] = encoded
        }
    }

    suspend fun updateCustomBlocks(plugins: List<CustomBlockPlugin>) {
        appContext.dataStore.edit { it[Keys.CUSTOM_BLOCKS_JSON] = RaqeemBlockCatalog.encodeCustomPlugins(plugins) }
    }

    suspend fun incrementSalawat(delta: Int = 1) {
        appContext.dataStore.edit {
            val current = it[Keys.SALAWAT_TOTAL] ?: 0
            it[Keys.SALAWAT_TOTAL] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun resetSalawat() {
        appContext.dataStore.edit { it[Keys.SALAWAT_TOTAL] = 0 }
    }

    suspend fun updateDesktopWidgetTheme(theme: DesktopWidgetTheme) {
        appContext.dataStore.edit { it[Keys.DESKTOP_WIDGET_THEME] = theme.id }
    }

    suspend fun updateDesktopWidgetStyles(styles: Map<String, DesktopWidgetStyleConfig>) {
        appContext.dataStore.edit { it[Keys.DESKTOP_WIDGET_STYLES_JSON] = RaqeemBlockCatalog.encodeDesktopStyles(styles) }
    }

    suspend fun updateMushafPaperTheme(themeId: String) {
        appContext.dataStore.edit { it[Keys.MUSHAF_PAPER_THEME] = themeId }
    }

    suspend fun updateDuaPaperStyle(styleId: String) {
        appContext.dataStore.edit { it[Keys.DUA_PAPER_STYLE] = styleId }
    }

    suspend fun updateActiveTasbeehState(presetId: String, count: Int, zahraStage: Int) {
        appContext.dataStore.edit {
            it[Keys.ACTIVE_TASBEEH_PRESET] = presetId
            it[Keys.ACTIVE_TASBEEH_COUNT] = count.coerceAtLeast(0)
            it[Keys.ACTIVE_ZAHRA_STAGE] = zahraStage.coerceIn(0, 2)
        }
    }

    suspend fun updateCustomRakaatPrayersJson(json: String) {
        appContext.dataStore.edit { it[Keys.CUSTOM_RAKAAT_PRAYERS_JSON] = json }
    }

    suspend fun updatePreAdhanMinutes(minutes: Int) {
        appContext.dataStore.edit { it[Keys.PRE_ADHAN_MINUTES] = minutes.coerceIn(0, 30) }
    }

    suspend fun updateDailyQuranPageGoal(goalPages: Int) {
        appContext.dataStore.edit { it[Keys.DAILY_QURAN_PAGE_GOAL] = goalPages.coerceIn(1, 30) }
    }

    private fun evaluateAndUpdateStreakLocked(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        todayKey: String,
        yesterdayKey: String,
        fardDoneCount: Int
    ) {
        val goal = (prefs[Keys.DAILY_QURAN_PAGE_GOAL] ?: 4).coerceIn(1, 30)
        val sameDay = prefs[Keys.DAILY_WIRD_DATE_KEY] == todayKey
        val pages = if (sameDay) (prefs[Keys.DAILY_QURAN_PAGES_READ] ?: 0) else 0
        val morning = sameDay && (prefs[Keys.DAILY_ADHKAR_MORNING_DONE] ?: false)
        val evening = sameDay && (prefs[Keys.DAILY_ADHKAR_EVENING_DONE] ?: false)
        val tasbeeh = (prefs[Keys.DAILY_TASBEEH] ?: 0).coerceAtLeast(0)

        val progress = com.example.domain.DailyWirdProgress(
            fardDoneCount = fardDoneCount,
            quranPagesRead = pages,
            quranPageGoal = goal,
            adhkarMorningDone = morning,
            adhkarEveningDone = evening,
            tasbeehCount = tasbeeh
        )
        if (!progress.isRoutineQualifiedForStreak) return

        val lastCompleted = prefs[Keys.LAST_WIRD_COMPLETED_DATE_KEY] ?: ""
        if (lastCompleted == todayKey) return

        val currentStreak = (prefs[Keys.DAILY_WIRD_STREAK_DAYS] ?: 0).coerceAtLeast(0)
        val nextStreak = if (lastCompleted == yesterdayKey) currentStreak + 1 else 1
        val best = maxOf((prefs[Keys.BEST_WIRD_STREAK_DAYS] ?: 0).coerceAtLeast(0), nextStreak)
        prefs[Keys.DAILY_WIRD_STREAK_DAYS] = nextStreak
        prefs[Keys.BEST_WIRD_STREAK_DAYS] = best
        prefs[Keys.LAST_WIRD_COMPLETED_DATE_KEY] = todayKey
    }

    suspend fun logDailyQuranPages(
        deltaPages: Int,
        todayKey: String,
        yesterdayKey: String,
        fardDoneCount: Int
    ) {
        appContext.dataStore.edit { prefs ->
            val sameDay = prefs[Keys.DAILY_WIRD_DATE_KEY] == todayKey
            if (!sameDay) {
                prefs[Keys.DAILY_WIRD_DATE_KEY] = todayKey
                prefs[Keys.DAILY_QURAN_PAGES_READ] = 0
                prefs[Keys.DAILY_ADHKAR_MORNING_DONE] = false
                prefs[Keys.DAILY_ADHKAR_EVENING_DONE] = false
            }
            val current = prefs[Keys.DAILY_QURAN_PAGES_READ] ?: 0
            prefs[Keys.DAILY_QURAN_PAGES_READ] = (current + deltaPages).coerceIn(0, 604)
            evaluateAndUpdateStreakLocked(prefs, todayKey, yesterdayKey, fardDoneCount)
        }
    }

    suspend fun toggleDailyAdhkarMorning(
        todayKey: String,
        yesterdayKey: String,
        fardDoneCount: Int
    ) {
        appContext.dataStore.edit { prefs ->
            val sameDay = prefs[Keys.DAILY_WIRD_DATE_KEY] == todayKey
            if (!sameDay) {
                prefs[Keys.DAILY_WIRD_DATE_KEY] = todayKey
                prefs[Keys.DAILY_QURAN_PAGES_READ] = 0
                prefs[Keys.DAILY_ADHKAR_MORNING_DONE] = false
                prefs[Keys.DAILY_ADHKAR_EVENING_DONE] = false
            }
            prefs[Keys.DAILY_ADHKAR_MORNING_DONE] = !(prefs[Keys.DAILY_ADHKAR_MORNING_DONE] ?: false)
            evaluateAndUpdateStreakLocked(prefs, todayKey, yesterdayKey, fardDoneCount)
        }
    }

    suspend fun toggleDailyAdhkarEvening(
        todayKey: String,
        yesterdayKey: String,
        fardDoneCount: Int
    ) {
        appContext.dataStore.edit { prefs ->
            val sameDay = prefs[Keys.DAILY_WIRD_DATE_KEY] == todayKey
            if (!sameDay) {
                prefs[Keys.DAILY_WIRD_DATE_KEY] = todayKey
                prefs[Keys.DAILY_QURAN_PAGES_READ] = 0
                prefs[Keys.DAILY_ADHKAR_MORNING_DONE] = false
                prefs[Keys.DAILY_ADHKAR_EVENING_DONE] = false
            }
            prefs[Keys.DAILY_ADHKAR_EVENING_DONE] = !(prefs[Keys.DAILY_ADHKAR_EVENING_DONE] ?: false)
            evaluateAndUpdateStreakLocked(prefs, todayKey, yesterdayKey, fardDoneCount)
        }
    }

    suspend fun syncDailyWirdStreak(
        todayKey: String,
        yesterdayKey: String,
        fardDoneCount: Int
    ) {
        appContext.dataStore.edit { prefs ->
            evaluateAndUpdateStreakLocked(prefs, todayKey, yesterdayKey, fardDoneCount)
        }
    }

    suspend fun updateLastBackupTimestamp(millis: Long) {
        appContext.dataStore.edit { it[Keys.LAST_BACKUP_AT_MILLIS] = millis.coerceAtLeast(0L) }
    }

    suspend fun updateHasCompletedOnboarding(completed: Boolean) {
        appContext.dataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun restoreFromSettings(s: UserSettings) {
        appContext.dataStore.edit {
            it[Keys.CITY_ID] = s.cityId
            it[Keys.CITY_NAME] = s.cityNameAr
            it[Keys.LATITUDE] = s.latitude
            it[Keys.LONGITUDE] = s.longitude
            it[Keys.TZ_OFFSET] = s.timeZoneOffsetHours
            it[Keys.CALC_METHOD] = s.calculationMethod.id
            it[Keys.HIJRI_OFFSET] = s.hijriOffsetDays.coerceIn(-3, 3)
            it[Keys.ADHAN_FAJR] = s.adhanFajr
            it[Keys.ADHAN_DHUHR] = s.adhanDhuhr
            it[Keys.ADHAN_ASR] = s.adhanAsr
            it[Keys.ADHAN_MAGHRIB] = s.adhanMaghrib
            it[Keys.ADHAN_ISHA] = s.adhanIsha
            it[Keys.MUEZZIN_ID] = s.selectedMuezzinId
            it[Keys.RECITER_ID] = s.selectedReciter.id
            it[Keys.LAST_SURAH] = s.lastReadSurah.coerceIn(1, 114)
            it[Keys.LAST_AYAH] = s.lastReadAyah.coerceAtLeast(1)
            it[Keys.QURAN_FONT_SP] = s.quranFontSizeSp.coerceIn(18f, 38f)
            it[Keys.DUA_FONT_SP] = s.duaFontSizeSp.coerceIn(16f, 36f)
            it[Keys.THEME_MODE] = s.themeMode.name
            it[Keys.PALETTE_STYLE] = s.paletteStyle.name
            it[Keys.UI_SURFACE_STYLE] = s.uiSurfaceStyle.id
            it[Keys.BLUR_QUALITY_MODE] = s.blurQualityMode.id
            it[Keys.AUTO_UPDATE_LOC] = s.autoUpdateLocation
            it[Keys.FATIHA_COUNT] = s.fatihaParticipations.coerceAtLeast(0)
            it[Keys.DAILY_TASBEEH] = s.dailyTasbeehTotal.coerceAtLeast(0)
            it[Keys.WALK_STEPS] = s.savedWalkSteps.coerceAtLeast(0)
            it[Keys.BACKDROP_STYLE] = s.backdropStyle.id
            it[Keys.HOME_BLOCKS_JSON] = RaqeemBlockCatalog.encodeLayout(s.homeBlocks)
            it[Keys.CUSTOM_BLOCKS_JSON] = RaqeemBlockCatalog.encodeCustomPlugins(s.customBlocks)
            it[Keys.SALAWAT_TOTAL] = s.salawatTotal.coerceAtLeast(0)
            it[Keys.DESKTOP_WIDGET_THEME] = s.desktopWidgetTheme.id
            it[Keys.DESKTOP_WIDGET_STYLES_JSON] = RaqeemBlockCatalog.encodeDesktopStyles(s.desktopWidgetStyles)
            it[Keys.KEEP_SCREEN_ON_READING] = s.keepScreenOnWhileReading
            it[Keys.HAPTICS_ENABLED] = s.hapticsEnabled
            it[Keys.SHOW_PRAYER_SECONDS] = s.showPrayerSeconds
            it[Keys.MUSHAF_PAPER_THEME] = s.mushafPaperThemeId
            it[Keys.DUA_PAPER_STYLE] = s.duaPaperStyleId
            it[Keys.ACTIVE_TASBEEH_PRESET] = s.activeTasbeehPresetId
            it[Keys.ACTIVE_TASBEEH_COUNT] = s.activeTasbeehCount.coerceAtLeast(0)
            it[Keys.ACTIVE_ZAHRA_STAGE] = s.activeZahraStage.coerceIn(0, 2)
            it[Keys.CUSTOM_RAKAAT_PRAYERS_JSON] = s.customRakaatPrayersJson
            it[Keys.PRE_ADHAN_MINUTES] = s.preAdhanMinutes.coerceIn(0, 30)
            it[Keys.DAILY_QURAN_PAGE_GOAL] = s.dailyQuranPageGoal.coerceIn(1, 30)
            it[Keys.DAILY_WIRD_DATE_KEY] = s.dailyWirdDateKey
            it[Keys.DAILY_QURAN_PAGES_READ] = s.dailyQuranPagesRead.coerceAtLeast(0)
            it[Keys.DAILY_ADHKAR_MORNING_DONE] = s.dailyAdhkarMorningDone
            it[Keys.DAILY_ADHKAR_EVENING_DONE] = s.dailyAdhkarEveningDone
            it[Keys.DAILY_WIRD_STREAK_DAYS] = s.dailyWirdStreakDays.coerceAtLeast(0)
            it[Keys.BEST_WIRD_STREAK_DAYS] = s.bestWirdStreakDays.coerceAtLeast(0)
            it[Keys.LAST_WIRD_COMPLETED_DATE_KEY] = s.lastWirdCompletedDateKey
            it[Keys.SMART_HOME_ORDERING_ENABLED] = s.smartHomeOrderingEnabled
            it[Keys.HOME_USAGE_PROFILE_JSON] = s.homeUsageProfile.encodeJson()
            if (s.lastBackupAtMillis > 0L) {
                it[Keys.LAST_BACKUP_AT_MILLIS] = s.lastBackupAtMillis
            }
            it[Keys.HAS_COMPLETED_ONBOARDING] = true
        }
    }
}
