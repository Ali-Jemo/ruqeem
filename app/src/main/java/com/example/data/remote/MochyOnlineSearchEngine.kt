package com.example.data.remote

import androidx.compose.runtime.Immutable
import com.example.R
import com.example.data.local.OfflineQuranStore
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.domain.MochySearchFilter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

typealias ResolvedAudioStream = MochyOnlineSearchEngine.ResolvedAudioStream
typealias OnlineSearchResponse = MochyOnlineSearchEngine.OnlineSearchResponse

/**
 * Pure-Kotlin OkHttp + org.json universal search, playlist/channel loader, stream resolver,
 * and Up-Next Radio engine modeled after Mochy Music's InnerTube architecture:
 * - Zero Hilt, zero Ktor, zero kotlin-reflect
 * - Parallel merged YouTube Web (gl=IQ, hl=ar) + YouTube Music (gl=US, hl=ar) search with ANDROID fallback
 * - Real online playlist & channel track loaders via InnerTube `/browse`
 * - Multi-client 2026 InnerTube stream resolver (ANDROID_VR -> IOS -> ANDROID_TESTSUITE -> TVHTML5 -> WEB_REMIX) + Piped API fallback
 * - Universal Up-Next Radio (YTM RDAMVM + YouTube Web `/next` related videos fallback)
 * - Diacritic-insensitive local + 7-reciter × 114-Surah unified search
 */
object MochyOnlineSearchEngine {

    @Immutable
    data class ResolvedAudioStream(
        val streamUrl: String,
        val mimeType: String,
        val codecBadge: String,
        val bitrateKbps: Int,
        val durationSec: Int,
        val loudnessDb: Float? = null,
        val userAgent: String? = null,
        val contentLength: Long? = null,
        val expiresAtMs: Long = System.currentTimeMillis() + 3 * 3600_000L,
        val clientName: String = "UNKNOWN"
    )

    @Immutable
    data class OnlineSearchResponse(
        val topResult: AudioTrackItem?,
        val tracks: List<AudioTrackItem>,
        val artists: List<AudioTrackItem>,
        val playlists: List<AudioTrackItem>,
        val errorMessage: String? = null
    )

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private const val YTM_SUGGESTIONS_URL =
        "https://music.youtube.com/youtubei/v1/music/get_search_suggestions?prettyPrint=false"
    private const val YTM_SEARCH_URL =
        "https://music.youtube.com/youtubei/v1/search?prettyPrint=false"
    private const val YTM_NEXT_URL =
        "https://music.youtube.com/youtubei/v1/next?prettyPrint=false"
    private const val YTM_BROWSE_URL =
        "https://music.youtube.com/youtubei/v1/browse?prettyPrint=false"
    private const val YTM_PLAYER_URL =
        "https://music.youtube.com/youtubei/v1/player?prettyPrint=false"

    private const val YT_WEB_SEARCH_URL =
        "https://www.youtube.com/youtubei/v1/search?prettyPrint=false"
    private const val YT_WEB_BROWSE_URL =
        "https://www.youtube.com/youtubei/v1/browse?prettyPrint=false"
    private const val YT_WEB_NEXT_URL =
        "https://www.youtube.com/youtubei/v1/next?prettyPrint=false"
    private const val YT_ANDROID_SEARCH_URL =
        "https://youtubei.googleapis.com/youtubei/v1/search?prettyPrint=false"
    private const val YT_PLAYER_URL =
        "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false"

    private const val CONSENT_COOKIE = "SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVuIAEaBgiA_LyaBg"

    private const val WEB_REMIX_VERSION = "1.20260301.01.00"
    private const val WEB_VERSION = "2.20260301.01.00"
    private const val ANDROID_VERSION = "19.45.38"
    private const val ANDROID_VR_VERSION = "1.65.10"
    private const val IOS_VERSION = "20.10.4"
    private const val ANDROID_TESTSUITE_VERSION = "1.9"

