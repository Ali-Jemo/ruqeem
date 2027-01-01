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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.LocalAdaptiveMetrics
import com.example.ui.components.LocalOverlayBackdropState
import com.example.ui.components.RaqeemBlurButton
import com.example.ui.components.backdropBlurSource
import com.example.ui.components.raqeemBackdropBlur
import com.example.ui.components.raqeemBorderlessTextFieldColors
import com.example.ui.components.rememberBackdropBlurState
import com.example.ui.screens.mochy.MochyAudioLabTab
import com.example.ui.screens.mochy.MochyFullPlayerOverlay
import com.example.ui.screens.mochy.MochyHomeTab
import com.example.ui.screens.mochy.MochyLibraryTab
import com.example.ui.screens.mochy.MochyMiniPlayerPill
import com.example.ui.screens.mochy.MochySearchTab
import com.example.ui.screens.mochy.extractAndCacheLocalCoverArt
import com.example.ui.theme.CairoFontFamily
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
    onToggleDspMaster: () -> Unit = {},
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
    onCreatePlaylistWithTracks: (String, String, List<AudioTrackItem>) -> Unit = { name, desc, _ ->
        onCreatePlaylist(name, desc)
    },
    onRenamePlaylist: (String, String) -> Unit = { _, _ -> },
    onDeletePlaylist: (String) -> Unit = {},
    onAddTrackToPlaylist: (String, AudioTrackItem) -> Unit = { _, _ -> },
    onRemoveTrackFromPlaylist: (String, String) -> Unit = { _, _ -> },
    onUpdatePlaylistDetails: (String, String, String) -> Unit = { id, name, _ -> onRenamePlaylist(id, name) },
    onDuplicatePlaylist: (String) -> Unit = {},
    onMoveTrackInPlaylist: (String, Int, Int) -> Unit = { _, _, _ -> },
    onSetAbPointA: (Long) -> Unit = {},
    onSetAbPointB: (Long) -> Unit = {},
    onNudgeAbPointA: (Long) -> Unit = {},
    onNudgeAbPointB: (Long) -> Unit = {},
    onSetAbTargetRepeats: (Int) -> Unit = {},
    onClearAbLoop: () -> Unit = {},
    onAddAudioBookmark: (String, String, Long, String) -> Unit = { _, _, _, _ -> },
    onDeleteAudioBookmark: (String) -> Unit = {},
    onSetCrossfadeSeconds: (Int) -> Unit = {},
    onOpenDuaReader: (String) -> Unit = {},
    onOpenSurahReader: (Int) -> Unit = {},
    initialTabIndex: Int = 0,
    initialSearchQuery: String = "",
    autoFocusSearch: Boolean = false,
    startPlayerExpanded: Boolean = false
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

    val resolvedInitialTab = remember(initialTabIndex) {
        MochyStudioTab.entries.getOrElse(initialTabIndex) { MochyStudioTab.HOME }
    }
    var activeTab by remember { mutableStateOf(resolvedInitialTab) }
    var isPlayerExpanded by remember { mutableStateOf(startPlayerExpanded) }
    var searchInitialQuery by remember { mutableStateOf(initialSearchQuery) }
    var focusSearchNonce by remember { mutableIntStateOf(if (autoFocusSearch) 1 else 0) }
    var libraryInitialSubTab by remember { mutableIntStateOf(0) }
    var librarySubTabNonce by remember { mutableIntStateOf(0) }
    var playlistPickerTrack by remember { mutableStateOf<AudioTrackItem?>(null) }

    LaunchedEffect(initialTabIndex, initialSearchQuery, autoFocusSearch, startPlayerExpanded) {
        activeTab = MochyStudioTab.entries.getOrElse(initialTabIndex) { MochyStudioTab.HOME }
        if (initialSearchQuery.isNotBlank()) {
            searchInitialQuery = initialSearchQuery
        }
        if (autoFocusSearch) {
            focusSearchNonce++
        }
        if (startPlayerExpanded) {
            isPlayerExpanded = true
        }
    }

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

    // Back press closes playlist picker -> collapses Full Player -> returns to Home tab -> exits Studio
    BackHandler {
        when {
            playlistPickerTrack != null -> playlistPickerTrack = null
            isPlayerExpanded -> {
                if (startPlayerExpanded && activeTab == MochyStudioTab.HOME) {
                    isPlayerExpanded = false
                } else {
                    isPlayerExpanded = false
                }
            }
            activeTab != MochyStudioTab.HOME && initialTabIndex == 0 -> activeTab = MochyStudioTab.HOME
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
    val metrics = LocalAdaptiveMetrics.current
    val isDarkStudio = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val studioOverlayBlur = rememberBackdropBlurState(
        blurRadius = 22.dp,
        isDark = isDarkStudio,
        captureZone = com.example.ui.components.BackdropCaptureZone.BOTTOM_STRIP,
        bottomStripHeight = 200.dp
    )

    // True Edge-to-Edge Root Shell (Zero double header, content flows cleanly beneath floating GPU-blurred pills)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Tab Content Layer (only bottom 200dp strip captured at 0.25x, paused completely while full player covers screen)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .backdropBlurSource(studioOverlayBlur, enabled = !isPlayerExpanded),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                label = "mochy_studio_tab_switch",
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .widthIn(max = metrics.contentMaxWidth)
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
                            librarySubTabNonce += 1
                            activeTab = MochyStudioTab.LIBRARY
                        },
                        onOpenPlayerFull = { isPlayerExpanded = true },
                        onCreatePlaylistWithTracks = onCreatePlaylistWithTracks,
                        onBack = onBack
                    )

                    MochyStudioTab.SEARCH -> MochySearchTab(
                        audioState = audioState,
                        studioPrefs = studioPrefs,
                        downloadedIds = downloadedIds,
                        downloadProgress = downloadProgress,
                        initialQuery = searchInitialQuery,
                        onClearInitialQuery = { searchInitialQuery = "" },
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
                        onSaveSearchQuery = onSaveSearchQuery,
                        onRemoveSearchQuery = onRemoveSearchQuery,
                        onClearSearchHistory = onClearSearchHistory,
                        onBack = onBack,
                        focusSearchNonce = focusSearchNonce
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
                        onCreatePlaylistWithTracks = onCreatePlaylistWithTracks,
                        onRenamePlaylist = onRenamePlaylist,
                        onDeletePlaylist = onDeletePlaylist,
                        onRemoveTrackFromPlaylist = onRemoveTrackFromPlaylist,
                        onUpdatePlaylistDetails = onUpdatePlaylistDetails,
                        onDuplicatePlaylist = onDuplicatePlaylist,
                        onMoveTrackInPlaylist = onMoveTrackInPlaylist,
                        onClearHistory = onClearListeningHistory,
                        onBack = onBack,
                        librarySubTabNonce = librarySubTabNonce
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
                        onToggleDspMaster = onToggleDspMaster,
                        onPlaybackSpeedChange = onPlaybackSpeedChange,
                        onPitchSemitonesChange = onPitchSemitonesChange,
                        onPreservePitchToggle = onPreservePitchToggle,
                        onSelectCoverStyle = onSelectCoverStyle,
                        onSelectBackgroundStyle = onSelectBackgroundStyle,
                        onSelectSeekBarStyle = onSelectSeekBarStyle,
                        onSelectTransportLayout = onSelectTransportLayout,
                        onSelectBottomBarStyle = onSelectBottomBarStyle,
                        onSetCrossfadeSeconds = onSetCrossfadeSeconds,
                        onBack = onBack
                    )
                }
            }
        }

        // True Floating Bottom Chrome Overlay (scrolling Studio content visibly blurs behind twin glass pills)
        CompositionLocalProvider(LocalOverlayBackdropState provides studioOverlayBlur) {
            MochyFloatingBottomChrome(
                activeTab = activeTab,
                currentTrack = currentTrack,
                audioState = audioState,
                timelineFlow = timelineFlow,
                onSelectTab = { tab ->
                    if (tab == MochyStudioTab.SEARCH && activeTab == MochyStudioTab.SEARCH) {
                        focusSearchNonce += 1
                    } else {
                        activeTab = tab
                    }
                },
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
                onPreviousTrack = onPreviousTrack,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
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
                onPlayHistoryTrack = { track ->
                    val existingIdx = queue.tracks.indexOfFirst { it.id == track.id }
                    if (existingIdx >= 0) {
                        onPlayQueueIndex(existingIdx)
                    } else {
                        val nextQueue = if (queue.tracks.isNotEmpty()) {
                            listOf(track) + queue.tracks.filterNot { it.id == track.id }
                        } else {
                            listOf(track)
                        }
                        playAndNotify(track, nextQueue, false)
                    }
                },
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
                onSelectBottomBarStyle = onSelectBottomBarStyle,
                onSetAbPointA = onSetAbPointA,
                onSetAbPointB = onSetAbPointB,
                onNudgeAbPointA = onNudgeAbPointA,
                onNudgeAbPointB = onNudgeAbPointB,
                onSetAbTargetRepeats = onSetAbTargetRepeats,
                onClearAbLoop = onClearAbLoop,
                onAddAudioBookmark = onAddAudioBookmark,
                onDeleteAudioBookmark = onDeleteAudioBookmark,
                onOpenDuaReader = { id ->
                    isPlayerExpanded = false
                    onOpenDuaReader(id)
                },
                onOpenSurahReader = { num ->
                    isPlayerExpanded = false
                    onOpenSurahReader(num)
                }
            )
        }

        // Global Add-to-Playlist Sheet (accessible from Home, Search, Library, and Full Player)
        playlistPickerTrack?.let { targetTrack ->
            val isDarkSheet = MaterialTheme.colorScheme.background.luminance() < 0.3f
            val addedBadgeGreen = if (isDarkSheet) Color(0xFF34D399) else Color(0xFF15803D)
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
                            placeholder = { Text("اسم قائمة تشغيل جديدة...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = raqeemBorderlessTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        RaqeemBlurButton(
                            onClick = {
                                val trimmed = newPlaylistName.trim()
                                if (trimmed.isNotEmpty()) {
                                    onCreatePlaylistWithTracks(
                                        trimmed,
                                        "قائمة تشغيل مخصصة",
                                        listOf(targetTrack)
                                    )
                                    Toast.makeText(
                                        context,
                                        "تم إنشاء «$trimmed» وإضافة «${targetTrack.titleAr}» ✓",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    newPlaylistName = ""
                                    playlistPickerTrack = null
                                }
                            },
                            enabled = newPlaylistName.isNotBlank(),
                            emphasized = true,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("إنشاء", maxLines = 1)
                        }
                    }

                    if (studioPrefs.customPlaylists.isEmpty()) {
                        Text(
                            text = "أنشئ أول قائمة تشغيل أعلاه أو اختر قالباً روحانياً جاهزاً:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RaqeemAudioCatalog.starterPlaylistTemplates.take(3).forEach { tpl ->
                                Surface(
                                    onClick = {
                                        val combined = (listOf(targetTrack) + tpl.tracks).distinctBy { it.id }
                                        onCreatePlaylistWithTracks(tpl.titleAr, tpl.subtitleAr, combined)
                                        Toast.makeText(
                                            context,
                                            "تم إنشاء «${tpl.titleAr}» وإضافة المقطع ✓",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        playlistPickerTrack = null
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("picker_starter_tpl_${tpl.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tpl.titleAr,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${tpl.subtitleAr} • ${toArabicDigits(tpl.tracks.size)} مقاطع",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "إنشاء ${tpl.titleAr}",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = (metrics.maxHeight * 0.40f).coerceIn(140.dp, 300.dp)),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(studioPrefs.customPlaylists, key = { it.id }) { pl ->
                                val alreadyContains = pl.trackIds.contains(targetTrack.id) ||
                                    pl.tracks.any { it.id == targetTrack.id }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (alreadyContains) {
                                        addedBadgeGreen.copy(alpha = if (isDarkSheet) 0.14f else 0.10f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (alreadyContains) {
                                                Toast.makeText(
                                                    context,
                                                    "«${targetTrack.titleAr}» موجود بالفعل في «${pl.nameAr}» ✓",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                playlistPickerTrack = null
                                            } else {
                                                onAddTrackToPlaylist(pl.id, targetTrack)
                                                Toast.makeText(
                                                    context,
                                                    "أُضيف «${targetTrack.titleAr}» إلى «${pl.nameAr}»",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                playlistPickerTrack = null
                                            }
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
                                        if (alreadyContains) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(addedBadgeGreen.copy(alpha = 0.16f))
                                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "مُضاف بالفعل",
                                                    tint = addedBadgeGreen,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "مُضاف",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = addedBadgeGreen
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = "إضافة",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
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
    onPreviousTrack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val metrics = LocalAdaptiveMetrics.current
    val isDark = colorScheme.background.luminance() < 0.3f
    val primary = colorScheme.primary

    val navTint = if (isDark) {
        lerp(colorScheme.surface, colorScheme.primaryContainer, 0.16f)
    } else {
        colorScheme.surface
    }

    // Light translucent bottom fade scrim behind the twin floating GPU-blurred pills
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.48f to colorScheme.background.copy(alpha = if (isDark) 0.28f else 0.32f),
                    1.0f to colorScheme.background.copy(alpha = if (isDark) 0.56f else 0.62f)
                )
            )
            .navigationBarsPadding()
            .padding(top = 12.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Floating Mini-Player Pill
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
                .widthIn(max = metrics.floatingPillMaxWidth)
                .padding(horizontal = 16.dp)
        )

        // Borderless GPU Backdrop-Blurred Floating Stadium Navigation Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = metrics.floatingPillMaxWidth)
                .padding(horizontal = 20.dp)
                .height(60.dp)
                .shadow(
                    elevation = if (isDark) 12.dp else 6.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.14f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.14f)
                )
                .raqeemBackdropBlur(
                    shape = CircleShape,
                    tintColor = navTint,
                    tintAlpha = if (isDark) 0.82f else 0.88f,
                    preferOverlaySource = true
                )
                .padding(4.dp)
        ) {
            val tabs = MochyStudioTab.entries
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val slotWidth = maxWidth / tabs.size
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * activeTab.ordinal,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                    label = "stadium_nav_indicator_slide"
                )

                // ONE animated sliding highlight pill gliding smoothly behind active tab (RTL-aware offset!)
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(primary.copy(alpha = if (isDark) 0.24f else 0.15f))
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = activeTab == tab
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        val pressScale by animateFloatAsState(
                            targetValue = if (pressed) 0.90f else 1f,
                            animationSpec = spring(dampingRatio = 0.58f, stiffness = 520f),
                            label = "stadium_tab_press_${tab.name}"
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTab(tab)
                                    }
                                )
                                .graphicsLayer {
                                    scaleX = pressScale
                                    scaleY = pressScale
                                }
                                .testTag("studio_tab_${tab.name.lowercase(Locale.US)}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.labelAr,
                                    tint = if (selected) primary else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = tab.labelAr,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = CairoFontFamily,
                                        fontSize = if (metrics.isNarrowPhone || metrics.isLargeFont) 9.5.sp else 10.5.sp
                                    ),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) primary else colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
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
