package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.rotate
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
import com.example.data.local.RaqeemBackupSummary
import com.example.data.seed.RaqeemStaticData
import com.example.domain.BlurQualityMode
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.FontSizePreset
import com.example.domain.HomeBackdropStyle
import com.example.domain.QuranReciter
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.domain.toArabicDigits
import com.example.service.OfflineAudioDownloadManager
import com.example.ui.components.AppHealthCheckDialog
import com.example.ui.components.LocalAdaptiveMetrics
import com.example.ui.components.OfflineCityPickerDialog
import com.example.ui.components.RaqeemGlassButton as Button
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import com.example.ui.components.RaqeemGlassSurface as Surface
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.components.SettingsRowItem
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.resolveCornerRadius
import com.example.ui.components.softNeumorphBevel
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalHapticsEnabled
import com.example.ui.theme.LocalUiSurfaceStyle
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        subtitleAr = "نهاري مطفي • بطاقات ناعمة",
        themeMode = ThemeMode.LIGHT,
        palette = PaletteStyle.EMERALD_ISLAMIC,
        surfaceStyle = UiSurfaceStyle.SOFT_NEUMORPH
    ),
    EyeComfortQuickPreset(
        id = "quiet_night",
        titleAr = "ليل هادئ",
        subtitleAr = "ليلي رمادي سويسري • زجاجي ناعم",
        themeMode = ThemeMode.DARK,
        palette = PaletteStyle.NORDIC_SLATE,
        surfaceStyle = UiSurfaceStyle.FROSTED_GLASS
    ),
    EyeComfortQuickPreset(
        id = "amoled_obsidian",
        titleAr = "سواد AMOLED",
        subtitleAr = "أسود نقي مريح ليلاً • نظيف",
        themeMode = ThemeMode.AMOLED,
        palette = PaletteStyle.KAABA_OBSIDIAN,
        surfaceStyle = UiSurfaceStyle.CRISP_FLAT
    ),
    EyeComfortQuickPreset(
        id = "najaf_dignity",
        titleAr = "وقار النجف",
        subtitleAr = "ذهبي عتيق دافئ • مذهب هادئ",
        themeMode = ThemeMode.LIGHT,
        palette = PaletteStyle.NAJAF_GOLD,
        surfaceStyle = UiSurfaceStyle.ROYAL_ORNATE
    ),
    EyeComfortQuickPreset(
        id = "madinah_olive",
        titleAr = "هدوء الزيتون",
        subtitleAr = "زيتوني مريح للعين • مخملي",
        themeMode = ThemeMode.LIGHT,
        palette = PaletteStyle.MADINAH_SAGE,
        surfaceStyle = UiSurfaceStyle.PILLOW_PLUSH
    )
)

private enum class SettingsSectionId {
    APPEARANCE,
    READING,
    PRAYER,
    ADVANCED,
    BACKUP,
    ABOUT
}

