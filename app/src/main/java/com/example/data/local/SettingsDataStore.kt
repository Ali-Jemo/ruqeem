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
            showPrayerSeconds = prefs[Keys.SHOW_PRAYER_SECONDS] ?: true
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
}
