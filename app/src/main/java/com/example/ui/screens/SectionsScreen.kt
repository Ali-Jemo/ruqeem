package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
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
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import com.example.data.local.OfflineQuranStore
import com.example.domain.toArabicDigits
import com.example.ui.components.AdaptiveMetrics
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.pressBounce
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import com.example.ui.theme.ThemeMode

private enum class SectionFilterGroup(val labelAr: String) {
    ALL("الكل"),
    WORSHIP("القرآن والعبادات"),
    TOOLS("المواقيت والأدوات"),
    SEASONS("المواسم والتخصيص")
}

@Immutable
private data class SectionFeatureTile(
    val title: String,
    val subtitle: String,
    val keywords: String,
    val icon: ImageVector,
    val lightBg: Color,
    val darkBg: Color,
    val lightIcon: Color,
    val darkIcon: Color,
    val tag: String,
    val badge: String? = null,
    val onClick: () -> Unit
)

/**
 * Redesigned Sanctuary Directory ("الأقسام"):
 * - Clean editorial header + category filter chips + Arabic diacritic/keyword-aware instant search
 * - Asymmetric Sanctuary Bento Showcase highlighting Raqeem's flagship experiences (604-Page Offline
 *   Mushaf, Audio Studio with 570 offline Surahs, and Ziyarat & Arbaeen Guide)
 * - Balanced 2-column (3-column on tablet) feature tiles with descriptive subtitles — zero cramped
 *   icon soup and zero awkward orphan cells
 */
