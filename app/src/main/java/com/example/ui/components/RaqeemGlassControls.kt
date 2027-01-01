package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SelectableChipElevation
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.UiSurfaceStyle
import com.example.ui.theme.LocalSurfaceBackdropColor
import com.example.ui.theme.LocalUiSurfaceStyle
import com.example.ui.theme.RaqeemContrastEngine

private val CachedStyleShapes16: Array<RoundedCornerShape> = Array(UiSurfaceStyle.entries.size) { idx ->
    RoundedCornerShape(UiSurfaceStyle.entries[idx].resolveCornerRadius(16.dp))
}
private val CachedStyleShapes14: Array<RoundedCornerShape> = Array(UiSurfaceStyle.entries.size) { idx ->
    RoundedCornerShape(UiSurfaceStyle.entries[idx].resolveCornerRadius(14.dp))
}

internal fun UiSurfaceStyle.cachedGlassShape16(): Shape = CachedStyleShapes16[ordinal]
internal fun UiSurfaceStyle.cachedGlassShape14(): Shape = CachedStyleShapes14[ordinal]

/**
 * Resolves the effective composited background of a frosted glass control over the active
 * [LocalSurfaceBackdropColor] (or theme background fallback).
 */
@Composable
private fun rememberGlassBackdrop(colorScheme: ColorScheme): Color {
    return LocalSurfaceBackdropColor.current.takeOrElse { colorScheme.background }
}

/**
 * Resolves an accessible content color for a [RaqeemGlassSurface] by evaluating contrast against
 * the ACTUAL composited surface color (fixing Material3 contentColorFor() fallbacks on custom
 * and alpha-tinted colors that previously caused black-on-black / white-on-white).
 */
private fun resolveGlassSurfaceContentColor(
    compositedBg: Color,
    requestedContentColor: Color,
    colorScheme: ColorScheme
): Color {
    val lightInk = if (colorScheme.background.luminance() < 0.3f) {
        colorScheme.onSurface
    } else {
        RaqeemContrastEngine.AdaptiveLightInk
    }
    val darkInk = if (colorScheme.background.luminance() >= 0.3f) {
        colorScheme.onSurface
    } else {
        RaqeemContrastEngine.AdaptiveDarkInk
    }
    return RaqeemContrastEngine.accessibleContentColorFor(
        surfaceColor = compositedBg,
        preferred = requestedContentColor,
        lightInk = lightInk,
        darkInk = darkInk,
        minRatio = RaqeemContrastEngine.WCAG_AA_NORMAL
    )
}

/**
 * Drop-in borderless GPU Backdrop-Blurred Button replacing Material3 Button.
 * Respects semantic [colors] while enforcing WCAG AA adaptive ink contrast against the
 * actual composited glass surface across all 12 palettes × 4 theme modes.
 */
