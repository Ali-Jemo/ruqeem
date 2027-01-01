package com.example.domain

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode

@Immutable
data class CityLocation(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double
)

enum class CalculationMethod(
    val id: String,
    val nameAr: String,
    val fajrAngle: Double,
    val maghribAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutes: Int? = null,
    val usesMaghribAngle: Boolean = false
) {
    JAFARI(
        id = "jafari",
        nameAr = "الجعفري — العتبة / الكفيل (١٨° فجر، ٤° مغرب)",
        fajrAngle = 18.0,
        maghribAngle = 4.0,
        ishaAngle = 14.0,
        usesMaghribAngle = true
    ),
    JAFARI_LEVA(
        id = "jafari_leva",
        nameAr = "الجعفري — لواء قم (١٦° فجر، ٤° مغرب)",
        fajrAngle = 16.0,
        maghribAngle = 4.0,
        ishaAngle = 14.0,
        usesMaghribAngle = true
    ),
    TEHRAN(
        id = "tehran",
        nameAr = "معهد الجيوفيزياء — طهران (١٧.٧° / ٤.٥°)",
        fajrAngle = 17.7,
        maghribAngle = 4.5,
        ishaAngle = 14.0,
        usesMaghribAngle = true
    ),
    UMM_AL_QURA(
        id = "umm_al_qura",
        nameAr = "تقويم أم القرى (مكة المكرمة)",
        fajrAngle = 18.5,
        maghribAngle = 0.833,
        ishaAngle = 0.0,
        ishaFixedMinutes = 90
    ),
    MWL(
        id = "mwl",
        nameAr = "رابطة العالم الإسلامي",
        fajrAngle = 18.0,
        maghribAngle = 0.833,
        ishaAngle = 17.0
    ),
    EGYPT(
        id = "egypt",
        nameAr = "الهيئة المصرية العامة للمساحة",
        fajrAngle = 19.5,
        maghribAngle = 0.833,
        ishaAngle = 17.5
    ),
    KARACHI(
        id = "karachi",
        nameAr = "جامعة العلوم الإسلامية - كراتشي",
        fajrAngle = 18.0,
        maghribAngle = 0.833,
        ishaAngle = 18.0
    ),
    ISNA(
        id = "isna",
        nameAr = "أمريكا الشمالية — ISNA (١٥° / ١٥°)",
        fajrAngle = 15.0,
        maghribAngle = 0.833,
        ishaAngle = 15.0
    );

    companion object {
        fun fromId(id: String): CalculationMethod = entries.firstOrNull { it.id == id } ?: JAFARI
    }
}

enum class PrayerName(val key: String, val titleAr: String, val isFard: Boolean) {
    FAJR("fajr", "الفجر", true),
    SUNRISE("sunrise", "الشروق", false),
    DHUHR("dhuhr", "الظهر", true),
    ASR("asr", "العصر", true),
    MAGHRIB("maghrib", "المغرب", true),
    ISHA("isha", "العشاء", true),
    MIDNIGHT("midnight", "منتصف الليل", false)
}

@Immutable
data class PrayerTimings(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
    val midnightMinutes: Int
) {
    fun minutesFor(prayer: PrayerName): Int = when (prayer) {
        PrayerName.FAJR -> fajrMinutes
        PrayerName.SUNRISE -> sunriseMinutes
        PrayerName.DHUHR -> dhuhrMinutes
        PrayerName.ASR -> asrMinutes
        PrayerName.MAGHRIB -> maghribMinutes
        PrayerName.ISHA -> ishaMinutes
        PrayerName.MIDNIGHT -> midnightMinutes
    }

    fun orderedDisplayList(): List<Pair<PrayerName, Int>> = listOf(
        PrayerName.FAJR to fajrMinutes,
        PrayerName.SUNRISE to sunriseMinutes,
        PrayerName.DHUHR to dhuhrMinutes,
        PrayerName.ASR to asrMinutes,
        PrayerName.MAGHRIB to maghribMinutes,
        PrayerName.ISHA to ishaMinutes,
        PrayerName.MIDNIGHT to midnightMinutes
    )
}

@Immutable
data class MonthlyPrayerRow(
    val dayOfMonth: Int,
    val hijriDayText: String,
    val timings: PrayerTimings
)

