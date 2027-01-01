package com.example.domain

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class AudioTrackCategory(val id: String, val labelAr: String) {
    QURAN_SURAH("quran", "تلاوات السور"),
    LIVE_RADIO("radio", "إذاعات مباشرة"),
    ADHAN_MAQAM("adhan", "الأذان والمقامات"),
    LOCAL_DEVICE("local", "ملفاتي المحلية"),
    ONLINE_SEARCH("online", "البحث الشامل"),
    DUA_ZIYARAT("dua", "أدعية وزيارات"),
    NASHEED_LATMIYAT("nasheed", "قصائد وأناشيد");

    companion object {
        fun fromId(id: String): AudioTrackCategory =
            entries.firstOrNull { it.id == id } ?: QURAN_SURAH
    }
}

/**
 * Legacy 3-skin cycle preserved for compatibility with existing callers & unit tests.
 * Expanded visual styles live in [MochyCoverStyle] below.
 */
enum class AudioPlayerSkin(val id: String, val labelAr: String, val subtitleAr: String) {
    VINYL("vinyl", "قرص الفينيل", "قرص دوّار كلاسيكي مع ذراع صوتي"),
    POSTER("poster", "بوستر العتبة", "غلاف فني كامل مع إضاءة متكيفة"),
    STUDIO_WAVE("wave", "موجات الاستوديو", "طيف صوتي حي بتصميم نيومورفيزم");

    fun next(): AudioPlayerSkin = when (this) {
        VINYL -> POSTER
        POSTER -> STUDIO_WAVE
        STUDIO_WAVE -> VINYL
    }

    companion object {
        fun fromId(id: String): AudioPlayerSkin = entries.firstOrNull { it.id == id } ?: VINYL
    }
}

/**
 * Mochy-grade Player Cover Presentation Styles.
 */
enum class MochyCoverStyle(val id: String, val labelAr: String, val subtitleAr: String) {
    EDGE_TO_EDGE("edge", "غلاف كامل", "تغطية كاملة مع ضبابية متدرجة مثل Mochy"),
    SQUARED("squared", "مربع فني", "بطاقة غلاف مستديرة مع ظل ديناميكي"),
    VINYL("vinyl", "قرص الفينيل", "قرص دوّار كلاسيكي مع ذراع معدني متحرك"),
    POSTER("poster", "بوستر العتبة", "ملصق تحريري كامل مع طيف صوتي حي"),
    STUDIO_WAVE("wave", "موجات الطيف", "محلل طيف ترددي حي (FFT) مباشر من الصوت");

    fun next(): MochyCoverStyle = entries[(ordinal + 1) % entries.size]

    fun toLegacySkin(): AudioPlayerSkin = when (this) {
        VINYL -> AudioPlayerSkin.VINYL
        POSTER, EDGE_TO_EDGE, SQUARED -> AudioPlayerSkin.POSTER
        STUDIO_WAVE -> AudioPlayerSkin.STUDIO_WAVE
    }

    companion object {
        fun fromId(id: String): MochyCoverStyle = entries.firstOrNull { it.id == id } ?: EDGE_TO_EDGE
        fun fromLegacySkin(skin: AudioPlayerSkin): MochyCoverStyle = when (skin) {
            AudioPlayerSkin.VINYL -> VINYL
            AudioPlayerSkin.POSTER -> POSTER
            AudioPlayerSkin.STUDIO_WAVE -> STUDIO_WAVE
        }
    }
}

/**
 * Mochy Player Background Styles (AGSL Liquid Ambient + Gradients + Raqeem Theme Solid).
 */
enum class MochyBackgroundStyle(val id: String, val labelAr: String, val subtitleAr: String) {
    AMBIENT("ambient", "أجواء حيّة", "شيدر سائل متدفق مستخرج من ألوان الغلاف"),
    COVER_GRADIENT("cover_gradient", "تدرج الغلاف", "غلاف مموّه ناعم مع تدرج متناغم"),
    SANCTUARY_MESH("sanctuary_mesh", "أطياف رقيم", "شبكة ألوان ناعمة بروح الزمرد والذهب"),
    DARK_GRADIENT("dark_gradient", "داكن سينمائي", "تدرج ليلي عميق عالي التباين"),
    THEME_SOLID("theme_solid", "ثيم التطبيق", "يتبع ألوان رقيم النهارية والليلية بدقة");

