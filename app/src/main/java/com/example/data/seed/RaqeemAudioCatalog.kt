package com.example.data.seed

import com.example.R
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.domain.OpenQuranRadioCatalog
import com.example.domain.SyncedTextLine
import com.example.domain.toArabicDigits

/**
 * Clean-room Islamic audio catalog for Raqeem Audio Studio:
 * - Full Surah MP3 recitations from open public Quran CDNs (mp3quran.net)
 * - 24/7 live Quran & Tafsir radio streams (qurango.net)
 * - Adhan recordings with synchronized Arabic text lines
 */
object RaqeemAudioCatalog {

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
            syncedLines = fatihaSyncedLines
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
            syncedLines = yasinSyncedLines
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
            syncedLines = rahmanSyncedLines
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
            syncedLines = mulkSyncedLines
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
            syncedLines = kahfSyncedLines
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
            )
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
            )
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
            syncedLines = ikhlasSyncedLines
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
                )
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
                syncedLines = adhanSyncedLines
            )
        }
    }

    val allBuiltInTracks: List<AudioTrackItem> by lazy {
        quranSurahTracks + liveRadioTracks + adhanTracks
    }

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
        StudioSurahReciter("maher", "ماهر المعيقلي", "https://server12.mp3quran.net/maher")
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

    /**
     * Generates all 114 full Surah MP3 tracks for a given open MP3Quran reciter so users can
     * stream or download any Surah offline for travel and shrines.
     */
    fun fullSurahTracksForReciter(reciter: StudioSurahReciter): List<AudioTrackItem> {
        return QuranCatalog.allSurahs.map { s ->
            val sss = s.number.toString().padStart(3, '0')
            AudioTrackItem(
                id = "full_${reciter.id}_$sss",
                titleAr = "سورة ${s.nameAr}",
                artistAr = reciter.nameAr,
                subtitleAr = "${if (s.isMeccan) "مكية" else "مدنية"} • ${toArabicDigits(s.ayahCount)} آية",
                category = AudioTrackCategory.QURAN_SURAH,
                streamUrl = "${reciter.serverBaseUrl}/$sss.mp3",
                artworkRes = surahArtworks[(s.number - 1) % surahArtworks.size],
                durationHintSec = (s.ayahCount * 12).coerceAtLeast(30)
            )
        }
    }

    /**
     * Resolves any built-in track or 114-Surah reciter track by ID so offline downloaded items
     * remain visible in "المحفوظات" across all 5 reciters and app restarts.
     */
    fun resolveTrackById(trackId: String): AudioTrackItem? {
        allBuiltInTracks.firstOrNull { it.id == trackId }?.let { return it }
        if (!trackId.startsWith("full_")) return null
        val parts = trackId.split('_')
        if (parts.size != 3) return null
        val reciter = studioReciters.firstOrNull { it.id == parts[1] } ?: return null
        val surahNum = parts[2].toIntOrNull()?.takeIf { it in 1..114 } ?: return null
        val s = QuranCatalog.surahByNumber(surahNum)
        val sss = surahNum.toString().padStart(3, '0')
        return AudioTrackItem(
            id = trackId,
            titleAr = "سورة ${s.nameAr}",
            artistAr = reciter.nameAr,
            subtitleAr = "${if (s.isMeccan) "مكية" else "مدنية"} • ${toArabicDigits(s.ayahCount)} آية",
            category = AudioTrackCategory.QURAN_SURAH,
            streamUrl = "${reciter.serverBaseUrl}/$sss.mp3",
            artworkRes = surahArtworks[(s.number - 1) % surahArtworks.size],
            durationHintSec = (s.ayahCount * 12).coerceAtLeast(30)
        )
    }
}
