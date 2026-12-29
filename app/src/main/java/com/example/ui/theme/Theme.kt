package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.domain.UiSurfaceStyle

private val EmeraldLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = LapisPrimary,
    onTertiary = Color.White,
    tertiaryContainer = LapisContainerLight,
    onTertiaryContainer = OnLapisContainerLight,
    background = ParchmentBackground,
    onBackground = InkDark,
    surface = ParchmentSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant,
    error = RoseErrorLight,
    onError = Color.White
)

private val EmeraldDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = LapisPrimaryDark,
    onTertiary = OnLapisPrimaryDark,
    tertiaryContainer = LapisContainerDark,
    onTertiaryContainer = OnLapisContainerDark,
    background = MidnightBackground,
    onBackground = IvoryText,
    surface = MidnightSurface,
    onSurface = IvoryText,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = IvoryMuted,
    outline = MidnightOutline,
    outlineVariant = MidnightOutlineVariant,
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val LapisLightColorScheme = lightColorScheme(
    primary = LapisPrimary,
    onPrimary = Color.White,
    primaryContainer = LapisContainerLight,
    onPrimaryContainer = OnLapisContainerLight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = EmeraldPrimary,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = OnEmeraldContainerLight,
    background = LapisLightBackground,
    onBackground = Color(0xFF101B26),
    surface = LapisLightSurface,
    onSurface = Color(0xFF101B26),
    surfaceVariant = LapisLightSurfaceVariant,
    onSurfaceVariant = Color(0xFF4D5E70),
    outline = LapisLightOutline,
    outlineVariant = LapisLightOutlineVariant,
    error = RoseErrorLight,
    onError = Color.White
)

private val LapisDarkColorScheme = darkColorScheme(
    primary = LapisPrimaryDark,
    onPrimary = OnLapisPrimaryDark,
    primaryContainer = LapisContainerDark,
    onPrimaryContainer = OnLapisContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = EmeraldPrimaryDark,
    onTertiary = OnEmeraldPrimaryDark,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = OnEmeraldContainerDark,
    background = LapisNightBackground,
    onBackground = Color(0xFFEDF2F7),
    surface = LapisNightSurface,
    onSurface = Color(0xFFEDF2F7),
    surfaceVariant = LapisNightSurfaceVariant,
    onSurfaceVariant = Color(0xFF9BAAB9),
    outline = LapisNightOutline,
    outlineVariant = LapisNightOutlineVariant,
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

val RaqeemShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class ThemeMode(val labelAr: String) {
    SYSTEM("تلقائي"),
    LIGHT("نهاري"),
    DARK("ليلي")
}

enum class PaletteStyle(val labelAr: String, val subtitleAr: String) {
    EMERALD_ISLAMIC("زمردي إسلامي", "أخضر الحرم مع لمسات الذهب العتيق"),
    LAPIS_SUMERIAN("لازورد سومري", "أزرق بوابة عشتار مع الذهب السومري")
}

val LocalUiSurfaceStyle = staticCompositionLocalOf { UiSurfaceStyle.SOFT_NEUMORPH }

@Composable
fun RaqeemTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    paletteStyle: PaletteStyle = PaletteStyle.EMERALD_ISLAMIC,
    surfaceStyle: UiSurfaceStyle = UiSurfaceStyle.SOFT_NEUMORPH,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when (paletteStyle) {
        PaletteStyle.EMERALD_ISLAMIC -> if (darkTheme) EmeraldDarkColorScheme else EmeraldLightColorScheme
        PaletteStyle.LAPIS_SUMERIAN -> if (darkTheme) LapisDarkColorScheme else LapisLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalUiSurfaceStyle provides surfaceStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RaqeemTypography,
            shapes = RaqeemShapes,
            content = content
        )
    }
}
