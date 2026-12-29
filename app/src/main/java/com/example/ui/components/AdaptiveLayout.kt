package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ScreenWidthTier {
    COMPACT,  // < 600.dp (Phones portrait)
    MEDIUM,   // 600.dp .. 839.dp (Foldables unfolded, small tablets, phones landscape)
    EXPANDED  // >= 840.dp (Tablets, ChromeOS, large foldables landscape)
}

@Immutable
data class AdaptiveMetrics(
    val widthTier: ScreenWidthTier,
    val maxWidth: Dp
) {
    val isCompact: Boolean get() = widthTier == ScreenWidthTier.COMPACT
    val isMedium: Boolean get() = widthTier == ScreenWidthTier.MEDIUM
    val isExpanded: Boolean get() = widthTier == ScreenWidthTier.EXPANDED
    val useNavigationRail: Boolean get() = widthTier != ScreenWidthTier.COMPACT
    val useTwoPane: Boolean get() = widthTier == ScreenWidthTier.EXPANDED
    val gridColumns: Int get() = when (widthTier) {
        ScreenWidthTier.COMPACT -> 2
        ScreenWidthTier.MEDIUM -> 3
        ScreenWidthTier.EXPANDED -> 3
    }
    val horizontalPadding: Dp get() = when (widthTier) {
        ScreenWidthTier.COMPACT -> 16.dp
        ScreenWidthTier.MEDIUM -> 24.dp
        ScreenWidthTier.EXPANDED -> 28.dp
    }
}

fun calculateAdaptiveMetrics(maxWidth: Dp): AdaptiveMetrics {
    val tier = when {
        maxWidth >= 840.dp -> ScreenWidthTier.EXPANDED
        maxWidth >= 600.dp -> ScreenWidthTier.MEDIUM
        else -> ScreenWidthTier.COMPACT
    }
    return AdaptiveMetrics(widthTier = tier, maxWidth = maxWidth)
}
