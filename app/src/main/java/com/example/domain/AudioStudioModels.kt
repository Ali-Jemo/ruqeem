package com.example.domain

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class AudioTrackCategory(val id: String, val labelAr: String) {
    QURAN_SURAH("quran", "تلاوات السور"),
    LIVE_RADIO("radio", "إذاعات مباشرة"),
    ADHAN_MAQAM("adhan", "الأذان والمقامات"),
    LOCAL_DEVICE("local", "ملفاتي المحلية")
}

enum class AudioPlayerSkin(val id: String, val labelAr: String, val subtitleAr: String) {
    VINYL("vinyl", "قرص الفينيل", "قرص دوّار كلاسيكي مع ذراع صوتي"),
    POSTER("poster", "بوستر العتبة", "غلاف فني كامل مع إضاءة زمردية"),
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

enum class AudioEqPreset(
    val id: String,
    val labelAr: String,
    val subtitleAr: String,
    val bandGainsDb: List<Float>, // 5 normalized bands: 60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz
    val defaultBassStrength: Int, // 0..1000
    val defaultReverbEnabled: Boolean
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
        defaultReverbEnabled = true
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

@Immutable
data class SyncedTextLine(
    val fraction: Float, // 0.0f..1.0f position across track duration
    val textAr: String,
    val noteAr: String? = null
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
    val syncedLines: List<SyncedTextLine> = emptyList()
)

@Immutable
data class AudioStudioPreferences(
    val playerSkin: AudioPlayerSkin = AudioPlayerSkin.VINYL,
    val eqPreset: AudioEqPreset = AudioEqPreset.QURAN_CLARITY,
    val bassStrength: Int = 120,
    val reverbEnabled: Boolean = false,
    val favoriteTrackIds: Set<String> = emptySet(),
    val localTracks: List<AudioTrackItem> = emptyList(),
    val totalListeningSeconds: Long = 0L
)
