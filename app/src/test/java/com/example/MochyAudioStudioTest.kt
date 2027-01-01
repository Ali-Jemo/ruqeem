package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AudioStudioStore
import com.example.data.remote.MochyLyricsEngine
import com.example.data.remote.MochyOnlineSearchEngine
import com.example.data.seed.DuasCatalog
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioEqPreset
import com.example.domain.AudioStudioPreferences
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.ui.screens.mochy.buildSmartPlaylists
import com.example.domain.MochyBackgroundStyle
import com.example.domain.MochyBottomBarStyle
import com.example.domain.MochyCoverStyle
import com.example.domain.MochyReverbPreset
import com.example.domain.MochySearchFilter
import com.example.domain.MochySeekBarStyle
import com.example.domain.MochySpatialMode
import com.example.domain.MochyTransportLayout
import com.example.domain.TrackPlaybackTuning
import com.example.service.AudioFxEngine
import com.example.service.AudioPlayerController
import com.example.service.AudioRepeatMode
import com.example.service.OfflineAudioDownloadManager
import com.example.service.mochy.MochyEqBand
import com.example.service.mochy.MochyFilterType
import com.example.service.mochy.MochyPeakLimiter
import com.example.service.mochy.MochyResponseCurve
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MochyAudioStudioTest {

    @Test
    fun `online search engine parses YouTube and direct audio URLs accurately`() {
        val ytWatch = MochyOnlineSearchEngine.parseDirectMediaUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        assertNotNull(ytWatch)
        assertEquals("dQw4w9WgXcQ", ytWatch!!.videoId)
        assertEquals("mochy://yt/dQw4w9WgXcQ", ytWatch.streamUrl)

        val ytShort = MochyOnlineSearchEngine.parseDirectMediaUrl("https://youtu.be/9bZkp7q19f0?t=42")
        assertNotNull(ytShort)
        assertEquals("9bZkp7q19f0", ytShort!!.videoId)

        val ytMusic = MochyOnlineSearchEngine.parseDirectMediaUrl("https://music.youtube.com/watch?v=kJQP7kiw5Fk&list=RDAMVM")
        assertNotNull(ytMusic)
        assertEquals("kJQP7kiw5Fk", ytMusic!!.videoId)

        val directMp3 = MochyOnlineSearchEngine.parseDirectMediaUrl("https://server7.mp3quran.net/basit/036.mp3")
        assertNotNull(directMp3)
        assertNull(directMp3!!.videoId)
        assertEquals("https://server7.mp3quran.net/basit/036.mp3", directMp3.streamUrl)

        assertNull(MochyOnlineSearchEngine.parseDirectMediaUrl("سورة الكهف ماهر المعيقلي"))
    }

    @Test
    fun `local and catalog search matches all 7 reciters and 114 surahs without diacritics`() {
        assertEquals(7, RaqeemAudioCatalog.studioReciters.size)
        for (reciter in RaqeemAudioCatalog.studioReciters) {
            val all114 = RaqeemAudioCatalog.fullSurahTracksForReciter(reciter)
            assertEquals(114, all114.size)
            assertEquals(1, all114.first().surahNumber)
            assertEquals(114, all114.last().surahNumber)
            assertNotNull(RaqeemAudioCatalog.resolveTrackById(all114[35].id))
        }
        assertTrue(RaqeemAudioCatalog.browseMoods.size >= 8)
        assertTrue(RaqeemAudioCatalog.curatedMixes.size >= 4)

        val hits = MochyOnlineSearchEngine.searchLocalAndCatalog(
            query = "سورة الكهف",
            filter = MochySearchFilter.ALL,
            localTracks = emptyList(),
            savedOnlineTracks = emptyList(),
            downloadedIds = emptySet()
        )
        assertTrue("Expected Kahf matches across reciters", hits.size >= 5)
        assertTrue(hits.any { it.titleAr.contains("الكهف") })

        val sudaisHits = MochyOnlineSearchEngine.searchLocalAndCatalog(
            query = "السديس",
            filter = MochySearchFilter.ALL,
            localTracks = emptyList(),
            savedOnlineTracks = emptyList(),
            downloadedIds = emptySet()
        )
        assertTrue("Expected Al-Sudais reciter hits", sudaisHits.any { it.artistAr.contains("السديس") })

        // Universal non-Quran Arabic/Iraqi queries (latmiyat, qasidas, mawalid) must NOT false-positive flood Surahs
        assertTrue(RaqeemAudioCatalog.browseMoods.size >= 12)
        assertTrue(RaqeemAudioCatalog.universalQuickQueries.size >= 8)
        assertTrue(RaqeemAudioCatalog.browseMoods.any { it.titleAr.contains("لطميات") })
        assertTrue(RaqeemAudioCatalog.browseMoods.any { it.titleAr.contains("مواليد") })

        val latmiyaLocalHits = RaqeemAudioCatalog.searchAllRecitersSurahs("باسم الكربلائي يا علي")
        assertTrue("Expected no false-positive Surah matches for latmiya query, got ${latmiyaLocalHits.size}", latmiyaLocalHits.isEmpty())

        val qasidaLocalHits = RaqeemAudioCatalog.searchAllRecitersSurahs("قصيدة نور الزهراء")
        assertTrue("Expected no false-positive Surah matches for qasida query, got ${qasidaLocalHits.size}", qasidaLocalHits.isEmpty())

        val mawlidLocalHits = RaqeemAudioCatalog.searchAllRecitersSurahs("مولد الامام علي")
        assertTrue("Expected no false-positive Surah matches for mawlid query, got ${mawlidLocalHits.size}", mawlidLocalHits.isEmpty())
    }

    @Test
    fun `lyrics engine parses standard LRC, karaoke word tags, and offline 114-surah ayahs`() = runTest {
        val sampleLrc = """
            [offset:200]
            [00:05.00]<00:05.00>سبحان <00:06.20>الله <00:07.10>العظيم
            [00:10.50][00:30.50]الحمد لله رب العالمين
            [00:15.00]{bg} (لا إله إلا الله)
        """.trimIndent()

        val parsed = MochyLyricsEngine.parseLrc(sampleLrc)
        assertTrue("Expected 4 sorted timed lines, got ${parsed.size}", parsed.size == 4)
        assertEquals(4800L, parsed[0].timeMs)
        assertTrue("Expected word-level timings on first line", parsed[0].words.size >= 3)
        assertEquals(10300L, parsed[1].timeMs)
        assertEquals(14800L, parsed[2].timeMs)
        assertTrue("Expected background vocal flag", parsed[2].isBackgroundVocal)
        assertEquals(30300L, parsed[3].timeMs)

        // Verify full 114-Surah offline Quran auto-lyrics for Surah 112 (Al-Ikhlas)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val reciter = RaqeemAudioCatalog.studioReciters.last()
        val ikhlasTrack = RaqeemAudioCatalog.fullSurahTracksForReciter(reciter)[111]
        val loaded = MochyLyricsEngine.loadLyricsForTrack(context, ikhlasTrack)
        assertTrue("Expected offline Quran ayahs for Surah 112", loaded.lines.size >= 4)
        assertTrue(loaded.lines.any { it.textAr.contains("أَحَد") || it.textAr.contains("احد") })
    }

    @Test
    fun `mochy DSP biquad curve, peak limiter, and AudioFxEngine state transitions work accurately`() {
        val freqs = doubleArrayOf(60.0, 230.0, 1000.0, 3600.0, 14000.0)
        val curve = MochyResponseCurve(freqs, 48_000)

        val flat = curve.response(emptyList())
        assertTrue(flat.all { abs(it) < 0.01 })

        val boosted = curve.response(
            listOf(MochyEqBand(frequency = 1000.0, gain = 6.0, q = 1.41, filterType = MochyFilterType.PK))
        )
        assertTrue("Expected ~+6 dB at 1000Hz, got ${boosted[2]}", boosted[2] in 5.5..6.5)

        val limiter = MochyPeakLimiter()
        limiter.configure(sampleRate = 48_000, channels = 2)
        val hotSignal = DoubleArray(4800) { i -> if (i % 2 == 0) 2.2 else -2.2 }
        limiter.process(hotSignal, frames = 2400)
        // After lookahead settles, samples must never exceed ceiling or produce NaN
        for (i in 1000 until hotSignal.size) {
            assertFalse("Unexpected NaN from PeakLimiter", hotSignal[i].isNaN())
            assertTrue("Expected limited amplitude <= 1.01, got ${hotSignal[i]}", abs(hotSignal[i]) <= 1.01)
        }

        val fx = AudioFxEngine()
        fx.setBandGainDb(0, 5.5f)
        fx.setReverbPreset(MochyReverbPreset.SANCTUARY_HALL)
        fx.setLoudness(enabled = true, boostDb = 5.0f, compression = 0.45f)
        fx.setSpatial(enabled = true, mode = MochySpatialMode.SPEAKERS, mono = false)
        fx.setEightD(true)
        fx.setPreamp(-2.0f, autoPreamp = false)

        val st = fx.state.value
        assertEquals(AudioEqPreset.CUSTOM, st.preset)
        assertEquals(5.5f, st.bandGainsDb[0], 0.01f)
        assertTrue(st.reverbEnabled)
        assertEquals(MochyReverbPreset.SANCTUARY_HALL, st.reverbPreset)
        assertTrue(st.loudnessEnabled)
        assertTrue(st.spatialEnabled)
        assertEquals(MochySpatialMode.SPEAKERS, st.spatialMode)
        assertTrue(st.eightDEnabled)
        assertEquals(-2.0f, st.preampDb, 0.01f)
        assertTrue(fx.currentParametricBands().isNotEmpty())
    }

    @Test
    fun `AudioStudioStore persists custom EQ bands, Mochy appearance, search history, playlists, and tunings`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = AudioStudioStore(context)

        val customBands = listOf(4.5f, 2.0f, -1.5f, 3.0f, 5.0f)
        store.setEqFullSettings(
            preset = AudioEqPreset.CUSTOM,
            customBandsDb = customBands,
            bassStrength = 480,
            reverbEnabled = true,
            reverbPreset = MochyReverbPreset.OPEN_COURTYARD,
            preampDb = -1.5f,
            autoPreamp = true
        )
        store.setPlayerAppearance(
            coverStyle = MochyCoverStyle.EDGE_TO_EDGE,
            backgroundStyle = MochyBackgroundStyle.AMBIENT,
            seekBarStyle = MochySeekBarStyle.CAPSULE,
            transportLayout = MochyTransportLayout.QUEUE_REPEAT,
            bottomBarStyle = MochyBottomBarStyle.VOLUME_PILLS
        )
        store.addSearchQuery("سورة يس المنشاوي")
        val pl = store.createPlaylist("مختارات الفجر", "تلاوات هادئة")
        val sampleTrack = RaqeemAudioCatalog.quranSurahTracks.first()
        store.addTrackToPlaylist(pl.id, sampleTrack)
        store.recordTrackPlayed(sampleTrack)
        store.setTrackTuning(sampleTrack.id, TrackPlaybackTuning(speed = 0.85f, pitchSemitones = -1.0f, preservePitch = false))
        store.addListeningSeconds(120L)

        val prefs = store.preferencesFlow.first()
        assertEquals(AudioEqPreset.CUSTOM, prefs.eqPreset)
        assertEquals(customBands, prefs.customBandGainsDb)
        assertEquals(MochyReverbPreset.OPEN_COURTYARD, prefs.reverbPreset)
        assertEquals(MochyCoverStyle.EDGE_TO_EDGE, prefs.coverStyle)
        assertEquals(MochySeekBarStyle.CAPSULE, prefs.seekBarStyle)
        assertEquals(MochyTransportLayout.QUEUE_REPEAT, prefs.transportLayout)
        assertEquals(MochyBottomBarStyle.VOLUME_PILLS, prefs.bottomBarStyle)
        assertTrue(prefs.searchHistory.contains("سورة يس المنشاوي"))
        assertTrue(prefs.customPlaylists.any { it.id == pl.id && it.tracks.any { t -> t.id == sampleTrack.id } })
        assertTrue(prefs.recentTracks.any { it.track.id == sampleTrack.id })
        assertEquals(0.85f, prefs.trackTunings[sampleTrack.id]?.speed ?: 0f, 0.01f)
        assertTrue(prefs.totalListeningSeconds >= 120L)

        // Clean up created playlist
        store.deletePlaylist(pl.id)
    }

    @Test
    fun `AudioPlayerController handles repeat cycle, speed, pitch, holdSpeed, and sleep modes without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = AudioPlayerController(context = context, enableBackgroundService = false)
        try {
            assertEquals(AudioRepeatMode.OFF, controller.state.value.repeatMode)
            controller.cycleRepeatMode()
            assertEquals(AudioRepeatMode.REPEAT_ALL, controller.state.value.repeatMode)
            controller.cycleRepeatMode()
            assertEquals(AudioRepeatMode.INFINITE, controller.state.value.repeatMode)

            controller.setPlaybackSpeed(1.35f)
            assertEquals(1.35f, controller.state.value.playbackSpeed, 0.01f)

            controller.setPitchSemitones(-3.0f)
            assertEquals(-3.0f, controller.state.value.pitchSemitones, 0.01f)

            controller.startHoldSpeed(2.0f)
            assertEquals(2.0f, controller.state.value.holdSpeedFactor ?: 0f, 0.01f)
            controller.endHoldSpeed()
            assertNull(controller.state.value.holdSpeedFactor)

            controller.setSkipSilence(true)
            assertTrue(controller.state.value.skipSilence)

            controller.setSleepAtEndOfTrack(true)
            assertTrue(controller.state.value.sleepAtEndOfTrack)
            controller.setSleepAtEndOfTrack(false)
            assertFalse(controller.state.value.sleepAtEndOfTrack)

            // Verify canonical key helper for OfflineAudioDownloadManager
            val weirdId = "yt:abc/123?x=1"
            val canonical = OfflineAudioDownloadManager.canonicalKey(weirdId)
            assertTrue(OfflineAudioDownloadManager.isTrackDownloaded(weirdId, setOf(canonical)))
        } finally {
            controller.destroy()
        }
    }

    @Test
    fun `dua and ziyarat audio catalog links cleanly to DuasCatalog with synced lines and fallback streams`() {
        val duaTracks = RaqeemAudioCatalog.duaZiyaratTracks
        assertTrue("Expected at least 12 curated Dua & Ziyarat audio tracks", duaTracks.size >= 12)

        for (track in duaTracks) {
            assertEquals(AudioTrackCategory.DUA_ZIYARAT, track.category)
            assertNotNull("Expected duaId linkage on ${track.id}", track.duaId)
            assertNotNull("Expected matching DuasCatalog entry for ${track.duaId}", DuasCatalog.duaById(track.duaId!!))
            assertTrue("Expected synced lines for ${track.id}", track.syncedLines.isNotEmpty())
            assertFalse("Expected fallbackStreamUrl for ${track.id}", track.fallbackStreamUrl.isNullOrBlank())
        }

        val kumayl = RaqeemAudioCatalog.duaTrackForDuaId("dua_kumayl")
        assertNotNull(kumayl)
        assertTrue(kumayl!!.titleAr.contains("كميل"))
        assertTrue(RaqeemAudioCatalog.allBuiltInTracks.any { it.id == kumayl.id })
    }

    @Test
    fun `AudioStudioStore persists bookmarks, crossfade, resume checkpoints, and playlist reorder and duplicate`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = AudioStudioStore(context)

        val tracks = RaqeemAudioCatalog.quranSurahTracks.take(3)
        val pl = store.createPlaylist("قائمة التدبر", "وصف أولي")
        tracks.forEach { store.addTrackToPlaylist(pl.id, it) }

        store.updatePlaylistDetails(pl.id, "قائمة التلاوة المختارة", "تلاوات هادئة قبل الفجر")
        store.moveTrackInPlaylist(pl.id, fromIndex = 0, toIndex = 2)
        val duplicated = store.duplicatePlaylist(pl.id)
        assertNotNull(duplicated)

        store.addAudioBookmark(
            trackId = tracks[0].id,
            trackTitleAr = tracks[0].titleAr,
            positionMs = 45_000L,
            noteAr = "مقطع خاشع للتدبر"
        )
        store.setCrossfadeSeconds(4)
        store.saveTrackResumePosition(tracks[0].id, positionMs = 32_000L, durationMs = 180_000L)

        val prefs = store.preferencesFlow.first()
        val updatedPl = prefs.customPlaylists.firstOrNull { it.id == pl.id }
        assertNotNull(updatedPl)
        assertEquals("قائمة التلاوة المختارة", updatedPl!!.nameAr)
        assertEquals("تلاوات هادئة قبل الفجر", updatedPl.descriptionAr)
        assertEquals(tracks[0].id, updatedPl.tracks.last().id)
        assertTrue(prefs.customPlaylists.any { it.id == duplicated!!.id && it.nameAr.contains("نسخة") })

        val bm = prefs.audioBookmarks.firstOrNull { it.trackId == tracks[0].id }
        assertNotNull(bm)
        assertEquals(45_000L, bm!!.positionMs)
        assertEquals("مقطع خاشع للتدبر", bm.noteAr)

        assertEquals(4, prefs.crossfadeSeconds)
        assertEquals(32_000L, prefs.trackResumePositionsMs[tracks[0].id])

        // Saving near the end clears the resume checkpoint cleanly
        store.saveTrackResumePosition(tracks[0].id, positionMs = 175_000L, durationMs = 180_000L)
        store.deleteAudioBookmark(bm.id)
        store.deletePlaylist(pl.id)
        store.deletePlaylist(duplicated!!.id)

        val afterCleanup = store.preferencesFlow.first()
        assertNull(afterCleanup.trackResumePositionsMs[tracks[0].id])
        assertFalse(afterCleanup.audioBookmarks.any { it.id == bm.id })
    }

    @Test
    fun `AudioPlayerController handles A-B loop, crossfade clamping, and smart playlists builder`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = AudioPlayerController(context = context, enableBackgroundService = false)
        try {
            controller.setAbPointA(10_000L)
            assertEquals(10_000L, controller.state.value.abLoop.pointAMs)
            assertFalse(controller.state.value.abLoop.isActive)

            controller.setAbPointB(25_000L)
            assertTrue(controller.state.value.abLoop.isActive)
            assertEquals(25_000L, controller.state.value.abLoop.pointBMs)

            controller.nudgeAbPointA(2_000L)
            assertEquals(12_000L, controller.state.value.abLoop.pointAMs)
            controller.nudgeAbPointB(-1_000L)
            assertEquals(24_000L, controller.state.value.abLoop.pointBMs)

            controller.setAbTargetRepeats(5)
            assertEquals(5, controller.state.value.abLoop.targetRepeats)

            controller.clearAbLoop()
            assertFalse(controller.state.value.abLoop.isActive)

            controller.setCrossfadeSeconds(99)
            assertEquals(8, controller.state.value.crossfadeSeconds)
            controller.setCrossfadeSeconds(-3)
            assertEquals(0, controller.state.value.crossfadeSeconds)

            val sampleTrack = RaqeemAudioCatalog.quranSurahTracks.first()
            val downloadedKey = OfflineAudioDownloadManager.canonicalKey(sampleTrack.id)
            val smart = buildSmartPlaylists(
                studioPrefs = AudioStudioPreferences(
                    favoriteTrackIds = setOf(sampleTrack.id),
                    trackResumePositionsMs = mapOf(sampleTrack.id to 42_000L)
                ),
                downloadedIds = setOf(downloadedKey),
                hourOfDay = 6
            )
            assertTrue("Expected time-of-day, resume, offline, and favorites smart playlists", smart.size >= 4)
            assertTrue(smart.any { it.id == "smart_time_of_day" && it.tracks.isNotEmpty() })
            assertTrue(smart.any { it.id == "smart_continue_listening" && it.tracks.any { t -> t.id == sampleTrack.id } })
            assertTrue(smart.any { it.id == "smart_offline_ready" && it.tracks.any { t -> t.id == sampleTrack.id } })
            assertTrue(smart.any { it.id == "smart_favorites" && it.tracks.any { t -> t.id == sampleTrack.id } })
        } finally {
            controller.destroy()
        }
    }
}