@Composable
fun SectionsScreen(
    metrics: AdaptiveMetrics,
    themeMode: ThemeMode,
    onOpenQuran: () -> Unit,
    onOpenMushaf: () -> Unit = onOpenQuran,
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
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val columns = metrics.gridColumns

    // Cohesive 4-Tone Sanctuary Editorial Palette (eliminates harsh rainbow clash across all themes)
    val jadeLightBg = Color(0xFFE1F0EA)
    val jadeDarkBg = Color(0xFF1A2F29)
    val jadeLightIcon = Color(0xFF1C6651)
    val jadeDarkIcon = Color(0xFF6BBF9E)

    val goldLightBg = Color(0xFFF3ECE0)
    val goldDarkBg = Color(0xFF2D271E)
    val goldLightIcon = Color(0xFF7D5C2B)
    val goldDarkIcon = Color(0xFFD4B57E)

    val lapisLightBg = Color(0xFFE3ECF5)
    val lapisDarkBg = Color(0xFF1D2938)
    val lapisLightIcon = Color(0xFF335B85)
    val lapisDarkIcon = Color(0xFF83B0DB)

    val roseLightBg = Color(0xFFF1E6EB)
    val roseDarkBg = Color(0xFF2F222A)
    val roseLightIcon = Color(0xFF7E435A)
    val roseDarkIcon = Color(0xFFCFA0B2)

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(SectionFilterGroup.ALL) }

    val worshipItems = remember {
        listOf(
            SectionFeatureTile(
                title = "المصحف ٦٠٤ صفحة",
                subtitle = "تصفّح المدينة وتفسير ميسّر",
                keywords = "مصحف قران صفحات تفسير تلاوة بدون انترنت",
                icon = Icons.Filled.MenuBook,
                lightBg = jadeLightBg,
                darkBg = jadeDarkBg,
                lightIcon = jadeLightIcon,
                darkIcon = jadeDarkIcon,
                tag = "sec_mushaf",
                badge = "٦٠٤ ص",
                onClick = onOpenMushaf
            ),
            SectionFeatureTile(
                title = "القرآن والسور",
                subtitle = "١١٤ سورة وبحث فوري بالآيات",
                keywords = "قران كريم سور بحث ايات قارئ استماع",
                icon = Icons.Filled.AutoStories,
                lightBg = jadeLightBg,
                darkBg = jadeDarkBg,
                lightIcon = jadeLightIcon,
                darkIcon = jadeDarkIcon,
                tag = "sec_quran",
                onClick = onOpenQuran
            ),
            SectionFeatureTile(
                title = "الأدعية الشريفة",
                subtitle = "كميل، التوسل، الجوشن وعرفة (كاملة)",
                keywords = "دعاء ادعية مفاتيح الجنان كميل توسل صباح ندبة عهد جوشن ابي حمزة عرفة",
                icon = Icons.Filled.AutoAwesome,
                lightBg = goldLightBg,
                darkBg = goldDarkBg,
                lightIcon = goldLightIcon,
                darkIcon = goldDarkIcon,
                tag = "sec_duas",
                badge = "٢٢٨+",
                onClick = { onOpenDuas("all") }
            ),
            SectionFeatureTile(
                title = "الزيارات المباركة",
                subtitle = "عاشوراء، الجامعة، وارث والناحية",
                keywords = "زيارة زيارات عاشوراء وارث امين الله جامعة ناحية عتبات كربلاء نجف",
                icon = Icons.Filled.Mosque,
                lightBg = goldLightBg,
                darkBg = goldDarkBg,
                lightIcon = goldLightIcon,
                darkIcon = goldDarkIcon,
                tag = "sec_ziyarat",
                badge = "٤٩ زيارة",
                onClick = { onOpenDuas("ziyarat") }
            ),
            SectionFeatureTile(
                title = "الصحيفة السجادية",
                subtitle = "أدعية الإمام السجاد (ع) الكاملة",
                keywords = "الصحيفة السجادية مكارم الاخلاق التوبة السجاد زين العابدين",
                icon = Icons.Filled.AutoStories,
                lightBg = jadeLightBg,
                darkBg = jadeDarkBg,
                lightIcon = jadeLightIcon,
                darkIcon = jadeDarkIcon,
                tag = "sec_sahifa",
                badge = "٥٤ دعاء",
                onClick = { onOpenDuas("sahifa") }
            ),
            SectionFeatureTile(
                title = "المناجيات الخاشعة",
                subtitle = "الشعبانية والخمس عشرة مناجاة",
                keywords = "مناجاة مناجيات شعبانية تائبين عارفين محبين كوفة منظومة",
                icon = Icons.Filled.NightsStay,
                lightBg = lapisLightBg,
                darkBg = lapisDarkBg,
                lightIcon = lapisLightIcon,
                darkIcon = lapisDarkIcon,
                tag = "sec_munajat",
                badge = "٢٨ مناجاة",
                onClick = { onOpenDuas("munajat") }
            ),
            SectionFeatureTile(
                title = "الأذكار اليومية",
                subtitle = "الصباح والمساء والنوم والصلاة",
                keywords = "اذكار ذكر صباح مساء نوم صلاة سفر طعام استغفار صلوات",
                icon = Icons.Filled.Repeat,
                lightBg = roseLightBg,
                darkBg = roseDarkBg,
                lightIcon = roseLightIcon,
                darkIcon = roseDarkIcon,
                tag = "sec_adhkar",
                badge = "٩٧ ذكراً",
                onClick = { onOpenAdhkar(0) }
            ),
            SectionFeatureTile(
                title = "تعقيبات الصلاة",
                subtitle = "أدعية ما بعد الفرائض الخمس",
                keywords = "تعقيب تعقيبات صلاة فجر ظهر عصر مغرب عشاء قنوت سجود",
                icon = Icons.Filled.Spa,
                lightBg = roseLightBg,
                darkBg = roseDarkBg,
                lightIcon = roseLightIcon,
                darkIcon = roseDarkIcon,
                tag = "sec_taqibat",
                onClick = { onOpenDuas("taqibat") }
            ),
            SectionFeatureTile(
                title = "الصلوات المستحبة",
                subtitle = "صلاة الليل وجعفر الطيار والغفيلة",
                keywords = "صلاة صلوات ليل جعفر الطيار غفيلة حاجة استخارة وحشة رزق",
                icon = Icons.Filled.Mosque,
                lightBg = jadeLightBg,
                darkBg = jadeDarkBg,
                lightIcon = jadeLightIcon,
                darkIcon = jadeDarkIcon,
                tag = "sec_recommended_prayers",
                badge = "١٤ صلاة",
                onClick = { onOpenDuas("prayers") }
            ),
            SectionFeatureTile(
                title = "الحوائج والأحراز",
                subtitle = "أحراز المعصومين والشفاء والرزق",
                keywords = "حرز احراز حوائج شفاء رزق دين امان جبرئيل الجواد الكاظم",
                icon = Icons.Filled.AutoAwesome,
                lightBg = goldLightBg,
                darkBg = goldDarkBg,
                lightIcon = goldLightIcon,
                darkIcon = goldDarkIcon,
                tag = "sec_needs_ahraz",
                badge = "١٧ حرزاً",
                onClick = { onOpenDuas("needs") }
            ),
            SectionFeatureTile(
                title = "أعمال الشهور",
                subtitle = "جميع الشهور الهجرية وليالي القدر",
                keywords = "اعمال شهور رجب شعبان رمضان ليلة القدر محرم صفر عرفة غدير كوفة سهلة",
                icon = Icons.Filled.HistoryEdu,
                lightBg = lapisLightBg,
                darkBg = lapisDarkBg,
                lightIcon = lapisLightIcon,
                darkIcon = lapisDarkIcon,
                tag = "sec_acts",
                badge = "١٧ عملاً",
                onClick = { onOpenDuas("months") }
            ),
            SectionFeatureTile(
                title = "مسبحة الزهراء",
                subtitle = "١٦ تسبيحاً مأثوراً ووضع المسجد",
                keywords = "مسبحة تسبيح الزهراء سبحة عداد ذكر صامت صلوات ايام الاسبوع",
                icon = Icons.Filled.TouchApp,
                lightBg = roseLightBg,
                darkBg = roseDarkBg,
                lightIcon = roseLightIcon,
                darkIcon = roseDarkIcon,
                tag = "sec_tasbeeh",
                onClick = onOpenTasbeeh
            )
        )
    }

    val toolItems = remember {
        listOf(
            SectionFeatureTile(
                title = "أوقات الصلاة",
                subtitle = "أذان دقيق و٧٢٠٠ مدينة بدون نت",
                keywords = "صلاة مواقيت اذان فجر ظهر مغرب مؤذن مدن",
                icon = Icons.Filled.AccessTime,
                lightBg = jadeLightBg,
                darkBg = jadeDarkBg,
                lightIcon = jadeLightIcon,
                darkIcon = jadeDarkIcon,
                tag = "sec_prayers",
                onClick = onOpenPrayerTimes
            ),
            SectionFeatureTile(
                title = "التقويم الهجري",
                subtitle = "هجري وميلادي، القمر والمناسبات",
                keywords = "تقويم هجري ميلادي تاريخ مناسبات قمر هلال محول",
                icon = Icons.Filled.CalendarMonth,
                lightBg = goldLightBg,
                darkBg = goldDarkBg,
                lightIcon = goldLightIcon,
                darkIcon = goldDarkIcon,
                tag = "sec_calendar",
                badge = "مطوّر",
                onClick = onOpenCalendar
            ),
            SectionFeatureTile(
                title = "إتجاه القبلة",
                subtitle = "بوصلة حقيقية وواقع معزز AR",
                keywords = "قبلة اتجاه بوصلة كعبة واقع معزز كاميرا",
                icon = Icons.Filled.Explore,
                lightBg = lapisLightBg,
                darkBg = lapisDarkBg,
                lightIcon = lapisLightIcon,
                darkIcon = lapisDarkIcon,
                tag = "sec_qibla",
                onClick = onOpenQibla
            ),
            SectionFeatureTile(
                title = "عداد الركع",
                subtitle = "مستشعر السجود التلقائي",
                keywords = "ركعات ركع سجود عداد صلاة حساس قرب",
                icon = Icons.Filled.FormatListNumbered,
                lightBg = lapisLightBg,
                darkBg = lapisDarkBg,
                lightIcon = lapisLightIcon,
                darkIcon = lapisDarkIcon,
                tag = "sec_rakaat",
                onClick = onOpenRakaat
            ),
            SectionFeatureTile(
                title = "استوديو الصوتيات",
                subtitle = "٥٧٠ تلاوة للتحميل ومعادل EQ",
                keywords = "صوت صوتيات استوديو تلاوات تحميل بدون نت معادل اذاعة",
                icon = Icons.Filled.GraphicEq,
                lightBg = jadeLightBg,
                darkBg = jadeDarkBg,
                lightIcon = jadeLightIcon,
                darkIcon = jadeDarkIcon,
                tag = "sec_audio_studio",
                badge = "بدون نت",
                onClick = onOpenAudioStudio
            ),
            SectionFeatureTile(
                title = "فرائضي والقضاء",
                subtitle = "سجل يومي وحساب صلوات القضاء",
                keywords = "فرائض فرائضي قضاء دين صلاة متابعة يومية",
                icon = Icons.Filled.CheckCircle,
                lightBg = roseLightBg,
                darkBg = roseDarkBg,
                lightIcon = roseLightIcon,
                darkIcon = roseDarkIcon,
                tag = "sec_faraidi",
                onClick = onOpenFaraidi
            ),
            SectionFeatureTile(
                title = "الختمات القرآنية",
                subtitle = "تنظيم ٣٠ جزءاً لختم المصحف",
                keywords = "ختمة ختمات اجزاء جزء قران متابعة",
                icon = Icons.Filled.VolunteerActivism,
                lightBg = jadeLightBg,
                darkBg = jadeDarkBg,
                lightIcon = jadeLightIcon,
                darkIcon = jadeDarkIcon,
                tag = "sec_khatmah",
                onClick = onOpenKhatmah
            ),
            SectionFeatureTile(
                title = "أذكاري الخاصة",
                subtitle = "أضف أورادك وأدعيتك اليومية",
                keywords = "اذكاري اوراد خاص مخصص دعاء يومي",
                icon = Icons.Filled.AutoAwesome,
                lightBg = goldLightBg,
                darkBg = goldDarkBg,
                lightIcon = goldLightIcon,
                darkIcon = goldDarkIcon,
                tag = "sec_my_adhkar",
                onClick = { onOpenAdhkar(1) }
            )
        )
    }

    val seasonAndCustomItems = remember {
        listOf(
            SectionFeatureTile(
                title = "إمساكية رمضان",
                subtitle = "أوقات الإمساك والإفطار وليالي القدر",
                keywords = "رمضان امساكية صيام افطار سحور ليلة القدر",
                icon = Icons.Filled.NightsStay,
                lightBg = roseLightBg,
                darkBg = roseDarkBg,
                lightIcon = roseLightIcon,
                darkIcon = roseDarkIcon,
                tag = "sec_ramadan",
                onClick = onOpenRamadan
            ),
            SectionFeatureTile(
                title = "بوابة الحج",
                subtitle = "١٤ منسكاً للعمرة وحج التمتع والأدعية",
                keywords = "حج عمرة مناسك مكة كعبة طواف سعي عرفة مزدلفة منى",
                icon = Icons.Filled.Mosque,
                lightBg = jadeLightBg,
                darkBg = jadeDarkBg,
                lightIcon = jadeLightIcon,
                darkIcon = jadeDarkIcon,
                tag = "sec_hajj",
                badge = "١٤ منسكاً",
                onClick = onOpenHajj
            ),
            SectionFeatureTile(
                title = "البلوكنات",
                subtitle = "تخصيص واجهة الرئيسية والويدجت",
                keywords = "بلوكنات تخصيص ويدجت واجهة متجر بطاقات",
                icon = Icons.Filled.Widgets,
                lightBg = lapisLightBg,
                darkBg = lapisDarkBg,
                lightIcon = lapisLightIcon,
                darkIcon = lapisDarkIcon,
                tag = "sec_block_store",
                onClick = onOpenBlockStore
            ),
            SectionFeatureTile(
                title = "الخلفيات والبطاقات",
                subtitle = "خلفيات إسلامية فائقة الدقة",
                keywords = "خلفيات صور بطاقات مراقد كعبة قران مشاركة",
                icon = Icons.Filled.Wallpaper,
                lightBg = goldLightBg,
                darkBg = goldDarkBg,
                lightIcon = goldLightIcon,
                darkIcon = goldDarkIcon,
                tag = "sec_wallpapers",
                onClick = onOpenMedia
            )
        )
    }

    val arbaeenFeature = remember {
        SectionFeatureTile(
            title = "دليل الزائر والأربعين",
            subtitle = "عداد خطوات المشي، ١٨ عتبة ومقاماً، وآداب الزيارة",
            keywords = "دليل الزائر اربعين مشي كربلاء نجف كاظمية سامراء بلد مشهد قم دمشق خطوات",
            icon = Icons.Filled.DirectionsWalk,
            lightBg = lapisLightBg,
            darkBg = lapisDarkBg,
            lightIcon = lapisLightIcon,
            darkIcon = lapisDarkIcon,
            tag = "sec_arbaeen",
            onClick = onOpenVisitorGuide
        )
    }

    val normalizedQuery = remember(searchQuery) {
        OfflineQuranStore.normalizeArabicForSearch(searchQuery.trim())
    }
    val isSearching = normalizedQuery.isNotEmpty()

    fun matchesTile(tile: SectionFeatureTile): Boolean {
        if (!isSearching) return true
        val blob = OfflineQuranStore.normalizeArabicForSearch("${tile.title} ${tile.subtitle} ${tile.keywords}")
        return normalizedQuery.split(' ').all { tok -> tok.isEmpty() || blob.contains(tok) }
    }

    val filteredWorship = remember(normalizedQuery, activeFilter) {
        if (activeFilter != SectionFilterGroup.ALL && activeFilter != SectionFilterGroup.WORSHIP && !isSearching) {
            emptyList()
        } else {
            worshipItems.filter(::matchesTile)
        }
    }
    val filteredTools = remember(normalizedQuery, activeFilter) {
        if (activeFilter != SectionFilterGroup.ALL && activeFilter != SectionFilterGroup.TOOLS && !isSearching) {
            emptyList()
        } else {
            toolItems.filter(::matchesTile)
        }
    }
    val filteredSeasons = remember(normalizedQuery, activeFilter) {
        if (activeFilter != SectionFilterGroup.ALL && activeFilter != SectionFilterGroup.SEASONS && !isSearching) {
            emptyList()
        } else {
            seasonAndCustomItems.filter(::matchesTile)
        }
    }
    val showArbaeenCard = remember(normalizedQuery, activeFilter) {
        (isSearching || activeFilter == SectionFilterGroup.ALL || activeFilter == SectionFilterGroup.SEASONS) &&
            matchesTile(arbaeenFeature)
    }
    val totalMatched = filteredWorship.size + filteredTools.size + filteredSeasons.size + if (showArbaeenCard) 1 else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = metrics.contentMaxWidth)
                .testTag("sections_list"),
            contentPadding = PaddingValues(
                start = metrics.horizontalPadding,
                end = metrics.horizontalPadding,
                top = 14.dp,
                bottom = if (metrics.useNavigationRail) 104.dp else 140.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Editorial Header + Smart Search + Category Filter Pills
            item(key = "sections_header", contentType = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                text = "دليلك الشامل للقرآن، المواقيت، الأدعية، والأدوات",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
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

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "ابحث عن المصحف، الأذان، القبلة، الأربعين، التسبيح...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sections_search_input")
                    )

                    if (!isSearching) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(SectionFilterGroup.entries, key = { it.name }) { group ->
                                val selected = activeFilter == group
                                Surface(
                                    onClick = { activeFilter = group },
                                    shape = CircleShape,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .testTag("sec_filter_${group.name.lowercase()}")
                                ) {
                                    Text(
                                        text = group.labelAr,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. SIGNATURE CENTERPIECE: Sanctuary Bento Showcase (when viewing All & not searching)
            if (!isSearching && activeFilter == SectionFilterGroup.ALL) {
                item(key = "sections_bento_showcase", contentType = "bento_hero") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Wide Crown-Jewel Mushaf Card with 2 direct actions
                        MushafBentoBanner(
                            onOpenMushaf = onOpenMushaf,
                            onOpenQuranIndex = onOpenQuran
                        )

                        // Balanced 2-Column Visual Duo
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BentoArtworkTile(
                                titleAr = "استوديو الصوتيات",
                                subtitleAr = "٥٧٠ تلاوة للتحميل وEQ",
                                badgeAr = "بدون نت",
                                imageRes = R.drawable.img_hero_sanctuary_1798542810713,
                                tag = "spot_audio_studio",
                                onClick = onOpenAudioStudio,
                                modifier = Modifier.weight(1f)
                            )
                            BentoArtworkTile(
                                titleAr = "الزيارات الشريفة",
                                subtitleAr = "العتبات والأدعية المأثورة",
                                badgeAr = "العتبات",
                                imageRes = R.drawable.img_ziyarat_abbas_1798554791690,
                                tag = "spot_ziyarat",
                                onClick = { onOpenDuas("ziyarat") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Empty Search State
            if (totalMatched == 0) {
                item(key = "sections_empty", contentType = "empty") {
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
                                text = "لم يتم العثور على قسم مطابق لـ «$searchQuery»",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "جرّب البحث بكلمة مثل: مصحف، أذان، قبلة، تقويم، أربعين، تسبيح",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 4. Section Group A: Quran & Worship (8 items -> clean 4x2 grid)
            if (filteredWorship.isNotEmpty()) {
                item(key = "sec_cat_worship", contentType = "section_group") {
                    SectionFeatureGroup(
                        title = "القرآن والعبادات",
                        subtitle = "المصحف، التفسير، الأدعية، الزيارات، والأذكار",
                        icon = Icons.Filled.MenuBook,
                        items = filteredWorship,
                        columns = columns,
                        isDark = isDark
                    )
                }
            }

            // 5. Section Group B: Prayer & Smart Tools (8 items -> clean 4x2 grid)
            if (filteredTools.isNotEmpty()) {
                item(key = "sec_cat_services", contentType = "section_group") {
                    SectionFeatureGroup(
                        title = "المواقيت والأدوات الذكية",
                        subtitle = "الأذان، التقويم الثنائي، القبلة، الاستوديو، والفرائض",
                        icon = Icons.Filled.Explore,
                        items = filteredTools,
                        columns = columns,
                        isDark = isDark
                    )
                }
            }

            // 6. Section Group C: Seasons, Pilgrimage & Customization (Arbaeen Wide Banner + 4 items -> 2x2 grid)
            if (showArbaeenCard || filteredSeasons.isNotEmpty()) {
                item(key = "sec_cat_seasons", contentType = "section_group") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionGroupHeaderRow(
                            title = "المواسم والزيارة والتخصيص",
                            subtitle = "دليل الأربعين، رمضان، الحج، البلوكنات والخلفيات",
                            icon = Icons.Filled.NightsStay,
                            count = filteredSeasons.size + if (showArbaeenCard) 1 else 0
                        )

                        if (showArbaeenCard) {
                            PilgrimageWideBanner(
                                titleAr = arbaeenFeature.title,
                                subtitleAr = arbaeenFeature.subtitle,
                                onClick = arbaeenFeature.onClick
                            )
                        }

                        if (filteredSeasons.isNotEmpty()) {
                            SectionTilesGrid(
                                items = filteredSeasons,
                                columns = columns,
                                isDark = isDark
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun MushafBentoBanner(
    onOpenMushaf: () -> Unit,
    onOpenQuranIndex: () -> Unit
) {
    val activePalette = com.example.ui.theme.LocalPaletteStyle.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(24.dp)
    Surface(
        onClick = onOpenMushaf,
        interactionSource = interactionSource,
        shape = shape,
        color = activePalette.heroDeep,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 178.dp)
            .pressBounce(interactionSource, pressedScale = 0.985f)
            .testTag("spot_quran")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            RaqeemAsyncImage(
                resId = R.drawable.img_wallpaper_quran_1798542812053,
                contentDescription = "المصحف الشريف",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to activePalette.heroDeep.copy(alpha = 0.94f),
                                0.58f to activePalette.heroDeep.copy(alpha = 0.82f),
                                1.0f to activePalette.heroMid.copy(alpha = 0.56f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(activePalette.heroDeep.copy(alpha = 0.76f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "١١٤ سورة • ٦٠٤ صفحات بدون إنترنت",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE6CC87),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE6CC87).copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = Color(0xFFE6CC87),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "المصحف الشريف والتفسير الميسّر",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 23.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "تصفّح مصحف المدينة كاملاً مع بحث فوري في ٦٢٣٦ آية",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFD9BC72))
                                .clickable(onClick = onOpenMushaf)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "فتح المصحف",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF072B20),
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .clickable(onClick = onOpenQuranIndex)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "فهرس السور والبحث",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoArtworkTile(
    titleAr: String,
    subtitleAr: String,
    badgeAr: String,
    @DrawableRes imageRes: Int,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = Color(0xFF071A15),
        shadowElevation = 3.dp,
        modifier = modifier
            .heightIn(min = 122.dp)
            .height(122.dp)
            .pressBounce(interactionSource, pressedScale = 0.975f)
            .testTag(tag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            RaqeemAsyncImage(
                resId = imageRes,
                contentDescription = titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0x38041712),
                                0.50f to Color(0x99041914),
                                1.0f to Color(0xF003120E)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(9.dp)
                    .clip(CircleShape)
                    .background(Color(0xB806241C))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color(0xFFE6CC87),
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 11.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = titleAr,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PilgrimageWideBanner(
    titleAr: String,
    subtitleAr: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = Color(0xFF071A15),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 110.dp)
            .height(110.dp)
            .pressBounce(interactionSource, pressedScale = 0.985f)
            .testTag("sec_arbaeen")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            RaqeemAsyncImage(
                resId = R.drawable.img_ziyarat_arbaeen_1798554792633,
                contentDescription = titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xEB041914),
                                0.65f to Color(0xBD041914),
                                1.0f to Color(0x66041914)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "طريق يا حسين • الأربعين",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = titleAr,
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
                        text = subtitleAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GoldLight.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionGroupHeaderRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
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
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        ) {
            Text(
                text = toArabicDigits(count),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun SectionFeatureGroup(
    title: String,
    subtitle: String,
    icon: ImageVector,
    items: List<SectionFeatureTile>,
    columns: Int,
    isDark: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionGroupHeaderRow(
            title = title,
            subtitle = subtitle,
            icon = icon,
            count = items.size
        )
        SectionTilesGrid(
            items = items,
            columns = columns,
            isDark = isDark
        )
    }
}

@Composable
private fun SectionTilesGrid(
    items: List<SectionFeatureTile>,
    columns: Int,
    isDark: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { tile ->
                    RichSectionFeatureCard(
                        tile = tile,
                        isDark = isDark,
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

@Composable
private fun RichSectionFeatureCard(
    tile: SectionFeatureTile,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val bgTint = if (isDark) tile.darkBg else tile.lightBg
    val iconTint = if (isDark) tile.darkIcon else tile.lightIcon

    SoftNeumorphCard(
        onClick = tile.onClick,
        cornerRadius = 20.dp,
        modifier = modifier.testTag(tile.tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(bgTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = tile.title,
                        tint = iconTint,
                        modifier = Modifier.size(21.dp)
                    )
                }

                if (tile.badge != null) {
                    Surface(
                        shape = CircleShape,
                        color = EmeraldPrimary.copy(alpha = if (isDark) 0.24f else 0.12f)
                    ) {
                        Text(
                            text = tile.badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldLight else EmeraldPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
