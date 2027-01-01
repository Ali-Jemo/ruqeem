package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import com.example.ui.components.RaqeemGlassButton as Button
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.seed.DuasCatalog
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioTrackItem
import com.example.domain.DailyAmalEngine
import com.example.domain.MochyPlaylist
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.service.ExportUtils
import com.example.service.OfflineAudioDownloadManager
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private enum class ReaderPaperStyle(val labelAr: String, val bgColor: Color, val cardColor: Color, val textColor: Color) {
    PAPER("أبيض زمردي", Color(0xFFF6F9F7), Color(0xFFFFFFFF), Color(0xFF15241E)),
    SEPIA("ورقي دافئ", Color(0xFFF2E6CE), Color(0xFFFAF1DC), Color(0xFF2B2012)),
    NIGHT("ليلي هادئ", Color(0xFF071614), Color(0xFF0F2420), Color(0xFFEDE8DB));

    companion object {
        fun fromId(id: String): ReaderPaperStyle = when (id) {
            "SEPIA", "WARM_CREAM" -> SEPIA
            "NIGHT" -> NIGHT
            else -> PAPER
        }
    }
}

@Composable
fun DuaReaderScreen(
    duaId: String,
    fontSizeSp: Float,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    initialPaperStyleId: String = "PAPER",
    onPaperStyleChange: (String) -> Unit = {},
    audioState: AudioPlaybackState? = null,
    onPlayDuaAudio: ((AudioTrackItem) -> Unit)? = null,
    onTogglePauseDuaAudio: (() -> Unit)? = null,
    onOpenAudioStudio: (() -> Unit)? = null,
    customPlaylists: List<MochyPlaylist> = emptyList(),
    onAddTrackToPlaylist: ((String, AudioTrackItem) -> Unit)? = null,
    onCreatePlaylistWithTracks: ((String, String, List<AudioTrackItem>) -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    DuaReaderPane(
        duaId = duaId,
        fontSizeSp = fontSizeSp,
        isFavorite = isFavorite,
        showBackButton = true,
        onBack = onBack,
        onToggleFavorite = onToggleFavorite,
        onFontSizeChange = onFontSizeChange,
        initialPaperStyleId = initialPaperStyleId,
        onPaperStyleChange = onPaperStyleChange,
        audioState = audioState,
        onPlayDuaAudio = onPlayDuaAudio,
        onTogglePauseDuaAudio = onTogglePauseDuaAudio,
        onOpenAudioStudio = onOpenAudioStudio,
        customPlaylists = customPlaylists,
        onAddTrackToPlaylist = onAddTrackToPlaylist,
        onCreatePlaylistWithTracks = onCreatePlaylistWithTracks
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaReaderPane(
    duaId: String,
    fontSizeSp: Float,
    isFavorite: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    initialPaperStyleId: String = "PAPER",
    onPaperStyleChange: (String) -> Unit = {},
    audioState: AudioPlaybackState? = null,
    onPlayDuaAudio: ((AudioTrackItem) -> Unit)? = null,
    onTogglePauseDuaAudio: (() -> Unit)? = null,
    onOpenAudioStudio: (() -> Unit)? = null,
    customPlaylists: List<MochyPlaylist> = emptyList(),
    onAddTrackToPlaylist: ((String, AudioTrackItem) -> Unit)? = null,
    onCreatePlaylistWithTracks: ((String, String, List<AudioTrackItem>) -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val dua = remember(duaId) { DuasCatalog.duaById(duaId) ?: DuasCatalog.allDuas.first() }
    val linkedAudioTrack = remember(dua.id) { RaqeemAudioCatalog.resolveAudioTrackForDua(dua) }
    val downloadedIds by OfflineAudioDownloadManager.downloadedIds.collectAsState()
    val downloadProgress by OfflineAudioDownloadManager.downloadProgress.collectAsState()
    val scrollState = rememberScrollState()

    val progressPrefs = remember(context) {
        context.getSharedPreferences("raqeem_dua_progress", Context.MODE_PRIVATE)
    }

    var autoScrolling by remember(duaId) { mutableStateOf(false) }
    var scrollSpeed by remember { mutableFloatStateOf(2f) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showAddToPlaylistSheet by remember { mutableStateOf(false) }
    var paperStyle by remember(initialPaperStyleId) {
        mutableStateOf(ReaderPaperStyle.fromId(initialPaperStyleId))
    }
    var hideTashkeel by remember {
        mutableStateOf(progressPrefs.getBoolean("hide_tashkeel", false))
    }
    var focusedSectionIndex by remember(duaId) { mutableStateOf<Int?>(null) }

    // Collapsible inline repetition counter (smart default: 100x for Ziyarat Ashura / Acts, 33x otherwise)
    val defaultCounterTarget = remember(dua.id) {
        if (dua.id == "ziyarat_ashura" || dua.id.startsWith("acts_")) 100 else 33
    }
    var showInlineCounter by remember(duaId) { mutableStateOf(false) }
    var counterValue by remember(duaId) { mutableIntStateOf(0) }
    var counterTarget by remember(duaId) { mutableIntStateOf(defaultCounterTarget) }

    // Saved scroll resume bookmark (shows gentle 1-tap resume pill if user previously stopped mid-Dua)
    val initialSavedFraction = remember(dua.id) {
        progressPrefs.getFloat("pos_${dua.id}", 0f)
    }
    var showResumePill by remember(dua.id) {
        mutableStateOf(initialSavedFraction in 0.08f..0.94f)
    }

    val readingProgress by remember {
        derivedStateOf {
            val max = scrollState.maxValue
            if (max <= 0) 0f else (scrollState.value.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(duaId) {
        scrollState.scrollTo(0)
    }

    // Gently persist reading progress so users never lose their spot in long Duas/Ziyarat
    LaunchedEffect(dua.id) {
        snapshotFlow { (readingProgress * 100f).toInt() }
            .distinctUntilChanged()
            .collect { pct ->
                if (pct >= 8) {
                    showResumePill = false
                }
                delay(450L)
                val fraction = pct / 100f
                val valueToStore = if (fraction >= 0.96f) 0f else fraction
                if (valueToStore == 0f || valueToStore >= 0.08f) {
                    progressPrefs.edit().putFloat("pos_${dua.id}", valueToStore).apply()
                }
            }
    }

    DisposableEffect(dua.id) {
        onDispose {
            val p = readingProgress
            if (p in 0.08f..0.95f) {
                progressPrefs.edit().putFloat("pos_${dua.id}", p).apply()
            } else if (p >= 0.96f) {
                progressPrefs.edit().putFloat("pos_${dua.id}", 0f).apply()
            }
        }
    }

    // Vsync-synced 60/120Hz smooth auto-scroll (replaces choppy 25fps delay loop)
    LaunchedEffect(autoScrolling, scrollSpeed) {
        if (!autoScrolling) return@LaunchedEffect
        var lastFrameMs = withFrameMillis { it }
        var carryPx = 0f
        while (autoScrolling) {
            val nowMs = withFrameMillis { it }
            val dtSec = ((nowMs - lastFrameMs).coerceIn(0L, 100L)) / 1000f
            lastFrameMs = nowMs
            val pxPerSec = scrollSpeed * 32f
            carryPx += pxPerSec * dtSec
            val delta = carryPx.toInt()
            if (delta >= 1) {
                carryPx -= delta
                if (scrollState.value < scrollState.maxValue) {
                    scrollState.scrollTo((scrollState.value + delta).coerceAtMost(scrollState.maxValue))
                } else {
                    autoScrolling = false
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = dua.titleAr,
                subtitle = dua.shrineLocationAr ?: dua.sourceAr,
                onBack = onBack,
                showBackButton = showBackButton,
                actions = {
                    IconButton(
                        onClick = { showAppearanceSheet = true },
                        modifier = Modifier.testTag("dua_reader_settings_btn")
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = "إعدادات القراءة")
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("dua_reader_fav_btn")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "المفضلة",
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            ExportUtils.shareDuaAsImageCard(
                                context = context,
                                titleAr = dua.titleAr,
                                subtitleAr = dua.shrineLocationAr ?: dua.sourceAr,
                                excerptAr = dua.contentAr
                            )
                        },
                        modifier = Modifier.testTag("dua_reader_share_card_btn")
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = "مشاركة كبطاقة صورة")
                    }
                    IconButton(
                        onClick = {
                            ExportUtils.sharePlainText(
                                context,
                                dua.titleAr,
                                "${dua.titleAr}\n\n${dua.contentAr}\n\n— تطبيق رقيم"
                            )
                        },
                        modifier = Modifier.testTag("dua_reader_share_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "مشاركة الدعاء")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { autoScrolling = !autoScrolling },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("dua_autoscroll_fab")
            ) {
                Icon(
                    imageVector = if (autoScrolling) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (autoScrolling) "إيقاف التمرير التلقائي" else "تشغيل التمرير التلقائي"
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(paperStyle.bgColor),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .verticalScroll(scrollState)
                    .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val heroBg = dua.backgroundRes
                if (heroBg != null) {
                    // Immersive Photographic Shrine Hero Banner for Ziyarat
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .testTag("ziyarat_reader_shrine_banner")
                    ) {
                        RaqeemAsyncImage(
                            resId = heroBg,
                            contentDescription = dua.titleAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color(0x52041813),
                                            0.45f to Color(0x66041813),
                                            0.82f to Color(0xD9031510),
                                            1.0f to Color(0xF503120E)
                                        )
                                    )
                                )
                        )

                        if (!dua.shrineLocationAr.isNullOrBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x9906241C),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Place,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = dua.shrineLocationAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                RubElHizbEmblem(color = GoldLight, size = 16.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = dua.titleAr,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 26.sp
                                    ),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.width(10.dp))
                                RubElHizbEmblem(color = GoldLight, size = 16.dp)
                            }
                            Text(
                                text = dua.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    SoftNeumorphCard(
                        cornerRadius = 18.dp,
                        surfaceColor = paperStyle.cardColor,
                        accentRim = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = dua.subtitleAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = paperStyle.textColor.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }
                }

                // Linked Dua / Ziyarat Audio Bar (Listen + Add to Playlist + Download Offline + Open Full Player)
                if (onPlayDuaAudio != null) {
                    val isThisTrackActive = audioState?.activeKey == linkedAudioTrack.id && audioState.isActive
                    val isThisPlaying = isThisTrackActive && audioState?.isPlaying == true
                    val isThisBuffering = isThisTrackActive && (audioState?.isBuffering == true || audioState?.isReconnecting == true)
                    val isSavedOffline = OfflineAudioDownloadManager.isTrackDownloaded(linkedAudioTrack.id, downloadedIds)
                    val dlProgress = OfflineAudioDownloadManager.progressForTrack(linkedAudioTrack.id, downloadProgress)

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dua_reader_audio_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = {
                                    if (isThisTrackActive && onTogglePauseDuaAudio != null) {
                                        onTogglePauseDuaAudio()
                                    } else {
                                        onPlayDuaAudio(linkedAudioTrack)
                                    }
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("dua_reader_audio_play_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isThisBuffering) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isThisPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = if (isThisPlaying) "إيقاف تلاوة الدعاء" else "الاستماع للدعاء",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isThisPlaying) "جاري الاستماع — ${linkedAudioTrack.artistAr}" else "استمع بصوت ${linkedAudioTrack.artistAr}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = paperStyle.textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        dlProgress != null -> "جاري التحميل بدون إنترنت ${toArabicDigits((dlProgress * 100).toInt())}٪"
                                        isSavedOffline -> "محفوظ للتشغيل بدون إنترنت ✓"
                                        else -> "مرتبط بالاستوديو الصوتي • تشغيل بالخلفية"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = paperStyle.textColor.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (onAddTrackToPlaylist != null || onCreatePlaylistWithTracks != null) {
                                IconButton(
                                    onClick = { showAddToPlaylistSheet = true },
                                    modifier = Modifier.testTag("dua_reader_add_playlist_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                        contentDescription = "إضافة الدعاء إلى قائمة تشغيل",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    if (!isSavedOffline && dlProgress == null) {
                                        OfflineAudioDownloadManager.startDownload(
                                            context = context,
                                            trackId = linkedAudioTrack.id,
                                            streamUrl = linkedAudioTrack.streamUrl
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("dua_reader_audio_download_btn")
                            ) {
                                if (dlProgress != null) {
                                    CircularProgressIndicator(
                                        progress = { dlProgress },
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isSavedOffline) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                                        contentDescription = if (isSavedOffline) "الدعاء محفوظ بدون إنترنت" else "تحميل الدعاء بدون إنترنت",
                                        tint = if (isSavedOffline) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            if (onOpenAudioStudio != null) {
                                IconButton(
                                    onClick = onOpenAudioStudio,
                                    modifier = Modifier.testTag("dua_reader_open_studio_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Headphones,
                                        contentDescription = "فتح المشغّل الكامل",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                val parsedSections = remember(dua.id) {
                    dua.contentAr
                        .split("\n\n")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .map { block ->
                            val firstNewline = block.indexOf('\n')
                            if (block.startsWith("•") && firstNewline > 0) {
                                val heading = block.substring(1, firstNewline).trim().trimEnd(':')
                                val body = block.substring(firstNewline + 1).trim()
                                heading to body
                            } else {
                                null to block
                            }
                        }
                }
                val estimatedMinutes = remember(dua.id) {
                    val wordCount = dua.contentAr.trim().split(Regex("\\s+")).size
                    (wordCount / 95).coerceAtLeast(1)
                }

                // Calm 1-tap Resume Reading Position pill when returning to a long Dua/Ziyarah
                AnimatedVisibility(visible = showResumePill && initialSavedFraction in 0.08f..0.94f) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dua_resume_position_pill")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        showResumePill = false
                                        scope.launch {
                                            val targetPx = (initialSavedFraction * scrollState.maxValue).toInt()
                                                .coerceIn(0, scrollState.maxValue)
                                            scrollState.animateScrollTo(targetPx)
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "متابعة من حيث توقفت (${toArabicDigits((initialSavedFraction * 100).toInt())}٪)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            IconButton(onClick = { showResumePill = false }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إخفاء شريط المتابعة",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                // Quiet reading metadata strip (estimated reading duration, sections count & inline counter toggle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = "${toArabicDigits(estimatedMinutes)} دقيقة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        if (parsedSections.size > 1) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "${toArabicDigits(parsedSections.size)} مقاطع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = { showInlineCounter = !showInlineCounter },
                        shape = CircleShape,
                        color = if (showInlineCounter) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dua_inline_counter_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = if (showInlineCounter) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (showInlineCounter) "العدّاد: ${toArabicDigits(counterValue)}" else "عدّاد مدمج",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (showInlineCounter) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                SoftNeumorphCard(
                    cornerRadius = 24.dp,
                    surfaceColor = paperStyle.cardColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        parsedSections.forEachIndexed { idx, (heading, body) ->
                            val isFocused = focusedSectionIndex == idx
                            val renderedBody = remember(body, hideTashkeel) {
                                if (hideTashkeel) DailyAmalEngine.stripArabicTashkeel(body) else body
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isFocused) {
                                            MaterialTheme.colorScheme.primary.copy(
                                                alpha = if (paperStyle == ReaderPaperStyle.NIGHT) 0.22f else 0.09f
                                            )
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable {
                                        focusedSectionIndex = if (isFocused) null else idx
                                    }
                                    .padding(
                                        horizontal = if (isFocused) 10.dp else 0.dp,
                                        vertical = if (isFocused) 8.dp else 0.dp
                                    )
                                    .testTag("dua_section_$idx"),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!heading.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(
                                            alpha = if (paperStyle == ReaderPaperStyle.NIGHT) 0.22f else 0.09f
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            RubElHizbEmblem(
                                                color = if (paperStyle == ReaderPaperStyle.NIGHT) GoldLight else MaterialTheme.colorScheme.primary,
                                                size = 13.dp
                                            )
                                            Text(
                                                text = if (hideTashkeel) DailyAmalEngine.stripArabicTashkeel(heading) else heading,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = AmiriFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = (fontSizeSp * 0.86f).coerceIn(15f, 22f).sp
                                                ),
                                                color = if (paperStyle == ReaderPaperStyle.NIGHT) GoldLight else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = renderedBody,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp * 2.05f).sp
                                    ),
                                    color = paperStyle.textColor,
                                    textAlign = TextAlign.Justify,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (idx < parsedSections.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(42.dp)
                                                .height(1.dp)
                                                .background(paperStyle.textColor.copy(alpha = 0.14f))
                                        )
                                        RubElHizbEmblem(
                                            color = paperStyle.textColor.copy(alpha = 0.28f),
                                            size = 10.dp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(42.dp)
                                                .height(1.dp)
                                                .background(paperStyle.textColor.copy(alpha = 0.14f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(76.dp))
            }

            // Thin Reading Progress Track + Percentage Pill at Top
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
            ) {
                LinearProgressIndicator(
                    progress = { readingProgress },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                )
                if (readingProgress > 0.02f) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = 6.dp, end = 12.dp)
                    ) {
                        Text(
                            text = "${toArabicDigits((readingProgress * 100).toInt())}٪",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Floating Bottom-Start Stack: Collapsible Inline Counter + Auto-Scroll Speed Pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = showInlineCounter,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val targetReached = counterTarget > 0 && counterValue >= counterTarget
                    Surface(
                        shape = CircleShape,
                        color = if (targetReached) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                        },
                        tonalElevation = 6.dp,
                        modifier = Modifier.testTag("dua_inline_counter_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Surface(
                                onClick = {
                                    val next = counterValue + 1
                                    counterValue = next
                                    haptic.performHapticFeedback(
                                        if (counterTarget > 0 && next == counterTarget) {
                                            HapticFeedbackType.LongPress
                                        } else {
                                            HapticFeedbackType.TextHandleMove
                                        }
                                    )
                                },
                                shape = CircleShape,
                                color = if (targetReached) {
                                    Color.White.copy(alpha = 0.22f)
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dua_inline_counter_increment")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TouchApp,
                                        contentDescription = "زيادة العدّاد",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (counterTarget > 0) {
                                            "${toArabicDigits(counterValue)} / ${toArabicDigits(counterTarget)}"
                                        } else {
                                            toArabicDigits(counterValue)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    counterTarget = when (counterTarget) {
                                        33 -> 100
                                        100 -> 0
                                        else -> 33
                                    }
                                },
                                shape = CircleShape,
                                color = if (targetReached) {
                                    Color.White.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dua_inline_counter_target")
                            ) {
                                Text(
                                    text = when (counterTarget) {
                                        33 -> "٣٣"
                                        100 -> "١٠٠"
                                        else -> "حر"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (targetReached) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                            IconButton(
                                onClick = { counterValue = 0 },
                                modifier = Modifier.testTag("dua_inline_counter_reset")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "تصفير العدّاد",
                                    tint = if (targetReached) Color.White else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = autoScrolling,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 4.dp,
                        modifier = Modifier.testTag("dua_autoscroll_speed_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = { scrollSpeed = (scrollSpeed - 0.5f).coerceAtLeast(1f) }
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "إبطاء التمرير", tint = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                text = "السرعة ${toArabicDigits(scrollSpeed.toInt())}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { scrollSpeed = (scrollSpeed + 0.5f).coerceAtMost(6f) }
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "تسريع التمرير", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "إعدادات القراءة",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReaderPaperStyle.entries.forEach { style ->
                        val selected = paperStyle == style
                        Surface(
                            onClick = {
                                paperStyle = style
                                onPaperStyleChange(style.name)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = style.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("حجم الخط", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(toArabicDigits(fontSizeSp.toInt()), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = fontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 16f..34f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("سرعة التمرير التلقائي", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(toArabicDigits(scrollSpeed.toInt()), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = scrollSpeed,
                        onValueChange = { scrollSpeed = it },
                        valueRange = 1f..6f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "عرض التشكيل والحركات",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "إخفاء الحركات يسهل القراءة السريعة لكبار السن",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = !hideTashkeel,
                        onCheckedChange = { showTashkeel ->
                            hideTashkeel = !showTashkeel
                            progressPrefs.edit().putBoolean("hide_tashkeel", hideTashkeel).apply()
                        },
                        modifier = Modifier.testTag("dua_tashkeel_switch")
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showAddToPlaylistSheet) {
        var newPlaylistName by remember(dua.id) { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showAddToPlaylistSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("dua_reader_playlist_sheet"),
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
                            text = "إضافة إلى قائمة تشغيل مخصصة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = linkedAudioTrack.titleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (onCreatePlaylistWithTracks != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newPlaylistName,
                            onValueChange = { newPlaylistName = it },
                            placeholder = { Text("اسم قائمة جديدة (مثلاً: أوراد الصباح)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dua_new_playlist_input")
                        )
                        Button(
                            onClick = {
                                val trimmed = newPlaylistName.trim()
                                if (trimmed.isNotEmpty()) {
                                    onCreatePlaylistWithTracks(
                                        trimmed,
                                        "قائمة أدعية وزيارات مخصصة",
                                        listOf(linkedAudioTrack)
                                    )
                                    Toast.makeText(
                                        context,
                                        "تم إنشاء «$trimmed» وإضافة «${dua.titleAr}» ✓",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    showAddToPlaylistSheet = false
                                }
                            },
                            enabled = newPlaylistName.isNotBlank(),
                            modifier = Modifier.testTag("dua_create_playlist_confirm_btn")
                        ) {
                            Text("إنشاء")
                        }
                    }
                }

                if (customPlaylists.isEmpty()) {
                    Text(
                        text = "أنشئ أول قائمة تشغيل مخصصة أعلاه أو اختر من القوالب الجاهزة في صفحة الأدعية والاستوديو الصوتي.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(customPlaylists, key = { it.id }) { pl ->
                            val alreadyIn = pl.trackIds.contains(linkedAudioTrack.id) ||
                                pl.tracks.any { it.id == linkedAudioTrack.id }
                            Surface(
                                onClick = {
                                    if (!alreadyIn && onAddTrackToPlaylist != null) {
                                        onAddTrackToPlaylist(pl.id, linkedAudioTrack)
                                        Toast.makeText(
                                            context,
                                            "تمت إضافة «${dua.titleAr}» إلى «${pl.nameAr}» ✓",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (alreadyIn) {
                                        Toast.makeText(
                                            context,
                                            "موجود بالفعل في «${pl.nameAr}» ✓",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    showAddToPlaylistSheet = false
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (alreadyIn) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pl.nameAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${toArabicDigits(pl.trackIds.size.coerceAtLeast(pl.tracks.size))} مقطع",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (alreadyIn) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "موجود في القائمة",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "إضافة إلى القائمة",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
