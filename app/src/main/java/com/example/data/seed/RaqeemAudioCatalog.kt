package com.example.data.seed

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R
import com.example.data.local.OfflineQuranStore
import com.example.domain.AudioTrackCategory
import com.example.domain.AudioTrackItem
import com.example.domain.DailyAmalPlan
import com.example.domain.DuaItem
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
            surahNumber = 1,
            fallbackStreamUrl = "mochy://search/سورة الفاتحة عبد الباسط عبد الصمد"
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
            surahNumber = 36,
            fallbackStreamUrl = "mochy://search/سورة يس محمد صديق المنشاوي"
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
            surahNumber = 55,
            fallbackStreamUrl = "mochy://search/سورة الرحمن عبد الباسط عبد الصمد"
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
            surahNumber = 67,
            fallbackStreamUrl = "mochy://search/سورة الملك مشاري العفاسي"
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
            surahNumber = 18,
            fallbackStreamUrl = "mochy://search/سورة الكهف ماهر المعيقلي"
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

    private fun syncedLinesFromDua(duaId: String): List<SyncedTextLine> {
        val dua = DuasCatalog.duaById(duaId) ?: return emptyList()
        val chunks = dua.contentAr
            .split("\n\n", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (chunks.isEmpty()) return emptyList()
        val total = chunks.size.coerceAtLeast(1)
        return chunks.mapIndexed { idx, line ->
            val progress = (idx.toFloat() / total.toFloat()).coerceIn(0f, 0.94f)
            SyncedTextLine(
                fraction = progress,
                textAr = line,
                noteAr = "مقطع ${toArabicDigits(idx + 1)}"
            )
        }
    }

    val duaZiyaratTracks: List<AudioTrackItem> by lazy {
        listOf(
            AudioTrackItem(
                id = "audio_dua_kumayl",
                titleAr = "دعاء كميل بن زياد",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "ليلة الجمعة • مرتبط بنص الدعاء الكامل",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء كميل أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء كميل بصوت خاشع كامل",
                artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
                durationHintSec = 980,
                syncedLines = syncedLinesFromDua("dua_kumayl"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_kumayl"
            ),
            AudioTrackItem(
                id = "audio_ziyarat_ashura",
                titleAr = "زيارة عاشوراء المباركة",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "العتبة الحسينية • مرتبط بنص الزيارة",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/زيارة عاشوراء أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/زيارة عاشوراء ميثم التمار",
                artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
                durationHintSec = 780,
                syncedLines = syncedLinesFromDua("ziyarat_ashura"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "ziyarat_ashura"
            ),
            AudioTrackItem(
                id = "audio_dua_sabah",
                titleAr = "دعاء الصباح — الإمام علي (ع)",
                artistAr = "ميثم التمار",
                subtitleAr = "بعد صلاة الفجر • مرتبط بنص الدعاء",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء الصباح ميثم التمار",
                fallbackStreamUrl = "mochy://search/دعاء الصباح أباذر الحلواجي",
                artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
                durationHintSec = 520,
                syncedLines = syncedLinesFromDua("dua_sabah"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_sabah"
            ),
            AudioTrackItem(
                id = "audio_dua_tawassul",
                titleAr = "دعاء التوسل",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "ليلة الأربعاء • مرتبط بنص الدعاء",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء التوسل أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء التوسل باسم الكربلائي",
                artworkRes = R.drawable.img_ziyarat_abbas_1798554791690,
                durationHintSec = 640,
                syncedLines = syncedLinesFromDua("dua_tawassul"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_tawassul"
            ),
            AudioTrackItem(
                id = "audio_dua_ahd",
                titleAr = "دعاء العهد",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "أذكار الصباح وتجديد العهد",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء العهد أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء العهد ميثم التمار",
                artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
                durationHintSec = 420,
                syncedLines = syncedLinesFromDua("dua_ahd"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_ahd"
            ),
            AudioTrackItem(
                id = "audio_dua_faraj",
                titleAr = "دعاء الفرج (إلهي عظم البلاء)",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "تفريج الكروب وتعجيل الفرج",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء الفرج الهي عظم البلاء أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء الفرج بصوت خاشع",
                artworkRes = R.drawable.img_block_night_sky_1798548561786,
                durationHintSec = 260,
                syncedLines = syncedLinesFromDua("dua_faraj"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_faraj"
            ),
            AudioTrackItem(
                id = "audio_dua_nudbah",
                titleAr = "دعاء الندبة",
                artistAr = "مهدي سماواتي",
                subtitleAr = "صباح يوم الجمعة والأعياد",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء الندبة مهدي سماواتي",
                fallbackStreamUrl = "mochy://search/دعاء الندبة أباذر الحلواجي",
                artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
                durationHintSec = 1080,
                syncedLines = syncedLinesFromDua("dua_nudbah"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_nudbah"
            ),
            AudioTrackItem(
                id = "audio_dua_simat",
                titleAr = "دعاء السمات",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "آخر ساعة من نهار الجمعة",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء السمات أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء السمات ميثم التمار",
                artworkRes = R.drawable.img_wallpaper_kaaba_1798542810704,
                durationHintSec = 540,
                syncedLines = syncedLinesFromDua("dua_simat"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_simat"
            ),
            AudioTrackItem(
                id = "audio_ziyarat_warith",
                titleAr = "زيارة وارث",
                artistAr = "ميثم التمار",
                subtitleAr = "الحائر الحسيني • ليلة الجمعة",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/زيارة وارث ميثم التمار",
                fallbackStreamUrl = "mochy://search/زيارة وارث أباذر الحلواجي",
                artworkRes = R.drawable.img_ziyarat_arbaeen_1798554792633,
                durationHintSec = 480,
                syncedLines = syncedLinesFromDua("ziyarat_warith"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "ziyarat_warith"
            ),
            AudioTrackItem(
                id = "audio_ziyarat_amin_allah",
                titleAr = "زيارة أمين الله",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "النجف الأشرف • العتبة العلوية",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/زيارة أمين الله أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/زيارة أمين الله ميثم التمار",
                artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
                durationHintSec = 390,
                syncedLines = syncedLinesFromDua("ziyarat_amin_allah"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "ziyarat_amin_allah"
            ),
            AudioTrackItem(
                id = "audio_ziyarat_al_yasin",
                titleAr = "زيارة آل ياسين",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "السلام على صاحب العصر والزمان",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/زيارة آل ياسين أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/زيارة آل ياسين ميثم التمار",
                artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
                durationHintSec = 450,
                syncedLines = syncedLinesFromDua("ziyarat_al_yasin"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "ziyarat_al_yasin"
            ),
            AudioTrackItem(
                id = "audio_dua_iftitah",
                titleAr = "دعاء الافتتاح",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "ليالي شهر رمضان المبارك",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء الافتتاح أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء الافتتاح ميثم التمار",
                artworkRes = R.drawable.img_block_night_sky_1798548561786,
                durationHintSec = 840,
                syncedLines = syncedLinesFromDua("dua_iftitah"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_iftitah"
            ),
            AudioTrackItem(
                id = "audio_dua_jawshan_kabir",
                titleAr = "دعاء الجوشن الكبير",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "ألف اسم وصفة لله • ليالي القدر والشدائد",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء الجوشن الكبير أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء الجوشن الكبير ميثم التمار",
                artworkRes = R.drawable.img_block_night_sky_1798548561786,
                durationHintSec = 1440,
                syncedLines = syncedLinesFromDua("dua_jawshan_kabir"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_jawshan_kabir"
            ),
            AudioTrackItem(
                id = "audio_dua_abu_hamza",
                titleAr = "دعاء أبي حمزة الثمالي",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "دعاء الأسحار للإمام زين العابدين (ع)",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء أبي حمزة الثمالي أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء أبي حمزة الثمالي ميثم التمار",
                artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
                durationHintSec = 1260,
                syncedLines = syncedLinesFromDua("dua_abu_hamza"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_abu_hamza"
            ),
            AudioTrackItem(
                id = "audio_dua_makarim_akhlaq",
                titleAr = "دعاء مكارم الأخلاق",
                artistAr = "ميثم التمار",
                subtitleAr = "الصحيفة السجادية • تهذيب النفس",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء مكارم الأخلاق ميثم التمار",
                fallbackStreamUrl = "mochy://search/دعاء مكارم الأخلاق أباذر الحلواجي",
                artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                durationHintSec = 660,
                syncedLines = syncedLinesFromDua("dua_makarim_akhlaq"),
                albumAr = "الصحيفة السجادية والمناجيات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_makarim_akhlaq"
            ),
            AudioTrackItem(
                id = "audio_dua_mashlool",
                titleAr = "دعاء المشلول",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "دعاء الشاب المأخوذ بذنبه عن الإمام علي (ع)",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء المشلول أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء المشلول بصوت خاشع",
                artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
                durationHintSec = 580,
                syncedLines = syncedLinesFromDua("dua_mashlool"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_mashlool"
            ),
            AudioTrackItem(
                id = "audio_dua_yastashir",
                titleAr = "دعاء يستشير",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "من أدعية الثناء والتوحيد المأثورة",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء يستشير أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء يستشير ميثم التمار",
                artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
                durationHintSec = 420,
                syncedLines = syncedLinesFromDua("dua_yastashir"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_yastashir"
            ),
            AudioTrackItem(
                id = "audio_dua_arafah",
                titleAr = "دعاء الإمام الحسين (ع) يوم عرفة",
                artistAr = "ميثم التمار",
                subtitleAr = "عرفة التوحيد والخشوع والتضرع",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء عرفة ميثم التمار",
                fallbackStreamUrl = "mochy://search/دعاء عرفة أباذر الحلواجي",
                artworkRes = R.drawable.img_wallpaper_kaaba_1798542810704,
                durationHintSec = 1320,
                syncedLines = syncedLinesFromDua("dua_arafah"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_arafah"
            ),
            AudioTrackItem(
                id = "audio_dua_mujir",
                titleAr = "دعاء المجير",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "الأيام البيض ومناجاة العتق من النار",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء المجير أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء المجير بصوت خاشع",
                artworkRes = R.drawable.img_block_night_sky_1798548561786,
                durationHintSec = 680,
                syncedLines = syncedLinesFromDua("dua_mujir"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_mujir"
            ),
            AudioTrackItem(
                id = "audio_dua_faraj_hujjah",
                titleAr = "دعاء الفرج (اللهم كن لوليك)",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "دعاء السلامة والحفظ لصاحب الزمان (عج)",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء اللهم كن لوليك الحجة بن الحسن أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/دعاء الفرج اللهم كن لوليك",
                artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
                durationHintSec = 140,
                syncedLines = syncedLinesFromDua("dua_faraj_hujjah"),
                albumAr = "مكتبة الأدعية والزيارات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "dua_faraj_hujjah"
            ),
            AudioTrackItem(
                id = "audio_hirz_imam_jawad",
                titleAr = "حرز الإمام الجواد (ع)",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "للحفظ والأمان ودفع الشدائد",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/حرز الإمام الجواد بصوت خاشع",
                fallbackStreamUrl = "mochy://search/حرز الامام الجواد",
                artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
                durationHintSec = 240,
                syncedLines = syncedLinesFromDua("hirz_imam_jawad"),
                albumAr = "الحوائج والأحراز",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "hirz_imam_jawad"
            ),
            AudioTrackItem(
                id = "audio_munajat_shabaniyah",
                titleAr = "المناجاة الشعبانية",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "مناجاة أمير المؤمنين والأئمة (ع)",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/المناجاة الشعبانية أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/المناجاة الشعبانية ميثم التمار",
                artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
                durationHintSec = 640,
                syncedLines = syncedLinesFromDua("munajat_shabaniyah"),
                albumAr = "الصحيفة السجادية والمناجيات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "munajat_shabaniyah"
            ),
            AudioTrackItem(
                id = "audio_munajat_taibin",
                titleAr = "مناجاة التائبين",
                artistAr = "ميثم التمار",
                subtitleAr = "المناجيات الخمس عشرة للإمام السجاد (ع)",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/مناجاة التائبين ميثم التمار",
                fallbackStreamUrl = "mochy://search/مناجاة التائبين أباذر الحلواجي",
                artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
                durationHintSec = 310,
                syncedLines = syncedLinesFromDua("munajat_taibin"),
                albumAr = "الصحيفة السجادية والمناجيات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "munajat_taibin"
            ),
            AudioTrackItem(
                id = "audio_munajat_muhibbin",
                titleAr = "مناجاة المحبّين",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "المناجيات الخمس عشرة • الأُنس بالله",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/مناجاة المحبين أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/مناجاة المحبين بصوت خاشع",
                artworkRes = R.drawable.img_block_night_sky_1798548561786,
                durationHintSec = 340,
                syncedLines = syncedLinesFromDua("munajat_muhibbin"),
                albumAr = "الصحيفة السجادية والمناجيات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "munajat_muhibbin"
            ),
            AudioTrackItem(
                id = "audio_munajat_arifin",
                titleAr = "مناجاة العارفين",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "المناجيات الخمس عشرة • نور المعرفة واليقين",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/مناجاة العارفين أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/مناجاة العارفين بصوت خاشع",
                artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
                durationHintSec = 330,
                syncedLines = syncedLinesFromDua("munajat_arifin"),
                albumAr = "الصحيفة السجادية والمناجيات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "munajat_arifin"
            ),
            AudioTrackItem(
                id = "audio_sahifa_tawbah",
                titleAr = "دعاء التوبة (الصحيفة السجادية)",
                artistAr = "ميثم التمار",
                subtitleAr = "الدعاء الحادي والثلاثون من الصحيفة السجادية",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/دعاء التوبة الصحيفة السجادية",
                fallbackStreamUrl = "mochy://search/دعاء التوبة الإمام السجاد بصوت خاشع",
                artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
                durationHintSec = 420,
                syncedLines = syncedLinesFromDua("sahifa_tawbah"),
                albumAr = "الصحيفة السجادية والمناجيات",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "sahifa_tawbah"
            ),
            AudioTrackItem(
                id = "audio_ziyarat_abbas",
                titleAr = "زيارة أبي الفضل العباس (ع)",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "كربلاء المقدسة • العتبة العباسية",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/زيارة أبي الفضل العباس أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/زيارة العباس ميثم التمار",
                artworkRes = R.drawable.img_ziyarat_abbas_1798554791690,
                durationHintSec = 420,
                syncedLines = syncedLinesFromDua("ziyarat_abbas"),
                albumAr = "زيارات العتبات المقدسة",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "ziyarat_abbas"
            ),
            AudioTrackItem(
                id = "audio_ziyarat_zahra",
                titleAr = "زيارة السيدة فاطمة الزهراء (ع)",
                artistAr = "ميثم التمار",
                subtitleAr = "سيدة نساء العالمين • المدينة المنورة",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/زيارة السيدة فاطمة الزهراء ميثم التمار",
                fallbackStreamUrl = "mochy://search/زيارة فاطمة الزهراء أباذر الحلواجي",
                artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
                durationHintSec = 360,
                syncedLines = syncedLinesFromDua("ziyarat_zahra"),
                albumAr = "زيارات العتبات المقدسة",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "ziyarat_zahra"
            ),
            AudioTrackItem(
                id = "audio_ziyarat_ridha",
                titleAr = "زيارة الإمام علي الرضا (ع)",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "مشهد المقدسة • أنيس النفوس",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/زيارة الإمام الرضا أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/زيارة الامام الرضا ميثم التمار",
                artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
                durationHintSec = 520,
                syncedLines = syncedLinesFromDua("ziyarat_ridha"),
                albumAr = "زيارات العتبات المقدسة",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "ziyarat_ridha"
            ),
            AudioTrackItem(
                id = "audio_ziyarat_jamia_kubra",
                titleAr = "الزيارة الجامعة الكبيرة",
                artistAr = "أباذر الحلواجي",
                subtitleAr = "الزيارة الجامعة لسائر الأئمة المعصومين (ع)",
                category = AudioTrackCategory.DUA_ZIYARAT,
                streamUrl = "mochy://search/الزيارة الجامعة الكبيرة أباذر الحلواجي",
                fallbackStreamUrl = "mochy://search/الزيارة الجامعة الكبيرة ميثم التمار",
                artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
                durationHintSec = 900,
                syncedLines = syncedLinesFromDua("ziyarat_jamia_kubra"),
                albumAr = "زيارات العتبات المقدسة",
                codecBadge = "DUA",
                sourceTag = "raqeem",
                duaId = "ziyarat_jamia_kubra"
            )
        )
    }

    fun duaTrackForDuaId(duaId: String): AudioTrackItem? =
        duaZiyaratTracks.firstOrNull { it.duaId == duaId }

    /**
     * Resolves an Audio Studio track for ANY Dua, Ziyarah, Munajat, Sahifa, Prayer, or Daily Amal:
     * returns the curated track when available, or synthesizes a clean synced-text AudioTrackItem
     * linked to the Dua's full Arabic text so every entry in DuasCatalog can play, download, and
     * be added to custom playlists seamlessly.
     */
    fun resolveAudioTrackForDua(dua: DuaItem): AudioTrackItem {
        duaTrackForDuaId(dua.id)?.let { return it }
        val cleanTitle = dua.titleAr.replace(Regex("\\s*\\([^)]*\\)"), "").trim().ifBlank { dua.titleAr }
        val wordCount = dua.contentAr.trim().split(Regex("\\s+")).size
        val estimatedSec = (wordCount * 1.1f).toInt().coerceIn(90, 960)
        return AudioTrackItem(
            id = "audio_dua_dyn_${dua.id}",
            titleAr = dua.titleAr,
            artistAr = dua.sourceAr,
            subtitleAr = dua.subtitleAr,
            category = AudioTrackCategory.DUA_ZIYARAT,
            streamUrl = "mochy://search/$cleanTitle بصوت خاشع",
            fallbackStreamUrl = "mochy://search/$cleanTitle",
            artworkRes = dua.backgroundRes ?: R.drawable.img_hero_sanctuary_1798542810713,
            durationHintSec = estimatedSec,
            syncedLines = syncedLinesFromDua(dua.id),
            albumAr = dua.category.titleAr,
            codecBadge = "DUA",
            sourceTag = "raqeem",
            duaId = dua.id
        )
    }

    /**
     * Builds a continuous Audio Studio playback queue matching today's Daily & Nightly A'mal plan.
     */
    fun resolveAudioQueueForDailyPlan(plan: DailyAmalPlan): List<AudioTrackItem> =
        plan.items.mapNotNull { item ->
            DuasCatalog.duaById(item.duaId)?.let(::resolveAudioTrackForDua)
        }.distinctBy { it.id }

    val allBuiltInTracks: List<AudioTrackItem> by lazy {
        quranSurahTracks + duaZiyaratTracks + liveRadioTracks + adhanTracks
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
            surahNumber = s.number,
            fallbackStreamUrl = "mochy://search/سورة ${s.nameAr} ${reciter.nameAr}"
        )
    }

    /**
     * Resolves any built-in track or 114-Surah reciter track by ID so offline downloaded items
     * remain visible in "المحفوظات" across all 7 reciters and app restarts.
     */
    fun resolveTrackById(trackId: String): AudioTrackItem? {
        allBuiltInTracks.firstOrNull { it.id == trackId }?.let { return it }
        if (trackId.startsWith("audio_dua_dyn_")) {
            val duaId = trackId.removePrefix("audio_dua_dyn_")
            val dua = DuasCatalog.duaById(duaId) ?: return null
            return resolveAudioTrackForDua(dua)
        }
        if (!trackId.startsWith("full_")) return null
        val parts = trackId.split('_')
        if (parts.size != 3) return null
        val reciter = studioReciters.firstOrNull { it.id == parts[1] } ?: return null
        val surahNum = parts[2].toIntOrNull()?.takeIf { it in 1..114 } ?: return null
        return buildFullSurahTrack(reciter, surahNum)
    }

    /**
     * Universal quick-search chips tailored for Iraqi & Arabic listeners across latmiyat,
     * Husayni qasidas, mawalid, duas, Quran, lectures, podcasts, nasheeds, and serene audio.
     */
    val universalQuickQueries: List<String> = listOf(
        "باسم الكربلائي",
        "لطميات حسينية",
        "مواليد أهل البيت",
        "قصائد حسينية",
        "عمار الكناني",
        "سيد فاقد الموسوي",
        "دعاء كميل",
        "سورة الكهف",
        "محاضرات دينية",
        "بودكاست عربي",
        "أناشيد إسلامية",
        "موسيقى هادئة"
    )

    /**
     * Mochy-style universal discovery mood & genre tiles tailored for Iraqi & Arabic listening.
     */
    val browseMoods: List<MochyMoodCategory> = listOf(
        MochyMoodCategory(
            id = "mood_latmiyat",
            titleAr = "لطميات حسينية",
            subtitleAr = "لطميات عراقية وعربية ومجالس عزاء",
            query = "لطميات حسينية",
            accentHex = 0xFF8B1E3FL,
            artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_qasidas",
            titleAr = "قصائد ومجالس",
            subtitleAr = "قصائد حسينية ونعي ومجالس منبرية",
            query = "قصائد حسينية ومجالس عزاء",
            accentHex = 0xFF6E2647L,
            artworkRes = R.drawable.img_ziyarat_arbaeen_1798554792633,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_mawalid",
            titleAr = "مواليد وأفراح",
            subtitleAr = "مواليد أهل البيت وأهازيج الأفراح",
            query = "مواليد أهل البيت وأفراح",
            accentHex = 0xFF0E7C66L,
            artworkRes = R.drawable.img_ziyarat_abbas_1798554791690,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_basim",
            titleAr = "باسم الكربلائي",
            subtitleAr = "أشهر القصائد واللطميات والإصدارات",
            query = "باسم الكربلائي",
            accentHex = 0xFF9C2B2EL,
            artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_dua",
            titleAr = "أدعية ومناجاة",
            subtitleAr = "دعاء كميل والصباح والتوسل والندبة",
            query = "دعاء كميل وأدعية ومناجاة بصوت خاشع",
            accentHex = 0xFF6B3FA0L,
            artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_quran",
            titleAr = "القرآن الكريم",
            subtitleAr = "المصحف المرتل الكامل لـ ٧ قراء",
            query = "تلاوة القرآن الكريم",
            accentHex = 0xFF0B6E4FL,
            artworkRes = R.drawable.img_wallpaper_quran_1798542812053,
            isLocalFilter = true
        ),
        MochyMoodCategory(
            id = "mood_nasheed",
            titleAr = "أناشيد وابتهالات",
            subtitleAr = "مدائح نبوية وابتهالات وأناشيد هادفة",
            query = "أناشيد إسلامية وابتهالات روحانية",
            accentHex = 0xFFB87333L,
            artworkRes = R.drawable.img_wallpaper_kaaba_1798542810704,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_lectures",
            titleAr = "محاضرات وبودكاست",
            subtitleAr = "محاضرات دينية وفكرية وبودكاست عربي",
            query = "محاضرات دينية وبودكاست عربي",
            accentHex = 0xFF3E6B48L,
            artworkRes = R.drawable.img_ziyarat_samarra_1798554793819,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_poetry",
            titleAr = "شعر وقصائد عربية",
            subtitleAr = "أشعار فصحى وقصائد شعبية عراقية وعربية",
            query = "شعر وقصائد عربية إلقاء صوتي",
            accentHex = 0xFF7B4B2AL,
            artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_adhan_radio",
            titleAr = "أذان وإذاعات",
            subtitleAr = "أذان العتبات والحرمين وبث مباشر ٢٤/٧",
            query = "أذان وإذاعة القرآن الكريم بث مباشر",
            accentHex = 0xFF0A5C5AL,
            artworkRes = R.drawable.img_wallpaper_kaaba_1798542810704,
            isLocalFilter = true
        ),
        MochyMoodCategory(
            id = "mood_focus",
            titleAr = "موسيقى هادئة للتركيز",
            subtitleAr = "أصوات طبيعية وموسيقى هادئة للمذاكرة",
            query = "موسيقى هادئة للتركيز والدراسة",
            accentHex = 0xFF2D5F7CL,
            artworkRes = R.drawable.img_block_night_sky_1798548561786,
            isLocalFilter = false
        ),
        MochyMoodCategory(
            id = "mood_sleep",
            titleAr = "سكينة قبل النوم",
            subtitleAr = "سورة الملك وتلاوات هادئة لليل مطمئن",
            query = "تلاوة هادئة للنوم سورة الملك",
            accentHex = 0xFF1F2A56L,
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
                id = "mix_duas_ziyarat",
                titleAr = "باقة الأدعية والزيارات",
                subtitleAr = "كميل وعاشوراء والصباح والتوسل مع النص الكامل",
                artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
                tracks = duaZiyaratTracks.take(12)
            ),
            CuratedMixCollection(
                id = "mix_friday_night",
                titleAr = "ليلة الجمعة المباركة",
                subtitleAr = "دعاء كميل وزيارة وارث وسورة يس وسورة الرحمن",
                artworkRes = R.drawable.img_ziyarat_arbaeen_1798554792633,
                tracks = listOfNotNull(
                    duaTrackForDuaId("dua_kumayl"),
                    duaTrackForDuaId("ziyarat_warith"),
                    duaTrackForDuaId("dua_faraj_hujjah"),
                    quranSurahTracks.getOrNull(1),
                    quranSurahTracks.getOrNull(2)
                )
            ),
            CuratedMixCollection(
                id = "mix_shrine_ziyarat",
                titleAr = "زيارات العتبات المقدسة",
                subtitleAr = "عاشوراء ووارث والعباس وأمين الله والرضا والجامعة",
                artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
                tracks = listOfNotNull(
                    duaTrackForDuaId("ziyarat_ashura"),
                    duaTrackForDuaId("ziyarat_warith"),
                    duaTrackForDuaId("ziyarat_abbas"),
                    duaTrackForDuaId("ziyarat_amin_allah"),
                    duaTrackForDuaId("ziyarat_zahra"),
                    duaTrackForDuaId("ziyarat_ridha"),
                    duaTrackForDuaId("ziyarat_al_yasin"),
                    duaTrackForDuaId("ziyarat_jamia_kubra")
                )
            ),
            CuratedMixCollection(
                id = "mix_munajat_sahar",
                titleAr = "مناجيات السحر والصحيفة",
                subtitleAr = "الشعبانية وأبي حمزة والتائبين والمحبين ومكارم الأخلاق",
                artworkRes = R.drawable.img_block_night_sky_1798548561786,
                tracks = listOfNotNull(
                    duaTrackForDuaId("munajat_shabaniyah"),
                    duaTrackForDuaId("dua_abu_hamza"),
                    duaTrackForDuaId("munajat_taibin"),
                    duaTrackForDuaId("munajat_muhibbin"),
                    duaTrackForDuaId("munajat_arifin"),
                    duaTrackForDuaId("dua_makarim_akhlaq"),
                    duaTrackForDuaId("sahifa_tawbah")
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

    /**
     * One-tap starter spiritual playlist templates users can clone into their editable Custom Playlists.
     */
    val starterPlaylistTemplates: List<CuratedMixCollection> by lazy {
        listOf(
            CuratedMixCollection(
                id = "tpl_friday_night",
                titleAr = "قائمة ليلة الجمعة",
                subtitleAr = "دعاء كميل + زيارة وارث + دعاء الفرج + سورة يس",
                artworkRes = R.drawable.img_ziyarat_arbaeen_1798554792633,
                tracks = listOfNotNull(
                    duaTrackForDuaId("dua_kumayl"),
                    duaTrackForDuaId("ziyarat_warith"),
                    duaTrackForDuaId("dua_faraj_hujjah"),
                    quranSurahTracks.getOrNull(1)
                )
            ),
            CuratedMixCollection(
                id = "tpl_morning_amal",
                titleAr = "أعمال الصباح اليومية",
                subtitleAr = "دعاء الصباح + العهد + الفاتحة + الفرج",
                artworkRes = R.drawable.img_ziyarat_najaf_1798554791110,
                tracks = listOfNotNull(
                    duaTrackForDuaId("dua_sabah"),
                    duaTrackForDuaId("dua_ahd"),
                    duaTrackForDuaId("dua_faraj_hujjah"),
                    quranSurahTracks.getOrNull(0)
                )
            ),
            CuratedMixCollection(
                id = "tpl_shrine_ziyarat",
                titleAr = "زيارات أهل البيت (ع)",
                subtitleAr = "عاشوراء + العباس + أمين الله + الرضا + آل ياسين",
                artworkRes = R.drawable.img_wallpaper_shrine_1798542814551,
                tracks = listOfNotNull(
                    duaTrackForDuaId("ziyarat_ashura"),
                    duaTrackForDuaId("ziyarat_abbas"),
                    duaTrackForDuaId("ziyarat_amin_allah"),
                    duaTrackForDuaId("ziyarat_ridha"),
                    duaTrackForDuaId("ziyarat_al_yasin")
                )
            ),
            CuratedMixCollection(
                id = "tpl_munajat_sahar",
                titleAr = "مناجيات السحر والصحيفة",
                subtitleAr = "الشعبانية + أبي حمزة + المحبين + العارفين + التوبة",
                artworkRes = R.drawable.img_block_night_sky_1798548561786,
                tracks = listOfNotNull(
                    duaTrackForDuaId("munajat_shabaniyah"),
                    duaTrackForDuaId("dua_abu_hamza"),
                    duaTrackForDuaId("munajat_muhibbin"),
                    duaTrackForDuaId("munajat_arifin"),
                    duaTrackForDuaId("sahifa_tawbah")
                )
            ),
            CuratedMixCollection(
                id = "tpl_protection_needs",
                titleAr = "الحصن وقضاء الحوائج",
                subtitleAr = "الجوشن الكبير + حرز الجواد + التوسل + الفرج",
                artworkRes = R.drawable.img_hero_sanctuary_1798542810713,
                tracks = listOfNotNull(
                    duaTrackForDuaId("dua_jawshan_kabir"),
                    duaTrackForDuaId("hirz_imam_jawad"),
                    duaTrackForDuaId("dua_tawassul"),
                    duaTrackForDuaId("dua_faraj")
                )
            )
        )
    }

    private val featuredSurahNumbersForReciter = listOf(1, 36, 55, 67, 18, 56, 19, 2, 12, 32, 78, 112)

    private val nonQuranQueryKeywords: Set<String> = setOf(
        "لطميه", "لطميات", "لطم",
        "قصيده", "قصايد",
        "مولد", "مواليد", "مولود",
        "باسم", "كربلايي", "الكربلايي", "كناني", "الكناني",
        "حلفي", "الحلفي", "دلفي", "الدلفي", "موسوي", "الموسوي",
        "رادود", "رواديد", "نعي", "شور", "شوري", "هوسات",
        "مجلس", "مجالس", "عزاء", "موكب", "مواكب", "حسينيه", "حسيني",
        "محاضره", "محاضرات", "بودكاست", "podcast", "خطبه", "خطب", "موعظه",
        "اغنيه", "اغاني", "موسيقي", "طرب", "موال", "شعر", "ابوذيه", "song", "music", "remix",
        "نشيد", "اناشيد", "انشوده", "ابتهال", "ابتهالات", "مديح", "مدايح", "تواشيح",
        "دعاء", "ادعيه", "مناجاه", "زياره", "زيارات", "كميل", "ندبه", "الندبه", "توسل", "التوسل"
    )

    private val quranIntentTokens: Set<String> = setOf(
        "سوره", "تلاوه", "تلاوات", "تجويد", "قراءه", "مصحف", "قران", "القران", "مرتل"
    )

    private val ambiguousPersonNameSurahs: Set<String> = setOf(
        "محمد", "مريم", "ابراهيم", "يوسف", "يونس", "نوح", "لقمان", "هود", "عمران"
    )

    private val genericArabicNameTokens: Set<String> = setOf(
        "عبد", "محمد", "علي", "احمد", "حسن", "حسين", "سيد", "شيخ", "الشيخ",
        "ابو", "ام", "بن", "ابن", "ال", "في", "من", "الي", "عن"
    )

    private data class IndexedReciter(
        val reciter: StudioSurahReciter,
        val normFull: String,
        val normTokens: List<String>,
        val normTokensNoAl: List<String>
    )

    private val normalizedReciters: List<IndexedReciter> by lazy {
        studioReciters.map { rec ->
            val normFull = OfflineQuranStore.normalizeArabicForSearch(rec.nameAr).lowercase(Locale.ROOT)
            val tokens = normFull.split(' ').filter { it.isNotBlank() }
            val tokensNoAl = tokens.map { if (it.startsWith("ال") && it.length > 3) it.removePrefix("ال") else it }
            IndexedReciter(rec, normFull, tokens, tokensNoAl)
        }
    }

    private data class IndexedSurah(
        val number: Int,
        val normAr: String,
        val normArNoAl: String,
        val normWithPrefix: String,
        val normEn: String,
        val normEnNoAl: String,
        val normEnCompact: String
    )

    private val indexedSurahs: List<IndexedSurah> by lazy {
        QuranCatalog.allSurahs.map { s ->
            val normAr = OfflineQuranStore.normalizeArabicForSearch(s.nameAr).lowercase(Locale.ROOT)
            val normArNoAl = if (normAr.startsWith("ال") && !normAr.startsWith("ال ") && normAr.length > 3) {
                normAr.removePrefix("ال")
            } else {
                normAr
            }
            val normEn = s.nameEn.lowercase(Locale.ROOT).replace("'", "").replace("-", " ").trim()
            val normEnNoAl = normEn
                .removePrefix("al ")
                .removePrefix("an ")
                .removePrefix("ar ")
                .removePrefix("as ")
                .removePrefix("ash ")
                .removePrefix("at ")
                .removePrefix("az ")
                .removePrefix("ad ")
                .removePrefix("adh ")
                .trim()
            IndexedSurah(
                number = s.number,
                normAr = normAr,
                normArNoAl = normArNoAl,
                normWithPrefix = "سوره $normAr",
                normEn = normEn,
                normEnNoAl = normEnNoAl,
                normEnCompact = normEnNoAl.replace(" ", "")
            )
        }
    }

    /**
     * Searches across all 7 reciters × 114 Surahs (798 full recitations) with Arabic
     * diacritic-insensitive matching, English transliteration support, and numeric Surah lookup,
     * while preventing false-positive Surah flooding on non-Quran queries (latmiyat, qasidas,
     * mawalid, lectures, podcasts, songs, etc.).
     */
    fun searchAllRecitersSurahs(normalizedQuery: String, limit: Int = 30): List<AudioTrackItem> {
        val norm = OfflineQuranStore.normalizeArabicForSearch(normalizedQuery).lowercase(Locale.ROOT)
        if (norm.isBlank()) return emptyList()
        val safeLimit = limit.coerceIn(1, 120)

        val allTokens = norm.split(' ').filter { it.isNotBlank() }
        val hasSurahPrefix = norm.startsWith("سوره ") || norm == "سوره"
        val hasSurahWord = allTokens.any { it == "سوره" }
        val hasQuranIntent = hasSurahWord || allTokens.any { it in quranIntentTokens }
        val rawTokens = allTokens.filter { it != "سوره" }
        val queryWithoutSurah = rawTokens.joinToString(" ")

        val hasNonQuranKeyword = rawTokens.any { tok ->
            tok in nonQuranQueryKeywords ||
                (tok.startsWith("ال") && tok.length > 3 && tok.removePrefix("ال") in nonQuranQueryKeywords)
        }
        if (hasNonQuranKeyword && !hasSurahWord) {
            return emptyList()
        }

        val asciiDigits = toAsciiDigits(norm)
        val numericSurah = asciiDigits.toIntOrNull()?.takeIf { it in 1..114 }
            ?: if (hasSurahWord) toAsciiDigits(queryWithoutSurah).toIntOrNull()?.takeIf { it in 1..114 } else null

        // Detect reciters matched by full name, ID, or distinctive token (>= 3 chars)
        val matchedReciters = normalizedReciters.filter { rec ->
            rec.reciter.id.equals(norm, ignoreCase = true) ||
                (norm.length >= 3 && rec.normFull == norm) ||
                (norm.length >= 3 && norm !in genericArabicNameTokens && rec.normFull.contains(norm)) ||
                rawTokens.any { tok ->
                    if (tok.length < 3 || tok in genericArabicNameTokens) return@any false
                    val tokNoAl = if (tok.startsWith("ال") && tok.length > 3) tok.removePrefix("ال") else tok
                    if (tokNoAl.length < 3 || tokNoAl in genericArabicNameTokens) return@any false
                    rec.normTokens.any { rt -> rt == tok || (tok.length >= 4 && rt.startsWith(tok)) } ||
                        rec.normTokensNoAl.any { rtNoAl -> rtNoAl == tokNoAl }
                }
        }

        // Detect surahs using strict exact / prefix / numeric / whole-word matching
        val matchedSurahs = ArrayList<Pair<IndexedSurah, Int>>()
        val compactNormEn = norm.replace(" ", "").replace("-", "")
        for (s in indexedSurahs) {
            var score = 0
            if (numericSurah != null && s.number == numericSurah) {
                score = 120
            } else if (
                s.normAr == norm ||
                s.normWithPrefix == norm ||
                (queryWithoutSurah.isNotEmpty() && (
                    s.normAr == queryWithoutSurah ||
                        ((hasSurahPrefix || hasSurahWord || queryWithoutSurah.length >= 3) && s.normArNoAl == queryWithoutSurah)
                    ))
            ) {
                score = 110
            } else if (
                queryWithoutSurah.length >= 3 &&
                (s.normAr.startsWith(queryWithoutSurah) || (hasSurahWord && s.normArNoAl.startsWith(queryWithoutSurah)))
            ) {
                score = 88
            } else if (
                norm.length >= 3 &&
                (
                    s.normEn == norm ||
                        s.normEnNoAl == norm ||
                        s.normEnCompact == compactNormEn ||
                        (norm.length >= 4 && (s.normEn.startsWith(norm) || s.normEnNoAl.startsWith(norm)))
                    )
            ) {
                score = 78
            } else if (rawTokens.isNotEmpty()) {
                val explicitContext = hasQuranIntent || matchedReciters.isNotEmpty()
                val surahTokenHit = rawTokens.any { tok ->
                    if (tok in genericArabicNameTokens && !explicitContext) return@any false
                    if (tok in ambiguousPersonNameSurahs && !explicitContext) return@any false
                    when {
                        s.normAr == tok && (tok.length >= 3 || (tok.length == 2 && explicitContext) || hasSurahWord) -> true
                        tok.length >= 3 && s.normAr.startsWith(tok) && (explicitContext || tok.length >= 4) -> true
                        tok.length >= 3 && s.normArNoAl == tok && explicitContext -> true
                        tok.length >= 4 && (s.normEn == tok || s.normEnNoAl == tok || s.normEnCompact == tok) -> true
                        else -> false
                    }
                }
                if (surahTokenHit) score = 60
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
                    for (rec in matchedReciters) {
                        addTrack(rec.reciter, surah.number)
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
                for (rec in matchedReciters) {
                    for (sNum in featuredSurahNumbersForReciter) {
                        addTrack(rec.reciter, sNum)
                    }
                }
                if (results.size < safeLimit) {
                    val primaryRec = matchedReciters.first().reciter
                    for (sNum in 1..114) {
                        addTrack(primaryRec, sNum)
                        if (results.size >= safeLimit) break
                    }
                }
            }

            // Generic "سورة" or "القرآن" query -> return popular recitations across reciters
            norm == "سوره" || norm.contains("قران") -> {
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