@Composable
fun RaqeemGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = LocalUiSurfaceStyle.current.cachedGlassShape16(),
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val backdrop = rememberGlassBackdrop(colorScheme)
    val backdropIsDark = RaqeemContrastEngine.isPerceptuallyDark(backdrop)
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val rawContainer = if (enabled) colors.containerColor else colors.disabledContainerColor
    val rawContent = if (enabled) colors.contentColor else colors.disabledContentColor
    val baseTint = if (rawContainer == Color.Transparent || rawContainer == Color.Unspecified) {
        if (backdropIsDark) Color(0xFF1E262A) else if (isDark) colorScheme.surfaceVariant else colorScheme.surface
    } else {
        rawContainer
    }
    val resolvedAlpha = when {
        !enabled -> 0.42f
        rawContainer == Color.Transparent -> if (backdropIsDark) 0.56f else 0.72f
        else -> if (isDark) 0.88f else 0.92f
    }
    val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = baseTint.copy(alpha = resolvedAlpha),
        backdropColor = backdrop
    )
    val resolvedContent = if (enabled) {
        RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = compositedBg,
            preferred = rawContent,
            minRatio = RaqeemContrastEngine.WCAG_AA_NORMAL
        )
    } else {
        RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = compositedBg,
            preferred = rawContent.copy(alpha = 0.62f),
            minRatio = RaqeemContrastEngine.WCAG_AA_LARGE
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(
                minWidth = ButtonDefaults.MinWidth,
                minHeight = ButtonDefaults.MinHeight
            )
            .pressBounce(actualInteraction, pressedScale = 0.965f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = baseTint,
                tintAlpha = resolvedAlpha
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = resolvedContent.copy(alpha = 0.24f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.CONFIRM)
                    onClick()
                }
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
            LocalSurfaceBackdropColor provides compositedBg
        ) {
            ProvideTextStyle(value = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

/**
 * Drop-in borderless GPU Backdrop-Blurred Button replacing Material3 OutlinedButton.
 * Strips ALL borders and enforces WCAG AA accent contrast against the frosted glass fill.
 */
@Composable
fun RaqeemGlassOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = LocalUiSurfaceStyle.current.cachedGlassShape16(),
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val backdrop = rememberGlassBackdrop(colorScheme)
    val backdropIsDark = RaqeemContrastEngine.isPerceptuallyDark(backdrop)
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val rawContainer = if (enabled) colors.containerColor else colors.disabledContainerColor
    val rawContent = if (enabled) {
        if (colors.contentColor == Color.Unspecified) colorScheme.primary else colors.contentColor
    } else {
        colors.disabledContentColor
    }
    val baseTint = if (rawContainer == Color.Transparent || rawContainer == Color.Unspecified) {
        if (backdropIsDark && !isDark) {
            Color.White.copy(alpha = 0.16f)
        } else if (isDark) {
            colorScheme.surfaceVariant
        } else {
            colorScheme.surface
        }
    } else {
        rawContainer
    }
    val tintAlpha = if (!enabled) {
        0.38f
    } else if (backdropIsDark && !isDark && (rawContainer == Color.Transparent || rawContainer == Color.Unspecified)) {
        0.18f
    } else if (isDark) {
        0.64f
    } else {
        0.78f
    }
    val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = baseTint.copy(alpha = tintAlpha),
        backdropColor = backdrop
    )
    val resolvedContent = if (enabled) {
        RaqeemContrastEngine.ensureReadableAccent(
            accent = rawContent,
            backgroundColor = compositedBg,
            minRatio = RaqeemContrastEngine.WCAG_AA_NORMAL
        )
    } else {
        RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = compositedBg,
            preferred = rawContent.copy(alpha = 0.58f),
            minRatio = RaqeemContrastEngine.WCAG_AA_LARGE
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(
                minWidth = ButtonDefaults.MinWidth,
                minHeight = ButtonDefaults.MinHeight
            )
            .pressBounce(actualInteraction, pressedScale = 0.965f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = baseTint.copy(alpha = 1f),
                tintAlpha = tintAlpha
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = resolvedContent.copy(alpha = 0.22f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.LIGHT_TAP)
                    onClick()
                }
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
            LocalSurfaceBackdropColor provides compositedBg
        ) {
            ProvideTextStyle(value = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

/**
 * Drop-in borderless GPU Backdrop-Blurred Button replacing Material3 FilledTonalButton & ElevatedButton.
 */
@Composable
fun RaqeemGlassTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = LocalUiSurfaceStyle.current.cachedGlassShape16(),
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val backdrop = rememberGlassBackdrop(colorScheme)
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val rawContainer = if (enabled) colors.containerColor else colors.disabledContainerColor
    val rawContent = if (enabled) colors.contentColor else colors.disabledContentColor
    val baseTint = if (rawContainer == Color.Transparent || rawContainer == Color.Unspecified) {
        colorScheme.primaryContainer
    } else {
        rawContainer
    }
    val tintAlpha = if (!enabled) 0.40f else if (isDark) 0.72f else 0.82f
    val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = baseTint.copy(alpha = tintAlpha),
        backdropColor = backdrop
    )
    val resolvedContent = if (enabled) {
        RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = compositedBg,
            preferred = rawContent,
            minRatio = RaqeemContrastEngine.WCAG_AA_NORMAL
        )
    } else {
        RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = compositedBg,
            preferred = rawContent.copy(alpha = 0.58f),
            minRatio = RaqeemContrastEngine.WCAG_AA_LARGE
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(
                minWidth = ButtonDefaults.MinWidth,
                minHeight = ButtonDefaults.MinHeight
            )
            .pressBounce(actualInteraction, pressedScale = 0.965f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = baseTint,
                tintAlpha = tintAlpha
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = resolvedContent.copy(alpha = 0.22f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.LIGHT_TAP)
                    onClick()
                }
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
            LocalSurfaceBackdropColor provides compositedBg
        ) {
            ProvideTextStyle(value = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

/**
 * Drop-in borderless GPU Backdrop-Blurred Button replacing Material3 TextButton.
 */
@Composable
fun RaqeemGlassTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = LocalUiSurfaceStyle.current.cachedGlassShape14(),
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val backdrop = rememberGlassBackdrop(colorScheme)
    val backdropIsDark = RaqeemContrastEngine.isPerceptuallyDark(backdrop)
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()
    val rawContent = if (enabled) colors.contentColor else colors.disabledContentColor
    val isDarkHeroInLightTheme = backdropIsDark && !isDark
    val baseTint = when {
        isDarkHeroInLightTheme -> Color.White
        isDark -> colorScheme.surfaceVariant
        else -> colorScheme.surface
    }
    val tintAlpha = when {
        !enabled -> 0.24f
        isDarkHeroInLightTheme -> 0.14f
        isDark -> 0.48f
        else -> 0.64f
    }
    val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = baseTint.copy(alpha = tintAlpha),
        backdropColor = backdrop
    )
    val resolvedContent = if (enabled) {
        RaqeemContrastEngine.ensureReadableAccent(
            accent = rawContent,
            backgroundColor = compositedBg,
            minRatio = RaqeemContrastEngine.WCAG_AA_NORMAL
        )
    } else {
        RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = compositedBg,
            preferred = rawContent.copy(alpha = 0.58f),
            minRatio = RaqeemContrastEngine.WCAG_AA_LARGE
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
            .pressBounce(actualInteraction, pressedScale = 0.96f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = baseTint,
                tintAlpha = tintAlpha
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = resolvedContent.copy(alpha = 0.20f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.LIGHT_TAP)
                    onClick()
                }
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
            LocalSurfaceBackdropColor provides compositedBg
        ) {
            ProvideTextStyle(value = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

/**
 * Drop-in borderless circular GPU Backdrop-Blurred IconButton replacing Material3 IconButton.
 * Context-aware: adapts its glass tint automatically when placed inside dark sanctuary headers
 * during Light Mode so white icons NEVER wash out onto a white circle.
 */
@Composable
fun RaqeemGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val backdrop = rememberGlassBackdrop(colorScheme)
    val backdropIsDark = RaqeemContrastEngine.isPerceptuallyDark(backdrop)
    val currentInk = LocalContentColor.current
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val hasExplicitContainer = colors.containerColor != Color.Transparent && colors.containerColor != Color.Unspecified
    val requestedInk = if (enabled) {
        if (colors.contentColor == Color.Unspecified) currentInk else colors.contentColor
    } else {
        colors.disabledContentColor
    }
    // Detect dark hero / dark overlay context even when app theme is Light Mode
    val inDarkContext = backdropIsDark || (!isDark && !hasExplicitContainer && requestedInk.luminance() > 0.72f)

    val baseTint = when {
        hasExplicitContainer -> colors.containerColor
        inDarkContext && !isDark -> Color.White
        isDark -> colorScheme.surfaceVariant
        else -> colorScheme.surface
    }
    val tintAlpha = when {
        !enabled -> 0.24f
        hasExplicitContainer -> if (isDark) 0.72f else 0.80f
        inDarkContext && !isDark -> 0.16f
        isDark -> 0.50f
        else -> 0.66f
    }
    val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = baseTint.copy(alpha = tintAlpha),
        backdropColor = if (inDarkContext && !backdropIsDark) Color(0xFF102A22) else backdrop
    )
    val fgColor = if (enabled) {
        RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = compositedBg,
            preferred = requestedInk,
            minRatio = RaqeemContrastEngine.WCAG_AA_LARGE
        )
    } else {
        RaqeemContrastEngine.accessibleContentColorFor(
            surfaceColor = compositedBg,
            preferred = requestedInk.copy(alpha = 0.52f),
            minRatio = 2.6f
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pressBounce(actualInteraction, pressedScale = 0.90f)
            .raqeemBackdropBlur(
                shape = CircleShape,
                tintColor = baseTint,
                tintAlpha = tintAlpha,
                specularHighlight = !(inDarkContext && !isDark)
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = fgColor.copy(alpha = 0.22f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.LIGHT_TAP)
                    onClick()
                }
            )
            .padding(6.dp)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides fgColor,
            LocalSurfaceBackdropColor provides compositedBg
        ) {
            content()
        }
    }
}