/**
 * Calm, eye-friendly collapsible Settings Hub for Raqeem.
 * Designed around generous whitespace, soft neutral cards, instant live search,
 * and dedicated bottom sheets for dense visual pickers (12 themes, 7 surface styles, presets).
 */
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
    onReplayOnboarding: (() -> Unit)? = null,
    onOpenAudioLab: (() -> Unit)? = null,
    onOpenBlockStore: (() -> Unit)? = null,
    onOpenMediaGallery: (() -> Unit)? = null,
    onExportBackupJson: (suspend () -> String)? = null,
    onInspectBackupJson: (suspend (String) -> Result<RaqeemBackupSummary>)? = null,
    onRestoreBackupJson: (suspend (String) -> Result<RaqeemBackupSummary>)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hapticsAllowed = LocalHapticsEnabled.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val activeStyle = LocalUiSurfaceStyle.current
    val settingsMetrics = LocalAdaptiveMetrics.current

    val downloadedAudioIds by OfflineAudioDownloadManager.downloadedIds.collectAsStateWithLifecycle()
    val downloadedAudioBytes by OfflineAudioDownloadManager.totalBytes.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { OfflineAudioDownloadManager.refreshState(context) }
    }

    // Search & Collapsible Accordion state (only Appearance open initially for a calm first glance)
    var searchQuery by remember { mutableStateOf("") }
    var expandedSections by remember { mutableStateOf(setOf(SettingsSectionId.APPEARANCE)) }

    // Modal Sheets & Dialogs
    var showCityDialog by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showSurfaceSheet by remember { mutableStateOf(false) }
    var showPresetsSheet by remember { mutableStateOf(false) }
    var showBackdropDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showReciterDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var showHijriDialog by remember { mutableStateOf(false) }
    var showDownloadsDialog by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }
    var showHealthCheckDialog by remember { mutableStateOf(false) }

    // Local JSON Backup & Restore state
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var pendingRestoreSummary by remember { mutableStateOf<RaqeemBackupSummary?>(null) }
    var isBackupBusy by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null || onExportBackupJson == null) return@rememberLauncherForActivityResult
        scope.launch {
            isBackupBusy = true
            val result = runCatching {
                val json = onExportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: error("تعذر فتح الملف للحفظ")
                }
            }
            isBackupBusy = false
            if (result.isSuccess) {
                Toast.makeText(context, "تم حفظ النسخة الاحتياطية بنجاح", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "تعذر تصدير النسخة الاحتياطية", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null || onInspectBackupJson == null) return@rememberLauncherForActivityResult
        scope.launch {
            isBackupBusy = true
            var exceededLimit = false
            val raw = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val bytes = com.example.service.RaqeemSecurityGuard.readBoundedBytes(
                            input = stream,
                            maxBytes = com.example.service.RaqeemSecurityGuard.MAX_BACKUP_JSON_BYTES
                        )
                        if (bytes == null) {
                            exceededLimit = true
                            null
                        } else {
                            bytes.toString(Charsets.UTF_8)
                        }
                    }
                }.getOrNull()
            }
            if (exceededLimit) {
                isBackupBusy = false
                Toast.makeText(context, "حجم ملف النسخة الاحتياطية كبير جداً (الحد الأقصى ٤ ميغابايت)", Toast.LENGTH_LONG).show()
                return@launch
            }
            if (raw.isNullOrBlank()) {
                isBackupBusy = false
                Toast.makeText(context, "تعذر قراءة الملف المختار", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val inspection = onInspectBackupJson(raw)
            isBackupBusy = false
            inspection.onSuccess { summary ->
                pendingRestoreJson = raw
                pendingRestoreSummary = summary
            }.onFailure { err ->
                Toast.makeText(
                    context,
                    err.message ?: "الملف ليس نسخة احتياطية صالحة لرقيم",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun tapHaptic() {
        if (hapticsAllowed) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun toggleSection(id: SettingsSectionId) {
        tapHaptic()
        expandedSections = if (id in expandedSections) expandedSections - id else expandedSections + id
    }

    val q = searchQuery.trim()
    fun matches(vararg keywords: String): Boolean {
        if (q.isEmpty()) return true
        return keywords.any { it.contains(q, ignoreCase = true) }
    }

    val showAppearanceSection = matches(
        "المظهر", "الراحة البصرية", "الثيم", "ثيم", "ثيمات", "ألوان", "الوان",
        "إضاءة", "اضاءة", "ليلي", "نهاري", "AMOLED", "تلقائي", "نمط", "البطاقات",
        "زجاج", "خلفية", "تشكيلات", settings.paletteStyle.labelAr, settings.uiSurfaceStyle.labelAr
    )
    val showReadingSection = matches(
        "القراءة", "الخط", "خط", "الخطوط", "حجم", "القارئ", "قارئ", "تلاوة",
        "الشاشة", "مضاءة", "اهتزاز", "لمسي", "ثواني", "العدّاد", "العداد",
        settings.selectedReciter.nameAr
    )
    val showPrayerSection = matches(
        "الصلاة", "الأذان", "الاذان", "المؤذن", "الموقع", "المدينة", "تلقائي",
        "حساب", "الجعفري", "التاريخ", "الهجري", "إشعارات", "اشعارات", "تنبيهات",
        "فحص", "البطارية", settings.cityNameAr
    )
    val showAdvancedSection = (onOpenAudioLab != null || onOpenBlockStore != null || onOpenMediaGallery != null) && matches(
        "التخصيص", "متقدمة", "الصوت", "مختبر", "المعادل", "EQ", "بلوكات", "الويدجت",
        "ويدجت", "خلفيات", "نغمات", "معرض"
    )
    val showBackupSection = matches(
        "النسخ", "احتياطي", "نسخة", "تصدير", "استعادة", "استيراد", "بيانات", "JSON",
        "التخزين", "التنزيلات", "الذاكرة", "مسح", "إعادة ضبط", "افتراضي"
    )
    val showAboutSection = matches(
        "عن", "رقيم", "Jemo", "مشاركة", "الإصدار", "الاصدار", "حول", "الشركة"
    )
    val hasAnySection = showAppearanceSection || showReadingSection || showPrayerSection ||
        showAdvancedSection || showBackupSection || showAboutSection

    val hijriLabel = when (settings.hijriOffsetDays) {
        0 -> "تلقائي"
        else -> if (settings.hijriOffsetDays > 0) "+${toArabicDigits(settings.hijriOffsetDays)} يوم" else "${toArabicDigits(settings.hijriOffsetDays)} يوم"
    }
    val versionAr = toArabicDigits(BuildConfig.VERSION_NAME)
    val audioSizeMb = String.format(Locale.US, "%.1f", downloadedAudioBytes / (1024f * 1024f))
    val shortReciterName = remember(settings.selectedReciter) {
        val parts = settings.selectedReciter.nameAr.split(" ")
        parts.take(2).joinToString(" ")
    }
    val selectedMuezzinShort = remember(settings.selectedMuezzinId) {
        RaqeemStaticData.muezzins.firstOrNull { it.id == settings.selectedMuezzinId }?.nameAr?.take(18) ?: "مؤذن"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = settingsMetrics.contentMaxWidth.coerceAtMost(820.dp))
                .testTag("settings_list"),
            contentPadding = PaddingValues(
                start = settingsMetrics.horizontalPadding,
                end = settingsMetrics.horizontalPadding,
                top = 18.dp,
                bottom = if (settingsMetrics.useNavigationRail) 104.dp else 142.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Serene Minimal Header
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                            text = "مرتّبة بهدوء • اضغط على أي قسم لفتحه",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = { showAboutSheet = true },
                        shape = CircleShape,
                        color = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.72f),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primary)
                            )
                            Text(
                                text = "v$versionAr",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 2. Smart Live Search Bar
            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "ابحث في الإعدادات (ثيم، خط، أذان، نسخ احتياطي...)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث",
                            tint = colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("settings_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "مسح البحث",
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_input")
                )
            }

            // 3. Calm Compact Summary Bar (visible when not searching)
            if (q.isEmpty()) {
                item(key = "calm_summary") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colorScheme.surface.copy(alpha = if (isDark) 0.78f else 0.90f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    settings.paletteStyle.swatchPrimary,
                                                    settings.paletteStyle.swatchSecondary
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Palette,
                                        contentDescription = null,
                                        tint = com.example.ui.theme.RaqeemContrastEngine.accessibleContentColorFor(settings.paletteStyle.swatchPrimary),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${settings.paletteStyle.labelAr} • ${settings.themeMode.labelAr}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${settings.cityNameAr} • ${settings.uiSurfaceStyle.labelAr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    tapHaptic()
                                    val nextMode = when (settings.themeMode) {
                                        ThemeMode.LIGHT -> ThemeMode.DARK
                                        ThemeMode.DARK -> ThemeMode.AMOLED
                                        ThemeMode.AMOLED -> ThemeMode.LIGHT
                                        ThemeMode.SYSTEM -> if (isDark) ThemeMode.LIGHT else ThemeMode.DARK
                                    }
                                    onThemeChange(nextMode)
                                },
                                shape = CircleShape,
                                color = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.48f else 0.70f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_quick_mode_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.Brightness2,
                                        contentDescription = "تبديل الإضاءة",
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isDark) "نهاري" else "ليلي",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Empty search state
            if (!hasAnySection) {
                item(key = "empty_search") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colorScheme.surface.copy(alpha = if (isDark) 0.75f else 0.90f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "لا توجد إعدادات مطابقة لـ «$q»",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                            TextButton(onClick = { searchQuery = "" }) {
                                Text("مسح البحث وإظهار كل الأقسام")
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 1: المظهر والراحة البصرية (Clean, zero-clutter accordion)
            // =================================================================
            if (showAppearanceSection) {
                item(key = "section_appearance") {
                    val isOpen = q.isNotEmpty() || SettingsSectionId.APPEARANCE in expandedSections
                    CalmCollapsibleSectionCard(
                        title = "المظهر والراحة البصرية",
                        summary = "${settings.paletteStyle.labelAr} • ${settings.uiSurfaceStyle.labelAr} • ${settings.themeMode.labelAr}",
                        icon = Icons.Filled.Palette,
                        expanded = isOpen,
                        onToggle = { toggleSection(SettingsSectionId.APPEARANCE) },
                        testTagName = "settings_section_appearance"
                    ) {
                        // Clean 4-pill illumination mode selector
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "جودة التأثيرات والضبابية",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_blur_quality_mode"),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BlurQualityMode.entries.forEach { mode ->
                                    val selected = settings.blurQualityMode == mode
                                    Surface(
                                        onClick = {
                                            tapHaptic()
                                            onBlurQualityModeChange(mode)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) {
                                            colorScheme.primary
                                        } else {
                                            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.40f else 0.65f)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("settings_blur_${mode.id}")
                                    ) {
                                        Text(
                                            text = mode.labelAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = settings.blurQualityMode.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = "وضع الإضاءة",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_theme_mode"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemeMode.entries.forEach { mode ->
                                    val selected = settings.themeMode == mode
                                    val chipBg by animateColorAsState(
                                        targetValue = if (selected) {
                                            colorScheme.primary
                                        } else {
                                            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.40f else 0.65f)
                                        },
                                        animationSpec = tween(180),
                                        label = "calm_mode_bg"
                                    )
                                    val icon = when (mode) {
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
                                        shape = RoundedCornerShape(14.dp),
                                        color = chipBg,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("settings_mode_${mode.name.lowercase(Locale.US)}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = mode.labelAr,
                                                tint = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = mode.labelAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        CalmDivider()
                        SettingsRowItem(
                            title = "تشكيلات مريحة للعين",
                            subtitle = "إعدادات لونية جاهزة ومتوازنة بضغطة واحدة",
                            icon = Icons.Filled.Spa,
                            valueText = "٥ تشكيلات",
                            testTagName = "settings_open_presets",
                            onClick = {
                                tapHaptic()
                                showPresetsSheet = true
                            }
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "ألوان وثيم التطبيق",
                            subtitle = settings.paletteStyle.subtitleAr,
                            icon = Icons.Filled.Palette,
                            valueText = settings.paletteStyle.labelAr,
                            testTagName = "settings_open_theme_gallery",
                            onClick = {
                                tapHaptic()
                                showPaletteSheet = true
                            }
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "نمط البطاقات والواجهة",
                            subtitle = settings.uiSurfaceStyle.subtitleAr,
                            icon = Icons.Filled.Layers,
                            valueText = settings.uiSurfaceStyle.labelAr,
                            testTagName = "settings_open_surface_styles",
                            onClick = {
                                tapHaptic()
                                showSurfaceSheet = true
                            }
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "خلفية الصفحة الرئيسية",
                            subtitle = settings.backdropStyle.subtitleAr,
                            icon = Icons.Filled.Wallpaper,
                            valueText = settings.backdropStyle.titleAr,
                            testTagName = "settings_open_backdrop",
                            onClick = {
                                tapHaptic()
                                showBackdropDialog = true
                            }
                        )
                    }
                }
            }

            // =================================================================
            // SECTION 2: القراءة والخطوط وتجربة الاستخدام
            // =================================================================
            if (showReadingSection) {
                item(key = "section_reading") {
                    val isOpen = q.isNotEmpty() || SettingsSectionId.READING in expandedSections
                    CalmCollapsibleSectionCard(
                        title = "القراءة والخطوط والراحة",
                        summary = "خط ${settings.currentFontPreset().labelAr} • $shortReciterName",
                        icon = Icons.Filled.MenuBook,
                        expanded = isOpen,
                        onToggle = { toggleSection(SettingsSectionId.READING) },
                        testTagName = "settings_section_reading"
                    ) {
                        // Serene live Bismillah preview + clean 4-size selector
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "حجم خط القرآن والأدعية",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = settings.currentFontPreset().labelAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary,
                                    modifier = Modifier.testTag("settings_font_size")
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.35f else 0.55f))
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FontSizePreset.entries.forEach { preset ->
                                    val selected = currentPreset == preset
                                    Surface(
                                        onClick = {
                                            tapHaptic()
                                            onFontPresetChange(preset)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) {
                                            colorScheme.primary
                                        } else {
                                            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.40f else 0.65f)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = preset.labelAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        CalmDivider()
                        SettingsRowItem(
                            title = "القارئ الافتراضي للقرآن",
                            subtitle = "يُستخدم تلقائياً عند تشغيل التلاوات",
                            icon = Icons.Filled.RecordVoiceOver,
                            valueText = shortReciterName,
                            testTagName = "settings_default_reciter",
                            onClick = { showReciterDialog = true }
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "إبقاء الشاشة مضاءة أثناء القراءة",
                            subtitle = "يمنع إطفاء الشاشة في المصحف والأدعية",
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
                        CalmDivider()
                        SettingsRowItem(
                            title = "الاهتزاز اللمسي التفاعلي",
                            subtitle = "استجابة لطيفة عند اللمس والتسبيح",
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
                        CalmDivider()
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
            // SECTION 3: الصلاة والأذان والموقع
            // =================================================================
            if (showPrayerSection) {
                item(key = "section_prayer") {
                    val isOpen = q.isNotEmpty() || SettingsSectionId.PRAYER in expandedSections
                    CalmCollapsibleSectionCard(
                        title = "الصلاة والأذان والموقع",
                        summary = "${settings.cityNameAr} • ${settings.calculationMethod.nameAr.substringBefore(" (")}",
                        icon = Icons.Filled.AccessTime,
                        expanded = isOpen,
                        onToggle = { toggleSection(SettingsSectionId.PRAYER) },
                        testTagName = "settings_section_prayer"
                    ) {
                        SettingsRowItem(
                            title = "المدينة والموقع",
                            icon = Icons.Filled.LocationOn,
                            valueText = settings.cityNameAr,
                            testTagName = "settings_location",
                            onClick = { showCityDialog = true }
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "تحديث الموقع تلقائياً",
                            subtitle = "حافظ على دقة المواقيت والأذان أثناء تنقلك",
                            icon = Icons.Filled.MyLocation,
                            testTagName = "settings_auto_location",
                            trailing = {
                                Switch(
                                    checked = settings.autoUpdateLocation,
                                    onCheckedChange = onToggleAutoLocation
                                )
                            }
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "طريقة حساب أوقات الصلاة",
                            icon = Icons.Filled.AccessTime,
                            valueText = settings.calculationMethod.nameAr.substringBefore(" ("),
                            testTagName = "settings_calc_method",
                            onClick = { showMethodDialog = true }
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "تصحيح التاريخ الهجري",
                            icon = Icons.Filled.CalendarMonth,
                            valueText = hijriLabel,
                            testTagName = "settings_hijri_offset",
                            onClick = { showHijriDialog = true }
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "الأذان والمؤذن",
                            icon = Icons.Filled.VolumeUp,
                            valueText = selectedMuezzinShort,
                            testTagName = "settings_adhan",
                            onClick = onOpenPrayerTimes
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "الإشعارات والتنبيهات",
                            icon = Icons.Filled.Notifications,
                            valueText = "إدارة",
                            testTagName = "settings_notifications",
                            onClick = onOpenPrayerTimes
                        )
                        CalmDivider()
                        SettingsRowItem(
                            title = "فحص موثوقية الأذان والبطارية",
                            subtitle = "التحقق من المنبهات الدقيقة وإذن الإشعارات",
                            icon = Icons.Filled.VerifiedUser,
                            valueText = "فحص",
                            testTagName = "settings_health_check",
                            onClick = { showHealthCheckDialog = true }
                        )
                    }
                }
            }

            // =================================================================
            // SECTION 4: أدوات التخصيص المتقدمة
            // =================================================================
            if (showAdvancedSection) {
                item(key = "section_advanced") {
                    val isOpen = q.isNotEmpty() || SettingsSectionId.ADVANCED in expandedSections
                    CalmCollapsibleSectionCard(
                        title = "أدوات التخصيص المتقدمة",
                        summary = "مختبر الصوت • البلوكات والويدجت • الخلفيات",
                        icon = Icons.Filled.Tune,
                        expanded = isOpen,
                        onToggle = { toggleSection(SettingsSectionId.ADVANCED) },
                        testTagName = "settings_section_advanced"
                    ) {
                        var hasPrev = false
                        if (onOpenAudioLab != null) {
                            SettingsRowItem(
                                title = "مختبر الصوت ومظهر المشغّل",
                                subtitle = "المعادل EQ، الصدى، شكل الغلاف، وشريط التقدم",
                                icon = Icons.Filled.GraphicEq,
                                valueText = "فتح",
                                testTagName = "settings_open_audio_lab",
                                onClick = onOpenAudioLab
                            )
                            hasPrev = true
                        }
                        if (onOpenBlockStore != null) {
                            if (hasPrev) CalmDivider()
                            SettingsRowItem(
                                title = "بلوكات الرئيسية والويدجت",
                                subtitle = "ترتيب البطاقات وإضافة ويدجت سطح المكتب",
                                icon = Icons.Filled.DashboardCustomize,
                                valueText = "المتجر",
                                testTagName = "settings_open_block_store",
                                onClick = onOpenBlockStore
                            )
                            hasPrev = true
                        }
                        if (onOpenMediaGallery != null) {
                            if (hasPrev) CalmDivider()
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

            // =================================================================
            // SECTION 5: النسخ الاحتياطي والبيانات والتخزين (NEW Local JSON Backup)
            // =================================================================
            if (showBackupSection) {
                item(key = "section_backup") {
                    val isOpen = q.isNotEmpty() || SettingsSectionId.BACKUP in expandedSections
                    val lastBackupText = remember(settings.lastBackupAtMillis) {
                        if (settings.lastBackupAtMillis > 0L) {
                            "آخر نسخة: " + SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(settings.lastBackupAtMillis))
                        } else {
                            "نسخة محلية موثّقة"
                        }
                    }
                    CalmCollapsibleSectionCard(
                        title = "النسخ الاحتياطي والتخزين",
                        summary = "$lastBackupText • ${toArabicDigits(downloadedAudioIds.size)} مقطع ($audioSizeMb MB)",
                        icon = Icons.Filled.Backup,
                        expanded = isOpen,
                        onToggle = { toggleSection(SettingsSectionId.BACKUP) },
                        testTagName = "settings_section_backup"
                    ) {
                        if (onExportBackupJson != null) {
                            SettingsRowItem(
                                title = "تصدير نسخة احتياطية كاملة",
                                subtitle = "حفظ إعداداتك والقرآن والختمة وفرائضي وقوائم الاستوديو ببصمة تحقق SHA-256",
                                icon = Icons.Filled.CloudDownload,
                                valueText = if (isBackupBusy) "..." else "تصدير",
                                testTagName = "settings_export_backup",
                                onClick = {
                                    if (!isBackupBusy) {
                                        tapHaptic()
                                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                        exportBackupLauncher.launch("raqeem_backup_$stamp.json")
                                    }
                                }
                            )
                            CalmDivider()
                        }
                        if (onInspectBackupJson != null && onRestoreBackupJson != null) {
                            SettingsRowItem(
                                title = "استعادة نسخة احتياطية محفوظة",
                                subtitle = "استيراد بياناتك من ملف JSON سابق مع معاينة قبل التطبيق",
                                icon = Icons.Filled.Restore,
                                valueText = if (isBackupBusy) "..." else "استعادة",
                                testTagName = "settings_import_backup",
                                onClick = {
                                    if (!isBackupBusy) {
                                        tapHaptic()
                                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                    }
                                }
                            )
                            CalmDivider()
                        }
                        SettingsRowItem(
                            title = "إدارة التنزيلات والذاكرة",
                            subtitle = "${toArabicDigits(cachedSurahCount)} سورة • ${toArabicDigits(downloadedAudioIds.size)} مقطع صوتي ($audioSizeMb MB)",
                            icon = Icons.Filled.Download,
                            valueText = "إدارة",
                            testTagName = "settings_downloads",
                            onClick = { showDownloadsDialog = true }
                        )
                        CalmDivider()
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
                        if (onReplayOnboarding != null) {
                            CalmDivider()
                            SettingsRowItem(
                                title = "إعادة عرض جولة الترحيب",
                                subtitle = "استعراض شاشة الترحيب وتهيئة المدينة والمظهر مجدداً",
                                icon = Icons.Filled.AutoAwesome,
                                valueText = "عرض",
                                testTagName = "settings_replay_onboarding",
                                onClick = {
                                    tapHaptic()
                                    onReplayOnboarding()
                                }
                            )
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 6: عن رقيم وشركة Jemo
            // =================================================================
            if (showAboutSection) {
                item(key = "section_about") {
                    val isOpen = q.isNotEmpty() || SettingsSectionId.ABOUT in expandedSections
                    CalmCollapsibleSectionCard(
                        title = "عن رقيم وشركة Jemo",
                        summary = "الإصدار $versionAr • بدون إعلانات أو تتبع",
                        icon = Icons.Filled.Info,
                        expanded = isOpen,
                        onToggle = { toggleSection(SettingsSectionId.ABOUT) },
                        testTagName = "settings_section_about"
                    ) {
                        SettingsRowItem(
                            title = "مشاركة تطبيق رقيم",
                            subtitle = "شارك التطبيق مع العائلة والأصدقاء",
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
                        CalmDivider()
                        SettingsRowItem(
                            title = "تفاصيل التطبيق والشركة المطوّرة",
                            subtitle = "تطوير شركة Jemo • جميع الحقوق محفوظة",
                            icon = Icons.Filled.Business,
                            valueText = "v$versionAr",
                            testTagName = "settings_about",
                            onClick = { showAboutSheet = true }
                        )
                    }
                }
            }

            // Quiet Footer
            item(key = "footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        RubElHizbEmblem(color = colorScheme.secondary.copy(alpha = 0.8f), size = 13.dp)
                        Text(
                            text = "رقيم — من تطوير شركة Jemo",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurfaceVariant
                        )
                        RubElHizbEmblem(color = colorScheme.secondary.copy(alpha = 0.8f), size = 13.dp)
                    }
                    Text(
                        text = "الإصدار $versionAr • تجربة هادئة بدون إعلانات أو تتبع",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
                    )
                }
            }
        }
    }

    // =========================================================================
    // DEDICATED CALM SHEETS & DIALOGS
    // =========================================================================

    // 1. Eye-Comfort Curated Presets Bottom Sheet
    if (showPresetsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPresetsSheet = false },
            sheetState = sheetState,
            containerColor = colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "تشكيلات مريحة للعين",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اختر تشكيلة جاهزة تضبط الألوان والإضاءة ونمط البطاقات بتناغم كامل",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                eyeComfortQuickPresets.forEach { preset ->
                    val isActive = settings.themeMode == preset.themeMode &&
                        settings.paletteStyle == preset.palette &&
                        settings.uiSurfaceStyle == preset.surfaceStyle
                    Surface(
                        onClick = {
                            tapHaptic()
                            onThemeChange(preset.themeMode)
                            onPaletteChange(preset.palette)
                            onSurfaceStyleChange(preset.surfaceStyle)
                            showPresetsSheet = false
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isActive) {
                            colorScheme.primaryContainer.copy(alpha = if (isDark) 0.48f else 0.72f)
                        } else {
                            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.35f else 0.55f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_preset_${preset.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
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
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = preset.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) colorScheme.primary else colorScheme.onSurface
                                )
                                Text(
                                    text = preset.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 2. 12-Theme Gallery Bottom Sheet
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
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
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
                            color = if (active) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.50f else 0.72f),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) colorScheme.onPrimary else colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)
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
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_palette_${palette.name.lowercase(Locale.US)}")
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    // 3. 7 Surface Styles Bottom Sheet (keeps main Settings screen clutter-free!)
    if (showSurfaceSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSurfaceSheet = false },
            sheetState = sheetState,
            containerColor = colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "أنماط الواجهة والبطاقات (${toArabicDigits(UiSurfaceStyle.entries.size)})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "كل بطاقة تعرض نمطها الحقيقي لتختار الأكثر راحة لعينيك",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(UiSurfaceStyle.entries, key = { it.id }) { style ->
                        val selected = settings.uiSurfaceStyle == style
                        val resolvedCorner = style.resolveCornerRadius(18.dp)
                        val tileSurface = if (selected) {
                            colorScheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.72f)
                        } else {
                            colorScheme.surface
                        }
                        Surface(
                            onClick = {
                                tapHaptic()
                                onSurfaceStyleChange(style)
                            },
                            shape = RoundedCornerShape(resolvedCorner),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_surface_${style.id}")
                        ) {
                            Row(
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
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = style.labelAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) colorScheme.primary else colorScheme.onSurface
                                    )
                                    Text(
                                        text = style.subtitleAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "محدد",
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 4. Home Backdrop Dialog
    if (showBackdropDialog) {
        AlertDialog(
            onDismissRequest = { showBackdropDialog = false },
            title = { Text("خلفية الصفحة الرئيسية") },
            text = {
                Column {
                    HomeBackdropStyle.entries.forEach { backdrop ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tapHaptic()
                                    onBackdropChange(backdrop)
                                    showBackdropDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.backdropStyle == backdrop,
                                onClick = {
                                    tapHaptic()
                                    onBackdropChange(backdrop)
                                    showBackdropDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(backdrop.titleAr, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text(backdrop.subtitleAr, style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBackdropDialog = false }) { Text("إغلاق") } }
        )
    }

    // 5. Local Backup Restore Preview & Confirmation Dialog
    val summaryToRestore = pendingRestoreSummary
    if (summaryToRestore != null && pendingRestoreJson != null && onRestoreBackupJson != null) {
        val dateStr = remember(summaryToRestore.exportedAtMillis) {
            SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.US).format(Date(summaryToRestore.exportedAtMillis))
        }
        AlertDialog(
            onDismissRequest = {
                pendingRestoreSummary = null
                pendingRestoreJson = null
            },
            title = { Text("معاينة النسخة الاحتياطية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (summaryToRestore.integrityVerified) {
                            colorScheme.primary.copy(alpha = 0.14f)
                        } else {
                            colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (summaryToRestore.integrityVerified) {
                                    "ملف موثّق وسليم (SHA-256) • إصدار ${summaryToRestore.appVersion}"
                                } else {
                                    "نسخة إصدار سابق (v${summaryToRestore.formatVersion}) • $dateStr"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = "تاريخ الإنشاء: $dateStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("• المدينة: ${summaryToRestore.cityNameAr}", style = MaterialTheme.typography.bodySmall)
                            Text("• علامات القرآن: ${toArabicDigits(summaryToRestore.bookmarksCount)}", style = MaterialTheme.typography.bodySmall)
                            Text("• أجزاء الختمة المكتملة: ${toArabicDigits(summaryToRestore.completedKhatmahJuz)} / ٣٠", style = MaterialTheme.typography.bodySmall)
                            Text("• المفضلة: ${toArabicDigits(summaryToRestore.favoriteDuasCount)} دعاء • ${toArabicDigits(summaryToRestore.favoriteAdhkarCount)} ذكر • ${toArabicDigits(summaryToRestore.audioFavoritesCount)} صوت", style = MaterialTheme.typography.bodySmall)
                            if (summaryToRestore.playlistsCount > 0) {
                                Text("• قوائم التشغيل الصوتية: ${toArabicDigits(summaryToRestore.playlistsCount)}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("• أذكارك وتسبيحاتك الخاصة: ${toArabicDigits(summaryToRestore.personalAdhkarCount + summaryToRestore.customTasbeehCount)}", style = MaterialTheme.typography.bodySmall)
                            Text("• أيام سجل فرائضي: ${toArabicDigits(summaryToRestore.dailyFardDaysCount)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        text = "سيتم استبدال الإعدادات والبيانات الحالية بمحتوى هذه النسخة بعملية آمنة متكاملة.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = pendingRestoreJson ?: return@Button
                        pendingRestoreSummary = null
                        pendingRestoreJson = null
                        scope.launch {
                            isBackupBusy = true
                            val res = onRestoreBackupJson(raw)
                            isBackupBusy = false
                            if (res.isSuccess) {
                                Toast.makeText(context, "تمت استعادة النسخة الاحتياطية بنجاح", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "تعذر استعادة النسخة الاحتياطية", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) { Text("استعادة الآن") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingRestoreSummary = null
                        pendingRestoreJson = null
                    }
                ) { Text("إلغاء") }
            }
        )
    }

    if (showCityDialog) {
        OfflineCityPickerDialog(
            selectedCityId = settings.cityId,
            onSelectCity = onSelectCity,
            onDismiss = { showCityDialog = false }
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
                        Text(
                            text = "إحدى منتجات شركة Jemo • الإصدار $versionAr",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                AboutInfoBlock(
                    icon = Icons.Filled.Business,
                    title = "الشركة المطوّرة — Jemo",
                    body = "تطبيق رقيم مطوَّر ومملوك بالكامل لشركة Jemo المتخصصة في صناعة التطبيقات العربية والإسلامية الحديثة بأعلى معايير الأداء، التصميم الهادئ، واحترام خصوصية المستخدم."
                )
                AboutInfoBlock(
                    icon = Icons.Filled.AutoAwesome,
                    title = "عن منظومة رقيم",
                    body = "رفيق المؤمن اليومي الشامل: المصحف الشريف كاملاً بدون إنترنت (٦٠٤ صفحة مع التفسير الميسّر)، استوديو الصوتيات، أوقات الصلاة والأذان، الأدعية والزيارات والأذكار، بوصلة القبلة، الختمات وفرائضي، والنسخ الاحتياطي المحلي الكامل."
                )
                AboutInfoBlock(
                    icon = Icons.Filled.VerifiedUser,
                    title = "الخصوصية والاستقلالية",
                    body = "يعمل التطبيق بكفاءة عالية بدون إنترنت، بدون إعلانات مزعجة، وبدون أي تتبع أو بيع لبيانات المستخدم."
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
private fun CalmCollapsibleSectionCard(
    title: String,
    summary: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTagName: String,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "section_chevron"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surface.copy(alpha = if (isDark) 0.78f else 0.92f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Spacious 48dp+ interactive header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 15.dp)
                    .testTag(testTagName),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            if (expanded) colorScheme.primary.copy(alpha = 0.14f)
                            else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.75f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (expanded) colorScheme.primary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "طيّ القسم" else "فتح القسم",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMedium)) + fadeOut(tween(140))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    content()
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun CalmDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.55.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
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
private fun AboutInfoBlock(
    icon: ImageVector,
    title: String,
    body: String
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 18.dp,
        surfaceColor = colorScheme.surfaceVariant.copy(alpha = 0.50f),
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
