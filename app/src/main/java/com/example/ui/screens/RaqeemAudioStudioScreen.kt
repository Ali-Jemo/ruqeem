package com.example.ui.screens

import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.OfflineQuranStore
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioEqPreset
import com.example.domain.AudioPlayerSkin
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.service.AudioFxState
import com.example.service.AudioPlaybackState
import com.example.service.AudioQueueState
import com.example.service.AudioRepeatMode
import com.example.service.AudioTimelineState
import com.example.service.OfflineAudioDownloadManager
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalUiSurfaceStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class AudioStudioTab(val labelAr: String, val icon: ImageVector) {
    NOW_PLAYING("المشغّل", Icons.Filled.GraphicEq),
    LIBRARY("المكتبة", Icons.Filled.LibraryMusic),
    LOCAL("ملفاتي", Icons.Filled.FolderOpen),
    AUDIO_LAB("المعادل", Icons.Filled.Tune)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RaqeemAudioStudioScreen(
    audioState: AudioPlaybackState,
    timelineFlow: StateFlow<AudioTimelineState>,
    queueFlow: StateFlow<AudioQueueState>,
    fxFlow: StateFlow<AudioFxState>,
    sleepTimerRemainingFlow: StateFlow<Int>,
    studioPrefs: AudioStudioPreferences,
    onBack: () -> Unit,
    onPlayTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onEnqueueNext: (AudioTrackItem) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onTogglePauseResume: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onSelectSkin: (AudioPlayerSkin) -> Unit,
    onSelectEqPreset: (AudioEqPreset) -> Unit,
    onBandGainChange: (Int, Float) -> Unit,
    onBassChange: (Int) -> Unit,
    onReverbToggle: (Boolean) -> Unit,
    onToggleFavoriteTrack: (String) -> Unit,
    onImportLocalTracks: (List<AudioTrackItem>) -> Unit,
    onRemoveLocalTrack: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    // Collect only low-frequency state here; isolate 4Hz timeline & 1Hz sleep timer into leaf composables!
    val queue by queueFlow.collectAsStateWithLifecycle()
    val fxState by fxFlow.collectAsStateWithLifecycle()
    val downloadedIds by OfflineAudioDownloadManager.downloadedIds.collectAsStateWithLifecycle()
    val downloadProgress by OfflineAudioDownloadManager.downloadProgress.collectAsStateWithLifecycle()
    val totalDownloadedBytes by OfflineAudioDownloadManager.totalBytes.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { OfflineAudioDownloadManager.refreshState(context) }
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val isFlat = LocalUiSurfaceStyle.current == UiSurfaceStyle.CRISP_FLAT
    val wellColor = if (isDark) Color(0xFF0E1B18) else Color(0xFFEAF0ED)

    var activeTab by remember { mutableStateOf(AudioStudioTab.NOW_PLAYING) }
    var selectedLibraryCategory by remember { mutableIntStateOf(0) } // 0=الكل, 1=كل السور 114, 2=إذاعات, 3=أذان, 4=المحفوظات, 5=المفضلة
    var selectedReciterIdx by remember { mutableIntStateOf(0) }
    var surahSearchQuery by remember { mutableStateOf("") }
    var showSyncedText by remember { mutableStateOf(true) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    val selectedStudioReciter = RaqeemAudioCatalog.studioReciters[selectedReciterIdx.coerceIn(0, RaqeemAudioCatalog.studioReciters.lastIndex)]
    val fullSurahTracks = remember(selectedStudioReciter.id) {
        RaqeemAudioCatalog.fullSurahTracksForReciter(selectedStudioReciter)
    }

    val allCatalogTracks = remember(studioPrefs.localTracks, fullSurahTracks) {
        (RaqeemAudioCatalog.allBuiltInTracks + fullSurahTracks + studioPrefs.localTracks).distinctBy { it.id }
    }

    val currentTrack = queue.currentTrack ?: RaqeemAudioCatalog.quranSurahTracks.first()
    val isCurrentFavorite = studioPrefs.favoriteTrackIds.contains(currentTrack.id)

    // Zero-permission Google Play Policy compliant SAF Audio Importer (MP3/M4A/WAV/OGG/FLAC)
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val imported = withContext(Dispatchers.IO) {
                uris.mapIndexedNotNull { idx, uri ->
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                    extractLocalTrackMetadata(context, uri, idx)
                }
            }
            if (imported.isNotEmpty()) {
                onImportLocalTracks(imported)
                Toast.makeText(
                    context,
                    "تمت إضافة ${toArabicDigits(imported.size)} ملفات صوتية إلى مكتبتك",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Scaffold(
        topBar = {
            RaqeemSubScreenTopBar(
                title = "استوديو صوتيات رقيم",
                subtitle = "مشغّل احترافي • معادل صوتي • ملفاتك وتلاواتك",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { onSelectSkin(studioPrefs.playerSkin.next()) },
                        modifier = Modifier.testTag("studio_cycle_skin_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = "تبديل مظهر المشغّل",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { showQueueSheet = true },
                        modifier = Modifier.testTag("studio_queue_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = "قائمة الانتظار",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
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
            // Segmented 4-Tab Studio Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .softNeumorphInset(
                        cornerRadius = 18.dp,
                        wellColor = wellColor,
                        isDark = isDark,
                        flat = isFlat
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AudioStudioTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_${tab.name.lowercase(Locale.US)}")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = tab.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                label = "studio_tab_content",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    AudioStudioTab.NOW_PLAYING -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Skin Switcher Pills (Vinyl / Poster / Waveform)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AudioPlayerSkin.entries.forEach { skin ->
                                    val selected = studioPrefs.playerSkin == skin
                                    Surface(
                                        onClick = { onSelectSkin(skin) },
                                        shape = CircleShape,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        } else {
                                            Color.Transparent
                                        },
                                        modifier = Modifier
                                            .padding(horizontal = 3.dp)
                                            .border(
                                                width = if (selected) 1.dp else 0.7.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                shape = CircleShape
                                            )
                                            .testTag("studio_skin_${skin.id}")
                                    ) {
                                        Text(
                                            text = skin.labelAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }

                            // Active Mochy-Class Player Skin Visual
                            AnimatedContent(
                                targetState = studioPrefs.playerSkin,
                                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                                label = "skin_switcher"
                            ) { skin ->
                                when (skin) {
                                    AudioPlayerSkin.VINYL -> VinylDiscPlayerSkin(
                                        track = currentTrack,
                                        isPlaying = audioState.isPlaying
                                    )
                                    AudioPlayerSkin.POSTER -> SanctuaryPosterSkin(
                                        track = currentTrack,
                                        isPlaying = audioState.isPlaying
                                    )
                                    AudioPlayerSkin.STUDIO_WAVE -> WaveformStudioSkin(
                                        track = currentTrack,
                                        isPlaying = audioState.isPlaying
                                    )
                                }
                            }

                            // Track Title, Artist & Favorite Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentTrack.titleAr,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 23.sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${currentTrack.artistAr} • ${fxState.preset.labelAr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleFavoriteTrack(currentTrack.id) },
                                    modifier = Modifier.testTag("studio_fav_track_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "إضافة للمفضلة الصوتية",
                                        tint = if (isCurrentFavorite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Isolated 4Hz Timeline Scrubber (never recomposes Vinyl/Poster/Controls!)
                            IsolatedStudioTimelineScrubber(
                                timelineFlow = timelineFlow,
                                currentTrack = currentTrack,
                                activeKey = audioState.activeKey,
                                onSeekTo = onSeekTo
                            )

                            // Primary Transport Controls (Shuffle / Prev / Big Play-Pause / Next / Repeat)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onToggleShuffle,
                                    modifier = Modifier.testTag("studio_shuffle_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shuffle,
                                        contentDescription = "تشغيل عشوائي",
                                        tint = if (queue.shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = onPreviousTrack,
                                    modifier = Modifier.testTag("studio_prev_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipPrevious,
                                        contentDescription = "المقطع السابق",
                                        modifier = Modifier.size(30.dp)
                                    )
                                }

                                Surface(
                                    onClick = {
                                        if (audioState.activeKey == currentTrack.id && (audioState.isPlaying || audioState.isPaused)) {
                                            onTogglePauseResume()
                                        } else {
                                            val defaultQueue = if (queue.tracks.isNotEmpty()) queue.tracks else RaqeemAudioCatalog.quranSurahTracks
                                            onPlayTrack(currentTrack, defaultQueue)
                                        }
                                    },
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(EmeraldPrimary, EmeraldDeep)))
                                        .border(2.dp, GoldLight.copy(alpha = 0.8f), CircleShape)
                                        .testTag("studio_play_pause_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (audioState.isBuffering) {
                                            CircularProgressIndicator(
                                                color = GoldLight,
                                                strokeWidth = 2.6.dp,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (audioState.isPlaying && audioState.activeKey == currentTrack.id) {
                                                    Icons.Filled.Pause
                                                } else {
                                                    Icons.Filled.PlayArrow
                                                },
                                                contentDescription = "تشغيل أو إيقاف مؤقت",
                                                tint = Color.White,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = onNextTrack,
                                    modifier = Modifier.testTag("studio_next_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipNext,
                                        contentDescription = "المقطع التالي",
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onCycleRepeat,
                                    modifier = Modifier.testTag("studio_repeat_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Repeat,
                                        contentDescription = "تكرار التلاوة: ${audioState.repeatMode.labelAr}",
                                        tint = if (audioState.repeatMode != AudioRepeatMode.OFF) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }

                            // Utility Chips Row (Speed, Sleep Timer, Synced Text, Quick EQ)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item {
                                    StudioQuickToolChip(
                                        icon = Icons.Filled.Speed,
                                        label = "${toArabicDigits(audioState.playbackSpeed.toString())}×",
                                        active = audioState.playbackSpeed != 1.0f,
                                        onClick = onCycleSpeed,
                                        tag = "studio_speed_chip"
                                    )
                                }
                                item {
                                    IsolatedStudioSleepChip(
                                        sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                                        onClick = { showSleepDialog = true }
                                    )
                                }
                                item {
                                    StudioQuickToolChip(
                                        icon = Icons.Filled.Lyrics,
                                        label = "النص المتزامن",
                                        active = showSyncedText,
                                        onClick = { showSyncedText = !showSyncedText },
                                        tag = "studio_lyrics_chip"
                                    )
                                }
                                item {
                                    StudioQuickToolChip(
                                        icon = Icons.Filled.Tune,
                                        label = fxState.preset.labelAr,
                                        active = fxState.preset != AudioEqPreset.BALANCED || fxState.reverbEnabled,
                                        onClick = { activeTab = AudioStudioTab.AUDIO_LAB },
                                        tag = "studio_eq_chip"
                                    )
                                }
                                if (!currentTrack.isLiveStream && !currentTrack.isLocal) {
                                    item {
                                        val isSaved = currentTrack.id in downloadedIds
                                        val prog = downloadProgress[currentTrack.id]
                                        val dlLabel = when {
                                            isSaved -> "محفوظ بدون إنترنت ✓"
                                            prog != null -> "تحميل ${toArabicDigits((prog * 100).toInt())}٪"
                                            else -> "حفظ بدون إنترنت"
                                        }
                                        StudioQuickToolChip(
                                            icon = if (isSaved) Icons.Filled.CloudDone else Icons.Filled.CloudDownload,
                                            label = dlLabel,
                                            active = isSaved || prog != null,
                                            onClick = {
                                                when {
                                                    prog != null -> {
                                                        OfflineAudioDownloadManager.cancelDownload(currentTrack.id)
                                                        Toast.makeText(context, "تم إلغاء التحميل", Toast.LENGTH_SHORT).show()
                                                    }
                                                    isSaved -> {
                                                        Toast.makeText(context, "هذا المقطع محفوظ بالفعل للتشغيل بدون إنترنت", Toast.LENGTH_SHORT).show()
                                                    }
                                                    else -> {
                                                        OfflineAudioDownloadManager.startDownload(
                                                            context = context,
                                                            trackId = currentTrack.id,
                                                            streamUrl = currentTrack.streamUrl
                                                        ) { ok ->
                                                            Toast.makeText(
                                                                context,
                                                                if (ok) "تم حفظ «${currentTrack.titleAr}» للتشغيل بدون إنترنت"
                                                                else "تعذر حفظ الملف حالياً، تحقق من الإنترنت",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    }
                                                }
                                            },
                                            tag = "studio_download_current_chip"
                                        )
                                    }
                                }
                            }

                            if (audioState.errorMessage != null) {
                                Text(
                                    text = audioState.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            // Isolated Synchronized Arabic Text Drawer (collects timelineFlow locally)
                            if (showSyncedText) {
                                IsolatedSyncedLyricsHost(
                                    timelineFlow = timelineFlow,
                                    lines = currentTrack.syncedLines,
                                    onSeekTo = onSeekTo
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    AudioStudioTab.LIBRARY -> {
                        val categories = listOf(
                            "الكل",
                            "كل السور (١١٤)",
                            "إذاعات مباشرة",
                            "الأذان",
                            "المحفوظات (${toArabicDigits(downloadedIds.size)})",
                            "المفضلة"
                        )
                        val filteredTracks = remember(
                            selectedLibraryCategory,
                            allCatalogTracks,
                            fullSurahTracks,
                            surahSearchQuery,
                            downloadedIds,
                            studioPrefs.favoriteTrackIds
                        ) {
                            when (selectedLibraryCategory) {
                                1 -> {
                                    val q = surahSearchQuery.trim()
                                    if (q.isEmpty()) {
                                        fullSurahTracks
                                    } else {
                                        val normQ = OfflineQuranStore.normalizeArabicForSearch(q)
                                        fullSurahTracks.filter {
                                            OfflineQuranStore.normalizeArabicForSearch(it.titleAr).contains(normQ) ||
                                                it.id.contains(q, ignoreCase = true)
                                        }
                                    }
                                }
                                2 -> RaqeemAudioCatalog.liveRadioTracks
                                3 -> RaqeemAudioCatalog.adhanTracks
                                4 -> downloadedIds.mapNotNull { id ->
                                    RaqeemAudioCatalog.resolveTrackById(id)
                                        ?: studioPrefs.localTracks.firstOrNull { it.id == id }
                                }.sortedBy { it.titleAr }
                                5 -> allCatalogTracks.filter { studioPrefs.favoriteTrackIds.contains(it.id) }
                                else -> RaqeemAudioCatalog.allBuiltInTracks
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    itemsIndexed(categories) { idx, title ->
                                        val selected = selectedLibraryCategory == idx
                                        Surface(
                                            onClick = { selectedLibraryCategory = idx },
                                            shape = CircleShape,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.border(
                                                0.8.dp,
                                                if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                                                CircleShape
                                            )
                                        ) {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Reciter Picker + Instant Surah Search inside "كل السور (١١٤)"
                            if (selectedLibraryCategory == 1) {
                                item(key = "reciter_picker_bar") {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            itemsIndexed(RaqeemAudioCatalog.studioReciters) { idx, rec ->
                                                val chosen = idx == selectedReciterIdx
                                                Surface(
                                                    onClick = { selectedReciterIdx = idx },
                                                    shape = CircleShape,
                                                    color = if (chosen) {
                                                        MaterialTheme.colorScheme.primaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.surface
                                                    },
                                                    modifier = Modifier.border(
                                                        0.8.dp,
                                                        if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                        CircleShape
                                                    )
                                                ) {
                                                    Text(
                                                        text = rec.nameAr,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                    )
                                                }
                                            }
                                        }
                                        OutlinedTextField(
                                            value = surahSearchQuery,
                                            onValueChange = { surahSearchQuery = it },
                                            placeholder = { Text("ابحث عن أي سورة للاستماع أو التحميل بدون إنترنت...") },
                                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                            trailingIcon = {
                                                if (surahSearchQuery.isNotEmpty()) {
                                                    IconButton(onClick = { surahSearchQuery = "" }) {
                                                        Icon(Icons.Filled.Close, contentDescription = "مسح")
                                                    }
                                                }
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            // Offline Downloads Storage Summary Banner inside "المحفوظات"
                            if (selectedLibraryCategory == 4) {
                                item(key = "offline_storage_summary") {
                                    SoftNeumorphCard(
                                        cornerRadius = 18.dp,
                                        surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "التلاوات والأصوات المحفوظة بدون إنترنت",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "${toArabicDigits(downloadedIds.size)} ملفات • المساحة: ${OfflineAudioDownloadManager.formatBytesAr(totalDownloadedBytes)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (downloadedIds.isNotEmpty()) {
                                                TextButton(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            OfflineAudioDownloadManager.clearAll(context)
                                                            Toast.makeText(context, "تم مسح جميع الملفات الصوتية المحفوظة", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                ) {
                                                    Text("مسح الكل", color = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (filteredTracks.isEmpty()) {
                                item {
                                    SoftNeumorphCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = if (selectedLibraryCategory == 4) {
                                                "لا توجد تلاوات محفوظة بعد — اضغط أيقونة السحابة بجانب أي سورة أو أذان لتحميله والاستماع له في السفر والمراقد بدون إنترنت."
                                            } else {
                                                "لا توجد مقاطع في هذه القائمة بعد — اضغط أيقونة القلب لحفظ مقاطعك المفضلة."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(20.dp)
                                        )
                                    }
                                }
                            } else {
                                items(filteredTracks, key = { it.id }, contentType = { "studio_track_row" }) { track ->
                                    val isActive = audioState.activeKey == track.id
                                    val isDownloaded = track.id in downloadedIds
                                    val dlProgress = downloadProgress[track.id]
                                    StudioTrackRowCard(
                                        track = track,
                                        isActive = isActive,
                                        isPlaying = isActive && audioState.isPlaying,
                                        isFavorite = studioPrefs.favoriteTrackIds.contains(track.id),
                                        isDownloaded = isDownloaded,
                                        downloadProgress = dlProgress,
                                        onPlay = {
                                            onPlayTrack(track, filteredTracks)
                                            activeTab = AudioStudioTab.NOW_PLAYING
                                        },
                                        onEnqueueNext = {
                                            onEnqueueNext(track)
                                            Toast.makeText(context, "أُضيف «${track.titleAr}» لقائمة الانتظار", Toast.LENGTH_SHORT).show()
                                        },
                                        onToggleFavorite = { onToggleFavoriteTrack(track.id) },
                                        onDownloadAction = if (!track.isLiveStream && !track.isLocal) {
                                            {
                                                when {
                                                    dlProgress != null -> {
                                                        OfflineAudioDownloadManager.cancelDownload(track.id)
                                                        Toast.makeText(context, "تم إلغاء التحميل", Toast.LENGTH_SHORT).show()
                                                    }
                                                    isDownloaded -> {
                                                        coroutineScope.launch {
                                                            OfflineAudioDownloadManager.deleteTrack(context, track.id)
                                                            Toast.makeText(context, "تم حذف النسخة المحفوظة لـ «${track.titleAr}»", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                    else -> {
                                                        OfflineAudioDownloadManager.startDownload(
                                                            context = context,
                                                            trackId = track.id,
                                                            streamUrl = track.streamUrl
                                                        ) { ok ->
                                                            Toast.makeText(
                                                                context,
                                                                if (ok) "تم حفظ «${track.titleAr}» للتشغيل بدون إنترنت"
                                                                else "تعذر التحميل حالياً، تحقق من الاتصال",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            null
                                        }
                                    )
                                }
                            }
                        }
                    }

                    AudioStudioTab.LOCAL -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                SoftNeumorphCard(
                                    cornerRadius = 22.dp,
                                    surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "مكتبتك الصوتية الخاصة (بدون أذونات تخزين)",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "استورد اللطميات، المجالس الحسينية، المحاضرات، والأدعية المحفوظة على هاتفك (MP3 / M4A / WAV) لتشغيلها بمظهر الفينيل والمعادل الصوتي وصدى الحرم.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 20.sp
                                        )
                                        Button(
                                            onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("studio_import_local_audio_btn")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("استيراد ملفات صوتية من جهازي", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            if (studioPrefs.localTracks.isEmpty()) {
                                item {
                                    SoftNeumorphCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.FolderOpen,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(38.dp)
                                            )
                                            Text(
                                                text = "لم تستورد ملفات صوتية بعد",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "اضغط الزر أعلاه لاختيار ملف واحد أو عدة ملفات من مجلد التنزيلات أو الصوتيات.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(studioPrefs.localTracks, key = { it.id }, contentType = { "local_track_row" }) { track ->
                                    val isActive = audioState.activeKey == track.id
                                    StudioTrackRowCard(
                                        track = track,
                                        isActive = isActive,
                                        isPlaying = isActive && audioState.isPlaying,
                                        isFavorite = studioPrefs.favoriteTrackIds.contains(track.id),
                                        onPlay = {
                                            onPlayTrack(track, studioPrefs.localTracks)
                                            activeTab = AudioStudioTab.NOW_PLAYING
                                        },
                                        onEnqueueNext = { onEnqueueNext(track) },
                                        onToggleFavorite = { onToggleFavoriteTrack(track.id) },
                                        onDeleteLocal = { onRemoveLocalTrack(track.id) }
                                    )
                                }
                            }
                        }
                    }

                    AudioStudioTab.AUDIO_LAB -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            AudioLabEqualizerPanel(
                                fxState = fxState,
                                totalListeningSeconds = studioPrefs.totalListeningSeconds,
                                localTrackCount = studioPrefs.localTracks.size,
                                favoritesCount = studioPrefs.favoriteTrackIds.size,
                                onSelectPreset = onSelectEqPreset,
                                onBandGainChange = onBandGainChange,
                                onBassChange = onBassChange,
                                onReverbToggle = onReverbToggle
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }

    // Up-Next Queue Bottom Sheet
    if (showQueueSheet) {
        ModalBottomSheet(onDismissRequest = { showQueueSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "قائمة الانتظار (${toArabicDigits(queue.tracks.size)})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (queue.tracks.isEmpty()) {
                    Text(
                        text = "قائمة التشغيل فارغة حالياً — اختر تلاوة من المكتبة للبدء.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = queue.tracks,
                            key = { idx, item -> "${item.id}_$idx" },
                            contentType = { _, _ -> "queue_row" }
                        ) { idx, track ->
                            val isCurrent = idx == queue.currentIndex
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onPlayQueueIndex(idx)
                                        showQueueSheet = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = toArabicDigits(idx + 1),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.titleAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = track.artistAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    IconButton(onClick = { onRemoveFromQueue(idx) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "إزالة من القائمة",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Sleep Timer Dialog
    if (showSleepDialog) {
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            title = { Text("مؤقت النوم التلقائي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "يتوقف الصوت تلقائياً بعد المدة المختارة للاستماع الهادئ قبل النوم:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(0 to "إيقاف المؤقت", 10 to "١٠ دقائق", 20 to "٢٠ دقيقة", 30 to "٣٠ دقيقة", 60 to "ساعة كاملة").forEach { (mins, label) ->
                        OutlinedButton(
                            onClick = {
                                onSetSleepTimer(mins)
                                showSleepDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepDialog = false }) { Text("إغلاق") }
            }
        )
    }
}

@Composable
private fun IsolatedStudioTimelineScrubber(
    timelineFlow: StateFlow<AudioTimelineState>,
    currentTrack: AudioTrackItem,
    activeKey: String?,
    onSeekTo: (Long) -> Unit
) {
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxWidth()) {
        if (timeline.isLiveStream) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFDC2626).copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "● بث إذاعي مباشر",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "صوت نقي ٢٤/٧",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val durationMs = timeline.durationMs.takeIf { it > 0L }
                ?: (currentTrack.durationHintSec * 1000L).coerceAtLeast(1L)
            val posMs = timeline.positionMs.coerceIn(0L, durationMs)
            Slider(
                value = posMs.toFloat(),
                onValueChange = { onSeekTo(it.toLong()) },
                valueRange = 0f..durationMs.toFloat(),
                enabled = activeKey == currentTrack.id && timeline.durationMs > 0L,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_seek_slider")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDurationMsAr(posMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatDurationMsAr(durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun IsolatedStudioSleepChip(
    sleepTimerRemainingFlow: StateFlow<Int>,
    onClick: () -> Unit
) {
    val sleepRemaining by sleepTimerRemainingFlow.collectAsStateWithLifecycle()
    StudioQuickToolChip(
        icon = Icons.Filled.Bedtime,
        label = if (sleepRemaining > 0) {
            "نوم ${toArabicDigits((sleepRemaining + 59) / 60)} د"
        } else {
            "مؤقت النوم"
        },
        active = sleepRemaining > 0,
        onClick = onClick,
        tag = "studio_sleep_chip"
    )
}

@Composable
private fun IsolatedSyncedLyricsHost(
    timelineFlow: StateFlow<AudioTimelineState>,
    lines: List<com.example.domain.SyncedTextLine>,
    onSeekTo: (Long) -> Unit
) {
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    SyncedTextLyricsCard(
        lines = lines,
        progressFraction = timeline.progressFraction,
        canSeek = !timeline.isLiveStream && timeline.durationMs > 0L,
        onSeekToFraction = { frac ->
            if (timeline.durationMs > 0L) {
                onSeekTo((timeline.durationMs * frac).toLong())
            }
        }
    )
}

@Composable
private fun StudioQuickToolChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .border(
                width = 0.85.dp,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape
            )
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StudioTrackRowCard(
    track: AudioTrackItem,
    isActive: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean = false,
    downloadProgress: Float? = null,
    onPlay: () -> Unit,
    onEnqueueNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadAction: (() -> Unit)? = null,
    onDeleteLocal: (() -> Unit)? = null
) {
    SoftNeumorphCard(
        cornerRadius = 18.dp,
        accentRim = if (isActive) MaterialTheme.colorScheme.primary else null,
        onClick = onPlay,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("studio_track_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                RaqeemAsyncImage(
                    resId = track.artworkRes,
                    contentDescription = track.titleAr,
                    modifier = Modifier.fillMaxSize()
                )
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x9904251D)),
                        contentAlignment = Alignment.Center
                    ) {
                        FluidWaveformBars(isPlaying = isPlaying, barColor = GoldLight)
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = track.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(track.artistAr)
                        append(" • ")
                        append(if (track.isLiveStream) "مباشر" else track.subtitleAr)
                        if (isDownloaded) append(" • محفوظ ✓")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDownloaded) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onDownloadAction != null) {
                IconButton(onClick = onDownloadAction) {
                    if (downloadProgress != null) {
                        CircularProgressIndicator(
                            progress = { downloadProgress.coerceIn(0.05f, 1f) },
                            strokeWidth = 2.2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Filled.CloudDone else Icons.Filled.CloudDownload,
                            contentDescription = if (isDownloaded) "محفوظ بدون إنترنت (اضغط للحذف)" else "تحميل للاستماع بدون إنترنت",
                            tint = if (isDownloaded) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            IconButton(onClick = onEnqueueNext) {
                Icon(
                    imageVector = Icons.Filled.QueuePlayNext,
                    contentDescription = "تشغيل تالٍ",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "مفضلة",
                    tint = if (isFavorite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (onDeleteLocal != null) {
                IconButton(onClick = onDeleteLocal) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "حذف الملف",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatDurationMsAr(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val raw = String.format(Locale.US, "%02d:%02d", mins, secs)
    return toArabicDigits(raw)
}

private fun extractLocalTrackMetadata(
    context: android.content.Context,
    uri: Uri,
    index: Int
): AudioTrackItem {
    var displayName = "ملف صوتي محلي"
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val raw = c.getString(0)
                if (!raw.isNullOrBlank()) {
                    displayName = raw.substringBeforeLast('.')
                }
            }
        }
    }

    var metaTitle: String? = null
    var metaArtist: String? = null
    var durationSec = 0
    val retriever = MediaMetadataRetriever()
    runCatching {
        retriever.setDataSource(context, uri)
        metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
        metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
        val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        durationSec = (durMs / 1000L).toInt().coerceAtLeast(0)
    }
    runCatching { retriever.release() }

    val artworks = listOf(
        R.drawable.img_hero_sanctuary_1798542810713,
        R.drawable.img_ziyarat_abbas_1798554791690,
        R.drawable.img_wallpaper_shrine_1798542814551,
        R.drawable.img_ziyarat_najaf_1798554791110
    )

    return AudioTrackItem(
        id = "local_${uri.toString().hashCode()}_${System.currentTimeMillis()}_$index",
        titleAr = metaTitle?.takeIf { it.isNotBlank() } ?: displayName,
        artistAr = metaArtist?.takeIf { it.isNotBlank() } ?: "من مكتبة جهازك",
        subtitleAr = if (durationSec > 0) formatDurationMsAr(durationSec * 1000L) else "صوت محلي",
        category = AudioTrackCategory.LOCAL_DEVICE,
        streamUrl = uri.toString(),
        artworkRes = artworks[index % artworks.size],
        durationHintSec = durationSec,
        isLocal = true
    )
}