/**
 * Drop-in borderless circular GPU Backdrop-Blurred IconButton replacing Material3 FilledTonalIconButton.
 */
@Composable
fun RaqeemGlassFilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val backdrop = rememberGlassBackdrop(colorScheme)
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()
    val rawTint = if (enabled) colors.containerColor else colors.disabledContainerColor
    val resolvedTint = if (rawTint == Color.Transparent || rawTint == Color.Unspecified) {
        colorScheme.primaryContainer
    } else {
        rawTint
    }
    val tintAlpha = if (!enabled) 0.38f else if (isDark) 0.72f else 0.82f
    val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = resolvedTint.copy(alpha = tintAlpha),
        backdropColor = backdrop
    )
    val rawFg = if (enabled) colors.contentColor else colors.disabledContentColor
    val fgColor = RaqeemContrastEngine.accessibleContentColorFor(
        surfaceColor = compositedBg,
        preferred = rawFg,
        minRatio = if (enabled) RaqeemContrastEngine.WCAG_AA_LARGE else 2.6f
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pressBounce(actualInteraction, pressedScale = 0.92f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = resolvedTint,
                tintAlpha = tintAlpha
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = fgColor.copy(alpha = 0.24f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.LIGHT_TAP)
                    onClick()
                }
            )
            .padding(6.dp)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides fgColor,
            LocalSurfaceBackdropColor provides compositedBg
        ) {
            content()
        }
    }
}

