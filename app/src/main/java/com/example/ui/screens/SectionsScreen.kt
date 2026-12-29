package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.ui.components.AdaptiveMetrics
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.SectionCircleIconTile
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.pressBounce
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalUiSurfaceStyle
import com.example.ui.theme.ThemeMode

private data class SectionTileItem(
    val title: String,
    val icon: ImageVector,
    val lightBg: Color,
    val darkBg: Color,
    val lightIcon: Color,
    val darkIcon: Color,
    val tag: String,
    val onClick: () -> Unit
)

private data class SectionSpotlightItem(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String,
    @DrawableRes val imageRes: Int,
    val onClick: () -> Unit
)

@Composable
fun SectionsScreen(
    metrics: AdaptiveMetrics,
    themeMode: ThemeMode,
    onOpenQuran: () -> Unit,
    onOpenDuas: (String) -> Unit,
    onOpenAdhkar: (Int) -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenRakaat: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenKhatmah: () -> Unit,
    onOpenMedia: () -> Unit,
    onOpenFaraidi: () -> Unit,
    onOpenBlockStore: () -> Unit,
    onOpenHajj: () -> Unit,
    onOpenRamadan: () -> Unit,
    onOpenVisitorGuide: () -> Unit,
    onOpenAudioStudio: () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val isFlat = LocalUiSurfaceStyle.current == UiSurfaceStyle.CRISP_FLAT
    var searchQuery by remember { mutableStateOf("") }
    val columns = if (metrics.useTwoPane) 6 else 4

    val spotlights = remember {
        listOf(
            SectionSpotlightItem(
                id = "spot_audio_studio",
                titleAr = "استوديو صوتيات رقيم",
                subtitleAr = "مشغّل فينيل وبوستر، معادل EQ وملفاتك المحلية",
                badgeAr = "استوديو EQ",
                imageRes = R.drawable.img_hero_sanctuary_1798542810713,
                onClick = onOpenAudioStudio
            ),
            SectionSpotlightItem(
                id = "spot_ziyarat",
                titleAr = "الزيارات الشريفة",
                subtitleAr = "العتبات المقدسة بأجواء روحانية",
                badgeAr = "٦ زيارات",
                imageRes = R.drawable.img_ziyarat_abbas_1798554791690,
                onClick = { onOpenDuas("ziyarat") }
            ),
            SectionSpotlightItem(
                id = "spot_quran",
                titleAr = "القرآن والتلاوات",
                subtitleAr = "قارئ متكامل مع مؤقت نوم وتكرار",
                badgeAr = "١١٤ سورة",
                imageRes = R.drawable.img_wallpaper_quran_1798542812053,
                onClick = onOpenQuran
            ),
            SectionSpotlightItem(
                id = "spot_arbaeen",
                titleAr = "دليل الزائر والأربعين",
                subtitleAr = "عداد خطوات المشي وخريطة المراقد",
                badgeAr = "طريق يا حسين",
                imageRes = R.drawable.img_ziyarat_arbaeen_1798554792633,
                onClick = onOpenVisitorGuide
            )
        )
    }

    val worshipItems = remember {
        listOf(
            SectionTileItem(
                title = "استوديو الصوتيات",
                icon = Icons.Filled.GraphicEq,
                lightBg = Color(0xFFD2F3EC),
                darkBg = Color(0xFF163B34),
                lightIcon = Color(0xFF0A6E58),
                darkIcon = Color(0xFF6EF0CC),
                tag = "sec_audio_studio",
                onClick = onOpenAudioStudio
            ),
            SectionTileItem(
                title = "القرآن الكريم",
                icon = Icons.Filled.MenuBook,
                lightBg = Color(0xFFD5F1E6),
                darkBg = Color(0xFF1A372D),
                lightIcon = Color(0xFF0E6B53),
                darkIcon = Color(0xFF6CE5BA),
                tag = "sec_quran",
                onClick = onOpenQuran
            ),
            SectionTileItem(
                title = "الأدعية",
                icon = Icons.Filled.AutoStories,
                lightBg = Color(0xFFF6E7D4),
                darkBg = Color(0xFF342A1E),
                lightIcon = Color(0xFF8C5D24),
                darkIcon = Color(0xFFE7C28D),
                tag = "sec_duas",
                onClick = { onOpenDuas("all") }
            ),
            SectionTileItem(
                title = "الزيارات",
                icon = Icons.Filled.Mosque,
                lightBg = Color(0xFFEDF0CE),
                darkBg = Color(0xFF2E331D),
                lightIcon = Color(0xFF636B20),
                darkIcon = Color(0xFFD5DC8A),
                tag = "sec_ziyarat",
                onClick = { onOpenDuas("ziyarat") }
            ),
            SectionTileItem(
                title = "الأذكار",
                icon = Icons.Filled.AutoAwesome,
                lightBg = Color(0xFFF8DEE4),
                darkBg = Color(0xFF392329),
                lightIcon = Color(0xFF9C3D54),
                darkIcon = Color(0xFFF0A2B4),
                tag = "sec_adhkar",
                onClick = { onOpenAdhkar(0) }
            ),
            SectionTileItem(
                title = "المسبحة",
                icon = Icons.Filled.TouchApp,
                lightBg = Color(0xFFEEDDF5),
                darkBg = Color(0xFF302338),
                lightIcon = Color(0xFF6D3C87),
                darkIcon = Color(0xFFD2A8E8),
                tag = "sec_tasbeeh",
                onClick = onOpenTasbeeh
            ),
            SectionTileItem(
                title = "الأعمال",
                icon = Icons.Filled.HistoryEdu,
                lightBg = Color(0xFFDFEAFA),
                darkBg = Color(0xFF1F2D40),
                lightIcon = Color(0xFF2B5994),
                darkIcon = Color(0xFF92BFFA),
                tag = "sec_acts",
                onClick = { onOpenDuas("months") }
            ),
            SectionTileItem(
                title = "عداد الركع",
                icon = Icons.Filled.FormatListNumbered,
                lightBg = Color(0xFFD9EDF4),
                darkBg = Color(0xFF1D323A),
                lightIcon = Color(0xFF1B657D),
                darkIcon = Color(0xFF83CCE3),
                tag = "sec_rakaat",
                onClick = onOpenRakaat
            ),
            SectionTileItem(
                title = "تعقيبات الصلاة",
                icon = Icons.Filled.Spa,
                lightBg = Color(0xFFE5F0D4),
                darkBg = Color(0xFF26341E),
                lightIcon = Color(0xFF476F25),
                darkIcon = Color(0xFFB3DA8A),
                tag = "sec_taqibat",
                onClick = { onOpenDuas("taqibat") }
            )
        )
    }

    val servicesItems = remember {
        listOf(
            SectionTileItem(
                title = "التقويم الهجري",
                icon = Icons.Filled.CalendarMonth,
                lightBg = Color(0xFFF6E7D4),
                darkBg = Color(0xFF342A1E),
                lightIcon = Color(0xFF8C5D24),
                darkIcon = Color(0xFFE7C28D),
                tag = "sec_calendar",
                onClick = onOpenCalendar
            ),
            SectionTileItem(
                title = "أوقات الصلاة",
                icon = Icons.Filled.AccessTime,
                lightBg = Color(0xFFEDF0CE),
                darkBg = Color(0xFF2E331D),
                lightIcon = Color(0xFF636B20),
                darkIcon = Color(0xFFD5DC8A),
                tag = "sec_prayers",
                onClick = onOpenPrayerTimes
            ),
            SectionTileItem(
                title = "إتجاه القبلة",
                icon = Icons.Filled.Explore,
                lightBg = Color(0xFFE3E4F8),
                darkBg = Color(0xFF242740),
                lightIcon = Color(0xFF42489C),
                darkIcon = Color(0xFFA6ACFA),
                tag = "sec_qibla",
                onClick = onOpenQibla
            ),
            SectionTileItem(
                title = "الختمات",
                icon = Icons.Filled.VolunteerActivism,
                lightBg = Color(0xFFD5F1E6),
                darkBg = Color(0xFF1A372D),
                lightIcon = Color(0xFF0E6B53),
                darkIcon = Color(0xFF6CE5BA),
                tag = "sec_khatmah",
                onClick = onOpenKhatmah
            ),
            SectionTileItem(
                title = "الخلفيات",
                icon = Icons.Filled.Wallpaper,
                lightBg = Color(0xFFF4E8D9),
                darkBg = Color(0xFF332920),
                lightIcon = Color(0xFF7D5935),
                darkIcon = Color(0xFFE3C29F),
                tag = "sec_wallpapers",
                onClick = onOpenMedia
            ),
            SectionTileItem(
                title = "أذكاري",
                icon = Icons.Filled.Repeat,
                lightBg = Color(0xFFD4EFEA),
                darkBg = Color(0xFF1B3632),
                lightIcon = Color(0xFF126E62),
                darkIcon = Color(0xFF76DEC9),
                tag = "sec_my_adhkar",
                onClick = { onOpenAdhkar(1) }
            ),
            SectionTileItem(
                title = "فرائضي",
                icon = Icons.Filled.CheckCircle,
                lightBg = Color(0xFFF7DDE6),
                darkBg = Color(0xFF38222B),
                lightIcon = Color(0xFF943B5C),
                darkIcon = Color(0xFFED9EB9),
                tag = "sec_faraidi",
                onClick = onOpenFaraidi
            ),
            SectionTileItem(
                title = "البلوكنات",
                icon = Icons.Filled.Widgets,
                lightBg = Color(0xFFDFEAFA),
                darkBg = Color(0xFF1E2D40),
                lightIcon = Color(0xFF1D5D9B),
                darkIcon = Color(0xFF8CC4FF),
                tag = "sec_block_store",
                onClick = onOpenBlockStore
            )
        )
    }

    val seasonsItems = remember {
        listOf(
            SectionTileItem(
                title = "بوابة الحج",
                icon = Icons.Filled.Mosque,
                lightBg = Color(0xFFD5F1E6),
                darkBg = Color(0xFF1A372D),
                lightIcon = Color(0xFF0E6B53),
                darkIcon = Color(0xFF6CE5BA),
                tag = "sec_hajj",
                onClick = onOpenHajj
            ),
            SectionTileItem(
                title = "إمساكية رمضان",
                icon = Icons.Filled.NightsStay,
                lightBg = Color(0xFFEEDDF5),
                darkBg = Color(0xFF302338),
                lightIcon = Color(0xFF6D3C87),
                darkIcon = Color(0xFFD2A8E8),
                tag = "sec_ramadan",
                onClick = onOpenRamadan
            ),
            SectionTileItem(
                title = "دليل الأربعين",
                icon = Icons.Filled.DirectionsWalk,
                lightBg = Color(0xFFD9EDF4),
                darkBg = Color(0xFF1D323A),
                lightIcon = Color(0xFF1B657D),
                darkIcon = Color(0xFF83CCE3),
                tag = "sec_arbaeen",
                onClick = onOpenVisitorGuide
            )
        )
    }

    val q = searchQuery.trim()
    val filteredWorship = remember(q) { if (q.isEmpty()) worshipItems else worshipItems.filter { it.title.contains(q) } }
    val filteredServices = remember(q) { if (q.isEmpty()) servicesItems else servicesItems.filter { it.title.contains(q) } }
    val filteredSeasons = remember(q) { if (q.isEmpty()) seasonsItems else seasonsItems.filter { it.title.contains(q) } }
    val totalMatched = filteredWorship.size + filteredServices.size + filteredSeasons.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("sections_list"),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header + Search Well
            item(key = "sections_header") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الأقسام",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 30.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "كل عباداتك وأدواتك الإسلامية في مكان واحد",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GridView,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${toArabicDigits(totalMatched)} قسم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    val searchWellColor = if (isDark) Color(0xFF0E1B18) else Color(0xFFEAF0ED)
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "ابحث عن قسم أو أداة...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = "بحث",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "مسح")
                                }
                            }
                        },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .softNeumorphInset(
                                cornerRadius = 28.dp,
                                wellColor = searchWellColor,
                                isDark = isDark,
                                flat = isFlat
                            )
                            .testTag("sections_search_input")
                    )
                }
            }

            // Visual Spotlight Strip + Fast Daily Tool Cards (shown when not searching)
            if (q.isEmpty()) {
                item(key = "sections_spotlights") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(spotlights, key = { it.id }) { spot ->
                            SpotlightHeroCard(item = spot)
                        }
                    }
                }

                item(key = "sections_daily_shortcuts") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DailyToolQuickBanner(
                            title = "عداد الركع الذكي",
                            subtitle = "مستشعر السجود التلقائي",
                            icon = Icons.Filled.FormatListNumbered,
                            accent = Color(0xFF0E7C5C),
                            testTagName = "sec_quick_rakaat",
                            onClick = onOpenRakaat,
                            modifier = Modifier.weight(1f)
                        )
                        DailyToolQuickBanner(
                            title = "مسبحة الزهراء",
                            subtitle = "تسبيح بالاهتزاز والذكر",
                            icon = Icons.Filled.TouchApp,
                            accent = Color(0xFF8C5D24),
                            testTagName = "sec_quick_tasbeeh",
                            onClick = onOpenTasbeeh,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (totalMatched == 0) {
                item(key = "sections_empty") {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "لم يتم العثور على قسم مطابق لـ «$q»",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "جرّب البحث باسم آخر مثل القرآن أو الزيارات أو القبلة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (filteredWorship.isNotEmpty()) {
                item(key = "sec_cat_worship") {
                    SectionCategoryCard(
                        title = "العبادات والزيارات",
                        subtitle = "القرآن، الأدعية، الزيارات، والأذكار",
                        icon = Icons.Filled.Mosque,
                        items = filteredWorship,
                        columns = columns,
                        isDark = isDark
                    )
                }
            }

            if (filteredServices.isNotEmpty()) {
                item(key = "sec_cat_services") {
                    SectionCategoryCard(
                        title = "الخدمات الذكية",
                        subtitle = "المواقيت، القبلة، الختمات، والبلوكنات",
                        icon = Icons.Filled.Explore,
                        items = filteredServices,
                        columns = columns,
                        isDark = isDark
                    )
                }
            }

            if (filteredSeasons.isNotEmpty()) {
                item(key = "sec_cat_seasons") {
                    SectionCategoryCard(
                        title = "المواسم والمناسبات",
                        subtitle = "الحج، رمضان، ومسيرة الأربعين",
                        icon = Icons.Filled.NightsStay,
                        items = filteredSeasons,
                        columns = columns,
                        isDark = isDark
                    )
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun SpotlightHeroCard(item: SectionSpotlightItem) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)
    Surface(
        onClick = item.onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = Color(0xFF071A15),
        shadowElevation = 4.dp,
        modifier = Modifier
            .width(262.dp)
            .height(132.dp)
            .pressBounce(interactionSource, pressedScale = 0.975f)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(GoldLight.copy(alpha = 0.65f), Color.White.copy(alpha = 0.18f))
                ),
                shape = shape
            )
            .testTag(item.id)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            RaqeemAsyncImage(
                resId = item.imageRes,
                contentDescription = item.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0x40041712),
                                0.55f to Color(0x99041914),
                                1.0f to Color(0xEB03120E)
                            )
                        )
                    )
            )

            Surface(
                shape = CircleShape,
                color = Color(0x9906241C),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .border(0.7.dp, GoldLight.copy(alpha = 0.5f), CircleShape)
            ) {
                Text(
                    text = item.badgeAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.titleAr,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subtitleAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(GoldLight.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyToolQuickBanner(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SoftNeumorphCard(
        onClick = onClick,
        cornerRadius = 20.dp,
        accentRim = accent.copy(alpha = 0.5f),
        modifier = modifier.testTag(testTagName)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SectionCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    items: List<SectionTileItem>,
    columns: Int,
    isDark: Boolean
) {
    SoftNeumorphCard(
        cornerRadius = 24.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = toArabicDigits(items.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            items.chunked(columns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowItems.forEach { tile ->
                        SectionCircleIconTile(
                            title = tile.title,
                            icon = tile.icon,
                            tintBg = if (isDark) tile.darkBg else tile.lightBg,
                            iconColor = if (isDark) tile.darkIcon else tile.lightIcon,
                            testTagName = tile.tag,
                            onClick = tile.onClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
