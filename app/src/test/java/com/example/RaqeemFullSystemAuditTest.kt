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
import com.example.data.seed.RaqeemStaticData
import com.example.domain.AudioEqPreset
import com.example.domain.CalculationMethod
import com.example.domain.DhikrCategory
import com.example.domain.DuaCategory
import com.example.domain.HijriCalendarEngine
import com.example.domain.MochyReverbPreset
import com.example.domain.PrayerTimeCalculator
import com.example.domain.RaqeemBlockCatalog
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
    fun `complete offline Islamic content library passes authenticity, length, legacy compatibility, and search audits`() {
        val context: Context = ApplicationProvider.getApplicationContext()
        DuasCatalog.attachContext(context)
        RaqeemBlockCatalog.attachContext(context)

        // 1. Complete 228-item offline Duas & Ziyarat library
        val allDuas = DuasCatalog.allDuas
        assertTrue("Expected >= 220 complete duas/ziyarat, got ${allDuas.size}", allDuas.size >= 220)
        assertEquals("Duplicate dua IDs found", allDuas.size, allDuas.map { it.id }.toSet().size)

        // Every one of the 9 DuaCategory groups must be richly populated
        DuaCategory.entries.forEach { cat ->
            val count = allDuas.count { it.category == cat }
            assertTrue("Category ${cat.id} must have >= 5 items, got $count", count >= 5)
        }

        // Preserve all 25 legacy Dua IDs so upgrading users never lose Room favorites
        val legacyDuaIds = listOf(
            "dua_saturday", "dua_sunday", "dua_monday", "dua_tuesday", "dua_wednesday", "dua_thursday", "dua_friday",
            "dua_kumayl", "dua_sabah", "dua_tawassul", "dua_faraj", "dua_ahd", "dua_simat",
            "ziyarat_ashura", "ziyarat_warith", "ziyarat_amin_allah", "ziyarat_abbas", "ziyarat_al_yasin", "ziyarat_arbaeen",
            "taqib_fajr", "taqib_dhuhr", "taqib_maghrib",
            "acts_friday_night", "acts_ramadan_qadr", "acts_rajab_shaban"
        )
        legacyDuaIds.forEach { lid ->
            assertTrue("Missing legacy dua ID $lid", DuasCatalog.duaById(lid) != null)
        }

        // Verify unabridged complete texts for flagship supplications & ziyarat
        assertTrue("Dua Kumayl must be unabridged", (DuasCatalog.duaById("dua_kumayl")?.contentAr?.length ?: 0) >= 9_000)
        assertTrue("Dua Tawassul must be unabridged", (DuasCatalog.duaById("dua_tawassul")?.contentAr?.length ?: 0) >= 7_000)
        assertTrue("Dua Nudba must be unabridged", (DuasCatalog.duaById("dua_nudba")?.contentAr?.length ?: 0) >= 10_000)
        assertTrue("Jawshan Kabir must be unabridged", (DuasCatalog.duaById("dua_jawshan_kabir")?.contentAr?.length ?: 0) >= 25_000)
        assertTrue("Abu Hamza must be unabridged", (DuasCatalog.duaById("dua_abu_hamza")?.contentAr?.length ?: 0) >= 20_000)
        assertTrue("Dua Arafah must be unabridged", (DuasCatalog.duaById("dua_arafah_husayn")?.contentAr?.length ?: 0) >= 20_000)
        assertTrue("Ziyarat Ashura must be unabridged", (DuasCatalog.duaById("ziyarat_ashura")?.contentAr?.length ?: 0) >= 6_000)
        assertTrue("Ziyarat Jamiah Kabira must be unabridged", (DuasCatalog.duaById("ziyarat_jamiah_kabira")?.contentAr?.length ?: 0) >= 15_000)
        assertTrue("Munajat Shabaniya must be unabridged", (DuasCatalog.duaById("munajat_shabaniya")?.contentAr?.length ?: 0) >= 5_000)

        // All 54 canonical Sahifa Sajjadiya supplications present
        for (i in 1..54) {
            val sid = "sahifa_${i.toString().padStart(2, '0')}"
            assertTrue("Missing Sahifa supplication $sid", DuasCatalog.duaById(sid) != null)
        }

        // Zero HTML/URL/Latin scraping leaks across all 228 entries
        val leakRegex = Regex("""<[a-z/]+>|https?://|www\.|[A-Za-z]{4,}""")
        val leaks = allDuas.filter { leakRegex.containsMatchIn(it.contentAr) }.map { it.id }
        assertTrue("Found HTML/Latin leaks in duas: $leaks", leaks.isEmpty())

        // Diacritic-insensitive Arabic search across titles & content
        assertTrue(DuasCatalog.searchDuas("كميل").any { it.id == "dua_kumayl" })
        assertTrue(DuasCatalog.searchDuas("مكارم الاخلاق").any { it.id == "dua_makarim_akhlaq" || it.id == "sahifa_20" })
        assertTrue(DuasCatalog.searchDuas("عاشوراء").any { it.id == "ziyarat_ashura" })
        assertTrue(DuasCatalog.searchDuas("الجوشن").any { it.id == "dua_jawshan_kabir" })
        assertTrue(DuasCatalog.searchDuas("الشعبانية").any { it.id == "munajat_shabaniya" })

        // 2. Adhkar (97 items, all 9 categories, all 15 legacy IDs), 30 complete Ramadan daily duas, 14 Hajj steps
        val allAdhkar = AdhkarAndSeasonsCatalog.allAdhkar
        assertTrue("Expected >= 90 adhkar, got ${allAdhkar.size}", allAdhkar.size >= 90)
        assertEquals("Duplicate dhikr IDs found", allAdhkar.size, allAdhkar.map { it.id }.toSet().size)
        DhikrCategory.entries.forEach { cat ->
            assertTrue("Dhikr category ${cat.id} must have >= 8 items", allAdhkar.count { it.category == cat } >= 8)
        }
        val legacyDhikrIds = listOf(
            "morning_1", "morning_2", "morning_3", "morning_4", "morning_5",
            "evening_1", "evening_2", "evening_3",
            "sleep_1", "sleep_2", "sleep_3",
            "travel_1", "travel_2",
            "relief_1", "relief_2"
        )
        legacyDhikrIds.forEach { did ->
            assertTrue("Missing legacy dhikr ID $did", allAdhkar.any { it.id == did })
        }
        assertEquals(30, AdhkarAndSeasonsCatalog.ramadanDailyDuas.size)
        val day1Norm = OfflineQuranStore.normalizeArabicForSearch(AdhkarAndSeasonsCatalog.ramadanDailyDuas.first().duaAr)
        val day30Norm = OfflineQuranStore.normalizeArabicForSearch(AdhkarAndSeasonsCatalog.ramadanDailyDuas.last().duaAr)
        assertTrue("Ramadan Day 1 dua must include full ending", day1Norm.contains("عافيا عن المجرمين"))
        assertTrue("Ramadan Day 30 dua must include full ending", day30Norm.contains("الحمد لله رب العالمين"))
        assertTrue("Expected >= 14 Hajj steps", AdhkarAndSeasonsCatalog.hajjSteps.size >= 14)

        // 3. Comprehensive Hijri occasions across all 12 months
        assertTrue("Expected >= 60 Hijri occasions, got ${HijriCalendarEngine.islamicOccasions.size}", HijriCalendarEngine.islamicOccasions.size >= 60)
        for (m in 1..12) {
            assertTrue("Hijri month $m must have >= 2 occasions", HijriCalendarEngine.occasionsForMonth(m).size >= 2)
        }

        // 4. Complete 470 Nahj al-Balagha Hikam
        val wisdoms = RaqeemBlockCatalog.imamAliWisdoms
        assertTrue("Expected >= 450 Nahj al-Balagha wisdoms, got ${wisdoms.size}", wisdoms.size >= 450)
        assertTrue(wisdoms.all { it.first.isNotBlank() && it.second.contains("نهج البلاغة") })

        // 5. Shrines, Qibla destinations, Tasbeeh presets, and 62 verified Uthmani daily verses
        assertTrue("Expected >= 18 pilgrim sites", RaqeemStaticData.pilgrimSites.size >= 18)
        assertTrue("Expected >= 16 holy destinations", RaqeemStaticData.holyDestinations.size >= 16)
        assertTrue("Expected >= 16 tasbeeh presets", RaqeemStaticData.tasbeehPresets.size >= 16)
        assertTrue("Expected >= 60 verified daily verses", RaqeemStaticData.dailyVerses.size >= 60)
    }

    @Test
    fun `liquid glass engine v3 adaptive performance profile and zero-overhead static guards pass across all device tiers`() {
        // 1. BlurQualityMode enum completeness & round-trip
        assertEquals(4, com.example.domain.BlurQualityMode.entries.size)
        com.example.domain.BlurQualityMode.entries.forEach { mode ->
            assertEquals(mode, com.example.domain.BlurQualityMode.fromId(mode.id))
            assertTrue("Missing label for ${mode.name}", mode.labelAr.isNotBlank())
            assertTrue("Missing subtitle for ${mode.name}", mode.subtitleAr.isNotBlank())
        }

        // 2. Android 10 (API 29) budget phone -> always LITE (pre-baked Gaussian frost, 0 FBO passes)
        val legacyPhone = com.example.ui.components.RaqeemPerformanceProfile.resolveSpec(
            sdkInt = 29,
            totalRamMb = 3072L,
            isLowRamDevice = false,
            cpuCores = 8,
            isPowerSaveMode = false,
            userMode = com.example.domain.BlurQualityMode.AUTO
        )
        assertEquals(com.example.ui.components.RaqeemDeviceTier.LITE, legacyPhone.tier)
        assertFalse(legacyPhone.liveBlurEnabled)
        assertFalse(legacyPhone.animateAmbient)

        // Even forcing HIGH on API 29 safely degrades to LITE (no RenderEffect crash)
        val legacyForcedHigh = com.example.ui.components.RaqeemPerformanceProfile.resolveSpec(
            sdkInt = 29,
            totalRamMb = 8192L,
            isLowRamDevice = false,
            cpuCores = 8,
            isPowerSaveMode = false,
            userMode = com.example.domain.BlurQualityMode.HIGH
        )
        assertEquals(com.example.ui.components.RaqeemDeviceTier.LITE, legacyForcedHigh.tier)
        assertFalse(legacyForcedHigh.liveBlurEnabled)

        // 3. Android 13 3GB budget phone -> AUTO selects LITE
        val budgetApi33 = com.example.ui.components.RaqeemPerformanceProfile.resolveSpec(
            sdkInt = 33,
            totalRamMb = 3072L,
            isLowRamDevice = false,
            cpuCores = 8,
            isPowerSaveMode = false,
            userMode = com.example.domain.BlurQualityMode.AUTO
        )
        assertEquals(com.example.ui.components.RaqeemDeviceTier.LITE, budgetApi33.tier)
        assertFalse(budgetApi33.liveBlurEnabled)

        // 4. Mid-range Android 14 (6GB RAM, 8 cores) -> AUTO selects BALANCED (0.16x @ ~30Hz -> 5x lower GPU fill-rate)
        val midRange = com.example.ui.components.RaqeemPerformanceProfile.resolveSpec(
            sdkInt = 34,
            totalRamMb = 6144L,
            isLowRamDevice = false,
            cpuCores = 8,
            isPowerSaveMode = false,
            userMode = com.example.domain.BlurQualityMode.AUTO
        )
        assertEquals(com.example.ui.components.RaqeemDeviceTier.BALANCED, midRange.tier)
        assertTrue(midRange.liveBlurEnabled)
        assertEquals(0.16f, midRange.downsampleScale, 0.001f)
        assertEquals(32L, midRange.minCaptureIntervalMs)
        assertTrue(midRange.animateAmbient)

        // 5. Flagship Android 15 (12GB RAM, 8 cores) -> AUTO selects ULTRA (0.22x @ 60Hz while UI scrolls at 120Hz)
        val flagship = com.example.ui.components.RaqeemPerformanceProfile.resolveSpec(
            sdkInt = 35,
            totalRamMb = 12288L,
            isLowRamDevice = false,
            cpuCores = 8,
            isPowerSaveMode = false,
            userMode = com.example.domain.BlurQualityMode.AUTO
        )
        assertEquals(com.example.ui.components.RaqeemDeviceTier.ULTRA, flagship.tier)
        assertTrue(flagship.liveBlurEnabled)
        assertEquals(0.22f, flagship.downsampleScale, 0.001f)
        assertEquals(16L, flagship.minCaptureIntervalMs)
        assertTrue(flagship.animateAmbient)

        // 6. Battery Saver on Flagship -> AUTO automatically drops to LITE (0% FBO overhead)
        val flagshipBatterySaver = com.example.ui.components.RaqeemPerformanceProfile.resolveSpec(
            sdkInt = 35,
            totalRamMb = 12288L,
            isLowRamDevice = false,
            cpuCores = 8,
            isPowerSaveMode = true,
            userMode = com.example.domain.BlurQualityMode.AUTO
        )
        assertEquals(com.example.ui.components.RaqeemDeviceTier.LITE, flagshipBatterySaver.tier)
        assertFalse(flagshipBatterySaver.liveBlurEnabled)
        assertFalse(flagshipBatterySaver.animateAmbient)

        // 7. Explicit user overrides on Flagship
        val overrideLite = com.example.ui.components.RaqeemPerformanceProfile.resolveSpec(
            sdkInt = 35, totalRamMb = 12288L, isLowRamDevice = false, cpuCores = 8, isPowerSaveMode = false,
            userMode = com.example.domain.BlurQualityMode.LITE
        )
        assertEquals(com.example.ui.components.RaqeemDeviceTier.LITE, overrideLite.tier)
        assertFalse(overrideLite.liveBlurEnabled)

        val overrideBalanced = com.example.ui.components.RaqeemPerformanceProfile.resolveSpec(
            sdkInt = 35, totalRamMb = 12288L, isLowRamDevice = false, cpuCores = 8, isPowerSaveMode = false,
            userMode = com.example.domain.BlurQualityMode.BALANCED
        )
        assertEquals(com.example.ui.components.RaqeemDeviceTier.BALANCED, overrideBalanced.tier)
        assertEquals(32L, overrideBalanced.minCaptureIntervalMs)

        // 8. Static Engine v3 performance guards across UI sources
        val candidates = listOf(File("src/main/java/com/example/ui"), File("app/src/main/java/com/example/ui"))
        val uiDir = candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate UI source directory")

        // Zero Modifier.composed anywhere in UI!
        val composedViolations = uiDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { it.readText().contains("= composed {") }
            .map { it.name }
            .toList()
        assertTrue("Found slow Modifier.composed in UI files: $composedViolations", composedViolations.isEmpty())

        val motionCode = File(uiDir, "components/RaqeemMotion.kt").readText()
        assertTrue(
            "RaqeemMotion.kt must implement pure ModifierNodeElement<PressBounceNode>",
            motionCode.contains("ModifierNodeElement<PressBounceNode>")
        )

        // Zero full-res live Modifier.blur( calls in Mochy screens (replaced with 80x80 pre-blurred cover bitmaps)
        val mochyAmbientCode = File(uiDir, "screens/mochy/MochyAmbientAndArtwork.kt").readText()
        val mochySearchCode = File(uiDir, "screens/mochy/MochySearchScreen.kt").readText()
        assertFalse("MochyAmbientAndArtwork.kt must not use full-res live .blur(", mochyAmbientCode.contains(".blur("))
        assertFalse("MochySearchScreen.kt must not use full-res live .blur(", mochySearchCode.contains(".blur("))
        assertTrue("MochyAmbientAndArtwork.kt must provide MochyPreBlurredCoverBackdrop", mochyAmbientCode.contains("fun MochyPreBlurredCoverBackdrop("))
        assertTrue("MochySearchScreen.kt must use MochyPreBlurredCoverBackdrop", mochySearchCode.contains("MochyPreBlurredCoverBackdrop("))

        // RaqeemBackdropBlur.kt must not perform redundant stencil clipPath (relies on hardware Modifier.clip)
        val blurCode = File(uiDir, "components/RaqeemBackdropBlur.kt").readText()
        assertFalse("RaqeemBackdropBlur.kt must not duplicate clipPath inside draw()", blurCode.contains("clipPath("))
    }
}
