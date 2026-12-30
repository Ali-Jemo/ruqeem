package com.example.ui.screens.mochy

import android.content.Context
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.MochyLyricsEngine
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackItem
import com.example.domain.MochyBackgroundStyle
import com.example.domain.MochyBottomBarStyle
import com.example.domain.MochyCoverStyle
import com.example.domain.MochyReverbPreset
import com.example.domain.MochySeekBarStyle
import com.example.domain.MochyTransportLayout
import com.example.domain.SyncedTextLine
import com.example.domain.TrackPlaybackTuning
import com.example.domain.toArabicDigits
import com.example.service.AudioFxState
import com.example.service.AudioPlaybackState
import com.example.service.AudioQueueState
import com.example.service.AudioRepeatMode
import com.example.service.AudioTimelineState
import com.example.service.mochy.MochyAudioTap
import com.example.service.mochy.MochyResponseCurve
import com.example.service.mochy.MochySpectrumAnalyzer
import com.example.ui.components.FluidWaveformBars
import com.example.ui.screens.MochyEdgeToEdgeCoverStage
import com.example.ui.screens.MochySquaredCoverStage
import com.example.ui.screens.SanctuaryPosterSkin
import com.example.ui.screens.VinylDiscPlayerSkin
import com.example.ui.screens.WaveformStudioSkin
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class PlayerOverlayPage { PLAYER, LYRICS, QUEUE }

private enum class BottomStackCard { LYRICS, QUEUE }

private enum class PlayerUtilitySheet {
    NONE,
    QUICK_MENU,
    STREAM_INFO,
    SLEEP_TIMER,
    SPEED_PITCH,
    PLAYER_STUDIO
}

@Immutable
private data class PlayerChromePalette(
    val fgPrimary: Color,
    val fgSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val pillFill: Color,
    val seekActive: Color,
    val seekInactive: Color,
    val playBtnBg: Color,
    val playBtnFg: Color,
    val isLightSurface: Boolean
)

private val HeartFavoriteRed = Color(0xFFFF3366)