    private const val WEB_REMIX_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:136.0) Gecko/20100101 Firefox/136.0"
    private const val WEB_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"
    private const val ANDROID_UA =
        "com.google.android.youtube/19.45.38 (Linux; U; Android 14; ar_IQ) gzip"
    private const val ANDROID_VR_UA =
        "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip"
    private const val IOS_UA =
        "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)"
    private const val ANDROID_TESTSUITE_UA =
        "com.google.android.youtube/1.9 (Linux; U; Android 12; en_US) gzip"
    private const val TV_EMBED_UA =
        "Mozilla/5.0 (ChromiumStylePlatform) Cobalt/Version"

    private val PIPED_API_INSTANCES = listOf(
        "https://pipedapi.kavin.rocks",
        "https://api.piped.private.coffee",
        "https://pipedapi.adminforge.de"
    )

    private const val MAX_STREAM_CACHE_SIZE = 120
    private const val STREAM_EXPIRY_SAFETY_MS = 60_000L
    private const val FAILED_CLIENT_TTL_MS = 10 * 60_000L

    private val streamCache = ConcurrentHashMap<String, ResolvedAudioStream>()
    private val failedClientsByVideo = ConcurrentHashMap<String, ConcurrentHashMap<String, Long>>()

    private val VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
    private val YT_URL_PATTERNS = listOf(
        Regex("""(?:youtube\.com|music\.youtube\.com)/watch\?(?:[^#]*&)?v=([A-Za-z0-9_-]{11})"""),
        Regex("""youtu\.be/([A-Za-z0-9_-]{11})"""),
        Regex("""(?:youtube\.com|music\.youtube\.com)/(?:shorts|embed|live|v)/([A-Za-z0-9_-]{11})"""),
        Regex("""mochy://yt/([A-Za-z0-9_-]{11})""")
    )
    private val THUMB_RESIZE_REGEX = Regex("""=w\d+-h\d+[^\s"]*""")
    private val DIRECT_AUDIO_EXTENSIONS = setOf(
        ".mp3", ".m4a", ".aac", ".ogg", ".opus", ".flac", ".wav", ".m3u8"
    )

    // -----------------------------------------------------------------------------------------
    // Public API: Parallel Suggestions (YouTube Iraq Suggest Primary + YTM US Secondary)
    // -----------------------------------------------------------------------------------------

    suspend fun fetchSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val (ytSuggestions, ytmSuggestions) = coroutineScope {
            val ytDef = async {
                try {
                    val encoded = URLEncoder.encode(trimmed, "UTF-8")
                    val url = "https://suggestqueries-clients6.youtube.com/complete/search?client=firefox&ds=yt&hl=ar&gl=iq&q=$encoded"
                    val raw = getText(
                        url = url,
                        headers = mapOf(
                            "User-Agent" to WEB_UA,
                            "Accept-Language" to "ar-IQ,ar;q=0.9,en;q=0.8"
                        )
                    )
                    if (raw != null) parseGoogleSuggestJsonp(raw) else emptyList()
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Throwable) {
                    emptyList()
                }
            }

            val ytmDef = async {
                try {
                    val payload = JSONObject().apply {
                        put("input", trimmed)
                        put("context", buildWebRemixContext())
                    }
                    val body = postJson(YTM_SUGGESTIONS_URL, payload, webRemixHeaders())
                    if (body != null) parseYtmSuggestions(body) else emptyList()
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Throwable) {
                    emptyList()
                }
            }

            ytDef.await() to ytmDef.await()
        }

        val merged = ArrayList<String>(10)
        val seen = HashSet<String>(16)
        for (item in ytSuggestions) {
            val key = item.trim().lowercase(Locale.ROOT)
            if (key.isNotEmpty() && seen.add(key)) {
                merged.add(item.trim())
                if (merged.size >= 10) return@withContext merged
            }
        }
        for (item in ytmSuggestions) {
            val key = item.trim().lowercase(Locale.ROOT)
            if (key.isNotEmpty() && seen.add(key)) {
                merged.add(item.trim())
                if (merged.size >= 10) break
            }
        }
        merged
    }

    private fun parseYtmSuggestions(jsonText: String): List<String> {
        val root = JSONObject(jsonText)
        val contents = root.optJSONArray("contents") ?: return emptyList()
        val results = ArrayList<String>(10)
        val seen = HashSet<String>(16)

        for (i in 0 until contents.length()) {
            val section = contents.optJSONObject(i)
                ?.optJSONObject("searchSuggestionsSectionRenderer")
                ?: continue
            val items = section.optJSONArray("contents") ?: continue
            for (j in 0 until items.length()) {
                val entry = items.optJSONObject(j) ?: continue
                val suggestionRuns = entry.optJSONObject("searchSuggestionRenderer")
                    ?.optJSONObject("suggestion")
                    ?.optJSONArray("runs")
                    ?: entry.optJSONObject("historySuggestionRenderer")
                        ?.optJSONObject("suggestion")
                        ?.optJSONArray("runs")
                    ?: continue
                val text = joinRuns(suggestionRuns).trim()
                if (text.isNotEmpty() && seen.add(text.lowercase(Locale.ROOT))) {
                    results.add(text)
                }
            }
        }
        return results
    }

    private fun parseGoogleSuggestJsonp(raw: String): List<String> {
        val start = raw.indexOf('[')
        val end = raw.lastIndexOf(']')
        if (start < 0 || end <= start) return emptyList()
        val root = JSONArray(raw.substring(start, end + 1))
        val suggestionsArr = root.optJSONArray(1) ?: return emptyList()
        val out = ArrayList<String>(10)
        val seen = HashSet<String>(16)
        for (i in 0 until suggestionsArr.length()) {
            if (suggestionsArr.isNull(i)) continue
            val itemArr = suggestionsArr.optJSONArray(i)
            val text = (itemArr?.optString(0) ?: suggestionsArr.optString(i)).trim()
            if (text.isNotEmpty() && seen.add(text.lowercase(Locale.ROOT))) {
                out.add(text)
            }
        }
        return out
    }

    // -----------------------------------------------------------------------------------------
    // Public API: Parallel Universal Search (YouTube Web IQ + YouTube Music US + ANDROID Fallback)
    // -----------------------------------------------------------------------------------------

    suspend fun searchOnline(
        query: String,
        filter: MochySearchFilter = MochySearchFilter.ALL
    ): OnlineSearchResponse = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return@withContext OnlineSearchResponse(null, emptyList(), emptyList(), emptyList())
        }

        // Direct YouTube or audio stream URL pasted into search bar
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("mochy://", ignoreCase = true)
        ) {
            parseDirectMediaUrl(trimmed)?.let { directTrack ->
                return@withContext OnlineSearchResponse(
                    topResult = directTrack,
                    tracks = listOf(directTrack),
                    artists = emptyList(),
                    playlists = emptyList()
                )
            }
        }

        val ytmParams = when (filter) {
            MochySearchFilter.SONGS -> "EgWKAQIIAWoKEAkQBRAKEAMQBA=="
            MochySearchFilter.VIDEOS -> "EgWKAQIQAWoKEAkQBRAKEAMQBA=="
            MochySearchFilter.ARTISTS -> "EgWKAQIgAWoKEAkQBRAKEAMQBA=="
            MochySearchFilter.PLAYLISTS -> "EgWKAQIoAWoKEAkQBRAKEAMQBA=="
            MochySearchFilter.ALL, MochySearchFilter.SURAHS -> null
        }

        val webParams = when (filter) {
            MochySearchFilter.VIDEOS -> "EgIQAQ=="
            MochySearchFilter.ARTISTS -> "EgIQAg=="
            MochySearchFilter.PLAYLISTS -> "EgIQAw=="
            MochySearchFilter.ALL, MochySearchFilter.SONGS, MochySearchFilter.SURAHS -> null
        }

        val (webAttempt, ytmAttempt) = coroutineScope {
            val webDef = async {
                try {
                    val webPayload = JSONObject().apply {
                        put("query", trimmed)
                        if (webParams != null) put("params", webParams)
                        put("context", buildWebContext())
                    }
                    val rawWeb = postJson(YT_WEB_SEARCH_URL, webPayload, webHeaders())
                    val parsed = if (rawWeb != null) parseYouTubeWebSearchResponse(rawWeb, trimmed) else null
                    SearchAttempt(parsed, null)
                } catch (ce: CancellationException) {
                    throw ce
                } catch (t: Throwable) {
                    SearchAttempt(null, t)
                }
            }

            val ytmDef = async {
                try {
                    val ytmPayload = JSONObject().apply {
                        put("query", trimmed)
                        if (ytmParams != null) put("params", ytmParams)
                        put("context", buildWebRemixContext())
                    }
                    val rawYtm = postJson(YTM_SEARCH_URL, ytmPayload, webRemixHeaders())
                    val parsed = if (rawYtm != null) parseYtmSearchResponse(rawYtm, trimmed, filter) else null
                    SearchAttempt(parsed, null)
                } catch (ce: CancellationException) {
                    throw ce
                } catch (t: Throwable) {
                    SearchAttempt(null, t)
                }
            }

            webDef.await() to ytmDef.await()
        }

        val merged = mergeSearchResponses(
            query = trimmed,
            filter = filter,
            webResp = webAttempt.response,
            ytmResp = ytmAttempt.response
        )
        if (merged.hasAnyContent()) {
            return@withContext merged
        }

        // ANDROID InnerTube search fallback when both WEB and WEB_REMIX return empty
        var fallbackError: Throwable? = webAttempt.error ?: ytmAttempt.error
        try {
            val androidPayload = JSONObject().apply {
                put("query", trimmed)
                if (webParams != null) put("params", webParams)
                put("context", buildAndroidContext())
            }
            val rawAndroid = postJson(YT_ANDROID_SEARCH_URL, androidPayload, androidHeaders())
            if (rawAndroid != null) {
                val androidParsed = parseYouTubeWebSearchResponse(rawAndroid, trimmed)
                if (androidParsed.hasAnyContent()) {
                    return@withContext androidParsed
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            if (fallbackError == null) fallbackError = t
        }

        val errorMsg = if (fallbackError != null) {
            "تعذر الاتصال بخدمة البحث — تحقق من الاتصال بالإنترنت"
        } else {
            null
        }
        OnlineSearchResponse(
            topResult = null,
            tracks = emptyList(),
            artists = emptyList(),
            playlists = emptyList(),
            errorMessage = errorMsg
        )
    }

    private fun parseYtmSearchResponse(
        jsonText: String,
        query: String,
        filter: MochySearchFilter
    ): OnlineSearchResponse {
        val root = JSONObject(jsonText)
        val tracks = ArrayList<AudioTrackItem>()
        val artists = ArrayList<AudioTrackItem>()
        val playlists = ArrayList<AudioTrackItem>()
        val seenTrackIds = HashSet<String>()
        val seenArtistIds = HashSet<String>()
        val seenPlaylistIds = HashSet<String>()
        var cardTopResult: AudioTrackItem? = null

        val tabs = root.optJSONObject("contents")
            ?.optJSONObject("tabbedSearchResultsRenderer")
            ?.optJSONArray("tabs")

        val sectionLists = ArrayList<JSONArray>()
        if (tabs != null) {
            for (i in 0 until tabs.length()) {
                val tabContent = tabs.optJSONObject(i)
                    ?.optJSONObject("tabRenderer")
                    ?.optJSONObject("content")
                    ?.optJSONObject("sectionListRenderer")
                    ?.optJSONArray("contents")
                if (tabContent != null) sectionLists.add(tabContent)
            }
        } else {
            root.optJSONObject("contents")
                ?.optJSONObject("sectionListRenderer")
                ?.optJSONArray("contents")
                ?.let { sectionLists.add(it) }
        }

        for (sections in sectionLists) {
            for (sIdx in 0 until sections.length()) {
                val section = sections.optJSONObject(sIdx) ?: continue

                // Top result card shelf (ALL search summary)
                section.optJSONObject("musicCardShelfRenderer")?.let { card ->
                    parseMusicCardShelf(card)?.let { item ->
                        if (cardTopResult == null) cardTopResult = item
                        if (item.videoId != null && seenTrackIds.add(item.id)) {
                            tracks.add(0, item)
                        }
                    }
                    val cardContents = card.optJSONArray("contents")
                    if (cardContents != null) {
                        for (cIdx in 0 until cardContents.length()) {
                            val itemRenderer = cardContents.optJSONObject(cIdx)
                                ?.optJSONObject("musicResponsiveListItemRenderer")
                                ?: continue
                            classifyYtmListItem(
                                renderer = itemRenderer,
                                shelfHint = "",
                                filter = filter,
                                tracks = tracks,
                                artists = artists,
                                playlists = playlists,
                                seenTrackIds = seenTrackIds,
                                seenArtistIds = seenArtistIds,
                                seenPlaylistIds = seenPlaylistIds
                            )
                        }
                    }
                }

                // Standard music shelves (Songs, Videos, Artists, Playlists, Albums)
                section.optJSONObject("musicShelfRenderer")?.let { shelf ->
                    val shelfTitle = joinRuns(shelf.optJSONObject("title")?.optJSONArray("runs"))
                    val items = shelf.optJSONArray("contents") ?: return@let
                    for (iIdx in 0 until items.length()) {
                        val itemRenderer = items.optJSONObject(iIdx)
                            ?.optJSONObject("musicResponsiveListItemRenderer")
                            ?: continue
                        classifyYtmListItem(
                            renderer = itemRenderer,
                            shelfHint = shelfTitle,
                            filter = filter,
                            tracks = tracks,
                            artists = artists,
                            playlists = playlists,
                            seenTrackIds = seenTrackIds,
                            seenArtistIds = seenArtistIds,
                            seenPlaylistIds = seenPlaylistIds
                        )
                    }
                }
            }
        }

        val resolvedTop = cardTopResult ?: pickBestTopResult(query, tracks)
        return OnlineSearchResponse(
            topResult = resolvedTop,
            tracks = tracks,
            artists = artists,
            playlists = playlists
        )
    }

    private fun parseMusicCardShelf(card: JSONObject): AudioTrackItem? {
        val titleObj = card.optJSONObject("title")
        val title = joinRuns(titleObj?.optJSONArray("runs")).trim()
        if (title.isEmpty()) return null

        val subtitleRuns = card.optJSONObject("subtitle")?.optJSONArray("runs")
        val parsedMeta = parseMetaRuns(subtitleRuns)
        val thumbUrl = extractBestThumbnail(
            card.optJSONObject("thumbnail")
                ?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
        )

        var videoId: String? = null
        // Check title navigationEndpoint
        val titleRuns = titleObj?.optJSONArray("runs")
        if (titleRuns != null && titleRuns.length() > 0) {
            videoId = titleRuns.optJSONObject(0)
                ?.optJSONObject("navigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optString("videoId")
                ?.takeIf { it.isNotBlank() }
        }
        // Check onTap
        if (videoId == null) {
            videoId = card.optJSONObject("onTap")
                ?.optJSONObject("watchEndpoint")
                ?.optString("videoId")
                ?.takeIf { it.isNotBlank() }
        }
        // Check action buttons
        if (videoId == null) {
            val buttons = card.optJSONArray("buttons")
            if (buttons != null) {
                for (i in 0 until buttons.length()) {
                    val cmd = buttons.optJSONObject(i)
                        ?.optJSONObject("buttonRenderer")
                        ?.optJSONObject("command")
                    val vid = cmd?.optJSONObject("watchEndpoint")?.optString("videoId")
                    if (!vid.isNullOrBlank()) {
                        videoId = vid
                        break
                    }
                }
            }
        }

        if (videoId != null) {
            return buildYouTubeTrack(
                videoId = videoId,
                title = title,
                artist = parsedMeta.artist,
                subtitle = parsedMeta.subtitle,
                album = parsedMeta.album,
                durationSec = parsedMeta.durationSec,
                isLive = parsedMeta.isLive,
                thumbUrl = thumbUrl
            )
        }

        val browseEndpoint = card.optJSONObject("onTap")?.optJSONObject("browseEndpoint")
            ?: titleRuns?.optJSONObject(0)?.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
        val browseId = browseEndpoint?.optString("browseId")?.takeIf { it.isNotBlank() } ?: return null
        return AudioTrackItem(
            id = "yt_card_$browseId",
            titleAr = title,
            artistAr = parsedMeta.artist.ifBlank { "يوتيوب" },
            subtitleAr = parsedMeta.subtitle.ifBlank { "أبرز نتيجة" },
            category = AudioTrackCategory.ONLINE_SEARCH,
            streamUrl = "mochy://yt/browse/$browseId",
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            durationHintSec = parsedMeta.durationSec,
            isLiveStream = false,
            isLocal = false,
            artworkUrl = thumbUrl,
            videoId = null,
            albumAr = parsedMeta.album,
            codecBadge = "YT",
            sourceTag = "youtube"
        )
    }

    private fun classifyYtmListItem(
        renderer: JSONObject,
        shelfHint: String,
        filter: MochySearchFilter,
        tracks: MutableList<AudioTrackItem>,
        artists: MutableList<AudioTrackItem>,
        playlists: MutableList<AudioTrackItem>,
        seenTrackIds: MutableSet<String>,
        seenArtistIds: MutableSet<String>,
        seenPlaylistIds: MutableSet<String>
    ) {
        val flexColumns = renderer.optJSONArray("flexColumns") ?: return
        if (flexColumns.length() == 0) return

        val col0Runs = flexColumns.optJSONObject(0)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs")
        val title = joinRuns(col0Runs).trim()
        if (title.isEmpty()) return

        val col1Runs = flexColumns.optJSONObject(1)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs")
        val col2Runs = flexColumns.optJSONObject(2)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs")

        val meta = parseMetaRuns(col1Runs, col2Runs)
        val thumbUrl = extractBestThumbnail(
            renderer.optJSONObject("thumbnail")
                ?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
        )

        // Extract playable videoId from all known InnerTube paths
        val videoId = renderer.optJSONObject("playlistItemData")?.optString("videoId")?.takeIf { it.isNotBlank() }
            ?: renderer.optJSONObject("overlay")
                ?.optJSONObject("musicItemThumbnailOverlayRenderer")
                ?.optJSONObject("content")
                ?.optJSONObject("musicPlayButtonRenderer")
                ?.optJSONObject("playNavigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optString("videoId")
                ?.takeIf { it.isNotBlank() }
            ?: col0Runs?.optJSONObject(0)
                ?.optJSONObject("navigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optString("videoId")
                ?.takeIf { it.isNotBlank() }
            ?: renderer.optJSONObject("navigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optString("videoId")
                ?.takeIf { it.isNotBlank() }

        if (videoId != null) {
            val item = buildYouTubeTrack(
                videoId = videoId,
                title = title,
                artist = meta.artist,
                subtitle = meta.subtitle,
                album = meta.album,
                durationSec = meta.durationSec,
                isLive = meta.isLive,
                thumbUrl = thumbUrl
            )
            if (seenTrackIds.add(item.id)) {
                tracks.add(item)
            }
            return
        }

        // Non-video item: Artist / Channel or Playlist / Album
        val navBrowse = renderer.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
            ?: col0Runs?.optJSONObject(0)?.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
        val browseId = navBrowse?.optString("browseId")?.takeIf { it.isNotBlank() }
        val pageType = navBrowse?.optJSONObject("browseEndpointContextSupportedConfigs")
            ?.optJSONObject("browseEndpointContextMusicConfig")
            ?.optString("pageType")
            .orEmpty()
        val playlistId = renderer.optJSONObject("overlay")
            ?.optJSONObject("musicItemThumbnailOverlayRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("musicPlayButtonRenderer")
            ?.optJSONObject("playNavigationEndpoint")
            ?.optJSONObject("watchPlaylistEndpoint")
            ?.optString("playlistId")
            ?.takeIf { it.isNotBlank() }

        val hintLower = shelfHint.lowercase(Locale.ROOT)
        val isArtist = filter == MochySearchFilter.ARTISTS ||
            pageType.contains("ARTIST", ignoreCase = true) ||
            pageType.contains("USER_CHANNEL", ignoreCase = true) ||
            hintLower.contains("artist") ||
            hintLower.contains("فنان") ||
            hintLower.contains("قنوات")

        val isPlaylist = filter == MochySearchFilter.PLAYLISTS ||
            playlistId != null ||
            pageType.contains("PLAYLIST", ignoreCase = true) ||
            pageType.contains("ALBUM", ignoreCase = true) ||
            hintLower.contains("playlist") ||
            hintLower.contains("album") ||
            hintLower.contains("قوائم") ||
            hintLower.contains("ألبوم")

        val safeKey = playlistId ?: browseId ?: return
        if (isArtist && !isPlaylist) {
            val artistItem = AudioTrackItem(
                id = "yt_artist_$safeKey",
                titleAr = title,
                artistAr = title,
                subtitleAr = meta.subtitle.ifBlank { "قارئ / فنان" },
                category = AudioTrackCategory.ONLINE_SEARCH,
                streamUrl = "mochy://yt/browse/$safeKey",
                artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                durationHintSec = 0,
                isLiveStream = false,
                isLocal = false,
                artworkUrl = thumbUrl,
                videoId = null,
                albumAr = null,
                codecBadge = "YT",
                sourceTag = "youtube"
            )
            if (seenArtistIds.add(artistItem.id)) {
                artists.add(artistItem)
            }
        } else if (isPlaylist) {
            val plItem = AudioTrackItem(
                id = "yt_pl_$safeKey",
                titleAr = title,
                artistAr = meta.artist.ifBlank { "قائمة تشغيل" },
                subtitleAr = meta.subtitle.ifBlank { "قائمة يوتيوب" },
                category = AudioTrackCategory.ONLINE_SEARCH,
                streamUrl = "mochy://yt/playlist/$safeKey",
                artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                durationHintSec = 0,
                isLiveStream = false,
                isLocal = false,
                artworkUrl = thumbUrl,
                videoId = null,
                albumAr = title,
                codecBadge = "YT",
                sourceTag = "youtube"
            )
            if (seenPlaylistIds.add(plItem.id)) {
                playlists.add(plItem)
            }
        }
    }

    private fun parseYouTubeWebSearchResponse(jsonText: String, query: String): OnlineSearchResponse {
        val root = JSONObject(jsonText)
        val tracks = ArrayList<AudioTrackItem>()
        val artists = ArrayList<AudioTrackItem>()
        val playlists = ArrayList<AudioTrackItem>()
        val seenTracks = HashSet<String>()
        val seenArtists = HashSet<String>()
        val seenPlaylists = HashSet<String>()

        val contents = root.optJSONObject("contents")
        val sectionArrays = ArrayList<JSONArray>(2)
        contents?.optJSONObject("twoColumnSearchResultsRenderer")
            ?.optJSONObject("primaryContents")
            ?.optJSONObject("sectionListRenderer")
            ?.optJSONArray("contents")
            ?.let { sectionArrays.add(it) }
        contents?.optJSONObject("sectionListRenderer")
            ?.optJSONArray("contents")
            ?.let { sectionArrays.add(it) }

        for (arr in sectionArrays) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                collectWebRenderers(
                    node = obj,
                    tracks = tracks,
                    artists = artists,
                    playlists = playlists,
                    seenTracks = seenTracks,
                    seenArtists = seenArtists,
                    seenPlaylists = seenPlaylists,
                    depth = 0
                )
            }
        }

        return OnlineSearchResponse(
            topResult = pickBestTopResult(query, tracks) ?: artists.firstOrNull() ?: playlists.firstOrNull(),
            tracks = tracks,
            artists = artists,
            playlists = playlists
        )
    }

    private fun collectWebRenderers(
        node: JSONObject,
        tracks: MutableList<AudioTrackItem>,
        artists: MutableList<AudioTrackItem>,
        playlists: MutableList<AudioTrackItem>,
        seenTracks: MutableSet<String>,
        seenArtists: MutableSet<String>,
        seenPlaylists: MutableSet<String>,
        depth: Int,
        fallbackArtist: String = "",
        fallbackThumb: String? = null
    ) {
        if (depth > 12) return

        // Leaf video renderers
        node.optJSONObject("videoRenderer")?.let { vr ->
            parseWebVideoRenderer(vr, fallbackArtist, fallbackThumb)?.let { item ->
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }
        node.optJSONObject("compactVideoRenderer")?.let { cvr ->
            parseWebVideoRenderer(cvr, fallbackArtist, fallbackThumb)?.let { item ->
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }
        node.optJSONObject("videoWithContextRenderer")?.let { vwcr ->
            parseWebVideoRenderer(vwcr, fallbackArtist, fallbackThumb)?.let { item ->
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }
        node.optJSONObject("gridVideoRenderer")?.let { gvr ->
            parseWebVideoRenderer(gvr, fallbackArtist, fallbackThumb)?.let { item ->
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }
        node.optJSONObject("playlistVideoRenderer")?.let { pvr ->
            parsePlaylistVideoRenderer(pvr, fallbackArtist, fallbackThumb)?.let { item ->
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }
        node.optJSONObject("playlistPanelVideoRenderer")?.let { ppvr ->
            parsePlaylistPanelVideoRenderer(ppvr, fallbackArtist)?.let { item ->
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }
        node.optJSONObject("playlistPanelVideoWrapperRenderer")
            ?.optJSONObject("primaryRenderer")
            ?.optJSONObject("playlistPanelVideoRenderer")
            ?.let { ppvr ->
                parsePlaylistPanelVideoRenderer(ppvr, fallbackArtist)?.let { item ->
                    if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
                }
            }

        // Leaf channel renderers
        (node.optJSONObject("channelRenderer") ?: node.optJSONObject("compactChannelRenderer"))?.let { cr ->
            parseWebChannelRenderer(cr)?.let { item ->
                if (seenArtists.add(artistDedupKey(item))) artists.add(item)
            }
        }

        // Leaf playlist renderers
        (node.optJSONObject("playlistRenderer")
            ?: node.optJSONObject("compactPlaylistRenderer")
            ?: node.optJSONObject("gridPlaylistRenderer"))?.let { pr ->
            parseWebPlaylistRenderer(pr)?.let { item ->
                if (seenPlaylists.add(playlistDedupKey(item))) playlists.add(item)
            }
        }

        // Modern 2025/2026 YouTube unified lockupViewModel (videos, playlists, podcasts, channels)
        node.optJSONObject("lockupViewModel")?.let { lvm ->
            parseLockupViewModel(
                lvm = lvm,
                fallbackArtist = fallbackArtist,
                fallbackThumb = fallbackThumb,
                tracks = tracks,
                artists = artists,
                playlists = playlists,
                seenTracks = seenTracks,
                seenArtists = seenArtists,
                seenPlaylists = seenPlaylists
            )
        }

        // YTM browse list item renderer (when parsing browse/playlist/artist pages)
        node.optJSONObject("musicResponsiveListItemRenderer")?.let { mrlir ->
            parseYtmBrowseTrackItem(mrlir, fallbackArtist, fallbackThumb)?.let { item ->
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }
        node.optJSONObject("musicTwoRowItemRenderer")?.let { mtrir ->
            parseYtmTwoRowTrackItem(mtrir, fallbackArtist, fallbackThumb)?.let { item ->
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }

        // Container wrappers — recurse cleanly
        node.optJSONObject("itemSectionRenderer")?.optJSONArray("contents")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { child ->
                    collectWebRenderers(
                        child, tracks, artists, playlists, seenTracks, seenArtists, seenPlaylists,
                        depth + 1, fallbackArtist, fallbackThumb
                    )
                }
            }
        }

        node.optJSONObject("shelfRenderer")?.optJSONObject("content")?.let { content ->
            val shelfArrays = listOfNotNull(
                content.optJSONObject("verticalListRenderer")?.optJSONArray("items"),
                content.optJSONObject("horizontalListRenderer")?.optJSONArray("items"),
                content.optJSONObject("expandedShelfContentsRenderer")?.optJSONArray("items"),
                content.optJSONObject("gridRenderer")?.optJSONArray("items")
            )
            for (arr in shelfArrays) {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { child ->
                        collectWebRenderers(
                            child, tracks, artists, playlists, seenTracks, seenArtists, seenPlaylists,
                            depth + 1, fallbackArtist, fallbackThumb
                        )
                    }
                }
            }
        }

        node.optJSONObject("richItemRenderer")?.optJSONObject("content")?.let { content ->
            collectWebRenderers(
                content, tracks, artists, playlists, seenTracks, seenArtists, seenPlaylists,
                depth + 1, fallbackArtist, fallbackThumb
            )
        }

        node.optJSONObject("richSectionRenderer")?.optJSONObject("content")?.let { content ->
            content.optJSONObject("richShelfRenderer")?.optJSONArray("contents")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { child ->
                        collectWebRenderers(
                            child, tracks, artists, playlists, seenTracks, seenArtists, seenPlaylists,
                            depth + 1, fallbackArtist, fallbackThumb
                        )
                    }
                }
            }
        }

        val containerArrays = listOfNotNull(
            node.optJSONObject("richGridRenderer")?.optJSONArray("contents"),
            node.optJSONObject("gridRenderer")?.optJSONArray("items"),
            node.optJSONObject("playlistVideoListRenderer")?.optJSONArray("contents"),
            node.optJSONObject("musicPlaylistShelfRenderer")?.optJSONArray("contents"),
            node.optJSONObject("musicShelfRenderer")?.optJSONArray("contents"),
            node.optJSONObject("musicCarouselShelfRenderer")?.optJSONArray("contents"),
            node.optJSONObject("compactAutoplayRenderer")?.optJSONArray("contents"),
            node.optJSONObject("sectionListRenderer")?.optJSONArray("contents")
        )
        for (arr in containerArrays) {
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { child ->
                    collectWebRenderers(
                        child, tracks, artists, playlists, seenTracks, seenArtists, seenPlaylists,
                        depth + 1, fallbackArtist, fallbackThumb
                    )
                }
            }
        }
    }

    private fun parseWebVideoRenderer(
        vr: JSONObject,
        fallbackArtist: String = "",
        fallbackThumb: String? = null
    ): AudioTrackItem? {
        val videoId = vr.optCleanString("videoId")
        if (!VIDEO_ID_REGEX.matches(videoId)) return null

        val title = extractText(vr.optJSONObject("title"))
            .ifBlank { extractText(vr.optJSONObject("headline")) }
        if (title.isEmpty()) return null

        val artist = extractText(vr.optJSONObject("ownerText"))
            .ifBlank { extractText(vr.optJSONObject("shortBylineText")) }
            .ifBlank { extractText(vr.optJSONObject("longBylineText")) }
            .ifBlank { fallbackArtist }

        val lengthText = extractText(vr.optJSONObject("lengthText"))
        val durationSec = parseDurationToSeconds(lengthText)
            .takeIf { it > 0 }
            ?: extractOverlayDurationSeconds(vr)
        val isLive = durationSec == 0 && hasLiveBadge(vr)

        val views = extractText(vr.optJSONObject("shortViewCountText"))
            .ifBlank { extractText(vr.optJSONObject("viewCountText")) }
        val published = extractText(vr.optJSONObject("publishedTimeText"))
        val subtitle = listOf(views, published)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" • ")
            .ifBlank { if (isLive) "بث مباشر" else "يوتيوب" }

        val thumbUrl = extractBestThumbnail(vr.optJSONObject("thumbnail")?.optJSONArray("thumbnails"))
            ?: fallbackThumb
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

        return buildYouTubeTrack(
            videoId = videoId,
            title = title,
            artist = artist,
            subtitle = subtitle,
            album = null,
            durationSec = durationSec,
            isLive = isLive,
            thumbUrl = thumbUrl
        )
    }

    private fun parsePlaylistVideoRenderer(
        pvr: JSONObject,
        fallbackArtist: String = "",
        fallbackThumb: String? = null
    ): AudioTrackItem? {
        val videoId = pvr.optCleanString("videoId")
        if (!VIDEO_ID_REGEX.matches(videoId)) return null
        val title = extractText(pvr.optJSONObject("title"))
        if (title.isEmpty()) return null

        val artist = extractText(pvr.optJSONObject("shortBylineText"))
            .ifBlank { extractText(pvr.optJSONObject("longBylineText")) }
            .ifBlank { fallbackArtist }
        val durationSec = pvr.optCleanString("lengthSeconds").toIntOrNull()?.takeIf { it > 0 }
            ?: parseDurationToSeconds(extractText(pvr.optJSONObject("lengthText")))
            .takeIf { it > 0 }
            ?: extractOverlayDurationSeconds(pvr)
        val isLive = durationSec == 0 && hasLiveBadge(pvr)
        val thumbUrl = extractBestThumbnail(pvr.optJSONObject("thumbnail")?.optJSONArray("thumbnails"))
            ?: fallbackThumb
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

        return buildYouTubeTrack(
            videoId = videoId,
            title = title,
            artist = artist,
            subtitle = if (isLive) "بث مباشر" else "قائمة يوتيوب",
            album = null,
            durationSec = durationSec,
            isLive = isLive,
            thumbUrl = thumbUrl
        )
    }

    private fun parsePlaylistPanelVideoRenderer(
        panelVideo: JSONObject,
        fallbackArtist: String = ""
    ): AudioTrackItem? {
        val vid = panelVideo.optCleanString("videoId")
        if (!VIDEO_ID_REGEX.matches(vid)) return null
        val title = extractText(panelVideo.optJSONObject("title"))
        if (title.isEmpty()) return null

        val bylineRuns = panelVideo.optJSONObject("longBylineText")?.optJSONArray("runs")
            ?: panelVideo.optJSONObject("shortBylineText")?.optJSONArray("runs")
        val meta = parseMetaRuns(bylineRuns)
        val lengthText = extractText(panelVideo.optJSONObject("lengthText"))
        val durationSec = parseDurationToSeconds(lengthText).takeIf { it > 0 } ?: meta.durationSec
        val thumbUrl = extractBestThumbnail(panelVideo.optJSONObject("thumbnail")?.optJSONArray("thumbnails"))

        return buildYouTubeTrack(
            videoId = vid,
            title = title,
            artist = meta.artist.ifBlank { fallbackArtist },
            subtitle = meta.subtitle.ifBlank { "راديو تلقائي • يوتيوب" },
            album = meta.album,
            durationSec = durationSec,
            isLive = meta.isLive,
            thumbUrl = thumbUrl
        )
    }

    private fun parseWebChannelRenderer(cr: JSONObject): AudioTrackItem? {
        val chId = cr.optCleanString("channelId")
            .ifEmpty {
                cr.optJSONObject("navigationEndpoint")
                    ?.optJSONObject("browseEndpoint")
                    ?.optCleanString("browseId")
                    .orEmpty()
            }
        val title = extractText(cr.optJSONObject("title"))
            .ifBlank { extractText(cr.optJSONObject("displayName")) }
        if (chId.isEmpty() || title.isBlank()) return null

        val sub = extractText(cr.optJSONObject("subscriberCountText"))
            .ifBlank { extractText(cr.optJSONObject("videoCountText")) }
        val thumb = extractBestThumbnail(cr.optJSONObject("thumbnail")?.optJSONArray("thumbnails"))
        return AudioTrackItem(
            id = "yt_artist_$chId",
            titleAr = title,
            artistAr = title,
            subtitleAr = sub.ifBlank { "قناة يوتيوب" },
            category = AudioTrackCategory.ONLINE_SEARCH,
            streamUrl = "mochy://yt/browse/$chId",
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            artworkUrl = thumb,
            codecBadge = "YT",
            sourceTag = "youtube"
        )
    }

    private fun parseWebPlaylistRenderer(pr: JSONObject): AudioTrackItem? {
        val plId = pr.optCleanString("playlistId")
        val title = extractText(pr.optJSONObject("title"))
        if (plId.isEmpty() || title.isBlank()) return null

        val count = pr.optCleanString("videoCount")
            .ifEmpty { extractText(pr.optJSONObject("videoCountShortText")) }
            .ifEmpty { extractText(pr.optJSONObject("videoCountText")) }
        val owner = extractText(pr.optJSONObject("shortBylineText"))
            .ifBlank { extractText(pr.optJSONObject("longBylineText")) }
        val thumb = extractBestThumbnail(
            pr.optJSONArray("thumbnails")
                ?.optJSONObject(0)
                ?.optJSONArray("thumbnails")
                ?: pr.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
        )
        return AudioTrackItem(
            id = "yt_pl_$plId",
            titleAr = title,
            artistAr = owner.ifBlank { "قائمة تشغيل" },
            subtitleAr = when {
                count.isEmpty() -> "قائمة تشغيل"
                count.all { it.isDigit() } -> "$count مقطع"
                else -> count
            },
            category = AudioTrackCategory.ONLINE_SEARCH,
            streamUrl = "mochy://yt/playlist/$plId",
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            artworkUrl = thumb,
            albumAr = title,
            codecBadge = "YT",
            sourceTag = "youtube"
        )
    }

    private fun parseLockupViewModel(
        lvm: JSONObject,
        fallbackArtist: String,
        fallbackThumb: String?,
        tracks: MutableList<AudioTrackItem>,
        artists: MutableList<AudioTrackItem>,
        playlists: MutableList<AudioTrackItem>,
        seenTracks: MutableSet<String>,
        seenArtists: MutableSet<String>,
        seenPlaylists: MutableSet<String>
    ) {
        val contentId = lvm.optCleanString("contentId")
        val contentType = lvm.optCleanString("contentType").uppercase(Locale.ROOT)
        val innerCmd = lvm.optJSONObject("rendererContext")
            ?.optJSONObject("commandContext")
            ?.optJSONObject("onTap")
            ?.optJSONObject("innertubeCommand")

        val watchEndpoint = innerCmd?.optJSONObject("watchEndpoint")
        val browseEndpoint = innerCmd?.optJSONObject("browseEndpoint")
        val watchVideoId = watchEndpoint?.optCleanString("videoId").orEmpty()
        val watchPlaylistId = watchEndpoint?.optCleanString("playlistId").orEmpty()
        val browseId = browseEndpoint?.optCleanString("browseId").orEmpty()

        val metaVm = lvm.optJSONObject("metadata")?.optJSONObject("lockupMetadataViewModel") ?: return
        val title = metaVm.optJSONObject("title")?.optCleanString("content").orEmpty()
        if (title.isEmpty()) return

        // Extract metadata text parts from metadataRows
        val metaParts = ArrayList<String>()
        val rows = metaVm.optJSONObject("metadata")
            ?.optJSONObject("contentMetadataViewModel")
            ?.optJSONArray("metadataRows")
        if (rows != null) {
            for (r in 0 until rows.length()) {
                val parts = rows.optJSONObject(r)?.optJSONArray("metadataParts") ?: continue
                for (p in 0 until parts.length()) {
                    val text = parts.optJSONObject(p)?.optJSONObject("text")?.optCleanString("content").orEmpty()
                    if (text.isNotEmpty() && text != "•" && text != "·") {
                        metaParts.add(text)
                    }
                }
            }
        }

        // Extract thumbnail & badge text (duration / video count / LIVE)
        val contentImage = lvm.optJSONObject("contentImage")
        val thumbVm = contentImage?.optJSONObject("thumbnailViewModel")
            ?: contentImage?.optJSONObject("collectionThumbnailViewModel")
                ?.optJSONObject("primaryThumbnail")
                ?.optJSONObject("thumbnailViewModel")
        val thumbUrl = extractBestThumbnail(thumbVm?.optJSONObject("image")?.optJSONArray("sources"))
            ?: fallbackThumb

        var badgeDurationSec = 0
        var badgeLive = false
        var badgeCountText = ""
        val overlays = thumbVm?.optJSONArray("overlays")
        if (overlays != null) {
            for (o in 0 until overlays.length()) {
                val overlayObj = overlays.optJSONObject(o) ?: continue
                val badges = overlayObj.optJSONObject("thumbnailOverlayBadgeViewModel")
                    ?.optJSONArray("thumbnailBadges")
                    ?: overlayObj.optJSONObject("thumbnailBottomOverlayViewModel")
                        ?.optJSONArray("badges")
                    ?: continue
                for (b in 0 until badges.length()) {
                    val badgeText = badges.optJSONObject(b)
                        ?.optJSONObject("thumbnailBadgeViewModel")
                        ?.optCleanString("text")
                        .orEmpty()
                    if (badgeText.isEmpty()) continue
                    val dur = parseDurationToSeconds(badgeText)
                    when {
                        dur > 0 && badgeDurationSec == 0 -> badgeDurationSec = dur
                        isLiveLabel(badgeText) -> badgeLive = true
                        badgeCountText.isEmpty() -> badgeCountText = badgeText
                    }
                }
            }
        }

        val cleanParts = metaParts.filterNot { isGenericTypeLabel(it) }
        val primaryAuthor = cleanParts.firstOrNull().orEmpty().ifBlank { fallbackArtist }
        val restSubtitle = cleanParts.drop(1).joinToString(" • ")

        val isPlaylist = contentType.contains("PLAYLIST") ||
            contentType.contains("PODCAST") ||
            contentType.contains("ALBUM") ||
            browseId.startsWith("VL") ||
            (watchPlaylistId.isNotEmpty() && !contentType.contains("VIDEO")) ||
            contentId.startsWith("PL") ||
            contentId.startsWith("OLAK") ||
            contentId.startsWith("RD")

        val isChannel = !isPlaylist && (
            contentType.contains("CHANNEL") ||
                browseId.startsWith("UC") ||
                contentId.startsWith("UC")
            )

        when {
            isPlaylist -> {
                val plId = watchPlaylistId
                    .ifEmpty { browseId.removePrefix("VL") }
                    .ifEmpty { contentId.removePrefix("VL") }
                if (plId.isEmpty()) return
                val sub = listOf(badgeCountText, restSubtitle)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                    .ifBlank { "قائمة تشغيل" }
                val item = AudioTrackItem(
                    id = "yt_pl_$plId",
                    titleAr = title,
                    artistAr = primaryAuthor.ifBlank { "قائمة تشغيل" },
                    subtitleAr = sub,
                    category = AudioTrackCategory.ONLINE_SEARCH,
                    streamUrl = "mochy://yt/playlist/$plId",
                    artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                    artworkUrl = thumbUrl,
                    albumAr = title,
                    codecBadge = "YT",
                    sourceTag = "youtube"
                )
                if (seenPlaylists.add(playlistDedupKey(item))) playlists.add(item)
            }

            isChannel -> {
                val chId = browseId.ifEmpty { contentId }
                if (chId.isEmpty()) return
                val item = AudioTrackItem(
                    id = "yt_artist_$chId",
                    titleAr = title,
                    artistAr = title,
                    subtitleAr = cleanParts.joinToString(" • ").ifBlank { "قناة يوتيوب" },
                    category = AudioTrackCategory.ONLINE_SEARCH,
                    streamUrl = "mochy://yt/browse/$chId",
                    artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                    artworkUrl = thumbUrl,
                    codecBadge = "YT",
                    sourceTag = "youtube"
                )
                if (seenArtists.add(artistDedupKey(item))) artists.add(item)
            }

            else -> {
                val vid = watchVideoId.takeIf { VIDEO_ID_REGEX.matches(it) }
                    ?: contentId.takeIf { VIDEO_ID_REGEX.matches(it) }
                    ?: return
                val item = buildYouTubeTrack(
                    videoId = vid,
                    title = title,
                    artist = primaryAuthor,
                    subtitle = restSubtitle.ifBlank { if (badgeLive) "بث مباشر" else "يوتيوب" },
                    album = null,
                    durationSec = badgeDurationSec,
                    isLive = badgeLive,
                    thumbUrl = thumbUrl
                )
                if (seenTracks.add(trackDedupKey(item))) tracks.add(item)
            }
        }
    }

    private fun parseYtmBrowseTrackItem(
        renderer: JSONObject,
        fallbackArtist: String,
        fallbackThumb: String?
    ): AudioTrackItem? {
        val flexColumns = renderer.optJSONArray("flexColumns") ?: return null
        if (flexColumns.length() == 0) return null

        val col0Runs = flexColumns.optJSONObject(0)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs")
        val title = joinRuns(col0Runs).trim()
        if (title.isEmpty()) return null

        val videoId = renderer.optJSONObject("playlistItemData")?.optCleanString("videoId")
            ?.takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: renderer.optJSONObject("overlay")
                ?.optJSONObject("musicItemThumbnailOverlayRenderer")
                ?.optJSONObject("content")
                ?.optJSONObject("musicPlayButtonRenderer")
                ?.optJSONObject("playNavigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optCleanString("videoId")
                ?.takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: col0Runs?.optJSONObject(0)
                ?.optJSONObject("navigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optCleanString("videoId")
                ?.takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: renderer.optJSONObject("navigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optCleanString("videoId")
                ?.takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: return null

        val col1Runs = flexColumns.optJSONObject(1)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs")
        val col2Runs = flexColumns.optJSONObject(2)
            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            ?.optJSONObject("text")
            ?.optJSONArray("runs")
        val meta = parseMetaRuns(col1Runs, col2Runs)

        var durationSec = meta.durationSec
        if (durationSec == 0) {
            val fixedCols = renderer.optJSONArray("fixedColumns")
            if (fixedCols != null) {
                for (i in 0 until fixedCols.length()) {
                    val textObj = fixedCols.optJSONObject(i)
                        ?.optJSONObject("musicResponsiveListItemFixedColumnRenderer")
                        ?.optJSONObject("text")
                    val dur = parseDurationToSeconds(extractText(textObj))
                    if (dur > 0) {
                        durationSec = dur
                        break
                    }
                }
            }
        }

        val thumbUrl = extractBestThumbnail(
            renderer.optJSONObject("thumbnail")
                ?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
        ) ?: fallbackThumb

        return buildYouTubeTrack(
            videoId = videoId,
            title = title,
            artist = meta.artist.ifBlank { fallbackArtist },
            subtitle = meta.subtitle.ifBlank { "قائمة تشغيل" },
            album = meta.album,
            durationSec = durationSec,
            isLive = meta.isLive,
            thumbUrl = thumbUrl
        )
    }

    private fun parseYtmTwoRowTrackItem(
        renderer: JSONObject,
        fallbackArtist: String,
        fallbackThumb: String?
    ): AudioTrackItem? {
        val videoId = renderer.optJSONObject("navigationEndpoint")
            ?.optJSONObject("watchEndpoint")
            ?.optCleanString("videoId")
            ?.takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: renderer.optJSONObject("thumbnailOverlay")
                ?.optJSONObject("musicItemThumbnailOverlayRenderer")
                ?.optJSONObject("content")
                ?.optJSONObject("musicPlayButtonRenderer")
                ?.optJSONObject("playNavigationEndpoint")
                ?.optJSONObject("watchEndpoint")
                ?.optCleanString("videoId")
                ?.takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: return null

        val title = extractText(renderer.optJSONObject("title"))
        if (title.isEmpty()) return null
        val meta = parseMetaRuns(renderer.optJSONObject("subtitle")?.optJSONArray("runs"))
        val thumbUrl = extractBestThumbnail(
            renderer.optJSONObject("thumbnailRenderer")
                ?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
        ) ?: fallbackThumb

        return buildYouTubeTrack(
            videoId = videoId,
            title = title,
            artist = meta.artist.ifBlank { fallbackArtist },
            subtitle = meta.subtitle.ifBlank { "يوتيوب" },
            album = meta.album,
            durationSec = meta.durationSec,
            isLive = meta.isLive,
            thumbUrl = thumbUrl
        )
    }

    // -----------------------------------------------------------------------------------------
    // Public API: Online Playlist & Channel Track Loaders
    // -----------------------------------------------------------------------------------------

    suspend fun fetchOnlinePlaylistTracks(
        playlistId: String,
        fallbackTitle: String = "",
        limit: Int = 35
    ): List<AudioTrackItem> = withContext(Dispatchers.IO) {
        val safeLimit = limit.coerceIn(1, 80)
        val cleanId = playlistId.trim()
            .removePrefix("mochy://yt/playlist/")
            .removePrefix("yt_pl_")
            .trim()

        if (cleanId.isNotEmpty()) {
            val browseId = when {
                cleanId.startsWith("VL") -> cleanId
                cleanId.startsWith("MPREb_") -> cleanId
                else -> "VL$cleanId"
            }

            val (webTracks, ytmTracks) = coroutineScope {
                val webDef = async {
                    try {
                        val payload = JSONObject().apply {
                            put("browseId", browseId)
                            put("context", buildWebContext())
                        }
                        val raw = postJson(YT_WEB_BROWSE_URL, payload, webHeaders())
                        if (raw != null) extractTracksFromBrowseJson(raw, safeLimit) else emptyList()
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (_: Throwable) {
                        emptyList()
                    }
                }
                val ytmDef = async {
                    try {
                        val payload = JSONObject().apply {
                            put("browseId", browseId)
                            put("context", buildWebRemixContext())
                        }
                        val raw = postJson(YTM_BROWSE_URL, payload, webRemixHeaders())
                        if (raw != null) extractTracksFromBrowseJson(raw, safeLimit) else emptyList()
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (_: Throwable) {
                        emptyList()
                    }
                }
                webDef.await() to ytmDef.await()
            }

            val combined = if (cleanId.startsWith("MPREb_") || cleanId.startsWith("OLAK")) {
                deduplicateByKey(ytmTracks + webTracks, ::trackDedupKey)
            } else {
                deduplicateByKey(webTracks + ytmTracks, ::trackDedupKey)
            }
            if (combined.isNotEmpty()) {
                return@withContext combined.take(safeLimit)
            }
        }

        if (fallbackTitle.isNotBlank()) {
            return@withContext searchOnline(fallbackTitle, MochySearchFilter.ALL).tracks.take(safeLimit)
        }
        emptyList()
    }

    suspend fun fetchOnlineChannelTracks(
        channelId: String,
        channelName: String,
        limit: Int = 30
    ): List<AudioTrackItem> = withContext(Dispatchers.IO) {
        val safeLimit = limit.coerceIn(1, 60)
        val cleanChannelId = channelId.trim()
            .removePrefix("mochy://yt/browse/")
            .removePrefix("yt_artist_")
            .trim()
        val cleanName = channelName.trim()

        val (webBrowseTracks, ytmBrowseTracks, webSearchTracks) = coroutineScope {
            val webBrowseDef = async<List<AudioTrackItem>> {
                if (cleanChannelId.isEmpty()) return@async emptyList()
                try {
                    // Request the channel's Videos tab first ("EgZ2aWRlb3PyBgQKAjoA")
                    val videosPayload = JSONObject().apply {
                        put("browseId", cleanChannelId)
                        put("params", "EgZ2aWRlb3PyBgQKAjoA")
                        put("context", buildWebContext())
                    }
                    val videosRaw = postJson(YT_WEB_BROWSE_URL, videosPayload, webHeaders())
                    val videosParsed = if (videosRaw != null) {
                        extractTracksFromBrowseJson(videosRaw, safeLimit, defaultArtist = cleanName)
                    } else {
                        emptyList()
                    }
                    if (videosParsed.isNotEmpty()) return@async videosParsed

                    // Fallback to channel Home tab (captures live streams / featured shelves)
                    val homePayload = JSONObject().apply {
                        put("browseId", cleanChannelId)
                        put("context", buildWebContext())
                    }
                    val homeRaw = postJson(YT_WEB_BROWSE_URL, homePayload, webHeaders())
                    if (homeRaw != null) {
                        extractTracksFromBrowseJson(homeRaw, safeLimit, defaultArtist = cleanName)
                    } else {
                        emptyList()
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Throwable) {
                    emptyList()
                }
            }

            val ytmBrowseDef = async<List<AudioTrackItem>> {
                if (cleanChannelId.isEmpty()) return@async emptyList()
                try {
                    val payload = JSONObject().apply {
                        put("browseId", cleanChannelId)
                        put("context", buildWebRemixContext())
                    }
                    val raw = postJson(YTM_BROWSE_URL, payload, webRemixHeaders())
                    if (raw != null) {
                        extractTracksFromBrowseJson(raw, safeLimit, defaultArtist = cleanName)
                    } else {
                        emptyList()
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Throwable) {
                    emptyList()
                }
            }

            val webSearchDef = async<List<AudioTrackItem>> {
                if (cleanName.isEmpty()) return@async emptyList()
                try {
                    val payload = JSONObject().apply {
                        put("query", cleanName)
                        put("context", buildWebContext())
                    }
                    val raw = postJson(YT_WEB_SEARCH_URL, payload, webHeaders())
                    if (raw != null) {
                        parseYouTubeWebSearchResponse(raw, cleanName).tracks
                    } else {
                        emptyList()
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Throwable) {
                    emptyList()
                }
            }

            Triple(webBrowseDef.await(), ytmBrowseDef.await(), webSearchDef.await())
        }

        val browseMerged = deduplicateByKey(webBrowseTracks + ytmBrowseTracks, ::trackDedupKey)
        val finalTracks = if (browseMerged.size >= safeLimit) {
            browseMerged.take(safeLimit)
        } else if (browseMerged.size >= 5 || webSearchTracks.isEmpty()) {
            deduplicateByKey(browseMerged + webSearchTracks, ::trackDedupKey).take(safeLimit)
        } else {
            val normName = OfflineQuranStore.normalizeArabicForSearch(cleanName).lowercase(Locale.ROOT)
            val prioritizedSearch = if (normName.isNotEmpty()) {
                val matching = webSearchTracks.filter {
                    val normArtist = OfflineQuranStore.normalizeArabicForSearch(it.artistAr).lowercase(Locale.ROOT)
                    val normTitle = OfflineQuranStore.normalizeArabicForSearch(it.titleAr).lowercase(Locale.ROOT)
                    normArtist.contains(normName) || normTitle.contains(normName)
                }
                matching + webSearchTracks
            } else {
                webSearchTracks
            }
            deduplicateByKey(browseMerged + prioritizedSearch, ::trackDedupKey).take(safeLimit)
        }

        if (cleanName.isEmpty()) {
            finalTracks
        } else {
            finalTracks.map { tr ->
                if (tr.artistAr.isBlank() || tr.artistAr == "يوتيوب") {
                    tr.copy(artistAr = cleanName)
                } else {
                    tr
                }
            }
        }
    }

    private fun extractTracksFromBrowseJson(
        jsonText: String,
        limit: Int,
        defaultArtist: String = ""
    ): List<AudioTrackItem> {
        val root = JSONObject(jsonText)
        val tracks = ArrayList<AudioTrackItem>(limit)
        val artists = ArrayList<AudioTrackItem>()
        val playlists = ArrayList<AudioTrackItem>()
        val seenTracks = HashSet<String>(limit * 2)
        val seenArtists = HashSet<String>()
        val seenPlaylists = HashSet<String>()

        // Extract optional header artist & thumbnail (crucial for YTM album pages whose tracks omit thumbs)
        val header = root.optJSONObject("header")
        val musicHeader = header?.optJSONObject("musicDetailHeaderRenderer")
            ?: header?.optJSONObject("musicResponsiveHeaderRenderer")
            ?: header?.optJSONObject("musicImmersiveHeaderRenderer")
        val headerArtist = defaultArtist.ifBlank {
            parseMetaRuns(musicHeader?.optJSONObject("subtitle")?.optJSONArray("runs")).artist
                .ifBlank { extractText(musicHeader?.optJSONObject("straplineTextOne")) }
                .ifBlank { extractText(header?.optJSONObject("c4TabbedHeaderRenderer")?.optJSONObject("title")) }
                .ifBlank {
                    header?.optJSONObject("pageHeaderRenderer")
                        ?.optJSONObject("pageTitle")
                        ?.optCleanString("content")
                        .orEmpty()
                }
        }
        val headerThumb = extractBestThumbnail(
            musicHeader?.optJSONObject("thumbnail")
                ?.optJSONObject("croppedSquareThumbnailRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
                ?: musicHeader?.optJSONObject("thumbnail")
                    ?.optJSONObject("musicThumbnailRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONArray("thumbnails")
        )

        val contents = root.optJSONObject("contents") ?: return emptyList()

        // Walk all known InnerTube browse root layouts (Web 2-column, YTM 2-column, single-column)
        val rootsToInspect = ArrayList<JSONObject>()
        contents.optJSONObject("twoColumnBrowseResultsRenderer")?.let { twoCol ->
            twoCol.optJSONArray("tabs")?.let { tabs ->
                for (i in 0 until tabs.length()) {
                    val tabContent = tabs.optJSONObject(i)
                        ?.optJSONObject("tabRenderer")
                        ?.optJSONObject("content")
                    if (tabContent != null) rootsToInspect.add(tabContent)
                }
            }
            twoCol.optJSONObject("secondaryContents")?.let { rootsToInspect.add(it) }
        }
        contents.optJSONObject("singleColumnBrowseResultsRenderer")?.optJSONArray("tabs")?.let { tabs ->
            for (i in 0 until tabs.length()) {
                val tabContent = tabs.optJSONObject(i)
                    ?.optJSONObject("tabRenderer")
                    ?.optJSONObject("content")
                if (tabContent != null) rootsToInspect.add(tabContent)
            }
        }
        contents.optJSONObject("sectionListRenderer")?.let { rootsToInspect.add(contents) }

        for (node in rootsToInspect) {
            collectWebRenderers(
                node = node,
                tracks = tracks,
                artists = artists,
                playlists = playlists,
                seenTracks = seenTracks,
                seenArtists = seenArtists,
                seenPlaylists = seenPlaylists,
                depth = 0,
                fallbackArtist = headerArtist,
                fallbackThumb = headerThumb
            )
            if (tracks.size >= limit) break
        }
        return tracks.take(limit)
    }

    // -----------------------------------------------------------------------------------------
    // Public API: Multi-Client InnerTube Audio Stream Resolver + Piped API Fallback
    // -----------------------------------------------------------------------------------------

    fun reportStreamFailure(videoId: String, clientName: String?) {
        val cleanId = extractVideoId(videoId) ?: videoId.trim()
        if (cleanId.isEmpty()) return
        streamCache.remove(cleanId)
        if (!clientName.isNullOrBlank()) {
            val map = failedClientsByVideo.getOrPut(cleanId) { ConcurrentHashMap() }
            map[clientName] = System.currentTimeMillis()
            if (failedClientsByVideo.size > MAX_STREAM_CACHE_SIZE) {
                failedClientsByVideo.clear()
            }
        }
    }

    private data class CachedSearchHit(val videoIds: List<String>, val cachedAtMs: Long)
    private val searchQueryHitCache = ConcurrentHashMap<String, CachedSearchHit>()

    suspend fun resolveSearchQueryStream(
        query: String,
        forceRefresh: Boolean = false,
        excludeClient: String? = null
    ): ResolvedAudioStream? = withContext(Dispatchers.IO) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return@withContext null
        val now = System.currentTimeMillis()
        val cached = searchQueryHitCache[cleaned]
        val candidateIds = if (!forceRefresh && cached != null && now - cached.cachedAtMs < 30 * 60_000L) {
            cached.videoIds
        } else {
            val response = runCatching { searchOnline(cleaned, MochySearchFilter.ALL) }.getOrNull()
            val ids = buildList {
                response?.topResult?.videoId?.takeIf { it.isNotBlank() }?.let(::add)
                response?.tracks.orEmpty().forEach { t ->
                    val vid = t.videoId?.takeIf { it.isNotBlank() }
                    if (vid != null && vid !in this) add(vid)
                }
            }.take(4)
            if (ids.isNotEmpty()) {
                if (searchQueryHitCache.size > 80) searchQueryHitCache.clear()
                searchQueryHitCache[cleaned] = CachedSearchHit(ids, now)
            }
            ids
        }
        val orderedIds = if (forceRefresh && candidateIds.size > 1) {
            candidateIds.drop(1) + candidateIds.first()
        } else {
            candidateIds
        }
        for (vid in orderedIds) {
            val stream = runCatching {
                resolveStream(videoId = vid, forceRefresh = forceRefresh, excludeClient = excludeClient)
            }.getOrNull()
            if (stream != null) return@withContext stream
        }
        null
    }

    suspend fun preResolveStream(videoId: String) {
        runCatching { resolveStream(videoId, forceRefresh = false) }
    }

    suspend fun resolveStream(
        videoId: String,
        forceRefresh: Boolean = false,
        excludeClient: String? = null
    ): ResolvedAudioStream? = withContext(Dispatchers.IO) {
        val cleanId = extractVideoId(videoId) ?: videoId.trim().takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: return@withContext null

        val now = System.currentTimeMillis()
        if (!excludeClient.isNullOrBlank()) {
            reportStreamFailure(cleanId, excludeClient)
        }
        if (!forceRefresh) {
            val cached = streamCache[cleanId]
            if (cached != null && cached.expiresAtMs > now + STREAM_EXPIRY_SAFETY_MS) {
                return@withContext cached
            }
        }

        val failedClients = failedClientsByVideo[cleanId]
            ?.filterValues { now - it < FAILED_CLIENT_TTL_MS }
            ?.keys
            .orEmpty()

        val clients = listOf(
            PlayerClientSpec(
                name = "ANDROID_VR",
                endpointUrl = YT_PLAYER_URL,
                userAgent = ANDROID_VR_UA,
                headers = mapOf(
                    "User-Agent" to ANDROID_VR_UA,
                    "X-YouTube-Client-Name" to "28",
                    "X-YouTube-Client-Version" to ANDROID_VR_VERSION,
                    "Accept-Language" to "ar,en-US;q=0.9,en;q=0.8"
                ),
                contextBuilder = {
                    JSONObject().apply {
                        put("client", JSONObject().apply {
                            put("clientName", "ANDROID_VR")
                            put("clientVersion", ANDROID_VR_VERSION)
                            put("osName", "Android")
                            put("osVersion", "12L")
                            put("androidSdkVersion", 32)
                            put("deviceMake", "Oculus")
                            put("deviceModel", "Quest 3")
                            put("hl", "ar")
                            put("gl", "US")
                        })
                    }
                }
            ),
            PlayerClientSpec(
                name = "IOS",
                endpointUrl = YT_PLAYER_URL,
                userAgent = IOS_UA,
                headers = mapOf(
                    "User-Agent" to IOS_UA,
                    "X-YouTube-Client-Name" to "5",
                    "X-YouTube-Client-Version" to IOS_VERSION,
                    "Accept-Language" to "ar,en-US;q=0.9,en;q=0.8"
                ),
                contextBuilder = {
                    JSONObject().apply {
                        put("client", JSONObject().apply {
                            put("clientName", "IOS")
                            put("clientVersion", IOS_VERSION)
                            put("deviceMake", "Apple")
                            put("deviceModel", "iPhone16,2")
                            put("osName", "iPhone")
                            put("osVersion", "18.3.2.22D82")
                            put("hl", "ar")
                            put("gl", "US")
                        })
                    }
                }
            ),
            PlayerClientSpec(
                name = "ANDROID_TESTSUITE",
                endpointUrl = YT_PLAYER_URL,
                userAgent = ANDROID_TESTSUITE_UA,
                headers = mapOf(
                    "User-Agent" to ANDROID_TESTSUITE_UA,
                    "X-YouTube-Client-Name" to "30",
                    "X-YouTube-Client-Version" to ANDROID_TESTSUITE_VERSION,
                    "Accept-Language" to "ar,en-US;q=0.9,en;q=0.8"
                ),
                contextBuilder = {
                    JSONObject().apply {
                        put("client", JSONObject().apply {
                            put("clientName", "ANDROID_TESTSUITE")
                            put("clientVersion", ANDROID_TESTSUITE_VERSION)
                            put("osName", "Android")
                            put("osVersion", "12")
                            put("androidSdkVersion", 31)
                            put("hl", "ar")
                            put("gl", "US")
                        })
                    }
                }
            ),
            PlayerClientSpec(
                name = "TV_EMBED",
                endpointUrl = YT_PLAYER_URL,
                userAgent = TV_EMBED_UA,
                headers = mapOf(
                    "User-Agent" to TV_EMBED_UA,
                    "X-YouTube-Client-Name" to "85",
                    "X-YouTube-Client-Version" to "2.0",
                    "Accept-Language" to "ar,en-US;q=0.9,en;q=0.8"
                ),
                contextBuilder = {
                    JSONObject().apply {
                        put("client", JSONObject().apply {
                            put("clientName", "TVHTML5_SIMPLY_EMBEDDED_PLAYER")
                            put("clientVersion", "2.0")
                            put("hl", "ar")
                            put("gl", "US")
                        })
                        put("thirdParty", JSONObject().apply {
                            put("embedUrl", "https://www.youtube.com/")
                        })
                    }
                }
            ),
            PlayerClientSpec(
                name = "WEB_REMIX",
                endpointUrl = YTM_PLAYER_URL,
                userAgent = WEB_REMIX_UA,
                headers = webRemixHeaders(),
                contextBuilder = { buildWebRemixContext() }
            )
        )

        // Try healthy clients first, then fall back to previously failed ones only if all others fail
        val orderedClients = clients.filter { it.name !in failedClients } +
            clients.filter { it.name in failedClients }

        for (spec in orderedClients) {
            try {
                val payload = JSONObject().apply {
                    put("videoId", cleanId)
                    put("contentCheckOk", true)
                    put("racyCheckOk", true)
                    put("context", spec.contextBuilder())
                }
                val raw = postJson(spec.endpointUrl, payload, spec.headers) ?: continue
                val resolved = parsePlayerAudioStream(raw, spec.userAgent, spec.name) ?: continue
                cacheResolvedStream(cleanId, resolved)
                return@withContext resolved
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Try next client in the fallback chain
            }
        }

        // Clean fallback to public Piped API if all InnerTube player clients fail
        resolveStreamViaPiped(cleanId)?.let { pipedStream ->
            cacheResolvedStream(cleanId, pipedStream)
            return@withContext pipedStream
        }

        null
    }

    private fun cacheResolvedStream(cleanId: String, resolved: ResolvedAudioStream) {
        if (streamCache.size >= MAX_STREAM_CACHE_SIZE) {
            pruneExpiredStreams()
            if (streamCache.size >= MAX_STREAM_CACHE_SIZE) {
                streamCache.clear()
            }
        }
        streamCache[cleanId] = resolved
    }

    private fun resolveStreamViaPiped(cleanId: String): ResolvedAudioStream? {
        val headers = mapOf(
            "User-Agent" to WEB_UA,
            "Accept" to "application/json"
        )
        for (baseUrl in PIPED_API_INSTANCES) {
            try {
                val raw = getText("$baseUrl/streams/$cleanId", headers) ?: continue
                val root = JSONObject(raw)
                val durationSec = root.optInt("duration", 0).coerceAtLeast(0)
                val expiresAtMs = System.currentTimeMillis() + 2L * 3600_000L

                val audioStreams = root.optJSONArray("audioStreams")
                if (audioStreams != null && audioStreams.length() > 0) {
                    var bestUnderCap: CandidateFormat? = null
                    var bestOverCap: CandidateFormat? = null

                    for (i in 0 until audioStreams.length()) {
                        val fmt = audioStreams.optJSONObject(i) ?: continue
                        val url = fmt.optCleanString("url")
                        if (url.isEmpty()) continue
                        val rawMime = fmt.optCleanString("mimeType").ifEmpty { "audio/mp4" }
                        val lowerMime = rawMime.lowercase(Locale.ROOT)
                        val bitrateBps = fmt.optInt("bitrate", 128_000)
                        val kbps = (bitrateBps / 1000).coerceAtLeast(32)
                        val codecBadge = when {
                            lowerMime.contains("opus") || fmt.optCleanString("codec").contains("opus", ignoreCase = true) -> "OPUS"
                            lowerMime.contains("mp4") || lowerMime.contains("aac") || lowerMime.contains("m4a") -> "AAC"
                            else -> "MP4"
                        }
                        val priority = when {
                            lowerMime.contains("audio/mp4") || lowerMime.contains("m4a") -> 2
                            lowerMime.contains("opus") -> 1
                            else -> 0
                        }
                        val contentLength = fmt.optLong("contentLength", -1L).takeIf { it > 0L }
                        val candidate = CandidateFormat(
                            url = url,
                            mimeType = rawMime.substringBefore(';').trim(),
                            codecBadge = codecBadge,
                            kbps = kbps,
                            priority = priority,
                            durationSec = durationSec,
                            contentLength = contentLength
                        )
                        if (kbps <= 256) {
                            val prev = bestUnderCap
                            if (prev == null || kbps > prev.kbps || (kbps == prev.kbps && priority > prev.priority)) {
                                bestUnderCap = candidate
                            }
                        } else {
                            val prev = bestOverCap
                            if (prev == null || kbps < prev.kbps || (kbps == prev.kbps && priority > prev.priority)) {
                                bestOverCap = candidate
                            }
                        }
                    }

                    val winner = bestUnderCap ?: bestOverCap
                    if (winner != null) {
                        return ResolvedAudioStream(
                            streamUrl = winner.url,
                            mimeType = winner.mimeType,
                            codecBadge = winner.codecBadge,
                            bitrateKbps = winner.kbps,
                            durationSec = winner.durationSec,
                            loudnessDb = null,
                            userAgent = WEB_UA,
                            contentLength = winner.contentLength,
                            expiresAtMs = expiresAtMs
                        )
                    }
                }

                val hlsUrl = root.optCleanString("hls")
                if (hlsUrl.isNotEmpty()) {
                    return ResolvedAudioStream(
                        streamUrl = hlsUrl,
                        mimeType = "application/x-mpegURL",
                        codecBadge = "HLS",
                        bitrateKbps = 128,
                        durationSec = durationSec,
                        loudnessDb = null,
                        userAgent = WEB_UA,
                        contentLength = null,
                        expiresAtMs = expiresAtMs
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Try next Piped API instance
            }
        }
        return null
    }

    fun clearStreamCache(videoId: String? = null) {
        if (videoId == null) {
            streamCache.clear()
        } else {
            val cleanId = extractVideoId(videoId) ?: videoId.trim()
            streamCache.remove(cleanId)
            streamCache.remove(videoId)
        }
    }

    private fun pruneExpiredStreams() {
        val now = System.currentTimeMillis()
        val it = streamCache.entries.iterator()
        while (it.hasNext()) {
            if (it.next().value.expiresAtMs <= now + STREAM_EXPIRY_SAFETY_MS) {
                it.remove()
            }
        }
    }

    private data class PlayerClientSpec(
        val name: String,
        val endpointUrl: String,
        val userAgent: String,
        val headers: Map<String, String>,
        val contextBuilder: () -> JSONObject
    )

    private fun parsePlayerAudioStream(
        jsonText: String,
        clientUserAgent: String,
        clientName: String = "INNERTUBE"
    ): ResolvedAudioStream? {
        val root = JSONObject(jsonText)
        val playabilityStatus = root.optJSONObject("playabilityStatus")?.optCleanString("status").orEmpty()
        if (!playabilityStatus.equals("OK", ignoreCase = true)) return null

        val streamingData = root.optJSONObject("streamingData") ?: return null
        val videoDetails = root.optJSONObject("videoDetails")
        val durationSec = videoDetails?.optCleanString("lengthSeconds")?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val loudnessDb = root.optJSONObject("playerConfig")
            ?.optJSONObject("audioConfig")
            ?.let { cfg ->
                if (cfg.has("loudnessDb")) {
                    val v = cfg.optDouble("loudnessDb", Double.NaN)
                    if (!v.isNaN()) v.toFloat() else null
                } else {
                    null
                }
            }

        val expiresInSec = streamingData.optCleanString("expiresInSeconds").toLongOrNull() ?: (3L * 3600L)
        val expiresAtMs = System.currentTimeMillis() + expiresInSec.coerceIn(600L, 5L * 3600L) * 1000L

        // 1. Best direct audio-only adaptive format (audio/mp4 AAC or audio/webm OPUS, highest <= 256kbps)
        val adaptive = streamingData.optJSONArray("adaptiveFormats")
        if (adaptive != null) {
            var bestUnderCap: CandidateFormat? = null
            var bestOverCap: CandidateFormat? = null

            for (i in 0 until adaptive.length()) {
                val fmt = adaptive.optJSONObject(i) ?: continue
                val url = fmt.optCleanString("url")
                if (url.isEmpty()) continue
                val rawMime = fmt.optCleanString("mimeType")
                if (!rawMime.startsWith("audio/", ignoreCase = true)) continue

                val bitrateBps = fmt.optInt("averageBitrate", 0)
                    .takeIf { it > 0 }
                    ?: fmt.optInt("bitrate", 0)
                val kbps = (bitrateBps / 1000).coerceAtLeast(32)
                val lowerMime = rawMime.lowercase(Locale.ROOT)
                val codecBadge = when {
                    lowerMime.contains("opus") -> "OPUS"
                    lowerMime.contains("mp4a") || lowerMime.contains("aac") || lowerMime.contains("audio/mp4") -> "AAC"
                    lowerMime.contains("audio/webm") -> "OPUS"
                    else -> "MP4"
                }
                // Slight tie-breaker bonus for AAC/OPUS hardware-friendly audio formats
                val formatPriority = when {
                    lowerMime.contains("audio/mp4") -> 2
                    lowerMime.contains("opus") -> 1
                    else -> 0
                }
                val contentLength = fmt.optCleanString("contentLength").toLongOrNull()?.takeIf { it > 0L }
                val approxSec = (fmt.optCleanString("approxDurationMs").toLongOrNull() ?: 0L) / 1000L
                val fmtDuration = if (durationSec > 0) durationSec else approxSec.toInt().coerceAtLeast(0)

                val candidate = CandidateFormat(
                    url = url,
                    mimeType = rawMime.substringBefore(';').trim(),
                    codecBadge = codecBadge,
                    kbps = kbps,
                    priority = formatPriority,
                    durationSec = fmtDuration,
                    contentLength = contentLength
                )

                if (kbps <= 256) {
                    val prev = bestUnderCap
                    if (prev == null || kbps > prev.kbps || (kbps == prev.kbps && formatPriority > prev.priority)) {
                        bestUnderCap = candidate
                    }
                } else {
                    val prev = bestOverCap
                    if (prev == null || kbps < prev.kbps || (kbps == prev.kbps && formatPriority > prev.priority)) {
                        bestOverCap = candidate
                    }
                }
            }

            val winner = bestUnderCap ?: bestOverCap
            if (winner != null) {
                    return ResolvedAudioStream(
                        streamUrl = winner.url,
                        mimeType = winner.mimeType,
                        codecBadge = winner.codecBadge,
                        bitrateKbps = winner.kbps,
                        durationSec = winner.durationSec,
                        loudnessDb = loudnessDb,
                        userAgent = clientUserAgent,
                        contentLength = winner.contentLength,
                        expiresAtMs = expiresAtMs,
                        clientName = clientName
                    )
                }
            }

        // 2. Fallback to HLS manifest URL (iOS & live broadcasts)
        val hlsUrl = streamingData.optCleanString("hlsManifestUrl")
        if (hlsUrl.isNotEmpty()) {
            return ResolvedAudioStream(
                streamUrl = hlsUrl,
                mimeType = "application/x-mpegURL",
                codecBadge = "HLS",
                bitrateKbps = 128,
                durationSec = durationSec,
                loudnessDb = loudnessDb,
                userAgent = clientUserAgent,
                contentLength = null,
                expiresAtMs = expiresAtMs,
                clientName = "${clientName}_HLS"
            )
        }

        // 3. Fallback to progressive muxed formats with direct URL
        val muxed = streamingData.optJSONArray("formats")
        if (muxed != null) {
            for (i in 0 until muxed.length()) {
                val fmt = muxed.optJSONObject(i) ?: continue
                val url = fmt.optCleanString("url")
                if (url.isEmpty()) continue
                val rawMime = fmt.optCleanString("mimeType").ifEmpty { "video/mp4" }.substringBefore(';').trim()
                val kbps = (fmt.optInt("bitrate", 128_000) / 1000).coerceAtLeast(64)
                val contentLength = fmt.optCleanString("contentLength").toLongOrNull()?.takeIf { it > 0L }
                return ResolvedAudioStream(
                    streamUrl = url,
                    mimeType = rawMime,
                    codecBadge = "MP4",
                    bitrateKbps = kbps,
                    durationSec = durationSec,
                    loudnessDb = loudnessDb,
                    userAgent = clientUserAgent,
                    contentLength = contentLength,
                    expiresAtMs = expiresAtMs,
                    clientName = "${clientName}_MUXED"
                )
            }
        }

        return null
    }

    private data class CandidateFormat(
        val url: String,
        val mimeType: String,
        val codecBadge: String,
        val kbps: Int,
        val priority: Int,
        val durationSec: Int,
        val contentLength: Long?
    )

    // -----------------------------------------------------------------------------------------
    // Public API: Up-Next Radio (YTM RDAMVM + YouTube Web Watch-Next Related Fallback)
    // -----------------------------------------------------------------------------------------

    suspend fun fetchRelatedRadioTracks(
        videoId: String,
        limit: Int = 20
    ): List<AudioTrackItem> = withContext(Dispatchers.IO) {
        val cleanId = extractVideoId(videoId) ?: videoId.trim().takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: return@withContext emptyList()
        val safeLimit = limit.coerceIn(1, 50)

        // 1. Primary: YouTube Music RDAMVM Radio (gl="US", hl="ar")
        val ytmTracks = try {
            val payload = JSONObject().apply {
                put("videoId", cleanId)
                put("playlistId", "RDAMVM$cleanId")
                put("isAudioOnly", true)
                put("enablePersistentPlaylistPanel", true)
                put("tunerSettingValue", "AUTOMIX_SETTING_NORMAL")
                put("context", buildWebRemixContext())
            }
            val raw = postJson(YTM_NEXT_URL, payload, webRemixHeaders())
            if (raw != null) parseYtmRadioQueue(raw, cleanId, safeLimit) else emptyList()
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            emptyList()
        }

        if (ytmTracks.isNotEmpty()) {
            return@withContext ytmTracks
        }

        // 2. Universal Fallback: YouTube Web /next watchNextResults (works for ANY latmiya, qasida, mawlid, lecture)
        try {
            val webPayload = JSONObject().apply {
                put("videoId", cleanId)
                put("context", buildWebContext())
            }
            val rawWeb = postJson(YT_WEB_NEXT_URL, webPayload, webHeaders()) ?: return@withContext emptyList()
            parseYouTubeWebWatchNextRelated(rawWeb, cleanId, safeLimit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun parseYtmRadioQueue(jsonText: String, seedVideoId: String, limit: Int): List<AudioTrackItem> {
        val root = JSONObject(jsonText)
        val queueContents = root.optJSONObject("contents")
            ?.optJSONObject("singleColumnMusicWatchNextResultsRenderer")
            ?.optJSONObject("tabbedRenderer")
            ?.optJSONObject("watchNextTabbedResultsRenderer")
            ?.optJSONArray("tabs")
            ?.optJSONObject(0)
            ?.optJSONObject("tabRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("musicQueueRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("playlistPanelRenderer")
            ?.optJSONArray("contents")
            ?: return emptyList()

        val results = ArrayList<AudioTrackItem>(limit)
        val seenVideoIds = HashSet<String>(limit * 2).apply { add(seedVideoId) }

        for (i in 0 until queueContents.length()) {
            if (results.size >= limit) break
            val entry = queueContents.optJSONObject(i) ?: continue
            val panelVideo = entry.optJSONObject("playlistPanelVideoRenderer")
                ?: entry.optJSONObject("playlistPanelVideoWrapperRenderer")
                    ?.optJSONObject("primaryRenderer")
                    ?.optJSONObject("playlistPanelVideoRenderer")
                ?: continue

            val parsed = parsePlaylistPanelVideoRenderer(panelVideo) ?: continue
            val vid = parsed.videoId ?: continue
            if (seenVideoIds.add(vid)) {
                results.add(parsed)
            }
        }
        return results
    }

    private fun parseYouTubeWebWatchNextRelated(
        jsonText: String,
        seedVideoId: String,
        limit: Int
    ): List<AudioTrackItem> {
        val root = JSONObject(jsonText)
        val contents = root.optJSONObject("contents") ?: return emptyList()

        val tracks = ArrayList<AudioTrackItem>(limit)
        val artists = ArrayList<AudioTrackItem>()
        val playlists = ArrayList<AudioTrackItem>()
        val seenTracks = HashSet<String>(limit * 2).apply { add(seedVideoId) }
        val seenArtists = HashSet<String>()
        val seenPlaylists = HashSet<String>()

        val secondaryResults = contents.optJSONObject("twoColumnWatchNextResults")
            ?.optJSONObject("secondaryResults")
            ?.optJSONObject("secondaryResults")
            ?.optJSONArray("results")

        if (secondaryResults != null) {
            for (i in 0 until secondaryResults.length()) {
                if (tracks.size >= limit) break
                val node = secondaryResults.optJSONObject(i) ?: continue
                collectWebRenderers(
                    node = node,
                    tracks = tracks,
                    artists = artists,
                    playlists = playlists,
                    seenTracks = seenTracks,
                    seenArtists = seenArtists,
                    seenPlaylists = seenPlaylists,
                    depth = 0
                )
            }
        }

        if (tracks.isEmpty()) {
            val singleColContents = contents.optJSONObject("singleColumnWatchNextResults")
                ?.optJSONObject("results")
                ?.optJSONObject("results")
                ?.optJSONArray("contents")
            if (singleColContents != null) {
                for (i in 0 until singleColContents.length()) {
                    if (tracks.size >= limit) break
                    val node = singleColContents.optJSONObject(i) ?: continue
                    collectWebRenderers(
                        node = node,
                        tracks = tracks,
                        artists = artists,
                        playlists = playlists,
                        seenTracks = seenTracks,
                        seenArtists = seenArtists,
                        seenPlaylists = seenPlaylists,
                        depth = 0
                    )
                }
            }
        }

        return tracks.take(limit).map { tr ->
            if (tr.subtitleAr == "يوتيوب") tr.copy(subtitleAr = "راديو تلقائي • يوتيوب") else tr
        }
    }

    // -----------------------------------------------------------------------------------------
    // Public API: URL & Video ID Parsing
    // -----------------------------------------------------------------------------------------

    fun extractVideoId(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        if (VIDEO_ID_REGEX.matches(trimmed)) return trimmed
        if (trimmed.startsWith("yt_")) {
            val suffix = trimmed.removePrefix("yt_")
            if (VIDEO_ID_REGEX.matches(suffix)) return suffix
        }
        for (pattern in YT_URL_PATTERNS) {
            val match = pattern.find(trimmed)
            if (match != null) {
                return match.groupValues[1]
            }
        }
        return null
    }

    fun parseDirectMediaUrl(rawInput: String): AudioTrackItem? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null

        // 1. YouTube URLs & internal mochy://yt/<id> links
        val lower = trimmed.lowercase(Locale.ROOT)
        val looksLikeYouTube = lower.contains("youtube.com/") ||
            lower.contains("youtu.be/") ||
            lower.startsWith("mochy://yt/")
        if (looksLikeYouTube) {
            val vid = extractVideoId(trimmed) ?: return null
            return AudioTrackItem(
                id = "yt_$vid",
                titleAr = "مقطع يوتيوب ($vid)",
                artistAr = "يوتيوب مباشر",
                subtitleAr = "رابط تشغيل مباشر",
                category = AudioTrackCategory.ONLINE_SEARCH,
                streamUrl = "mochy://yt/$vid",
                artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                durationHintSec = 0,
                isLiveStream = false,
                isLocal = false,
                artworkUrl = "https://i.ytimg.com/vi/$vid/hqdefault.jpg",
                videoId = vid,
                albumAr = null,
                codecBadge = "YT",
                sourceTag = "youtube"
            )
        }

        // 2. Direct HTTPS audio stream URLs (safely upgrades public HTTP and blocks loopback/LAN hosts)
        val safeDirectUrl = com.example.service.RaqeemSecurityGuard.validateSafeRemoteUrl(
            rawUrl = trimmed,
            allowHttpUpgrade = true
        ) ?: return null
        val uri = runCatching { URI(safeDirectUrl) }.getOrNull() ?: return null
        val host = uri.host?.takeIf { it.isNotBlank() } ?: return null
        val pathLower = (uri.path ?: "").lowercase(Locale.ROOT)

        val matchedExt = DIRECT_AUDIO_EXTENSIONS.firstOrNull { pathLower.endsWith(it) }
        val isRadioPath = pathLower.contains("/radio/") || pathLower.contains("/stream/")
        if (matchedExt == null && !isRadioPath) return null

        val isLive = matchedExt == ".m3u8" || isRadioPath
        val codecBadge = when {
            matchedExt == ".m3u8" -> "HLS"
            matchedExt == ".flac" -> "FLAC"
            matchedExt == ".opus" -> "OPUS"
            matchedExt == ".m4a" || matchedExt == ".aac" -> "AAC"
            matchedExt == ".ogg" -> "OGG"
            matchedExt == ".wav" -> "WAV"
            matchedExt == ".mp3" -> "MP3"
            else -> "LIVE"
        }

        val lastSegment = (uri.path ?: "")
            .substringAfterLast('/')
            .substringBeforeLast('.')
            .let { seg -> runCatching { URLDecoder.decode(seg, "UTF-8") }.getOrDefault(seg) }
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
        val displayTitle = lastSegment.ifBlank { if (isLive) "بث مباشر — $host" else "ملف صوتي — $host" }
        val stableId = "url_${(safeDirectUrl.hashCode().toLong() and 0xFFFFFFFFL).toString(16)}"

        return AudioTrackItem(
            id = stableId,
            titleAr = displayTitle,
            artistAr = host,
            subtitleAr = if (isLive) "بث صوتي مباشر" else "رابط صوتي مباشر",
            category = if (isLive) AudioTrackCategory.LIVE_RADIO else AudioTrackCategory.ONLINE_SEARCH,
            streamUrl = safeDirectUrl,
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            durationHintSec = 0,
            isLiveStream = isLive,
            isLocal = false,
            artworkUrl = null,
            videoId = null,
            albumAr = null,
            codecBadge = codecBadge,
            sourceTag = "direct_url"
        )
    }

    // -----------------------------------------------------------------------------------------
    // Public API: Unified Diacritic-Insensitive Local + 7-Reciter Catalog Search
    // -----------------------------------------------------------------------------------------

    fun searchLocalAndCatalog(
        query: String,
        filter: MochySearchFilter,
        localTracks: List<AudioTrackItem>,
        savedOnlineTracks: List<AudioTrackItem>,
        downloadedIds: Set<String>
    ): List<AudioTrackItem> {
        val normQuery = OfflineQuranStore.normalizeArabicForSearch(query).lowercase(Locale.ROOT)
        if (normQuery.isBlank()) return emptyList()
        val queryTokens = normQuery.split(' ').filter { it.isNotBlank() }

        // Gather candidates from all built-in + 7x114 Surahs + local + saved online + downloaded tracks
        val candidateMap = LinkedHashMap<String, AudioTrackItem>(96)

        fun putCandidate(track: AudioTrackItem) {
            val existing = candidateMap[track.id]
            if (existing == null || (existing.syncedLines.isEmpty() && track.syncedLines.isNotEmpty())) {
                candidateMap[track.id] = track
            }
        }

        RaqeemAudioCatalog.allBuiltInTracks.forEach(::putCandidate)
        RaqeemAudioCatalog.allRecitersSurahSearch(query, limit = 40).forEach(::putCandidate)
        localTracks.forEach(::putCandidate)
        savedOnlineTracks.forEach(::putCandidate)
        downloadedIds.forEach { dlId ->
            if (!candidateMap.containsKey(dlId)) {
                RaqeemAudioCatalog.resolveTrackById(dlId)?.let(::putCandidate)
            }
        }

        val scored = ArrayList<Pair<AudioTrackItem, Int>>(candidateMap.size)
        for (track in candidateMap.values) {
            if (!matchesFilter(track, filter)) continue

            val normTitle = OfflineQuranStore.normalizeArabicForSearch(track.titleAr).lowercase(Locale.ROOT)
            val normArtist = OfflineQuranStore.normalizeArabicForSearch(track.artistAr).lowercase(Locale.ROOT)
            val normSub = OfflineQuranStore.normalizeArabicForSearch(track.subtitleAr).lowercase(Locale.ROOT)
            val normAlbum = OfflineQuranStore.normalizeArabicForSearch(track.albumAr.orEmpty()).lowercase(Locale.ROOT)

            var score = 0
            when (filter) {
                MochySearchFilter.ARTISTS -> {
                    if (normArtist == normQuery) score += 110
                    else if (normArtist.startsWith(normQuery)) score += 80
                    else if (normArtist.contains(normQuery)) score += 55
                    else if (queryTokens.all { normArtist.contains(it) }) score += 35
                }

                MochySearchFilter.PLAYLISTS -> {
                    if (normAlbum.isNotEmpty()) {
                        if (normAlbum == normQuery) score += 100
                        else if (normAlbum.startsWith(normQuery)) score += 70
                        else if (normAlbum.contains(normQuery)) score += 45
                    }
                }

                else -> {
                    if (normTitle == normQuery) score += 100
                    else if (normTitle.startsWith(normQuery)) score += 72
                    else if (normTitle.contains(normQuery)) score += 44

                    if (normArtist == normQuery) score += 68
                    else if (normArtist.startsWith(normQuery)) score += 50
                    else if (normArtist.contains(normQuery)) score += 34

                    if (normSub.contains(normQuery)) score += 20
                    if (normAlbum.contains(normQuery)) score += 18

                    if (score == 0 && queryTokens.size > 1) {
                        val combined = "$normTitle $normArtist $normSub $normAlbum"
                        if (queryTokens.all { combined.contains(it) }) {
                            score += 24
                        }
                    }
                }
            }

            if (score > 0) {
                if (track.isLocal || track.id in downloadedIds) score += 8
                if (track.syncedLines.isNotEmpty()) score += 5
                scored.add(track to score)
            }
        }

        scored.sortByDescending { it.second }
        return scored.take(60).map { it.first }
    }

    private fun matchesFilter(track: AudioTrackItem, filter: MochySearchFilter): Boolean = when (filter) {
        MochySearchFilter.ALL -> true
        MochySearchFilter.SURAHS -> track.category == AudioTrackCategory.QURAN_SURAH || track.surahNumber != null
        MochySearchFilter.SONGS -> !track.streamUrl.startsWith("mochy://yt/browse/") &&
            !track.streamUrl.startsWith("mochy://yt/playlist/")
        MochySearchFilter.VIDEOS -> track.isOnlineYouTube || track.isLocal
        MochySearchFilter.ARTISTS -> true
        MochySearchFilter.PLAYLISTS -> !track.albumAr.isNullOrBlank()
    }

    // -----------------------------------------------------------------------------------------
    // Internal Helpers (HTTP, JSON parsing, merging, metadata normalization)
    // -----------------------------------------------------------------------------------------

    private data class SearchAttempt(
        val response: OnlineSearchResponse?,
        val error: Throwable?
    )

    private fun OnlineSearchResponse.hasAnyContent(): Boolean =
        tracks.isNotEmpty() || artists.isNotEmpty() || playlists.isNotEmpty() || topResult != null

    private fun trackDedupKey(item: AudioTrackItem): String =
        item.videoId?.takeIf { it.isNotBlank() } ?: item.id

    private fun artistDedupKey(item: AudioTrackItem): String =
        item.streamUrl.removePrefix("mochy://yt/browse/").ifBlank { item.id }

    private fun playlistDedupKey(item: AudioTrackItem): String =
        item.streamUrl
            .removePrefix("mochy://yt/playlist/")
            .removePrefix("VL")
            .ifBlank { item.id }

    private fun deduplicateByKey(
        items: List<AudioTrackItem>,
        keySelector: (AudioTrackItem) -> String
    ): List<AudioTrackItem> {
        if (items.size <= 1) return items
        val out = ArrayList<AudioTrackItem>(items.size)
        val seen = HashSet<String>(items.size * 2)
        for (item in items) {
            if (seen.add(keySelector(item))) {
                out.add(item)
            }
        }
        return out
    }

    private fun interleaveUnique(
        primary: List<AudioTrackItem>,
        secondary: List<AudioTrackItem>,
        primaryBurst: Int,
        secondaryBurst: Int,
        keySelector: (AudioTrackItem) -> String
    ): List<AudioTrackItem> {
        if (primary.isEmpty()) return deduplicateByKey(secondary, keySelector)
        if (secondary.isEmpty()) return deduplicateByKey(primary, keySelector)

        val out = ArrayList<AudioTrackItem>(primary.size + secondary.size)
        val seen = HashSet<String>((primary.size + secondary.size) * 2)
        var pIdx = 0
        var sIdx = 0

        while (pIdx < primary.size || sIdx < secondary.size) {
            var pAdded = 0
            while (pIdx < primary.size && pAdded < primaryBurst) {
                val item = primary[pIdx++]
                if (seen.add(keySelector(item))) {
                    out.add(item)
                    pAdded++
                }
            }
            var sAdded = 0
            while (sIdx < secondary.size && sAdded < secondaryBurst) {
                val item = secondary[sIdx++]
                if (seen.add(keySelector(item))) {
                    out.add(item)
                    sAdded++
                }
            }
        }
        return out
    }

    private fun mergeSearchResponses(
        query: String,
        filter: MochySearchFilter,
        webResp: OnlineSearchResponse?,
        ytmResp: OnlineSearchResponse?
    ): OnlineSearchResponse {
        val webTracks = webResp?.tracks.orEmpty()
        val ytmTracks = ytmResp?.tracks.orEmpty()
        val webArtists = webResp?.artists.orEmpty()
        val ytmArtists = ytmResp?.artists.orEmpty()
        val webPlaylists = webResp?.playlists.orEmpty()
        val ytmPlaylists = ytmResp?.playlists.orEmpty()

        val mergedTracks = when (filter) {
            MochySearchFilter.SONGS -> deduplicateByKey(ytmTracks + webTracks, ::trackDedupKey)
            MochySearchFilter.VIDEOS -> interleaveUnique(webTracks, ytmTracks, 3, 1, ::trackDedupKey)
            MochySearchFilter.ALL,
            MochySearchFilter.SURAHS,
            MochySearchFilter.ARTISTS,
            MochySearchFilter.PLAYLISTS -> interleaveUnique(webTracks, ytmTracks, 2, 1, ::trackDedupKey)
        }

        val mergedArtists = when (filter) {
            MochySearchFilter.SONGS -> interleaveUnique(ytmArtists, webArtists, 1, 1, ::artistDedupKey)
            else -> interleaveUnique(webArtists, ytmArtists, 1, 1, ::artistDedupKey)
        }

        val mergedPlaylists = when (filter) {
            MochySearchFilter.SONGS -> interleaveUnique(ytmPlaylists, webPlaylists, 1, 1, ::playlistDedupKey)
            else -> interleaveUnique(webPlaylists, ytmPlaylists, 1, 1, ::playlistDedupKey)
        }

        val resolvedTop = when (filter) {
            MochySearchFilter.SONGS -> ytmResp?.topResult?.takeIf { it.videoId != null }
                ?: pickBestTopResult(query, mergedTracks)
                ?: webResp?.topResult
            MochySearchFilter.ARTISTS -> mergedArtists.firstOrNull()
                ?: pickBestTopResult(query, mergedTracks)
            MochySearchFilter.PLAYLISTS -> mergedPlaylists.firstOrNull()
                ?: pickBestTopResult(query, mergedTracks)
            else -> pickBestTopResult(query, mergedTracks)
                ?: ytmResp?.topResult
                ?: webResp?.topResult
                ?: mergedArtists.firstOrNull()
                ?: mergedPlaylists.firstOrNull()
        }

        return OnlineSearchResponse(
            topResult = resolvedTop,
            tracks = mergedTracks,
            artists = mergedArtists,
            playlists = mergedPlaylists
        )
    }

    private fun buildWebRemixContext(): JSONObject = JSONObject().apply {
        put("client", JSONObject().apply {
            put("clientName", "WEB_REMIX")
            put("clientVersion", WEB_REMIX_VERSION)
            put("hl", "ar")
            put("gl", "US")
        })
    }

    private fun buildWebContext(): JSONObject = JSONObject().apply {
        put("client", JSONObject().apply {
            put("clientName", "WEB")
            put("clientVersion", WEB_VERSION)
            put("hl", "ar")
            put("gl", "IQ")
        })
    }

    private fun buildAndroidContext(): JSONObject = JSONObject().apply {
        put("client", JSONObject().apply {
            put("clientName", "ANDROID")
            put("clientVersion", ANDROID_VERSION)
            put("osName", "Android")
            put("osVersion", "14")
            put("androidSdkVersion", 34)
            put("hl", "ar")
            put("gl", "IQ")
        })
    }

    private fun webRemixHeaders(): Map<String, String> = mapOf(
        "User-Agent" to WEB_REMIX_UA,
        "Origin" to "https://music.youtube.com",
        "Referer" to "https://music.youtube.com/",
        "X-YouTube-Client-Name" to "67",
        "X-YouTube-Client-Version" to WEB_REMIX_VERSION,
        "Accept-Language" to "ar,en-US;q=0.9,en;q=0.8",
        "Cookie" to CONSENT_COOKIE
    )

    private fun webHeaders(): Map<String, String> = mapOf(
        "User-Agent" to WEB_UA,
        "Origin" to "https://www.youtube.com",
        "Referer" to "https://www.youtube.com/",
        "X-YouTube-Client-Name" to "1",
        "X-YouTube-Client-Version" to WEB_VERSION,
        "Accept-Language" to "ar-IQ,ar;q=0.9,en;q=0.8",
        "Cookie" to CONSENT_COOKIE
    )

    private fun androidHeaders(): Map<String, String> = mapOf(
        "User-Agent" to ANDROID_UA,
        "X-YouTube-Client-Name" to "3",
        "X-YouTube-Client-Version" to ANDROID_VERSION,
        "Accept-Language" to "ar-IQ,ar;q=0.9,en;q=0.8"
    )

    private fun postJson(
        url: String,
        body: JSONObject,
        headers: Map<String, String>
    ): String? {
        val builder = Request.Builder()
            .url(url)
            .post(body.toString().toRequestBody(JSON_MEDIA_TYPE))
            .header("Content-Type", "application/json; charset=utf-8")
        headers.forEach { (k, v) -> builder.header(k, v) }

        NetworkClients.okHttpClient.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }

    private fun getText(
        url: String,
        headers: Map<String, String> = emptyMap()
    ): String? {
        val builder = Request.Builder().url(url).get()
        headers.forEach { (k, v) -> builder.header(k, v) }

        NetworkClients.okHttpClient.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }

    private fun JSONObject.optCleanString(key: String): String {
        if (!has(key) || isNull(key)) return ""
        return optString(key, "").trim()
    }

    private fun extractText(obj: JSONObject?): String {
        if (obj == null) return ""
        val simple = obj.optCleanString("simpleText")
        if (simple.isNotEmpty()) return simple
        val content = obj.optCleanString("content")
        if (content.isNotEmpty()) return content
        return joinRuns(obj.optJSONArray("runs")).trim()
    }

    private fun buildYouTubeTrack(
        videoId: String,
        title: String,
        artist: String,
        subtitle: String,
        album: String?,
        durationSec: Int,
        isLive: Boolean,
        thumbUrl: String?
    ): AudioTrackItem {
        val finalThumb = thumbUrl ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
        return AudioTrackItem(
            id = "yt_$videoId",
            titleAr = title,
            artistAr = artist.ifBlank { "يوتيوب" },
            subtitleAr = subtitle.ifBlank { if (isLive) "بث مباشر" else "يوتيوب" },
            category = AudioTrackCategory.ONLINE_SEARCH,
            streamUrl = "mochy://yt/$videoId",
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            durationHintSec = durationSec,
            isLiveStream = isLive,
            isLocal = false,
            artworkUrl = finalThumb,
            videoId = videoId,
            albumAr = album,
            codecBadge = if (isLive) "LIVE" else "YT",
            sourceTag = "youtube"
        )
    }

    private data class ParsedRunMeta(
        val artist: String,
        val album: String?,
        val subtitle: String,
        val durationSec: Int,
        val isLive: Boolean
    )

    private fun parseMetaRuns(primaryRuns: JSONArray?, extraRuns: JSONArray? = null): ParsedRunMeta {
        val parts = ArrayList<String>()
        var artist: String? = null
        var album: String? = null
        var durationSec = 0
        var isLive = false

        fun inspectArray(arr: JSONArray?) {
            if (arr == null) return
            for (i in 0 until arr.length()) {
                val run = arr.optJSONObject(i) ?: continue
                val text = run.optCleanString("text")
                if (text.isEmpty() || text == "•" || text == "·" || text == "-") continue

                val pageType = run.optJSONObject("navigationEndpoint")
                    ?.optJSONObject("browseEndpoint")
                    ?.optJSONObject("browseEndpointContextSupportedConfigs")
                    ?.optJSONObject("browseEndpointContextMusicConfig")
                    ?.optCleanString("pageType")
                    .orEmpty()

                val parsedDur = parseDurationToSeconds(text)
                when {
                    parsedDur > 0 && durationSec == 0 -> durationSec = parsedDur
                    isLiveLabel(text) -> isLive = true
                    pageType.contains("ARTIST", ignoreCase = true) || pageType.contains("USER_CHANNEL", ignoreCase = true) -> {
                        if (artist == null) artist = text
                    }
                    pageType.contains("ALBUM", ignoreCase = true) -> {
                        if (album == null) album = text
                    }
                    else -> {
                        parts.add(text)
                    }
                }
            }
        }

        inspectArray(primaryRuns)
        inspectArray(extraRuns)

        // Filter generic type labels ("Song", "Video", "أغنية", "فيديو") when picking fallback artist
        val nonTypeParts = parts.filterNot { isGenericTypeLabel(it) }
        val resolvedArtist = artist ?: nonTypeParts.firstOrNull().orEmpty()
        val subtitleParts = nonTypeParts.filter { it != resolvedArtist }
        val subtitle = buildList {
            if (album != null && album != resolvedArtist) add(album)
            addAll(subtitleParts)
        }.distinct().joinToString(" • ")

        return ParsedRunMeta(
            artist = resolvedArtist,
            album = album,
            subtitle = subtitle,
            durationSec = durationSec,
            isLive = isLive
        )
    }

    private fun isGenericTypeLabel(text: String): Boolean {
        val t = text.trim().lowercase(Locale.ROOT)
        return t in setOf(
            "song", "video", "episode", "podcast", "single", "album", "playlist", "artist",
            "أغنية", "فيديو", "ألبوم", "قائمة تشغيل", "فنان", "مقطع", "مقطع فيديو"
        )
    }

    private fun isLiveLabel(text: String): Boolean {
        val t = text.trim().lowercase(Locale.ROOT)
        return t == "live" || t == "مباشر" || t.contains("بث مباشر") ||
            t.contains("watching") || t.contains("يشاهدون الآن")
    }

    private fun hasLiveBadge(videoRenderer: JSONObject): Boolean {
        val badges = videoRenderer.optJSONArray("badges")
        if (badges != null) {
            for (i in 0 until badges.length()) {
                val metaBadge = badges.optJSONObject(i)?.optJSONObject("metadataBadgeRenderer") ?: continue
                val style = metaBadge.optCleanString("style")
                val label = metaBadge.optCleanString("label")
                if (style.contains("LIVE", ignoreCase = true) || isLiveLabel(label)) {
                    return true
                }
            }
        }
        val overlays = videoRenderer.optJSONArray("thumbnailOverlays")
        if (overlays != null) {
            for (i in 0 until overlays.length()) {
                val overlay = overlays.optJSONObject(i)
                    ?.optJSONObject("thumbnailOverlayTimeStatusRenderer")
                    ?: continue
                val style = overlay.optCleanString("style")
                val label = extractText(overlay.optJSONObject("text"))
                if (style.equals("LIVE", ignoreCase = true) || isLiveLabel(label)) return true
            }
        }
        return false
    }

    private fun extractOverlayDurationSeconds(renderer: JSONObject): Int {
        val overlays = renderer.optJSONArray("thumbnailOverlays") ?: return 0
        for (i in 0 until overlays.length()) {
            val timeRenderer = overlays.optJSONObject(i)
                ?.optJSONObject("thumbnailOverlayTimeStatusRenderer")
                ?: continue
            val dur = parseDurationToSeconds(extractText(timeRenderer.optJSONObject("text")))
            if (dur > 0) return dur
        }
        return 0
    }

    private fun joinRuns(runs: JSONArray?): String {
        if (runs == null || runs.length() == 0) return ""
        val sb = StringBuilder()
        for (i in 0 until runs.length()) {
            val run = runs.optJSONObject(i) ?: continue
            if (!run.isNull("text")) {
                sb.append(run.optString("text", ""))
            }
        }
        return sb.toString()
    }

    private fun extractBestThumbnail(thumbnails: JSONArray?): String? {
        if (thumbnails == null || thumbnails.length() == 0) return null
        var bestUrl: String? = null
        var bestWidth = -1
        for (i in 0 until thumbnails.length()) {
            val obj = thumbnails.optJSONObject(i) ?: continue
            val url = obj.optCleanString("url")
            if (url.isEmpty()) continue
            val width = obj.optInt("width", 0)
            if (width >= bestWidth) {
                bestWidth = width
                bestUrl = url
            }
        }
        return bestUrl?.let(::upgradeThumbnailUrl)
    }

    private fun upgradeThumbnailUrl(rawUrl: String): String {
        val httpsUrl = if (rawUrl.startsWith("//")) "https:$rawUrl" else rawUrl
        return if (httpsUrl.contains("googleusercontent.com") || httpsUrl.contains("ggpht.com")) {
            THUMB_RESIZE_REGEX.replace(httpsUrl, "=w544-h544-l90-rj")
        } else {
            httpsUrl
        }
    }

    private fun parseDurationToSeconds(raw: String?): Int {
        if (raw.isNullOrBlank()) return 0
        val ascii = buildString(raw.length) {
            for (ch in raw.trim()) {
                when (ch) {
                    in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                    in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                    else -> append(ch)
                }
            }
        }
        val parts = ascii.split(':')
        if (parts.size !in 2..3) return 0
        val nums = parts.map { it.toIntOrNull() ?: return 0 }
        return if (nums.size == 2) {
            nums[0] * 60 + nums[1]
        } else {
            nums[0] * 3600 + nums[1] * 60 + nums[2]
        }
    }

    private fun pickBestTopResult(query: String, tracks: List<AudioTrackItem>): AudioTrackItem? {
        if (tracks.isEmpty()) return null
        val normQuery = OfflineQuranStore.normalizeArabicForSearch(query).lowercase(Locale.ROOT)
        if (normQuery.isBlank()) return tracks.first()
        val tokens = normQuery.split(' ').filter { it.length >= 2 }

        var bestTrack = tracks.first()
        var bestScore = Int.MIN_VALUE
        for ((index, track) in tracks.withIndex()) {
            val normTitle = OfflineQuranStore.normalizeArabicForSearch(track.titleAr).lowercase(Locale.ROOT)
            val normArtist = OfflineQuranStore.normalizeArabicForSearch(track.artistAr).lowercase(Locale.ROOT)
            var score = (tracks.size - index).coerceAtLeast(0) * 2
            if (normTitle == normQuery) score += 100
            else if (normTitle.startsWith(normQuery)) score += 60
            else if (normTitle.contains(normQuery)) score += 35
            if (normArtist.contains(normQuery)) score += 24
            if (tokens.size > 1) {
                val combined = "$normTitle $normArtist"
                val matchedTokens = tokens.count { combined.contains(it) }
                score += matchedTokens * 10
            }
            if (score > bestScore) {
                bestScore = score
                bestTrack = track
            }
        }
        return bestTrack
    }
}
