package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ViewAgenda
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.data.local.OfflineQuranStore
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.seed.QuranCatalog
import com.example.domain.AyahItem
import com.example.domain.QuranReciter
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.service.AudioRepeatMode
import com.example.service.ExportUtils
import com.example.ui.SurahContentState
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.IlluminatedSurahBanner
import com.example.ui.components.IsolatedSleepTimerChip
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.LocalUiSurfaceStyle
import kotlinx.coroutines.flow.StateFlow

private enum class QuranPaperMode(val labelAr: String) {
    THEME("أبيض زمردي"),
    SEPIA("ورقي دافئ"),
    NIGHT("ليلي هادئ"),
    AMOLED("AMOLED")
}

@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    surahState: SurahContentState,
    fontSizeSp: Float,
    selectedReciter: QuranReciter,
    audioState: AudioPlaybackState,
    sleepTimerRemainingFlow: StateFlow<Int>,
    bookmarkedAyahNumbers: Set<Int> = emptySet(),
    onLoadSurah: (Int, Boolean) -> Unit,
    onNavigateSurah: (Int) -> Unit,
    onOpenMushafPage: ((Int) -> Unit)? = null,
    onBack: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onBookmarkAyah: (Int, Int, String) -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onPlayAudio: (String, String, String, (() -> Unit)?) -> Unit,
    onTogglePauseResume: () -> Unit,
    onStopAudio: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onCycleSpeed: () -> Unit
) {
    BackHandler {
        onBack()
    }

    SurahReaderPane(
        surahNumber = surahNumber,
        surahState = surahState,
        fontSizeSp = fontSizeSp,
        selectedReciter = selectedReciter,
        audioState = audioState,
        sleepTimerRemainingFlow = sleepTimerRemainingFlow,
        bookmarkedAyahNumbers = bookmarkedAyahNumbers,
        showBackButton = true,
        onLoadSurah = onLoadSurah,
        onNavigateSurah = onNavigateSurah,
        onOpenMushafPage = onOpenMushafPage,
        onBack = onBack,
        onFontSizeChange = onFontSizeChange,
        onSelectReciter = onSelectReciter,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderPane(
    surahNumber: Int,
    surahState: SurahContentState,
    fontSizeSp: Float,
    selectedReciter: QuranReciter,
    audioState: AudioPlaybackState,
    sleepTimerRemainingFlow: StateFlow<Int>,
    showBackButton: Boolean,
    bookmarkedAyahNumbers: Set<Int> = emptySet(),
    onLoadSurah: (Int, Boolean) -> Unit,
    onNavigateSurah: (Int) -> Unit,
    onOpenMushafPage: ((Int) -> Unit)? = null,
    onBack: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onBookmarkAyah: (Int, Int, String) -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onPlayAudio: (String, String, String, (() -> Unit)?) -> Unit,
    onTogglePauseResume: () -> Unit,
    onStopAudio: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onCycleSpeed: () -> Unit
) {
    LaunchedEffect(surahNumber) {
        onLoadSurah(surahNumber, false)
    }

    val context = LocalContext.current
    val readerScope = rememberCoroutineScope()
    val surahMeta = remember(surahNumber) { QuranCatalog.surahByNumber(surahNumber) }
    val listState = rememberLazyListState()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val isFlat = LocalUiSurfaceStyle.current == UiSurfaceStyle.CRISP_FLAT

    var isMushafContinuous by remember { mutableStateOf(false) }
    var expandedTafsirAyah by remember { mutableStateOf<Int?>(null) }
    var selectedContinuousAyah by remember { mutableStateOf<AyahItem?>(null) }
    var showInSurahSearch by remember { mutableStateOf(false) }
    var inSurahQuery by remember(surahNumber) { mutableStateOf("") }
    var activeMatchCursor by remember(surahNumber) { mutableStateOf(0) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var paperMode by remember { mutableStateOf(QuranPaperMode.THEME) }

    val isDarkPaper = isDark || paperMode == QuranPaperMode.NIGHT || paperMode == QuranPaperMode.AMOLED
    val paperBg = when (paperMode) {
        QuranPaperMode.THEME -> Color.Transparent
        QuranPaperMode.SEPIA -> Color(0xFFF3E7CE)
        QuranPaperMode.NIGHT -> Color(0xFF071614)
        QuranPaperMode.AMOLED -> Color(0xFF000000)
    }
    val cardBg = when (paperMode) {
        QuranPaperMode.THEME -> MaterialTheme.colorScheme.surface
        QuranPaperMode.SEPIA -> Color(0xFFFAF1DC)
        QuranPaperMode.NIGHT -> Color(0xFF0F2420)
        QuranPaperMode.AMOLED -> Color(0xFF0B0F0E)
    }
    val primaryInk = when (paperMode) {
        QuranPaperMode.THEME -> MaterialTheme.colorScheme.onSurface
        QuranPaperMode.SEPIA -> Color(0xFF231A0C)
        QuranPaperMode.NIGHT, QuranPaperMode.AMOLED -> Color(0xFFF5EFE4)
    }

    val ayahsList = (surahState as? SurahContentState.Success)?.ayahs.orEmpty()
    val headerItemCount = if (surahNumber != 1 && surahNumber != 9) 2 else 1

    // In-Surah diacritic-insensitive search + numeric Ayah jump parser
    val jumpAyahNumber = remember(inSurahQuery, ayahsList.size) {
        val ascii = inSurahQuery.trim().map { ch ->
            when (ch) {
                in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
                else -> ch
            }
        }.joinToString("")
        ascii.toIntOrNull()?.takeIf { it in 1..ayahsList.size }
    }

    val matchingAyahNumbers = remember(inSurahQuery, ayahsList) {
        val normalized = OfflineQuranStore.normalizeArabicForSearch(inSurahQuery)
        if (normalized.length < 2) {
            emptyList()
        } else {
            ayahsList.filter { ayah ->
                OfflineQuranStore.normalizeArabicForSearch(ayah.textAr).contains(normalized) ||
                    OfflineQuranStore.normalizeArabicForSearch(ayah.tafsirAr).contains(normalized)
            }.map { it.numberInSurah }
        }
    }

    fun jumpToAyahNumber(ayahNum: Int, openTafsir: Boolean = true) {
        val safeAyah = ayahNum.coerceIn(1, ayahsList.size.coerceAtLeast(1))
        if (isMushafContinuous) {
            selectedContinuousAyah = ayahsList.getOrNull(safeAyah - 1)
        } else {
            if (openTafsir) expandedTafsirAyah = safeAyah
            readerScope.launch {
                listState.animateScrollToItem((headerItemCount + safeAyah - 1).coerceAtLeast(0))
            }
        }
    }

    // Extract currently playing ayah index for this surah
    val activeAyahIndex = remember(audioState.activeKey, surahNumber, ayahsList) {
        val key = audioState.activeKey ?: return@remember -1
        val prefix = "ayah_${surahNumber}_"
        if (!key.startsWith(prefix)) return@remember -1
        val ayahNum = key.removePrefix(prefix).toIntOrNull() ?: return@remember -1
        ayahsList.indexOfFirst { it.numberInSurah == ayahNum }
    }

    fun playFromIndex(ayahs: List<AyahItem>, index: Int) {
        val item = ayahs.getOrNull(index) ?: return
        val url = item.audioUrl
        if (url == null) {
            Toast.makeText(context, "التلاوة الصوتية تحتاج إلى اتصال بالإنترنت", Toast.LENGTH_SHORT).show()
            return
        }
        onSaveLastRead(surahNumber, item.numberInSurah)
        onPlayAudio(
            "ayah_${surahNumber}_${item.numberInSurah}",
            url,
            "سورة ${surahMeta.nameAr} • الآية ${toArabicDigits(item.numberInSurah)}"
        ) {
            if (index + 1 < ayahs.size) {
                playFromIndex(ayahs, index + 1)
            }
        }
    }

    // Exact auto-scroll sync to the active Ayah (accounting for Banner + Basmala header offset)
    LaunchedEffect(audioState.activeKey, isMushafContinuous) {
        val key = audioState.activeKey ?: return@LaunchedEffect
        val prefix = "ayah_${surahNumber}_"
        if (key.startsWith(prefix)) {
            val ayahNum = key.removePrefix(prefix).toIntOrNull()
            if (ayahNum != null && !isMushafContinuous) {
                listState.animateScrollToItem((headerItemCount + ayahNum - 1).coerceAtLeast(0))
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "سورة ${surahMeta.nameAr}",
                subtitle = "${if (surahMeta.isMeccan) "مكية" else "مدنية"} • ${toArabicDigits(surahMeta.ayahCount)} آية • الجزء ${toArabicDigits(surahMeta.startJuz)}",
                onBack = onBack,
                showBackButton = showBackButton,
                actions = {
                    IconButton(
                        onClick = {
                            showInSurahSearch = !showInSurahSearch
                            if (!showInSurahSearch) {
                                inSurahQuery = ""
                                activeMatchCursor = 0
                            }
                        },
                        modifier = Modifier.testTag("quran_surah_search_button")
                    ) {
                        Icon(
                            imageVector = if (showInSurahSearch) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = "بحث أو انتقال سريع لآية"
                        )
                    }
                    IconButton(
                        onClick = { showAppearanceSheet = true },
                        modifier = Modifier.testTag("quran_font_button")
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = "إعدادات المظهر وحجم الخط")
                    }
                    IconButton(
                        onClick = { showReciterSheet = true },
                        modifier = Modifier.testTag("quran_reciter_button")
                    ) {
                        Icon(Icons.Filled.RecordVoiceOver, contentDescription = "اختيار القارئ")
                    }
                }
            )
        },
        bottomBar = {
            if (surahState is SurahContentState.Success && ayahsList.isNotEmpty()) {
                val isSurahActive = activeAyahIndex >= 0 && audioState.isActive
                MushafAudioStudioDock(
                    surahNameAr = surahMeta.nameAr,
                    selectedReciter = selectedReciter,
                    audioState = audioState,
                    isSurahActive = isSurahActive,
                    activeAyahNumber = ayahsList.getOrNull(activeAyahIndex)?.numberInSurah,
                    sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                    onPlayOrPause = {
                        if (isSurahActive) {
                            onTogglePauseResume()
                        } else {
                            val startIdx = expandedTafsirAyah?.let { (it - 1).coerceIn(0, ayahsList.lastIndex) } ?: 0
                            playFromIndex(ayahsList, startIdx)
                        }
                    },
                    onStop = onStopAudio,
                    onPrevAyah = {
                        val targetIdx = if (activeAyahIndex > 0) activeAyahIndex - 1 else 0
                        playFromIndex(ayahsList, targetIdx)
                    },
                    onNextAyah = {
                        val targetIdx = if (activeAyahIndex >= 0 && activeAyahIndex + 1 < ayahsList.size) {
                            activeAyahIndex + 1
                        } else {
                            0
                        }
                        playFromIndex(ayahsList, targetIdx)
                    },
                    onCycleRepeat = onCycleRepeat,
                    onOpenSleepTimer = { showSleepTimerSheet = true },
                    onCycleSpeed = onCycleSpeed,
                    onOpenReciter = { showReciterSheet = true }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(paperBg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact Mode Switcher Bar
            val wellColor = if (isDarkPaper) Color(0xFF0D201C) else Color(0xFFEAF0ED)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .softNeumorphInset(
                            cornerRadius = 16.dp,
                            wellColor = wellColor,
                            isDark = isDarkPaper,
                            style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                        )
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModeSwitchPill(
                        label = "آيات وتفسير",
                        icon = Icons.Filled.ViewAgenda,
                        selected = !isMushafContinuous,
                        isDark = isDarkPaper,
                        isFlat = isFlat,
                        testTagName = "mode_verse_tafsir",
                        onClick = { isMushafContinuous = false },
                        modifier = Modifier.weight(1f)
                    )
                    ModeSwitchPill(
                        label = "وضع المصحف",
                        icon = Icons.Filled.MenuBook,
                        selected = isMushafContinuous,
                        isDark = isDarkPaper,
                        isFlat = isFlat,
                        testTagName = "mode_mushaf_flow",
                        onClick = { isMushafContinuous = true },
                        modifier = Modifier.weight(1f)
                    )
                    if (onOpenMushafPage != null) {
                        ModeSwitchPill(
                            label = "٦٠٤ ص",
                            icon = Icons.Filled.MenuBook,
                            selected = false,
                            isDark = isDarkPaper,
                            isFlat = isFlat,
                            testTagName = "mode_mushaf_604_pages",
                            onClick = {
                                readerScope.launch {
                                    val targetPage = OfflineQuranStore.pageForSurahAyah(context, surahNumber, 1)
                                    onOpenMushafPage(targetPage)
                                }
                            },
                            modifier = Modifier.weight(0.85f)
                        )
                    }
                }
            }

            // Toggleable In-Surah Fast Search & Ayah Jump Bar
            AnimatedVisibility(visible = showInSurahSearch) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inSurahQuery,
                        onValueChange = {
                            inSurahQuery = it
                            activeMatchCursor = 0
                        },
                        placeholder = { Text("ابحث في السورة أو التفسير أو اكتب رقم آية...") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        trailingIcon = {
                            if (inSurahQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    inSurahQuery = ""
                                    activeMatchCursor = 0
                                }) {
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
                                cornerRadius = 24.dp,
                                wellColor = wellColor,
                                isDark = isDarkPaper,
                                style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                            )
                            .testTag("quran_surah_search_input")
                    )

                    if (jumpAyahNumber != null || matchingAyahNumbers.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (jumpAyahNumber != null) {
                                Surface(
                                    onClick = { jumpToAyahNumber(jumpAyahNumber, openTafsir = true) },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("quran_jump_ayah_chip")
                                ) {
                                    Text(
                                        text = "انتقل إلى الآية ${toArabicDigits(jumpAyahNumber)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            } else {
                                val currentNum = matchingAyahNumbers.getOrNull(activeMatchCursor) ?: matchingAyahNumbers.first()
                                Text(
                                    text = "${toArabicDigits(matchingAyahNumbers.size)} نتيجة • الآية ${toArabicDigits(currentNum)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (matchingAyahNumbers.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val next = if (activeMatchCursor > 0) activeMatchCursor - 1 else matchingAyahNumbers.lastIndex
                                            activeMatchCursor = next
                                            jumpToAyahNumber(matchingAyahNumbers[next], openTafsir = false)
                                        },
                                        modifier = Modifier.testTag("quran_search_prev_match")
                                    ) {
                                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "النتيجة السابقة")
                                    }
                                    IconButton(
                                        onClick = {
                                            val next = (activeMatchCursor + 1) % matchingAyahNumbers.size
                                            activeMatchCursor = next
                                            jumpToAyahNumber(matchingAyahNumbers[next], openTafsir = false)
                                        },
                                        modifier = Modifier.testTag("quran_search_next_match")
                                    ) {
                                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "النتيجة التالية")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            when (surahState) {
                is SurahContentState.Idle,
                is SurahContentState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                "جاري تحميل سورة ${surahMeta.nameAr} والتفسير...",
                                color = primaryInk
                            )
                        }
                    }
                }

                is SurahContentState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = surahState.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = primaryInk,
                                textAlign = TextAlign.Center
                            )
                            Button(onClick = { onLoadSurah(surahNumber, true) }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("إعادة المحاولة")
                            }
                        }
                    }
                }

                is SurahContentState.Success -> {
                    val ayahs = surahState.ayahs
                    val matchSet = remember(matchingAyahNumbers) { matchingAyahNumbers.toSet() }
                    if (isMushafContinuous) {
                        val activeAyahItem = ayahs.getOrNull(activeAyahIndex)?.takeIf { audioState.isActive }
                        val activeHighlightBg = MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkPaper) 0.34f else 0.18f)
                        val searchHighlightBg = MaterialTheme.colorScheme.secondary.copy(alpha = if (isDarkPaper) 0.30f else 0.20f)
                        val rosetteAccent = MaterialTheme.colorScheme.primary
                        val bookmarkAccent = MaterialTheme.colorScheme.secondary
                        var continuousTextLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

                        val annotatedMushaf = remember(
                            ayahs,
                            activeAyahItem?.numberInSurah,
                            matchSet,
                            bookmarkedAyahNumbers,
                            activeHighlightBg,
                            searchHighlightBg,
                            rosetteAccent,
                            bookmarkAccent
                        ) {
                            buildAnnotatedString {
                                ayahs.forEachIndexed { i, ayah ->
                                    val isCurrent = activeAyahItem?.numberInSurah == ayah.numberInSurah
                                    val isMatch = ayah.numberInSurah in matchSet
                                    val isSaved = ayah.numberInSurah in bookmarkedAyahNumbers
                                    pushStringAnnotation(tag = "AYAH", annotation = ayah.numberInSurah.toString())
                                    val bgColor = when {
                                        isCurrent -> activeHighlightBg
                                        isMatch -> searchHighlightBg
                                        else -> Color.Unspecified
                                    }
                                    withStyle(
                                        SpanStyle(
                                            background = bgColor,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                        )
                                    ) {
                                        append(ayah.textAr)
                                        append(" ")
                                        withStyle(
                                            SpanStyle(
                                                color = if (isSaved) bookmarkAccent else rosetteAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        ) {
                                            append("۝${toArabicDigits(ayah.numberInSurah)}")
                                        }
                                    }
                                    pop()
                                    if (i < ayahs.lastIndex) append("  ")
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                IlluminatedSurahBanner(
                                    surahNameAr = surahMeta.nameAr,
                                    revelationTypeAr = if (surahMeta.isMeccan) "مكية" else "مدنية",
                                    ayahCount = surahMeta.ayahCount,
                                    juzNumber = surahMeta.startJuz
                                )
                            }
                            if (surahNumber != 1 && surahNumber != 9) {
                                item { BasmalaHeader(cardBg = cardBg) }
                            }
                            if (activeAyahItem != null) {
                                item(key = "continuous_active_peek") {
                                    Surface(
                                        onClick = { selectedContinuousAyah = activeAyahItem },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("continuous_active_tafsir_peek")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                FluidWaveformBars(
                                                    isPlaying = audioState.isPlaying,
                                                    barColor = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "الآية ${toArabicDigits(activeAyahItem.numberInSurah)} قيد التلاوة — اضغط للتفسير الفوري",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "التفسير",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                SoftNeumorphCard(
                                    cornerRadius = 24.dp,
                                    surfaceColor = cardBg,
                                    accentRim = GoldAntique,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "اضغط على أي آية للتفسير الفوري أو الاستماع أو حفظ الموضع",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = annotatedMushaf,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = AmiriFontFamily,
                                                fontSize = fontSizeSp.sp,
                                                lineHeight = (fontSizeSp * 2.08f).sp
                                            ),
                                            color = primaryInk,
                                            textAlign = TextAlign.Justify,
                                            onTextLayout = { continuousTextLayout = it },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .pointerInput(annotatedMushaf) {
                                                    detectTapGestures { tapOffset ->
                                                        val layout = continuousTextLayout ?: return@detectTapGestures
                                                        val charOffset = layout.getOffsetForPosition(tapOffset)
                                                        val hit = annotatedMushaf
                                                            .getStringAnnotations(tag = "AYAH", start = charOffset, end = charOffset)
                                                            .firstOrNull()
                                                            ?.item
                                                            ?.toIntOrNull()
                                                        if (hit != null) {
                                                            val ayahObj = ayahs.getOrNull(hit - 1)
                                                            if (ayahObj != null) {
                                                                selectedContinuousAyah = ayahObj
                                                                onSaveLastRead(surahNumber, ayahObj.numberInSurah)
                                                            }
                                                        }
                                                    }
                                                }
                                                .testTag("continuous_mushaf_interactive_text")
                                        )
                                    }
                                }
                            }
                            item {
                                SurahPrevNextRow(
                                    surahNumber = surahNumber,
                                    onNavigate = {
                                        onStopAudio()
                                        onNavigateSurah(it)
                                    }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                                .testTag("surah_ayahs_list"),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                IlluminatedSurahBanner(
                                    surahNameAr = surahMeta.nameAr,
                                    revelationTypeAr = if (surahMeta.isMeccan) "مكية" else "مدنية",
                                    ayahCount = surahMeta.ayahCount,
                                    juzNumber = surahMeta.startJuz
                                )
                            }
                            if (surahNumber != 1 && surahNumber != 9) {
                                item { BasmalaHeader(cardBg = cardBg) }
                            }
                            items(ayahs, key = { it.numberInSurah }, contentType = { "ayah_card" }) { ayah ->
                                val idx = (ayah.numberInSurah - 1).coerceIn(0, ayahs.lastIndex)
                                val isThisActive = audioState.activeKey == "ayah_${surahNumber}_${ayah.numberInSurah}" && audioState.isActive
                                val isThisPlaying = isThisActive && audioState.isPlaying
                                val isBookmarked = ayah.numberInSurah in bookmarkedAyahNumbers
                                val isSearchHit = ayah.numberInSurah in matchSet

                                AyahCardItem(
                                    ayah = ayah,
                                    fontSizeSp = fontSizeSp,
                                    cardBg = cardBg,
                                    primaryInk = primaryInk,
                                    isTafsirExpanded = expandedTafsirAyah == ayah.numberInSurah,
                                    isActive = isThisActive,
                                    isPlaying = isThisPlaying,
                                    isBookmarked = isBookmarked,
                                    isSearchMatch = isSearchHit,
                                    onToggleTafsir = {
                                        expandedTafsirAyah = if (expandedTafsirAyah == ayah.numberInSurah) null else ayah.numberInSurah
                                        onSaveLastRead(surahNumber, ayah.numberInSurah)
                                    },
                                    onPlay = {
                                        if (isThisActive) {
                                            onTogglePauseResume()
                                        } else {
                                            playFromIndex(ayahs, idx)
                                        }
                                    },
                                    onBookmark = {
                                        onBookmarkAyah(surahNumber, ayah.numberInSurah, ayah.textAr)
                                        onSaveLastRead(surahNumber, ayah.numberInSurah)
                                        Toast.makeText(context, "تم حفظ العلامة المرجعية", Toast.LENGTH_SHORT).show()
                                    },
                                    onCopy = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(
                                            ClipData.newPlainText(
                                                "آية كريمة",
                                                "﴿${ayah.textAr}﴾ [سورة ${surahMeta.nameAr}: ${ayah.numberInSurah}]"
                                            )
                                        )
                                        Toast.makeText(context, "تم نسخ الآية الكريمة", Toast.LENGTH_SHORT).show()
                                    },
                                    onShareImage = {
                                        ExportUtils.shareAyahAsImageCard(
                                            context = context,
                                            surahNameAr = surahMeta.nameAr,
                                            ayahNumber = ayah.numberInSurah,
                                            ayahText = ayah.textAr
                                        )
                                    }
                                )
                            }
                            item {
                                SurahPrevNextRow(
                                    surahNumber = surahNumber,
                                    onNavigate = {
                                        onStopAudio()
                                        onNavigateSurah(it)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Appearance & Font Bottom Sheet
    if (showAppearanceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAppearanceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "مظهر القراءة وحجم الخط",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                    fontWeight = FontWeight.Bold
                )

                // Live Preview
                SoftNeumorphCard(
                    cornerRadius = 18.dp,
                    surfaceColor = cardBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝١",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = fontSizeSp.sp
                        ),
                        color = primaryInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }

                // Paper Themes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuranPaperMode.entries.forEach { mode ->
                        val selected = paperMode == mode
                        Surface(
                            onClick = { paperMode = mode },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = mode.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }

                // Font Slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("حجم الخط القرآني", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${toArabicDigits(fontSizeSp.toInt())} نقطة",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = fontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 18f..38f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // Reciter Selection Bottom Sheet
    if (showReciterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReciterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "اختيار القارئ",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                    fontWeight = FontWeight.Bold
                )
                QuranReciter.entries.forEach { reciter ->
                    val selected = reciter == selectedReciter
                    SoftNeumorphCard(
                        onClick = {
                            onSelectReciter(reciter)
                            showReciterSheet = false
                        },
                        cornerRadius = 18.dp,
                        surfaceColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
                        accentRim = if (selected) MaterialTheme.colorScheme.primary else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = reciter.nameAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Sleep Timer Bottom Sheet
    if (showSleepTimerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSleepTimerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "مؤقت إيقاف التلاوة تلقائياً",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "سيتوقف الصوت بهدوء عند انتهاء المدة المختارة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val options = listOf(
                    0 to "إيقاف المؤقت",
                    10 to "١٠ دقائق",
                    20 to "٢٠ دقيقة",
                    30 to "٣٠ دقيقة",
                    60 to "٦٠ دقيقة"
                )
                options.forEach { (mins, label) ->
                    val selected = audioState.sleepTimerMinutes == mins
                    SoftNeumorphCard(
                        onClick = {
                            onSetSleepTimer(mins)
                            showSleepTimerSheet = false
                        },
                        cornerRadius = 16.dp,
                        surfaceColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                        accentRim = if (selected) MaterialTheme.colorScheme.primary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sleep_timer_opt_$mins")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Interactive Instant Tafsir & Ayah Actions Sheet for Continuous Mushaf Mode
    selectedContinuousAyah?.let { tappedAyah ->
        val tappedIdx = (tappedAyah.numberInSurah - 1).coerceIn(0, ayahsList.lastIndex.coerceAtLeast(0))
        val isTappedActive = audioState.activeKey == "ayah_${surahNumber}_${tappedAyah.numberInSurah}" && audioState.isActive
        val isTappedPlaying = isTappedActive && audioState.isPlaying
        val isTappedSaved = tappedAyah.numberInSurah in bookmarkedAyahNumbers
        ModalBottomSheet(
            onDismissRequest = { selectedContinuousAyah = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سورة ${surahMeta.nameAr} • الآية ${toArabicDigits(tappedAyah.numberInSurah)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isTappedSaved) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "محفوظة ✓",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "﴿${tappedAyah.textAr}﴾",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = (fontSizeSp * 0.94f).coerceIn(18f, 30f).sp,
                        lineHeight = (fontSizeSp * 1.8f).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Text(
                    text = "التفسير الميسّر:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = tappedAyah.tafsirAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 23.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isTappedActive) {
                                onTogglePauseResume()
                            } else {
                                playFromIndex(ayahsList, tappedIdx)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("continuous_sheet_play_btn")
                    ) {
                        Icon(
                            imageVector = if (isTappedPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isTappedPlaying) "إيقاف مؤقت" else "استماع من هنا")
                    }
                    OutlinedButton(
                        onClick = {
                            onBookmarkAyah(surahNumber, tappedAyah.numberInSurah, tappedAyah.textAr)
                            onSaveLastRead(surahNumber, tappedAyah.numberInSurah)
                            Toast.makeText(context, "تم حفظ العلامة المرجعية", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("continuous_sheet_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isTappedSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkAdd,
                            contentDescription = "حفظ الموضع",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("حفظ")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText(
                                    "آية كريمة",
                                    "﴿${tappedAyah.textAr}﴾ [سورة ${surahMeta.nameAr}: ${tappedAyah.numberInSurah}]"
                                )
                            )
                            Toast.makeText(context, "تم نسخ الآية الكريمة", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("نسخ")
                    }
                    OutlinedButton(
                        onClick = {
                            ExportUtils.shareAyahAsImageCard(
                                context = context,
                                surahNameAr = surahMeta.nameAr,
                                ayahNumber = tappedAyah.numberInSurah,
                                ayahText = tappedAyah.textAr
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("بطاقة صورة")
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun ModeSwitchPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    isDark: Boolean,
    isFlat: Boolean,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = Color.Transparent,
        modifier = modifier
            .then(
                if (selected) {
                    Modifier.softNeumorphBevel(
                        cornerRadius = 13.dp,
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
            .testTag(testTagName)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MushafAudioStudioDock(
    surahNameAr: String,
    selectedReciter: QuranReciter,
    audioState: AudioPlaybackState,
    isSurahActive: Boolean,
    activeAyahNumber: Int?,
    sleepTimerRemainingFlow: StateFlow<Int>,
    onPlayOrPause: () -> Unit,
    onStop: () -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenReciter: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val speedLabel = when {
        audioState.playbackSpeed < 0.9f -> "٠.٧٥×"
        audioState.playbackSpeed > 1.15f -> "١.٢٥×"
        else -> "١×"
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mushaf_audio_studio_dock")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Track / Reciter info + Live Sleep Timer + Speed pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenReciter)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)),
                        contentAlignment = Alignment.Center
                    ) {
                        FluidWaveformBars(
                            isPlaying = isSurahActive && audioState.isPlaying,
                            barColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = when {
                                audioState.errorMessage != null -> audioState.errorMessage
                                isSurahActive && audioState.isBuffering -> "جاري تحميل الآية..."
                                isSurahActive && activeAyahNumber != null -> "سورة $surahNameAr • الآية ${toArabicDigits(activeAyahNumber)}"
                                else -> "استمع إلى سورة $surahNameAr"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (audioState.errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedReciter.nameAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (audioState.sleepTimerMinutes > 0) {
                        IsolatedSleepTimerChip(
                            sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                            tint = MaterialTheme.colorScheme.primary,
                            bgColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                    Surface(
                        onClick = onCycleSpeed,
                        shape = CircleShape,
                        color = if (audioState.playbackSpeed != 1.0f) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.5f else 0.75f)
                        },
                        modifier = Modifier.testTag("audio_speed_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Filled.Speed,
                                contentDescription = "سرعة التلاوة",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = speedLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Row 2: Repeat • Prev • Play/Pause • Next • Sleep Timer (+ Stop when active)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Repeat Ayah pill
                val repeatActive = audioState.repeatMode != AudioRepeatMode.OFF
                Surface(
                    onClick = onCycleRepeat,
                    shape = CircleShape,
                    color = if (repeatActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    modifier = Modifier.testTag("audio_repeat_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Repeat,
                            contentDescription = "تكرار الآية",
                            tint = if (repeatActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = audioState.repeatMode.shortBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (repeatActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onPrevAyah,
                    modifier = Modifier.testTag("audio_prev_ayah_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "الآية السابقة",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Main Play / Pause Medallion
                Surface(
                    onClick = onPlayOrPause,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldPrimary)))
                        .testTag("play_full_surah_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSurahActive && audioState.isBuffering) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isSurahActive && audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isSurahActive && audioState.isPlaying) "إيقاف مؤقت" else "تشغيل التلاوة",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onNextAyah,
                    modifier = Modifier.testTag("audio_next_ayah_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "الآية التالية",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (isSurahActive) {
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier.testTag("audio_stop_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "إيقاف التلاوة",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Sleep Timer button
                val sleepActive = audioState.sleepTimerMinutes > 0
                Surface(
                    onClick = onOpenSleepTimer,
                    shape = CircleShape,
                    color = if (sleepActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    modifier = Modifier.testTag("audio_sleep_timer_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bedtime,
                            contentDescription = "مؤقت النوم",
                            tint = if (sleepActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (sleepActive) "${toArabicDigits(audioState.sleepTimerMinutes)} د" else "مؤقت",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sleepActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahPrevNextRow(
    surahNumber: Int,
    onNavigate: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = { if (surahNumber > 1) onNavigate(surahNumber - 1) },
            enabled = surahNumber > 1,
            modifier = Modifier
                .weight(1f)
                .testTag("prev_surah_btn")
        ) {
            Icon(Icons.Filled.ChevronRight, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(
                if (surahNumber > 1) "سورة ${QuranCatalog.surahByNumber(surahNumber - 1).nameAr}" else "البداية",
                maxLines = 1
            )
        }
        Button(
            onClick = { if (surahNumber < 114) onNavigate(surahNumber + 1) },
            enabled = surahNumber < 114,
            modifier = Modifier
                .weight(1f)
                .testTag("next_surah_btn")
        ) {
            Text(
                if (surahNumber < 114) "سورة ${QuranCatalog.surahByNumber(surahNumber + 1).nameAr}" else "النهاية",
                maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Filled.ChevronLeft, contentDescription = null)
        }
    }
}

@Composable
private fun BasmalaHeader(cardBg: Color) {
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        surfaceColor = cardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = AmiriFontFamily,
                fontSize = 25.sp
            ),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 13.dp, horizontal = 16.dp)
        )
    }
}

@Composable
private fun AyahCardItem(
    ayah: AyahItem,
    fontSizeSp: Float,
    cardBg: Color,
    primaryInk: Color,
    isTafsirExpanded: Boolean,
    isActive: Boolean,
    isPlaying: Boolean,
    isBookmarked: Boolean = false,
    isSearchMatch: Boolean = false,
    onToggleTafsir: () -> Unit,
    onPlay: () -> Unit,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShareImage: () -> Unit
) {
    SoftNeumorphCard(
        onClick = onToggleTafsir,
        cornerRadius = 22.dp,
        surfaceColor = when {
            isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            isSearchMatch -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.34f)
            else -> cardBg
        },
        accentRim = when {
            isActive -> MaterialTheme.colorScheme.primary
            isBookmarked || isTafsirExpanded || isSearchMatch -> MaterialTheme.colorScheme.secondary
            else -> null
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Ayah badge + bookmark status + waveform if active
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = if (isActive && isPlaying) {
                                "جاري التلاوة • الآية ${toArabicDigits(ayah.numberInSurah)}"
                            } else {
                                "الآية ${toArabicDigits(ayah.numberInSurah)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (isBookmarked) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "محفوظة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                if (isActive) {
                    FluidWaveformBars(isPlaying = isPlaying, barColor = MaterialTheme.colorScheme.primary)
                }
            }

            Text(
                text = "${ayah.textAr}  ۝${toArabicDigits(ayah.numberInSurah)}",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.95f).sp
                ),
                color = primaryInk,
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = isTafsirExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Text(
                        text = "التفسير الميسر:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = ayah.tafsirAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = primaryInk.copy(alpha = 0.85f),
                        lineHeight = 23.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isTafsirExpanded) "إخفاء التفسير" else "اضغط لعرض التفسير",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlay) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "إيقاف مؤقت للآية" else "استماع للآية",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkAdd,
                            contentDescription = "حفظ علامة مرجعية",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "نسخ الآية",
                            tint = primaryInk.copy(alpha = 0.72f)
                        )
                    }
                    IconButton(onClick = onShareImage) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = "مشاركة كبطاقة صورة",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
