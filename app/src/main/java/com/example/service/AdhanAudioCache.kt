package com.example.service

import android.content.Context
import com.example.data.remote.NetworkClients
import com.example.data.seed.RaqeemStaticData
import com.example.domain.MuezzinItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Offline Adhan Audio Cache:
 * Downloads selected Muezzin MP3 files atomically into app internal storage (`filesDir/adhan_cache`)
 * so scheduled prayer alarms play the real Adhan voice 100% offline — even in Deep Doze or airplane mode.
 */
object AdhanAudioCache {

    private const val CACHE_DIR_NAME = "adhan_cache"
    private const val MIN_VALID_AUDIO_BYTES = 8 * 1024L

    private val inFlightDownloads = ConcurrentHashMap.newKeySet<String>()

    private val _cachedIds = MutableStateFlow<Set<String>>(emptySet())
    val cachedIds: StateFlow<Set<String>> = _cachedIds.asStateFlow()

    private val _downloadingIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadingIds: StateFlow<Set<String>> = _downloadingIds.asStateFlow()

    fun cacheDir(context: Context): File =
        File(context.applicationContext.filesDir, CACHE_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    fun cacheFileFor(context: Context, muezzinId: String): File {
        val safeId = muezzinId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(cacheDir(context), "$safeId.mp3")
    }

    fun isCached(context: Context, muezzinId: String): Boolean {
        val f = cacheFileFor(context, muezzinId)
        return f.isFile && f.length() >= MIN_VALID_AUDIO_BYTES
    }

    fun refreshCachedState(context: Context): Set<String> {
        val present = RaqeemStaticData.muezzins
            .map { it.id }
            .filter { isCached(context, it) }
            .toSet()
        _cachedIds.value = present
        return present
    }

    /**
     * Resolves an offline cached Adhan file for alarms: prefers the user's selected Muezzin,
     * falls back to any other cached Muezzin file, or returns null (caller plays bundled offline chime).
     */
    fun resolveOfflineAlarmFile(context: Context, preferredMuezzinId: String): File? {
        val preferred = cacheFileFor(context, preferredMuezzinId)
        if (preferred.isFile && preferred.length() >= MIN_VALID_AUDIO_BYTES) {
            return preferred
        }
        return RaqeemStaticData.muezzins
            .asSequence()
            .map { cacheFileFor(context, it.id) }
            .firstOrNull { it.isFile && it.length() >= MIN_VALID_AUDIO_BYTES }
    }

    /**
     * Returns local `file://` URI if cached offline, otherwise returns the remote stream URL.
     */
    fun resolvePlaybackUrl(context: Context, muezzin: MuezzinItem): String {
        val file = cacheFileFor(context, muezzin.id)
        return if (file.isFile && file.length() >= MIN_VALID_AUDIO_BYTES) {
            file.toURI().toString()
        } else {
            muezzin.previewStreamUrl
        }
    }

    /**
     * Downloads and caches a Muezzin MP3 atomically off the main thread. Safe to call repeatedly.
     */
    suspend fun ensureCached(context: Context, muezzinId: String): Boolean = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        if (isCached(appCtx, muezzinId)) {
            refreshCachedState(appCtx)
            return@withContext true
        }
        val muezzin = RaqeemStaticData.muezzins.firstOrNull { it.id == muezzinId }
            ?: return@withContext false
        if (!inFlightDownloads.add(muezzinId)) {
            return@withContext false
        }
        _downloadingIds.value = _downloadingIds.value + muezzinId
        val target = cacheFileFor(appCtx, muezzinId)
        val tmp = File(target.parentFile, "${target.name}.tmp")
        try {
            if (!RaqeemSecurityGuard.hasSufficientStorage(cacheDir(appCtx))) {
                return@withContext false
            }
            val safeUrl = RaqeemSecurityGuard.validateSafeRemoteUrl(
                rawUrl = muezzin.previewStreamUrl,
                allowHttpUpgrade = true
            ) ?: return@withContext false
            NetworkClients.init(appCtx)
            val request = Request.Builder()
                .url(safeUrl)
                .get()
                .build()
            val downloadClient = NetworkClients.downloadOkHttpClient
            val maxAdhanBytes = 20L * 1024L * 1024L
            var exceededCap = false
            downloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext false
                val body = response.body ?: return@withContext false
                if (body.contentLength() > maxAdhanBytes) return@withContext false
                val buffer = ByteArray(16 * 1024)
                var total = 0L
                body.byteStream().use { input ->
                    tmp.outputStream().use { out ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            total += read
                            if (total > maxAdhanBytes) {
                                exceededCap = true
                                break
                            }
                            out.write(buffer, 0, read)
                        }
                    }
                }
            }
            if (exceededCap || tmp.length() < MIN_VALID_AUDIO_BYTES) {
                tmp.delete()
                return@withContext false
            }
            if (target.exists()) target.delete()
            val moved = tmp.renameTo(target)
            if (!moved) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            refreshCachedState(appCtx)
            true
        } catch (_: Exception) {
            tmp.delete()
            false
        } finally {
            inFlightDownloads.remove(muezzinId)
            _downloadingIds.value = _downloadingIds.value - muezzinId
        }
    }
}
