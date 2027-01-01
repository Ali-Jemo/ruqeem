package com.example.ui.screens.mochy

import android.content.Context
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.platform.testTag
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeOff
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
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import com.example.ui.components.RaqeemGlassSurface as Surface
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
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
import androidx.compose.ui.unit.IntSize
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
import com.example.ui.components.LocalAdaptiveMetrics
import com.example.ui.components.LocalOverlayBackdropState
import com.example.ui.components.RaqeemBlurButton
import com.example.ui.components.backdropBlurSource
import com.example.ui.components.raqeemBackdropBlur
import com.example.ui.components.rememberBackdropBlurState
import androidx.compose.foundation.layout.widthIn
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
    PLAYER_STUDIO,
    AB_LOOP,
    BOOKMARKS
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
    val bubbleFill: Color,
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
    onPlayHistoryTrack: (AudioTrackItem) -> Unit = {},
    onSetAbPointA: (Long) -> Unit = {},
    onSetAbPointB: (Long) -> Unit = {},
    onNudgeAbPointA: (Long) -> Unit = {},
    onNudgeAbPointB: (Long) -> Unit = {},
    onSetAbTargetRepeats: (Int) -> Unit = {},
    onClearAbLoop: () -> Unit = {},
    onAddAudioBookmark: (String, String, Long, String) -> Unit = { _, _, _, _ -> },
    onDeleteAudioBookmark: (String) -> Unit = {},
    onOpenDuaReader: (String) -> Unit = {},
    onOpenSurahReader: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val isDarkTheme = colorScheme.background.luminance() < 0.3f

    var activePage by remember { mutableStateOf(PlayerOverlayPage.PLAYER) }
    var activeSheet by remember { mutableStateOf(PlayerUtilitySheet.NONE) }
    var frontCard by remember { mutableStateOf(BottomStackCard.LYRICS) }
    var handleInteractionTick by remember { mutableIntStateOf(0) }
    var isCarMode by remember { mutableStateOf(false) }

    // Anchor coordinates for the floating MochyExpandMenuOverlay rising from the rotating chevron
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var overlaySizePx by remember { mutableStateOf(IntSize.Zero) }
    var chevronBoundsInRoot by remember { mutableStateOf<Rect?>(null) }

    // Interactive vertical drag-to-collapse state (handle + cover stage)
    val dismissDragY = remember { Animatable(0f) }
    var isDraggingDismiss by remember { mutableStateOf(false) }
    val dismissThresholdPx = with(density) { 72.dp.toPx() }
    val dismissFlingVelocityPx = with(density) { 760.dp.toPx() }
    val collapseRangePx = with(density) { 260.dp.toPx() }
    val latestOnCollapse by rememberUpdatedState(onCollapse)

    val collapseGestureModifier = Modifier.pointerInput(
        dismissThresholdPx,
        activePage,
        activeSheet
    ) {
        if (activePage != PlayerOverlayPage.PLAYER || activeSheet != PlayerUtilitySheet.NONE) {
            return@pointerInput
        }
        val velocityTracker = VelocityTracker()
        var cumulativeY = 0f
        detectVerticalDragGestures(
            onDragStart = {
                cumulativeY = 0f
                velocityTracker.resetTracking()
                isDraggingDismiss = true
                handleInteractionTick += 1
            },
            onVerticalDrag = { change, dragAmount ->
                cumulativeY += dragAmount
                velocityTracker.addPosition(change.uptimeMillis, Offset(0f, cumulativeY))
                val next = (dismissDragY.value + dragAmount).coerceAtLeast(0f)
                if (next > 0f || dragAmount > 0f) {
                    change.consume()
                    scope.launch { dismissDragY.snapTo(next) }
                }
            },
            onDragEnd = {
                isDraggingDismiss = false
                val velY = velocityTracker.calculateVelocity().y
                val shouldCollapse = dismissDragY.value >= dismissThresholdPx || velY >= dismissFlingVelocityPx
                if (shouldCollapse) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    latestOnCollapse()
                } else {
                    scope.launch {
                        dismissDragY.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f)
                        )
                    }
                }
            },
            onDragCancel = {
                isDraggingDismiss = false
                scope.launch {
                    dismissDragY.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f)
                    )
                }
            }
        )
    }

    // Wake handle gently when track changes
    LaunchedEffect(currentTrack.id) {
        handleInteractionTick += 1
    }

    // Preload synced lyrics once per track so both CARD_STACK ticker & Full Lyrics feed stay instant.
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
            glassFill = colorScheme.surface.copy(alpha = 0.88f),
            glassBorder = colorScheme.outlineVariant.copy(alpha = 0.65f),
            pillFill = colorScheme.surfaceVariant.copy(alpha = 0.72f),
            bubbleFill = colorScheme.surface.copy(alpha = 0.95f),
            seekActive = colorScheme.primary,
            seekInactive = colorScheme.onBackground.copy(alpha = 0.14f),
            playBtnBg = colorScheme.primary,
            playBtnFg = colorScheme.onPrimary,
            isLightSurface = true
        )
    } else {
        PlayerChromePalette(
            fgPrimary = Color.White,
            fgSecondary = Color.White.copy(alpha = 0.68f),
            accent = dynamicAccent,
            onAccent = Color(0xFF0A0D10),
            glassFill = Color.White.copy(alpha = 0.12f),
            glassBorder = Color.White.copy(alpha = 0.18f),
            pillFill = Color.White.copy(alpha = 0.13f),
            bubbleFill = lerp(Color(0xFF13171D), ambientColors.deepSurface(), 0.40f).copy(alpha = 0.92f),
            seekActive = if (isWavySeekBar) dynamicAccent else Color.White,
            seekInactive = Color.White.copy(alpha = 0.24f),
            playBtnBg = Color.White,
            playBtnFg = Color(0xFF0B0E12),
            isLightSurface = false
        )
    }

    // Back press closes active menu/sheet -> Lyrics/Queue page -> collapses to Mini-Player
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

    val speedModified = abs(audioState.playbackSpeed - 1.0f) > 0.01f || abs(audioState.pitchSemitones) > 0.05f

    val metrics = LocalAdaptiveMetrics.current
    val playerOverlayBlur = rememberBackdropBlurState(
        blurRadius = 24.dp,
        isDark = !palette.isLightSurface,
        vibrancy = if (palette.isLightSurface) 1.12f else 1.22f,
        captureZone = com.example.ui.components.BackdropCaptureZone.FULL
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                overlayOriginInRoot = coords.positionInRoot()
                overlaySizePx = coords.size
            }
            .graphicsLayer {
                val dy = dismissDragY.value.coerceAtLeast(0f)
                val progress = (dy / collapseRangePx).coerceIn(0f, 1f)
                translationY = dy
                val scale = 1f - 0.06f * progress
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0.5f, 0f)
                if (dy > 0.5f) {
                    val corner = (28f * progress).dp
                    shape = RoundedCornerShape(topStart = corner, topEnd = corner)
                    clip = true
                } else {
                    clip = false
                }
            }
    ) {
        // BACKDROP CAPTURE GROUP (Layers 0 + 1 + 2): Real-time GPU blur source behind ALL player buttons & controls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .backdropBlurSource(playerOverlayBlur)
        ) {
            // LAYER 0: Live Full-Screen Backdrop (always full-bleed behind system bars)
            MochyPlayerBackdrop(
                style = studioPrefs.backgroundStyle,
                colors = ambientColors,
                track = currentTrack,
                isPlaying = audioState.isPlaying,
                isDarkTheme = isDarkTheme,
                modifier = Modifier.fillMaxSize()
            )

            // LAYER 1: Full-Bleed EDGE_TO_EDGE Cover Stage (portrait phone/narrow mode)
            AnimatedVisibility(
                visible = !metrics.useWidePlayerLayout &&
                    studioPrefs.coverStyle == MochyCoverStyle.EDGE_TO_EDGE &&
                    activePage == PlayerOverlayPage.PLAYER,
                enter = fadeIn(tween(260)),
                exit = fadeOut(tween(200)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MochyEdgeToEdgeCoverStage(
                        track = currentTrack,
                        isPlaying = audioState.isPlaying,
                        ambientColors = ambientColors,
                        isLightSolidBackdrop = palette.isLightSurface,
                        lightSurfaceColor = colorScheme.background,
                        onDoubleTapLike = {
                            if (!isFavorite) onToggleFavorite(currentTrack)
                        },
                        onSwipeNext = onNextTrack,
                        onSwipePrevious = onPreviousTrack,
                        onLongPressStudio = { activeSheet = PlayerUtilitySheet.PLAYER_STUDIO },
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.62f)
                            .align(Alignment.TopCenter)
                            .then(collapseGestureModifier)
                    )

                    // Smooth ControlsShade melting behind the bottom controls
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.54f)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.36f to if (palette.isLightSurface) {
                                        colorScheme.background.copy(alpha = 0.72f)
                                    } else {
                                        ambientColors.deepSurface().copy(alpha = 0.38f)
                                    },
                                    1.0f to if (palette.isLightSurface) {
                                        colorScheme.background.copy(alpha = 0.96f)
                                    } else {
                                        Color.Black.copy(alpha = 0.50f)
                                    }
                                )
                            )
                    )
                }
            }

            // LAYER 2: Atmospheric scrim when Lyrics or Queue feed is open (backdrop breathes softly behind)
            AnimatedVisibility(
                visible = activePage != PlayerOverlayPage.PLAYER,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(180)),
                modifier = Modifier.fillMaxSize()
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (palette.isLightSurface) {
                                colorScheme.background.copy(alpha = 0.90f)
                            } else {
                                Color.Black.copy(alpha = 0.46f)
                            }
                        )
                )
            }
        }

        // LAYER 3–6: All interactive player controls sample LIVE playerOverlayBlur directly behind them!
        CompositionLocalProvider(LocalOverlayBackdropState provides playerOverlayBlur) {
            val coverStageSlot: @Composable (Modifier) -> Unit = { stageMod ->
                Box(
                    modifier = stageMod.then(collapseGestureModifier),
                    contentAlignment = Alignment.Center
                ) {
                    val effectiveStyle = if (metrics.useWidePlayerLayout && studioPrefs.coverStyle == MochyCoverStyle.EDGE_TO_EDGE) {
                        MochyCoverStyle.SQUARED
                    } else {
                        studioPrefs.coverStyle
                    }
                    AnimatedContent(
                        targetState = effectiveStyle,
                        transitionSpec = {
                            (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240))) togetherWith
                                (fadeOut(tween(180)) + scaleOut(targetScale = 0.97f, animationSpec = tween(180)))
                        },
                        label = "mochyCoverStyleStage"
                    ) { coverStyle ->
                        when (coverStyle) {
                            MochyCoverStyle.SQUARED, MochyCoverStyle.EDGE_TO_EDGE -> {
                                MochySquaredCoverStage(
                                    track = currentTrack,
                                    isPlaying = audioState.isPlaying,
                                    accentColor = palette.accent,
                                    isLightSolidBackdrop = palette.isLightSurface,
                                    onDoubleTapLike = {
                                        if (!isFavorite) onToggleFavorite(currentTrack)
                                    },
                                    onSwipeNext = onNextTrack,
                                    onSwipePrevious = onPreviousTrack,
                                    onLongPressStudio = { activeSheet = PlayerUtilitySheet.PLAYER_STUDIO }
                                )
                            }

                            MochyCoverStyle.VINYL -> {
                                VinylDiscPlayerSkin(
                                    track = currentTrack,
                                    isPlaying = audioState.isPlaying,
                                    accentColor = palette.accent,
                                    onDoubleTapLike = {
                                        if (!isFavorite) onToggleFavorite(currentTrack)
                                    },
                                    onSwipeNext = onNextTrack,
                                    onSwipePrevious = onPreviousTrack,
                                    onLongPressStudio = { activeSheet = PlayerUtilitySheet.PLAYER_STUDIO }
                                )
                            }

                            MochyCoverStyle.POSTER -> {
                                SanctuaryPosterSkin(
                                    track = currentTrack,
                                    isPlaying = audioState.isPlaying,
                                    accentColor = palette.accent,
                                    onDoubleTapLike = {
                                        if (!isFavorite) onToggleFavorite(currentTrack)
                                    },
                                    onSwipeNext = onNextTrack,
                                    onSwipePrevious = onPreviousTrack,
                                    onLongPressStudio = { activeSheet = PlayerUtilitySheet.PLAYER_STUDIO }
                                )
                            }

                            MochyCoverStyle.STUDIO_WAVE -> {
                                LiveFftWaveformCover(
                                    track = currentTrack,
                                    isPlaying = audioState.isPlaying,
                                    fftActive = audioState.isPlaying && activePage == PlayerOverlayPage.PLAYER,
                                    accentColor = palette.accent,
                                    onDoubleTapLike = {
                                        if (!isFavorite) onToggleFavorite(currentTrack)
                                    },
                                    onSwipeNext = onNextTrack,
                                    onSwipePrevious = onPreviousTrack,
                                    onLongPressStudio = { activeSheet = PlayerUtilitySheet.PLAYER_STUDIO }
                                )
                            }
                        }
                    }
                }
            }

            if (metrics.useWidePlayerLayout && activePage == PlayerOverlayPage.PLAYER) {
                // TABLET & LANDSCAPE TWO-PANE SANCTUARY PLAYER + Large-Tablet Simultaneous Split-View (Lyrics / Queue)
                val supportsSplitSidePanel = metrics.maxWidth >= 960.dp && !metrics.isShortHeight
                var splitSideMode by remember { mutableIntStateOf(0) } // 0 = Cover + Controls, 1 = Live Lyrics, 2 = Live Queue

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = metrics.horizontalPadding,
                            vertical = if (metrics.isShortHeight) 10.dp else 20.dp
                        )
                        .widthIn(max = if (supportsSplitSidePanel && splitSideMode != 0) 1320.dp else 1140.dp)
                        .align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(if (metrics.isLargeTablet) 28.dp else 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (supportsSplitSidePanel && splitSideMode != 0) {
                        // Left Pane: Compact Cover + SongInfo + SeekBar + Transport + Split Switcher
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                        ) {
                            coverStageSlot(
                                Modifier
                                    .fillMaxWidth(0.76f)
                                    .height(260.dp)
                            )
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
                                onChevronPositioned = { chevronBoundsInRoot = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                            IsolatedMochySeekBar(
                                style = studioPrefs.seekBarStyle,
                                timelineFlow = timelineFlow,
                                isPlaying = audioState.isPlaying,
                                isBuffering = audioState.isBuffering,
                                isLiveStream = currentTrack.isLiveStream,
                                palette = palette,
                                onSeekCommit = onSeekTo,
                                modifier = Modifier.fillMaxWidth()
                            )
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
                                onOpenQueue = { splitSideMode = if (splitSideMode == 2) 0 else 2 },
                                onCycleRepeat = onCycleRepeat,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(
                                    Triple(0, "الغلاف فقط", Icons.Filled.Palette),
                                    Triple(1, "كلمات حيّة", Icons.Filled.Lyrics),
                                    Triple(2, "القائمة (${toArabicDigits(queue.tracks.size)})", Icons.AutoMirrored.Filled.QueueMusic)
                                ).forEach { (modeIdx, label, icon) ->
                                    val sel = splitSideMode == modeIdx
                                    Surface(
                                        onClick = { splitSideMode = modeIdx },
                                        shape = CircleShape,
                                        color = if (sel) palette.accent else palette.pillFill
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (sel) palette.onAccent else palette.fgPrimary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                                                fontWeight = FontWeight.Bold,
                                                color = if (sel) palette.onAccent else palette.fgPrimary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Right Pane: Simultaneous Live Frosted Glass Lyrics or Queue Feed!
                        Box(
                            modifier = Modifier
                                .weight(1.05f)
                                .fillMaxHeight()
                                .raqeemBackdropBlur(
                                    shape = RoundedCornerShape(28.dp),
                                    tintColor = if (palette.isLightSurface) colorScheme.surface else Color(0xFF0E141B),
                                    tintAlpha = if (palette.isLightSurface) 0.64f else 0.46f,
                                    preferOverlaySource = true
                                )
                                .padding(vertical = 8.dp)
                        ) {
                            if (splitSideMode == 1) {
                                MochyLyricsFeedPanel(
                                    track = currentTrack,
                                    lyricsResult = lyricsResult,
                                    lyricsLoading = lyricsLoading,
                                    offsetMs = lyricsOffsetMs,
                                    timelineFlow = timelineFlow,
                                    palette = palette,
                                    onAdjustOffsetMs = { delta ->
                                        lyricsOffsetMs = (lyricsOffsetMs + delta).coerceIn(-10_000L, 10_000L)
                                    },
                                    onResetOffsetMs = { lyricsOffsetMs = 0L },
                                    onSeekTo = onSeekTo,
                                    onCollapseToPlayer = { splitSideMode = 0 }
                                )
                            } else {
                                MochyQueueFeedPanel(
                                    currentTrack = currentTrack,
                                    audioState = audioState,
                                    queue = queue,
                                    palette = palette,
                                    onToggleShuffle = onToggleShuffle,
                                    onCycleRepeat = onCycleRepeat,
                                    onStartRadio = { onStartRadio(currentTrack) },
                                    onPlayQueueIndex = onPlayQueueIndex,
                                    onPlayHistoryTrack = onPlayHistoryTrack,
                                    onRemoveFromQueue = onRemoveFromQueue,
                                    onMoveQueueItem = onMoveQueueItem,
                                    onClearQueueHistory = onClearQueueHistory,
                                    onCollapseToPlayer = { splitSideMode = 0 }
                                )
                            }
                        }
                    } else {
                        coverStageSlot(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(vertical = if (metrics.isShortHeight) 16.dp else 28.dp)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 520.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(if (metrics.isShortHeight) 8.dp else 14.dp)
                        ) {
                            Spacer(Modifier.height(if (metrics.isShortHeight) 22.dp else 8.dp))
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
                                onChevronPositioned = { chevronBoundsInRoot = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                            IsolatedMochySeekBar(
                                style = studioPrefs.seekBarStyle,
                                timelineFlow = timelineFlow,
                                isPlaying = audioState.isPlaying,
                                isBuffering = audioState.isBuffering,
                                isLiveStream = currentTrack.isLiveStream,
                                palette = palette,
                                onSeekCommit = onSeekTo,
                                modifier = Modifier.fillMaxWidth()
                            )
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
                                onOpenQueue = {
                                    if (supportsSplitSidePanel) splitSideMode = 2 else activePage = PlayerOverlayPage.QUEUE
                                },
                                onCycleRepeat = onCycleRepeat,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (supportsSplitSidePanel) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = { splitSideMode = 1 },
                                        shape = CircleShape,
                                        color = palette.pillFill
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Filled.Lyrics, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = "عرض الكلمات بجانب المشغّل",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                                                fontWeight = FontWeight.Bold,
                                                color = palette.fgPrimary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { splitSideMode = 2 },
                                        shape = CircleShape,
                                        color = palette.pillFill
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = "عرض القائمة (${toArabicDigits(queue.tracks.size)})",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                                                fontWeight = FontWeight.Bold,
                                                color = palette.fgPrimary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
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
                                        onOpenLyrics = {
                                            if (supportsSplitSidePanel) splitSideMode = 1 else activePage = PlayerOverlayPage.LYRICS
                                        },
                                        onOpenQueue = {
                                            if (supportsSplitSidePanel) splitSideMode = 2 else activePage = PlayerOverlayPage.QUEUE
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                MochyBottomBarStyle.VOLUME_PILLS -> {
                                    MochyVolumeAndActionPillsBar(
                                        dspActive = dspHasActiveEnhancements,
                                        palette = palette,
                                        onOpenLyrics = {
                                            if (supportsSplitSidePanel) splitSideMode = 1 else activePage = PlayerOverlayPage.LYRICS
                                        },
                                        onOpenQueue = {
                                            if (supportsSplitSidePanel) splitSideMode = 2 else activePage = PlayerOverlayPage.QUEUE
                                        },
                                        onOpenAudioLab = onOpenAudioLab,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // PORTRAIT / LYRICS / QUEUE UNIFIED LAYOUT (cleanly constrained on tablets)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = if (activePage == PlayerOverlayPage.PLAYER) 580.dp else 820.dp)
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Upper Dynamic Area
                    AnimatedContent(
                        targetState = activePage,
                        transitionSpec = {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                        },
                        label = "mochyPlayerPageSwitch",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { page ->
                        when (page) {
                            PlayerOverlayPage.PLAYER -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (studioPrefs.coverStyle == MochyCoverStyle.EDGE_TO_EDGE) {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                        )
                                    } else {
                                        coverStageSlot(
                                            Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                .statusBarsPadding()
                                                .padding(
                                                    top = 46.dp,
                                                    bottom = 10.dp,
                                                    start = if (metrics.isNarrowPhone) 18.dp else 28.dp,
                                                    end = if (metrics.isNarrowPhone) 18.dp else 28.dp
                                                )
                                        )
                                    }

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
                                        onChevronPositioned = { chevronBoundsInRoot = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = if (metrics.isNarrowPhone) 18.dp else 28.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            PlayerOverlayPage.LYRICS -> {
                                MochyLyricsFeedPanel(
                                    track = currentTrack,
                                    lyricsResult = lyricsResult,
                                    lyricsLoading = lyricsLoading,
                                    offsetMs = lyricsOffsetMs,
                                    timelineFlow = timelineFlow,
                                    palette = palette,
                                    onAdjustOffsetMs = { delta ->
                                        lyricsOffsetMs = (lyricsOffsetMs + delta).coerceIn(-10_000L, 10_000L)
                                    },
                                    onResetOffsetMs = { lyricsOffsetMs = 0L },
                                    onSeekTo = onSeekTo,
                                    onCollapseToPlayer = { activePage = PlayerOverlayPage.PLAYER }
                                )
                            }

                            PlayerOverlayPage.QUEUE -> {
                                MochyQueueFeedPanel(
                                    currentTrack = currentTrack,
                                    audioState = audioState,
                                    queue = queue,
                                    palette = palette,
                                    onToggleShuffle = onToggleShuffle,
                                    onCycleRepeat = onCycleRepeat,
                                    onStartRadio = { onStartRadio(currentTrack) },
                                    onPlayQueueIndex = onPlayQueueIndex,
                                    onPlayHistoryTrack = onPlayHistoryTrack,
                                    onRemoveFromQueue = onRemoveFromQueue,
                                    onMoveQueueItem = onMoveQueueItem,
                                    onClearQueueHistory = onClearQueueHistory,
                                    onCollapseToPlayer = { activePage = PlayerOverlayPage.PLAYER }
                                )
                            }
                        }
                    }

                    // Live Connection / Offline Badge + Active A-B Loop Banner + Compact Pro Tools Strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (metrics.isNarrowPhone) 18.dp else 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AudioConnectionStatusBanner(
                            playbackState = audioState,
                            onRetryNow = onTogglePauseResume
                        )
                        AbLoopActiveBanner(
                            abLoop = audioState.abLoop,
                            onOpenAbSheet = { activeSheet = PlayerUtilitySheet.AB_LOOP },
                            onClearLoop = onClearAbLoop
                        )
                        // One-tap Pro Tools Row: Driving Mode, A-B Loop, Audio Bookmarks, and Open Reader
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { isCarMode = true },
                                shape = CircleShape,
                                color = palette.pillFill,
                                modifier = Modifier.testTag("player_quick_car_mode_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DirectionsCar,
                                        contentDescription = "وضع القيادة",
                                        tint = palette.fgPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "القيادة",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.fgPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (!currentTrack.isLiveStream) {
                                Surface(
                                    onClick = { activeSheet = PlayerUtilitySheet.AB_LOOP },
                                    shape = CircleShape,
                                    color = if (audioState.abLoop.isActive) palette.accent.copy(alpha = 0.28f) else palette.pillFill,
                                    modifier = Modifier.testTag("player_quick_ab_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Repeat,
                                            contentDescription = "تكرار مقطع A إلى B",
                                            tint = if (audioState.abLoop.isActive) palette.accent else palette.fgPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "A–B",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (audioState.abLoop.isActive) palette.accent else palette.fgPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                                val trackBmCount = remember(studioPrefs.audioBookmarks, currentTrack.id) {
                                    studioPrefs.audioBookmarks.count { it.trackId == currentTrack.id }
                                }
                                Surface(
                                    onClick = { activeSheet = PlayerUtilitySheet.BOOKMARKS },
                                    shape = CircleShape,
                                    color = if (trackBmCount > 0) palette.accent.copy(alpha = 0.24f) else palette.pillFill,
                                    modifier = Modifier.testTag("player_quick_bookmarks_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmarks,
                                            contentDescription = "العلامات الزمنية",
                                            tint = if (trackBmCount > 0) palette.accent else palette.fgPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (trackBmCount > 0) "علامة (${toArabicDigits(trackBmCount)})" else "علامة",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (trackBmCount > 0) palette.accent else palette.fgPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (currentTrack.duaId != null || currentTrack.surahNumber != null) {
                                Surface(
                                    onClick = {
                                        val duaId = currentTrack.duaId
                                        val surahNum = currentTrack.surahNumber
                                        if (duaId != null) {
                                            onOpenDuaReader(duaId)
                                        } else if (surahNum != null) {
                                            onOpenSurahReader(surahNum)
                                        }
                                    },
                                    shape = CircleShape,
                                    color = palette.accent.copy(alpha = 0.24f),
                                    modifier = Modifier.testTag("player_quick_open_reader_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = "فتح النص الكامل",
                                            tint = palette.accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "النص",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Shared Real Isolated SeekBar across PLAYER, LYRICS, and QUEUE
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
                            .padding(horizontal = if (metrics.isNarrowPhone) 18.dp else 28.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Shared Real Flagship Transport Row across PLAYER, LYRICS, and QUEUE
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
                        onOpenQueue = {
                            activePage = if (activePage == PlayerOverlayPage.QUEUE) {
                                PlayerOverlayPage.PLAYER
                            } else {
                                PlayerOverlayPage.QUEUE
                            }
                        },
                        onCycleRepeat = onCycleRepeat,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (metrics.isNarrowPhone) 12.dp else 20.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Flush Bottom Bar Slot
                    AnimatedContent(
                        targetState = activePage == PlayerOverlayPage.PLAYER,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                        label = "mochyBottomBarMode"
                    ) { isPlayerPage ->
                        if (isPlayerPage) {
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
                                            .padding(horizontal = 16.dp)
                                    )
                                }

                                MochyBottomBarStyle.VOLUME_PILLS -> {
                                    MochyVolumeAndActionPillsBar(
                                        dspActive = dspHasActiveEnhancements,
                                        palette = palette,
                                        onOpenLyrics = { activePage = PlayerOverlayPage.LYRICS },
                                        onOpenQueue = { activePage = PlayerOverlayPage.QUEUE },
                                        onOpenAudioLab = onOpenAudioLab,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .navigationBarsPadding()
                                            .padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                                    )
                                }
                            }
                        } else {
                            MochyOverlayPagesFooter(
                                activePage = activePage,
                                palette = palette,
                                onSelectLyrics = {
                                    activePage = if (activePage == PlayerOverlayPage.LYRICS) {
                                        PlayerOverlayPage.PLAYER
                                    } else {
                                        PlayerOverlayPage.LYRICS
                                    }
                                },
                                onSelectQueue = {
                                    activePage = if (activePage == PlayerOverlayPage.QUEUE) {
                                        PlayerOverlayPage.PLAYER
                                    } else {
                                        PlayerOverlayPage.QUEUE
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 24.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // LAYER 4: Sleek Floating Top Player Handle + Optional Subtle Active Status Pill (Sleep / Speed)
            AnimatedVisibility(
                visible = activePage == PlayerOverlayPage.PLAYER,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(140)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    MochyPlayerHandle(
                        interactionTick = handleInteractionTick,
                        isDragging = isDraggingDismiss,
                        dragFraction = (dismissDragY.value / dismissThresholdPx).coerceIn(0f, 1f),
                        tint = palette.fgPrimary,
                        onCollapse = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCollapse()
                        },
                        modifier = collapseGestureModifier
                    )

                    MochyFloatingTopStatusPill(
                        sleepTimerRemainingFlow = sleepTimerRemainingFlow,
                        sleepAtEndOfTrack = audioState.sleepAtEndOfTrack,
                        speedModified = speedModified,
                        playbackSpeed = audioState.playbackSpeed,
                        palette = palette,
                        onOpenSleepTimer = { activeSheet = PlayerUtilitySheet.SLEEP_TIMER },
                        onOpenSpeedPitch = { activeSheet = PlayerUtilitySheet.SPEED_PITCH }
                    )
                }
            }

            // LAYER 5: Anchored Floating Frosted Bubble Menu (rising upward from rotating chevron)
            AnimatedVisibility(
                visible = activeSheet == PlayerUtilitySheet.QUICK_MENU,
                enter = fadeIn(tween(170)),
                exit = fadeOut(tween(150)),
                modifier = Modifier.fillMaxSize()
            ) {
                MochyExpandMenuOverlay(
                    track = currentTrack,
                    audioState = audioState,
                    shuffleEnabled = queue.shuffleEnabled,
                    isFavorite = isFavorite,
                    isDownloaded = isDownloaded,
                    downloadProgress = downloadProgress,
                    anchorBoundsInRoot = chevronBoundsInRoot,
                    overlayOriginInRoot = overlayOriginInRoot,
                    overlaySizePx = overlaySizePx,
                    palette = palette,
                    onDismiss = { activeSheet = PlayerUtilitySheet.NONE },
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onToggleFavorite = { onToggleFavorite(currentTrack) },
                    onDownloadTrack = { onDownloadTrack(currentTrack) },
                    onOpenSpeedPitch = { activeSheet = PlayerUtilitySheet.SPEED_PITCH },
                    onOpenSleepTimer = { activeSheet = PlayerUtilitySheet.SLEEP_TIMER },
                    onOpenAudioLab = {
                        activeSheet = PlayerUtilitySheet.NONE
                        onOpenAudioLab()
                    },
                    onOpenPlayerStudio = { activeSheet = PlayerUtilitySheet.PLAYER_STUDIO },
                    onAddToPlaylist = {
                        activeSheet = PlayerUtilitySheet.NONE
                        onAddToPlaylistRequest(currentTrack)
                    },
                    onStartRadio = {
                        activeSheet = PlayerUtilitySheet.NONE
                        onStartRadio(currentTrack)
                    },
                    onOpenStreamInfo = { activeSheet = PlayerUtilitySheet.STREAM_INFO },
                    onOpenCarMode = {
                        activeSheet = PlayerUtilitySheet.NONE
                        isCarMode = true
                    },
                    onOpenAbLoop = { activeSheet = PlayerUtilitySheet.AB_LOOP },
                    onOpenBookmarks = { activeSheet = PlayerUtilitySheet.BOOKMARKS },
                    onOpenReader = if (currentTrack.duaId != null || currentTrack.surahNumber != null) {
                        {
                            activeSheet = PlayerUtilitySheet.NONE
                            currentTrack.duaId?.let(onOpenDuaReader)
                                ?: currentTrack.surahNumber?.let(onOpenSurahReader)
                        }
                    } else null
                )
            }

            // LAYER 6: Focused Utility Modal Bottom Sheets
            when (activeSheet) {
                PlayerUtilitySheet.NONE, PlayerUtilitySheet.QUICK_MENU -> Unit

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

                PlayerUtilitySheet.AB_LOOP -> {
                    val liveTimeline by timelineFlow.collectAsStateWithLifecycle()
                    MochyAbLoopSheet(
                        abLoop = audioState.abLoop,
                        timeline = liveTimeline,
                        onSetPointA = onSetAbPointA,
                        onSetPointB = onSetAbPointB,
                        onNudgePointA = onNudgeAbPointA,
                        onNudgePointB = onNudgeAbPointB,
                        onSetTargetRepeats = onSetAbTargetRepeats,
                        onClear = onClearAbLoop,
                        onDismiss = { activeSheet = PlayerUtilitySheet.NONE }
                    )
                }

                PlayerUtilitySheet.BOOKMARKS -> {
                    val liveTimeline by timelineFlow.collectAsStateWithLifecycle()
                    MochyAudioBookmarksSheet(
                        currentTrack = currentTrack,
                        currentPositionMs = liveTimeline.positionMs,
                        bookmarks = studioPrefs.audioBookmarks,
                        onAddBookmark = onAddAudioBookmark,
                        onJumpToBookmark = { bm ->
                            if (bm.trackId == currentTrack.id) {
                                onSeekTo(bm.positionMs)
                            } else {
                                val existingIdx = queue.tracks.indexOfFirst { it.id == bm.trackId }
                                if (existingIdx >= 0) {
                                    onPlayQueueIndex(existingIdx)
                                }
                                onSeekTo(bm.positionMs)
                            }
                        },
                        onDeleteBookmark = onDeleteAudioBookmark,
                        onDismiss = { activeSheet = PlayerUtilitySheet.NONE }
                    )
                }
            }

            // LAYER 7: Full-Screen Distraction-Free Car / Driving Mode Overlay
            AnimatedVisibility(
                visible = isCarMode,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150)),
                modifier = Modifier.fillMaxSize()
            ) {
                val liveTimeline by timelineFlow.collectAsStateWithLifecycle()
                MochyCarDrivingModeOverlay(
                    track = currentTrack,
                    playbackState = audioState,
                    timeline = liveTimeline,
                    isFavorite = isFavorite,
                    hasNext = queue.tracks.size > 1,
                    hasPrevious = queue.tracks.size > 1 || liveTimeline.positionMs > 4_000L,
                    onTogglePlayPause = onTogglePauseResume,
                    onNext = onNextTrack,
                    onPrevious = onPreviousTrack,
                    onSeekRelativeMs = onSeekByDeltaMs,
                    onToggleFavorite = { onToggleFavorite(currentTrack) },
                    onOpenReader = if (currentTrack.duaId != null || currentTrack.surahNumber != null) {
                        {
                            currentTrack.duaId?.let(onOpenDuaReader)
                                ?: currentTrack.surahNumber?.let(onOpenSurahReader)
                        }
                    } else null,
                    onExit = { isCarMode = false }
                )
            }
        }
    }
}

// =========================================================================
// 2. Refined Floating Frosted Glass Mochy Mini-Player Pill
//    - 62.dp height, 20.dp radius, 0.75.dp specular hairline
//    - Unobscured 46.dp squircle cover, RTL trailing fade on title/artist
//    - Frameless Play/Pause + Next glyphs, slim 2.dp bottom progress bar
//    - Inner-content horizontal swipe-to-skip + vertical swipe-up-to-expand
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
    val expandThresholdPx = with(density) { 36.dp.toPx() }
    val expandFlingVelocityPx = with(density) { 620.dp.toPx() }
    val dragX = remember { Animatable(0f) }
    val dragUpY = remember { Animatable(0f) }

    val latestNext by rememberUpdatedState(onNextTrack)
    val latestPrev by rememberUpdatedState(onPreviousTrack)
    val latestExpand by rememberUpdatedState(onExpand)

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.3f
    val pillShape = remember { RoundedCornerShape(20.dp) }
    val pillTint = if (isDark) {
        lerp(colorScheme.surface, colorScheme.primaryContainer, 0.16f)
    } else {
        colorScheme.surface
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .graphicsLayer {
                translationY = dragUpY.value * 0.45f
            }
            .shadow(
                elevation = if (isDark) 12.dp else 6.dp,
                shape = pillShape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.16f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.16f)
            )
            .raqeemBackdropBlur(
                shape = pillShape,
                tintColor = pillTint,
                tintAlpha = if (isDark) 0.84f else 0.90f,
                preferOverlaySource = true
            )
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
                                -swipeThresholdPx * 1.45f,
                                swipeThresholdPx * 1.45f
                            )
                            dragX.snapTo(clamped)
                        }
                    }
                )
            }
            .pointerInput(expandThresholdPx) {
                val velocityTracker = VelocityTracker()
                var cumulativeY = 0f
                detectVerticalDragGestures(
                    onDragStart = {
                        cumulativeY = 0f
                        velocityTracker.resetTracking()
                    },
                    onVerticalDrag = { change, dragAmount ->
                        cumulativeY += dragAmount
                        velocityTracker.addPosition(change.uptimeMillis, Offset(0f, cumulativeY))
                        val next = (dragUpY.value + dragAmount).coerceIn(-expandThresholdPx * 2.0f, 0f)
                        if (next < 0f || dragAmount < 0f) {
                            change.consume()
                            scope.launch { dragUpY.snapTo(next) }
                        }
                    },
                    onDragEnd = {
                        val velY = velocityTracker.calculateVelocity().y
                        val shouldExpand = dragUpY.value <= -expandThresholdPx || velY <= -expandFlingVelocityPx
                        scope.launch {
                            dragUpY.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 440f))
                        }
                        if (shouldExpand) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestExpand()
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragUpY.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 440f))
                        }
                    }
                )
            }
    ) {
        // Inner-content horizontal swipe-to-skip (outer frosted glass pill remains anchored!)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val dx = dragX.value
                    translationX = dx
                    alpha = (1f - (abs(dx) / (swipeThresholdPx * 2.6f)).coerceIn(0f, 0.36f))
                }
                .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Unobscured crisp 46.dp squircle cover artwork
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                MochyArtworkImage(
                    track = track,
                    contentDescription = track.titleAr,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Title & artist with RTL-aware trailing edge fade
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .mochyTrailingFade(16.dp)
                        .basicMarquee(initialDelayMillis = 3000, velocity = 30.dp)
                )
                Text(
                    text = track.artistAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CairoFontFamily),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .mochyTrailingFade(14.dp)
                )
            }

            // Frameless Play/Pause + Next glyphs (LTR audio order, 0.86f press shrink)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val playInteraction = remember { MutableInteractionSource() }
                    val playPressed by playInteraction.collectIsPressedAsState()
                    val playScale by animateFloatAsState(
                        targetValue = if (playPressed) 0.86f else 1f,
                        animationSpec = spring(dampingRatio = 0.60f, stiffness = 520f),
                        label = "miniPlayScale"
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = playInteraction,
                                indication = null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTogglePauseResume()
                                }
                            )
                    ) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(
                                color = colorScheme.primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(19.dp)
                            )
                        } else {
                            AnimatedContent(
                                targetState = audioState.isPlaying,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.6f, animationSpec = spring(0.6f, 480f)) + fadeIn(tween(110))) togetherWith
                                        (scaleOut(targetScale = 0.6f, animationSpec = tween(90)) + fadeOut(tween(90)))
                                },
                                label = "miniPlaySwap"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (playing) "إيقاف مؤقت" else "تشغيل",
                                    tint = colorScheme.onSurface,
                                    modifier = Modifier
                                        .size(27.dp)
                                        .graphicsLayer {
                                            scaleX = playScale
                                            scaleY = playScale
                                        }
                                )
                            }
                        }
                    }

                    val nextInteraction = remember { MutableInteractionSource() }
                    val nextPressed by nextInteraction.collectIsPressedAsState()
                    val nextScale by animateFloatAsState(
                        targetValue = if (nextPressed) 0.86f else 1f,
                        animationSpec = spring(dampingRatio = 0.60f, stiffness = 520f),
                        label = "miniNextScale"
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = nextInteraction,
                                indication = null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onNextTrack()
                                }
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "المقطع التالي",
                            tint = colorScheme.onSurface.copy(alpha = 0.86f),
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    scaleX = nextScale
                                    scaleY = nextScale
                                }
                        )
                    }
                }
            }
        }

        // Slim 2.dp bottom accent progress bar
        MiniPlayerHairlineProgress(
            timelineFlow = timelineFlow,
            activeColor = colorScheme.primary,
            trackColor = colorScheme.onSurface.copy(alpha = 0.08f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(2.dp)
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
// 3. Sleek Floating Top Player Handle + Subtle Optional Active Status Pill
// =========================================================================

@Composable
private fun MochyPlayerHandle(
    interactionTick: Int,
    isDragging: Boolean,
    dragFraction: Float,
    tint: Color,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var awake by remember { mutableStateOf(true) }

    LaunchedEffect(interactionTick, isPressed, isDragging) {
        awake = true
        if (!isPressed && !isDragging) {
            delay(4_000L)
            awake = false
        }
    }

    val handleAlpha by animateFloatAsState(
        targetValue = if (awake || isPressed || isDragging) 0.72f else 0.30f,
        animationSpec = tween(durationMillis = 520),
        label = "playerHandleAlpha"
    )
    val bendProgress by animateFloatAsState(
        targetValue = when {
            isDragging -> (0.35f + dragFraction * 0.65f).coerceIn(0f, 1f)
            isPressed -> 0.55f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 460f),
        label = "playerHandleBend"
    )

    val curvePath = remember { Path() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(136.dp)
            .height(28.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onCollapse
            )
    ) {
        Canvas(
            modifier = Modifier
                .width(96.dp)
                .height(14.dp)
        ) {
            val strokePx = 4.5.dp.toPx()
            val halfStroke = strokePx / 2f
            val baseY = size.height * 0.36f
            val dipPx = 6.5.dp.toPx() * bendProgress
            curvePath.reset()
            curvePath.moveTo(halfStroke, baseY)
            curvePath.quadraticTo(
                size.width * 0.5f,
                baseY + dipPx,
                size.width - halfStroke,
                baseY
            )
            drawPath(
                path = curvePath,
                color = tint.copy(alpha = handleAlpha),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun MochyFloatingTopStatusPill(
    sleepTimerRemainingFlow: StateFlow<Int>,
    sleepAtEndOfTrack: Boolean,
    speedModified: Boolean,
    playbackSpeed: Float,
    palette: PlayerChromePalette,
    onOpenSleepTimer: () -> Unit,
    onOpenSpeedPitch: () -> Unit
) {
    val remainingSec by sleepTimerRemainingFlow.collectAsStateWithLifecycle()
    val sleepActive = remainingSec > 0 || sleepAtEndOfTrack
    val visible = sleepActive || speedModified

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.90f, animationSpec = tween(200)),
        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.90f, animationSpec = tween(160))
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 2.dp)
        ) {
            if (sleepActive) {
                Surface(
                    onClick = onOpenSleepTimer,
                    shape = CircleShape,
                    color = palette.glassFill,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bedtime,
                            contentDescription = "مؤقت النوم",
                            tint = palette.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (remainingSec > 0) formatMochyTimeAr(remainingSec * 1_000L) else "نهاية المقطع",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.fgPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            if (speedModified) {
                Surface(
                    onClick = onOpenSpeedPitch,
                    shape = CircleShape,
                    color = palette.glassFill,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = "سرعة التشغيل",
                            tint = palette.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${formatSpeedArabic(playbackSpeed)}×",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CairoFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.fgPrimary,
                            maxLines = 1
                        )
                    }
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
    accentColor: Color,
    onDoubleTapLike: () -> Unit,
    onSwipeNext: () -> Unit,
    onSwipePrevious: () -> Unit,
    onLongPressStudio: () -> Unit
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
        accentColor = accentColor,
        onDoubleTapLike = onDoubleTapLike,
        onSwipeNext = onSwipeNext,
        onSwipePrevious = onSwipePrevious,
        onLongPressStudio = onLongPressStudio
    )
}

// =========================================================================
// 4. Refined Mochy Song Info Row
//    - Unified 28.dp margins, inline outlined codec badge beside title
//    - RTL-aware trailing edge fade + calm marquee (3000ms delay, 30.dp/s)
//    - Borderless 36.dp frosted Like & Chevron circles (inner-only 0.86f press)
//    - Tapping Title / Artist opens Stream Info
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
    onChevronPositioned: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (quickMenuOpen) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "quickMenuChevronRot"
    )
    val heartBeatScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.08f else 1.0f,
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

    val metaInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(
                    interactionSource = metaInteraction,
                    indication = null,
                    onClick = onOpenStreamInfo
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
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
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .mochyTrailingFade(18.dp)
                        .basicMarquee(initialDelayMillis = 3000, velocity = 30.dp)
                )

                // Sleek borderless GPU-blurred codec pill inline beside title
                Box(
                    modifier = Modifier
                        .raqeemBackdropBlur(
                            shape = RoundedCornerShape(6.dp),
                            tintColor = palette.pillFill,
                            tintAlpha = if (palette.isLightSurface) 0.42f else 0.20f,
                            preferOverlaySource = true
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = codecLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = palette.fgSecondary,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = track.artistAr,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = palette.fgSecondary,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .mochyTrailingFade(16.dp)
                    .basicMarquee(initialDelayMillis = 3000, velocity = 30.dp)
            )
        }

        // Borderless 38.dp live-artwork GPU-blurred Like circle
        val likeInteraction = remember { MutableInteractionSource() }
        val likePressed by likeInteraction.collectIsPressedAsState()
        val likePressScale by animateFloatAsState(
            targetValue = if (likePressed) 0.86f else 1f,
            animationSpec = spring(dampingRatio = 0.58f, stiffness = 520f),
            label = "likePressScale"
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .raqeemBackdropBlur(
                    shape = CircleShape,
                    tintColor = if (isFavorite) HeartFavoriteRed else palette.pillFill,
                    tintAlpha = if (isFavorite) 0.26f else if (palette.isLightSurface) 0.44f else 0.20f,
                    preferOverlaySource = true
                )
                .clickable(
                    interactionSource = likeInteraction,
                    indication = null,
                    onClick = onToggleFavorite
                )
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                tint = if (isFavorite) HeartFavoriteRed else palette.fgPrimary,
                modifier = Modifier
                    .size(19.dp)
                    .graphicsLayer {
                        val s = heartBeatScale * likePressScale
                        scaleX = s
                        scaleY = s
                    }
            )
        }

        // Borderless 38.dp live-artwork GPU-blurred Rotating Chevron circle
        val chevronInteraction = remember { MutableInteractionSource() }
        val chevronPressed by chevronInteraction.collectIsPressedAsState()
        val chevronPressScale by animateFloatAsState(
            targetValue = if (chevronPressed) 0.86f else 1f,
            animationSpec = spring(dampingRatio = 0.58f, stiffness = 520f),
            label = "chevronPressScale"
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .onGloballyPositioned { onChevronPositioned(it.boundsInRoot()) }
                .raqeemBackdropBlur(
                    shape = CircleShape,
                    tintColor = if (quickMenuOpen) palette.accent else palette.pillFill,
                    tintAlpha = if (quickMenuOpen) 0.30f else if (palette.isLightSurface) 0.44f else 0.20f,
                    preferOverlaySource = true
                )
                .clickable(
                    interactionSource = chevronInteraction,
                    indication = null,
                    onClick = onToggleQuickMenu
                )
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "قائمة الإجراءات السريعة",
                tint = if (quickMenuOpen) palette.accent else palette.fgPrimary,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                        scaleX = chevronPressScale
                        scaleY = chevronPressScale
                        rotationZ = chevronRotation
                    }
            )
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
    if (isLiveStream) return "مباشر"
    val cleanCodec = codec?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotEmpty() }
    val cleanBitrate = bitrateKbps?.takeIf { it > 0 }
    return when {
        cleanCodec != null && cleanBitrate != null -> "$cleanCodec ${toArabicDigits(cleanBitrate)}k"
        cleanCodec != null -> cleanCodec
        isDownloaded -> "محفوظ"
        isLocal -> "محلي"
        else -> "MP3"
    }
}

