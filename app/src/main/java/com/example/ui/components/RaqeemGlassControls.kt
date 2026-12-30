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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalUiSurfaceStyle

/**
 * Drop-in borderless GPU Backdrop-Blurred Button replacing Material3 Button.
 * Respects semantic [colors] (primary, error, gold, etc.) while rendering genuine
 * real-time GPU backdrop blur behind the button with ZERO borders.
 */
@Composable
fun RaqeemGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(LocalUiSurfaceStyle.current.resolveCornerRadius(16.dp)),
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val rawContainer = if (enabled) colors.containerColor else colors.disabledContainerColor
    val rawContent = if (enabled) colors.contentColor else colors.disabledContentColor
    val baseTint = if (rawContainer == Color.Transparent || rawContainer == Color.Unspecified) {
        if (isDark) colorScheme.surfaceVariant else colorScheme.surface
    } else {
        rawContainer
    }
    val resolvedAlpha = when {
        !enabled -> 0.34f
        rawContainer == Color.Transparent -> if (isDark) 0.44f else 0.56f
        else -> if (isDark) 0.64f else 0.72f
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
                indication = ripple(bounded = true, color = rawContent.copy(alpha = 0.24f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.CONFIRM)
                    onClick()
                }
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides rawContent) {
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
 * Strips ALL borders and turns every outlined button into frosted real-backdrop glass.
 */
@Composable
fun RaqeemGlassOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(LocalUiSurfaceStyle.current.resolveCornerRadius(16.dp)),
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val rawContainer = if (enabled) colors.containerColor else colors.disabledContainerColor
    val rawContent = if (enabled) {
        if (colors.contentColor == Color.Unspecified) colorScheme.primary else colors.contentColor
    } else {
        colors.disabledContentColor
    }
    val baseTint = if (rawContainer == Color.Transparent || rawContainer == Color.Unspecified) {
        if (isDark) colorScheme.surfaceVariant else colorScheme.surface
    } else {
        rawContainer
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
                tintAlpha = if (!enabled) 0.30f else if (isDark) 0.46f else 0.58f
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = rawContent.copy(alpha = 0.22f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.LIGHT_TAP)
                    onClick()
                }
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides rawContent) {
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
    shape: Shape = RoundedCornerShape(LocalUiSurfaceStyle.current.resolveCornerRadius(16.dp)),
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val rawContainer = if (enabled) colors.containerColor else colors.disabledContainerColor
    val rawContent = if (enabled) colors.contentColor else colors.disabledContentColor
    val baseTint = if (rawContainer == Color.Transparent || rawContainer == Color.Unspecified) {
        colorScheme.primaryContainer
    } else {
        rawContainer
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
                tintAlpha = if (!enabled) 0.32f else if (isDark) 0.52f else 0.62f
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = rawContent.copy(alpha = 0.22f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.LIGHT_TAP)
                    onClick()
                }
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides rawContent) {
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
    shape: Shape = RoundedCornerShape(LocalUiSurfaceStyle.current.resolveCornerRadius(14.dp)),
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()
    val rawContent = if (enabled) colors.contentColor else colors.disabledContentColor
    val baseTint = if (isDark) colorScheme.surfaceVariant else colorScheme.surface

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 38.dp)
            .pressBounce(actualInteraction, pressedScale = 0.96f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = baseTint,
                tintAlpha = if (!enabled) 0.22f else if (isDark) 0.36f else 0.48f
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = actualInteraction,
                indication = ripple(bounded = true, color = rawContent.copy(alpha = 0.20f)),
                onClick = {
                    triggerHaptic(RaqeemHapticStyle.LIGHT_TAP)
                    onClick()
                }
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides rawContent) {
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
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()
    val baseTint = if (colors.containerColor != Color.Transparent && colors.containerColor != Color.Unspecified) {
        colors.containerColor
    } else if (isDark) {
        colorScheme.surfaceVariant
    } else {
        colorScheme.surface
    }
    val fgColor = if (enabled) {
        if (colors.contentColor == Color.Unspecified) LocalContentColor.current else colors.contentColor
    } else {
        colors.disabledContentColor
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .pressBounce(actualInteraction, pressedScale = 0.90f)
            .raqeemBackdropBlur(
                shape = CircleShape,
                tintColor = baseTint,
                tintAlpha = if (!enabled) 0.20f else if (isDark) 0.34f else 0.44f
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
        CompositionLocalProvider(LocalContentColor provides fgColor) {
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
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()
    val baseTint = if (enabled) colors.containerColor else colors.disabledContainerColor
    val fgColor = if (enabled) colors.contentColor else colors.disabledContentColor

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 42.dp, minHeight = 42.dp)
            .pressBounce(actualInteraction, pressedScale = 0.92f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = if (baseTint == Color.Transparent || baseTint == Color.Unspecified) colorScheme.primaryContainer else baseTint,
                tintAlpha = if (!enabled) 0.30f else if (isDark) 0.54f else 0.64f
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
        CompositionLocalProvider(LocalContentColor provides fgColor) {
            content()
        }
    }
}

/**
 * Drop-in borderless GPU Backdrop-Blurred FilterChip replacing Material3 FilterChip.
 * Always forces border = null and renders real GPU backdrop blur behind the chip.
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
    val actualInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val triggerHaptic = rememberRaqeemHapticTrigger()

    val animTint by animateColorAsState(
        targetValue = if (selected) {
            colorScheme.primary
        } else if (isDark) {
            colorScheme.surfaceVariant
        } else {
            colorScheme.surface
        },
        animationSpec = tween(180),
        label = "glassFilterChipTint"
    )
    val fgColor = if (selected) {
        Color.White
    } else if (enabled) {
        colorScheme.onSurface
    } else {
        colorScheme.onSurface.copy(alpha = 0.42f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 36.dp)
            .pressBounce(actualInteraction, pressedScale = 0.96f)
            .raqeemBackdropBlur(
                shape = shape,
                tintColor = animTint,
                tintAlpha = if (selected) {
                    if (isDark) 0.72f else 0.80f
                } else {
                    if (isDark) 0.44f else 0.56f
                }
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
        CompositionLocalProvider(LocalContentColor provides fgColor) {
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
 * Strips all 4 outline borders and wraps the input field in genuine frosted GPU backdrop blur.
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
    shape: Shape = RoundedCornerShape(LocalUiSurfaceStyle.current.resolveCornerRadius(16.dp)),
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors()
) {
    val borderlessColors = colors.copy(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent
    )
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.raqeemBackdropBlur(shape = shape),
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
 * Never draws borders and never expands visual blur to the 48dp minimum touch target.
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
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    if (color == Color.Transparent || color.alpha <= 0.01f) {
        androidx.compose.material3.Surface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
            interactionSource = interactionSource,
            content = content
        )
    } else {
        val baseRgb = color.copy(alpha = 1f)
        val calibratedAlpha = if (color.alpha >= 0.92f) {
            if (isDark) 0.62f else 0.72f
        } else {
            (color.alpha * 0.85f).coerceIn(0.24f, 0.68f)
        }
        androidx.compose.material3.Surface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = shadowElevation,
            border = null,
            interactionSource = interactionSource
        ) {
            Box(
                modifier = Modifier.raqeemBackdropBlur(
                    shape = shape,
                    tintColor = baseRgb,
                    tintAlpha = calibratedAlpha
                ),
                propagateMinConstraints = true
            ) {
                content()
            }
        }
    }
}

/**
 * Drop-in borderless GPU Backdrop-Blurred non-clickable Surface (replaces Material3 Surface
 * for cards, pills, and status badges). Always strips borders cleanly.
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
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    if (color == Color.Transparent || color.alpha <= 0.01f) {
        androidx.compose.material3.Surface(
            modifier = modifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
            content = content
        )
    } else {
        val baseRgb = color.copy(alpha = 1f)
        val calibratedAlpha = if (color.alpha >= 0.92f) {
            if (isDark) 0.56f else 0.66f
        } else {
            (color.alpha * 0.85f).coerceIn(0.22f, 0.64f)
        }
        androidx.compose.material3.Surface(
            modifier = modifier,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = shadowElevation,
            border = null
        ) {
            Box(
                modifier = Modifier.raqeemBackdropBlur(
                    shape = shape,
                    tintColor = baseRgb,
                    tintAlpha = calibratedAlpha
                ),
                propagateMinConstraints = true
            ) {
                content()
            }
        }
    }
}