// =========================================================================
// 1. Centerpiece Full-Screen Mochy Flagship Player Overlay
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochyFullPlayerOverlay(
    currentTrack: AudioTrackItem,
    audioState: AudioPlaybackState,
    timelineFlow: StateFlow<AudioTimelineState>,
    queue: AudioQueueState,
    fxState: AudioFxState,
    sleepTimerRemainingFlow: StateFlow<Int>,
    studioPrefs: AudioStudioPreferences,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    onCollapse: () -> Unit,
    onTogglePauseResume: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekByDeltaMs: (Long) -> Unit,
    onStartHoldSpeed: (Float) -> Unit,
    onEndHoldSpeed: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onClearQueueHistory: () -> Unit,
    onStartRadio: (AudioTrackItem) -> Unit,
    onToggleFavorite: (AudioTrackItem) -> Unit,
    onDownloadTrack: (AudioTrackItem) -> Unit,
    onAddToPlaylistRequest: (AudioTrackItem) -> Unit,
    onOpenAudioLab: () -> Unit,
    onSetSleepTimerMinutes: (Int) -> Unit,
    onSetSleepTimerSeconds: (Int) -> Unit,
    onSetSleepAtEndOfTrack: (Boolean) -> Unit,
    onTogglePauseSleepTimer: () -> Unit,
    onAdjustSleepTimerMinutes: (Int) -> Unit,
    onPlaybackSpeedChange: (Float) -> Unit,
    onPitchSemitonesChange: (Float) -> Unit,
    onPreservePitchToggle: (Boolean) -> Unit,
    onApplySlowedReverbPreset: () -> Unit,
    onSaveTrackTuning: (String, TrackPlaybackTuning?) -> Unit,
    onSelectCoverStyle: (MochyCoverStyle) -> Unit,
    onSelectBackgroundStyle: (MochyBackgroundStyle) -> Unit,
    onSelectSeekBarStyle: (MochySeekBarStyle) -> Unit,
    onSelectTransportLayout: (MochyTransportLayout) -> Unit,
    onSelectBottomBarStyle: (MochyBottomBarStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val isDarkTheme = colorScheme.background.luminance() < 0.3f

    var activePage by remember { mutableStateOf(PlayerOverlayPage.PLAYER) }
    var activeSheet by remember { mutableStateOf(PlayerUtilitySheet.NONE) }
    var frontCard by remember { mutableStateOf(BottomStackCard.LYRICS) }

    // Preload synced lyrics once per track so both CARD_STACK preview & Full Lyrics page stay instant.
    var lyricsResult by remember(currentTrack.id) { mutableStateOf<MochyLyricsEngine.LyricsResult?>(null) }
    var lyricsLoading by remember(currentTrack.id) { mutableStateOf(true) }
    var lyricsOffsetMs by remember(currentTrack.id) { mutableLongStateOf(0L) }

    LaunchedEffect(currentTrack.id, context) {
        lyricsLoading = true
        lyricsResult = runCatching {
            MochyLyricsEngine.loadLyricsForTrack(context.applicationContext, currentTrack)
        }.getOrNull()
        lyricsLoading = false
    }

    // Dynamic Mochy ambient palette engine harmonized with Raqeem's Emerald / Lapis theme
    val ambientColors = rememberMochyAmbientColors(
        fallbackPrimary = colorScheme.primary,
        fallbackDeep = colorScheme.background
    )
    FollowTrackArtworkColors(
        colors = ambientColors,
        track = currentTrack,
        themePrimary = colorScheme.primary,
        themeSecondary = colorScheme.secondary
    )

    val isLightSolidMode = studioPrefs.backgroundStyle == MochyBackgroundStyle.THEME_SOLID && !isDarkTheme
    val dynamicAccent = if (studioPrefs.backgroundStyle == MochyBackgroundStyle.THEME_SOLID) {
        colorScheme.primary
    } else {
        lerp(ambientColors.primaryAccent(), Color.White, 0.22f)
    }

    val isWavySeekBar = studioPrefs.seekBarStyle == MochySeekBarStyle.WAVY_ROUND ||
        studioPrefs.seekBarStyle == MochySeekBarStyle.WAVY_LINE

    val palette = if (isLightSolidMode) {
        PlayerChromePalette(
            fgPrimary = colorScheme.onBackground,
            fgSecondary = colorScheme.onSurfaceVariant,
            accent = colorScheme.primary,
            onAccent = colorScheme.onPrimary,
            glassFill = colorScheme.surface.copy(alpha = 0.86f),
            glassBorder = colorScheme.outlineVariant.copy(alpha = 0.80f),
            pillFill = colorScheme.surfaceVariant.copy(alpha = 0.82f),
            seekActive = colorScheme.primary,
            seekInactive = colorScheme.onBackground.copy(alpha = 0.16f),
            playBtnBg = colorScheme.primary,
            playBtnFg = colorScheme.onPrimary,
            isLightSurface = true
        )
    } else {
        PlayerChromePalette(
            fgPrimary = Color.White,
            fgSecondary = Color.White.copy(alpha = 0.72f),
            accent = dynamicAccent,
            onAccent = Color(0xFF0A0D10),
            glassFill = Color.White.copy(alpha = 0.13f),
            glassBorder = Color.White.copy(alpha = 0.20f),
            pillFill = Color.White.copy(alpha = 0.14f),
            seekActive = if (isWavySeekBar) dynamicAccent else Color.White,
            seekInactive = Color.White.copy(alpha = 0.28f),
            playBtnBg = Color.White,
            playBtnFg = Color(0xFF0B0E12),
            isLightSurface = false
        )
    }

    // Back press closes inner sheets -> Lyrics/Queue page -> collapses to Mini-Player
    BackHandler(enabled = true) {
        when {
            activeSheet != PlayerUtilitySheet.NONE -> activeSheet = PlayerUtilitySheet.NONE
            activePage != PlayerOverlayPage.PLAYER -> activePage = PlayerOverlayPage.PLAYER
            else -> onCollapse()
        }
    }

    val nextQueueTrack = remember(queue.tracks, queue.currentIndex) {
        queue.tracks.getOrNull(queue.currentIndex + 1)
    }

    val dspHasActiveEnhancements = fxState.reverbEnabled ||
        fxState.reverbPreset != MochyReverbPreset.OFF ||
        fxState.spatialEnabled ||
        fxState.eightDEnabled ||
        fxState.loudnessEnabled ||
        fxState.bassStrength > 0 ||
        fxState.bandGainsDb.any { abs(it) > 0.25f }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Live Full-Screen Mochy Backdrop (AGSL / Blur / Sanctuary Mesh / Obsidian / Raqeem Theme)
        MochyPlayerBackdrop(
            style = studioPrefs.backgroundStyle,
            colors = ambientColors,
            track = currentTrack,
            isPlaying = audioState.isPlaying,
            isDarkTheme = isDarkTheme,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Main Flagship Player Stage
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header Bar
            MochyPlayerHeaderBar(
                track = currentTrack,
                isDownloaded = isDownloaded,
                palette = palette,
                onCollapse = onCollapse,
                onOpenStudio = { activeSheet = PlayerUtilitySheet.PLAYER_STUDIO },
                onOpenMoreMenu = { activeSheet = PlayerUtilitySheet.QUICK_MENU }
            )

            // 5-Style Cover Stage
            Box(
                modifier = Modifier
                    .weight(1f, fill = true)
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (studioPrefs.coverStyle == MochyCoverStyle.EDGE_TO_EDGE) 0.dp else 20.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = studioPrefs.coverStyle,
                    transitionSpec = {
                        (fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260))) togetherWith
                            (fadeOut(tween(200)) + scaleOut(targetScale = 0.97f, animationSpec = tween(200)))
                    },
                    label = "mochyCoverStyleStage"
                ) { coverStyle ->
                    when (coverStyle) {
                        MochyCoverStyle.EDGE_TO_EDGE -> {
                            MochyEdgeToEdgeCoverStage(
                                track = currentTrack,
                                isPlaying = audioState.isPlaying,
                                ambientColors = ambientColors,
                                onDoubleTapLike = {
                                    if (!isFavorite) onToggleFavorite(currentTrack)
                                },
                                onSwipeNext = onNextTrack,
                                onSwipePrevious = onPreviousTrack,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MochyCoverStyle.SQUARED -> {
                            MochySquaredCoverStage(
                                track = currentTrack,
                                isPlaying = audioState.isPlaying,
                                accentColor = palette.accent,
                                onDoubleTapLike = {
                                    if (!isFavorite) onToggleFavorite(currentTrack)
                                },
                                onSwipeNext = onNextTrack,
                                onSwipePrevious = onPreviousTrack
                            )
                        }

                        MochyCoverStyle.VINYL -> {
                            VinylDiscPlayerSkin(
                                track = currentTrack,
                                isPlaying = audioState.isPlaying,
                                accentColor = palette.accent
                            )
                        }

                        MochyCoverStyle.POSTER -> {
                            SanctuaryPosterSkin(
                                track = currentTrack,
                                isPlaying = audioState.isPlaying,
                                accentColor = palette.accent
                            )
                        }

                        MochyCoverStyle.STUDIO_WAVE -> {
                            LiveFftWaveformCover(
                                track = currentTrack,
                                isPlaying = audioState.isPlaying,
                                fftActive = audioState.isPlaying && activePage == PlayerOverlayPage.PLAYER,
                                accentColor = palette.accent
                            )
                        }
                    }
                }
            }

            // Song Info Row + Codec Badge + Heart + Rotating Quick-Menu Chevron
            MochySongInfoRow(
                track = currentTrack,
                audioState = audioState,
                isFavorite = isFavorite,
                isDownloaded = isDownloaded,
                quickMenuOpen = activeSheet == PlayerUtilitySheet.QUICK_MENU,
                palette = palette,
                onOpenStreamInfo = { activeSheet = PlayerUtilitySheet.STREAM_INFO },
                onToggleFavorite = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleFavorite(currentTrack)
                },
                onToggleQuickMenu = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeSheet = if (activeSheet == PlayerUtilitySheet.QUICK_MENU) {
                        PlayerUtilitySheet.NONE
                    } else {
                        PlayerUtilitySheet.QUICK_MENU
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 6.dp)
            )

            // Isolated SeekBar (collects timelineFlow strictly inside leaf composable)
            IsolatedMochySeekBar(
                style = studioPrefs.seekBarStyle,
                timelineFlow = timelineFlow,
                isPlaying = audioState.isPlaying,
                isBuffering = audioState.isBuffering,
                isLiveStream = currentTrack.isLiveStream,
                palette = palette,
                onSeekCommit = onSeekTo,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Flagship Transport Row (LTR audio orientation + hold-to-scrub speed indicator)
            MochyFlagshipTransportRow(
                layout = studioPrefs.transportLayout,
                audioState = audioState,
                hasQueueItems = queue.tracks.size > 1,
                palette = palette,
                onTogglePauseResume = onTogglePauseResume,
                onNextTrack = onNextTrack,
                onPreviousTrack = onPreviousTrack,
                onSeekByDeltaMs = onSeekByDeltaMs,
                onStartHoldSpeed = onStartHoldSpeed,
                onEndHoldSpeed = onEndHoldSpeed,
                onOpenQueue = { activePage = PlayerOverlayPage.QUEUE },
                onCycleRepeat = onCycleRepeat,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Compact Secondary Action Row (Shuffle, Repeat, Speed, Sleep Timer, Download, Audio Lab)
            MochySecondaryControlsStrip(
                transportLayout = studioPrefs.transportLayout,
                track = currentTrack,
                audioState = audioState,
                shuffleEnabled = queue.shuffleEnabled,
                isDownloaded = isDownloaded,
                downloadProgress = downloadProgress,
                dspActive = dspHasActiveEnhancements,
                sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                palette = palette,
                onToggleShuffle = onToggleShuffle,
                onCycleRepeat = onCycleRepeat,
                onOpenSpeedPitch = { activeSheet = PlayerUtilitySheet.SPEED_PITCH },
                onOpenSleepTimer = { activeSheet = PlayerUtilitySheet.SLEEP_TIMER },
                onDownloadTrack = { onDownloadTrack(currentTrack) },
                onOpenAudioLab = onOpenAudioLab,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dual Bottom Bar Mode (CARD_STACK peeking cards vs VOLUME_PILLS)
            when (studioPrefs.bottomBarStyle) {
                MochyBottomBarStyle.CARD_STACK -> {
                    MochyBottomCardStack(
                        frontCard = frontCard,
                        lyricsResult = lyricsResult,
                        lyricsLoading = lyricsLoading,
                        timelineFlow = timelineFlow,
                        nextTrack = nextQueueTrack,
                        queueCount = queue.tracks.size,
                        palette = palette,
                        onFlipCard = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            frontCard = if (frontCard == BottomStackCard.LYRICS) {
                                BottomStackCard.QUEUE
                            } else {
                                BottomStackCard.LYRICS
                            }
                        },
                        onOpenLyrics = { activePage = PlayerOverlayPage.LYRICS },
                        onOpenQueue = { activePage = PlayerOverlayPage.QUEUE },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }

                MochyBottomBarStyle.VOLUME_PILLS -> {
                    MochyVolumeAndActionPillsBar(
                        palette = palette,
                        onOpenLyrics = { activePage = PlayerOverlayPage.LYRICS },
                        onOpenQueue = { activePage = PlayerOverlayPage.QUEUE },
                        onOpenSleepTimer = { activeSheet = PlayerUtilitySheet.SLEEP_TIMER },
                        onOpenAudioLab = onOpenAudioLab,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 3. Full-Screen Synced Lyrics Page Overlay
        AnimatedVisibility(
            visible = activePage == PlayerOverlayPage.LYRICS,
            enter = slideInVertically(
                initialOffsetY = { it / 5 },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
            ) + fadeIn(tween(240)),
            exit = slideOutVertically(
                targetOffsetY = { it / 6 },
                animationSpec = tween(220)
            ) + fadeOut(tween(180))
        ) {
            MochyFullLyricsPage(
                track = currentTrack,
                audioState = audioState,
                lyricsResult = lyricsResult,
                lyricsLoading = lyricsLoading,
                offsetMs = lyricsOffsetMs,
                timelineFlow = timelineFlow,
                palette = palette,
                onAdjustOffsetMs = { delta -> lyricsOffsetMs = (lyricsOffsetMs + delta).coerceIn(-10_000L, 10_000L) },
                onResetOffsetMs = { lyricsOffsetMs = 0L },
                onSeekTo = onSeekTo,
                onTogglePauseResume = onTogglePauseResume,
                onNextTrack = onNextTrack,
                onPreviousTrack = onPreviousTrack,
                onClose = { activePage = PlayerOverlayPage.PLAYER }
            )
        }

        // 4. Full-Screen Structured Queue Page Overlay
        AnimatedVisibility(
            visible = activePage == PlayerOverlayPage.QUEUE,
            enter = slideInVertically(
                initialOffsetY = { it / 5 },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
            ) + fadeIn(tween(240)),
            exit = slideOutVertically(
                targetOffsetY = { it / 6 },
                animationSpec = tween(220)
            ) + fadeOut(tween(180))
        ) {
            MochyFullQueuePage(
                currentTrack = currentTrack,
                audioState = audioState,
                queue = queue,
                palette = palette,
                onToggleShuffle = onToggleShuffle,
                onCycleRepeat = onCycleRepeat,
                onStartRadio = { onStartRadio(currentTrack) },
                onPlayQueueIndex = onPlayQueueIndex,
                onRemoveFromQueue = onRemoveFromQueue,
                onMoveQueueItem = onMoveQueueItem,
                onClearQueueHistory = onClearQueueHistory,
                onClose = { activePage = PlayerOverlayPage.PLAYER }
            )
        }

        // 5. Utility Modal Bottom Sheets
        when (activeSheet) {
            PlayerUtilitySheet.NONE -> Unit

            PlayerUtilitySheet.QUICK_MENU -> {
                MochyQuickActionMenuSheet(
                    track = currentTrack,
                    isDownloaded = isDownloaded,
                    onDismiss = { activeSheet = PlayerUtilitySheet.NONE },
                    onStartRadio = {
                        activeSheet = PlayerUtilitySheet.NONE
                        onStartRadio(currentTrack)
                    },
                    onAddToPlaylist = {
                        activeSheet = PlayerUtilitySheet.NONE
                        onAddToPlaylistRequest(currentTrack)
                    },
                    onDownloadTrack = {
                        activeSheet = PlayerUtilitySheet.NONE
                        onDownloadTrack(currentTrack)
                    },
                    onOpenAudioLab = {
                        activeSheet = PlayerUtilitySheet.NONE
                        onOpenAudioLab()
                    },
                    onOpenSleepTimer = { activeSheet = PlayerUtilitySheet.SLEEP_TIMER },
                    onOpenSpeedPitch = { activeSheet = PlayerUtilitySheet.SPEED_PITCH },
                    onOpenPlayerStudio = { activeSheet = PlayerUtilitySheet.PLAYER_STUDIO },
                    onOpenStreamInfo = { activeSheet = PlayerUtilitySheet.STREAM_INFO }
                )
            }

            PlayerUtilitySheet.STREAM_INFO -> {
                MochyStreamInfoSheet(
                    track = currentTrack,
                    audioState = audioState,
                    fxState = fxState,
                    isDownloaded = isDownloaded,
                    onDismiss = { activeSheet = PlayerUtilitySheet.NONE },
                    onOpenAudioLab = {
                        activeSheet = PlayerUtilitySheet.NONE
                        onOpenAudioLab()
                    }
                )
            }

            PlayerUtilitySheet.SLEEP_TIMER -> {
                MochySleepTimerSheet(
                    audioState = audioState,
                    sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                    onDismiss = { activeSheet = PlayerUtilitySheet.NONE },
                    onSetSleepTimerMinutes = onSetSleepTimerMinutes,
                    onSetSleepTimerSeconds = onSetSleepTimerSeconds,
                    onSetSleepAtEndOfTrack = onSetSleepAtEndOfTrack,
                    onTogglePauseSleepTimer = onTogglePauseSleepTimer,
                    onAdjustSleepTimerMinutes = onAdjustSleepTimerMinutes
                )
            }

            PlayerUtilitySheet.SPEED_PITCH -> {
                MochySpeedPitchSheet(
                    track = currentTrack,
                    audioState = audioState,
                    hasSavedTrackTuning = studioPrefs.trackTunings.containsKey(currentTrack.id),
                    onDismiss = { activeSheet = PlayerUtilitySheet.NONE },
                    onPlaybackSpeedChange = onPlaybackSpeedChange,
                    onPitchSemitonesChange = onPitchSemitonesChange,
                    onPreservePitchToggle = onPreservePitchToggle,
                    onApplySlowedReverbPreset = onApplySlowedReverbPreset,
                    onSaveTrackTuning = onSaveTrackTuning
                )
            }

            PlayerUtilitySheet.PLAYER_STUDIO -> {
                MochyPlayerStudioSheet(
                    studioPrefs = studioPrefs,
                    onDismiss = { activeSheet = PlayerUtilitySheet.NONE },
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

// =========================================================================
// 2. Floating Frosted Glass Mochy Mini-Player Pill
// =========================================================================

@Composable
fun MochyMiniPlayerPill(
    track: AudioTrackItem,
    audioState: AudioPlaybackState,
    timelineFlow: StateFlow<AudioTimelineState>,
    onExpand: () -> Unit,
    onTogglePauseResume: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 64.dp.toPx() }
    val dragX = remember { Animatable(0f) }
    val latestNext by rememberUpdatedState(onNextTrack)
    val latestPrev by rememberUpdatedState(onPreviousTrack)

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val pillShape = remember { RoundedCornerShape(22.dp) }
    val pillBg = if (isDark) {
        lerp(colorScheme.surface, colorScheme.primaryContainer, 0.22f).copy(alpha = 0.92f)
    } else {
        colorScheme.surface.copy(alpha = 0.94f)
    }
    val pillBorder = if (isDark) {
        colorScheme.primary.copy(alpha = 0.28f)
    } else {
        colorScheme.outlineVariant.copy(alpha = 0.85f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .graphicsLayer {
                translationX = dragX.value
            }
            .shadow(
                elevation = if (isDark) 14.dp else 8.dp,
                shape = pillShape,
                ambientColor = colorScheme.primary,
                spotColor = colorScheme.primary
            )
            .clip(pillShape)
            .background(pillBg)
            .border(1.dp, pillBorder, pillShape)
            .clickable(onClick = onExpand)
            .pointerInput(swipeThresholdPx) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val dx = dragX.value
                        if (abs(dx) >= swipeThresholdPx) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (dx < 0f) latestNext() else latestPrev()
                        }
                        scope.launch {
                            dragX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 420f))
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 420f))
                        }
                    },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        scope.launch {
                            val clamped = (dragX.value + amount * 0.85f).coerceIn(
                                -swipeThresholdPx * 1.5f,
                                swipeThresholdPx * 1.5f
                            )
                            dragX.snapTo(clamped)
                        }
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 9.dp, end = 8.dp, top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Artwork thumbnail + live tiny waveform indicator
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .border(0.8.dp, colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                MochyArtworkImage(
                    track = track,
                    contentDescription = track.titleAr,
                    modifier = Modifier.fillMaxSize()
                )
                if (audioState.isPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.32f)),
                        contentAlignment = Alignment.Center
                    ) {
                        FluidWaveformBars(
                            isPlaying = true,
                            barColor = Color.White
                        )
                    }
                }
            }

            // Title & artist metadata
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = track.titleAr,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
                Text(
                    text = track.artistAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Play/Pause + Next controls in LTR audio order
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        onClick = onTogglePauseResume,
                        shape = CircleShape,
                        color = colorScheme.primary,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (audioState.isBuffering) {
                                CircularProgressIndicator(
                                    color = colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = colorScheme.onPrimary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onNextTrack,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "المقطع التالي",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Isolated hairline live progress bar pinned to bottom of pill
        MiniPlayerHairlineProgress(
            timelineFlow = timelineFlow,
            activeColor = colorScheme.primary,
            trackColor = colorScheme.onSurface.copy(alpha = 0.10f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(2.5.dp)
        )
    }
}

@Composable
private fun MiniPlayerHairlineProgress(
    timelineFlow: StateFlow<AudioTimelineState>,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    val fraction = if (timeline.isLiveStream) 1f else timeline.progressFraction

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier = modifier) {
            val y = size.height / 2f
            val stroke = size.height
            drawLine(
                color = trackColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            if (fraction > 0.002f) {
                drawLine(
                    color = activeColor,
                    start = Offset(0f, y),
                    end = Offset(size.width * fraction.coerceIn(0f, 1f), y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

// =========================================================================
// 3. Top Header Bar & Live FFT Cover Wrapper
// =========================================================================

@Composable
private fun MochyPlayerHeaderBar(
    track: AudioTrackItem,
    isDownloaded: Boolean,
    palette: PlayerChromePalette,
    onCollapse: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenMoreMenu: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onCollapse,
            shape = CircleShape,
            color = palette.pillFill,
            modifier = Modifier
                .size(40.dp)
                .border(0.8.dp, palette.glassBorder, CircleShape)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "تصغير المشغّل",
                    tint = palette.fgPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Source / Category context pill with status indicator dot
        Surface(
            shape = CircleShape,
            color = palette.pillFill,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(horizontal = 10.dp)
                .border(0.8.dp, palette.glassBorder, CircleShape)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                val dotColor = when {
                    track.isLiveStream -> Color(0xFFFF4D67)
                    isDownloaded || track.isLocal -> Color(0xFF2DD49A)
                    else -> palette.accent
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = if (track.isLiveStream) "بث إذاعي مباشر" else track.category.labelAr,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.fgPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onOpenStudio,
                shape = CircleShape,
                color = palette.pillFill,
                modifier = Modifier
                    .size(40.dp)
                    .border(0.8.dp, palette.glassBorder, CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = "تخصيص مظهر المشغّل",
                        tint = palette.fgPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                onClick = onOpenMoreMenu,
                shape = CircleShape,
                color = palette.pillFill,
                modifier = Modifier
                    .size(40.dp)
                    .border(0.8.dp, palette.glassBorder, CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "خيارات إضافية",
                        tint = palette.fgPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveFftWaveformCover(
    track: AudioTrackItem,
    isPlaying: Boolean,
    fftActive: Boolean,
    accentColor: Color
) {
    val analyzer = remember {
        MochySpectrumAnalyzer(MochyResponseCurve.logSpaced(28, 45.0, 14_000.0))
    }
    var normalizedBands by remember { mutableStateOf<FloatArray?>(null) }

    DisposableEffect(fftActive) {
        if (fftActive) {
            MochyAudioTap.listen()
        }
        onDispose {
            if (fftActive) {
                MochyAudioTap.stopListening()
            }
        }
    }

    LaunchedEffect(fftActive, analyzer) {
        if (!fftActive) {
            normalizedBands = null
            return@LaunchedEffect
        }
        while (isActive) {
            val hasData = analyzer.update()
            if (hasData) {
                val levels = analyzer.levels
                val mapped = FloatArray(levels.size) { idx ->
                    ((levels[idx] + 64f) / 60f).coerceIn(0f, 1f)
                }
                normalizedBands = mapped
            } else {
                normalizedBands = null
            }
            delay(33L)
        }
    }

    WaveformStudioSkin(
        track = track,
        isPlaying = isPlaying,
        fftLevels = normalizedBands,
        accentColor = accentColor
    )
}

// =========================================================================
// 4. Mochy Song Info Row + Codec Badge + Favorite + Rotating Quick Chevron
// =========================================================================

@Composable
private fun MochySongInfoRow(
    track: AudioTrackItem,
    audioState: AudioPlaybackState,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    quickMenuOpen: Boolean,
    palette: PlayerChromePalette,
    onOpenStreamInfo: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleQuickMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (quickMenuOpen) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "quickMenuChevronRot"
    )
    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.12f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 480f),
        label = "favoriteHeartScale"
    )

    val codecLabel = remember(
        audioState.codecBadge,
        audioState.bitrateKbps,
        track.codecBadge,
        track.bitrateKbps,
        track.isLiveStream,
        track.isLocal,
        isDownloaded
    ) {
        buildCodecBadgeLabel(
            codec = audioState.codecBadge ?: track.codecBadge,
            bitrateKbps = audioState.bitrateKbps ?: track.bitrateKbps,
            isLiveStream = track.isLiveStream,
            isLocal = track.isLocal,
            isDownloaded = isDownloaded
        )
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = track.titleAr,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.fgPrimary,
                maxLines = 1,
                modifier = Modifier.basicMarquee()
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = track.artistAr,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = palette.fgSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                // Tappable Stream Format / Codec Badge
                Surface(
                    onClick = onOpenStreamInfo,
                    shape = RoundedCornerShape(8.dp),
                    color = palette.pillFill,
                    modifier = Modifier.border(0.7.dp, palette.glassBorder, RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = codecLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = palette.fgPrimary.copy(alpha = 0.90f),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                    )
                }
            }
        }

        // Circular Favorite Heart Button
        Surface(
            onClick = onToggleFavorite,
            shape = CircleShape,
            color = if (isFavorite) HeartFavoriteRed.copy(alpha = 0.18f) else palette.pillFill,
            modifier = Modifier
                .size(38.dp)
                .border(
                    width = 0.8.dp,
                    color = if (isFavorite) HeartFavoriteRed.copy(alpha = 0.55f) else palette.glassBorder,
                    shape = CircleShape
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                    tint = if (isFavorite) HeartFavoriteRed else palette.fgPrimary,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = heartScale
                            scaleY = heartScale
                        }
                )
            }
        }

        // Circular Animated Rotating Chevron -> Quick Action Menu Sheet
        Surface(
            onClick = onToggleQuickMenu,
            shape = CircleShape,
            color = palette.pillFill,
            modifier = Modifier
                .size(38.dp)
                .border(0.8.dp, palette.glassBorder, CircleShape)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "قائمة الإجراءات السريعة",
                    tint = palette.fgPrimary,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
        }
    }
}

private fun buildCodecBadgeLabel(
    codec: String?,
    bitrateKbps: Int?,
    isLiveStream: Boolean,
    isLocal: Boolean,
    isDownloaded: Boolean
): String {
    if (isLiveStream) return "بث حي"
    val cleanCodec = codec?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotEmpty() }
    val cleanBitrate = bitrateKbps?.takeIf { it > 0 }
    return when {
        cleanCodec != null && cleanBitrate != null -> "$cleanCodec • ${toArabicDigits(cleanBitrate)} ك"
        cleanCodec != null -> cleanCodec
        isDownloaded -> "محفوظ ✓"
        isLocal -> "محلي"
        else -> "MP3"
    }
}

// =========================================================================
// 5. Isolated Seek Bar Leaf Composable (Zero Backdrop / Cover Recompositions)
// =========================================================================

@Composable
private fun IsolatedMochySeekBar(
    style: MochySeekBarStyle,
    timelineFlow: StateFlow<AudioTimelineState>,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isLiveStream: Boolean,
    palette: PlayerChromePalette,
    onSeekCommit: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    MochyInteractiveSeekBar(
        style = style,
        positionMs = timeline.positionMs,
        durationMs = timeline.durationMs,
        isPlaying = isPlaying,
        isBuffering = isBuffering,
        isLiveStream = isLiveStream || timeline.isLiveStream,
        enabled = !isLiveStream && !timeline.isLiveStream && timeline.durationMs > 0L,
        activeColor = palette.seekActive,
        inactiveColor = palette.seekInactive,
        labelColor = palette.fgSecondary,
        onSeekCommit = onSeekCommit,
        modifier = modifier
    )
}

// =========================================================================
// 6. Mochy Flagship Transport Row (3 Layouts + Hold-to-Scrub Speed + LTR)
// =========================================================================

@Composable
private fun MochyFlagshipTransportRow(
    layout: MochyTransportLayout,
    audioState: AudioPlaybackState,
    hasQueueItems: Boolean,
    palette: PlayerChromePalette,
    onTogglePauseResume: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekByDeltaMs: (Long) -> Unit,
    onStartHoldSpeed: (Float) -> Unit,
    onEndHoldSpeed: () -> Unit,
    onOpenQueue: () -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var localHoldSpeed by remember { mutableStateOf<Float?>(null) }
    val activeHoldFactor = audioState.holdSpeedFactor ?: localHoldSpeed

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating glowing hold-to-scrub speed pill (٢× / ٠.٥×)
        AnimatedVisibility(
            visible = activeHoldFactor != null,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.85f, animationSpec = tween(150)),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.85f, animationSpec = tween(150))
        ) {
            val factor = activeHoldFactor ?: 1f
            val label = if (factor >= 1.5f) {
                "تسريع مؤقت ${toArabicDigits(formatSpeedCompact(factor))}×"
            } else {
                "إبطاء مؤقت ${toArabicDigits(formatSpeedCompact(factor))}×"
            }
            Surface(
                shape = CircleShape,
                color = palette.accent,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.onAccent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // Standard LTR audio transport direction: Prev on left, Play/Pause center, Next on right
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Far-left slot for 5-button layouts
                when (layout) {
                    MochyTransportLayout.CLASSIC_THREE -> Unit

                    MochyTransportLayout.TEN_SECONDS -> {
                        TransportIconCircle(
                            icon = Icons.Filled.Replay10,
                            contentDescription = "ترجيع ١٠ ثوانٍ",
                            tint = palette.fgPrimary,
                            sizeDp = 44,
                            iconSizeDp = 26,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSeekByDeltaMs(-10_000L)
                            }
                        )
                    }

                    MochyTransportLayout.QUEUE_REPEAT -> {
                        Box(contentAlignment = Alignment.Center) {
                            TransportIconCircle(
                                icon = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "قائمة التشغيل",
                                tint = if (hasQueueItems) palette.fgPrimary else palette.fgSecondary,
                                sizeDp = 44,
                                iconSizeDp = 25,
                                onClick = onOpenQueue
                            )
                            if (hasQueueItems) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent)
                                )
                            }
                        }
                    }
                }

                // Previous Track / Hold for 0.5x slow scrub
                HoldSpeedTransportButton(
                    icon = Icons.Filled.SkipPrevious,
                    contentDescription = "السابق (اضغط مطولاً للإبطاء)",
                    tint = palette.fgPrimary,
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPreviousTrack()
                    },
                    onHoldStart = {
                        localHoldSpeed = 0.5f
                        onStartHoldSpeed(0.5f)
                    },
                    onHoldEnd = {
                        localHoldSpeed = null
                        onEndHoldSpeed()
                    }
                )

                // Hero Play / Pause Circle (68.dp)
                val playInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePauseResume()
                    },
                    interactionSource = playInteraction,
                    shape = CircleShape,
                    color = palette.playBtnBg,
                    shadowElevation = 10.dp,
                    modifier = Modifier.size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(
                                color = palette.playBtnFg,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(30.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                tint = palette.playBtnFg,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                // Next Track / Hold for 2.0x fast scrub
                HoldSpeedTransportButton(
                    icon = Icons.Filled.SkipNext,
                    contentDescription = "التالي (اضغط مطولاً للتسريع)",
                    tint = palette.fgPrimary,
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNextTrack()
                    },
                    onHoldStart = {
                        localHoldSpeed = 2.0f
                        onStartHoldSpeed(2.0f)
                    },
                    onHoldEnd = {
                        localHoldSpeed = null
                        onEndHoldSpeed()
                    }
                )

                // Far-right slot for 5-button layouts
                when (layout) {
                    MochyTransportLayout.CLASSIC_THREE -> Unit

                    MochyTransportLayout.TEN_SECONDS -> {
                        TransportIconCircle(
                            icon = Icons.Filled.Forward10,
                            contentDescription = "تقديم ١٠ ثوانٍ",
                            tint = palette.fgPrimary,
                            sizeDp = 44,
                            iconSizeDp = 26,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSeekByDeltaMs(10_000L)
                            }
                        )
                    }

                    MochyTransportLayout.QUEUE_REPEAT -> {
                        RepeatModeTransportButton(
                            repeatMode = audioState.repeatMode,
                            palette = palette,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCycleRepeat()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldSpeedTransportButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onTap: () -> Unit,
    onHoldStart: () -> Unit,
    onHoldEnd: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val latestOnTap by rememberUpdatedState(onTap)
    val latestOnHoldStart by rememberUpdatedState(onHoldStart)
    val latestOnHoldEnd by rememberUpdatedState(onHoldEnd)
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1.0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "holdBtnScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    var holdStarted = false
                    try {
                        val beforeHold: Boolean? = withTimeoutOrNull(260L) {
                            waitForUpOrCancellation() != null
                        }
                        when (beforeHold) {
                            true -> latestOnTap()
                            false -> Unit
                            null -> {
                                holdStarted = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestOnHoldStart()
                                waitForUpOrCancellation()
                            }
                        }
                    } finally {
                        pressed = false
                        if (holdStarted) {
                            latestOnHoldEnd()
                        }
                    }
                }
            }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(34.dp)
        )
    }
}

