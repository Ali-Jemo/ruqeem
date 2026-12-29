package com.example.domain

import java.util.Calendar
import kotlin.math.floor

/**
 * Hijri <-> Gregorian Calendar Engine (Kuwaiti / Tabular Islamic Astronomical Algorithm)
 * with Islamic & Ahl al-Bayt occasions catalog.
 */
object HijriCalendarEngine {

    val hijriMonthsAr = listOf(
        "محرم الحرام",
        "صفر المظفر",
        "ربيع الأول",
        "ربيع الثاني",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب الأصب",
        "شعبان المعظم",
        "رمضان المبارك",
        "شوال المكرم",
        "ذو القعدة",
        "ذو الحجة"
    )

    val gregorianMonthsAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    val weekDaysAr = mapOf(
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة",
        Calendar.SATURDAY to "السبت"
    )

    fun gregorianToJd(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdToGregorian(jd: Int): Triple<Int, Int, Int> {
        val a = jd + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + (m / 10)
        return Triple(year, month, day)
    }

    fun jdToHijri(jd: Int): Triple<Int, Int, Int> {
        val l = jd - 1948440 + 10632
        val n = floor((l - 1).toDouble() / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0).toInt()) * (floor((50 * l2) / 17719.0).toInt()) +
            (floor(l2 / 5670.0).toInt()) * (floor((43 * l2) / 15238.0).toInt())
        val l3 = l2 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val month = floor((24 * l3) / 709.0).toInt()
        val day = l3 - floor((709 * month) / 24.0).toInt()
        val year = 30 * n + j - 30
        return Triple(year, month.coerceIn(1, 12), day.coerceIn(1, 30))
    }

    fun hijriToJd(year: Int, month: Int, day: Int): Int {
        return ((11 * year + 3) / 30) + 354 * year + 30 * month - ((month - 1) / 2) + day + 1948440 - 385
    }

    fun fromGregorian(calendar: Calendar, offsetDays: Int = 0): HijriDate {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        val jd = gregorianToJd(y, m, d) + offsetDays
        val (hy, hm, hd) = jdToHijri(jd)
        val dow = weekDaysAr[calendar.get(Calendar.DAY_OF_WEEK)] ?: ""
        return HijriDate(
            year = hy,
            month = hm,
            day = hd,
            monthNameAr = hijriMonthsAr.getOrElse(hm - 1) { "" },
            dayOfWeekAr = dow
        )
    }

    fun convertGregorianToHijri(year: Int, month: Int, day: Int, offsetDays: Int = 0): HijriDate {
        // Pin to 12:00 local noon to guarantee DST-safe calendar arithmetic across 23h/25h days
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return fromGregorian(cal, offsetDays)
    }

    fun convertHijriToGregorian(hYear: Int, hMonth: Int, hDay: Int, offsetDays: Int = 0): Triple<Int, Int, Int> {
        val jd = hijriToJd(hYear, hMonth, hDay) - offsetDays
        return jdToGregorian(jd)
    }

    /** DST-safe whole-day difference between two calendar dates via Julian Day numbers. */
    fun daysBetween(from: Calendar, to: Calendar): Int {
        val jdFrom = gregorianToJd(
            from.get(Calendar.YEAR),
            from.get(Calendar.MONTH) + 1,
            from.get(Calendar.DAY_OF_MONTH)
        )
        val jdTo = gregorianToJd(
            to.get(Calendar.YEAR),
            to.get(Calendar.MONTH) + 1,
            to.get(Calendar.DAY_OF_MONTH)
        )
        return jdTo - jdFrom
    }

    fun hijriMonthLength(hYear: Int, hMonth: Int): Int {
        val jdStart = hijriToJd(hYear, hMonth, 1)
        val nextYear = if (hMonth == 12) hYear + 1 else hYear
        val nextMonth = if (hMonth == 12) 1 else hMonth + 1
        val jdNext = hijriToJd(nextYear, nextMonth, 1)
        return (jdNext - jdStart).coerceIn(29, 30)
    }

