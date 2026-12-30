package com.example.service

import android.content.Context
import com.example.data.remote.NetworkClients
import com.example.domain.toArabicDigits
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Offline Audio Download Manager for Raqeem Audio Studio & Quran Recitations:
 * - Downloads full Surah / Dua / Adhan MP3s atomically into `filesDir/offline_audio`
 * - Emits live per-track download progress (0f..1f), downloaded IDs set, and total storage bytes
 * - Supports cancellation, single-track delete, and clear-all
 * - Resolves local `file://` URIs transparently inside AudioPlayerController so saved tracks
 *   play instantaneously with zero signal (flights, shrines, rural travel)
 */
object OfflineAudioDownloadManager {

    private const val DIR_NAME = "offline_audio"
    private const val MIN_VALID_BYTES = 8 * 1024L

    private val downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()

    private val _downloadedIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadedIds: StateFlow<Set<String>> = _downloadedIds.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Float>> = _downloadProgress.asStateFlow()

    private val _totalBytes = MutableStateFlow(0L)
    val totalBytes: StateFlow<Long> = _totalBytes.asStateFlow()

    fun storageDir(context: Context): File =
        File(context.applicationContext.filesDir, DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    fun fileForTrack(context: Context, trackId: String): File {
        val safeId = sanitizeId(trackId)
        return File(storageDir(context), "$safeId.mp3")
    }

    private fun fileForUrlHash(context: Context, url: String): File {
        val digest = MessageDigest.getInstance("SHA-1")
            .digest(url.toByteArray(Charsets.UTF_8))
            .take(10)
            .joinToString("") { "%02x".format(it) }
        return File(storageDir(context), "url_$digest.mp3")
    }

    fun canonicalKey(trackId: String): String = sanitizeId(trackId)

    fun isTrackDownloaded(trackId: String, downloadedIds: Set<String>): Boolean =
        trackId in downloadedIds || sanitizeId(trackId) in downloadedIds

    fun progressForTrack(trackId: String, progressMap: Map<String, Float>): Float? =
        progressMap[trackId] ?: progressMap[sanitizeId(trackId)]

    private fun sanitizeId(trackId: String): String =
        trackId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80).ifEmpty { "track" }

    fun isDownloaded(context: Context, trackId: String): Boolean {
        val f = fileForTrack(context, trackId)
        return f.isFile && f.length() >= MIN_VALID_BYTES
    }

    fun refreshState(context: Context): Set<String> {
        val dir = storageDir(context)
        val files = dir.listFiles()?.filter { it.isFile && it.name.endsWith(".mp3") && it.length() >= MIN_VALID_BYTES }
            .orEmpty()
        var bytes = 0L
        val ids = HashSet<String>(files.size)
        for (f in files) {
            bytes += f.length()
            ids.add(f.name.removeSuffix(".mp3"))
        }
        _totalBytes.value = bytes
        _downloadedIds.value = ids
        return ids
    }

    /**
     * Resolves a local `file://` URI if this track or URL was saved offline; otherwise returns [streamUrl].
     */
    fun resolvePlaybackUrl(context: Context, trackId: String?, streamUrl: String): String {
        if (streamUrl.startsWith("content://") || streamUrl.startsWith("file://")) return streamUrl
        if (!trackId.isNullOrBlank()) {
            val byId = fileForTrack(context, trackId)
            if (byId.isFile && byId.length() >= MIN_VALID_BYTES) {
                return byId.toURI().toString()
            }
        }
        val byUrl = fileForUrlHash(context, streamUrl)
        if (byUrl.isFile && byUrl.length() >= MIN_VALID_BYTES) {
            return byUrl.toURI().toString()
        }
        return streamUrl
    }

    fun startDownload(
        context: Context,
        trackId: String,
        streamUrl: String,
        onFinished: ((Boolean) -> Unit)? = null
    ) {
        val safeKey = sanitizeId(trackId)
        if (activeJobs.containsKey(safeKey)) return
        val appCtx = context.applicationContext
        val job = downloadScope.launch {
            val ok = downloadSync(appCtx, trackId, streamUrl)
            withContext(Dispatchers.Main.immediate) {
                onFinished?.invoke(ok)
            }
        }
        activeJobs[safeKey] = job
        job.invokeOnCompletion { activeJobs.remove(safeKey) }
    }

