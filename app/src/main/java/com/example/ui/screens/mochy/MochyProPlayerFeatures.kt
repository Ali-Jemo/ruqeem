package com.example.ui.screens.mochy

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AbLoopState
import com.example.domain.AudioBookmark
import com.example.domain.AudioTrackItem
import com.example.domain.CrossfadeOption
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.service.AudioTimelineState
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.components.RaqeemGlassButton as Button
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import com.example.ui.components.RaqeemGlassSurface as Surface
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField

internal fun formatProAudioMs(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val hours = totalSec / 3600
    val mins = (totalSec % 3600) / 60
    val secs = totalSec % 60
    val raw = if (hours > 0) {
        "%d:%02d:%02d".format(hours, mins, secs)
    } else {
        "%02d:%02d".format(mins, secs)
    }
    return toArabicDigits(raw)
}

/**
 * Compact status pill for auto-reconnection, waiting-for-network, or local offline playback.
 */
@Composable
fun AudioConnectionStatusBanner(
    playbackState: AudioPlaybackState,
    onRetryNow: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isWaiting = playbackState.isWaitingForNetwork
    val isReconnecting = playbackState.isReconnecting
    val isOfflineReady = playbackState.isOfflineSource && playbackState.activeKey != null
    val notice = playbackState.statusNoticeAr

    val shouldShow = isWaiting || isReconnecting || !notice.isNullOrBlank() || isOfflineReady
    AnimatedVisibility(
        visible = shouldShow,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val bgColor = when {
            isWaiting -> Color(0xFFB45309).copy(alpha = 0.28f)
            isReconnecting -> Color(0xFF0369A1).copy(alpha = 0.28f)
            isOfflineReady -> Color(0xFF047857).copy(alpha = 0.26f)
            else -> Color.White.copy(alpha = 0.14f)
        }
        val contentTint = when {
            isWaiting -> Color(0xFFFDE68A)
            isReconnecting -> Color(0xFFBAE6FD)
            isOfflineReady -> Color(0xFFA7F3D0)
            else -> Color.White.copy(alpha = 0.90f)
        }
        val label = when {
            !notice.isNullOrBlank() -> notice
            isWaiting -> "بانتظار عودة الاتصال بالإنترنت..."
            isReconnecting -> "جاري استعادة البث تلقائياً..."
            isOfflineReady -> "تشغيل محلي بدون إنترنت"
            else -> ""
        }
        if (label.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = bgColor,
                modifier = Modifier.testTag("audio_connection_status_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        isReconnecting -> CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = contentTint
                        )
                        isWaiting -> Icon(
                            imageVector = Icons.Rounded.CloudOff,
                            contentDescription = "لا يوجد اتصال بالإنترنت",
                            tint = contentTint,
                            modifier = Modifier.size(15.dp)
                        )
                        isOfflineReady -> Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = "ملف محفوظ بدون إنترنت",
                            tint = contentTint,
                            modifier = Modifier.size(15.dp)
                        )
                        else -> Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "حالة التشغيل",
                            tint = contentTint,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = contentTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if ((isWaiting || isReconnecting) && onRetryNow != null) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onRetryNow() }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "إعادة المحاولة الآن",
                                tint = contentTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact A-B loop progress pill shown inside the Full Player whenever A or B is set.
 */
@Composable
fun AbLoopActiveBanner(
    abLoop: AbLoopState,
    onOpenAbSheet: () -> Unit,
    onClearLoop: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (abLoop.pointAMs == null && abLoop.pointBMs == null) return
    val aText = abLoop.pointAMs?.let(::formatProAudioMs) ?: "--:--"
    val bText = abLoop.pointBMs?.let(::formatProAudioMs) ?: "--:--"
    val repeatText = when {
        !abLoop.isActive -> "بانتظار تحديد النقطة B"
        abLoop.targetRepeats <= 0 -> "تكرار مستمر ∞"
        else -> "التكرار ${toArabicDigits(abLoop.completedRepeats + 1)} / ${toArabicDigits(abLoop.targetRepeats)}"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenAbSheet() }
            .testTag("ab_loop_active_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Repeat,
                contentDescription = "تكرار مقطع A إلى B",
                tint = Color(0xFFFDE68A),
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تكرار A–B • $aText ⟵ $bText",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = repeatText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.80f),
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onClearLoop,
                modifier = Modifier.testTag("ab_loop_clear_inline_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "إلغاء تكرار A إلى B",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Full-featured A-B Loop bottom sheet for Quran/Dua memorization & contemplation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochyAbLoopSheet(
    abLoop: AbLoopState,
    timeline: AudioTimelineState,
    onSetPointA: (Long) -> Unit,
    onSetPointB: (Long) -> Unit,
    onNudgePointA: (Long) -> Unit,
    onNudgePointB: (Long) -> Unit,
    onSetTargetRepeats: (Int) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val repeatChoices = remember { listOf(0 to "مستمر ∞", 3 to "٣ مرات", 5 to "٥ مرات", 10 to "١٠ مرات") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تكرار مقطع محدد (A–B)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "مثالي لحفظ الآيات والتدبر وتكرار مقاطع الأدعية",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatProAudioMs(timeline.positionMs),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Point A card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "نقطة البداية (A)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = abLoop.pointAMs?.let(::formatProAudioMs) ?: "غير محددة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Button(
                            onClick = { onSetPointA(timeline.positionMs) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ab_set_point_a_btn")
                        ) {
                            Text("تثبيت A الآن")
                        }
                        if (abLoop.pointAMs != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onNudgePointA(-1_000L) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "تقديم نقطة A ثانية للخلف")
                                }
                                Text("±١ث", style = MaterialTheme.typography.labelSmall)
                                IconButton(onClick = { onNudgePointA(1_000L) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "تأخير نقطة A ثانية للأمام")
                                }
                            }
                        }
                    }
                }

                // Point B card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "نقطة النهاية (B)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = abLoop.pointBMs?.let(::formatProAudioMs) ?: "غير محددة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Button(
                            onClick = { onSetPointB(timeline.positionMs) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ab_set_point_b_btn")
                        ) {
                            Text("تثبيت B الآن")
                        }
                        if (abLoop.pointBMs != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onNudgePointB(-1_000L) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "تقديم نقطة B ثانية للخلف")
                                }
                                Text("±١ث", style = MaterialTheme.typography.labelSmall)
                                IconButton(onClick = { onNudgePointB(1_000L) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "تأخير نقطة B ثانية للأمام")
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "عدد مرات التكرار",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeatChoices.forEach { (count, label) ->
                        val selected = abLoop.targetRepeats == count
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent.copy(alpha = 0.24f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { onSetTargetRepeats(count) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = {
                        onClear()
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ab_clear_btn")
                ) {
                    Text("إلغاء التكرار")
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تم")
                }
            }
        }
    }
}

