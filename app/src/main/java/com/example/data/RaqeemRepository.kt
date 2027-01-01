package com.example.data

import android.content.Context
import android.util.LruCache
import com.example.data.local.CachedAyahEntity
import com.example.data.local.CustomTasbeehEntity
import com.example.data.local.DailyFardLogEntity
import com.example.data.local.FavoriteDhikrEntity
import com.example.data.local.FavoriteDuaEntity
import com.example.data.local.KhatmahJuzEntity
import com.example.data.local.OfflineQuranStore
import com.example.data.local.PersonalDhikrEntity
import com.example.data.local.QadaDebtEntity
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.RaqeemDao
import com.example.data.local.SettingsDataStore
import com.example.data.remote.AladhanApiService
import com.example.data.remote.AladhanVerificationResult
import com.example.data.remote.QuranApiService
import com.example.data.seed.QuranCatalog
import com.example.domain.AyahItem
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
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

class RaqeemRepository(
    private val dao: RaqeemDao,
    private val settingsStore: SettingsDataStore,
    quranApiProvider: () -> QuranApiService = { QuranApiService.create() },
    aladhanApiProvider: () -> AladhanApiService = { AladhanApiService.create() },
    private val offlineContext: Context? = null,
    private val database: com.example.data.local.RaqeemDatabase? = null
) {
    private val quranApi: QuranApiService by lazy(quranApiProvider)
    private val aladhanApi: AladhanApiService by lazy(aladhanApiProvider)

    // Hot in-memory LRU cache for recently opened Surahs (<1ms reopen & instant reciter switch).
    private val surahMemoryCache = LruCache<Int, List<CachedAyahEntity>>(16)

    val settingsFlow: Flow<UserSettings> = settingsStore.settingsFlow
    val bookmarksFlow: Flow<List<QuranBookmarkEntity>> = dao.observeBookmarks()
    val favoriteDuaIdsFlow: Flow<List<String>> = dao.observeFavoriteDuaIds()
    val favoriteDhikrIdsFlow: Flow<List<String>> = dao.observeFavoriteDhikrIds()
    val customTasbeehFlow: Flow<List<CustomTasbeehEntity>> = dao.observeCustomTasbeeh()
    val khatmahJuzFlow: Flow<List<KhatmahJuzEntity>> = dao.observeKhatmahJuz()
    val personalAdhkarFlow: Flow<List<PersonalDhikrEntity>> = dao.observePersonalAdhkar()
    val qadaDebtFlow: Flow<QadaDebtEntity?> = dao.observeQadaDebt()
    val cachedSurahCountFlow: Flow<Int> = dao.observeCachedSurahCount()

    fun observeDailyFard(dateKey: String): Flow<DailyFardLogEntity?> = dao.observeDailyFard(dateKey)
    fun observeRecentDailyFard(limit: Int = 14): Flow<List<DailyFardLogEntity>> = dao.observeRecentDailyFard(limit)

    private fun mapCachedToAyahItems(
        cached: List<CachedAyahEntity>,
        reciter: QuranReciter
    ): List<AyahItem> = cached.map {
        AyahItem(
            surahNumber = it.surahNumber,
            numberInSurah = it.numberInSurah,
            textAr = it.textAr,
            tafsirAr = it.tafsirAr,
            audioUrl = reciter.everyAyahUrl(it.surahNumber, it.numberInSurah)
        )
    }

    /**
     * Silently warms a cached Surah from Room SQLite into RAM so opening it is instantaneous.
     */
    suspend fun prewarmSurah(surahNumber: Int) = withContext(Dispatchers.IO) {
        if (surahMemoryCache.get(surahNumber) != null) return@withContext
        val cached = runCatching { dao.getAyahsForSurah(surahNumber) }.getOrNull()
        if (!cached.isNullOrEmpty()) {
            surahMemoryCache.put(surahNumber, cached)
        }
    }

    /**
     * Cache-first + 100% Offline-Complete Surah loader:
     * 1. Hot in-memory LRU cache (<1ms)
     * 2. Local Room SQLite cache (~5ms)
     * 3. Complete 114-Surah Offline Quran + Al-Muyassar Tafsir store (zero network, instant offline)
     * 4. Remote AlQuran.cloud API (used on explicit forceReload or when offlineContext is absent)
     * 5. Offline bundled Surahs fallback
     */
    suspend fun loadSurahAyahs(
        surahNumber: Int,
        reciter: QuranReciter,
        forceReload: Boolean = false
    ): Result<List<AyahItem>> =
        withContext(Dispatchers.IO) {
            if (!forceReload) {
                surahMemoryCache.get(surahNumber)?.takeIf { it.isNotEmpty() }?.let { mem ->
                    return@withContext Result.success(mapCachedToAyahItems(mem, reciter))
                }
                val localCached = dao.getAyahsForSurah(surahNumber)
                if (localCached.isNotEmpty()) {
                    surahMemoryCache.put(surahNumber, localCached)
                    return@withContext Result.success(mapCachedToAyahItems(localCached, reciter))
                }
                val offlineAyahs = offlineContext?.let {
                    OfflineQuranStore.getSurahAyahs(it, surahNumber, reciter)
                }.orEmpty()
                if (offlineAyahs.isNotEmpty()) {
                    val entities = offlineAyahs.map { a ->
                        CachedAyahEntity(
                            surahNumber = a.surahNumber,
                            numberInSurah = a.numberInSurah,
                            textAr = a.textAr,
                            tafsirAr = a.tafsirAr
                        )
                    }
                    surahMemoryCache.put(surahNumber, entities)
                    return@withContext Result.success(offlineAyahs)
                }
            }

            val remoteResult = runCatching {
                val response = quranApi.getSurahWithTafsirAndAudio(surahNumber, reciter.apiEdition)
                val editions = response.data
                val uthmani = editions.getOrNull(0)?.ayahs.orEmpty()
                val tafsir = editions.getOrNull(1)?.ayahs.orEmpty()
                val audio = editions.getOrNull(2)?.ayahs.orEmpty()
                if (uthmani.isEmpty()) error("Empty surah response")

                val entities = ArrayList<CachedAyahEntity>(uthmani.size)
                val items = ArrayList<AyahItem>(uthmani.size)
                uthmani.forEachIndexed { idx, ayahDto ->
                    val tafsirText = tafsir.getOrNull(idx)?.text ?: "التفسير غير متوفر لهذه الآية حالياً."
                    val apiAudio = audio.getOrNull(idx)?.audio?.takeIf { it.isNotBlank() }
                    entities.add(
                        CachedAyahEntity(
                            surahNumber = surahNumber,
                            numberInSurah = ayahDto.numberInSurah,
                            textAr = ayahDto.text,
                            tafsirAr = tafsirText
                        )
                    )
                    items.add(
                        AyahItem(
                            surahNumber = surahNumber,
                            numberInSurah = ayahDto.numberInSurah,
                            textAr = ayahDto.text,
                            tafsirAr = tafsirText,
                            audioUrl = apiAudio ?: reciter.everyAyahUrl(surahNumber, ayahDto.numberInSurah)
                        )
                    )
                }
                dao.insertAyahs(entities)
                surahMemoryCache.put(surahNumber, entities)
                items
            }
            if (remoteResult.isSuccess) return@withContext remoteResult

            // Fallback to local cache if forceReload failed due to offline state
            surahMemoryCache.get(surahNumber)?.takeIf { it.isNotEmpty() }?.let { mem ->
                return@withContext Result.success(mapCachedToAyahItems(mem, reciter))
            }
            val cached = dao.getAyahsForSurah(surahNumber)
            if (cached.isNotEmpty()) {
                surahMemoryCache.put(surahNumber, cached)
                return@withContext Result.success(mapCachedToAyahItems(cached, reciter))
            }

            val offlineFallback = offlineContext?.let {
                OfflineQuranStore.getSurahAyahs(it, surahNumber, reciter)
            }.orEmpty()
            if (offlineFallback.isNotEmpty()) {
                return@withContext Result.success(offlineFallback)
            }

            val bundled = QuranCatalog.bundledSurahs[surahNumber]
            if (bundled != null) {
                return@withContext Result.success(
                    bundled.map { ayah ->
                        ayah.copy(
                            audioUrl = ayah.audioUrl ?: reciter.everyAyahUrl(ayah.surahNumber, ayah.numberInSurah)
                        )
                    }
                )
            }

            Result.failure(
                remoteResult.exceptionOrNull()
                    ?: Exception("تعذر تحميل السورة. يرجى التحقق من اتصال الإنترنت ثم المحاولة مجدداً.")
            )
        }

    suspend fun verifyTimingsOnline(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod
    ): Result<AladhanVerificationResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cal = Calendar.getInstance()
            val dateStr = String.format(
                Locale.US,
                "%02d-%02d-%04d",
                cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.YEAR)
            )
            val response = aladhanApi.getTimings(
                dateDdMmYyyy = dateStr,
                latitude = latitude,
                longitude = longitude,
                method = AladhanApiService.aladhanMethodId(method)
            )
            val timings = response.data?.timings ?: error("لم يتم العثور على المواقيت")
            val hijri = response.data.date?.hijri
            val hijriText = listOfNotNull(
                hijri?.day,
                hijri?.month?.ar,
                hijri?.year?.let { "$it هـ" }
            ).joinToString(" ").ifBlank { "متطابق مع التقويم" }

            fun cleanTime(raw: String?): String =
                raw?.substringBefore(" ")?.trim().orEmpty().ifBlank { "--:--" }

            AladhanVerificationResult(
                fajr = cleanTime(timings.Fajr),
                sunrise = cleanTime(timings.Sunrise),
                dhuhr = cleanTime(timings.Dhuhr),
                asr = cleanTime(timings.Asr),
                maghrib = cleanTime(timings.Maghrib),
                isha = cleanTime(timings.Isha),
                hijriLabelAr = hijriText
            )
        }
    }

    suspend fun clearCachedSurahs() {
        surahMemoryCache.evictAll()
        dao.clearCachedAyahs()
    }

    suspend fun addBookmark(surahNumber: Int, surahNameAr: String, ayahNumber: Int, preview: String) {
        dao.insertBookmark(
            QuranBookmarkEntity(
                surahNumber = surahNumber,
                surahNameAr = surahNameAr,
                ayahNumber = ayahNumber,
                ayahPreview = preview.take(90)
            )
        )
    }

    suspend fun deleteBookmark(id: Int) = dao.deleteBookmark(id)

    suspend fun toggleFavoriteDua(duaId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) dao.removeFavoriteDua(duaId) else dao.addFavoriteDua(FavoriteDuaEntity(duaId = duaId))
    }

    suspend fun toggleFavoriteDhikr(dhikrId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) dao.removeFavoriteDhikr(dhikrId) else dao.addFavoriteDhikr(FavoriteDhikrEntity(dhikrId = dhikrId))
    }

    suspend fun saveCustomTasbeeh(entity: CustomTasbeehEntity) = dao.upsertCustomTasbeeh(entity)
    suspend fun deleteCustomTasbeeh(id: Int) = dao.deleteCustomTasbeeh(id)

    suspend fun setKhatmahJuzCompleted(juzNumber: Int, completed: Boolean) =
        dao.upsertKhatmahJuz(KhatmahJuzEntity(juzNumber = juzNumber, isCompleted = completed))

    suspend fun resetKhatmah() = dao.clearKhatmahProgress()

    suspend fun savePersonalDhikr(entity: PersonalDhikrEntity) = dao.upsertPersonalDhikr(entity)
    suspend fun deletePersonalDhikr(id: Int) = dao.deletePersonalDhikr(id)

    suspend fun saveDailyFard(entity: DailyFardLogEntity) = dao.upsertDailyFard(entity)
    suspend fun saveQadaDebt(entity: QadaDebtEntity) = dao.upsertQadaDebt(entity)

    suspend fun updateCity(city: CityLocation) = settingsStore.updateCity(city)
    suspend fun updateGpsLocation(nameAr: String, lat: Double, lon: Double, tzOffset: Double) =
        settingsStore.updateGpsLocation(nameAr, lat, lon, tzOffset)
    suspend fun updateCalculationMethod(method: CalculationMethod) = settingsStore.updateCalculationMethod(method)
    suspend fun updateHijriOffset(offset: Int) = settingsStore.updateHijriOffset(offset)
    suspend fun updateAdhanToggle(prayer: PrayerName, enabled: Boolean) = settingsStore.updateAdhanToggle(prayer, enabled)
    suspend fun updateMuezzin(muezzinId: String) = settingsStore.updateMuezzin(muezzinId)
    suspend fun updateReciter(reciter: QuranReciter) = settingsStore.updateReciter(reciter)
    suspend fun updateLastRead(surah: Int, ayah: Int) = settingsStore.updateLastRead(surah, ayah)
    suspend fun updateQuranFontSize(sp: Float) = settingsStore.updateQuranFontSize(sp)
    suspend fun updateDuaFontSize(sp: Float) = settingsStore.updateDuaFontSize(sp)
    suspend fun updateFontPreset(preset: FontSizePreset) = settingsStore.updateFontPreset(preset)
    suspend fun updateThemeMode(mode: ThemeMode) = settingsStore.updateThemeMode(mode)
    suspend fun updatePaletteStyle(style: PaletteStyle) = settingsStore.updatePaletteStyle(style)
    suspend fun updateUiSurfaceStyle(style: UiSurfaceStyle) = settingsStore.updateUiSurfaceStyle(style)
    suspend fun updateBlurQualityMode(mode: com.example.domain.BlurQualityMode) = settingsStore.updateBlurQualityMode(mode)
    suspend fun updateAutoUpdateLocation(enabled: Boolean) = settingsStore.updateAutoUpdateLocation(enabled)
    suspend fun incrementFatihaParticipations() = settingsStore.incrementFatihaParticipations()
    suspend fun incrementDailyTasbeeh(delta: Int = 1) = settingsStore.incrementDailyTasbeeh(delta)
    suspend fun resetDailyTasbeeh() = settingsStore.resetDailyTasbeeh()
    suspend fun updateWalkSteps(steps: Int) = settingsStore.updateWalkSteps(steps)
    suspend fun updateBackdropStyle(style: HomeBackdropStyle) = settingsStore.updateBackdropStyle(style)
    suspend fun updateHomeBlocks(blocks: List<HomeBlockConfig>) = settingsStore.updateHomeBlocks(blocks)
    suspend fun updateSmartHomeOrderingEnabled(enabled: Boolean) = settingsStore.updateSmartHomeOrderingEnabled(enabled)
    suspend fun recordHomeFeatureUsage(featureId: String, nowEpochDay: Long, hourOfDay: Int, weight: Double = 1.0) =
        settingsStore.recordHomeFeatureUsage(featureId, nowEpochDay, hourOfDay, weight)
    suspend fun dismissSmartHomeSuggestion(blockId: String) = settingsStore.dismissSmartHomeSuggestion(blockId)
    suspend fun resetHomeUsageProfile() = settingsStore.resetHomeUsageProfile()
    suspend fun updateCustomBlocks(plugins: List<CustomBlockPlugin>) = settingsStore.updateCustomBlocks(plugins)
    suspend fun incrementSalawat(delta: Int = 1) = settingsStore.incrementSalawat(delta)
    suspend fun resetSalawat() = settingsStore.resetSalawat()
    suspend fun updateDesktopWidgetTheme(theme: DesktopWidgetTheme) = settingsStore.updateDesktopWidgetTheme(theme)
    suspend fun updateDesktopWidgetStyles(styles: Map<String, DesktopWidgetStyleConfig>) =
        settingsStore.updateDesktopWidgetStyles(styles)
    suspend fun updateKeepScreenOnWhileReading(enabled: Boolean) =
        settingsStore.updateKeepScreenOnWhileReading(enabled)
    suspend fun updateHapticsEnabled(enabled: Boolean) =
        settingsStore.updateHapticsEnabled(enabled)
    suspend fun updateShowPrayerSeconds(enabled: Boolean) =
        settingsStore.updateShowPrayerSeconds(enabled)
    suspend fun resetAppearanceDefaults() = settingsStore.resetAppearanceDefaults()
    suspend fun updateMushafPaperTheme(themeId: String) = settingsStore.updateMushafPaperTheme(themeId)
    suspend fun updateDuaPaperStyle(styleId: String) = settingsStore.updateDuaPaperStyle(styleId)
    suspend fun updateActiveTasbeehState(presetId: String, count: Int, zahraStage: Int) =
        settingsStore.updateActiveTasbeehState(presetId, count, zahraStage)
    suspend fun updateCustomRakaatPrayersJson(json: String) =
        settingsStore.updateCustomRakaatPrayersJson(json)
    suspend fun updatePreAdhanMinutes(minutes: Int) =
        settingsStore.updatePreAdhanMinutes(minutes)
    suspend fun updateDailyQuranPageGoal(goalPages: Int) =
        settingsStore.updateDailyQuranPageGoal(goalPages)
    suspend fun logDailyQuranPages(deltaPages: Int, todayKey: String, yesterdayKey: String, fardDoneCount: Int) =
        settingsStore.logDailyQuranPages(deltaPages, todayKey, yesterdayKey, fardDoneCount)
    suspend fun toggleDailyAdhkarMorning(todayKey: String, yesterdayKey: String, fardDoneCount: Int) =
        settingsStore.toggleDailyAdhkarMorning(todayKey, yesterdayKey, fardDoneCount)
    suspend fun toggleDailyAdhkarEvening(todayKey: String, yesterdayKey: String, fardDoneCount: Int) =
        settingsStore.toggleDailyAdhkarEvening(todayKey, yesterdayKey, fardDoneCount)
    suspend fun syncDailyWirdStreak(todayKey: String, yesterdayKey: String, fardDoneCount: Int) =
        settingsStore.syncDailyWirdStreak(todayKey, yesterdayKey, fardDoneCount)

    suspend fun updateLastBackupTimestamp(millis: Long) =
        settingsStore.updateLastBackupTimestamp(millis)

    suspend fun updateHasCompletedOnboarding(completed: Boolean) =
        settingsStore.updateHasCompletedOnboarding(completed)

    suspend fun exportLocalBackupJson(
        settings: UserSettings,
        audioPrefs: com.example.domain.AudioStudioPreferences
    ): String = com.example.data.local.RaqeemBackupManager.exportBackupJson(
        settings = settings,
        dao = dao,
        audioPrefs = audioPrefs
    )

    suspend fun inspectLocalBackupJson(rawJson: String): Result<com.example.data.local.RaqeemBackupSummary> =
        com.example.data.local.RaqeemBackupManager.inspectBackupJson(rawJson)

    suspend fun restoreLocalBackupJson(
        rawJson: String,
        audioStore: com.example.data.local.AudioStudioStore
    ): Result<com.example.data.local.RaqeemBackupSummary> =
        com.example.data.local.RaqeemBackupManager.restoreBackupJson(
            rawJson = rawJson,
            settingsStore = settingsStore,
            dao = dao,
            audioStore = audioStore,
            database = database
        )
}