    fun cancelDownload(trackId: String) {
        val safeKey = sanitizeId(trackId)
        activeJobs.remove(safeKey)?.cancel()
        _downloadProgress.value = _downloadProgress.value - safeKey
    }

    suspend fun downloadSync(context: Context, trackId: String, streamUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            val appCtx = context.applicationContext
            val safeKey = sanitizeId(trackId)
            if (isDownloaded(appCtx, trackId)) {
                refreshState(appCtx)
                return@withContext true
            }
            if (streamUrl.startsWith("content://") || streamUrl.startsWith("file://")) {
                return@withContext true
            }
            val target = fileForTrack(appCtx, trackId)
            val tmp = File(target.parentFile, "${target.name}.tmp")
            _downloadProgress.value = _downloadProgress.value + (safeKey to 0.02f)

            try {
                NetworkClients.init(appCtx)
                var effectiveUrl = streamUrl
                var customUserAgent: String? = null
                if (streamUrl.startsWith("mochy://yt/")) {
                    val vid = streamUrl.removePrefix("mochy://yt/").trim()
                    val resolved = com.example.data.remote.MochyOnlineSearchEngine.resolveStream(vid, forceRefresh = false)
                        ?: return@withContext false
                    effectiveUrl = resolved.streamUrl
                    customUserAgent = resolved.userAgent
                }
                val client = NetworkClients.okHttpClient.newBuilder()
                    .readTimeout(120, TimeUnit.SECONDS)
                    .build()
                val reqBuilder = Request.Builder().url(effectiveUrl).get()
                if (!customUserAgent.isNullOrBlank()) {
                    reqBuilder.header("User-Agent", customUserAgent)
                }
                val req = reqBuilder.build()
                client.newCall(req).execute().use { response ->
                    if (!response.isSuccessful) return@withContext false
                    val body = response.body ?: return@withContext false
                    val contentLen = body.contentLength()
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var lastReported = 0L

                    body.byteStream().use { input ->
                        tmp.outputStream().use { output ->
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (contentLen > 0L && downloaded - lastReported >= 48 * 1024L) {
                                    lastReported = downloaded
                                    val progress = (downloaded.toFloat() / contentLen.toFloat()).coerceIn(0.03f, 0.99f)
                                    _downloadProgress.value = _downloadProgress.value + (safeKey to progress)
                                }
                            }
                        }
                    }
                }
                if (tmp.length() < MIN_VALID_BYTES) {
                    tmp.delete()
                    return@withContext false
                }
                if (target.exists()) target.delete()
                if (!tmp.renameTo(target)) {
                    tmp.copyTo(target, overwrite = true)
                    tmp.delete()
                }
                refreshState(appCtx)
                true
            } catch (ce: CancellationException) {
                tmp.delete()
                throw ce
            } catch (_: Exception) {
                tmp.delete()
                false
            } finally {
                _downloadProgress.value = _downloadProgress.value - safeKey
            }
        }

    suspend fun deleteTrack(context: Context, trackId: String): Boolean = withContext(Dispatchers.IO) {
        cancelDownload(trackId)
        val f = fileForTrack(context, trackId)
        val deleted = !f.exists() || f.delete()
        refreshState(context)
        deleted
    }

    suspend fun clearAll(context: Context) = withContext(Dispatchers.IO) {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        _downloadProgress.value = emptyMap()
        storageDir(context).listFiles()?.forEach { it.delete() }
        refreshState(context)
    }

    fun formatBytesAr(bytes: Long): String {
        if (bytes <= 0L) return "٠ ك.ب"
        val kb = bytes / 1024.0
        return if (kb < 1024.0) {
            "${toArabicDigits(kb.toInt().toString())} ك.ب"
        } else {
            val mb = kb / 1024.0
            "${toArabicDigits(String.format(Locale.US, "%.1f", mb))} م.ب"
        }
    }
}
