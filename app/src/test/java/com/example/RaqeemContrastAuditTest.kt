package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.components.shouldDrawAmbientFallback
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.KiswahPrimary
import com.example.ui.theme.NajafGoldPrimaryDark
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RaqeemContrastEngine
import com.example.ui.theme.SlatePrimaryDark
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Exhaustive WCAG 2.1 AA/AAA Contrast Audit across all 36 Raqeem ColorSchemes
 * (12 Palettes × Light / Dark / AMOLED) plus adaptive glass compositing edge cases.
 */
class RaqeemContrastAuditTest {

    @Test
    fun `all 36 palette and theme combinations satisfy WCAG AA and AAA contrast invariants`() {
        val modes = listOf(
            Triple("LIGHT", false, false),
            Triple("DARK", true, false),
            Triple("AMOLED", true, true)
        )

        for (palette in PaletteStyle.entries) {
            for ((modeName, isDark, isAmoled) in modes) {
                val scheme = palette.colorScheme(darkTheme = isDark, amoled = isAmoled)
                val tag = "${palette.name}[$modeName]"

                fun assertRatio(label: String, fg: Color, bg: Color, minRatio: Float) {
                    val ratio = RaqeemContrastEngine.contrastRatio(fg, bg)
                    assertTrue(
                        "$tag failed $label contrast: expected >= $minRatio, got ${"%.2f".format(ratio)}",
                        ratio >= minRatio
                    )
                }

                assertRatio("onBackground/background", scheme.onBackground, scheme.background, 7.0f)
                assertRatio("onSurface/surface", scheme.onSurface, scheme.surface, 7.0f)
                assertRatio("onSurface/surfaceVariant", scheme.onSurface, scheme.surfaceVariant, 4.5f)
                assertRatio("onSurfaceVariant/surface", scheme.onSurfaceVariant, scheme.surface, 4.5f)
                assertRatio("onSurfaceVariant/surfaceVariant", scheme.onSurfaceVariant, scheme.surfaceVariant, 4.5f)
                assertRatio("primary/surface", scheme.primary, scheme.surface, 4.5f)
                assertRatio("onPrimary/primary", scheme.onPrimary, scheme.primary, 4.5f)
                assertRatio("onPrimaryContainer/primaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer, 5.0f)
                assertRatio("onSecondary/secondary", scheme.onSecondary, scheme.secondary, 4.5f)
                assertRatio("onSecondaryContainer/secondaryContainer", scheme.onSecondaryContainer, scheme.secondaryContainer, 5.0f)
                assertRatio("onTertiary/tertiary", scheme.onTertiary, scheme.tertiary, 4.5f)
                assertRatio("onTertiaryContainer/tertiaryContainer", scheme.onTertiaryContainer, scheme.tertiaryContainer, 5.0f)
                assertRatio("onError/error", scheme.onError, scheme.error, 4.5f)
            }
        }
    }

    @Test
    fun `adaptive contrast engine prevents white-on-white, black-on-black, and white-on-pastel regressions`() {
        // 1. White surface inside dark hero (previously caused white-on-white!)
        val inkOnWhiteInDarkHero = RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = Color.White,
            backdropColor = EmeraldDeep,
            preferred = Color.White
        )
        assertTrue(
            "White pill inside dark hero must automatically resolve dark ink",
            RaqeemContrastEngine.contrastRatio(inkOnWhiteInDarkHero, Color.White) >= 7.0f
        )

        // 2. Dark card inside light mode (previously caused black-on-black!)
        val inkOnDarkInLightTheme = RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = EmeraldDeep,
            backdropColor = ParchmentSurface,
            preferred = Color(0xFF16211D)
        )
        assertTrue(
            "Dark emerald card in light theme must automatically resolve luminous ink",
            RaqeemContrastEngine.contrastRatio(inkOnDarkInLightTheme, EmeraldDeep) >= 7.0f
        )

        // 3. Bright pastel dark-mode primaries (previously unreadable with hardcoded Color.White!)
        for (pastel in listOf(EmeraldPrimaryDark, NajafGoldPrimaryDark, SlatePrimaryDark, GoldLight)) {
            val resolved = RaqeemContrastEngine.accessibleContentColorFor(
                surfaceColor = pastel,
                preferred = Color.White
            )
            assertTrue(
                "Pastel primary $pastel must resolve >= 4.5:1 dark ink instead of white-on-pastel",
                RaqeemContrastEngine.contrastRatio(resolved, pastel) >= 4.5f
            )
        }

