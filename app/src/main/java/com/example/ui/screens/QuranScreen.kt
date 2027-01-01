package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OfflineQuranStore
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.QuranSearchHit
import com.example.data.seed.QuranCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.domain.OpenQuranRadioCatalog
import com.example.domain.QuranReciter
import com.example.domain.SurahMeta
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.ui.SurahContentState
import com.example.ui.components.AdaptiveMetrics
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.islamicLatticeBackground
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphCircle
import com.example.ui.components.softNeumorphInset
import com.example.ui.components.RaqeemBlurChip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalPaletteStyle
import com.example.ui.theme.LocalUiSurfaceStyle
import kotlinx.coroutines.flow.StateFlow

@Composable
fun QuranScreen(
    metrics: AdaptiveMetrics,
    lastReadSurah: Int,
    lastReadAyah: Int,
    bookmarks: List<QuranBookmarkEntity>,
    surahState: SurahContentState,
    fontSizeSp: Float,
    selectedReciter: QuranReciter,
    audioState: AudioPlaybackState,
    sleepTimerRemainingFlow: StateFlow<Int>,
    onBack: (() -> Unit)? = null,
    onOpenSurah: (Int) -> Unit,
    onOpenMushaf: (Int) -> Unit = {},
    onLoadSurah: (Int, Boolean) -> Unit,
    onDeleteBookmark: (Int) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onSelectReciter: (QuranReciter, Int) -> Unit,
    onBookmarkAyah: (Int, Int, String) -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onPlayAudio: (String, String, String, (() -> Unit)?) -> Unit,
    onTogglePauseResume: () -> Unit,
    onStopAudio: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onCycleSpeed: () -> Unit
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    var selectedTabletSurah by remember(lastReadSurah) { mutableIntStateOf(lastReadSurah) }

    if (metrics.useTwoPane) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .width(metrics.twoPaneMasterWidth)
                    .fillMaxHeight()
            ) {
                QuranIndexPane(
                    lastReadSurah = lastReadSurah,
                    lastReadAyah = lastReadAyah,
                    activeSurahNumber = selectedTabletSurah,
                    bookmarks = bookmarks,
                    selectedReciter = selectedReciter,
                    audioState = audioState,
                    onBack = onBack,
                    onSelectSurah = { num -> selectedTabletSurah = num },
                    onOpenMushaf = onOpenMushaf,
                    onDeleteBookmark = onDeleteBookmark,
                    onPlayRadio = { key, url, title -> onPlayAudio(key, url, title, null) }
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val tabletBookmarkedAyahs = remember(bookmarks, selectedTabletSurah) {
                    bookmarks.asSequence()
                        .filter { it.surahNumber == selectedTabletSurah }
                        .map { it.ayahNumber }
                        .toSet()
                }
                SurahReaderPane(
                    surahNumber = selectedTabletSurah,
                    surahState = surahState,
                    fontSizeSp = fontSizeSp,
                    selectedReciter = selectedReciter,
                    audioState = audioState,
                    sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                    showBackButton = false,
                    bookmarkedAyahNumbers = tabletBookmarkedAyahs,
                    onLoadSurah = onLoadSurah,
                    onNavigateSurah = { selectedTabletSurah = it },
                    onOpenMushafPage = onOpenMushaf,
                    onBack = {},
                    onFontSizeChange = onFontSizeChange,
                    onSelectReciter = { onSelectReciter(it, selectedTabletSurah) },
                    onBookmarkAyah = onBookmarkAyah,
                    onSaveLastRead = onSaveLastRead,
                    onPlayAudio = onPlayAudio,
                    onTogglePauseResume = onTogglePauseResume,
                    onStopAudio = onStopAudio,
                    onCycleRepeat = onCycleRepeat,
                    onSetSleepTimer = onSetSleepTimer,
                    onCycleSpeed = onCycleSpeed
                )
            }
        }
    } else {
        QuranIndexPane(
            lastReadSurah = lastReadSurah,
            lastReadAyah = lastReadAyah,
            activeSurahNumber = null,
            bookmarks = bookmarks,
            selectedReciter = selectedReciter,
            audioState = audioState,
            onBack = onBack,
            onSelectSurah = onOpenSurah,
            onOpenMushaf = onOpenMushaf,
            onDeleteBookmark = onDeleteBookmark,
            onPlayRadio = { key, url, title -> onPlayAudio(key, url, title, null) }
        )
    }
}

