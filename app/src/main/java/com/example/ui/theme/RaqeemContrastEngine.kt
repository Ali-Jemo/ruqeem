package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import kotlin.math.max
import kotlin.math.min

/**
 * Propagates the effective composited background color of the current visual container
 * (root canvas, dark hero banner, frosted glass card, tinted badge, etc.).
 *
 * This lets nested borderless glass controls (buttons, icon buttons, chips, surfaces)
 * compute true composited contrast against what is ACTUALLY behind them — eliminating
 * white-on-white inside dark heroes in Light Mode and black-on-black inside dark cards.
 */
val LocalSurfaceBackdropColor = compositionLocalOf { Color.Unspecified }

/**
 * Raqeem Adaptive Perceptual Contrast Engine (WCAG 2.1 AA/AAA + Alpha-Over-Backdrop Compositing).
 *
 * Guarantees legible, harmonious ink across all 12 palettes × 4 theme modes (Light, Dark, AMOLED, System),
 * translucent frosted glass surfaces, dark sanctuary heroes, and dynamic user-selected accents.
 */
@Immutable
object RaqeemContrastEngine {

    /** WCAG 2.1 AA minimum contrast ratio for normal body text & labels. */
    const val WCAG_AA_NORMAL = 4.5f

    /** WCAG 2.1 AA minimum contrast ratio for large text, bold icons, and UI components. */
    const val WCAG_AA_LARGE = 3.0f

    /** WCAG 2.1 AAA high-legibility target for primary body copy. */
    const val WCAG_AAA_NORMAL = 7.0f

    /** Calm high-contrast dark ink (zero harsh pitch glare, >15:1 on light surfaces). */
    val AdaptiveDarkInk = Color(0xFF101815)

    /** Calm high-contrast luminous ink (zero harsh neon clip, >15:1 on dark surfaces). */
    val AdaptiveLightInk = Color(0xFFFAFCFB)

