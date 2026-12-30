package com.example.data.seed

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R
import com.example.data.local.OfflineQuranStore
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.domain.OpenQuranRadioCatalog
import com.example.domain.SyncedTextLine
import com.example.domain.toArabicDigits
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

typealias MochyMoodCategory = RaqeemAudioCatalog.MochyMoodCategory
typealias CuratedMixCollection = RaqeemAudioCatalog.CuratedMixCollection

/**
 * Clean-room Islamic audio catalog for Raqeem Audio Studio:
 * - Full Surah MP3 recitations from open public Quran CDNs (mp3quran.net) across all 7 reciters
 * - 24/7 live Quran & Tafsir radio streams (qurango.net)
 * - Adhan recordings with synchronized Arabic text lines
 * - Mochy-style Arabic discovery moods & curated spiritual mixes
 */
object RaqeemAudioCatalog {

    @Immutable
    data class MochyMoodCategory(
        val id: String,
        val titleAr: String,
        val subtitleAr: String,
        val query: String,
        val accentHex: Long,
        @DrawableRes val artworkRes: Int,
        val isLocalFilter: Boolean = false
    )

    @Immutable
    data class CuratedMixCollection(
        val id: String,
        val titleAr: String,
        val subtitleAr: String,
        @DrawableRes val artworkRes: Int,
        val tracks: List<AudioTrackItem>
    )