@Composable
private fun TransportIconCircle(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    sizeDp: Int,
    iconSizeDp: Int,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSizeDp.dp)
        )
    }
}

@Composable
private fun RepeatModeTransportButton(
    repeatMode: AudioRepeatMode,
    palette: PlayerChromePalette,
    onClick: () -> Unit
) {
    val active = repeatMode != AudioRepeatMode.OFF
    val icon = when (repeatMode) {
        AudioRepeatMode.INFINITE, AudioRepeatMode.THREE, AudioRepeatMode.FIVE -> Icons.Filled.RepeatOne
        else -> Icons.Filled.Repeat
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = repeatMode.labelAr,
            tint = if (active) palette.accent else palette.fgSecondary,
            modifier = Modifier.size(24.dp)
        )
        if (active) {
            Surface(
                shape = CircleShape,
                color = palette.accent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
            ) {
                Text(
                    text = repeatMode.shortBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.onAccent,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun MochySecondaryControlsStrip(
    transportLayout: MochyTransportLayout,
    track: AudioTrackItem,
    audioState: AudioPlaybackState,
    shuffleEnabled: Boolean,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    dspActive: Boolean,
    sleepTimerRemainingFlow: StateFlow<Int>,
    palette: PlayerChromePalette,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenSpeedPitch: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onDownloadTrack: () -> Unit,
    onOpenAudioLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speedModified = abs(audioState.playbackSpeed - 1.0f) > 0.01f || abs(audioState.pitchSemitones) > 0.05f

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Shuffle
        SecondaryIconPill(
            icon = Icons.Filled.Shuffle,
            contentDescription = "تشغيل عشوائي",
            active = shuffleEnabled,
            palette = palette,
            onClick = onToggleShuffle
        )

        // Repeat (shown here when not already in Transport Row)
        if (transportLayout != MochyTransportLayout.QUEUE_REPEAT) {
            RepeatModeTransportButton(
                repeatMode = audioState.repeatMode,
                palette = palette,
                onClick = onCycleRepeat
            )
        }

        // Speed & Pitch pill
        Surface(
            onClick = onOpenSpeedPitch,
            shape = CircleShape,
            color = if (speedModified) palette.accent.copy(alpha = 0.22f) else palette.pillFill,
            modifier = Modifier.border(
                width = 0.8.dp,
                color = if (speedModified) palette.accent.copy(alpha = 0.65f) else palette.glassBorder,
                shape = CircleShape
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Speed,
                    contentDescription = "السرعة والنبرة",
                    tint = if (speedModified) palette.accent else palette.fgPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${toArabicDigits(formatSpeedCompact(audioState.playbackSpeed))}×",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (speedModified) palette.accent else palette.fgPrimary
                )
            }
        }

        // Isolated Live Sleep Timer Badge Pill
        IsolatedSleepTimerChip(
            sleepTimerRemainingFlow = sleepTimerRemainingFlow,
            sleepAtEndOfTrack = audioState.sleepAtEndOfTrack,
            palette = palette,
            onClick = onOpenSleepTimer
        )

        // Download / Offline Save button (hidden for local & live streams)
        if (!track.isLocal && !track.isLiveStream) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isDownloaded) palette.accent.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable(enabled = downloadProgress == null, onClick = onDownloadTrack)
            ) {
                if (downloadProgress != null) {
                    CircularProgressIndicator(
                        progress = { downloadProgress.coerceIn(0f, 1f) },
                        color = palette.accent,
                        trackColor = palette.seekInactive,
                        strokeWidth = 2.4.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (isDownloaded) Icons.Filled.CloudDone else Icons.Filled.CloudDownload,
                        contentDescription = if (isDownloaded) "محفوظ محلياً" else "حفظ بدون إنترنت",
                        tint = if (isDownloaded) palette.accent else palette.fgSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Audio Lab EQ quick shortcut
        SecondaryIconPill(
            icon = Icons.Filled.GraphicEq,
            contentDescription = "مختبر الصوت والمعادل",
            active = dspActive,
            palette = palette,
            onClick = onOpenAudioLab
        )
    }
}

@Composable
private fun SecondaryIconPill(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    palette: PlayerChromePalette,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (active) palette.accent.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) palette.accent else palette.fgSecondary,
            modifier = Modifier.size(20.dp)
        )
        if (active) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
            )
        }
    }
}

