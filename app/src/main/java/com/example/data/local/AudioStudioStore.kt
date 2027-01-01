package com.example.data.local

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.domain.AudioBookmark
import com.example.domain.AudioEqPreset
import com.example.domain.AudioPlayerSkin
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.domain.ListeningHistoryEntry
import com.example.domain.MochyBackgroundStyle
import com.example.domain.MochyBottomBarStyle
import com.example.domain.MochyCoverStyle
import com.example.domain.MochyPlaylist
import com.example.domain.MochyReverbPreset
import com.example.domain.MochySeekBarStyle
import com.example.domain.MochySpatialMode
import com.example.domain.MochyTransportLayout
import com.example.domain.TrackPlaybackTuning
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

private val Context.audioStudioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "raqeem_audio_studio",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/**
 * Corruption-resilient DataStore + pure `org.json` persistence for Raqeem's Mochy-powered Audio Studio:
 * - Preserves full compatibility with existing skin/EQ/favorites/local-track/listening keys
 * - Transparently reads legacy TSV (`studio_local_tracks_v1`) with single-pass unescaping and writes JSON (`v2`)
 * - Persists DSP/FX, pitch/speed, Mochy visual customization, search history, 40-item listening history,
 *   custom playlists, saved online YouTube tracks, 14-day daily listening minutes, and per-track tuning
 * - Memoizes every JSON field by raw string so periodic listening-time commits avoid redundant parsing
 */
class AudioStudioStore(context: Context) {
    private val appContext = context.applicationContext

    // Memoized raw -> parsed caches so periodic listening ticks never re-parse unchanged JSON
    @Volatile
    private var cachedLocalTracks: Pair<String?, List<AudioTrackItem>>? = null

    @Volatile
    private var cachedCustomBands: Pair<String?, List<Float>>? = null

    @Volatile
    private var cachedSearchHistory: Pair<String?, List<String>>? = null

    @Volatile
    private var cachedRecentTracks: Pair<String?, List<ListeningHistoryEntry>>? = null

    @Volatile
    private var cachedPlaylists: Pair<String?, List<MochyPlaylist>>? = null

    @Volatile
    private var cachedSavedOnlineTracks: Pair<String?, List<AudioTrackItem>>? = null

    @Volatile
    private var cachedDailyMinutes: Pair<String?, Map<String, Int>>? = null

    @Volatile
    private var cachedTrackTunings: Pair<String?, Map<String, TrackPlaybackTuning>>? = null

    @Volatile
    private var cachedAudioBookmarks: Pair<String?, List<AudioBookmark>>? = null

    @Volatile
    private var cachedResumePositions: Pair<String?, Map<String, Long>>? = null

    private object Keys {
        // Legacy keys (preserved identically for existing users)
        val SKIN = stringPreferencesKey("studio_skin")
        val EQ_PRESET = stringPreferencesKey("studio_eq_preset")
        val BASS_STRENGTH = intPreferencesKey("studio_bass_strength")
        val REVERB_ENABLED = booleanPreferencesKey("studio_reverb_enabled")
        val FAVORITES = stringSetPreferencesKey("studio_favorites")
        val LOCAL_TRACKS_V1 = stringPreferencesKey("studio_local_tracks_v1")
        val TOTAL_LISTEN_SEC = longPreferencesKey("studio_total_listen_sec")

        // Expanded Mochy Audio Studio persistence keys
        val LOCAL_TRACKS_JSON = stringPreferencesKey("studio_local_tracks_v2_json")
        val CUSTOM_BANDS_JSON = stringPreferencesKey("studio_custom_bands_v1")
        val PREAMP_DB = floatPreferencesKey("studio_preamp_db")
        val AUTO_PREAMP = booleanPreferencesKey("studio_auto_preamp")
        val REVERB_PRESET = stringPreferencesKey("studio_reverb_preset")
        val LOUDNESS_ENABLED = booleanPreferencesKey("studio_loudness_enabled")
        val LOUDNESS_BOOST_DB = floatPreferencesKey("studio_loudness_boost_db")
        val LOUDNESS_COMPRESSION = floatPreferencesKey("studio_loudness_compression")
        val SPATIAL_ENABLED = booleanPreferencesKey("studio_spatial_enabled")
        val SPATIAL_MODE = stringPreferencesKey("studio_spatial_mode")
        val EIGHT_D_ENABLED = booleanPreferencesKey("studio_eight_d_enabled")
        val MONO_AUDIO = booleanPreferencesKey("studio_mono_audio")
        val SKIP_SILENCE = booleanPreferencesKey("studio_skip_silence")
        val NORMALIZE_AUDIO = booleanPreferencesKey("studio_normalize_audio")
        val PRESERVE_PITCH = booleanPreferencesKey("studio_preserve_pitch")
        val PITCH_SEMITONES = floatPreferencesKey("studio_pitch_semitones")
        val COVER_STYLE = stringPreferencesKey("studio_cover_style")
        val BACKGROUND_STYLE = stringPreferencesKey("studio_background_style")
        val SEEK_BAR_STYLE = stringPreferencesKey("studio_seek_bar_style")
        val TRANSPORT_LAYOUT = stringPreferencesKey("studio_transport_layout")
        val BOTTOM_BAR_STYLE = stringPreferencesKey("studio_bottom_bar_style")
        val SEARCH_HISTORY_JSON = stringPreferencesKey("studio_search_history_v1")
        val RECENT_TRACKS_JSON = stringPreferencesKey("studio_recent_tracks_v1")
        val CUSTOM_PLAYLISTS_JSON = stringPreferencesKey("studio_custom_playlists_v1")
        val SAVED_ONLINE_TRACKS_JSON = stringPreferencesKey("studio_saved_online_tracks_v1")
        val TOTAL_PLAY_COUNT = intPreferencesKey("studio_total_play_count")
        val DAILY_LISTEN_SEC_JSON = stringPreferencesKey("studio_daily_listen_sec_v1")
        val TRACK_TUNINGS_JSON = stringPreferencesKey("studio_track_tunings_v1")
        val AUDIO_BOOKMARKS_JSON = stringPreferencesKey("studio_audio_bookmarks_v1")
        val CROSSFADE_SECONDS = intPreferencesKey("studio_crossfade_seconds")
        val TRACK_RESUME_POSITIONS_JSON = stringPreferencesKey("studio_track_resume_positions_v1")
    }

