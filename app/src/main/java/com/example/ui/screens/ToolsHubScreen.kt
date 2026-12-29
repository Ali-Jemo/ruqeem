package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign
import com.example.data.seed.RaqeemStaticData
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.FontSizePreset
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.domain.WallpaperItem
import com.example.domain.toArabicDigits
import com.example.service.AdhanAudioCache
import com.example.service.AudioPlaybackState
import com.example.service.ExportUtils
import com.example.ui.components.AppHealthCheckDialog
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.GroupedSettingsCard
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SettingsRowItem
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalUiSurfaceStyle
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode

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

    Scaffold(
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
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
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
                        RaqeemStaticData.wallpapers.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { wp ->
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
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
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
    onFontPresetChange: (FontSizePreset) -> Unit,
    onMethodChange: (CalculationMethod) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onClearCache: () -> Unit
) {
    val context = LocalContext.current
    var showCityDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showPaletteDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var showHijriDialog by remember { mutableStateOf(false) }
    var showDownloadsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showHealthCheckDialog by remember { mutableStateOf(false) }

    val hijriLabel = when (settings.hijriOffsetDays) {
        0 -> "تصحيح تلقائي"
        else -> if (settings.hijriOffsetDays > 0) "+${toArabicDigits(settings.hijriOffsetDays)} يوم" else "${toArabicDigits(settings.hijriOffsetDays)} يوم"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("settings_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    text = "الإعدادات",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Group 1: الإشعارات والأذان
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsGroupLabel("الإشعارات والأذان")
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
                    }
                }
            }

            // Group 2: التخصيص والمظهر
            item {
                val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
                val isFlat = LocalUiSurfaceStyle.current == UiSurfaceStyle.CRISP_FLAT
                val wellColor = if (isDark) Color(0xFF0E1B18) else Color(0xFFEAF0ED)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsGroupLabel("التخصيص والمظهر")
                    GroupedSettingsCard {
                        // Prominent live Soft Neumorph vs Crisp Flat switcher
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "نمط الواجهة والبطاقات",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = settings.uiSurfaceStyle.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .softNeumorphInset(
                                        cornerRadius = 16.dp,
                                        wellColor = wellColor,
                                        isDark = isDark,
                                        flat = isFlat
                                    )
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                UiSurfaceStyle.entries.forEach { style ->
                                    val selected = settings.uiSurfaceStyle == style
                                    Surface(
                                        onClick = { onSurfaceStyleChange(style) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(
                                                if (selected) {
                                                    Modifier.softNeumorphBevel(
                                                        cornerRadius = 12.dp,
                                                        surfaceColor = MaterialTheme.colorScheme.surface,
                                                        isDark = isDark,
                                                        accentRim = MaterialTheme.colorScheme.primary,
                                                        flat = isFlat
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .testTag("settings_surface_${style.id}")
                                    ) {
                                        Text(
                                            text = style.labelAr,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 11.dp)
                                        )
                                    }
                                }
                            }
                        }
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "مظهر التطبيق",
                            icon = Icons.Filled.Brightness4,
                            valueText = settings.themeMode.labelAr,
                            testTagName = "settings_theme_mode",
                            onClick = { showThemeDialog = true }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "الهوية اللونية",
                            subtitle = settings.paletteStyle.subtitleAr,
                            icon = Icons.Filled.Palette,
                            valueText = settings.paletteStyle.labelAr,
                            testTagName = "settings_palette_style",
                            onClick = { showPaletteDialog = true }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "حجم الخط",
                            icon = Icons.Filled.FormatSize,
                            valueText = settings.currentFontPreset().labelAr,
                            testTagName = "settings_font_size",
                            onClick = { showFontDialog = true }
                        )
                    }
                }
            }

            // Group 3: الإعدادات العامة
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsGroupLabel("الإعدادات العامة")
                    GroupedSettingsCard {
                        SettingsRowItem(
                            title = "إدارة التنزيلات",
                            icon = Icons.Filled.Download,
                            valueText = "${toArabicDigits(cachedSurahCount)} سورة",
                            testTagName = "settings_downloads",
                            onClick = { showDownloadsDialog = true }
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

            // Group 4: ادعم التطبيق
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsGroupLabel("ادعم التطبيق")
                    GroupedSettingsCard {
                        SettingsRowItem(
                            title = "مشاركة التطبيق",
                            icon = Icons.Filled.Share,
                            testTagName = "settings_share_app",
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "تطبيق رقيم — رفيق المؤمن اليومي: القرآن الكريم، أوقات الصلاة، الأدعية والزيارات، اتجاه القبلة، فرائضي والختمات."
                                    )
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة تطبيق رقيم"))
                            }
                        )
                        SettingsRowDivider()
                        SettingsRowItem(
                            title = "عن تطبيق رقيم",
                            icon = Icons.Filled.Info,
                            valueText = "الإصدار ٢.٠",
                            testTagName = "settings_about",
                            onClick = { showAboutDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("اختر المدينة") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(RaqeemStaticData.cities, key = { it.id }) { city ->
                        val selected = city.id == settings.cityId
                        Surface(
                            onClick = {
                                onSelectCity(city)
                                showCityDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(city.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(city.countryAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCityDialog = false }) { Text("إغلاق") } }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("مظهر التطبيق") },
            text = {
                Column {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onThemeChange(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.themeMode == mode, onClick = {
                                onThemeChange(mode)
                                showThemeDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(mode.labelAr, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showThemeDialog = false }) { Text("إغلاق") } }
        )
    }

    if (showPaletteDialog) {
        AlertDialog(
            onDismissRequest = { showPaletteDialog = false },
            title = { Text("الهوية اللونية لتطبيق رقيم") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaletteStyle.entries.forEach { style ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPaletteChange(style)
                                    showPaletteDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.paletteStyle == style, onClick = {
                                onPaletteChange(style)
                                showPaletteDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(style.labelAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(style.subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPaletteDialog = false }) { Text("إغلاق") } }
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
                                    onFontPresetChange(preset)
                                    showFontDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = current == preset, onClick = {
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

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("طريقة حساب أوقات الصلاة") },
            text = {
                Column {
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
            title = { Text("إدارة التنزيلات المحلية") },
            text = {
                Text(
                    "عدد السور المحفوظة حالياً للقراءة دون إنترنت: ${toArabicDigits(cachedSurahCount)} سورة.\nيمكنك مسح الذاكرة المؤقتة لإعادة تحميل السور عند الحاجة."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearCache()
                        showDownloadsDialog = false
                        Toast.makeText(context, "تم مسح السور المحفوظة مؤقتاً", Toast.LENGTH_SHORT).show()
                    },
                    enabled = cachedSurahCount > 0
                ) { Text("مسح التنزيلات") }
            },
            dismissButton = {
                TextButton(onClick = { showDownloadsDialog = false }) { Text("إغلاق") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("عن تطبيق رقيم") },
            text = {
                Text(
                    "رقيم هو رفيق المؤمن اليومي الشامل، يجمع بين القرآن الكريم بالتفسير والتلاوة، أوقات الصلاة والأذان، الأدعية والزيارات والأذكار، اتجاه القبلة والمراقد، الختمات وفرائضي ومواسم الطاعات، بتصميم عصري مستوحى برهافة من جماليات العمارة الإسلامية والرافدينية."
                )
            },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("حسناً") } }
        )
    }

    if (showHealthCheckDialog) {
        AppHealthCheckDialog(
            settings = settings,
            onDismiss = { showHealthCheckDialog = false }
        )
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
