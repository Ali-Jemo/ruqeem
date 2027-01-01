package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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

private val KarbalaRubyLightScheme = lightColorScheme(
    primary = RubyPrimary,
    onPrimary = Color.White,
    primaryContainer = RubyContainerLight,
    onPrimaryContainer = OnRubyContainerLight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = EmeraldPrimary,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = OnEmeraldContainerLight,
    background = RubyLightBg,
    onBackground = Color(0xFF211014),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF211014),
    surfaceVariant = Color(0xFFF5E9EC),
    onSurfaceVariant = Color(0xFF6F535A),
    outline = Color(0xFFE0C8CE),
    outlineVariant = Color(0xFFEEE0E3),
    error = RoseErrorLight,
    onError = Color.White
)

private val KarbalaRubyDarkScheme = darkColorScheme(
    primary = RubyPrimaryDark,
    onPrimary = Color(0xFF470816),
    primaryContainer = RubyContainerDark,
    onPrimaryContainer = OnRubyContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = EmeraldPrimaryDark,
    onTertiary = OnEmeraldPrimaryDark,
    background = RubyDarkBg,
    onBackground = Color(0xFFF9F1F3),
    surface = RubyDarkSurface,
    onSurface = Color(0xFFF9F1F3),
    surfaceVariant = RubyDarkVariant,
    onSurfaceVariant = Color(0xFFB59AA0),
    outline = Color(0xFF442E34),
    outlineVariant = Color(0xFF312025),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val NajafGoldLightScheme = lightColorScheme(
    primary = NajafGoldPrimary,
    onPrimary = Color.White,
    primaryContainer = NajafGoldContainerLight,
    onPrimaryContainer = OnNajafGoldContainerLight,
    secondary = EmeraldPrimary,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = OnEmeraldContainerLight,
    tertiary = LapisPrimary,
    onTertiary = Color.White,
    background = NajafLightBg,
    onBackground = Color(0xFF211A0E),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF211A0E),
    surfaceVariant = Color(0xFFF4EDE0),
    onSurfaceVariant = Color(0xFF6E614B),
    outline = Color(0xFFDFD2B9),
    outlineVariant = Color(0xFFEDE4D4),
    error = RoseErrorLight,
    onError = Color.White
)

private val NajafGoldDarkScheme = darkColorScheme(
    primary = NajafGoldPrimaryDark,
    onPrimary = Color(0xFF382600),
    primaryContainer = NajafGoldContainerDark,
    onPrimaryContainer = OnNajafGoldContainerDark,
    secondary = EmeraldPrimaryDark,
    onSecondary = OnEmeraldPrimaryDark,
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = OnEmeraldContainerDark,
    tertiary = LapisPrimaryDark,
    onTertiary = OnLapisPrimaryDark,
    background = NajafDarkBg,
    onBackground = Color(0xFFF9F4EA),
    surface = NajafDarkSurface,
    onSurface = Color(0xFFF9F4EA),
    surfaceVariant = NajafDarkVariant,
    onSurfaceVariant = Color(0xFFB5A890),
    outline = Color(0xFF423828),
    outlineVariant = Color(0xFF2F281C),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val MadinahSageLightScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = SageContainerLight,
    onPrimaryContainer = OnSageContainerLight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = AndalusPrimary,
    onTertiary = Color.White,
    background = SageLightBg,
    onBackground = Color(0xFF151E16),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF151E16),
    surfaceVariant = Color(0xFFECF2EC),
    onSurfaceVariant = Color(0xFF566858),
    outline = Color(0xFFCCDCCE),
    outlineVariant = Color(0xFFE0EAE1),
    error = RoseErrorLight,
    onError = Color.White
)

