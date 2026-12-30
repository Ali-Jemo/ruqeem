package com.example.data.remote

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.LruCache
import androidx.compose.runtime.Immutable
import com.example.data.local.OfflineQuranStore
import com.example.domain.AudioTrackItem
import com.example.domain.QuranReciter
import com.example.domain.SyncedTextLine
import com.example.domain.TimedLyricWord
import com.example.domain.toArabicDigits
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.net.URLEncoder
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.charset.Charset
import java.util.Locale
import kotlin.math.abs

typealias LyricsResult = MochyLyricsEngine.LyricsResult

/**
 * Synced Lyrics & 114-Surah Quran Follow-Along Engine modeled after Mochy Music:
 * 1. Offline full 114-Surah Quran auto-lyrics weighted by ayah character length
 * 2. Pre-attached curated / Adhan synced lines
 * 3. Zero-RAM-bloat pure-Kotlin embedded audio tag reader (ID3v2 SYLT/USLT/TXXX, FLAC, OGG Opus/Vorbis, MP4 ©lyr)
 * 4. Online LRCLib API (`/api/get` + `/api/search`) with LRC & karaoke word-sync `<mm:ss.xx>` parsing
 */
object MochyLyricsEngine {

    @Immutable
    data class LyricsResult(
        val lines: List<SyncedTextLine>,
        val providerAr: String,
        val isWordSynced: Boolean = false,
        val isTimeSynced: Boolean = false
    )

    private const val LRCLIB_USER_AGENT = "Raqeem-MochyStudio/1.2"
    private const val LRCLIB_GET_URL = "https://lrclib.net/api/get"
    private const val LRCLIB_SEARCH_URL = "https://lrclib.net/api/search"

    private val lyricsCache = LruCache<String, LyricsResult>(48)

