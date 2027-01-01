package com.example.ui.screens.mochy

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackItem
import com.example.domain.DailyAmalEngine
import com.example.domain.MochyPlaylist
import com.example.domain.toArabicDigits
import com.example.service.BatchDownloadStatus
import com.example.service.OfflineAudioDownloadManager
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.components.RaqeemGlassButton as Button
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import com.example.ui.components.RaqeemGlassSurface as Surface
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField

@Immutable
data class SmartPlaylistModel(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val accentColor: Color,
    val icon: ImageVector,
    val tracks: List<AudioTrackItem>
)

/**
 * Generates dynamic, automatic Smart Playlists from listening history, offline downloads,
 * resume checkpoints, favorites, and time-of-day spiritual recommendations.
 */
fun buildSmartPlaylists(
    studioPrefs: AudioStudioPreferences,
    downloadedIds: Set<String>,
    hourOfDay: Int
): List<SmartPlaylistModel> {
    val trackLookup = LinkedHashMap<String, AudioTrackItem>()
    RaqeemAudioCatalog.allBuiltInTracks.forEach { trackLookup[it.id] = it }
    studioPrefs.localTracks.forEach { trackLookup[it.id] = it }
    studioPrefs.savedOnlineTracks.forEach { trackLookup[it.id] = it }
    studioPrefs.recentTracks.forEach { trackLookup.putIfAbsent(it.track.id, it.track) }
    studioPrefs.customPlaylists.forEach { pl -> pl.tracks.forEach { trackLookup.putIfAbsent(it.id, it) } }

    fun resolveId(id: String): AudioTrackItem? =
        trackLookup[id] ?: RaqeemAudioCatalog.resolveTrackById(id)

    val out = ArrayList<SmartPlaylistModel>(6)

    // 0. Live Daily & Nightly A'mal Smart Playlist (synced directly with DailyAmalEngine)
    val dailyPlan = DailyAmalEngine.buildPlan()
    val dailyQueue = RaqeemAudioCatalog.resolveAudioQueueForDailyPlan(dailyPlan)
    if (dailyQueue.isNotEmpty()) {
        out.add(
            SmartPlaylistModel(
                id = "smart_daily_amal",
                titleAr = "أعمال ${dailyPlan.dayTitleAr}",
                subtitleAr = "${dailyPlan.periodTitleAr} • ${toArabicDigits(dailyQueue.size)} مقاطع روحانية",
                accentColor = Color(0xFFD97706),
                icon = Icons.Rounded.AutoAwesome,
                tracks = dailyQueue
            )
        )
    }

    // 1. Time-of-day Smart Playlist
    val (timeTitle, timeSub, timeTracks) = when (hourOfDay) {
        in 4..10 -> Triple(
            "إشراقة الفجر والصباح",
            "دعاء الصباح والعهد وتلاوات مباركة لبداية اليوم",
            buildList {
                RaqeemAudioCatalog.duaTrackForDuaId("dua_sabah")?.let(::add)
                RaqeemAudioCatalog.duaTrackForDuaId("dua_ahd")?.let(::add)
                addAll(RaqeemAudioCatalog.curatedMixes.firstOrNull { it.id == "mix_fajr" }?.tracks.orEmpty())
            }.distinctBy { it.id }
        )
        in 11..16 -> Triple(
            "طمأنينة الظهيرة والعمل",
            "تلاوات مرتلة خاشعة وأدعية مباركة للنهار",
            (RaqeemAudioCatalog.quranSurahTracks.take(5) +
                RaqeemAudioCatalog.duaZiyaratTracks.take(3)).distinctBy { it.id }
        )
        in 17..20 -> Triple(
            "سكينة المساء والغروب",
            "زيارة عاشوراء ودعاء التوسل وتلاوات مسائية",
            buildList {
                RaqeemAudioCatalog.duaTrackForDuaId("ziyarat_ashura")?.let(::add)
                RaqeemAudioCatalog.duaTrackForDuaId("dua_tawassul")?.let(::add)
                RaqeemAudioCatalog.duaTrackForDuaId("dua_faraj")?.let(::add)
                addAll(RaqeemAudioCatalog.quranSurahTracks.take(4))
            }.distinctBy { it.id }
        )
        else -> Triple(
            "سكون الليل والمناجاة",
            "سورة الملك ودعاء كميل وتلاوات هادئة قبل النوم",
            buildList {
                RaqeemAudioCatalog.duaTrackForDuaId("dua_kumayl")?.let(::add)
                addAll(RaqeemAudioCatalog.curatedMixes.firstOrNull { it.id == "mix_sleep" }?.tracks.orEmpty())
                RaqeemAudioCatalog.duaTrackForDuaId("ziyarat_warith")?.let(::add)
            }.distinctBy { it.id }
        )
    }
    if (timeTracks.isNotEmpty()) {
        out.add(
            SmartPlaylistModel(
                id = "smart_time_of_day",
                titleAr = timeTitle,
                subtitleAr = timeSub,
                accentColor = Color(0xFF0EA5E9),
                icon = Icons.Rounded.WbTwilight,
                tracks = timeTracks
            )
        )
    }

    // 2. Continue Listening (Resume Checkpoints)
    val continueTracks = studioPrefs.trackResumePositionsMs.keys
        .reversed()
        .mapNotNull(::resolveId)
        .filterNot { it.isLiveStream }
        .distinctBy { it.id }
    if (continueTracks.isNotEmpty()) {
        out.add(
            SmartPlaylistModel(
                id = "smart_continue_listening",
                titleAr = "متابعة الاستماع",
                subtitleAr = "${toArabicDigits(continueTracks.size)} مقطع متوقف في المنتصف",
                accentColor = Color(0xFFF59E0B),
                icon = Icons.Rounded.History,
                tracks = continueTracks
            )
        )
    }

    // 3. Offline Downloaded Mix
    val offlineTracks = downloadedIds
        .mapNotNull { id ->
            resolveId(id) ?: trackLookup.values.firstOrNull {
                OfflineAudioDownloadManager.isTrackDownloaded(it.id, setOf(id))
            }
        }
        .distinctBy { it.id }
    if (offlineTracks.isNotEmpty()) {
        out.add(
            SmartPlaylistModel(
                id = "smart_offline_ready",
                titleAr = "المحفوظة بدون إنترنت",
                subtitleAr = "${toArabicDigits(offlineTracks.size)} مقطع جاهز للسفر والحرم",
                accentColor = Color(0xFF10B981),
                icon = Icons.Rounded.CloudDone,
                tracks = offlineTracks
            )
        )
    }

    // 4. Most Played
    val mostPlayed = studioPrefs.recentTracks
        .sortedByDescending { it.playCount }
        .map { it.track }
        .distinctBy { it.id }
        .take(15)
    if (mostPlayed.isNotEmpty()) {
        out.add(
            SmartPlaylistModel(
                id = "smart_most_played",
                titleAr = "الأكثر استماعاً",
                subtitleAr = "اختياراتك المتكررة تلقائياً (${toArabicDigits(mostPlayed.size)})",
                accentColor = Color(0xFF8B5CF6),
                icon = Icons.Rounded.TrendingUp,
                tracks = mostPlayed
            )
        )
    }

    // 5. Favorites Mix
    val favorites = studioPrefs.favoriteTrackIds
        .mapNotNull(::resolveId)
        .distinctBy { it.id }
    if (favorites.isNotEmpty()) {
        out.add(
            SmartPlaylistModel(
                id = "smart_favorites",
                titleAr = "مختاراتك المفضّلة",
                subtitleAr = "${toArabicDigits(favorites.size)} مقطع في المفضلة",
                accentColor = Color(0xFFE11D48),
                icon = Icons.Rounded.Favorite,
                tracks = favorites
            )
        )
    }

    return out
}