/**
 * Audio Bookmarks & Notes bottom sheet: save timestamps with Arabic reflections inside any track.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochyAudioBookmarksSheet(
    currentTrack: AudioTrackItem?,
    currentPositionMs: Long,
    bookmarks: List<AudioBookmark>,
    onAddBookmark: (trackId: String, trackTitleAr: String, positionMs: Long, noteAr: String) -> Unit,
    onJumpToBookmark: (AudioBookmark) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var noteInput by remember { mutableStateOf("") }
    var showAllTracks by remember { mutableStateOf(false) }
    val quickNotes = remember { listOf("مقطع مؤثر", "موضع للحفظ", "آية للتدبر", "توقف هنا") }

    val filtered = remember(bookmarks, currentTrack?.id, showAllTracks) {
        if (showAllTracks || currentTrack == null) {
            bookmarks
        } else {
            bookmarks.filter { it.trackId == currentTrack.id }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmarks,
                        contentDescription = "العلامات الزمنية والملاحظات",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "العلامات الزمنية والملاحظات",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = currentTrack?.titleAr ?: "جميع المقاطع المحفوظة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (currentTrack != null && !currentTrack.isLiveStream) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إضافة علامة عند ${formatProAudioMs(currentPositionMs)}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            placeholder = { Text("اكتب ملاحظة قصيرة (اختياري)...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("audio_bookmark_note_input")
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickNotes) { chip ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { noteInput = chip }
                                ) {
                                    Text(
                                        text = chip,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                onAddBookmark(
                                    currentTrack.id,
                                    currentTrack.titleAr,
                                    currentPositionMs,
                                    noteInput.ifBlank { "علامة عند ${formatProAudioMs(currentPositionMs)}" }
                                )
                                noteInput = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("audio_bookmark_save_btn")
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "حفظ العلامة الزمنية")
                            Spacer(Modifier.width(8.dp))
                            Text("حفظ العلامة عند ${formatProAudioMs(currentPositionMs)}")
                        }
                    }
                }
            }

            // Filter row: This track vs All bookmarks
            if (currentTrack != null && bookmarks.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val currentCount = bookmarks.count { it.trackId == currentTrack.id }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (!showAllTracks) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { showAllTracks = false }
                    ) {
                        Text(
                            text = "هذا المقطع (${toArabicDigits(currentCount)})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (showAllTracks) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { showAllTracks = true }
                    ) {
                        Text(
                            text = "الكل (${toArabicDigits(bookmarks.size)})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = "لا توجد علامات محفوظة",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "لا توجد علامات زمنية محفوظة بعد",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "احفظ مواضع الآيات والأدعية المؤثرة للرجوع إليها بلمسة واحدة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { bm ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onJumpToBookmark(bm)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = formatProAudioMs(bm.positionMs),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bm.noteAr.ifBlank { bm.trackTitleAr },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (showAllTracks) {
                                        Text(
                                            text = bm.trackTitleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف العلامة الزمنية",
                                        tint = MaterialTheme.colorScheme.error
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

/**
 * Reusable Crossfade (التلاشي الصوتي بين المقاطع) selector row.
 */
