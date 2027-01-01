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
        // ==================== 1. محرم الحرام ====================
        IslamicOccasion(1, 1, "رأس السنة الهجرية", "بداية العام الهجري الجديد وتجديد العهد بالطاعة والصيام المستحب", true),
        IslamicOccasion(1, 2, "ورود الإمام الحسين (ع) إلى كربلاء", "نزول ركب أبي عبد الله الحسين (ع) وأهل بيته بأرض كربلاء سنة ٦١ هـ", false),
        IslamicOccasion(1, 7, "منع الماء عن مخيّم الإمام الحسين (ع)", "بداية حصار الماء على آل بيت النبوة في كربلاء المقدسة", false),
        IslamicOccasion(1, 9, "يوم تاسوعاء", "يوم الوفاء والإباء وذكرى قمر بني هاشم أبي الفضل العباس (ع)", false),
        IslamicOccasion(1, 10, "يوم عاشوراء", "ذكرى استشهاد الإمام الحسين وأهل بيته وأصحابه (عليهم السلام) في كربلاء", false),
        IslamicOccasion(1, 12, "دفن الأجساد الطاهرة في كربلاء", "مواراة شهداء الطف الطاهرين على يد الإمام السجاد (ع) وبني أسد", false),
        IslamicOccasion(1, 25, "شهادة الإمام زين العابدين (ع)", "ذكرى استشهاد الإمام علي بن الحسين السجاد عليه السلام (٩٥ هـ)", false),

        // ==================== 2. صفر المظفر ====================
        IslamicOccasion(2, 1, "دخول سبايا أهل البيت (ع) إلى الشام", "ورود موكب العقيلة زينب والإمام السجاد (ع) إلى دمشق", false),
        IslamicOccasion(2, 5, "شهادة السيدة رقية بنت الإمام الحسين (ع)", "ذكرى رحيل الطفلة المظلومة السيدة رقية عليها السلام في الشام", false),
        IslamicOccasion(2, 7, "ولادة الإمام موسى الكاظم (ع)", "ذكرى ميلاد باب الحوائج الإمام موسى بن جعفر الكاظم عليه السلام (١٢٨ هـ)", true),
        IslamicOccasion(2, 20, "زيارة الأربعين", "أربعينية الإمام الحسين (عليه السلام) ومسيرة الزائرين المليونية الكبرى", false),
        IslamicOccasion(2, 28, "ذكرى وفاة النبي الأكرم (ص)", "ذكرى رحيل خاتم الأنبياء محمد صلى الله عليه وآله وسلم وشهادة الإمام الحسن المجتبى (ع) على رواية", false),
        IslamicOccasion(2, 30, "شهادة الإمام علي الرضا (ع)", "ذكرى استشهاد شمس الشموس الإمام علي بن موسى الرضا عليه السلام في طوس (٢٠٣ هـ)", false),

        // ==================== 3. ربيع الأول ====================
        IslamicOccasion(3, 1, "ليلة المبيت والهجرة النبوية", "مبيت أمير المؤمنين (ع) في فراش النبي (ص) وهجرة الرسول إلى المدينة", true),
        IslamicOccasion(3, 8, "شهادة الإمام الحسن العسكري (ع)", "ذكرى استشهاد الإمام أبي محمد الحسن العسكري عليه السلام في سامراء (٢٦٠ هـ)", false),
        IslamicOccasion(3, 9, "تتويج الإمام المهدي المنتظر (عج)", "بداية إمامة صاحب العصر والزمان عجل الله تعالى فرجه الشريف", true),
        IslamicOccasion(3, 12, "أسبوع الوحدة الإسلامية", "ذكرى المولد النبوي الشريف على رواية وبداية أسبوع الوحدة الإسلامية", true),
        IslamicOccasion(3, 17, "المولد النبوي الشريف وولادة الإمام الصادق (ع)", "ولادة الرسول الأعظم محمد (ص) والإمام جعفر بن محمد الصادق (ع)", true),

        // ==================== 4. ربيع الثاني ====================
        IslamicOccasion(4, 8, "ولادة الإمام الحسن العسكري (ع)", "ذكرى مولد الإمام الحسن العسكري عليه السلام في المدينة المنورة (٢٣٢ هـ)", true),
        IslamicOccasion(4, 10, "وفاة السيدة فاطمة المعصومة (ع)", "ذكرى رحيل كريمة أهل البيت السيدة فاطمة بنت الإمام الكاظم (ع) في قم (٢٠١ هـ)", false),
        IslamicOccasion(4, 14, "يوم نصرة الحق والقيام بثأر كربلاء", "ذكرى الانتصار لثأر شهداء كربلاء المباركة", true),

        // ==================== 5. جمادى الأولى ====================
        IslamicOccasion(5, 5, "ولادة السيدة زينب الكبرى (ع)", "ذكرى ولادة عقيلة بني هاشم وبطلة كربلاء السيدة زينب عليها السلام", true),
        IslamicOccasion(5, 13, "شهادة السيدة فاطمة الزهراء (ع) — الرواية الأولى", "ذكرى استشهاد الصديقة الطاهرة فاطمة الزهراء عليها السلام (الأيام الفاطمية الأولى)", false),
        IslamicOccasion(5, 15, "ولادة الإمام زين العابدين (ع) على رواية", "ذكرى ميلاد سيد الساجدين الإمام علي بن الحسين عليه السلام", true),

        // ==================== 6. جمادى الآخرة ====================
        IslamicOccasion(6, 3, "شهادة السيدة فاطمة الزهراء (ع) — الرواية المشهورة", "ذكرى استشهاد سيدة نساء العالمين الصديقة الكبرى فاطمة الزهراء عليها السلام (١١ هـ)", false),
        IslamicOccasion(6, 13, "وفاة السيدة أم البنين (ع)", "ذكرى رحيل والدة أبي الفضل العباس وباب الحوائج السيدة فاطمة بنت حزام (ع)", false),
        IslamicOccasion(6, 20, "ولادة السيدة فاطمة الزهراء (ع)", "ذكرى مولد الصديقة الكبرى سيدة نساء العالمين فاطمة الزهراء عليها السلام", true),

        // ==================== 7. رجب الأصب ====================
        IslamicOccasion(7, 1, "غرة شهر رجب وولادة الإمام الباقر (ع)", "بداية شهر رجب الأصب وولادة الإمام محمد بن علي الباقر عليه السلام (٥٧ هـ)", true),
        IslamicOccasion(7, 3, "شهادة الإمام علي الهادي (ع)", "ذكرى استشهاد الإمام علي بن محمد النقي الهادي عليه السلام في سامراء (٢٥٤ هـ)", false),
        IslamicOccasion(7, 10, "ولادة الإمام محمد الجواد (ع)", "ذكرى ميلاد الإمام التقي محمد بن علي الجواد عليه السلام (١٩٥ هـ)", true),
        IslamicOccasion(7, 13, "ولادة أمير المؤمنين الإمام علي (ع)", "ولادة الإمام علي بن أبي طالب (ع) في جوف الكعبة المشرفة وبداية الأيام البيض", true),
        IslamicOccasion(7, 15, "يوم النصف من رجب وعمل أم داود", "يوم شريف يُقرأ فيه دعاء أم داود وذكرى وفاة السيدة زينب الكبرى (ع) على رواية", false),
        IslamicOccasion(7, 25, "شهادة الإمام موسى الكاظم (ع)", "ذكرى استشهاد الإمام موسى بن جعفر الكاظم عليه السلام في بغداد (١٨٣ هـ)", false),
        IslamicOccasion(7, 26, "وفاة أبي طالب مؤمن قريش (ع)", "ذكرى رحيل كافل النبي وحامي الرسالة أبي طالب عليه السلام", false),
        IslamicOccasion(7, 27, "يوم المبعث النبوي الشريف", "ذكرى بعثة النبي الأكرم محمد (ص) والإسراء والمعراج — من أعظم الأعياد", true),

        // ==================== 8. شعبان المعظم ====================
        IslamicOccasion(8, 1, "غرة شهر شعبان المعظم", "بداية شهر النبي الأكرم (ص) والمناجاة الشعبانية المباركة", true),
        IslamicOccasion(8, 3, "ولادة الإمام الحسين (ع)", "ذكرى ميلاد سيد الشهداء أبي عبد الله الحسين عليه السلام (٤ هـ)", true),
        IslamicOccasion(8, 4, "ولادة أبي الفضل العباس (ع)", "ذكرى ميلاد قمر بني هاشم وحامل لواء الطف أبي الفضل العباس عليه السلام", true),
        IslamicOccasion(8, 5, "ولادة الإمام زين العابدين (ع)", "ذكرى ميلاد الإمام علي بن الحسين السجاد عليه السلام (٣٨ هـ)", true),
        IslamicOccasion(8, 11, "ولادة علي الأكبر بن الحسين (ع)", "ذكرى ميلاد أشبه الناس خَلقاً وخُلقاً ومنطقاً برسول الله (ص)", true),
        IslamicOccasion(8, 15, "ليلة النصف من شعبان وولادة الإمام المهدي (عج)", "ليلة مباركة وذكرى ميلاد منقذ البشرية الإمام الحجة بن الحسن (عج) سنة ٢٥٥ هـ", true),

        // ==================== 9. رمضان المبارك ====================
        IslamicOccasion(9, 1, "غرة شهر رمضان المبارك", "بداية شهر الصيام والقرآن وضيافة الرحمن والرحمة والمغفرة", true),
        IslamicOccasion(9, 10, "وفاة السيدة خديجة الكبرى (ع)", "ذكرى رحيل أم المؤمنين وناصرة الرسالة السيدة خديجة بنت خويلد عليها السلام", false),
        IslamicOccasion(9, 15, "ولادة الإمام الحسن المجتبى (ع)", "ذكرى ميلاد كريم أهل البيت وسبط النبي الأكبر الإمام الحسن عليه السلام (٣ هـ)", true),
        IslamicOccasion(9, 17, "غزوة بدر الكبرى", "يوم الفرقان ونصر المؤمنين الأول في الإسلام سنة ٢ هـ", true),
        IslamicOccasion(9, 19, "ليلة القدر الأولى وجرح أمير المؤمنين (ع)", "أولى ليالي القدر المباركة وضربة المحراب في مسجد الكوفة المعظم", false),
        IslamicOccasion(9, 20, "فتح مكة المكرمة", "اليوم الذي أُعزّ فيه الإسلام وطُهّر البيت الحرام سنة ٨ هـ", true),
        IslamicOccasion(9, 21, "ليلة القدر الثانية وشهادة الإمام علي (ع)", "ذكرى استشهاد أمير المؤمنين الإمام علي بن أبي طالب (ع) سنة ٤٠ هـ وإحياء ليلة القدر", false),
        IslamicOccasion(9, 23, "ليلة القدر الكبرى", "ليلة الجهني — خير من ألف شهر، إحياء الليلة بالقرآن ودعاء الجوشن والزيارة", true),

        // ==================== 10. شوال المكرم ====================
        IslamicOccasion(10, 1, "عيد الفطر المبارك", "عيد الجائزة وإخراج زكاة الفطرة وصلاة العيد وصلة الأرحام", true),
        IslamicOccasion(10, 8, "ذكرى هدم قبور أئمة البقيع (ع)", "اليوم العالمي للبقيع وذكرى الاعتداء على مراقد أئمة البقيع الغرقد", false),
        IslamicOccasion(10, 15, "استشهاد الحمزة وشهداء أُحد (رض)", "ذكرى غزوة أُحد واستشهاد سيد الشهداء حمزة بن عبد المطلب", false),
        IslamicOccasion(10, 25, "شهادة الإمام جعفر الصادق (ع)", "ذكرى استشهاد رئيس المذهب ومؤسس المدرسة العلمية الإمام الصادق عليه السلام (١٤٨ هـ)", false),

        // ==================== 11. ذو القعدة ====================
        IslamicOccasion(11, 1, "ولادة السيدة فاطمة المعصومة (ع)", "ذكرى ميلاد كريمة أهل البيت السيدة فاطمة بنت الإمام الكاظم عليها السلام (١٧٣ هـ)", true),
        IslamicOccasion(11, 11, "ولادة الإمام علي الرضا (ع)", "ذكرى ميلاد شمس الشموس وأنيس النفوس الإمام الرضا عليه السلام (١٤٨ هـ)", true),
        IslamicOccasion(11, 23, "يوم الزيارة المخصوصة للإمام الرضا (ع)", "يوم مستحب لزيارة الإمام الرضا (ع) من قرب وبُعد", true),
        IslamicOccasion(11, 25, "يوم دحو الأرض", "أحد الأيام الأربعة المخصوصة بالصيام؛ يوم بُسطت الأرض من تحت الكعبة المشرفة", true),
        IslamicOccasion(11, 29, "شهادة الإمام محمد الجواد (ع)", "ذكرى استشهاد الإمام محمد بن علي الجواد عليه السلام في بغداد (٢٢٠ هـ)", false),

        // ==================== 12. ذو الحجة ====================
        IslamicOccasion(12, 1, "زواج النورين الإمام علي والزهراء (ع)", "ذكرى الزواج المبارك لأمير المؤمنين الإمام علي من السيدة فاطمة الزهراء (ع)", true),
        IslamicOccasion(12, 7, "شهادة الإمام محمد الباقر (ع)", "ذكرى استشهاد باقر علوم الأولين والآخرين الإمام محمد الباقر عليه السلام (١١٤ هـ)", false),
        IslamicOccasion(12, 8, "يوم التروية وخروج الإمام الحسين (ع)", "يوم التروية وبداية مناسك الحج وخروج الإمام الحسين (ع) من مكة نحو العراق", false),
        IslamicOccasion(12, 9, "يوم عرفة وشهادة مسلم بن عقيل (ع)", "يوم الوقوف بعرفة وقراءة دعاء الإمام الحسين (ع) وذكرى شهادة السفير مسلم بن عقيل (ع)", true),
        IslamicOccasion(12, 10, "عيد الأضحى المبارك", "يوم النحر الأكبر وتكبيرات العيد والأضحية وإدخال السرور على المؤمنين", true),
        IslamicOccasion(12, 15, "ولادة الإمام علي الهادي (ع)", "ذكرى ميلاد الإمام علي بن محمد الهادي عليه السلام (٢١٢ هـ)", true),
        IslamicOccasion(12, 18, "عيد الغدير الأغر", "عيد الله الأكبر ويوم إكمال الدين وإتمام النعمة وتجديد الولاء والمؤاخاة", true),
        IslamicOccasion(12, 24, "يوم المباهلة ونزول آية التصدق بالخاتم", "ذكرى مباهلة النبي (ص) وأهل الكساء وتصدق أمير المؤمنين (ع) بالخاتم في الركوع", true),
        IslamicOccasion(12, 25, "نزول سورة هل أتى (الإنسان)", "ذكرى إيثار أهل البيت (ع) وإطعام المسكين واليتيم والأسير", true)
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