@Immutable
data class HolyDestination(
    val id: String,
    val nameAr: String,
    val cityAr: String,
    val latitude: Double,
    val longitude: Double,
    val isKaaba: Boolean = false
)

@Immutable
data class SurahMeta(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val ayahCount: Int,
    val isMeccan: Boolean,
    val startJuz: Int,
    val startPage: Int
)

@Immutable
data class AyahItem(
    val surahNumber: Int,
    val numberInSurah: Int,
    val textAr: String,
    val tafsirAr: String,
    val audioUrl: String? = null
)

enum class QuranReciter(
    val id: String,
    val nameAr: String,
    val apiEdition: String,
    val everyAyahFolder: String
) {
    ABDUL_BASIT("abdulbasit", "عبد الباسط عبد الصمد", "ar.abdulbasitmurattal", "Abdul_Basit_Murattal_192kbps"),
    MINSHAWI("minshawi", "محمد صديق المنشاوي", "ar.minshawi", "Minshawy_Murattal_128kbps"),
    HUSARY("husary", "محمود خليل الحصري", "ar.husary", "Husary_128kbps"),
    ALAFASY("alafasy", "مشاري راشد العفاسي", "ar.alafasy", "Alafasy_128kbps"),
    MAHER("maher", "ماهر المعيقلي", "ar.mahermuaiqly", "MaherAlMuaiqly128kbps"),
    SUDAIS("sudais", "عبد الرحمن السديس", "ar.abdurrahmaansudais", "Abdurrahmaan_As-Sudais_192kbps"),
    SHURAIM("shuraim", "سعود الشريم", "ar.saoodshuraym", "Saood_ash-Shuraym_128kbps");

    fun everyAyahUrl(surahNumber: Int, ayahNumber: Int): String {
        val sss = surahNumber.toString().padStart(3, '0')
        val aaa = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/$everyAyahFolder/$sss$aaa.mp3"
    }

    companion object {
        fun fromId(id: String): QuranReciter = entries.firstOrNull { it.id == id } ?: ABDUL_BASIT
    }
}

@Immutable
data class QuranRadioStation(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val streamUrl: String
)

object OpenQuranRadioCatalog {
    val stations: List<QuranRadioStation> = listOf(
        QuranRadioStation(
            id = "radio_abdulbasit",
            titleAr = "إذاعة القارئ عبد الباسط عبد الصمد",
            subtitleAr = "تلاوة مرتلة متواصلة على مدار الساعة",
            streamUrl = "https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad"
        ),
        QuranRadioStation(
            id = "radio_minshawi",
            titleAr = "إذاعة محمد صديق المنشاوي",
            subtitleAr = "التلاوة الخاشعة المجوّدة والمرتلة",
            streamUrl = "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi"
        ),
        QuranRadioStation(
            id = "radio_husary",
            titleAr = "إذاعة محمود خليل الحصري",
            subtitleAr = "المصحف المرتل بضبط التجويد",
            streamUrl = "https://backup.qurango.net/radio/mahmoud_khalil_alhussary"
        ),
        QuranRadioStation(
            id = "radio_alafasy",
            titleAr = "إذاعة مشاري راشد العفاسي",
            subtitleAr = "تلاوات ندية من المصحف الكامل",
            streamUrl = "https://backup.qurango.net/radio/mishary_alafasi"
        ),
        QuranRadioStation(
            id = "radio_maher",
            titleAr = "إذاعة ماهر المعيقلي",
            subtitleAr = "تلاوة هادئة ومريحة للقلب",
            streamUrl = "https://backup.qurango.net/radio/maher"
        ),
        QuranRadioStation(
            id = "radio_tafsir",
            titleAr = "إذاعة التفسير المختصر للقرآن",
            subtitleAr = "تلاوة الآيات مع بيان معانيها",
            streamUrl = "https://backup.qurango.net/radio/tafseer"
        )
    )
}

enum class DuaCategory(val id: String, val titleAr: String) {
    DAILY("daily", "أدعية الأيام"),
    FAMOUS("famous", "الأدعية المشهورة"),
    ZIYARAT("ziyarat", "الزيارات"),
    MUNAJAT("munajat", "المناجيات"),
    SAHIFA("sahifa", "الصحيفة السجادية"),
    TAQIBAT("taqibat", "تعقيبات الصلوات"),
    MONTHS("months", "أعمال الشهور والليالي"),
    PRAYERS("prayers", "الصلوات المستحبة"),
    NEEDS("needs", "الحوائج والأحراز");