@Composable
private fun IsolatedSleepTimerChip(
    sleepTimerRemainingFlow: StateFlow<Int>,
    sleepAtEndOfTrack: Boolean,
    palette: PlayerChromePalette,
    onClick: () -> Unit
) {
    val remainingSec by sleepTimerRemainingFlow.collectAsStateWithLifecycle()
    val active = remainingSec > 0 || sleepAtEndOfTrack

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) palette.accent.copy(alpha = 0.22f) else palette.pillFill,
        modifier = Modifier.border(
            width = 0.8.dp,
            color = if (active) palette.accent.copy(alpha = 0.65f) else palette.glassBorder,
            shape = CircleShape
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (active) 10.dp else 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Bedtime,
                contentDescription = "مؤقت النوم",
                tint = if (active) palette.accent else palette.fgSecondary,
                modifier = Modifier.size(15.dp)
            )
            if (remainingSec > 0) {
                Text(
                    text = formatMochyTimeAr(remainingSec * 1_000L),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.accent,
                    maxLines = 1
                )
            } else if (sleepAtEndOfTrack) {
                Text(
                    text = "نهاية",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.accent,
                    maxLines = 1
                )
            }
        }
    }
}

// =========================================================================
// 7. Dual Bottom Bar Modes: Mochy Stacked Peeking Cards vs Volume + Pills
// =========================================================================

