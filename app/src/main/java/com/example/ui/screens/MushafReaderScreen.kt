package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import androidx.compose.material3.Slider
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OfflineQuranAyah
import com.example.data.local.OfflineQuranStore
import com.example.data.seed.QuranCatalog
import com.example.domain.QuranReciter
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.service.ExportUtils
import com.example.ui.components.IlluminatedSurahBanner
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class MushafPaperTheme(
    val labelAr: String,
    val pageBg: Color,
    val frameBg: Color,
    val ink: Color,
    val accent: Color
) {
    MADINAH_PARCHMENT(
        labelAr = "ورق المدينة",
        pageBg = Color(0xFFF6EDD9),
        frameBg = Color(0xFFFCF7EB),
        ink = Color(0xFF1E160B),
        accent = Color(0xFF8C6220)
    ),
    PEARL_EMERALD(
        labelAr = "أبيض زمردي",
        pageBg = Color(0xFFF2F6F4),
        frameBg = Color(0xFFFFFFFF),
        ink = Color(0xFF10201C),
        accent = EmeraldPrimary
    ),
    NIGHT_SANCTUARY(
        labelAr = "ليلي هادئ",
        pageBg = Color(0xFF071311),
        frameBg = Color(0xFF0D201C),
        ink = Color(0xFFF2ECE0),
        accent = GoldLight
    ),
    AMOLED_OBSIDIAN(
        labelAr = "AMOLED",
        pageBg = Color(0xFF000000),
        frameBg = Color(0xFF090D0C),
        ink = Color(0xFFF5EFE4),
        accent = GoldLight
    )
}

