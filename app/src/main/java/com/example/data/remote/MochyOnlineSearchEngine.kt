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
 * Pure-Kotlin OkHttp + org.json search, stream resolver, and Up-Next Radio engine
 * modeled after Mochy Music's InnerTube architecture:
 * - Zero Hilt, zero Ktor, zero kotlin-reflect
 * - Multi-client YouTube InnerTube stream resolver (ANDROID_VR -> IOS -> TVHTML5_SIMPLY_EMBEDDED_PLAYER -> WEB_REMIX)
 * - YouTube Music search with transparent YouTube Web fallback for rare Arabic recitations/lectures
 * - Up-Next Radio (`RDAMVM$videoId`) via InnerTube `/next`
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
        val expiresAtMs: Long = System.currentTimeMillis() + 3 * 3600_000L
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
    private const val YT_WEB_SEARCH_URL =
        "https://www.youtube.com/youtubei/v1/search?prettyPrint=false"
    private const val YT_PLAYER_URL =
        "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false"

    private const val WEB_REMIX_VERSION = "1.20250601.03.00"
    private const val WEB_VERSION = "2.20250601.01.00"

    private const val WEB_REMIX_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:128.0) Gecko/20100101 Firefox/128.0"
    private const val WEB_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    private const val ANDROID_VR_UA =
        "com.google.android.apps.youtube.vr.oculus/1.61.48 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip"
    private const val IOS_UA =
        "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)"
    private const val TV_EMBED_UA =
        "Mozilla/5.0 (ChromiumStylePlatform) Cobalt/Version"

    private const val MAX_STREAM_CACHE_SIZE = 120
    private const val STREAM_EXPIRY_SAFETY_MS = 60_000L

    private val streamCache = ConcurrentHashMap<String, ResolvedAudioStream>()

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
    // Public API: Suggestions
    // -----------------------------------------------------------------------------------------

    suspend fun fetchSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val ytmSuggestions = try {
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

        if (ytmSuggestions.isNotEmpty()) {
            return@withContext ytmSuggestions.take(10)
        }

        // Graceful fallback to Google/YouTube Suggest endpoint
        try {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val url = "https://suggestqueries-clients6.youtube.com/complete/search?client=youtube&ds=yt&hl=ar&q=$encoded"
            val req = Request.Builder()
                .url(url)
                .get()
                .header("User-Agent", WEB_UA)
                .header("Accept-Language", "ar-IQ,ar;q=0.9,en;q=0.8")
                .build()
            NetworkClients.okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val raw = resp.body?.string().orEmpty()
                parseGoogleSuggestJsonp(raw).take(10)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            emptyList()
        }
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
            val itemArr = suggestionsArr.optJSONArray(i)
            val text = (itemArr?.optString(0) ?: suggestionsArr.optString(i)).trim()
            if (text.isNotEmpty() && seen.add(text.lowercase(Locale.ROOT))) {
                out.add(text)
            }
        }
        return out
    }

    // -----------------------------------------------------------------------------------------
    // Public API: Online Search (YouTube Music + YouTube Web fallback)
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
            MochySearchFilter.SONGS -> "EgWKAQIIAWoKEAkQBRAKEAMQBA%3D%3D"
            MochySearchFilter.VIDEOS -> "EgWKAQIQAWoKEAkQBRAKEAMQBA%3D%3D"
            MochySearchFilter.ARTISTS -> "EgWKAQIgAWoKEAkQBRAKEAMQBA%3D%3D"
            MochySearchFilter.PLAYLISTS -> "EgWKAQIoAWoKEAkQBRAKEAMQBA%3D%3D"
            MochySearchFilter.ALL, MochySearchFilter.SURAHS -> null
        }

        var ytmError: Throwable? = null
        val ytmResponse = try {
            val payload = JSONObject().apply {
                put("query", trimmed)
                if (ytmParams != null) put("params", ytmParams)
                put("context", buildWebRemixContext())
            }
            val raw = postJson(YTM_SEARCH_URL, payload, webRemixHeaders())
            if (raw != null) parseYtmSearchResponse(raw, trimmed, filter) else null
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            ytmError = t
            null
        }

        if (ytmResponse != null && (
                ytmResponse.tracks.isNotEmpty() ||
                    ytmResponse.artists.isNotEmpty() ||
                    ytmResponse.playlists.isNotEmpty() ||
                    ytmResponse.topResult != null
                )
        ) {
            return@withContext ytmResponse
        }

        // Clean fallback to standard YouTube Web search (crucial for geo-restricted regions & rare Arabic audio)
        try {
            val webPayload = JSONObject().apply {
                put("query", trimmed)
                put("context", buildWebContext())
            }
            val rawWeb = postJson(YT_WEB_SEARCH_URL, webPayload, webHeaders())
            if (rawWeb != null) {
                val webParsed = parseYouTubeWebSearchResponse(rawWeb, trimmed)
                if (webParsed.tracks.isNotEmpty() || webParsed.artists.isNotEmpty() || webParsed.playlists.isNotEmpty()) {
                    return@withContext webParsed
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            if (ytmError == null) ytmError = t
        }

        val errorMsg = if (ytmError != null) {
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

        val primaryContents = root.optJSONObject("contents")
            ?.optJSONObject("twoColumnSearchResultsRenderer")
            ?.optJSONObject("primaryContents")
            ?.optJSONObject("sectionListRenderer")
            ?.optJSONArray("contents")
            ?: return OnlineSearchResponse(null, emptyList(), emptyList(), emptyList())

        for (i in 0 until primaryContents.length()) {
            val items = primaryContents.optJSONObject(i)
                ?.optJSONObject("itemSectionRenderer")
                ?.optJSONArray("contents")
                ?: continue
            for (j in 0 until items.length()) {
                val obj = items.optJSONObject(j) ?: continue

                obj.optJSONObject("videoRenderer")?.let { vr ->
                    val videoId = vr.optString("videoId").trim()
                    if (videoId.isEmpty()) return@let
                    val title = joinRuns(vr.optJSONObject("title")?.optJSONArray("runs")).trim()
                    if (title.isEmpty()) return@let
                    val artist = joinRuns(vr.optJSONObject("ownerText")?.optJSONArray("runs"))
                        .ifBlank { joinRuns(vr.optJSONObject("longBylineText")?.optJSONArray("runs")) }
                        .trim()
                    val lengthText = vr.optJSONObject("lengthText")?.optString("simpleText")
                        ?: joinRuns(vr.optJSONObject("lengthText")?.optJSONArray("runs"))
                    val durationSec = parseDurationToSeconds(lengthText)
                    val isLive = durationSec == 0 && hasLiveBadge(vr)
                    val views = vr.optJSONObject("shortViewCountText")?.optString("simpleText")
                        ?: joinRuns(vr.optJSONObject("shortViewCountText")?.optJSONArray("runs"))
                    val published = vr.optJSONObject("publishedTimeText")?.optString("simpleText").orEmpty()
                    val subtitle = listOf(views, published)
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString(" • ")
                        .ifBlank { if (isLive) "بث مباشر" else "يوتيوب" }
                    val thumbUrl = extractBestThumbnail(
                        vr.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                    ) ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

                    val item = buildYouTubeTrack(
                        videoId = videoId,
                        title = title,
                        artist = artist,
                        subtitle = subtitle,
                        album = null,
                        durationSec = durationSec,
                        isLive = isLive,
                        thumbUrl = thumbUrl
                    )
                    if (seenTracks.add(item.id)) {
                        tracks.add(item)
                    }
                }

                obj.optJSONObject("channelRenderer")?.let { cr ->
                    val chId = cr.optString("channelId").trim()
                    val title = cr.optJSONObject("title")?.optString("simpleText")
                        ?: joinRuns(cr.optJSONObject("title")?.optJSONArray("runs"))
                    if (chId.isNotEmpty() && title.isNotBlank()) {
                        val sub = cr.optJSONObject("subscriberCountText")?.optString("simpleText").orEmpty()
                        val thumb = extractBestThumbnail(
                            cr.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                        )
                        val item = AudioTrackItem(
                            id = "yt_artist_$chId",
                            titleAr = title.trim(),
                            artistAr = title.trim(),
                            subtitleAr = sub.ifBlank { "قناة يوتيوب" },
                            category = AudioTrackCategory.ONLINE_SEARCH,
                            streamUrl = "mochy://yt/browse/$chId",
                            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                            artworkUrl = thumb,
                            codecBadge = "YT",
                            sourceTag = "youtube"
                        )
                        if (seenArtists.add(item.id)) artists.add(item)
                    }
                }

                obj.optJSONObject("playlistRenderer")?.let { pr ->
                    val plId = pr.optString("playlistId").trim()
                    val title = pr.optJSONObject("title")?.optString("simpleText")
                        ?: joinRuns(pr.optJSONObject("title")?.optJSONArray("runs"))
                    if (plId.isNotEmpty() && title.isNotBlank()) {
                        val count = pr.optString("videoCount").trim()
                        val owner = joinRuns(pr.optJSONObject("shortBylineText")?.optJSONArray("runs"))
                        val thumb = extractBestThumbnail(
                            pr.optJSONArray("thumbnails")
                                ?.optJSONObject(0)
                                ?.optJSONArray("thumbnails")
                        )
                        val item = AudioTrackItem(
                            id = "yt_pl_$plId",
                            titleAr = title.trim(),
                            artistAr = owner.ifBlank { "قائمة تشغيل" },
                            subtitleAr = if (count.isNotEmpty()) "$count مقطع" else "قائمة تشغيل",
                            category = AudioTrackCategory.ONLINE_SEARCH,
                            streamUrl = "mochy://yt/playlist/$plId",
                            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                            artworkUrl = thumb,
                            albumAr = title.trim(),
                            codecBadge = "YT",
                            sourceTag = "youtube"
                        )
                        if (seenPlaylists.add(item.id)) playlists.add(item)
                    }
                }
            }
        }

        return OnlineSearchResponse(
            topResult = pickBestTopResult(query, tracks),
            tracks = tracks,
            artists = artists,
            playlists = playlists
        )
    }

    // -----------------------------------------------------------------------------------------
    // Public API: Multi-Client InnerTube Audio Stream Resolver
    // -----------------------------------------------------------------------------------------

    suspend fun resolveStream(
        videoId: String,
        forceRefresh: Boolean = false
    ): ResolvedAudioStream? = withContext(Dispatchers.IO) {
        val cleanId = extractVideoId(videoId) ?: videoId.trim().takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: return@withContext null

        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            val cached = streamCache[cleanId]
            if (cached != null && cached.expiresAtMs > now + STREAM_EXPIRY_SAFETY_MS) {
                return@withContext cached
            }
        }

        val clients = listOf(
            PlayerClientSpec(
                userAgent = ANDROID_VR_UA,
                headers = mapOf(
                    "User-Agent" to ANDROID_VR_UA,
                    "X-YouTube-Client-Name" to "28",
                    "X-YouTube-Client-Version" to "1.61.48",
                    "Accept-Language" to "ar-IQ,ar;q=0.9,en;q=0.8"
                ),
                contextBuilder = {
                    JSONObject().apply {
                        put("client", JSONObject().apply {
                            put("clientName", "ANDROID_VR")
                            put("clientVersion", "1.61.48")
                            put("osName", "Android")
                            put("osVersion", "12L")
                            put("androidSdkVersion", 32)
                            put("deviceMake", "Oculus")
                            put("deviceModel", "Quest 3")
                            put("hl", "ar")
                            put("gl", "IQ")
                        })
                    }
                }
            ),
            PlayerClientSpec(
                userAgent = IOS_UA,
                headers = mapOf(
                    "User-Agent" to IOS_UA,
                    "X-YouTube-Client-Name" to "5",
                    "X-YouTube-Client-Version" to "20.10.4",
                    "Accept-Language" to "ar-IQ,ar;q=0.9,en;q=0.8"
                ),
                contextBuilder = {
                    JSONObject().apply {
                        put("client", JSONObject().apply {
                            put("clientName", "IOS")
                            put("clientVersion", "20.10.4")
                            put("deviceMake", "Apple")
                            put("deviceModel", "iPhone16,2")
                            put("osName", "iPhone")
                            put("osVersion", "18.3.2.22D82")
                            put("hl", "ar")
                            put("gl", "IQ")
                        })
                    }
                }
            ),
            PlayerClientSpec(
                userAgent = TV_EMBED_UA,
                headers = mapOf(
                    "User-Agent" to TV_EMBED_UA,
                    "X-YouTube-Client-Name" to "85",
                    "X-YouTube-Client-Version" to "2.0",
                    "Accept-Language" to "ar-IQ,ar;q=0.9,en;q=0.8"
                ),
                contextBuilder = {
                    JSONObject().apply {
                        put("client", JSONObject().apply {
                            put("clientName", "TVHTML5_SIMPLY_EMBEDDED_PLAYER")
                            put("clientVersion", "2.0")
                            put("hl", "ar")
                            put("gl", "IQ")
                        })
                        put("thirdParty", JSONObject().apply {
                            put("embedUrl", "https://www.youtube.com/")
                        })
                    }
                }
            ),
            PlayerClientSpec(
                userAgent = WEB_REMIX_UA,
                headers = webRemixHeaders(),
                contextBuilder = { buildWebRemixContext() }
            )
        )

        for (spec in clients) {
            try {
                val payload = JSONObject().apply {
                    put("videoId", cleanId)
                    put("contentCheckOk", true)
                    put("racyCheckOk", true)
                    put("context", spec.contextBuilder())
                }
                val raw = postJson(YT_PLAYER_URL, payload, spec.headers) ?: continue
                val resolved = parsePlayerAudioStream(raw, spec.userAgent) ?: continue
                if (streamCache.size >= MAX_STREAM_CACHE_SIZE) {
                    pruneExpiredStreams()
                    if (streamCache.size >= MAX_STREAM_CACHE_SIZE) {
                        streamCache.clear()
                    }
                }
                streamCache[cleanId] = resolved
                return@withContext resolved
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Try next client in the fallback chain
            }
        }
        null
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
        val userAgent: String,
        val headers: Map<String, String>,
        val contextBuilder: () -> JSONObject
    )

    private fun parsePlayerAudioStream(jsonText: String, clientUserAgent: String): ResolvedAudioStream? {
        val root = JSONObject(jsonText)
        val streamingData = root.optJSONObject("streamingData") ?: return null
        val videoDetails = root.optJSONObject("videoDetails")
        val durationSec = videoDetails?.optString("lengthSeconds")?.toIntOrNull()?.coerceAtLeast(0) ?: 0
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

        val expiresInSec = streamingData.optString("expiresInSeconds").toLongOrNull() ?: (3L * 3600L)
        val expiresAtMs = System.currentTimeMillis() + expiresInSec.coerceIn(600L, 5L * 3600L) * 1000L

        // 1. Best direct audio-only adaptive format (audio/mp4 AAC or audio/webm OPUS, highest <= 256kbps)
        val adaptive = streamingData.optJSONArray("adaptiveFormats")
        if (adaptive != null) {
            var bestUnderCap: CandidateFormat? = null
            var bestOverCap: CandidateFormat? = null

            for (i in 0 until adaptive.length()) {
                val fmt = adaptive.optJSONObject(i) ?: continue
                val url = fmt.optString("url").trim()
                if (url.isEmpty()) continue
                val rawMime = fmt.optString("mimeType").trim()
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
                val contentLength = fmt.optString("contentLength").toLongOrNull()?.takeIf { it > 0L }
                val approxSec = (fmt.optString("approxDurationMs").toLongOrNull() ?: 0L) / 1000L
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
                    expiresAtMs = expiresAtMs
                )
            }
        }

        // 2. Fallback to HLS manifest URL (iOS & live broadcasts)
        val hlsUrl = streamingData.optString("hlsManifestUrl").trim()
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
                expiresAtMs = expiresAtMs
            )
        }

        // 3. Fallback to progressive muxed formats with direct URL
        val muxed = streamingData.optJSONArray("formats")
        if (muxed != null) {
            for (i in 0 until muxed.length()) {
                val fmt = muxed.optJSONObject(i) ?: continue
                val url = fmt.optString("url").trim()
                if (url.isEmpty()) continue
                val rawMime = fmt.optString("mimeType", "video/mp4").substringBefore(';').trim()
                val kbps = (fmt.optInt("bitrate", 128_000) / 1000).coerceAtLeast(64)
                val contentLength = fmt.optString("contentLength").toLongOrNull()?.takeIf { it > 0L }
                return ResolvedAudioStream(
                    streamUrl = url,
                    mimeType = rawMime,
                    codecBadge = "MP4",
                    bitrateKbps = kbps,
                    durationSec = durationSec,
                    loudnessDb = loudnessDb,
                    userAgent = clientUserAgent,
                    contentLength = contentLength,
                    expiresAtMs = expiresAtMs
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
    // Public API: Up-Next Radio (Mochy RDAMVM Radio)
    // -----------------------------------------------------------------------------------------

    suspend fun fetchRelatedRadioTracks(
        videoId: String,
        limit: Int = 20
    ): List<AudioTrackItem> = withContext(Dispatchers.IO) {
        val cleanId = extractVideoId(videoId) ?: videoId.trim().takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: return@withContext emptyList()
        val safeLimit = limit.coerceIn(1, 50)

        try {
            val payload = JSONObject().apply {
                put("videoId", cleanId)
                put("playlistId", "RDAMVM$cleanId")
                put("isAudioOnly", true)
                put("enablePersistentPlaylistPanel", true)
                put("tunerSettingValue", "AUTOMIX_SETTING_NORMAL")
                put("context", buildWebRemixContext())
            }
            val raw = postJson(YTM_NEXT_URL, payload, webRemixHeaders()) ?: return@withContext emptyList()
            val root = JSONObject(raw)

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
                ?: return@withContext emptyList()

            val results = ArrayList<AudioTrackItem>(safeLimit)
            val seenVideoIds = HashSet<String>(safeLimit * 2).apply { add(cleanId) }

            for (i in 0 until queueContents.length()) {
                if (results.size >= safeLimit) break
                val entry = queueContents.optJSONObject(i) ?: continue
                val panelVideo = entry.optJSONObject("playlistPanelVideoRenderer")
                    ?: entry.optJSONObject("playlistPanelVideoWrapperRenderer")
                        ?.optJSONObject("primaryRenderer")
                        ?.optJSONObject("playlistPanelVideoRenderer")
                    ?: continue

                val vid = panelVideo.optString("videoId").trim()
                if (vid.isEmpty() || !seenVideoIds.add(vid)) continue

                val title = joinRuns(panelVideo.optJSONObject("title")?.optJSONArray("runs")).trim()
                if (title.isEmpty()) continue

                val bylineRuns = panelVideo.optJSONObject("longBylineText")?.optJSONArray("runs")
                    ?: panelVideo.optJSONObject("shortBylineText")?.optJSONArray("runs")
                val meta = parseMetaRuns(bylineRuns)
                val lengthText = joinRuns(panelVideo.optJSONObject("lengthText")?.optJSONArray("runs"))
                val durationSec = parseDurationToSeconds(lengthText).takeIf { it > 0 } ?: meta.durationSec
                val thumbUrl = extractBestThumbnail(
                    panelVideo.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                )

                results.add(
                    buildYouTubeTrack(
                        videoId = vid,
                        title = title,
                        artist = meta.artist,
                        subtitle = meta.subtitle.ifBlank { "راديو تلقائي • يوتيوب" },
                        album = meta.album,
                        durationSec = durationSec,
                        isLive = meta.isLive,
                        thumbUrl = thumbUrl
                    )
                )
            }
            results
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            emptyList()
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

        // 2. Direct HTTP/HTTPS audio stream URLs
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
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
        val stableId = "url_${(trimmed.hashCode().toLong() and 0xFFFFFFFFL).toString(16)}"

        return AudioTrackItem(
            id = stableId,
            titleAr = displayTitle,
            artistAr = host,
            subtitleAr = if (isLive) "بث صوتي مباشر" else "رابط صوتي مباشر",
            category = if (isLive) AudioTrackCategory.LIVE_RADIO else AudioTrackCategory.ONLINE_SEARCH,
            streamUrl = trimmed,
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
    // Internal Helpers (HTTP, JSON parsing, metadata normalization)
    // -----------------------------------------------------------------------------------------

    private fun buildWebRemixContext(): JSONObject = JSONObject().apply {
        put("client", JSONObject().apply {
            put("clientName", "WEB_REMIX")
            put("clientVersion", WEB_REMIX_VERSION)
            put("hl", "ar")
            put("gl", "IQ")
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

    private fun webRemixHeaders(): Map<String, String> = mapOf(
        "User-Agent" to WEB_REMIX_UA,
        "Origin" to "https://music.youtube.com",
        "Referer" to "https://music.youtube.com/",
        "X-YouTube-Client-Name" to "67",
        "X-YouTube-Client-Version" to WEB_REMIX_VERSION,
        "Accept-Language" to "ar-IQ,ar;q=0.9,en;q=0.8"
    )

    private fun webHeaders(): Map<String, String> = mapOf(
        "User-Agent" to WEB_UA,
        "Origin" to "https://www.youtube.com",
        "Referer" to "https://www.youtube.com/",
        "X-YouTube-Client-Name" to "1",
        "X-YouTube-Client-Version" to WEB_VERSION,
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
                val text = run.optString("text").trim()
                if (text.isEmpty() || text == "•" || text == "·" || text == "-") continue

                val pageType = run.optJSONObject("navigationEndpoint")
                    ?.optJSONObject("browseEndpoint")
                    ?.optJSONObject("browseEndpointContextSupportedConfigs")
                    ?.optJSONObject("browseEndpointContextMusicConfig")
                    ?.optString("pageType")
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
                val style = badges.optJSONObject(i)
                    ?.optJSONObject("metadataBadgeRenderer")
                    ?.optString("style")
                    .orEmpty()
                val label = badges.optJSONObject(i)
                    ?.optJSONObject("metadataBadgeRenderer")
                    ?.optString("label")
                    .orEmpty()
                if (style.contains("LIVE", ignoreCase = true) || isLiveLabel(label)) {
                    return true
                }
            }
        }
        val overlays = videoRenderer.optJSONArray("thumbnailOverlays")
        if (overlays != null) {
            for (i in 0 until overlays.length()) {
                val style = overlays.optJSONObject(i)
                    ?.optJSONObject("thumbnailOverlayTimeStatusRenderer")
                    ?.optString("style")
                    .orEmpty()
                if (style.equals("LIVE", ignoreCase = true)) return true
            }
        }
        return false
    }

    private fun joinRuns(runs: JSONArray?): String {
        if (runs == null || runs.length() == 0) return ""
        val sb = StringBuilder()
        for (i in 0 until runs.length()) {
            sb.append(runs.optJSONObject(i)?.optString("text").orEmpty())
        }
        return sb.toString()
    }

    private fun extractBestThumbnail(thumbnails: JSONArray?): String? {
        if (thumbnails == null || thumbnails.length() == 0) return null
        var bestUrl: String? = null
        var bestWidth = -1
        for (i in 0 until thumbnails.length()) {
            val obj = thumbnails.optJSONObject(i) ?: continue
            val url = obj.optString("url").trim()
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

        var bestTrack = tracks.first()
        var bestScore = Int.MIN_VALUE
        for ((index, track) in tracks.withIndex()) {
            val normTitle = OfflineQuranStore.normalizeArabicForSearch(track.titleAr).lowercase(Locale.ROOT)
            val normArtist = OfflineQuranStore.normalizeArabicForSearch(track.artistAr).lowercase(Locale.ROOT)
            var score = (tracks.size - index).coerceAtLeast(0)
            if (normTitle == normQuery) score += 100
            else if (normTitle.startsWith(normQuery)) score += 60
            else if (normTitle.contains(normQuery)) score += 35
            if (normArtist.contains(normQuery)) score += 20
            if (score > bestScore) {
                bestScore = score
                bestTrack = track
            }
        }
        return bestTrack
    }
}
