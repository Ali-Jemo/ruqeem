package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SettingsDataStore
import com.example.domain.OnboardingFocusGoal
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.ui.screens.onboarding.ONBOARDING_TOTAL_STEPS
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RaqeemOnboardingTest {

    @Test
    fun `first launch starts with onboarding pending, persists completion once, and supports replay and restore`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SettingsDataStore(context)

        assertEquals(5, ONBOARDING_TOTAL_STEPS)

        // Fresh default state -> onboarding not yet completed
        assertFalse(UserSettings().hasCompletedOnboarding)
        assertFalse(store.settingsFlow.first().hasCompletedOnboarding)

        // Onboarding personalization selections persist accurately
        store.updateDailyQuranPageGoal(8)
        store.updateMuezzin("abdul_basit_adhan")
        store.updateUiSurfaceStyle(UiSurfaceStyle.ROYAL_ORNATE)

        val configured = store.settingsFlow.first()
        assertEquals(8, configured.dailyQuranPageGoal)
        assertEquals("abdul_basit_adhan", configured.selectedMuezzinId)
        assertEquals(UiSurfaceStyle.ROYAL_ORNATE, configured.uiSurfaceStyle)

        // Completing onboarding persists true across reads
        store.updateHasCompletedOnboarding(true)
        assertTrue(store.settingsFlow.first().hasCompletedOnboarding)

        // Replay from Settings resets to false cleanly
        store.updateHasCompletedOnboarding(false)
        assertFalse(store.settingsFlow.first().hasCompletedOnboarding)

        // Restoring a backup marks onboarding completed automatically
        store.restoreFromSettings(UserSettings(cityId = "najaf", cityNameAr = "النجف الأشرف"))
        val restored = store.settingsFlow.first()
        assertTrue(restored.hasCompletedOnboarding)
        assertEquals("najaf", restored.cityId)
    }

    @Test
    fun `onboarding focus goals define four distinct spiritual presets`() {
        val goals = OnboardingFocusGoal.entries
        assertEquals(4, goals.size)
        assertEquals(goals.size, goals.map { it.id }.toSet().size)
        goals.forEach { goal ->
            assertTrue(goal.titleAr.isNotBlank())
            assertTrue(goal.subtitleAr.isNotBlank())
            assertTrue(goal.badgeAr.isNotBlank())
        }
    }
}