/**
 * 604-Page Madinah Mushaf Reader:
 * - Authentic RTL HorizontalPager across all 604 Madinah Mushaf pages (100% offline)
 * - True Two-Page Open-Mushaf Spread on landscape tablets (>= 880dp) with 1-tap single/dual toggle
 * - Inline Illuminated Surah Banners + Basmalah whenever a Surah begins on a page
 * - Interactive tap-on-any-Ayah for instant offline Al-Muyassar Tafsir, audio playback, bookmark, copy, & PNG card share
 * - Smooth 1..604 page scrubber + quick Surah / Juz jump picker + 4 reading paper themes (incl. AMOLED)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafReaderScreen(
    initialPage: Int,
    fontSizeSp: Float,
    selectedReciter: QuranReciter,
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
    onOpenSurahListMode: (Int) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onBookmarkAyah: (Int, Int, String) -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onPlayAudio: (String, String, String, (() -> Unit)?) -> Unit,
    onTogglePauseResume: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val metrics = com.example.ui.components.LocalAdaptiveMetrics.current
    val canUseTwoPageSpread = metrics.maxWidth >= 880.dp
    var preferTwoPageSpread by remember { mutableStateOf(true) }
    val isTwoPageSpread = canUseTwoPageSpread && preferTwoPageSpread

    var trackedPageNumber by remember {
        mutableStateOf(initialPage.coerceIn(1, OfflineQuranStore.TOTAL_MUSHAF_PAGES))
    }

    val singlePagerState = rememberPagerState(
        initialPage = (trackedPageNumber - 1).coerceIn(0, OfflineQuranStore.TOTAL_MUSHAF_PAGES - 1),
        pageCount = { OfflineQuranStore.TOTAL_MUSHAF_PAGES }
    )
    val spreadPagerState = rememberPagerState(
        initialPage = ((trackedPageNumber - 1) / 2).coerceIn(0, (OfflineQuranStore.TOTAL_MUSHAF_PAGES / 2) - 1),
        pageCount = { OfflineQuranStore.TOTAL_MUSHAF_PAGES / 2 }
    )

    // Keep Single-Page and Two-Page Open-Mushaf pagers seamlessly synced on toggle or rotation
    LaunchedEffect(isTwoPageSpread) {
        if (isTwoPageSpread) {
            val targetSpread = ((trackedPageNumber - 1) / 2).coerceIn(0, (OfflineQuranStore.TOTAL_MUSHAF_PAGES / 2) - 1)
            if (spreadPagerState.currentPage != targetSpread) {
                spreadPagerState.scrollToPage(targetSpread)
            }
        } else {
            val targetSingle = (trackedPageNumber - 1).coerceIn(0, OfflineQuranStore.TOTAL_MUSHAF_PAGES - 1)
            if (singlePagerState.currentPage != targetSingle) {
                singlePagerState.scrollToPage(targetSingle)
            }
        }
    }

    fun jumpToMushafPage(targetPageNumber: Int, animate: Boolean = false) {
        val safePage = targetPageNumber.coerceIn(1, OfflineQuranStore.TOTAL_MUSHAF_PAGES)
        trackedPageNumber = safePage
        scope.launch {
            if (isTwoPageSpread) {
                val targetSpread = ((safePage - 1) / 2).coerceIn(0, (OfflineQuranStore.TOTAL_MUSHAF_PAGES / 2) - 1)
                if (animate) spreadPagerState.animateScrollToPage(targetSpread)
                else spreadPagerState.scrollToPage(targetSpread)
            } else {
                val targetIdx = (safePage - 1).coerceIn(0, OfflineQuranStore.TOTAL_MUSHAF_PAGES - 1)
                if (animate) singlePagerState.animateScrollToPage(targetIdx)
                else singlePagerState.scrollToPage(targetIdx)
            }
        }
    }

    var paperTheme by remember { mutableStateOf(MushafPaperTheme.MADINAH_PARCHMENT) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var selectedAyahForSheet by remember { mutableStateOf<OfflineQuranAyah?>(null) }

    val isReady by produceState(initialValue = false, context) {
        value = OfflineQuranStore.ensureQuranLoaded(context)
    }

    val currentPageNumber = if (isTwoPageSpread) {
        (spreadPagerState.currentPage * 2 + 1).coerceIn(1, OfflineQuranStore.TOTAL_MUSHAF_PAGES)
    } else {
        (singlePagerState.currentPage + 1).coerceIn(1, OfflineQuranStore.TOTAL_MUSHAF_PAGES)
    }
    LaunchedEffect(currentPageNumber) {
        trackedPageNumber = currentPageNumber
    }
    var scrubberPage by remember(currentPageNumber) { mutableFloatStateOf(currentPageNumber.toFloat()) }

    val currentPageAyahs by produceState(
        initialValue = emptyList<OfflineQuranAyah>(),
        isReady,
        currentPageNumber
    ) {
        if (isReady) {
            value = OfflineQuranStore.getPageAyahs(context, currentPageNumber)
        }
    }

    // Persist last-read Surah & Ayah whenever user settles on a Mushaf page or spread
    LaunchedEffect(isTwoPageSpread, singlePagerState, spreadPagerState, isReady) {
        if (!isReady) return@LaunchedEffect
        snapshotFlow {
            if (isTwoPageSpread) spreadPagerState.settledPage * 2 + 1
            else singlePagerState.settledPage + 1
        }
            .distinctUntilChanged()
            .collect { pageNum ->
                val pageAyahs = OfflineQuranStore.getPageAyahs(context, pageNum)
                val first = pageAyahs.firstOrNull()
                if (first != null) {
                    onSaveLastRead(first.surahNumber, first.numberInSurah)
                }
            }
    }

    val primarySurahOnPage = remember(currentPageAyahs) {
        val sNum = currentPageAyahs.firstOrNull()?.surahNumber ?: 1
        QuranCatalog.surahByNumber(sNum)
    }
    val currentJuz = currentPageAyahs.firstOrNull()?.juz ?: 1
    val currentHizb = ((currentPageAyahs.firstOrNull()?.hizbQuarter ?: 1) + 3) / 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paperTheme.pageBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("mushaf_reader_screen")
    ) {
        // Compact Mushaf Top Chrome
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("mushaf_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = paperTheme.ink
                    )
                }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showJumpDialog = true }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "سورة ${primarySurahOnPage.nameAr}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
                        fontWeight = FontWeight.Bold,
                        color = paperTheme.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val pageSummary = if (isTwoPageSpread) {
                        val rightPg = currentPageNumber
                        val leftPg = (currentPageNumber + 1).coerceAtMost(OfflineQuranStore.TOTAL_MUSHAF_PAGES)
                        "الجزء ${toArabicDigits(currentJuz)} • صفحتان ${toArabicDigits(rightPg)}–${toArabicDigits(leftPg)}"
                    } else {
                        "الجزء ${toArabicDigits(currentJuz)} • الحزب ${toArabicDigits(currentHizb)} • ص ${toArabicDigits(currentPageNumber)}"
                    }
                    Text(
                        text = pageSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = paperTheme.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (canUseTwoPageSpread) {
                    Surface(
                        onClick = { preferTwoPageSpread = !preferTwoPageSpread },
                        shape = CircleShape,
                        color = if (isTwoPageSpread) paperTheme.accent.copy(alpha = 0.22f) else paperTheme.frameBg,
                        modifier = Modifier.testTag("mushaf_two_page_toggle_btn")
                    ) {
                        Text(
                            text = if (isTwoPageSpread) "صفحتان ✓" else "صفحة واحدة",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = paperTheme.accent,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { onOpenSurahListMode(primarySurahOnPage.number) },
                    modifier = Modifier.testTag("mushaf_switch_to_list_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ListAlt,
                        contentDescription = "عرض الآيات والتفسير",
                        tint = paperTheme.accent
                    )
                }
                IconButton(
                    onClick = { showJumpDialog = true },
                    modifier = Modifier.testTag("mushaf_jump_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "انتقال سريع",
                        tint = paperTheme.accent
                    )
                }
                IconButton(
                    onClick = { showAppearanceSheet = true },
                    modifier = Modifier.testTag("mushaf_appearance_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FormatSize,
                        contentDescription = "الخط والورق",
                        tint = paperTheme.accent
                    )
                }
            }
        }

        // Main 604-Page Horizontal Pager (Single Page on Phones, Open-Mushaf Two-Page Spread on Tablets!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (!isReady) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = paperTheme.accent)
                    Text(
                        text = "جاري تجهيز المصحف الشريف (٦٠٤ صفحات)...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = paperTheme.ink
                    )
                }
            } else if (isTwoPageSpread) {
                HorizontalPager(
                    state = spreadPagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("mushaf_two_page_pager")
                ) { spreadIdx ->
                    val rightPageNum = (spreadIdx * 2 + 1).coerceIn(1, OfflineQuranStore.TOTAL_MUSHAF_PAGES)
                    val leftPageNum = (spreadIdx * 2 + 2).coerceIn(1, OfflineQuranStore.TOTAL_MUSHAF_PAGES)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1360.dp)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // In RTL LayoutDirection, first child is on the RIGHT (odd page) and second on the LEFT (even page)!
                        Box(modifier = Modifier.weight(1f)) {
                            MushafSinglePage(
                                pageNumber = rightPageNum,
                                paperTheme = paperTheme,
                                fontSizeSp = fontSizeSp,
                                activeAudioKey = audioState.activeKey,
                                onTapAyah = { ayah -> selectedAyahForSheet = ayah }
                            )
                        }
                        // Subtle open-book center spine shadow
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxSize(0.92f)
                                .clip(CircleShape)
                                .background(
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        listOf(
                                            Color.Transparent,
                                            paperTheme.accent.copy(alpha = 0.22f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            MushafSinglePage(
                                pageNumber = leftPageNum,
                                paperTheme = paperTheme,
                                fontSizeSp = fontSizeSp,
                                activeAudioKey = audioState.activeKey,
                                onTapAyah = { ayah -> selectedAyahForSheet = ayah }
                            )
                        }
                    }
                }
            } else {
                HorizontalPager(
                    state = singlePagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { pageIdx ->
                    val pageNum = pageIdx + 1
                    MushafSinglePage(
                        pageNumber = pageNum,
                        paperTheme = paperTheme,
                        fontSizeSp = fontSizeSp,
                        activeAudioKey = audioState.activeKey,
                        onTapAyah = { ayah -> selectedAyahForSheet = ayah }
                    )
                }
            }
        }

        // Bottom 1..604 Page Scrubber Chrome (supports both Single-Page and Two-Page Spread seamlessly!)
        Surface(
            color = paperTheme.frameBg,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val canGoPrev = if (isTwoPageSpread) spreadPagerState.currentPage > 0 else singlePagerState.currentPage > 0
                val canGoNext = if (isTwoPageSpread) {
                    spreadPagerState.currentPage < (OfflineQuranStore.TOTAL_MUSHAF_PAGES / 2) - 1
                } else {
                    singlePagerState.currentPage < OfflineQuranStore.TOTAL_MUSHAF_PAGES - 1
                }

                IconButton(
                    onClick = {
                        val step = if (isTwoPageSpread) 2 else 1
                        jumpToMushafPage(currentPageNumber - step, animate = true)
                    },
                    enabled = canGoPrev
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "الصفحة السابقة",
                        tint = paperTheme.accent
                    )
                }

                Slider(
                    value = scrubberPage,
                    onValueChange = { scrubberPage = it },
                    onValueChangeFinished = {
                        jumpToMushafPage(scrubberPage.roundToInt(), animate = false)
                    },
                    valueRange = 1f..OfflineQuranStore.TOTAL_MUSHAF_PAGES.toFloat(),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${toArabicDigits(scrubberPage.roundToInt())} / ٦٠٤",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = paperTheme.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showJumpDialog = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )

                IconButton(
                    onClick = {
                        val step = if (isTwoPageSpread) 2 else 1
                        jumpToMushafPage(currentPageNumber + step, animate = true)
                    },
                    enabled = canGoNext
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChevronLeft,
                        contentDescription = "الصفحة التالية",
                        tint = paperTheme.accent
                    )
                }
            }
        }
    }

    // Interactive Ayah Bottom Sheet (Offline Tafsir + Audio + Bookmark + Copy + Card Share)
    selectedAyahForSheet?.let { ayah ->
        val surahMeta = remember(ayah.surahNumber) { QuranCatalog.surahByNumber(ayah.surahNumber) }
        val tafsirText by produceState(initialValue = "جاري تحميل التفسير الميسّر...", ayah) {
            value = OfflineQuranStore.getTafsir(context, ayah.surahNumber, ayah.numberInSurah)
        }
        val ayahAudioKey = "ayah_${ayah.surahNumber}_${ayah.numberInSurah}"
        val isPlayingThis = audioState.activeKey == ayahAudioKey && audioState.isPlaying
        val isActiveThis = audioState.activeKey == ayahAudioKey && audioState.isActive

        ModalBottomSheet(
            onDismissRequest = { selectedAyahForSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "سورة ${surahMeta.nameAr} — الآية ${toArabicDigits(ayah.numberInSurah)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "صفحة ${toArabicDigits(ayah.page)} • الجزء ${toArabicDigits(ayah.juz)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "بدون إنترنت ✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${ayah.textAr} ۝${toArabicDigits(ayah.numberInSurah)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 38.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Text(
                    text = "التفسير الميسّر",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tafsirText,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isActiveThis) {
                                onTogglePauseResume()
                            } else {
                                onSaveLastRead(ayah.surahNumber, ayah.numberInSurah)
                                onPlayAudio(
                                    ayahAudioKey,
                                    selectedReciter.everyAyahUrl(ayah.surahNumber, ayah.numberInSurah),
                                    "سورة ${surahMeta.nameAr} • الآية ${toArabicDigits(ayah.numberInSurah)}",
                                    null
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isPlayingThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPlayingThis) "إيقاف مؤقت" else "استماع")
                    }

                    OutlinedButton(
                        onClick = {
                            onBookmarkAyah(ayah.surahNumber, ayah.numberInSurah, ayah.textAr)
                            onSaveLastRead(ayah.surahNumber, ayah.numberInSurah)
                            Toast.makeText(context, "تم حفظ العلامة المرجعية", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("علامة")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(
                                ClipData.newPlainText(
                                    "آية كريمة",
                                    "﴿${ayah.textAr}﴾ [سورة ${surahMeta.nameAr}: ${ayah.numberInSurah}]"
                                )
                            )
                            Toast.makeText(context, "تم نسخ الآية", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("نسخ")
                    }

                    OutlinedButton(
                        onClick = {
                            ExportUtils.shareAyahAsImageCard(
                                context = context,
                                surahNameAr = surahMeta.nameAr,
                                ayahNumber = ayah.numberInSurah,
                                ayahText = ayah.textAr
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("بطاقة آية")
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    // Appearance Sheet (Font Size + Paper Theme)
    if (showAppearanceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAppearanceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "مظهر المصحف وحجم الخط",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MushafPaperTheme.entries.forEach { mode ->
                        val selected = mode == paperTheme
                        Surface(
                            onClick = { paperTheme = mode },
                            shape = RoundedCornerShape(14.dp),
                            color = mode.frameBg,
                            modifier = Modifier
                                .weight(1f)
                        ) {
                            Text(
                                text = mode.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = mode.ink,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "حجم الخط: ${toArabicDigits(fontSizeSp.roundToInt())}",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = fontSizeSp.coerceIn(18f, 36f),
                    onValueChange = { onFontSizeChange(it) },
                    valueRange = 18f..36f
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // Quick Jump Dialog (Surah or Juz)
    if (showJumpDialog) {
        var jumpMode by remember { mutableStateOf(0) } // 0 = Surah, 1 = Juz
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الانتقال السريع",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { jumpMode = 0 }) {
                            Text("السور", fontWeight = if (jumpMode == 0) FontWeight.Bold else FontWeight.Normal)
                        }
                        TextButton(onClick = { jumpMode = 1 }) {
                            Text("الأجزاء", fontWeight = if (jumpMode == 1) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((metrics.maxHeight * 0.45f).coerceIn(180.dp, 380.dp)),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (jumpMode == 0) {
                        items(QuranCatalog.allSurahs, key = { it.number }, contentType = { "jump_surah" }) { surah ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        showJumpDialog = false
                                        scope.launch {
                                            val targetPage = OfflineQuranStore.pageForSurahAyah(context, surah.number, 1)
                                            jumpToMushafPage(targetPage, animate = false)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${toArabicDigits(surah.number)}. سورة ${surah.nameAr}",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = AmiriFontFamily),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ص ${toArabicDigits(surah.startPage)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    } else {
                        items((1..30).toList(), key = { it }, contentType = { "jump_juz" }) { juz ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        showJumpDialog = false
                                        scope.launch {
                                            val targetPage = OfflineQuranStore.firstPageForJuz(context, juz)
                                            jumpToMushafPage(targetPage, animate = false)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الجزء ${toArabicDigits(juz)}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "انتقال",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Suppress("DEPRECATION")
@Composable
private fun MushafSinglePage(
    pageNumber: Int,
    paperTheme: MushafPaperTheme,
    fontSizeSp: Float,
    activeAudioKey: String?,
    onTapAyah: (OfflineQuranAyah) -> Unit
) {
    val context = LocalContext.current
    val ayahs by produceState(initialValue = emptyList<OfflineQuranAyah>(), pageNumber) {
        value = OfflineQuranStore.getPageAyahs(context, pageNumber)
    }

    // Group contiguous runs by surahNumber so inline Surah headers appear naturally on multi-Surah pages
    val surahSections = remember(ayahs) {
        val sections = ArrayList<Pair<Int, List<OfflineQuranAyah>>>()
        var currentSurah = -1
        var currentList = ArrayList<OfflineQuranAyah>()
        for (a in ayahs) {
            if (a.surahNumber != currentSurah) {
                if (currentList.isNotEmpty()) {
                    sections.add(currentSurah to currentList)
                }
                currentSurah = a.surahNumber
                currentList = ArrayList()
            }
            currentList.add(a)
        }
        if (currentList.isNotEmpty()) {
            sections.add(currentSurah to currentList)
        }
        sections
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(paperTheme.frameBg)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            surahSections.forEach { (surahNum, sectionAyahs) ->
                val startsSurah = sectionAyahs.firstOrNull()?.numberInSurah == 1
                if (startsSurah) {
                    val meta = remember(surahNum) { QuranCatalog.surahByNumber(surahNum) }
                    IlluminatedSurahBanner(
                        surahNameAr = meta.nameAr,
                        revelationTypeAr = if (meta.isMeccan) "مكية" else "مدنية",
                        ayahCount = meta.ayahCount,
                        juzNumber = meta.startJuz
                    )
                    if (surahNum != 1 && surahNum != 9) {
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = (fontSizeSp * 0.96f).sp
                            ),
                            color = paperTheme.accent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        )
                    }
                }

                val annotated = remember(sectionAyahs, activeAudioKey, paperTheme) {
                    buildAnnotatedString {
                        sectionAyahs.forEachIndexed { idx, ayah ->
                            val tagValue = idx.toString()
                            val isPlayingThis = activeAudioKey == "ayah_${ayah.surahNumber}_${ayah.numberInSurah}"
                            pushStringAnnotation(tag = "AYAH_IDX", annotation = tagValue)
                            if (isPlayingThis) {
                                withStyle(
                                    SpanStyle(
                                        background = EmeraldPrimary.copy(alpha = 0.22f),
                                        color = paperTheme.ink
                                    )
                                ) {
                                    append(ayah.textAr)
                                }
                            } else {
                                withStyle(SpanStyle(color = paperTheme.ink)) {
                                    append(ayah.textAr)
                                }
                            }
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    color = paperTheme.accent,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                if (ayah.isSajda) append("۩ ")
                                append("۝${toArabicDigits(ayah.numberInSurah)}")
                            }
                            pop()
                            if (idx < sectionAyahs.lastIndex) {
                                append("  ")
                            }
                        }
                    }
                }

                ClickableText(
                    text = annotated,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * 2.02f).sp,
                        textAlign = TextAlign.Justify,
                        color = paperTheme.ink
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { offset ->
                        val hit = annotated.getStringAnnotations(tag = "AYAH_IDX", start = offset, end = offset)
                            .firstOrNull()
                            ?.item
                            ?.toIntOrNull()
                        val ayah = hit?.let { sectionAyahs.getOrNull(it) }
                        if (ayah != null) {
                            onTapAyah(ayah)
                        }
                    }
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "— ${toArabicDigits(pageNumber)} —",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmiriFontFamily),
                color = paperTheme.accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "اضغط على أي آية لعرض التفسير الميسّر والاستماع والحفظ",
                style = MaterialTheme.typography.labelSmall,
                color = paperTheme.ink.copy(alpha = 0.52f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