/**
 * Drop-in borderless GPU Backdrop-Blurred FilterChip replacing Material3 FilterChip.
 * Always forces border = null and automatically selects WCAG AA contrasting ink
 * (eliminating white-on-pastel-primary in all 12 Dark/AMOLED themes).
 */
@Composable
fun RaqeemGlassFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = CircleShape,
    colors: SelectableChipColors = FilterChipDefaults.filterChipColors(),
    elevation: SelectableChipElevation? = null,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val backdrop = rememberGlassBackdrop(colorScheme)
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val targetTint = if (selected) {
        colorScheme.primary
    } else if (isDark) {
        colorScheme.surfaceVariant
    } else {
        colorScheme.surface
    }
    val animTint by animateColorAsState(
        targetValue = targetTint,
        animationSpec = tween(180),
        label = "glassFilterChipTint"
    )
    val tintAlpha = if (selected) {
        if (isDark) 0.90f else 0.94f
    } else {
        if (isDark) 0.70f else 0.80f
    }
    val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = targetTint.copy(alpha = tintAlpha),
        backdropColor = backdrop
    )
    val preferredFg = when {
        !enabled -> colorScheme.onSurface.copy(alpha = 0.56f)
        selected -> colorScheme.onPrimary
        else -> colorScheme.onSurface
    }
    val fgColor = RaqeemContrastEngine.accessibleContentColorFor(
        surfaceColor = compositedBg,
        preferred = preferredFg,
        minRatio = if (enabled) RaqeemContrastEngine.WCAG_AA_NORMAL else RaqeemContrastEngine.WCAG_AA_LARGE
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .pressBounce(actualInteraction, pressedScale = 0.96f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = animTint,
                tintAlpha = tintAlpha
            )
            .clickable(
                enabled = enabled,
                role = Role.Tab,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = fgColor.copy(alpha = 0.22f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.SELECTION)
                    onClick()
                }
            )
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides fgColor,
            LocalSurfaceBackdropColor provides compositedBg
        ) {
            ProvideTextStyle(
                value = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (leadingIcon != null) leadingIcon()
                    label()
                    if (trailingIcon != null) trailingIcon()
                }
            }
        }
    }
}

