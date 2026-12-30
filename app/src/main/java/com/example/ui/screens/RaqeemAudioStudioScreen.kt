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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioEqPreset
import com.example.domain.AudioPlayerSkin
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.domain.MochyBackgroundStyle
import com.example.domain.MochyBottomBarStyle
import com.example.domain.MochyCoverStyle
import com.example.domain.MochyReverbPreset
import com.example.domain.MochySeekBarStyle
import com.example.domain.MochySpatialMode
import com.example.domain.MochyTransportLayout
import com.example.domain.TrackPlaybackTuning
import com.example.domain.toArabicDigits
import com.example.service.AudioFxState
import com.example.service.AudioPlaybackState
import com.example.service.AudioQueueState
import com.example.service.AudioTimelineState
import com.example.service.OfflineAudioDownloadManager
import com.example.service.mochy.MochyEqBand
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.screens.mochy.MochyAudioLabTab
import com.example.ui.screens.mochy.MochyFullPlayerOverlay
import com.example.ui.screens.mochy.MochyHomeTab
import com.example.ui.screens.mochy.MochyLibraryTab
import com.example.ui.screens.mochy.MochyMiniPlayerPill
import com.example.ui.screens.mochy.MochySearchTab
import com.example.ui.screens.mochy.extractAndCacheLocalCoverArt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class MochyStudioTab(
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    SEARCH("البحث", Icons.Filled.Search, Icons.Outlined.Search),
    LIBRARY("المكتبة", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic),
    AUDIO_LAB("المعادل", Icons.Filled.Tune, Icons.Outlined.Tune)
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
    parametricBandsProvider: () -> List<MochyEqBand> = { emptyList() },
    onBack: () -> Unit,
    onPlayTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onEnqueueNext: (AudioTrackItem) -> Unit,
    onAddToQueueEnd: (AudioTrackItem) -> Unit = {},
    onRemoveFromQueue: (Int) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit = { _, _ -> },
    onClearQueueHistory: () -> Unit = {},
    onStartRadio: (AudioTrackItem) -> Unit = {},
    onTogglePauseResume: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekByDeltaMs: (Long) -> Unit = {},
    onStartHoldSpeed: (Float) -> Unit = {},
    onEndHoldSpeed: () -> Unit = {},
    onSetSleepTimer: (Int) -> Unit,
    onSetSleepTimerSeconds: (Int) -> Unit = { onSetSleepTimer((it + 59) / 60) },
    onSetSleepAtEndOfTrack: (Boolean) -> Unit = {},
    onTogglePauseSleepTimer: () -> Unit = {},
    onAdjustSleepTimerMinutes: (Int) -> Unit = {},
    onSelectSkin: (AudioPlayerSkin) -> Unit,
    onSelectCoverStyle: (MochyCoverStyle) -> Unit = { onSelectSkin(it.toLegacySkin()) },
    onSelectBackgroundStyle: (MochyBackgroundStyle) -> Unit = {},
    onSelectSeekBarStyle: (MochySeekBarStyle) -> Unit = {},
    onSelectTransportLayout: (MochyTransportLayout) -> Unit = {},
    onSelectBottomBarStyle: (MochyBottomBarStyle) -> Unit = {},
    onSelectEqPreset: (AudioEqPreset) -> Unit,
    onBandGainChange: (Int, Float) -> Unit,
    onBassChange: (Int) -> Unit,
    onPreampChange: (Float, Boolean) -> Unit = { _, _ -> },
    onReverbToggle: (Boolean) -> Unit,
    onSelectReverbPreset: (MochyReverbPreset) -> Unit = { onReverbToggle(it != MochyReverbPreset.OFF) },
    onLoudnessChange: (Boolean, Float, Float) -> Unit = { _, _, _ -> },
    onSpatialChange: (Boolean, MochySpatialMode, Boolean) -> Unit = { _, _, _ -> },
    onEightDToggle: (Boolean) -> Unit = {},
    onSkipSilenceToggle: (Boolean) -> Unit = {},
    onNormalizeToggle: (Boolean) -> Unit = {},
    onPlaybackSpeedChange: (Float) -> Unit = { onCycleSpeed() },
    onPitchSemitonesChange: (Float) -> Unit = {},
    onPreservePitchToggle: (Boolean) -> Unit = {},
    onApplySlowedReverbPreset: () -> Unit = {},
    onSaveTrackTuning: (String, TrackPlaybackTuning?) -> Unit = { _, _ -> },
    onToggleFavoriteTrack: (String) -> Unit,
    onToggleFavoriteTrackItem: (AudioTrackItem) -> Unit = { onToggleFavoriteTrack(it.id) },
    onSaveOnlineTrackMetadata: (AudioTrackItem) -> Unit = {},
    onImportLocalTracks: (List<AudioTrackItem>) -> Unit,
    onRemoveLocalTrack: (String) -> Unit,
    onSaveSearchQuery: (String) -> Unit = {},
    onRemoveSearchQuery: (String) -> Unit = {},
    onClearSearchHistory: () -> Unit = {},
    onClearListeningHistory: () -> Unit = {},
    onCreatePlaylist: (String, String) -> Unit = { _, _ -> },
    onRenamePlaylist: (String, String) -> Unit = { _, _ -> },
    onDeletePlaylist: (String) -> Unit = {},
    onAddTrackToPlaylist: (String, AudioTrackItem) -> Unit = { _, _ -> },
    onRemoveTrackFromPlaylist: (String, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val queue by queueFlow.collectAsStateWithLifecycle()
    val fxState by fxFlow.collectAsStateWithLifecycle()
    val downloadedIds by OfflineAudioDownloadManager.downloadedIds.collectAsStateWithLifecycle()
    val downloadProgress by OfflineAudioDownloadManager.downloadProgress.collectAsStateWithLifecycle()
    val totalDownloadedBytes by OfflineAudioDownloadManager.totalBytes.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { OfflineAudioDownloadManager.refreshState(context) }
    }

    var activeTab by remember { mutableStateOf(MochyStudioTab.HOME) }
    var isPlayerExpanded by remember { mutableStateOf(false) }
    var searchInitialQuery by remember { mutableStateOf("") }
    var libraryInitialSubTab by remember { mutableIntStateOf(0) }
    var playlistPickerTrack by remember { mutableStateOf<AudioTrackItem?>(null) }

    val currentTrack = queue.currentTrack ?: RaqeemAudioCatalog.quranSurahTracks.first()
    val isCurrentFavorite = studioPrefs.favoriteTrackIds.contains(currentTrack.id)
    val isCurrentDownloaded = OfflineAudioDownloadManager.isTrackDownloaded(currentTrack.id, downloadedIds)
    val currentDownloadProgress = OfflineAudioDownloadManager.progressForTrack(currentTrack.id, downloadProgress)

    // Auto-apply per-track speed/pitch tuning whenever active track changes
    LaunchedEffect(currentTrack.id, studioPrefs.trackTunings) {
        val custom = studioPrefs.trackTunings[currentTrack.id]
        if (custom != null) {
            onPlaybackSpeedChange(custom.speed)
            onPreservePitchToggle(custom.preservePitch)
            onPitchSemitonesChange(custom.pitchSemitones)
        }
    }

    // Back press collapses Full Player first, then returns to Home tab, then exits Studio
    BackHandler {
        when {
            playlistPickerTrack != null -> playlistPickerTrack = null
            isPlayerExpanded -> isPlayerExpanded = false
            activeTab != MochyStudioTab.HOME -> activeTab = MochyStudioTab.HOME
            else -> onBack()
        }
    }

    // Zero-permission SAF Audio Importer with embedded cover art extraction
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
                    extractLocalTrackMetadataWithCover(context, uri, idx)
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

    val handleDownloadTrack: (AudioTrackItem) -> Unit = { track ->
        val saved = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds)
        val prog = OfflineAudioDownloadManager.progressForTrack(track.id, downloadProgress)
        when {
            track.isLiveStream || track.isLocal -> {
                Toast.makeText(context, "هذا المقطع لا يحتاج للتحميل", Toast.LENGTH_SHORT).show()
            }
            prog != null -> {
                OfflineAudioDownloadManager.cancelDownload(track.id)
                Toast.makeText(context, "تم إلغاء التحميل", Toast.LENGTH_SHORT).show()
            }
            saved -> {
                Toast.makeText(context, "«${track.titleAr}» محفوظ بالفعل للتشغيل بدون إنترنت ✓", Toast.LENGTH_SHORT).show()
            }
            else -> {
                onSaveOnlineTrackMetadata(track)
                OfflineAudioDownloadManager.startDownload(
                    context = context,
                    trackId = track.id,
                    streamUrl = track.streamUrl
                ) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) "تم حفظ «${track.titleAr}» للتشغيل بدون إنترنت"
                        else "تعذر التحميل حالياً، تحقق من اتصال الإنترنت",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val playAndNotify: (AudioTrackItem, List<AudioTrackItem>, Boolean) -> Unit = { track, q, autoExpand ->
        if (track.isOnlineYouTube) onSaveOnlineTrackMetadata(track)
        onPlayTrack(track, q)
        if (autoExpand) {
            isPlayerExpanded = true
        }
    }

    val parametricBands = remember(fxState) { parametricBandsProvider() }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                RaqeemSubScreenTopBar(
                    title = "استوديو صوتيات رقيم",
                    subtitle = "تجربة Mochy الكاملة • بحث شامل • معادل حي",
                    onBack = onBack,
                    actions = {
                        IconButton(
                            onClick = { activeTab = MochyStudioTab.SEARCH },
                            modifier = Modifier.testTag("studio_topbar_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "البحث الشامل",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { isPlayerExpanded = true },
                            modifier = Modifier.testTag("studio_topbar_player_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = "فتح المشغّل الكامل",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            },
            bottomBar = {
                MochyFloatingBottomChrome(
                    activeTab = activeTab,
                    currentTrack = currentTrack,
                    audioState = audioState,
                    timelineFlow = timelineFlow,
                    onSelectTab = { tab -> activeTab = tab },
                    onExpandPlayer = { isPlayerExpanded = true },
                    onTogglePauseResume = {
                        if (audioState.activeKey == currentTrack.id && (audioState.isPlaying || audioState.isPaused)) {
                            onTogglePauseResume()
                        } else {
                            val defaultQ = if (queue.tracks.isNotEmpty()) queue.tracks else RaqeemAudioCatalog.quranSurahTracks
                            playAndNotify(currentTrack, defaultQ, false)
                        }
                    },
                    onNextTrack = onNextTrack,
                    onPreviousTrack = onPreviousTrack
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                    label = "mochy_studio_tab_switch",
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) { tab ->
                    when (tab) {
                        MochyStudioTab.HOME -> MochyHomeTab(
                            audioState = audioState,
                            studioPrefs = studioPrefs,
                            downloadedIds = downloadedIds,
                            downloadProgress = downloadProgress,
                            onPlayTrack = { track, list -> playAndNotify(track, list, false) },
                            onEnqueueNext = { track ->
                                onEnqueueNext(track)
                                Toast.makeText(context, "أُضيف «${track.titleAr}» للتشغيل التالي", Toast.LENGTH_SHORT).show()
                            },
                            onAddToQueueEnd = { track ->
                                onAddToQueueEnd(track)
                                Toast.makeText(context, "أُضيف «${track.titleAr}» لنهاية القائمة", Toast.LENGTH_SHORT).show()
                            },
                            onStartRadio = { track ->
                                onStartRadio(track)
                                isPlayerExpanded = true
                                Toast.makeText(context, "تم تشغيل راديو مشابه لـ «${track.titleAr}»", Toast.LENGTH_SHORT).show()
                            },
                            onToggleFavorite = onToggleFavoriteTrackItem,
                            onAddToPlaylistRequest = { playlistPickerTrack = it },
                            onDownloadTrack = handleDownloadTrack,
                            onOpenSearchWithQuery = { q ->
                                searchInitialQuery = q
                                activeTab = MochyStudioTab.SEARCH
                            },
                            onJumpToLibrarySubTab = { sub ->
                                libraryInitialSubTab = sub
                                activeTab = MochyStudioTab.LIBRARY
                            },
                            onOpenPlayerFull = { isPlayerExpanded = true }
                        )

                        MochyStudioTab.SEARCH -> MochySearchTab(
                            audioState = audioState,
                            studioPrefs = studioPrefs,
                            downloadedIds = downloadedIds,
                            downloadProgress = downloadProgress,
                            initialQuery = searchInitialQuery,
                            onClearInitialQuery = { searchInitialQuery = "" },
                            onPlayTrack = { track, list -> playAndNotify(track, list, true) },
                            onEnqueueNext = { track ->
                                onEnqueueNext(track)
                                Toast.makeText(context, "أُضيف «${track.titleAr}» للتشغيل التالي", Toast.LENGTH_SHORT).show()
                            },
                            onAddToQueueEnd = { track ->
                                onAddToQueueEnd(track)
                                Toast.makeText(context, "أُضيف «${track.titleAr}» لنهاية القائمة", Toast.LENGTH_SHORT).show()
                            },
                            onStartRadio = { track ->
                                onStartRadio(track)
                                isPlayerExpanded = true
                            },
                            onToggleFavorite = onToggleFavoriteTrackItem,
                            onAddToPlaylistRequest = { playlistPickerTrack = it },
                            onDownloadTrack = handleDownloadTrack,
                            onSaveSearchQuery = onSaveSearchQuery,
                            onRemoveSearchQuery = onRemoveSearchQuery,
                            onClearSearchHistory = onClearSearchHistory
                        )

                        MochyStudioTab.LIBRARY -> MochyLibraryTab(
                            audioState = audioState,
                            studioPrefs = studioPrefs,
                            downloadedIds = downloadedIds,
                            downloadProgress = downloadProgress,
                            totalDownloadedBytes = totalDownloadedBytes,
                            initialSubTab = libraryInitialSubTab,
                            onPlayTrack = { track, list -> playAndNotify(track, list, false) },
                            onEnqueueNext = { track ->
                                onEnqueueNext(track)
                                Toast.makeText(context, "أُضيف «${track.titleAr}» للتشغيل التالي", Toast.LENGTH_SHORT).show()
                            },
                            onAddToQueueEnd = { track ->
                                onAddToQueueEnd(track)
                                Toast.makeText(context, "أُضيف «${track.titleAr}» لنهاية القائمة", Toast.LENGTH_SHORT).show()
                            },
                            onStartRadio = { track ->
                                onStartRadio(track)
                                isPlayerExpanded = true
                            },
                            onToggleFavorite = onToggleFavoriteTrackItem,
                            onAddToPlaylistRequest = { playlistPickerTrack = it },
                            onDownloadTrack = handleDownloadTrack,
                            onDeleteDownloadedTrack = { track ->
                                coroutineScope.launch {
                                    OfflineAudioDownloadManager.deleteTrack(context, track.id)
                                    Toast.makeText(context, "تم حذف النسخة المحفوظة لـ «${track.titleAr}»", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onClearAllDownloads = {
                                coroutineScope.launch {
                                    OfflineAudioDownloadManager.clearAll(context)
                                    Toast.makeText(context, "تم مسح جميع الملفات الصوتية المحفوظة", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onImportLocalClicked = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                            onRemoveLocalTrack = onRemoveLocalTrack,
                            onCreatePlaylist = onCreatePlaylist,
                            onRenamePlaylist = onRenamePlaylist,
                            onDeletePlaylist = onDeletePlaylist,
                            onRemoveTrackFromPlaylist = onRemoveTrackFromPlaylist,
                            onClearHistory = onClearListeningHistory
                        )

                        MochyStudioTab.AUDIO_LAB -> MochyAudioLabTab(
                            audioState = audioState,
                            fxState = fxState,
                            studioPrefs = studioPrefs,
                            parametricBands = parametricBands,
                            onSelectEqPreset = onSelectEqPreset,
                            onBandGainChange = onBandGainChange,
                            onBassChange = onBassChange,
                            onPreampChange = onPreampChange,
                            onSelectReverbPreset = onSelectReverbPreset,
                            onLoudnessChange = onLoudnessChange,
                            onSpatialChange = onSpatialChange,
                            onEightDToggle = onEightDToggle,
                            onSkipSilenceToggle = onSkipSilenceToggle,
                            onNormalizeToggle = onNormalizeToggle,
                            onPlaybackSpeedChange = onPlaybackSpeedChange,
                            onPitchSemitonesChange = onPitchSemitonesChange,
                            onPreservePitchToggle = onPreservePitchToggle,
                            onSelectCoverStyle = onSelectCoverStyle,
                            onSelectBackgroundStyle = onSelectBackgroundStyle,
                            onSelectSeekBarStyle = onSelectSeekBarStyle,
                            onSelectTransportLayout = onSelectTransportLayout,
                            onSelectBottomBarStyle = onSelectBottomBarStyle
                        )
                    }
                }
            }
        }

        // Full-Screen Mochy Flagship Player Overlay (slides smoothly from Mini-Player Pill)
        AnimatedVisibility(
            visible = isPlayerExpanded,
            enter = slideInVertically(spring(dampingRatio = 0.86f, stiffness = 340f)) { it } + fadeIn(tween(200)),
            exit = slideOutVertically(tween(240)) { it } + fadeOut(tween(180)),
            modifier = Modifier.fillMaxSize()
        ) {
            MochyFullPlayerOverlay(
                currentTrack = currentTrack,
                audioState = audioState,
                timelineFlow = timelineFlow,
                queue = queue,
                fxState = fxState,
                sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                studioPrefs = studioPrefs,
                isFavorite = isCurrentFavorite,
                isDownloaded = isCurrentDownloaded,
                downloadProgress = currentDownloadProgress,
                onCollapse = { isPlayerExpanded = false },
                onTogglePauseResume = {
                    if (audioState.activeKey == currentTrack.id && (audioState.isPlaying || audioState.isPaused)) {
                        onTogglePauseResume()
                    } else {
                        val defaultQ = if (queue.tracks.isNotEmpty()) queue.tracks else RaqeemAudioCatalog.quranSurahTracks
                        playAndNotify(currentTrack, defaultQ, false)
                    }
                },
                onNextTrack = onNextTrack,
                onPreviousTrack = onPreviousTrack,
                onSeekTo = onSeekTo,
                onSeekByDeltaMs = onSeekByDeltaMs,
                onStartHoldSpeed = onStartHoldSpeed,
                onEndHoldSpeed = onEndHoldSpeed,
                onToggleShuffle = onToggleShuffle,
                onCycleRepeat = onCycleRepeat,
                onPlayQueueIndex = onPlayQueueIndex,
                onRemoveFromQueue = onRemoveFromQueue,
                onMoveQueueItem = onMoveQueueItem,
                onClearQueueHistory = onClearQueueHistory,
                onStartRadio = onStartRadio,
                onToggleFavorite = onToggleFavoriteTrackItem,
                onDownloadTrack = handleDownloadTrack,
                onAddToPlaylistRequest = { playlistPickerTrack = it },
                onOpenAudioLab = {
                    isPlayerExpanded = false
                    activeTab = MochyStudioTab.AUDIO_LAB
                },
                onSetSleepTimerMinutes = onSetSleepTimer,
                onSetSleepTimerSeconds = onSetSleepTimerSeconds,
                onSetSleepAtEndOfTrack = onSetSleepAtEndOfTrack,
                onTogglePauseSleepTimer = onTogglePauseSleepTimer,
                onAdjustSleepTimerMinutes = onAdjustSleepTimerMinutes,
                onPlaybackSpeedChange = onPlaybackSpeedChange,
                onPitchSemitonesChange = onPitchSemitonesChange,
                onPreservePitchToggle = onPreservePitchToggle,
                onApplySlowedReverbPreset = onApplySlowedReverbPreset,
                onSaveTrackTuning = onSaveTrackTuning,
                onSelectCoverStyle = onSelectCoverStyle,
                onSelectBackgroundStyle = onSelectBackgroundStyle,
                onSelectSeekBarStyle = onSelectSeekBarStyle,
                onSelectTransportLayout = onSelectTransportLayout,
                onSelectBottomBarStyle = onSelectBottomBarStyle
            )
        }

        // Global Add-to-Playlist Sheet (accessible from Home, Search, Library, and Full Player)
        playlistPickerTrack?.let { targetTrack ->
            var newPlaylistName by remember(targetTrack.id) { mutableStateOf("") }
            ModalBottomSheet(onDismissRequest = { playlistPickerTrack = null }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "إضافة إلى قائمة تشغيل",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = targetTrack.titleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newPlaylistName,
                            onValueChange = { newPlaylistName = it },
                            placeholder = { Text("اسم قائمة تشغيل جديدة...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val trimmed = newPlaylistName.trim()
                                if (trimmed.isNotEmpty()) {
                                    onCreatePlaylist(trimmed, "قائمة تشغيل مخصصة")
                                    newPlaylistName = ""
                                    Toast.makeText(context, "تم إنشاء قائمة «$trimmed»", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = newPlaylistName.isNotBlank(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("إنشاء")
                        }
                    }

                    if (studioPrefs.customPlaylists.isEmpty()) {
                        Text(
                            text = "أنشئ أول قائمة تشغيل أعلاه ثم اضغط عليها لحفظ المقطع بداخلها.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(220.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(studioPrefs.customPlaylists, key = { it.id }) { pl ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onAddTrackToPlaylist(pl.id, targetTrack)
                                            Toast.makeText(
                                                context,
                                                "أُضيف «${targetTrack.titleAr}» إلى «${pl.nameAr}»",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            playlistPickerTrack = null
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pl.nameAr,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${toArabicDigits(pl.tracks.size.coerceAtLeast(pl.trackIds.size))} مقاطع",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun MochyFloatingBottomChrome(
    activeTab: MochyStudioTab,
    currentTrack: AudioTrackItem,
    audioState: AudioPlaybackState,
    timelineFlow: StateFlow<AudioTimelineState>,
    onSelectTab: (MochyStudioTab) -> Unit,
    onExpandPlayer: () -> Unit,
    onTogglePauseResume: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val primary = MaterialTheme.colorScheme.primary
    val navBg = if (isDark) Color(0xEC111519) else Color(0xF4FFFFFF)
    val navBorder = if (isDark) Color.White.copy(alpha = 0.12f) else primary.copy(alpha = 0.16f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MochyMiniPlayerPill(
            track = currentTrack,
            audioState = audioState,
            timelineFlow = timelineFlow,
            onExpand = onExpandPlayer,
            onTogglePauseResume = onTogglePauseResume,
            onNextTrack = onNextTrack,
            onPreviousTrack = onPreviousTrack,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
        )

        // Mochy Signature Floating Rounded Translucent Navigation Pill
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = navBg,
            shadowElevation = if (isDark) 10.dp else 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .border(1.dp, navBorder, RoundedCornerShape(26.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MochyStudioTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) primary.copy(alpha = if (isDark) 0.22f else 0.14f) else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_${tab.name.lowercase(Locale.US)}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.labelAr,
                                tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = tab.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun extractLocalTrackMetadataWithCover(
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
    var metaAlbum: String? = null
    var durationSec = 0
    val retriever = MediaMetadataRetriever()
    runCatching {
        retriever.setDataSource(context, uri)
        metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
        metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
        metaAlbum = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
        val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        durationSec = (durMs / 1000L).toInt().coerceAtLeast(0)
    }
    runCatching { retriever.release() }

    val trackId = "local_${uri.toString().hashCode()}_${System.currentTimeMillis()}_$index"
    val cachedCoverUrl = runCatching {
        extractAndCacheLocalCoverArt(context, uri, trackId)
    }.getOrNull()

    val artworks = listOf(
        R.drawable.img_hero_sanctuary_1798542810713,
        R.drawable.img_ziyarat_abbas_1798554791690,
        R.drawable.img_wallpaper_shrine_1798542814551,
        R.drawable.img_ziyarat_najaf_1798554791110
    )

    val mins = durationSec / 60
    val secs = durationSec % 60
    val durationLabel = if (durationSec > 0) {
        toArabicDigits(String.format(Locale.US, "%02d:%02d", mins, secs))
    } else {
        "صوت محلي"
    }

    return AudioTrackItem(
        id = trackId,
        titleAr = metaTitle?.takeIf { it.isNotBlank() } ?: displayName,
        artistAr = metaArtist?.takeIf { it.isNotBlank() } ?: "من مكتبة جهازك",
        subtitleAr = durationLabel,
        category = AudioTrackCategory.LOCAL_DEVICE,
        streamUrl = uri.toString(),
        artworkRes = artworks[index % artworks.size],
        durationHintSec = durationSec,
        isLocal = true,
        artworkUrl = cachedCoverUrl,
        albumAr = metaAlbum?.takeIf { it.isNotBlank() },
        codecBadge = "LOCAL",
        sourceTag = "local"
    )
}
