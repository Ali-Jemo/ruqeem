package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.seed.RaqeemStaticData
import com.example.domain.BlurQualityMode
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.FontSizePreset
import com.example.domain.HomeBackdropStyle
import com.example.domain.QuranReciter
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.domain.WallpaperItem
import com.example.domain.toArabicDigits
import com.example.service.AdhanAudioCache
import com.example.service.AudioPlaybackState
import com.example.service.ExportUtils
import com.example.service.OfflineAudioDownloadManager
import com.example.ui.components.AppHealthCheckDialog
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.GroupedSettingsCard
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.OfflineCityPickerDialog
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemPerformanceProfile
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.components.SettingsRowItem
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.resolveCornerRadius
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalHapticsEnabled
import com.example.ui.theme.LocalUiSurfaceStyle
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun MediaGalleryScreen(
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
    onPlayAudio: (String, String, String) -> Unit,
    onOpenAudioStudio: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var previewWallpaper by remember { mutableStateOf<WallpaperItem?>(null) }
    var isApplyingWallpaper by remember { mutableStateOf(false) }

    val galleryMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    val wallpaperCols = galleryMetrics.gridColumns.coerceIn(2, 4)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "خلفيات ونغمات إسلامية",
                subtitle = "تصاميم عالية الدقة وأصوات روحانية",
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Transparent),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = galleryMetrics.contentMaxWidth),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (onOpenAudioStudio != null) {
                    item {
                        SoftNeumorphCard(
                            cornerRadius = 22.dp,
                            surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
                            onClick = onOpenAudioStudio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("media_open_audio_studio_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "استوديو صوتيات رقيم الاحترافي",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "مشغّل فينيل وبوستر، معادل EQ، صدى الحرم، وتشغيل ملفاتك المحلية.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Button(onClick = onOpenAudioStudio) {
                                    Text("فتح")
                                }
                            }
                        }
                    }
                }

                item {
                    IslamicSectionHeader(title = "خلفيات الجوال الإسلامية")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        RaqeemStaticData.wallpapers.chunked(wallpaperCols).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { wp ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.68f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { previewWallpaper = wp }
                                            .testTag("wallpaper_card_${wp.id}")
                                    ) {
                                        RaqeemAsyncImage(
                                            resId = wp.drawableRes,
                                            contentDescription = wp.titleAr,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(Color.Transparent, Color(0xCC061E19))
                                                    )
                                                )
                                                .padding(12.dp),
                                            contentAlignment = Alignment.BottomStart
                                        ) {
                                            Column {
                                                Text(
                                                    text = wp.categoryAr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFE5BA5D)
                                                )
                                                Text(
                                                    text = wp.titleAr,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat((wallpaperCols - rowItems.size).coerceAtLeast(0)) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item {
                    IslamicSectionHeader(title = "نغمات وأصوات الأذان والتلاوات")
                }

                items(RaqeemStaticData.muezzins, key = { it.id }) { tone ->
                    val isPlaying = audioState.activeKey == "tone_${tone.id}" &&
                        (audioState.isPlaying || audioState.isBuffering)
                    SoftNeumorphCard(
                        cornerRadius = 20.dp,
                        accentRim = if (isPlaying) MaterialTheme.colorScheme.primary else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tone.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(tone.originAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isPlaying) {
                                    FluidWaveformBars(isPlaying = audioState.isPlaying, barColor = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = {
                                        val sourceUrl = AdhanAudioCache.resolvePlaybackUrl(context, tone)
                                        onPlayAudio("tone_${tone.id}", sourceUrl, tone.nameAr)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = "تشغيل النغمة",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewWallpaper?.let { wp ->
        AlertDialog(
            onDismissRequest = { previewWallpaper = null },
            title = { Text(wp.titleAr) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        RaqeemAsyncImage(
                            resId = wp.drawableRes,
                            contentDescription = wp.titleAr,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!isApplyingWallpaper) {
                                    isApplyingWallpaper = true
                                    coroutineScope.launch {
                                        val res = ExportUtils.applyDrawableAsWallpaperAsync(context, wp.drawableRes)
                                        isApplyingWallpaper = false
                                        Toast.makeText(
                                            context,
                                            if (res.isSuccess) "تم تعيين الخلفية بنجاح" else "تعذر تعيين الخلفية تلقائياً",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        previewWallpaper = null
                                    }
                                }
                            },
                            enabled = !isApplyingWallpaper,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isApplyingWallpaper) "جاري التعيين..." else "تعيين كخلفية")
                        }
                        OutlinedButton(
                            onClick = {
                                ExportUtils.shareDrawableImage(context, wp.drawableRes, wp.titleAr)
                            }
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "مشاركة")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewWallpaper = null }) { Text("إغلاق") }
            }
        )
    }
}

private data class EyeComfortQuickPreset(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val themeMode: ThemeMode,
    val palette: PaletteStyle,
    val surfaceStyle: UiSurfaceStyle
)

private val eyeComfortQuickPresets = listOf(
    EyeComfortQuickPreset(
        id = "calm_emerald",
        titleAr = "سكينة الزمرد",
        subtitleAr = "نهاري مطفي • ناعم",
        themeMode = ThemeMode.LIGHT,
        palette = PaletteStyle.EMERALD_ISLAMIC,
        surfaceStyle = UiSurfaceStyle.SOFT_NEUMORPH
    ),
    EyeComfortQuickPreset(
        id = "quiet_night",
        titleAr = "ليل هادئ",
        subtitleAr = "ليلي سويسري • زجاجي",
        themeMode = ThemeMode.DARK,
        palette = PaletteStyle.NORDIC_SLATE,
        surfaceStyle = UiSurfaceStyle.FROSTED_GLASS
    ),
    EyeComfortQuickPreset(
        id = "amoled_obsidian",
        titleAr = "سواد AMOLED",
        subtitleAr = "أسود نقي • نظيف",
        themeMode = ThemeMode.AMOLED,
        palette = PaletteStyle.KAABA_OBSIDIAN,
        surfaceStyle = UiSurfaceStyle.CRISP_FLAT
    ),
    EyeComfortQuickPreset(
        id = "najaf_dignity",
        titleAr = "وقار النجف",
        subtitleAr = "ذهبي عتيق • مذهب",
        themeMode = ThemeMode.LIGHT,
        palette = PaletteStyle.NAJAF_GOLD,
        surfaceStyle = UiSurfaceStyle.ROYAL_ORNATE
    ),
    EyeComfortQuickPreset(
        id = "madinah_olive",
        titleAr = "هدوء الزيتون",
        subtitleAr = "زيتوني مريح • مخملي",
        themeMode = ThemeMode.LIGHT,
        palette = PaletteStyle.MADINAH_SAGE,
        surfaceStyle = UiSurfaceStyle.PILLOW_PLUSH
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    cachedSurahCount: Int,
    onOpenPrayerTimes: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onToggleAutoLocation: (Boolean) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onPaletteChange: (PaletteStyle) -> Unit,
    onSurfaceStyleChange: (UiSurfaceStyle) -> Unit,
    onBlurQualityModeChange: (BlurQualityMode) -> Unit = {},
    onFontPresetChange: (FontSizePreset) -> Unit,
    onMethodChange: (CalculationMethod) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onClearCache: () -> Unit,
    onBackdropChange: (HomeBackdropStyle) -> Unit = {},
    onReciterChange: (QuranReciter) -> Unit = {},
    onKeepScreenOnChange: (Boolean) -> Unit = {},
    onHapticsEnabledChange: (Boolean) -> Unit = {},
    onShowPrayerSecondsChange: (Boolean) -> Unit = {},
    onResetAppearance: () -> Unit = {},
    onOpenAudioLab: (() -> Unit)? = null,
    onOpenBlockStore: (() -> Unit)? = null,
    onOpenMediaGallery: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hapticsAllowed = LocalHapticsEnabled.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val activeStyle = LocalUiSurfaceStyle.current

    val downloadedAudioIds by OfflineAudioDownloadManager.downloadedIds.collectAsStateWithLifecycle()
    val downloadedAudioBytes by OfflineAudioDownloadManager.totalBytes.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { OfflineAudioDownloadManager.refreshState(context) }
    }

    var showCityDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showReciterDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var showHijriDialog by remember { mutableStateOf(false) }
    var showDownloadsDialog by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }
    var showHealthCheckDialog by remember { mutableStateOf(false) }

    fun tapHaptic() {
        if (hapticsAllowed) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val hijriLabel = when (settings.hijriOffsetDays) {
        0 -> "تصحيح تلقائي"
        else -> if (settings.hijriOffsetDays > 0) "+${toArabicDigits(settings.hijriOffsetDays)} يوم" else "${toArabicDigits(settings.hijriOffsetDays)} يوم"
    }
    val versionAr = toArabicDigits(BuildConfig.VERSION_NAME)
    val audioSizeMb = String.format(Locale.US, "%.1f", downloadedAudioBytes / (1024f * 1024f))

    val settingsMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = settingsMetrics.contentMaxWidth.coerceAtMost(980.dp))
                .testTag("settings_list"),
            contentPadding = PaddingValues(
                start = settingsMetrics.horizontalPadding,
                end = settingsMetrics.horizontalPadding,
                top = 16.dp,
                bottom = if (settingsMetrics.useNavigationRail) 104.dp else 142.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "الإعدادات",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 31.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                        Text(
                            text = "١٢ ثيماً • ٧ أنماط واجهة • تحكم كامل بالتجربة",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = { showAboutSheet = true },
                        shape = CircleShape,
                        color = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.48f else 0.55f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Business,
                                contentDescription = "شركة Jemo",
                                tint = colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Jemo • v$versionAr",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                        }
                    }
                }
            }

            // =================================================================
            // GROUP 1: استوديو الثيمات والمظهر والأنماط (FLAGSHIP)
            // =================================================================
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsGroupLabel("استوديو الثيمات والأنماط")

                    // Live Miniature Preview reflecting active Palette + Mode + Surface Style + Font
                    LiveAppearancePreviewCard(
                        palette = settings.paletteStyle,
                        themeMode = settings.themeMode,
                        surfaceStyle = settings.uiSurfaceStyle,
                        fontPreset = settings.currentFontPreset(),
                        onOpenFullGallery = {
                            tapHaptic()
                            showPaletteSheet = true
                        }
                    )

                    // 1-Tap Eye-Comfort Curated Presets Row («تشكيلات مريحة للعين»)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تشكيلات مريحة للعين بضغطة واحدة",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "ألوان متوازنة",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.primary.copy(alpha = 0.85f)
                            )
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(eyeComfortQuickPresets, key = { it.id }) { preset ->
                                val isActive = settings.themeMode == preset.themeMode &&
                                    settings.paletteStyle == preset.palette &&
                                    settings.uiSurfaceStyle == preset.surfaceStyle
                                Surface(
                                    onClick = {
                                        tapHaptic()
                                        onThemeChange(preset.themeMode)
                                        onPaletteChange(preset.palette)
                                        onSurfaceStyleChange(preset.surfaceStyle)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isActive) {
                                        colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.14f)
                                    } else {
                                        colorScheme.surface
                                    },
                                    modifier = Modifier.testTag("settings_preset_${preset.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(preset.palette.swatchPrimary, preset.palette.swatchSecondary)
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isActive) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "مفعّل",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                text = preset.titleAr,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isActive) colorScheme.primary else colorScheme.onSurface
                                            )
                                            Text(
                                                text = preset.subtitleAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    GroupedSettingsCard {
                        // A. 4-Mode Switcher (تلقائي / نهاري / ليلي / AMOLED)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "وضع الإضاءة",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = settings.themeMode.subtitleAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    onClick = { showThemeDialog = true },
                                    shape = CircleShape,
                                    color = colorScheme.primaryContainer.copy(alpha = 0.50f),
                                    modifier = Modifier.testTag("settings_theme_mode")
                                ) {
                                    Text(
                                        text = settings.themeMode.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            val settingsAdaptive = com.example.ui.components.LocalAdaptiveMetrics.current
                            val renderModeChip: @Composable (ThemeMode, Modifier) -> Unit = { mode, mod ->
                                val selected = settings.themeMode == mode
                                val modeIcon = when (mode) {
                                    ThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto
                                    ThemeMode.LIGHT -> Icons.Filled.LightMode
                                    ThemeMode.DARK -> Icons.Filled.Brightness2
                                    ThemeMode.AMOLED -> Icons.Filled.Brightness4
                                }
                                Surface(
                                    onClick = {
                                        tapHaptic()
                                        onThemeChange(mode)
                                    },
                                    shape = RoundedCornerShape(activeStyle.resolveCornerRadius(12.dp)),
                                    color = if (selected) colorScheme.primary else Color.Transparent,
                                    modifier = mod.testTag("settings_mode_${mode.name.lowercase(Locale.US)}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = modeIcon,
                                            contentDescription = mode.labelAr,
                                            tint = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = mode.labelAr,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                            color = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            if (settingsAdaptive.isNarrowPhone || settingsAdaptive.isLargeFont) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .softNeumorphInset(
                                            cornerRadius = 16.dp,
                                            wellColor = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.58f else 0.85f),
                                            isDark = isDark,
                                            style = activeStyle,
                                            primaryAccent = colorScheme.primary,
                                            secondaryAccent = colorScheme.secondary
                                        )
                                        .padding(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ThemeMode.entries.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            pair.forEach { mode -> renderModeChip(mode, Modifier.weight(1f)) }
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .softNeumorphInset(
                                            cornerRadius = 16.dp,
                                            wellColor = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.58f else 0.85f),
                                            isDark = isDark,
                                            style = activeStyle,
                                            primaryAccent = colorScheme.primary,
                                            secondaryAccent = colorScheme.secondary
                                        )
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ThemeMode.entries.forEach { mode ->
                                        renderModeChip(mode, Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        SettingsRowDivider()

                        // B. 12-Theme Visual Carousel + Full Gallery Sheet Trigger
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "ثيمات التطبيق (${toArabicDigits(PaletteStyle.entries.size)})",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${settings.paletteStyle.labelAr} • ${settings.paletteStyle.subtitleAr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    onClick = {
                                        tapHaptic()
                                        showPaletteSheet = true
                                    },
                                    shape = CircleShape,
                                    color = colorScheme.primaryContainer.copy(alpha = 0.72f),
                                    modifier = Modifier.testTag("settings_palette_style")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "عرض الكل",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(PaletteStyle.entries, key = { it.name }) { palette ->
                                    val selected = settings.paletteStyle == palette
                                    ThemeSwatchMiniCard(
                                        palette = palette,
                                        selected = selected,
                                        onClick = {
                                            tapHaptic()
                                            onPaletteChange(palette)
                                        }
                                    )
                                }
                            }
                        }

                        SettingsRowDivider()

                        // C. 7 Powerful Visual Surface Styles — EACH card renders its OWN style live!
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Layers,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "أنماط الواجهة والبطاقات (${toArabicDigits(UiSurfaceStyle.entries.size)})",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${settings.uiSurfaceStyle.labelAr} — ${settings.uiSurfaceStyle.subtitleAr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(UiSurfaceStyle.entries, key = { it.id }) { style ->
                                    val selected = settings.uiSurfaceStyle == style
                                    SurfaceStylePreviewTile(
                                        style = style,
                                        selected = selected,
                                        isDark = isDark,
                                        onClick = {
                                            tapHaptic()
                                            onSurfaceStyleChange(style)
                                        }
                                    )
                                }
                            }
                        }

                        SettingsRowDivider()

                        // D. Home Backdrop Style (4 atmospheric backgrounds)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "خلفية الصفحة الرئيسية",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = settings.backdropStyle.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(HomeBackdropStyle.entries, key = { it.id }) { backdrop ->
                                    val selected = settings.backdropStyle == backdrop
                                    Surface(
                                        onClick = {
                                            tapHaptic()
                                            onBackdropChange(backdrop)
                                        },
                                        shape = CircleShape,
                                        color = if (selected) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.50f else 0.72f),
                                    ) {
                                        Text(
                                            text = backdrop.titleAr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        SettingsRowDivider()

                        // E. Liquid Glass Engine v3 — Device-Adaptive Blur & Performance Control
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val activeEngineSummary = remember(settings.blurQualityMode) {
                                RaqeemPerformanceProfile.describeActiveTierAr(settings.blurQualityMode)
                            }
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "محرك البلور والأداء",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f)
                                    ) {
                                        Text(
                                            text = activeEngineSummary,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = settings.blurQualityMode.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(BlurQualityMode.entries, key = { it.id }) { mode ->
                                    val selected = settings.blurQualityMode == mode
                                    Surface(
                                        onClick = {
                                            tapHaptic()
                                            onBlurQualityModeChange(mode)
                                        },
                                        shape = CircleShape,
                                        color = if (selected) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.50f else 0.72f)
                                    ) {
                                        Text(
                                            text = mode.labelAr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // GROUP 2: القراءة والخطوط وتجربة الاستخدام
            // =================================================================
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsGroupLabel("القراءة والخطوط وتجربة الاستخدام")
                    GroupedSettingsCard {
                        // Inline 4-Preset Font Size + Live Ayah Preview
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FormatSize,
                                        contentDescription = null,
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "حجم خط القرآن والأدعية",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    onClick = { showFontDialog = true },
                                    shape = CircleShape,
                                    color = colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.testTag("settings_font_size")
                                ) {
                                    Text(
                                        text = settings.currentFontPreset().labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Live Quranic Typography Sample
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .softNeumorphInset(
                                        cornerRadius = 14.dp,
                                        wellColor = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.62f),
                                        isDark = isDark,
                                        style = activeStyle,
                                        primaryAccent = colorScheme.primary,
                                        secondaryAccent = colorScheme.secondary
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val previewFontSp = settings.quranFontSizeSp.coerceIn(19f, 34f)
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = previewFontSp.sp,
                                    lineHeight = (previewFontSp * 1.48f).sp,
                                    color = colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }

                            val currentPreset = settings.currentFontPreset()
                            val fontRows = if (settingsMetrics.isNarrowPhone || settingsMetrics.isLargeFont) {
                                FontSizePreset.entries.chunked(2)
                            } else {
                                listOf(FontSizePreset.entries.toList())
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                fontRows.forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowItems.forEach { preset ->
                                            val selected = currentPreset == preset
                                            Surface(
                                                onClick = {
                                                    tapHaptic()
                                                    onFontPresetChange(preset)
                                                },
                                                shape = RoundedCornerShape(activeStyle.resolveCornerRadius(12.dp)),
                                                color = if (selected) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.48f else 0.68f),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = preset.labelAr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "القارئ الافتراضي للقرآن",
                            subtitle = "يُستخدم عند تشغيل التلاوات داخل المصحف",
                            icon = Icons.Filled.RecordVoiceOver,
                            valueText = settings.selectedReciter.nameAr.substringBefore(" ") + " " + settings.selectedReciter.nameAr.substringAfter(" ").substringBefore(" "),
                            testTagName = "settings_default_reciter",
                            onClick = { showReciterDialog = true }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "إبقاء الشاشة مضاءة أثناء القراءة",
                            subtitle = "يمنع إطفاء الشاشة تلقائياً في المصحف والأدعية",
                            icon = Icons.Filled.Visibility,
                            testTagName = "settings_keep_screen_on",
                            trailing = {
                                Switch(
                                    checked = settings.keepScreenOnWhileReading,
                                    onCheckedChange = {
                                        tapHaptic()
                                        onKeepScreenOnChange(it)
                                    }
                                )
                            }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "الاهتزاز اللمسي التفاعلي",
                            subtitle = "استجابة لمسية لطيفة عند الضغط على الأزرار والتسبيح",
                            icon = Icons.Filled.Vibration,
                            testTagName = "settings_haptics",
                            trailing = {
                                Switch(
                                    checked = settings.hapticsEnabled,
                                    onCheckedChange = {
                                        onHapticsEnabledChange(it)
                                        if (it) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                )
                            }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "إظهار الثواني في عدّاد الصلاة",
                            subtitle = "عرض العدّ التنازلي بدقة الساعات والدقائق والثواني",
                            icon = Icons.Filled.Timer,
                            testTagName = "settings_prayer_seconds",
                            trailing = {
                                Switch(
                                    checked = settings.showPrayerSeconds,
                                    onCheckedChange = {
                                        tapHaptic()
                                        onShowPrayerSecondsChange(it)
                                    }
                                )
                            }
                        )
                    }
                }
            }

            // =================================================================
            // GROUP 3: أدوات التخصيص المتقدمة (Shortcuts to Audio Lab, BlockStore, Wallpapers)
            // =================================================================
            if (onOpenAudioLab != null || onOpenBlockStore != null || onOpenMediaGallery != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsGroupLabel("أدوات التخصيص المتقدمة")
                        GroupedSettingsCard {
                            if (onOpenAudioLab != null) {
                                SettingsRowItem(
                                    title = "مختبر الصوت ومظهر مشغّل الصوت",
                                    subtitle = "المعادل EQ، الصدى، شكل الغلاف، شريط التقدم والأزرار",
                                    icon = Icons.Filled.GraphicEq,
                                    valueText = "فتح",
                                    testTagName = "settings_open_audio_lab",
                                    onClick = onOpenAudioLab
                                )
                            }
                            if (onOpenBlockStore != null) {
                                if (onOpenAudioLab != null) SettingsRowDivider()
                                SettingsRowItem(
                                    title = "تخصيص بلوكات الرئيسية والويدجت",
                                    subtitle = "ترتيب البطاقات وإضافة بلوكات وويدجت سطح المكتب",
                                    icon = Icons.Filled.DashboardCustomize,
                                    valueText = "المتجر",
                                    testTagName = "settings_open_block_store",
                                    onClick = onOpenBlockStore
                                )
                            }
                            if (onOpenMediaGallery != null) {
                                if (onOpenAudioLab != null || onOpenBlockStore != null) SettingsRowDivider()
                                SettingsRowItem(
                                    title = "خلفيات ونغمات إسلامية",
                                    subtitle = "خلفيات عالية الدقة ونغمات مؤذنين جاهزة",
                                    icon = Icons.Filled.Wallpaper,
                                    valueText = "المعرض",
                                    testTagName = "settings_open_media_gallery",
                                    onClick = onOpenMediaGallery
                                )
                            }
                        }
                    }
                }
            }

            // =================================================================
            // GROUP 4: الصلاة والأذان والموقع
            // =================================================================
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsGroupLabel("الصلاة والأذان والموقع")
                    GroupedSettingsCard {
                        SettingsRowItem(
                            title = "الإشعارات والتنبيهات",
                            icon = Icons.Filled.Notifications,
                            valueText = "إدارة",
                            testTagName = "settings_notifications",
                            onClick = onOpenPrayerTimes
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "الأذان والمؤذن",
                            icon = Icons.Filled.VolumeUp,
                            valueText = RaqeemStaticData.muezzins.firstOrNull { it.id == settings.selectedMuezzinId }?.nameAr?.take(16) ?: "مؤذن",
                            testTagName = "settings_adhan",
                            onClick = onOpenPrayerTimes
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "فحص موثوقية الأذان والبطارية",
                            subtitle = "التحقق من الإشعارات، المنبهات، وتقييد البطارية",
                            icon = Icons.Filled.VerifiedUser,
                            valueText = "فحص",
                            testTagName = "settings_health_check",
                            onClick = { showHealthCheckDialog = true }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "طريقة حساب أوقات الصلاة",
                            icon = Icons.Filled.AccessTime,
                            valueText = settings.calculationMethod.nameAr.substringBefore(" ("),
                            testTagName = "settings_calc_method",
                            onClick = { showMethodDialog = true }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "الموقع",
                            icon = Icons.Filled.LocationOn,
                            valueText = settings.cityNameAr,
                            testTagName = "settings_location",
                            onClick = { showCityDialog = true }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "تحديث الموقع تلقائياً",
                            subtitle = "حافظ على دقة أوقات الصلاة والأذان أثناء تنقلك",
                            icon = Icons.Filled.MyLocation,
                            testTagName = "settings_auto_location",
                            trailing = {
                                Switch(
                                    checked = settings.autoUpdateLocation,
                                    onCheckedChange = onToggleAutoLocation
                                )
                            }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "تصحيح التاريخ الهجري",
                            icon = Icons.Filled.CalendarMonth,
                            valueText = hijriLabel,
                            testTagName = "settings_hijri_offset",
                            onClick = { showHijriDialog = true }
                        )
                    }
                }
            }

            // =================================================================
            // GROUP 5: التخزين والضبط
            // =================================================================
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsGroupLabel("التخزين والضبط")
                    GroupedSettingsCard {
                        SettingsRowItem(
                            title = "إدارة التنزيلات والذاكرة",
                            subtitle = "${toArabicDigits(cachedSurahCount)} سورة • ${toArabicDigits(downloadedAudioIds.size)} مقطع صوتي ($audioSizeMb MB)",
                            icon = Icons.Filled.Download,
                            valueText = "إدارة",
                            testTagName = "settings_downloads",
                            onClick = { showDownloadsDialog = true }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "استعادة المظهر الافتراضي",
                            subtitle = "إرجاع الثيم والنمط وحجم الخط للإعدادات الأصلية",
                            icon = Icons.Filled.Refresh,
                            valueText = "إعادة ضبط",
                            testTagName = "settings_reset_appearance",
                            onClick = {
                                tapHaptic()
                                onResetAppearance()
                                Toast.makeText(context, "تمت استعادة المظهر الافتراضي لرقيم", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // =================================================================
            // GROUP 6: شركة Jemo وتفاصيل التطبيق
            // =================================================================
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsGroupLabel("شركة Jemo وتفاصيل التطبيق")
                    GroupedSettingsCard {
                        SettingsRowItem(
                            title = "مشاركة تطبيق رقيم",
                            subtitle = "شارك التطبيق مع العائلة والأصدقاء عبر الرابط العام",
                            icon = Icons.Filled.Share,
                            testTagName = "settings_share_app",
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "تطبيق رقيم من تطوير شركة Jemo — رفيق المؤمن اليومي الشامل: القرآن الكريم بدون إنترنت، استوديو الصوت والبحث الشامل، أوقات الصلاة والأذان، الأدعية والزيارات، اتجاه القبلة، ١٢ ثيماً و٧ أنماط تصميمية.\nhttps://github.com/Ali-Jemo/raqeem-releases"
                                    )
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة تطبيق رقيم"))
                            }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "عن تطبيق رقيم",
                            subtitle = "تطوير شركة Jemo • جميع الحقوق محفوظة",
                            icon = Icons.Filled.Info,
                            valueText = "الإصدار $versionAr",
                            testTagName = "settings_about",
                            onClick = { showAboutSheet = true }
                        )
                    }
                }
            }

            // Branded Jemo Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        RubElHizbEmblem(color = colorScheme.secondary, size = 14.dp)
                        Text(
                            text = "رقيم — من تطوير شركة Jemo",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurfaceVariant
                        )
                        RubElHizbEmblem(color = colorScheme.secondary, size = 14.dp)
                    }
                    Text(
                        text = "Raqeem by Jemo • الإصدار $versionAr • بدون إعلانات أو تتبع",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }

    // =========================================================================
    // DIALOGS & SHEETS
    // =========================================================================

    if (showCityDialog) {
        OfflineCityPickerDialog(
            selectedCityId = settings.cityId,
            onSelectCity = onSelectCity,
            onDismiss = { showCityDialog = false }
        )
    }

    if (showPaletteSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var selectedCategory by remember { mutableStateOf("الكل") }
        val categories = remember { listOf("الكل", "تراثي", "رافديني", "ملكي", "هادئ", "عصري") }
        val visiblePalettes = remember(selectedCategory) {
            if (selectedCategory == "الكل") PaletteStyle.entries
            else PaletteStyle.entries.filter { it.categoryAr == selectedCategory }
        }

        ModalBottomSheet(
            onDismissRequest = { showPaletteSheet = false },
            sheetState = sheetState,
            containerColor = colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "معرض ثيمات رقيم (${toArabicDigits(PaletteStyle.entries.size)})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اختر الهوية اللونية المفضلة للتطبيق (نهاري • ليلي • AMOLED)",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { it }) { cat ->
                        val active = selectedCategory == cat
                        Surface(
                            onClick = {
                                tapHaptic()
                                selectedCategory = cat
                            },
                            shape = CircleShape,
                            color = if (active) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.72f),
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) colorScheme.onPrimary else colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visiblePalettes.chunked(2), key = { it.first().name }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { palette ->
                                val selected = settings.paletteStyle == palette
                                ThemeGalleryGridCard(
                                    palette = palette,
                                    selected = selected,
                                    onClick = {
                                        tapHaptic()
                                        onPaletteChange(palette)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("وضع الإضاءة") },
            text = {
                Column {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tapHaptic()
                                    onThemeChange(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.themeMode == mode, onClick = {
                                tapHaptic()
                                onThemeChange(mode)
                                showThemeDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(mode.labelAr, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text(mode.subtitleAr, style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showThemeDialog = false }) { Text("إغلاق") } }
        )
    }

    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("حجم خط التلاوة والأدعية") },
            text = {
                Column {
                    val current = settings.currentFontPreset()
                    FontSizePreset.entries.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tapHaptic()
                                    onFontPresetChange(preset)
                                    showFontDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = current == preset, onClick = {
                                tapHaptic()
                                onFontPresetChange(preset)
                                showFontDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(preset.labelAr, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFontDialog = false }) { Text("إغلاق") } }
        )
    }

    if (showReciterDialog) {
        AlertDialog(
            onDismissRequest = { showReciterDialog = false },
            title = { Text("القارئ الافتراضي للقرآن الكريم") },
            text = {
                Column {
                    QuranReciter.entries.forEach { reciter ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tapHaptic()
                                    onReciterChange(reciter)
                                    showReciterDialog = false
                                }
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.selectedReciter == reciter, onClick = {
                                tapHaptic()
                                onReciterChange(reciter)
                                showReciterDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(reciter.nameAr, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showReciterDialog = false }) { Text("إغلاق") } }
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("طريقة حساب أوقات الصلاة") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    CalculationMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onMethodChange(method)
                                    showMethodDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.calculationMethod == method, onClick = {
                                onMethodChange(method)
                                showMethodDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(method.nameAr, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMethodDialog = false }) { Text("إغلاق") } }
        )
    }

    if (showHijriDialog) {
        AlertDialog(
            onDismissRequest = { showHijriDialog = false },
            title = { Text("تصحيح التاريخ الهجري") },
            text = {
                Column {
                    listOf(-2, -1, 0, 1, 2).forEach { offset ->
                        val label = when (offset) {
                            0 -> "تصحيح تلقائي (٠)"
                            else -> if (offset > 0) "تقديم +${toArabicDigits(offset)} يوم" else "تأخير ${toArabicDigits(offset)} يوم"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onHijriOffsetChange(offset)
                                    showHijriDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.hijriOffsetDays == offset, onClick = {
                                onHijriOffsetChange(offset)
                                showHijriDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHijriDialog = false }) { Text("إغلاق") } }
        )
    }

    if (showDownloadsDialog) {
        AlertDialog(
            onDismissRequest = { showDownloadsDialog = false },
            title = { Text("إدارة التنزيلات والذاكرة المحلية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "• السور المحفوظة مؤقتاً: ${toArabicDigits(cachedSurahCount)} سورة.\n• المقاطع الصوتية المحفوظة بدون إنترنت: ${toArabicDigits(downloadedAudioIds.size)} مقطع ($audioSizeMb MB).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (downloadedAudioIds.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    OfflineAudioDownloadManager.clearAll(context)
                                    Toast.makeText(context, "تم مسح المقاطع الصوتية المحفوظة", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("مسح الصوتيات المحفوظة ($audioSizeMb MB)")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearCache()
                        showDownloadsDialog = false
                        Toast.makeText(context, "تم مسح السور المحفوظة مؤقتاً", Toast.LENGTH_SHORT).show()
                    },
                    enabled = cachedSurahCount > 0
                ) { Text("مسح ذاكرة السور") }
            },
            dismissButton = {
                TextButton(onClick = { showDownloadsDialog = false }) { Text("إغلاق") }
            }
        )
    }

    // Official Jemo Company Branded About Sheet
    if (showAboutSheet) {
        val aboutSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAboutSheet = false },
            sheetState = aboutSheetState,
            containerColor = colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Jemo × Raqeem Illuminated Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    settings.paletteStyle.heroDeep,
                                    settings.paletteStyle.heroMid,
                                    settings.paletteStyle.heroBright
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RubElHizbEmblem(color = GoldLight, size = 22.dp)
                            Text(
                                text = "رقيم — Raqeem",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            RubElHizbEmblem(color = GoldLight, size = 22.dp)
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Business,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "إحدى منتجات شركة Jemo (Jemo Inc.)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Text(
                            text = "الإصدار $versionAr (البناء ${toArabicDigits(BuildConfig.VERSION_CODE)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }
                }

                // Detailed Company & App Info Cards
                AboutInfoBlock(
                    icon = Icons.Filled.Business,
                    title = "الشركة المطوّرة — Jemo",
                    body = "تطبيق رقيم مطوَّر ومملوك بالكامل لشركة Jemo المتخصصة في صناعة التطبيقات العربية والإسلامية الحديثة بأعلى معايير الأداء، التصميم الهادئ، واحترام خصوصية المستخدم."
                )

                AboutInfoBlock(
                    icon = Icons.Filled.AutoAwesome,
                    title = "عن منظومة رقيم",
                    body = "رفيق المؤمن اليومي الشامل: يجمع بين المصحف الشريف كاملاً بدون إنترنت (٦٠٤ صفحة مع التفسير الميسّر)، استوديو الصوت والبحث الشامل بمحرك Mochy الاحترافي ومعالج DSP، أوقات الصلاة والأذان الدقيق، الأدعية والزيارات والأذكار، بوصلة القبلة بالواقع المعزز، الختمات وفرائضي، مع ١٢ ثيماً و٧ أنماط تصميمية متقدمة."
                )

                AboutInfoBlock(
                    icon = Icons.Filled.VerifiedUser,
                    title = "الخصوصية والاستقلالية",
                    body = "يعمل التطبيق بكفاءة عالية بدون إنترنت، بدون إعلانات مزعجة، وبدون أي تتبع أو بيع لبيانات المستخدم."
                )

                Text(
                    text = "© ٢٠٢٦ شركة Jemo — جميع الحقوق محفوظة",
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }
    }

    if (showHealthCheckDialog) {
        AppHealthCheckDialog(
            settings = settings,
            onDismiss = { showHealthCheckDialog = false }
        )
    }
}

@Composable
private fun LiveAppearancePreviewCard(
    palette: PaletteStyle,
    themeMode: ThemeMode,
    surfaceStyle: UiSurfaceStyle,
    fontPreset: FontSizePreset,
    onOpenFullGallery: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 22.dp,
        surfaceColor = colorScheme.surface,
        accentRim = colorScheme.primary,
        onClick = onOpenFullGallery,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Miniature Theme Hero Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(palette.heroDeep, palette.heroMid, palette.heroBright)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "معاينة حية • ${palette.labelAr}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${surfaceStyle.labelAr} • ${themeMode.labelAr} • خط ${fontPreset.labelAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "١٢ ثيماً",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Miniature Surface/Button Preview Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(colorScheme.primary)
                    )
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(colorScheme.secondary)
                    )
                    Text(
                        text = "اضغط لفتح معرض الثيمات الكامل",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primary
                ) {
                    Text(
                        text = "مُفعّل",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeSwatchMiniCard(
    palette: PaletteStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val borderColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.65f),
        animationSpec = tween(180),
        label = "theme_swatch_border"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            colorScheme.primaryContainer.copy(alpha = if (isDark) 0.48f else 0.72f)
        } else {
            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.42f else 0.55f)
        },
        modifier = Modifier
            .width(114.dp)
            .testTag("settings_palette_${palette.name.lowercase(Locale.US)}")
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(listOf(palette.heroDeep, palette.heroMid, palette.heroBright))
                    )
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.BottomStart),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(palette.swatchSecondary)
                    )
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                    )
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "محدد",
                            tint = palette.heroDeep,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = palette.labelAr,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) colorScheme.primary else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = palette.categoryAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ThemeGalleryGridCard(
    palette: PaletteStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            colorScheme.primaryContainer.copy(alpha = if (isDark) 0.48f else 0.72f)
        } else {
            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.42f else 0.56f)
        },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(listOf(palette.heroDeep, palette.heroMid, palette.heroBright))
                    )
                    .padding(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.28f),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = palette.categoryAr,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "محدد",
                            tint = palette.heroDeep,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.align(Alignment.BottomStart),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(palette.swatchPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(palette.swatchSecondary)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = palette.labelAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) colorScheme.primary else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = palette.subtitleAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun SurfaceStylePreviewTile(
    style: UiSurfaceStyle,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val resolvedCorner = style.resolveCornerRadius(18.dp)
    val tileSurface = if (selected) {
        colorScheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.72f)
    } else {
        colorScheme.surface
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(resolvedCorner),
        color = Color.Transparent,
        modifier = Modifier
            .width(136.dp)
            .testTag("settings_surface_${style.id}")
    ) {
        // Each card renders ITSELF with its OWN UiSurfaceStyle so the user previews all 7 styles live!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .softNeumorphBevel(
                    cornerRadius = 18.dp,
                    surfaceColor = tileSurface,
                    isDark = isDark,
                    accentRim = if (selected) colorScheme.primary else null,
                    style = style,
                    primaryAccent = colorScheme.primary,
                    secondaryAccent = colorScheme.secondary
                )
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(style.resolveCornerRadius(10.dp)),
                        color = if (selected) colorScheme.primary else colorScheme.primaryContainer.copy(alpha = 0.70f)
                    ) {
                        Text(
                            text = style.shortTagAr,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = if (selected) colorScheme.onPrimary else colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "محدد",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = style.labelAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) colorScheme.primary else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = style.subtitleAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun AboutInfoBlock(
    icon: ImageVector,
    title: String,
    body: String
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 18.dp,
        surfaceColor = colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 6.dp)
    )
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.6.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    )
}