/**
 * Drop-in borderless GPU Backdrop-Blurred TextField replacing Material3 OutlinedTextField.
 * Strips all 4 outline borders, wraps the input in frosted GPU backdrop blur, and enforces
 * crisp text/placeholder/label contrast against the field surface.
 */
@Composable
fun RaqeemGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = LocalUiSurfaceStyle.current.cachedGlassShape16(),
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors()
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val backdrop = rememberGlassBackdrop(colorScheme)
    val fieldTint = if (isDark) colorScheme.surfaceVariant else colorScheme.surface
    val fieldAlpha = if (isDark) 0.80f else 0.88f
    val compositedField = RaqeemContrastEngine.resolveCompositedSurface(
        surfaceColor = fieldTint.copy(alpha = fieldAlpha),
        backdropColor = backdrop
    )
    val safeText = RaqeemContrastEngine.accessibleContentColorFor(
        surfaceColor = compositedField,
        preferred = colorScheme.onSurface,
        minRatio = RaqeemContrastEngine.WCAG_AAA_NORMAL
    )
    val safeMuted = RaqeemContrastEngine.ensureReadableAccent(
        accent = colorScheme.onSurfaceVariant,
        backgroundColor = compositedField,
        minRatio = RaqeemContrastEngine.WCAG_AA_NORMAL
    )
    val safeAccent = RaqeemContrastEngine.ensureReadableAccent(
        accent = colorScheme.primary,
        backgroundColor = compositedField,
        minRatio = RaqeemContrastEngine.WCAG_AA_NORMAL
    )

    val borderlessColors = colors.copy(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        focusedTextColor = safeText,
        unfocusedTextColor = safeText,
        focusedPlaceholderColor = safeMuted,
        unfocusedPlaceholderColor = safeMuted,
        focusedLabelColor = safeAccent,
        unfocusedLabelColor = safeMuted,
        focusedLeadingIconColor = safeAccent,
        unfocusedLeadingIconColor = safeMuted,
        focusedTrailingIconColor = safeMuted,
        unfocusedTrailingIconColor = safeMuted,
        cursorColor = safeAccent
    )
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.raqeemBackdropBlur(
            shape = shape,
            tintColor = fieldTint,
            tintAlpha = fieldAlpha
        ),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        shape = shape,
        colors = borderlessColors
    )
}

/**
 * Drop-in borderless GPU Backdrop-Blurred clickable Surface (replaces Material3 clickable Surface
 * for pills, segmented tabs, action chips, and interactive cards across all screens).
 *
 * Automatically resolves WCAG AA content color against the ACTUAL composited surface over
 * [LocalSurfaceBackdropColor] and propagates the new backdrop down to child controls.
 */
