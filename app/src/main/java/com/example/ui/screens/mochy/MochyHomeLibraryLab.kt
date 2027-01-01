package com.example.ui.screens.mochy

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OfflineQuranStore
import com.example.data.seed.CuratedMixCollection
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioEqPreset
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackItem
import com.example.domain.MochyBackgroundStyle
import com.example.domain.MochyBottomBarStyle
import com.example.domain.MochyCoverStyle
import com.example.domain.MochyPlaylist
import com.example.domain.MochyReverbPreset
import com.example.domain.MochySeekBarStyle
import com.example.domain.MochySpatialMode
import com.example.domain.MochyTransportLayout
import com.example.domain.toArabicDigits
import com.example.service.AudioFxEngine
import com.example.service.AudioFxState
import com.example.service.AudioPlaybackState
import com.example.service.OfflineAudioDownloadManager
import com.example.service.mochy.MochyAudioTap
import com.example.service.mochy.MochyEqBand
import com.example.service.mochy.MochyResponseCurve
import com.example.service.mochy.MochySpectrumAnalyzer
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.pressBounce
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.roundToInt

// =========================================================================
// 1. EDITORIAL HOME TAB
// =========================================================================

private val HomeQuickDiscoveryChips = listOf(
    "لطميات حسينية",
    "مواليد أهل البيت",
    "باسم الكربلائي",
    "قصائد",
    "أدعية ومناجاة",
    "تلاوات",
    "محاضرات",
    "بودكاست"
)