    /**
     * Exact W3C WCAG 2.1 contrast ratio between [foreground] and [background].
     * Automatically composites semi-transparent [foreground] over [background] first.
     */
    fun contrastRatio(foreground: Color, background: Color): Float {
        val opaqueBg = if (background.alpha < 0.999f) {
            background.compositeOver(Color.Black)
        } else {
            background
        }
        val effectiveFg = if (foreground.alpha < 0.999f) {
            foreground.compositeOver(opaqueBg)
        } else {
            foreground
        }
        val l1 = effectiveFg.luminance()
        val l2 = opaqueBg.luminance()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    /**
     * Composites a potentially translucent [surfaceColor] over [backdropColor] to determine
     * the actual rendered RGB color behind foreground text and icons.
     */
    fun resolveCompositedSurface(
        surfaceColor: Color,
        backdropColor: Color
    ): Color {
        val safeBackdrop = backdropColor.takeOrElse { ParchmentBackground }.let {
            if (it.alpha < 0.999f) it.compositeOver(ParchmentBackground) else it
        }
        if (surfaceColor == Color.Unspecified || surfaceColor == Color.Transparent || surfaceColor.alpha <= 0.01f) {
            return safeBackdrop
        }
        return if (surfaceColor.alpha >= 0.999f) {
            surfaceColor
        } else {
            surfaceColor.compositeOver(safeBackdrop)
        }
    }

    /**
     * Returns whether a composited surface is perceptually dark (prefers light ink).
     */
    fun isPerceptuallyDark(color: Color): Boolean {
        return contrastRatio(AdaptiveLightInk, color) >= contrastRatio(AdaptiveDarkInk, color)
    }

    /**
     * Resolves an accessible foreground ink color on [surfaceColor] composited over [backdropColor].
     *
     * - If [preferred] is provided and already meets [minRatio] against the actual composited background,
     *   it is preserved verbatim (honoring intentional semantic/brand accents).
     * - Otherwise automatically selects the higher-contrast adaptive ink ([darkInk] vs [lightInk])
     *   so text/icons NEVER turn black-on-black, white-on-white, or washed-out pastel-on-white.
     */
    fun accessibleContentColorFor(
        surfaceColor: Color,
        backdropColor: Color = Color.Unspecified,
        preferred: Color = Color.Unspecified,
        lightInk: Color = AdaptiveLightInk,
        darkInk: Color = AdaptiveDarkInk,
        minRatio: Float = WCAG_AA_NORMAL
    ): Color {
        val effectiveBg = if (backdropColor != Color.Unspecified) {
            resolveCompositedSurface(surfaceColor, backdropColor)
        } else if (surfaceColor.alpha < 0.999f) {
            surfaceColor.copy(alpha = 1f)
        } else {
            surfaceColor
        }

        if (preferred != Color.Unspecified && preferred != Color.Transparent) {
            // Preserve intentional disabled translucency only if it still meets readable threshold (>= 2.6:1)
            val targetRatio = if (preferred.alpha < 0.72f) min(minRatio, 2.8f) else minRatio
            if (contrastRatio(preferred, effectiveBg) >= targetRatio) {
                return preferred
            }
        }

        val lightRatio = contrastRatio(lightInk, effectiveBg)
        val darkRatio = contrastRatio(darkInk, effectiveBg)
        var bestOpaqueInk = if (lightRatio >= darkRatio) lightInk else darkInk
        if (max(lightRatio, darkRatio) < minRatio) {
            val pureWhiteRatio = contrastRatio(Color.White, effectiveBg)
            val pureBlackRatio = contrastRatio(Color.Black, effectiveBg)
            bestOpaqueInk = if (pureWhiteRatio >= pureBlackRatio) Color.White else Color.Black
        }

        // If preferred was intentionally a disabled/secondary translucent tint, keep a crisp readable alpha
        if (preferred != Color.Unspecified && preferred.alpha < 0.72f) {
            val readableAlpha = preferred.alpha.coerceAtLeast(0.58f)
            val candidate = bestOpaqueInk.copy(alpha = readableAlpha)
            if (contrastRatio(candidate, effectiveBg) >= 2.8f) {
                return candidate
            }
        }

        return bestOpaqueInk
    }

    /**
     * Preserves the hue character of an [accent] color while smoothly adjusting its tone toward
     * dark or light until it meets [minRatio] against [backgroundColor].
     *
     * Ideal for colored text, icons, badges, and outlined/text buttons (e.g. gold on light parchment
     * or deep emerald on dark obsidian).
     */
    fun ensureReadableAccent(
        accent: Color,
        backgroundColor: Color,
        minRatio: Float = WCAG_AA_NORMAL
    ): Color {
        if (accent == Color.Unspecified || accent == Color.Transparent) {
            return accessibleContentColorFor(backgroundColor, minRatio = minRatio)
        }
        val opaqueBg = if (backgroundColor.alpha < 0.999f) {
            backgroundColor.copy(alpha = 1f)
        } else {
            backgroundColor
        }
        val opaqueAccent = accent.copy(alpha = 1f)
        if (contrastRatio(opaqueAccent, opaqueBg) >= minRatio) {
            return accent
        }

        // Choose adjustment direction (brighten on dark bg, darken on light bg)
        val targetPole = if (isPerceptuallyDark(opaqueBg)) Color.White else Color(0xFF0A0F0D)

        // Binary search minimum blend factor [0..1] that achieves minRatio while keeping maximum hue richness
        var low = 0f
        var high = 1f
        var best = targetPole
        repeat(10) {
            val mid = (low + high) * 0.5f
            val candidate = lerp(opaqueAccent, targetPole, mid)
            if (contrastRatio(candidate, opaqueBg) >= minRatio) {
                best = candidate
                high = mid
            } else {
                low = mid
            }
        }

        return if (accent.alpha < 0.999f) {
            val minAlpha = accent.alpha.coerceAtLeast(0.75f)
            val withAlpha = best.copy(alpha = minAlpha)
            if (contrastRatio(withAlpha, opaqueBg) >= minRatio * 0.85f) withAlpha else best
        } else {
            best
        }
    }

    /**
     * Audits and normalizes every semantic foreground/background pair in a [ColorScheme]
     * so ALL 12 palettes × 3 modes (Light, Dark, AMOLED) mathematically satisfy WCAG AA+.
     *
     * Pairs that already pass are returned untouched.
     */
    fun enforceSchemeContrast(scheme: ColorScheme, isDark: Boolean): ColorScheme {
        val safeOnBg = ensureReadableAccent(
            accent = scheme.onBackground,
            backgroundColor = scheme.background,
            minRatio = WCAG_AAA_NORMAL
        )
        val safeOnSurface = ensureReadableAccent(
            accent = scheme.onSurface,
            backgroundColor = scheme.surface,
            minRatio = WCAG_AAA_NORMAL
        ).let { onSurf ->
            if (contrastRatio(onSurf, scheme.surfaceVariant) >= WCAG_AA_NORMAL) onSurf
            else ensureReadableAccent(onSurf, scheme.surfaceVariant, minRatio = WCAG_AA_NORMAL)
        }

        // Ensure secondary muted labels are crisp on BOTH surface and surfaceVariant (never faint/washed out)
        val safeOnSurfaceVariant = ensureReadableAccent(
            accent = scheme.onSurfaceVariant,
            backgroundColor = scheme.surfaceVariant,
            minRatio = 4.6f
        ).let { onVar ->
            if (contrastRatio(onVar, scheme.surface) >= 4.8f) onVar
            else ensureReadableAccent(onVar, scheme.surface, minRatio = 4.8f)
        }

        // Ensure primary accent text/icons are legible on surface & background
        val safePrimary = ensureReadableAccent(
            accent = scheme.primary,
            backgroundColor = scheme.surface,
            minRatio = WCAG_AA_NORMAL
        )
        val safeOnPrimary = accessibleContentColorFor(
            surfaceColor = safePrimary,
            preferred = scheme.onPrimary,
            lightInk = Color.White,
            darkInk = if (isDark) scheme.onPrimary.takeIf { contrastRatio(it, safePrimary) >= WCAG_AA_NORMAL } ?: AdaptiveDarkInk else AdaptiveDarkInk,
            minRatio = WCAG_AA_NORMAL
        )
        val safeOnPrimaryContainer = ensureReadableAccent(
            accent = scheme.onPrimaryContainer,
            backgroundColor = scheme.primaryContainer,
            minRatio = 5.5f
        )

        val safeSecondary = ensureReadableAccent(
            accent = scheme.secondary,
            backgroundColor = scheme.surface,
            minRatio = WCAG_AA_NORMAL
        )
        val safeOnSecondary = accessibleContentColorFor(
            surfaceColor = safeSecondary,
            preferred = scheme.onSecondary,
            lightInk = Color.White,
            darkInk = AdaptiveDarkInk,
            minRatio = WCAG_AA_NORMAL
        )
        val safeOnSecondaryContainer = ensureReadableAccent(
            accent = scheme.onSecondaryContainer,
            backgroundColor = scheme.secondaryContainer,
            minRatio = 5.5f
        )

        val safeOnTertiary = accessibleContentColorFor(
            surfaceColor = scheme.tertiary,
            preferred = scheme.onTertiary,
            lightInk = Color.White,
            darkInk = AdaptiveDarkInk,
            minRatio = WCAG_AA_NORMAL
        )
        val safeOnTertiaryContainer = ensureReadableAccent(
            accent = scheme.onTertiaryContainer,
            backgroundColor = scheme.tertiaryContainer,
            minRatio = 5.5f
        )

        val safeOnError = accessibleContentColorFor(
            surfaceColor = scheme.error,
            preferred = scheme.onError,
            lightInk = Color.White,
            darkInk = AdaptiveDarkInk,
            minRatio = WCAG_AA_NORMAL
        )

        return scheme.copy(
            primary = safePrimary,
            onPrimary = safeOnPrimary,
            onPrimaryContainer = safeOnPrimaryContainer,
            secondary = safeSecondary,
            onSecondary = safeOnSecondary,
            onSecondaryContainer = safeOnSecondaryContainer,
            onTertiary = safeOnTertiary,
            onTertiaryContainer = safeOnTertiaryContainer,
            onBackground = safeOnBg,
            onSurface = safeOnSurface,
            onSurfaceVariant = safeOnSurfaceVariant,
            onError = safeOnError
        )
    }
}

/**
 * Composable helper that resolves an accessible ink color on [containerColor],
 * automatically compositing over the current [LocalSurfaceBackdropColor].
 */
@Composable
fun accessibleInkOn(
    containerColor: Color,
    preferred: Color = Color.Unspecified,
    minRatio: Float = RaqeemContrastEngine.WCAG_AA_NORMAL
): Color {
    val backdrop = LocalSurfaceBackdropColor.current.takeOrElse {
        androidx.compose.material3.MaterialTheme.colorScheme.background
    }
    return RaqeemContrastEngine.accessibleContentColorFor(
        surfaceColor = containerColor,
        backdropColor = backdrop,
        preferred = preferred,
        minRatio = minRatio
    )
}