        // 4. Translucent white glass pill over dark hero must keep crisp light ink
        val translucentOverHero = RaqeemContrastEngine.resolveCompositedSurface(
            surfaceColor = Color.White.copy(alpha = 0.16f),
            backdropColor = EmeraldDeep
        )
        val inkOverTranslucentHero = RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = translucentOverHero,
            preferred = Color.White
        )
        assertTrue(
            "Translucent white overlay over dark hero must keep high-contrast white ink",
            RaqeemContrastEngine.contrastRatio(inkOverTranslucentHero, translucentOverHero) >= 6.0f
        )

        // 5. ensureReadableAccent adjusts faint gold on light card and dark obsidian on dark card
        val readableGoldOnLight = RaqeemContrastEngine.ensureReadableAccent(GoldLight, ParchmentSurface)
        assertTrue(
            "Gold accent on light surface must auto-darken to >= 4.5:1",
            RaqeemContrastEngine.contrastRatio(readableGoldOnLight, ParchmentSurface) >= 4.5f
        )
        val readableObsidianOnDark = RaqeemContrastEngine.ensureReadableAccent(KiswahPrimary, Color(0xFF0D1013))
        assertTrue(
            "Obsidian accent on dark surface must auto-brighten to >= 4.5:1",
            RaqeemContrastEngine.contrastRatio(readableObsidianOnDark, Color(0xFF0D1013)) >= 4.5f
        )
    }

    @Test
    fun `backdrop blur ambient fallback never leaks white wallpaper into dark heroes or translucent pills`() {
        val lightBg = Color(0xFFF2F5F3)
        val darkBg = Color(0xFF0D1013)

        // 1. Translucent hero pills (0.14f, 0.16f, 0.17f) MUST NEVER blit root ambient wallpaper
        for (alpha in listOf(0.14f, 0.16f, 0.17f, 0.35f, 0.50f)) {
            assertFalse(
                "Translucent pill (alpha=$alpha) must show its real parent, never root ambient bitmap",
                shouldDrawAmbientFallback(
                    resolvedAlpha = alpha,
                    surfaceBackdrop = EmeraldDeep,
                    rootBackground = lightBg,
                    isDarkTheme = false,
                    hasExplicitSource = false,
                    preferOverlaySource = true,
                    hasLiveOverlayState = true
                )
            )
            // Even when surfaceBackdrop was not overridden!
            assertFalse(
                "Translucent pill (alpha=$alpha) without explicit backdrop must still block ambient bitmap",
                shouldDrawAmbientFallback(
                    resolvedAlpha = alpha,
                    surfaceBackdrop = lightBg,
                    rootBackground = lightBg,
                    isDarkTheme = false,
                    hasExplicitSource = false,
                    preferOverlaySource = false,
                    hasLiveOverlayState = false
                )
            )
        }

        // 2. Any surface inside a dark emerald hero during Light Mode must NEVER blit white ambient bitmap
        assertFalse(
            "Dark hero inside Light Mode must block opposite-polarity ambient fallback",
            shouldDrawAmbientFallback(
                resolvedAlpha = 0.86f,
                surfaceBackdrop = EmeraldDeep,
                rootBackground = lightBg,
                isDarkTheme = false,
                hasExplicitSource = false,
                preferOverlaySource = false,
                hasLiveOverlayState = false
            )
        )

        // 3. Any surface inside a light sheet during Dark Mode must NEVER blit dark ambient bitmap
        assertFalse(
            "Light surface inside Dark Mode must block opposite-polarity ambient fallback",
            shouldDrawAmbientFallback(
                resolvedAlpha = 0.86f,
                surfaceBackdrop = ParchmentSurface,
                rootBackground = darkBg,
                isDarkTheme = true,
                hasExplicitSource = false,
                preferOverlaySource = false,
                hasLiveOverlayState = false
            )
        )

        // 4. Normal frosted glass cards on root canvas keep pre-baked ambient frosted glass
        assertTrue(
            "Standard Light Mode card on root canvas should draw ambient frosted glass",
            shouldDrawAmbientFallback(
                resolvedAlpha = 0.86f,
                surfaceBackdrop = lightBg,
                rootBackground = lightBg,
                isDarkTheme = false,
                hasExplicitSource = false,
                preferOverlaySource = false,
                hasLiveOverlayState = false
            )
        )
        assertTrue(
            "Standard Dark Mode card on root canvas should draw ambient frosted glass",
            shouldDrawAmbientFallback(
                resolvedAlpha = 0.80f,
                surfaceBackdrop = darkBg,
                rootBackground = darkBg,
                isDarkTheme = true,
                hasExplicitSource = false,
                preferOverlaySource = false,
                hasLiveOverlayState = false
            )
        )
    }
}