    companion object {
        fun fromId(id: String): DuaCategory? = entries.firstOrNull { it.id == id }
    }
}

@Immutable
data class DuaItem(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val category: DuaCategory,
    val dayOfWeek: Int? = null, // Calendar.SATURDAY .. Calendar.FRIDAY
    val contentAr: String,
    val sourceAr: String,
    @DrawableRes val backgroundRes: Int? = null,
    val shrineLocationAr: String? = null
)

@Immutable
data class TasbeehPreset(
    val id: String,
    val titleAr: String,
    val phraseAr: String,
    val targetCount: Int,
    val isZahraSequence: Boolean = false
)

@Immutable
data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val monthNameAr: String,
    val dayOfWeekAr: String
) {
    fun formattedAr(): String = "$dayOfWeekAr، ${toArabicDigits(day)} $monthNameAr ${toArabicDigits(year)} هـ"
    fun shortAr(): String = "${toArabicDigits(day)} $monthNameAr ${toArabicDigits(year)}"
}

@Immutable
data class IslamicOccasion(
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleAr: String,
    val descriptionAr: String,
    val isJoyous: Boolean = true
)

@Immutable
data class PilgrimSite(
    val id: String,
    val nameAr: String,
    val cityAr: String,
    val summaryAr: String,
    val etiquetteAr: String,
    val latitude: Double,
    val longitude: Double
)

@Immutable
data class WallpaperItem(
    val id: String,
    val titleAr: String,
    val categoryAr: String,
    @DrawableRes val drawableRes: Int
)

@Immutable
data class MuezzinItem(
    val id: String,
    val nameAr: String,
    val originAr: String,
    val previewStreamUrl: String
)

enum class DhikrCategory(val id: String, val titleAr: String) {
    MORNING("morning", "أذكار الصباح"),
    EVENING("evening", "أذكار المساء"),
    SLEEP("sleep", "أذكار النوم"),
    PRAYER("prayer", "الصلاة والمسجد"),
    FOOD("food", "الطعام والمنزل"),
    TRAVEL("travel", "الخروج والسفر"),
    RELIEF("relief", "الفرج والرزق"),
    PROTECTION("protection", "التحصين والشفاء"),
    SALAWAT("salawat", "الصلوات والتسابيح")
}

@Immutable
data class DhikrItem(
    val id: String,
    val titleAr: String,
    val textAr: String,
    val category: DhikrCategory,
    val targetCount: Int,
    val virtueAr: String
)

@Immutable
data class HajjRitualStep(
    val stepNumber: Int,
    val titleAr: String,
    val locationAr: String,
    val summaryAr: String,
    val duaAr: String
)

@Immutable
data class RamadanDayDua(
    val day: Int,
    val duaAr: String
)

enum class FontSizePreset(val labelAr: String, val quranSp: Float, val duaSp: Float) {
    SMALL("صغير", 20f, 19f),
    DEFAULT("متوسط", 24f, 22f),
    LARGE("كبير", 29f, 26f),
    EXTRA_LARGE("كبير جداً", 34f, 30f)
}

enum class UiSurfaceStyle(
    val id: String,
    val labelAr: String,
    val shortTagAr: String,
    val subtitleAr: String
) {
    SOFT_NEUMORPH("soft", "الناعم الخزفي", "افتراضي", "عمق خزفي ناعم وإضاءة علوية هادئة"),
    CRISP_FLAT("flat", "المسطح السويسري", "نظيف", "خطوط فائقة البساطة وحواف نظيفة"),
    FROSTED_GLASS("glass", "الزجاج الضبابي", "زجاجي", "شفافية زجاجية مصقولة وبريق حواف علوي"),
    NEON_AURA("aura", "الهالة المضيئة", "متوهج", "إطار لوني متدرج متوهج بروح عصرية"),
    ROYAL_ORNATE("ornate", "الزخرفي الملكي", "مذهب", "إطار مذهب فاخر وزخارف زاوية هندسية"),
    ARCHITECTURAL_SHARP("sharp", "المعماري الحاد", "هندسي", "زوايا حادة دقيقة وتباين معماري قوي"),
    PILLOW_PLUSH("plush", "الوسادة المخملية", "مخملي", "زوايا دائرية فائقة النعومة وملمس دافئ");

    companion object {
        fun fromId(id: String): UiSurfaceStyle = entries.firstOrNull { it.id == id } ?: SOFT_NEUMORPH
    }
}

