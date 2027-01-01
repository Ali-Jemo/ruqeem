package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SettingsDataStore
import com.example.domain.CalculationMethod
import com.example.domain.DailyWirdProgress
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QuickToolTarget
import com.example.domain.UnifiedOfflineSearchEngine
import com.example.domain.UnifiedSearchResult
import com.example.domain.UnifiedSearchScope
import com.example.domain.UserSettings
import com.example.service.AdhanScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RaqeemDailyWorshipUpgradeTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun unifiedSearch_emptyQueryReturnsQuickEssentialTools() = runBlocking {
        val results = UnifiedOfflineSearchEngine.search(
            context = context,
            query = "",
            scope = UnifiedSearchScope.ALL
        )
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it is UnifiedSearchResult.ToolHit })
        assertTrue(results.filterIsInstance<UnifiedSearchResult.ToolHit>().any { it.target == QuickToolTarget.MUSHAF })
        assertTrue(results.filterIsInstance<UnifiedSearchResult.ToolHit>().any { it.target == QuickToolTarget.PRAYER_TIMES })
    }

    @Test
    fun unifiedSearch_findsSurahByArabicNameAndArabicNumber() = runBlocking {
        val byName = UnifiedOfflineSearchEngine.search(
            context = context,
            query = "الرحمن",
            scope = UnifiedSearchScope.QURAN
        )
        assertTrue(
            byName.filterIsInstance<UnifiedSearchResult.SurahHit>().any { it.surah.number == 55 }
        )

        val byArabicNum = UnifiedOfflineSearchEngine.search(
            context = context,
            query = "٣٦",
            scope = UnifiedSearchScope.QURAN
        )
        assertTrue(
            byArabicNum.filterIsInstance<UnifiedSearchResult.SurahHit>().any { it.surah.number == 36 }
        )
    }

    @Test
    fun unifiedSearch_findsOfflineAyahTextAndDuasAndTools() = runBlocking {
        val ayahHits = UnifiedOfflineSearchEngine.search(
            context = context,
            query = "الحي القيوم",
            scope = UnifiedSearchScope.QURAN
        ).filterIsInstance<UnifiedSearchResult.AyahHit>()
        assertTrue(
            "Expected Ayat al-Kursi (2:255) in offline Quran search",
            ayahHits.any { it.hit.surahNumber == 2 && it.hit.numberInSurah == 255 }
        )

        val duaHits = UnifiedOfflineSearchEngine.search(
            context = context,
            query = "كميل",
            scope = UnifiedSearchScope.DUAS
        ).filterIsInstance<UnifiedSearchResult.DuaHit>()
        assertTrue("Expected Dua Kumayl in offline Dua search", duaHits.isNotEmpty())

        val ziyaratHits = UnifiedOfflineSearchEngine.search(
            context = context,
            query = "عاشوراء",
            scope = UnifiedSearchScope.DUAS
        ).filterIsInstance<UnifiedSearchResult.DuaHit>()
        assertTrue("Expected Ziyarat Ashura in offline Ziyarat search", ziyaratHits.isNotEmpty())

        val toolHits = UnifiedOfflineSearchEngine.search(
            context = context,
            query = "القبلة",
            scope = UnifiedSearchScope.TOOLS
        ).filterIsInstance<UnifiedSearchResult.ToolHit>()
        assertTrue(toolHits.any { it.target == QuickToolTarget.QIBLA })
    }

    @Test
    fun dailyWirdProgress_computesPillarsAndStreakQualificationCorrectly() {
        val empty = DailyWirdProgress(
            fardDoneCount = 0,
            quranPagesRead = 0,
            quranPageGoal = 4,
            adhkarMorningDone = false,
            adhkarEveningDone = false,
            tasbeehCount = 0
        )
        assertEquals(0, empty.completedPillars)
        assertFalse(empty.isRoutineQualifiedForStreak)
        assertEquals(0f, empty.overallFraction, 0.001f)

        val qualified = DailyWirdProgress(
            fardDoneCount = 5,
            quranPagesRead = 4,
            quranPageGoal = 4,
            adhkarMorningDone = true,
            adhkarEveningDone = false,
            tasbeehCount = 33
        )
        assertEquals(3, qualified.completedPillars)
        assertTrue(qualified.isRoutineQualifiedForStreak)
        assertEquals(0.7075f, qualified.overallFraction, 0.01f)

        val complete = DailyWirdProgress(
            fardDoneCount = 5,
            quranPagesRead = 4,
            quranPageGoal = 4,
            adhkarMorningDone = true,
            adhkarEveningDone = true,
            tasbeehCount = 100
        )
        assertEquals(4, complete.completedPillars)
        assertEquals(1f, complete.overallFraction, 0.001f)
    }

    @Test
    fun settingsDataStore_persistsPreAdhanGoalAndMultiDayWirdStreak() = runBlocking {
        val store = SettingsDataStore(context)

        store.updatePreAdhanMinutes(15)
        store.updateDailyQuranPageGoal(2)
        val afterPrefs = store.settingsFlow.first()
        assertEquals(15, afterPrefs.preAdhanMinutes)
        assertEquals(2, afterPrefs.dailyQuranPageGoal)

        // Day 1: complete Quran goal (2 pages) + Morning & Evening Adhkar -> 2 pillars -> Streak = 1
        val day1 = "2026-07-10"
        val day0 = "2026-07-09"
        store.logDailyQuranPages(deltaPages = 2, todayKey = day1, yesterdayKey = day0, fardDoneCount = 0)
        store.toggleDailyAdhkarMorning(todayKey = day1, yesterdayKey = day0, fardDoneCount = 0)
        store.toggleDailyAdhkarEvening(todayKey = day1, yesterdayKey = day0, fardDoneCount = 0)

        val afterDay1 = store.settingsFlow.first()
        assertEquals(2, afterDay1.effectiveQuranPagesRead(day1))
        assertTrue(afterDay1.effectiveAdhkarMorningDone(day1))
        assertTrue(afterDay1.effectiveAdhkarEveningDone(day1))
        assertEquals(1, afterDay1.dailyWirdStreakDays)
        assertEquals(1, afterDay1.bestWirdStreakDays)
        assertEquals(day1, afterDay1.lastWirdCompletedDateKey)

        // Same-day extra page does not double-increment streak
        store.logDailyQuranPages(deltaPages = 1, todayKey = day1, yesterdayKey = day0, fardDoneCount = 5)
        assertEquals(1, store.settingsFlow.first().dailyWirdStreakDays)

        // Day 2 consecutive: resets daily counters and increments streak from 1 -> 2
        val day2 = "2026-07-11"
        store.logDailyQuranPages(deltaPages = 2, todayKey = day2, yesterdayKey = day1, fardDoneCount = 5)
        val afterDay2 = store.settingsFlow.first()
        assertEquals(2, afterDay2.effectiveQuranPagesRead(day2))
        assertFalse(afterDay2.effectiveAdhkarMorningDone(day2))
        assertEquals(2, afterDay2.dailyWirdStreakDays)
        assertEquals(2, afterDay2.bestWirdStreakDays)
        assertEquals(day2, afterDay2.lastWirdCompletedDateKey)
    }

    @Test
    fun adhanScheduler_schedulesPreAdhanAlertsCleanly() {
        val settings = UserSettings(
            adhanFajr = true,
            adhanDhuhr = true,
            adhanAsr = true,
            adhanMaghrib = true,
            adhanIsha = true,
            preAdhanMinutes = 10
        )
        val timings = PrayerTimeCalculator.calculateForDate(
            calendar = Calendar.getInstance(),
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZoneOffsetHours = settings.timeZoneOffsetHours,
            method = CalculationMethod.JAFARI
        )
        val scheduled = AdhanScheduler.scheduleDailyPrayers(context, settings, timings)
        assertTrue("Expected scheduled Adhan + Pre-Adhan alarms", scheduled > 0)
    }

    @Test
    fun duasAndZiyaratCatalog_hasCompleteAuthenticTextsAndPreservedIds() {
        val all = com.example.data.seed.DuasCatalog.allDuas
        assertTrue("Expected at least 48 Duas/Ziyarat, got ${all.size}", all.size >= 48)
        assertEquals("All Dua IDs must be unique", all.size, all.map { it.id }.toSet().size)

        val requiredIds = listOf(
            "dua_saturday", "dua_sunday", "dua_monday", "dua_tuesday", "dua_wednesday", "dua_thursday", "dua_friday",
            "taqib_fajr", "taqib_dhuhr", "taqib_asr", "taqib_maghrib", "taqib_isha", "taqib_common",
            "dua_kumayl", "dua_sabah", "dua_tawassul", "dua_faraj", "dua_ahd", "dua_simat",
            "dua_mashlool", "dua_iftitah", "dua_nudbah", "dua_makarim_akhlaq", "munajat_taibin", "dua_hazeen",
            "munajat_shabaniyah", "dua_yastashir", "dua_asharat", "dua_arafah", "dua_ghaybah", "dua_mujir",
            "ziyarat_ashura", "ziyarat_warith", "ziyarat_amin_allah", "ziyarat_abbas", "ziyarat_al_yasin",
            "ziyarat_arbaeen", "ziyarat_zahra", "ziyarat_ridha", "ziyarat_kadhimayn", "ziyarat_askariyayn",
            "ziyarat_jamia_short", "ziyarat_prophet", "ziyarat_zainab", "ziyarat_muslim",
            "acts_friday_night", "acts_ramadan_qadr", "acts_rajab_shaban", "acts_arafah_ghadeer"
        )
        requiredIds.forEach { id ->
            val item = com.example.data.seed.DuasCatalog.duaById(id)
            assertTrue("Missing required Dua/Ziyarat id=$id", item != null)
            assertTrue(
                "Content too short for id=$id (${item!!.contentAr.length} chars)",
                item.contentAr.length >= 260
            )
        }

        val kumayl = com.example.data.seed.DuasCatalog.duaById("dua_kumayl")!!
        assertTrue("Dua Kumayl should be full length, got ${kumayl.contentAr.length}", kumayl.contentAr.length >= 2200)

        val tawassul = com.example.data.seed.DuasCatalog.duaById("dua_tawassul")!!
        listOf("فاطِمَةُ", "حَسَنَ بْنَ عَلِيٍّ", "حُسَيْنَ بْنَ عَلِيٍّ", "زَيْنَ الْعابِدِينَ", "الْباقِرُ", "الصّادِقُ", "الْكاظِمُ", "الرِّضا", "الْجَوادُ", "الْهادِي", "الْعَسْكَرِيُّ", "الْمَهْدِيُّ").forEach { marker ->
            assertTrue("Dua Tawassul missing Infallible section: $marker", tawassul.contentAr.contains(marker))
        }

        val ashura = com.example.data.seed.DuasCatalog.duaById("ziyarat_ashura")!!
        assertTrue("Ziyarat Ashura should include 100x La'n/Salam and Sajdah", ashura.contentAr.contains("١٠٠ مرة") && ashura.contentAr.contains("السجدة"))
    }

    @Test
    fun adhkarSeasonsCalendarAndStaticData_areCompleteWithoutPlaceholders() {
        val adhkar = com.example.data.seed.AdhkarAndSeasonsCatalog.allAdhkar
        assertTrue("Expected at least 44 Adhkar, got ${adhkar.size}", adhkar.size >= 44)
        assertEquals(adhkar.size, adhkar.map { it.id }.toSet().size)
        com.example.domain.DhikrCategory.entries.forEach { cat ->
            assertTrue("Category $cat should have >= 8 items", adhkar.count { it.category == cat } >= 8)
        }
        val sleep3 = adhkar.first { it.id == "sleep_3" }
        assertTrue("sleep_3 must have actual Quranic text, not a placeholder", sleep3.textAr.contains("قُلْ هُوَ اللَّهُ أَحَدٌ") && sleep3.textAr.contains("الْفَلَقِ") && sleep3.textAr.contains("النَّاسِ"))

        assertEquals(12, com.example.data.seed.AdhkarAndSeasonsCatalog.hajjSteps.size)
        val ramadan = com.example.data.seed.AdhkarAndSeasonsCatalog.ramadanDailyDuas
        assertEquals(30, ramadan.size)
        assertTrue("All 30 Ramadan Duas must be complete", ramadan.all { it.duaAr.length >= 110 })

        val occasions = com.example.domain.HijriCalendarEngine.islamicOccasions
        assertTrue("Expected >= 50 Hijri occasions, got ${occasions.size}", occasions.size >= 50)
        for (month in 1..12) {
            assertTrue("Hijri month $month must have occasions", com.example.domain.HijriCalendarEngine.occasionsForMonth(month).isNotEmpty())
        }

        assertTrue(com.example.data.seed.RaqeemStaticData.pilgrimSites.size >= 14)
        assertTrue(com.example.data.seed.RaqeemStaticData.tasbeehPresets.size >= 12)
        assertTrue(com.example.data.seed.RaqeemStaticData.holyDestinations.size >= 12)
        assertTrue(com.example.domain.RaqeemBlockCatalog.imamAliWisdoms.size >= 30)
        assertTrue(com.example.domain.RaqeemBlockCatalog.dailyVerses.size >= 30)
    }
}