// =========================================================================
// 5. Anchored Floating Frosted Bubble Menu (MochyExpandMenuOverlay)
//    - Rises upward from chevron anchor (RTL-aware: labels extend inward)
//    - Inline toggles (stay open): Shuffle, Repeat, Favorite, Download (with cancel!)
//    - Sheet openers (close & open): Speed & Pitch, Sleep Timer, Audio Lab,
//      Player Studio, Add to Playlist, Start Radio, Track/Stream Info
// =========================================================================

private data class ExpandBubbleAction(
    val label: String,
    val icon: ImageVector,
    val highlighted: Boolean = false,
    val onClick: () -> Unit
)

@Composable
private fun MochyExpandMenuOverlay(
    track: AudioTrackItem,
    audioState: AudioPlaybackState,
    shuffleEnabled: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    anchorBoundsInRoot: Rect?,
    overlayOriginInRoot: Offset,
    overlaySizePx: IntSize,
    palette: PlayerChromePalette,
    onDismiss: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadTrack: () -> Unit,
    onOpenSpeedPitch: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenAudioLab: () -> Unit,
    onOpenPlayerStudio: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onStartRadio: () -> Unit,
    onOpenStreamInfo: () -> Unit,
    onOpenCarMode: () -> Unit = {},
    onOpenAbLoop: () -> Unit = {},
    onOpenBookmarks: () -> Unit = {},
    onOpenReader: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val dismissInteraction = remember { MutableInteractionSource() }

    val bottomSpaceDp = remember(anchorBoundsInRoot, overlayOriginInRoot, overlaySizePx, density) {
        if (anchorBoundsInRoot != null && overlaySizePx.height > 0) {
            val chevronTopLocal = (anchorBoundsInRoot.top - overlayOriginInRoot.y).coerceAtLeast(0f)
            val fromBottomPx = (overlaySizePx.height - chevronTopLocal).coerceAtLeast(0f)
            with(density) { fromBottomPx.toDp() } + 10.dp
        } else {
            210.dp
        }
    }

    val sheetActions = buildList {
        add(ExpandBubbleAction("وضع القيادة الآمن", Icons.Rounded.DirectionsCar, onClick = onOpenCarMode))
        if (!track.isLiveStream) {
            add(
                ExpandBubbleAction(
                    label = "تكرار مقطع محدد (A–B)",
                    icon = Icons.Rounded.Repeat,
                    highlighted = audioState.abLoop.isActive,
                    onClick = onOpenAbLoop
                )
            )
            add(
                ExpandBubbleAction(
                    label = "العلامات الزمنية والملاحظات",
                    icon = Icons.Rounded.Bookmarks,
                    onClick = onOpenBookmarks
                )
            )
        }
        if (onOpenReader != null) {
            add(
                ExpandBubbleAction(
                    label = if (track.duaId != null) "فتح نص الدعاء الكامل" else "فتح نص السورة في المصحف",
                    icon = Icons.Rounded.MenuBook,
                    highlighted = true,
                    onClick = onOpenReader
                )
            )
        }
        add(ExpandBubbleAction("معلومات المقطع والصوت", Icons.Filled.Info, onClick = onOpenStreamInfo))
        add(ExpandBubbleAction("بدء راديو مشابه", Icons.Filled.Radio, onClick = onStartRadio))
        add(ExpandBubbleAction("إضافة لقائمة تشغيل", Icons.AutoMirrored.Filled.PlaylistAdd, onClick = onAddToPlaylist))
        add(ExpandBubbleAction("مختبر الصوت والمعادل", Icons.Filled.GraphicEq, onClick = onOpenAudioLab))
        add(
            ExpandBubbleAction(
                label = "مؤقت النوم",
                icon = Icons.Filled.Bedtime,
                highlighted = audioState.sleepTimerMinutes > 0 || audioState.sleepAtEndOfTrack,
                onClick = onOpenSleepTimer
            )
        )
        add(
            ExpandBubbleAction(
                label = "السرعة وطبقة الصوت",
                icon = Icons.Filled.Speed,
                highlighted = abs(audioState.playbackSpeed - 1.0f) > 0.01f || abs(audioState.pitchSemitones) > 0.05f,
                onClick = onOpenSpeedPitch
            )
        )
        add(ExpandBubbleAction("تخصيص المشغّل", Icons.Filled.Palette, onClick = onOpenPlayerStudio))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Soft backdrop dim scrim (tap anywhere outside to dismiss)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (palette.isLightSurface) 0.24f else 0.46f))
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    onClick = onDismiss
                )
        )

        // Anchored rising bubble stack aligned to chevron's End edge (left in RTL, right in LTR)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .statusBarsPadding()
                .padding(
                    top = 12.dp,
                    start = 24.dp,
                    end = 28.dp,
                    bottom = bottomSpaceDp
                )
                .verticalScroll(rememberScrollState(), reverseScrolling = true),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Sheet-opener bubbles rise upward from index 1..N (top item enters last)
            sheetActions.forEachIndexed { idx, action ->
                val staggerFromBottom = sheetActions.size - idx
                StaggeredFloatingBubble(staggerIndex = staggerFromBottom) {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            action.onClick()
                        },
                        shape = CircleShape,
                        color = Color.Transparent,
                        shadowElevation = if (palette.isLightSurface) 8.dp else 12.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .raqeemBackdropBlur(
                                    shape = CircleShape,
                                    tintColor = palette.bubbleFill,
                                    tintAlpha = if (palette.isLightSurface) 0.76f else 0.62f,
                                    preferOverlaySource = true
                                )
                                .padding(start = 15.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            // Label extends inward toward center; icon aligns directly above the chevron
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = if (action.highlighted) palette.accent else palette.fgPrimary,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.label,
                                tint = if (action.highlighted) palette.accent else palette.fgPrimary.copy(alpha = 0.88f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Inline Quick-Toggle Dock (index 0 — closest to chevron & thumb; stays OPEN on tap!)
            StaggeredFloatingBubble(staggerIndex = 0) {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    shadowElevation = if (palette.isLightSurface) 10.dp else 14.dp
                ) {
                    Row(
                        modifier = Modifier
                            .raqeemBackdropBlur(
                                shape = CircleShape,
                                tintColor = palette.bubbleFill,
                                tintAlpha = if (palette.isLightSurface) 0.78f else 0.64f,
                                preferOverlaySource = true
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Download / Cancel Download toggle (hidden for live/local)
                        if (!track.isLocal && !track.isLiveStream) {
                            ExpandInlineToggleButton(
                                active = isDownloaded || downloadProgress != null,
                                accentColor = palette.accent,
                                inactiveColor = palette.fgPrimary,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDownloadTrack()
                                }
                            ) {
                                if (downloadProgress != null) {
                                    Box(contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(
                                            progress = { downloadProgress.coerceIn(0f, 1f) },
                                            color = palette.accent,
                                            trackColor = palette.seekInactive,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "إلغاء التحميل",
                                            tint = palette.accent,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (isDownloaded) Icons.Filled.CloudDone else Icons.Filled.CloudDownload,
                                        contentDescription = if (isDownloaded) "محفوظ محلياً" else "حفظ بدون إنترنت",
                                        tint = if (isDownloaded) palette.accent else palette.fgPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }

                        // Favorite inline toggle
                        ExpandInlineToggleButton(
                            active = isFavorite,
                            accentColor = HeartFavoriteRed,
                            inactiveColor = palette.fgPrimary,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite()
                            }
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                                tint = if (isFavorite) HeartFavoriteRed else palette.fgPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Repeat inline toggle
                        val repeatActive = audioState.repeatMode != AudioRepeatMode.OFF
                        val repeatIcon = when (audioState.repeatMode) {
                            AudioRepeatMode.INFINITE, AudioRepeatMode.THREE, AudioRepeatMode.FIVE -> Icons.Filled.RepeatOne
                            else -> Icons.Filled.Repeat
                        }
                        ExpandInlineToggleButton(
                            active = repeatActive,
                            accentColor = palette.accent,
                            inactiveColor = palette.fgPrimary,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCycleRepeat()
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = repeatIcon,
                                    contentDescription = audioState.repeatMode.labelAr,
                                    tint = if (repeatActive) palette.accent else palette.fgPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                                if (audioState.repeatMode == AudioRepeatMode.THREE || audioState.repeatMode == AudioRepeatMode.FIVE) {
                                    Text(
                                        text = audioState.repeatMode.shortBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = palette.accent,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .offset(x = 4.dp, y = 4.dp)
                                    )
                                }
                            }
                        }

                        // Shuffle inline toggle
                        ExpandInlineToggleButton(
                            active = shuffleEnabled,
                            accentColor = palette.accent,
                            inactiveColor = palette.fgPrimary,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleShuffle()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = "تشغيل عشوائي",
                                tint = if (shuffleEnabled) palette.accent else palette.fgPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaggeredFloatingBubble(
    staggerIndex: Int,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val density = LocalDensity.current
    val slideOffsetPx = with(density) { 20.dp.toPx() }

    LaunchedEffect(Unit) {
        delay(staggerIndex * 22L)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.74f, stiffness = 460f)
        )
    }

    Box(
        modifier = Modifier.graphicsLayer {
            val p = progress.value.coerceIn(0f, 1.1f)
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * slideOffsetPx
            val s = 0.84f + 0.16f * p
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}

@Composable
private fun ExpandInlineToggleButton(
    active: Boolean,
    accentColor: Color,
    inactiveColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 520f),
        label = "inlineToggleScale"
    )
    val bg by animateColorAsState(
        targetValue = if (active) accentColor.copy(alpha = 0.18f) else inactiveColor.copy(alpha = 0.0f),
        animationSpec = tween(180),
        label = "inlineToggleBg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        content()
    }
}

// =========================================================================
// 6. Isolated Seek Bar Leaf Composable (Zero Backdrop / Cover Recompositions)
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
// 7. Refined Mochy Flagship Transport Row
//    - CLASSIC_THREE: Frameless 44.dp Play/Pause glyph (NO circle bg)
//    - TEN_SECONDS / QUEUE_REPEAT: Crisp 60.dp circle + animated ±10s / Queue & Repeat w/ 4.dp dot
//    - Floating hold-speed ٢× / ٠٫٥× Alignment.TopCenter overlay (ZERO layout shift!)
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
    val scope = rememberCoroutineScope()
    var localHoldSpeed by remember { mutableStateOf<Float?>(null) }
    val activeHoldFactor = audioState.holdSpeedFactor ?: localHoldSpeed

    val replayNudge = remember { Animatable(0f) }
    val forwardNudge = remember { Animatable(0f) }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Standard LTR audio transport direction: Prev left, Play/Pause center, Next right
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Far-left slot for 5-button layouts
                when (layout) {
                    MochyTransportLayout.CLASSIC_THREE -> Unit

                    MochyTransportLayout.TEN_SECONDS -> {
                        PressShrinkIconSlot(
                            sizeDp = 44,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSeekByDeltaMs(-10_000L)
                                scope.launch {
                                    replayNudge.snapTo(-28f)
                                    replayNudge.animateTo(0f, spring(dampingRatio = 0.50f, stiffness = 420f))
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay10,
                                contentDescription = "ترجيع ١٠ ثوانٍ",
                                tint = palette.fgPrimary,
                                modifier = Modifier
                                    .size(26.dp)
                                    .graphicsLayer { rotationZ = replayNudge.value }
                            )
                        }
                    }

                    MochyTransportLayout.QUEUE_REPEAT -> {
                        Box(contentAlignment = Alignment.Center) {
                            PressShrinkIconSlot(
                                sizeDp = 44,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenQueue()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                    contentDescription = "قائمة التشغيل",
                                    tint = if (hasQueueItems) palette.fgPrimary else palette.fgSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            if (hasQueueItems) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 2.dp)
                                        .size(4.dp)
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

                // Hero Play / Pause button (CLASSIC_THREE frameless 44.dp glyph vs 60.dp circle)
                val playInteraction = remember { MutableInteractionSource() }
                val playPressed by playInteraction.collectIsPressedAsState()
                val playPressScale by animateFloatAsState(
                    targetValue = if (playPressed) 0.86f else 1.0f,
                    animationSpec = spring(dampingRatio = 0.56f, stiffness = 520f),
                    label = "heroPlayPressScale"
                )

                if (layout == MochyTransportLayout.CLASSIC_THREE) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = playInteraction,
                                indication = null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTogglePauseResume()
                                }
                            )
                    ) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(
                                color = palette.fgPrimary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(30.dp)
                            )
                        } else {
                            AnimatedContent(
                                targetState = audioState.isPlaying,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.55f, animationSpec = spring(0.56f, 460f)) + fadeIn(tween(110))) togetherWith
                                        (scaleOut(targetScale = 0.55f, animationSpec = tween(90)) + fadeOut(tween(90)))
                                },
                                label = "classicPlaySwap"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (playing) "إيقاف مؤقت" else "تشغيل",
                                    tint = palette.fgPrimary,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .graphicsLayer {
                                            scaleX = playPressScale
                                            scaleY = playPressScale
                                        }
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePauseResume()
                        },
                        interactionSource = playInteraction,
                        shape = CircleShape,
                        color = palette.playBtnBg,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(60.dp)
                            .graphicsLayer {
                                scaleX = playPressScale
                                scaleY = playPressScale
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (audioState.isBuffering) {
                                CircularProgressIndicator(
                                    color = palette.playBtnFg,
                                    strokeWidth = 2.8.dp,
                                    modifier = Modifier.size(26.dp)
                                )
                            } else {
                                AnimatedContent(
                                    targetState = audioState.isPlaying,
                                    transitionSpec = {
                                        (scaleIn(initialScale = 0.55f, animationSpec = spring(0.56f, 460f)) + fadeIn(tween(110))) togetherWith
                                            (scaleOut(targetScale = 0.55f, animationSpec = tween(90)) + fadeOut(tween(90)))
                                    },
                                    label = "circlePlaySwap"
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (playing) "إيقاف مؤقت" else "تشغيل",
                                        tint = palette.playBtnFg,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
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
                        PressShrinkIconSlot(
                            sizeDp = 44,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSeekByDeltaMs(10_000L)
                                scope.launch {
                                    forwardNudge.snapTo(28f)
                                    forwardNudge.animateTo(0f, spring(dampingRatio = 0.50f, stiffness = 420f))
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forward10,
                                contentDescription = "تقديم ١٠ ثوانٍ",
                                tint = palette.fgPrimary,
                                modifier = Modifier
                                    .size(26.dp)
                                    .graphicsLayer { rotationZ = forwardNudge.value }
                            )
                        }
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

        // Floating hold-speed overlay (Alignment.TopCenter with negative offset -> ZERO layout shift!)
        AnimatedVisibility(
            visible = activeHoldFactor != null,
            enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.85f, animationSpec = tween(140)),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.85f, animationSpec = tween(140)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-30).dp)
        ) {
            val factor = activeHoldFactor ?: 1f
            Surface(
                shape = CircleShape,
                color = palette.accent,
                shadowElevation = 6.dp
            ) {
                Text(
                    text = "${formatSpeedArabic(factor)}×",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    ),
                    color = palette.onAccent,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun PressShrinkIconSlot(
    sizeDp: Int,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1.0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 520f),
        label = "transportPressShrink"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .raqeemBackdropBlur(
                shape = CircleShape,
                tintColor = MaterialTheme.colorScheme.surface,
                tintAlpha = 0.22f,
                preferOverlaySource = true
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        content()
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
        targetValue = if (pressed) 0.86f else 1.0f,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 520f),
        label = "holdBtnScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .raqeemBackdropBlur(
                shape = CircleShape,
                tintColor = MaterialTheme.colorScheme.surface,
                tintAlpha = 0.24f,
                preferOverlaySource = true
            )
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
    Box(contentAlignment = Alignment.Center) {
        PressShrinkIconSlot(sizeDp = 44, onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = repeatMode.labelAr,
                tint = if (active) palette.accent else palette.fgSecondary,
                modifier = Modifier.size(23.dp)
            )
        }
        if (active) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
            )
        }
    }
}

// =========================================================================
// 8. Refined Flush Bottom Bar Modes:
//    A) CARD_STACK: Bottom-bleeding whisper-glass peeking deck (52.dp + navBar bleed,
//       zero bottom border, 24.dp top corners, 8.dp back peek at 0.94f, swipe-up-to-flip!)
//    B) VOLUME_PILLS: Custom Canvas expanding rubber-band volume capsule (7.dp -> 12.dp)
//       + compact 2-pill row (المعادل + split الكلمات | القائمة PagesPill)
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
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val flipThresholdPx = with(density) { 26.dp.toPx() }
    val flipDragY = remember { Animatable(0f) }
    val latestOnFlip by rememberUpdatedState(onFlipCard)

    val topShape = remember { RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 0.dp, bottomEnd = 0.dp) }
    val backFill = if (palette.isLightSurface) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f)
    } else {
        Color.White.copy(alpha = 0.08f)
    }
    val frontFill = if (palette.isLightSurface) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
    } else {
        Color.White.copy(alpha = 0.13f)
    }
    val topEdgeStroke = if (palette.isLightSurface) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    } else {
        Color.White.copy(alpha = 0.22f)
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Back peeking card (peeks 8.dp above front card at 0.94f width scale, dissolves smoothly behind front glass)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(22.dp)
                .graphicsLayer {
                    scaleX = 0.94f
                    alpha = 0.85f
                }
                .clip(topShape)
                .background(
                    Brush.verticalGradient(
                        0.0f to backFill,
                        0.45f to backFill.copy(alpha = backFill.alpha * 0.55f),
                        1.0f to Color.Transparent
                    )
                )
                .drawTopRoundedSpecularEdge(cornerRadiusDp = 24f, color = topEdgeStroke.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFlipCard
                )
        )

        // Front bottom-bleeding frosted GPU-blurred card (52.dp visible + navigationBarsPadding bleed)
        Column(
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = flipDragY.value.coerceIn(-22f, 8f)
                }
                .raqeemBackdropBlur(
                    shape = topShape,
                    tintColor = if (palette.isLightSurface) MaterialTheme.colorScheme.surface else Color(0xFF141B24),
                    tintAlpha = if (palette.isLightSurface) 0.72f else 0.44f,
                    preferOverlaySource = true
                )
                .clickable {
                    if (frontCard == BottomStackCard.LYRICS) onOpenLyrics() else onOpenQueue()
                }
                .pointerInput(flipThresholdPx) {
                    var totalDragY = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalDragY = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            totalDragY += dragAmount
                            scope.launch {
                                flipDragY.snapTo((flipDragY.value + dragAmount * 0.45f).coerceIn(-36f, 14f))
                            }
                        },
                        onDragEnd = {
                            if (totalDragY <= -flipThresholdPx) {
                                latestOnFlip()
                            }
                            scope.launch {
                                flipDragY.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = 460f))
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                flipDragY.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = 460f))
                            }
                        }
                    )
                }
        ) {
            AnimatedContent(
                targetState = frontCard,
                transitionSpec = {
                    (slideInVertically(tween(220)) { it / 2 } + fadeIn(tween(200))) togetherWith
                        (slideOutVertically(tween(180)) { -it / 2 } + fadeOut(tween(160)))
                },
                label = "mochyCardStackFlip"
            ) { card ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (card == BottomStackCard.LYRICS) {
                        Icon(
                            imageVector = Icons.Filled.Lyrics,
                            contentDescription = "النص والكلمات المتزامنة",
                            tint = palette.fgSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        LivePeekingLyricLine(
                            lines = lyricsResult?.lines.orEmpty(),
                            isTimeSynced = lyricsResult?.isTimeSynced == true,
                            isLoading = lyricsLoading,
                            timelineFlow = timelineFlow,
                            textColor = palette.fgPrimary,
                            mutedColor = palette.fgSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        if (nextTrack != null) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(7.dp))
                            ) {
                                MochyArtworkImage(
                                    track = nextTrack,
                                    contentDescription = nextTrack.titleAr,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "قائمة التشغيل",
                                tint = palette.fgSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        val queueTicker = remember(nextTrack, queueCount, palette.fgPrimary, palette.fgSecondary) {
                            buildAnnotatedString {
                                if (nextTrack != null) {
                                    withStyle(SpanStyle(color = palette.fgSecondary, fontWeight = FontWeight.Medium)) {
                                        append("التالي • ")
                                    }
                                    withStyle(SpanStyle(color = palette.fgPrimary, fontWeight = FontWeight.SemiBold)) {
                                        append(nextTrack.titleAr)
                                    }
                                } else {
                                    withStyle(SpanStyle(color = palette.fgSecondary, fontWeight = FontWeight.Medium)) {
                                        append("قائمة التشغيل • ${toArabicDigits(queueCount)} مقطع")
                                    }
                                }
                            }
                        }
                        Text(
                            text = queueTicker,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bottom-bleed spacer inside whisper-glass container so glass flows cleanly behind gesture nav bar
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

private fun Modifier.drawTopRoundedSpecularEdge(
    cornerRadiusDp: Float,
    color: Color
): Modifier = this.drawWithContent {
    drawContent()
    val r = cornerRadiusDp.dp.toPx()
    val strokePx = 0.75.dp.toPx()
    val half = strokePx / 2f
    val path = Path().apply {
        moveTo(half, r)
        quadraticTo(half, half, r, half)
        lineTo(size.width - r, half)
        quadraticTo(size.width - half, half, size.width - half, r)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokePx, cap = StrokeCap.Round)
    )
}

@Composable
private fun LivePeekingLyricLine(
    lines: List<SyncedTextLine>,
    isTimeSynced: Boolean,
    isLoading: Boolean,
    timelineFlow: StateFlow<AudioTimelineState>,
    textColor: Color,
    mutedColor: Color,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        Text(
            text = "جاري جلب النص المتزامن…",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
            color = mutedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
        return
    }
    if (lines.isEmpty()) {
        Text(
            text = "اضغط لعرض النص أو تفاصيل المقطع",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
            color = mutedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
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

    AnimatedContent(
        targetState = activeText,
        transitionSpec = {
            (slideInVertically(tween(240)) { it / 2 } + fadeIn(tween(220))) togetherWith
                (slideOutVertically(tween(180)) { -it / 2 } + fadeOut(tween(160)))
        },
        label = "rollingLyricTicker",
        modifier = modifier
    ) { lineText ->
        Text(
            text = lineText,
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
}

@Composable
private fun MochyVolumeAndActionPillsBar(
    dspActive: Boolean,
    palette: PlayerChromePalette,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenAudioLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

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
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    val stretchPx = remember { Animatable(0f) }
    val maxStretchPx = with(density) { 10.dp.toPx() }

    LaunchedEffect(audioManager, maxVolume) {
        while (isActive) {
            if (!isAdjustingVolume && audioManager != null) {
                val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                volumeFraction = (cur.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
            }
            delay(700L)
        }
    }

    val capsuleHeight by animateDpAsState(
        targetValue = if (isAdjustingVolume) 12.dp else 7.dp,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 460f),
        label = "volumeCapsuleHeight"
    )
    val lowIconScale by animateFloatAsState(
        targetValue = if (isAdjustingVolume && volumeFraction < 0.25f) 1.18f else 1.0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
        label = "volLowIconScale"
    )
    val highIconScale by animateFloatAsState(
        targetValue = if (isAdjustingVolume && volumeFraction > 0.75f) 1.18f else 1.0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
        label = "volHighIconScale"
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Custom Canvas Expanding Rubber-Band Volume Capsule (LTR so right always increases volume)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (volumeFraction <= 0.01f) {
                        Icons.AutoMirrored.Filled.VolumeOff
                    } else {
                        Icons.AutoMirrored.Filled.VolumeDown
                    },
                    contentDescription = "خفض الصوت",
                    tint = if (isAdjustingVolume) palette.fgPrimary else palette.fgSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer {
                            scaleX = lowIconScale
                            scaleY = lowIconScale
                        }
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                        .pointerInput(audioManager, maxVolume) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                isAdjustingVolume = true
                                var lastStep = -1

                                fun applyAtX(x: Float) {
                                    val w = trackWidthPx.coerceAtLeast(1f)
                                    val raw = x / w
                                    val clamped = raw.coerceIn(0f, 1f)
                                    volumeFraction = clamped
                                    val over = when {
                                        raw < 0f -> raw * w * 0.28f
                                        raw > 1f -> (raw - 1f) * w * 0.28f
                                        else -> 0f
                                    }.coerceIn(-maxStretchPx, maxStretchPx)
                                    scope.launch { stretchPx.snapTo(over) }

                                    val step = (clamped * maxVolume).roundToInt().coerceIn(0, maxVolume)
                                    if (step != lastStep) {
                                        lastStep = step
                                        runCatching {
                                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, step, 0)
                                        }
                                        if (step == 0 || step == maxVolume) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                }

                                applyAtX(down.position.x)
                                down.consume()

                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (change.changedToUpIgnoreConsumed()) {
                                            break
                                        }
                                        if (change.positionChanged()) {
                                            applyAtX(change.position.x)
                                            change.consume()
                                        }
                                    }
                                } finally {
                                    isAdjustingVolume = false
                                    scope.launch {
                                        stretchPx.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(dampingRatio = 0.46f, stiffness = 420f)
                                        )
                                    }
                                }
                            }
                        }
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(capsuleHeight)
                            .graphicsLayer {
                                val st = stretchPx.value
                                translationX = st * 0.48f
                                scaleX = 1f + (abs(st) / trackWidthPx.coerceAtLeast(1f)) * 0.14f
                            }
                            .clip(CircleShape)
                    ) {
                        val radius = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRoundRect(
                            color = palette.seekInactive,
                            size = size,
                            cornerRadius = radius
                        )
                        val fillW = (size.width * volumeFraction.coerceIn(0f, 1f))
                        if (fillW > 0.5f) {
                            drawRoundRect(
                                color = palette.fgPrimary,
                                size = Size(fillW, size.height),
                                cornerRadius = radius
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "رفع الصوت",
                    tint = if (isAdjustingVolume) palette.fgPrimary else palette.fgSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer {
                            scaleX = highIconScale
                            scaleY = highIconScale
                        }
                )
            }
        }

        // Compact 2-Pill Row: [المعادل / الصوت] + split [الكلمات | القائمة] PagesPill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pill 1: Audio Lab / Equalizer (borderless GPU backdrop blur)
            Surface(
                onClick = onOpenAudioLab,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .height(40.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .raqeemBackdropBlur(
                            shape = CircleShape,
                            tintColor = palette.glassFill,
                            tintAlpha = if (palette.isLightSurface) 0.62f else 0.28f,
                            preferOverlaySource = true
                        )
                        .padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "المعادل والصوت",
                        tint = if (dspActive) palette.accent else palette.fgPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "المعادل",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.fgPrimary,
                        maxLines = 1
                    )
                    if (dspActive) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(palette.accent)
                        )
                    }
                }
            }

            // Pill 2: Split PagesPill (الكلمات | القائمة)
            MochySplitPagesPill(
                activePage = null,
                palette = palette,
                onClickLyrics = onOpenLyrics,
                onClickQueue = onOpenQueue,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MochySplitPagesPill(
    activePage: PlayerOverlayPage?,
    palette: PlayerChromePalette,
    onClickLyrics: () -> Unit,
    onClickQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        modifier = modifier
            .height(40.dp)
            .raqeemBackdropBlur(
                shape = CircleShape,
                tintColor = palette.glassFill,
                tintAlpha = if (palette.isLightSurface) 0.62f else 0.28f,
                preferOverlaySource = true
            )
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val lyricsSelected = activePage == PlayerOverlayPage.LYRICS
            val queueSelected = activePage == PlayerOverlayPage.QUEUE

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (lyricsSelected) palette.accent.copy(alpha = 0.20f) else Color.Transparent)
                    .clickable(onClick = onClickLyrics)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lyrics,
                        contentDescription = "الكلمات",
                        tint = if (lyricsSelected) palette.accent else palette.fgPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "الكلمات",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (lyricsSelected) palette.accent else palette.fgPrimary,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(0.8.dp)
                    .height(18.dp)
                    .background(palette.glassBorder)
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (queueSelected) palette.accent.copy(alpha = 0.20f) else Color.Transparent)
                    .clickable(onClick = onClickQueue)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "القائمة",
                        tint = if (queueSelected) palette.accent else palette.fgPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "القائمة",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (queueSelected) palette.accent else palette.fgPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MochyOverlayPagesFooter(
    activePage: PlayerOverlayPage,
    palette: PlayerChromePalette,
    onSelectLyrics: () -> Unit,
    onSelectQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        MochySplitPagesPill(
            activePage = activePage,
            palette = palette,
            onClickLyrics = onSelectLyrics,
            onClickQueue = onSelectQueue,
            modifier = Modifier.fillMaxWidth(0.74f)
        )
    }
}

// =========================================================================
// 9. Seamless Overlay Mini Header (56.dp artwork, tap to collapse back!)
// =========================================================================

@Composable
private fun MochyOverlayMiniHeader(
    track: AudioTrackItem,
    subtitle: String,
    palette: PlayerChromePalette,
    onCollapseToPlayer: () -> Unit,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCollapseToPlayer
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                MochyArtworkImage(
                    track = track,
                    contentDescription = track.titleAr,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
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
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = CairoFontFamily),
                    color = palette.fgSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        trailing()
    }
}

