package com.example.data

import com.example.data.local.CachedAyahEntity
import com.example.data.local.CustomTasbeehEntity
import com.example.data.local.DailyFardLogEntity
import com.example.data.local.FavoriteDhikrEntity
import com.example.data.local.FavoriteDuaEntity
import com.example.data.local.KhatmahJuzEntity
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
    aladhanApiProvider: () -> AladhanApiService = { AladhanApiService.create() }
) {
    private val quranApi: QuranApiService by lazy(quranApiProvider)
    private val aladhanApi: AladhanApiService by lazy(aladhanApiProvider)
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

    suspend fun loadSurahAyahs(surahNumber: Int, reciter: QuranReciter): Result<List<AyahItem>> =
        withContext(Dispatchers.IO) {
            val remoteResult = runCatching {
                val response = quranApi.getSurahWithTafsirAndAudio(surahNumber, reciter.apiEdition)
                val editions = response.data
                val uthmani = editions.getOrNull(0)?.ayahs.orEmpty()
                val tafsir = editions.getOrNull(1)?.ayahs.orEmpty()
                val audio = editions.getOrNull(2)?.ayahs.orEmpty()
                if (uthmani.isEmpty()) error("Empty surah response")

                val items = uthmani.mapIndexed { idx, ayahDto ->
                    val apiAudio = audio.getOrNull(idx)?.audio?.takeIf { it.isNotBlank() }
                    AyahItem(
                        surahNumber = surahNumber,
                        numberInSurah = ayahDto.numberInSurah,
                        textAr = ayahDto.text,
                        tafsirAr = tafsir.getOrNull(idx)?.text ?: "التفسير غير متوفر لهذه الآية حالياً.",
                        audioUrl = apiAudio ?: reciter.everyAyahUrl(surahNumber, ayahDto.numberInSurah)
                    )
                }
                dao.insertAyahs(
                    items.map {
                        CachedAyahEntity(
                            surahNumber = it.surahNumber,
                            numberInSurah = it.numberInSurah,
                            textAr = it.textAr,
                            tafsirAr = it.tafsirAr
                        )
                    }
                )
                items
            }
            if (remoteResult.isSuccess) return@withContext remoteResult

            val cached = dao.getAyahsForSurah(surahNumber)
            if (cached.isNotEmpty()) {
                return@withContext Result.success(
                    cached.map {
                        AyahItem(
                            surahNumber = it.surahNumber,
                            numberInSurah = it.numberInSurah,
                            textAr = it.textAr,
                            tafsirAr = it.tafsirAr,
                            audioUrl = reciter.everyAyahUrl(it.surahNumber, it.numberInSurah)
                        )
                    }
                )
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

    suspend fun clearCachedSurahs() = dao.clearCachedAyahs()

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
    suspend fun updateAutoUpdateLocation(enabled: Boolean) = settingsStore.updateAutoUpdateLocation(enabled)
    suspend fun incrementFatihaParticipations() = settingsStore.incrementFatihaParticipations()
    suspend fun incrementDailyTasbeeh(delta: Int = 1) = settingsStore.incrementDailyTasbeeh(delta)
    suspend fun resetDailyTasbeeh() = settingsStore.resetDailyTasbeeh()
    suspend fun updateWalkSteps(steps: Int) = settingsStore.updateWalkSteps(steps)
    suspend fun updateBackdropStyle(style: HomeBackdropStyle) = settingsStore.updateBackdropStyle(style)
    suspend fun updateHomeBlocks(blocks: List<HomeBlockConfig>) = settingsStore.updateHomeBlocks(blocks)
    suspend fun updateCustomBlocks(plugins: List<CustomBlockPlugin>) = settingsStore.updateCustomBlocks(plugins)
    suspend fun incrementSalawat(delta: Int = 1) = settingsStore.incrementSalawat(delta)
    suspend fun resetSalawat() = settingsStore.resetSalawat()
    suspend fun updateDesktopWidgetTheme(theme: DesktopWidgetTheme) = settingsStore.updateDesktopWidgetTheme(theme)
    suspend fun updateDesktopWidgetStyles(styles: Map<String, DesktopWidgetStyleConfig>) =
        settingsStore.updateDesktopWidgetStyles(styles)
}
