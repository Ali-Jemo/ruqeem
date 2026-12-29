package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyFardLogEntity
import com.example.domain.BlockOrigin
import com.example.domain.BlockSize
import com.example.domain.BuiltInBlockMeta
import com.example.domain.CustomBlockPlugin
import com.example.domain.DesktopWidgetSize
import com.example.domain.DesktopWidgetStyleConfig
import com.example.domain.DesktopWidgetTheme
import com.example.domain.HomeBlockConfig
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.toArabicDigits
import com.example.service.ExportUtils
import com.example.ui.LivePrayerUiState
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.widget.DesktopWidgetType
import com.example.widget.RaqeemWidgetUpdater
import kotlin.math.roundToInt

private enum class StudioMainTab(val labelAr: String) {
    DESKTOP("سطح المكتب"),
    GALLERY("مكتبة البلوكنات")
}

private enum class GalleryFilter(val labelAr: String) {
    ALL("الكل"),
    OFFICIAL("رقيم الرسمي"),
    COMMUNITY("المجتمع"),
    CUSTOM("إضافاتي")
}

private val blockAccentSwatches = listOf(
    0xFF0D7A5FL,
    0xFF1D5D9BL,
    0xFFB88424L,
    0xFF9C3D54L,
    0xFF6D3C87L,
    0xFF126E62L
)

private val desktopAccentOptions: List<Pair<String, Long?>> = listOf(
    "افتراضي" to null,
    "زمردي" to 0xFF0A7A59L,
    "زمردي فاتح" to 0xFF2DD49AL,
    "ذهبي" to 0xFFC5962FL,
    "سماوي" to 0xFF1D6FA5L,
    "عنّابي" to 0xFF9C3D54L,
    "بنفسجي" to 0xFF7B4DA8L
)

private val desktopGlassTintOptions: List<Pair<String, Long?>> = listOf(
    "افتراضي" to null,
    "أبيض نقي" to 0xFFFFFFFFL,
    "نعناعي هادئ" to 0xFFE6F6F0L,
    "زمرد داكن" to 0xFF0A2E25L,
    "كحلي ليلي" to 0xFF0D1B2AL,
    "بني دافئ" to 0xFF2B2016L
)

