package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OfflineCitiesStore
import com.example.data.local.OfflineQuranStore
import com.example.data.seed.AdhkarAndSeasonsCatalog
import com.example.data.seed.DuasCatalog
import com.example.data.seed.QuranCatalog
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioEqPreset
import com.example.domain.CalculationMethod
import com.example.domain.HijriCalendarEngine
import com.example.domain.MochyReverbPreset
import com.example.domain.PrayerTimeCalculator
import com.example.domain.UiSurfaceStyle
import com.example.service.AudioFxEngine
import com.example.service.mochy.MochyPeakLimiter
import com.example.service.mochy.MochyResponseCurve
import com.example.ui.components.ScreenHeightTier
import com.example.ui.components.ScreenWidthTier
import com.example.ui.components.calculateAdaptiveMetrics
import com.example.ui.components.fastStackBlurInPlace
import com.example.ui.components.generateLegacyBlurredBackdrop
import com.example.ui.components.resolveCornerRadius
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RaqeemFullSystemAuditTest {

    @Test
    fun `adaptive layout matrix handles narrow phones, landscape, foldables, 10-inch and 14-inch tablets accurately`() {
        // 1. Narrow 320dp phone with 1.5x accessibility font scale
        val narrow = calculateAdaptiveMetrics(maxWidth = 320.dp, maxHeight = 640.dp, fontScale = 1.5f)
        assertEquals(ScreenWidthTier.NARROW_PHONE, narrow.widthTier)
        assertTrue(narrow.isNarrowPhone)
        assertTrue(narrow.isCompact)
        assertTrue(narrow.isLargeFont)
        assertFalse(narrow.useNavigationRail)
        assertFalse(narrow.useTwoPane)
        assertEquals(2, narrow.gridColumns)
        assertEquals(1, narrow.homeBlockColumns)
        assertEquals(2, narrow.audioGridColumns)
        assertEquals(12.dp, narrow.horizontalPadding)

        // 2. Standard portrait phone (390x844)
        val phone = calculateAdaptiveMetrics(maxWidth = 390.dp, maxHeight = 844.dp, fontScale = 1.0f)
        assertEquals(ScreenWidthTier.COMPACT, phone.widthTier)
        assertEquals(ScreenHeightTier.MEDIUM_HEIGHT, phone.heightTier)
        assertTrue(phone.isCompact)
        assertFalse(phone.isNarrowPhone)
        assertFalse(phone.isLandscape)
        assertFalse(phone.isShortHeight)
        assertFalse(phone.useNavigationRail)
        assertEquals(2, phone.gridColumns)
        assertEquals(1, phone.homeBlockColumns)
        assertEquals(2, phone.audioGridColumns)

        // 3. Landscape phone (844x390)
        val landscapePhone = calculateAdaptiveMetrics(maxWidth = 844.dp, maxHeight = 390.dp, fontScale = 1.0f)
        assertEquals(ScreenWidthTier.EXPANDED, landscapePhone.widthTier)
        assertEquals(ScreenHeightTier.COMPACT_HEIGHT, landscapePhone.heightTier)
        assertTrue(landscapePhone.isLandscape)
        assertTrue(landscapePhone.isShortHeight)
        assertTrue(landscapePhone.useWidePlayerLayout)
        assertTrue(landscapePhone.useNavigationRail)

        // 4. Unfolded foldable (674x840)
        val foldable = calculateAdaptiveMetrics(maxWidth = 674.dp, maxHeight = 840.dp, fontScale = 1.0f)
        assertEquals(ScreenWidthTier.MEDIUM, foldable.widthTier)
        assertTrue(foldable.isMedium)
        assertTrue(foldable.useNavigationRail)
        assertFalse(foldable.useTwoPane)
        assertEquals(3, foldable.gridColumns)
        assertEquals(3, foldable.audioGridColumns)
        assertEquals(620.dp, foldable.floatingPillMaxWidth)

        // 5. 10-11 inch Tablet (960x720)
        val tablet10 = calculateAdaptiveMetrics(maxWidth = 960.dp, maxHeight = 720.dp, fontScale = 1.0f)
        assertEquals(ScreenWidthTier.EXPANDED, tablet10.widthTier)
        assertTrue(tablet10.isExpanded)
        assertFalse(tablet10.isLargeTablet)
        assertTrue(tablet10.useTwoPane)
        assertTrue(tablet10.useWidePlayerLayout)
        assertEquals(4, tablet10.gridColumns)
        assertEquals(2, tablet10.homeBlockColumns)
        assertEquals(4, tablet10.audioGridColumns)
        assertEquals(1080.dp, tablet10.contentMaxWidth)
        assertEquals(820.dp, tablet10.readingMaxWidth)

        // 6. 14.6 inch Large Tablet / Desktop Window (1480x920)
        val tablet14 = calculateAdaptiveMetrics(maxWidth = 1480.dp, maxHeight = 920.dp, fontScale = 1.15f)
        assertEquals(ScreenWidthTier.LARGE_TABLET, tablet14.widthTier)
        assertEquals(ScreenHeightTier.EXPANDED_HEIGHT, tablet14.heightTier)
        assertTrue(tablet14.isLargeTablet)
        assertTrue(tablet14.isExpanded)
        assertTrue(tablet14.useTwoPane)
        assertEquals(4, tablet14.gridColumns)
        assertEquals(3, tablet14.homeBlockColumns)
        assertEquals(5, tablet14.audioGridColumns)
        assertEquals(410.dp, tablet14.twoPaneMasterWidth)
        assertEquals(1280.dp, tablet14.contentMaxWidth)
    }

    @Test
    fun `legacy backdrop blur engine produces genuine multi-orb blurred pixels across light, dark, and AMOLED themes`() {
        val scenarios = listOf(
            Triple(PaletteStyle.EMERALD_ISLAMIC, false, false),
            Triple(PaletteStyle.LAPIS_SUMERIAN, true, false),
            Triple(PaletteStyle.KAABA_OBSIDIAN, true, true)
        )

        for ((palette, isDark, isAmoled) in scenarios) {
            val scheme = palette.colorScheme(darkTheme = isDark, amoled = isAmoled)
            val img = generateLegacyBlurredBackdrop(
                baseColor = scheme.background,
                primary = scheme.primary,
                secondary = scheme.secondary,
                heroBright = palette.heroBright,
                isDark = isDark,
                isAmoled = isAmoled,
                width = 96,
                height = 160
            )
            val bmp = img.asAndroidBitmap()
            assertEquals(96, bmp.width)
            assertEquals(160, bmp.height)

            val pixels = IntArray(bmp.width * bmp.height)
            bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
            val distinctColors = pixels.toSet().size
            assertTrue(
                "Expected rich multi-orb blurred gradient for ${palette.name} (dark=$isDark, amoled=$isAmoled), got only $distinctColors distinct colors",
                distinctColors > 12
            )
        }

        // Verify fastStackBlurInPlace genuinely blurs a sharp high-contrast checkerboard
        val w = 32
        val h = 32
        val checker = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val white = ((x / 4) + (y / 4)) % 2 == 0
                checker.setPixel(x, y, if (white) AndroidColor.WHITE else AndroidColor.BLACK)
            }
        }
        val beforeEdgeEnergy = horizontalEdgeEnergy(checker)
        fastStackBlurInPlace(checker, radius = 4)
        val afterEdgeEnergy = horizontalEdgeEnergy(checker)

        assertTrue(
            "Expected 2-pass StackBlur to reduce edge contrast sharply (before=$beforeEdgeEnergy, after=$afterEdgeEnergy)",
            afterEdgeEnergy < beforeEdgeEnergy * 0.40
        )
    }

    private fun horizontalEdgeEnergy(bmp: Bitmap): Double {
        var total = 0.0
        for (y in 0 until bmp.height) {
            for (x in 0 until bmp.width - 1) {
                val p1 = bmp.getPixel(x, y)
                val p2 = bmp.getPixel(x + 1, y)
                total += abs(AndroidColor.red(p1) - AndroidColor.red(p2))
            }
        }
        return total
    }

    @Test
    fun `all 12 palettes across 4 theme modes including AMOLED and all 7 surface styles are valid and distinct`() {
        assertEquals(12, PaletteStyle.entries.size)
        assertEquals(4, ThemeMode.entries.size)
        assertEquals(7, UiSurfaceStyle.entries.size)

        val uniqueLabels = PaletteStyle.entries.map { it.labelAr }.toSet()
        assertEquals("Every palette must have a unique Arabic label", 12, uniqueLabels.size)

        for (palette in PaletteStyle.entries) {
            val light = palette.colorScheme(darkTheme = false, amoled = false)
            val dark = palette.colorScheme(darkTheme = true, amoled = false)
            val amoled = palette.colorScheme(darkTheme = true, amoled = true)

            assertTrue("Light background too dark for ${palette.name}", light.background.luminance() > 0.70f)
            assertFalse("Light surface should be warm matte, not glaring #FFFFFF for ${palette.name}", light.surface == Color.White)
            assertTrue("Dark background too bright for ${palette.name}", dark.background.luminance() < 0.25f)
            assertTrue("Dark surface must visibly elevate above background for ${palette.name}", dark.surface.luminance() > dark.background.luminance() + 0.004f)
            assertEquals("AMOLED background must be pure #000000 for ${palette.name}", Color(0xFF000000), amoled.background)
            assertTrue("AMOLED surface must be visibly elevated above pure black for ${palette.name}", amoled.surface.luminance() > 0.007f)
            assertTrue("Palette subtitle blank for ${palette.name}", palette.subtitleAr.isNotBlank())
        }

        for (style in UiSurfaceStyle.entries) {
            assertEquals(style, UiSurfaceStyle.fromId(style.id))
            val radius = style.resolveCornerRadius(20.dp)
            assertTrue("Corner radius must be non-negative for ${style.name}", radius >= 0.dp)
        }
        assertTrue(
            UiSurfaceStyle.ARCHITECTURAL_SHARP.resolveCornerRadius(20.dp) <
                UiSurfaceStyle.SOFT_NEUMORPH.resolveCornerRadius(20.dp)
        )
        assertTrue(
            UiSurfaceStyle.PILLOW_PLUSH.resolveCornerRadius(20.dp) >=
                UiSurfaceStyle.SOFT_NEUMORPH.resolveCornerRadius(20.dp)
        )
    }

    @Test
    fun `audio DSP engine supports new curated presets and live Master A-B bypass cleanly`() {
        assertEquals(11, AudioEqPreset.entries.size)
        for (preset in AudioEqPreset.entries) {
            assertEquals("Expected 5 EQ bands for ${preset.name}", 5, preset.bandGainsDb.size)
            assertTrue(preset.bandGainsDb.all { it in -12f..12f })
            assertTrue(preset.labelAr.isNotBlank())
        }

        val fx = AudioFxEngine()
        assertTrue("DSP master should start active", fx.state.value.dspActive)

        fx.applyPreset(AudioEqPreset.LATMIYA_PRESENCE)
        assertEquals(AudioEqPreset.LATMIYA_PRESENCE, fx.state.value.preset)
        assertEquals(520, fx.state.value.bassStrength)
        assertTrue(fx.state.value.reverbEnabled)
        assertEquals(MochyReverbPreset.ROOM, fx.state.value.reverbPreset)

        // Verify parametric curve & peak limiter stay finite and bounded for LATMIYA_PRESENCE
        val freqs = doubleArrayOf(60.0, 230.0, 910.0, 3600.0, 14000.0)
        val curve = MochyResponseCurve(freqs, 48_000)
        val response = curve.response(fx.currentParametricBands())
        assertTrue(response.all { it.isFinite() })
        assertTrue("Expected boosted low end for LATMIYA_PRESENCE, got ${response[0]}", response[0] > 3.0)

        fx.applyPreset(AudioEqPreset.RADIO_BROADCAST)
        assertEquals(AudioEqPreset.RADIO_BROADCAST, fx.state.value.preset)
        assertFalse(fx.state.value.reverbEnabled)
        assertEquals(AudioEqPreset.RADIO_BROADCAST.bandGainsDb, fx.state.value.bandGainsDb)

        // Master A/B DSP bypass toggle
        assertFalse(fx.toggleDspMaster())
        assertFalse(fx.state.value.dspActive)
        assertTrue(fx.toggleDspMaster())
        assertTrue(fx.state.value.dspActive)

        fx.setDspMasterEnabled(false)
        assertFalse(fx.state.value.dspActive)
        fx.setDspMasterEnabled(true)
        assertTrue(fx.state.value.dspActive)

        val limiter = MochyPeakLimiter()
        limiter.configure(sampleRate = 48_000, channels = 2)
        val burst = DoubleArray(2400) { if (it % 2 == 0) 3.0 else -3.0 }
        limiter.process(burst, frames = 1200)
        assertTrue(burst.all { it.isFinite() })
    }

    @Test
    fun `prayer times and qibla bearings are astronomically accurate across Iraq and global cities`() {
        data class GeoCity(val name: String, val lat: Double, val lon: Double, val tz: Double)
        val cities = listOf(
            GeoCity("Karbala", 32.6160, 44.0249, 3.0),
            GeoCity("Najaf", 31.9965, 44.3148, 3.0),
            GeoCity("Baghdad", 33.3152, 44.3661, 3.0),
            GeoCity("Makkah", 21.4225, 39.8262, 3.0),
            GeoCity("London", 51.5074, -0.1278, 0.0),
            GeoCity("NewYork", 40.7128, -74.0060, -5.0),
            GeoCity("Tokyo", 35.6762, 139.6503, 9.0)
        )
        val dates = listOf(
            Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 15, 12, 0, 0) },
            Calendar.getInstance().apply { set(2026, Calendar.JUNE, 21, 12, 0, 0) }
        )

        for (city in cities) {
            for (date in dates) {
                for (method in listOf(CalculationMethod.JAFARI, CalculationMethod.MWL)) {
                    val t = PrayerTimeCalculator.calculateForDate(date, city.lat, city.lon, city.tz, method)
                    assertTrue("${city.name} Fajr in 0..1439", t.fajrMinutes in 0..1439)
                    assertTrue("${city.name} Fajr < Sunrise", t.fajrMinutes < t.sunriseMinutes)
                    assertTrue("${city.name} Sunrise < Dhuhr", t.sunriseMinutes < t.dhuhrMinutes)
                    assertTrue("${city.name} Dhuhr < Asr", t.dhuhrMinutes < t.asrMinutes)
                    assertTrue("${city.name} Asr < Maghrib", t.asrMinutes < t.maghribMinutes)
                    assertTrue("${city.name} Maghrib < Isha", t.maghribMinutes < t.ishaMinutes)
                }
            }
        }

        val kaabaLat = 21.4225
        val kaabaLon = 39.8262
        val karbalaQibla = PrayerTimeCalculator.calculateBearing(32.6160, 44.0249, kaabaLat, kaabaLon)
        val londonQibla = PrayerTimeCalculator.calculateBearing(51.5074, -0.1278, kaabaLat, kaabaLon)
        val nyQibla = PrayerTimeCalculator.calculateBearing(40.7128, -74.0060, kaabaLat, kaabaLon)
        val tokyoQibla = PrayerTimeCalculator.calculateBearing(35.6762, 139.6503, kaabaLat, kaabaLon)

        assertTrue("Karbala Qibla expected ~199°, got $karbalaQibla", karbalaQibla in 192.0..205.0)
        assertTrue("London Qibla expected ~119°, got $londonQibla", londonQibla in 114.0..124.0)
        assertTrue("New York Qibla expected ~58°, got $nyQibla", nyQibla in 54.0..63.0)
        assertTrue("Tokyo Qibla expected ~293°, got $tokyoQibla", tokyoQibla in 288.0..298.0)
    }

    @Test
    fun `offline quran 604 pages, precomputed cities, hijri calendar, duas, adhkar, and audio catalogs pass integrity audit`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Quran 114 surahs == 6236 ayahs & all 604 Madinah Mushaf pages non-empty
        assertEquals(114, QuranCatalog.allSurahs.size)
        assertEquals(6236, QuranCatalog.allSurahs.sumOf { it.ayahCount })
        assertTrue(OfflineQuranStore.ensureQuranLoaded(context))
        for (page in 1..604) {
            val ayahs = OfflineQuranStore.getPageAyahs(context, page)
            assertTrue("Expected non-empty ayahs on Madinah page $page", ayahs.isNotEmpty())
        }

        // 2. Offline cities precomputed search fields (zero-alloc search)
        assertTrue(OfflineCitiesStore.ensureLoaded(context))
        val najafHits = OfflineCitiesStore.searchCities(context, "النجف")
        assertTrue("Expected Najaf hit", najafHits.any { it.id == "najaf" })
        assertTrue(najafHits.all { it.normalizedNameAr.isNotBlank() && it.lowerNameEn.isNotBlank() })
        val tokyoHits = OfflineCitiesStore.searchCities(context, "Tokyo")
        assertTrue("Expected Tokyo hit", tokyoHits.any { it.nameEn.equals("Tokyo", ignoreCase = true) })

        // 3. Hijri calendar round-trip across all 12 months of 2026
        for (month in 1..12) {
            val h = HijriCalendarEngine.convertGregorianToHijri(2026, month, 15, 0)
            val (gy, gm, gd) = HijriCalendarEngine.convertHijriToGregorian(h.year, h.month, h.day, 0)
            assertEquals("Round-trip year failed for month $month", 2026, gy)
            assertEquals("Round-trip month failed for month $month", month, gm)
            assertEquals("Round-trip day failed for month $month", 15, gd)
        }

        // 4. Duas, Adhkar, and Audio catalogs integrity
        assertTrue("Duas catalog must be populated", DuasCatalog.allDuas.size >= 15)
        assertTrue(DuasCatalog.allDuas.all { it.titleAr.isNotBlank() && it.contentAr.isNotBlank() })
        assertTrue("Adhkar catalog must be populated", AdhkarAndSeasonsCatalog.allAdhkar.size >= 15)
        assertTrue(AdhkarAndSeasonsCatalog.allAdhkar.all { it.titleAr.isNotBlank() && it.textAr.isNotBlank() })
        assertTrue(RaqeemAudioCatalog.quranSurahTracks.all { it.streamUrl.startsWith("https://") })
    }

    @Test
    fun `static regression guard confirms zero borders and transparent scaffolds across all UI files`() {
        val candidates = listOf(
            File("src/main/java/com/example/ui"),
            File("app/src/main/java/com/example/ui")
        )
        val uiDir = candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate UI source directory from cwd=${File(".").absolutePath}")

        val borderViolations = mutableListOf<String>()
        val opaqueScaffoldViolations = mutableListOf<String>()

        uiDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val lines = file.readLines()
                val isCompatWrapper = file.name == "RaqeemGlassControls.kt"

                if (!isCompatWrapper) {
                    lines.forEachIndexed { idx, rawLine ->
                        val trimmed = rawLine.trim()
                        if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) return@forEachIndexed
                        if (
                            trimmed.contains("BorderStroke") ||
                            trimmed.contains(".border(") ||
                            trimmed.contains("border =")
                        ) {
                            borderViolations.add("${file.name}:${idx + 1}: $trimmed")
                        }
                    }
                }

                // Every Scaffold( invocation must set containerColor = Color.Transparent so the ambient blur canvas shines through
                lines.forEachIndexed { idx, rawLine ->
                    val trimmed = rawLine.trim()
                    if (trimmed.startsWith("//") || trimmed.startsWith("*")) return@forEachIndexed
                    if (Regex("""\bScaffold\s*\(""").containsMatchIn(trimmed)) {
                        val window = lines.subList(idx, (idx + 8).coerceAtMost(lines.size)).joinToString("\n")
                        if (!window.contains("containerColor = Color.Transparent")) {
                            opaqueScaffoldViolations.add("${file.name}:${idx + 1}: missing containerColor = Color.Transparent")
                        }
                    }
                }
            }

        assertTrue(
            "Zero-border policy violated in UI:\n${borderViolations.joinToString("\n")}",
            borderViolations.isEmpty()
        )
        assertTrue(
            "Opaque Scaffold found (blocks GPU backdrop blur canvas):\n${opaqueScaffoldViolations.joinToString("\n")}",
            opaqueScaffoldViolations.isEmpty()
        )

        // Liquid Glass Engine v2 architectural speed guard:
        // RaqeemBackdropBlur.kt must use pure ModifierNodeElement (no Modifier.composed, no AGSL sin() shader)
        val blurEngineFile = File(uiDir, "components/RaqeemBackdropBlur.kt")
        assertTrue("Expected RaqeemBackdropBlur.kt to exist", blurEngineFile.isFile)
        val blurSourceCode = blurEngineFile.readText()
        assertFalse(
            "RaqeemBackdropBlur.kt must not use slow Modifier.composed",
            blurSourceCode.contains("= composed {")
        )
        assertFalse(
            "RaqeemBackdropBlur.kt must not use slow per-pixel AGSL sin() shader",
            blurSourceCode.contains("RuntimeShader(")
        )
        assertTrue(
            "RaqeemBackdropBlur.kt must implement pure ModifierNodeElement for zero scroll churn",
            blurSourceCode.contains("ModifierNodeElement<RaqeemBackdropBlurNode>") &&
                blurSourceCode.contains("ModifierNodeElement<BackdropBlurSourceNode>")
        )
    }

    @Test
    fun `liquid glass v2 engine verifies consumer gating, capture zones, and hardware vibrancy matrix`() {
        val state = com.example.ui.components.BackdropBlurState(
            captureZone = com.example.ui.components.BackdropCaptureZone.BOTTOM_STRIP,
            bottomStripPx = 600f
        )
        var activatedCount = 0
        state.onConsumersBecameActive = { activatedCount += 1 }

        assertEquals(0, state.activeConsumers.get())
        state.registerConsumer()
        assertEquals(1, state.activeConsumers.get())
        assertEquals("First consumer must trigger immediate source activation", 1, activatedCount)

        state.registerConsumer()
        assertEquals(2, state.activeConsumers.get())
        assertEquals("Second consumer must not double-invalidate source", 1, activatedCount)

        state.unregisterConsumer()
        assertEquals(1, state.activeConsumers.get())
        state.unregisterConsumer()
        assertEquals(0, state.activeConsumers.get())

        // Re-attaching from 0 -> 1 triggers immediate activation again
        state.registerConsumer()
        assertEquals(2, activatedCount)

        // Verify hardware vibrancy ColorMatrix produces valid finite eye-comfort transforms for Dark & Light
        val darkMatrix = com.example.ui.components.buildGlassVibrancyMatrix(vibrancy = 1.16f, isDark = true).array
        val lightMatrix = com.example.ui.components.buildGlassVibrancyMatrix(vibrancy = 1.10f, isDark = false).array
        assertEquals(20, darkMatrix.size)
        assertEquals(20, lightMatrix.size)
        assertTrue(darkMatrix.all { it.isFinite() })
        assertTrue(lightMatrix.all { it.isFinite() })
        // Dark mode preserves deep blacks (negative toe translation) while light mode gently lifts porcelain
        assertTrue("Expected dark toe <= 0f, got ${darkMatrix[4]}", darkMatrix[4] <= 0f)
        assertTrue("Expected light lift >= 0f, got ${lightMatrix[4]}", lightMatrix[4] >= 0f)
    }

    @Test
    fun `offline stores support tiered memory trimming and transparent lazy reload`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. OfflineCitiesStore trim & transparent reload
        assertTrue(OfflineCitiesStore.ensureLoaded(context))
        assertTrue("Expected cities to be loaded", OfflineCitiesStore.isLoaded())
        assertTrue("Expected > 100 cities loaded", OfflineCitiesStore.cityCount() > 100)

        OfflineCitiesStore.trimMemory()
        assertFalse("Expected cities cache cleared after trimMemory", OfflineCitiesStore.isLoaded())
        assertEquals(0, OfflineCitiesStore.cityCount())

        val najafReloaded = OfflineCitiesStore.searchCities(context, "النجف")
        assertTrue("Expected cities cache to reload transparently", OfflineCitiesStore.isLoaded())
        assertTrue("Expected Najaf hit after reload", najafReloaded.any { it.id == "najaf" })

        // 2. OfflineQuranStore tiered trim (Tafsir-only first, then full trim) & transparent reload
        assertTrue(OfflineQuranStore.ensureQuranLoaded(context))
        assertTrue(OfflineQuranStore.ensureTafsirLoaded(context))
        assertTrue(OfflineQuranStore.isQuranLoaded())
        assertTrue(OfflineQuranStore.isTafsirLoaded())

        OfflineQuranStore.trimMemory(releaseAll = false)
        assertTrue("Partial trim should keep Quran cached for active reading", OfflineQuranStore.isQuranLoaded())
        assertFalse("Partial trim should release Tafsir cache", OfflineQuranStore.isTafsirLoaded())

        OfflineQuranStore.trimMemory(releaseAll = true)
        assertFalse("Full trim should release Quran cache", OfflineQuranStore.isQuranLoaded())
        assertFalse("Full trim should keep Tafsir released", OfflineQuranStore.isTafsirLoaded())

        val page1 = OfflineQuranStore.getPageAyahs(context, 1)
        assertTrue("Expected page 1 ayahs after lazy reload", page1.isNotEmpty())
        assertTrue(OfflineQuranStore.isQuranLoaded())

        val fatihaTafsir = OfflineQuranStore.getTafsir(context, 1, 1)
        assertTrue("Expected non-blank Tafsir after lazy reload", !fatihaTafsir.isNullOrBlank())
        assertTrue(OfflineQuranStore.isTafsirLoaded())
    }

    @Test
    fun `release R8, strict resource shrinking, Compose stability, and ART profile configs exist and are valid`() {
        val appDir = listOf(File("."), File("app")).firstOrNull {
            File(it, "proguard-rules.pro").isFile
        } ?: error("Could not locate app module directory from cwd=${File(".").absolutePath}")

        val proguardFile = File(appDir, "proguard-rules.pro")
        val stabilityFile = File(appDir, "compose_stability.conf")
        val baselineProfFile = File(appDir, "src/main/baseline-prof.txt")
        val startupProfFile = File(appDir, "src/main/startup-prof.txt")
        val keepXmlFile = File(appDir, "src/main/res/raw/raqeem_keep.xml")

        assertTrue("Expected proguard-rules.pro", proguardFile.isFile)
        assertTrue("Expected compose_stability.conf", stabilityFile.isFile)
        assertTrue("Expected baseline-prof.txt", baselineProfFile.isFile && baselineProfFile.length() > 100)
        assertTrue("Expected startup-prof.txt", startupProfFile.isFile && startupProfFile.length() > 100)
        assertTrue("Expected strict resource shrinking keep.xml", keepXmlFile.isFile)

        val keepXml = keepXmlFile.readText()
        assertTrue("Expected strict shrinkMode in keep.xml", keepXml.contains("""tools:shrinkMode="strict""""))

        val stabilityText = stabilityFile.readText()
        assertTrue("Expected domain stability rules", stabilityText.contains("com.example.domain.*"))
        assertTrue("Expected audio state stability rules", stabilityText.contains("AudioPlaybackState"))
    }
}