    private val fatihaSyncedLines = listOf(
        SyncedTextLine(0.00f, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "الآية ١"),
        SyncedTextLine(0.14f, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الآية ٢"),
        SyncedTextLine(0.28f, "الرَّحْمَٰنِ الرَّحِيمِ", "الآية ٣"),
        SyncedTextLine(0.42f, "مَالِكِ يَوْمِ الدِّينِ", "الآية ٤"),
        SyncedTextLine(0.56f, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "الآية ٥"),
        SyncedTextLine(0.70f, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "الآية ٦"),
        SyncedTextLine(0.84f, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "الآية ٧")
    )

    private val yasinSyncedLines = listOf(
        SyncedTextLine(0.00f, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ يس ۝ وَالْقُرْآنِ الْحَكِيمِ", "مطلع سورة يس"),
        SyncedTextLine(0.12f, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ ۝ عَلَىٰ صِرَاطٍ مُّسْتَقِيمٍ", "آية ٣ - ٤"),
        SyncedTextLine(0.25f, "تَنزِيلَ الْعَزِيزِ الرَّحِيمِ ۝ لِتُنذِرَ قَوْمًا مَّا أُنذِرَ آبَاؤُهُمْ", "آية ٥ - ٦"),
        SyncedTextLine(0.40f, "وَجَاءَ مِنْ أَقْصَى الْمَدِينَةِ رَجُلٌ يَسْعَىٰ قَالَ يَا قَوْمِ اتَّبِعُوا الْمُرْسَلِينَ", "آية ٢٠"),
        SyncedTextLine(0.55f, "وَآيَةٌ لَّهُمُ اللَّيْلُ نَسْلَخُ مِنْهُ النَّهَارَ فَإِذَا هُم مُّظْلِمُونَ", "آية ٣٧"),
        SyncedTextLine(0.70f, "سَلَامٌ قَوْلًا مِّن رَّبٍّ رَّحِيمٍ", "آية ٥٨"),
        SyncedTextLine(0.84f, "إِنَّمَا أَمْرُهُ إِذَا أَرَادَ شَيْئًا أَن يَقُولَ لَهُ كُن فَيَكُونُ", "آية ٨٢"),
        SyncedTextLine(0.93f, "فَسُبْحَانَ الَّذِي بِيَدِهِ مَلَكُوتُ كُلِّ شَيْءٍ وَإِلَيْهِ تُرْجَعُونَ", "ختام السورة")
    )

    private val rahmanSyncedLines = listOf(
        SyncedTextLine(0.00f, "الرَّحْمَٰنُ ۝ عَلَّمَ الْقُرْآنَ ۝ خَلَقَ الْإِنسَانَ ۝ عَلَّمَهُ الْبَيَانَ", "آية ١ - ٤"),
        SyncedTextLine(0.18f, "الشَّمْسُ وَالْقَمَرُ بِحُسْبَانٍ ۝ وَالنَّجْمُ وَالشَّجَرُ يَسْجُدَانِ", "آية ٥ - ٦"),
        SyncedTextLine(0.35f, "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "الآية المتكررة"),
        SyncedTextLine(0.52f, "كُلُّ مَنْ عَلَيْهَا فَانٍ ۝ وَيَبْقَىٰ وَجْهُ رَبِّكَ ذُو الْجَلَالِ وَالْإِكْرَامِ", "آية ٢٦ - ٢٧"),
        SyncedTextLine(0.70f, "هَلْ جَزَاءُ الْإِحْسَانِ إِلَّا الْإِحْسَانُ", "آية ٦٠"),
        SyncedTextLine(0.88f, "تَبَارَكَ اسْمُ رَبِّكَ ذِي الْجَلَالِ وَالْإِكْرَامِ", "ختام السورة")
    )

    private val mulkSyncedLines = listOf(
        SyncedTextLine(0.00f, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "الآية ١"),
        SyncedTextLine(0.16f, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا", "الآية ٢"),
        SyncedTextLine(0.36f, "الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا", "الآية ٣"),
        SyncedTextLine(0.56f, "هُوَ الَّذِي جَعَلَ لَكُمُ الْأَرْضَ ذَلُولًا فَامْشُوا فِي مَنَاكِبِهَا", "الآية ١٥"),
        SyncedTextLine(0.76f, "قُلْ هُوَ الرَّحْمَٰنُ آمَنَّا بِهِ وَعَلَيْهِ تَوَكَّلْنَا", "الآية ٢٩"),
        SyncedTextLine(0.90f, "قُلْ أَرَأَيْتُمْ إِنْ أَصْبَحَ مَاؤُكُمْ غَوْرًا فَمَن يَأْتِيكُم بِمَاءٍ مَّعِينٍ", "الآية ٣٠")
    )

    private val kahfSyncedLines = listOf(
        SyncedTextLine(0.00f, "الْحَمْدُ لِلَّهِ الَّذِي أَنزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَل لَّهُ عِوَجَا", "الآية ١"),
        SyncedTextLine(0.20f, "إِذْ أَوَى الْفِتْيَةُ إِلَى الْكَهْفِ فَقَالُوا رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً", "الآية ١٠"),
        SyncedTextLine(0.42f, "الْمَالُ وَالْبَنُونَ زِينَةُ الْحَيَاةِ الدُّنْيَا وَالْبَاقِيَاتُ الصَّالِحَاتُ خَيْرٌ عِندَ رَبِّكَ", "الآية ٤٦"),
        SyncedTextLine(0.65f, "فَوَجَدَا عَبْدًا مِّنْ عِبَادِنَا آتَيْنَاهُ رَحْمَةً مِّنْ عِندِنَا", "الآية ٦٥"),
        SyncedTextLine(0.86f, "قُلْ إِنَّمَا أَنَا بَشَرٌ مِّثْلُكُمْ يُوحَىٰ إِلَيَّ أَنَّمَا إِلَٰهُكُمْ إِلَٰهٌ وَاحِدٌ", "ختام السورة")
    )

    private val ikhlasSyncedLines = listOf(
        SyncedTextLine(0.00f, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "البسملة"),
        SyncedTextLine(0.20f, "قُلْ هُوَ اللَّهُ أَحَدٌ", "الآية ١"),
        SyncedTextLine(0.42f, "اللَّهُ الصَّمَدُ", "الآية ٢"),
        SyncedTextLine(0.65f, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "الآية ٣"),
        SyncedTextLine(0.84f, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "الآية ٤")
    )

    private val adhanSyncedLines = listOf(
        SyncedTextLine(0.00f, "اللَّهُ أَكْبَرُ • اللَّهُ أَكْبَرُ", "التكبير"),
        SyncedTextLine(0.18f, "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ", "الشهادة الأولى"),
        SyncedTextLine(0.36f, "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ", "الشهادة الثانية"),
        SyncedTextLine(0.54f, "حَيَّ عَلَى الصَّلَاةِ • حَيَّ عَلَى الْفَلَاحِ", "النداء للفلاح"),
        SyncedTextLine(0.74f, "حَيَّ عَلَى خَيْرِ الْعَمَلِ", "خير العمل"),
        SyncedTextLine(0.88f, "اللَّهُ أَكْبَرُ • لَا إِلَٰهَ إِلَّا اللَّهُ", "الختام")
    )

    val quranSurahTracks: List<AudioTrackItem> = listOf(
        AudioTrackItem(
            id = "surah_fatiha_abdulbasit",
            titleAr = "سورة الفاتحة — تلاوة خاشعة",
            artistAr = "عبد الباسط عبد الصمد",
            subtitleAr = "المصحف المرتل • ٧ آيات",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "https://server7.mp3quran.net/basit/001.mp3",
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            durationHintSec = 52,
            syncedLines = fatihaSyncedLines,
            albumAr = "المصحف المرتل — عبد الباسط عبد الصمد",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = 1
        ),
        AudioTrackItem(
            id = "surah_yasin_minshawi",
            titleAr = "سورة يس — قلب القرآن",
            artistAr = "محمد صديق المنشاوي",
            subtitleAr = "تلاوة مرتلة كاملة • ٨٣ آية",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "https://server10.mp3quran.net/minsh/036.mp3",
            artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
            durationHintSec = 940,
            syncedLines = yasinSyncedLines,
            albumAr = "المصحف المرتل — محمد صديق المنشاوي",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = 36
        ),
        AudioTrackItem(
            id = "surah_rahman_abdulbasit",
            titleAr = "سورة الرحمن — عروس القرآن",
            artistAr = "عبد الباسط عبد الصمد",
            subtitleAr = "المصحف المرتل • ٧٨ آية",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "https://server7.mp3quran.net/basit/055.mp3",
            artworkRes = R.drawable.img_ziyarat_abbas_1798554791690,
            durationHintSec = 780,
            syncedLines = rahmanSyncedLines,
            albumAr = "المصحف المرتل — عبد الباسط عبد الصمد",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = 55
        ),
        AudioTrackItem(
            id = "surah_mulk_alafasy",
            titleAr = "سورة الملك — المنجية قبل النوم",
            artistAr = "مشاري راشد العفاسي",
            subtitleAr = "تلاوة هادئة لليل • ٣٠ آية",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "https://server8.mp3quran.net/afs/067.mp3",
            artworkRes = R.drawable.img_block_night_sky_1798548561786,
            durationHintSec = 540,
            syncedLines = mulkSyncedLines,
            albumAr = "المصحف المرتل — مشاري راشد العفاسي",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = 67
        ),
        AudioTrackItem(
            id = "surah_kahf_maher",
            titleAr = "سورة الكهف — نور يوم الجمعة",
            artistAr = "ماهر المعيقلي",
            subtitleAr = "تلاوة كاملة • ١١٠ آيات",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "https://server12.mp3quran.net/maher/018.mp3",
            artworkRes = R.drawable.img_wallpaper_kaaba_1798542810704,
            durationHintSec = 1680,
            syncedLines = kahfSyncedLines,
            albumAr = "المصحف المرتل — ماهر المعيقلي",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = 18
        ),
        AudioTrackItem(
            id = "surah_waqiah_husary",
            titleAr = "سورة الواقعة — سورة الرزق والبركة",
            artistAr = "محمود خليل الحصري",
            subtitleAr = "المصحف المرتل • ٩٦ آية",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "https://server13.mp3quran.net/husr/056.mp3",
            artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
            durationHintSec = 720,
            syncedLines = listOf(
                SyncedTextLine(0.00f, "إِذَا وَقَعَتِ الْوَاقِعَةُ ۝ لَيْسَ لِوَقْعَتِهَا كَاذِبَةٌ", "آية ١ - ٢"),
                SyncedTextLine(0.25f, "وَالسَّابِقُونَ السَّابِقُونَ ۝ أُولَٰئِكَ الْمُقَرَّبُونَ", "آية ١٠ - ١١"),
                SyncedTextLine(0.55f, "إِنَّهُ لَقُرْآنٌ كَرِيمٌ ۝ فِي كِتَابٍ مَّكْنُونٍ", "آية ٧٧ - ٧٨"),
                SyncedTextLine(0.82f, "فَسَبِّحْ بِاسْمِ رَبِّكَ الْعَظِيمِ", "ختام السورة")
            ),
            albumAr = "المصحف المرتل — محمود خليل الحصري",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = 56
        ),
        AudioTrackItem(
            id = "surah_maryam_minshawi",
            titleAr = "سورة مريم — تلاوة وجدانية",
            artistAr = "محمد صديق المنشاوي",
            subtitleAr = "المصحف المرتل • ٩٨ آية",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "https://server10.mp3quran.net/minsh/019.mp3",
            artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
            durationHintSec = 1080,
            syncedLines = listOf(
                SyncedTextLine(0.00f, "كهيعص ۝ ذِكْرُ رَحْمَتِ رَبِّكَ عَبْدَهُ زَكَرِيَّا", "آية ١ - ٢"),
                SyncedTextLine(0.35f, "قَالَ إِنِّي عَبْدُ اللَّهِ آتَانِيَ الْكِتَابَ وَجَعَلَنِي نَبِيًّا", "آية ٣٠"),
                SyncedTextLine(0.75f, "إِنَّ الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ سَيَجْعَلُ لَهُمُ الرَّحْمَٰنُ وُدًّا", "آية ٩٦")
            ),
            albumAr = "المصحف المرتل — محمد صديق المنشاوي",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = 19
        ),
        AudioTrackItem(
            id = "surah_ikhlas_husary",
            titleAr = "سورة الإخلاص — ثلث القرآن",
            artistAr = "محمود خليل الحصري",
            subtitleAr = "تجويد متقن • ٤ آيات",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "https://server13.mp3quran.net/husr/112.mp3",
            artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
            durationHintSec = 24,
            syncedLines = ikhlasSyncedLines,
            albumAr = "المصحف المرتل — محمود خليل الحصري",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = 112
        )
    )

    val liveRadioTracks: List<AudioTrackItem> by lazy {
        val artworks = listOf(
            R.drawable.img_wallpaper_quran_1798542812053,
            R.drawable.img_wallpaper_shrine_1798542814551,
            R.drawable.img_wallpaper_kaaba_1798542810704,
            R.drawable.img_ziyarat_abbas_1798554791690,
            R.drawable.img_ziyarat_najaf_1798554791110,
            R.drawable.img_hero_sanctuary_1798542810713
        )
        OpenQuranRadioCatalog.stations.mapIndexed { idx, station ->
            AudioTrackItem(
                id = station.id,
                titleAr = station.titleAr,
                artistAr = "بث إذاعي مباشر ٢٤/٧",
                subtitleAr = station.subtitleAr,
                category = AudioTrackCategory.LIVE_RADIO,
                streamUrl = station.streamUrl,
                artworkRes = artworks[idx % artworks.size],
                isLiveStream = true,
                syncedLines = listOf(
                    SyncedTextLine(0.0f, "بث قرآني مباشر على مدار الساعة — استمع بخشوع وطمأنينة", "بث حي")
                ),
                codecBadge = "LIVE",
                sourceTag = "raqeem"
            )
        }
    }

    val adhanTracks: List<AudioTrackItem> by lazy {
        val artworks = listOf(
            R.drawable.img_ziyarat_abbas_1798554791690,
            R.drawable.img_wallpaper_kaaba_1798542810704,
            R.drawable.img_ziyarat_najaf_1798554791110,
            R.drawable.img_wallpaper_shrine_1798542814551
        )
        RaqeemStaticData.muezzins.mapIndexed { idx, m ->
            AudioTrackItem(
                id = "studio_adhan_${m.id}",
                titleAr = "أذان ${m.nameAr}",
                artistAr = m.originAr,
                subtitleAr = "صوت الأذان الشريف",
                category = AudioTrackCategory.ADHAN_MAQAM,
                streamUrl = m.previewStreamUrl,
                artworkRes = artworks[idx % artworks.size],
                durationHintSec = 180,
                syncedLines = adhanSyncedLines,
                codecBadge = "MP3",
                sourceTag = "raqeem"
            )
        }
    }

    val allBuiltInTracks: List<AudioTrackItem> by lazy {
        quranSurahTracks + liveRadioTracks + adhanTracks
    }

    @Immutable
    data class StudioSurahReciter(
        val id: String,
        val nameAr: String,
        val serverBaseUrl: String
    )

    val studioReciters: List<StudioSurahReciter> = listOf(
        StudioSurahReciter("basit", "عبد الباسط عبد الصمد", "https://server7.mp3quran.net/basit"),
        StudioSurahReciter("minsh", "محمد صديق المنشاوي", "https://server10.mp3quran.net/minsh"),
        StudioSurahReciter("afs", "مشاري راشد العفاسي", "https://server8.mp3quran.net/afs"),
        StudioSurahReciter("husr", "محمود خليل الحصري", "https://server13.mp3quran.net/husr"),
        StudioSurahReciter("maher", "ماهر المعيقلي", "https://server12.mp3quran.net/maher"),
        StudioSurahReciter("sds", "عبد الرحمن السديس", "https://server11.mp3quran.net/sds"),
        StudioSurahReciter("shur", "سعود الشريم", "https://server7.mp3quran.net/shur")
    )

    private val surahArtworks = listOf(
        R.drawable.img_wallpaper_quran_1798542812053,
        R.drawable.img_wallpaper_shrine_1798542814551,
        R.drawable.img_ziyarat_abbas_1798554791690,
        R.drawable.img_block_night_sky_1798548561786,
        R.drawable.img_wallpaper_kaaba_1798542810704,
        R.drawable.img_ziyarat_najaf_1798554791110,
        R.drawable.img_ziyarat_samarra_1798554793819,
        R.drawable.img_hero_sanctuary_1798542810713
    )

    private val reciterTracksCache = ConcurrentHashMap<StudioSurahReciter, List<AudioTrackItem>>()

    /**
     * Generates all 114 full Surah MP3 tracks for a given open MP3Quran reciter so users can
     * stream or download any Surah offline for travel and shrines.
     */
    fun fullSurahTracksForReciter(reciter: StudioSurahReciter): List<AudioTrackItem> {
        return reciterTracksCache.getOrPut(reciter) {
            QuranCatalog.allSurahs.map { s ->
                buildFullSurahTrack(reciter, s.number)
            }
        }
    }

    private fun buildFullSurahTrack(reciter: StudioSurahReciter, surahNumber: Int): AudioTrackItem {
        val s = QuranCatalog.surahByNumber(surahNumber)
        val sss = s.number.toString().padStart(3, '0')
        return AudioTrackItem(
            id = "full_${reciter.id}_$sss",
            titleAr = "سورة ${s.nameAr}",
            artistAr = reciter.nameAr,
            subtitleAr = "${if (s.isMeccan) "مكية" else "مدنية"} • ${toArabicDigits(s.ayahCount)} آية",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "${reciter.serverBaseUrl}/$sss.mp3",
            artworkRes = surahArtworks[(s.number - 1) % surahArtworks.size],
            durationHintSec = (s.ayahCount * 12).coerceAtLeast(30),
            albumAr = "المصحف المرتل — ${reciter.nameAr}",
            codecBadge = "MP3",
            bitrateKbps = 128,
            sourceTag = "raqeem",
            surahNumber = s.number
        )
    }

    /**
     * Resolves any built-in track or 114-Surah reciter track by ID so offline downloaded items
     * remain visible in "المحفوظات" across all 7 reciters and app restarts.
     */
    fun resolveTrackById(trackId: String): AudioTrackItem? {
        allBuiltInTracks.firstOrNull { it.id == trackId }?.let { return it }
        if (!trackId.startsWith("full_")) return null
        val parts = trackId.split('_')
        if (parts.size != 3) return null
        val reciter = studioReciters.firstOrNull { it.id == parts[1] } ?: return null
        val surahNum = parts[2].toIntOrNull()?.takeIf { it in 1..114 } ?: return null
        return buildFullSurahTrack(reciter, surahNum)
    }

    /**
     * Mochy-style discovery mood & genre tiles tailored for Arabic spiritual & serene listening.
     */
    val browseMoods: List<MochyMoodCategory> = listOf(
        MochyMoodCategory(
            id = "mood_quran",
            titleAr = "القرآن الكريم",
            subtitleAr = "المصحف المرتل الكامل لـ ٧ قراء",
            query = "تلاوة القرآن الكريم",
            accentHex = 0xFF0E7C66L,
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            isLocalFilter = true
        ),
        MochyMoodCategory(
            id = "mood_khushu",
            titleAr = "تلاوات خاشعة",
            subtitleAr = "تلاوات روحانية ومؤثرة للقلب",
            query = "تلاوة خاشعة مبكية قرآن كريم",
            accentHex = 0xFF1D4E89L,
            artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_dua",
            titleAr = "أدعية ومناجاة",
            subtitleAr = "دعاء كميل والصباح والتوسل",
            query = "دعاء كميل مناجاة بصوت خاشع",
            accentHex = 0xFF6B3FA0L,
            artworkRes = R.drawable.img_ziyarat_abbas_1798554791690,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_latmiyat",
            titleAr = "لطميات ومجالس",
            subtitleAr = "قصائد حسينية ومجالس عزاء",
            query = "لطميات حسينية قصائد عزاء",
            accentHex = 0xFF8B1E3FL,
            artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_nasheed",
            titleAr = "أناشيد إسلامية",
            subtitleAr = "مدائح نبوية وأناشيد هادفة",
            query = "أناشيد إسلامية روحانية",
            accentHex = 0xFFB87333L,
            artworkRes = R.drawable.img_wallpaper_kaaba_1798542810704,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_adhan",
            titleAr = "أذان ومقامات",
            subtitleAr = "أصوات الحرمين والعتبات المقدسة",
            query = "أذان الحرمين والعتبات المقدسة",
            accentHex = 0xFF0A5C5AL,
            artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
            isLocalFilter = true
        ),
        MochyMoodCategory(
            id = "mood_radio",
            titleAr = "إذاعات مباشرة",
            subtitleAr = "بث قرآني وتفسير حي ٢٤/٧",
            query = "إذاعة القرآن الكريم بث مباشر",
            accentHex = 0xFFC0392BL,
            artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
            isLocalFilter = true
        ),
        MochyMoodCategory(
            id = "mood_sleep",
            titleAr = "سكينة قبل النوم",
            subtitleAr = "سورة الملك وتلاوات هادئة لليل",
            query = "تلاوة هادئة للنوم سورة الملك",
            accentHex = 0xFF1F2A56L,
            artworkRes = R.drawable.img_block_night_sky_1798548561786,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_lectures",
            titleAr = "محاضرات دينية",
            subtitleAr = "دروس إيمانية وتدبر ومواعظ",
            query = "محاضرات دينية هادئة تدبر القرآن",
            accentHex = 0xFF3E6B48L,
            artworkRes = R.drawable.img_ziyarat_arbaeen_1798554792633,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_focus",
            titleAr = "موسيقى هادئة للتركيز",
            subtitleAr = "أصوات طبيعية هادئة للمذاكرة والتأمل",
            query = "أصوات طبيعة وموسيقى هادئة للتركيز",
            accentHex = 0xFF2D5F7CL,
            artworkRes = R.drawable.img_block_night_sky_1798548561786,
            isLocalFilter = false
        )
    )

    /**
     * Curated instant-play spiritual mixes built from Raqeem's 7-reciter catalog, Adhan, and 24/7 radio.
     */
    val curatedMixes: List<CuratedMixCollection> by lazy {
        val basit = studioReciters[0]
        val minsh = studioReciters[1]
        val afs = studioReciters[2]
        val husr = studioReciters[3]
        val maher = studioReciters[4]
        val sds = studioReciters[5]
        val shur = studioReciters[6]

        listOf(
            CuratedMixCollection(
                id = "mix_fajr",
                titleAr = "سكينة الفجر",
                subtitleAr = "تلاوات مباركة لبداية اليوم بانشراح",
                artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                tracks = listOf(
                    quranSurahTracks[0], // الفاتحة - عبد الباسط
                    quranSurahTracks[1], // يس - المنشاوي
                    quranSurahTracks[2], // الرحمن - عبد الباسط
                    buildFullSurahTrack(basit, 89), // الفجر
                    buildFullSurahTrack(minsh, 93), // الضحى
                    buildFullSurahTrack(afs, 94) // الشرح
                )
            ),
            CuratedMixCollection(
                id = "mix_sleep",
                titleAr = "تلاوات قبل النوم",
                subtitleAr = "سكينة وهدوء وطمأنينة قبل المنام",
                artworkRes = R.drawable.img_block_night_sky_1798548561786,
                tracks = listOf(
                    quranSurahTracks[3], // الملك - العفاسي
                    buildFullSurahTrack(afs, 32), // السجدة
                    buildFullSurahTrack(maher, 56), // الواقعة
                    buildFullSurahTrack(husr, 112), // الإخلاص
                    buildFullSurahTrack(husr, 113), // الفلق
                    buildFullSurahTrack(husr, 114) // الناس
                )
            ),
            CuratedMixCollection(
                id = "mix_friday",
                titleAr = "نور يوم الجمعة",
                subtitleAr = "سورة الكهف والجمعة والواقعة",
                artworkRes = R.drawable.img_wallpaper_kaaba_1798542810704,
                tracks = listOf(
                    quranSurahTracks[4], // الكهف - ماهر
                    buildFullSurahTrack(maher, 62), // الجمعة - ماهر
                    buildFullSurahTrack(sds, 62), // الجمعة - السديس
                    buildFullSurahTrack(shur, 18), // الكهف - الشريم
                    quranSurahTracks[5] // الواقعة - الحصري
                )
            ),
            CuratedMixCollection(
                id = "mix_sanctuaries",
                titleAr = "أصوات الحرمين والعتبات",
                subtitleAr = "أذان المآذن الشريفة وتلاوات الحرمين",
                artworkRes = R.drawable.img_ziyarat_abbas_1798554791690,
                tracks = adhanTracks + listOf(
                    buildFullSurahTrack(sds, 1),
                    buildFullSurahTrack(shur, 36),
                    buildFullSurahTrack(maher, 55)
                )
            ),
            CuratedMixCollection(
                id = "mix_radio_247",
                titleAr = "إذاعات القرآن ٢٤/٧",
                subtitleAr = "بث قرآني وتفسير متواصل دون انقطاع",
                artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
                tracks = liveRadioTracks
            )
        )
    }

    private val featuredSurahNumbersForReciter = listOf(1, 36, 55, 67, 18, 56, 19, 2, 12, 32, 78, 112)

    private val normalizedReciters: List<Pair<StudioSurahReciter, String>> by lazy {
        studioReciters.map { rec ->
            rec to OfflineQuranStore.normalizeArabicForSearch(rec.nameAr).lowercase(Locale.ROOT)
        }
    }

    private data class IndexedSurah(
        val number: Int,
        val normAr: String,
        val normWithPrefix: String,
        val normEn: String
    )

    private val indexedSurahs: List<IndexedSurah> by lazy {
        QuranCatalog.allSurahs.map { s ->
            val normAr = OfflineQuranStore.normalizeArabicForSearch(s.nameAr).lowercase(Locale.ROOT)
            IndexedSurah(
                number = s.number,
                normAr = normAr,
                normWithPrefix = "سوره $normAr",
                normEn = s.nameEn.lowercase(Locale.ROOT).replace("'", "").replace("-", " ")
            )
        }
    }

    /**
     * Searches across all 7 reciters × 114 Surahs (798 full recitations) with Arabic
     * diacritic-insensitive matching, English transliteration support, and numeric Surah lookup.
     */
    fun searchAllRecitersSurahs(normalizedQuery: String, limit: Int = 30): List<AudioTrackItem> {
        val norm = OfflineQuranStore.normalizeArabicForSearch(normalizedQuery).lowercase(Locale.ROOT)
        if (norm.isBlank()) return emptyList()
        val safeLimit = limit.coerceIn(1, 120)

        val asciiDigits = toAsciiDigits(norm)
        val numericSurah = asciiDigits.toIntOrNull()?.takeIf { it in 1..114 }

        val rawTokens = norm.split(' ').filter { it.isNotBlank() && it != "سوره" && it != "سورة" }
        val queryWithoutSurah = rawTokens.joinToString(" ")

        // Detect reciters matched by query tokens
        val matchedReciters = normalizedReciters.filter { (rec, recNorm) ->
            recNorm.contains(norm) ||
                rec.id.equals(norm, ignoreCase = true) ||
                rawTokens.any { tok -> tok.length >= 2 && recNorm.contains(tok) }
        }

        // Detect surahs matched by query tokens or surah number
        val matchedSurahs = ArrayList<Pair<IndexedSurah, Int>>()
        for (s in indexedSurahs) {
            var score = 0
            if (numericSurah != null && s.number == numericSurah) {
                score = 120
            } else if (s.normAr == norm || s.normWithPrefix == norm || (queryWithoutSurah.isNotEmpty() && s.normAr == queryWithoutSurah)) {
                score = 110
            } else if (s.normAr.startsWith(norm) || (queryWithoutSurah.isNotEmpty() && s.normAr.startsWith(queryWithoutSurah))) {
                score = 85
            } else if (s.normEn == norm || s.normEn.contains(norm)) {
                score = 75
            } else if (s.normAr.contains(norm) || (queryWithoutSurah.isNotEmpty() && s.normAr.contains(queryWithoutSurah))) {
                score = 65
            } else if (rawTokens.isNotEmpty()) {
                val surahTokenHit = rawTokens.any { tok ->
                    tok.length >= 2 && (s.normAr == tok || s.normAr.startsWith(tok) || s.normAr.contains(tok) || s.normEn.contains(tok))
                }
                if (surahTokenHit) score = 55
            }
            if (score > 0) {
                matchedSurahs.add(s to score)
            }
        }
        matchedSurahs.sortByDescending { it.second }

        val results = ArrayList<AudioTrackItem>(safeLimit)
        val seenIds = HashSet<String>(safeLimit * 2)

        fun addTrack(reciter: StudioSurahReciter, surahNumber: Int) {
            if (results.size >= safeLimit) return
            val track = buildFullSurahTrack(reciter, surahNumber)
            if (seenIds.add(track.id)) {
                results.add(track)
            }
        }

        when {
            // Combined Surah + Reciter query (e.g., "المنشاوي يس" or "سورة الملك العفاسي")
            matchedSurahs.isNotEmpty() && matchedReciters.isNotEmpty() -> {
                for ((surah, _) in matchedSurahs) {
                    for ((rec, _) in matchedReciters) {
                        addTrack(rec, surah.number)
                    }
                }
                // Fill remaining slots with other reciters for the top matched surah
                val topSurah = matchedSurahs.first().first
                for (rec in studioReciters) {
                    addTrack(rec, topSurah.number)
                }
            }

            // Surah query -> expose across all 7 reciters
            matchedSurahs.isNotEmpty() -> {
                for ((surah, _) in matchedSurahs) {
                    for (rec in studioReciters) {
                        addTrack(rec, surah.number)
                    }
                    if (results.size >= safeLimit) break
                }
            }

            // Reciter query -> expose featured Surahs first, then sequential Surahs
            matchedReciters.isNotEmpty() -> {
                for ((rec, _) in matchedReciters) {
                    for (sNum in featuredSurahNumbersForReciter) {
                        addTrack(rec, sNum)
                    }
                }
                if (results.size < safeLimit) {
                    val primaryRec = matchedReciters.first().first
                    for (sNum in 1..114) {
                        addTrack(primaryRec, sNum)
                        if (results.size >= safeLimit) break
                    }
                }
            }

            // Generic "سورة" or "القرآن" query -> return popular recitations across reciters
            norm == "سوره" || norm == "سورة" || norm.contains("قران") -> {
                for (sNum in featuredSurahNumbersForReciter) {
                    for (rec in studioReciters.take(3)) {
                        addTrack(rec, sNum)
                    }
                }
            }
        }

        return results
    }

    /**
     * Convenience alias accepting raw (un-normalized) user queries.
     */
    fun allRecitersSurahSearch(query: String, limit: Int = 30): List<AudioTrackItem> =
        searchAllRecitersSurahs(OfflineQuranStore.normalizeArabicForSearch(query), limit)

    private fun toAsciiDigits(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }
}