    val preferencesFlow: Flow<AudioStudioPreferences> = appContext.audioStudioDataStore.data.map { prefs ->
        val localRawV2 = prefs[Keys.LOCAL_TRACKS_JSON]
        val localRawKey = localRawV2 ?: prefs[Keys.LOCAL_TRACKS_V1]
        val localTracks = decodeLocalTracksCached(localRawKey, isJson = localRawV2 != null)

        val reverbEnabled = prefs[Keys.REVERB_ENABLED] ?: false
        val reverbPreset = prefs[Keys.REVERB_PRESET]?.let { MochyReverbPreset.fromId(it) }
            ?: if (reverbEnabled) MochyReverbPreset.SANCTUARY_HALL else MochyReverbPreset.OFF

        AudioStudioPreferences(
            playerSkin = AudioPlayerSkin.fromId(prefs[Keys.SKIN] ?: AudioPlayerSkin.VINYL.id),
            eqPreset = AudioEqPreset.fromId(prefs[Keys.EQ_PRESET] ?: AudioEqPreset.QURAN_CLARITY.id),
            bassStrength = (prefs[Keys.BASS_STRENGTH] ?: 120).coerceIn(0, 1000),
            reverbEnabled = reverbEnabled,
            favoriteTrackIds = prefs[Keys.FAVORITES] ?: emptySet(),
            localTracks = localTracks,
            totalListeningSeconds = (prefs[Keys.TOTAL_LISTEN_SEC] ?: 0L).coerceAtLeast(0L),
            customBandGainsDb = decodeCustomBandsCached(prefs[Keys.CUSTOM_BANDS_JSON]),
            preampDb = (prefs[Keys.PREAMP_DB] ?: 0f).coerceIn(-12f, 12f),
            autoPreamp = prefs[Keys.AUTO_PREAMP] ?: true,
            reverbPreset = reverbPreset,
            loudnessEnabled = prefs[Keys.LOUDNESS_ENABLED] ?: false,
            loudnessBoostDb = (prefs[Keys.LOUDNESS_BOOST_DB] ?: 3.5f).coerceIn(0f, 12f),
            loudnessCompression = (prefs[Keys.LOUDNESS_COMPRESSION] ?: 0.30f).coerceIn(0f, 1f),
            spatialEnabled = prefs[Keys.SPATIAL_ENABLED] ?: false,
            spatialMode = MochySpatialMode.fromId(prefs[Keys.SPATIAL_MODE] ?: MochySpatialMode.CROSSFEED.id),
            eightDEnabled = prefs[Keys.EIGHT_D_ENABLED] ?: false,
            monoAudio = prefs[Keys.MONO_AUDIO] ?: false,
            skipSilence = prefs[Keys.SKIP_SILENCE] ?: false,
            normalizeAudio = prefs[Keys.NORMALIZE_AUDIO] ?: true,
            preservePitch = prefs[Keys.PRESERVE_PITCH] ?: true,
            pitchSemitones = (prefs[Keys.PITCH_SEMITONES] ?: 0f).coerceIn(-12f, 12f),
            coverStyle = MochyCoverStyle.fromId(prefs[Keys.COVER_STYLE] ?: MochyCoverStyle.SQUARED.id),
            backgroundStyle = MochyBackgroundStyle.fromId(prefs[Keys.BACKGROUND_STYLE] ?: MochyBackgroundStyle.AMBIENT.id),
            seekBarStyle = MochySeekBarStyle.fromId(prefs[Keys.SEEK_BAR_STYLE] ?: MochySeekBarStyle.WAVY_ROUND.id),
            transportLayout = MochyTransportLayout.fromId(prefs[Keys.TRANSPORT_LAYOUT] ?: MochyTransportLayout.TEN_SECONDS.id),
            bottomBarStyle = MochyBottomBarStyle.fromId(prefs[Keys.BOTTOM_BAR_STYLE] ?: MochyBottomBarStyle.CARD_STACK.id),
            searchHistory = decodeSearchHistoryCached(prefs[Keys.SEARCH_HISTORY_JSON]),
            recentTracks = decodeRecentTracksCached(prefs[Keys.RECENT_TRACKS_JSON]),
            customPlaylists = decodePlaylistsCached(prefs[Keys.CUSTOM_PLAYLISTS_JSON]),
            savedOnlineTracks = decodeSavedOnlineCached(prefs[Keys.SAVED_ONLINE_TRACKS_JSON]),
            totalPlayCount = (prefs[Keys.TOTAL_PLAY_COUNT] ?: 0).coerceAtLeast(0),
            dailyListenMinutes = decodeDailyMinutesCached(prefs[Keys.DAILY_LISTEN_SEC_JSON]),
            trackTunings = decodeTrackTuningsCached(prefs[Keys.TRACK_TUNINGS_JSON]),
            audioBookmarks = decodeAudioBookmarksCached(prefs[Keys.AUDIO_BOOKMARKS_JSON]),
            crossfadeSeconds = (prefs[Keys.CROSSFADE_SECONDS] ?: 0).coerceIn(0, 6),
            trackResumePositionsMs = decodeResumePositionsCached(prefs[Keys.TRACK_RESUME_POSITIONS_JSON])
        )
    }.distinctUntilChanged()

    // -----------------------------------------------------------------------------------------
    // Preserved Legacy Public API (100% compatible signatures)
    // -----------------------------------------------------------------------------------------

    suspend fun setPlayerSkin(skin: AudioPlayerSkin) {
        appContext.audioStudioDataStore.edit {
            it[Keys.SKIN] = skin.id
            it[Keys.COVER_STYLE] = MochyCoverStyle.fromLegacySkin(skin).id
        }
    }

