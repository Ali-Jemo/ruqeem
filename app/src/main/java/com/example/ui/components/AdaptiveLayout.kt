package com.example.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ScreenWidthTier {
    NARROW_PHONE, // < 360.dp (Small phones / high DPI / zoomed display)
    COMPACT,      // 360.dp .. 599.dp (Standard & large phones portrait)
    MEDIUM,       // 600.dp .. 839.dp (Foldables unfolded, small tablets, phones landscape)
    EXPANDED,     // 840.dp .. 1199.dp (10"-11" tablets, large foldables landscape)
    LARGE_TABLET  // >= 1200.dp (12.4"-14.6" large tablets, ChromeOS, desktop windows)
}

enum class ScreenHeightTier {
    COMPACT_HEIGHT,  // < 500.dp (Phones in landscape / short split-screen)
    MEDIUM_HEIGHT,   // 500.dp .. 899.dp (Standard portrait phones & landscape tablets)
    EXPANDED_HEIGHT  // >= 900.dp (Large tablets portrait)
}

@Immutable
data class AdaptiveMetrics(
    val widthTier: ScreenWidthTier,
    val maxWidth: Dp,
    val heightTier: ScreenHeightTier = ScreenHeightTier.MEDIUM_HEIGHT,
    val maxHeight: Dp = 800.dp,
    val fontScale: Float = 1f
) {
    val isNarrowPhone: Boolean get() = widthTier == ScreenWidthTier.NARROW_PHONE
    val isCompact: Boolean get() = widthTier == ScreenWidthTier.NARROW_PHONE || widthTier == ScreenWidthTier.COMPACT
    val isMedium: Boolean get() = widthTier == ScreenWidthTier.MEDIUM
    val isExpanded: Boolean get() = widthTier == ScreenWidthTier.EXPANDED || widthTier == ScreenWidthTier.LARGE_TABLET
    val isLargeTablet: Boolean get() = widthTier == ScreenWidthTier.LARGE_TABLET
    val isShortHeight: Boolean get() = heightTier == ScreenHeightTier.COMPACT_HEIGHT
    val isLandscape: Boolean get() = maxWidth > maxHeight
    val isLargeFont: Boolean get() = fontScale >= 1.25f

    val useNavigationRail: Boolean get() = !isCompact
    val useTwoPane: Boolean get() = maxWidth >= 840.dp
    val useWidePlayerLayout: Boolean get() = maxWidth >= 680.dp && (isLandscape || maxWidth >= 840.dp)

    val gridColumns: Int
        get() = when (widthTier) {
            ScreenWidthTier.NARROW_PHONE -> 2
            ScreenWidthTier.COMPACT -> 2
            ScreenWidthTier.MEDIUM -> 3
            ScreenWidthTier.EXPANDED -> 4
            ScreenWidthTier.LARGE_TABLET -> 4
        }

    val homeBlockColumns: Int
        get() = when (widthTier) {
            ScreenWidthTier.NARROW_PHONE, ScreenWidthTier.COMPACT, ScreenWidthTier.MEDIUM -> 1
            ScreenWidthTier.EXPANDED -> 2
            ScreenWidthTier.LARGE_TABLET -> 3
        }

    val audioGridColumns: Int
        get() = when (widthTier) {
            ScreenWidthTier.NARROW_PHONE, ScreenWidthTier.COMPACT -> 2
            ScreenWidthTier.MEDIUM -> 3
            ScreenWidthTier.EXPANDED -> 4
            ScreenWidthTier.LARGE_TABLET -> 5
        }

    val horizontalPadding: Dp
        get() = when (widthTier) {
            ScreenWidthTier.NARROW_PHONE -> 12.dp
            ScreenWidthTier.COMPACT -> 16.dp
            ScreenWidthTier.MEDIUM -> 22.dp
            ScreenWidthTier.EXPANDED -> 28.dp
            ScreenWidthTier.LARGE_TABLET -> 36.dp
        }

    val contentMaxWidth: Dp
        get() = when (widthTier) {
            ScreenWidthTier.NARROW_PHONE, ScreenWidthTier.COMPACT -> 680.dp
            ScreenWidthTier.MEDIUM -> 820.dp
            ScreenWidthTier.EXPANDED -> 1080.dp
            ScreenWidthTier.LARGE_TABLET -> 1280.dp
        }

    val readingMaxWidth: Dp
        get() = when (widthTier) {
            ScreenWidthTier.NARROW_PHONE, ScreenWidthTier.COMPACT -> 680.dp
            ScreenWidthTier.MEDIUM -> 740.dp
            ScreenWidthTier.EXPANDED, ScreenWidthTier.LARGE_TABLET -> 820.dp
        }

    val floatingPillMaxWidth: Dp
        get() = when (widthTier) {
            ScreenWidthTier.NARROW_PHONE, ScreenWidthTier.COMPACT -> maxWidth
            else -> 620.dp
        }

    val twoPaneMasterWidth: Dp
        get() = when (widthTier) {
            ScreenWidthTier.LARGE_TABLET -> 410.dp
            else -> (maxWidth * 0.36f).coerceIn(290.dp, 380.dp)
        }
}

val LocalAdaptiveMetrics = staticCompositionLocalOf {
    calculateAdaptiveMetrics(maxWidth = 390.dp, maxHeight = 844.dp, fontScale = 1f)
}

fun calculateAdaptiveMetrics(
    maxWidth: Dp,
    maxHeight: Dp = 800.dp,
    fontScale: Float = 1f
): AdaptiveMetrics {
    val widthTier = when {
        maxWidth >= 1200.dp -> ScreenWidthTier.LARGE_TABLET
        maxWidth >= 840.dp -> ScreenWidthTier.EXPANDED
        maxWidth >= 600.dp -> ScreenWidthTier.MEDIUM
        maxWidth < 360.dp -> ScreenWidthTier.NARROW_PHONE
        else -> ScreenWidthTier.COMPACT
    }
    val heightTier = when {
        maxHeight < 500.dp -> ScreenHeightTier.COMPACT_HEIGHT
        maxHeight >= 900.dp -> ScreenHeightTier.EXPANDED_HEIGHT
        else -> ScreenHeightTier.MEDIUM_HEIGHT
    }
    return AdaptiveMetrics(
        widthTier = widthTier,
        maxWidth = maxWidth,
        heightTier = heightTier,
        maxHeight = maxHeight,
        fontScale = fontScale
    )
}
