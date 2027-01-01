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

data class BatchDownloadStatus(
    val labelAr: String,
    val completed: Int,
    val total: Int,
    val failed: Int = 0,
    val currentTitleAr: String = ""
) {
    val fraction: Float
        get() = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Resilient Offline Audio Download Manager v2 for Raqeem Audio Studio, Quran & Dua Recitations:
 * - Downloads full Surah / Dua / Adhan / YouTube audio atomically into `filesDir/offline_audio`
 * - Supports HTTP Range resume (`Range: bytes=existing-`) for partial `.tmp` files interrupted by weak networks
 * - Retries failed transfers up to 3 times with backoff & automatic YouTube client rotation
 * - Tracks failed batch items so users can retry failed tracks in a single tap
 * - Resolves local `file://` URIs transparently inside AudioPlayerController
 */
object OfflineAudioDownloadManager {

    private const val DIR_NAME = "offline_audio"
    private const val MIN_VALID_BYTES = 8 * 1024L
    private const val MAX_DOWNLOAD_ATTEMPTS = 3

    private val downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    @Volatile
    private var batchJob: Job? = null
    @Volatile
    private var lastFailedBatchItems: List<Pair<String, String>> = emptyList()
    @Volatile
    private var lastFailedBatchLabel: String = ""

    private val _downloadedIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadedIds: StateFlow<Set<String>> = _downloadedIds.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Float>> = _downloadProgress.asStateFlow()

    private val _totalBytes = MutableStateFlow(0L)
    val totalBytes: StateFlow<Long> = _totalBytes.asStateFlow()

    private val _batchStatus = MutableStateFlow<BatchDownloadStatus?>(null)
    val batchStatus: StateFlow<BatchDownloadStatus?> = _batchStatus.asStateFlow()

    private val _failedBatchCount = MutableStateFlow(0)
    val failedBatchCount: StateFlow<Int> = _failedBatchCount.asStateFlow()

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
     * Deletes orphaned `.tmp` partial downloads older than 48 hours that are not actively downloading.
     */
    fun pruneStaleTempFiles(context: Context, maxAgeMs: Long = 48L * 60L * 60L * 1000L) {
        runCatching {
            val dir = storageDir(context)
            val cutoff = System.currentTimeMillis() - maxAgeMs
            dir.listFiles()?.forEach { f ->
                if (f.isFile && f.name.endsWith(".tmp") && f.lastModified() < cutoff) {
                    val key = f.name.removeSuffix(".mp3.tmp")
                    if (!activeJobs.containsKey(key)) {
                        f.delete()
                    }
                }
            }
        }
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

    fun startBatchDownload(
        context: Context,
        labelAr: String,
        items: List<Pair<String, String>>,
        onFinished: ((completed: Int, failed: Int) -> Unit)? = null
    ) {
        val appCtx = context.applicationContext
        val pending = items.filter { (id, url) ->
            url.isNotBlank() &&
                !url.startsWith("content://") &&
                !url.startsWith("file://") &&
                !isDownloaded(appCtx, id)
        }
        if (pending.isEmpty()) {
            onFinished?.invoke(0, 0)
            return
        }
        cancelBatchDownload()
        lastFailedBatchItems = emptyList()
        _failedBatchCount.value = 0
        batchJob = downloadScope.launch {
            var completed = 0
            val failedList = ArrayList<Pair<String, String>>()
            _batchStatus.value = BatchDownloadStatus(labelAr, 0, pending.size, 0)
            try {
                for ((trackId, url) in pending) {
                    val ok = downloadSync(appCtx, trackId, url)
                    if (ok) completed++ else failedList.add(trackId to url)
                    _batchStatus.value = BatchDownloadStatus(labelAr, completed, pending.size, failedList.size)
                }
            } finally {
                lastFailedBatchItems = failedList
                lastFailedBatchLabel = labelAr
                _failedBatchCount.value = failedList.size
                _batchStatus.value = null
            }
            withContext(Dispatchers.Main.immediate) {
                onFinished?.invoke(completed, failedList.size)
            }
        }
    }

    fun retryFailedBatch(
        context: Context,
        onFinished: ((completed: Int, failed: Int) -> Unit)? = null
    ) {
        val toRetry = lastFailedBatchItems
        if (toRetry.isEmpty()) return
        startBatchDownload(
            context = context,
            labelAr = lastFailedBatchLabel.ifBlank { "إعادة التحميل" },
            items = toRetry,
            onFinished = onFinished
        )
    }

    fun cancelBatchDownload() {
        batchJob?.cancel()
        batchJob = null
        _batchStatus.value = null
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
            if (!RaqeemSecurityGuard.hasSufficientStorage(storageDir(appCtx))) {
                return@withContext false
            }
            _downloadProgress.value = _downloadProgress.value + (safeKey to 0.02f)

            var lastFailedClient: String? = null
            try {
                NetworkClients.init(appCtx)
                val client = NetworkClients.downloadOkHttpClient

                for (attempt in 1..MAX_DOWNLOAD_ATTEMPTS) {
                    var effectiveUrl = streamUrl
                    var customUserAgent: String? = null
                    var resolvedClientName: String? = null
                    val isYt = streamUrl.startsWith("mochy://yt/")
                    val isSearchScheme = streamUrl.startsWith("mochy://search/")

                    if (isYt || isSearchScheme) {
                        val resolved = if (isYt) {
                            val vid = streamUrl.removePrefix("mochy://yt/").trim()
                            com.example.data.remote.MochyOnlineSearchEngine.resolveStream(
                                videoId = vid,
                                forceRefresh = attempt > 1,
                                excludeClient = lastFailedClient
                            )
                        } else {
                            val query = streamUrl.removePrefix("mochy://search/").trim()
                            com.example.data.remote.MochyOnlineSearchEngine.resolveSearchQueryStream(
                                query = query,
                                forceRefresh = attempt > 1,
                                excludeClient = lastFailedClient
                            )
                        }
                        if (resolved == null) {
                            if (attempt < MAX_DOWNLOAD_ATTEMPTS) {
                                kotlinx.coroutines.delay(900L * attempt)
                                continue
                            }
                            return@withContext false
                        }
                        effectiveUrl = resolved.streamUrl
                        customUserAgent = resolved.userAgent
                        resolvedClientName = resolved.clientName
                    }

                    val safeRemoteUrl = RaqeemSecurityGuard.validateSafeRemoteUrl(
                        rawUrl = effectiveUrl,
                        allowHttpUpgrade = true
                    ) ?: return@withContext false

                    val existingBytes = if (tmp.isFile && tmp.length() > 0L) tmp.length() else 0L
                    val reqBuilder = Request.Builder().url(safeRemoteUrl).get()
                    if (!customUserAgent.isNullOrBlank()) {
                        reqBuilder.header("User-Agent", customUserAgent)
                    }
                    if (existingBytes > 0L && !isYt && !isSearchScheme) {
                        reqBuilder.header("Range", "bytes=$existingBytes-")
                    }

                    val attemptOk = try {
                        client.newCall(reqBuilder.build()).execute().use { response ->
                            if (response.code == 416 && existingBytes >= MIN_VALID_BYTES) {
                                // Already downloaded in full
                                true
                            } else if (!response.isSuccessful) {
                                if (isYt && resolvedClientName != null) {
                                    lastFailedClient = resolvedClientName
                                }
                                false
                            } else {
                                val body = response.body ?: return@use false
                                val isPartialResume = response.code == 206 && existingBytes > 0L
                                val contentLen = body.contentLength()
                                val totalLen = if (contentLen > 0L) {
                                    if (isPartialResume) existingBytes + contentLen else contentLen
                                } else {
                                    -1L
                                }
                                if (totalLen > RaqeemSecurityGuard.MAX_AUDIO_DOWNLOAD_BYTES) {
                                    return@use false
                                }
                                val buffer = ByteArray(24 * 1024)
                                var downloaded = if (isPartialResume) existingBytes else 0L
                                var lastReported = downloaded
                                var exceededLimit = false

                                body.byteStream().use { input ->
                                    java.io.FileOutputStream(tmp, isPartialResume).use { output ->
                                        while (true) {
                                            val read = input.read(buffer)
                                            if (read == -1) break
                                            downloaded += read
                                            if (downloaded > RaqeemSecurityGuard.MAX_AUDIO_DOWNLOAD_BYTES) {
                                                exceededLimit = true
                                                break
                                            }
                                            output.write(buffer, 0, read)
                                            if (totalLen > 0L && downloaded - lastReported >= 48 * 1024L) {
                                                lastReported = downloaded
                                                val progress = (downloaded.toFloat() / totalLen.toFloat()).coerceIn(0.03f, 0.99f)
                                                _downloadProgress.value = _downloadProgress.value + (safeKey to progress)
                                            }
                                        }
                                    }
                                }
                                if (exceededLimit) {
                                    tmp.delete()
                                    false
                                } else {
                                    tmp.length() >= MIN_VALID_BYTES
                                }
                            }
                        }
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (_: Exception) {
                        if (isYt && resolvedClientName != null) {
                            lastFailedClient = resolvedClientName
                        }
                        false
                    }

                    if (attemptOk) {
                        if (target.exists()) target.delete()
                        if (!tmp.renameTo(target)) {
                            tmp.copyTo(target, overwrite = true)
                            tmp.delete()
                        }
                        refreshState(appCtx)
                        return@withContext true
                    }

                    if (attempt < MAX_DOWNLOAD_ATTEMPTS) {
                        kotlinx.coroutines.delay(1_100L * attempt)
                    }
                }
                false
            } catch (ce: CancellationException) {
                tmp.delete()
                throw ce
            } catch (_: Exception) {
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
        cancelBatchDownload()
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