@Composable
fun MochyHomeTab(
    audioState: AudioPlaybackState,
    studioPrefs: AudioStudioPreferences,
    downloadedIds: Set<String>,
    downloadProgress: Map<String, Float>,
    onPlayTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onEnqueueNext: (AudioTrackItem) -> Unit,
    onAddToQueueEnd: (AudioTrackItem) -> Unit,
    onStartRadio: (AudioTrackItem) -> Unit,
    onToggleFavorite: (AudioTrackItem) -> Unit,
    onAddToPlaylistRequest: (AudioTrackItem) -> Unit,
    onDownloadTrack: (AudioTrackItem) -> Unit,
    onOpenSearchWithQuery: (String) -> Unit,
    onJumpToLibrarySubTab: (Int) -> Unit,
    onOpenPlayerFull: () -> Unit,
    onCreatePlaylistWithTracks: ((String, String, List<AudioTrackItem>) -> Unit)? = null,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val haptic = LocalHapticFeedback.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listBottomPadding = 168.dp + navBottom

    val context = LocalContext.current
    val batchStatus by OfflineAudioDownloadManager.batchStatus.collectAsState()
    val failedBatchCount by OfflineAudioDownloadManager.failedBatchCount.collectAsState()
    val mixes = remember { RaqeemAudioCatalog.curatedMixes }
    val liveRadios = remember { RaqeemAudioCatalog.liveRadioTracks }
    val duaTracks = remember { RaqeemAudioCatalog.duaZiyaratTracks }
    val smartPlaylists = remember(studioPrefs, downloadedIds) {
        buildSmartPlaylists(studioPrefs, downloadedIds, Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    }
    val featuredPicks = remember {
        RaqeemAudioCatalog.quranSurahTracks.take(4) + RaqeemAudioCatalog.adhanTracks.take(2)
    }

    val firstFavoriteTrack = remember(
        studioPrefs.favoriteTrackIds,
        studioPrefs.savedOnlineTracks,
        studioPrefs.localTracks,
        studioPrefs.recentTracks
    ) {
        studioPrefs.favoriteTrackIds.firstNotNullOfOrNull { resolveTrackAcrossAllSources(it, studioPrefs) }
    }
    val firstDownloadedTrack = remember(downloadedIds, studioPrefs) {
        resolveDownloadedTracksAcrossAllSources(downloadedIds, studioPrefs).firstOrNull()
    }

    var menuTrack by remember { mutableStateOf<AudioTrackItem?>(null) }
    var menuQueueContext by remember { mutableStateOf<List<AudioTrackItem>>(emptyList()) }

    val pagerState = rememberPagerState(pageCount = { mixes.size })
    LaunchedEffect(pagerState, mixes.size) {
        if (mixes.size <= 1) return@LaunchedEffect
        while (isActive) {
            delay(5_500L)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % mixes.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("mochy_home_tab"),
        contentPadding = PaddingValues(top = 0.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Single Clean Editorial Top Bar
        item(key = "home_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MochyCircleBackButton(onClick = onBack)

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "استوديو رقيم",
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        color = colorScheme.onBackground,
                        maxLines = 1
                    )
                    Text(
                        text = "أهلاً بك في استوديو رقيم • استمع لما تحب بجودة عالية",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.5.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = { onOpenSearchWithQuery("") },
                    shape = CircleShape,
                    color = if (isDark) colorScheme.surfaceVariant.copy(alpha = 0.65f) else colorScheme.surface,
                    modifier = Modifier
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "البحث الشامل",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Universal Quick Discovery Chips (1-tap live YouTube search)
        item(key = "home_quick_discovery") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HomeQuickDiscoveryChips, key = { "hq_$it" }) { chip ->
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenSearchWithQuery(chip)
                        },
                        shape = CircleShape,
                        color = if (isDark) {
                            colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        } else {
                            colorScheme.surface
                        },
                    ) {
                        Text(
                            text = chip,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Responsive Mochy Hop-In Grid (single 4-column bar on tablets, compact 2x2 on phones)
        item(key = "hop_in_grid") {
            val latestTrack = studioPrefs.recentTracks.firstOrNull()?.track
            val homeMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
            val tile1: @Composable (Modifier) -> Unit = { mod ->
                HopInFlushTile(
                    title = latestTrack?.titleAr ?: "مواصلة الاستماع",
                    subtitle = if (audioState.isActive) "يعمل الآن" else latestTrack?.artistAr ?: "استمع لما تحب",
                    artworkTrack = latestTrack ?: featuredPicks.firstOrNull(),
                    fallbackIcon = Icons.Filled.PlayArrow,
                    accentColor = colorScheme.primary,
                    isPlayingBadge = audioState.isActive && audioState.isPlaying,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (audioState.isActive) {
                            onOpenPlayerFull()
                        } else if (latestTrack != null) {
                            onPlayTrack(latestTrack, studioPrefs.recentTracks.map { it.track })
                        } else {
                            featuredPicks.firstOrNull()?.let { onPlayTrack(it, featuredPicks) }
                        }
                    },
                    modifier = mod
                )
            }
            val tile2: @Composable (Modifier) -> Unit = { mod ->
                HopInFlushTile(
                    title = "المفضلة",
                    subtitle = "${toArabicDigits(studioPrefs.favoriteTrackIds.size)} مقطع",
                    artworkTrack = firstFavoriteTrack,
                    fallbackIcon = Icons.Filled.Favorite,
                    accentColor = Color(0xFFE53935),
                    onClick = { onJumpToLibrarySubTab(0) },
                    modifier = mod
                )
            }
            val tile3: @Composable (Modifier) -> Unit = { mod ->
                HopInFlushTile(
                    title = "المحفوظات",
                    subtitle = "${toArabicDigits(downloadedIds.size)} بدون إنترنت",
                    artworkTrack = firstDownloadedTrack,
                    fallbackIcon = Icons.Filled.CloudDone,
                    accentColor = colorScheme.secondary,
                    onClick = { onJumpToLibrarySubTab(2) },
                    modifier = mod
                )
            }
            val tile4: @Composable (Modifier) -> Unit = { mod ->
                HopInFlushTile(
                    title = "البحث الشامل",
                    subtitle = "قصائد، لطميات، بودكاست",
                    artworkTrack = null,
                    fallbackIcon = Icons.Filled.Search,
                    accentColor = colorScheme.tertiary,
                    onClick = { onOpenSearchWithQuery("") },
                    modifier = mod
                )
            }

            if (homeMetrics.gridColumns >= 3 && !homeMetrics.isLargeFont) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    tile1(Modifier.weight(1f))
                    tile2(Modifier.weight(1f))
                    tile3(Modifier.weight(1f))
                    tile4(Modifier.weight(1f))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        tile1(Modifier.weight(1f))
                        tile2(Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        tile3(Modifier.weight(1f))
                        tile4(Modifier.weight(1f))
                    }
                }
            }
        }

        // Hero Carousel (228dp, 24dp corner — single showcase, zero duplicate shelf!)
        item(key = "hero_carousel") {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val mix = mixes[page]
                    val isMixPlaying = audioState.isActive &&
                        mix.tracks.any { it.id == audioState.activeKey } &&
                        audioState.isPlaying
                    MochyHeroMixCard(
                        mix = mix,
                        isPlaying = isMixPlaying,
                        onPlayMix = {
                            mix.tracks.firstOrNull()?.let { first ->
                                onPlayTrack(first, mix.tracks)
                            }
                        },
                        onShuffleMix = {
                            if (mix.tracks.isNotEmpty()) {
                                val shuffled = mix.tracks.shuffled()
                                onPlayTrack(shuffled.first(), shuffled)
                            }
                        }
                    )
                }

                // Animated pill page indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(mixes.size) { index ->
                        val selected = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (selected) 22.dp else 6.dp,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                            label = "hero_dot_w"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(
                                    if (selected) colorScheme.primary
                                    else colorScheme.outlineVariant.copy(alpha = 0.65f)
                                )
                        )
                    }
                }
            }
        }

        // Batch Download Progress / Retry Failed Banner (when active)
        if (batchStatus != null || failedBatchCount > 0) {
            item(key = "home_batch_banner") {
                BatchDownloadRetryBanner(
                    batchStatus = batchStatus,
                    failedBatchCount = failedBatchCount,
                    onRetryFailed = { OfflineAudioDownloadManager.retryFailedBatch(context) },
                    onCancelBatch = { OfflineAudioDownloadManager.cancelBatchDownload() },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // Automatic Smart Playlists Carousel
        if (smartPlaylists.isNotEmpty()) {
            item(key = "home_smart_playlists") {
                SmartPlaylistsCarousel(
                    smartPlaylists = smartPlaylists,
                    onPlaySmartPlaylist = { smart ->
                        smart.tracks.firstOrNull()?.let { first ->
                            onPlayTrack(first, smart.tracks)
                        }
                    },
                    onDownloadSmartPlaylist = { smart ->
                        val items = smart.tracks
                            .filterNot { it.isLiveStream || it.isLocal }
                            .map { it.id to it.streamUrl }
                        OfflineAudioDownloadManager.startBatchDownload(
                            context = context,
                            labelAr = smart.titleAr,
                            items = items
                        )
                    },
                    onSaveSmartPlaylistAsCustom = onCreatePlaylistWithTracks?.let { creator ->
                        { smart ->
                            creator(smart.titleAr, smart.subtitleAr, smart.tracks)
                            Toast.makeText(
                                context,
                                "تم حفظ «${smart.titleAr}» في قوائمك المخصصة ✓",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }
        }

        // Curated Dua & Ziyarat Audio Library Shelf (linked directly to full Arabic text)
        item(key = "home_dua_ziyarat_shelf") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeSectionHeader(
                    title = "أدعية وزيارات مسموعة",
                    actionLabel = "تحميل الكل",
                    onAction = {
                        OfflineAudioDownloadManager.startBatchDownload(
                            context = context,
                            labelAr = "الأدعية والزيارات",
                            items = duaTracks.map { it.id to it.streamUrl }
                        )
                    }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(duaTracks, key = { "home_dua_${it.id}" }) { track ->
                        val isActive = audioState.activeKey == track.id && audioState.isActive
                        val isSaved = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds)
                        Surface(
                            onClick = { onPlayTrack(track, duaTracks) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isActive) {
                                colorScheme.primary.copy(alpha = 0.18f)
                            } else if (isDark) {
                                colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            } else {
                                colorScheme.surface
                            },
                            modifier = Modifier
                                .width(196.dp)
                                .testTag("home_dua_card_${track.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    ) {
                                        MochyArtworkImage(
                                            track = track,
                                            contentDescription = track.titleAr,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.titleAr,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isSaved) "${track.artistAr} • محفوظة" else track.artistAr,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            color = if (isSaved) colorScheme.primary else colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = track.subtitleAr,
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

        // Keep Listening (136dp borderless 22dp-rounded square covers)
        if (studioPrefs.recentTracks.isNotEmpty()) {
            item(key = "keep_listening_section") {
                val recentList = remember(studioPrefs.recentTracks) {
                    studioPrefs.recentTracks.take(12)
                }
                val recentQueue = remember(recentList) { recentList.map { it.track } }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeSectionHeader(
                        title = "مواصلة الاستماع",
                        actionLabel = "السجل",
                        onAction = { onJumpToLibrarySubTab(5) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(recentList, key = { "recent_${it.track.id}" }) { entry ->
                            val isActive = audioState.activeKey == entry.track.id && audioState.isActive
                            MochySquareCoverCard(
                                track = entry.track,
                                badgeText = if (entry.playCount > 1) "${toArabicDigits(entry.playCount)}×" else null,
                                isActive = isActive,
                                isPlaying = isActive && audioState.isPlaying,
                                onClick = { onPlayTrack(entry.track, recentQueue) },
                                onOpenMenu = {
                                    menuTrack = entry.track
                                    menuQueueContext = recentQueue
                                }
                            )
                        }
                    }
                }
            }
        }

        // From Your Online Searches (savedOnlineTracks or clean 1-tap Search CTA)
        item(key = "online_searches_section") {
            val savedOnline = remember(studioPrefs.savedOnlineTracks) {
                studioPrefs.savedOnlineTracks.take(14)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeSectionHeader(
                    title = "مقاطعك من الإنترنت",
                    actionLabel = "بحث جديد",
                    onAction = { onOpenSearchWithQuery("") }
                )
                if (savedOnline.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(savedOnline, key = { "saved_yt_${it.id}" }) { track ->
                            val isActive = audioState.activeKey == track.id && audioState.isActive
                            MochySquareCoverCard(
                                track = track,
                                badgeText = null,
                                isActive = isActive,
                                isPlaying = isActive && audioState.isPlaying,
                                onClick = { onPlayTrack(track, savedOnline) },
                                onOpenMenu = {
                                    menuTrack = track
                                    menuQueueContext = savedOnline
                                }
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = { onOpenSearchWithQuery("") },
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.48f else 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "ابحث عن قصائد ولطميات ومقاطع",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "باسم الكربلائي، مواليد، أدعية، محاضرات، بودكاست، وأي مقطع من يوتيوب",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.5.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "بحث",
                                    tint = colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 24/7 Live Radio Stations
        item(key = "live_radio_section") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeSectionHeader(
                    title = "إذاعات مباشرة ٢٤/٧",
                    actionLabel = null,
                    onAction = null
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(liveRadios, key = { "radio_${it.id}" }) { radio ->
                        val isActive = audioState.activeKey == radio.id && audioState.isActive
                        LiveRadioMochyCard(
                            track = radio,
                            isActive = isActive,
                            isPlaying = isActive && audioState.isPlaying,
                            isBuffering = isActive && audioState.isBuffering,
                            onClick = { onPlayTrack(radio, liveRadios) }
                        )
                    }
                }
            }
        }

        // Featured Picks (Borderless Editorial Track List)
        item(key = "featured_picks_section") {
            Column(modifier = Modifier.fillMaxWidth()) {
                HomeSectionHeader(
                    title = "مختارات مميزة",
                    actionLabel = "تشغيل الكل",
                    onAction = {
                        featuredPicks.firstOrNull()?.let { onPlayTrack(it, featuredPicks) }
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                featuredPicks.forEachIndexed { idx, track ->
                    val isActive = audioState.activeKey == track.id && audioState.isActive
                    MochyTrackListRow(
                        track = track,
                        isActive = isActive,
                        isPlaying = isActive && audioState.isPlaying,
                        isBuffering = isActive && audioState.isBuffering,
                        isFavorite = track.id in studioPrefs.favoriteTrackIds,
                        isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                        downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                        onPlay = { onPlayTrack(track, featuredPicks) },
                        onToggleFavorite = { onToggleFavorite(track) },
                        onDownload = if (!track.isLocal && !track.isLiveStream) {
                            { onDownloadTrack(track) }
                        } else {
                            null
                        },
                        onOpenMenu = {
                            menuTrack = track
                            menuQueueContext = featuredPicks
                        },
                        showDivider = idx < featuredPicks.lastIndex,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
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
            onPlayNow = { onPlayTrack(selected, menuQueueContext.ifEmpty { listOf(selected) }) },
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

@Composable
private fun HomeSectionHeader(
    title: String,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = if (actionLabel != null) 12.dp else 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            color = colorScheme.onBackground
        )
        if (actionLabel != null && onAction != null) {
            TextButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = actionLabel,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun HopInFlushTile(
    title: String,
    subtitle: String,
    artworkTrack: AudioTrackItem?,
    fallbackIcon: ImageVector,
    accentColor: Color,
    isPlayingBadge: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) colorScheme.surfaceVariant.copy(alpha = 0.56f) else colorScheme.surface,
        modifier = modifier
            .height(60.dp)
            .pressBounce(interactionSource, pressedScale = 0.97f)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Flush 60dp x 60dp artwork block on start edge
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                accentColor.copy(alpha = if (isDark) 0.32f else 0.22f),
                                accentColor.copy(alpha = if (isDark) 0.16f else 0.10f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (artworkTrack != null) {
                    MochyArtworkImage(
                        track = artworkTrack,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isPlayingBadge) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.42f)),
                            contentAlignment = Alignment.Center
                        ) {
                            FluidWaveformBars(isPlaying = true, barColor = Color.White)
                        }
                    }
                } else {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = CairoFontFamily,
                    fontSize = 10.5.sp,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MochyHeroMixCard(
    mix: CuratedMixCollection,
    isPlaying: Boolean,
    onPlayMix: () -> Unit,
    onShuffleMix: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onPlayMix,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(228.dp)
            .pressBounce(interactionSource, pressedScale = 0.985f)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(mix.artworkRes),
                contentDescription = mix.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.22f),
                            0.48f to colorScheme.primary.copy(alpha = 0.30f),
                            1.0f to Color.Black.copy(alpha = 0.88f)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.40f))
                            .padding(horizontal = 11.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${toArabicDigits(mix.tracks.size)} مقاطع • مختارات",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    if (isPlaying) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colorScheme.primary)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            FluidWaveformBars(isPlaying = true, barColor = colorScheme.onPrimary)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = mix.titleAr,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mix.subtitleAr,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.5.sp,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onPlayMix,
                            shape = CircleShape,
                            color = colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isPlaying) "يعمل الآن" else "استمع الآن",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onPrimary
                                )
                            }
                        }

                        Surface(
                            onClick = onShuffleMix,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.18f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shuffle,
                                    contentDescription = "تشغيل عشوائي",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "عشوائي",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MochySquareCoverCard(
    track: AudioTrackItem,
    badgeText: String?,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .width(136.dp)
            .pressBounce(interactionSource, pressedScale = 0.97f),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(136.dp)
                .clip(RoundedCornerShape(22.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenMenu()
                    }
                )
        ) {
            MochyArtworkImage(
                track = track,
                contentDescription = track.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle menu action button on top-end
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.50f))
                    .clickable(onClick = onOpenMenu),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "خيارات",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.58f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = CairoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (isActive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primary)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    FluidWaveformBars(isPlaying = isPlaying, barColor = colorScheme.onPrimary)
                }
            }
        }

        Text(
            text = track.titleAr,
            fontFamily = CairoFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isActive) colorScheme.primary else colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = track.artistAr,
            fontFamily = CairoFontFamily,
            fontSize = 11.sp,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LiveRadioMochyCard(
    track: AudioTrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        modifier = Modifier
            .width(196.dp)
            .height(120.dp)
            .pressBounce(interactionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MochyArtworkImage(
                track = track,
                contentDescription = track.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.34f),
                            1.0f to Color.Black.copy(alpha = 0.86f)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        PulsingLiveDot(color = Color(0xFFFF3B30), size = 6.dp)
                        Text(
                            text = "مباشر ٢٤/٧",
                            fontFamily = CairoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isActive) colorScheme.primary else Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isActive && isBuffering -> CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            isActive && isPlaying -> FluidWaveformBars(
                                isPlaying = true,
                                barColor = colorScheme.onPrimary
                            )
                            else -> Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "تشغيل البث",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = track.titleAr,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.subtitleAr,
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// =========================================================================
// 2. LIBRARY TAB (True Mochy LibraryHomeScreen Architecture)
// =========================================================================

private val LibrarySubTabs = listOf(
    "الكل",           // 0
    "قوائم التشغيل",   // 1
    "المحفوظات",      // 2
    "ملفاتي",         // 3
    "السور ١١٤",      // 4
    "الإحصائيات"      // 5
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochyLibraryTab(
    audioState: AudioPlaybackState,
    studioPrefs: AudioStudioPreferences,
    downloadedIds: Set<String>,
    downloadProgress: Map<String, Float>,
    totalDownloadedBytes: Long,
    initialSubTab: Int = 0,
    onPlayTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onEnqueueNext: (AudioTrackItem) -> Unit,
    onAddToQueueEnd: (AudioTrackItem) -> Unit,
    onStartRadio: (AudioTrackItem) -> Unit,
    onToggleFavorite: (AudioTrackItem) -> Unit,
    onAddToPlaylistRequest: (AudioTrackItem) -> Unit,
    onDownloadTrack: (AudioTrackItem) -> Unit,
    onDeleteDownloadedTrack: (AudioTrackItem) -> Unit,
    onClearAllDownloads: () -> Unit,
    onImportLocalClicked: () -> Unit,
    onRemoveLocalTrack: (String) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onCreatePlaylistWithTracks: ((String, String, List<AudioTrackItem>) -> Unit)? = null,
    onRenamePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveTrackFromPlaylist: (String, String) -> Unit,
    onUpdatePlaylistDetails: (String, String, String) -> Unit = { id, name, _ -> onRenamePlaylist(id, name) },
    onDuplicatePlaylist: (String) -> Unit = {},
    onMoveTrackInPlaylist: (String, Int, Int) -> Unit = { _, _, _ -> },
    onClearHistory: () -> Unit,
    onBack: () -> Unit = {},
    librarySubTabNonce: Int = 0,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listBottomPadding = 168.dp + navBottom

    var selectedSubTab by rememberSaveable { mutableIntStateOf(initialSubTab.coerceIn(0, 5)) }
    var libraryQuery by remember { mutableStateOf("") }
    var selectedReciterIdx by rememberSaveable { mutableIntStateOf(0) }
    var openedPlaylistId by remember { mutableStateOf<String?>(null) }

    // Deep-link synchronization across repeated jumps
    LaunchedEffect(initialSubTab, librarySubTabNonce) {
        selectedSubTab = initialSubTab.coerceIn(0, 5)
        openedPlaylistId = null
        libraryQuery = ""
    }

    // Back press closes an opened playlist cleanly before exiting Library
    BackHandler(enabled = openedPlaylistId != null) {
        openedPlaylistId = null
    }

    // Modal sheet & dialog states
    var showSavedOnlineSheet by remember { mutableStateOf(false) }
    var showFavoritesSheet by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var renameTargetPlaylist by remember { mutableStateOf<MochyPlaylist?>(null) }
    var deleteTargetPlaylist by remember { mutableStateOf<MochyPlaylist?>(null) }
    var manageSheetPlaylistId by remember { mutableStateOf<String?>(null) }
    val failedBatchCount by OfflineAudioDownloadManager.failedBatchCount.collectAsState()
    val librarySmartPlaylists = remember(studioPrefs, downloadedIds) {
        buildSmartPlaylists(studioPrefs, downloadedIds, Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    }
    var pendingDeleteDownloadedTrack by remember { mutableStateOf<AudioTrackItem?>(null) }
    var pendingRemoveLocalTrack by remember { mutableStateOf<AudioTrackItem?>(null) }
    var showClearDownloadsDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    // Track action sheet state
    var menuTrack by remember { mutableStateOf<AudioTrackItem?>(null) }
    var menuQueueContext by remember { mutableStateOf<List<AudioTrackItem>>(emptyList()) }
    var menuExtraLabel by remember { mutableStateOf<String?>(null) }
    var menuExtraIcon by remember { mutableStateOf<ImageVector?>(null) }
    var menuExtraAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val normalizedQuery = remember(libraryQuery) {
        OfflineQuranStore.normalizeArabicForSearch(libraryQuery).lowercase(Locale.ROOT)
    }

    val favoriteTracks = remember(
        studioPrefs.favoriteTrackIds,
        studioPrefs.savedOnlineTracks,
        studioPrefs.localTracks,
        studioPrefs.recentTracks,
        studioPrefs.customPlaylists
    ) {
        studioPrefs.favoriteTrackIds.mapNotNull { favId ->
            resolveTrackAcrossAllSources(favId, studioPrefs)
        }.distinctBy { it.id }
    }

    val downloadedTracks = remember(
        downloadedIds,
        studioPrefs.savedOnlineTracks,
        studioPrefs.localTracks,
        studioPrefs.recentTracks,
        studioPrefs.customPlaylists
    ) {
        resolveDownloadedTracksAcrossAllSources(downloadedIds, studioPrefs)
    }

    val playlistPreviewTracks = remember(studioPrefs.customPlaylists, studioPrefs) {
        studioPrefs.customPlaylists.flatMap { resolvePlaylistTracks(it, studioPrefs) }.distinctBy { it.id }.take(4)
    }

    val adhanAndRadios = remember { RaqeemAudioCatalog.adhanTracks + RaqeemAudioCatalog.liveRadioTracks }

    val selectedReciter = RaqeemAudioCatalog.studioReciters
        .getOrElse(selectedReciterIdx) { RaqeemAudioCatalog.studioReciters.first() }
    val reciterSurahs = remember(selectedReciter) {
        RaqeemAudioCatalog.fullSurahTracksForReciter(selectedReciter)
    }

    val context = LocalContext.current
    val batchStatus by OfflineAudioDownloadManager.batchStatus.collectAsState()
    var offlineOnlyFilter by rememberSaveable { mutableStateOf(false) }

    fun selectSubTab(nextTab: Int) {
        selectedSubTab = nextTab.coerceIn(0, 5)
        libraryQuery = ""
        if (nextTab != 1) openedPlaylistId = null
    }

    fun matchesLibraryQuery(track: AudioTrackItem): Boolean {
        if (offlineOnlyFilter && selectedSubTab in listOf(0, 1, 4)) {
            val isOfflineReady = track.isLocal || OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds)
            if (!isOfflineReady) return false
        }
        if (normalizedQuery.isBlank()) return true
        val normTitle = OfflineQuranStore.normalizeArabicForSearch(track.titleAr).lowercase(Locale.ROOT)
        val normArtist = OfflineQuranStore.normalizeArabicForSearch(track.artistAr).lowercase(Locale.ROOT)
        val normSub = OfflineQuranStore.normalizeArabicForSearch(track.subtitleAr).lowercase(Locale.ROOT)
        if (normTitle.contains(normalizedQuery) || normArtist.contains(normalizedQuery) || normSub.contains(normalizedQuery)) {
            return true
        }
        val asciiNum = toAsciiDigitsSafe(normalizedQuery).toIntOrNull()
        if (asciiNum != null && track.surahNumber == asciiNum) return true
        return false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("mochy_library_tab")
    ) {
        // Single Clean Mochy Top Bar + Inline Search Field (hidden on Stats tab)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MochyCircleBackButton(
                        onClick = {
                            if (openedPlaylistId != null) openedPlaylistId = null else onBack()
                        }
                    )
                    Text(
                        text = "المكتبة",
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = colorScheme.onBackground
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${toArabicDigits(downloadedTracks.size)} محفوظ • ${toArabicDigits(favoriteTracks.size)} مفضلة",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                }
            }

            // Inline Quick Filter Field (auto-clears on sub-tab switch, hidden on Stats tab 5)
            AnimatedVisibility(
                visible = selectedSubTab != 5,
                enter = expandVertically(tween(200)) + fadeIn(tween(160)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(130))
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isDark) Color(0xFF141416) else colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (libraryQuery.isEmpty()) {
                                val hint = when (selectedSubTab) {
                                    1 -> "ابحث في قوائم التشغيل…"
                                    2 -> "ابحث في المحفوظات بدون إنترنت…"
                                    3 -> "ابحث في ملفاتك المحلية…"
                                    4 -> "ابحث باسم السورة أو رقمها (١-١١٤)…"
                                    else -> "تصفية سريعة داخل المكتبة…"
                                }
                                Text(
                                    text = hint,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.5.sp,
                                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = libraryQuery,
                                onValueChange = { libraryQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.5.sp,
                                    color = colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (libraryQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { libraryQuery = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "مسح التصفية",
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mochy Segmented Pill Track (Playlists, Downloads & Local ahead of 114 Surahs)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            itemsIndexed(LibrarySubTabs) { idx, label ->
                val selected = idx == selectedSubTab
                val pillBg by animateColorAsState(
                    targetValue = if (selected) {
                        colorScheme.primary
                    } else {
                        colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.65f)
                    },
                    animationSpec = tween(170),
                    label = "lib_tab_bg"
                )
                val pillFg by animateColorAsState(
                    targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                    animationSpec = tween(170),
                    label = "lib_tab_fg"
                )
                Surface(
                    onClick = { selectSubTab(idx) },
                    shape = CircleShape,
                    color = pillBg
                ) {
                    Text(
                        text = label,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = pillFg,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Offline-Only Quick Filter Chip (visible on All, Playlists, and 114 Surahs)
        AnimatedVisibility(
            visible = selectedSubTab in listOf(0, 1, 4),
            enter = expandVertically(tween(180)) + fadeIn(tween(140)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = { offlineOnlyFilter = !offlineOnlyFilter },
                    shape = CircleShape,
                    color = if (offlineOnlyFilter) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.65f),
                    modifier = Modifier.testTag("audio_library_offline_only_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = if (offlineOnlyFilter) colorScheme.onPrimary else colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (offlineOnlyFilter) "المحفوظ بدون إنترنت فقط ✓" else "تصفية: المحفوظ بدون إنترنت فقط",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (offlineOnlyFilter) colorScheme.onPrimary else colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Active Sub-Tab Body
        when (selectedSubTab) {
            // =================================================================
            // SUB-TAB 0: الكل (2x2 Mochy Category Grid + 2 Wide Highlight Cards)
            // =================================================================
            0 -> {
                val filteredFavs = remember(favoriteTracks, normalizedQuery, offlineOnlyFilter, downloadedIds) {
                    favoriteTracks.filter(::matchesLibraryQuery)
                }
                val filteredAdhanRadios = remember(adhanAndRadios, normalizedQuery, offlineOnlyFilter, downloadedIds) {
                    adhanAndRadios.filter(::matchesLibraryQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 2x2 Mochy Category Grid (82dp height, 16dp corner, 28sp Arabic-Indic count + fanned dual covers)
                    item(key = "lib_category_grid") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MochyLibraryCategoryTile(
                                    label = "المفضلة",
                                    count = favoriteTracks.size,
                                    accentColor = Color(0xFFE53935),
                                    fallbackIcon = Icons.Filled.Favorite,
                                    coverTracks = favoriteTracks.take(2),
                                    onClick = {
                                        if (favoriteTracks.isNotEmpty()) {
                                            showFavoritesSheet = true
                                        } else {
                                            selectSubTab(4)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                MochyLibraryCategoryTile(
                                    label = "قوائم التشغيل",
                                    count = studioPrefs.customPlaylists.size,
                                    accentColor = colorScheme.secondary,
                                    fallbackIcon = Icons.AutoMirrored.Filled.PlaylistPlay,
                                    coverTracks = playlistPreviewTracks.take(2),
                                    onClick = { selectSubTab(1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MochyLibraryCategoryTile(
                                    label = "المحفوظات",
                                    count = downloadedTracks.size,
                                    accentColor = colorScheme.primary,
                                    fallbackIcon = Icons.Filled.CloudDone,
                                    coverTracks = downloadedTracks.take(2),
                                    onClick = { selectSubTab(2) },
                                    modifier = Modifier.weight(1f)
                                )
                                MochyLibraryCategoryTile(
                                    label = "ملفاتي",
                                    count = studioPrefs.localTracks.size,
                                    accentColor = colorScheme.tertiary,
                                    fallbackIcon = Icons.Filled.FolderOpen,
                                    coverTracks = studioPrefs.localTracks.take(2),
                                    onClick = { selectSubTab(3) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 2 Wide Highlight Cards (92dp height): Saved Online Tracks + Full Quran Catalog
                    item(key = "lib_wide_highlights") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val savedCount = studioPrefs.savedOnlineTracks.size
                            MochyLibraryWideHighlightCard(
                                title = "مقاطع البحث المحفوظة",
                                subtitle = if (savedCount > 0) {
                                    "${toArabicDigits(savedCount)} مقطع من يوتيوب والإنترنت جاهز للتشغيل"
                                } else {
                                    "تُحفظ هنا تلقائياً القصائد واللطميات والمقاطع التي تشغّلها من البحث"
                                },
                                badgeText = "${toArabicDigits(savedCount)} مقطع",
                                accentColor = colorScheme.tertiary,
                                fallbackIcon = Icons.Filled.Public,
                                coverTracks = studioPrefs.savedOnlineTracks.take(2),
                                onClick = {
                                    if (savedCount > 0) {
                                        showSavedOnlineSheet = true
                                    }
                                }
                            )

                            MochyLibraryWideHighlightCard(
                                title = "القرآن الكريم",
                                subtitle = "٧ قراء • ٧٩٨ سورة كاملة للاستماع والتحميل بدون إنترنت",
                                badgeText = "١١٤ سورة",
                                accentColor = colorScheme.primary,
                                fallbackIcon = Icons.AutoMirrored.Filled.MenuBook,
                                coverTracks = RaqeemAudioCatalog.quranSurahTracks.take(2),
                                onClick = { selectSubTab(4) }
                            )
                        }
                    }

                    // Favorites Section
                    item(key = "favs_section") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "المفضلة (${toArabicDigits(filteredFavs.size)})",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = colorScheme.onBackground
                                )
                                if (filteredFavs.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SmallActionPill(
                                            label = "تشغيل",
                                            icon = Icons.Filled.PlayArrow,
                                            primary = true,
                                            onClick = { onPlayTrack(filteredFavs.first(), filteredFavs) }
                                        )
                                        SmallActionPill(
                                            label = "عشوائي",
                                            icon = Icons.Filled.Shuffle,
                                            primary = false,
                                            onClick = {
                                                val shuf = filteredFavs.shuffled()
                                                onPlayTrack(shuf.first(), shuf)
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (filteredFavs.isEmpty()) {
                                LibraryEmptyCard(
                                    icon = Icons.Filled.Favorite,
                                    title = if (normalizedQuery.isBlank()) "لا توجد مقاطع مفضلة بعد" else "لا توجد نتائج مطابقة",
                                    subtitle = "أضف مقاطعك المفضلة من البحث أو المكتبة عبر قائمة الخيارات لتصل إليها بسرعة",
                                    ctaLabel = if (normalizedQuery.isBlank()) "استيراد ملفات من جهازي" else "مسح البحث",
                                    onCtaClick = {
                                        if (normalizedQuery.isBlank()) onImportLocalClicked() else libraryQuery = ""
                                    },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            } else {
                                filteredFavs.forEachIndexed { idx, track ->
                                    val isActive = audioState.activeKey == track.id && audioState.isActive
                                    MochyTrackListRow(
                                        track = track,
                                        isActive = isActive,
                                        isPlaying = isActive && audioState.isPlaying,
                                        isBuffering = isActive && audioState.isBuffering,
                                        isFavorite = true,
                                        isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                                        downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                        onPlay = { onPlayTrack(track, filteredFavs) },
                                        onToggleFavorite = { onToggleFavorite(track) },
                                        onDownload = if (!track.isLocal && !track.isLiveStream) {
                                            { onDownloadTrack(track) }
                                        } else {
                                            null
                                        },
                                        onOpenMenu = {
                                            menuTrack = track
                                            menuQueueContext = filteredFavs
                                            menuExtraLabel = null
                                            menuExtraIcon = null
                                            menuExtraAction = null
                                        },
                                        showDivider = idx < filteredFavs.lastIndex,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Adhan & Live Radios Section
                    if (filteredAdhanRadios.isNotEmpty()) {
                        item(key = "adhan_radio_section") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "الأذان والإذاعات المباشرة",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = colorScheme.onBackground,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                                )
                                filteredAdhanRadios.forEachIndexed { idx, track ->
                                    val isActive = audioState.activeKey == track.id && audioState.isActive
                                    MochyTrackListRow(
                                        track = track,
                                        isActive = isActive,
                                        isPlaying = isActive && audioState.isPlaying,
                                        isBuffering = isActive && audioState.isBuffering,
                                        isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                        isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds),
                                        downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                        onPlay = { onPlayTrack(track, filteredAdhanRadios) },
                                        onToggleFavorite = { onToggleFavorite(track) },
                                        onDownload = if (!track.isLocal && !track.isLiveStream) {
                                            { onDownloadTrack(track) }
                                        } else {
                                            null
                                        },
                                        onOpenMenu = {
                                            menuTrack = track
                                            menuQueueContext = filteredAdhanRadios
                                            menuExtraLabel = null
                                            menuExtraIcon = null
                                            menuExtraAction = null
                                        },
                                        showDivider = idx < filteredAdhanRadios.lastIndex,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SUB-TAB 1: قوائم التشغيل (Playlists + Detail View)
            // =================================================================
            1 -> {
                val activePlaylist = remember(openedPlaylistId, studioPrefs.customPlaylists) {
                    openedPlaylistId?.let { pid -> studioPrefs.customPlaylists.firstOrNull { it.id == pid } }
                }

                if (activePlaylist != null) {
                    val playlistTracks = remember(activePlaylist, studioPrefs, normalizedQuery) {
                        resolvePlaylistTracks(activePlaylist, studioPrefs).filter(::matchesLibraryQuery)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = listBottomPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "pl_detail_header") {
                            EditorialSurfaceCard(
                                accentBorder = colorScheme.primary.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        IconButton(
                                            onClick = { openedPlaylistId = null },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(colorScheme.surfaceVariant)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "العودة لقوائم التشغيل",
                                                tint = colorScheme.onSurface,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = activePlaylist.nameAr,
                                                fontFamily = AmiriFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 21.sp,
                                                color = colorScheme.onSurface
                                            )
                                            Text(
                                                text = activePlaylist.descriptionAr.ifBlank {
                                                    "${toArabicDigits(playlistTracks.size)} مقطع في هذه القائمة"
                                                },
                                                fontFamily = CairoFontFamily,
                                                fontSize = 12.sp,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { renameTargetPlaylist = activePlaylist }) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "إعادة تسمية",
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }

                                    if (playlistTracks.isNotEmpty()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            SmallActionPill(
                                                label = "تشغيل القائمة",
                                                icon = Icons.Filled.PlayArrow,
                                                primary = true,
                                                onClick = { onPlayTrack(playlistTracks.first(), playlistTracks) }
                                            )
                                            SmallActionPill(
                                                label = "عشوائي",
                                                icon = Icons.Filled.Shuffle,
                                                primary = false,
                                                onClick = {
                                                    val shuf = playlistTracks.shuffled()
                                                    onPlayTrack(shuf.first(), shuf)
                                                }
                                            )
                                            SmallActionPill(
                                                label = "إدارة وتحميل",
                                                icon = Icons.Filled.Edit,
                                                primary = false,
                                                onClick = { manageSheetPlaylistId = activePlaylist.id }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (batchStatus != null || failedBatchCount > 0) {
                            item(key = "pl_detail_batch_banner") {
                                BatchDownloadRetryBanner(
                                    batchStatus = batchStatus,
                                    failedBatchCount = failedBatchCount,
                                    onRetryFailed = { OfflineAudioDownloadManager.retryFailedBatch(context) },
                                    onCancelBatch = { OfflineAudioDownloadManager.cancelBatchDownload() },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }

                        if (playlistTracks.isEmpty()) {
                            item(key = "pl_detail_empty") {
                                LibraryEmptyCard(
                                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                                    title = "القائمة فارغة حالياً",
                                    subtitle = "اضغط على زر الخيارات (⋮) بجانب أي مقطع واختر «إضافة لقائمة تشغيل»",
                                    ctaLabel = "العودة للمكتبة",
                                    onCtaClick = { selectSubTab(0) },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = playlistTracks,
                                key = { idx, t -> "pl_t_${activePlaylist.id}_${t.id}_$idx" }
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
                                    onPlay = { onPlayTrack(track, playlistTracks) },
                                    onToggleFavorite = { onToggleFavorite(track) },
                                    onDownload = if (!track.isLocal && !track.isLiveStream) {
                                        { onDownloadTrack(track) }
                                    } else {
                                        null
                                    },
                                    onOpenMenu = {
                                        menuTrack = track
                                        menuQueueContext = playlistTracks
                                        menuExtraLabel = "إزالة من القائمة"
                                        menuExtraIcon = Icons.Filled.DeleteOutline
                                        menuExtraAction = { onRemoveTrackFromPlaylist(activePlaylist.id, track.id) }
                                    },
                                    showDivider = idx < playlistTracks.lastIndex,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }
                    }
                } else {
                    val filteredPlaylists = remember(studioPrefs.customPlaylists, normalizedQuery) {
                        if (normalizedQuery.isBlank()) {
                            studioPrefs.customPlaylists
                        } else {
                            studioPrefs.customPlaylists.filter { pl ->
                                OfflineQuranStore.normalizeArabicForSearch(pl.nameAr)
                                    .lowercase(Locale.ROOT).contains(normalizedQuery) ||
                                    OfflineQuranStore.normalizeArabicForSearch(pl.descriptionAr)
                                        .lowercase(Locale.ROOT).contains(normalizedQuery)
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = listBottomPadding),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (librarySmartPlaylists.isNotEmpty() && normalizedQuery.isBlank()) {
                            item(key = "library_smart_playlists") {
                                SmartPlaylistsCarousel(
                                    smartPlaylists = librarySmartPlaylists,
                                    onPlaySmartPlaylist = { smart ->
                                        smart.tracks.firstOrNull()?.let { first ->
                                            onPlayTrack(first, smart.tracks)
                                        }
                                    },
                                    onDownloadSmartPlaylist = { smart ->
                                        val items = smart.tracks
                                            .filterNot { it.isLiveStream || it.isLocal }
                                            .map { it.id to it.streamUrl }
                                        OfflineAudioDownloadManager.startBatchDownload(
                                            context = context,
                                            labelAr = smart.titleAr,
                                            items = items
                                        )
                                    },
                                    onSaveSmartPlaylistAsCustom = onCreatePlaylistWithTracks?.let { creator ->
                                        { smart ->
                                            creator(smart.titleAr, smart.subtitleAr, smart.tracks)
                                            Toast.makeText(
                                                context,
                                                "تم حفظ «${smart.titleAr}» في قوائمك المخصصة ✓",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                        }

                        if (batchStatus != null || failedBatchCount > 0) {
                            item(key = "playlists_batch_banner") {
                                BatchDownloadRetryBanner(
                                    batchStatus = batchStatus,
                                    failedBatchCount = failedBatchCount,
                                    onRetryFailed = { OfflineAudioDownloadManager.retryFailedBatch(context) },
                                    onCancelBatch = { OfflineAudioDownloadManager.cancelBatchDownload() },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }

                        item(key = "create_playlist_btn") {
                            Surface(
                                onClick = { showCreatePlaylistDialog = true },
                                shape = RoundedCornerShape(18.dp),
                                color = colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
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
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = null,
                                            tint = colorScheme.onPrimary,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "إنشاء قائمة جديدة",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface
                                        )
                                        Text(
                                            text = "أضف مقاطعك المفضلة من قصائد ولطميات وتلاوات وبودكاست",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.5.sp,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (normalizedQuery.isBlank() && onCreatePlaylistWithTracks != null) {
                            item(key = "starter_playlist_templates") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "قوالب روحانية جاهزة (احفظها بلمسة)",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.testTag("library_starter_templates_row")
                                    ) {
                                        items(RaqeemAudioCatalog.starterPlaylistTemplates, key = { it.id }) { tpl ->
                                            Surface(
                                                onClick = {
                                                    tpl.tracks.firstOrNull()?.let { first ->
                                                        onPlayTrack(first, tpl.tracks)
                                                    }
                                                },
                                                shape = RoundedCornerShape(18.dp),
                                                color = colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.10f),
                                                modifier = Modifier
                                                    .width(216.dp)
                                                    .testTag("library_starter_tpl_${tpl.id}")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = tpl.titleAr,
                                                            fontFamily = CairoFontFamily,
                                                            fontSize = 13.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        IconButton(
                                                            onClick = {
                                                                onCreatePlaylistWithTracks(
                                                                    tpl.titleAr,
                                                                    tpl.subtitleAr,
                                                                    tpl.tracks
                                                                )
                                                                Toast.makeText(
                                                                    context,
                                                                    "تمت إضافة «${tpl.titleAr}» لقوائمك المخصصة ✓",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            },
                                                            modifier = Modifier.testTag("library_save_tpl_${tpl.id}")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                                                contentDescription = "حفظ ${tpl.titleAr} كقائمة مخصصة",
                                                                tint = colorScheme.primary,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = "${tpl.subtitleAr} • ${toArabicDigits(tpl.tracks.size)} مقاطع",
                                                        fontFamily = CairoFontFamily,
                                                        fontSize = 11.sp,
                                                        color = colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredPlaylists.isEmpty()) {
                            item(key = "playlists_empty") {
                                LibraryEmptyCard(
                                    icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                                    title = "لا توجد قوائم تشغيل بعد",
                                    subtitle = "أنشئ قائمتك الأولى لجمع مقاطعك المفضلة في مكان واحد منظّم",
                                    ctaLabel = "إنشاء قائمة تشغيل",
                                    onCtaClick = { showCreatePlaylistDialog = true },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        } else {
                            items(filteredPlaylists, key = { it.id }) { pl ->
                                val resolvedTracks = remember(pl, studioPrefs) {
                                    resolvePlaylistTracks(pl, studioPrefs)
                                }
                                PlaylistOverviewCard(
                                    playlist = pl,
                                    tracks = resolvedTracks,
                                    onOpen = { openedPlaylistId = pl.id },
                                    onPlayAll = {
                                        resolvedTracks.firstOrNull()?.let { onPlayTrack(it, resolvedTracks) }
                                    },
                                    onShuffle = {
                                        if (resolvedTracks.isNotEmpty()) {
                                            val shuf = resolvedTracks.shuffled()
                                            onPlayTrack(shuf.first(), shuf)
                                        }
                                    },
                                    onRename = { renameTargetPlaylist = pl },
                                    onDelete = { deleteTargetPlaylist = pl },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // =================================================================
            // SUB-TAB 2: المحفوظات (Offline Downloads — Confirmed Delete Only!)
            // =================================================================
            2 -> {
                val filteredDownloads = remember(downloadedTracks, normalizedQuery) {
                    downloadedTracks.filter(::matchesLibraryQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "offline_storage_banner") {
                        EditorialSurfaceCard(
                            accentBorder = colorScheme.primary.copy(alpha = 0.30f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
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
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colorScheme.primary.copy(alpha = if (isDark) 0.20f else 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudDone,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "المحفوظات بدون إنترنت",
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp,
                                            color = colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${toArabicDigits(downloadedTracks.size)} مقطع • المساحة: ${OfflineAudioDownloadManager.formatBytesAr(totalDownloadedBytes)}",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.5.sp,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (downloadedTracks.isNotEmpty() || totalDownloadedBytes > 0L) {
                                    TextButton(onClick = { showClearDownloadsDialog = true }) {
                                        Text(
                                            text = "حذف الكل",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Batch Category Offline Pack Downloader + Live Batch Progress
                    item(key = "batch_offline_packs_card") {
                        val activeBatch = batchStatus
                        EditorialSurfaceCard(
                            accentBorder = colorScheme.secondary.copy(alpha = 0.30f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "تحميل باقات جاهزة بدون إنترنت",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                                if (activeBatch != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            CircularProgressIndicator(
                                                color = colorScheme.primary,
                                                strokeWidth = 2.2.dp,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "جاري تحميل ${activeBatch.labelAr}: ${toArabicDigits(activeBatch.completed)} / ${toArabicDigits(activeBatch.total)}",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colorScheme.primary
                                            )
                                        }
                                        TextButton(onClick = { OfflineAudioDownloadManager.cancelBatchDownload() }) {
                                            Text("إيقاف", color = colorScheme.error, fontFamily = CairoFontFamily, fontSize = 12.sp)
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SmallActionPill(
                                            label = "باقة الأذان (${toArabicDigits(RaqeemAudioCatalog.adhanTracks.size)})",
                                            icon = Icons.Filled.CloudDone,
                                            primary = true,
                                            onClick = {
                                                val items = RaqeemAudioCatalog.adhanTracks.map { it.id to it.streamUrl }
                                                OfflineAudioDownloadManager.startBatchDownload(
                                                    context = context,
                                                    labelAr = "أصوات الأذان",
                                                    items = items
                                                )
                                            }
                                        )
                                        SmallActionPill(
                                            label = "جزء عم (${selectedReciter.nameAr.substringBefore(" ")})",
                                            icon = Icons.Filled.CloudDone,
                                            primary = false,
                                            onClick = {
                                                val juzAmma = reciterSurahs
                                                    .filter { (it.surahNumber ?: 0) >= 78 }
                                                    .map { it.id to it.streamUrl }
                                                OfflineAudioDownloadManager.startBatchDownload(
                                                    context = context,
                                                    labelAr = "جزء عم",
                                                    items = juzAmma
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (downloadProgress.isNotEmpty() && batchStatus == null) {
                        item(key = "active_downloads_banner") {
                            EditorialSurfaceCard(
                                containerColor = colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.35f else 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = colorScheme.primary,
                                        strokeWidth = 2.2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    val avgPct = (downloadProgress.values.average() * 100.0).roundToInt().coerceIn(1, 99)
                                    Text(
                                        text = "جاري حفظ ${toArabicDigits(downloadProgress.size)} مقطع حالياً (${toArabicDigits(avgPct)}%)",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (filteredDownloads.isEmpty()) {
                        item(key = "downloads_empty") {
                            LibraryEmptyCard(
                                icon = Icons.Filled.CloudDone,
                                title = "لا توجد مقاطع محفوظة بدون إنترنت",
                                subtitle = "افتح خيارات أي مقطع (⋮) واختر «حفظ بدون إنترنت» للاستماع في أي وقت دون اتصال",
                                ctaLabel = "تصفح السور للتحميل",
                                onCtaClick = { selectSubTab(4) },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = filteredDownloads,
                            key = { _, t -> "dl_${t.id}" }
                        ) { idx, track ->
                            val isActive = audioState.activeKey == track.id && audioState.isActive
                            MochyTrackListRow(
                                track = track,
                                isActive = isActive,
                                isPlaying = isActive && audioState.isPlaying,
                                isBuffering = isActive && audioState.isBuffering,
                                isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                isDownloaded = true,
                                downloadProgress = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress),
                                onPlay = { onPlayTrack(track, filteredDownloads) },
                                onToggleFavorite = { onToggleFavorite(track) },
                                onDownload = null,
                                onOpenMenu = {
                                    menuTrack = track
                                    menuQueueContext = filteredDownloads
                                    menuExtraLabel = "حذف من المحفوظات"
                                    menuExtraIcon = Icons.Filled.DeleteOutline
                                    menuExtraAction = { pendingDeleteDownloadedTrack = track }
                                },
                                showDivider = idx < filteredDownloads.lastIndex,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                }
            }

            // =================================================================
            // SUB-TAB 3: ملفاتي (Local Device Audio — Confirmed Delete Only!)
            // =================================================================
            3 -> {
                val filteredLocal = remember(studioPrefs.localTracks, normalizedQuery) {
                    studioPrefs.localTracks.filter(::matchesLibraryQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "import_local_btn") {
                        Surface(
                            onClick = onImportLocalClicked,
                            shape = RoundedCornerShape(18.dp),
                            color = colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FolderOpen,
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
                                        text = "استيراد ملفات صوتية من جهازي",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = colorScheme.onSurface
                                    )
                                    Text(
                                        text = "اختيار آمن بدون أذونات تخزين • يدعم الأغلفة المدمجة (MP3 / M4A / FLAC)",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (filteredLocal.isEmpty()) {
                        item(key = "local_empty") {
                            LibraryEmptyCard(
                                icon = Icons.Filled.LibraryMusic,
                                title = "لا توجد ملفات محلية مستوردة",
                                subtitle = "أضف ملفاتك الصوتية الخاصة لتشغيلها بجودة عالية مع المعادل الكامل والمؤثرات",
                                ctaLabel = "استيراد ملفات من جهازي",
                                onCtaClick = onImportLocalClicked,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = filteredLocal,
                            key = { _, t -> "loc_${t.id}" }
                        ) { idx, track ->
                            val isActive = audioState.activeKey == track.id && audioState.isActive
                            MochyTrackListRow(
                                track = track,
                                isActive = isActive,
                                isPlaying = isActive && audioState.isPlaying,
                                isBuffering = isActive && audioState.isBuffering,
                                isFavorite = track.id in studioPrefs.favoriteTrackIds,
                                isDownloaded = true,
                                downloadProgress = null,
                                onPlay = { onPlayTrack(track, filteredLocal) },
                                onToggleFavorite = { onToggleFavorite(track) },
                                onDownload = null,
                                onOpenMenu = {
                                    menuTrack = track
                                    menuQueueContext = filteredLocal
                                    menuExtraLabel = "إزالة من ملفاتي"
                                    menuExtraIcon = Icons.Filled.DeleteOutline
                                    menuExtraAction = { pendingRemoveLocalTrack = track }
                                },
                                showDivider = idx < filteredLocal.lastIndex,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                }
            }

            // =================================================================
            // SUB-TAB 4: السور ١١٤ (All 7 Reciters)
            // =================================================================
            4 -> {
                val filteredSurahs = remember(reciterSurahs, normalizedQuery, offlineOnlyFilter, downloadedIds) {
                    reciterSurahs.filter(::matchesLibraryQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "reciters_row") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(RaqeemAudioCatalog.studioReciters) { idx, reciter ->
                                val selected = idx == selectedReciterIdx
                                Surface(
                                    onClick = { selectedReciterIdx = idx },
                                    shape = CircleShape,
                                    color = if (selected) {
                                        colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)
                                    } else {
                                        colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.65f)
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = reciter.nameAr,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) colorScheme.primary else colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "surah_controls") {
                        EditorialSurfaceCard(
                            accentBorder = colorScheme.primary.copy(alpha = 0.30f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = selectedReciter.nameAr,
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp,
                                            color = colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "المصحف المرتل • ${toArabicDigits(filteredSurahs.size)} سورة",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.5.sp,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SmallActionPill(
                                            label = "تشغيل الكل",
                                            icon = Icons.Filled.PlayArrow,
                                            primary = true,
                                            onClick = {
                                                filteredSurahs.firstOrNull()?.let { onPlayTrack(it, filteredSurahs) }
                                            }
                                        )
                                        SmallActionPill(
                                            label = "عشوائي",
                                            icon = Icons.Filled.Shuffle,
                                            primary = false,
                                            onClick = {
                                                if (filteredSurahs.isNotEmpty()) {
                                                    val shuf = filteredSurahs.shuffled()
                                                    onPlayTrack(shuf.first(), shuf)
                                                }
                                            }
                                        )
                                    }
                                }
                                val activeBatch = batchStatus
                                if (activeBatch != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "جاري التحميل: ${toArabicDigits(activeBatch.completed)} / ${toArabicDigits(activeBatch.total)}",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colorScheme.primary
                                        )
                                        TextButton(onClick = { OfflineAudioDownloadManager.cancelBatchDownload() }) {
                                            Text("إيقاف", color = colorScheme.error, fontFamily = CairoFontFamily, fontSize = 11.5.sp)
                                        }
                                    }
                                } else {
                                    SmallActionPill(
                                        label = "تحميل جزء عم بدون إنترنت (${selectedReciter.nameAr.substringBefore(" ")})",
                                        icon = Icons.Filled.CloudDone,
                                        primary = false,
                                        onClick = {
                                            val juzAmma = reciterSurahs
                                                .filter { (it.surahNumber ?: 0) >= 78 }
                                                .map { it.id to it.streamUrl }
                                            OfflineAudioDownloadManager.startBatchDownload(
                                                context = context,
                                                labelAr = "جزء عم",
                                                items = juzAmma
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (filteredSurahs.isEmpty()) {
                        item(key = "surahs_empty") {
                            LibraryEmptyCard(
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                title = "لم نعثر على سورة مطابقة",
                                subtitle = "جرّب البحث باسم السورة أو رقمها من ١ إلى ١١٤",
                                ctaLabel = "مسح البحث",
                                onCtaClick = { libraryQuery = "" },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = filteredSurahs,
                            key = { _, s -> s.id }
                        ) { idx, surah ->
                            val isActive = audioState.activeKey == surah.id && audioState.isActive
                            MochyTrackListRow(
                                track = surah,
                                isActive = isActive,
                                isPlaying = isActive && audioState.isPlaying,
                                isBuffering = isActive && audioState.isBuffering,
                                isFavorite = surah.id in studioPrefs.favoriteTrackIds,
                                isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(surah.id, downloadedIds),
                                downloadProgress = OfflineAudioDownloadManager.progressForTrack(surah.id, downloadProgress),
                                showTrackNumber = surah.surahNumber,
                                onPlay = { onPlayTrack(surah, filteredSurahs) },
                                onToggleFavorite = { onToggleFavorite(surah) },
                                onDownload = { onDownloadTrack(surah) },
                                onOpenMenu = {
                                    menuTrack = surah
                                    menuQueueContext = filteredSurahs
                                    menuExtraLabel = null
                                    menuExtraIcon = null
                                    menuExtraAction = null
                                },
                                showDivider = idx < filteredSurahs.lastIndex,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                }
            }

            // =================================================================
            // SUB-TAB 5: الإحصائيات والسجل (Neutral Universal Stats & Recap)
            // =================================================================
            else -> {
                val totalMinutes = (studioPrefs.totalListeningSeconds / 60L).coerceAtLeast(0L)
                val totalHours = totalMinutes / 60L
                val remMinutes = totalMinutes % 60L
                val topPlayed = remember(studioPrefs.recentTracks) {
                    studioPrefs.recentTracks.sortedByDescending { it.playCount }.take(5)
                }
                val recentEntries = studioPrefs.recentTracks
                val recentQueue = remember(recentEntries) { recentEntries.map { it.track } }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = listBottomPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Odometer Hero Recap Card
                    item(key = "stats_odometer_card") {
                        EditorialSurfaceCard(
                            accentBorder = colorScheme.primary.copy(alpha = 0.30f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Insights,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "ملخص استماعك",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = colorScheme.onSurface
                                    )
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MochyArabicOdometer(
                                            value = toArabicDigits(totalMinutes.toString()),
                                            fontSize = 44.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.primary
                                        )
                                        Text(
                                            text = "دقيقة استماع",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 10.dp)
                                        )
                                    }
                                    if (totalHours > 0L) {
                                        Text(
                                            text = "أي ما يعادل ${toArabicDigits(totalHours.toString())} ساعة و${toArabicDigits(remMinutes.toString())} دقيقة",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    OdometerMiniStat(
                                        value = toArabicDigits(studioPrefs.totalPlayCount),
                                        label = "مرات التشغيل",
                                        accent = colorScheme.primary
                                    )
                                    OdometerMiniStat(
                                        value = toArabicDigits(favoriteTracks.size),
                                        label = "المفضلة",
                                        accent = Color(0xFFE53935)
                                    )
                                    OdometerMiniStat(
                                        value = toArabicDigits(downloadedTracks.size),
                                        label = "محفوظة",
                                        accent = colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    // 7-Day Listening Activity Chart
                    item(key = "stats_7day_chart") {
                        SevenDayListeningChartCard(
                            dailyListenMinutes = studioPrefs.dailyListenMinutes,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }

                    // Top Played Tracks
                    if (topPlayed.isNotEmpty()) {
                        item(key = "top_played_section") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "الأكثر استماعاً",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = colorScheme.onBackground,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                                )
                                val topQueue = topPlayed.map { it.track }
                                topPlayed.forEachIndexed { idx, entry ->
                                    val isActive = audioState.activeKey == entry.track.id && audioState.isActive
                                    MochyTrackListRow(
                                        track = entry.track,
                                        isActive = isActive,
                                        isPlaying = isActive && audioState.isPlaying,
                                        isBuffering = isActive && audioState.isBuffering,
                                        isFavorite = entry.track.id in studioPrefs.favoriteTrackIds,
                                        isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(entry.track.id, downloadedIds),
                                        downloadProgress = OfflineAudioDownloadManager.progressForTrack(entry.track.id, downloadProgress),
                                        showTrackNumber = idx + 1,
                                        onPlay = { onPlayTrack(entry.track, topQueue) },
                                        onToggleFavorite = { onToggleFavorite(entry.track) },
                                        onOpenMenu = {
                                            menuTrack = entry.track
                                            menuQueueContext = topQueue
                                            menuExtraLabel = null
                                            menuExtraIcon = null
                                            menuExtraAction = null
                                        },
                                        trailingExtraAction = {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(colorScheme.primary.copy(alpha = if (isDark) 0.20f else 0.12f))
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "${toArabicDigits(entry.playCount)}×",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colorScheme.primary
                                                )
                                            }
                                        },
                                        showDivider = idx < topPlayed.lastIndex,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Recent History Section
                    item(key = "recent_history_section") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "سجل الاستماع الأخير",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = colorScheme.onBackground
                                )
                                if (recentEntries.isNotEmpty()) {
                                    TextButton(onClick = { showClearHistoryDialog = true }) {
                                        Text(
                                            text = "مسح السجل",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.error
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            if (recentEntries.isEmpty()) {
                                LibraryEmptyCard(
                                    icon = Icons.Filled.History,
                                    title = "سجل الاستماع فارغ",
                                    subtitle = "ستظهر هنا كل المقاطع التي تستمع إليها تلقائياً",
                                    ctaLabel = "تصفح المكتبة",
                                    onCtaClick = { selectSubTab(0) },
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            } else {
                                recentEntries.forEachIndexed { idx, entry ->
                                    val isActive = audioState.activeKey == entry.track.id && audioState.isActive
                                    MochyTrackListRow(
                                        track = entry.track,
                                        isActive = isActive,
                                        isPlaying = isActive && audioState.isPlaying,
                                        isBuffering = isActive && audioState.isBuffering,
                                        isFavorite = entry.track.id in studioPrefs.favoriteTrackIds,
                                        isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(entry.track.id, downloadedIds),
                                        downloadProgress = OfflineAudioDownloadManager.progressForTrack(entry.track.id, downloadProgress),
                                        onPlay = { onPlayTrack(entry.track, recentQueue) },
                                        onToggleFavorite = { onToggleFavorite(entry.track) },
                                        onDownload = if (!entry.track.isLocal && !entry.track.isLiveStream) {
                                            { onDownloadTrack(entry.track) }
                                        } else {
                                            null
                                        },
                                        onOpenMenu = {
                                            menuTrack = entry.track
                                            menuQueueContext = recentQueue
                                            menuExtraLabel = null
                                            menuExtraIcon = null
                                            menuExtraAction = null
                                        },
                                        showDivider = idx < recentEntries.lastIndex,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Saved Online Tracks Bottom Sheet
    if (showSavedOnlineSheet) {
        LibraryTrackCollectionSheet(
            title = "مقاطع البحث المحفوظة",
            subtitle = "${toArabicDigits(studioPrefs.savedOnlineTracks.size)} مقطع من يوتيوب والإنترنت",
            tracks = studioPrefs.savedOnlineTracks,
            audioState = audioState,
            studioPrefs = studioPrefs,
            downloadedIds = downloadedIds,
            downloadProgress = downloadProgress,
            onDismiss = { showSavedOnlineSheet = false },
            onPlayTrack = onPlayTrack,
            onToggleFavorite = onToggleFavorite,
            onDownloadTrack = onDownloadTrack,
            onOpenTrackMenu = { t, q ->
                menuTrack = t
                menuQueueContext = q
                menuExtraLabel = null
                menuExtraIcon = null
                menuExtraAction = null
            }
        )
    }

    // Favorites Quick Sheet (when tapping the 2x2 Favorites category card)
    if (showFavoritesSheet) {
        LibraryTrackCollectionSheet(
            title = "المفضلة",
            subtitle = "${toArabicDigits(favoriteTracks.size)} مقطع مفضّل",
            tracks = favoriteTracks,
            audioState = audioState,
            studioPrefs = studioPrefs,
            downloadedIds = downloadedIds,
            downloadProgress = downloadProgress,
            onDismiss = { showFavoritesSheet = false },
            onPlayTrack = onPlayTrack,
            onToggleFavorite = onToggleFavorite,
            onDownloadTrack = onDownloadTrack,
            onOpenTrackMenu = { t, q ->
                menuTrack = t
                menuQueueContext = q
                menuExtraLabel = null
                menuExtraIcon = null
                menuExtraAction = null
            }
        )
    }

    // Track Action Sheet
    menuTrack?.let { selected ->
        MochyTrackActionSheet(
            track = selected,
            isFavorite = selected.id in studioPrefs.favoriteTrackIds,
            isDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(selected.id, downloadedIds),
            downloadProgress = OfflineAudioDownloadManager.progressForTrack(selected.id, downloadProgress),
            onDismiss = { menuTrack = null },
            onPlayNow = { onPlayTrack(selected, menuQueueContext.ifEmpty { listOf(selected) }) },
            onEnqueueNext = { onEnqueueNext(selected) },
            onAddToQueueEnd = { onAddToQueueEnd(selected) },
            onStartRadio = { onStartRadio(selected) },
            onAddToPlaylist = { onAddToPlaylistRequest(selected) },
            onToggleFavorite = { onToggleFavorite(selected) },
            onDownload = if (!selected.isLocal && !selected.isLiveStream) {
                { onDownloadTrack(selected) }
            } else {
                null
            },
            extraActionLabel = menuExtraLabel,
            extraActionIcon = menuExtraIcon,
            extraActionDestructive = true,
            onExtraAction = menuExtraAction
        )
    }

    // Confirmation Dialog: Delete Single Downloaded Track
    pendingDeleteDownloadedTrack?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteDownloadedTrack = null },
            title = {
                Text(
                    text = "حذف من المحفوظات",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "هل تريد حذف النسخة المحفوظة بدون إنترنت لـ «${target.titleAr}»؟",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDownloadedTrack(target)
                        pendingDeleteDownloadedTrack = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    )
                ) {
                    Text("حذف", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteDownloadedTrack = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Confirmation Dialog: Remove Single Local Device Track
    pendingRemoveLocalTrack?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingRemoveLocalTrack = null },
            title = {
                Text(
                    text = "إزالة من ملفاتي",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "هل تريد إزالة «${target.titleAr}» من مكتبة استوديو رقيم؟ (سيبقى الملف الأصلي محفوظاً على جهازك)",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRemoveLocalTrack(target.id)
                        pendingRemoveLocalTrack = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    )
                ) {
                    Text("إزالة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoveLocalTrack = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Create Playlist Dialog
    if (showCreatePlaylistDialog) {
        var nameInput by remember { mutableStateOf("") }
        var descInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = {
                Text(
                    text = "إنشاء قائمة تشغيل جديدة",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        label = { Text("اسم القائمة") },
                        placeholder = { Text("مثلاً: مختاراتي المفضلة") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        singleLine = true,
                        label = { Text("وصف مختصر (اختياري)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onCreatePlaylist(nameInput.trim(), descInput.trim())
                            showCreatePlaylistDialog = false
                        }
                    },
                    enabled = nameInput.isNotBlank()
                ) {
                    Text("إنشاء")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Rename Playlist Dialog
    renameTargetPlaylist?.let { target ->
        var editedName by remember(target.id) { mutableStateOf(target.nameAr) }
        AlertDialog(
            onDismissRequest = { renameTargetPlaylist = null },
            title = { Text("إعادة تسمية القائمة", fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    singleLine = true,
                    label = { Text("الاسم الجديد") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedName.isNotBlank()) {
                            onRenamePlaylist(target.id, editedName.trim())
                            renameTargetPlaylist = null
                        }
                    },
                    enabled = editedName.isNotBlank()
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTargetPlaylist = null }) { Text("إلغاء") }
            }
        )
    }

    // Delete Playlist Confirm Dialog
    deleteTargetPlaylist?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTargetPlaylist = null },
            title = { Text("حذف قائمة التشغيل", fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف قائمة «${target.nameAr}» نهائياً؟", fontFamily = CairoFontFamily) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePlaylist(target.id)
                        if (openedPlaylistId == target.id) openedPlaylistId = null
                        deleteTargetPlaylist = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    )
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetPlaylist = null }) { Text("إلغاء") }
            }
        )
    }

    // Clear Downloads Confirm Dialog
    if (showClearDownloadsDialog) {
        AlertDialog(
            onDismissRequest = { showClearDownloadsDialog = false },
            title = { Text("حذف جميع المحفوظات", fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("سيتم حذف جميع الملفات الصوتية المحفوظة للاستماع بدون إنترنت لتوفير المساحة.", fontFamily = CairoFontFamily) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllDownloads()
                        showClearDownloadsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    )
                ) {
                    Text("حذف الكل")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDownloadsDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // Clear History Confirm Dialog
    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("مسح سجل الاستماع", fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد مسح سجل المقاطع التي استمعت إليها مؤخراً؟", fontFamily = CairoFontFamily) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    )
                ) {
                    Text("مسح")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // Pro Playlist Detail / Reorder / Duplicate / Full-Offline Download Sheet
    manageSheetPlaylistId?.let { targetId ->
        val pl = studioPrefs.customPlaylists.firstOrNull { it.id == targetId }
        if (pl != null) {
            val resolved = remember(pl, studioPrefs) { resolvePlaylistTracks(pl, studioPrefs) }
            MochyPlaylistDetailSheet(
                playlist = pl,
                resolvedTracks = resolved,
                downloadedIds = downloadedIds,
                batchStatus = batchStatus,
                failedBatchCount = failedBatchCount,
                onPlayTrack = onPlayTrack,
                onShufflePlay = { list ->
                    val shuf = list.shuffled()
                    shuf.firstOrNull()?.let { onPlayTrack(it, shuf) }
                },
                onDownloadAllOffline = { label, tracks ->
                    OfflineAudioDownloadManager.startBatchDownload(
                        context = context,
                        labelAr = label,
                        items = tracks.map { it.id to it.streamUrl }
                    )
                },
                onRetryFailedBatch = { OfflineAudioDownloadManager.retryFailedBatch(context) },
                onCancelBatch = { OfflineAudioDownloadManager.cancelBatchDownload() },
                onUpdateDetails = onUpdatePlaylistDetails,
                onDuplicatePlaylist = onDuplicatePlaylist,
                onDeletePlaylist = { id ->
                    onDeletePlaylist(id)
                    if (openedPlaylistId == id) openedPlaylistId = null
                    manageSheetPlaylistId = null
                },
                onMoveTrack = onMoveTrackInPlaylist,
                onRemoveTrack = onRemoveTrackFromPlaylist,
                onDismiss = { manageSheetPlaylistId = null }
            )
        } else {
            manageSheetPlaylistId = null
        }
    }
}

// =========================================================================
// 3. AUDIO LAB TAB (Live FFT EQ + Audio FX + Speed/Pitch + Player Studio)
// =========================================================================

@Composable
fun MochyAudioLabTab(
    audioState: AudioPlaybackState,
    fxState: AudioFxState,
    studioPrefs: AudioStudioPreferences,
    parametricBands: List<MochyEqBand>,
    onSelectEqPreset: (AudioEqPreset) -> Unit,
    onBandGainChange: (Int, Float) -> Unit,
    onBassChange: (Int) -> Unit,
    onPreampChange: (Float, Boolean) -> Unit,
    onSelectReverbPreset: (MochyReverbPreset) -> Unit,
    onLoudnessChange: (Boolean, Float, Float) -> Unit,
    onSpatialChange: (Boolean, MochySpatialMode, Boolean) -> Unit,
    onEightDToggle: (Boolean) -> Unit,
    onSkipSilenceToggle: (Boolean) -> Unit,
    onNormalizeToggle: (Boolean) -> Unit,
    onToggleDspMaster: () -> Unit = {},
    onPlaybackSpeedChange: (Float) -> Unit,
    onPitchSemitonesChange: (Float) -> Unit,
    onPreservePitchToggle: (Boolean) -> Unit,
    onSelectCoverStyle: (MochyCoverStyle) -> Unit,
    onSelectBackgroundStyle: (MochyBackgroundStyle) -> Unit,
    onSelectSeekBarStyle: (MochySeekBarStyle) -> Unit,
    onSelectTransportLayout: (MochyTransportLayout) -> Unit,
    onSelectBottomBarStyle: (MochyBottomBarStyle) -> Unit,
    onSetCrossfadeSeconds: (Int) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val haptic = LocalHapticFeedback.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listBottomPadding = 168.dp + navBottom

    var selectedSection by rememberSaveable { mutableIntStateOf(0) }

    val eqHasBoost = fxState.preset != AudioEqPreset.BALANCED ||
        fxState.bandGainsDb.any { abs(it) > 0.1f } ||
        abs(fxState.preampDb) > 0.1f
    val fxHasActive = fxState.bassStrength > 0 ||
        fxState.reverbPreset != MochyReverbPreset.OFF ||
        fxState.loudnessEnabled ||
        fxState.spatialEnabled ||
        fxState.eightDEnabled ||
        fxState.monoAudio
    val speedPitchActive = abs(audioState.playbackSpeed - 1.0f) > 0.01f ||
        abs(audioState.pitchSemitones) > 0.1f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("mochy_audio_lab_tab"),
        contentPadding = PaddingValues(top = 0.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Single Clean Top Bar with Interactive A/B Master DSP Toggle Pill
        item(key = "lab_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    MochyCircleBackButton(onClick = onBack)
                    Column {
                        Text(
                            text = "المعادل والمختبر",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 27.sp,
                            color = colorScheme.onBackground,
                            maxLines = 1
                        )
                        Text(
                            text = "معالجة صوتية فورية وتخصيص كامل للمشغّل",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.5.sp,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleDspMaster()
                    },
                    shape = CircleShape,
                    color = if (fxState.dspActive) {
                        colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.16f)
                    } else {
                        colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.72f)
                    },
                    modifier = Modifier.testTag("audio_lab_dsp_master_toggle")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        PulsingLiveDot(
                            color = if (fxState.dspActive) colorScheme.primary else colorScheme.outline,
                            size = 6.dp
                        )
                        Text(
                            text = if (fxState.dspActive) "DSP نشط" else "DSP متجاوز",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (fxState.dspActive) colorScheme.primary else colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 4-Section Audio Lab Switcher (fixed liveActive = false on Player Appearance!)
        item(key = "lab_section_switcher") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "sec_eq") {
                    AudioLabSectionPill(
                        label = "المعادل EQ",
                        icon = Icons.Filled.Equalizer,
                        selected = selectedSection == 0,
                        liveActive = eqHasBoost,
                        onClick = { selectedSection = 0 }
                    )
                }
                item(key = "sec_fx") {
                    AudioLabSectionPill(
                        label = "المؤثرات FX",
                        icon = Icons.Filled.Tune,
                        selected = selectedSection == 1,
                        liveActive = fxHasActive,
                        onClick = { selectedSection = 1 }
                    )
                }
                item(key = "sec_speed") {
                    AudioLabSectionPill(
                        label = "السرعة والنبرة",
                        icon = Icons.Filled.Speed,
                        selected = selectedSection == 2,
                        liveActive = speedPitchActive,
                        onClick = { selectedSection = 2 }
                    )
                }
                item(key = "sec_studio") {
                    AudioLabSectionPill(
                        label = "مظهر المشغّل",
                        icon = Icons.Filled.Style,
                        selected = selectedSection == 3,
                        liveActive = false,
                        onClick = { selectedSection = 3 }
                    )
                }
            }
        }

        when (selectedSection) {
            // =====================================================
            // SECTION 0: PARAMETRIC EQ + LIVE FFT SPECTRUM GRAPH
            // =====================================================
            0 -> {
                item(key = "eq_fft_graph") {
                    MochyLiveEqSpectrumCard(
                        isPlaying = audioState.isPlaying,
                        fxState = fxState,
                        parametricBands = parametricBands,
                        onBandGainChange = onBandGainChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }

                // Horizontal 9 EQ Presets
                item(key = "eq_presets_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "أنماط المعادل الجاهزة",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = colorScheme.onBackground
                            )
                            Text(
                                text = fxState.preset.labelAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(AudioEqPreset.entries, key = { it.id }) { preset ->
                                val selected = preset == fxState.preset
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectEqPreset(preset)
                                    },
                                    shape = CircleShape,
                                    color = if (selected) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.50f else 0.72f),
                                ) {
                                    Text(
                                        text = preset.labelAr,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = fxState.preset.subtitleAr,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }

                // 5 Frequency Band Precision Sliders (All LTR so dragging right ALWAYS increases!)
                item(key = "eq_band_sliders") {
                    EditorialSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "نطاقات التردد الخمسة",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = colorScheme.onSurface
                                )
                                TextButton(
                                    onClick = { onSelectEqPreset(AudioEqPreset.BALANCED) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "تصفير",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        color = colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            for (bandIdx in 0 until 5) {
                                val gain = fxState.bandGainsDb.getOrElse(bandIdx) { 0f }
                                val label = fxState.bandLabels.getOrElse(bandIdx) { "${bandIdx + 1}" }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.width(58.dp)
                                    )
                                    LtrAudioSlider(
                                        value = gain.coerceIn(-12f, 12f),
                                        onValueChange = { next ->
                                            val snapped = (next * 2f).roundToInt() / 2f
                                            onBandGainChange(bandIdx, snapped)
                                        },
                                        valueRange = -12f..12f,
                                        accentColor = colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatSignedDbAr(gain),
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (abs(gain) > 0.1f) colorScheme.primary else colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(54.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Preamp & Auto-Preamp Headroom Card (LTR Slider)
                item(key = "eq_preamp_card") {
                    EditorialSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الكسب الأولي (Preamp)",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = formatSignedDbAr(fxState.preampDb),
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                            LtrAudioSlider(
                                value = fxState.preampDb.coerceIn(-12f, 6f),
                                onValueChange = { v ->
                                    val snapped = (v * 2f).roundToInt() / 2f
                                    onPreampChange(snapped, fxState.autoPreamp)
                                },
                                valueRange = -12f..6f,
                                accentColor = colorScheme.primary
                            )
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                            LabToggleRow(
                                title = "حماية تلقائية من التشويش (Auto-Preamp)",
                                subtitle = "يضبط الهامش الصوتي تلقائياً مع محدد القمم الشفاف",
                                checked = fxState.autoPreamp,
                                onCheckedChange = { onPreampChange(fxState.preampDb, it) }
                            )
                        }
                    }
                }
            }

            // =====================================================
            // SECTION 1: AUDIO FX (Bass, Freeverb, Loudness, Spatial, 8D)
            // =====================================================
            1 -> {
                // Bass Boost (LTR Slider)
                item(key = "fx_bass_card") {
                    val bassPct = (fxState.bassStrength / 10).coerceIn(0, 100)
                    EditorialSurfaceCard(
                        accentBorder = if (bassPct > 0) colorScheme.primary.copy(alpha = 0.4f) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                                        imageVector = Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "تعزيز الجهير (Bass Boost)",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "${toArabicDigits(bassPct)}%",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                            LtrAudioSlider(
                                value = bassPct.toFloat(),
                                onValueChange = { onBassChange((it * 10f).roundToInt().coerceIn(0, 1000)) },
                                valueRange = 0f..100f,
                                accentColor = colorScheme.primary
                            )
                        }
                    }
                }

                // Freeverb Room Reverb Presets (Universal Copy)
                item(key = "fx_reverb_card") {
                    EditorialSurfaceCard(
                        accentBorder = if (fxState.reverbPreset != MochyReverbPreset.OFF) {
                            colorScheme.secondary.copy(alpha = 0.45f)
                        } else {
                            null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SurroundSound,
                                    contentDescription = null,
                                    tint = colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "صدى القاعات (Freeverb)",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = colorScheme.onSurface
                                )
                            }
                            val reverbPairs = remember { MochyReverbPreset.entries.chunked(2) }
                            reverbPairs.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { preset ->
                                        val selected = fxState.reverbPreset == preset
                                        Surface(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectReverbPreset(preset)
                                            },
                                            shape = RoundedCornerShape(15.dp),
                                            color = if (selected) {
                                                colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)
                                            } else {
                                                colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.48f else 0.60f)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = preset.labelAr,
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) colorScheme.primary else colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = preset.subtitleAr,
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Loudness Enhancer & Compressor (LTR Sliders)
                item(key = "fx_loudness_card") {
                    EditorialSurfaceCard(
                        accentBorder = if (fxState.loudnessEnabled) colorScheme.primary.copy(alpha = 0.4f) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LabToggleRow(
                                title = "معزّز الجهارة والضاغط الصوتي",
                                subtitle = "يرفع وضوح الصوت المنخفض بضاغط ستيريو ناعم",
                                checked = fxState.loudnessEnabled,
                                onCheckedChange = { enabled ->
                                    onLoudnessChange(enabled, fxState.loudnessBoostDb, fxState.loudnessCompression)
                                }
                            )

                            val loudnessPresets = remember {
                                listOf(
                                    Triple("لطيف", 2.5f, 0.22f),
                                    Triple("قوي", 5.5f, 0.45f),
                                    Triple("ليلي", 3.0f, 0.72f),
                                    Triple("أقصى", 9.0f, 0.85f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                loudnessPresets.forEach { (label, boost, comp) ->
                                    val isMatch = fxState.loudnessEnabled &&
                                        abs(fxState.loudnessBoostDb - boost) < 0.4f &&
                                        abs(fxState.loudnessCompression - comp) < 0.08f
                                    Surface(
                                        onClick = { onLoudnessChange(true, boost, comp) },
                                        shape = CircleShape,
                                        color = if (isMatch) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = label,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMatch) colorScheme.onPrimary else colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("قوة التضخيم", fontFamily = CairoFontFamily, fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                                Text(
                                    text = "+${toArabicDigits(String.format(Locale.US, "%.1f", fxState.loudnessBoostDb))} dB",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                            LtrAudioSlider(
                                value = fxState.loudnessBoostDb.coerceIn(0f, 12f),
                                onValueChange = { v -> onLoudnessChange(true, v, fxState.loudnessCompression) },
                                valueRange = 0f..12f,
                                accentColor = colorScheme.primary
                            )

                            val compPct = (fxState.loudnessCompression * 100f).roundToInt().coerceIn(0, 100)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ضغط المدى الديناميكي", fontFamily = CairoFontFamily, fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${toArabicDigits(compPct)}%",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                            LtrAudioSlider(
                                value = fxState.loudnessCompression.coerceIn(0f, 1f),
                                onValueChange = { c -> onLoudnessChange(true, fxState.loudnessBoostDb, c) },
                                valueRange = 0f..1f,
                                accentColor = colorScheme.primary
                            )
                        }
                    }
                }

                // Spatial Audio & Mono Card
                item(key = "fx_spatial_card") {
                    EditorialSurfaceCard(
                        accentBorder = if (fxState.spatialEnabled || fxState.monoAudio) {
                            colorScheme.primary.copy(alpha = 0.4f)
                        } else {
                            null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LabToggleRow(
                                title = "الصوت المكاني (Spatial Audio)",
                                subtitle = "مسرح صوتي طبيعي يقلل إجهاد السماعات",
                                checked = fxState.spatialEnabled,
                                onCheckedChange = { enabled ->
                                    onSpatialChange(enabled, fxState.spatialMode, fxState.monoAudio)
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MochySpatialMode.entries.forEach { mode ->
                                    val selected = fxState.spatialMode == mode && fxState.spatialEnabled
                                    Surface(
                                        onClick = { onSpatialChange(true, mode, fxState.monoAudio) },
                                        shape = RoundedCornerShape(15.dp),
                                        color = if (selected) {
                                            colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)
                                        } else {
                                            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.48f else 0.60f)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(11.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (mode == MochySpatialMode.CROSSFEED) Icons.Filled.Headphones else Icons.Filled.SpatialAudioOff,
                                                contentDescription = null,
                                                tint = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            Text(
                                                text = mode.labelAr,
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) colorScheme.primary else colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = mode.subtitleAr,
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                            LabToggleRow(
                                title = "صوت أحادي (Mono Audio)",
                                subtitle = "يدمج القناتين اليمنى واليسرى للاستماع بسماعة واحدة",
                                checked = fxState.monoAudio,
                                onCheckedChange = { mono ->
                                    onSpatialChange(fxState.spatialEnabled, fxState.spatialMode, mono)
                                }
                            )
                        }
                    }
                }

                // 8D + Skip Silence + Normalization Card
                item(key = "fx_extra_switches") {
                    EditorialSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LabToggleRow(
                                title = "صوت محيطي دوّار 8D",
                                subtitle = "حركة صوتية ناعمة تدور حول الرأس عند استخدام السماعات",
                                checked = fxState.eightDEnabled,
                                onCheckedChange = onEightDToggle
                            )
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                            LabToggleRow(
                                title = "تخطي الصمت (Skip Silence)",
                                subtitle = "يتجاوز الوقفات الطويلة تلقائياً في المحاضرات والبودكاست",
                                checked = audioState.skipSilence,
                                onCheckedChange = onSkipSilenceToggle
                            )
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                            LabToggleRow(
                                title = "موازنة مستوى الصوت (Normalization)",
                                subtitle = "يحافظ على مستوى صوت متوازن بين كل المقاطع",
                                checked = fxState.normalizeAudio,
                                onCheckedChange = onNormalizeToggle
                            )
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                            MochyCrossfadeSelectorRow(
                                selectedSeconds = studioPrefs.crossfadeSeconds,
                                onSelectSeconds = onSetCrossfadeSeconds
                            )
                        }
                    }
                }
            }

            // =====================================================
            // SECTION 2: SPEED & PITCH STUDIO (All LTR Sliders!)
            // =====================================================
            2 -> {
                item(key = "speed_control_card") {
                    val speed = audioState.playbackSpeed.coerceIn(0.25f, 2.0f)
                    EditorialSurfaceCard(
                        accentBorder = if (abs(speed - 1f) > 0.01f) colorScheme.primary.copy(alpha = 0.4f) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "سرعة التشغيل",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f))
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${toArabicDigits(String.format(Locale.US, "%.2f", speed))}×",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.primary
                                        )
                                    }
                                    if (abs(speed - 1f) > 0.01f) {
                                        IconButton(
                                            onClick = { onPlaybackSpeedChange(1.0f) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.RestartAlt,
                                                contentDescription = "إعادة السرعة للوضع العادي",
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // LTR Speed Row: (-) on left, (+) on right, dragging right ALWAYS increases!
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val next = ((speed - 0.05f) * 20f).roundToInt() / 20f
                                            onPlaybackSpeedChange(next.coerceIn(0.25f, 2.0f))
                                        },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.surfaceVariant)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Remove,
                                            contentDescription = "إبطاء 0.05",
                                            tint = colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Slider(
                                        value = speed,
                                        onValueChange = { raw ->
                                            val snapped = (raw * 20f).roundToInt() / 20f
                                            onPlaybackSpeedChange(snapped.coerceIn(0.25f, 2.0f))
                                        },
                                        valueRange = 0.25f..2.0f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = colorScheme.primary,
                                            activeTrackColor = colorScheme.primary,
                                            inactiveTrackColor = colorScheme.surfaceVariant
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            val next = ((speed + 0.05f) * 20f).roundToInt() / 20f
                                            onPlaybackSpeedChange(next.coerceIn(0.25f, 2.0f))
                                        },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.surfaceVariant)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "تسريع 0.05",
                                            tint = colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Pitch & Preserve Pitch Card (LTR Slider)
                item(key = "pitch_control_card") {
                    val semi = audioState.pitchSemitones.coerceIn(-12f, 12f)
                    EditorialSurfaceCard(
                        accentBorder = if (abs(semi) > 0.1f) colorScheme.secondary.copy(alpha = 0.45f) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LabToggleRow(
                                title = "الحفاظ على النبرة الأصلية (Preserve Pitch)",
                                subtitle = "يمنع تغيّر طبقة الصوت تلقائياً عند تسريع أو إبطاء التشغيل",
                                checked = audioState.preservePitch,
                                onCheckedChange = onPreservePitchToggle
                            )
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "إزاحة النبرة (Pitch)",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val sign = if (semi > 0.1f) "+" else if (semi < -0.1f) "-" else ""
                                    Text(
                                        text = "$sign${toArabicDigits(abs(semi).roundToInt())} نصف نغمة",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.secondary
                                    )
                                    if (abs(semi) > 0.1f) {
                                        IconButton(
                                            onClick = { onPitchSemitonesChange(0f) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.RestartAlt,
                                                contentDescription = "تصفير النبرة",
                                                tint = colorScheme.secondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            LtrAudioSlider(
                                value = semi,
                                onValueChange = { onPitchSemitonesChange(it.roundToInt().toFloat().coerceIn(-12f, 12f)) },
                                valueRange = -12f..12f,
                                steps = 23,
                                accentColor = colorScheme.secondary
                            )
                        }
                    }
                }

                // 1-Tap Speed Presets (Universal Copy — Zero "Mochy" Text)
                item(key = "speed_presets_card") {
                    EditorialSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "أوضاع سرعة التشغيل السريعة",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = colorScheme.onSurface
                            )
                            val presets = remember {
                                listOf(
                                    SpeedMoodPreset("عادي ١×", "سرعة التشغيل الأصلية", 1.0f, 0f, true, false),
                                    SpeedMoodPreset("متأنٍ ٠.٨٥×", "للاستماع الهادئ", 0.85f, 0f, true, false),
                                    SpeedMoodPreset("Slowed + Reverb", "أجواء حالمة عميقة", 0.85f, -2f, false, true),
                                    SpeedMoodPreset("مراجعة ١.٢٥×", "للاستماع السريع والمراجعة", 1.25f, 0f, true, false),
                                    SpeedMoodPreset("سريع ١.٥×", "للمحاضرات والبودكاست", 1.5f, 0f, true, false),
                                    SpeedMoodPreset("مضاعف ٢×", "تصفح سريع جداً", 2.0f, 0f, true, false)
                                )
                            }
                            presets.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { preset ->
                                        val isCurrent = abs(audioState.playbackSpeed - preset.speed) < 0.02f &&
                                            abs(audioState.pitchSemitones - preset.pitch) < 0.4f &&
                                            audioState.preservePitch == preset.preservePitch
                                        Surface(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onPreservePitchToggle(preset.preservePitch)
                                                onPlaybackSpeedChange(preset.speed)
                                                onPitchSemitonesChange(preset.pitch)
                                                if (preset.enableDreamyReverb) {
                                                    onSelectReverbPreset(MochyReverbPreset.DREAMY)
                                                } else if (preset.speed == 1.0f && fxState.reverbPreset == MochyReverbPreset.DREAMY) {
                                                    onSelectReverbPreset(MochyReverbPreset.OFF)
                                                }
                                            },
                                            shape = RoundedCornerShape(15.dp),
                                            color = if (isCurrent) {
                                                colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)
                                            } else {
                                                colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.48f else 0.60f)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = preset.titleAr,
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCurrent) colorScheme.primary else colorScheme.onSurface
                                                )
                                                Text(
                                                    text = preset.subtitleAr,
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
                    }
                }
            }

            // =====================================================
            // SECTION 3: PLAYER APPEARANCE STUDIO
            // =====================================================
            else -> {
                // 1. Cover Style Visual Picker
                item(key = "studio_cover_styles") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "نمط عرض الغلاف",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(MochyCoverStyle.entries, key = { it.id }) { style ->
                                CoverStylePreviewCard(
                                    style = style,
                                    selected = studioPrefs.coverStyle == style,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectCoverStyle(style)
                                    }
                                )
                            }
                        }
                    }
                }

                // 2. Background Style Visual Picker
                item(key = "studio_bg_styles") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "خلفية المشغّل",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(MochyBackgroundStyle.entries, key = { it.id }) { style ->
                                BackgroundStylePreviewCard(
                                    style = style,
                                    selected = studioPrefs.backgroundStyle == style,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectBackgroundStyle(style)
                                    }
                                )
                            }
                        }
                    }
                }

                // 3. SeekBar Style Live Animated Picker
                item(key = "studio_seekbar_styles") {
                    EditorialSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "شكل شريط التقدم (معاينة حيّة)",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = colorScheme.onSurface
                            )
                            MochySeekBarStyle.entries.forEach { style ->
                                val selected = studioPrefs.seekBarStyle == style
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectSeekBarStyle(style)
                                    },
                                    shape = RoundedCornerShape(15.dp),
                                    color = if (selected) {
                                        colorScheme.primary.copy(alpha = if (isDark) 0.20f else 0.12f)
                                    } else {
                                        colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.44f else 0.55f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = style.labelAr,
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) colorScheme.primary else colorScheme.onSurface
                                            )
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        MochySeekBarPreviewTrack(
                                            style = style,
                                            activeColor = colorScheme.primary,
                                            inactiveColor = colorScheme.outlineVariant.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Transport Row Layout Picker
                item(key = "studio_transport_layout") {
                    EditorialSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "تخطيط أزرار التحكم",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = colorScheme.onSurface
                            )
                            MochyTransportLayout.entries.forEach { layout ->
                                val selected = studioPrefs.transportLayout == layout
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTransportLayout(layout)
                                    },
                                    shape = RoundedCornerShape(15.dp),
                                    color = if (selected) {
                                        colorScheme.primary.copy(alpha = if (isDark) 0.20f else 0.12f)
                                    } else {
                                        colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.44f else 0.55f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = layout.labelAr,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) colorScheme.primary else colorScheme.onSurface
                                        )
                                        TransportLayoutMiniPreview(
                                            layout = layout,
                                            tint = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Bottom Bar Style Picker
                item(key = "studio_bottom_bar_style") {
                    EditorialSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "الشريط السفلي للمشغّل",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MochyBottomBarStyle.entries.forEach { barStyle ->
                                    val selected = studioPrefs.bottomBarStyle == barStyle
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectBottomBarStyle(barStyle)
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) {
                                            colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)
                                        } else {
                                            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.44f else 0.55f)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (barStyle == MochyBottomBarStyle.CARD_STACK) {
                                                    Icons.AutoMirrored.Filled.QueueMusic
                                                } else {
                                                    Icons.AutoMirrored.Filled.VolumeUp
                                                },
                                                contentDescription = null,
                                                tint = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(23.dp)
                                            )
                                            Text(
                                                text = barStyle.labelAr,
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) colorScheme.primary else colorScheme.onSurface,
                                                textAlign = TextAlign.Center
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

// =========================================================================
// Live FFT Spectrum + Parametric EQ Curve Graph (Zero-Recomposition Draw Phase)
// =========================================================================

@Composable
private fun MochyLiveEqSpectrumCard(
    isPlaying: Boolean,
    fxState: AudioFxState,
    parametricBands: List<MochyEqBand>,
    onBandGainChange: (Int, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val haptic = LocalHapticFeedback.current
    val latestOnBandGainChange by rememberUpdatedState(onBandGainChange)

    DisposableEffect(Unit) {
        MochyAudioTap.listen()
        onDispose { MochyAudioTap.stopListening() }
    }

    val fftFrequencies = remember { MochyResponseCurve.logSpaced(36, 30.0, 16_000.0) }
    val spectrumAnalyzer = remember(fftFrequencies) { MochySpectrumAnalyzer(fftFrequencies) }
    val curveFrequencies = remember { MochyResponseCurve.logSpaced(96, 20.0, 20_000.0) }
    val responseCurve = remember(curveFrequencies) { MochyResponseCurve(curveFrequencies) }
    val curveDb = remember(parametricBands) { responseCurve.response(parametricBands).copyOf() }

    val fftTick = remember { mutableIntStateOf(0) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isActive) {
                spectrumAnalyzer.update()
                fftTick.intValue++
                delay(33L)
            }
        } else {
            repeat(38) {
                spectrumAnalyzer.update()
                fftTick.intValue++
                delay(33L)
            }
        }
    }

    var activeDragBand by remember { mutableIntStateOf(-1) }
    val logMin = remember { log10(20.0) }
    val logMax = remember { log10(20_000.0) }
    val bandNormX = remember {
        AudioFxEngine.BAND_FREQUENCIES_HZ.map { hz ->
            ((log10(hz) - logMin) / (logMax - logMin)).toFloat().coerceIn(0f, 1f)
        }
    }

    EditorialSurfaceCard(
        accentBorder = colorScheme.primary.copy(alpha = 0.32f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "منحنى الاستجابة والطيف الحي (FFT)",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = "اسحب النقاط للضبط المباشر",
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                val primary = colorScheme.primary
                val secondary = colorScheme.secondary
                val gridColor = colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.48f)
                val zeroLineColor = colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                val surfaceFill = colorScheme.background.copy(alpha = if (isDark) 0.65f else 0.72f)
                val bandGains = fxState.bandGainsDb

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(surfaceFill)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(bandNormX) {
                                detectTapGestures { offset ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val padY = 14.dp.toPx()
                                    val normX = (offset.x / w).coerceIn(0f, 1f)
                                    val nearest = bandNormX.indices.minByOrNull { abs(bandNormX[it] - normX) } ?: 0
                                    val gain = (((h * 0.5f - offset.y) / (h * 0.5f - padY)) * 12f).coerceIn(-12f, 12f)
                                    val snapped = (gain * 2f).roundToInt() / 2f
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    latestOnBandGainChange(nearest, snapped)
                                }
                            }
                            .pointerInput(bandNormX) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val normX = (start.x / w).coerceIn(0f, 1f)
                                        activeDragBand = bandNormX.indices.minByOrNull { abs(bandNormX[it] - normX) } ?: 0
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    onDragEnd = { activeDragBand = -1 },
                                    onDragCancel = { activeDragBand = -1 },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        if (activeDragBand in 0..4) {
                                            val h = size.height.toFloat().coerceAtLeast(1f)
                                            val padY = 14.dp.toPx()
                                            val gain = (((h * 0.5f - change.position.y) / (h * 0.5f - padY)) * 12f)
                                                .coerceIn(-12f, 12f)
                                            val snapped = (gain * 2f).roundToInt() / 2f
                                            latestOnBandGainChange(activeDragBand, snapped)
                                        }
                                    }
                                )
                            }
                    ) {
                        @Suppress("UNUSED_VARIABLE")
                        val drawTick = fftTick.intValue

                        val w = size.width
                        val h = size.height
                        val padX = 12.dp.toPx()
                        val padY = 14.dp.toPx()
                        val usableW = (w - padX * 2f).coerceAtLeast(1f)
                        val usableHalfH = (h * 0.5f - padY).coerceAtLeast(1f)
                        val centerY = h * 0.5f

                        fun dbToY(db: Float): Float =
                            (centerY - (db / 12f) * usableHalfH).coerceIn(padY * 0.4f, h - padY * 0.4f)

                        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        listOf(12f, 6f, 0f, -6f, -12f).forEach { db ->
                            val y = dbToY(db)
                            drawLine(
                                color = if (db == 0f) zeroLineColor else gridColor,
                                start = Offset(padX, y),
                                end = Offset(w - padX, y),
                                strokeWidth = if (db == 0f) 1.2.dp.toPx() else 0.7.dp.toPx(),
                                pathEffect = if (db == 0f) null else dash
                            )
                        }

                        bandNormX.forEach { nx ->
                            val x = padX + nx * usableW
                            drawLine(
                                color = gridColor,
                                start = Offset(x, padY * 0.5f),
                                end = Offset(x, h - padY * 0.5f),
                                strokeWidth = 0.7.dp.toPx()
                            )
                        }

                        val levels = spectrumAnalyzer.levels
                        val barSlot = usableW / levels.size
                        val barW = (barSlot * 0.62f).coerceAtLeast(2.dp.toPx())
                        val barCorner = CornerRadius(barW * 0.5f, barW * 0.5f)
                        val barBrush = Brush.verticalGradient(
                            0.0f to primary.copy(alpha = 0.52f),
                            0.65f to secondary.copy(alpha = 0.30f),
                            1.0f to primary.copy(alpha = 0.06f)
                        )
                        for (i in levels.indices) {
                            val normLevel = ((levels[i] + 72f) / 66f).coerceIn(0f, 1f)
                            if (normLevel > 0.015f) {
                                val barH = normLevel * (h - padY)
                                val left = padX + i * barSlot + (barSlot - barW) * 0.5f
                                drawRoundRect(
                                    brush = barBrush,
                                    topLeft = Offset(left, h - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = barCorner
                                )
                            }
                        }

                        if (curveDb.isNotEmpty()) {
                            val strokePath = Path()
                            val fillPath = Path()
                            for (i in curveDb.indices) {
                                val x = padX + (i.toFloat() / (curveDb.lastIndex.coerceAtLeast(1))) * usableW
                                val y = dbToY(curveDb[i].toFloat().coerceIn(-12f, 12f))
                                if (i == 0) {
                                    strokePath.moveTo(x, y)
                                    fillPath.moveTo(x, centerY)
                                    fillPath.lineTo(x, y)
                                } else {
                                    strokePath.lineTo(x, y)
                                    fillPath.lineTo(x, y)
                                }
                            }
                            fillPath.lineTo(padX + usableW, centerY)
                            fillPath.close()

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    0.0f to primary.copy(alpha = 0.28f),
                                    0.5f to secondary.copy(alpha = 0.14f),
                                    1.0f to primary.copy(alpha = 0.22f)
                                )
                            )
                            drawPath(
                                path = strokePath,
                                brush = Brush.horizontalGradient(listOf(secondary, primary, secondary)),
                                style = Stroke(
                                    width = 2.6.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        bandNormX.forEachIndexed { idx, nx ->
                            val x = padX + nx * usableW
                            val gain = bandGains.getOrElse(idx) { 0f }
                            val y = dbToY(gain)
                            val isDragged = activeDragBand == idx
                            drawCircle(
                                color = primary.copy(alpha = if (isDragged) 0.34f else 0.20f),
                                radius = if (isDragged) 13.dp.toPx() else 9.dp.toPx(),
                                center = Offset(x, y)
                            )
                            drawCircle(
                                color = primary,
                                radius = if (isDragged) 6.5.dp.toPx() else 5.dp.toPx(),
                                center = Offset(x, y)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.2.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz").forEach { hz ->
                        Text(
                            text = hz,
                            fontFamily = CairoFontFamily,
                            fontSize = 10.sp,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// Shared Editorial Primitives, Library Cards & Resolvers
// =========================================================================

@Composable
private fun EditorialSurfaceCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    accentBorder: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val borderColor = accentBorder ?: colorScheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.65f)
    val shape = RoundedCornerShape(cornerRadius)

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = containerColor,
            modifier = modifier,
            content = content
        )
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            modifier = modifier,
            content = content
        )
    }
}

@Composable
private fun LtrAudioSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    steps: Int = 0,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = colorScheme.surfaceVariant
            ),
            modifier = modifier
        )
    }
}

@Composable
private fun MochyLibraryCategoryTile(
    label: String,
    count: Int,
    accentColor: Color,
    fallbackIcon: ImageVector,
    coverTracks: List<AudioTrackItem>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val interactionSource = remember { MutableInteractionSource() }
    val bgStart = if (isDark) {
        lerp(colorScheme.surface, accentColor, 0.14f)
    } else {
        lerp(colorScheme.surface, accentColor, 0.08f)
    }
    val bgEnd = if (isDark) {
        lerp(colorScheme.surfaceVariant, accentColor, 0.24f)
    } else {
        lerp(colorScheme.surfaceVariant, accentColor, 0.16f)
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = modifier
            .height(82.dp)
            .pressBounce(interactionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(16.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(bgStart, bgEnd)))
                .clipToBounds()
        ) {
            // Fanned dual cover stack cropped cleanly at bottom-end
            FannedDualCoverStack(
                tracks = coverTracks,
                fallbackIcon = fallbackIcon,
                accentColor = accentColor,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 10.dp)
            )

            // Crisp label + bold 28sp Arabic-Indic count on start edge
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 13.dp, end = 60.dp, top = 10.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = toArabicDigits(count),
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    lineHeight = 30.sp,
                    color = colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MochyLibraryWideHighlightCard(
    title: String,
    subtitle: String,
    badgeText: String,
    accentColor: Color,
    fallbackIcon: ImageVector,
    coverTracks: List<AudioTrackItem>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val interactionSource = remember { MutableInteractionSource() }
    val bgStart = if (isDark) {
        lerp(colorScheme.surface, accentColor, 0.18f)
    } else {
        lerp(colorScheme.surface, accentColor, 0.09f)
    }
    val bgEnd = if (isDark) {
        lerp(colorScheme.surfaceVariant, accentColor, 0.32f)
    } else {
        lerp(colorScheme.surfaceVariant, accentColor, 0.19f)
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .pressBounce(interactionSource, pressedScale = 0.985f)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(bgStart, bgEnd)))
                .clipToBounds()
        ) {
            FannedDualCoverStack(
                tracks = coverTracks,
                fallbackIcon = fallbackIcon,
                accentColor = accentColor,
                coverSize = 56.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 6.dp, y = 10.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 86.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = if (isDark) 0.25f else 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontFamily = CairoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else accentColor
                        )
                    }
                }
                Text(
                    text = subtitle,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.5.sp,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun FannedDualCoverStack(
    tracks: List<AudioTrackItem>,
    fallbackIcon: ImageVector,
    accentColor: Color,
    coverSize: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    Box(
        modifier = modifier.size(coverSize + 18.dp),
        contentAlignment = Alignment.Center
    ) {
        // Back tilted layer
        val backTrack = tracks.getOrNull(1)
        Box(
            modifier = Modifier
                .size(coverSize - 4.dp)
                .offset(x = (-12).dp, y = (-5).dp)
                .graphicsLayer { rotationZ = -13f }
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = if (isDark) 0.32f else 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            if (backTrack != null) {
                MochyArtworkImage(
                    track = backTrack,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Front tilted cover layer
        val frontTrack = tracks.firstOrNull()
        Box(
            modifier = Modifier
                .size(coverSize)
                .graphicsLayer { rotationZ = 9f }
                .clip(RoundedCornerShape(11.dp))
                .background(accentColor.copy(alpha = if (isDark) 0.45f else 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            if (frontTrack != null) {
                MochyArtworkImage(
                    track = frontTrack,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = null,
                    tint = if (isDark) Color.White.copy(alpha = 0.85f) else accentColor,
                    modifier = Modifier.size(coverSize * 0.46f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryTrackCollectionSheet(
    title: String,
    subtitle: String,
    tracks: List<AudioTrackItem>,
    audioState: AudioPlaybackState,
    studioPrefs: AudioStudioPreferences,
    downloadedIds: Set<String>,
    downloadProgress: Map<String, Float>,
    onDismiss: () -> Unit,
    onPlayTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onToggleFavorite: (AudioTrackItem) -> Unit,
    onDownloadTrack: (AudioTrackItem) -> Unit,
    onOpenTrackMenu: (AudioTrackItem, List<AudioTrackItem>) -> Unit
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
                .heightIn(max = 580.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                if (tracks.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallActionPill(
                            label = "تشغيل",
                            icon = Icons.Filled.PlayArrow,
                            primary = true,
                            onClick = { onPlayTrack(tracks.first(), tracks) }
                        )
                        SmallActionPill(
                            label = "عشوائي",
                            icon = Icons.Filled.Shuffle,
                            primary = false,
                            onClick = {
                                val shuf = tracks.shuffled()
                                onPlayTrack(shuf.first(), shuf)
                            }
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.6.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.38f),
                modifier = Modifier.padding(top = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp)
            ) {
                itemsIndexed(
                    items = tracks,
                    key = { idx, t -> "sheet_${t.id}_$idx" }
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
                        onPlay = { onPlayTrack(track, tracks) },
                        onToggleFavorite = { onToggleFavorite(track) },
                        onDownload = if (!track.isLocal && !track.isLiveStream) {
                            { onDownloadTrack(track) }
                        } else {
                            null
                        },
                        onOpenMenu = { onOpenTrackMenu(track, tracks) },
                        showDivider = idx < tracks.lastIndex,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistOverviewCard(
    playlist: MochyPlaylist,
    tracks: List<AudioTrackItem>,
    onOpen: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    EditorialSurfaceCard(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (tracks.isNotEmpty()) {
                        MochyArtworkImage(
                            track = tracks.first(),
                            contentDescription = playlist.nameAr,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.nameAr,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append("${toArabicDigits(tracks.size)} مقطع")
                            if (playlist.descriptionAr.isNotBlank()) {
                                append(" • ")
                                append(playlist.descriptionAr)
                            }
                        },
                        fontFamily = CairoFontFamily,
                        fontSize = 11.5.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    IconButton(onClick = onRename, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "إعادة تسمية",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "حذف القائمة",
                            tint = colorScheme.error.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (tracks.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallActionPill(
                        label = "تشغيل الكل",
                        icon = Icons.Filled.PlayArrow,
                        primary = true,
                        onClick = onPlayAll
                    )
                    SmallActionPill(
                        label = "عشوائي",
                        icon = Icons.Filled.Shuffle,
                        primary = false,
                        onClick = onShuffle
                    )
                    SmallActionPill(
                        label = "عرض المقاطع",
                        icon = Icons.AutoMirrored.Filled.QueueMusic,
                        primary = false,
                        onClick = onOpen
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallActionPill(
    label: String,
    icon: ImageVector,
    primary: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (primary) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = 0.8f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (primary) colorScheme.onPrimary else colorScheme.onSurface,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (primary) colorScheme.onPrimary else colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LibraryEmptyCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    EditorialSurfaceCard(
        containerColor = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.38f else 0.55f),
        modifier = modifier.fillMaxWidth()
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
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary.copy(alpha = if (isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontFamily = CairoFontFamily,
                fontSize = 12.5.sp,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (ctaLabel != null && onCtaClick != null) {
                Surface(
                    onClick = onCtaClick,
                    shape = CircleShape,
                    color = colorScheme.primary
                ) {
                    Text(
                        text = ctaLabel,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OdometerMiniStat(
    value: String,
    label: String,
    accent: Color
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        MochyArabicOdometer(
            value = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 11.5.sp,
            color = colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SevenDayListeningChartCard(
    dailyListenMinutes: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f

    val last7Days = remember(dailyListenMinutes) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val arabicDays = arrayOf("", "أحد", "إثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
        (6 downTo 0).map { daysAgo ->
            val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val key = fmt.format(dayCal.time)
            val label = if (daysAgo == 0) "اليوم" else arabicDays[dayCal.get(Calendar.DAY_OF_WEEK)]
            DayActivityPoint(
                labelAr = label,
                minutes = (dailyListenMinutes[key] ?: 0).coerceAtLeast(0),
                isToday = daysAgo == 0
            )
        }
    }
    val maxMinutes = remember(last7Days) { (last7Days.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(10) }
    val weekTotal = remember(last7Days) { last7Days.sumOf { it.minutes } }

    val growth = remember { Animatable(0f) }
    LaunchedEffect(last7Days) {
        growth.snapTo(0f)
        growth.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
    }

    EditorialSurfaceCard(modifier = modifier) {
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
                Text(
                    text = "نشاط الاستماع خلال ٧ أيام",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colorScheme.secondaryContainer)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${toArabicDigits(weekTotal)} دقيقة",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSecondaryContainer
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                val primary = colorScheme.primary
                val secondary = colorScheme.secondary
                val trackBg = colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.7f)
                val gridLine = colorScheme.outlineVariant.copy(alpha = 0.4f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                ) {
                    val slotW = size.width / last7Days.size
                    val barW = (slotW * 0.44f).coerceIn(12.dp.toPx(), 26.dp.toPx())
                    val topPad = 8.dp.toPx()
                    val usableH = (size.height - topPad).coerceAtLeast(1f)
                    val corner = CornerRadius(barW * 0.45f, barW * 0.45f)

                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                        val y = topPad + usableH * frac
                        drawLine(
                            color = gridLine,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 0.8.dp.toPx(),
                            pathEffect = dash
                        )
                    }

                    val anim = growth.value
                    last7Days.forEachIndexed { idx, day ->
                        val left = idx * slotW + (slotW - barW) * 0.5f
                        drawRoundRect(
                            color = trackBg,
                            topLeft = Offset(left, topPad),
                            size = Size(barW, usableH),
                            cornerRadius = corner
                        )
                        val frac = (day.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                        val barH = if (day.minutes > 0) {
                            (usableH * frac * anim).coerceAtLeast(8.dp.toPx())
                        } else {
                            0f
                        }
                        if (barH > 0f) {
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = if (day.isToday) {
                                        listOf(secondary, primary)
                                    } else {
                                        listOf(primary, primary.copy(alpha = 0.65f))
                                    }
                                ),
                                topLeft = Offset(left, size.height - barH),
                                size = Size(barW, barH),
                                cornerRadius = corner
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    last7Days.forEach { day ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day.labelAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                                color = if (day.isToday) colorScheme.primary else colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = if (day.minutes > 0) toArabicDigits(day.minutes) else "·",
                                fontFamily = CairoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (day.minutes > 0) colorScheme.onSurface else colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioLabSectionPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    liveActive: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val bg by animateColorAsState(
        targetValue = if (selected) {
            colorScheme.primary
        } else {
            colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.50f else 0.70f)
        },
        animationSpec = tween(180),
        label = "lab_pill_bg"
    )
    val content by animateColorAsState(
        targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
        animationSpec = tween(180),
        label = "lab_pill_fg"
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = content
            )
            if (liveActive) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (selected) colorScheme.onPrimary else colorScheme.primary)
                )
            }
        }
    }
}

@Composable
private fun LabToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontFamily = CairoFontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontFamily = CairoFontFamily,
                fontSize = 11.5.sp,
                color = colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.onPrimary,
                checkedTrackColor = colorScheme.primary
            )
        )
    }
}

@Composable
private fun CoverStylePreviewCard(
    style: MochyCoverStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    EditorialSurfaceCard(
        containerColor = if (selected) {
            colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.10f)
        } else {
            colorScheme.surface
        },
        accentBorder = if (selected) colorScheme.primary else null,
        onClick = onClick,
        modifier = Modifier.width(136.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.background.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                val primary = colorScheme.primary
                val secondary = colorScheme.secondary
                val outline = colorScheme.outlineVariant
                Canvas(modifier = Modifier.fillMaxSize()) {
                    when (style) {
                        MochyCoverStyle.EDGE_TO_EDGE -> {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(primary.copy(alpha = 0.8f), secondary.copy(alpha = 0.3f), Color.Transparent)
                                ),
                                size = Size(size.width, size.height * 0.78f)
                            )
                        }
                        MochyCoverStyle.SQUARED -> {
                            val side = size.minDimension * 0.68f
                            drawRoundRect(
                                brush = Brush.linearGradient(listOf(primary, secondary)),
                                topLeft = Offset((size.width - side) * 0.5f, (size.height - side) * 0.5f),
                                size = Size(side, side),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                            )
                        }
                        MochyCoverStyle.VINYL -> {
                            val r = size.minDimension * 0.36f
                            val c = Offset(size.width * 0.5f, size.height * 0.5f)
                            drawCircle(color = Color(0xFF1A1D22), radius = r, center = c)
                            drawCircle(color = outline.copy(alpha = 0.5f), radius = r * 0.72f, center = c, style = Stroke(1.dp.toPx()))
                            drawCircle(color = primary, radius = r * 0.38f, center = c)
                            drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = c)
                        }
                        MochyCoverStyle.POSTER -> {
                            val w = size.width * 0.76f
                            val h = size.height * 0.76f
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(primary.copy(alpha = 0.85f), Color(0xFF12161C))),
                                topLeft = Offset((size.width - w) * 0.5f, (size.height - h) * 0.5f),
                                size = Size(w, h),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                            )
                        }
                        MochyCoverStyle.STUDIO_WAVE -> {
                            val bars = floatArrayOf(0.28f, 0.55f, 0.82f, 0.62f, 0.90f, 0.48f, 0.72f, 0.35f)
                            val slot = (size.width * 0.76f) / bars.size
                            val startX = size.width * 0.12f
                            bars.forEachIndexed { i, frac ->
                                val bh = size.height * 0.62f * frac
                                drawRoundRect(
                                    color = if (i % 2 == 0) primary else secondary,
                                    topLeft = Offset(startX + i * slot, (size.height - bh) * 0.5f),
                                    size = Size(slot * 0.62f, bh),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = style.labelAr,
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) colorScheme.primary else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = style.subtitleAr,
                fontFamily = CairoFontFamily,
                fontSize = 10.5.sp,
                color = colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun BackgroundStylePreviewCard(
    style: MochyBackgroundStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val swatchBrush = when (style) {
        MochyBackgroundStyle.AMBIENT -> Brush.linearGradient(
            listOf(
                lerp(colorScheme.primary, Color(0xFF0E141B), 0.35f),
                lerp(colorScheme.secondary, Color(0xFF15202B), 0.35f),
                Color(0xFF0A0D12)
            )
        )
        MochyBackgroundStyle.COVER_GRADIENT -> Brush.verticalGradient(
            listOf(colorScheme.primary.copy(alpha = 0.78f), Color(0xFF101318))
        )
        MochyBackgroundStyle.SANCTUARY_MESH -> Brush.linearGradient(
            listOf(colorScheme.primary, colorScheme.secondary, colorScheme.tertiary)
        )
        MochyBackgroundStyle.DARK_GRADIENT -> Brush.verticalGradient(
            listOf(Color(0xFF20252C), Color(0xFF08090C))
        )
        MochyBackgroundStyle.THEME_SOLID -> Brush.verticalGradient(
            listOf(colorScheme.background, colorScheme.surfaceVariant)
        )
    }

    EditorialSurfaceCard(
        containerColor = if (selected) {
            colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.10f)
        } else {
            colorScheme.surface
        },
        accentBorder = if (selected) colorScheme.primary else null,
        onClick = onClick,
        modifier = Modifier.width(136.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(swatchBrush),
                contentAlignment = Alignment.TopEnd
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Text(
                text = style.labelAr,
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) colorScheme.primary else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = style.subtitleAr,
                fontFamily = CairoFontFamily,
                fontSize = 10.5.sp,
                color = colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun TransportLayoutMiniPreview(
    layout: MochyTransportLayout,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        when (layout) {
            MochyTransportLayout.CLASSIC_THREE -> {
                Icon(Icons.Filled.SkipPrevious, null, tint = tint, modifier = Modifier.size(16.dp))
                Icon(Icons.Filled.PlayArrow, null, tint = tint, modifier = Modifier.size(20.dp))
                Icon(Icons.Filled.SkipNext, null, tint = tint, modifier = Modifier.size(16.dp))
            }
            MochyTransportLayout.TEN_SECONDS -> {
                Icon(Icons.Filled.SkipPrevious, null, tint = tint, modifier = Modifier.size(14.dp))
                Text("-١٠", fontFamily = CairoFontFamily, fontSize = 11.sp, color = tint, fontWeight = FontWeight.Bold)
                Icon(Icons.Filled.PlayArrow, null, tint = tint, modifier = Modifier.size(19.dp))
                Text("+١٠", fontFamily = CairoFontFamily, fontSize = 11.sp, color = tint, fontWeight = FontWeight.Bold)
                Icon(Icons.Filled.SkipNext, null, tint = tint, modifier = Modifier.size(14.dp))
            }
            MochyTransportLayout.QUEUE_REPEAT -> {
                Icon(Icons.Filled.Shuffle, null, tint = tint, modifier = Modifier.size(14.dp))
                Icon(Icons.Filled.SkipPrevious, null, tint = tint, modifier = Modifier.size(15.dp))
                Icon(Icons.Filled.PlayArrow, null, tint = tint, modifier = Modifier.size(19.dp))
                Icon(Icons.Filled.SkipNext, null, tint = tint, modifier = Modifier.size(15.dp))
                Icon(Icons.Filled.Repeat, null, tint = tint, modifier = Modifier.size(14.dp))
            }
        }
    }
}

private data class DayActivityPoint(
    val labelAr: String,
    val minutes: Int,
    val isToday: Boolean
)

private data class SpeedMoodPreset(
    val titleAr: String,
    val subtitleAr: String,
    val speed: Float,
    val pitch: Float,
    val preservePitch: Boolean,
    val enableDreamyReverb: Boolean
)

private fun formatSignedDbAr(db: Float): String {
    val sign = if (db > 0.05f) "+" else if (db < -0.05f) "-" else ""
    val num = toArabicDigits(String.format(Locale.US, "%.1f", abs(db)))
    return "${sign}${num} dB"
}

private fun toAsciiDigitsSafe(text: String): String {
    val sb = StringBuilder(text.length)
    for (ch in text) {
        when (ch) {
            in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
            in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
            else -> sb.append(ch)
        }
    }
    return sb.toString().trim()
}

private fun resolveTrackAcrossAllSources(
    trackId: String,
    studioPrefs: AudioStudioPreferences
): AudioTrackItem? {
    RaqeemAudioCatalog.resolveTrackById(trackId)?.let { return it }
    studioPrefs.localTracks.firstOrNull { it.id == trackId }?.let { return it }
    studioPrefs.savedOnlineTracks.firstOrNull { it.id == trackId }?.let { return it }
    studioPrefs.recentTracks.firstOrNull { it.track.id == trackId }?.track?.let { return it }
    for (pl in studioPrefs.customPlaylists) {
        pl.tracks.firstOrNull { it.id == trackId }?.let { return it }
    }
    return null
}

private fun resolvePlaylistTracks(
    playlist: MochyPlaylist,
    studioPrefs: AudioStudioPreferences
): List<AudioTrackItem> {
    val embeddedById = playlist.tracks.associateBy { it.id }
    val out = ArrayList<AudioTrackItem>(maxOf(playlist.trackIds.size, playlist.tracks.size))
    val seen = HashSet<String>()
    for (id in playlist.trackIds) {
        val resolved = embeddedById[id] ?: resolveTrackAcrossAllSources(id, studioPrefs)
        if (resolved != null && seen.add(resolved.id)) {
            out.add(resolved)
        }
    }
    for (t in playlist.tracks) {
        if (seen.add(t.id)) {
            out.add(t)
        }
    }
    return out
}

private fun resolveDownloadedTracksAcrossAllSources(
    downloadedIds: Set<String>,
    studioPrefs: AudioStudioPreferences
): List<AudioTrackItem> {
    if (downloadedIds.isEmpty()) return emptyList()
    val byCanonicalKey = LinkedHashMap<String, AudioTrackItem>()

    fun index(track: AudioTrackItem) {
        byCanonicalKey.putIfAbsent(track.id, track)
        byCanonicalKey.putIfAbsent(OfflineAudioDownloadManager.canonicalKey(track.id), track)
    }

    RaqeemAudioCatalog.allBuiltInTracks.forEach(::index)
    studioPrefs.savedOnlineTracks.forEach(::index)
    studioPrefs.localTracks.forEach(::index)
    studioPrefs.recentTracks.forEach { index(it.track) }
    studioPrefs.customPlaylists.forEach { pl -> pl.tracks.forEach(::index) }

    val resolved = ArrayList<AudioTrackItem>(downloadedIds.size)
    val seenIds = HashSet<String>(downloadedIds.size * 2)
    for (dlId in downloadedIds) {
        val track = RaqeemAudioCatalog.resolveTrackById(dlId)
            ?: byCanonicalKey[dlId]
            ?: byCanonicalKey[OfflineAudioDownloadManager.canonicalKey(dlId)]
        if (track != null && seenIds.add(track.id)) {
            resolved.add(track)
        }
    }
    return resolved
}