    fun next(): MochyBackgroundStyle = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromId(id: String): MochyBackgroundStyle = entries.firstOrNull { it.id == id } ?: AMBIENT
    }
}

/**
 * Mochy's 4 signature SeekBar styles rendered directly in Canvas at 60/120Hz.
 */
enum class MochySeekBarStyle(val id: String, val labelAr: String) {
    CAPSULE("capsule", "كبسولة متمددة"),
    WAVY_ROUND("wavy_round", "موجة حيّة M3"),
    WAVY_LINE("wavy_line", "موجة خطية"),
    PLAIN("plain", "شريط بسيط");

    fun next(): MochySeekBarStyle = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromId(id: String): MochySeekBarStyle = entries.firstOrNull { it.id == id } ?: WAVY_ROUND
    }
}

/**
 * Mochy Flagship Transport Row Layouts.
 */
enum class MochyTransportLayout(val id: String, val labelAr: String) {
    CLASSIC_THREE("three", "كلاسيكي (٣ أزرار)"),
    TEN_SECONDS("ten_seconds", "تقديم وترجيع ±١٠ث"),
    QUEUE_REPEAT("queue_repeat", "قائمة وتكرار سريع");

    companion object {
        fun fromId(id: String): MochyTransportLayout = entries.firstOrNull { it.id == id } ?: CLASSIC_THREE
    }
}

/**
 * Mochy Player Bottom Area Mode: stacked peeking Lyrics/Queue cards vs Volume + Action Pills.
 */
enum class MochyBottomBarStyle(val id: String, val labelAr: String) {
    CARD_STACK("stack", "البطاقات المتراكبة"),
    VOLUME_PILLS("volume", "شريط الصوت والأزرار");

    companion object {
        fun fromId(id: String): MochyBottomBarStyle = entries.firstOrNull { it.id == id } ?: CARD_STACK
    }
}

/**
 * Pure-Kotlin Freeverb Room Acoustic Presets inspired by Mochy's ReverbSettings.
 */
enum class MochyReverbPreset(
    val id: String,
    val labelAr: String,
    val subtitleAr: String,
    val mix: Float,
    val roomSize: Float,
    val damping: Float,
    val wet: Float,
    val width: Float,
    val preDelayMs: Float,
    val lowCutHz: Float
) {
    OFF("off", "بدون صدى", "صوت جاف نقي", 0f, 0.3f, 0.5f, 0f, 1f, 0f, 180f),
    STUDIO("studio", "استوديو", "انعكاس دافئ خفيف", 0.35f, 0.34f, 0.65f, 0.45f, 0.8f, 5f, 250f),
    ROOM("room", "غرفة هادئة", "أجواء مريحة ومتوازنة", 0.45f, 0.55f, 0.45f, 0.58f, 1f, 12f, 180f),
    SANCTUARY_HALL("sanctuary", "صدى الحرم", "امتداد روحاني لأجواء الصحن والعتبات", 0.52f, 0.82f, 0.30f, 0.66f, 1f, 28f, 140f),
    OPEN_COURTYARD("courtyard", "الصحن المفتوح", "فضاء واسع عميق للمآذن والتلاوات", 0.58f, 0.94f, 0.22f, 0.72f, 1f, 44f, 120f),
    DREAMY("dreamy", "حالم ليلي", "صدى ناعم وممتد للسكينة", 0.65f, 0.92f, 0.58f, 0.82f, 1f, 30f, 280f);

    companion object {
        fun fromId(id: String): MochyReverbPreset = entries.firstOrNull { it.id == id } ?: OFF
    }
}