@Composable
private fun QuranIndexPane(
    lastReadSurah: Int,
    lastReadAyah: Int,
    activeSurahNumber: Int?,
    bookmarks: List<QuranBookmarkEntity>,
    selectedReciter: QuranReciter,
    audioState: AudioPlaybackState,
    onBack: (() -> Unit)?,
    onSelectSurah: (Int) -> Unit,
    onOpenMushaf: (Int) -> Unit,
    onDeleteBookmark: (Int) -> Unit,
    onPlayRadio: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var revelationFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Meccan, 2 = Medinan
    var ayahSearchHits by remember { mutableStateOf<List<QuranSearchHit>>(emptyList()) }
    var isSearchingAyahs by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant
    val activePalette = LocalPaletteStyle.current

    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            ayahSearchHits = emptyList()
            isSearchingAyahs = false
            return@LaunchedEffect
        }
        isSearchingAyahs = true
        delay(120L)
        ayahSearchHits = OfflineQuranStore.searchAyahs(context, q, limit = 50)
        isSearchingAyahs = false
    }

    val filteredSurahs = remember(searchQuery, revelationFilter) {
        val base = when (revelationFilter) {
            1 -> QuranCatalog.allSurahs.filter { it.isMeccan }
            2 -> QuranCatalog.allSurahs.filter { !it.isMeccan }
            else -> QuranCatalog.allSurahs
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            base
        } else {
            val normalizedQ = OfflineQuranStore.normalizeArabicForSearch(q)
            base.filter {
                it.nameAr.contains(q, ignoreCase = true) ||
                    OfflineQuranStore.normalizeArabicForSearch(it.nameAr).contains(normalizedQ) ||
                    it.nameEn.contains(q, ignoreCase = true) ||
                    it.number.toString() == q ||
                    toArabicDigits(it.number) == q
            }
        }
    }

    val lastMeta = remember(lastReadSurah) { QuranCatalog.surahByNumber(lastReadSurah) }
    val khatmahProgress = remember(lastMeta.startPage) {
        (lastMeta.startPage.toFloat() / 604f).coerceIn(0.02f, 1f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp)
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("quran_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "القرآن الكريم",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 28.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "القارئ: ${selectedReciter.nameAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    onClick = {
                        scope.launch {
                            val page = OfflineQuranStore.pageForSurahAyah(context, lastReadSurah, lastReadAyah)
                            onOpenMushaf(page)
                        }
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quran_open_mushaf_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "المصحف ٦٠٤ ص",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Sculpted Theme-Unified Sanctuary Resume Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(activePalette.heroDeep, activePalette.heroMid, activePalette.heroBright)
                        )
                    )
                    .islamicLatticeBackground(
                        patternColor = Color.White.copy(alpha = 0.06f),
                        cellSizeDp = 42.dp
                    )
                    .clickable { onSelectSurah(lastMeta.number) }
                    .padding(16.dp)
                    .testTag("quran_last_read_banner")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "متابعة التلاوة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldLight,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "سورة ${lastMeta.nameAr}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 22.sp
                                    ),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "الآية ${toArabicDigits(lastReadAyah)} • الجزء ${toArabicDigits(lastMeta.startJuz)} • ص ${toArabicDigits(lastMeta.startPage)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.84f)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.20f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "متابعة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Subtle reading progress bar across the Mushaf
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(khatmahProgress)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(GoldLight)
                        )
                    }
                }
            }

            // Recessed Pill Segmented Tab Track
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .softNeumorphInset(
                        cornerRadius = 18.dp,
                        wellColor = wellColor,
                        isDark = isDark,
                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    Triple(0, "السور", "quran_tab_surahs"),
                    Triple(1, "الأجزاء", "quran_tab_juz"),
                    Triple(2, "إذاعة", "quran_tab_radio"),
                    Triple(3, "العلامات (${toArabicDigits(bookmarks.size)})", "quran_tab_bookmarks")
                )
                tabs.forEach { (idx, label, tag) ->
                    val selected = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (selected) {
                                    Modifier.softNeumorphBevel(
                                        cornerRadius = 14.dp,
                                        surfaceColor = MaterialTheme.colorScheme.surface,
                                        isDark = isDark,
                                        accentRim = MaterialTheme.colorScheme.primary,
                                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 6.dp)
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث بسورة أو أي آية في القرآن كاملاً (بدون إنترنت)...") },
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
                                Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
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
                            wellColor = wellColor,
                            isDark = isDark,
                            style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                        )
                        .testTag("quran_search_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val filters = listOf(
                        Triple(0, "الكل (١١٤)", "quran_filter_all"),
                        Triple(1, "مكية (٨٦)", "quran_filter_meccan"),
                        Triple(2, "مدنية (٢٨)", "quran_filter_medinan")
                    )
                    filters.forEach { (idx, label, tag) ->
                        RaqeemBlurChip(
                            selected = revelationFilter == idx,
                            onClick = { revelationFilter = idx },
                            modifier = Modifier.testTag(tag)
                        ) {
                            Text(label)
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .testTag("quran_surahs_list"),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (searchQuery.trim().length >= 2) {
                        item(key = "ayah_search_header", contentType = "search_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isSearchingAyahs) {
                                        "جاري البحث في ٦٢٣٦ آية بدون إنترنت..."
                                    } else {
                                        "نتائج البحث في الآيات (${toArabicDigits(ayahSearchHits.size)})"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (ayahSearchHits.isNotEmpty()) {
                                    Text(
                                        text = "اضغط لفتح صفحة المصحف",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        items(
                            items = ayahSearchHits,
                            key = { "hit_${it.surahNumber}_${it.numberInSurah}" },
                            contentType = { "ayah_search_hit" }
                        ) { hit ->
                            SoftNeumorphCard(
                                onClick = { onOpenMushaf(hit.page) },
                                cornerRadius = 18.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "سورة ${hit.surahNameAr} • الآية ${toArabicDigits(hit.numberInSurah)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                        ) {
                                            Text(
                                                text = "ص ${toArabicDigits(hit.page)} • ج ${toArabicDigits(hit.juz)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    val highlightBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    val highlightFg = MaterialTheme.colorScheme.primary
                                    val highlightedText = remember(hit.textAr, searchQuery, highlightBg, highlightFg) {
                                        highlightArabicSearchMatch(
                                            text = hit.textAr,
                                            query = searchQuery.trim(),
                                            highlightBg = highlightBg,
                                            highlightFg = highlightFg
                                        )
                                    }
                                    Text(
                                        text = highlightedText,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 19.sp,
                                            lineHeight = 32.sp
                                        ),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (filteredSurahs.isNotEmpty()) {
                            item(key = "surah_search_header", contentType = "search_header") {
                                Text(
                                    text = "السور المطابقة (${toArabicDigits(filteredSurahs.size)})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }

                    items(filteredSurahs, key = { it.number }, contentType = { "surah_row" }) { surah ->
                        SurahRowCard(
                            surah = surah,
                            isSelected = activeSurahNumber == surah.number,
                            onClick = { onSelectSurah(surah.number) }
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items((1..30).toList(), key = { it }, contentType = { "juz_row" }) { juz ->
                        val firstSurahInJuz = remember(juz) {
                            QuranCatalog.allSurahs.firstOrNull { it.startJuz >= juz }
                                ?: QuranCatalog.allSurahs.last()
                        }
                        SoftNeumorphCard(
                            onClick = { onSelectSurah(firstSurahInJuz.number) },
                            cornerRadius = 20.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(contentAlignment = Alignment.Center) {
                                        RubElHizbEmblem(color = MaterialTheme.colorScheme.secondary, size = 40.dp)
                                        Text(
                                            text = toArabicDigits(juz),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "الجزء ${toArabicDigits(juz)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "يبدأ من سورة ${firstSurahInJuz.nameAr} • صفحة ${toArabicDigits(firstSurahInJuz.startPage)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = {
                                            scope.launch {
                                                val p = OfflineQuranStore.firstPageForJuz(context, juz)
                                                onOpenMushaf(p)
                                            }
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = "المصحف",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = "السور",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .testTag("quran_radio_list"),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        SoftNeumorphCard(
                            cornerRadius = 20.dp,
                            surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Radio,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "إذاعات القرآن الكريم المباشرة",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "بث صوتي حيّ مجاني ومفتوح المصدر يعمل في الخلفية",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    items(OpenQuranRadioCatalog.stations, key = { it.id }, contentType = { "radio_row" }) { station ->
                        val isPlaying = audioState.activeKey == station.id &&
                            (audioState.isPlaying || audioState.isBuffering)
                        SoftNeumorphCard(
                            onClick = { onPlayRadio(station.id, station.streamUrl, station.titleAr) },
                            cornerRadius = 20.dp,
                            accentRim = if (isPlaying) MaterialTheme.colorScheme.primary else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_radio_${station.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isPlaying) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = if (isPlaying) "إيقاف الإذاعة" else "تشغيل الإذاعة",
                                            tint = if (isPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = station.titleAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isPlaying && audioState.isBuffering) "جارٍ الاتصال بالبث المباشر..." else station.subtitleAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (isPlaying) {
                                    FluidWaveformBars(
                                        isPlaying = audioState.isPlaying,
                                        barColor = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                if (bookmarks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .softNeumorphCircle(
                                        fillColor = MaterialTheme.colorScheme.surface,
                                        isDark = isDark,
                                        accentRim = MaterialTheme.colorScheme.secondary,
                                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Text(
                                text = "لا توجد علامات مرجعية محفوظة بعد",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "اضغط على أيقونة الحفظ بجانب أي آية أثناء القراءة للرجوع إليها سريعاً.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 700.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarks, key = { it.id }, contentType = { "bookmark_row" }) { bm ->
                            SoftNeumorphCard(
                                onClick = { onSelectSurah(bm.surahNumber) },
                                cornerRadius = 20.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "سورة ${bm.surahNameAr} • الآية ${toArabicDigits(bm.ayahNumber)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = bm.ayahPreview,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AmiriFontFamily),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "حذف العلامة",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahMeta,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    SoftNeumorphCard(
        onClick = onClick,
        cornerRadius = 20.dp,
        surfaceColor = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        accentRim = if (isSelected) MaterialTheme.colorScheme.primary else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_item_${surah.number}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    RubElHizbEmblem(
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        size = 40.dp
                    )
                    Text(
                        text = toArabicDigits(surah.number),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "سورة ${surah.nameAr}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (surah.isMeccan) "مكية" else "مدنية",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "• ${toArabicDigits(surah.ayahCount)} آية • الجزء ${toArabicDigits(surah.startJuz)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)
            ) {
                Text(
                    text = "ص ${toArabicDigits(surah.startPage)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private fun highlightArabicSearchMatch(
    text: String,
    query: String,
    highlightBg: Color,
    highlightFg: Color
): AnnotatedString {
    val normQuery = OfflineQuranStore.normalizeArabicForSearch(query)
    if (normQuery.isBlank() || text.isEmpty()) return AnnotatedString(text)

    // Map each normalized character back to its original character span in `text`
    val normBuilder = StringBuilder(text.length)
    val origStartIndices = IntArray(text.length)
    var normLen = 0
    for (i in text.indices) {
        val normChar = OfflineQuranStore.normalizeArabicForSearch(text[i].toString())
        if (normChar.isNotEmpty()) {
            for (c in normChar) {
                if (normLen < origStartIndices.size) {
                    origStartIndices[normLen] = i
                }
                normBuilder.append(c)
                normLen++
            }
        }
    }
    val normText = normBuilder.toString()
    if (normText.isEmpty()) return AnnotatedString(text)

    val ranges = mutableListOf<IntRange>()
    var searchFrom = 0
    while (searchFrom < normText.length) {
        val matchIdx = normText.indexOf(normQuery, startIndex = searchFrom)
        if (matchIdx < 0) break
        val matchEndNorm = matchIdx + normQuery.length - 1
        if (matchIdx < normLen && matchEndNorm < normLen) {
            val origStart = origStartIndices[matchIdx]
            var origEnd = origStartIndices[matchEndNorm] + 1
            // Extend through any trailing Arabic combining marks/diacritics attached to the final letter
            while (origEnd < text.length && OfflineQuranStore.normalizeArabicForSearch(text[origEnd].toString()).isEmpty()) {
                val ch = text[origEnd]
                if (ch.isWhitespace()) break
                origEnd++
            }
            ranges.add(origStart until origEnd)
        }
        searchFrom = matchIdx + normQuery.length
    }

    if (ranges.isEmpty()) return AnnotatedString(text)

    return buildAnnotatedString {
        var cursor = 0
        for (range in ranges) {
            val start = range.first.coerceIn(cursor, text.length)
            val end = (range.last + 1).coerceIn(start, text.length)
            if (start > cursor) {
                append(text.substring(cursor, start))
            }
            withStyle(
                SpanStyle(
                    background = highlightBg,
                    color = highlightFg,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(text.substring(start, end))
            }
            cursor = end
        }
        if (cursor < text.length) {
            append(text.substring(cursor))
        }
    }
}