@Composable
fun MochyCrossfadeSelectorRow(
    selectedSeconds: Int,
    onSelectSeconds: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "التلاشي والانتقال الناعم بين المقاطع",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = CrossfadeOption.fromSeconds(selectedSeconds).labelAr,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CrossfadeOption.entries.forEach { option ->
                val isSelected = selectedSeconds == option.seconds
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accent.copy(alpha = 0.24f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectSeconds(option.seconds) }
                        .testTag("crossfade_opt_${option.seconds}")
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.labelAr,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * High-contrast, distraction-free Car / Driving Mode overlay with extra-large controls.
 */
@Composable
fun MochyCarDrivingModeOverlay(
    track: AudioTrackItem,
    playbackState: AudioPlaybackState,
    timeline: AudioTimelineState,
    isFavorite: Boolean,
    hasNext: Boolean,
    hasPrevious: Boolean,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekRelativeMs: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenReader: (() -> Unit)? = null,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    var keepScreenOn by remember { mutableStateOf(true) }
    val view = LocalView.current
    DisposableEffect(view, keepScreenOn) {
        val prev = view.keepScreenOn
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = prev }
    }

    val isPlaying = playbackState.isPlaying
    val isBuffering = playbackState.isBuffering || playbackState.isReconnecting

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF070D14), Color(0xFF0C1724), Color(0xFF060B11))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp)
            .testTag("car_driving_mode_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Driving badge + Keep-Screen-On + Exit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.22f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = "وضع القيادة",
                            tint = Color(0xFF6EE7B7),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "وضع القيادة الآمن",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFD1FAE5)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = if (keepScreenOn) Color(0xFFF59E0B).copy(alpha = 0.26f)
                        else Color.White.copy(alpha = 0.10f),
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { keepScreenOn = !keepScreenOn }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = if (keepScreenOn) "إبقاء الشاشة مضاءة مفعّل" else "إبقاء الشاشة مضاءة معطّل",
                                tint = if (keepScreenOn) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { onExit() }
                            .testTag("car_mode_exit_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "الخروج من وضع القيادة",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            // Center Track Info & Connection Status
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AudioConnectionStatusBanner(playbackState = playbackState)

                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(28.dp))
                ) {
                    MochyArtworkImage(
                        track = track,
                        contentDescription = track.titleAr,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = track.titleAr,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = track.artistAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.76f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!timeline.isLiveStream && timeline.durationMs > 0L) {
                    Text(
                        text = "${formatProAudioMs(timeline.positionMs)}  /  ${formatProAudioMs(timeline.durationMs)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF6EE7B7)
                    )
                }
            }

            // Huge Primary Transport Controls (Driver-friendly targets)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = if (hasPrevious) 0.16f else 0.06f),
                        modifier = Modifier
                            .size(72.dp)
                            .clickable(enabled = hasPrevious) { onPrevious() }
                            .testTag("car_mode_prev_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "المقطع السابق",
                                tint = Color.White.copy(alpha = if (hasPrevious) 1f else 0.35f),
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF10B981),
                        modifier = Modifier
                            .size(98.dp)
                            .clickable { onTogglePlayPause() }
                            .testTag("car_mode_play_pause_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isBuffering) {
                                CircularProgressIndicator(
                                    color = Color(0xFF042F2E),
                                    strokeWidth = 4.dp,
                                    modifier = Modifier.size(40.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = Color(0xFF042F2E),
                                    modifier = Modifier.size(52.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = if (hasNext) 0.16f else 0.06f),
                        modifier = Modifier
                            .size(72.dp)
                            .clickable(enabled = hasNext) { onNext() }
                            .testTag("car_mode_next_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "المقطع التالي",
                                tint = Color.White.copy(alpha = if (hasNext) 1f else 0.35f),
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                // Secondary extra-large driver row: -15s, Favorite, +15s
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!timeline.isLiveStream) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clickable { onSeekRelativeMs(-15_000L) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay10,
                                    contentDescription = "الرجوع ١٥ ثانية",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "١٥ث",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (isFavorite) Color(0xFFE11D48).copy(alpha = 0.28f)
                        else Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clickable { onToggleFavorite() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                                tint = if (isFavorite) Color(0xFFFDA4AF) else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "المفضلة",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    if (!timeline.isLiveStream) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clickable { onSeekRelativeMs(15_000L) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "١٥ث",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Forward10,
                                    contentDescription = "التقديم ١٥ ثانية",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                if (onOpenReader != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.10f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clickable {
                                onExit()
                                onOpenReader()
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = "فتح النص الكامل",
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "فتح النص الكامل (بعد التوقف)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