/**
 * Spatial Audio DSP modes ported from Mochy's SpatialAudioProcessor.
 */
enum class MochySpatialMode(val id: String, val labelAr: String, val subtitleAr: String) {
    CROSSFEED("crossfeed", "عبور سماعات (BS2B)", "يخفف إجهاد الأذن ويجمع المسرح الصوتي"),
    SPEAKERS("speakers", "سماعات افتراضية", "محاكاة صوت مكبرات الاستوديو أمامك");

    companion object {
        fun fromId(id: String): MochySpatialMode = entries.firstOrNull { it.id == id } ?: CROSSFEED
    }
}

/**
 * Core 5-Band EQ Presets preserved for compatibility with existing callers & unit tests.
 */
enum class AudioEqPreset(
    val id: String,
    val labelAr: String,
    val subtitleAr: String,
    val bandGainsDb: List<Float>, // 5 normalized bands: 60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz
    val defaultBassStrength: Int, // 0..1000
    val defaultReverbEnabled: Boolean,
    val defaultReverbPreset: MochyReverbPreset = if (defaultReverbEnabled) MochyReverbPreset.SANCTUARY_HALL else MochyReverbPreset.OFF
) {
    BALANCED(
        id = "balanced",
        labelAr = "متوازن",
        subtitleAr = "صوت نقي بدون تعديل",
        bandGainsDb = listOf(0f, 0f, 0f, 0f, 0f),
        defaultBassStrength = 0,
        defaultReverbEnabled = false
    ),
    QURAN_CLARITY(
        id = "quran_clarity",
        labelAr = "خشوع التلاوة",
        subtitleAr = "وضوح عالٍ لصوت القارئ ومخارج الحروف",
        bandGainsDb = listOf(-1f, 1.5f, 3.5f, 4.0f, 2.0f),
        defaultBassStrength = 120,
        defaultReverbEnabled = false
    ),
    HARAM_REVERB(
        id = "haram_reverb",
        labelAr = "صدى الحرم الشريف",
        subtitleAr = "محاكاة روحانية لأجواء الصحن والعتبات",
        bandGainsDb = listOf(1.0f, 2.0f, 3.0f, 2.5f, 1.5f),
        defaultBassStrength = 220,
        defaultReverbEnabled = true,
        defaultReverbPreset = MochyReverbPreset.SANCTUARY_HALL
    ),
    MINBAR_BASS(
        id = "minbar_bass",
        labelAr = "عمق المنبر",
        subtitleAr = "تعزيز الجهير للطميات والقصائد والمجالس",
        bandGainsDb = listOf(5.0f, 3.5f, 1.0f, 2.0f, 1.5f),
        defaultBassStrength = 650,
        defaultReverbEnabled = false
    ),
    NIGHT_SOFT(
        id = "night_soft",
        labelAr = "سكينة الليل",
        subtitleAr = "ترددات دافئة وهادئة للاستماع قبل النوم",
        bandGainsDb = listOf(1.5f, 1.0f, 0.5f, -2.5f, -4.0f),
        defaultBassStrength = 150,
        defaultReverbEnabled = false
    ),
    ACOUSTIC(
        id = "acoustic",
        labelAr = "صوتي دافئ",
        subtitleAr = "دفء طبيعي للأناشيد والآلات الصوتية",
        bandGainsDb = listOf(4.0f, 2.5f, 1.5f, 3.0f, 2.0f),
        defaultBassStrength = 260,
        defaultReverbEnabled = false
    ),
    SPOKEN_WORD(
        id = "spoken_word",
        labelAr = "المحاضرات والخطب",
        subtitleAr = "عزل الهمهمة وإبراز وضوح الصوت البشري",
        bandGainsDb = listOf(-3.5f, 0.5f, 4.0f, 4.5f, 1.5f),
        defaultBassStrength = 0,
        defaultReverbEnabled = false
    ),
    DEEP_LOUDNESS(
        id = "deep_loudness",
        labelAr = "عمق الاستوديو",
        subtitleAr = "تضخيم غني للجهير والتفاصيل الدقيقة",
        bandGainsDb = listOf(5.5f, 3.0f, -1.0f, 2.5f, 4.0f),
        defaultBassStrength = 700,
        defaultReverbEnabled = false
    ),
    LATMIYA_PRESENCE(
        id = "latmiya_presence",
        labelAr = "حسينية وعزاء",
        subtitleAr = "نبض جهير دافئ مع حضور صوتي نقي للرادود والقصائد",
        bandGainsDb = listOf(4.5f, 2.5f, 1.5f, 3.5f, 2.0f),
        defaultBassStrength = 520,
        defaultReverbEnabled = true,
        defaultReverbPreset = MochyReverbPreset.ROOM
    ),
    RADIO_BROADCAST(
        id = "radio_broadcast",
        labelAr = "بث إذاعي صافي",
        subtitleAr = "دفء إذاعي متوازن لإذاعات القرآن الكريم والعتبات",
        bandGainsDb = listOf(-1.5f, 1.0f, 3.0f, 3.5f, 1.0f),
        defaultBassStrength = 100,
        defaultReverbEnabled = false
    ),
    CUSTOM(
        id = "custom",
        labelAr = "مخصص",
        subtitleAr = "ضبط يدوي كامل لنطاقات التردد الخمسة",
        bandGainsDb = listOf(0f, 0f, 0f, 0f, 0f),
        defaultBassStrength = 200,
        defaultReverbEnabled = false
    );

    companion object {
        fun fromId(id: String): AudioEqPreset = entries.firstOrNull { it.id == id } ?: BALANCED
    }
}

