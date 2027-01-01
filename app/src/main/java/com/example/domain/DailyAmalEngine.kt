package com.example.domain

import androidx.compose.runtime.Immutable
import com.example.data.seed.DuasCatalog
import java.util.Calendar

@Immutable
data class DailyAmalItem(
    val id: String,
    val duaId: String,
    val badgeAr: String,
    val titleAr: String,
    val subtitleAr: String
)

@Immutable
data class DailyAmalPlan(
    val periodTitleAr: String,
    val dayTitleAr: String,
    val items: List<DailyAmalItem>
)

/**
 * Pure offline engine for authentic daily & nightly Ahlulbayt A'mal (أعمال اليوم والليلة):
 * - Weekday Dua (أدعية الأيام السبعة)
 * - Weekday Ziyarah (زيارات الأيام السبعة المأثورة)
 * - Time-of-day & sacred-night specials (ليلة الجمعة / دعاء كميل / ليلة الأربعاء / التوسل / الندبة / السمات / الصباح / العهد / عاشوراء / التعقيبات)
 * - Seasonal Hijri-month worship acts (محرم وصفر، رجب وشعبان، رمضان، شوال وذو القعدة، عرفة والغدير)
 */
object DailyAmalEngine {

    private val arabicTashkeelRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

    /**
     * Removes Arabic vowel diacritics (التشكيل) while preserving Arabic letters, punctuation, and line breaks.
     */
    fun stripArabicTashkeel(text: String): String = arabicTashkeelRegex.replace(text, "")

    /**
     * Maps day-of-week to the authentic Ziyarah assigned to each day of the week in Mafatih al-Jinan.
     */
    fun weekdayZiyarahId(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SATURDAY -> "ziyarat_prophet"       // يوم السبت: رسول الله (ص)
        Calendar.SUNDAY -> "ziyarat_amin_allah"      // يوم الأحد: أمير المؤمنين والزهراء (ع)
        Calendar.MONDAY -> "ziyarat_warith"          // يوم الإثنين: الإمامان الحسن والحسين (ع)
        Calendar.TUESDAY -> "ziyarat_jamia_short"    // يوم الثلاثاء: الأئمة السجاد والباقر والصادق (ع)
        Calendar.WEDNESDAY -> "ziyarat_ridha"        // يوم الأربعاء: الكاظم والرضا والجواد والهادي (ع)
        Calendar.THURSDAY -> "ziyarat_askariyayn"    // يوم الخميس: الإمام الحسن العسكري (ع)
        Calendar.FRIDAY -> "ziyarat_al_yasin"        // يوم الجمعة: صاحب الزمان (عج)
        else -> "ziyarat_ashura"
    }

    /**
     * Maps Hijri month (1..12) to its seasonal worship acts guide in DuasCatalog, if applicable.
     */
    fun seasonalHijriActId(hijriMonth: Int): String? = when (hijriMonth) {
        1, 2 -> "acts_muharram_safar"
        7, 8 -> "acts_rajab_shaban"
        9 -> "acts_ramadan_qadr"
        10, 11 -> "acts_shawwal_dhulqidah"
        12 -> "acts_arafah_ghadeer"
        else -> null
    }

