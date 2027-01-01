package com.example

import com.example.data.seed.DuasCatalog
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioStudioPreferences
import com.example.domain.DailyAmalEngine
import com.example.domain.DuaCategory
import com.example.ui.screens.mochy.buildSmartPlaylists
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class RaqeemQuranAndDuasUpgradeTest {

    private fun calFor(year: Int, month1Based: Int, day: Int, hour: Int): Calendar =
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

    @Test
    fun `daily amal engine resolves valid unique catalog items across all 7 weekdays and periods`() {
        val sampleHours = listOf(2, 6, 13, 20, 23)
        // 2026-06-06 is Saturday -> 7 consecutive days cover Sat..Fri
        for (offset in 0..6) {
            for (hour in sampleHours) {
                val cal = calFor(2026, 6, 6 + offset, hour)
                val plan = DailyAmalEngine.buildPlan(cal)
                assertTrue("Plan should never be empty", plan.items.isNotEmpty())
                assertTrue("Plan should stay concise (<= 6 items)", plan.items.size <= 6)
                val uniqueDuaIds = plan.items.map { it.duaId }.toSet()
                assertEquals("Plan items must not duplicate duaIds", plan.items.size, uniqueDuaIds.size)
                plan.items.forEach { item ->
                    assertNotNull("Every planned duaId must exist in DuasCatalog: ${item.duaId}", DuasCatalog.duaById(item.duaId))
                }
                val audioQueue = RaqeemAudioCatalog.resolveAudioQueueForDailyPlan(plan)
                assertEquals("Audio queue size must match planned items", plan.items.size, audioQueue.size)
                assertEquals("Audio queue IDs must be unique", audioQueue.size, audioQueue.map { it.id }.toSet().size)
            }
        }
    }

    @Test
    fun `thursday night highlights dua kumayl and friday night acts`() {
        // 2026-06-11 is Thursday
        val thursdayNight = calFor(2026, 6, 11, 21)
        assertEquals(Calendar.THURSDAY, thursdayNight.get(Calendar.DAY_OF_WEEK))
        val plan = DailyAmalEngine.buildPlan(thursdayNight)
        assertTrue(plan.periodTitleAr.contains("ليلة الجمعة"))
        assertTrue(plan.items.any { it.duaId == "dua_kumayl" })
        assertTrue(plan.items.any { it.duaId == "acts_friday_night" })
    }

    @Test
    fun `friday morning highlights dua nudbah and friday afternoon highlights dua simat`() {
        // 2026-06-12 is Friday
        val fridayMorning = calFor(2026, 6, 12, 8)
        assertEquals(Calendar.FRIDAY, fridayMorning.get(Calendar.DAY_OF_WEEK))
        val morningPlan = DailyAmalEngine.buildPlan(fridayMorning)
        assertTrue(morningPlan.items.any { it.duaId == "dua_nudbah" })
        assertTrue(morningPlan.items.any { it.duaId == "ziyarat_al_yasin" })

        val fridayAfternoon = calFor(2026, 6, 12, 16)
        val afternoonPlan = DailyAmalEngine.buildPlan(fridayAfternoon)
        assertTrue(afternoonPlan.items.any { it.duaId == "dua_simat" })
    }

    @Test
    fun `tuesday night highlights dua tawassul and fajr highlights dua sabah`() {
        // 2026-06-09 is Tuesday
        val tuesdayNight = calFor(2026, 6, 9, 20)
        assertEquals(Calendar.TUESDAY, tuesdayNight.get(Calendar.DAY_OF_WEEK))
        val tuesdayPlan = DailyAmalEngine.buildPlan(tuesdayNight)
        assertTrue(tuesdayPlan.items.any { it.duaId == "dua_tawassul" })

        // 2026-06-08 is Monday morning
        val mondayMorning = calFor(2026, 6, 8, 6)
        val morningPlan = DailyAmalEngine.buildPlan(mondayMorning)
        assertTrue(morningPlan.items.any { it.duaId == "dua_sabah" })
        assertTrue(morningPlan.items.any { it.duaId == "dua_ahd" })
    }

    @Test
    fun `seasonal hijri act ids all exist in catalog`() {
        val seasonalMonths = listOf(1, 2, 7, 8, 9, 10, 11, 12)
        seasonalMonths.forEach { month ->
            val actId = DailyAmalEngine.seasonalHijriActId(month)
            assertNotNull("Month $month should map to seasonal act", actId)
            assertNotNull("Act $actId must exist in DuasCatalog", DuasCatalog.duaById(actId!!))
        }
    }

    @Test
    fun `all 9 dua categories are populated with unique valid arabic entries`() {
        val all = DuasCatalog.allDuas
        assertTrue("Enriched Duas catalog should have at least 70 entries", all.size >= 70)
        val uniqueIds = all.map { it.id }.toSet()
        assertEquals("Every DuaItem id must be unique", all.size, uniqueIds.size)

        DuaCategory.entries.forEach { category ->
            val inCategory = all.filter { it.category == category }
            assertTrue("Category ${category.name} must not be empty", inCategory.isNotEmpty())
        }

        all.forEach { dua ->
            assertTrue("Title blank for ${dua.id}", dua.titleAr.isNotBlank())
            assertTrue("Content blank for ${dua.id}", dua.contentAr.isNotBlank())
        }
    }

    @Test
    fun `every dua resolves to a synced audio studio track that round-trips by id`() {
        DuasCatalog.allDuas.forEach { dua ->
            val track = RaqeemAudioCatalog.resolveAudioTrackForDua(dua)
            assertTrue("Track id blank for ${dua.id}", track.id.isNotBlank())
            assertTrue("Track streamUrl blank for ${dua.id}", track.streamUrl.isNotBlank())
            assertEquals("duaId mismatch for ${dua.id}", dua.id, track.duaId)
            assertTrue("Synced lines empty for ${dua.id}", track.syncedLines.isNotEmpty())

            val resolved = RaqeemAudioCatalog.resolveTrackById(track.id)
            assertNotNull("resolveTrackById failed for ${track.id}", resolved)
            assertEquals("Round-trip duaId mismatch for ${track.id}", dua.id, resolved?.duaId)
        }
    }

    @Test
    fun `starter playlist templates and curated mixes are valid and non-empty`() {
        assertTrue("Should expose at least 5 starter playlist templates", RaqeemAudioCatalog.starterPlaylistTemplates.size >= 5)
        (RaqeemAudioCatalog.starterPlaylistTemplates + RaqeemAudioCatalog.curatedMixes).forEach { mix ->
            assertTrue("Mix ${mix.id} title blank", mix.titleAr.isNotBlank())
            assertTrue("Mix ${mix.id} has no tracks", mix.tracks.isNotEmpty())
            mix.tracks.forEach { t ->
                assertTrue("Track ${t.id} in ${mix.id} has blank title", t.titleAr.isNotBlank())
                assertTrue("Track ${t.id} in ${mix.id} has blank url", t.streamUrl.isNotBlank())
            }
        }
    }

    @Test
    fun `smart playlists include live daily amal playlist`() {
        val smarts = buildSmartPlaylists(AudioStudioPreferences(), emptySet(), hourOfDay = 7)
        val dailySmart = smarts.firstOrNull { it.id == "smart_daily_amal" }
        assertNotNull("smart_daily_amal must be present in buildSmartPlaylists", dailySmart)
        assertTrue("smart_daily_amal tracks must not be empty", dailySmart!!.tracks.isNotEmpty())
    }

    @Test
    fun `stripArabicTashkeel removes diacritics while preserving letters and newlines`() {
        val voweled = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\nاللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ"
        val plain = DailyAmalEngine.stripArabicTashkeel(voweled)
        assertEquals("بسم الله الرحمن الرحيم\nاللهم صل على محمد", plain)
        assertFalse(plain.contains('\u064E')) // fatha
        assertFalse(plain.contains('\u0651')) // shadda
    }

    @Test
    fun `dateKey formats consistently as yyyy-MM-dd`() {
        val cal = calFor(2026, 6, 9, 14)
        assertEquals("2026-06-09", DailyAmalEngine.dateKey(cal))
    }
}