@Composable
fun RaqeemGlassSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = androidx.compose.ui.graphics.RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = androidx.compose.material3.contentColorFor(color),
    tonalElevation: androidx.compose.ui.unit.Dp = 0.dp,
    shadowElevation: androidx.compose.ui.unit.Dp = 0.dp,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val rawBackdrop = rememberGlassBackdrop(colorScheme)
    val inferredDarkHeroPill = !isDark &&
        rawBackdrop == colorScheme.background &&
        color.alpha in 0.04f..0.38f &&
        color.luminance() > 0.85f &&
        (contentColor == Color.Unspecified || contentColor.luminance() > 0.70f)
    val backdrop = if (inferredDarkHeroPill) Color(0xFF102A22) else rawBackdrop
    val hasLiveRecordedOverlay = LocalOverlayBackdropState.current?.let {
        it.isLiveOverlayCapable && it.hardwareBlurReady && it.hasRecorded
    } == true
    val isNeutralSurface = color == colorScheme.surface || color == colorScheme.surfaceVariant || color == colorScheme.background

    when {
        // 1. Fully transparent container
        color == Color.Transparent || color.alpha <= 0.01f -> {
            val safeContent = resolveGlassSurfaceContentColor(backdrop, contentColor, colorScheme)
            androidx.compose.material3.Surface(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                color = Color.Transparent,
                contentColor = safeContent,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = null,
                interactionSource = interactionSource,
                content = content
            )
        }

        // 2. Translucent overlay pill/badge (e.g. Color.White.copy(alpha = 0.16f) inside a dark card or hero photo).
        color.alpha < 0.72f && !hasLiveRecordedOverlay -> {
            val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(color, backdrop)
            val safeContent = resolveGlassSurfaceContentColor(compositedBg, contentColor, colorScheme)
            androidx.compose.material3.Surface(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                color = color,
                contentColor = safeContent,
                tonalElevation = 0.dp,
                shadowElevation = shadowElevation,
                border = null,
                interactionSource = interactionSource
            ) {
                CompositionLocalProvider(LocalSurfaceBackdropColor provides compositedBg) {
                    content()
                }
            }
        }

        color.alpha < 0.72f && hasLiveRecordedOverlay -> {
            val effectiveAlpha = color.alpha.coerceIn(0.08f, 0.56f)
            val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(color.copy(alpha = effectiveAlpha), backdrop)
            val safeContent = resolveGlassSurfaceContentColor(compositedBg, contentColor, colorScheme)
            androidx.compose.material3.Surface(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                color = Color.Transparent,
                contentColor = safeContent,
                tonalElevation = 0.dp,
                shadowElevation = shadowElevation,
                border = null,
                interactionSource = interactionSource
            ) {
                Box(
                    modifier = Modifier.raqeemBackdropBlur(
                        shape = shape,
                        tintColor = color.copy(alpha = 1f),
                        tintAlpha = effectiveAlpha,
                        specularHighlight = false
                    ),
                    propagateMinConstraints = true
                ) {
                    CompositionLocalProvider(LocalSurfaceBackdropColor provides compositedBg) {
                        content()
                    }
                }
            }
        }

        // 3. Opaque semantic accent or elevated neutral glass surface
        else -> {
            val baseRgb = color.copy(alpha = 1f)
            val calibratedAlpha = if (!isNeutralSurface) {
                if (isDark) 0.90f else 0.94f
            } else {
                if (isDark) 0.80f else 0.86f
            }
            val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(baseRgb.copy(alpha = calibratedAlpha), backdrop)
            val safeContent = resolveGlassSurfaceContentColor(compositedBg, contentColor, colorScheme)
            androidx.compose.material3.Surface(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                color = Color.Transparent,
                contentColor = safeContent,
                tonalElevation = 0.dp,
                shadowElevation = shadowElevation,
                border = null,
                interactionSource = interactionSource
            ) {
                Box(
                    modifier = Modifier.raqeemBackdropBlur(
                        shape = shape,
                        tintColor = baseRgb,
                        tintAlpha = calibratedAlpha,
                        specularHighlight = isNeutralSurface
                    ),
                    propagateMinConstraints = true
                ) {
                    CompositionLocalProvider(LocalSurfaceBackdropColor provides compositedBg) {
                        content()
                    }
                }
            }
        }
    }
}

/**
 * Drop-in borderless GPU Backdrop-Blurred non-clickable Surface (replaces Material3 Surface
 * for cards, pills, and status badges). Always strips borders and enforces WCAG AA content contrast.
 */