private val MadinahSageDarkScheme = darkColorScheme(
    primary = SagePrimaryDark,
    onPrimary = Color(0xFF0E3015),
    primaryContainer = SageContainerDark,
    onPrimaryContainer = OnSageContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = AndalusPrimaryDark,
    onTertiary = Color(0xFF00323A),
    background = SageDarkBg,
    onBackground = Color(0xFFF0F5F0),
    surface = SageDarkSurface,
    onSurface = Color(0xFFF0F5F0),
    surfaceVariant = SageDarkVariant,
    onSurfaceVariant = Color(0xFF9AB09C),
    outline = Color(0xFF2F3E31),
    outlineVariant = Color(0xFF222E24),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val AndalusTealLightScheme = lightColorScheme(
    primary = AndalusPrimary,
    onPrimary = Color.White,
    primaryContainer = AndalusContainerLight,
    onPrimaryContainer = OnAndalusContainerLight,
    secondary = AndalusSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFAECE4),
    onSecondaryContainer = Color(0xFF4D230B),
    tertiary = GoldAntique,
    onTertiary = Color.White,
    background = AndalusLightBg,
    onBackground = Color(0xFF0D1D20),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF0D1D20),
    surfaceVariant = Color(0xFFE8F2F4),
    onSurfaceVariant = Color(0xFF4E666B),
    outline = Color(0xFFC5DCE0),
    outlineVariant = Color(0xFFDCEBEE),
    error = RoseErrorLight,
    onError = Color.White
)

private val AndalusTealDarkScheme = darkColorScheme(
    primary = AndalusPrimaryDark,
    onPrimary = Color(0xFF00333B),
    primaryContainer = AndalusContainerDark,
    onPrimaryContainer = OnAndalusContainerDark,
    secondary = AndalusSecondaryDark,
    onSecondary = Color(0xFF421D08),
    secondaryContainer = Color(0xFF3E2212),
    onSecondaryContainer = Color(0xFFFFD8C2),
    tertiary = GoldPrimaryDark,
    onTertiary = OnGoldPrimaryDark,
    background = AndalusDarkBg,
    onBackground = Color(0xFFEDF6F8),
    surface = AndalusDarkSurface,
    onSurface = Color(0xFFEDF6F8),
    surfaceVariant = AndalusDarkVariant,
    onSurfaceVariant = Color(0xFF93AEB5),
    outline = Color(0xFF293E45),
    outlineVariant = Color(0xFF1D2E33),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val BaghdadIndigoLightScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoContainerLight,
    onPrimaryContainer = OnIndigoContainerLight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = AmethystPrimary,
    onTertiary = Color.White,
    background = IndigoLightBg,
    onBackground = Color(0xFF121526),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF121526),
    surfaceVariant = Color(0xFFECEEF8),
    onSurfaceVariant = Color(0xFF565C7A),
    outline = Color(0xFFCDD2EB),
    outlineVariant = Color(0xFFE1E4F4),
    error = RoseErrorLight,
    onError = Color.White
)

private val BaghdadIndigoDarkScheme = darkColorScheme(
    primary = IndigoPrimaryDark,
    onPrimary = Color(0xFF12194F),
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = OnIndigoContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = AmethystPrimaryDark,
    onTertiary = Color(0xFF2F0F57),
    background = IndigoDarkBg,
    onBackground = Color(0xFFF0F2FA),
    surface = IndigoDarkSurface,
    onSurface = Color(0xFFF0F2FA),
    surfaceVariant = IndigoDarkVariant,
    onSurfaceVariant = Color(0xFF9CA2BD),
    outline = Color(0xFF2F354F),
    outlineVariant = Color(0xFF22273B),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val DamascusRoseLightScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    primaryContainer = RoseContainerLight,
    onPrimaryContainer = OnRoseContainerLight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = AmethystPrimary,
    onTertiary = Color.White,
    background = RoseLightBg,
    onBackground = Color(0xFF21121A),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF21121A),
    surfaceVariant = Color(0xFFF6EAF0),
    onSurfaceVariant = Color(0xFF705663),
    outline = Color(0xFFE3CBD6),
    outlineVariant = Color(0xFFF0E1E8),
    error = RoseErrorLight,
    onError = Color.White
)

