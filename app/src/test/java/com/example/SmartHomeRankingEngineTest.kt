package com.example

import com.example.domain.BlockSize
import com.example.domain.HomeBlockConfig
import com.example.domain.HomeFeatureKey
import com.example.domain.HomeLayoutPreset
import com.example.domain.HomeUsageProfile
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.RaqeemBlockIds
import com.example.domain.SmartHomeRankingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartHomeRankingEngineTest {

    @Test
    fun `single accidental tap never reshuffles Home cards or header shortcuts`() {
        val blocks = RaqeemBlockCatalog.defaultHomeLayout()
        val profile = HomeUsageProfile.EMPTY.recordUse(
            featureId = HomeFeatureKey.MEDIA.id,
            nowEpochDay = 20_500L,
            hourOfDay = 10
        )

        val ranked = SmartHomeRankingEngine.rankHomeBlocks(
            sheetBlocks = blocks,
            profile = profile,
            smartEnabled = true,
            nowEpochDay = 20_500L,
            hourOfDay = 10
        )
        assertEquals(blocks.map { it.id }, ranked.orderedBlocks.map { it.id })
        assertTrue(ranked.smartPromotedIds.isEmpty())
    }

    @Test
    fun `consistent user habit promotes matching card and shortcut while keeping customize shortcut last`() {
        val blocks = listOf(
            HomeBlockConfig(RaqeemBlockIds.CONTINUE_READING, BlockSize.STANDARD, true),
            HomeBlockConfig(RaqeemBlockIds.FARAIDI_TRACKER, BlockSize.STANDARD, true),
            HomeBlockConfig(RaqeemBlockIds.MINI_TASBEEH, BlockSize.STANDARD, true),
            HomeBlockConfig(RaqeemBlockIds.WALLPAPERS_STRIP, BlockSize.EXPANDED, true)
        )

        var profile = HomeUsageProfile.EMPTY
        repeat(8) {
            profile = profile.recordUse(HomeFeatureKey.TASBEEH.id, nowEpochDay = 20_500L, hourOfDay = 8)
        }
        repeat(3) {
            profile = profile.recordUse(HomeFeatureKey.FARAIDI.id, nowEpochDay = 20_500L, hourOfDay = 8)
        }

        val ranked = SmartHomeRankingEngine.rankHomeBlocks(
            sheetBlocks = blocks,
            profile = profile,
            smartEnabled = true,
            nowEpochDay = 20_500L,
            hourOfDay = 8
        )
        assertEquals(RaqeemBlockIds.MINI_TASBEEH, ranked.orderedBlocks.first().id)
        assertTrue(RaqeemBlockIds.MINI_TASBEEH in ranked.smartPromotedIds)

        val shortcutTags = listOf(
            "shortcut_quran",
            "shortcut_timings",
            "shortcut_duas",
            "shortcut_tasbeeh",
            "shortcut_audio_studio",
            "shortcut_customize"
        )
        val rankedShortcuts = SmartHomeRankingEngine.rankHeaderShortcuts(
            items = shortcutTags,
            tagOf = { it },
            profile = profile,
            smartEnabled = true,
            nowEpochDay = 20_500L,
            hourOfDay = 8
        )
        assertEquals("shortcut_tasbeeh", rankedShortcuts.first())
        assertEquals("shortcut_customize", rankedShortcuts.last())
    }

    @Test
    fun `pinned cards stay strictly locked at top regardless of heavy usage elsewhere`() {
        val blocks = listOf(
            HomeBlockConfig(RaqeemBlockIds.CONTINUE_READING, BlockSize.STANDARD, enabled = true, pinned = true),
            HomeBlockConfig(RaqeemBlockIds.DAILY_AYAH, BlockSize.STANDARD, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.FARAIDI_TRACKER, BlockSize.STANDARD, enabled = true, pinned = false)
        )
        var profile = HomeUsageProfile.EMPTY
        repeat(25) {
            profile = profile.recordUse(HomeFeatureKey.FARAIDI.id, nowEpochDay = 20_500L, hourOfDay = 12)
        }

        val ranked = SmartHomeRankingEngine.rankHomeBlocks(
            sheetBlocks = blocks,
            profile = profile,
            smartEnabled = true,
            nowEpochDay = 20_500L,
            hourOfDay = 12
        )
        assertEquals(RaqeemBlockIds.CONTINUE_READING, ranked.orderedBlocks[0].id)
        assertEquals(RaqeemBlockIds.FARAIDI_TRACKER, ranked.orderedBlocks[1].id)
    }

    @Test
    fun `disabling smart ordering preserves exact manual order`() {
        val blocks = RaqeemBlockCatalog.defaultHomeLayout()
        var profile = HomeUsageProfile.EMPTY
        repeat(20) {
            profile = profile.recordUse(HomeFeatureKey.MEDIA.id, nowEpochDay = 20_500L, hourOfDay = 21)
        }

        val ranked = SmartHomeRankingEngine.rankHomeBlocks(
            sheetBlocks = blocks,
            profile = profile,
            smartEnabled = false,
            nowEpochDay = 20_500L,
            hourOfDay = 21
        )
        assertEquals(blocks.map { it.id }, ranked.orderedBlocks.map { it.id })
        assertFalse(ranked.isSmartActive)
    }

    @Test
    fun `exponential decay lets recent habits overtake stale old habits`() {
        var profile = HomeUsageProfile.EMPTY
        // Old habit 40 days ago
        repeat(10) {
            profile = profile.recordUse(HomeFeatureKey.MEDIA.id, nowEpochDay = 20_460L, hourOfDay = 15)
        }
        // Fresh habit today
        repeat(5) {
            profile = profile.recordUse(HomeFeatureKey.QURAN.id, nowEpochDay = 20_500L, hourOfDay = 15)
        }

        val quranScore = SmartHomeRankingEngine.featureScore(HomeFeatureKey.QURAN.id, profile, 20_500L, 15)
        val mediaScore = SmartHomeRankingEngine.featureScore(HomeFeatureKey.MEDIA.id, profile, 20_500L, 15)
        assertTrue("Expected fresh Quran score ($quranScore) > stale Media score ($mediaScore)", quranScore > mediaScore)
    }

    @Test
    fun `smart block suggestion surfaces heavily used hidden card and respects dismissal`() {
        val configured = RaqeemBlockCatalog.defaultHomeLayout() // MINI_TASBEEH is NOT in default layout
        var profile = HomeUsageProfile.EMPTY
        repeat(5) {
            profile = profile.recordUse(HomeFeatureKey.TASBEEH.id, nowEpochDay = 20_500L, hourOfDay = 19)
        }

        val suggestion = SmartHomeRankingEngine.findSmartBlockSuggestion(
            allConfiguredBlocks = configured,
            profile = profile,
            smartEnabled = true,
            nowEpochDay = 20_500L,
            hourOfDay = 19
        )
        assertNotNull(suggestion)
        assertEquals(RaqeemBlockIds.MINI_TASBEEH, suggestion?.blockId)

        val dismissedProfile = profile.dismissSuggestion(RaqeemBlockIds.MINI_TASBEEH)
        val afterDismiss = SmartHomeRankingEngine.findSmartBlockSuggestion(
            allConfiguredBlocks = configured,
            profile = dismissedProfile,
            smartEnabled = true,
            nowEpochDay = 20_500L,
            hourOfDay = 19
        )
        assertNull(afterDismiss)
    }

    @Test
    fun `elderly preset and JSON persistence round-trip pinned state and usage profile cleanly`() {
        val elderlyBlocks = HomeLayoutPreset.ELDERLY_CALM.buildLayout()
        assertEquals(4, elderlyBlocks.size)
        assertTrue(elderlyBlocks.all { it.size == BlockSize.STANDARD && it.enabled })
        assertTrue(HomeLayoutPreset.ELDERLY_CALM.enablesSmartOrdering)

        val withPin = elderlyBlocks.mapIndexed { idx, b -> if (idx == 0) b.copy(pinned = true) else b }
        val decodedBlocks = RaqeemBlockCatalog.decodeLayout(RaqeemBlockCatalog.encodeLayout(withPin))
        assertEquals(withPin, decodedBlocks)
        assertTrue(decodedBlocks.first().pinned)
        assertFalse(decodedBlocks[1].pinned)

        var profile = HomeUsageProfile.EMPTY
        repeat(4) {
            profile = profile.recordUse(HomeFeatureKey.DUAS.id, nowEpochDay = 20_500L, hourOfDay = 21)
        }
        profile = profile.dismissSuggestion(RaqeemBlockIds.QIBLA_GLANCE)
        val decodedProfile = HomeUsageProfile.decodeJson(profile.encodeJson())
        assertEquals(4, decodedProfile.records[HomeFeatureKey.DUAS.id]?.totalUses)
        assertTrue(RaqeemBlockIds.QIBLA_GLANCE in decodedProfile.dismissedSuggestionIds)
    }
}
