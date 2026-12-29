package com.example.data.seed

import com.example.R
import com.example.domain.CityLocation
import com.example.domain.HolyDestination
import com.example.domain.MuezzinItem
import com.example.domain.PilgrimSite
import com.example.domain.TasbeehPreset
import com.example.domain.WallpaperItem

object RaqeemStaticData {

    val cities: List<CityLocation> = listOf(
        CityLocation("karbala", "كربلاء المقدسة", "العراق", 32.6160, 44.0249, 3.0),
        CityLocation("najaf", "النجف الأشرف", "العراق", 31.9965, 44.3148, 3.0),
        CityLocation("baghdad", "بغداد", "العراق", 33.3152, 44.3661, 3.0),
        CityLocation("basra", "البصرة", "العراق", 30.5085, 47.7804, 3.0),
        CityLocation("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, 3.0),
        CityLocation("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6112, 3.0),
        CityLocation("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, 3.0),
        CityLocation("jerusalem", "القدس الشريف", "فلسطين", 31.7767, 35.2345, 2.0),
        CityLocation("damascus", "دمشق", "سوريا", 33.5138, 36.2765, 3.0),
        CityLocation("beirut", "بيروت", "لبنان", 33.8938, 35.5018, 2.0),
        CityLocation("cairo", "القاهرة", "مصر", 30.0444, 31.2357, 2.0),
        CityLocation("kuwait", "مدينة الكويت", "الكويت", 29.3759, 47.9774, 3.0),
        CityLocation("manama", "المنامة", "البحرين", 26.2285, 50.5860, 3.0),
        CityLocation("doha", "الدوحة", "قطر", 25.2854, 51.5310, 3.0),
        CityLocation("dubai", "دبي", "الإمارات", 25.2048, 55.2708, 4.0),
        CityLocation("muscat", "مسقط", "عُمان", 23.5880, 58.3829, 4.0),
        CityLocation("amman", "عمّان", "الأردن", 31.9454, 35.9284, 3.0),
        CityLocation("sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, 3.0),
        CityLocation("tehran", "طهران", "إيران", 35.6892, 51.3890, 3.5),
        CityLocation("mashhad", "مشهد المقدسة", "إيران", 36.2880, 59.6157, 3.5),
        CityLocation("qom", "قم المقدسة", "إيران", 34.6416, 50.8746, 3.5),
        CityLocation("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, 3.0),
        CityLocation("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, 1.0),
        CityLocation("tunis", "تونس", "تونس", 36.8065, 10.1815, 1.0),
        CityLocation("london", "لندن", "المملكة المتحدة", 51.5074, -0.1278, 0.0),
        CityLocation("dearborn", "ديربورن - ميشيغان", "الولايات المتحدة", 42.3223, -83.1763, -5.0)
    )

    val holyDestinations: List<HolyDestination> = listOf(
        HolyDestination("kaaba", "الكعبة المشرفة (القبلة)", "مكة المكرمة", 21.422487, 39.826206, isKaaba = true),
        HolyDestination("madinah", "المسجد النبوي الشريف", "المدينة المنورة", 24.467210, 39.611157),
        HolyDestination("karbala", "مرقد الإمام الحسين والعباس (ع)", "كربلاء المقدسة", 32.616368, 44.032350),
        HolyDestination("najaf", "مرقد الإمام علي (ع)", "النجف الأشرف", 31.995857, 44.314380),
        HolyDestination("kadhimiya", "العتبة الكاظمية المقدسة", "بغداد - الكاظمية", 33.379957, 44.337803),
        HolyDestination("samarra", "العتبة العسكرية المقدسة", "سامراء المقدسة", 34.198667, 43.873444),
        HolyDestination("zainab", "مقام السيدة زينب (ع)", "دمشق", 33.444321, 36.340986),
        HolyDestination("mashhad", "مرقد الإمام الرضا (ع)", "مشهد المقدسة", 36.288016, 59.615731),
        HolyDestination("aqsa", "المسجد الأقصى المبارك", "القدس الشريف", 31.776700, 35.234500)
    )

    val tasbeehPresets: List<TasbeehPreset> = listOf(
        TasbeehPreset(
            id = "zahra",
            titleAr = "تسبيح السيدة الزهراء (ع)",
            phraseAr = "الله أكبر (٣٤) • الحمد لله (٣٣) • سبحان الله (٣٣)",
            targetCount = 100,
            isZahraSequence = true
        ),
        TasbeehPreset(
            id = "salawat",
            titleAr = "الصلوات المحمدية",
            phraseAr = "اللهم صلِّ على محمد وآل محمد",
            targetCount = 100
        ),
        TasbeehPreset(
            id = "istighfar",
            titleAr = "الاستغفار والتوبة",
            phraseAr = "أستغفر الله ربي وأتوب إليه",
            targetCount = 70
        ),
        TasbeehPreset(
            id = "subhan",
            titleAr = "التسبيح والتحميد",
            phraseAr = "سبحان الله وبحمده سبحان الله العظيم",
            targetCount = 100
        ),
        TasbeehPreset(
            id = "tahlil",
            titleAr = "كلمة التوحيد",
            phraseAr = "لا إله إلا الله وحده لا شريك له",
            targetCount = 100
        ),
        TasbeehPreset(
            id = "hawqala",
            titleAr = "الحوقلة",
            phraseAr = "لا حول ولا قوة إلا بالله العلي العظيم",
            targetCount = 33
        ),
        TasbeehPreset(
            id = "open",
            titleAr = "تسبيح مفتوح",
            phraseAr = "سبحان الله والحمد لله ولا إله إلا الله والله أكبر",
            targetCount = 1000
        )
    )

    val pilgrimSites: List<PilgrimSite> = listOf(
        PilgrimSite(
            id = "imam_hussein",
            nameAr = "العتبة الحسينية والعباسية المقدسة",
            cityAr = "كربلاء المقدسة",
            summaryAr = "مثوى سيد الشهداء الإمام الحسين وأخيه أبي الفضل العباس (عليهما السلام) وساحة ما بين الحرمين الشريفين.",
            etiquetteAr = "يُستحب الغسل قبل الدخول، والاستئذان عند الباب الشريف، وقراءة زيارة وارث وزيارة أبي الفضل العباس عليه السلام وصلاة ركعتي الزيارة.",
            latitude = 32.616368,
            longitude = 44.032350
        ),
        PilgrimSite(
            id = "imam_ali",
            nameAr = "العتبة العلوية المقدسة",
            cityAr = "النجف الأشرف",
            summaryAr = "مرقد أمير المؤمنين الإمام علي بن أبي طالب (عليه السلام)، نقطة انطلاق مسيرة الزائرين نحو كربلاء.",
            etiquetteAr = "يُستحب الوقوف عند باب الحرم الطاهر والاستئذان وقراءة زيارة أمين الله المشهورة بخشوع وطمأنينة.",
            latitude = 31.995857,
            longitude = 44.314380
        ),
        PilgrimSite(
            id = "kufa_mosque",
            nameAr = "مسجد الكوفة المعظم",
            cityAr = "الكوفة - النجف",
            summaryAr = "أحد أقدم المساجد الأربعة المعظمة، يضم محراب أمير المؤمنين (ع) ومقامات الأنبياء عليهم السلام.",
            etiquetteAr = "يُستحب الإتيان بأعمال مسجد الكوفة والصلاة عند مقاماته المباركة والتصدق والإكثار من الذكر.",
            latitude = 32.028750,
            longitude = 44.400900
        ),
        PilgrimSite(
            id = "kadhimiya",
            nameAr = "العتبة الكاظمية المقدسة",
            cityAr = "بغداد - الكاظمية",
            summaryAr = "مرقد الإمامين موسى الكاظم ومحمد الجواد (عليهما السلام) في جانب الكرخ من بغداد.",
            etiquetteAr = "يُستحب السلام على الإمامين الجوادين (ع) والدعاء بقضاء الحوائج وصلاة ركعتين عند كل ضريح.",
            latitude = 33.379957,
            longitude = 44.337803
        ),
        PilgrimSite(
            id = "samarra",
            nameAr = "العتبة العسكرية المقدسة",
            cityAr = "سامراء المقدسة",
            summaryAr = "مرقد الإمامين علي الهادي والحسن العسكري (عليهما السلام) وسرداب الغيبة الشريف.",
            etiquetteAr = "يُستحب قراءة زيارة الإمامين العسكريين وزيارة آل ياسين ودعاء الفرج بتوجه وخشوع.",
            latitude = 34.198667,
            longitude = 43.873444
        ),
        PilgrimSite(
            id = "masjid_haram",
            nameAr = "المسجد الحرام والكعبة المشرفة",
            cityAr = "مكة المكرمة",
            summaryAr = "قبلة المسلمين وأقدس بقاع الأرض، مثابة للناس وأمناً.",
            etiquetteAr = "يُستحب الدخول بالسكينة والوقار والتلبية عند الإحرام والطواف حول البيت العتيق وصلاة ركعتين خلف مقام إبراهيم.",
            latitude = 21.422487,
            longitude = 39.826206
        ),
        PilgrimSite(
            id = "masjid_nabawi",
            nameAr = "المسجد النبوي الشريف",
            cityAr = "المدينة المنورة",
            summaryAr = "مسجد خاتم الأنبياء محمد (صلى الله عليه وآله) والروضة الشريفة وبقيع الغرقد.",
            etiquetteAr = "يُستحب الصلاة في الروضة الشريفة وإهداء السلام للنبي الأكرم (ص) وزيارة أئمة البقيع (عليهم السلام).",
            latitude = 24.467210,
            longitude = 39.611157
        )
    )

    val wallpapers: List<WallpaperItem> = listOf(
        WallpaperItem(
            id = "wp_shrine",
            titleAr = "القبة الذهبية تحت السماء المرصعة",
            categoryAr = "المراقد المقدسة",
            drawableRes = R.drawable.img_wallpaper_shrine_1798542814551
        ),
        WallpaperItem(
            id = "wp_kaaba",
            titleAr = "قبلة المؤمنين — الكعبة المشرفة",
            categoryAr = "الحرمين الشريفين",
            drawableRes = R.drawable.img_wallpaper_kaaba_1798542810704
        ),
        WallpaperItem(
            id = "wp_quran",
            titleAr = "نور القرآن والفانوس",
            categoryAr = "قرآنيات",
            drawableRes = R.drawable.img_wallpaper_quran_1798542812053
        ),
        WallpaperItem(
            id = "wp_sanctuary",
            titleAr = "أروقة المسجد عند الغسق",
            categoryAr = "عمارة إسلامية",
            drawableRes = R.drawable.img_hero_sanctuary_1798542810713
        )
    )

    val muezzins: List<MuezzinItem> = listOf(
        MuezzinItem(
            id = "alkafeel",
            nameAr = "أذان حسيني (كربلاء المقدسة)",
            originAr = "كربلاء المقدسة — مقام حجازي",
            previewStreamUrl = "https://archive.org/download/azan_shia/Azan/azan_Hussaini.mp3"
        ),
        MuezzinItem(
            id = "halawaji",
            nameAr = "أذان أباذر الحلواجي",
            originAr = "البحرين / العراق",
            previewStreamUrl = "https://archive.org/download/azan_shia/Azan/azan_halawaji.mp3"
        ),
        MuezzinItem(
            id = "moazenzadeh",
            nameAr = "أذان مؤذن زاده أردبيلي",
            originAr = "المقام البياتي الخالد",
            previewStreamUrl = "https://archive.org/download/azan_shia/Azan/azan_moazenzadeh.mp3"
        ),
        MuezzinItem(
            id = "makkah",
            nameAr = "أذان الحرم المكي الشريف",
            originAr = "مكة المكرمة",
            previewStreamUrl = "https://archive.org/download/full-madinah.mp3/full-makkah.mp3.mp3"
        ),
        MuezzinItem(
            id = "madinah",
            nameAr = "أذان المسجد النبوي الشريف",
            originAr = "المدينة المنورة",
            previewStreamUrl = "https://archive.org/download/full-madinah.mp3/full-madinah.mp3.mp3"
        ),
        MuezzinItem(
            id = "al_aqsa",
            nameAr = "أذان المسجد الأقصى المبارك",
            originAr = "القدس الشريف",
            previewStreamUrl = "https://archive.org/download/AzanMagribDomeOfRockFri11.4.14/Azan%20Magrib%20Dome%20of%20Rock%20Fri%2011.4.14.mp3"
        )
    )
}