private val DamascusRoseDarkScheme = darkColorScheme(
    primary = RosePrimaryDark,
    onPrimary = Color(0xFF4C0D2C),
    primaryContainer = RoseContainerDark,
    onPrimaryContainer = OnRoseContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = AmethystPrimaryDark,
    onTertiary = Color(0xFF2F0F57),
    background = RoseDarkBg,
    onBackground = Color(0xFFF9F0F4),
    surface = RoseDarkSurface,
    onSurface = Color(0xFFF9F0F4),
    surfaceVariant = RoseDarkVariant,
    onSurfaceVariant = Color(0xFFB59AA8),
    outline = Color(0xFF452E3A),
    outlineVariant = Color(0xFF33212A),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val DesertAmberLightScheme = lightColorScheme(
    primary = DesertPrimary,
    onPrimary = Color.White,
    primaryContainer = DesertContainerLight,
    onPrimaryContainer = OnDesertContainerLight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = SagePrimary,
    onTertiary = Color.White,
    background = DesertLightBg,
    onBackground = Color(0xFF24160F),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF24160F),
    surfaceVariant = Color(0xFFF6ECE5),
    onSurfaceVariant = Color(0xFF735D50),
    outline = Color(0xFFE3CFC2),
    outlineVariant = Color(0xFFF0E3DA),
    error = RoseErrorLight,
    onError = Color.White
)

private val DesertAmberDarkScheme = darkColorScheme(
    primary = DesertPrimaryDark,
    onPrimary = Color(0xFF4A1D06),
    primaryContainer = DesertContainerDark,
    onPrimaryContainer = OnDesertContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = SagePrimaryDark,
    onTertiary = Color(0xFF0E3015),
    background = DesertDarkBg,
    onBackground = Color(0xFFFAF2EC),
    surface = DesertDarkSurface,
    onSurface = Color(0xFFFAF2EC),
    surfaceVariant = DesertDarkVariant,
    onSurfaceVariant = Color(0xFFB8A396),
    outline = Color(0xFF45342A),
    outlineVariant = Color(0xFF33261E),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val KaabaObsidianLightScheme = lightColorScheme(
    primary = KiswahPrimary,
    onPrimary = Color.White,
    primaryContainer = KiswahContainerLight,
    onPrimaryContainer = OnKiswahContainerLight,
    secondary = KiswahGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = EmeraldPrimary,
    onTertiary = Color.White,
    background = KiswahLightBg,
    onBackground = Color(0xFF141517),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF141517),
    surfaceVariant = Color(0xFFEEEEEC),
    onSurfaceVariant = Color(0xFF5D6066),
    outline = Color(0xFFD4D5D7),
    outlineVariant = Color(0xFFE5E6E8),
    error = RoseErrorLight,
    onError = Color.White
)

private val KaabaObsidianDarkScheme = darkColorScheme(
    primary = KiswahGoldDark,
    onPrimary = Color(0xFF2B2002),
    primaryContainer = KiswahContainerDark,
    onPrimaryContainer = OnKiswahContainerDark,
    secondary = Color(0xFFD4DCE6),
    onSecondary = Color(0xFF1B2026),
    secondaryContainer = Color(0xFF24282E),
    onSecondaryContainer = Color(0xFFE6ECF2),
    tertiary = EmeraldPrimaryDark,
    onTertiary = OnEmeraldPrimaryDark,
    background = KiswahDarkBg,
    onBackground = Color(0xFFF6F5F0),
    surface = KiswahDarkSurface,
    onSurface = Color(0xFFF6F5F0),
    surfaceVariant = KiswahDarkVariant,
    onSurfaceVariant = Color(0xFF9F9D96),
    outline = Color(0xFF33312A),
    outlineVariant = Color(0xFF24231F),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val NordicSlateLightScheme = lightColorScheme(
    primary = SlatePrimary,
    onPrimary = Color.White,
    primaryContainer = SlateContainerLight,
    onPrimaryContainer = OnSlateContainerLight,
    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFECF0F4),
    onSecondaryContainer = Color(0xFF26323F),
    tertiary = LapisPrimary,
    onTertiary = Color.White,
    background = SlateLightBg,
    onBackground = Color(0xFF12171D),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF12171D),
    surfaceVariant = Color(0xFFEDF0F4),
    onSurfaceVariant = Color(0xFF596573),
    outline = Color(0xFFCFD6DF),
    outlineVariant = Color(0xFFE2E7EE),
    error = RoseErrorLight,
    onError = Color.White
)

