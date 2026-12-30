package com.example.ui.screens.mochy

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.MochyOnlineSearchEngine
import com.example.data.remote.OnlineSearchResponse
import com.example.data.seed.MochyMoodCategory
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackItem
import com.example.domain.MochySearchFilter
import com.example.domain.MochySearchSource
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.service.OfflineAudioDownloadManager
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.pressBounce
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.delay

private enum class OnlineCollectionKind { PLAYLIST, CHANNEL }

private data class OnlineCollectionTarget(
    val kind: OnlineCollectionKind,
    val remoteId: String,
    val title: String,
    val subtitle: String,
    val coverTrack: AudioTrackItem
)

private val UniversalFilterOptions: List<Pair<MochySearchFilter, String>> = listOf(
    MochySearchFilter.ALL to "الكل",
    MochySearchFilter.SONGS to "صوتيات",
    MochySearchFilter.VIDEOS to "فيديو وقصائد",
    MochySearchFilter.ARTISTS to "رواديد وقنوات",
    MochySearchFilter.PLAYLISTS to "قوائم وألبومات",
    MochySearchFilter.SURAHS to "سور القرآن"
)

private val UniversalSourceOptions: List<Pair<MochySearchSource, String>> = listOf(
    MochySearchSource.ALL to "الكل",
    MochySearchSource.ONLINE to "الإنترنت",
    MochySearchSource.RAQEEM_LOCAL to "مكتبتك"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochySearchTab(
    audioState: AudioPlaybackState,
    studioPrefs: AudioStudioPreferences,
    downloadedIds: Set<String>,
    downloadProgress: Map<String, Float>,
    initialQuery: String = "",
    onClearInitialQuery: () -> Unit = {},
    onPlayTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onEnqueueNext: (AudioTrackItem) -> Unit,
    onAddToQueueEnd: (AudioTrackItem) -> Unit,
    onStartRadio: (AudioTrackItem) -> Unit,
    onToggleFavorite: (AudioTrackItem) -> Unit,
    onAddToPlaylistRequest: (AudioTrackItem) -> Unit,
    onDownloadTrack: (AudioTrackItem) -> Unit,
    onSaveSearchQuery: (String) -> Unit,
    onRemoveSearchQuery: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onBack: () -> Unit = {},
    focusSearchNonce: Int = 0,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val searchFocusRequester = remember { FocusRequester() }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listBottomPadding = 168.dp + navBottom

    var queryText by remember { mutableStateOf("") }
    var submittedQuery by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }
    var isSearchFocused by remember { mutableStateOf(false) }
    var selectedSource by remember { mutableStateOf(MochySearchSource.ALL) }
    var selectedFilter by remember { mutableStateOf(MochySearchFilter.ALL) }

    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoadingSuggestions by remember { mutableStateOf(false) }

    var onlineResponse by remember { mutableStateOf<OnlineSearchResponse?>(null) }
    var isSearchingOnline by remember { mutableStateOf(false) }
    var searchNonce by remember { mutableIntStateOf(0) }

    var menuTrack by remember { mutableStateOf<AudioTrackItem?>(null) }
    var menuQueueContext by remember { mutableStateOf<List<AudioTrackItem>>(emptyList()) }
    var activeCollectionTarget by remember { mutableStateOf<OnlineCollectionTarget?>(null) }

    fun submitSearch(
        rawQuery: String,
        source: MochySearchSource = selectedSource,
        filter: MochySearchFilter = selectedFilter
    ) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return
        queryText = trimmed
        submittedQuery = trimmed
        selectedSource = source
        selectedFilter = filter
        onlineResponse = null
        isSearchingOnline = source != MochySearchSource.RAQEEM_LOCAL
        isSubmitted = true
        searchNonce++
        onSaveSearchQuery(trimmed)
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    fun openOnlineCollection(item: AudioTrackItem, forcedKind: OnlineCollectionKind? = null) {
        val target = resolveOnlineCollectionTarget(item, forcedKind)
        if (target != null) {
            activeCollectionTarget = target
        } else {
            submitSearch(item.titleAr, MochySearchSource.ONLINE, MochySearchFilter.ALL)
        }
    }

    LaunchedEffect(focusSearchNonce) {
        if (focusSearchNonce > 0) {
            delay(80L)
            runCatching { searchFocusRequester.requestFocus() }
            keyboardController?.show()
        }
    }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            val cleaned = initialQuery.trim()
            queryText = cleaned
            submittedQuery = cleaned
            selectedSource = MochySearchSource.ALL
            selectedFilter = MochySearchFilter.ALL
            onlineResponse = null
            isSearchingOnline = true
            isSubmitted = true
            searchNonce++
            onSaveSearchQuery(cleaned)
            onClearInitialQuery()
        }
    }

    val directMediaTrack = remember(queryText) {
        MochyOnlineSearchEngine.parseDirectMediaUrl(queryText)
    }

    val liveLocalHits = remember(
        queryText,
        isSubmitted,
        studioPrefs.localTracks,
        studioPrefs.savedOnlineTracks,
        downloadedIds
    ) {
        if (isSubmitted || queryText.trim().length < 2) {
            emptyList()
        } else {
            MochyOnlineSearchEngine.searchLocalAndCatalog(
                query = queryText.trim(),
                filter = MochySearchFilter.ALL,
                localTracks = studioPrefs.localTracks,
                savedOnlineTracks = studioPrefs.savedOnlineTracks,
                downloadedIds = downloadedIds
            ).take(3)
        }
    }

    val submittedLocalHits = remember(
        submittedQuery,
        isSubmitted,
        selectedFilter,
        studioPrefs.localTracks,
        studioPrefs.savedOnlineTracks,
        downloadedIds
    ) {
        if (!isSubmitted || submittedQuery.isBlank()) {
            emptyList()
        } else {
            MochyOnlineSearchEngine.searchLocalAndCatalog(
                query = submittedQuery,
                filter = selectedFilter,
                localTracks = studioPrefs.localTracks,
                savedOnlineTracks = studioPrefs.savedOnlineTracks,
                downloadedIds = downloadedIds
            )
        }
    }

    LaunchedEffect(queryText, isSubmitted, directMediaTrack) {
        val trimmed = queryText.trim()
        if (isSubmitted || trimmed.length < 2 || directMediaTrack != null) {
            suggestions = emptyList()
            isLoadingSuggestions = false
            return@LaunchedEffect
        }
        isLoadingSuggestions = true
        delay(200L)
        suggestions = MochyOnlineSearchEngine.fetchSuggestions(trimmed)
        isLoadingSuggestions = false
    }

    LaunchedEffect(isSubmitted, submittedQuery, selectedFilter, selectedSource, searchNonce) {
        if (!isSubmitted || submittedQuery.isBlank() || selectedSource == MochySearchSource.RAQEEM_LOCAL) {
            isSearchingOnline = false
            return@LaunchedEffect
        }
        onlineResponse = null
        isSearchingOnline = true
        onlineResponse = MochyOnlineSearchEngine.searchOnline(submittedQuery, selectedFilter)
        isSearchingOnline = false
    }

    val recentAndSavedTracks = remember(studioPrefs.recentTracks, studioPrefs.savedOnlineTracks) {
        (studioPrefs.recentTracks.map { it.track } + studioPrefs.savedOnlineTracks)
            .distinctBy { it.id }
            .take(8)
    }
    val fallbackBrowseTracks = remember {
        (RaqeemAudioCatalog.liveRadioTracks.take(2) +
            RaqeemAudioCatalog.quranSurahTracks.take(2) +
            RaqeemAudioCatalog.adhanTracks.take(1)).distinctBy { it.id }
    }
    val browseTracks = recentAndSavedTracks.ifEmpty { fallbackBrowseTracks }
    val browseTracksTitle = if (recentAndSavedTracks.isNotEmpty()) {
        "مقاطعك الأخيرة والمحفوظة"
    } else {
        "إذاعات ومختارات للبداية"
    }
    val quickTopics = remember { RaqeemAudioCatalog.universalQuickQueries }
    val moodPairs = remember { RaqeemAudioCatalog.browseMoods.chunked(2) }
    val isBrowseMode = !isSubmitted && queryText.isBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .testTag("mochy_search_tab")
    ) {
        // Single Clean Mochy Collapsing Edge-to-Edge Top Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            AnimatedVisibility(
                visible = isBrowseMode,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MochyCircleBackButton(onClick = onBack)
                    Text(
                        text = "البحث",
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = colorScheme.onBackground
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (isBrowseMode) 0.dp else 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = !isBrowseMode,
                    enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
                    exit = fadeOut(tween(130)) + shrinkHorizontally(tween(170))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MochyCircleBackButton(onClick = onBack)
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                }

                MochySearchPillField(
                    query = queryText,
                    isFocused = isSearchFocused,
                    focusRequester = searchFocusRequester,
                    onQueryChange = { next ->
                        queryText = next
                        if (next.isBlank()) {
                            isSubmitted = false
                            submittedQuery = ""
                            onlineResponse = null
                            isSearchingOnline = false
                        } else if (isSubmitted && next.trim() != submittedQuery) {
                            isSubmitted = false
                        }
                    },
                    onFocusChanged = { isSearchFocused = it },
                    onSubmit = {
                        if (directMediaTrack != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPlayTrack(directMediaTrack, listOf(directMediaTrack))
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        } else {
                            submitSearch(queryText)
                        }
                    },
                    onClear = {
                        queryText = ""
                        submittedQuery = ""
                        isSubmitted = false
                        onlineResponse = null
                        isSearchingOnline = false
                        suggestions = emptyList()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Direct YouTube / Audio Link Detector Banner
        AnimatedVisibility(
            visible = directMediaTrack != null,
            enter = expandVertically(tween(200)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
        ) {
            directMediaTrack?.let { detected ->
                DirectLinkDetectedCard(
                    track = detected,
                    onPlay = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPlayTrack(detected, listOf(detected))
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }
        }

        when {
            // STATE 1: Universal Browse Mode (Empty Query)
            isBrowseMode -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    if (studioPrefs.searchHistory.isNotEmpty()) {
                        item(key = "search_history_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "عمليات البحث الأخيرة",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = colorScheme.onBackground
                                    )
                                    TextButton(
                                        onClick = onClearSearchHistory,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "مسح السجل",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colorScheme.primary
                                        )
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(
                                        items = studioPrefs.searchHistory,
                                        key = { "hist_$it" }
                                    ) { histQuery ->
                                        SearchHistoryChip(
                                            text = histQuery,
                                            onSelect = { submitSearch(histQuery) },
                                            onRemove = { onRemoveSearchQuery(histQuery) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick Trending & Universal Topics Row (1-tap live YouTube search)
                    if (quickTopics.isNotEmpty()) {
                        item(key = "universal_topics_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "بحث سريع وشامل",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = colorScheme.onBackground,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(
                                        items = quickTopics,
                                        key = { "topic_$it" }
                                    ) { topic ->
                                        UniversalTopicChip(
                                            label = topic,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                submitSearch(
                                                    rawQuery = topic,
                                                    source = MochySearchSource.ONLINE,
                                                    filter = MochySearchFilter.ALL
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2-Column Mochy MoodTile Grid
                    item(key = "moods_header") {
                        Text(
                            text = "الأجواء والتصنيفات",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }

                    item(key = "moods_grid") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            moodPairs.forEach { rowMoods ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowMoods.forEach { mood ->
                                        MochyMoodCategoryTile(
                                            mood = mood,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val targetSource = if (mood.isLocalFilter) {
                                                    MochySearchSource.ALL
                                                } else {
                                                    MochySearchSource.ONLINE
                                                }
                                                submitSearch(
                                                    rawQuery = mood.query,
                                                    source = targetSource,
                                                    filter = MochySearchFilter.ALL
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowMoods.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Universal Recent / Saved Online Tracks (or Radios + Featured Picks fallback)
                    item(key = "browse_tracks_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = browseTracksTitle,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = colorScheme.onBackground
                            )
                            if (browseTracks.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        browseTracks.firstOrNull()?.let { first ->
                                            onPlayTrack(first, browseTracks)
                                        }
                                    }
                                ) {
                                    Text(
                                        text = "تشغيل الكل",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    item(key = "browse_tracks_list") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            browseTracks.forEachIndexed { idx, track ->
                                val isActive = audioState.activeKey == track.id && audioState.isActive
                                MochyTrackListRow(
                                    track = track,
                                    isActive = isActive,
                                    isPlaying = isActive && audioState.isPlaying,
                                    isBuffering = isActive && audioState.isBuffering,
                                    isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                    isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                                    downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                    onPlay = { onPlayTrack(track, browseTracks) },
                                    onToggleFavorite = { onToggleFavorite(track) },
                                    onDownload = if (!track.isLocal && !track.isLiveStream) {
                                        { onDownloadTrack(track) }
                                    } else {
                                        null
                                    },
                                    onOpenMenu = {
                                        menuTrack = track
                                        menuQueueContext = browseTracks
                                    },
                                    showDivider = idx < browseTracks.lastIndex,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // STATE 2: Live Typing Suggestions Mode (Live YouTube Autocomplete FIRST!)
            !isSubmitted -> {
                val matchingHistory = remember(queryText, studioPrefs.searchHistory) {
                    val q = queryText.trim()
                    if (q.isEmpty()) emptyList()
                    else studioPrefs.searchHistory.filter { it.contains(q, ignoreCase = true) }.take(4)
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 2.dp, bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // 1. Live YouTube Autocomplete Suggestions FIRST
                    if (isLoadingSuggestions && suggestions.isEmpty()) {
                        item(key = "sug_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                MochyPulsingDotsLoaderPill(label = "جاري جلب الاقتراحات…")
                            }
                        }
                    }

                    if (suggestions.isNotEmpty()) {
                        itemsIndexed(
                            items = suggestions,
                            key = { idx, sug -> "sug_${idx}_$sug" }
                        ) { idx, sug ->
                            SuggestionRowItem(
                                text = sug,
                                isHistory = false,
                                showDivider = idx < suggestions.lastIndex,
                                onSelect = { submitSearch(sug, MochySearchSource.ALL, MochySearchFilter.ALL) },
                                onFillQuery = { queryText = sug }
                            )
                        }
                    }

                    // 2. Matching Search History
                    if (matchingHistory.isNotEmpty()) {
                        item(key = "live_history_header") {
                            Text(
                                text = "من سجل بحثك",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(
                            items = matchingHistory,
                            key = { idx, hist -> "match_hist_${idx}_$hist" }
                        ) { idx, hist ->
                            SuggestionRowItem(
                                text = hist,
                                isHistory = true,
                                showDivider = idx < matchingHistory.lastIndex,
                                onSelect = { submitSearch(hist, MochySearchSource.ALL, MochySearchFilter.ALL) },
                                onFillQuery = { queryText = hist }
                            )
                        }
                    }

                    // 3. Compact Local Matches (max 3, only when genuinely matching)
                    if (liveLocalHits.isNotEmpty()) {
                        item(key = "live_local_header") {
                            Text(
                                text = "من مكتبتك",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(
                            items = liveLocalHits,
                            key = { _, t -> "live_local_${t.id}" }
                        ) { idx, track ->
                            val isActive = audioState.activeKey == track.id && audioState.isActive
                            MochyTrackListRow(
                                track = track,
                                isActive = isActive,
                                isPlaying = isActive && audioState.isPlaying,
                                isBuffering = isActive && audioState.isBuffering,
                                isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                                downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                onPlay = {
                                    keyboardController?.hide()
                                    onPlayTrack(track, liveLocalHits)
                                },
                                onToggleFavorite = { onToggleFavorite(track) },
                                onDownload = if (!track.isLocal && !track.isLiveStream) {
                                    { onDownloadTrack(track) }
                                } else {
                                    null
                                },
                                onOpenMenu = {
                                    menuTrack = track
                                    menuQueueContext = liveLocalHits
                                },
                                showDivider = idx < liveLocalHits.lastIndex,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }

                    // 4. Prominent Online Search Action Row
                    item(key = "submit_search_cta") {
                        Surface(
                            onClick = {
                                submitSearch(
                                    rawQuery = queryText,
                                    source = MochySearchSource.ONLINE,
                                    filter = MochySearchFilter.ALL
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.11f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .border(
                                    width = 0.8.dp,
                                    color = colorScheme.primary.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ابحث في يوتيوب والإنترنت عن «${queryText.trim()}»",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "قصائد، لطميات، مواليد، أدعية، محاضرات، بودكاست، وأكثر",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // STATE 3: Submitted Search Results Mode (Online FIRST + Real Collection Sheets)
            else -> {
                val showLocal = selectedSource != MochySearchSource.ONLINE
                val showOnline = selectedSource != MochySearchSource.RAQEEM_LOCAL
                val prioritizeLocal = selectedSource == MochySearchSource.RAQEEM_LOCAL ||
                    selectedFilter == MochySearchFilter.SURAHS

                val onlineTracks = if (showOnline) onlineResponse?.tracks.orEmpty() else emptyList()
                val onlineArtists = if (showOnline) onlineResponse?.artists.orEmpty() else emptyList()
                val onlinePlaylists = if (showOnline) onlineResponse?.playlists.orEmpty() else emptyList()
                val localTracks = if (showLocal) submittedLocalHits else emptyList()

                val topResult: AudioTrackItem? = when {
                    selectedSource == MochySearchSource.RAQEEM_LOCAL -> localTracks.firstOrNull()
                    selectedSource == MochySearchSource.ONLINE -> onlineResponse?.topResult ?: onlineTracks.firstOrNull()
                    selectedFilter == MochySearchFilter.SURAHS -> localTracks.firstOrNull() ?: onlineResponse?.topResult ?: onlineTracks.firstOrNull()
                    else -> onlineResponse?.topResult ?: onlineTracks.firstOrNull() ?: localTracks.firstOrNull()
                }

                val remainingOnlineTracks = remember(onlineTracks, topResult) {
                    if (topResult != null) onlineTracks.filterNot { it.id == topResult.id } else onlineTracks
                }
                val remainingLocalTracks = remember(localTracks, topResult) {
                    if (topResult != null) localTracks.filterNot { it.id == topResult.id } else localTracks
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // Compact Single-Height Filter Strip (6.dp tight vertical rhythm)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Source Segmented Pill Bar
                        MochySourceSegmentedBar(
                            selectedSource = selectedSource,
                            onSelectSource = { src ->
                                if (selectedSource != src) {
                                    selectedSource = src
                                    if (src != MochySearchSource.RAQEEM_LOCAL && onlineResponse == null) {
                                        isSearchingOnline = true
                                        searchNonce++
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )

                        // Compact Sliding-Pill Filter Row
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(UniversalFilterOptions, key = { it.first.id }) { (flt, label) ->
                                MochyCompactFilterPill(
                                    label = label,
                                    selected = flt == selectedFilter,
                                    onClick = {
                                        if (selectedFilter != flt) {
                                            selectedFilter = flt
                                            onlineResponse = null
                                            if (selectedSource != MochySearchSource.RAQEEM_LOCAL) {
                                                isSearchingOnline = true
                                            }
                                            searchNonce++
                                        }
                                    }
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = listBottomPadding),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        // 1. Top Result Hero Card (flexible min-height >= 148.dp, never clips!)
                        if (topResult != null) {
                            item(key = "top_result_${topResult.id}") {
                                val isBrowseOnly = isBrowseEntity(topResult)
                                val isActive = !isBrowseOnly && audioState.activeKey == topResult.id && audioState.isActive
                                MochyTopResultCard(
                                    track = topResult,
                                    isActive = isActive,
                                    isPlaying = isActive && audioState.isPlaying,
                                    isBuffering = isActive && audioState.isBuffering,
                                    isFavorite = topResult.id in studioPrefs.favoriteTrackIds,
                                    isBrowseOnly = isBrowseOnly,
                                    onPrimaryAction = {
                                        if (isBrowseOnly) {
                                            openOnlineCollection(topResult)
                                        } else {
                                            val queue = (listOf(topResult) + remainingOnlineTracks + remainingLocalTracks)
                                                .distinctBy { it.id }
                                            onPlayTrack(topResult, queue)
                                        }
                                    },
                                    onStartRadio = {
                                        if (isBrowseOnly) {
                                            openOnlineCollection(topResult)
                                        } else {
                                            onStartRadio(topResult)
                                        }
                                    },
                                    onOpenMenu = {
                                        if (isBrowseOnly) {
                                            openOnlineCollection(topResult)
                                        } else {
                                            menuTrack = topResult
                                            menuQueueContext = (listOf(topResult) + remainingOnlineTracks + remainingLocalTracks)
                                                .distinctBy { it.id }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                        .padding(bottom = 14.dp)
                                )
                            }
                        }

                        // Online Pulsing-Dots Pill Loader + Shimmer Skeleton (shown immediately!)
                        if (showOnline && isSearchingOnline && onlineResponse == null) {
                            item(key = "online_loading_pill") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    MochyPulsingDotsLoaderPill(label = "جاري البحث في يوتيوب والإنترنت…")
                                }
                            }
                            items(4, key = { "skel_$it" }) { idx ->
                                MochySkeletonTrackRow(
                                    showDivider = idx < 3,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }

                        // Offline / Error Banner (local hits remain visible!)
                        val errMsg = onlineResponse?.errorMessage
                        if (showOnline && !isSearchingOnline && errMsg != null) {
                            item(key = "online_error_banner") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colorScheme.errorContainer.copy(alpha = if (isDark) 0.28f else 0.60f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp)
                                        .border(
                                            width = 0.8.dp,
                                            color = colorScheme.error.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.WifiOff,
                                            contentDescription = null,
                                            tint = colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = errMsg,
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                color = colorScheme.onSurface,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (localTracks.isNotEmpty()) {
                                                Text(
                                                    text = "تم عرض النتائج من مكتبتك بالأسفل",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                onlineResponse = null
                                                isSearchingOnline = true
                                                searchNonce++
                                            },
                                            shape = CircleShape,
                                            color = colorScheme.primary
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Refresh,
                                                    contentDescription = null,
                                                    tint = colorScheme.onPrimary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "إعادة",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // If Surahs or Local-only mode: show Local FIRST
                        if (prioritizeLocal && remainingLocalTracks.isNotEmpty()) {
                            item(key = "local_priority_header") {
                                SearchSectionHeader(
                                    title = "من مكتبتك ورقيم",
                                    count = remainingLocalTracks.size,
                                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 6.dp)
                                )
                            }
                            itemsIndexed(
                                items = remainingLocalTracks,
                                key = { _, t -> "loc_prio_${t.id}" }
                            ) { idx, track ->
                                val isActive = audioState.activeKey == track.id && audioState.isActive
                                MochyTrackListRow(
                                    track = track,
                                    isActive = isActive,
                                    isPlaying = isActive && audioState.isPlaying,
                                    isBuffering = isActive && audioState.isBuffering,
                                    isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                    isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                                    downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                    onPlay = { onPlayTrack(track, localTracks) },
                                    onToggleFavorite = { onToggleFavorite(track) },
                                    onDownload = if (!track.isLocal && !track.isLiveStream) {
                                        { onDownloadTrack(track) }
                                    } else {
                                        null
                                    },
                                    onOpenMenu = {
                                        menuTrack = track
                                        menuQueueContext = localTracks
                                    },
                                    showDivider = idx < remainingLocalTracks.lastIndex,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }

                        // 2. ONLINE RESULTS FIRST (YouTube & Internet Tracks)
                        if (remainingOnlineTracks.isNotEmpty()) {
                            item(key = "online_results_header") {
                                SearchSectionHeader(
                                    title = "نتائج يوتيوب والإنترنت",
                                    count = remainingOnlineTracks.size,
                                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 6.dp)
                                )
                            }
                            itemsIndexed(
                                items = remainingOnlineTracks,
                                key = { _, t -> "yt_res_${t.id}" }
                            ) { idx, track ->
                                val isActive = audioState.activeKey == track.id && audioState.isActive
                                MochyTrackListRow(
                                    track = track,
                                    isActive = isActive,
                                    isPlaying = isActive && audioState.isPlaying,
                                    isBuffering = isActive && audioState.isBuffering,
                                    isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                    isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                                    downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                    onPlay = { onPlayTrack(track, onlineTracks) },
                                    onToggleFavorite = { onToggleFavorite(track) },
                                    onDownload = if (!track.isLiveStream) {
                                        { onDownloadTrack(track) }
                                    } else {
                                        null
                                    },
                                    onOpenMenu = {
                                        menuTrack = track
                                        menuQueueContext = onlineTracks
                                    },
                                    showDivider = idx < remainingOnlineTracks.lastIndex,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }

                        // 3. Online Channels, Reciters & Artists Shelf (tapping opens real Online Channel Sheet!)
                        if (onlineArtists.isNotEmpty()) {
                            item(key = "artists_shelf") {
                                Column(
                                    modifier = Modifier.padding(top = 18.dp, bottom = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SearchSectionHeader(
                                        title = "رواديد وقنوات وفنانون",
                                        count = onlineArtists.size,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(onlineArtists, key = { "art_${it.id}" }) { artist ->
                                            OnlineArtistCard(
                                                artist = artist,
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    openOnlineCollection(artist, OnlineCollectionKind.CHANNEL)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Online Playlists & Albums Shelf (tapping opens real Online Playlist Sheet!)
                        if (onlinePlaylists.isNotEmpty()) {
                            item(key = "playlists_shelf") {
                                Column(
                                    modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SearchSectionHeader(
                                        title = "قوائم تشغيل وألبومات",
                                        count = onlinePlaylists.size,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(onlinePlaylists, key = { "pl_${it.id}" }) { pl ->
                                            OnlinePlaylistCard(
                                                playlist = pl,
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    openOnlineCollection(pl, OnlineCollectionKind.PLAYLIST)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Local & Raqeem Section (AFTER online, excluding topResult so it NEVER duplicates!)
                        if (!prioritizeLocal && remainingLocalTracks.isNotEmpty()) {
                            item(key = "local_results_header") {
                                SearchSectionHeader(
                                    title = "من مكتبتك ورقيم",
                                    count = remainingLocalTracks.size,
                                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp)
                                )
                            }
                            itemsIndexed(
                                items = remainingLocalTracks,
                                key = { _, t -> "loc_res_${t.id}" }
                            ) { idx, track ->
                                val isActive = audioState.activeKey == track.id && audioState.isActive
                                MochyTrackListRow(
                                    track = track,
                                    isActive = isActive,
                                    isPlaying = isActive && audioState.isPlaying,
                                    isBuffering = isActive && audioState.isBuffering,
                                    isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                    isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                                    downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                    onPlay = { onPlayTrack(track, localTracks) },
                                    onToggleFavorite = { onToggleFavorite(track) },
                                    onDownload = if (!track.isLocal && !track.isLiveStream) {
                                        { onDownloadTrack(track) }
                                    } else {
                                        null
                                    },
                                    onOpenMenu = {
                                        menuTrack = track
                                        menuQueueContext = localTracks
                                    },
                                    showDivider = idx < remainingLocalTracks.lastIndex,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }

                        // Empty Results State
                        if (!isSearchingOnline &&
                            topResult == null &&
                            localTracks.isEmpty() &&
                            onlineTracks.isEmpty() &&
                            onlineArtists.isEmpty() &&
                            onlinePlaylists.isEmpty() &&
                            errMsg == null
                        ) {
                            item(key = "empty_search_state") {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.42f else 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 20.dp)
                                        .border(
                                            width = 0.7.dp,
                                            color = colorScheme.outlineVariant.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(22.dp)
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(26.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(colorScheme.primary.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Search,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Text(
                                            text = "لم نعثر على نتائج مطابقة",
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 21.sp,
                                            color = colorScheme.onSurface
                                        )
                                        Text(
                                            text = "جرّب كلمات بحث أخرى أو اعرض كل النتائج عبر الإنترنت ومكتبتك",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 13.sp,
                                            color = colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        if (selectedFilter != MochySearchFilter.ALL || selectedSource != MochySearchSource.ALL) {
                                            Surface(
                                                onClick = {
                                                    selectedFilter = MochySearchFilter.ALL
                                                    selectedSource = MochySearchSource.ALL
                                                    onlineResponse = null
                                                    isSearchingOnline = true
                                                    searchNonce++
                                                },
                                                shape = CircleShape,
                                                color = colorScheme.primary
                                            ) {
                                                Text(
                                                    text = "عرض كل النتائج",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 13.sp,
                                                    color = colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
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
    }

    // Real Interactive Online Playlist & Channel Sheet
    activeCollectionTarget?.let { target ->
        MochyOnlineCollectionSheet(
            target = target,
            audioState = audioState,
            studioPrefs = studioPrefs,
            downloadedIds = downloadedIds,
            downloadProgress = downloadProgress,
            onDismiss = { activeCollectionTarget = null },
            onPlayTrack = { track, queue ->
                onPlayTrack(track, queue)
            },
            onToggleFavorite = onToggleFavorite,
            onDownloadTrack = onDownloadTrack,
            onOpenTrackMenu = { track, queue ->
                menuTrack = track
                menuQueueContext = queue
            },
            onSearchMore = { searchLabel ->
                activeCollectionTarget = null
                submitSearch(
                    rawQuery = searchLabel,
                    source = MochySearchSource.ONLINE,
                    filter = MochySearchFilter.ALL
                )
            }
        )
    }

    // Shared Track Action Bottom Sheet
    menuTrack?.let { selected ->
        MochyTrackActionSheet(
            track = selected,
            isFavorite = selected.id in studioPrefs.favoriteTrackIds,
            isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(selected.id, downloadedIds),
            downloadProgress = OfflineAudioDownloadManager.progressForTrack(selected.id, downloadProgress),
            onDismiss = { menuTrack = null },
            onPlayNow = {
                val ctx = menuQueueContext.ifEmpty { listOf(selected) }
                onPlayTrack(selected, ctx)
            },
            onEnqueueNext = { onEnqueueNext(selected) },
            onAddToQueueEnd = { onAddToQueueEnd(selected) },
            onStartRadio = { onStartRadio(selected) },
            onAddToPlaylist = { onAddToPlaylistRequest(selected) },
            onToggleFavorite = { onToggleFavorite(selected) },
            onDownload = if (!selected.isLocal && !selected.isLiveStream) {
                { onDownloadTrack(selected) }
            } else {
                null
            }
        )
    }
}

// =========================================================================
// Shared Internal Mochy Editorial Primitives (Used by Search, Home, Library, Lab)
// =========================================================================

@Composable
internal fun MochyCircleBackButton(
    onClick: () -> Unit,
    contentDescription: String = "رجوع",
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isDark) colorScheme.surfaceVariant.copy(alpha = 0.65f) else colorScheme.surface,
        modifier = modifier
            .size(40.dp)
            .border(
                width = 0.8.dp,
                color = colorScheme.outlineVariant.copy(alpha = if (isDark) 0.5f else 0.7f),
                shape = CircleShape
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = contentDescription,
                tint = colorScheme.onSurface,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
internal fun MochyPulsingDotsLoaderPill(
    label: String,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val transition = rememberInfiniteTransition(label = "mochy_pulsing_dots")
    val dot0 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, delayMillis = 0, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot0"
    )
    val dot1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, delayMillis = 160, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, delayMillis = 320, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f))
            .border(0.7.dp, colorScheme.primary.copy(alpha = 0.28f), CircleShape)
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(dot0, dot1, dot2).forEach { alphaVal ->
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .graphicsLayer {
                            alpha = alphaVal
                            val scale = 0.72f + alphaVal * 0.32f
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(CircleShape)
                        .background(colorScheme.primary)
                )
            }
        }
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.primary
        )
    }
}

// =========================================================================
// Public Reusable Borderless Mochy Track Row (Shared by Search, Home & Library)
// =========================================================================

@Composable
fun MochyTrackListRow(
    track: AudioTrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownload: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)? = null,
    trailingExtraAction: (@Composable () -> Unit)? = null,
    showTrackNumber: Int? = null,
    showDivider: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val activeBg = colorScheme.primary.copy(alpha = if (isDark) 0.13f else 0.10f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 62.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isActive) activeBg else Color.Transparent)
                .clickable(onClick = onPlay)
                .padding(start = 14.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Optional minimalist index numeral
            if (showTrackNumber != null) {
                Text(
                    text = toArabicDigits(showTrackNumber),
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isActive) colorScheme.primary else colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.width(24.dp)
                )
            }

            // Crisp 48dp artwork with 12dp corner radius
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = if (isActive) 1.3.dp else 0.5.dp,
                        color = if (isActive) {
                            colorScheme.primary
                        } else {
                            colorScheme.outlineVariant.copy(alpha = 0.38f)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                MochyArtworkImage(
                    track = track,
                    contentDescription = track.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.46f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            FluidWaveformBars(
                                isPlaying = isPlaying,
                                barColor = Color.White
                            )
                        }
                    }
                }
            }

            // Airy Title + Subtitle Metadata
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = track.titleAr,
                    fontFamily = CairoFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isActive) colorScheme.primary else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (track.isLiveStream) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFE53935).copy(alpha = 0.14f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            PulsingLiveDot(color = Color(0xFFE53935), size = 5.dp)
                            Text(
                                text = "مباشر",
                                fontFamily = CairoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE53935)
                            )
                        }
                    }

                    Text(
                        text = track.artistAr,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (!track.isLiveStream && track.durationHintSec > 0) {
                        Text(
                            text = "• ${formatMochyTimeAr(track.durationHintSec * 1000L)}",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.5.sp,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            maxLines = 1
                        )
                    }
                }
            }

            // Whisper-clean trailing indicators + ONE generous 44dp MoreVert button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                when {
                    downloadProgress != null -> {
                        CircularProgressIndicator(
                            progress = { downloadProgress.coerceIn(0.06f, 1f) },
                            color = colorScheme.primary,
                            trackColor = colorScheme.surfaceVariant,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    isDownloaded && !track.isLocal && !track.isLiveStream -> {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = "محفوظ بدون إنترنت",
                            tint = colorScheme.primary.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                if (isFavorite) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "في المفضلة",
                        tint = Color(0xFFE53935).copy(alpha = 0.88f),
                        modifier = Modifier.size(14.dp)
                    )
                }

                trailingExtraAction?.invoke()

                if (onOpenMenu != null) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "خيارات المقطع",
                            tint = colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (showDivider && !isActive) {
            HorizontalDivider(
                thickness = 0.6.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.28f),
                modifier = Modifier.padding(
                    start = if (showTrackNumber != null) 98.dp else 74.dp,
                    end = 14.dp
                )
            )
        }
    }
}

// =========================================================================
// Public Reusable Mochy Track Action Bottom Sheet
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochyTrackActionSheet(
    track: AudioTrackItem,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    onDismiss: () -> Unit,
    onPlayNow: () -> Unit,
    onEnqueueNext: () -> Unit,
    onAddToQueueEnd: () -> Unit,
    onStartRadio: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownload: (() -> Unit)? = null,
    extraActionLabel: String? = null,
    extraActionIcon: ImageVector? = null,
    extraActionDestructive: Boolean = false,
    onExtraAction: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Track Header Summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MochyArtworkImage(
                    track = track,
                    contentDescription = track.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = track.titleAr,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(track.artistAr)
                            if (!track.isLiveStream && track.durationHintSec > 0) {
                                append(" • ")
                                append(formatMochyTimeAr(track.durationHintSec * 1000L))
                            }
                        },
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))
            Spacer(modifier = Modifier.height(6.dp))

            SheetActionItem(
                icon = Icons.Filled.PlayArrow,
                label = "تشغيل الآن",
                tint = colorScheme.primary,
                onClick = { onPlayNow(); onDismiss() }
            )
            SheetActionItem(
                icon = Icons.Filled.QueuePlayNext,
                label = "تشغيل تالٍ",
                onClick = { onEnqueueNext(); onDismiss() }
            )
            SheetActionItem(
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                label = "إضافة لنهاية القائمة",
                onClick = { onAddToQueueEnd(); onDismiss() }
            )
            SheetActionItem(
                icon = Icons.Filled.Radio,
                label = "بدء راديو مشابه",
                tint = colorScheme.secondary,
                onClick = { onStartRadio(); onDismiss() }
            )
            SheetActionItem(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                label = "إضافة لقائمة تشغيل",
                onClick = { onAddToPlaylist(); onDismiss() }
            )
            if (onDownload != null && !track.isLocal && !track.isLiveStream) {
                val dlLabel = when {
                    downloadProgress != null ->
                        "إلغاء التحميل (${toArabicDigits((downloadProgress * 100).toInt())}%)"
                    isDownloaded -> "محفوظ للاستماع بدون إنترنت"
                    else -> "حفظ بدون إنترنت"
                }
                val dlIcon = when {
                    downloadProgress != null -> Icons.Filled.Close
                    isDownloaded -> Icons.Filled.CloudDone
                    else -> Icons.Filled.CloudDownload
                }
                SheetActionItem(
                    icon = dlIcon,
                    label = dlLabel,
                    tint = when {
                        downloadProgress != null -> colorScheme.error
                        isDownloaded -> colorScheme.primary
                        else -> colorScheme.onSurface
                    },
                    onClick = { onDownload(); onDismiss() }
                )
            }
            SheetActionItem(
                icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                tint = if (isFavorite) Color(0xFFE53935) else colorScheme.onSurface,
                onClick = { onToggleFavorite(); onDismiss() }
            )

            if (extraActionLabel != null && extraActionIcon != null && onExtraAction != null) {
                HorizontalDivider(
                    color = colorScheme.outlineVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                SheetActionItem(
                    icon = extraActionIcon,
                    label = extraActionLabel,
                    tint = if (extraActionDestructive) colorScheme.error else colorScheme.onSurface,
                    onClick = { onExtraAction(); onDismiss() }
                )
            }
        }
    }
}

@Composable
private fun SheetActionItem(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint
        )
    }
}

// =========================================================================
// Interactive Online Playlist & Channel Sheet (Loads Real YouTube Tracks)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MochyOnlineCollectionSheet(
    target: OnlineCollectionTarget,
    audioState: AudioPlaybackState,
    studioPrefs: AudioStudioPreferences,
    downloadedIds: Set<String>,
    downloadProgress: Map<String, Float>,
    onDismiss: () -> Unit,
    onPlayTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onToggleFavorite: (AudioTrackItem) -> Unit,
    onDownloadTrack: (AudioTrackItem) -> Unit,
    onOpenTrackMenu: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onSearchMore: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isLoading by remember(target.remoteId, target.kind) { mutableStateOf(true) }
    var tracks by remember(target.remoteId, target.kind) { mutableStateOf<List<AudioTrackItem>>(emptyList()) }

    LaunchedEffect(target.remoteId, target.kind) {
        isLoading = true
        tracks = emptyList()
        tracks = when (target.kind) {
            OnlineCollectionKind.PLAYLIST -> MochyOnlineSearchEngine.fetchOnlinePlaylistTracks(
                playlistId = target.remoteId,
                fallbackTitle = target.title,
                limit = 35
            )
            OnlineCollectionKind.CHANNEL -> MochyOnlineSearchEngine.fetchOnlineChannelTracks(
                channelId = target.remoteId,
                channelName = target.title,
                limit = 30
            )
        }
        isLoading = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .padding(bottom = 20.dp)
        ) {
            // Editorial Collection Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val coverShape = if (target.kind == OnlineCollectionKind.CHANNEL) {
                    CircleShape
                } else {
                    RoundedCornerShape(16.dp)
                }
                MochyArtworkImage(
                    track = target.coverTrack,
                    contentDescription = target.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(coverShape)
                        .border(0.8.dp, colorScheme.outlineVariant.copy(alpha = 0.5f), coverShape)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (target.kind == OnlineCollectionKind.CHANNEL) {
                            "قناة • يوتيوب"
                        } else {
                            "قائمة تشغيل • يوتيوب"
                        },
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    Text(
                        text = target.title,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val metaLabel = when {
                        isLoading -> target.subtitle
                        tracks.isNotEmpty() -> "${toArabicDigits(tracks.size)} مقطع • ${target.subtitle}"
                        else -> target.subtitle
                    }
                    Text(
                        text = metaLabel,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Action Controls Row (Play All / Shuffle / Search More)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (tracks.isNotEmpty()) {
                    Surface(
                        onClick = { onPlayTrack(tracks.first(), tracks) },
                        shape = CircleShape,
                        color = colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "تشغيل الكل",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onPrimary
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            val shuffled = tracks.shuffled()
                            onPlayTrack(shuffled.first(), shuffled)
                        },
                        shape = CircleShape,
                        color = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.85f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = null,
                                tint = colorScheme.onSurface,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "عشوائي",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }

                Surface(
                    onClick = { onSearchMore(target.title) },
                    shape = CircleShape,
                    color = colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f),
                    modifier = Modifier.border(
                        width = 0.8.dp,
                        color = colorScheme.primary.copy(alpha = 0.35f),
                        shape = CircleShape
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (tracks.isEmpty()) "بحث عن مقاطع أكثر" else "المزيد",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.6.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.35f)
            )

            when {
                isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            MochyPulsingDotsLoaderPill(label = "جاري تحميل المقاطع…")
                        }
                        repeat(4) { idx ->
                            MochySkeletonTrackRow(
                                showDivider = idx < 3,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                }

                tracks.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "لم تظهر مقاطع مباشرة لهذه المجموعة",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "يمكنك البحث المباشر في يوتيوب للوصول إلى جميع مقاطع «${target.title}»",
                            fontFamily = CairoFontFamily,
                            fontSize = 13.sp,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            onClick = { onSearchMore(target.title) },
                            shape = CircleShape,
                            color = colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = colorScheme.onPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "بحث عن مقاطع أكثر",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp)
                    ) {
                        itemsIndexed(
                            items = tracks,
                            key = { idx, t -> "col_${target.remoteId}_${t.id}_$idx" }
                        ) { idx, track ->
                            val isActive = audioState.activeKey == track.id && audioState.isActive
                            MochyTrackListRow(
                                track = track,
                                isActive = isActive,
                                isPlaying = isActive && audioState.isPlaying,
                                isBuffering = isActive && audioState.isBuffering,
                                isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                                downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                showTrackNumber = idx + 1,
                                onPlay = { onPlayTrack(track, tracks) },
                                onToggleFavorite = { onToggleFavorite(track) },
                                onDownload = if (!track.isLiveStream) {
                                    { onDownloadTrack(track) }
                                } else {
                                    null
                                },
                                onOpenMenu = { onOpenTrackMenu(track, tracks) },
                                showDivider = idx < tracks.lastIndex,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                        item(key = "col_search_more_footer") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                TextButton(onClick = { onSearchMore(target.title) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "بحث عن مقاطع أكثر",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary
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

// =========================================================================
// Private Search UI Subcomponents (Mochy Airy Editorial Language)
// =========================================================================

@Composable
private fun MochySearchPillField(
    query: String,
    isFocused: Boolean,
    focusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f

    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused && isDark -> colorScheme.surfaceVariant.copy(alpha = 0.88f)
            isFocused -> colorScheme.surface
            isDark -> Color(0xFF141416)
            else -> colorScheme.surfaceVariant.copy(alpha = 0.76f)
        },
        animationSpec = tween(180),
        label = "searchPillBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) {
            colorScheme.primary.copy(alpha = 0.82f)
        } else {
            colorScheme.outlineVariant.copy(alpha = if (isDark) 0.42f else 0.55f)
        },
        animationSpec = tween(180),
        label = "searchPillBorder"
    )

    Surface(
        shape = CircleShape,
        color = bgColor,
        tonalElevation = 0.dp,
        modifier = modifier
            .height(48.dp)
            .border(
                width = if (isFocused) 1.4.dp else 0.8.dp,
                color = borderColor,
                shape = CircleShape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "بحث",
                tint = if (isFocused) colorScheme.primary else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "ابحث عن قصيدة، لطمية، مولد، سورة، بودكاست، أو رابط...",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontSize = 14.sp,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { onFocusChanged(it.isFocused) }
                        .testTag("mochy_search_input")
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.75f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "مسح البحث",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectLinkDetectedCard(
    track: AudioTrackItem,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    Surface(
        onClick = onPlay,
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.85f),
        modifier = modifier.border(
            width = 0.9.dp,
            color = colorScheme.primary.copy(alpha = 0.45f),
            shape = RoundedCornerShape(16.dp)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "تم اكتشاف رابط صوتي مباشر — اضغط للتشغيل",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${track.titleAr} • ${track.codecBadge ?: "صوت"}",
                    fontFamily = CairoFontFamily,
                    fontSize = 11.5.sp,
                    color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "تشغيل",
                tint = colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun SearchHistoryChip(
    text: String,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    Surface(
        shape = CircleShape,
        color = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.72f),
        modifier = Modifier
            .clip(CircleShape)
            .border(0.7.dp, colorScheme.outlineVariant.copy(alpha = 0.45f), CircleShape)
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "حذف من السجل",
                    tint = colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun UniversalTopicChip(
    label: String,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isDark) colorScheme.surfaceVariant.copy(alpha = 0.58f) else colorScheme.surface,
        modifier = Modifier.border(
            width = 0.75.dp,
            color = colorScheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.65f),
            shape = CircleShape
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MochyMoodCategoryTile(
    mood: MochyMoodCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val accent = Color(mood.accentHex)
    val interactionSource = remember { MutableInteractionSource() }

    val startTint = if (isDark) {
        lerp(colorScheme.surface, accent, 0.42f)
    } else {
        lerp(colorScheme.surface, accent, 0.16f)
    }
    val endTint = if (isDark) {
        lerp(Color(0xFF0E1115), accent, 0.72f)
    } else {
        lerp(colorScheme.surfaceVariant, accent, 0.36f)
    }
    val titleColor = if (isDark) Color.White else lerp(colorScheme.onSurface, accent, 0.25f)
    val subtitleColor = if (isDark) Color.White.copy(alpha = 0.76f) else colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = modifier
            .height(78.dp)
            .pressBounce(interactionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 0.75.dp,
                color = accent.copy(alpha = if (isDark) 0.36f else 0.26f),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(startTint, endTint)))
                .clipToBounds()
        ) {
            // Fanned layered cover art cleanly cropped on the trailing edge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 10.dp)
                    .size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .offset(x = (-10).dp, y = (-4).dp)
                        .graphicsLayer { rotationZ = -14f }
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = if (isDark) 0.55f else 0.38f))
                        .border(0.7.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                )
                Image(
                    painter = painterResource(mood.artworkRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer { rotationZ = 10f }
                        .clip(RoundedCornerShape(11.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(11.dp))
                )
            }

            // Editorial Title + Subtitle on the start side
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 13.dp, end = 58.dp, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = mood.titleAr,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mood.subtitleAr,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = subtitleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun SuggestionRowItem(
    text: String,
    isHistory: Boolean,
    showDivider: Boolean,
    onSelect: () -> Unit,
    onFillQuery: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(onClick = onSelect)
                .padding(start = 20.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isHistory) Icons.Filled.History else Icons.Filled.Search,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = text,
                fontFamily = CairoFontFamily,
                fontSize = 14.5.sp,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onFillQuery,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.NorthEast,
                    contentDescription = "تعبئة البحث",
                    tint = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.25f),
                modifier = Modifier.padding(start = 52.dp, end = 20.dp)
            )
        }
    }
}

@Composable
private fun MochySourceSegmentedBar(
    selectedSource: MochySearchSource,
    onSelectSource: (MochySearchSource) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f

    Row(
        modifier = modifier
            .height(36.dp)
            .clip(CircleShape)
            .background(colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.75f))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UniversalSourceOptions.forEach { (source, label) ->
            val selected = source == selectedSource
            val pillBg by animateColorAsState(
                targetValue = if (selected) colorScheme.primary else Color.Transparent,
                animationSpec = tween(170),
                label = "src_pill_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                animationSpec = tween(170),
                label = "src_pill_fg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(pillBg)
                    .clickable { onSelectSource(source) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MochyCompactFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(160),
        label = "flt_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            colorScheme.primary.copy(alpha = 0.65f)
        } else {
            colorScheme.outlineVariant.copy(alpha = if (isDark) 0.42f else 0.6f)
        },
        animationSpec = tween(160),
        label = "flt_border"
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier
            .height(32.dp)
            .border(
                width = if (selected) 1.1.dp else 0.75.dp,
                color = borderColor,
                shape = CircleShape
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 13.dp)
        ) {
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MochyTopResultCard(
    track: AudioTrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isFavorite: Boolean,
    isBrowseOnly: Boolean,
    onPrimaryAction: () -> Unit,
    onStartRadio: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onPrimaryAction,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        modifier = modifier
            .heightIn(min = 148.dp)
            .pressBounce(interactionSource, pressedScale = 0.985f)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 0.9.dp,
                color = colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Blurred Cover Art Backdrop
            MochyArtworkImage(
                track = track,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = 1.22f
                        scaleY = 1.22f
                    }
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(26.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                        } else {
                            Modifier
                        }
                    )
            )

            // Smooth Editorial Readability Scrim
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.45f),
                            0.55f to colorScheme.primary.copy(alpha = 0.28f),
                            1.0f to Color.Black.copy(alpha = 0.84f)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 148.dp)
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Crisp 80dp Cover Art
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        MochyArtworkImage(
                            track = track,
                            contentDescription = track.titleAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isBuffering) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    FluidWaveformBars(isPlaying = isPlaying, barColor = Color.White)
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colorScheme.primary.copy(alpha = 0.90f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "أبرز نتيجة",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onPrimary
                                )
                            }
                            if (isFavorite && !isBrowseOnly) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFFF4D67),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Text(
                            text = track.titleAr,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            lineHeight = 24.sp,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        val metaLine = buildString {
                            append(track.artistAr)
                            if (!track.isLiveStream && track.durationHintSec > 0) {
                                append(" • ")
                                append(formatMochyTimeAr(track.durationHintSec * 1000L))
                            } else if (track.isLiveStream) {
                                append(" • بث مباشر")
                            }
                        }
                        Text(
                            text = metaLine,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Clean Action Row: 46dp Circular Play/Pause + Compact Radio & More Icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isBrowseOnly) "اضغط لعرض المقاطع" else track.subtitleAr,
                        fontFamily = CairoFontFamily,
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isBrowseOnly) {
                            IconButton(
                                onClick = onStartRadio,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Radio,
                                    contentDescription = "راديو مشابه",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onOpenMenu,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = "المزيد",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Signature 46dp circular Play/Pause button
                        Surface(
                            onClick = onPrimaryAction,
                            shape = CircleShape,
                            color = colorScheme.primary,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when {
                                        isBrowseOnly -> Icons.AutoMirrored.Filled.QueueMusic
                                        isPlaying -> Icons.Filled.Pause
                                        else -> Icons.Filled.PlayArrow
                                    },
                                    contentDescription = if (isBrowseOnly) "عرض القائمة" else if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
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
private fun SearchSectionHeader(
    title: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = colorScheme.onBackground
        )
        Text(
            text = toArabicDigits(count),
            fontFamily = CairoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.primary
        )
    }
}

@Composable
private fun OnlineArtistCard(
    artist: AudioTrackItem,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(96.dp)
            .pressBounce(interactionSource, pressedScale = 0.96f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(colorScheme.surfaceVariant)
                .border(0.9.dp, colorScheme.outlineVariant.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            MochyArtworkImage(
                track = artist,
                contentDescription = artist.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(
            text = artist.titleAr,
            fontFamily = CairoFontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = artist.subtitleAr,
            fontFamily = CairoFontFamily,
            fontSize = 10.5.sp,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OnlinePlaylistCard(
    playlist: AudioTrackItem,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(136.dp)
            .pressBounce(interactionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(136.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(0.7.dp, colorScheme.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        ) {
            MochyArtworkImage(
                track = playlist,
                contentDescription = playlist.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.58f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Text(
            text = playlist.titleAr,
            fontFamily = CairoFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = playlist.subtitleAr,
            fontFamily = CairoFontFamily,
            fontSize = 11.sp,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MochySkeletonTrackRow(
    showDivider: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "mochy_skeleton")
    val shimmerAlpha = transition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .graphicsLayer { alpha = shimmerAlpha.value },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.surfaceVariant)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.7f))
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 0.6.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.24f),
                modifier = Modifier.padding(start = 74.dp, end = 14.dp)
            )
        }
    }
}

private fun isBrowseEntity(track: AudioTrackItem): Boolean =
    track.streamUrl.startsWith("mochy://yt/browse/") ||
        track.streamUrl.startsWith("mochy://yt/playlist/")

private fun resolveOnlineCollectionTarget(
    item: AudioTrackItem,
    forcedKind: OnlineCollectionKind? = null
): OnlineCollectionTarget? {
    val url = item.streamUrl
    return when {
        forcedKind == OnlineCollectionKind.PLAYLIST || url.startsWith("mochy://yt/playlist/") -> {
            val id = url.removePrefix("mochy://yt/playlist/")
                .removePrefix("mochy://yt/browse/")
                .ifBlank { item.id.removePrefix("yt_pl_").removePrefix("yt_card_") }
                .trim()
            if (id.isEmpty()) null else OnlineCollectionTarget(
                kind = OnlineCollectionKind.PLAYLIST,
                remoteId = id,
                title = item.titleAr,
                subtitle = item.subtitleAr.ifBlank { item.artistAr },
                coverTrack = item
            )
        }
        forcedKind == OnlineCollectionKind.CHANNEL || url.startsWith("mochy://yt/browse/") -> {
            val id = url.removePrefix("mochy://yt/browse/")
                .ifBlank { item.id.removePrefix("yt_artist_").removePrefix("yt_card_") }
                .trim()
            if (id.isEmpty()) null else {
                val looksLikePlaylist = forcedKind == null && (
                    id.startsWith("VL", ignoreCase = true) ||
                        id.startsWith("MPREb_", ignoreCase = true) ||
                        id.startsWith("OLAK", ignoreCase = true) ||
                        id.startsWith("PL", ignoreCase = true) ||
                        id.startsWith("RDCLAK", ignoreCase = true)
                    )
                OnlineCollectionTarget(
                    kind = if (looksLikePlaylist) OnlineCollectionKind.PLAYLIST else OnlineCollectionKind.CHANNEL,
                    remoteId = id,
                    title = item.titleAr,
                    subtitle = item.subtitleAr.ifBlank { item.artistAr },
                    coverTrack = item
                )
            }
        }
        else -> null
    }
}