@Composable
fun BlockStoreScreen(
    prayerState: LivePrayerUiState,
    todayFardLog: DailyFardLogEntity,
    activeBlocks: List<HomeBlockConfig>,
    customBlocks: List<CustomBlockPlugin>,
    desktopWidgetTheme: DesktopWidgetTheme,
    desktopWidgetStyles: Map<String, DesktopWidgetStyleConfig>,
    onBack: () -> Unit,
    onSelectDesktopWidgetTheme: (DesktopWidgetTheme) -> Unit,
    onUpdateDesktopWidgetStyle: (String, DesktopWidgetStyleConfig) -> Unit,
    onToggleBuiltInBlock: (String, BlockSize) -> Unit,
    onCycleBlockSize: (String) -> Unit,
    onCreateCustomBlock: (CustomBlockPlugin) -> Unit,
    onDeleteCustomBlock: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var mainTab by remember { mutableStateOf(StudioMainTab.DESKTOP) }
    var selectedDesktopWidget by remember { mutableStateOf(DesktopWidgetType.PRAYER) }
    var galleryFilter by remember { mutableStateOf(GalleryFilter.ALL) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    val activeMap = remember(activeBlocks) {
        activeBlocks.filter { it.enabled }.associateBy { it.id }
    }
    val selectedWidgetStyle = desktopWidgetStyles[selectedDesktopWidget.id] ?: DesktopWidgetStyleConfig()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "استوديو البلوكنات",
                subtitle = "سطح مكتب الهاتف ومكتبة الإضافات المرئية",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Crisp Apple/Linear-Style 2-Tab Segmented Switcher
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f), CircleShape)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StudioMainTab.entries.forEach { tab ->
                        val selected = mainTab == tab
                        Surface(
                            onClick = { mainTab = tab },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studio_tab_${tab.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (tab == StudioMainTab.DESKTOP) Icons.Filled.PhoneAndroid else Icons.Filled.Widgets,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tab.labelAr,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = mainTab,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "studio_tab_content",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    StudioMainTab.DESKTOP -> DesktopWidgetsStudioTab(
                        prayerState = prayerState,
                        todayFardLog = todayFardLog,
                        selectedWidget = selectedDesktopWidget,
                        widgetTheme = desktopWidgetTheme,
                        selectedWidgetStyle = selectedWidgetStyle,
                        allWidgetStyles = desktopWidgetStyles,
                        onSelectWidget = { selectedDesktopWidget = it },
                        onSelectTheme = { theme ->
                            onSelectDesktopWidgetTheme(theme)
                            Toast.makeText(context, "تم تحديث ثيم بلوكنات سطح المكتب: ${theme.titleAr}", Toast.LENGTH_SHORT).show()
                        },
                        onUpdateWidgetStyle = { newStyle ->
                            onUpdateDesktopWidgetStyle(selectedDesktopWidget.id, newStyle)
                        },
                        onPinWidget = { widget ->
                            val pinned = RaqeemWidgetUpdater.requestPinToHomeScreen(context, widget)
                            Toast.makeText(
                                context,
                                if (pinned) {
                                    "أكّد الإضافة لتثبيت «${widget.titleAr}» على سطح المكتب"
                                } else {
                                    "اضغط مطولاً على شاشة هاتفك الرئيسية ← التطبيقات المصغّرة ← رقيم"
                                },
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    )

                    StudioMainTab.GALLERY -> VisualBlockGalleryTab(
                        prayerState = prayerState,
                        filter = galleryFilter,
                        activeMap = activeMap,
                        customBlocks = customBlocks,
                        onFilterChange = { galleryFilter = it },
                        onToggleBuiltInBlock = onToggleBuiltInBlock,
                        onCycleBlockSize = onCycleBlockSize,
                        onOpenCreate = { showCreateDialog = true },
                        onOpenImport = { showImportDialog = true },
                        onDeleteCustomBlock = onDeleteCustomBlock
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateCustomBlockDialog(
            onDismiss = { showCreateDialog = false },
            onSave = { plugin ->
                onCreateCustomBlock(plugin)
                showCreateDialog = false
                Toast.makeText(context, "تمت إضافة البلوك إلى الواجهة الرئيسية", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showImportDialog) {
        ImportBlockCodeDialog(
            onDismiss = { showImportDialog = false },
            onImport = { code ->
                val decoded = CustomBlockPlugin.decodeShareCode(code)
                if (decoded != null) {
                    onCreateCustomBlock(decoded)
                    showImportDialog = false
                    Toast.makeText(context, "تم استيراد بلوك «${decoded.titleAr}» بنجاح", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "كود البلوك غير صالح، تأكد من نسخه بالكامل", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

private fun shortLabelFor(widget: DesktopWidgetType): String = when (widget) {
    DesktopWidgetType.PRAYER -> "أوقات الصلاة"
    DesktopWidgetType.TASBEEH -> "المسبحة"
    DesktopWidgetType.FARAIDI -> "فرائضي"
    DesktopWidgetType.AYAH -> "آية اليوم"
    DesktopWidgetType.HIJRI_WISDOM -> "الهجري والحكمة"
}

private fun iconFor(widget: DesktopWidgetType) = when (widget) {
    DesktopWidgetType.PRAYER -> Icons.Filled.AccessTime
    DesktopWidgetType.TASBEEH -> Icons.Filled.TouchApp
    DesktopWidgetType.FARAIDI -> Icons.Filled.Checklist
    DesktopWidgetType.AYAH -> Icons.Filled.AutoStories
    DesktopWidgetType.HIJRI_WISDOM -> Icons.Filled.CalendarMonth
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopWidgetsStudioTab(
    prayerState: LivePrayerUiState,
    todayFardLog: DailyFardLogEntity,
    selectedWidget: DesktopWidgetType,
    widgetTheme: DesktopWidgetTheme,
    selectedWidgetStyle: DesktopWidgetStyleConfig,
    @Suppress("UNUSED_PARAMETER") allWidgetStyles: Map<String, DesktopWidgetStyleConfig>,
    onSelectWidget: (DesktopWidgetType) -> Unit,
    onSelectTheme: (DesktopWidgetTheme) -> Unit,
    onUpdateWidgetStyle: (DesktopWidgetStyleConfig) -> Unit,
    onPinWidget: (DesktopWidgetType) -> Unit
) {
    val opacityPercent = (selectedWidgetStyle.opacity * 100f).roundToInt()
    var showCustomizeSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .testTag("desktop_studio_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Live Interactive Draggable & Resizable Phone Stage (single crisp visual focus)
        item(key = "desktop_phone_stage") {
            DesktopWidgetPhoneStage(
                selectedWidget = selectedWidget,
                widgetTheme = widgetTheme,
                widgetStyle = selectedWidgetStyle,
                prayerState = prayerState,
                todayFardLog = todayFardLog,
                onResizeWidget = { newSize ->
                    onUpdateWidgetStyle(selectedWidgetStyle.copy(size = newSize))
                }
            )
        }

        // 2. Clean Horizontal Widget Switcher Strip (replaces 5 heavy stacked cards)
        item(key = "desktop_widget_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(DesktopWidgetType.entries, key = { it.id }) { widget ->
                    val isSelected = selectedWidget == widget
                    Surface(
                        onClick = { onSelectWidget(widget) },
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shadowElevation = if (isSelected) 2.dp else 0.5.dp,
                        modifier = Modifier
                            .border(
                                width = if (isSelected) 0.dp else 0.75.dp,
                                color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
                                shape = CircleShape
                            )
                            .testTag("desktop_widget_item_${widget.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = iconFor(widget),
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = shortLabelFor(widget),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // 3. Single Focused Widget Action Card (Pin + Open Progressive Customization Sheet)
        item(key = "desktop_focused_action_card") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                    .testTag("desktop_pin_cta")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = selectedWidget.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (selectedWidget.isInteractive) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "تفاعلي",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                            ) {
                                Text(
                                    text = "${selectedWidgetStyle.size.cellsLabel} • ${toArabicDigits(opacityPercent)}٪",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = selectedWidget.subtitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )

                    // Primary Pin CTA + Secondary Customize Appearance CTA
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onPinWidget(selectedWidget) },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("pin_selected_desktop_widget")
                        ) {
                            Icon(Icons.Filled.PushPin, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تثبيت على الشاشة", fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { showCustomizeSheet = true },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_desktop_customizer_sheet")
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تخصيص المظهر", fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // 4. Calm Single-Row Quick Theme Switcher (instant preview without opening sheet)
        item(key = "desktop_quick_themes") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ثيم البلوكنات",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DesktopWidgetTheme.entries, key = { it.id }) { theme ->
                        val selected = widgetTheme == theme
                        val palette = previewPaletteFor(theme)
                        Surface(
                            onClick = { onSelectTheme(theme) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .border(
                                    width = if (selected) 1.5.dp else 0.75.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                    shape = CircleShape
                                )
                                .testTag("desktop_theme_${theme.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(palette.swatchColor)
                                        .border(1.5.dp, palette.accentText, CircleShape)
                                )
                                Text(
                                    text = theme.titleAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showCustomizeSheet) {
        DesktopStyleBottomSheet(
            selectedWidget = selectedWidget,
            widgetTheme = widgetTheme,
            selectedWidgetStyle = selectedWidgetStyle,
            onSelectTheme = onSelectTheme,
            onUpdateWidgetStyle = onUpdateWidgetStyle,
            onDismiss = { showCustomizeSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopStyleBottomSheet(
    selectedWidget: DesktopWidgetType,
    widgetTheme: DesktopWidgetTheme,
    selectedWidgetStyle: DesktopWidgetStyleConfig,
    onSelectTheme: (DesktopWidgetTheme) -> Unit,
    onUpdateWidgetStyle: (DesktopWidgetStyleConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val opacityPercent = (selectedWidgetStyle.opacity * 100f).roundToInt()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("desktop_style_customizer_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet Header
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
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "تخصيص «${selectedWidget.titleAr}»",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "يُحفظ التنسيق تلقائياً لهذا البلوك",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onUpdateWidgetStyle(DesktopWidgetStyleConfig()) },
                        modifier = Modifier.testTag("reset_desktop_widget_style")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "إعادة الضبط الافتراضي",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("close_desktop_customizer_sheet")
                    ) {
                        Text(
                            text = "تم",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

            // 1. Size Segmented Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "حجم البلوك",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DesktopWidgetSize.entries.forEach { sizeOption ->
                        val isChosen = selectedWidgetStyle.size == sizeOption
                        Surface(
                            onClick = { onUpdateWidgetStyle(selectedWidgetStyle.copy(size = sizeOption)) },
                            shape = CircleShape,
                            color = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("desktop_size_${sizeOption.id}")
                        ) {
                            Text(
                                text = "${sizeOption.labelAr} (${sizeOption.cellsLabel})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isChosen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. Opacity Slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                            imageVector = Icons.Filled.Opacity,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "شفافية الخلفية",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${toArabicDigits(opacityPercent)}٪",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = selectedWidgetStyle.opacity,
                    onValueChange = { newOpacity ->
                        onUpdateWidgetStyle(selectedWidgetStyle.copy(opacity = newOpacity.coerceIn(0.25f, 1.0f)))
                    },
                    valueRange = 0.25f..1.0f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("desktop_opacity_slider")
                )
            }

            // 3. Accent Color Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "لون التمييز والأرقام",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(desktopAccentOptions) { (label, hex) ->
                        val isPicked = selectedWidgetStyle.accentHex == hex
                        val swatchColor = hex?.let { Color(it) } ?: previewPaletteFor(widgetTheme).accentText
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onUpdateWidgetStyle(selectedWidgetStyle.copy(accentHex = hex)) }
                                .testTag("desktop_accent_${hex ?: "default"}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isPicked) 2.5.dp else 1.dp,
                                        color = if (isPicked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPicked) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = label,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Glass Background Tint Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "صبغة خلفية البلوك",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(desktopGlassTintOptions) { (label, hex) ->
                        val isPicked = selectedWidgetStyle.bgTintHex == hex
                        val swatchColor = hex?.let { Color(it) } ?: previewPaletteFor(widgetTheme).swatchColor
                        val isLightSwatch = hex == 0xFFFFFFFFL || hex == 0xFFE6F6F0L || (hex == null && widgetTheme == DesktopWidgetTheme.LIGHT_MARBLE)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onUpdateWidgetStyle(selectedWidgetStyle.copy(bgTintHex = hex)) }
                                .testTag("desktop_tint_${hex ?: "default"}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isPicked) 2.5.dp else 1.dp,
                                        color = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPicked) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = label,
                                        tint = if (isLightSwatch) MaterialTheme.colorScheme.primary else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Global Theme Presets inside Sheet too
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "الثيم العام لسطح المكتب",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DesktopWidgetTheme.entries, key = { it.id }) { theme ->
                        val selected = widgetTheme == theme
                        val palette = previewPaletteFor(theme)
                        Surface(
                            onClick = { onSelectTheme(theme) },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.border(
                                width = if (selected) 1.5.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = CircleShape
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(palette.swatchColor)
                                        .border(1.5.dp, palette.accentText, CircleShape)
                                )
                                Text(
                                    text = theme.titleAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualBlockGalleryTab(
    prayerState: LivePrayerUiState,
    filter: GalleryFilter,
    activeMap: Map<String, HomeBlockConfig>,
    customBlocks: List<CustomBlockPlugin>,
    onFilterChange: (GalleryFilter) -> Unit,
    onToggleBuiltInBlock: (String, BlockSize) -> Unit,
    onCycleBlockSize: (String) -> Unit,
    onOpenCreate: () -> Unit,
    onOpenImport: () -> Unit,
    onDeleteCustomBlock: (String) -> Unit
) {
    val context = LocalContext.current
    val filteredBuiltIn = remember(filter) {
        when (filter) {
            GalleryFilter.ALL -> RaqeemBlockCatalog.allBuiltIn
            GalleryFilter.OFFICIAL -> RaqeemBlockCatalog.allBuiltIn.filter { it.origin == BlockOrigin.OFFICIAL }
            GalleryFilter.COMMUNITY -> RaqeemBlockCatalog.allBuiltIn.filter { it.origin == BlockOrigin.COMMUNITY }
            GalleryFilter.CUSTOM -> emptyList()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .testTag("block_store_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tidy Filter Row + Compact Create/Import Pills
        item(key = "gallery_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GalleryFilter.entries) { itemFilter ->
                        val selected = filter == itemFilter
                        FilterChip(
                            selected = selected,
                            onClick = { onFilterChange(itemFilter) },
                            shape = CircleShape,
                            label = { Text(itemFilter.labelAr, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                selectedBorderColor = MaterialTheme.colorScheme.primary,
                                borderWidth = 0.75.dp
                            ),
                            modifier = Modifier.testTag("store_filter_${itemFilter.name}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onOpenCreate,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("store_create_block_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("صمّم بلوكك الخاص", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        onClick = onOpenImport,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f), CircleShape)
                            .testTag("store_import_block_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("استيراد من المجتمع", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Visual Showcase Cards for Official & Community Blocks
        items(filteredBuiltIn, key = { it.id }) { meta ->
            VisualShowcaseBlockCard(
                meta = meta,
                prayerState = prayerState,
                activeConfig = activeMap[meta.id],
                onToggle = { onToggleBuiltInBlock(meta.id, meta.defaultSize) },
                onCycleSize = { onCycleBlockSize(meta.id) }
            )
        }

        // Custom / Imported Community Plugins
        if (filter == GalleryFilter.ALL || filter == GalleryFilter.CUSTOM) {
            if (customBlocks.isEmpty() && filter == GalleryFilter.CUSTOM) {
                item(key = "custom_empty_card") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    ) {
                        Text(
                            text = "لا توجد إضافات خاصة بعد. اضغط «صمّم بلوكك الخاص» لإنشاء بلوك تفاعلي ومشاركته مع المجتمع.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(customBlocks, key = { it.id }) { plugin ->
                    val isActive = activeMap.containsKey(plugin.id)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f), RoundedCornerShape(22.dp))
                    ) {
                        Column {
                            CustomBlockVisualHeader(plugin)
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (plugin.bodyAr.isNotBlank()) {
                                    Text(
                                        text = plugin.bodyAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row {
                                        IconButton(
                                            onClick = {
                                                ExportUtils.sharePlainText(
                                                    context = context,
                                                    title = "كود بلوك رقيم — ${plugin.titleAr}",
                                                    text = "أضف هذا البلوك في تطبيق رقيم:\n${plugin.encodeShareCode()}"
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Filled.Share, contentDescription = "مشاركة", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { onDeleteCustomBlock(plugin.id) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }

                                    Surface(
                                        onClick = { onToggleBuiltInBlock(plugin.id, BlockSize.STANDARD) },
                                        shape = CircleShape,
                                        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = if (isActive) "مُضاف ✓" else "إضافة للواجهة",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun VisualShowcaseBlockCard(
    meta: BuiltInBlockMeta,
    prayerState: LivePrayerUiState,
    activeConfig: HomeBlockConfig?,
    onToggle: () -> Unit,
    onCycleSize: () -> Unit
) {
    val isActive = activeConfig != null

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive) 1.2.dp else 0.75.dp,
                color = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("store_block_${meta.id}")
    ) {
        Column {
            // Top Rich Artwork + Miniature Live Block Preview
            BlockGalleryVisualPreview(meta = meta, prayerState = prayerState)

            // Clean Footer Info & Actions
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = meta.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = meta.descriptionAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (activeConfig != null) {
                        Surface(
                            onClick = onCycleSize,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                            modifier = Modifier.testTag("store_size_${meta.id}")
                        ) {
                            Text(
                                text = "الحجم: ${activeConfig.size.labelAr} ▾",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "الحجم الافتراضي: ${meta.defaultSize.labelAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        onClick = onToggle,
                        shape = CircleShape,
                        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("store_toggle_${meta.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isActive) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = null,
                                tint = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isActive) "مُضاف" else "إضافة",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateCustomBlockDialog(
    onDismiss: () -> Unit,
    onSave: (CustomBlockPlugin) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("إضافتي الخاصة") }
    var hasCounter by remember { mutableStateOf(true) }
    var targetText by remember { mutableStateOf("100") }
    var selectedAccent by remember { mutableLongStateOf(blockAccentSwatches.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تصميم بلوك جديد") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان البلوك (مثلاً: ورد الاستغفار)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("النص أو الذكر أو التذكير") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("اسم الناشر / المجموعة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تفعيل عدّاد تفاعلي بالبلوك", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = hasCounter, onCheckedChange = { hasCounter = it })
                }
                if (hasCounter) {
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it.filter(Char::isDigit).take(4) },
                        label = { Text("الهدف اليومي (مثلاً 33 أو 100)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    blockAccentSwatches.forEach { hex ->
                        val picked = selectedAccent == hex
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (picked) 2.5.dp else 0.dp,
                                    color = if (picked) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedAccent = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isNotEmpty()) {
                        onSave(
                            CustomBlockPlugin(
                                id = "user_${System.currentTimeMillis()}",
                                titleAr = cleanTitle,
                                bodyAr = body.trim(),
                                authorAr = author.trim().ifBlank { "مجتمع رقيم" },
                                accentHex = selectedAccent,
                                hasCounter = hasCounter,
                                counterValue = 0,
                                targetCount = targetText.toIntOrNull()?.coerceIn(1, 9999) ?: 33
                            )
                        )
                    }
                },
                enabled = title.trim().isNotEmpty()
            ) {
                Text("حفظ وإضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun ImportBlockCodeDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("استيراد بلوك من المجتمع") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "الصق كود البلوك (يبدأ بـ RAQEEM_BLOCK:) الذي شاركه صديقك أو مجموعتك لإضافته فوراً لواجهة رقيم.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("كود البلوك") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(code) },
                enabled = code.trim().isNotEmpty()
            ) {
                Text("استيراد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