    // Escaped closing brackets and braces for Android ICU Regex engine strictness
    private val OFFSET_TAG_REGEX = Regex("""^\[offset:\s*([+-]?\d+)\s*\]$""", RegexOption.IGNORE_CASE)
    private val META_TAG_REGEX = Regex("""^\[[a-zA-Z]{2,8}:[^\]]*\]$""")
    private val LEADING_TIMESTAMPS_REGEX = Regex("""^((?:\[\d{1,3}:\d{2}(?:[.:]\d{1,3})?\]\s*)+)(.*)$""")
    private val SINGLE_TIMESTAMP_REGEX = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?\]""")
    private val WORD_TAG_REGEX = Regex("""<(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?>\s*([^<]*)""")
    private val AGENT_TAG_REGEX = Regex("""\{agent:[^}]+\}""", RegexOption.IGNORE_CASE)
    private val BG_TAG_REGEX = Regex("""^\{bg\}\s*""", RegexOption.IGNORE_CASE)
    private val HEX_ENTITY_REGEX = Regex("""&#x([0-9a-fA-F]+);""")
    private val DEC_ENTITY_REGEX = Regex("""&#(\d+);""")
    private val MP3QURAN_SURAH_REGEX = Regex("""mp3quran\.net/.+/(\d{3})\.mp3""", RegexOption.IGNORE_CASE)
    private val TITLE_NOISE_REGEX = Regex(
        """(\s*[\[(](?:official\s*(?:music\s*)?(?:video|audio|lyric\s*video)|lyrics?|hd|4k|hq|mv|audio|video|full\s*hd|حصري[اً]*|فيديو\s*كليب|كلمات|صوت\s*فقط|نسخة\s*أصلية)[\])])+""",
        RegexOption.IGNORE_CASE
    )

    private val BUILT_IN_SURAH_SLUGS = mapOf(
        "fatiha" to 1,
        "baqarah" to 2,
        "kahf" to 18,
        "maryam" to 19,
        "yasin" to 36,
        "rahman" to 55,
        "waqiah" to 56,
        "mulk" to 67,
        "ikhlas" to 112,
        "falaq" to 113,
        "nas" to 114
    )

    fun clearCache() {
        lyricsCache.evictAll()
    }

    // -----------------------------------------------------------------------------------------
    // Public API: LRC / Enhanced Karaoke LRC / Plain Text Parser
    // -----------------------------------------------------------------------------------------

    fun parseLrc(rawText: String): List<SyncedTextLine> {
        if (rawText.isBlank()) return emptyList()

        val trimmedRaw = rawText.trim()
        val unwrapped = if (trimmedRaw.length >= 2 && trimmedRaw.startsWith('"') && trimmedRaw.endsWith('"')) {
            trimmedRaw.substring(1, trimmedRaw.length - 1)
        } else {
            trimmedRaw
        }
        val cleaned = decodeHtmlEntities(
            unwrapped
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\\r\\n", "\n")
                .replace("\\n", "\n")
                .replace("\\t", "\t")
        )

        val rawLines = cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (rawLines.isEmpty()) return emptyList()

        var offsetMs = 0L
        val timedEntries = ArrayList<MutableTimedLine>(rawLines.size)

        var idx = 0
        while (idx < rawLines.size) {
            val line = rawLines[idx]

            val offsetMatch = OFFSET_TAG_REGEX.matchEntire(line)
            if (offsetMatch != null) {
                offsetMs = offsetMatch.groupValues[1].toLongOrNull() ?: 0L
                idx++
                continue
            }

            if (META_TAG_REGEX.matches(line)) {
                idx++
                continue
            }

            // Skip Mochy companion next-line `<word:start:end|...>` lines handled alongside parent line
            if (line.startsWith("<") && line.endsWith(">") && line.contains("|")) {
                idx++
                continue
            }

            val tsMatch = LEADING_TIMESTAMPS_REGEX.matchEntire(line)
            if (tsMatch != null) {
                val timestampsBlock = tsMatch.groupValues[1]
                val lineTimestamps = SINGLE_TIMESTAMP_REGEX.findAll(timestampsBlock).map {
                    parseTimestampMs(it.groupValues[1], it.groupValues[2], it.groupValues[3], offsetMs)
                }.toList()
                var content = tsMatch.groupValues[2].trim()

                // Strip {agent:...} tags
                if (AGENT_TAG_REGEX.containsMatchIn(content)) {
                    content = AGENT_TAG_REGEX.replace(content, "").trim()
                }

                // Detect {bg} or full-line parenthesized background vocal markers
                var isBg = false
                if (BG_TAG_REGEX.containsMatchIn(content)) {
                    isBg = true
                    content = BG_TAG_REGEX.replace(content, "").trim()
                }

                // Parse inline enhanced karaoke word tags `<mm:ss.xx>word`
                val hasWordTags = WORD_TAG_REGEX.containsMatchIn(content)
                var plainLineText: String
                val parsedWords: List<TimedLyricWord>
                var hasExplicitLastWordEnd = false

                if (hasWordTags) {
                    val wordMatches = WORD_TAG_REGEX.findAll(content).toList()
                    val firstTagStart = wordMatches.first().range.first
                    val leadingText = if (firstTagStart > 0) content.substring(0, firstTagStart).trim() else ""
                    val builtWords = ArrayList<TimedLyricWord>(wordMatches.size + 1)
                    val sb = StringBuilder()

                    if (leadingText.isNotEmpty()) {
                        val firstTagMs = parseTimestampMs(
                            wordMatches.first().groupValues[1],
                            wordMatches.first().groupValues[2],
                            wordMatches.first().groupValues[3],
                            offsetMs
                        )
                        val lineFirstTs = lineTimestamps.firstOrNull() ?: firstTagMs
                        builtWords.add(
                            TimedLyricWord(
                                text = leadingText,
                                startMs = lineFirstTs,
                                endMs = firstTagMs.coerceAtLeast(lineFirstTs + 80L)
                            )
                        )
                        sb.append(leadingText)
                    }

                    for (wIdx in wordMatches.indices) {
                        val wm = wordMatches[wIdx]
                        val wStart = parseTimestampMs(wm.groupValues[1], wm.groupValues[2], wm.groupValues[3], offsetMs)
                        val hasNext = wIdx + 1 < wordMatches.size
                        val wEnd = if (hasNext) {
                            val nextM = wordMatches[wIdx + 1]
                            parseTimestampMs(nextM.groupValues[1], nextM.groupValues[2], nextM.groupValues[3], offsetMs)
                        } else {
                            wStart + 600L
                        }
                        val wordText = wm.groupValues[4].trim()
                        if (wordText.isNotEmpty()) {
                            if (sb.isNotEmpty()) sb.append(' ')
                            sb.append(wordText)
                            builtWords.add(
                                TimedLyricWord(
                                    text = wordText,
                                    startMs = wStart,
                                    endMs = wEnd.coerceAtLeast(wStart + 80L)
                                )
                            )
                            hasExplicitLastWordEnd = hasNext
                        }
                    }
                    plainLineText = sb.toString().trim()
                    parsedWords = builtWords
                } else {
                    plainLineText = content
                    // Check companion Mochy word-timing line on next line (`<word:startSec:endSec|...>`)
                    val nextLine = rawLines.getOrNull(idx + 1)
                    parsedWords = if (nextLine != null && nextLine.startsWith("<") && nextLine.endsWith(">") && nextLine.contains(':')) {
                        hasExplicitLastWordEnd = true
                        parseCompanionWordLine(nextLine.removeSurrounding("<", ">"))
                    } else {
                        emptyList()
                    }
                }

                if (!isBg && isParenthesizedBackground(plainLineText)) {
                    isBg = true
                }

                if (plainLineText.isNotEmpty() && lineTimestamps.isNotEmpty()) {
                    val baseTs = lineTimestamps.first()
                    for (timeMs in lineTimestamps) {
                        val delta = timeMs - baseTs
                        val shiftedWords = if (delta == 0L || parsedWords.isEmpty()) {
                            parsedWords
                        } else {
                            parsedWords.map { w ->
                                w.copy(
                                    startMs = (w.startMs + delta).coerceAtLeast(0L),
                                    endMs = (w.endMs + delta).coerceAtLeast(80L)
                                )
                            }
                        }
                        timedEntries.add(
                            MutableTimedLine(
                                timeMs = timeMs,
                                text = plainLineText,
                                words = shiftedWords,
                                hasExplicitLastWordEnd = hasExplicitLastWordEnd,
                                isBackgroundVocal = isBg
                            )
                        )
                    }
                }
            }
            idx++
        }

        // Time-synced LRC path
        if (timedEntries.isNotEmpty()) {
            timedEntries.sortBy { it.timeMs }
            val lastStart = timedEntries.last().timeMs
            val totalSpanMs = (lastStart + 5_000L).coerceAtLeast(1_000L)

            return timedEntries.mapIndexed { i, item ->
                val nextStart = timedEntries.getOrNull(i + 1)?.timeMs
                val endMs = when {
                    nextStart != null && nextStart > item.timeMs -> nextStart
                    item.words.isNotEmpty() -> item.words.last().endMs.coerceAtLeast(item.timeMs + 800L)
                    else -> item.timeMs + 4_500L
                }
                val adjustedWords = if (item.words.isNotEmpty()) {
                    item.words.mapIndexed { wIdx, w ->
                        if (wIdx == item.words.lastIndex) {
                            val finalEnd = if (item.hasExplicitLastWordEnd) {
                                w.endMs.coerceIn(w.startMs + 80L, endMs.coerceAtLeast(w.startMs + 80L))
                            } else {
                                endMs.coerceAtLeast(w.startMs + 80L)
                            }
                            w.copy(endMs = finalEnd)
                        } else {
                            w
                        }
                    }
                } else {
                    emptyList()
                }
                val fraction = (item.timeMs.toFloat() / totalSpanMs.toFloat()).coerceIn(0f, 0.995f)
                SyncedTextLine(
                    fraction = fraction,
                    textAr = item.text,
                    noteAr = null,
                    timeMs = item.timeMs,
                    endTimeMs = endMs,
                    words = adjustedWords,
                    isBackgroundVocal = item.isBackgroundVocal
                )
            }
        }

        // Plain-text fallback (no LRC timestamps found)
        val plainLines = rawLines
            .filterNot { META_TAG_REGEX.matches(it) }
            .map { line ->
                var clean = AGENT_TAG_REGEX.replace(line, "").trim()
                val bgPrefix = BG_TAG_REGEX.containsMatchIn(clean)
                if (bgPrefix) clean = BG_TAG_REGEX.replace(clean, "").trim()
                val isBg = bgPrefix || isParenthesizedBackground(clean)
                clean to isBg
            }
            .filter { it.first.isNotEmpty() }

        if (plainLines.isEmpty()) return emptyList()
        val count = plainLines.size
        return plainLines.mapIndexed { i, (text, isBg) ->
            SyncedTextLine(
                fraction = if (count <= 1) 0f else (i.toFloat() / count.toFloat()).coerceIn(0f, 0.99f),
                textAr = text,
                noteAr = null,
                timeMs = null,
                endTimeMs = null,
                words = emptyList(),
                isBackgroundVocal = isBg
            )
        }
    }

    private data class MutableTimedLine(
        val timeMs: Long,
        val text: String,
        val words: List<TimedLyricWord>,
        val hasExplicitLastWordEnd: Boolean,
        val isBackgroundVocal: Boolean
    )

    private fun parseTimestampMs(minStr: String, secStr: String, fracStr: String, offsetMs: Long): Long {
        val min = minStr.toLongOrNull() ?: 0L
        val sec = secStr.toLongOrNull() ?: 0L
        val millis = when (fracStr.length) {
            0 -> 0L
            1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
            2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
            else -> fracStr.take(3).toLongOrNull() ?: 0L
        }
        return (min * 60_000L + sec * 1_000L + millis - offsetMs).coerceAtLeast(0L)
    }

    private fun parseCompanionWordLine(payload: String): List<TimedLyricWord> {
        if (payload.isBlank()) return emptyList()
        return runCatching {
            payload.split('|').mapNotNull { entry ->
                val parts = entry.split(':')
                if (parts.size != 3) return@mapNotNull null
                val word = parts[0].trim()
                val startSec = parts[1].toDoubleOrNull() ?: return@mapNotNull null
                val endSec = parts[2].toDoubleOrNull() ?: return@mapNotNull null
                if (word.isEmpty()) return@mapNotNull null
                val startMs = (startSec * 1000.0).toLong().coerceAtLeast(0L)
                val endMs = (endSec * 1000.0).toLong().coerceAtLeast(startMs + 80L)
                TimedLyricWord(text = word, startMs = startMs, endMs = endMs)
            }
        }.getOrDefault(emptyList())
    }

    private fun isParenthesizedBackground(text: String): Boolean {
        val trimmed = text.trim()
        return (trimmed.startsWith('(') && trimmed.endsWith(')') && trimmed.length >= 3) ||
            (trimmed.startsWith('（') && trimmed.endsWith('）') && trimmed.length >= 3)
    }

    private fun decodeHtmlEntities(text: String): String =
        text
            .replace(HEX_ENTITY_REGEX) { match ->
                match.groupValues[1].toIntOrNull(16)
                    ?.takeIf { it in 0..0x10FFFF }
                    ?.let { String(Character.toChars(it)) }
                    ?: match.value
            }
            .replace(DEC_ENTITY_REGEX) { match ->
                match.groupValues[1].toIntOrNull()
                    ?.takeIf { it in 0..0x10FFFF }
                    ?.let { String(Character.toChars(it)) }
                    ?: match.value
            }
            .replace("&apos;", "'")
            .replace("&quot;", "\"")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")

    // -----------------------------------------------------------------------------------------
    // Public API: Multi-Source Lyrics Loader (Quran 114 -> Pre-attached -> Embedded -> LRCLib)
    // -----------------------------------------------------------------------------------------

    suspend fun loadLyricsForTrack(context: Context, track: AudioTrackItem): LyricsResult {
        val cacheKey = track.id
        lyricsCache.get(cacheKey)?.let { return it }

        // 1. Full 114-Surah Quran Auto-Lyrics
        val surahNum = resolveSurahNumber(track)
        if (surahNum != null) {
            val ayahs = try {
                OfflineQuranStore.getSurahAyahs(context, surahNum, QuranReciter.ABDUL_BASIT)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                emptyList()
            }

            if (ayahs.isNotEmpty()) {
                val weights = ayahs.map { (it.textAr.length.coerceAtLeast(10) + 10).toLong() }
                val totalWeight = weights.sum().coerceAtLeast(1L)
                var cumulative = 0L
                val quranLines = ayahs.mapIndexed { idx, ayah ->
                    val frac = (cumulative.toFloat() / totalWeight.toFloat()).coerceIn(0f, 0.995f)
                    cumulative += weights[idx]
                    SyncedTextLine(
                        fraction = frac,
                        textAr = ayah.textAr,
                        noteAr = "الآية ${toArabicDigits(ayah.numberInSurah)}"
                    )
                }
                val result = LyricsResult(
                    lines = quranLines,
                    providerAr = "المصحف الشريف — رقيم",
                    isWordSynced = false,
                    isTimeSynced = false
                )
                lyricsCache.put(cacheKey, result)
                return result
            } else if (track.syncedLines.isNotEmpty()) {
                val fallback = buildPreAttachedResult(track.syncedLines)
                lyricsCache.put(cacheKey, fallback)
                return fallback
            }
        }

        // 2. Pre-attached synced lines (Adhan, curated tracks, live radio)
        if (track.syncedLines.isNotEmpty()) {
            val preAttached = buildPreAttachedResult(track.syncedLines)
            lyricsCache.put(cacheKey, preAttached)
            return preAttached
        }

        // 3. Embedded local file tags (ID3v2 SYLT/USLT/TXXX, FLAC, OGG Opus/Vorbis, MP4 ©lyr)
        if (track.isLocal) {
            val embeddedRaw = withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(track.streamUrl)
                    extractEmbeddedLyricsFromUri(context, uri)
                }.getOrNull()
            }
            if (!embeddedRaw.isNullOrBlank()) {
                val parsed = parseLrc(embeddedRaw)
                if (parsed.isNotEmpty()) {
                    val result = LyricsResult(
                        lines = parsed,
                        providerAr = "وسوم الملف المحلي",
                        isWordSynced = parsed.any { it.words.isNotEmpty() },
                        isTimeSynced = parsed.any { it.timeMs != null }
                    )
                    lyricsCache.put(cacheKey, result)
                    return result
                }
            }
        }

        // 4. Online LRCLib API (skip live radio streams)
        if (!track.isLiveStream) {
            val lrcLibResult = fetchFromLrcLib(track)
            if (lrcLibResult != null && lrcLibResult.lines.isNotEmpty()) {
                lyricsCache.put(cacheKey, lrcLibResult)
                return lrcLibResult
            }
        }

        return LyricsResult(
            lines = emptyList(),
            providerAr = "",
            isWordSynced = false,
            isTimeSynced = false
        )
    }

    private fun buildPreAttachedResult(lines: List<SyncedTextLine>): LyricsResult = LyricsResult(
        lines = lines,
        providerAr = "رقيم — نص متزامن",
        isWordSynced = lines.any { it.words.isNotEmpty() },
        isTimeSynced = lines.any { it.timeMs != null }
    )

    private fun resolveSurahNumber(track: AudioTrackItem): Int? {
        track.surahNumber?.takeIf { it in 1..114 }?.let { return it }

        val id = track.id
        if (id.startsWith("full_")) {
            val parts = id.split('_')
            parts.lastOrNull()?.toIntOrNull()?.takeIf { it in 1..114 }?.let { return it }
        }
        if (id.startsWith("surah_")) {
            val parts = id.split('_')
            for (part in parts.drop(1)) {
                part.toIntOrNull()?.takeIf { it in 1..114 }?.let { return it }
                BUILT_IN_SURAH_SLUGS[part.lowercase(Locale.ROOT)]?.let { return it }
            }
        }
        MP3QURAN_SURAH_REGEX.find(track.streamUrl)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()
            ?.takeIf { it in 1..114 }
            ?.let { return it }

        return null
    }

    private suspend fun fetchFromLrcLib(track: AudioTrackItem): LyricsResult? = withContext(Dispatchers.IO) {
        val cleanTitle = cleanQueryField(track.titleAr)
        if (cleanTitle.isBlank()) return@withContext null
        val cleanArtist = cleanQueryField(track.artistAr)
            .takeUnless { it == "يوتيوب" || it == "يوتيوب مباشر" || it == "ملف صوتي محلي" }
            .orEmpty()

        // 4a. Exact LRCLib /api/get lookup
        if (cleanArtist.isNotEmpty()) {
            try {
                val url = buildString {
                    append(LRCLIB_GET_URL)
                    append("?track_name=").append(URLEncoder.encode(cleanTitle, "UTF-8"))
                    append("&artist_name=").append(URLEncoder.encode(cleanArtist, "UTF-8"))
                    if (track.durationHintSec > 0) {
                        append("&duration=").append(track.durationHintSec)
                    }
                }
                val body = httpGetLrcLib(url)
                if (body != null) {
                    val obj = JSONObject(body)
                    extractLrcLibEntry(obj)?.let { return@withContext it }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Continue to /api/search fallback
            }
        }

        // 4b. Fallback LRCLib /api/search
        try {
            val searchQuery = if (cleanArtist.isNotEmpty()) "$cleanTitle $cleanArtist" else cleanTitle
            val url = "$LRCLIB_SEARCH_URL?q=${URLEncoder.encode(searchQuery, "UTF-8")}"
            val body = httpGetLrcLib(url) ?: return@withContext null
            val arr = JSONArray(body)
            if (arr.length() == 0) return@withContext null

            var bestObj: JSONObject? = null
            var bestScore = Int.MIN_VALUE
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val synced = item.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
                val plain = item.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
                if (synced == null && plain == null) continue

                var score = if (synced != null) 100 else 30
                val dur = item.optDouble("duration", -1.0)
                if (track.durationHintSec > 0 && dur > 0.0) {
                    val diff = abs(dur - track.durationHintSec)
                    score += when {
                        diff <= 3.0 -> 40
                        diff <= 10.0 -> 20
                        diff <= 20.0 -> 5
                        else -> -15
                    }
                }
                val itemTrack = item.optString("trackName").lowercase(Locale.ROOT)
                if (itemTrack == cleanTitle.lowercase(Locale.ROOT)) score += 25
                if (score > bestScore) {
                    bestScore = score
                    bestObj = item
                }
            }
            bestObj?.let(::extractLrcLibEntry)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            null
        }
    }

    private fun extractLrcLibEntry(obj: JSONObject): LyricsResult? {
        val synced = obj.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
        val plain = obj.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
        val raw = synced ?: plain ?: return null
        val parsed = parseLrc(raw)
        if (parsed.isEmpty()) return null
        return LyricsResult(
            lines = parsed,
            providerAr = "LRCLib",
            isWordSynced = parsed.any { it.words.isNotEmpty() },
            isTimeSynced = parsed.any { it.timeMs != null }
        )
    }

    private fun httpGetLrcLib(url: String): String? {
        val req = Request.Builder()
            .url(url)
            .get()
            .header("User-Agent", LRCLIB_USER_AGENT)
            .header("Accept", "application/json")
            .build()
        NetworkClients.okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            return resp.body?.string()
        }
    }

    private fun cleanQueryField(raw: String): String {
        val withoutNoise = TITLE_NOISE_REGEX.replace(raw, "")
        return withoutNoise
            .substringBefore(" | ")
            .replace(" - Topic", "", ignoreCase = true)
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    // -----------------------------------------------------------------------------------------
    // Public API: Embedded Lyrics Extraction via Random-Access FileChannel (Zero Cover-Art Bloat)
    // -----------------------------------------------------------------------------------------

    fun extractEmbeddedLyricsFromUri(context: Context, uri: Uri): String? = runCatching {
        if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
            val file = File(uri.path!!)
            if (!file.isFile) return@runCatching null
            RandomAccessFile(file, "r").use { raf ->
                raf.channel.use { channel ->
                    MochyEmbeddedLyricsReader.find(ChannelSource(channel))
                }
            }
        } else {
            val descriptor = context.contentResolver.openFileDescriptor(uri, "r") ?: return@runCatching null
            // AutoCloseInputStream owns descriptor and closes it cleanly once with the FileChannel
            ParcelFileDescriptor.AutoCloseInputStream(descriptor).channel.use { channel ->
                MochyEmbeddedLyricsReader.find(ChannelSource(channel))
            }
        }
    }.getOrNull()

    private class ChannelSource(private val channel: FileChannel) : MochyEmbeddedLyricsReader.Source {
        override val size: Long = channel.size()

        override fun read(position: Long, length: Int): ByteArray {
            if (position < 0L || position >= size || length <= 0) return ByteArray(0)
            val toRead = minOf(length.toLong(), size - position).toInt()
            val buffer = ByteBuffer.allocate(toRead)
            var at = position
            while (buffer.hasRemaining()) {
                val read = channel.read(buffer, at)
                if (read <= 0) break
                at += read
            }
            return buffer.array().copyOf(buffer.position())
        }
    }

    // -----------------------------------------------------------------------------------------
    // Internal Pure-Kotlin Embedded Tag Reader (ported cleanly from Mochy EmbeddedLyrics)
    // Supports: ID3v2.3/v2.4 (SYLT/USLT/TXXX), FLAC VorbisComment, OGG Opus/Vorbis, MP4/M4A ©lyr
    // -----------------------------------------------------------------------------------------

    internal object MochyEmbeddedLyricsReader {

        interface Source {
            val size: Long
            fun read(position: Long, length: Int): ByteArray
        }

        fun find(source: Source): String? {
            val head = source.read(0, 12)
            return when {
                head.startsWith("ID3") -> id3(source) ?: id3TagEnd(source)?.let { end ->
                    if (source.read(end, 4).startsWith("fLaC")) flac(source, end) else null
                }
                head.startsWith("fLaC") -> flac(source, 0)
                head.startsWith("OggS") -> ogg(source)
                head.size >= 8 && String(head, 4, 4, Charsets.ISO_8859_1) == "ftyp" -> mp4(source)
                else -> null
            }
        }

        // ---- ID3v2 (MP3) -------------------------------------------------------------------

        private fun id3TagEnd(source: Source): Long? {
            val header = source.read(0, 10)
            if (header.size < 10) return null
            val footer = header[3].toInt() == 4 && header[5].toInt() and 0x10 != 0
            return 10L + syncsafe(header, 6) + if (footer) 10L else 0L
        }

        private fun id3(source: Source): String? {
            val header = source.read(0, 10)
            if (header.size < 10) return null
            val major = header[3].toInt()
            if (major != 3 && major != 4) return null
            val flags = header[5].toInt()
            val tagSize = syncsafe(header, 6)
            if (tagSize <= 0) return null

            val tag: Source = if (major == 3 && flags and 0x80 != 0) {
                if (tagSize > MAX_TAG_BYTES) return null
                BytesSource(deUnsync(source.read(10, tagSize)))
            } else {
                SliceSource(source, 10, tagSize.toLong())
            }

            var pos = 0L
            if (flags and 0x40 != 0) {
                val extended = tag.read(0, 4)
                if (extended.size < 4) return null
                pos = if (major == 4) syncsafe(extended, 0).toLong() else int32(extended, 0).toLong() + 4L
            }
            val found = ArrayList<String>()
            while (pos + 10 <= tag.size) {
                val frameHeader = tag.read(pos, 10)
                if (frameHeader.size < 10 || frameHeader[0].toInt() == 0) break
                val id = String(frameHeader, 0, 4, Charsets.ISO_8859_1)
                val frameSize = if (major == 4) syncsafe(frameHeader, 4) else int32(frameHeader, 4)
                val frameFlags = (frameHeader[8].toInt() and 0xFF shl 8) or (frameHeader[9].toInt() and 0xFF)
                val start = pos + 10
                if (frameSize <= 0 || start + frameSize > tag.size) break
                pos = start + frameSize

                val compressedOrEncrypted =
                    if (major == 4) frameFlags and 0x000C != 0 else frameFlags and 0x00C0 != 0
                if (compressedOrEncrypted || id !in LYRIC_FRAMES || frameSize > MAX_TAG_BYTES) continue
                var skip = 0
                if ((major == 4 && frameFlags and 0x0040 != 0) || (major == 3 && frameFlags and 0x0020 != 0)) {
                    skip += 1
                }
                if (major == 4 && frameFlags and 0x0001 != 0) {
                    skip += 4
                }
                if (skip >= frameSize) continue
                var body = tag.read(start + skip, frameSize - skip)
                if (major == 4 && frameFlags and 0x0002 != 0) body = deUnsync(body)

                when (id) {
                    "SYLT" -> sylt(body)
                    "USLT" -> uslt(body)
                    else -> txxx(body)
                }?.let(found::add)
            }
            return pick(found)
        }

        private class BytesSource(private val bytes: ByteArray) : Source {
            override val size: Long = bytes.size.toLong()
            override fun read(position: Long, length: Int): ByteArray {
                if (position < 0L || position >= size || length <= 0) return ByteArray(0)
                return bytes.copyOfRange(position.toInt(), minOf(size, position + length).toInt())
            }
        }

        private class SliceSource(private val base: Source, private val offset: Long, length: Long) : Source {
            override val size: Long = minOf(length, (base.size - offset).coerceAtLeast(0L))
            override fun read(position: Long, length: Int): ByteArray {
                if (position < 0L || position >= size || length <= 0) return ByteArray(0)
                return base.read(offset + position, minOf(length.toLong(), size - position).toInt())
            }
        }

        private fun uslt(body: ByteArray): String? {
            if (body.size < 5) return null
            val charset = charsetOf(body[0].toInt()) ?: return null
            val textStart = terminatorEnd(body, 4, body[0].toInt())
            return decode(body, textStart, body.size, charset)
        }

        private fun txxx(body: ByteArray): String? {
            if (body.size < 2) return null
            val encoding = body[0].toInt()
            val charset = charsetOf(encoding) ?: return null
            val descriptionEnd = terminatorEnd(body, 1, encoding)
            val description = decode(body, 1, descriptionEnd, charset)?.trim()?.uppercase(Locale.ROOT) ?: return null
            if (description !in LYRIC_KEYS) return null
            return decode(body, descriptionEnd, body.size, charset)
        }

        private fun sylt(body: ByteArray): String? {
            if (body.size < 7) return null
            val encoding = body[0].toInt()
            val charset = charsetOf(encoding) ?: return null
            if (body[4].toInt() != 2) return null // millisecond timestamps only
            var pos = terminatorEnd(body, 6, encoding)
            val entries = ArrayList<Pair<Long, String>>()
            while (pos < body.size) {
                val textEnd = terminatorEnd(body, pos, encoding)
                if (textEnd + 4 > body.size) break
                val text = decode(body, pos, textEnd, charset) ?: ""
                entries += (int32(body, textEnd).toLong() and 0xFFFFFFFFL) to text
                pos = textEnd + 4
            }
            if (entries.isEmpty()) return null
            val breaksMarkLines = entries.any { (_, text) -> text.startsWith('\n') || text.startsWith('\r') }
            val lines = ArrayList<Pair<Long, StringBuilder>>()
            for ((time, text) in entries) {
                val startsLine = !breaksMarkLines || lines.isEmpty() || text.startsWith('\n') || text.startsWith('\r')
                if (startsLine) lines += time to StringBuilder(text.trim()) else lines.last().second.append(text)
            }
            return lines
                .filter { (_, text) -> text.isNotBlank() }
                .joinToString("\n") { (time, text) -> "${lrcTime(time)}${text.toString().trim()}" }
                .takeIf { it.isNotBlank() }
        }

        // ---- FLAC --------------------------------------------------------------------------

        private fun flac(source: Source, start: Long): String? {
            var pos = start + 4
            repeat(MAX_FLAC_BLOCKS) {
                val header = source.read(pos, 4)
                if (header.size < 4) return null
                val last = header[0].toInt() and 0x80 != 0
                val type = header[0].toInt() and 0x7F
                val length = (header[1].toInt() and 0xFF shl 16) or
                    (header[2].toInt() and 0xFF shl 8) or
                    (header[3].toInt() and 0xFF)
                if (type == VORBIS_COMMENT_BLOCK) {
                    return if (length in 1..MAX_TAG_BYTES) vorbisComments(source.read(pos + 4, length)) else null
                }
                if (last) return null
                pos += 4 + length
            }
            return null
        }

        private fun vorbisComments(block: ByteArray): String? {
            var pos = 0
            if (pos + 4 > block.size) return null
            val vendorLen = le32(block, pos)
            if (vendorLen < 0) return null
            pos += 4 + vendorLen
            if (pos + 4 > block.size) return null
            val count = le32(block, pos)
            pos += 4
            if (count < 0) return null
            val found = ArrayList<String>()
            for (i in 0 until count) {
                if (pos + 4 > block.size) break
                val length = le32(block, pos)
                pos += 4
                if (length < 0 || pos + length > block.size) break
                val comment = String(block, pos, length, Charsets.UTF_8)
                pos += length
                val eq = comment.indexOf('=')
                if (eq > 0 && comment.substring(0, eq).trim().uppercase(Locale.ROOT) in LYRIC_KEYS) {
                    found += comment.substring(eq + 1)
                }
            }
            return pick(found)
        }

        // ---- OGG (Opus / Vorbis) -----------------------------------------------------------

        private fun ogg(source: Source): String? {
            val packet = oggPacket(source, index = 1) ?: return null
            val start = when {
                packet.startsWith("OpusTags") -> 8
                packet.size > 7 && packet[0].toInt() == 3 && String(packet, 1, 6, Charsets.ISO_8859_1) == "vorbis" -> 7
                else -> return null
            }
            return vorbisComments(packet.copyOfRange(start, packet.size))
        }

        private fun oggPacket(source: Source, index: Int): ByteArray? {
            var pos = 0L
            var packetIndex = 0
            val packet = ByteArrayOutputStream()
            repeat(MAX_OGG_PAGES) {
                val header = source.read(pos, 27)
                if (header.size < 27 || !header.startsWith("OggS")) return null
                val segments = header[26].toInt() and 0xFF
                val lacing = source.read(pos + 27, segments)
                if (lacing.size < segments) return null
                var body = pos + 27 + segments
                for (value in lacing) {
                    val length = value.toInt() and 0xFF
                    if (packetIndex == index) {
                        if (packet.size() + length > MAX_TAG_BYTES) return null
                        packet.write(source.read(body, length))
                    }
                    body += length
                    if (length < 255) {
                        if (packetIndex == index) return packet.toByteArray()
                        packetIndex++
                    }
                }
                pos = body
            }
            return null
        }

        // ---- MP4 / M4A ---------------------------------------------------------------------

        private fun mp4(source: Source): String? {
            val moov = atom(source, 0, source.size, "moov") ?: return null
            val udta = atom(source, moov.first, moov.second, "udta") ?: return null
            val meta = atom(source, udta.first, udta.second, "meta") ?: return null
            val ilst = atom(source, meta.first + 4, meta.second, "ilst")
                ?: atom(source, meta.first, meta.second, "ilst")
                ?: return null
            val lyrics = atom(source, ilst.first, ilst.second, "©lyr") ?: return null
            val data = atom(source, lyrics.first, lyrics.second, "data") ?: return null
            val length = data.second - data.first - 8
            if (length <= 0L || length > MAX_TAG_BYTES) return null
            return pick(listOf(String(source.read(data.first + 8, length.toInt()), Charsets.UTF_8)))
        }

        private fun atom(source: Source, from: Long, to: Long, type: String): Pair<Long, Long>? {
            var pos = from
            while (pos + 8 <= to) {
                val header = source.read(pos, 16)
                if (header.size < 8) return null
                var size = int32(header, 0).toLong() and 0xFFFFFFFFL
                var headerSize = 8
                when (size) {
                    1L -> {
                        if (header.size < 16) return null
                        size = (int32(header, 8).toLong() and 0xFFFFFFFFL shl 32) or
                            (int32(header, 12).toLong() and 0xFFFFFFFFL)
                        headerSize = 16
                    }
                    0L -> size = to - pos
                }
                if (size < headerSize) return null
                if (String(header, 4, 4, Charsets.ISO_8859_1) == type) {
                    return (pos + headerSize) to minOf(pos + size, to)
                }
                pos += size
            }
            return null
        }

        // ---- Shared Binary Helpers ---------------------------------------------------------

        private fun pick(found: List<String>): String? {
            val texts = found.map { it.replace("\r\n", "\n").replace('\r', '\n').trim('\u0000', ' ', '\n') }
                .filter { it.isNotBlank() }
            return texts.firstOrNull { LRC_TIMESTAMP.containsMatchIn(it) } ?: texts.firstOrNull()
        }

        private fun lrcTime(ms: Long): String =
            "[%02d:%02d.%02d]".format(Locale.ROOT, ms / 60_000, ms / 1000 % 60, ms % 1000 / 10)

        private fun charsetOf(encoding: Int): Charset? = when (encoding) {
            0 -> Charsets.ISO_8859_1
            1 -> Charsets.UTF_16
            2 -> Charsets.UTF_16BE
            3 -> Charsets.UTF_8
            else -> null
        }

        private fun terminatorEnd(bytes: ByteArray, from: Int, encoding: Int): Int {
            if (encoding == 1 || encoding == 2) {
                var i = from
                while (i + 1 < bytes.size) {
                    if (bytes[i].toInt() == 0 && bytes[i + 1].toInt() == 0) return i + 2
                    i += 2
                }
            } else {
                for (i in from until bytes.size) if (bytes[i].toInt() == 0) return i + 1
            }
            return bytes.size
        }

        private fun decode(bytes: ByteArray, from: Int, to: Int, charset: Charset): String? =
            if (from >= to) null else String(bytes, from, to - from, charset).trimEnd('\u0000')

        private fun deUnsync(bytes: ByteArray): ByteArray {
            val out = ByteArrayOutputStream(bytes.size)
            var i = 0
            while (i < bytes.size) {
                out.write(bytes[i].toInt())
                if (bytes[i].toInt() and 0xFF == 0xFF && i + 1 < bytes.size && bytes[i + 1].toInt() == 0) {
                    i++
                }
                i++
            }
            return out.toByteArray()
        }

        private fun syncsafe(b: ByteArray, at: Int): Int =
            (b[at].toInt() and 0x7F shl 21) or
                (b[at + 1].toInt() and 0x7F shl 14) or
                (b[at + 2].toInt() and 0x7F shl 7) or
                (b[at + 3].toInt() and 0x7F)

        private fun int32(b: ByteArray, at: Int): Int =
            (b[at].toInt() and 0xFF shl 24) or
                (b[at + 1].toInt() and 0xFF shl 16) or
                (b[at + 2].toInt() and 0xFF shl 8) or
                (b[at + 3].toInt() and 0xFF)

        private fun le32(b: ByteArray, at: Int): Int =
            (b[at].toInt() and 0xFF) or
                (b[at + 1].toInt() and 0xFF shl 8) or
                (b[at + 2].toInt() and 0xFF shl 16) or
                (b[at + 3].toInt() and 0xFF shl 24)

        private fun ByteArray.startsWith(text: String): Boolean =
            size >= text.length && text.indices.all { this[it] == text[it].code.toByte() }

        private val LYRIC_FRAMES = setOf("USLT", "SYLT", "TXXX")
        private val LYRIC_KEYS = setOf("LYRICS", "UNSYNCEDLYRICS", "UNSYNCED LYRICS", "SYNCEDLYRICS")
        private val LRC_TIMESTAMP = Regex("""\[\d{1,2}:\d{2}([.:]\d{1,3})?\]""")
        private const val VORBIS_COMMENT_BLOCK = 4
        private const val MAX_FLAC_BLOCKS = 64
        private const val MAX_OGG_PAGES = 1024
        private const val MAX_TAG_BYTES = 16 * 1024 * 1024
    }
}