/**
 * Horizontal carousel of automatic Smart Playlists with instant Play & Offline Batch Download.
 */
@Composable
fun SmartPlaylistsCarousel(
    smartPlaylists: List<SmartPlaylistModel>,
    onPlaySmartPlaylist: (SmartPlaylistModel) -> Unit,
    onDownloadSmartPlaylist: (SmartPlaylistModel) -> Unit,
    onSaveSmartPlaylistAsCustom: ((SmartPlaylistModel) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (smartPlaylists.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "قوائم ذكية تلقائية",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "قوائم ذكية تلقائية",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(smartPlaylists, key = { it.id }) { smart ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = smart.accentColor.copy(alpha = 0.16f),
                    modifier = Modifier
                        .width(232.dp)
                        .clickable { onPlaySmartPlaylist(smart) }
                        .testTag("smart_playlist_card_${smart.id}")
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
                            Surface(
                                shape = CircleShape,
                                color = smart.accentColor.copy(alpha = 0.24f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = smart.icon,
                                        contentDescription = smart.titleAr,
                                        tint = smart.accentColor,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                if (onSaveSmartPlaylistAsCustom != null) {
                                    IconButton(
                                        onClick = { onSaveSmartPlaylistAsCustom(smart) },
                                        modifier = Modifier.testTag("save_smart_playlist_${smart.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                            contentDescription = "حفظ ${smart.titleAr} كقائمة مخصصة",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (smart.id != "smart_offline_ready") {
                                    IconButton(onClick = { onDownloadSmartPlaylist(smart) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Download,
                                            contentDescription = "تحميل ${smart.titleAr} بدون إنترنت",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { onPlaySmartPlaylist(smart) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "تشغيل ${smart.titleAr}",
                                        tint = smart.accentColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = smart.titleAr,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = smart.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

/**
 * Reusable live Batch Download progress + Retry Failed banner.
 */
@Composable
fun BatchDownloadRetryBanner(
    batchStatus: BatchDownloadStatus?,
    failedBatchCount: Int,
    onRetryFailed: () -> Unit,
    onCancelBatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (batchStatus == null && failedBatchCount <= 0) return

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
        modifier = modifier
            .fillMaxWidth()
            .testTag("batch_download_retry_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (batchStatus != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تحميل ${batchStatus.labelAr}: ${toArabicDigits(batchStatus.completed)} / ${toArabicDigits(batchStatus.total)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onCancelBatch) {
                        Text("إيقاف")
                    }
                }
                LinearProgressIndicator(
                    progress = { batchStatus.fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            } else if (failedBatchCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تعذر تحميل ${toArabicDigits(failedBatchCount)} مقطع — يمكنك إعادة المحاولة",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onRetryFailed,
                        modifier = Modifier.testTag("retry_failed_batch_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة تحميل المقاطع الفاشلة")
                        Spacer(Modifier.width(6.dp))
                        Text("إعادة")
                    }
                }
            }
        }
    }
}

/**
 * Full Custom Playlist Manager & Detail bottom sheet:
 * Play All, Shuffle, Download Entire Playlist Offline, Duplicate, Edit Name/Desc,
 * Move tracks Up/Down, and Remove tracks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochyPlaylistDetailSheet(
    playlist: MochyPlaylist,
    resolvedTracks: List<AudioTrackItem>,
    downloadedIds: Set<String>,
    batchStatus: BatchDownloadStatus?,
    failedBatchCount: Int,
    onPlayTrack: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onShufflePlay: (List<AudioTrackItem>) -> Unit,
    onDownloadAllOffline: (String, List<AudioTrackItem>) -> Unit,
    onRetryFailedBatch: () -> Unit,
    onCancelBatch: () -> Unit,
    onUpdateDetails: (playlistId: String, nameAr: String, descriptionAr: String) -> Unit,
    onDuplicatePlaylist: (playlistId: String) -> Unit,
    onDeletePlaylist: (playlistId: String) -> Unit,
    onMoveTrack: (playlistId: String, fromIndex: Int, toIndex: Int) -> Unit,
    onRemoveTrack: (playlistId: String, trackId: String) -> Unit,
    onDismiss: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var editName by remember(playlist.id, playlist.nameAr) { mutableStateOf(playlist.nameAr) }
    var editDesc by remember(playlist.id, playlist.descriptionAr) { mutableStateOf(playlist.descriptionAr) }

    val downloadableTracks = remember(resolvedTracks) {
        resolvedTracks.filterNot { it.isLiveStream || it.isLocal }
    }
    val downloadedCount = remember(downloadableTracks, downloadedIds) {
        downloadableTracks.count { OfflineAudioDownloadManager.isTrackDownloaded(it.id, downloadedIds) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.nameAr,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = buildString {
                        if (playlist.descriptionAr.isNotBlank()) {
                            append(playlist.descriptionAr)
                            append(" • ")
                        }
                        append("${toArabicDigits(resolvedTracks.size)} مقطع")
                        if (downloadedCount > 0) {
                            append(" • ${toArabicDigits(downloadedCount)} بدون إنترنت")
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل اسم ووصف القائمة")
                    }
                    IconButton(onClick = {
                        onDuplicatePlaylist(playlist.id)
                        onDismiss()
                    }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "تكرار القائمة")
                    }
                    IconButton(onClick = {
                        onDeletePlaylist(playlist.id)
                        onDismiss()
                    }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف القائمة",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Primary actions: Play All / Shuffle / Download All Offline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (resolvedTracks.isNotEmpty()) {
                            onPlayTrack(resolvedTracks.first(), resolvedTracks)
                            onDismiss()
                        }
                    },
                    enabled = resolvedTracks.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("playlist_detail_play_all_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل الكل")
                    Spacer(Modifier.width(4.dp))
                    Text("تشغيل")
                }

                Button(
                    onClick = {
                        if (resolvedTracks.isNotEmpty()) {
                            onShufflePlay(resolvedTracks)
                            onDismiss()
                        }
                    },
                    enabled = resolvedTracks.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "تشغيل عشوائي")
                    Spacer(Modifier.width(4.dp))
                    Text("عشوائي")
                }

                if (downloadableTracks.isNotEmpty()) {
                    val allSaved = downloadedCount >= downloadableTracks.size
                    Button(
                        onClick = { onDownloadAllOffline(playlist.nameAr, downloadableTracks) },
                        enabled = !allSaved,
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("playlist_detail_download_all_btn")
                    ) {
                        Icon(
                            imageVector = if (allSaved) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                            contentDescription = "تحميل القائمة كاملة بدون إنترنت"
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (allSaved) "محفوظة" else "تحميل الكل")
                    }
                }
            }

            BatchDownloadRetryBanner(
                batchStatus = batchStatus,
                failedBatchCount = failedBatchCount,
                onRetryFailed = onRetryFailedBatch,
                onCancelBatch = onCancelBatch
            )

            if (resolvedTracks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "هذه القائمة فارغة حالياً — أضف أي سورة أو دعاء من الاستوديو أو من المشغّل.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(resolvedTracks, key = { idx, t -> "${t.id}_$idx" }) { index, track ->
                        val isSaved = OfflineAudioDownloadManager.isTrackDownloaded(track.id, downloadedIds)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPlayTrack(track, resolvedTracks)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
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
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append(track.artistAr)
                                            if (isSaved) append(" • محفوظة")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Reorder Up / Down + Remove
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (index > 0) {
                                        IconButton(onClick = { onMoveTrack(playlist.id, index, index - 1) }) {
                                            Icon(
                                                Icons.Rounded.ArrowUpward,
                                                contentDescription = "نقل المقطع للأعلى",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    if (index < resolvedTracks.lastIndex) {
                                        IconButton(onClick = { onMoveTrack(playlist.id, index, index + 1) }) {
                                            Icon(
                                                Icons.Rounded.ArrowDownward,
                                                contentDescription = "نقل المقطع للأسفل",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onRemoveTrack(playlist.id, track.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "إزالة المقطع من القائمة",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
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

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("تعديل القائمة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("اسم القائمة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("وصف مختصر (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (editName.isNotBlank()) {
                        onUpdateDetails(playlist.id, editName, editDesc)
                    }
                    showEditDialog = false
                }) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
