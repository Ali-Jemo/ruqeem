package com.example

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RaqeemBackupManager
import com.example.service.AdhanHealthReport
import com.example.service.RaqeemSecurityGuard
import com.example.widget.RaqeemTasbeehWidgetProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RaqeemSecurityAndReliabilityTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `remote URL guard allows safe HTTPS and blocks private loopback metadata and bad schemes`() {
        assertEquals(
            "https://cdn.example.com/audio/surah1.mp3",
            RaqeemSecurityGuard.validateSafeRemoteUrl("https://cdn.example.com/audio/surah1.mp3")
        )
        assertNull(
            RaqeemSecurityGuard.validateSafeRemoteUrl("http://cdn.example.com/audio/surah1.mp3", allowHttpUpgrade = false)
        )
        assertEquals(
            "https://cdn.example.com/audio/surah1.mp3",
            RaqeemSecurityGuard.validateSafeRemoteUrl("http://cdn.example.com/audio/surah1.mp3", allowHttpUpgrade = true)
        )

        val blockedUrls = listOf(
            "https://localhost/audio.mp3",
            "https://127.0.0.1/audio.mp3",
            "https://169.254.169.254/latest/meta-data/",
            "https://10.0.0.1/internal.mp3",
            "https://172.16.0.5/internal.mp3",
            "https://192.168.1.10/router.mp3",
            "https://[::1]/loopback.mp3",
            "https://[fe80::1]/linklocal.mp3",
            "https://[fc00::1]/ula.mp3",
            "https://2130706433/decimal-loopback.mp3",
            "https://0x7f000001/hex-loopback.mp3",
            "https://printer.local/audio.mp3",
            "https://metadata.google.internal/computeMetadata/v1/",
            "https://user:secret@cdn.example.com/audio.mp3",
            "https://cdn.example.com:8080/audio.mp3",
            "file:///etc/passwd",
            "javascript:alert(1)",
            "content://com.example.fileprovider/shared_exports/a.png"
        )
        blockedUrls.forEach { url ->
            assertNull("Expected URL to be blocked: $url", RaqeemSecurityGuard.validateSafeRemoteUrl(url, allowHttpUpgrade = true))
        }
    }

    @Test
    fun `file confinement allows app-owned files and blocks path traversal escape`() {
        val sandboxRoot = File(context.cacheDir, "test_confinement_root").apply { mkdirs() }
        val outsideDir = File(context.cacheDir.parentFile, "outside_secret_dir").apply { mkdirs() }
        val insideFile = File(sandboxRoot, "art.jpg").apply { writeText("ok") }
        val outsideFile = File(outsideDir, "secret.txt").apply { writeText("top-secret") }

        try {
            val allowed = RaqeemSecurityGuard.resolveConfinedFile(insideFile, listOf(sandboxRoot))
            assertNotNull("Expected file inside allowed root to pass", allowed)
            assertEquals(insideFile.canonicalPath, allowed?.canonicalPath)

            val traversalCandidate = File(sandboxRoot, "../../outside_secret_dir/secret.txt")
            val blocked = RaqeemSecurityGuard.resolveConfinedFile(traversalCandidate, listOf(sandboxRoot))
            assertNull("Expected path traversal outside allowed root to be blocked", blocked)
        } finally {
            insideFile.delete()
            outsideFile.delete()
            sandboxRoot.delete()
            outsideDir.delete()
        }
    }

    @Test
    fun `filename sanitizer strips traversal sequences and control characters`() {
        val sanitized = RaqeemSecurityGuard.sanitizeFileNamePart("../../etc/passwd\r\n")
        assertFalse(sanitized.contains(".."))
        assertFalse(sanitized.contains("/"))
        assertFalse(sanitized.contains("\\"))
        assertFalse(sanitized.contains("\n"))
        assertEquals("raqeem", RaqeemSecurityGuard.sanitizeFileNamePart("///...///", fallback = "raqeem"))
    }

    @Test
    fun `bounded stream reader succeeds within cap and returns null when cap exceeded`() {
        val small = ByteArray(128) { 0x2A }
        val readSmall = RaqeemSecurityGuard.readBoundedBytes(ByteArrayInputStream(small), maxBytes = 256)
        assertNotNull(readSmall)
        assertEquals(128, readSmall?.size)

        val oversized = ByteArray(512) { 0x2A }
        val readOversized = RaqeemSecurityGuard.readBoundedBytes(ByteArrayInputStream(oversized), maxBytes = 256)
        assertNull("Expected oversized stream to be rejected before OOM", readOversized)
    }

    @Test
    fun `launch destination allowlist accepts known screens and rejects unknown strings`() {
        assertEquals(MainActivity.DEST_PRAYER_TIMES, RaqeemSecurityGuard.validateLaunchDestination(MainActivity.DEST_PRAYER_TIMES))
        assertEquals(MainActivity.DEST_MUSHAF, RaqeemSecurityGuard.validateLaunchDestination(MainActivity.DEST_MUSHAF))
        assertEquals(MainActivity.DEST_FARAIDI, RaqeemSecurityGuard.validateLaunchDestination(MainActivity.DEST_FARAIDI))
        assertEquals(MainActivity.DEST_TASBEEH, RaqeemSecurityGuard.validateLaunchDestination(MainActivity.DEST_TASBEEH))
        assertEquals(MainActivity.DEST_CALENDAR, RaqeemSecurityGuard.validateLaunchDestination(MainActivity.DEST_CALENDAR))

        assertNull(RaqeemSecurityGuard.validateLaunchDestination("admin_debug_route"))
        assertNull(RaqeemSecurityGuard.validateLaunchDestination("../mushaf"))
        assertNull(RaqeemSecurityGuard.validateLaunchDestination(""))
        assertNull(RaqeemSecurityGuard.validateLaunchDestination(null))
    }

    @Test
    fun `widget broadcast token rejects forged broadcasts and accepts authentic token`() = runBlocking {
        val validToken = RaqeemSecurityGuard.getOrCreateWidgetToken(context)
        assertTrue("Expected at least 192-bit hex token", validToken.length >= 48)
        assertTrue(RaqeemSecurityGuard.isValidWidgetBroadcastToken(context, validToken))
        assertFalse(RaqeemSecurityGuard.isValidWidgetBroadcastToken(context, null))
        assertFalse(RaqeemSecurityGuard.isValidWidgetBroadcastToken(context, ""))
        assertFalse(RaqeemSecurityGuard.isValidWidgetBroadcastToken(context, "0".repeat(48)))

        // PoC: Sending an unauthenticated custom widget broadcast must NOT mutate Tasbeeh state
        val store = com.example.data.local.SettingsDataStore(context)
        store.resetDailyTasbeeh()
        val before = store.settingsFlow.first().dailyTasbeehTotal
        val forgedIntent = Intent("com.example.widget.ACTION_INCREMENT_TASBEEH")
        RaqeemTasbeehWidgetProvider().onReceive(context, forgedIntent)
        val after = store.settingsFlow.first().dailyTasbeehTotal
        assertEquals(
            "Forged broadcast without secret token must not mutate widget counter",
            before,
            after
        )
    }

    @Test
    fun `backup v2 verifies SHA-256 checksum rejects tampering and keeps v1 compatibility`() = runBlocking {
        val v2Root = JSONObject().apply {
            put("format", "raqeem_local_backup")
            put("version", 2)
            put("appVersion", "1.6.0")
            put("exportedAtMillis", 1700000000000L)
            put("settings", JSONObject().apply {
                put("cityId", "karbala")
                put("cityNameAr", "كربلاء المقدسة")
            })
            put("bookmarks", JSONArray())
            put("audioPlaylists", JSONArray().apply {
                put(JSONObject().apply {
                    put("id", "pl_1")
                    put("nameAr", "أدعية الصباح")
                })
            })
        }
        val checksum = RaqeemBackupManager.computeIntegrityChecksum(v2Root)
        v2Root.put("checksumSha256", checksum)

        val validResult = RaqeemBackupManager.inspectBackupJson(v2Root.toString(2))
        assertTrue("Expected valid v2 backup to pass inspection", validResult.isSuccess)
        val summary = validResult.getOrThrow()
        assertTrue("Expected integrityVerified=true for v2 backup", summary.integrityVerified)
        assertEquals(1, summary.playlistsCount)

        // Tamper test: modify cityNameAr without updating checksum -> must fail!
        val tampered = JSONObject(v2Root.toString()).apply {
            getJSONObject("settings").put("cityNameAr", "مدينة معدّلة")
        }
        val tamperedResult = RaqeemBackupManager.inspectBackupJson(tampered.toString())
        assertTrue("Expected tampered v2 backup to be rejected", tamperedResult.isFailure)

        // Missing checksum on v2 -> must fail!
        val stripped = JSONObject(v2Root.toString()).apply { remove("checksumSha256") }
        assertTrue("Expected v2 backup without checksum to be rejected", RaqeemBackupManager.inspectBackupJson(stripped.toString()).isFailure)

        // Legacy v1 compatibility -> must succeed with integrityVerified=false
        val v1Root = JSONObject().apply {
            put("format", "raqeem_local_backup")
            put("version", 1)
            put("appVersion", "1.5.0")
            put("exportedAtMillis", 1690000000000L)
            put("settings", JSONObject().apply { put("cityNameAr", "النجف الأشرف") })
        }
        val v1Result = RaqeemBackupManager.inspectBackupJson(v1Root.toString())
        assertTrue("Expected legacy v1 backup to remain restorable", v1Result.isSuccess)
        assertFalse(v1Result.getOrThrow().integrityVerified)
    }

    @Test
    fun `backup settings parser clamps out-of-range coordinates fonts and counters`() {
        val maliciousSettings = JSONObject().apply {
            put("latitude", 999.0)
            put("longitude", -999.0)
            put("timeZoneOffsetHours", 42.0)
            put("hijriOffsetDays", 99)
            put("lastReadSurah", 500)
            put("lastReadAyah", -5)
            put("quranFontSizeSp", 400.0)
            put("duaFontSizeSp", 2.0)
            put("preAdhanMinutes", 500)
            put("dailyQuranPageGoal", 500)
            put("dailyTasbeehTotal", -100)
        }
        val parsed = RaqeemBackupManager.parseValidatedSettings(maliciousSettings)
        assertEquals(90.0, parsed.latitude, 0.0001)
        assertEquals(-180.0, parsed.longitude, 0.0001)
        assertEquals(14.0, parsed.timeZoneOffsetHours, 0.0001)
        assertEquals(3, parsed.hijriOffsetDays)
        assertEquals(114, parsed.lastReadSurah)
        assertEquals(1, parsed.lastReadAyah)
        assertEquals(38f, parsed.quranFontSizeSp, 0.01f)
        assertEquals(16f, parsed.duaFontSizeSp, 0.01f)
        assertEquals(30, parsed.preAdhanMinutes)
        assertEquals(30, parsed.dailyQuranPageGoal)
        assertEquals(0, parsed.dailyTasbeehTotal)
    }

    @Test
    fun `adhan health report tracks all five readiness criteria including offline muezzin cache`() {
        val withoutCache = AdhanHealthReport(
            notificationsEnabled = true,
            channelEnabled = true,
            exactAlarmReady = true,
            batteryOptimizationIgnored = true,
            muezzinAudioCached = false,
            deviceBrandLabel = "Test",
            oemGuidanceAr = "إرشاد"
        )
        assertEquals(5, withoutCache.totalChecks)
        assertEquals(4, withoutCache.readinessScore)

        val fullReady = withoutCache.copy(muezzinAudioCached = true)
        assertEquals(5, fullReady.readinessScore)
    }
}