@Composable
private fun MochyBottomCardStack(
    frontCard: BottomStackCard,
    lyricsResult: MochyLyricsEngine.LyricsResult?,
    lyricsLoading: Boolean,
    timelineFlow: StateFlow<AudioTimelineState>,
    nextTrack: AudioTrackItem?,
    queueCount: Int,
    palette: PlayerChromePalette,
    onFlipCard: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = remember { RoundedCornerShape(22.dp) }
    val backLabel = if (frontCard == BottomStackCard.LYRICS) {
        nextTrack?.let { "التالي: ${it.titleAr}" } ?: "قائمة التشغيل (${toArabicDigits(queueCount)})"
    } else {
        "النص والكلمات المتزامنة"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Back peeking card (peeks 8.dp above front card at 0.94f width scale)
        Surface(
            onClick = onFlipCard,
            shape = cardShape,
            color = palette.glassFill.copy(alpha = if (palette.isLightSurface) 0.72f else 0.09f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(64.dp)
                .graphicsLayer {
                    scaleX = 0.94f
                    scaleY = 0.95f
                    alpha = 0.74f
                }
                .border(0.8.dp, palette.glassBorder, cardShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = backLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontSize = 10.sp
                    ),
                    color = palette.fgSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Front interactive frosted glass card
        Surface(
            onClick = {
                if (frontCard == BottomStackCard.LYRICS) onOpenLyrics() else onOpenQueue()
            },
            shape = cardShape,
            color = palette.glassFill,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(66.dp)
                .border(1.dp, palette.glassBorder, cardShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (frontCard == BottomStackCard.LYRICS) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lyrics,
                            contentDescription = "النص والكلمات المتزامنة",
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "النص والكلمات المتزامنة",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = palette.accent,
                            maxLines = 1
                        )
                        LivePeekingLyricLine(
                            lines = lyricsResult?.lines.orEmpty(),
                            isTimeSynced = lyricsResult?.isTimeSynced == true,
                            isLoading = lyricsLoading,
                            timelineFlow = timelineFlow,
                            textColor = palette.fgPrimary,
                            mutedColor = palette.fgSecondary
                        )
                    }
                } else {
                    // Queue card
                    if (nextTrack != null) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(0.8.dp, palette.glassBorder, RoundedCornerShape(10.dp))
                        ) {
                            MochyArtworkImage(
                                track = nextTrack,
                                contentDescription = nextTrack.titleAr,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "قائمة التشغيل",
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (nextTrack != null) "التالي في القائمة" else "قائمة التشغيل",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = palette.accent,
                            maxLines = 1
                        )
                        Text(
                            text = nextTrack?.let { "${it.titleAr} • ${it.artistAr}" }
                                ?: "${toArabicDigits(queueCount)} مقطع في القائمة",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = palette.fgPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Quick Flip Swap Button
                Surface(
                    onClick = onFlipCard,
                    shape = CircleShape,
                    color = palette.pillFill,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.SwapVert,
                            contentDescription = "تبديل البطاقة",
                            tint = palette.fgPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LivePeekingLyricLine(
    lines: List<SyncedTextLine>,
    isTimeSynced: Boolean,
    isLoading: Boolean,
    timelineFlow: StateFlow<AudioTimelineState>,
    textColor: Color,
    mutedColor: Color
) {
    if (isLoading) {
        Text(
            text = "جاري البحث عن النص المتزامن…",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
            color = mutedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        return
    }
    if (lines.isEmpty()) {
        Text(
            text = "اضغط لعرض النص أو تفاصيل التلاوة",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
            color = mutedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        return
    }

    val timeline by timelineFlow.collectAsStateWithLifecycle()
    val activeIdx = findActiveLyricIndex(
        lines = lines,
        isTimeSynced = isTimeSynced,
        positionMs = timeline.positionMs + 300L,
        durationMs = timeline.durationMs,
        progressFraction = timeline.progressFraction
    )
    val activeText = lines.getOrNull(activeIdx)?.textAr ?: lines.first().textAr

    Text(
        text = activeText,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = AmiriFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        ),
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun MochyVolumeAndActionPillsBar(
    palette: PlayerChromePalette,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenAudioLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val maxVolume = remember(audioManager) {
        (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
    }
    var volumeFraction by remember {
        val current = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (maxVolume / 2)
        mutableFloatStateOf((current.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f))
    }
    var isAdjustingVolume by remember { mutableStateOf(false) }

    LaunchedEffect(audioManager, maxVolume) {
        while (isActive) {
            if (!isAdjustingVolume && audioManager != null) {
                val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                volumeFraction = (cur.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
            }
            delay(700L)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Media volume slider (LTR so sliding right always raises volume)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeDown,
                    contentDescription = "خفض الصوت",
                    tint = palette.fgSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Slider(
                    value = volumeFraction,
                    onValueChange = { next ->
                        isAdjustingVolume = true
                        volumeFraction = next
                        val targetVol = (next * maxVolume).roundToInt().coerceIn(0, maxVolume)
                        runCatching {
                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                        }
                    },
                    onValueChangeFinished = { isAdjustingVolume = false },
                    colors = SliderDefaults.colors(
                        thumbColor = palette.fgPrimary,
                        activeTrackColor = palette.fgPrimary,
                        inactiveTrackColor = palette.seekInactive
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(26.dp)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "رفع الصوت",
                    tint = palette.fgSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Bottom 4 frosted action pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BottomActionPill(
                label = "الكلمات",
                icon = Icons.Filled.Lyrics,
                palette = palette,
                onClick = onOpenLyrics,
                modifier = Modifier.weight(1f)
            )
            BottomActionPill(
                label = "القائمة",
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                palette = palette,
                onClick = onOpenQueue,
                modifier = Modifier.weight(1f)
            )
            BottomActionPill(
                label = "النوم",
                icon = Icons.Filled.Bedtime,
                palette = palette,
                onClick = onOpenSleepTimer,
                modifier = Modifier.weight(1f)
            )
            BottomActionPill(
                label = "المعادل",
                icon = Icons.Filled.Tune,
                palette = palette,
                onClick = onOpenAudioLab,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomActionPill(
    label: String,
    icon: ImageVector,
    palette: PlayerChromePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.glassFill,
        modifier = modifier.border(0.8.dp, palette.glassBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.fgPrimary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.fgPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =========================================================================
// 8. Full-Screen Mochy Lyrics Page (Auto-Scroll + Word Highlight + Offset)
// =========================================================================

@Composable
private fun MochyFullLyricsPage(
    track: AudioTrackItem,
    audioState: AudioPlaybackState,
    lyricsResult: MochyLyricsEngine.LyricsResult?,
    lyricsLoading: Boolean,
    offsetMs: Long,
    timelineFlow: StateFlow<AudioTimelineState>,
    palette: PlayerChromePalette,
    onAdjustOffsetMs: (Long) -> Unit,
    onResetOffsetMs: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onTogglePauseResume: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onClose: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val isUserDragging by listState.interactionSource.collectIsDraggedAsState()
    var manualScrollPauseUntilMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isUserDragging) {
        if (isUserDragging) {
            manualScrollPauseUntilMs = System.currentTimeMillis() + 3_500L
        }
    }

    val lines = lyricsResult?.lines.orEmpty()
    val isTimeSynced = lyricsResult?.isTimeSynced == true
    val effectiveMs = (timeline.positionMs + 300L + offsetMs).coerceAtLeast(0L)

    val activeIndex = remember(lines, isTimeSynced, effectiveMs, timeline.durationMs, timeline.progressFraction) {
        findActiveLyricIndex(
            lines = lines,
            isTimeSynced = isTimeSynced,
            positionMs = effectiveMs,
            durationMs = timeline.durationMs,
            progressFraction = if (timeline.durationMs > 0L) {
                (effectiveMs.toFloat() / timeline.durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                timeline.progressFraction
            }
        )
    }

    LaunchedEffect(activeIndex, lines.size) {
        if (lines.isEmpty() || activeIndex < 0) return@LaunchedEffect
        if (System.currentTimeMillis() < manualScrollPauseUntilMs) return@LaunchedEffect
        val target = (activeIndex - 1).coerceAtLeast(0)
        runCatching {
            listState.animateScrollToItem(index = target)
        }
    }

    val overlayScrim = if (palette.isLightSurface) {
        MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
    } else {
        Color.Black.copy(alpha = 0.56f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayScrim)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Compact Track Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(0.8.dp, palette.glassBorder, RoundedCornerShape(14.dp))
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
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.fgPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artistAr,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
                    color = palette.fgSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onClose,
                shape = CircleShape,
                color = palette.pillFill,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "إغلاق الكلمات",
                        tint = palette.fgPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Provider Badge + Live Timing Offset Controls (-0.5s / 0 / +0.5s)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = palette.pillFill,
                modifier = Modifier.border(0.7.dp, palette.glassBorder, CircleShape)
            ) {
                Text(
                    text = lyricsResult?.providerAr ?: "جاري البحث…",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.fgSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OffsetChip(label = "-٠.٥ث", palette = palette, onClick = { onAdjustOffsetMs(-500L) })
                val offsetSecText = if (offsetMs == 0L) {
                    "٠ث"
                } else {
                    val sign = if (offsetMs > 0L) "+" else "-"
                    val secVal = abs(offsetMs) / 1000f
                    "$sign${toArabicDigits(String.format(Locale.US, "%.1f", secVal))}ث"
                }
                OffsetChip(
                    label = offsetSecText,
                    palette = palette,
                    highlighted = offsetMs != 0L,
                    onClick = onResetOffsetMs
                )
                OffsetChip(label = "+٠.٥ث", palette = palette, onClick = { onAdjustOffsetMs(500L) })
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Main Synced Lyrics Feed
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when {
                lyricsLoading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = palette.accent)
                        Text(
                            text = "جاري جلب النص المتزامن…",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CairoFontFamily),
                            color = palette.fgSecondary
                        )
                    }
                }

                lines.isEmpty() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lyrics,
                            contentDescription = null,
                            tint = palette.fgSecondary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "لا تتوفر كلمات متزامنة لهذا المقطع حالياً",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = CairoFontFamily),
                            color = palette.fgPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "تعمل التلاوات القرآنية والقصائد المسجلة تلقائياً مع النص المتزامن.",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
                            color = palette.fgSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(lines, key = { idx, line -> "${idx}_${line.timeMs ?: line.fraction}" }) { idx, line ->
                            val isActive = idx == activeIndex
                            val isPast = idx < activeIndex
                            val lineScale by animateFloatAsState(
                                targetValue = when {
                                    isActive -> 1.05f
                                    isPast -> 0.94f
                                    else -> 0.97f
                                },
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
                                label = "lyricScale$idx"
                            )
                            val lineAlpha by animateFloatAsState(
                                targetValue = when {
                                    isActive -> 1.0f
                                    isPast -> 0.28f
                                    else -> 0.52f
                                },
                                animationSpec = tween(260),
                                label = "lyricAlpha$idx"
                            )

                            val canSeek = !track.isLiveStream && (line.timeMs != null || timeline.durationMs > 0L)

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = lineScale
                                        scaleY = lineScale
                                        alpha = lineAlpha
                                    }
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isActive) palette.accent.copy(alpha = 0.14f) else Color.Transparent)
                                    .clickable(enabled = canSeek) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val targetMs = line.timeMs ?: (line.fraction * timeline.durationMs).toLong()
                                        onSeekTo(targetMs.coerceAtLeast(0L))
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isActive && line.words.isNotEmpty()) {
                                    val karaokeAnnotated = buildAnnotatedString {
                                        line.words.forEachIndexed { wIdx, word ->
                                            if (wIdx > 0) append(' ')
                                            val sung = effectiveMs >= word.startMs
                                            val currentWord = effectiveMs in word.startMs..word.endMs
                                            val spanColor = when {
                                                currentWord -> palette.accent
                                                sung -> palette.fgPrimary
                                                else -> palette.fgPrimary.copy(alpha = 0.45f)
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    color = spanColor,
                                                    fontWeight = if (sung) FontWeight.Bold else FontWeight.Normal
                                                )
                                            ) {
                                                append(word.text)
                                            }
                                        }
                                    }
                                    Text(
                                        text = karaokeAnnotated,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = if (line.isBackgroundVocal) 19.sp else 24.sp,
                                            lineHeight = 40.sp,
                                            fontStyle = if (line.isBackgroundVocal) FontStyle.Italic else FontStyle.Normal
                                        ),
                                        textAlign = TextAlign.Start
                                    )
                                } else {
                                    Text(
                                        text = line.textAr,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = when {
                                                line.isBackgroundVocal -> 16.sp
                                                isActive -> 24.sp
                                                else -> 19.sp
                                            },
                                            lineHeight = if (isActive) 40.sp else 34.sp,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                            fontStyle = if (line.isBackgroundVocal) FontStyle.Italic else FontStyle.Normal
                                        ),
                                        color = if (isActive) palette.fgPrimary else palette.fgPrimary.copy(alpha = 0.92f),
                                        textAlign = TextAlign.Start
                                    )
                                }

                                if (!line.noteAr.isNullOrBlank()) {
                                    Text(
                                        text = line.noteAr,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                                        color = if (isActive) palette.accent else palette.fgSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compact Mini Transport Footer inside Lyrics Page
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPreviousTrack) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "السابق",
                        tint = palette.fgPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Surface(
                    onClick = onTogglePauseResume,
                    shape = CircleShape,
                    color = palette.playBtnBg,
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                            tint = palette.playBtnFg,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                IconButton(onClick = onNextTrack) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "التالي",
                        tint = palette.fgPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OffsetChip(
    label: String,
    palette: PlayerChromePalette,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) palette.accent.copy(alpha = 0.24f) else palette.pillFill,
        modifier = Modifier.border(
            width = 0.7.dp,
            color = if (highlighted) palette.accent else palette.glassBorder,
            shape = CircleShape
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = if (highlighted) palette.accent else palette.fgPrimary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

private fun findActiveLyricIndex(
    lines: List<SyncedTextLine>,
    isTimeSynced: Boolean,
    positionMs: Long,
    durationMs: Long,
    progressFraction: Float
): Int {
    if (lines.isEmpty()) return -1
    if (isTimeSynced) {
        var active = 0
        for (i in lines.indices) {
            val t = lines[i].timeMs ?: continue
            if (t <= positionMs) active = i else break
        }
        return active
    }
    val frac = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        progressFraction
    }
    val idx = lines.indexOfLast { frac >= it.fraction - 0.015f }
    return idx.coerceAtLeast(0)
}

// =========================================================================
// 9. Full-Screen Structured Mochy Queue Page
// =========================================================================

@Composable
private fun MochyFullQueuePage(
    currentTrack: AudioTrackItem,
    audioState: AudioPlaybackState,
    queue: AudioQueueState,
    palette: PlayerChromePalette,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onStartRadio: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onClearQueueHistory: () -> Unit,
    onClose: () -> Unit
) {
    val overlayScrim = if (palette.isLightSurface) {
        MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
    } else {
        Color.Black.copy(alpha = 0.56f)
    }

    val currentIdx = queue.currentIndex
    val autoplayStart = if (queue.autoplayStartIndex > currentIdx) queue.autoplayStartIndex else Int.MAX_VALUE

    val manualUpcoming = remember(queue.tracks, currentIdx, queue.manualQueueIds) {
        queue.tracks.mapIndexedNotNull { idx, item ->
            if (idx > currentIdx && item.id in queue.manualQueueIds) idx to item else null
        }
    }
    val regularUpcoming = remember(queue.tracks, currentIdx, queue.manualQueueIds, autoplayStart) {
        queue.tracks.mapIndexedNotNull { idx, item ->
            if (idx > currentIdx && item.id !in queue.manualQueueIds && idx < autoplayStart) idx to item else null
        }
    }
    val radioUpcoming = remember(queue.tracks, currentIdx, queue.manualQueueIds, autoplayStart) {
        queue.tracks.mapIndexedNotNull { idx, item ->
            if (idx > currentIdx && idx >= autoplayStart && item.id !in queue.manualQueueIds) idx to item else null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayScrim)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(0.8.dp, palette.glassBorder, RoundedCornerShape(14.dp))
            ) {
                MochyArtworkImage(
                    track = currentTrack,
                    contentDescription = currentTrack.titleAr,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "قائمة التشغيل",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.fgPrimary
                )
                Text(
                    text = "${toArabicDigits(queue.tracks.size)} مقطع • ${currentTrack.titleAr}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
                    color = palette.fgSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onClose,
                shape = CircleShape,
                color = palette.pillFill,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "إغلاق القائمة",
                        tint = palette.fgPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Queue Controls Strip (Shuffle, Repeat, Start Similar Radio)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QueueActionPill(
                label = "عشوائي",
                icon = Icons.Filled.Shuffle,
                active = queue.shuffleEnabled,
                palette = palette,
                onClick = onToggleShuffle
            )
            QueueActionPill(
                label = audioState.repeatMode.shortBadge,
                icon = Icons.Filled.Repeat,
                active = audioState.repeatMode != AudioRepeatMode.OFF,
                palette = palette,
                onClick = onCycleRepeat
            )
            Spacer(modifier = Modifier.weight(1f))
            QueueActionPill(
                label = "راديو مشابه",
                icon = Icons.Filled.Radio,
                active = radioUpcoming.isNotEmpty(),
                palette = palette,
                onClick = onStartRadio
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            // 1. History Section
            if (queue.historyTracks.isNotEmpty()) {
                item(key = "sec_history") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "السجل السابق (${toArabicDigits(queue.historyTracks.size)})",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.fgSecondary
                        )
                        Surface(
                            onClick = onClearQueueHistory,
                            shape = CircleShape,
                            color = palette.pillFill
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "مسح السجل",
                                    tint = palette.fgSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "مسح",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                                    color = palette.fgSecondary
                                )
                            }
                        }
                    }
                }

                itemsIndexed(
                    items = queue.historyTracks.takeLast(5),
                    key = { idx, item -> "hist_${idx}_${item.id}" }
                ) { _, histTrack ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.glassFill.copy(alpha = if (palette.isLightSurface) 0.55f else 0.06f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .graphicsLayer { alpha = 0.72f }
                        ) {
                            MochyArtworkImage(
                                track = histTrack,
                                contentDescription = histTrack.titleAr,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = histTrack.titleAr,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CairoFontFamily),
                                color = palette.fgSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = histTrack.artistAr,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                                color = palette.fgSecondary.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. Now Playing Slab
            item(key = "sec_now_playing") {
                QueueSectionTitle("يعمل الآن", palette)
            }
            item(key = "now_playing_card") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.accent.copy(alpha = 0.18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            MochyArtworkImage(
                                track = currentTrack,
                                contentDescription = currentTrack.titleAr,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentTrack.titleAr,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.fgPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentTrack.artistAr,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                                color = palette.fgSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        FluidWaveformBars(
                            isPlaying = audioState.isPlaying,
                            barColor = palette.accent
                        )
                    }
                }
            }

            // 3. Manual Up-Next Queue Section
            if (manualUpcoming.isNotEmpty()) {
                item(key = "sec_manual") {
                    QueueSectionTitle("التالي يدوياً (${toArabicDigits(manualUpcoming.size)})", palette)
                }
                itemsIndexed(
                    items = manualUpcoming,
                    key = { _, pair -> "manual_${pair.first}_${pair.second.id}" }
                ) { _, (queueIdx, item) ->
                    QueueTrackRow(
                        track = item,
                        queueIndex = queueIdx,
                        canMoveUp = queueIdx > currentIdx + 1,
                        canMoveDown = queueIdx < queue.tracks.lastIndex,
                        palette = palette,
                        onPlay = { onPlayQueueIndex(queueIdx) },
                        onMoveUp = { onMoveQueueItem(queueIdx, queueIdx - 1) },
                        onMoveDown = { onMoveQueueItem(queueIdx, queueIdx + 1) },
                        onRemove = { onRemoveFromQueue(queueIdx) }
                    )
                }
            }

            // 4. Continuing Queue Section
            if (regularUpcoming.isNotEmpty()) {
                item(key = "sec_regular") {
                    QueueSectionTitle("متابعة القائمة (${toArabicDigits(regularUpcoming.size)})", palette)
                }
                itemsIndexed(
                    items = regularUpcoming,
                    key = { _, pair -> "reg_${pair.first}_${pair.second.id}" }
                ) { _, (queueIdx, item) ->
                    QueueTrackRow(
                        track = item,
                        queueIndex = queueIdx,
                        canMoveUp = queueIdx > currentIdx + 1,
                        canMoveDown = queueIdx < queue.tracks.lastIndex,
                        palette = palette,
                        onPlay = { onPlayQueueIndex(queueIdx) },
                        onMoveUp = { onMoveQueueItem(queueIdx, queueIdx - 1) },
                        onMoveDown = { onMoveQueueItem(queueIdx, queueIdx + 1) },
                        onRemove = { onRemoveFromQueue(queueIdx) }
                    )
                }
            }

            // 5. Autoplay Radio Section
            if (radioUpcoming.isNotEmpty()) {
                item(key = "sec_radio") {
                    QueueSectionTitle("التشغيل التلقائي (راديو • ${toArabicDigits(radioUpcoming.size)})", palette)
                }
                itemsIndexed(
                    items = radioUpcoming,
                    key = { _, pair -> "radio_${pair.first}_${pair.second.id}" }
                ) { _, (queueIdx, item) ->
                    QueueTrackRow(
                        track = item,
                        queueIndex = queueIdx,
                        canMoveUp = queueIdx > currentIdx + 1,
                        canMoveDown = queueIdx < queue.tracks.lastIndex,
                        palette = palette,
                        onPlay = { onPlayQueueIndex(queueIdx) },
                        onMoveUp = { onMoveQueueItem(queueIdx, queueIdx - 1) },
                        onMoveDown = { onMoveQueueItem(queueIdx, queueIdx + 1) },
                        onRemove = { onRemoveFromQueue(queueIdx) }
                    )
                }
            }

            if (manualUpcoming.isEmpty() && regularUpcoming.isEmpty() && radioUpcoming.isEmpty()) {
                item(key = "empty_upcoming") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.glassFill,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "لا توجد مقاطع قادمة في القائمة",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CairoFontFamily),
                                color = palette.fgSecondary
                            )
                            Surface(
                                onClick = onStartRadio,
                                shape = CircleShape,
                                color = palette.accent
                            ) {
                                Text(
                                    text = "بدء راديو مشابه تلقائياً",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.onAccent,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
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
private fun QueueSectionTitle(title: String, palette: PlayerChromePalette) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold
        ),
        color = palette.accent,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun QueueActionPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    palette: PlayerChromePalette,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) palette.accent.copy(alpha = 0.22f) else palette.pillFill,
        modifier = Modifier.border(
            width = 0.8.dp,
            color = if (active) palette.accent else palette.glassBorder,
            shape = CircleShape
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) palette.accent else palette.fgPrimary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (active) palette.accent else palette.fgPrimary
            )
        }
    }
}

@Composable
private fun QueueTrackRow(
    track: AudioTrackItem,
    queueIndex: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    palette: PlayerChromePalette,
    onPlay: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        onClick = onPlay,
        shape = RoundedCornerShape(16.dp),
        color = palette.glassFill,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.7.dp, palette.glassBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = toArabicDigits(queueIndex + 1),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                color = palette.fgSecondary,
                modifier = Modifier.width(20.dp),
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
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
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.fgPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artistAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                    color = palette.fgSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Reorder Up / Down & Remove buttons
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "تحريك للأعلى",
                    tint = if (canMoveUp) palette.fgPrimary else palette.fgSecondary.copy(alpha = 0.25f),
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "تحريك للأسفل",
                    tint = if (canMoveDown) palette.fgPrimary else palette.fgSecondary.copy(alpha = 0.25f),
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "إزالة من القائمة",
                    tint = palette.fgSecondary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

// =========================================================================
// 10. Mochy Utility Modal Bottom Sheets
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MochyQuickActionMenuSheet(
    track: AudioTrackItem,
    isDownloaded: Boolean,
    onDismiss: () -> Unit,
    onStartRadio: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDownloadTrack: () -> Unit,
    onOpenAudioLab: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenSpeedPitch: () -> Unit,
    onOpenPlayerStudio: () -> Unit,
    onOpenStreamInfo: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    MochyArtworkImage(track = track, contentDescription = track.titleAr, modifier = Modifier.fillMaxSize())
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.titleAr,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artistAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            QuickMenuSheetRow(Icons.Filled.Radio, "بدء راديو مشابه", "تشغيل مقاطع وتلاوات متقاربة تلقائياً", onStartRadio)
            QuickMenuSheetRow(Icons.AutoMirrored.Filled.PlaylistAdd, "إضافة لقائمة تشغيل", "حفظ المقطع في قوائمك الخاصة", onAddToPlaylist)
            if (!track.isLocal && !track.isLiveStream) {
                QuickMenuSheetRow(
                    icon = if (isDownloaded) Icons.Filled.CloudDone else Icons.Filled.CloudDownload,
                    title = if (isDownloaded) "محفوظ بدون إنترنت ✓" else "حفظ بدون إنترنت",
                    subtitle = if (isDownloaded) "متاح للاستماع الفوري بدون اتصال" else "تنزيل المقطع للاستماع دون اتصال",
                    onClick = onDownloadTrack
                )
            }
            QuickMenuSheetRow(Icons.Filled.GraphicEq, "مختبر الصوت والمعادل", "معادل ٥ نطاقات، صدى الحرم، صوت محيطي 8D", onOpenAudioLab)
            QuickMenuSheetRow(Icons.Filled.Bedtime, "مؤقت النوم", "إيقاف تلقائي بعد مدة أو نهاية المقطع", onOpenSleepTimer)
            QuickMenuSheetRow(Icons.Filled.Speed, "السرعة والنبرة", "تعديل سرعة التلاوة ودرجة الصوت و Slowed+Reverb", onOpenSpeedPitch)
            QuickMenuSheetRow(Icons.Filled.Palette, "تخصيص مظهر المشغّل", "الغلاف، الخلفية السائلة، شريط التقدم، الأزرار", onOpenPlayerStudio)
            QuickMenuSheetRow(Icons.Filled.Info, "معلومات البث ومسار الصوت", "الترميز، معدل البت، وسلسلة معالجة DSP", onOpenStreamInfo)
        }
    }
}

@Composable
private fun QuickMenuSheetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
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
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MochyStreamInfoSheet(
    track: AudioTrackItem,
    audioState: AudioPlaybackState,
    fxState: AudioFxState,
    isDownloaded: Boolean,
    onDismiss: () -> Unit,
    onOpenAudioLab: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sourceLabel = when {
        track.isLiveStream -> "بث إذاعي مباشر"
        track.isLocal -> "ملف صوتي محلي من الجهاز"
        track.isOnlineYouTube -> "بث سحابي (بحث شامل)"
        isDownloaded -> "مكتبة رقيم (محفوظ محلياً بدون إنترنت)"
        else -> "مكتبة رقيم السحابية"
    }
    val codecText = (audioState.codecBadge ?: track.codecBadge ?: "AAC / MP3").uppercase(Locale.US)
    val bitrateVal = audioState.bitrateKbps ?: track.bitrateKbps
    val bitrateText = if (bitrateVal != null && bitrateVal > 0) "${toArabicDigits(bitrateVal)} كيلوبت/ث" else "تكيّفي تلقائي"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "معلومات البث ومسار المعالجة الصوتية",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StreamMetaRow("المصدر", sourceLabel)
                    StreamMetaRow("الترميز", codecText)
                    StreamMetaRow("معدل البت", bitrateText)
                    StreamMetaRow(
                        "السرعة والنبرة",
                        "${toArabicDigits(formatSpeedCompact(audioState.playbackSpeed))}× • ${toArabicDigits(audioState.pitchSemitones.roundToInt())} نصف نغمة"
                    )
                }
            }

            Text(
                text = "سلسلة معالجة Mochy DSP (64-bit Float)",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )

            val dspStages = listOf(
                Triple("المعادل (Parametric EQ)", fxState.preset.labelAr, fxState.dspActive),
                Triple(
                    "الصدى (Freeverb)",
                    if (fxState.reverbPreset != MochyReverbPreset.OFF) fxState.reverbPreset.labelAr else "متوقف",
                    fxState.reverbPreset != MochyReverbPreset.OFF || fxState.reverbEnabled
                ),
                Triple(
                    "المسرح الصوتي (Spatial)",
                    if (fxState.spatialEnabled) fxState.spatialMode.labelAr else "متوقف",
                    fxState.spatialEnabled
                ),
                Triple("الصوت المحيطي 8D", if (fxState.eightDEnabled) "نشط" else "متوقف", fxState.eightDEnabled),
                Triple(
                    "تعزيز الجهارة (Loudness)",
                    if (fxState.loudnessEnabled) "+${toArabicDigits(fxState.loudnessBoostDb.roundToInt())} dB" else "متوقف",
                    fxState.loudnessEnabled
                ),
                Triple("حماية الذروة (Peak Limiter)", "5ms Lookahead نشط", fxState.dspActive)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                dspStages.forEach { (stageName, status, active) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stageName,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = onOpenAudioLab,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "فتح مختبر الصوت الكامل",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 13.dp)
                )
            }
        }
    }
}

@Composable
private fun StreamMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MochySleepTimerSheet(
    audioState: AudioPlaybackState,
    sleepTimerRemainingFlow: StateFlow<Int>,
    onDismiss: () -> Unit,
    onSetSleepTimerMinutes: (Int) -> Unit,
    onSetSleepTimerSeconds: (Int) -> Unit,
    onSetSleepAtEndOfTrack: (Boolean) -> Unit,
    onTogglePauseSleepTimer: () -> Unit,
    onAdjustSleepTimerMinutes: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val remainingSec by sleepTimerRemainingFlow.collectAsStateWithLifecycle()
    var customMinutes by remember { mutableIntStateOf(20) }

    val running = remainingSec > 0 && !audioState.sleepTimerPaused
    val pulse = rememberInfiniteTransition(label = "sleepColonPulse")
    val colonAlpha by pulse.animateFloat(
        initialValue = if (running) 0.25f else 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sleepColonAlpha"
    )

    val displayMin = remainingSec / 60
    val displaySec = remainingSec % 60
    val totalSec = audioState.sleepTimerTotalSec.coerceAtLeast(remainingSec).coerceAtLeast(1)
    val progress = if (remainingSec > 0) (remainingSec.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f) else 0f

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "مؤقت النوم الذكي",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            )

            // Giant Tabular Countdown (LTR numerals with pulsing colon)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = toArabicDigits(String.format(Locale.US, "%02d", displayMin)),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (remainingSec > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = ":",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (remainingSec > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .graphicsLayer { alpha = if (running) colonAlpha else 1f }
                    )
                    Text(
                        text = toArabicDigits(String.format(Locale.US, "%02d", displaySec)),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (remainingSec > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (remainingSec > 0) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )

                // Active live controls: -1 min | Pause/Resume | +1 min
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { onAdjustSleepTimerMinutes(-1) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "-١ د",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = onTogglePauseSleepTimer,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1.4f)
                    ) {
                        Text(
                            text = if (audioState.sleepTimerPaused) "استئناف" else "إيقاف مؤقت",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = { onAdjustSleepTimerMinutes(1) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "+١ د",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            // 8 Preset Chips (2 rows of 4)
            val presetRows = remember { listOf(listOf(1, 5, 10, 15), listOf(25, 30, 45, 60)) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presetRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { mins ->
                            val selected = audioState.sleepTimerMinutes == mins && remainingSec > 0
                            Surface(
                                onClick = { onSetSleepTimerMinutes(mins) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${toArabicDigits(mins)} د",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Custom minutes stepper
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "مدة مخصصة",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { customMinutes = (customMinutes - 5).coerceAtLeast(1) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص")
                        }
                        Text(
                            text = "${toArabicDigits(customMinutes)} دقيقة",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(
                            onClick = { customMinutes = (customMinutes + 5).coerceAtMost(180) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "زيادة")
                        }
                        Surface(
                            onClick = { onSetSleepTimerSeconds(customMinutes * 60) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "تفعيل",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Stop at end of current track switch
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الإيقاف بعد نهاية المقطع الحالي",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = audioState.sleepAtEndOfTrack,
                        onCheckedChange = onSetSleepAtEndOfTrack
                    )
                }
            }

            if (remainingSec > 0 || audioState.sleepAtEndOfTrack) {
                Surface(
                    onClick = {
                        onSetSleepTimerMinutes(0)
                        onSetSleepAtEndOfTrack(false)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "إلغاء المؤقت",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MochySpeedPitchSheet(
    track: AudioTrackItem,
    audioState: AudioPlaybackState,
    hasSavedTrackTuning: Boolean,
    onDismiss: () -> Unit,
    onPlaybackSpeedChange: (Float) -> Unit,
    onPitchSemitonesChange: (Float) -> Unit,
    onPreservePitchToggle: (Boolean) -> Unit,
    onApplySlowedReverbPreset: () -> Unit,
    onSaveTrackTuning: (String, TrackPlaybackTuning?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var onlyThisTrack by remember(track.id, hasSavedTrackTuning) { mutableStateOf(hasSavedTrackTuning) }

    fun syncPerTrack(speed: Float = audioState.playbackSpeed, pitch: Float = audioState.pitchSemitones, preserve: Boolean = audioState.preservePitch) {
        if (onlyThisTrack) {
            onSaveTrackTuning(track.id, TrackPlaybackTuning(speed, pitch, preserve))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "السرعة والنبرة الصوتية",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
                Surface(
                    onClick = {
                        onPlaybackSpeedChange(1.0f)
                        onPitchSemitonesChange(0f)
                        onPreservePitchToggle(true)
                        if (onlyThisTrack) onSaveTrackTuning(track.id, null)
                        onlyThisTrack = false
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "إعادة ضبط", modifier = Modifier.size(14.dp))
                        Text("إعادة ضبط", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Speed Control (0.25x..2.0x)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("سرعة التشغيل", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = "${toArabicDigits(formatSpeedCompact(audioState.playbackSpeed))}×",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val next = ((audioState.playbackSpeed - 0.05f) * 20f).roundToInt() / 20f
                                    val clamped = next.coerceIn(0.25f, 2.0f)
                                    onPlaybackSpeedChange(clamped)
                                    syncPerTrack(speed = clamped)
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "إبطاء ٠.٠٥")
                            }
                            Slider(
                                value = audioState.playbackSpeed.coerceIn(0.25f, 2.0f),
                                onValueChange = { raw ->
                                    val snapped = (raw * 20f).roundToInt() / 20f
                                    onPlaybackSpeedChange(snapped)
                                    syncPerTrack(speed = snapped)
                                },
                                valueRange = 0.25f..2.0f,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    val next = ((audioState.playbackSpeed + 0.05f) * 20f).roundToInt() / 20f
                                    val clamped = next.coerceIn(0.25f, 2.0f)
                                    onPlaybackSpeedChange(clamped)
                                    syncPerTrack(speed = clamped)
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "تسريع ٠.٠٥")
                            }
                        }
                    }
                }
            }

            // Preserve Pitch Toggle + Semitone Pitch Control (-12..+12)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الحفاظ على طبقة الصوت", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "تمنع تغيّر نبرة القارئ عند تسريع أو إبطاء التشغيل",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = audioState.preservePitch,
                            onCheckedChange = { enabled ->
                                onPreservePitchToggle(enabled)
                                syncPerTrack(preserve = enabled)
                            }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("نبرة الصوت (Pitch)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        val semi = audioState.pitchSemitones.roundToInt()
                        val sign = if (semi > 0) "+" else ""
                        Text(
                            text = "$sign${toArabicDigits(semi)} نصف نغمة",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Slider(
                            value = audioState.pitchSemitones.coerceIn(-12f, 12f),
                            onValueChange = { raw ->
                                val rounded = raw.roundToInt().toFloat()
                                onPitchSemitonesChange(rounded)
                                syncPerTrack(pitch = rounded)
                            },
                            valueRange = -12f..12f,
                            steps = 23
                        )
                    }
                }
            }

            // 6 One-Tap Presets (2 rows x 3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpeedPresetChip(
                        label = "عادي ١×",
                        selected = abs(audioState.playbackSpeed - 1.0f) < 0.02f && abs(audioState.pitchSemitones) < 0.1f,
                        onClick = {
                            onPlaybackSpeedChange(1.0f)
                            onPitchSemitonesChange(0f)
                            syncPerTrack(speed = 1.0f, pitch = 0f)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SpeedPresetChip(
                        label = "متأنٍ ٠.٨٥×",
                        selected = abs(audioState.playbackSpeed - 0.85f) < 0.02f,
                        onClick = {
                            onPlaybackSpeedChange(0.85f)
                            onPitchSemitonesChange(0f)
                            syncPerTrack(speed = 0.85f, pitch = 0f)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SpeedPresetChip(
                        label = "Slowed + Reverb",
                        selected = audioState.playbackSpeed <= 0.86f && !audioState.preservePitch,
                        onClick = {
                            onApplySlowedReverbPreset()
                            syncPerTrack(speed = 0.85f, pitch = -2f, preserve = false)
                        },
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpeedPresetChip(
                        label = "١.٢٥×",
                        selected = abs(audioState.playbackSpeed - 1.25f) < 0.02f,
                        onClick = {
                            onPlaybackSpeedChange(1.25f)
                            syncPerTrack(speed = 1.25f)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SpeedPresetChip(
                        label = "١.٥×",
                        selected = abs(audioState.playbackSpeed - 1.5f) < 0.02f,
                        onClick = {
                            onPlaybackSpeedChange(1.5f)
                            syncPerTrack(speed = 1.5f)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SpeedPresetChip(
                        label = "٢×",
                        selected = abs(audioState.playbackSpeed - 2.0f) < 0.02f,
                        onClick = {
                            onPlaybackSpeedChange(2.0f)
                            syncPerTrack(speed = 2.0f)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Per-Track Tuning Lock ("لهذا المقطع فقط")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "لهذا المقطع فقط",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "يحفظ السرعة والنبرة المخصصة لهذا المقطع وحده",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = onlyThisTrack,
                        onCheckedChange = { checked ->
                            onlyThisTrack = checked
                            if (checked) {
                                onSaveTrackTuning(
                                    track.id,
                                    TrackPlaybackTuning(
                                        speed = audioState.playbackSpeed,
                                        pitchSemitones = audioState.pitchSemitones,
                                        preservePitch = audioState.preservePitch
                                    )
                                )
                            } else {
                                onSaveTrackTuning(track.id, null)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeedPresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MochyPlayerStudioSheet(
    studioPrefs: AudioStudioPreferences,
    onDismiss: () -> Unit,
    onSelectCoverStyle: (MochyCoverStyle) -> Unit,
    onSelectBackgroundStyle: (MochyBackgroundStyle) -> Unit,
    onSelectSeekBarStyle: (MochySeekBarStyle) -> Unit,
    onSelectTransportLayout: (MochyTransportLayout) -> Unit,
    onSelectBottomBarStyle: (MochyBottomBarStyle) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "استوديو تخصيص المشغّل",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            )

            // 1. Cover Style (5)
            StudioSectionHeader("نمط عرض الغلاف")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MochyCoverStyle.entries.forEach { style ->
                    StudioOptionCard(
                        title = style.labelAr,
                        subtitle = style.subtitleAr,
                        selected = studioPrefs.coverStyle == style,
                        onClick = { onSelectCoverStyle(style) }
                    )
                }
            }

            // 2. Background Style (5)
            StudioSectionHeader("خلفية المشغّل والأجواء")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MochyBackgroundStyle.entries.forEach { style ->
                    val swatchBrush = when (style) {
                        MochyBackgroundStyle.AMBIENT -> Brush.linearGradient(listOf(primary, secondary, Color(0xFF102A36)))
                        MochyBackgroundStyle.COVER_GRADIENT -> Brush.verticalGradient(listOf(primary.copy(alpha = 0.8f), Color(0xFF0E1418)))
                        MochyBackgroundStyle.SANCTUARY_MESH -> Brush.linearGradient(listOf(primary, secondary, primary.copy(alpha = 0.6f)))
                        MochyBackgroundStyle.DARK_GRADIENT -> Brush.verticalGradient(listOf(Color(0xFF242830), Color(0xFF07080A)))
                        MochyBackgroundStyle.THEME_SOLID -> Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surfaceVariant))
                    }
                    StudioOptionCard(
                        title = style.labelAr,
                        subtitle = style.subtitleAr,
                        selected = studioPrefs.backgroundStyle == style,
                        leadingSwatch = swatchBrush,
                        onClick = { onSelectBackgroundStyle(style) }
                    )
                }
            }

            // 3. SeekBar Style (4 with Live Preview Tracks!)
            StudioSectionHeader("نمط شريط التقدم")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MochySeekBarStyle.entries.forEach { style ->
                    val selected = studioPrefs.seekBarStyle == style
                    Surface(
                        onClick = { onSelectSeekBarStyle(style) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (selected) 1.5.dp else 0.8.dp,
                                color = if (selected) primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = style.labelAr,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (selected) primary else MaterialTheme.colorScheme.onSurface
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "محدد",
                                        tint = primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            MochySeekBarPreviewTrack(
                                style = style,
                                activeColor = primary,
                                inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.20f)
                            )
                        }
                    }
                }
            }

            // 4. Transport Row Layout (3)
            StudioSectionHeader("تخطيط أزرار التشغيل")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MochyTransportLayout.entries.forEach { layout ->
                    val selected = studioPrefs.transportLayout == layout
                    Surface(
                        onClick = { onSelectTransportLayout(layout) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = layout.labelAr,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // 5. Bottom Bar Mode (2)
            StudioSectionHeader("الشريط السفلي")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MochyBottomBarStyle.entries.forEach { mode ->
                    val selected = studioPrefs.bottomBarStyle == mode
                    Surface(
                        onClick = { onSelectBottomBarStyle(mode) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = mode.labelAr,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun StudioOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    leadingSwatch: Brush? = null,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 1.5.dp else 0.8.dp,
                color = if (selected) primary else MaterialTheme.colorScheme.outlineVariant,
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
            if (leadingSwatch != null) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(leadingSwatch)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (selected) primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "محدد",
                    tint = primary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

private fun formatSpeedCompact(speed: Float): String {
    val rounded = (speed * 100f).roundToInt()
    return when {
        rounded % 100 == 0 -> String.format(Locale.US, "%d", rounded / 100)
        rounded % 10 == 0 -> String.format(Locale.US, "%.1f", rounded / 100f)
        else -> String.format(Locale.US, "%.2f", rounded / 100f)
    }
}
