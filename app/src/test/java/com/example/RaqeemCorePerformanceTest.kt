package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.RaqeemRepository
import com.example.data.seed.RaqeemStaticData
import com.example.data.local.CachedAyahEntity
import com.example.data.local.CustomTasbeehEntity
import com.example.data.local.DailyFardLogEntity
import com.example.data.local.FavoriteDhikrEntity
import com.example.data.local.FavoriteDuaEntity
import com.example.data.local.KhatmahJuzEntity
import com.example.data.local.OfflineCitiesStore
import com.example.data.local.OfflineQuranStore
import com.example.data.local.PersonalDhikrEntity
import com.example.data.seed.RaqeemAudioCatalog
import com.example.data.local.QadaDebtEntity
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.RaqeemDao
import com.example.data.local.SettingsDataStore
import com.example.data.remote.AyahDto
import com.example.data.remote.QuranApiService
import com.example.data.remote.QuranEditionsResponse
import com.example.data.remote.SurahEditionDto
import com.example.domain.AudioEqPreset
import com.example.domain.AudioPlayerSkin
import com.example.domain.BlockSize
import com.example.domain.CalculationMethod
import com.example.domain.CustomBlockPlugin
import com.example.domain.DesktopWidgetSize
import com.example.domain.DesktopWidgetStyleConfig
import com.example.domain.HijriCalendarEngine
import com.example.domain.HomeBlockConfig
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QuranReciter
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.RaqeemBlockIds
import com.example.domain.UserSettings
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import com.example.service.AdhanAudioCache
import com.example.service.AdhanPlaybackService
import com.example.service.AdhanScheduler
import com.example.service.OfflineAudioDownloadManager
import com.example.service.RaqeemAudioRuntime
import com.example.service.RaqeemMediaService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RaqeemCorePerformanceTest {

    @Test
    fun `prayer timings are monotonically ordered across methods`() {
        val cal = Calendar.getInstance().apply { set(2026, Calendar.MARCH, 15, 10, 0, 0) }
        for (method in CalculationMethod.entries) {
            val t = PrayerTimeCalculator.calculateForDate(cal, 32.6160, 44.0249, 3.0, method)
            assertTrue("Fajr < Sunrise for ${method.id}", t.fajrMinutes < t.sunriseMinutes)
            assertTrue("Sunrise < Dhuhr for ${method.id}", t.sunriseMinutes < t.dhuhrMinutes)
            assertTrue("Dhuhr < Asr for ${method.id}", t.dhuhrMinutes < t.asrMinutes)
            assertTrue("Asr < Maghrib for ${method.id}", t.asrMinutes < t.maghribMinutes)
            assertTrue("Maghrib < Isha for ${method.id}", t.maghribMinutes < t.ishaMinutes)
        }

        val mecca = PrayerTimeCalculator.calculateForDate(cal, 21.4225, 39.8262, 3.0, CalculationMethod.UMM_AL_QURA)
        assertEquals(90, (mecca.ishaMinutes - mecca.maghribMinutes + 1440) % 1440)

        // Verify Audio Studio presets & skin cycling
        assertEquals(5, AudioEqPreset.QURAN_CLARITY.bandGainsDb.size)
        assertEquals(AudioPlayerSkin.VINYL, AudioPlayerSkin.VINYL.next().next().next())

        // Karbala to Kaaba bearing is south-southwest (~197 deg)
        val bearing = PrayerTimeCalculator.calculateBearing(32.6160, 44.0249, 21.4225, 39.8262)
        assertTrue("Expected Karbala Qibla bearing near 197 deg, got $bearing", bearing in 192.0..205.0)
    }

    @Test
    fun `hijri calendar conversion round trips accurately`() {
        val hijri = HijriCalendarEngine.convertGregorianToHijri(2026, 3, 20, 0)
        val (gy, gm, gd) = HijriCalendarEngine.convertHijriToGregorian(hijri.year, hijri.month, hijri.day, 0)
        assertEquals(2026, gy)
        assertEquals(3, gm)
        assertEquals(20, gd)
        val monthLen = HijriCalendarEngine.hijriMonthLength(hijri.year, hijri.month)
        assertTrue(monthLen in 29..30)
        assertEquals(31, HijriCalendarEngine.gregorianMonthLength(2026, 12))
        assertEquals(28, HijriCalendarEngine.gregorianMonthLength(2026, 2))
        assertTrue(HijriCalendarEngine.lunarPhaseNameAr(14).contains("بدر"))
        assertTrue(HijriCalendarEngine.lunarIlluminationFraction(15) > 0.9f)
        val (_, daysUntil) = HijriCalendarEngine.nextUpcomingOccasion(hijri)
        assertTrue("Expected non-negative days to next occasion, got $daysUntil", daysUntil in 0..366)
    }

    @Test
    fun `block catalog json and share code round trip cleanly`() {
        val layout = listOf(
            HomeBlockConfig(RaqeemBlockIds.CONTINUE_READING, BlockSize.EXPANDED, true, 0.85f, 0xFF0D7A5FL),
            HomeBlockConfig(RaqeemBlockIds.MINI_TASBEEH, BlockSize.COMPACT, true, 0.92f, null)
        )
        val decodedLayout = RaqeemBlockCatalog.decodeLayout(RaqeemBlockCatalog.encodeLayout(layout))
        assertEquals(layout, decodedLayout)

        val styles = mapOf(
            "desktop_prayer" to DesktopWidgetStyleConfig(
                opacity = 0.8f,
                accentHex = 0xFF2DD49AL,
                bgTintHex = 0xFF0A2E25L,
                size = DesktopWidgetSize.LARGE
            )
        )
        val decodedStyles = RaqeemBlockCatalog.decodeDesktopStyles(RaqeemBlockCatalog.encodeDesktopStyles(styles))
        assertEquals(styles, decodedStyles)

        val plugin = CustomBlockPlugin(
            id = "test_plugin",
            titleAr = "ورد الصباح",
            bodyAr = "سبحان الله وبحمده",
            hasCounter = true,
            targetCount = 100
        )
        val shareDecoded = CustomBlockPlugin.decodeShareCode(plugin.encodeShareCode())
        assertNotNull(shareDecoded)
        assertEquals(plugin.titleAr, shareDecoded!!.titleAr)
        assertEquals(plugin.targetCount, shareDecoded.targetCount)
    }

    @Test
    fun `arabic digits and 12h time formatter handle boundaries`() {
        assertEquals("١٢:٠٠ ص", formatMinutes12hAr(0))
        assertEquals("١٢:٠٠ م", formatMinutes12hAr(720))
        assertEquals("١١:٥٩ م", formatMinutes12hAr(1439))
        assertEquals("٢٠٢٦", toArabicDigits(2026))
    }

    @Test
    fun `repository loadSurahAyahs is cache-first and switches reciters without extra network calls`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fakeDao = InMemoryRaqeemDao()
        var remoteCalls = 0
        val fakeApi = object : QuranApiService {
            override suspend fun getSurahWithTafsirAndAudio(
                surahNumber: Int,
                reciterEdition: String
            ): QuranEditionsResponse {
                remoteCalls += 1
                val ayahs = listOf(
                    AyahDto(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "https://example.com/1.mp3"),
                    AyahDto(2, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "https://example.com/2.mp3")
                )
                return QuranEditionsResponse(
                    code = 200,
                    status = "OK",
                    data = listOf(
                        SurahEditionDto(surahNumber, "الفاتحة", ayahs),
                        SurahEditionDto(surahNumber, "تفسير", ayahs),
                        SurahEditionDto(surahNumber, "صوت", ayahs)
                    )
                )
            }
        }

        val repo = RaqeemRepository(
            dao = fakeDao,
            settingsStore = SettingsDataStore(context),
            quranApiProvider = { fakeApi }
        )

        // First load hits network and writes through to Room + RAM LRU
        val first = repo.loadSurahAyahs(1, QuranReciter.ABDUL_BASIT)
        assertTrue(first.isSuccess)
        assertEquals(1, remoteCalls)

        // Second load with another reciter serves immediately from RAM cache with ZERO network calls
        val second = repo.loadSurahAyahs(1, QuranReciter.MINSHAWI)
        assertTrue(second.isSuccess)
        assertEquals(1, remoteCalls)
        assertEquals(
            QuranReciter.MINSHAWI.everyAyahUrl(1, 1),
            second.getOrThrow().first().audioUrl
        )

        // Explicit forceReload bypasses local cache and refreshes from network
        val refreshed = repo.loadSurahAyahs(1, QuranReciter.MINSHAWI, forceReload = true)
        assertTrue(refreshed.isSuccess)
        assertEquals(2, remoteCalls)
    }

    @Test
    fun `manifest declares exact alarm, wake lock, and foreground media playback services`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager
        val pkgInfo = pm.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS or PackageManager.GET_SERVICES
        )
        val permissions = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertTrue("Missing SCHEDULE_EXACT_ALARM", Manifest.permission.SCHEDULE_EXACT_ALARM in permissions)
        assertTrue("Missing WAKE_LOCK", Manifest.permission.WAKE_LOCK in permissions)
        assertTrue("Missing FOREGROUND_SERVICE", Manifest.permission.FOREGROUND_SERVICE in permissions)
        assertTrue(
            "Missing FOREGROUND_SERVICE_MEDIA_PLAYBACK",
            Manifest.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK in permissions
        )

        val serviceNames = pkgInfo.services?.map { it.name }?.toSet().orEmpty()
        assertTrue("Missing AdhanPlaybackService", AdhanPlaybackService::class.java.name in serviceNames)
        assertTrue("Missing RaqeemMediaService", RaqeemMediaService::class.java.name in serviceNames)
    }

    @Test
    fun `offline adhan cache, bundled chime, real muezzin urls, and process audio runtime work cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Verify bundled offline Hijaz sanctuary chime is readable
        context.resources.openRawResource(R.raw.raqeem_adhan_chime).use { stream ->
            assertTrue("Expected bundled offline chime > 4KB", stream.readBytes().size > 4096)
        }

        // Verify all Muezzins point to real Adhan MP3 recordings (not Al-Fatiha placeholders)
        assertTrue(RaqeemStaticData.muezzins.size >= 6)
        for (m in RaqeemStaticData.muezzins) {
            assertTrue("Invalid HTTPS url for ${m.id}", m.previewStreamUrl.startsWith("https://"))
            assertTrue("Placeholder quran url found for ${m.id}", !m.previewStreamUrl.contains("cdn.islamic.network/quran"))
        }

        // Verify offline cache lookup and fallback resolution
        val firstMuezzin = RaqeemStaticData.muezzins.first()
        val cacheFile = AdhanAudioCache.cacheFileFor(context, firstMuezzin.id)
        if (cacheFile.exists()) cacheFile.delete()

        assertEquals(firstMuezzin.previewStreamUrl, AdhanAudioCache.resolvePlaybackUrl(context, firstMuezzin))

        cacheFile.writeBytes(ByteArray(12 * 1024) { 1 })
        try {
            assertTrue(AdhanAudioCache.isCached(context, firstMuezzin.id))
            assertTrue(AdhanAudioCache.resolvePlaybackUrl(context, firstMuezzin).startsWith("file:"))
            assertEquals(cacheFile, AdhanAudioCache.resolveOfflineAlarmFile(context, firstMuezzin.id))
            // Fallback resolves to cached file if another uncached muezzin is requested
            assertEquals(cacheFile, AdhanAudioCache.resolveOfflineAlarmFile(context, "uncached_id"))
        } finally {
            cacheFile.delete()
        }

        // Verify 3-day rolling Adhan scheduler returns expected armed alarms
        val defaultSettings = UserSettings()
        val timings = PrayerTimeCalculator.calculateForDate(
            Calendar.getInstance(),
            defaultSettings.latitude,
            defaultSettings.longitude,
            defaultSettings.timeZoneOffsetHours,
            defaultSettings.calculationMethod
        )
        val defaultArmed = AdhanScheduler.scheduleDailyPrayers(context, defaultSettings, timings)
        assertTrue("Expected >= 6 armed alarms for 3 default Jafari prayers across 3 days, got $defaultArmed", defaultArmed >= 6)

        val allFiveSettings = defaultSettings.copy(adhanAsr = true, adhanIsha = true)
        val allFiveArmed = AdhanScheduler.scheduleDailyPrayers(context, allFiveSettings, timings)
        assertTrue("Expected >= 10 armed alarms when all 5 prayers enabled across 3 days, got $allFiveArmed", allFiveArmed >= 10)

        // Process-scoped audio runtime returns stable singleton across ViewModel lifecycles
        val c1 = RaqeemAudioRuntime.getOrCreate(context)
        val c2 = RaqeemAudioRuntime.getOrCreate(context)
        assertTrue("Expected same process-scoped AudioPlayerController instance", c1 === c2)
        c1.pause()
        c1.resume()
    }

    @Test
    fun `offline 114-surah quran store loads all 6236 ayahs, 604 pages, tafsir, and diacritic-free search`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(
            "Offline Quran failed to load: ${OfflineQuranStore.lastLoadError}",
            OfflineQuranStore.ensureQuranLoaded(context)
        )
        assertTrue(
            "Offline Tafsir failed to load: ${OfflineQuranStore.lastLoadError}",
            OfflineQuranStore.ensureTafsirLoaded(context)
        )

        // Verify key Surahs & exact counts
        val fatiha = OfflineQuranStore.getSurahAyahs(context, 1, QuranReciter.ABDUL_BASIT)
        val baqarah = OfflineQuranStore.getSurahAyahs(context, 2, QuranReciter.ABDUL_BASIT)
        val nas = OfflineQuranStore.getSurahAyahs(context, 114, QuranReciter.ABDUL_BASIT)
        assertEquals(7, fatiha.size)
        assertEquals(286, baqarah.size)
        assertEquals(6, nas.size)
        assertTrue(baqarah.first().tafsirAr.isNotBlank())

        // Verify 604 Madinah Mushaf pages & Juz mapping
        val page1 = OfflineQuranStore.getPageAyahs(context, 1)
        val page604 = OfflineQuranStore.getPageAyahs(context, 604)
        assertEquals(7, page1.size)
        assertTrue("Page 604 should contain Al-Ikhlas, Al-Falaq, and An-Nas", page604.map { it.surahNumber }.toSet().containsAll(setOf(112, 113, 114)))
        assertEquals(1, OfflineQuranStore.firstPageForJuz(context, 1))
        assertEquals(582, OfflineQuranStore.firstPageForJuz(context, 30))
        assertEquals(42, OfflineQuranStore.pageForSurahAyah(context, 2, 255)) // Ayat al-Kursi is on Madinah page 42

        // Verify diacritic-insensitive Arabic search finds Ayat al-Kursi & Al-Ikhlas offline
        val kursiHits = OfflineQuranStore.searchAyahs(context, "الله لا اله الا هو الحي القيوم")
        assertTrue("Expected Ayat al-Kursi hit", kursiHits.any { it.surahNumber == 2 && it.numberInSurah == 255 && it.page == 42 })

        val ikhlasHits = OfflineQuranStore.searchAyahs(context, "قل هو الله احد")
        assertTrue("Expected Al-Ikhlas hit", ikhlasHits.any { it.surahNumber == 112 && it.numberInSurah == 1 && it.page == 604 })

        // Verify RaqeemRepository serves Surah 18 (Al-Kahf) 100% offline with ZERO network calls
        var networkCalls = 0
        val failingApi = object : QuranApiService {
            override suspend fun getSurahWithTafsirAndAudio(surahNumber: Int, reciterEdition: String): QuranEditionsResponse {
                networkCalls += 1
                error("Should not hit network when offline Quran store is available")
            }
        }
        val offlineRepo = RaqeemRepository(
            dao = InMemoryRaqeemDao(),
            settingsStore = SettingsDataStore(context),
            quranApiProvider = { failingApi },
            offlineContext = context
        )
        val kahf = offlineRepo.loadSurahAyahs(18, QuranReciter.MINSHAWI)
        assertTrue(kahf.isSuccess)
        assertEquals(110, kahf.getOrThrow().size)
        assertEquals(0, networkCalls)
    }

    @Test
    fun `offline cities database searches Iraq and global cities with IANA timezones`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(
            "Offline cities failed to load: ${OfflineCitiesStore.lastLoadError}",
            OfflineCitiesStore.ensureLoaded(context)
        )
        assertTrue("Expected > 5000 offline cities, got ${OfflineCitiesStore.cityCount()}", OfflineCitiesStore.cityCount() > 5000)

        val karbala = OfflineCitiesStore.searchCities(context, "كربلاء")
        assertTrue("Expected Karbala hit", karbala.any { it.id == "karbala" })
        assertEquals(3.0, karbala.first { it.id == "karbala" }.toCityLocation().timeZoneOffsetHours, 0.01)

        val mosul = OfflineCitiesStore.searchCities(context, "الموصل")
        assertTrue("Expected Mosul hit", mosul.any { it.countryEn == "Iraq" && it.nameEn.equals("Mosul", ignoreCase = true) })

        val dearborn = OfflineCitiesStore.searchCities(context, "Dearborn")
        assertTrue("Expected Dearborn hit", dearborn.isNotEmpty())
        val dearbornTz = dearborn.first().toCityLocation().timeZoneOffsetHours
        assertTrue("Expected Detroit/Dearborn offset -5 or -4, got $dearbornTz", dearbornTz in -5.0..-4.0)

        val london = OfflineCitiesStore.searchCities(context, "لندن")
        assertTrue("Expected London hit", london.any { it.id == "london" })
    }

    @Test
    fun `offline audio download manager resolves local files and catalog exposes all 114 surahs per reciter`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val reciter = RaqeemAudioCatalog.studioReciters.first()
        val all114 = RaqeemAudioCatalog.fullSurahTracksForReciter(reciter)
        assertEquals(114, all114.size)
        assertTrue(all114.first().streamUrl.endsWith("/001.mp3"))
        assertTrue(all114.last().streamUrl.endsWith("/114.mp3"))

        val track = all114.first()
        OfflineAudioDownloadManager.deleteTrack(context, track.id)
        assertEquals(track.streamUrl, OfflineAudioDownloadManager.resolvePlaybackUrl(context, track.id, track.streamUrl))

        val file = OfflineAudioDownloadManager.fileForTrack(context, track.id)
        file.writeBytes(ByteArray(16 * 1024) { 7 })
        try {
            val ids = OfflineAudioDownloadManager.refreshState(context)
            assertTrue(track.id in ids)
            assertTrue(OfflineAudioDownloadManager.isDownloaded(context, track.id))
            assertTrue(OfflineAudioDownloadManager.resolvePlaybackUrl(context, track.id, track.streamUrl).startsWith("file:"))
            assertTrue(OfflineAudioDownloadManager.totalBytes.value >= 16 * 1024L)
        } finally {
            OfflineAudioDownloadManager.deleteTrack(context, track.id)
        }
    }

    private class InMemoryRaqeemDao : RaqeemDao {
        private val ayahsBySurah = mutableMapOf<Int, List<CachedAyahEntity>>()

        override suspend fun getAyahsForSurah(surahNumber: Int): List<CachedAyahEntity> =
            ayahsBySurah[surahNumber].orEmpty()

        override suspend fun insertAyahs(ayahs: List<CachedAyahEntity>) {
            ayahs.groupBy { it.surahNumber }.forEach { (s, list) ->
                ayahsBySurah[s] = list
            }
        }

        override fun observeCachedSurahCount(): Flow<Int> = flowOf(ayahsBySurah.size)
        override suspend fun clearCachedAyahs() = ayahsBySurah.clear()
        override fun observeBookmarks(): Flow<List<QuranBookmarkEntity>> = flowOf(emptyList())
        override suspend fun insertBookmark(bookmark: QuranBookmarkEntity) = Unit
        override suspend fun deleteBookmark(id: Int) = Unit
        override fun observeFavoriteDuaIds(): Flow<List<String>> = flowOf(emptyList())
        override suspend fun addFavoriteDua(entity: FavoriteDuaEntity) = Unit
        override suspend fun removeFavoriteDua(duaId: String) = Unit
        override fun observeFavoriteDhikrIds(): Flow<List<String>> = flowOf(emptyList())
        override suspend fun addFavoriteDhikr(entity: FavoriteDhikrEntity) = Unit
        override suspend fun removeFavoriteDhikr(dhikrId: String) = Unit
        override fun observeCustomTasbeeh(): Flow<List<CustomTasbeehEntity>> = flowOf(emptyList())
        override suspend fun upsertCustomTasbeeh(entity: CustomTasbeehEntity) = Unit
        override suspend fun deleteCustomTasbeeh(id: Int) = Unit
        override fun observeKhatmahJuz(): Flow<List<KhatmahJuzEntity>> = flowOf(emptyList())
        override suspend fun upsertKhatmahJuz(entity: KhatmahJuzEntity) = Unit
        override suspend fun clearKhatmahProgress() = Unit
        override fun observePersonalAdhkar(): Flow<List<PersonalDhikrEntity>> = flowOf(emptyList())
        override suspend fun upsertPersonalDhikr(entity: PersonalDhikrEntity) = Unit
        override suspend fun deletePersonalDhikr(id: Int) = Unit
        override fun observeDailyFard(dateKey: String): Flow<DailyFardLogEntity?> = flowOf(null)
        override fun observeRecentDailyFard(limit: Int): Flow<List<DailyFardLogEntity>> = flowOf(emptyList())
        override suspend fun upsertDailyFard(entity: DailyFardLogEntity) = Unit
        override fun observeQadaDebt(): Flow<QadaDebtEntity?> = flowOf(null)
        override suspend fun upsertQadaDebt(entity: QadaDebtEntity) = Unit

        override suspend fun getBookmarksSnapshot(): List<QuranBookmarkEntity> = emptyList()
        override suspend fun clearAllBookmarks() = Unit
        override suspend fun getFavoriteDuaIdsSnapshot(): List<String> = emptyList()
        override suspend fun clearAllFavoriteDuas() = Unit
        override suspend fun getFavoriteDhikrIdsSnapshot(): List<String> = emptyList()
        override suspend fun clearAllFavoriteAdhkar() = Unit
        override suspend fun getCustomTasbeehSnapshot(): List<CustomTasbeehEntity> = emptyList()
        override suspend fun clearAllCustomTasbeeh() = Unit
        override suspend fun getKhatmahJuzSnapshot(): List<KhatmahJuzEntity> = emptyList()
        override suspend fun getPersonalAdhkarSnapshot(): List<PersonalDhikrEntity> = emptyList()
        override suspend fun clearAllPersonalAdhkar() = Unit
        override suspend fun getAllDailyFardSnapshot(): List<DailyFardLogEntity> = emptyList()
        override suspend fun clearAllDailyFard() = Unit
        override suspend fun getQadaDebtSnapshot(): QadaDebtEntity? = null
    }
}