    fun buildPlan(
        calendar: Calendar = Calendar.getInstance(),
        hijriOffsetDays: Int = 0
    ): DailyAmalPlan {
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val hijri = HijriCalendarEngine.fromGregorian(calendar, hijriOffsetDays)
        val dayNameAr = HijriCalendarEngine.weekDaysAr[dayOfWeek] ?: "اليوم"

        val isThursdayNight = dayOfWeek == Calendar.THURSDAY && hour >= 18
        val isTuesdayNight = dayOfWeek == Calendar.TUESDAY && hour >= 18
        val isFridayMorning = dayOfWeek == Calendar.FRIDAY && hour in 4..12
        val isFridayAfternoon = dayOfWeek == Calendar.FRIDAY && hour in 13..18
        val isLateNight = hour >= 21 || hour in 0..3

        val periodTitleAr = when {
            isThursdayNight -> "أعمال ليلة الجمعة المباركة"
            isFridayMorning -> "أعمال صباح الجمعة المبارك"
            isFridayAfternoon -> "أعمال عصر يوم الجمعة"
            isTuesdayNight -> "أعمال ليلة الأربعاء (ليلة التوسل)"
            hour in 4..10 -> "أعمال الفجر والصباح"
            hour in 11..16 -> "أعمال النهار والتعقيبات"
            isLateNight -> "أعمال الليل وما قبل النوم"
            else -> "أعمال المساء والغروب"
        }

        val dayTitleAr = "يوم $dayNameAr • ${toArabicDigits(hijri.day)} ${hijri.monthNameAr}"

        val candidates = mutableListOf<Pair<String, String>>() // badgeAr to duaId

        // 1. Sacred night / peak-window highlight first
        when {
            isThursdayNight -> {
                candidates += "ليلة الجمعة" to "dua_kumayl"
                candidates += "أعمال الليلة" to "acts_friday_night"
            }
            isFridayMorning -> {
                candidates += "صباح الجمعة" to "dua_nudbah"
                candidates += "برنامج الجمعة" to "acts_friday_day"
            }
            isFridayAfternoon -> {
                candidates += "ساعة الاستجابة" to "dua_simat"
                candidates += "برنامج الجمعة" to "acts_friday_day"
            }
            isTuesdayNight -> {
                candidates += "ليلة الأربعاء" to "dua_tawassul"
                candidates += "أعمال النوم" to "acts_before_sleep"
            }
            hour in 4..10 -> {
                candidates += "دعاء الصباح" to "dua_sabah"
                candidates += "ورد الفجر" to "dua_ahd"
                candidates += "أذكار الصباح" to "acts_morning_evening"
            }
            hour in 11..16 -> {
                candidates += "زيارة مأثورة" to "ziyarat_ashura"
                candidates += "تعقيب الوقت" to "taqib_dhuhr"
            }
            isLateNight -> {
                candidates += "قبل النوم" to "acts_before_sleep"
                candidates += "صلاة الليل" to "prayer_salat_al_layl"
            }
            else -> {
                candidates += "أذكار المساء" to "acts_morning_evening"
                candidates += "ورد المساء" to "dua_faraj"
            }
        }

        // 2. Weekday Dua (أدعية الأيام السبعة)
        val todayDua = DuasCatalog.duaForToday(calendar)
        candidates += "دعاء اليوم" to todayDua.id

        // 3. Weekday Ziyarah (زيارات الأيام السبعة)
        candidates += "زيارة اليوم" to weekdayZiyarahId(dayOfWeek)

        // 4. Seasonal Hijri-month worship acts when in a blessed season
        seasonalHijriActId(hijri.month)?.let { actId ->
            candidates += "موسم الشهر" to actId
        }

        val seenDuaIds = LinkedHashSet<String>()
        val resolved = ArrayList<DailyAmalItem>(5)
        for ((badge, duaId) in candidates) {
            if (!seenDuaIds.add(duaId)) continue
            val dua = DuasCatalog.duaById(duaId) ?: continue
            resolved += DailyAmalItem(
                id = "${hijri.year}_${hijri.month}_${hijri.day}_$duaId",
                duaId = dua.id,
                badgeAr = badge,
                titleAr = dua.titleAr,
                subtitleAr = dua.subtitleAr
            )
            if (resolved.size >= 5) break
        }

        return DailyAmalPlan(
            periodTitleAr = periodTitleAr,
            dayTitleAr = dayTitleAr,
            items = resolved
        )
    }

    /**
     * Stable YYYY-MM-DD key for persisting daily completion state.
     */
    fun dateKey(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(java.util.Locale.US, y, m, d)
    }
}
