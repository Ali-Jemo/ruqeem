package com.example.ui.screens.mochy

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OfflineQuranStore
import com.example.data.seed.CuratedMixCollection
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioEqPreset
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackItem
import com.example.domain.ListeningHistoryEntry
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
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.pressBounce
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.roundToInt
import kotlin.random.Random

// =========================================================================
// 1. MOCHY HOME TAB
// =========================================================================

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
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val mixes = remember { RaqeemAudioCatalog.curatedMixes }
    val liveRadios = remember { RaqeemAudioCatalog.liveRadioTracks }
    val spotlightTracks = remember {
        RaqeemAudioCatalog.quranSurahTracks.take(4) + RaqeemAudioCatalog.adhanTracks.take(2)
    }
    val gachaPool = remember(studioPrefs.savedOnlineTracks, studioPrefs.localTracks) {
        (RaqeemAudioCatalog.allBuiltInTracks + studioPrefs.savedOnlineTracks + studioPrefs.localTracks)
            .distinctBy { it.id }
    }

    var menuTrack by remember { mutableStateOf<AudioTrackItem?>(null) }
    var menuQueueContext by remember { mutableStateOf<List<AudioTrackItem>>(emptyList()) }

    val greetingText = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 4..11 -> "صباح السكينة والبركة"
            in 12..16 -> "طاب يومك بالذكر والتلاوة"
            in 17..20 -> "مساء الطمأنينة والخشوع"
            else -> "سكينة الليل والمناجاة"
        }
    }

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
            .background(colorScheme.background)
            .testTag("mochy_home_tab"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Editorial Greeting Bar
        item(key = "home_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greetingText,
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "استوديو رقيم الصوتي",
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        color = colorScheme.onBackground
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (audioState.isActive) {
                        Surface(
                            onClick = onOpenPlayerFull,
                            shape = CircleShape,
                            color = colorScheme.primaryContainer,
                            modifier = Modifier.border(1.dp, colorScheme.primary.copy(alpha = 0.45f), CircleShape)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FluidWaveformBars(
                                    isPlaying = audioState.isPlaying,
                                    barColor = colorScheme.primary
                                )
                                Text(
                                    text = "المشغّل",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = { onOpenSearchWithQuery("") },
                        shape = CircleShape,
                        color = colorScheme.surface,
                        modifier = Modifier
                            .size(42.dp)
                            .border(0.9.dp, colorScheme.outlineVariant.copy(alpha = 0.7f), CircleShape)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "البحث الشامل",
                                tint = colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Mochy Hero Carousel
        item(key = "hero_carousel") {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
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

                // Smooth pill dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(mixes.size) { index ->
                        val selected = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (selected) 22.dp else 7.dp,
                            animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f),
                            label = "hero_dot_w"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(
                                    if (selected) colorScheme.primary
                                    else colorScheme.outlineVariant.copy(alpha = 0.7f)
                                )
                        )
                    }
                }
            }
        }

        // 2x2 Mochy Hop-In Speed Dial
        item(key = "hop_in_speed_dial") {
            val latestTrack = studioPrefs.recentTracks.firstOrNull()?.track
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HopInSpeedDialTile(
                        title = "مواصلة الاستماع",
                        subtitle = latestTrack?.titleAr ?: "ابدأ التلاوة الآن",
                        icon = Icons.Filled.PlayArrow,
                        accentColor = colorScheme.primary,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (audioState.isActive) {
                                onOpenPlayerFull()
                            } else if (latestTrack != null) {
                                onPlayTrack(latestTrack, studioPrefs.recentTracks.map { it.track })
                            } else {
                                RaqeemAudioCatalog.quranSurahTracks.firstOrNull()?.let {
                                    onPlayTrack(it, RaqeemAudioCatalog.quranSurahTracks)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HopInSpeedDialTile(
                        title = "المفضلة (${toArabicDigits(studioPrefs.favoriteTrackIds.size)})",
                        subtitle = "تلاواتك ومقاطعك المختارة",
                        icon = Icons.Filled.Favorite,
                        accentColor = Color(0xFFE53935),
                        onClick = { onJumpToLibrarySubTab(0) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HopInSpeedDialTile(
                        title = "المحفوظات (${toArabicDigits(downloadedIds.size)})",
                        subtitle = "تشغيل فوري بدون إنترنت",
                        icon = Icons.Filled.CloudDone,
                        accentColor = colorScheme.secondary,
                        onClick = { onJumpToLibrarySubTab(3) },
                        modifier = Modifier.weight(1f)
                    )
                    HopInSpeedDialTile(
                        title = "البحث في الإنترنت",
                        subtitle = "سور، أدعية، قصائد، أناشيد",
                        icon = Icons.Filled.Search,
                        accentColor = colorScheme.tertiary,
                        onClick = { onOpenSearchWithQuery("") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Keep Listening Horizontal Cover Cards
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
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentList, key = { "recent_${it.track.id}" }) { entry ->
                            val isActive = audioState.activeKey == entry.track.id && audioState.isActive
                            KeepListeningCoverCard(
                                entry = entry,
                                isActive = isActive,
                                isPlaying = isActive && audioState.isPlaying,
                                onClick = { onPlayTrack(entry.track, recentQueue) }
                            )
                        }
                    }
                }
            }
        }

        // Curated Mixes Horizontal Shelf
        item(key = "curated_mixes_section") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeSectionHeader(
                    title = "قوائم ومختارات رقيم",
                    actionLabel = "كل السور",
                    onAction = { onJumpToLibrarySubTab(1) }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(mixes, key = { "mix_card_${it.id}" }) { mix ->
                        CuratedMixShelfCard(
                            mix = mix,
                            onClick = {
                                mix.tracks.firstOrNull()?.let { first ->
                                    onPlayTrack(first, mix.tracks)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Mochy Gacha Random Plays Slot Wheel
        item(key = "gacha_slot_wheel") {
            MochyRandomGachaWheelCard(
                pool = gachaPool,
                onPlaySelected = { selected -> onPlayTrack(selected, gachaPool) },
                onStartRadio = onStartRadio,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }

        // 24/7 Live Quran Radio Stations
        item(key = "live_radio_section") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeSectionHeader(
                    title = "إذاعات القرآن المباشرة ٢٤/٧",
                    actionLabel = null,
                    onAction = null
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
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

        // Curated Recitation & Adhan List
        item(key = "spotlight_header") {
            HomeSectionHeader(
                title = "مختارات التلاوة والأذان",
                actionLabel = "تشغيل الكل",
                onAction = {
                    spotlightTracks.firstOrNull()?.let { onPlayTrack(it, spotlightTracks) }
                }
            )
        }

        items(
            items = spotlightTracks,
            key = { "spot_${it.id}" }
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
                onPlay = { onPlayTrack(track, spotlightTracks) },
                onToggleFavorite = { onToggleFavorite(track) },
                onDownload = if (!track.isLocal && !track.isLiveStream) {
                    { onDownloadTrack(track) }
                } else {
                    null
                },
                onOpenMenu = {
                    menuTrack = track
                    menuQueueContext = spotlightTracks
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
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
            .padding(horizontal = 18.dp),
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
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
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
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .pressBounce(interactionSource, pressedScale = 0.98f)
            .clip(RoundedCornerShape(26.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.30f), colorScheme.primary.copy(alpha = 0.45f))
                ),
                shape = RoundedCornerShape(26.dp)
            )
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
                            0.0f to Color.Black.copy(alpha = 0.28f),
                            0.45f to colorScheme.primary.copy(alpha = 0.34f),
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
                            .background(Color.Black.copy(alpha = 0.38f))
                            .border(0.7.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                            .padding(horizontal = 11.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${toArabicDigits(mix.tracks.size)} مقاطع • مختارات رقيم",
                            style = MaterialTheme.typography.labelSmall,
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

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = mix.titleAr,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mix.subtitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f),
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
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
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
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onPrimary
                                )
                            }
                        }

                        Surface(
                            onClick = onShuffleMix,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.18f),
                            modifier = Modifier.border(0.8.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                                    style = MaterialTheme.typography.labelMedium,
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

@Composable
private fun HopInSpeedDialTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        accentRim = accentColor,
        onClick = onClick,
        modifier = modifier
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
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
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
private fun KeepListeningCoverCard(
    entry: ListeningHistoryEntry,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        accentRim = if (isActive) colorScheme.primary else null,
        onClick = onClick,
        modifier = Modifier.width(136.dp)
    ) {
        Column(
            modifier = Modifier.padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                MochyArtworkImage(
                    track = entry.track,
                    contentDescription = entry.track.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (entry.playCount > 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${toArabicDigits(entry.playCount)}×",
                            style = MaterialTheme.typography.labelSmall,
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
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(colorScheme.primary)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        FluidWaveformBars(isPlaying = isPlaying, barColor = colorScheme.onPrimary)
                    }
                }
            }
            Text(
                text = entry.track.titleAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isActive) colorScheme.primary else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = entry.track.artistAr,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CuratedMixShelfCard(
    mix: CuratedMixCollection,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        onClick = onClick,
        modifier = Modifier.width(164.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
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
                                0.0f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.65f)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "تشغيل",
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = mix.titleAr,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${toArabicDigits(mix.tracks.size)} مقاطع • ${mix.subtitleAr}",
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MochyRandomGachaWheelCard(
    pool: List<AudioTrackItem>,
    onPlaySelected: (AudioTrackItem) -> Unit,
    onStartRadio: (AudioTrackItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val fallbackTrack = remember(pool) {
        pool.firstOrNull() ?: RaqeemAudioCatalog.quranSurahTracks.first()
    }
    var currentSlot by remember(fallbackTrack) { mutableStateOf(fallbackTrack) }
    var isSpinning by remember { mutableStateOf(false) }
    var hasLanded by remember { mutableStateOf(false) }

    fun spinWheel() {
        if (isSpinning || pool.isEmpty()) return
        scope.launch {
            isSpinning = true
            hasLanded = false
            val delays = listOf(42L, 48L, 54L, 60L, 68L, 74L, 82L, 90L, 102L, 114L, 128L, 148L)
            var previousId = currentSlot.id
            for (stepDelay in delays) {
                val candidates = if (pool.size > 1) pool.filter { it.id != previousId } else pool
                val picked = candidates[Random.nextInt(candidates.size)]
                currentSlot = picked
                previousId = picked.id
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(stepDelay)
            }
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            isSpinning = false
            hasLanded = true
        }
    }

    SoftNeumorphCard(
        cornerRadius = 24.dp,
        surfaceColor = colorScheme.surface,
        accentRim = colorScheme.secondary,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            colorScheme.primary.copy(alpha = if (isDark) 0.14f else 0.08f),
                            colorScheme.secondary.copy(alpha = if (isDark) 0.14f else 0.08f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colorScheme.secondary.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = null,
                            tint = colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "عجلة الاختيار العشوائي",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "دع رقيم يختار لك سورة أو أذاناً أو مقطعاً للسكينة",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Animated Slot Reel Viewport
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colorScheme.background.copy(alpha = if (isDark) 0.72f else 0.85f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (hasLanded) 1.4.dp else 0.9.dp,
                        color = if (hasLanded) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(18.dp)
                    )
            ) {
                AnimatedContent(
                    targetState = currentSlot,
                    transitionSpec = {
                        (slideInVertically(tween(if (isSpinning) 55 else 180)) { -it } + fadeIn(tween(55))) togetherWith
                            (slideOutVertically(tween(if (isSpinning) 55 else 160)) { it } + fadeOut(tween(55)))
                    },
                    label = "mochy_gacha_slot",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) { track ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MochyArtworkImage(
                            track = track,
                            contentDescription = track.titleAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.titleAr,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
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
                        if (hasLanded && !isSpinning) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Wheel Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { spinWheel() },
                    enabled = !isSpinning,
                    shape = CircleShape,
                    color = if (hasLanded) colorScheme.surfaceVariant else colorScheme.primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = null,
                            tint = if (hasLanded) colorScheme.onSurface else colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isSpinning -> "جاري السحب…"
                                hasLanded -> "تدوير مجدداً"
                                else -> "دوّر العجلة"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (hasLanded) colorScheme.onSurface else colorScheme.onPrimary
                        )
                    }
                }

                if (hasLanded && !isSpinning) {
                    Surface(
                        onClick = { onPlaySelected(currentSlot) },
                        shape = CircleShape,
                        color = colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "تشغيل الآن",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onPrimary
                            )
                        }
                    }

                    IconButton(
                        onClick = { onStartRadio(currentSlot) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colorScheme.secondaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Radio,
                            contentDescription = "راديو مشابه",
                            tint = colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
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
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        modifier = Modifier
            .width(196.dp)
            .height(126.dp)
            .pressBounce(interactionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = if (isActive) 1.6.dp else 0.9.dp,
                color = if (isActive) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(22.dp)
            )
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
                            0.0f to Color.Black.copy(alpha = 0.35f),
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
                            style = MaterialTheme.typography.labelSmall,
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
                        style = MaterialTheme.typography.labelSmall,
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
// 2. MOCHY LIBRARY TAB (6 Sub-Tabs + Favorites Fix + 7 Reciters + Stats/Recap)
// =========================================================================

private val LibrarySubTabs = listOf(
    "الكل",
    "السور ١١٤",
    "قوائم التشغيل",
    "المحفوظات",
    "ملفاتي",
    "السجل والإحصائيات"
)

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
    onRenamePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveTrackFromPlaylist: (String, String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var selectedSubTab by rememberSaveable { mutableIntStateOf(initialSubTab.coerceIn(0, 5)) }
    LaunchedEffect(initialSubTab) {
        selectedSubTab = initialSubTab.coerceIn(0, 5)
    }

    var libraryQuery by remember { mutableStateOf("") }
    var selectedReciterIdx by rememberSaveable { mutableIntStateOf(0) }
    var openedPlaylistId by remember { mutableStateOf<String?>(null) }

    // Dialog states
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var renameTargetPlaylist by remember { mutableStateOf<MochyPlaylist?>(null) }
    var deleteTargetPlaylist by remember { mutableStateOf<MochyPlaylist?>(null) }
    var showClearDownloadsDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    // Action sheet state
    var menuTrack by remember { mutableStateOf<AudioTrackItem?>(null) }
    var menuQueueContext by remember { mutableStateOf<List<AudioTrackItem>>(emptyList()) }
    var menuExtraLabel by remember { mutableStateOf<String?>(null) }
    var menuExtraIcon by remember { mutableStateOf<ImageVector?>(null) }
    var menuExtraAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val normalizedQuery = remember(libraryQuery) {
        OfflineQuranStore.normalizeArabicForSearch(libraryQuery).lowercase(Locale.ROOT)
    }

    // Resolve all favorite tracks across ALL 7 reciters + built-in + savedOnline + local + recent + playlists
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

    // Resolve ALL downloaded tracks across built-in, all 7 reciters, saved online, local, recent, playlists
    val downloadedTracks = remember(
        downloadedIds,
        studioPrefs.savedOnlineTracks,
        studioPrefs.localTracks,
        studioPrefs.recentTracks,
        studioPrefs.customPlaylists
    ) {
        resolveDownloadedTracksAcrossAllSources(downloadedIds, studioPrefs)
    }

    val adhanAndRadios = remember { RaqeemAudioCatalog.adhanTracks + RaqeemAudioCatalog.liveRadioTracks }

    val selectedReciter = RaqeemAudioCatalog.studioReciters
        .getOrElse(selectedReciterIdx) { RaqeemAudioCatalog.studioReciters.first() }
    val reciterSurahs = remember(selectedReciter) {
        RaqeemAudioCatalog.fullSurahTracksForReciter(selectedReciter)
    }

    fun matchesLibraryQuery(track: AudioTrackItem): Boolean {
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
            .background(colorScheme.background)
            .testTag("mochy_library_tab")
    ) {
        // Header + Quick Filter Search Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "مكتبتي الصوتية",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = colorScheme.onBackground
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colorScheme.primaryContainer.copy(alpha = 0.72f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${toArabicDigits(downloadedIds.size)} محفوظ • ${toArabicDigits(favoriteTracks.size)} مفضلة",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer
                    )
                }
            }

            // Live In-Library Quick Filter Bar
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .border(0.9.dp, colorScheme.outlineVariant.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (libraryQuery.isEmpty()) {
                            val hint = when (selectedSubTab) {
                                1 -> "ابحث باسم السورة أو رقمها (١-١١٤)…"
                                2 -> "ابحث في قوائم التشغيل…"
                                3 -> "ابحث في المقاطع المحفوظة…"
                                4 -> "ابحث في ملفاتك المحلية…"
                                else -> "تصفية سريعة داخل المكتبة…"
                            }
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = libraryQuery,
                            onValueChange = { libraryQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colorScheme.onSurface),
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

        // 6 Mochy Library Sub-Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(LibrarySubTabs) { idx, label ->
                val selected = idx == selectedSubTab
                Surface(
                    onClick = {
                        selectedSubTab = idx
                        if (idx != 2) openedPlaylistId = null
                    },
                    shape = CircleShape,
                    color = if (selected) colorScheme.primary else colorScheme.surface,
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
                        color = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Active Sub-Tab Body
        when (selectedSubTab) {
            // SUB-TAB 0: الكل
            0 -> {
                val filteredFavs = remember(favoriteTracks, normalizedQuery) {
                    favoriteTracks.filter(::matchesLibraryQuery)
                }
                val filteredAdhanRadios = remember(adhanAndRadios, normalizedQuery) {
                    adhanAndRadios.filter(::matchesLibraryQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 2x2 Mochy Collage Cards
                    item(key = "lib_collage_grid") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LibraryCollageCard(
                                    title = "المفضلة",
                                    subtitle = "${toArabicDigits(favoriteTracks.size)} مقطع",
                                    icon = Icons.Filled.Favorite,
                                    accentColor = Color(0xFFE53935),
                                    previewTracks = favoriteTracks.take(4),
                                    onClick = {
                                        if (favoriteTracks.isNotEmpty()) {
                                            onPlayTrack(favoriteTracks.first(), favoriteTracks)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                LibraryCollageCard(
                                    title = "قوائم التشغيل",
                                    subtitle = "${toArabicDigits(studioPrefs.customPlaylists.size)} قائمة",
                                    icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                                    accentColor = colorScheme.secondary,
                                    previewTracks = studioPrefs.customPlaylists.flatMap { it.tracks }.take(4),
                                    onClick = { selectedSubTab = 2 },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LibraryCollageCard(
                                    title = "كل السور (٧ قراء)",
                                    subtitle = "٧٩٨ تلاوة كاملة",
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    accentColor = colorScheme.primary,
                                    previewTracks = RaqeemAudioCatalog.quranSurahTracks.take(4),
                                    onClick = { selectedSubTab = 1 },
                                    modifier = Modifier.weight(1f)
                                )
                                LibraryCollageCard(
                                    title = "الأذان والإذاعات",
                                    subtitle = "${toArabicDigits(adhanAndRadios.size)} محطة وأذان",
                                    icon = Icons.Filled.Radio,
                                    accentColor = colorScheme.tertiary,
                                    previewTracks = adhanAndRadios.take(4),
                                    onClick = {
                                        adhanAndRadios.firstOrNull()?.let { onPlayTrack(it, adhanAndRadios) }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Favorites Section Header
                    item(key = "favs_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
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
                    }

                    if (filteredFavs.isEmpty()) {
                        item(key = "favs_empty") {
                            LibraryEmptyCard(
                                icon = Icons.Filled.Favorite,
                                title = if (normalizedQuery.isBlank()) "لا توجد مقاطع مفضلة بعد" else "لا توجد مفضلات مطابقة",
                                subtitle = "اضغط على أيقونة القلب بجانب أي سورة أو دعاء أو مقطع من الإنترنت لحفظه هنا دائماً",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filteredFavs, key = { "fav_${it.id}" }) { track ->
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
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    if (filteredAdhanRadios.isNotEmpty()) {
                        item(key = "adhan_radio_header") {
                            Text(
                                text = "الأذان وإذاعات القرآن",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = colorScheme.onBackground,
                                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 6.dp)
                            )
                        }
                        items(filteredAdhanRadios, key = { "ar_${it.id}" }) { track ->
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
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }

            // SUB-TAB 1: السور ١١٤ (All 7 Reciters)
            1 -> {
                val filteredSurahs = remember(reciterSurahs, normalizedQuery) {
                    reciterSurahs.filter(::matchesLibraryQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 7 Reciters Horizontal Selector
                    item(key = "reciters_row") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(RaqeemAudioCatalog.studioReciters) { idx, reciter ->
                                val selected = idx == selectedReciterIdx
                                Surface(
                                    onClick = { selectedReciterIdx = idx },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) colorScheme.primaryContainer else colorScheme.surface,
                                    modifier = Modifier.border(
                                        width = if (selected) 1.4.dp else 0.8.dp,
                                        color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Text(
                                            text = reciter.nameAr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reciter Summary + Play All / Shuffle
                    item(key = "surah_controls") {
                        SoftNeumorphCard(
                            cornerRadius = 20.dp,
                            accentRim = colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                        style = MaterialTheme.typography.labelSmall,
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
                        }
                    }

                    items(
                        items = filteredSurahs,
                        key = { it.id }
                    ) { surah ->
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
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            // SUB-TAB 2: قوائم التشغيل (Playlists + Detail View)
            2 -> {
                val activePlaylist = remember(openedPlaylistId, studioPrefs.customPlaylists) {
                    openedPlaylistId?.let { pid -> studioPrefs.customPlaylists.firstOrNull { it.id == pid } }
                }

                if (activePlaylist != null) {
                    val playlistTracks = remember(activePlaylist, studioPrefs, normalizedQuery) {
                        resolvePlaylistTracks(activePlaylist, studioPrefs).filter(::matchesLibraryQuery)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 148.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "pl_detail_header") {
                            SoftNeumorphCard(
                                cornerRadius = 22.dp,
                                accentRim = colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                                style = MaterialTheme.typography.labelSmall,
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
                                        }
                                    }
                                }
                            }
                        }

                        if (playlistTracks.isEmpty()) {
                            item(key = "pl_detail_empty") {
                                LibraryEmptyCard(
                                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                                    title = "القائمة فارغة حالياً",
                                    subtitle = "اضغط على زر الخيارات (⋮) بجانب أي مقطع واختر «إضافة لقائمة تشغيل»",
                                    modifier = Modifier.padding(horizontal = 16.dp)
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
                                    modifier = Modifier.padding(horizontal = 16.dp)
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
                        contentPadding = PaddingValues(top = 8.dp, bottom = 148.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "create_playlist_btn") {
                            SoftNeumorphCard(
                                cornerRadius = 20.dp,
                                surfaceColor = colorScheme.primaryContainer.copy(alpha = 0.7f),
                                accentRim = colorScheme.primary,
                                onClick = { showCreatePlaylistDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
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
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "إنشاء قائمة جديدة",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "اجمع تلاواتك وأدعيتك ومقاطعك المفضلة في قائمة مخصصة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }

                        if (filteredPlaylists.isEmpty()) {
                            item(key = "playlists_empty") {
                                LibraryEmptyCard(
                                    icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                                    title = "لا توجد قوائم تشغيل بعد",
                                    subtitle = "أنشئ قائمتك الأولى لترتيب السور والأدعية والقصائد حسب أوقاتك",
                                    modifier = Modifier.padding(horizontal = 16.dp)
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
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // SUB-TAB 3: المحفوظات (Offline Downloads)
            3 -> {
                val filteredDownloads = remember(downloadedTracks, normalizedQuery) {
                    downloadedTracks.filter(::matchesLibraryQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Storage Summary Banner
                    item(key = "offline_storage_banner") {
                        SoftNeumorphCard(
                            cornerRadius = 22.dp,
                            accentRim = colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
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
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudDone,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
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
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (downloadedTracks.isNotEmpty() || totalDownloadedBytes > 0L) {
                                    TextButton(onClick = { showClearDownloadsDialog = true }) {
                                        Text(
                                            text = "حذف الكل",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Active in-progress downloads indicator
                    if (downloadProgress.isNotEmpty()) {
                        item(key = "active_downloads_banner") {
                            SoftNeumorphCard(
                                cornerRadius = 18.dp,
                                surfaceColor = colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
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
                                        modifier = Modifier.size(20.dp)
                                    )
                                    val avgPct = (downloadProgress.values.average() * 100.0).roundToInt().coerceIn(1, 99)
                                    Text(
                                        text = "جاري تنزيل ${toArabicDigits(downloadProgress.size)} مقطع حالياً (${toArabicDigits(avgPct)}%)",
                                        style = MaterialTheme.typography.labelMedium,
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
                                subtitle = "اضغط على أيقونة التحميل بجانب أي سورة أو مقطع للاستماع في السفر والعتبات دون اتصال",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filteredDownloads, key = { "dl_${it.id}" }) { track ->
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
                                trailingExtraAction = {
                                    IconButton(
                                        onClick = { onDeleteDownloadedTrack(track) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "حذف من المحفوظات",
                                            tint = colorScheme.error.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                onOpenMenu = {
                                    menuTrack = track
                                    menuQueueContext = filteredDownloads
                                    menuExtraLabel = "حذف من المحفوظات"
                                    menuExtraIcon = Icons.Filled.DeleteOutline
                                    menuExtraAction = { onDeleteDownloadedTrack(track) }
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }

            // SUB-TAB 4: ملفاتي (Local Device Audio via SAF)
            4 -> {
                val filteredLocal = remember(studioPrefs.localTracks, normalizedQuery) {
                    studioPrefs.localTracks.filter(::matchesLibraryQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "saf_import_card") {
                        SoftNeumorphCard(
                            cornerRadius = 22.dp,
                            surfaceColor = colorScheme.primaryContainer.copy(alpha = 0.68f),
                            accentRim = colorScheme.primary,
                            onClick = onImportLocalClicked,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FolderOpen,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimary,
                                        modifier = Modifier.size(24.dp)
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
                                        color = colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "اختيار آمن بدون أذونات تخزين • يدعم الأغلفة المدمجة (MP3 / M4A / FLAC)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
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
                                subtitle = "اضغط على بطاقة الاستيراد بالأعلى لإضافة صوتياتك الخاصة وتشغيلها بكامل مؤثرات Mochy DSP",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filteredLocal, key = { "loc_${it.id}" }) { track ->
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
                                trailingExtraAction = {
                                    IconButton(
                                        onClick = { onRemoveLocalTrack(track.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "إزالة الملف",
                                            tint = colorScheme.error.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                onOpenMenu = {
                                    menuTrack = track
                                    menuQueueContext = filteredLocal
                                    menuExtraLabel = "إزالة من ملفاتي"
                                    menuExtraIcon = Icons.Filled.DeleteOutline
                                    menuExtraAction = { onRemoveLocalTrack(track.id) }
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }

            // SUB-TAB 5: السجل والإحصائيات (Mochy Stats & Recap)
            else -> {
                val totalMinutes = (studioPrefs.totalListeningSeconds / 60L).coerceAtLeast(0L)
                val totalHours = totalMinutes / 60L
                val remMinutes = totalMinutes % 60L
                val topPlayed = remember(studioPrefs.recentTracks) {
                    studioPrefs.recentTracks.sortedByDescending { it.playCount }.take(5)
                }
                val filteredRecent = remember(studioPrefs.recentTracks, normalizedQuery) {
                    studioPrefs.recentTracks.filter { matchesLibraryQuery(it.track) }
                }
                val recentQueue = remember(filteredRecent) { filteredRecent.map { it.track } }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Mochy Odometer Hero Recap Card
                    item(key = "stats_odometer_card") {
                        SoftNeumorphCard(
                            cornerRadius = 24.dp,
                            accentRim = colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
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
                                        text = "ملخص استماعك الروحاني",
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
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 10.dp)
                                        )
                                    }
                                    if (totalHours > 0L) {
                                        Text(
                                            text = "أي ما يعادل ${toArabicDigits(totalHours.toString())} ساعة و${toArabicDigits(remMinutes.toString())} دقيقة",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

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
                                        value = toArabicDigits(downloadedIds.size),
                                        label = "محفوظة",
                                        accent = colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    // 7-Day Listening Activity Bar Chart Canvas
                    item(key = "stats_7day_chart") {
                        SevenDayListeningChartCard(
                            dailyListenMinutes = studioPrefs.dailyListenMinutes,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                    }

                    // Top Played Tracks
                    if (topPlayed.isNotEmpty()) {
                        item(key = "top_played_header") {
                            Text(
                                text = "الأكثر استماعاً",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                        itemsIndexed(
                            items = topPlayed,
                            key = { idx, e -> "top_${e.track.id}_$idx" }
                        ) { idx, entry ->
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
                                onPlay = { onPlayTrack(entry.track, topPlayed.map { it.track }) },
                                onToggleFavorite = { onToggleFavorite(entry.track) },
                                trailingExtraAction = {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(colorScheme.primaryContainer)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "${toArabicDigits(entry.playCount)}×",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onPrimaryContainer
                                        )
                                    }
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Recent History Header + Clear Button
                    item(key = "recent_history_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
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
                            if (studioPrefs.recentTracks.isNotEmpty()) {
                                TextButton(onClick = { showClearHistoryDialog = true }) {
                                    Text(
                                        text = "مسح السجل",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    if (filteredRecent.isEmpty()) {
                        item(key = "recent_empty") {
                            LibraryEmptyCard(
                                icon = Icons.Filled.History,
                                title = "سجل الاستماع فارغ",
                                subtitle = "ستظهر هنا كل التلاوات والمقاطع التي تستمع إليها تلقائياً",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filteredRecent, key = { "hist_row_${it.track.id}" }) { entry ->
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
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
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
                        placeholder = { Text("مثلاً: تلاوات الفجر") },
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
            text = { Text("هل تريد حذف قائمة «${target.nameAr}» نهائياً؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePlaylist(target.id)
                        if (openedPlaylistId == target.id) openedPlaylistId = null
                        deleteTargetPlaylist = null
                    }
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
            text = { Text("سيتم حذف جميع الملفات الصوتية المحفوظة للاستماع بدون إنترنت لتوفير المساحة.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllDownloads()
                        showClearDownloadsDialog = false
                    }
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
            text = { Text("هل تريد مسح سجل المقاطع التي استمعت إليها مؤخراً؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    }
                ) {
                    Text("مسح")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

// =========================================================================
// 3. MOCHY AUDIO LAB TAB (Live FFT EQ + Audio FX + Speed/Pitch + Player Studio)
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
    onPlaybackSpeedChange: (Float) -> Unit,
    onPitchSemitonesChange: (Float) -> Unit,
    onPreservePitchToggle: (Boolean) -> Unit,
    onSelectCoverStyle: (MochyCoverStyle) -> Unit,
    onSelectBackgroundStyle: (MochyBackgroundStyle) -> Unit,
    onSelectSeekBarStyle: (MochySeekBarStyle) -> Unit,
    onSelectTransportLayout: (MochyTransportLayout) -> Unit,
    onSelectBottomBarStyle: (MochyBottomBarStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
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
            .background(colorScheme.background)
            .testTag("mochy_audio_lab_tab"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Active Mochy DSP Badge
        item(key = "lab_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مختبر الصوت والمظهر",
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = colorScheme.onBackground
                    )
                    Text(
                        text = "معالجة فورية 64-bit DSP وتخصيص كامل للمشغّل",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colorScheme.primaryContainer)
                        .border(0.9.dp, colorScheme.primary.copy(alpha = 0.45f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    PulsingLiveDot(
                        color = if (fxState.dspActive) colorScheme.primary else colorScheme.outline,
                        size = 6.dp
                    )
                    Text(
                        text = if (fxState.dspActive) "Mochy DSP نشط" else "DSP متوقف",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // 4-Section Mochy Audio Lab Switcher
        item(key = "lab_section_switcher") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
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
                        liveActive = true,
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
                            .padding(horizontal = 16.dp)
                    )
                }

                // Horizontal 9 EQ Presets
                item(key = "eq_presets_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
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
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(AudioEqPreset.entries, key = { it.id }) { preset ->
                                val selected = preset == fxState.preset
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectEqPreset(preset)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) colorScheme.primary else colorScheme.surface,
                                    modifier = Modifier.border(
                                        width = if (selected) 1.2.dp else 0.8.dp,
                                        color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                ) {
                                    Text(
                                        text = preset.labelAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = fxState.preset.subtitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }
                }

                // 5 Frequency Band Precision Sliders
                item(key = "eq_band_sliders") {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                        style = MaterialTheme.typography.labelMedium,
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
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.width(62.dp)
                                    )
                                    Slider(
                                        value = gain.coerceIn(-12f, 12f),
                                        onValueChange = { next ->
                                            val snapped = (next * 2f).roundToInt() / 2f
                                            onBandGainChange(bandIdx, snapped)
                                        },
                                        valueRange = -12f..12f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = colorScheme.primary,
                                            activeTrackColor = colorScheme.primary,
                                            inactiveTrackColor = colorScheme.surfaceVariant
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatSignedDbAr(gain),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (abs(gain) > 0.1f) colorScheme.primary else colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(56.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Preamp & Auto-Preamp Headroom Card
                item(key = "eq_preamp_card") {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = formatSignedDbAr(fxState.preampDb),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                            Slider(
                                value = fxState.preampDb.coerceIn(-12f, 6f),
                                onValueChange = { v ->
                                    val snapped = (v * 2f).roundToInt() / 2f
                                    onPreampChange(snapped, fxState.autoPreamp)
                                },
                                valueRange = -12f..6f,
                                colors = SliderDefaults.colors(
                                    thumbColor = colorScheme.primary,
                                    activeTrackColor = colorScheme.primary,
                                    inactiveTrackColor = colorScheme.surfaceVariant
                                )
                            )
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))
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
                // Bass Boost
                item(key = "fx_bass_card") {
                    val bassPct = (fxState.bassStrength / 10).coerceIn(0, 100)
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        accentRim = if (bassPct > 0) colorScheme.primary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                            Slider(
                                value = bassPct.toFloat(),
                                onValueChange = { onBassChange((it * 10f).roundToInt().coerceIn(0, 1000)) },
                                valueRange = 0f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = colorScheme.primary,
                                    activeTrackColor = colorScheme.primary,
                                    inactiveTrackColor = colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }

                // Freeverb Room Reverb Presets
                item(key = "fx_reverb_card") {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        accentRim = if (fxState.reverbPreset != MochyReverbPreset.OFF) colorScheme.secondary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                    text = "صدى القاعات والصحن (Freeverb)",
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
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(
                                                    width = if (selected) 1.4.dp else 0.7.dp,
                                                    color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = preset.labelAr,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = preset.subtitleAr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else colorScheme.onSurfaceVariant,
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

                // Loudness Enhancer & Compressor
                item(key = "fx_loudness_card") {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        accentRim = if (fxState.loudnessEnabled) colorScheme.primary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                        color = if (isMatch) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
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
                                Text("قوة التضخيم", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurfaceVariant)
                                Text(
                                    text = "+${toArabicDigits(String.format(Locale.US, "%.1f", fxState.loudnessBoostDb))} dB",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                            Slider(
                                value = fxState.loudnessBoostDb.coerceIn(0f, 12f),
                                onValueChange = { v -> onLoudnessChange(true, v, fxState.loudnessCompression) },
                                valueRange = 0f..12f,
                                colors = SliderDefaults.colors(
                                    thumbColor = colorScheme.primary,
                                    activeTrackColor = colorScheme.primary,
                                    inactiveTrackColor = colorScheme.surfaceVariant
                                )
                            )

                            val compPct = (fxState.loudnessCompression * 100f).roundToInt().coerceIn(0, 100)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ضغط المدى الديناميكي", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${toArabicDigits(compPct)}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                            Slider(
                                value = fxState.loudnessCompression.coerceIn(0f, 1f),
                                onValueChange = { c -> onLoudnessChange(true, fxState.loudnessBoostDb, c) },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = colorScheme.primary,
                                    activeTrackColor = colorScheme.primary,
                                    inactiveTrackColor = colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }

                // Spatial Audio & Mono Card
                item(key = "fx_spatial_card") {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        accentRim = if (fxState.spatialEnabled || fxState.monoAudio) colorScheme.primary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                width = if (selected) 1.3.dp else 0.7.dp,
                                                color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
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
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = mode.subtitleAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))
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
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))
                            LabToggleRow(
                                title = "تخطي الصمت (Skip Silence)",
                                subtitle = "يتجاوز الوقفات الطويلة تلقائياً في المحاضرات والدروس",
                                checked = audioState.skipSilence,
                                onCheckedChange = onSkipSilenceToggle
                            )
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))
                            LabToggleRow(
                                title = "موازنة مستوى الصوت (Normalization)",
                                subtitle = "يحافظ على مستوى صوت متوازن بين السور ومقاطع الإنترنت",
                                checked = fxState.normalizeAudio,
                                onCheckedChange = onNormalizeToggle
                            )
                        }
                    }
                }
            }

            // =====================================================
            // SECTION 2: SPEED & PITCH STUDIO
            // =====================================================
            2 -> {
                item(key = "speed_control_card") {
                    val speed = audioState.playbackSpeed.coerceIn(0.25f, 2.0f)
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        accentRim = if (abs(speed - 1f) > 0.01f) colorScheme.primary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                            .background(colorScheme.primaryContainer)
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${toArabicDigits(String.format(Locale.US, "%.2f", speed))}×",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onPrimaryContainer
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

                // Pitch & Preserve Pitch Card
                item(key = "pitch_control_card") {
                    val semi = audioState.pitchSemitones.coerceIn(-12f, 12f)
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        accentRim = if (abs(semi) > 0.1f) colorScheme.secondary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "إزاحة النبرة (Pitch)",
                                    style = MaterialTheme.typography.titleSmall,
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
                                        style = MaterialTheme.typography.labelMedium,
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
                            Slider(
                                value = semi,
                                onValueChange = { onPitchSemitonesChange(it.roundToInt().toFloat().coerceIn(-12f, 12f)) },
                                valueRange = -12f..12f,
                                steps = 23,
                                colors = SliderDefaults.colors(
                                    thumbColor = colorScheme.secondary,
                                    activeTrackColor = colorScheme.secondary,
                                    inactiveTrackColor = colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }

                // Mochy 1-Tap Presets
                item(key = "speed_presets_card") {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "أوضاع Mochy السريعة بضغطة واحدة",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = colorScheme.onSurface
                            )
                            val presets = remember {
                                listOf(
                                    SpeedMoodPreset("عادي ١×", "سرعة أصلية متزنة", 1.0f, 0f, true, false),
                                    SpeedMoodPreset("متأنٍ ٠.٨٥×", "للتدبر والخشوع", 0.85f, 0f, true, false),
                                    SpeedMoodPreset("Slowed + Reverb", "أجواء حالمة عميقة", 0.85f, -2f, false, true),
                                    SpeedMoodPreset("مراجعة ١.٢٥×", "مثالي للحفظ والمراجعة", 1.25f, 0f, true, false),
                                    SpeedMoodPreset("سريع ١.٥×", "للمحاضرات والدروس", 1.5f, 0f, true, false),
                                    SpeedMoodPreset("مضاعف ٢×", "مراجعة سريعة جداً", 2.0f, 0f, true, false)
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
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isCurrent) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(
                                                    width = if (isCurrent) 1.3.dp else 0.7.dp,
                                                    color = if (isCurrent) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = preset.titleAr,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCurrent) colorScheme.onPrimaryContainer else colorScheme.onSurface
                                                )
                                                Text(
                                                    text = preset.subtitleAr,
                                                    style = MaterialTheme.typography.labelSmall,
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
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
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
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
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

                // 3. SeekBar Style Live Animated Picker (uses MochySeekBarPreviewTrack!)
                item(key = "studio_seekbar_styles") {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) colorScheme.primaryContainer.copy(alpha = 0.65f) else colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (selected) 1.4.dp else 0.7.dp,
                                            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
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
                                                style = MaterialTheme.typography.titleSmall,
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
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) colorScheme.primaryContainer.copy(alpha = 0.65f) else colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (selected) 1.4.dp else 0.7.dp,
                                            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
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
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface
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
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                width = if (selected) 1.4.dp else 0.7.dp,
                                                color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(18.dp)
                                            )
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
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Text(
                                                text = barStyle.labelAr,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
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

    // Register lock-free audio tap only while EQ graph is composed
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

    SoftNeumorphCard(
        cornerRadius = 24.dp,
        accentRim = colorScheme.primary,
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
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = "اسحب النقاط للضبط المباشر",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }

            // Audio frequency plots always flow 20Hz -> 20kHz LTR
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
                        .height(178.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(surfaceFill)
                        .border(0.8.dp, colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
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
                        // Read fftTick solely inside draw phase for 30fps zero-recomposition spectrum!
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

                        // Horizontal dB grid lines (+12, +6, 0, -6, -12)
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

                        // Vertical log-frequency guide lines at the 5 graphic centers
                        bandNormX.forEach { nx ->
                            val x = padX + nx * usableW
                            drawLine(
                                color = gridColor,
                                start = Offset(x, padY * 0.5f),
                                end = Offset(x, h - padY * 0.5f),
                                strokeWidth = 0.7.dp.toPx()
                            )
                        }

                        // Live 36-band FFT spectrum bars behind the EQ curve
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

                        // Exact Parametric Biquad Response Curve (fill + crisp stroke)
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

                        // 5 Interactive Frequency Control Nodes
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

                // Frequency Axis Labels (LTR matching graph)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz").forEach { hz ->
                        Text(
                            text = hz,
                            style = MaterialTheme.typography.labelSmall,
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
// Shared Helper Composables & Resolvers (Library & Audio Lab)
// =========================================================================

@Composable
private fun LibraryCollageCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    previewTracks: List<AudioTrackItem>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        accentRim = accentColor,
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // 2x2 Mini Collage Thumbnails
                if (previewTracks.isNotEmpty()) {
                    MiniArtworkCollage(tracks = previewTracks)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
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
private fun MiniArtworkCollage(tracks: List<AudioTrackItem>) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
    ) {
        if (tracks.size >= 4) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.weight(1f)) {
                    MochyArtworkImage(tracks[0], null, Modifier.weight(1f).fillMaxHeight())
                    MochyArtworkImage(tracks[1], null, Modifier.weight(1f).fillMaxHeight())
                }
                Row(modifier = Modifier.weight(1f)) {
                    MochyArtworkImage(tracks[2], null, Modifier.weight(1f).fillMaxHeight())
                    MochyArtworkImage(tracks[3], null, Modifier.weight(1f).fillMaxHeight())
                }
            }
        } else {
            MochyArtworkImage(
                track = tracks.first(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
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
    SoftNeumorphCard(
        cornerRadius = 20.dp,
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
                        .size(56.dp)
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
                            modifier = Modifier.size(26.dp)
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
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    IconButton(onClick = onRename, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "إعادة تسمية",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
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
                style = MaterialTheme.typography.labelSmall,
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
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    SoftNeumorphCard(
        cornerRadius = 22.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(26.dp)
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
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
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
            style = MaterialTheme.typography.labelSmall,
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

    SoftNeumorphCard(
        cornerRadius = 22.dp,
        modifier = modifier
    ) {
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
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSecondaryContainer
                    )
                }
            }

            // 7-Day Bar Chart Canvas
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

                    // Subtle horizontal guide lines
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
                        // Background pill track
                        drawRoundRect(
                            color = trackBg,
                            topLeft = Offset(left, topPad),
                            size = Size(barW, usableH),
                            cornerRadius = corner
                        )
                        // Active bar height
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

                // Day + minute labels row aligned with Canvas bars
                Row(modifier = Modifier.fillMaxWidth()) {
                    last7Days.forEach { day ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                                color = if (day.isToday) colorScheme.primary else colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = if (day.minutes > 0) toArabicDigits(day.minutes) else "·",
                                style = MaterialTheme.typography.labelSmall,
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
    val bg by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.surface,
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
        shape = RoundedCornerShape(18.dp),
        color = bg,
        modifier = Modifier.border(
            width = if (selected) 1.3.dp else 0.8.dp,
            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(18.dp)
        )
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
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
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
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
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
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        surfaceColor = if (selected) colorScheme.primaryContainer.copy(alpha = 0.7f) else colorScheme.surface,
        accentRim = if (selected) colorScheme.primary else null,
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
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) colorScheme.primary else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = style.subtitleAr,
                style = MaterialTheme.typography.labelSmall,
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

    SoftNeumorphCard(
        cornerRadius = 20.dp,
        surfaceColor = if (selected) colorScheme.primaryContainer.copy(alpha = 0.7f) else colorScheme.surface,
        accentRim = if (selected) colorScheme.primary else null,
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
                    .background(swatchBrush)
                    .border(0.8.dp, colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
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
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) colorScheme.primary else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = style.subtitleAr,
                style = MaterialTheme.typography.labelSmall,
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
                Text("-١٠", style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.Bold)
                Icon(Icons.Filled.PlayArrow, null, tint = tint, modifier = Modifier.size(19.dp))
                Text("+١٠", style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.Bold)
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