@Composable
fun RaqeemGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = androidx.compose.ui.graphics.RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = androidx.compose.material3.contentColorFor(color),
    tonalElevation: androidx.compose.ui.unit.Dp = 0.dp,
    shadowElevation: androidx.compose.ui.unit.Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val rawBackdrop = rememberGlassBackdrop(colorScheme)
    val inferredDarkHeroPill = !isDark &&
        rawBackdrop == colorScheme.background &&
        color.alpha in 0.04f..0.38f &&
        color.luminance() > 0.85f &&
        (contentColor == Color.Unspecified || contentColor.luminance() > 0.70f)
    val backdrop = if (inferredDarkHeroPill) Color(0xFF102A22) else rawBackdrop
    val hasLiveRecordedOverlay = LocalOverlayBackdropState.current?.let {
        it.isLiveOverlayCapable && it.hardwareBlurReady && it.hasRecorded
    } == true
    val isNeutralSurface = color == colorScheme.surface || color == colorScheme.surfaceVariant || color == colorScheme.background

    when {
        color == Color.Transparent || color.alpha <= 0.01f -> {
            val safeContent = resolveGlassSurfaceContentColor(backdrop, contentColor, colorScheme)
            androidx.compose.material3.Surface(
                modifier = modifier,
                shape = shape,
                color = Color.Transparent,
                contentColor = safeContent,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = null,
                content = content
            )
        }

        color.alpha < 0.72f && !hasLiveRecordedOverlay -> {
            val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(color, backdrop)
            val safeContent = resolveGlassSurfaceContentColor(compositedBg, contentColor, colorScheme)
            androidx.compose.material3.Surface(
                modifier = modifier,
                shape = shape,
                color = color,
                contentColor = safeContent,
                tonalElevation = 0.dp,
                shadowElevation = shadowElevation,
                border = null
            ) {
                CompositionLocalProvider(LocalSurfaceBackdropColor provides compositedBg) {
                    content()
                }
            }
        }

        color.alpha < 0.72f && hasLiveRecordedOverlay -> {
            val effectiveAlpha = color.alpha.coerceIn(0.08f, 0.56f)
            val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(color.copy(alpha = effectiveAlpha), backdrop)
            val safeContent = resolveGlassSurfaceContentColor(compositedBg, contentColor, colorScheme)
            androidx.compose.material3.Surface(
                modifier = modifier,
                shape = shape,
                color = Color.Transparent,
                contentColor = safeContent,
                tonalElevation = 0.dp,
                shadowElevation = shadowElevation,
                border = null
            ) {
                Box(
                    modifier = Modifier.raqeemBackdropBlur(
                        shape = shape,
                        tintColor = color.copy(alpha = 1f),
                        tintAlpha = effectiveAlpha,
                        specularHighlight = false
                    ),
                    propagateMinConstraints = true
                ) {
                    CompositionLocalProvider(LocalSurfaceBackdropColor provides compositedBg) {
                        content()
                    }
                }
            }
        }

        else -> {
            val baseRgb = color.copy(alpha = 1f)
            val calibratedAlpha = if (!isNeutralSurface) {
                if (isDark) 0.90f else 0.94f
            } else {
                if (isDark) 0.80f else 0.86f
            }
            val compositedBg = RaqeemContrastEngine.resolveCompositedSurface(baseRgb.copy(alpha = calibratedAlpha), backdrop)
            val safeContent = resolveGlassSurfaceContentColor(compositedBg, contentColor, colorScheme)
            androidx.compose.material3.Surface(
                modifier = modifier,
                shape = shape,
                color = Color.Transparent,
                contentColor = safeContent,
                tonalElevation = 0.dp,
                shadowElevation = shadowElevation,
                border = null
            ) {
                Box(
                    modifier = Modifier.raqeemBackdropBlur(
                        shape = shape,
                        tintColor = baseRgb,
                        tintAlpha = calibratedAlpha,
                        specularHighlight = isNeutralSurface
                    ),
                    propagateMinConstraints = true
                ) {
                    CompositionLocalProvider(LocalSurfaceBackdropColor provides compositedBg) {
                        content()
                    }
                }
            }
        }
    }
}