    suspend fun setEqSettings(preset: AudioEqPreset, bassStrength: Int, reverbEnabled: Boolean) {
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.EQ_PRESET] = preset.id
            prefs[Keys.BASS_STRENGTH] = bassStrength.coerceIn(0, 1000)
            prefs[Keys.REVERB_ENABLED] = reverbEnabled
            if (!reverbEnabled) {
                prefs[Keys.REVERB_PRESET] = MochyReverbPreset.OFF.id
            } else {
                val currentPreset = prefs[Keys.REVERB_PRESET]?.let { MochyReverbPreset.fromId(it) }
                if (currentPreset == null || currentPreset == MochyReverbPreset.OFF) {
                    val chosen = preset.defaultReverbPreset.takeIf { it != MochyReverbPreset.OFF }
                        ?: MochyReverbPreset.SANCTUARY_HALL
                    prefs[Keys.REVERB_PRESET] = chosen.id
                }
            }
        }
    }

    suspend fun toggleFavorite(trackId: String) {
        appContext.audioStudioDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: emptySet()).toMutableSet()
            val added = if (current.contains(trackId)) {
                current.remove(trackId)
                false
            } else {
                current.add(trackId)
                true
            }
            prefs[Keys.FAVORITES] = current

            // Keep online track metadata alive whenever a recently played YouTube track is favorited
            if (added) {
                val recentMatch = decodeRecentTracks(prefs[Keys.RECENT_TRACKS_JSON])
                    .firstOrNull { it.track.id == trackId }
                    ?.track
                if (recentMatch != null && (recentMatch.isOnlineYouTube || recentMatch.category == AudioTrackCategory.ONLINE_SEARCH)) {
                    val saved = decodeTracksJson(prefs[Keys.SAVED_ONLINE_TRACKS_JSON]).toMutableList()
                    upsertTrackInList(saved, recentMatch, MAX_SAVED_ONLINE_TRACKS)
                    prefs[Keys.SAVED_ONLINE_TRACKS_JSON] = encodeTracksJson(saved)
                }
            }
        }
    }

    suspend fun addLocalTracks(newTracks: List<AudioTrackItem>) {
        if (newTracks.isEmpty()) return
        appContext.audioStudioDataStore.edit { prefs ->
            val existing = readLocalTracksMutable(prefs)
            val existingUrls = existing.map { it.streamUrl }.toMutableSet()
            newTracks.forEach { track ->
                if (existingUrls.add(track.streamUrl)) {
                    existing.add(0, track)
                }
            }
            prefs[Keys.LOCAL_TRACKS_JSON] = encodeTracksJson(existing.take(MAX_LOCAL_TRACKS))
        }
    }

    suspend fun removeLocalTrack(trackId: String) {
        appContext.audioStudioDataStore.edit { prefs ->
            val remaining = readLocalTracksMutable(prefs).filterNot { it.id == trackId }
            prefs[Keys.LOCAL_TRACKS_JSON] = encodeTracksJson(remaining)
        }
    }

    suspend fun restoreFavoriteTrackIds(ids: Set<String>) {
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.FAVORITES] = ids
        }
    }

    suspend fun restoreCustomPlaylistsJson(rawArrayJson: String): Int {
        val decoded = decodePlaylists(rawArrayJson)
            .take(MAX_PLAYLISTS)
            .map { pl ->
                val safeTracks = pl.tracks.mapNotNull { track ->
                    val trimmedUrl = track.streamUrl.trim()
                    val isSafe = when {
                        trimmedUrl.startsWith("http://", ignoreCase = true) ||
                            trimmedUrl.startsWith("https://", ignoreCase = true) -> {
                            com.example.service.RaqeemSecurityGuard.validateSafeRemoteUrl(
                                rawUrl = trimmedUrl,
                                allowHttpUpgrade = true
                            ) != null
                        }
                        trimmedUrl.startsWith("content://", ignoreCase = true) -> true
                        trimmedUrl.startsWith("file://", ignoreCase = true) -> {
                            com.example.service.RaqeemSecurityGuard.resolveConfinedAppFile(
                                appContext,
                                trimmedUrl
                            ) != null
                        }
                        else -> false
                    }
                    if (!isSafe) {
                        null
                    } else {
                        val safeArt = track.artworkUrl?.let { art ->
                            com.example.service.RaqeemSecurityGuard.validateSafeRemoteUrl(
                                rawUrl = art,
                                allowHttpUpgrade = true
                            )
                        }
                        val safeFallback = track.fallbackStreamUrl?.let { fb ->
                            com.example.service.RaqeemSecurityGuard.validateSafeRemoteUrl(
                                rawUrl = fb,
                                allowHttpUpgrade = true
                            )
                        }
                        track.copy(
                            titleAr = track.titleAr.take(160),
                            artistAr = track.artistAr.take(120),
                            subtitleAr = track.subtitleAr.take(160),
                            artworkUrl = safeArt,
                            fallbackStreamUrl = safeFallback
                        )
                    }
                }
                pl.copy(
                    id = pl.id.take(80),
                    nameAr = pl.nameAr.take(120),
                    descriptionAr = pl.descriptionAr.take(240),
                    trackIds = pl.trackIds.take(200),
                    tracks = safeTracks.take(200)
                )
            }
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(decoded)
        }
        return decoded.size
    }

    suspend fun addListeningSeconds(deltaSeconds: Long) {
        if (deltaSeconds <= 0L) return
        val todayKey = todayDateKey()
        appContext.audioStudioDataStore.edit { prefs ->
            val prev = prefs[Keys.TOTAL_LISTEN_SEC] ?: 0L
            prefs[Keys.TOTAL_LISTEN_SEC] = prev + deltaSeconds

            val dailyMap = decodeDailySecondsMap(prefs[Keys.DAILY_LISTEN_SEC_JSON]).toMutableMap()
            dailyMap[todayKey] = (dailyMap[todayKey] ?: 0L) + deltaSeconds
            val pruned = dailyMap.entries
                .sortedByDescending { it.key }
                .take(MAX_DAILY_HISTORY_DAYS)
                .associate { it.key to it.value }
            prefs[Keys.DAILY_LISTEN_SEC_JSON] = encodeDailySecondsMap(pruned)
        }
    }

    // -----------------------------------------------------------------------------------------
    // Expanded Mochy Audio Studio API
    // -----------------------------------------------------------------------------------------

    suspend fun setEqFullSettings(
        preset: AudioEqPreset,
        customBandsDb: List<Float>,
        bassStrength: Int,
        reverbEnabled: Boolean,
        reverbPreset: MochyReverbPreset,
        preampDb: Float,
        autoPreamp: Boolean
    ) {
        val normalizedBands = normalizeFiveBands(customBandsDb)
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.EQ_PRESET] = preset.id
            prefs[Keys.CUSTOM_BANDS_JSON] = encodeFloatListJson(normalizedBands)
            prefs[Keys.BASS_STRENGTH] = bassStrength.coerceIn(0, 1000)
            prefs[Keys.REVERB_ENABLED] = reverbEnabled
            prefs[Keys.REVERB_PRESET] = reverbPreset.id
            prefs[Keys.PREAMP_DB] = preampDb.coerceIn(-12f, 12f)
            prefs[Keys.AUTO_PREAMP] = autoPreamp
        }
    }

    suspend fun setAudioFxSettings(
        loudnessEnabled: Boolean,
        loudnessBoostDb: Float,
        loudnessCompression: Float,
        spatialEnabled: Boolean,
        spatialMode: MochySpatialMode,
        eightDEnabled: Boolean,
        monoAudio: Boolean,
        skipSilence: Boolean,
        normalizeAudio: Boolean
    ) {
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.LOUDNESS_ENABLED] = loudnessEnabled
            prefs[Keys.LOUDNESS_BOOST_DB] = loudnessBoostDb.coerceIn(0f, 12f)
            prefs[Keys.LOUDNESS_COMPRESSION] = loudnessCompression.coerceIn(0f, 1f)
            prefs[Keys.SPATIAL_ENABLED] = spatialEnabled
            prefs[Keys.SPATIAL_MODE] = spatialMode.id
            prefs[Keys.EIGHT_D_ENABLED] = eightDEnabled
            prefs[Keys.MONO_AUDIO] = monoAudio
            prefs[Keys.SKIP_SILENCE] = skipSilence
            prefs[Keys.NORMALIZE_AUDIO] = normalizeAudio
        }
    }

    suspend fun setPitchSettings(preservePitch: Boolean, pitchSemitones: Float) {
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.PRESERVE_PITCH] = preservePitch
            prefs[Keys.PITCH_SEMITONES] = pitchSemitones.coerceIn(-12f, 12f)
        }
    }

    suspend fun setPlayerAppearance(
        coverStyle: MochyCoverStyle? = null,
        backgroundStyle: MochyBackgroundStyle? = null,
        seekBarStyle: MochySeekBarStyle? = null,
        transportLayout: MochyTransportLayout? = null,
        bottomBarStyle: MochyBottomBarStyle? = null
    ) {
        appContext.audioStudioDataStore.edit { prefs ->
            if (coverStyle != null) {
                prefs[Keys.COVER_STYLE] = coverStyle.id
                prefs[Keys.SKIN] = coverStyle.toLegacySkin().id
            }
            if (backgroundStyle != null) prefs[Keys.BACKGROUND_STYLE] = backgroundStyle.id
            if (seekBarStyle != null) prefs[Keys.SEEK_BAR_STYLE] = seekBarStyle.id
            if (transportLayout != null) prefs[Keys.TRANSPORT_LAYOUT] = transportLayout.id
            if (bottomBarStyle != null) prefs[Keys.BOTTOM_BAR_STYLE] = bottomBarStyle.id
        }
    }

    suspend fun addSearchQuery(query: String) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        appContext.audioStudioDataStore.edit { prefs ->
            val list = decodeStringListJson(prefs[Keys.SEARCH_HISTORY_JSON]).toMutableList()
            list.removeAll { it.equals(cleaned, ignoreCase = true) }
            list.add(0, cleaned)
            prefs[Keys.SEARCH_HISTORY_JSON] = encodeStringListJson(list.take(MAX_SEARCH_HISTORY))
        }
    }

    suspend fun removeSearchQuery(query: String) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        appContext.audioStudioDataStore.edit { prefs ->
            val list = decodeStringListJson(prefs[Keys.SEARCH_HISTORY_JSON])
                .filterNot { it.equals(cleaned, ignoreCase = true) }
            prefs[Keys.SEARCH_HISTORY_JSON] = encodeStringListJson(list)
        }
    }

    suspend fun clearSearchHistory() {
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.SEARCH_HISTORY_JSON] = "[]"
        }
    }

    suspend fun recordTrackPlayed(track: AudioTrackItem) {
        val now = System.currentTimeMillis()
        appContext.audioStudioDataStore.edit { prefs ->
            val recent = decodeRecentTracks(prefs[Keys.RECENT_TRACKS_JSON]).toMutableList()
            val existingIdx = recent.indexOfFirst { it.track.id == track.id }
            val nextCount = if (existingIdx >= 0) recent[existingIdx].playCount + 1 else 1
            val mergedTrack = if (existingIdx >= 0) {
                val prev = recent[existingIdx].track
                track.copy(
                    artworkUrl = track.artworkUrl ?: prev.artworkUrl,
                    albumAr = track.albumAr ?: prev.albumAr,
                    codecBadge = track.codecBadge ?: prev.codecBadge,
                    durationHintSec = if (track.durationHintSec > 0) track.durationHintSec else prev.durationHintSec
                )
            } else {
                track
            }
            if (existingIdx >= 0) recent.removeAt(existingIdx)
            recent.add(0, ListeningHistoryEntry(track = mergedTrack, playedAtMs = now, playCount = nextCount))
            prefs[Keys.RECENT_TRACKS_JSON] = encodeRecentTracks(recent.take(MAX_RECENT_TRACKS))

            val totalPlays = (prefs[Keys.TOTAL_PLAY_COUNT] ?: 0) + 1
            prefs[Keys.TOTAL_PLAY_COUNT] = totalPlays

            // Preserve metadata for online tracks that are favorited or belong to a playlist
            if (mergedTrack.isOnlineYouTube || mergedTrack.category == AudioTrackCategory.ONLINE_SEARCH) {
                val favorites = prefs[Keys.FAVORITES] ?: emptySet()
                val inFavorites = mergedTrack.id in favorites
                val inPlaylist = !inFavorites && decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON]).any { pl ->
                    mergedTrack.id in pl.trackIds
                }
                if (inFavorites || inPlaylist) {
                    val saved = decodeTracksJson(prefs[Keys.SAVED_ONLINE_TRACKS_JSON]).toMutableList()
                    upsertTrackInList(saved, mergedTrack, MAX_SAVED_ONLINE_TRACKS)
                    prefs[Keys.SAVED_ONLINE_TRACKS_JSON] = encodeTracksJson(saved)
                }
            }
        }
    }

    suspend fun clearListeningHistory() {
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.RECENT_TRACKS_JSON] = "[]"
        }
    }

    suspend fun saveOnlineTrack(track: AudioTrackItem) {
        appContext.audioStudioDataStore.edit { prefs ->
            val saved = decodeTracksJson(prefs[Keys.SAVED_ONLINE_TRACKS_JSON]).toMutableList()
            upsertTrackInList(saved, track, MAX_SAVED_ONLINE_TRACKS)
            prefs[Keys.SAVED_ONLINE_TRACKS_JSON] = encodeTracksJson(saved)
        }
    }

    suspend fun createPlaylist(nameAr: String, descriptionAr: String = ""): MochyPlaylist =
        createPlaylistWithTracks(nameAr, descriptionAr, emptyList())

    suspend fun createPlaylistWithTracks(
        nameAr: String,
        descriptionAr: String = "",
        initialTracks: List<AudioTrackItem> = emptyList()
    ): MochyPlaylist {
        val cleanName = nameAr.trim().ifBlank { "قائمة جديدة" }
        val cleanDesc = descriptionAr.trim()
        val distinctTracks = initialTracks.distinctBy { it.id }
        val created = MochyPlaylist(
            id = "pl_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}",
            nameAr = cleanName,
            descriptionAr = cleanDesc,
            trackIds = distinctTracks.map { it.id },
            tracks = distinctTracks,
            createdAtMs = System.currentTimeMillis()
        )
        appContext.audioStudioDataStore.edit { prefs ->
            val playlists = decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON]).toMutableList()
            playlists.add(0, created)
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(playlists.take(MAX_PLAYLISTS))

            val onlineTracks = distinctTracks.filter {
                it.isOnlineYouTube || it.category == AudioTrackCategory.ONLINE_SEARCH
            }
            if (onlineTracks.isNotEmpty()) {
                val saved = decodeTracksJson(prefs[Keys.SAVED_ONLINE_TRACKS_JSON]).toMutableList()
                onlineTracks.forEach { upsertTrackInList(saved, it, MAX_SAVED_ONLINE_TRACKS) }
                prefs[Keys.SAVED_ONLINE_TRACKS_JSON] = encodeTracksJson(saved)
            }
        }
        return created
    }

    suspend fun renamePlaylist(playlistId: String, newNameAr: String) {
        val cleanName = newNameAr.trim()
        if (cleanName.isEmpty()) return
        appContext.audioStudioDataStore.edit { prefs ->
            val playlists = decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON]).map { pl ->
                if (pl.id == playlistId) pl.copy(nameAr = cleanName) else pl
            }
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(playlists)
        }
    }

    suspend fun deletePlaylist(playlistId: String) {
        appContext.audioStudioDataStore.edit { prefs ->
            val playlists = decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON])
                .filterNot { it.id == playlistId }
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(playlists)
        }
    }

    suspend fun addTrackToPlaylist(playlistId: String, track: AudioTrackItem) {
        appContext.audioStudioDataStore.edit { prefs ->
            val playlists = decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON]).map { pl ->
                if (pl.id != playlistId) {
                    pl
                } else {
                    val nextIds = if (track.id in pl.trackIds) pl.trackIds else pl.trackIds + track.id
                    val nextTracks = if (pl.tracks.any { it.id == track.id }) {
                        pl.tracks.map { if (it.id == track.id) track else it }
                    } else {
                        pl.tracks + track
                    }
                    pl.copy(trackIds = nextIds, tracks = nextTracks)
                }
            }
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(playlists)

            if (track.isOnlineYouTube || track.category == AudioTrackCategory.ONLINE_SEARCH) {
                val saved = decodeTracksJson(prefs[Keys.SAVED_ONLINE_TRACKS_JSON]).toMutableList()
                upsertTrackInList(saved, track, MAX_SAVED_ONLINE_TRACKS)
                prefs[Keys.SAVED_ONLINE_TRACKS_JSON] = encodeTracksJson(saved)
            }
        }
    }

    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        appContext.audioStudioDataStore.edit { prefs ->
            val playlists = decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON]).map { pl ->
                if (pl.id != playlistId) {
                    pl
                } else {
                    pl.copy(
                        trackIds = pl.trackIds.filterNot { it == trackId },
                        tracks = pl.tracks.filterNot { it.id == trackId }
                    )
                }
            }
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(playlists)
        }
    }

    suspend fun updatePlaylistDetails(playlistId: String, nameAr: String, descriptionAr: String) {
        val cleanName = nameAr.trim()
        if (cleanName.isEmpty()) return
        val cleanDesc = descriptionAr.trim()
        appContext.audioStudioDataStore.edit { prefs ->
            val playlists = decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON]).map { pl ->
                if (pl.id == playlistId) pl.copy(nameAr = cleanName, descriptionAr = cleanDesc) else pl
            }
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(playlists)
        }
    }

    suspend fun duplicatePlaylist(playlistId: String): MochyPlaylist? {
        var duplicated: MochyPlaylist? = null
        appContext.audioStudioDataStore.edit { prefs ->
            val playlists = decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON]).toMutableList()
            val source = playlists.firstOrNull { it.id == playlistId } ?: return@edit
            val copy = source.copy(
                id = "pl_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}",
                nameAr = "${source.nameAr} (نسخة)",
                createdAtMs = System.currentTimeMillis()
            )
            duplicated = copy
            playlists.add(0, copy)
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(playlists.take(MAX_PLAYLISTS))
        }
        return duplicated
    }

    suspend fun moveTrackInPlaylist(playlistId: String, fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex || fromIndex < 0 || toIndex < 0) return
        appContext.audioStudioDataStore.edit { prefs ->
            val playlists = decodePlaylists(prefs[Keys.CUSTOM_PLAYLISTS_JSON]).map { pl ->
                if (pl.id != playlistId) {
                    pl
                } else {
                    val ids = pl.trackIds.toMutableList()
                    val tracks = pl.tracks.toMutableList()
                    if (fromIndex in ids.indices && toIndex in ids.indices) {
                        val movedId = ids.removeAt(fromIndex)
                        ids.add(toIndex, movedId)
                    }
                    if (fromIndex in tracks.indices && toIndex in tracks.indices) {
                        val movedTrack = tracks.removeAt(fromIndex)
                        tracks.add(toIndex, movedTrack)
                    }
                    pl.copy(trackIds = ids, tracks = tracks)
                }
            }
            prefs[Keys.CUSTOM_PLAYLISTS_JSON] = encodePlaylists(playlists)
        }
    }

    suspend fun addAudioBookmark(
        trackId: String,
        trackTitleAr: String,
        positionMs: Long,
        noteAr: String
    ) {
        if (trackId.isBlank()) return
        val bookmark = AudioBookmark(
            id = "bm_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}",
            trackId = trackId,
            trackTitleAr = trackTitleAr.trim().ifBlank { "مقطع صوتي" },
            positionMs = positionMs.coerceAtLeast(0L),
            noteAr = noteAr.trim(),
            createdAtMs = System.currentTimeMillis()
        )
        appContext.audioStudioDataStore.edit { prefs ->
            val list = decodeAudioBookmarks(prefs[Keys.AUDIO_BOOKMARKS_JSON]).toMutableList()
            list.add(0, bookmark)
            prefs[Keys.AUDIO_BOOKMARKS_JSON] = encodeAudioBookmarks(list.take(MAX_AUDIO_BOOKMARKS))
        }
    }

    suspend fun deleteAudioBookmark(bookmarkId: String) {
        appContext.audioStudioDataStore.edit { prefs ->
            val list = decodeAudioBookmarks(prefs[Keys.AUDIO_BOOKMARKS_JSON])
                .filterNot { it.id == bookmarkId }
            prefs[Keys.AUDIO_BOOKMARKS_JSON] = encodeAudioBookmarks(list)
        }
    }

    suspend fun setCrossfadeSeconds(seconds: Int) {
        val safe = seconds.coerceIn(0, 6)
        appContext.audioStudioDataStore.edit { prefs ->
            prefs[Keys.CROSSFADE_SECONDS] = safe
        }
    }

    suspend fun saveTrackResumePosition(trackId: String, positionMs: Long, durationMs: Long) {
        if (trackId.isBlank()) return
        appContext.audioStudioDataStore.edit { prefs ->
            val map = decodeResumePositions(prefs[Keys.TRACK_RESUME_POSITIONS_JSON]).toMutableMap()
            val nearStart = positionMs < 5_000L
            val nearEnd = durationMs > 0L && (durationMs - positionMs) < 10_000L
            if (nearStart || nearEnd) {
                map.remove(trackId)
            } else {
                map.remove(trackId)
                map[trackId] = positionMs
                while (map.size > MAX_RESUME_POSITIONS) {
                    val oldestKey = map.keys.firstOrNull() ?: break
                    map.remove(oldestKey)
                }
            }
            prefs[Keys.TRACK_RESUME_POSITIONS_JSON] = encodeResumePositions(map)
        }
    }

    suspend fun clearTrackResumePosition(trackId: String) {
        if (trackId.isBlank()) return
        appContext.audioStudioDataStore.edit { prefs ->
            val map = decodeResumePositions(prefs[Keys.TRACK_RESUME_POSITIONS_JSON]).toMutableMap()
            if (map.remove(trackId) != null) {
                prefs[Keys.TRACK_RESUME_POSITIONS_JSON] = encodeResumePositions(map)
            }
        }
    }

    suspend fun setTrackTuning(trackId: String, tuning: TrackPlaybackTuning?) {
        if (trackId.isBlank()) return
        appContext.audioStudioDataStore.edit { prefs ->
            val map = decodeTrackTunings(prefs[Keys.TRACK_TUNINGS_JSON]).toMutableMap()
            if (tuning == null) {
                map.remove(trackId)
            } else {
                map[trackId] = TrackPlaybackTuning(
                    speed = tuning.speed.coerceIn(0.5f, 2.5f),
                    pitchSemitones = tuning.pitchSemitones.coerceIn(-12f, 12f),
                    preservePitch = tuning.preservePitch
                )
                if (map.size > MAX_TRACK_TUNINGS) {
                    val firstKey = map.keys.firstOrNull()
                    if (firstKey != null && firstKey != trackId) map.remove(firstKey)
                }
            }
            prefs[Keys.TRACK_TUNINGS_JSON] = encodeTrackTunings(map)
        }
    }

    // -----------------------------------------------------------------------------------------
    // Memoized Decode Helpers
    // -----------------------------------------------------------------------------------------

    private fun decodeLocalTracksCached(raw: String?, isJson: Boolean): List<AudioTrackItem> {
        val cacheKey = if (isJson) "j:$raw" else "t:$raw"
        val prev = cachedLocalTracks
        if (prev != null && prev.first == cacheKey) return prev.second
        val parsed = if (isJson) decodeTracksJson(raw) else decodeLegacyTsvLocalTracks(raw)
        cachedLocalTracks = cacheKey to parsed
        return parsed
    }

    private fun decodeCustomBandsCached(raw: String?): List<Float> {
        val prev = cachedCustomBands
        if (prev != null && prev.first == raw) return prev.second
        val parsed = normalizeFiveBands(decodeFloatListJson(raw))
        cachedCustomBands = raw to parsed
        return parsed
    }

    private fun decodeSearchHistoryCached(raw: String?): List<String> {
        val prev = cachedSearchHistory
        if (prev != null && prev.first == raw) return prev.second
        val parsed = decodeStringListJson(raw)
        cachedSearchHistory = raw to parsed
        return parsed
    }

    private fun decodeRecentTracksCached(raw: String?): List<ListeningHistoryEntry> {
        val prev = cachedRecentTracks
        if (prev != null && prev.first == raw) return prev.second
        val parsed = decodeRecentTracks(raw)
        cachedRecentTracks = raw to parsed
        return parsed
    }

    private fun decodePlaylistsCached(raw: String?): List<MochyPlaylist> {
        val prev = cachedPlaylists
        if (prev != null && prev.first == raw) return prev.second
        val parsed = decodePlaylists(raw)
        cachedPlaylists = raw to parsed
        return parsed
    }

    private fun decodeSavedOnlineCached(raw: String?): List<AudioTrackItem> {
        val prev = cachedSavedOnlineTracks
        if (prev != null && prev.first == raw) return prev.second
        val parsed = decodeTracksJson(raw)
        cachedSavedOnlineTracks = raw to parsed
        return parsed
    }

    private fun decodeDailyMinutesCached(raw: String?): Map<String, Int> {
        val prev = cachedDailyMinutes
        if (prev != null && prev.first == raw) return prev.second
        val secMap = decodeDailySecondsMap(raw)
        val minutesMap = LinkedHashMap<String, Int>(secMap.size)
        for ((dateKey, secs) in secMap) {
            minutesMap[dateKey] = (secs / 60L).toInt().coerceAtLeast(0)
        }
        cachedDailyMinutes = raw to minutesMap
        return minutesMap
    }

    private fun decodeTrackTuningsCached(raw: String?): Map<String, TrackPlaybackTuning> {
        val prev = cachedTrackTunings
        if (prev != null && prev.first == raw) return prev.second
        val parsed = decodeTrackTunings(raw)
        cachedTrackTunings = raw to parsed
        return parsed
    }

    private fun decodeAudioBookmarksCached(raw: String?): List<AudioBookmark> {
        val prev = cachedAudioBookmarks
        if (prev != null && prev.first == raw) return prev.second
        val parsed = decodeAudioBookmarks(raw)
        cachedAudioBookmarks = raw to parsed
        return parsed
    }

    private fun decodeResumePositionsCached(raw: String?): Map<String, Long> {
        val prev = cachedResumePositions
        if (prev != null && prev.first == raw) return prev.second
        val parsed = decodeResumePositions(raw)
        cachedResumePositions = raw to parsed
        return parsed
    }

    private fun readLocalTracksMutable(prefs: Preferences): MutableList<AudioTrackItem> {
        val rawV2 = prefs[Keys.LOCAL_TRACKS_JSON]
        return if (rawV2 != null) {
            decodeTracksJson(rawV2).toMutableList()
        } else {
            decodeLegacyTsvLocalTracks(prefs[Keys.LOCAL_TRACKS_V1]).toMutableList()
        }
    }

    // -----------------------------------------------------------------------------------------
    // Pure `org.json` Serialization / Deserialization (Corruption-Resilient)
    // -----------------------------------------------------------------------------------------

    private fun upsertTrackInList(
        list: MutableList<AudioTrackItem>,
        track: AudioTrackItem,
        maxSize: Int
    ) {
        val idx = list.indexOfFirst { it.id == track.id }
        if (idx >= 0) list.removeAt(idx)
        list.add(0, track)
        while (list.size > maxSize) {
            list.removeAt(list.lastIndex)
        }
    }

    private fun trackToJson(t: AudioTrackItem): JSONObject = JSONObject().apply {
        put("id", t.id)
        put("titleAr", t.titleAr)
        put("artistAr", t.artistAr)
        put("subtitleAr", t.subtitleAr)
        put("category", t.category.id)
        put("streamUrl", t.streamUrl)
        put("artworkKey", artworkResToKey(t.artworkRes))
        put("durationHintSec", t.durationHintSec)
        put("isLiveStream", t.isLiveStream)
        put("isLocal", t.isLocal)
        if (t.artworkUrl != null) put("artworkUrl", t.artworkUrl)
        if (t.videoId != null) put("videoId", t.videoId)
        if (t.albumAr != null) put("albumAr", t.albumAr)
        if (t.codecBadge != null) put("codecBadge", t.codecBadge)
        if (t.bitrateKbps != null) put("bitrateKbps", t.bitrateKbps)
        put("sourceTag", t.sourceTag)
        if (t.surahNumber != null) put("surahNumber", t.surahNumber)
        if (t.duaId != null) put("duaId", t.duaId)
        if (t.fallbackStreamUrl != null) put("fallbackStreamUrl", t.fallbackStreamUrl)
    }

    private fun trackFromJson(obj: JSONObject, fallbackIdx: Int): AudioTrackItem? {
        val id = obj.optString("id").trim()
        val streamUrl = obj.optString("streamUrl").trim()
        if (id.isEmpty() || streamUrl.isEmpty()) return null

        val isLocal = obj.optBoolean("isLocal", false)
        val defaultArt = if (isLocal) {
            LOCAL_ARTWORKS[fallbackIdx % LOCAL_ARTWORKS.size]
        } else {
            R.drawable.img_wallpaper_quran_1798542812053
        }
        val artworkRes = obj.optNullableString("artworkKey")
            ?.let(::artworkKeyToRes)
            ?: defaultArt

        return AudioTrackItem(
            id = id,
            titleAr = obj.optString("titleAr").ifBlank { "مقطع صوتي" },
            artistAr = obj.optString("artistAr").ifBlank { if (isLocal) "ملف صوتي محلي" else "رقيم" },
            subtitleAr = obj.optString("subtitleAr").ifBlank { if (isLocal) "من ذاكرة جهازك" else "" },
            category = AudioTrackCategory.fromId(
                obj.optString("category", if (isLocal) AudioTrackCategory.LOCAL_DEVICE.id else AudioTrackCategory.ONLINE_SEARCH.id)
            ),
            streamUrl = streamUrl,
            artworkRes = artworkRes,
            durationHintSec = obj.optInt("durationHintSec", 0).coerceAtLeast(0),
            isLiveStream = obj.optBoolean("isLiveStream", false),
            isLocal = isLocal,
            artworkUrl = obj.optNullableString("artworkUrl"),
            videoId = obj.optNullableString("videoId"),
            albumAr = obj.optNullableString("albumAr"),
            codecBadge = obj.optNullableString("codecBadge"),
            bitrateKbps = if (obj.has("bitrateKbps") && !obj.isNull("bitrateKbps")) obj.optInt("bitrateKbps") else null,
            sourceTag = obj.optNullableString("sourceTag") ?: if (isLocal) "local" else "raqeem",
            surahNumber = if (obj.has("surahNumber") && !obj.isNull("surahNumber")) {
                obj.optInt("surahNumber").takeIf { it in 1..114 }
            } else {
                null
            },
            duaId = obj.optNullableString("duaId"),
            fallbackStreamUrl = obj.optNullableString("fallbackStreamUrl")
        )
    }

    private fun encodeTracksJson(tracks: List<AudioTrackItem>): String {
        val arr = JSONArray()
        for (t in tracks) arr.put(trackToJson(t))
        return arr.toString()
    }

    private fun decodeTracksJson(raw: String?): List<AudioTrackItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val list = ArrayList<AudioTrackItem>(arr.length())
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { obj ->
                    trackFromJson(obj, i)?.let(list::add)
                }
            }
            list
        }.getOrDefault(emptyList())
    }

    private fun encodeRecentTracks(entries: List<ListeningHistoryEntry>): String {
        val arr = JSONArray()
        for (e in entries) {
            arr.put(JSONObject().apply {
                put("track", trackToJson(e.track))
                put("playedAtMs", e.playedAtMs)
                put("playCount", e.playCount)
            })
        }
        return arr.toString()
    }

    private fun decodeRecentTracks(raw: String?): List<ListeningHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val out = ArrayList<ListeningHistoryEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val trackObj = obj.optJSONObject("track") ?: continue
                val track = trackFromJson(trackObj, i) ?: continue
                out.add(
                    ListeningHistoryEntry(
                        track = track,
                        playedAtMs = obj.optLong("playedAtMs", 0L),
                        playCount = obj.optInt("playCount", 1).coerceAtLeast(1)
                    )
                )
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun encodePlaylists(playlists: List<MochyPlaylist>): String {
        val arr = JSONArray()
        for (pl in playlists) {
            arr.put(JSONObject().apply {
                put("id", pl.id)
                put("nameAr", pl.nameAr)
                put("descriptionAr", pl.descriptionAr)
                put("createdAtMs", pl.createdAtMs)
                val idsArr = JSONArray()
                pl.trackIds.forEach { idsArr.put(it) }
                put("trackIds", idsArr)
                val tracksArr = JSONArray()
                pl.tracks.forEach { tracksArr.put(trackToJson(it)) }
                put("tracks", tracksArr)
            })
        }
        return arr.toString()
    }

    private fun decodePlaylists(raw: String?): List<MochyPlaylist> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val out = ArrayList<MochyPlaylist>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val name = obj.optString("nameAr").trim()
                if (id.isEmpty() || name.isEmpty()) continue

                val trackIds = ArrayList<String>()
                obj.optJSONArray("trackIds")?.let { idsArr ->
                    for (j in 0 until idsArr.length()) {
                        val tid = idsArr.optString(j).trim()
                        if (tid.isNotEmpty()) trackIds.add(tid)
                    }
                }

                val tracks = ArrayList<AudioTrackItem>()
                obj.optJSONArray("tracks")?.let { tracksArr ->
                    for (j in 0 until tracksArr.length()) {
                        tracksArr.optJSONObject(j)?.let { tObj ->
                            trackFromJson(tObj, j)?.let(tracks::add)
                        }
                    }
                }

                val effectiveIds = if (trackIds.isNotEmpty()) trackIds else tracks.map { it.id }
                out.add(
                    MochyPlaylist(
                        id = id,
                        nameAr = name,
                        descriptionAr = obj.optString("descriptionAr", ""),
                        trackIds = effectiveIds,
                        tracks = tracks,
                        createdAtMs = obj.optLong("createdAtMs", 0L)
                    )
                )
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun encodeStringListJson(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeStringListJson(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val out = ArrayList<String>(arr.length())
            for (i in 0 until arr.length()) {
                val s = arr.optString(i).trim()
                if (s.isNotEmpty()) out.add(s)
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun encodeFloatListJson(items: List<Float>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it.toDouble()) }
        return arr.toString()
    }

    private fun decodeFloatListJson(raw: String?): List<Float> {
        if (raw.isNullOrBlank()) return DEFAULT_EQ_BANDS
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i -> arr.optDouble(i, 0.0).toFloat() }
        }.getOrDefault(DEFAULT_EQ_BANDS)
    }

    private fun normalizeFiveBands(bands: List<Float>): List<Float> =
        List(5) { idx -> (bands.getOrNull(idx) ?: 0f).coerceIn(-12f, 12f) }

    private fun encodeDailySecondsMap(map: Map<String, Long>): String {
        val obj = JSONObject()
        for ((k, v) in map) obj.put(k, v)
        return obj.toString()
    }

    private fun decodeDailySecondsMap(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val out = LinkedHashMap<String, Long>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optLong(k, 0L)
                if (k.isNotBlank() && v >= 0L) out[k] = v
            }
            out
        }.getOrDefault(emptyMap())
    }

    private fun encodeTrackTunings(map: Map<String, TrackPlaybackTuning>): String {
        val obj = JSONObject()
        for ((trackId, tuning) in map) {
            obj.put(trackId, JSONObject().apply {
                put("speed", tuning.speed.toDouble())
                put("pitchSemitones", tuning.pitchSemitones.toDouble())
                put("preservePitch", tuning.preservePitch)
            })
        }
        return obj.toString()
    }

    private fun decodeTrackTunings(raw: String?): Map<String, TrackPlaybackTuning> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val out = LinkedHashMap<String, TrackPlaybackTuning>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val trackId = keys.next()
                val tObj = obj.optJSONObject(trackId) ?: continue
                out[trackId] = TrackPlaybackTuning(
                    speed = tObj.optDouble("speed", 1.0).toFloat().coerceIn(0.5f, 2.5f),
                    pitchSemitones = tObj.optDouble("pitchSemitones", 0.0).toFloat().coerceIn(-12f, 12f),
                    preservePitch = tObj.optBoolean("preservePitch", true)
                )
            }
            out
        }.getOrDefault(emptyMap())
    }

    private fun encodeAudioBookmarks(list: List<AudioBookmark>): String {
        val arr = JSONArray()
        for (bm in list) {
            arr.put(JSONObject().apply {
                put("id", bm.id)
                put("trackId", bm.trackId)
                put("trackTitleAr", bm.trackTitleAr)
                put("positionMs", bm.positionMs)
                put("noteAr", bm.noteAr)
                put("createdAtMs", bm.createdAtMs)
            })
        }
        return arr.toString()
    }

    private fun decodeAudioBookmarks(raw: String?): List<AudioBookmark> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val out = ArrayList<AudioBookmark>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val trackId = obj.optString("trackId").trim()
                if (id.isEmpty() || trackId.isEmpty()) continue
                out.add(
                    AudioBookmark(
                        id = id,
                        trackId = trackId,
                        trackTitleAr = obj.optString("trackTitleAr").ifBlank { "مقطع صوتي" },
                        positionMs = obj.optLong("positionMs", 0L).coerceAtLeast(0L),
                        noteAr = obj.optString("noteAr", ""),
                        createdAtMs = obj.optLong("createdAtMs", 0L)
                    )
                )
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun encodeResumePositions(map: Map<String, Long>): String {
        val obj = JSONObject()
        for ((k, v) in map) obj.put(k, v)
        return obj.toString()
    }

    private fun decodeResumePositions(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val out = LinkedHashMap<String, Long>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val pos = obj.optLong(k, 0L)
                if (k.isNotBlank() && pos > 0L) out[k] = pos
            }
            out
        }.getOrDefault(emptyMap())
    }

    // -----------------------------------------------------------------------------------------
    // Transparent Legacy TSV Reader (fixed single-pass unescape for `studio_local_tracks_v1`)
    // -----------------------------------------------------------------------------------------

    private fun decodeLegacyTsvLocalTracks(raw: String?): List<AudioTrackItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapIndexedNotNull { idx, line ->
                val parts = line.split('\t')
                if (parts.size < 4) return@mapIndexedNotNull null
                val id = unescapeLegacyTsv(parts[0])
                val title = unescapeLegacyTsv(parts[1])
                val artist = unescapeLegacyTsv(parts[2]).ifBlank { "ملف صوتي محلي" }
                val uri = unescapeLegacyTsv(parts[3])
                val duration = parts.getOrNull(4)?.toIntOrNull() ?: 0
                if (id.isBlank() || uri.isBlank()) return@mapIndexedNotNull null
                AudioTrackItem(
                    id = id,
                    titleAr = title.ifBlank { "ملف صوتي محلي" },
                    artistAr = artist,
                    subtitleAr = "من ذاكرة جهازك",
                    category = AudioTrackCategory.LOCAL_DEVICE,
                    streamUrl = uri,
                    artworkRes = LOCAL_ARTWORKS[idx % LOCAL_ARTWORKS.size],
                    durationHintSec = duration.coerceAtLeast(0),
                    isLocal = true,
                    sourceTag = "local"
                )
            }
            .toList()
    }

    private fun unescapeLegacyTsv(value: String): String {
        if (!value.contains('\\')) return value
        val sb = StringBuilder(value.length)
        var i = 0
        while (i < value.length) {
            val ch = value[i]
            if (ch == '\\' && i + 1 < value.length) {
                when (val next = value[i + 1]) {
                    '\\' -> { sb.append('\\'); i += 2 }
                    't' -> { sb.append('\t'); i += 2 }
                    'n' -> { sb.append('\n'); i += 2 }
                    else -> { sb.append(ch).append(next); i += 2 }
                }
            } else {
                sb.append(ch)
                i++
            }
        }
        return sb.toString()
    }

    // -----------------------------------------------------------------------------------------
    // Utilities (minSdk 24 safe date formatting + stable drawable resource mapping)
    // -----------------------------------------------------------------------------------------

    private fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Calendar.getInstance().time)
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key).takeIf { it.isNotEmpty() }
    }

    private fun artworkResToKey(@DrawableRes resId: Int): String = when (resId) {
        R.drawable.img_wallpaper_quran_1798542812053 -> "quran"
        R.drawable.img_wallpaper_shrine_1798542814551 -> "shrine"
        R.drawable.img_ziyarat_abbas_1798554791690 -> "abbas"
        R.drawable.img_block_night_sky_1798548561786 -> "night"
        R.drawable.img_wallpaper_kaaba_1798542810704 -> "kaaba"
        R.drawable.img_ziyarat_najaf_1798554791110 -> "najaf"
        R.drawable.img_ziyarat_samarra_1798554793819 -> "samarra"
        R.drawable.img_hero_sanctuary_1798542810713 -> "sanctuary"
        R.drawable.img_ziyarat_arbaeen_1798554792633 -> "arbaeen"
        else -> "quran"
    }

    @DrawableRes
    private fun artworkKeyToRes(key: String): Int = when (key) {
        "quran" -> R.drawable.img_wallpaper_quran_1798542812053
        "shrine" -> R.drawable.img_wallpaper_shrine_1798542814551
        "abbas" -> R.drawable.img_ziyarat_abbas_1798554791690
        "night" -> R.drawable.img_block_night_sky_1798548561786
        "kaaba" -> R.drawable.img_wallpaper_kaaba_1798542810704
        "najaf" -> R.drawable.img_ziyarat_najaf_1798554791110
        "samarra" -> R.drawable.img_ziyarat_samarra_1798554793819
        "sanctuary" -> R.drawable.img_hero_sanctuary_1798542810713
        "arbaeen" -> R.drawable.img_ziyarat_arbaeen_1798554792633
        else -> R.drawable.img_wallpaper_quran_1798542812053
    }

    private companion object {
        const val MAX_LOCAL_TRACKS = 120
        const val MAX_SEARCH_HISTORY = 25
        const val MAX_RECENT_TRACKS = 40
        const val MAX_PLAYLISTS = 50
        const val MAX_SAVED_ONLINE_TRACKS = 200
        const val MAX_DAILY_HISTORY_DAYS = 14
        const val MAX_TRACK_TUNINGS = 150
        const val MAX_AUDIO_BOOKMARKS = 200
        const val MAX_RESUME_POSITIONS = 80

        val DEFAULT_EQ_BANDS = listOf(0f, 0f, 0f, 0f, 0f)

        val LOCAL_ARTWORKS = listOf(
            R.drawable.img_hero_sanctuary_1798542810713,
            R.drawable.img_ziyarat_abbas_1798554791690,
            R.drawable.img_wallpaper_shrine_1798542814551,
            R.drawable.img_ziyarat_najaf_1798554791110
        )
    }
}