    fun firstDayOfWeekForHijriMonth(hYear: Int, hMonth: Int, offsetDays: Int = 0): Int {
        val (gy, gm, gd) = convertHijriToGregorian(hYear, hMonth, 1, offsetDays)
        val cal = Calendar.getInstance().apply {
            set(gy, gm - 1, gd, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
    }

    fun formatGregorianAr(calendar: Calendar): String {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = gregorianMonthsAr[calendar.get(Calendar.MONTH)]
        val year = calendar.get(Calendar.YEAR)
        return "${toArabicDigits(day)} $month ${toArabicDigits(year)} م"
    }

    val islamicOccasions: List<IslamicOccasion> = listOf(
        IslamicOccasion(1, 1, "رأس السنة الهجرية", "بداية العام الهجري الجديد وتجديد العهد بالطاعة", true),
        IslamicOccasion(1, 10, "يوم عاشوراء", "ذكرى استشهاد الإمام الحسين وأهل بيته وأصحابه (عليهم السلام) في كربلاء", false),
        IslamicOccasion(2, 20, "زيارة الأربعين", "أربعينية الإمام الحسين (عليه السلام) ومسيرة الزائرين الكبرى", false),
        IslamicOccasion(2, 28, "ذكرى وفاة النبي الأكرم (ص)", "ذكرى رحيل خاتم الأنبياء محمد صلى الله عليه وآله وسلم", false),
        IslamicOccasion(3, 12, "أسبوع الوحدة الإسلامية", "ذكرى المولد النبوي الشريف على رواية", true),
        IslamicOccasion(3, 17, "المولد النبوي الشريف", "ولادة الرسول الأعظم محمد (ص) والإمام الصادق (ع)", true),
        IslamicOccasion(4, 8, "ولادة الإمام الحسن العسكري (ع)", "ذكرى مولد الإمام الحسن العسكري عليه السلام", true),
        IslamicOccasion(5, 5, "ولادة السيدة زينب الكبرى (ع)", "ذكرى ولادة عقيلة بني هاشم السيدة زينب عليها السلام", true),
        IslamicOccasion(6, 20, "ولادة السيدة فاطمة الزهراء (ع)", "ذكرى مولد سيدة نساء العالمين فاطمة الزهراء عليها السلام", true),
        IslamicOccasion(7, 1, "غرة شهر رجب الأصب", "بداية الأشهر الحرم وليلة الرغائب في أول خميس منه", true),
        IslamicOccasion(7, 13, "ولادة أمير المؤمنين الإمام علي (ع)", "ولادة الإمام علي بن أبي طالب (ع) في جوف الكعبة المشرفة", true),
        IslamicOccasion(7, 27, "يوم المبعث النبوي الشريف", "ذكرى بعثة النبي محمد (ص) والإسراء والمعراج", true),
        IslamicOccasion(8, 3, "ولادة الإمام الحسين (ع)", "ذكرى ميلاد سيد الشهداء الإمام الحسين عليه السلام", true),
        IslamicOccasion(8, 4, "ولادة أبي الفضل العباس (ع)", "ذكرى ميلاد قمر بني هاشم أبي الفضل العباس عليه السلام", true),
        IslamicOccasion(8, 15, "ليلة النصف من شعبان", "ليلة مباركة وولادة الإمام المهدي المنتظر (عج)", true),
        IslamicOccasion(9, 1, "غرة شهر رمضان المبارك", "بداية شهر الصيام والقرآن والرحمة والمغفرة", true),
        IslamicOccasion(9, 15, "ولادة الإمام الحسن المجتبى (ع)", "ذكرى ميلاد كريم أهل البيت الإمام الحسن عليه السلام", true),
        IslamicOccasion(9, 19, "ليلة القدر الأولى", "أولى ليالي القدر المباركة وإحياء الليل بالقرآن والدعاء", false),
        IslamicOccasion(9, 21, "ليلة القدر الثانية", "ذكرى استشهاد أمير المؤمنين (ع) وليلة القدر المباركة", false),
        IslamicOccasion(9, 23, "ليلة القدر الكبرى", "خير من ألف شهر — إحياء الليلة بقراءة القرآن ودعاء الجوشن", true),
        IslamicOccasion(10, 1, "عيد الفطر المبارك", "عيد الجائزة وإخراج زكاة الفطرة وصلاة العيد", true),
        IslamicOccasion(11, 11, "ولادة الإمام علي الرضا (ع)", "ذكرى ميلاد شمس الشموس الإمام الرضا عليه السلام", true),
        IslamicOccasion(12, 9, "يوم عرفة", "يوم الوقوف بعرفة وقراءة دعاء الإمام الحسين (ع) يوم عرفة", true),
        IslamicOccasion(12, 10, "عيد الأضحى المبارك", "يوم النحر الأكبر وتكبيرات العيد والأضحية", true),
        IslamicOccasion(12, 18, "عيد الغدير الأغر", "يوم الغدير المبارك وتجديد الولاء والمؤاخاة", true),
        IslamicOccasion(12, 24, "يوم المباهلة", "ذكرى آية المباهلة الشريفة وتصدق أمير المؤمنين بالخاتم", true)
    )

    fun occasionsForMonth(hijriMonth: Int): List<IslamicOccasion> =
        islamicOccasions.filter { it.hijriMonth == hijriMonth }.sortedBy { it.hijriDay }

    fun occasionsForDay(hijriMonth: Int, hijriDay: Int): List<IslamicOccasion> =
        islamicOccasions.filter { it.hijriMonth == hijriMonth && it.hijriDay == hijriDay }

    fun gregorianMonthLength(year: Int, month: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(year, (month - 1).coerceIn(0, 11), 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun firstDayOfWeekForGregorianMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(year, (month - 1).coerceIn(0, 11), 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
    }

    fun lunarPhaseNameAr(hijriDay: Int): String = when (hijriDay.coerceIn(1, 30)) {
        1, 2, 3 -> "هلال متزايد"
        4, 5, 6 -> "هلال صاعد"
        7, 8 -> "تربيع أول"
        9, 10, 11, 12 -> "أحدب متزايد"
        13, 14, 15 -> "بدر مكتمل • الأيام البيض"
        16, 17, 18, 19, 20 -> "أحدب متناقص"
        21, 22 -> "تربيع أخير"
        23, 24, 25, 26, 27 -> "هلال متناقص"
        else -> "محاق — استهلال الشهر"
    }

    /** Approximate lunar illumination fraction 0f..1f for Hijri day 1..30. */
    fun lunarIlluminationFraction(hijriDay: Int): Float {
        val d = hijriDay.coerceIn(1, 30)
        val distFromFull = kotlin.math.abs(d - 14.75f)
        return (1f - (distFromFull / 14.75f)).coerceIn(0.04f, 1f)
    }

    /**
     * Finds the nearest upcoming (or today's) Islamic occasion and exact whole days remaining.
     */
    fun nextUpcomingOccasion(todayHijri: HijriDate): Pair<IslamicOccasion, Int> {
        val todayJd = hijriToJd(todayHijri.year, todayHijri.month, todayHijri.day)
        var bestOccasion = islamicOccasions.first()
        var bestDelta = Int.MAX_VALUE
        for (occ in islamicOccasions) {
            val jdThisYear = hijriToJd(todayHijri.year, occ.hijriMonth, occ.hijriDay)
            val delta = if (jdThisYear >= todayJd) {
                jdThisYear - todayJd
            } else {
                hijriToJd(todayHijri.year + 1, occ.hijriMonth, occ.hijriDay) - todayJd
            }
            if (delta < bestDelta) {
                bestDelta = delta
                bestOccasion = occ
            }
        }
        return bestOccasion to bestDelta
    }
}