/**
 * Search filters modeled after Mochy's OnlineSearchViewModel & LocalSearchViewModel.
 */
enum class MochySearchFilter(val id: String, val labelAr: String) {
    ALL("all", "الكل"),
    SONGS("songs", "صوتيات"),
    VIDEOS("videos", "فيديو وقصائد"),
    ARTISTS("artists", "رواديد وقنوات"),
    PLAYLISTS("playlists", "قوائم وألبومات"),
    SURAHS("surahs", "سور القرآن");
}

enum class MochySearchSource(val id: String, val labelAr: String) {
    ALL("all", "الكل"),
    ONLINE("online", "الإنترنت (يوتيوب)"),
    RAQEEM_LOCAL("local", "المكتبة والقرآن");
}

@Immutable
data class TimedLyricWord(
    val text: String,
    val startMs: Long,
    val endMs: Long
)

@Immutable
data class SyncedTextLine(
    val fraction: Float, // 0.0f..1.0f position across track duration (fallback when timeMs is null)
    val textAr: String,
    val noteAr: String? = null,
    val timeMs: Long? = null,
    val endTimeMs: Long? = null,
    val words: List<TimedLyricWord> = emptyList(),
    val isBackgroundVocal: Boolean = false
)

@Immutable
data class AudioTrackItem(
    val id: String,
    val titleAr: String,
    val artistAr: String,
    val subtitleAr: String,
    val category: AudioTrackCategory,
    val streamUrl: String,
    @DrawableRes val artworkRes: Int,
    val durationHintSec: Int = 0,
    val isLiveStream: Boolean = false,
    val isLocal: Boolean = false,
    val syncedLines: List<SyncedTextLine> = emptyList(),
    val artworkUrl: String? = null,
    val videoId: String? = null,
    val albumAr: String? = null,
    val codecBadge: String? = null,
    val bitrateKbps: Int? = null,
    val sourceTag: String = "raqeem",
    val surahNumber: Int? = null,
    val duaId: String? = null,
    val fallbackStreamUrl: String? = null
) {
    val isOnlineYouTube: Boolean
        get() = !videoId.isNullOrBlank() || sourceTag == "youtube"
}

@Immutable
data class MochyPlaylist(
    val id: String,
    val nameAr: String,
    val descriptionAr: String = "",
    val trackIds: List<String> = emptyList(),
    val tracks: List<AudioTrackItem> = emptyList(),
    val createdAtMs: Long = 0L
)