private val NordicSlateDarkScheme = darkColorScheme(
    primary = SlatePrimaryDark,
    onPrimary = Color(0xFF13202D),
    primaryContainer = SlateContainerDark,
    onPrimaryContainer = OnSlateContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = LapisPrimaryDark,
    onTertiary = OnLapisPrimaryDark,
    background = SlateDarkBg,
    onBackground = Color(0xFFF1F4F8),
    surface = SlateDarkSurface,
    onSurface = Color(0xFFF1F4F8),
    surfaceVariant = SlateDarkVariant,
    onSurfaceVariant = Color(0xFF93A0AE),
    outline = Color(0xFF313942),
    outlineVariant = Color(0xFF232930),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

private val MidnightAmethystLightScheme = lightColorScheme(
    primary = AmethystPrimary,
    onPrimary = Color.White,
    primaryContainer = AmethystContainerLight,
    onPrimaryContainer = OnAmethystContainerLight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = RosePrimary,
    onTertiary = Color.White,
    background = AmethystLightBg,
    onBackground = Color(0xFF1A1124),
    surface = Color(0xFFFAFBFB),
    onSurface = Color(0xFF1A1124),
    surfaceVariant = Color(0xFFF1EBF7),
    onSurfaceVariant = Color(0xFF635473),
    outline = Color(0xFFD9CCE8),
    outlineVariant = Color(0xFFE9E0F2),
    error = RoseErrorLight,
    onError = Color.White
)

private val MidnightAmethystDarkScheme = darkColorScheme(
    primary = AmethystPrimaryDark,
    onPrimary = Color(0xFF340E5E),
    primaryContainer = AmethystContainerDark,
    onPrimaryContainer = OnAmethystContainerDark,
    secondary = GoldPrimaryDark,
    onSecondary = OnGoldPrimaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = RosePrimaryDark,
    onTertiary = Color(0xFF4C0D2C),
    background = AmethystDarkBg,
    onBackground = Color(0xFFF4EFFA),
    surface = AmethystDarkSurface,
    onSurface = Color(0xFFF4EFFA),
    surfaceVariant = AmethystDarkVariant,
    onSurfaceVariant = Color(0xFFA698B8),
    outline = Color(0xFF3B2F4D),
    outlineVariant = Color(0xFF2A2138),
    error = RoseErrorDark,
    onError = Color(0xFF601410)
)

val RaqeemShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val SharpShapes = Shapes(
    small = RoundedCornerShape(5.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

private val PlushShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

enum class ThemeMode(val labelAr: String, val subtitleAr: String) {
    SYSTEM("تلقائي", "يتبع وضع الجهاز"),
    LIGHT("نهاري", "مشرق وواضح"),
    DARK("ليلي", "داكن مريح للعين"),
    AMOLED("أسود نقي", "AMOLED حالك لتوفير البطارية")
}

enum class PaletteStyle(
    val labelAr: String,
    val subtitleAr: String,
    val categoryAr: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val heroDeep: Color,
    val heroMid: Color,
    val heroBright: Color
) {
    EMERALD_ISLAMIC(
        labelAr = "زمردي إسلامي",
        subtitleAr = "أخضر الحرم مع لمسات الذهب العتيق",
        categoryAr = "تراثي",
        swatchPrimary = EmeraldPrimary,
        swatchSecondary = GoldAntique,
        heroDeep = Color(0xFF0B3B2E),
        heroMid = Color(0xFF125A45),
        heroBright = Color(0xFF1B7259)
    ),
    LAPIS_SUMERIAN(
        labelAr = "لازورد سومري",
        subtitleAr = "أزرق بوابة عشتار مع الذهب السومري",
        categoryAr = "رافديني",
        swatchPrimary = LapisPrimary,
        swatchSecondary = GoldAntique,
        heroDeep = Color(0xFF122A44),
        heroMid = Color(0xFF1E4874),
        heroBright = Color(0xFF2E6196)
    ),
    KARBALA_RUBY(
        labelAr = "ياقوت كربلاء",
        subtitleAr = "قرمزي ملكي عميق مع بريق الذهب",
        categoryAr = "تراثي",
        swatchPrimary = RubyPrimary,
        swatchSecondary = GoldLight,
        heroDeep = Color(0xFF471520),
        heroMid = Color(0xFF6F2233),
        heroBright = Color(0xFF8B3144)
    ),
    NAJAF_GOLD(
        labelAr = "ذهب النجف",
        subtitleAr = "ذهبي عتيق وكهرمان دافئ بوقار هادئ",
        categoryAr = "ملكي",
        swatchPrimary = NajafGoldPrimary,
        swatchSecondary = EmeraldPrimary,
        heroDeep = Color(0xFF473210),
        heroMid = Color(0xFF6E4E1B),
        heroBright = Color(0xFF8E6829)
    ),
    KAABA_OBSIDIAN(
        labelAr = "كسوة الكعبة",
        subtitleAr = "أسود ملكي فاحم مع ذهب خالص",
        categoryAr = "ملكي",
        swatchPrimary = KiswahPrimary,
        swatchSecondary = KiswahGold,
        heroDeep = Color(0xFF0F1013),
        heroMid = Color(0xFF1D1F24),
        heroBright = Color(0xFF2E3138)
    ),
    ANDALUS_TEAL(
        labelAr = "فيروز الأندلس",
        subtitleAr = "فيروزي أندلسي عميق مع لمسات نحاسية",
        categoryAr = "تراثي",
        swatchPrimary = AndalusPrimary,
        swatchSecondary = AndalusSecondary,
        heroDeep = Color(0xFF0E383F),
        heroMid = Color(0xFF175863),
        heroBright = Color(0xFF227280)
    ),
    MADINAH_SAGE(
        labelAr = "زيتون المدينة",
        subtitleAr = "أخضر زيتوني هادئ ومريح للقراءة الطويلة",
        categoryAr = "هادئ",
        swatchPrimary = SagePrimary,
        swatchSecondary = GoldAntique,
        heroDeep = Color(0xFF223525),
        heroMid = Color(0xFF36523A),
        heroBright = Color(0xFF4A6E4F)
    ),
    BAGHDAD_INDIGO(
        labelAr = "نيلي بغداد",
        subtitleAr = "نيلي ليلي ملكي بروح دار الحكمة",
        categoryAr = "رافديني",
        swatchPrimary = IndigoPrimary,
        swatchSecondary = GoldLight,
        heroDeep = Color(0xFF1C234B),
        heroMid = Color(0xFF2F3A75),
        heroBright = Color(0xFF445196)
    ),
    DAMASCUS_ROSE(
        labelAr = "ورد دمشقي",
        subtitleAr = "توتي دمشقي أنيق مع برونزي ناعم",
        categoryAr = "عصري",
        swatchPrimary = RosePrimary,
        swatchSecondary = GoldAntique,
        heroDeep = Color(0xFF4A1D33),
        heroMid = Color(0xFF70304F),
        heroBright = Color(0xFF8C4366)
    ),
    DESERT_AMBER(
        labelAr = "رمال البادية",
        subtitleAr = "عنبري وترابي دافئ مريح للعين",
        categoryAr = "هادئ",
        swatchPrimary = DesertPrimary,
        swatchSecondary = GoldLight,
        heroDeep = Color(0xFF4F2816),
        heroMid = Color(0xFF7A3F23),
        heroBright = Color(0xFF985535)
    ),
    MIDNIGHT_AMETHYST(
        labelAr = "جمشت ليلي",
        subtitleAr = "بنفسجي مخملي عميق مع لمسات ذهبية",
        categoryAr = "عصري",
        swatchPrimary = AmethystPrimary,
        swatchSecondary = GoldLight,
        heroDeep = Color(0xFF31194B),
        heroMid = Color(0xFF4E2A75),
        heroBright = Color(0xFF673E94)
    ),
    NORDIC_SLATE(
        labelAr = "رمادي سويسري",
        subtitleAr = "حيادي معماري فائق الهدوء والتركيز",
        categoryAr = "عصري",
        swatchPrimary = SlatePrimary,
        swatchSecondary = SlateSecondary,
        heroDeep = Color(0xFF1E252D),
        heroMid = Color(0xFF313C49),
        heroBright = Color(0xFF455464)
    );

    fun colorScheme(darkTheme: Boolean, amoled: Boolean = false): ColorScheme {
        val base = when (this) {
            EMERALD_ISLAMIC -> if (darkTheme) EmeraldDarkColorScheme else EmeraldLightColorScheme
            LAPIS_SUMERIAN -> if (darkTheme) LapisDarkColorScheme else LapisLightColorScheme
            KARBALA_RUBY -> if (darkTheme) KarbalaRubyDarkScheme else KarbalaRubyLightScheme
            NAJAF_GOLD -> if (darkTheme) NajafGoldDarkScheme else NajafGoldLightScheme
            KAABA_OBSIDIAN -> if (darkTheme) KaabaObsidianDarkScheme else KaabaObsidianLightScheme
            ANDALUS_TEAL -> if (darkTheme) AndalusTealDarkScheme else AndalusTealLightScheme
            MADINAH_SAGE -> if (darkTheme) MadinahSageDarkScheme else MadinahSageLightScheme
            BAGHDAD_INDIGO -> if (darkTheme) BaghdadIndigoDarkScheme else BaghdadIndigoLightScheme
            DAMASCUS_ROSE -> if (darkTheme) DamascusRoseDarkScheme else DamascusRoseLightScheme
            DESERT_AMBER -> if (darkTheme) DesertAmberDarkScheme else DesertAmberLightScheme
            MIDNIGHT_AMETHYST -> if (darkTheme) MidnightAmethystDarkScheme else MidnightAmethystLightScheme
            NORDIC_SLATE -> if (darkTheme) NordicSlateDarkScheme else NordicSlateLightScheme
        }
        val effective = if (darkTheme && amoled) {
            base.copy(
                background = AmoledBackground,
                surface = AmoledSurface,
                surfaceVariant = AmoledSurfaceVariant,
                outline = AmoledOutline,
                outlineVariant = AmoledOutlineVariant
            )
        } else {
            base
        }
        return RaqeemContrastEngine.enforceSchemeContrast(effective, isDark = darkTheme)
    }
}

@androidx.compose.runtime.Immutable
data class RaqeemGlassColors(
    val surface: Color = ParchmentSurface,
    val surfaceVariant: Color = ParchmentSurfaceVariant,
    val primary: Color = EmeraldPrimary,
    val secondary: Color = GoldAntique,
    val background: Color = ParchmentBackground,
    val isDark: Boolean = false,
    val isAmoled: Boolean = false
)

val LocalUiSurfaceStyle = staticCompositionLocalOf { UiSurfaceStyle.SOFT_NEUMORPH }
val LocalPaletteStyle = staticCompositionLocalOf { PaletteStyle.EMERALD_ISLAMIC }
val LocalHapticsEnabled = staticCompositionLocalOf { true }
val LocalRaqeemGlassColors = staticCompositionLocalOf { RaqeemGlassColors() }
val LocalBlurQualityMode = staticCompositionLocalOf { com.example.domain.BlurQualityMode.AUTO }

@Composable
fun RaqeemTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    paletteStyle: PaletteStyle = PaletteStyle.EMERALD_ISLAMIC,
    surfaceStyle: UiSurfaceStyle = UiSurfaceStyle.SOFT_NEUMORPH,
    blurQualityMode: com.example.domain.BlurQualityMode = com.example.domain.BlurQualityMode.AUTO,
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val isAmoled = themeMode == ThemeMode.AMOLED
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }

    val colorScheme = remember(paletteStyle, darkTheme, isAmoled) {
        paletteStyle.colorScheme(darkTheme = darkTheme, amoled = isAmoled)
    }
    val glassColors = remember(colorScheme, darkTheme, isAmoled) {
        RaqeemGlassColors(
            surface = colorScheme.surface,
            surfaceVariant = colorScheme.surfaceVariant,
            primary = colorScheme.primary,
            secondary = colorScheme.secondary,
            background = colorScheme.background,
            isDark = darkTheme,
            isAmoled = isAmoled
        )
    }
    val dynamicShapes = when (surfaceStyle) {
        UiSurfaceStyle.ARCHITECTURAL_SHARP -> SharpShapes
        UiSurfaceStyle.PILLOW_PLUSH -> PlushShapes
        else -> RaqeemShapes
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view, darkTheme) {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
            onDispose { }
        }
    }

    val platformHaptic = LocalHapticFeedback.current
    val effectiveHaptic = remember(platformHaptic, hapticsEnabled) {
        if (hapticsEnabled) {
            platformHaptic
        } else {
            object : HapticFeedback {
                override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
            }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalUiSurfaceStyle provides surfaceStyle,
        LocalPaletteStyle provides paletteStyle,
        LocalBlurQualityMode provides blurQualityMode,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalHapticFeedback provides effectiveHaptic,
        LocalRaqeemGlassColors provides glassColors,
        LocalSurfaceBackdropColor provides colorScheme.background
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RaqeemTypography,
            shapes = dynamicShapes,
            content = content
        )
    }
}
