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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NorthWest
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.pressBounce
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.delay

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
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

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

    fun submitSearch(rawQuery: String, source: MochySearchSource = selectedSource) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return
        queryText = trimmed
        submittedQuery = trimmed
        selectedSource = source
        isSubmitted = true
        searchNonce++
        onSaveSearchQuery(trimmed)
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            val cleaned = initialQuery.trim()
            queryText = cleaned
            submittedQuery = cleaned
            selectedSource = MochySearchSource.ALL
            selectedFilter = MochySearchFilter.ALL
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
        if (isSubmitted || queryText.trim().isEmpty()) {
            emptyList()
        } else {
            MochyOnlineSearchEngine.searchLocalAndCatalog(
                query = queryText.trim(),
                filter = MochySearchFilter.ALL,
                localTracks = studioPrefs.localTracks,
                savedOnlineTracks = studioPrefs.savedOnlineTracks,
                downloadedIds = downloadedIds
            ).take(6)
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
        delay(220L)
        val fetched = MochyOnlineSearchEngine.fetchSuggestions(trimmed)
        suggestions = fetched
        isLoadingSuggestions = false
    }

    LaunchedEffect(isSubmitted, submittedQuery, selectedFilter, selectedSource, searchNonce) {
        if (!isSubmitted || submittedQuery.isBlank() || selectedSource == MochySearchSource.RAQEEM_LOCAL) {
            isSearchingOnline = false
            return@LaunchedEffect
        }
        isSearchingOnline = true
        onlineResponse = MochyOnlineSearchEngine.searchOnline(submittedQuery, selectedFilter)
        isSearchingOnline = false
    }

    val quickDiscoverTracks = remember { RaqeemAudioCatalog.quranSurahTracks.take(5) }
    val moodPairs = remember { RaqeemAudioCatalog.browseMoods.chunked(2) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .testTag("mochy_search_tab")
    ) {
        // Collapsing editorial header
        AnimatedVisibility(
            visible = !isSubmitted && queryText.isBlank(),
            enter = expandVertically(tween(220)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "البحث الشامل",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "ابحث عن أي سورة، دعاء، قصيدة، نشيد، محاضرة، أو مقطع صوتي",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }

        // Tactile rounded-pill Search Bar
        MochySearchPillField(
            query = queryText,
            isFocused = isSearchFocused,
            onQueryChange = { next ->
                queryText = next
                if (next.isBlank()) {
                    isSubmitted = false
                    submittedQuery = ""
                    onlineResponse = null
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
                suggestions = emptyList()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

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
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        when {
            // STATE 1: Browse Mode (empty query)
            !isSubmitted && queryText.isBlank() -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (studioPrefs.searchHistory.isNotEmpty()) {
                        item(key = "search_history_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "عمليات البحث الأخيرة",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onBackground
                                    )
                                    TextButton(
                                        onClick = onClearSearchHistory,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "مسح السجل",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorScheme.primary
                                        )
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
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

                    item(key = "moods_header") {
                        Text(
                            text = "الأجواء والتصنيفات",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }

                    items(
                        items = moodPairs,
                        key = { pair -> pair.joinToString("_") { it.id } }
                    ) { rowMoods ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowMoods.forEach { mood ->
                                MochyMoodCategoryTile(
                                    mood = mood,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedFilter = MochySearchFilter.ALL
                                        submitSearch(mood.query, MochySearchSource.ALL)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowMoods.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    item(key = "quick_discover_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 18.dp, top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "اقتراحات سريعة للاستماع",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = colorScheme.onBackground
                            )
                            TextButton(
                                onClick = {
                                    quickDiscoverTracks.firstOrNull()?.let { first ->
                                        onPlayTrack(first, quickDiscoverTracks)
                                    }
                                }
                            ) {
                                Text(
                                    text = "تشغيل الكل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    items(
                        items = quickDiscoverTracks,
                        key = { "quick_${it.id}" }
                    ) { track ->
                        val isActive = audioState.activeKey == track.id && audioState.isActive
                        MochyTrackListRow(
                            track = track,
                            isActive = isActive,
                            isPlaying = isActive && audioState.isPlaying,
                            isBuffering = isActive && audioState.isBuffering,
                            isFavorite = track.id in studioPrefs.favoriteTrackIds,
                            isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                            downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                            onPlay = { onPlayTrack(track, quickDiscoverTracks) },
                            onToggleFavorite = { onToggleFavorite(track) },
                            onDownload = if (!track.isLocal && !track.isLiveStream) {
                                { onDownloadTrack(track) }
                            } else {
                                null
                            },
                            onOpenMenu = {
                                menuTrack = track
                                menuQueueContext = quickDiscoverTracks
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            // STATE 2: Live Typing Suggestions Mode
            !isSubmitted -> {
                val matchingHistory = remember(queryText, studioPrefs.searchHistory) {
                    val q = queryText.trim()
                    if (q.isEmpty()) emptyList()
                    else studioPrefs.searchHistory.filter { it.contains(q, ignoreCase = true) }.take(4)
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (liveLocalHits.isNotEmpty()) {
                        item(key = "live_local_header") {
                            Text(
                                text = "من مكتبتك وتطبيق رقيم",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                            )
                        }
                        items(
                            items = liveLocalHits,
                            key = { "live_local_${it.id}" }
                        ) { track ->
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
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    if (matchingHistory.isNotEmpty()) {
                        item(key = "live_history_header") {
                            Text(
                                text = "من سجل بحثك",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 6.dp)
                            )
                        }
                        items(
                            items = matchingHistory,
                            key = { "match_hist_$it" }
                        ) { hist ->
                            SuggestionRowItem(
                                text = hist,
                                isHistory = true,
                                onSelect = { submitSearch(hist) },
                                onFillQuery = { queryText = hist }
                            )
                        }
                    }

                    if (isLoadingSuggestions && suggestions.isEmpty()) {
                        item(key = "sug_loading") {
                            LinearProgressIndicator(
                                color = colorScheme.primary,
                                trackColor = colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }

                    if (suggestions.isNotEmpty()) {
                        item(key = "online_sug_header") {
                            Text(
                                text = "اقتراحات البحث",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 4.dp)
                            )
                        }
                        items(
                            items = suggestions,
                            key = { "sug_$it" }
                        ) { sug ->
                            SuggestionRowItem(
                                text = sug,
                                isHistory = false,
                                onSelect = { submitSearch(sug) },
                                onFillQuery = { queryText = sug }
                            )
                        }
                    }

                    item(key = "submit_search_cta") {
                        SoftNeumorphCard(
                            cornerRadius = 18.dp,
                            surfaceColor = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.72f),
                            accentRim = colorScheme.primary,
                            onClick = { submitSearch(queryText) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                        text = "ابحث عن «${queryText.trim()}»",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "البحث في الإنترنت ومكتبة رقيم معاً",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // STATE 3: Submitted Search Results Mode
            else -> {
                val showLocal = selectedSource != MochySearchSource.ONLINE
                val showOnline = selectedSource != MochySearchSource.RAQEEM_LOCAL
                val onlineTracks = if (showOnline) onlineResponse?.tracks.orEmpty() else emptyList()
                val onlineArtists = if (showOnline) onlineResponse?.artists.orEmpty() else emptyList()
                val onlinePlaylists = if (showOnline) onlineResponse?.playlists.orEmpty() else emptyList()
                val localTracks = if (showLocal) submittedLocalHits else emptyList()

                val topResult: AudioTrackItem? = when (selectedSource) {
                    MochySearchSource.RAQEEM_LOCAL -> localTracks.firstOrNull()
                    MochySearchSource.ONLINE -> onlineResponse?.topResult ?: onlineTracks.firstOrNull()
                    MochySearchSource.ALL -> {
                        if (selectedFilter == MochySearchFilter.SURAHS && localTracks.isNotEmpty()) {
                            localTracks.first()
                        } else {
                            onlineResponse?.topResult
                                ?: onlineTracks.firstOrNull()
                                ?: localTracks.firstOrNull()
                        }
                    }
                }

                val remainingOnlineTracks = remember(onlineTracks, topResult) {
                    if (topResult != null) onlineTracks.filterNot { it.id == topResult.id } else onlineTracks
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Source Chips Row
                    item(key = "source_chips") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(MochySearchSource.entries, key = { it.id }) { src ->
                                val selected = src == selectedSource
                                MochyFilterPill(
                                    label = src.labelAr,
                                    selected = selected,
                                    emphasized = true,
                                    onClick = {
                                        if (selectedSource != src) {
                                            selectedSource = src
                                            if (src != MochySearchSource.RAQEEM_LOCAL && onlineResponse == null) {
                                                searchNonce++
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Filter Chips Row
                    item(key = "filter_chips") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(MochySearchFilter.entries, key = { it.id }) { flt ->
                                MochyFilterPill(
                                    label = flt.labelAr,
                                    selected = flt == selectedFilter,
                                    emphasized = false,
                                    onClick = {
                                        if (selectedFilter != flt) {
                                            selectedFilter = flt
                                            searchNonce++
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Top Result Blurred Hero Card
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
                                        submitSearch(topResult.titleAr, MochySearchSource.ONLINE)
                                    } else {
                                        val queue = (listOf(topResult) + remainingOnlineTracks + localTracks).distinctBy { it.id }
                                        onPlayTrack(topResult, queue)
                                    }
                                },
                                onStartRadio = {
                                    if (isBrowseOnly) {
                                        submitSearch(topResult.titleAr, MochySearchSource.ONLINE)
                                    } else {
                                        onStartRadio(topResult)
                                    }
                                },
                                onToggleFavorite = { onToggleFavorite(topResult) },
                                onOpenMenu = {
                                    if (!isBrowseOnly) {
                                        menuTrack = topResult
                                        menuQueueContext = (listOf(topResult) + remainingOnlineTracks + localTracks).distinctBy { it.id }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Online loading skeleton
                    if (showOnline && isSearchingOnline && onlineTracks.isEmpty()) {
                        item(key = "online_skeleton_header") {
                            Text(
                                text = "جاري البحث عبر الإنترنت…",
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                        items(4, key = { "skel_$it" }) {
                            MochySkeletonTrackRow(
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Offline / Error Banner (local hits remain visible!)
                    val errMsg = onlineResponse?.errorMessage
                    if (showOnline && !isSearchingOnline && errMsg != null) {
                        item(key = "online_error_banner") {
                            SoftNeumorphCard(
                                cornerRadius = 18.dp,
                                surfaceColor = colorScheme.errorContainer.copy(alpha = if (isDark) 0.35f else 0.65f),
                                accentRim = colorScheme.error,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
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
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = errMsg,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (localTracks.isNotEmpty()) {
                                            Text(
                                                text = "تم عرض النتائج المحلية وكتالوج رقيم بالأسفل",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { searchNonce++ },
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
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "إعادة",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colorScheme.onPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Local & Raqeem Section
                    if (localTracks.isNotEmpty()) {
                        item(key = "local_results_header") {
                            SearchSectionHeader(
                                title = "نتائج رقيم ومكتبتك",
                                count = localTracks.size,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                        items(
                            items = localTracks,
                            key = { "loc_res_${it.id}" }
                        ) { track ->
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
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Online Internet Tracks Section
                    if (remainingOnlineTracks.isNotEmpty()) {
                        item(key = "online_results_header") {
                            SearchSectionHeader(
                                title = "نتائج البحث عبر الإنترنت",
                                count = remainingOnlineTracks.size,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                        items(
                            items = remainingOnlineTracks,
                            key = { "yt_res_${it.id}" }
                        ) { track ->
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
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Online Artists / Reciters Shelf
                    if (onlineArtists.isNotEmpty()) {
                        item(key = "artists_shelf") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SearchSectionHeader(
                                    title = "قراء وفنانون",
                                    count = onlineArtists.size,
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(onlineArtists, key = { "art_${it.id}" }) { artist ->
                                        OnlineArtistCard(
                                            artist = artist,
                                            onClick = {
                                                selectedFilter = MochySearchFilter.ALL
                                                submitSearch(artist.titleAr, MochySearchSource.ALL)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Online Playlists Shelf
                    if (onlinePlaylists.isNotEmpty()) {
                        item(key = "playlists_shelf") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SearchSectionHeader(
                                    title = "قوائم تشغيل مقترحة",
                                    count = onlinePlaylists.size,
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(onlinePlaylists, key = { "pl_${it.id}" }) { pl ->
                                        OnlinePlaylistCard(
                                            playlist = pl,
                                            onClick = {
                                                selectedFilter = MochySearchFilter.SONGS
                                                submitSearch(pl.titleAr, MochySearchSource.ONLINE)
                                            }
                                        )
                                    }
                                }
                            }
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
                            SoftNeumorphCard(
                                cornerRadius = 22.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Search,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Text(
                                        text = "لم نعثر على نتائج مطابقة",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = colorScheme.onSurface
                                    )
                                    Text(
                                        text = "جرّب كلمات بحث أخرى أو اختر تصفية «الكل» للبحث الشامل",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    if (selectedFilter != MochySearchFilter.ALL || selectedSource != MochySearchSource.ALL) {
                                        Surface(
                                            onClick = {
                                                selectedFilter = MochySearchFilter.ALL
                                                selectedSource = MochySearchSource.ALL
                                                searchNonce++
                                            },
                                            shape = CircleShape,
                                            color = colorScheme.primary
                                        ) {
                                            Text(
                                                text = "عرض كل النتائج",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colorScheme.onPrimary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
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
// Public Reusable Mochy Track Row (Shared by Search, Home & Library)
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
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val rowSurface = if (isActive) {
        colorScheme.primaryContainer.copy(alpha = if (isDark) 0.42f else 0.52f)
    } else {
        colorScheme.surface
    }

    SoftNeumorphCard(
        cornerRadius = 18.dp,
        surfaceColor = rowSurface,
        accentRim = if (isActive) colorScheme.primary else null,
        onClick = onPlay,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Optional Surah / Track index badge
            if (showTrackNumber != null) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (isActive) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = 0.85f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = toArabicDigits(showTrackNumber),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // 52dp Rounded Artwork + Active Fluid Waveform Overlay
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        width = if (isActive) 1.5.dp else 0.6.dp,
                        color = if (isActive) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp)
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
                            .background(Color.Black.copy(alpha = 0.48f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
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

            // Title + Metadata Badges + Artist + Duration
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = track.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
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
                                .background(Color(0xFFE53935).copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            PulsingLiveDot(color = Color(0xFFE53935), size = 5.dp)
                            Text(
                                text = "مباشر",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE53935)
                            )
                        }
                    } else if (isDownloaded || track.isLocal) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colorScheme.primary.copy(alpha = 0.14f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = if (track.isLocal) "محلي" else "محفوظ",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                        }
                    }

                    val badge = track.codecBadge?.takeIf { it.isNotBlank() && !track.isLiveStream }
                    if (badge != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(colorScheme.surfaceVariant)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = track.artistAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (!track.isLiveStream && track.durationHintSec > 0) {
                        Text(
                            text = "• ${formatMochyTimeAr(track.durationHintSec * 1000L)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                }
            }

            // Trailing quick controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                        tint = if (isFavorite) Color(0xFFE53935) else colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        modifier = Modifier.size(19.dp)
                    )
                }

                if (onDownload != null && !track.isLocal && !track.isLiveStream) {
                    IconButton(
                        onClick = onDownload,
                        modifier = Modifier.size(34.dp)
                    ) {
                        when {
                            downloadProgress != null -> {
                                Box(contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        progress = { downloadProgress.coerceIn(0.06f, 1f) },
                                        color = colorScheme.primary,
                                        trackColor = colorScheme.surfaceVariant,
                                        strokeWidth = 2.2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            isDownloaded -> {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = "محفوظ بدون إنترنت",
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Filled.CloudDownload,
                                    contentDescription = "حفظ بدون إنترنت",
                                    tint = colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                trailingExtraAction?.invoke()

                if (onOpenMenu != null) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "خيارات المقطع",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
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
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Track Header Summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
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
                Column(modifier = Modifier.weight(1f)) {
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
                        text = track.artistAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(4.dp))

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
                        "جاري الحفظ (${toArabicDigits((downloadProgress * 100).toInt())}%)"
                    isDownloaded -> "محفوظ للاستماع بدون إنترنت"
                    else -> "حفظ بدون إنترنت"
                }
                SheetActionItem(
                    icon = if (isDownloaded) Icons.Filled.CloudDone else Icons.Filled.CloudDownload,
                    label = dlLabel,
                    tint = if (isDownloaded) colorScheme.primary else colorScheme.onSurface,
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
                    color = colorScheme.outlineVariant.copy(alpha = 0.45f),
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
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = tint
        )
    }
}

// =========================================================================
// Private Search UI Subcomponents
// =========================================================================

@Composable
private fun MochySearchPillField(
    query: String,
    isFocused: Boolean,
    onQueryChange: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.7f),
        animationSpec = tween(180),
        label = "searchBorderColor"
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = modifier
            .height(54.dp)
            .border(
                width = if (isFocused) 1.6.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(28.dp)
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
                modifier = Modifier.size(22.dp)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "ابحث عن سورة، قارئ، دعاء، قصيدة، أو الصق رابطاً…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { onFocusChanged(it.isFocused) }
                        .testTag("mochy_search_input")
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "مسح البحث",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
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
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        surfaceColor = colorScheme.primaryContainer,
        accentRim = colorScheme.primary,
        onClick = onPlay,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "تم اكتشاف رابط صوتي مباشر — اضغط للتشغيل",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${track.titleAr} • ${track.codecBadge ?: "صوت"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "تشغيل",
                tint = colorScheme.primary,
                modifier = Modifier.size(26.dp)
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
    Surface(
        shape = CircleShape,
        color = colorScheme.surfaceVariant.copy(alpha = 0.72f),
        modifier = Modifier
            .clip(CircleShape)
            .border(0.8.dp, colorScheme.outlineVariant.copy(alpha = 0.55f), CircleShape)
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
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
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
private fun MochyMoodCategoryTile(
    mood: MochyMoodCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(mood.accentHex)
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = modifier
            .height(86.dp)
            .pressBounce(interactionSource, pressedScale = 0.965f)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 0.9.dp,
                color = accent.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(mood.artworkRes),
                contentDescription = mood.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Black.copy(alpha = 0.78f),
                            0.65f to accent.copy(alpha = 0.62f),
                            1.0f to Color.Black.copy(alpha = 0.48f)
                        )
                    )
            )
            // Signature Mochy start accent stripe
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = mood.titleAr,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mood.subtitleAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.84f),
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
    onSelect: () -> Unit,
    onFillQuery: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (isHistory) Icons.Filled.History else Icons.Filled.Search,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onFillQuery,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.NorthWest,
                contentDescription = "تعبئة البحث",
                tint = colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MochyFilterPill(
    label: String,
    selected: Boolean,
    emphasized: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val bgColor = when {
        selected && emphasized -> colorScheme.primary
        selected -> colorScheme.primaryContainer
        else -> colorScheme.surface
    }
    val contentColor = when {
        selected && emphasized -> colorScheme.onPrimary
        selected -> colorScheme.onPrimaryContainer
        else -> colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier.border(
            width = if (selected) 1.2.dp else 0.8.dp,
            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.65f),
            shape = CircleShape
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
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
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onPrimaryAction,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = modifier
            .height(186.dp)
            .pressBounce(interactionSource, pressedScale = 0.98f)
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = 1.dp,
                color = colorScheme.primary.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Blurred artwork backdrop (API 31+ blur with crisp dark gradient fallback on API 24-30)
            MochyArtworkImage(
                track = track,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.18f
                        scaleY = 1.18f
                    }
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(26.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                        } else {
                            Modifier
                        }
                    )
            )

            // Editorial readability scrim blended with theme primary
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.46f),
                            0.55f to colorScheme.primary.copy(alpha = 0.34f),
                            1.0f to Color.Black.copy(alpha = 0.86f)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 92dp crisp foreground cover
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.2.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(18.dp)),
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
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    FluidWaveformBars(isPlaying = isPlaying, barColor = Color.White)
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colorScheme.secondary.copy(alpha = 0.90f))
                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "أفضل نتيجة",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSecondary
                                )
                            }
                            track.codecBadge?.takeIf { it.isNotBlank() }?.let { badge ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Text(
                            text = track.titleAr,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 25.sp,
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
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Bottom Action Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Signature circular/pill Play/Pause FAB
                        Surface(
                            onClick = onPrimaryAction,
                            shape = CircleShape,
                            color = colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        isBrowseOnly -> Icons.Filled.Search
                                        isPlaying -> Icons.Filled.Pause
                                        else -> Icons.Filled.PlayArrow
                                    },
                                    contentDescription = null,
                                    tint = colorScheme.onPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = when {
                                        isBrowseOnly -> "تصفح"
                                        isPlaying -> "إيقاف مؤقت"
                                        else -> "تشغيل"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onPrimary
                                )
                            }
                        }

                        if (!isBrowseOnly) {
                            Surface(
                                onClick = onStartRadio,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Radio,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "راديو مشابه",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    if (!isBrowseOnly) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f))
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "المفضلة",
                                    tint = if (isFavorite) Color(0xFFFF4D67) else Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = onOpenMenu,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = "المزيد",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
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
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(colorScheme.primaryContainer.copy(alpha = 0.7f))
                .padding(horizontal = 9.dp, vertical = 2.dp)
        ) {
            Text(
                text = toArabicDigits(count),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun OnlineArtistCard(
    artist: AudioTrackItem,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        onClick = onClick,
        modifier = Modifier.width(116.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primaryContainer)
                    .border(1.4.dp, colorScheme.primary.copy(alpha = 0.4f), CircleShape),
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
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = artist.subtitleAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OnlinePlaylistCard(
    playlist: AudioTrackItem,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        onClick = onClick,
        modifier = Modifier.width(146.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            MochyArtworkImage(
                track = playlist,
                contentDescription = playlist.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Text(
                text = playlist.titleAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = playlist.subtitleAr,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MochySkeletonTrackRow(
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "mochy_skeleton")
    val shimmerAlpha = transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )

    SoftNeumorphCard(
        cornerRadius = 18.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .graphicsLayer { alpha = shimmerAlpha.value },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.surfaceVariant)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(13.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.7f))
                )
            }
        }
    }
}

private fun isBrowseEntity(track: AudioTrackItem): Boolean =
    track.streamUrl.startsWith("mochy://yt/browse/") ||
        track.streamUrl.startsWith("mochy://yt/playlist/")