@Immutable
data class ListeningHistoryEntry(
    val track: AudioTrackItem,
    val playedAtMs: Long,
    val playCount: Int = 1
)

@Immutable
data class TrackPlaybackTuning(
    val speed: Float = 1.0f,
    val pitchSemitones: Float = 0.0f,
    val preservePitch: Boolean = true
)

@Immutable
data class AudioBookmark(
    val id: String,
    val trackId: String,
    val trackTitleAr: String,
    val positionMs: Long,
    val noteAr: String = "",
    val createdAtMs: Long = 0L
)

@Immutable
data class AbLoopState(
    val pointAMs: Long? = null,
    val pointBMs: Long? = null,
    val targetRepeats: Int = 0, // 0 = infinite
    val completedRepeats: Int = 0
) {
    val isActive: Boolean
        get() = pointAMs != null && pointBMs != null && pointBMs > pointAMs + 500L
}

enum class CrossfadeOption(val seconds: Int, val labelAr: String) {
    OFF(0, "إيقاف"),
    SHORT(2, "٢ ثانية"),
    MEDIUM(4, "٤ ثوانٍ"),
    LONG(6, "٦ ثوانٍ");

    companion object {
        fun fromSeconds(sec: Int): CrossfadeOption =
            entries.minByOrNull { kotlin.math.abs(it.seconds - sec) } ?: OFF
    }
}

@Immutable
data class AudioStudioPreferences(
    val playerSkin: AudioPlayerSkin = AudioPlayerSkin.VINYL,
    val eqPreset: AudioEqPreset = AudioEqPreset.QURAN_CLARITY,
    val bassStrength: Int = 120,
    val reverbEnabled: Boolean = false,
    val favoriteTrackIds: Set<String> = emptySet(),
    val localTracks: List<AudioTrackItem> = emptyList(),
    val totalListeningSeconds: Long = 0L,
    val customBandGainsDb: List<Float> = listOf(0f, 0f, 0f, 0f, 0f),
    val preampDb: Float = 0f,
    val autoPreamp: Boolean = true,
    val reverbPreset: MochyReverbPreset = MochyReverbPreset.OFF,
    val loudnessEnabled: Boolean = false,
    val loudnessBoostDb: Float = 3.5f,
    val loudnessCompression: Float = 0.30f,
    val spatialEnabled: Boolean = false,
    val spatialMode: MochySpatialMode = MochySpatialMode.CROSSFEED,
    val eightDEnabled: Boolean = false,
    val monoAudio: Boolean = false,
    val skipSilence: Boolean = false,
    val normalizeAudio: Boolean = true,
    val preservePitch: Boolean = true,
    val pitchSemitones: Float = 0f,
    val coverStyle: MochyCoverStyle = MochyCoverStyle.EDGE_TO_EDGE,
    val backgroundStyle: MochyBackgroundStyle = MochyBackgroundStyle.AMBIENT,
    val seekBarStyle: MochySeekBarStyle = MochySeekBarStyle.WAVY_ROUND,
    val transportLayout: MochyTransportLayout = MochyTransportLayout.CLASSIC_THREE,
    val bottomBarStyle: MochyBottomBarStyle = MochyBottomBarStyle.CARD_STACK,
    val searchHistory: List<String> = emptyList(),
    val recentTracks: List<ListeningHistoryEntry> = emptyList(),
    val customPlaylists: List<MochyPlaylist> = emptyList(),
    val savedOnlineTracks: List<AudioTrackItem> = emptyList(),
    val totalPlayCount: Int = 0,
    val dailyListenMinutes: Map<String, Int> = emptyMap(),
    val trackTunings: Map<String, TrackPlaybackTuning> = emptyMap(),
    val audioBookmarks: List<AudioBookmark> = emptyList(),
    val crossfadeSeconds: Int = 0,
    val trackResumePositionsMs: Map<String, Long> = emptyMap()
)