enum class BlurQualityMode(
    val id: String,
    val labelAr: String,
    val subtitleAr: String
) {
    AUTO("auto", "تلقائي ذكي", "يتكيّف تلقائياً مع قدرات الجهاز والبطارية بأقصى سلاسة"),
    HIGH("high", "فائق السلاسة", "بلور حي عالي الدقة (٦٠ هرتز للطبقات العائمة مع ١٢٠ هرتز للتمرير)"),
    BALANCED("balanced", "متوازن", "بلور حي خفيف مع توفير ٥ أضعاف استهلاك المعالج الرسومي"),
    LITE("lite", "خفيف جداً", "زجاج ضبابي مخبوز مسبقاً بدون عبء GPU — أقصى خفة وبطارية");

    companion object {
        fun fromId(id: String): BlurQualityMode = entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class OnboardingFocusGoal(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String
) {
    QURAN_DAILY(
        id = "quran_daily",
        titleAr = "الورد القرآني والختمة",
        subtitleAr = "إبراز المصحف ومتابعة الصفحات اليومية في صدارة الرئيسية",
        badgeAr = "مصحف ٦٠٤ صفحة"
    ),
    DUAS_ZIYARAT(
        id = "duas_ziyarat",
        titleAr = "الأدعية والزيارات وأعمال اليوم",
        subtitleAr = "تجهيز أعمال اليوم والليلة وقائمة استماع روحانية تلقائياً",
        badgeAr = "مربوط بالاستوديو"
    ),
    PRAYER_ADHAN(
        id = "prayer_adhan",
        titleAr = "المواقيت والأذان والقبلة",
        subtitleAr = "تذكير ذكي قبل الأذان بـ ١٠ دقائق وإبراز فرائضي والقبلة",
        badgeAr = "دقة فلكية"
    ),
    SENIOR_COMFORT(
        id = "senior_comfort",
        titleAr = "وضع مريح وواضح لكبار السن",
        subtitleAr = "خطوط كبيرة وواضحة جداً وترتيب ذكي يبرز أهم الأقسام تلقائياً",
        badgeAr = "راحة للعين"
    )
}

@Immutable
data class UserSettings(
    val cityId: String = "karbala",
    val cityNameAr: String = "كربلاء المقدسة",
    val latitude: Double = 32.6160,
    val longitude: Double = 44.0249,
    val timeZoneOffsetHours: Double = 3.0,
    val calculationMethod: CalculationMethod = CalculationMethod.JAFARI,
    val hijriOffsetDays: Int = 0,
    val adhanFajr: Boolean = true,
    val adhanDhuhr: Boolean = true,
    val adhanAsr: Boolean = false,
    val adhanMaghrib: Boolean = true,
    val adhanIsha: Boolean = false,
    val selectedMuezzinId: String = "alkafeel",
    val selectedReciter: QuranReciter = QuranReciter.ABDUL_BASIT,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val quranFontSizeSp: Float = 24f,
    val duaFontSizeSp: Float = 22f,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val paletteStyle: PaletteStyle = PaletteStyle.EMERALD_ISLAMIC,
    val uiSurfaceStyle: UiSurfaceStyle = UiSurfaceStyle.SOFT_NEUMORPH,
    val blurQualityMode: BlurQualityMode = BlurQualityMode.AUTO,
    val autoUpdateLocation: Boolean = true,
    val fatihaParticipations: Int = 0,
    val dailyTasbeehTotal: Int = 0,
    val savedWalkSteps: Int = 0,
    val backdropStyle: HomeBackdropStyle = HomeBackdropStyle.QUIET_MINIMAL,
    val homeBlocks: List<HomeBlockConfig> = RaqeemBlockCatalog.defaultHomeLayout(),
    val customBlocks: List<CustomBlockPlugin> = emptyList(),
    val salawatTotal: Int = 0,
    val desktopWidgetTheme: DesktopWidgetTheme = DesktopWidgetTheme.LIGHT_MARBLE,
    val desktopWidgetStyles: Map<String, DesktopWidgetStyleConfig> = emptyMap(),
    val keepScreenOnWhileReading: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val showPrayerSeconds: Boolean = true,
    val mushafPaperThemeId: String = "MADINAH_PARCHMENT",
    val duaPaperStyleId: String = "WARM_CREAM",
    val activeTasbeehPresetId: String = "zahra",
    val activeTasbeehCount: Int = 0,
    val activeZahraStage: Int = 0,
    val customRakaatPrayersJson: String = "",
    val preAdhanMinutes: Int = 0,
    val dailyQuranPageGoal: Int = 4,
    val dailyWirdDateKey: String = "",
    val dailyQuranPagesRead: Int = 0,
    val dailyAdhkarMorningDone: Boolean = false,
    val dailyAdhkarEveningDone: Boolean = false,
    val dailyWirdStreakDays: Int = 0,
    val bestWirdStreakDays: Int = 0,
    val lastWirdCompletedDateKey: String = "",
    val smartHomeOrderingEnabled: Boolean = true,
    val homeUsageProfile: HomeUsageProfile = HomeUsageProfile.EMPTY,
    val lastBackupAtMillis: Long = 0L,
    val hasCompletedOnboarding: Boolean = false
) {
    fun currentFontPreset(): FontSizePreset = when {
        quranFontSizeSp <= 21f -> FontSizePreset.SMALL
        quranFontSizeSp >= 32f -> FontSizePreset.EXTRA_LARGE
        quranFontSizeSp >= 27f -> FontSizePreset.LARGE
        else -> FontSizePreset.DEFAULT
    }

    fun effectiveQuranPagesRead(todayKey: String): Int =
        if (dailyWirdDateKey == todayKey) dailyQuranPagesRead.coerceAtLeast(0) else 0

    fun effectiveAdhkarMorningDone(todayKey: String): Boolean =
        dailyWirdDateKey == todayKey && dailyAdhkarMorningDone

    fun effectiveAdhkarEveningDone(todayKey: String): Boolean =
        dailyWirdDateKey == todayKey && dailyAdhkarEveningDone
}

@Immutable
data class DailyWirdProgress(
    val fardDoneCount: Int,
    val quranPagesRead: Int,
    val quranPageGoal: Int,
    val adhkarMorningDone: Boolean,
    val adhkarEveningDone: Boolean,
    val tasbeehCount: Int,
    val tasbeehGoal: Int = 100,
    val streakDays: Int = 0,
    val bestStreakDays: Int = 0
) {
    val isFardComplete: Boolean get() = fardDoneCount >= 5
    val isQuranComplete: Boolean get() = quranPagesRead >= quranPageGoal.coerceAtLeast(1)
    val isAdhkarComplete: Boolean get() = adhkarMorningDone || adhkarEveningDone
    val isTasbeehComplete: Boolean get() = tasbeehCount >= tasbeehGoal

    val completedPillars: Int
        get() = listOf(isFardComplete, isQuranComplete, isAdhkarComplete, isTasbeehComplete).count { it }

    val overallFraction: Float
        get() {
            val p1 = (fardDoneCount.coerceIn(0, 5) / 5f)
            val p2 = (quranPagesRead.toFloat() / quranPageGoal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            val p3 = ((if (adhkarMorningDone) 0.5f else 0f) + (if (adhkarEveningDone) 0.5f else 0f))
            val p4 = (tasbeehCount.toFloat() / tasbeehGoal.toFloat()).coerceIn(0f, 1f)
            return ((p1 + p2 + p3 + p4) / 4f).coerceIn(0f, 1f)
        }

    val isRoutineQualifiedForStreak: Boolean
        get() = completedPillars >= 2 || overallFraction >= 0.65f
}

fun toArabicDigits(value: Int): String = toArabicDigits(value.toString())

fun toArabicDigits(text: String): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    val sb = StringBuilder(text.length)
    for (ch in text) {
        if (ch in '0'..'9') {
            sb.append(arabicDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun formatMinutes12hAr(totalMinutes: Int): String {
    val normalized = ((totalMinutes % 1440) + 1440) % 1440
    val hour24 = normalized / 60
    val minute = normalized % 60
    val period = if (hour24 < 12) "ص" else "م"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    val hStr = hour12.toString().padStart(2, '0')
    val mStr = minute.toString().padStart(2, '0')
    return "${toArabicDigits(hStr)}:${toArabicDigits(mStr)} $period"
}