// =========================================================================
// 10. Seamless Synced Lyrics Feed (Shared SeekBar & Transport + DstIn Fade
//     + Pure Typographic Focus + Collapsed Toggleable Timing-Offset Pill)
// =========================================================================

@Composable
private fun MochyLyricsFeedPanel(
    track: AudioTrackItem,
    lyricsResult: MochyLyricsEngine.LyricsResult?,
    lyricsLoading: Boolean,
    offsetMs: Long,
    timelineFlow: StateFlow<AudioTimelineState>,
    palette: PlayerChromePalette,
    onAdjustOffsetMs: (Long) -> Unit,
    onResetOffsetMs: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onCollapseToPlayer: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val isUserDragging by listState.interactionSource.collectIsDraggedAsState()
    var manualScrollPauseUntilMs by remember { mutableLongStateOf(0L) }
    var showOffsetControls by remember { mutableStateOf(false) }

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

    val offsetBadgeText = if (offsetMs == 0L) {
        "تزامن"
    } else {
        val sign = if (offsetMs > 0L) "+" else "-"
        val secVal = abs(offsetMs) / 1000f
        "$sign${toArabicDigits(String.format(Locale.US, "%.1f", secVal)).replace('.', '٫')}ث"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 56.dp mini artwork header (tap to collapse back to player)
        MochyOverlayMiniHeader(
            track = track,
            subtitle = lyricsResult?.providerAr?.let { "${track.artistAr} • $it" } ?: track.artistAr,
            palette = palette,
            onCollapseToPlayer = onCollapseToPlayer,
            trailing = {
                val shareContext = LocalContext.current
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (lines.isNotEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .raqeemBackdropBlur(
                                    shape = CircleShape,
                                    tintColor = palette.pillFill,
                                    tintAlpha = 0.56f,
                                    preferOverlaySource = true
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val body = lines.joinToString("\n") { it.textAr }
                                    com.example.service.ExportUtils.sharePlainText(
                                        shareContext,
                                        track.titleAr,
                                        "${track.titleAr} — ${track.artistAr}\n\n$body\n\n— ستوديو رقيم الصوتي"
                                    )
                                }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "مشاركة الكلمات",
                                tint = palette.fgPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        // Collapsed toggleable timing-offset pill
                        OffsetChip(
                            label = offsetBadgeText,
                            palette = palette,
                            highlighted = offsetMs != 0L || showOffsetControls,
                            onClick = { showOffsetControls = !showOffsetControls }
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .raqeemBackdropBlur(
                                shape = CircleShape,
                                tintColor = palette.pillFill,
                                tintAlpha = 0.56f,
                                preferOverlaySource = true
                            )
                            .clickable(onClick = onCollapseToPlayer)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "العودة للمشغّل",
                            tint = palette.fgPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        // Expandable timing offset stepper (collapsed by default)
        AnimatedVisibility(visible = showOffsetControls && lines.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OffsetChip(label = "-٠٫٥ث", palette = palette, onClick = { onAdjustOffsetMs(-500L) })
                Spacer(Modifier.width(8.dp))
                OffsetChip(
                    label = if (offsetMs == 0L) "٠ث" else offsetBadgeText,
                    palette = palette,
                    highlighted = offsetMs != 0L,
                    onClick = onResetOffsetMs
                )
                Spacer(Modifier.width(8.dp))
                OffsetChip(label = "+٠٫٥ث", palette = palette, onClick = { onAdjustOffsetMs(500L) })
            }
        }

        // Scrollable Synced Lyrics Feed with DstIn top/bottom vertical fade masks
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .mochyVerticalFadeMask(topFade = 24.dp, bottomFade = 28.dp),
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
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "لا تتوفر كلمات متزامنة لهذا المقطع حالياً",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = CairoFontFamily),
                            color = palette.fgPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "تظهر الكلمات والنصوص المتزامنة تلقائياً للمقاطع الداعمة لها.",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CairoFontFamily),
                            color = palette.fgSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(lines, key = { idx, line -> "${idx}_${line.timeMs ?: line.fraction}" }) { idx, line ->
                            val isActive = idx == activeIndex
                            val isPast = idx < activeIndex
                            val lineScale by animateFloatAsState(
                                targetValue = when {
                                    isActive -> 1.04f
                                    isPast -> 0.95f
                                    else -> 0.97f
                                },
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
                                label = "lyricScale$idx"
                            )
                            val lineAlpha by animateFloatAsState(
                                targetValue = when {
                                    isActive -> 1.0f
                                    isPast -> 0.25f
                                    else -> 0.46f
                                },
                                animationSpec = tween(260),
                                label = "lyricAlpha$idx"
                            )

                            val canSeek = !track.isLiveStream && (line.timeMs != null || timeline.durationMs > 0L)
                            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

                            // Pure Mochy typographic focus — NO tinted box behind active line!
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = lineScale
                                        scaleY = lineScale
                                        alpha = lineAlpha
                                        transformOrigin = TransformOrigin(if (isRtl) 1f else 0f, 0.5f)
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = canSeek
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val targetMs = line.timeMs ?: (line.fraction * timeline.durationMs).toLong()
                                        onSeekTo(targetMs.coerceAtLeast(0L))
                                    }
                                    .padding(vertical = 3.dp),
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
                                                else -> palette.fgPrimary.copy(alpha = 0.40f)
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
                                            fontSize = if (line.isBackgroundVocal) 19.sp else 25.sp,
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
                                                isActive -> 25.sp
                                                else -> 20.sp
                                            },
                                            lineHeight = if (isActive) 40.sp else 34.sp,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                            fontStyle = if (line.isBackgroundVocal) FontStyle.Italic else FontStyle.Normal
                                        ),
                                        color = palette.fgPrimary,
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
        color = if (highlighted) palette.accent.copy(alpha = 0.22f) else palette.pillFill,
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
// 11. Seamless Structured Queue Feed (Shared SeekBar & Transport + DstIn Fade
//     + Borderless 58.dp Rows + Clickable History Rows + Active Pill Highlight)
// =========================================================================

@Composable
private fun MochyQueueFeedPanel(
    currentTrack: AudioTrackItem,
    audioState: AudioPlaybackState,
    queue: AudioQueueState,
    palette: PlayerChromePalette,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onStartRadio: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onPlayHistoryTrack: (AudioTrackItem) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onClearQueueHistory: () -> Unit,
    onCollapseToPlayer: () -> Unit
) {
    val currentIdx = queue.currentIndex
    val autoplayStart = if (queue.autoplayStartIndex > currentIdx) queue.autoplayStartIndex else Int.MAX_VALUE

    val recentHistory = remember(queue.historyTracks, currentTrack.id) {
        queue.historyTracks.filter { it.id != currentTrack.id }.take(6)
    }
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

    Column(modifier = Modifier.fillMaxSize()) {
        // 56.dp mini artwork header (tap to collapse back to player)
        MochyOverlayMiniHeader(
            track = currentTrack,
            subtitle = "قائمة التشغيل • ${toArabicDigits(queue.tracks.size)} مقطع",
            palette = palette,
            onCollapseToPlayer = onCollapseToPlayer,
            trailing = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.pillFill)
                        .clickable(onClick = onCollapseToPlayer)
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "العودة للمشغّل",
                        tint = palette.fgPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        // Compact Queue Action Strip (Shuffle, Repeat, Similar Radio)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 2.dp),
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

        // Scrollable borderless transparent 58.dp rows with DstIn top/bottom vertical fade
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .mochyVerticalFadeMask(topFade = 18.dp, bottomFade = 24.dp)
        ) {
            // 1. Clickable History Section
            if (recentHistory.isNotEmpty()) {
                item(key = "sec_history") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "السجل السابق (${toArabicDigits(recentHistory.size)})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.fgSecondary
                        )
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onClearQueueHistory)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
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

                itemsIndexed(
                    items = recentHistory,
                    key = { idx, item -> "hist_${idx}_${item.id}" }
                ) { _, histTrack ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onPlayHistoryTrack(histTrack) }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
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
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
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
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "إعادة التشغيل",
                            tint = palette.fgSecondary.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. Now Playing Row (subtle pill highlight, zero heavy border)
            item(key = "sec_now_playing") {
                QueueSectionTitle("يعمل الآن", palette)
            }
            item(key = "now_playing_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accent.copy(alpha = if (palette.isLightSurface) 0.12f else 0.17f))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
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
                                fontSize = 16.5.sp,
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
                    QueueSectionTitle("التشغيل التلقائي (${toArabicDigits(radioUpcoming.size)})", palette)
                }
                itemsIndexed(
                    items = radioUpcoming,
                    key = { _, pair -> "radio_${pair.first}_${pair.second.id}" }
                ) { _, (queueIdx, item) ->
                    QueueTrackRow(
                        track = item,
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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

@Composable
private fun QueueSectionTitle(title: String, palette: PlayerChromePalette) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold
        ),
        color = palette.accent,
        modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)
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
        color = if (active) palette.accent.copy(alpha = 0.20f) else palette.pillFill,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) palette.accent else palette.fgPrimary,
                modifier = Modifier.size(14.dp)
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
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    palette: PlayerChromePalette,
    onPlay: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    // Borderless transparent 58.dp row with 44.dp art and compact controls
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onPlay)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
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

        // Compact subtle reorder & remove controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "تحريك للأعلى",
                    tint = if (canMoveUp) palette.fgSecondary else palette.fgSecondary.copy(alpha = 0.22f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "تحريك للأسفل",
                    tint = if (canMoveDown) palette.fgSecondary else palette.fgSecondary.copy(alpha = 0.22f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "إزالة من القائمة",
                    tint = palette.fgSecondary.copy(alpha = 0.78f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// =========================================================================
// 12. Focused Utility Modal Bottom Sheets (Universal Arabic Copy)
// =========================================================================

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
                text = "تفاصيل المقطع ومسار الصوت",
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
                        "السرعة وطبقة الصوت",
                        "${formatSpeedArabic(audioState.playbackSpeed)}× • ${toArabicDigits(audioState.pitchSemitones.roundToInt())} نصف نغمة"
                    )
                }
            }

            Text(
                text = "سلسلة المعالجة الصوتية الرقمية (64-bit DSP)",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )

            val dspStages = listOf(
                Triple("المعادل الترددي (Parametric EQ)", fxState.preset.labelAr, fxState.dspActive),
                Triple(
                    "الصدى المحيطي (Freeverb)",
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

    fun syncPerTrack(
        speed: Float = audioState.playbackSpeed,
        pitch: Float = audioState.pitchSemitones,
        preserve: Boolean = audioState.preservePitch
    ) {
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
                    text = "السرعة وطبقة الصوت",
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
                            text = "${formatSpeedArabic(audioState.playbackSpeed)}×",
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
                                Icon(Icons.Filled.Remove, contentDescription = "إبطاء ٠٫٠٥")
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
                                Icon(Icons.Filled.Add, contentDescription = "تسريع ٠٫٠٥")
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
                                text = "تمنع تغيّر طبقة الصوت عند تسريع أو إبطاء التشغيل",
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
                        Text("طبقة الصوت (Pitch)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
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
                        label = "متأنٍ ٠٫٨٥×",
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
                        label = "١٫٢٥×",
                        selected = abs(audioState.playbackSpeed - 1.25f) < 0.02f,
                        onClick = {
                            onPlaybackSpeedChange(1.25f)
                            syncPerTrack(speed = 1.25f)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SpeedPresetChip(
                        label = "١٫٥×",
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
                            text = "يحفظ السرعة وطبقة الصوت المخصصة لهذا المقطع وحده",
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
                    val cleanSubtitle = if (style == MochyCoverStyle.EDGE_TO_EDGE) {
                        "تغطية كاملة خلف الشريط العلوي مع تلاشي انسيابي ناعم"
                    } else {
                        style.subtitleAr
                    }
                    StudioOptionCard(
                        title = style.labelAr,
                        subtitle = cleanSubtitle,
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

private fun formatSpeedArabic(speed: Float): String =
    toArabicDigits(formatSpeedCompact(speed)).replace('.', '٫')
