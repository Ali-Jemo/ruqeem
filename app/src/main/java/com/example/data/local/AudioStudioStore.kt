package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.domain.AudioEqPreset
import com.example.domain.AudioPlayerSkin
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.audioStudioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "raqeem_audio_studio",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/**
 * Lightweight, corruption-resilient persistence for Raqeem Audio Studio:
 * stores preferred player skin, EQ preset, Bass/Reverb settings, favorites,
 * imported local SAF audio tracks (content:// URIs), and listening statistics.
 */
class AudioStudioStore(context: Context) {
    private val appContext = context.applicationContext

    // Memoize local track list parsing by raw serialized value so periodic listening-stat
    // commits never re-parse up to 120 local track entries or re-allocate fresh Lists.
    @Volatile
    private var cachedLocalTracksPair: Pair<String?, List<AudioTrackItem>>? = null

    private fun decodeLocalTracksCached(raw: String?): List<AudioTrackItem> {
        val prev = cachedLocalTracksPair
        if (prev != null && prev.first == raw) return prev.second
        val parsed = decodeLocalTracks(raw)
        cachedLocalTracksPair = raw to parsed
        return parsed
    }

    private object Keys {
        val SKIN = stringPreferencesKey("studio_skin")
        val EQ_PRESET = stringPreferencesKey("studio_eq_preset")
        val BASS_STRENGTH = intPreferencesKey("studio_bass_strength")
        val REVERB_ENABLED = booleanPreferencesKey("studio_reverb_enabled")
        val FAVORITES = stringSetPreferencesKey("studio_favorites")
        val LOCAL_TRACKS = stringPreferencesKey("studio_local_tracks_v1")
        val TOTAL_LISTEN_SEC = longPreferencesKey("studio_total_listen_sec")
    }

    val preferencesFlow: Flow<AudioStudioPreferences> = appContext.audioStudioDataStore.data.map { prefs ->
        AudioStudioPreferences(
            playerSkin = AudioPlayerSkin.fromId(prefs[Keys.SKIN] ?: AudioPlayerSkin.VINYL.id),
            eqPreset = AudioEqPreset.fromId(prefs[Keys.EQ_PRESET] ?: AudioEqPreset.QURAN_CLARITY.id),
            bassStrength = (prefs[Keys.BASS_STRENGTH] ?: 120).coerceIn(0, 1000),
            reverbEnabled = prefs[Keys.REVERB_ENABLED] ?: false,
            favoriteTrackIds = prefs[Keys.FAVORITES] ?: emptySet(),
            localTracks = decodeLocalTracksCached(prefs[Keys.LOCAL_TRACKS]),
            totalListeningSeconds = (prefs[Keys.TOTAL_LISTEN_SEC] ?: 0L).coerceAtLeast(0L)
        )
    }.distinctUntilChanged()

    suspend fun setPlayerSkin(skin: AudioPlayerSkin) {
        appContext.audioStudioDataStore.edit { it[Keys.SKIN] = skin.id }
    }

    suspend fun setEqSettings(preset: AudioEqPreset, bassStrength: Int, reverbEnabled: Boolean) {
        appContext.audioStudioDataStore.edit {
            it[Keys.EQ_PRESET] = preset.id
            it[Keys.BASS_STRENGTH] = bassStrength.coerceIn(0, 1000)
            it[Keys.REVERB_ENABLED] = reverbEnabled
        }
    }

    suspend fun toggleFavorite(trackId: String) {
        appContext.audioStudioDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: emptySet()).toMutableSet()
            if (current.contains(trackId)) current.remove(trackId) else current.add(trackId)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun addLocalTracks(newTracks: List<AudioTrackItem>) {
        if (newTracks.isEmpty()) return
        appContext.audioStudioDataStore.edit { prefs ->
            val existing = decodeLocalTracks(prefs[Keys.LOCAL_TRACKS]).toMutableList()
            val existingUrls = existing.map { it.streamUrl }.toMutableSet()
            newTracks.forEach { track ->
                if (existingUrls.add(track.streamUrl)) {
                    existing.add(0, track)
                }
            }
            prefs[Keys.LOCAL_TRACKS] = encodeLocalTracks(existing.take(120))
        }
    }

    suspend fun removeLocalTrack(trackId: String) {
        appContext.audioStudioDataStore.edit { prefs ->
            val remaining = decodeLocalTracks(prefs[Keys.LOCAL_TRACKS]).filterNot { it.id == trackId }
            prefs[Keys.LOCAL_TRACKS] = encodeLocalTracks(remaining)
        }
    }

    suspend fun addListeningSeconds(deltaSeconds: Long) {
        if (deltaSeconds <= 0L) return
        appContext.audioStudioDataStore.edit { prefs ->
            val prev = prefs[Keys.TOTAL_LISTEN_SEC] ?: 0L
            prefs[Keys.TOTAL_LISTEN_SEC] = prev + deltaSeconds
        }
    }

    private fun encodeLocalTracks(tracks: List<AudioTrackItem>): String {
        return tracks.joinToString("\n") { t ->
            listOf(
                escape(t.id),
                escape(t.titleAr),
                escape(t.artistAr),
                escape(t.streamUrl),
                t.durationHintSec.toString()
            ).joinToString("\t")
        }
    }

    private fun decodeLocalTracks(raw: String?): List<AudioTrackItem> {
        if (raw.isNullOrBlank()) return emptyList()
        val artworks = listOf(
            R.drawable.img_hero_sanctuary_1798542810713,
            R.drawable.img_ziyarat_abbas_1798554791690,
            R.drawable.img_wallpaper_shrine_1798542814551,
            R.drawable.img_ziyarat_najaf_1798554791110
        )
        return raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapIndexedNotNull { idx, line ->
                val parts = line.split("\t")
                if (parts.size < 4) return@mapIndexedNotNull null
                val id = unescape(parts[0])
                val title = unescape(parts[1])
                val artist = unescape(parts[2]).ifBlank { "ملف صوتي محلي" }
                val uri = unescape(parts[3])
                val duration = parts.getOrNull(4)?.toIntOrNull() ?: 0
                AudioTrackItem(
                    id = id,
                    titleAr = title,
                    artistAr = artist,
                    subtitleAr = "من ذاكرة جهازك",
                    category = AudioTrackCategory.LOCAL_DEVICE,
                    streamUrl = uri,
                    artworkRes = artworks[idx % artworks.size],
                    durationHintSec = duration,
                    isLocal = true
                )
            }
            .toList()
    }

    private fun escape(value: String): String =
        value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")

    private fun unescape(value: String): String =
        value.replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")
}
