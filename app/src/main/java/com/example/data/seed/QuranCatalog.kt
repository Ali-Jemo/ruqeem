package com.example.data.seed

import com.example.domain.AyahItem
import com.example.domain.SurahMeta

object QuranCatalog {

    val allSurahs: List<SurahMeta> = listOf(
        SurahMeta(1, "الفاتحة", "Al-Fatihah", 7, true, 1, 1),
        SurahMeta(2, "البقرة", "Al-Baqarah", 286, false, 1, 2),
        SurahMeta(3, "آل عمران", "Ali 'Imran", 200, false, 3, 50),
        SurahMeta(4, "النساء", "An-Nisa", 176, false, 4, 77),
        SurahMeta(5, "المائدة", "Al-Ma'idah", 120, false, 6, 106),
        SurahMeta(6, "الأنعام", "Al-An'am", 165, true, 7, 128),
        SurahMeta(7, "الأعراف", "Al-A'raf", 206, true, 8, 151),
        SurahMeta(8, "الأنفال", "Al-Anfal", 75, false, 9, 177),
        SurahMeta(9, "التوبة", "At-Tawbah", 129, false, 10, 187),
        SurahMeta(10, "يونس", "Yunus", 109, true, 11, 208),
        SurahMeta(11, "هود", "Hud", 123, true, 11, 221),
        SurahMeta(12, "يوسف", "Yusuf", 111, true, 12, 235),
        SurahMeta(13, "الرعد", "Ar-Ra'd", 43, false, 13, 249),
        SurahMeta(14, "إبراهيم", "Ibrahim", 52, true, 13, 255),
        SurahMeta(15, "الحجر", "Al-Hijr", 99, true, 14, 262),
        SurahMeta(16, "النحل", "An-Nahl", 128, true, 14, 267),
        SurahMeta(17, "الإسراء", "Al-Isra", 111, true, 15, 282),
        SurahMeta(18, "الكهف", "Al-Kahf", 110, true, 15, 293),
        SurahMeta(19, "مريم", "Maryam", 98, true, 16, 305),
        SurahMeta(20, "طه", "Taha", 135, true, 16, 312),
        SurahMeta(21, "الأنبياء", "Al-Anbya", 112, true, 17, 322),
        SurahMeta(22, "الحج", "Al-Hajj", 78, false, 17, 332),
        SurahMeta(23, "المؤمنون", "Al-Mu'minun", 118, true, 18, 342),
        SurahMeta(24, "النور", "An-Nur", 64, false, 18, 350),
        SurahMeta(25, "الفرقان", "Al-Furqan", 77, true, 18, 359),
        SurahMeta(26, "الشعراء", "Ash-Shu'ara", 227, true, 19, 367),
        SurahMeta(27, "النمل", "An-Naml", 93, true, 19, 377),
        SurahMeta(28, "القصص", "Al-Qasas", 88, true, 20, 385),
        SurahMeta(29, "العنكبوت", "Al-'Ankabut", 69, true, 20, 396),
        SurahMeta(30, "الروم", "Ar-Rum", 60, true, 21, 404),
        SurahMeta(31, "لقمان", "Luqman", 34, true, 21, 411),
        SurahMeta(32, "السجدة", "As-Sajdah", 30, true, 21, 415),
        SurahMeta(33, "الأحزاب", "Al-Ahzab", 73, false, 21, 418),
        SurahMeta(34, "سبأ", "Saba", 54, true, 22, 428),
        SurahMeta(35, "فاطر", "Fatir", 45, true, 22, 434),
        SurahMeta(36, "يس", "Ya-Sin", 83, true, 22, 440),
        SurahMeta(37, "الصافات", "As-Saffat", 182, true, 23, 446),
        SurahMeta(38, "ص", "Sad", 88, true, 23, 453),
        SurahMeta(39, "الزمر", "Az-Zumar", 75, true, 23, 458),
        SurahMeta(40, "غافر", "Ghafir", 85, true, 24, 467),
        SurahMeta(41, "فصلت", "Fussilat", 54, true, 24, 477),
        SurahMeta(42, "الشورى", "Ash-Shuraa", 53, true, 25, 483),
        SurahMeta(43, "الزخرف", "Az-Zukhruf", 89, true, 25, 489),
        SurahMeta(44, "الدخان", "Ad-Dukhan", 59, true, 25, 496),
        SurahMeta(45, "الجاثية", "Al-Jathiyah", 37, true, 25, 499),
        SurahMeta(46, "الأحقاف", "Al-Ahqaf", 35, true, 26, 502),
        SurahMeta(47, "محمد", "Muhammad", 38, false, 26, 507),
        SurahMeta(48, "الفتح", "Al-Fath", 29, false, 26, 511),
        SurahMeta(49, "الحجرات", "Al-Hujurat", 18, false, 26, 515),
        SurahMeta(50, "ق", "Qaf", 45, true, 26, 518),
        SurahMeta(51, "الذاريات", "Adh-Dhariyat", 60, true, 26, 520),
        SurahMeta(52, "الطور", "At-Tur", 49, true, 27, 523),
        SurahMeta(53, "النجم", "An-Najm", 62, true, 27, 526),
        SurahMeta(54, "القمر", "Al-Qamar", 55, true, 27, 528),
        SurahMeta(55, "الرحمن", "Ar-Rahman", 78, false, 27, 531),
        SurahMeta(56, "الواقعة", "Al-Waqi'ah", 96, true, 27, 534),
        SurahMeta(57, "الحديد", "Al-Hadid", 29, false, 27, 537),
        SurahMeta(58, "المجادلة", "Al-Mujadila", 22, false, 28, 542),
        SurahMeta(59, "الحشر", "Al-Hashr", 24, false, 28, 545),
        SurahMeta(60, "الممتحنة", "Al-Mumtahanah", 13, false, 28, 549),
        SurahMeta(61, "الصف", "As-Saf", 14, false, 28, 551),
        SurahMeta(62, "الجمعة", "Al-Jumu'ah", 11, false, 28, 553),
        SurahMeta(63, "المنافقون", "Al-Munafiqun", 11, false, 28, 554),
        SurahMeta(64, "التغابن", "At-Taghabun", 18, false, 28, 556),
        SurahMeta(65, "الطلاق", "At-Talaq", 12, false, 28, 558),
        SurahMeta(66, "التحريم", "At-Tahrim", 12, false, 28, 560),
        SurahMeta(67, "الملك", "Al-Mulk", 30, true, 29, 562),
        SurahMeta(68, "القلم", "Al-Qalam", 52, true, 29, 564),
        SurahMeta(69, "الحاقة", "Al-Haqqah", 52, true, 29, 566),
        SurahMeta(70, "المعارج", "Al-Ma'arij", 44, true, 29, 568),
        SurahMeta(71, "نوح", "Nuh", 28, true, 29, 570),
        SurahMeta(72, "الجن", "Al-Jinn", 28, true, 29, 572),
        SurahMeta(73, "المزمل", "Al-Muzzammil", 20, true, 29, 574),
        SurahMeta(74, "المدثر", "Al-Muddaththir", 56, true, 29, 575),
        SurahMeta(75, "القيامة", "Al-Qiyamah", 40, true, 29, 577),
        SurahMeta(76, "الإنسان", "Al-Insan", 31, false, 29, 578),
        SurahMeta(77, "المرسلات", "Al-Mursalat", 50, true, 29, 580),
        SurahMeta(78, "النبأ", "An-Naba", 40, true, 30, 582),
        SurahMeta(79, "النازعات", "An-Nazi'at", 46, true, 30, 583),
        SurahMeta(80, "عبس", "'Abasa", 42, true, 30, 585),
        SurahMeta(81, "التكوير", "At-Takwir", 29, true, 30, 586),
        SurahMeta(82, "الانفطار", "Al-Infitar", 19, true, 30, 587),
        SurahMeta(83, "المطففين", "Al-Mutaffifin", 36, true, 30, 587),
        SurahMeta(84, "الانشقاق", "Al-Inshiqaq", 25, true, 30, 589),
        SurahMeta(85, "البروج", "Al-Buruj", 22, true, 30, 590),
        SurahMeta(86, "الطارق", "At-Tariq", 17, true, 30, 591),
        SurahMeta(87, "الأعلى", "Al-A'la", 19, true, 30, 591),
        SurahMeta(88, "الغاشية", "Al-Ghashiyah", 26, true, 30, 592),
        SurahMeta(89, "الفجر", "Al-Fajr", 30, true, 30, 593),
        SurahMeta(90, "البلد", "Al-Balad", 20, true, 30, 594),
        SurahMeta(91, "الشمس", "Ash-Shams", 15, true, 30, 595),
        SurahMeta(92, "الليل", "Al-Layl", 21, true, 30, 595),
        SurahMeta(93, "الضحى", "Ad-Duhaa", 11, true, 30, 596),
        SurahMeta(94, "الشرح", "Ash-Sharh", 8, true, 30, 596),
        SurahMeta(95, "التين", "At-Tin", 8, true, 30, 597),
        SurahMeta(96, "العلق", "Al-'Alaq", 19, true, 30, 597),
        SurahMeta(97, "القدر", "Al-Qadr", 5, true, 30, 598),
        SurahMeta(98, "البينة", "Al-Bayyinah", 8, false, 30, 598),
        SurahMeta(99, "الزلزلة", "Az-Zalzalah", 8, false, 30, 599),
        SurahMeta(100, "العاديات", "Al-'Adiyat", 11, true, 30, 599),
        SurahMeta(101, "القارعة", "Al-Qari'ah", 11, true, 30, 600),
        SurahMeta(102, "التكاثر", "At-Takathur", 8, true, 30, 600),
        SurahMeta(103, "العصر", "Al-'Asr", 3, true, 30, 601),
        SurahMeta(104, "الهمزة", "Al-Humazah", 9, true, 30, 601),
        SurahMeta(105, "الفيل", "Al-Fil", 5, true, 30, 601),
        SurahMeta(106, "قريش", "Quraysh", 4, true, 30, 602),
        SurahMeta(107, "الماعون", "Al-Ma'un", 7, true, 30, 602),
        SurahMeta(108, "الكوثر", "Al-Kawthar", 3, true, 30, 602),
        SurahMeta(109, "الكافرون", "Al-Kafirun", 6, true, 30, 603),
        SurahMeta(110, "النصر", "An-Nasr", 3, false, 30, 603),
        SurahMeta(111, "المسد", "Al-Masad", 5, true, 30, 603),
        SurahMeta(112, "الإخلاص", "Al-Ikhlas", 4, true, 30, 604),
        SurahMeta(113, "الفلق", "Al-Falaq", 5, true, 30, 604),
        SurahMeta(114, "الناس", "An-Nas", 6, true, 30, 604)
    )

    fun surahByNumber(number: Int): SurahMeta =
        allSurahs.firstOrNull { it.number == number } ?: allSurahs.first()

    /**
     * Bundled offline Surahs with authentic text and Tafsir Al-Muyassar for instant offline reading.
     * All 114 Surahs are fetched seamlessly from api.alquran.cloud and cached in Room when online.
     */
    val bundledSurahs: Map<Int, List<AyahItem>> = mapOf(
        1 to listOf(
            AyahItem(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "أبتدئ قراءتي متبركاً باسم الله، ذي الرحمة العامة لجميع الخلق، والرحمة الخاصة بالمؤمنين."),
            AyahItem(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الثناء الكامل لله وحده على صفاته الجليلة ونعمه التي لا تُحصى، فهو خالق العوالم ومربيها."),
            AyahItem(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "الواسع الرحمة التي تشمل كل المخلوقات في الدنيا، والراحم بعباده المؤمنين في الآخرة."),
            AyahItem(1, 4, "مَالِكِ يَوْمِ الدِّينِ", "المتصرف وحده في يوم القيامة، يوم الجزاء والحساب، لا يملك أحد معه شيئاً."),
            AyahItem(1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "نخصك وحدك بالعبادة والطاعة، ونستعين بك وحدك في جميع أمورنا الدينية والدنيوية."),
            AyahItem(1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "دلّنا وأرشدنا وثبّتنا على الطريق الواضح المستقيم الموصل إلى رضاك وجنتك."),
            AyahItem(1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "طريق الأنبياء والصديقين والشهداء والصالحين، لا طريق الذين عرفوا الحق وحادوا عنه، ولا التائهين عن الهدى.")
        ),
        94 to listOf(
            AyahItem(94, 1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "ألم نوسّع لك صدرك أيها النبي بنور الإيمان والوحي والسكينة؟"),
            AyahItem(94, 2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "وحططنا عنك ما كان يثقل كاهلك من همّ الدعوة وتبليغ الرسالة."),
            AyahItem(94, 3, "الَّذِي أَنقَضَ ظَهْرَكَ", "الذي أثقل ظهرك عظمه وحمله."),
            AyahItem(94, 4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "وجعلناك في أعلى مقامات الذكر والثناء، فلا يُذكر الله إلا ذُكرت معه في الأذان والتشهد."),
            AyahItem(94, 5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "فإن مع كل شدة وضيق فرجاً قريباً ويسراً من الله."),
            AyahItem(94, 6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "تأكيد إلهي متجدد بأن العسر محفوف بيسرين وفرج واسع."),
            AyahItem(94, 7, "فَإِذَا فَرَغْتَ فَانصَبْ", "فإذا انتهيت من أعمالك وعباداتك فاجتهد في عبادة أخرى ودعاء."),
            AyahItem(94, 8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "واجعل توجهك ورجاءك خالصاً إلى الله ربك وحده.")
        ),
        97 to listOf(
            AyahItem(97, 1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "إنا أنزلنا القرآن الكريم جملةً في ليلة القدر المباركة ذات الشرف العظيم."),
            AyahItem(97, 2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "تعظيم لشأنها وبيان لرفعة مكانتها التي تفوق التصور."),
            AyahItem(97, 3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "العمل الصالح والعبادة فيها خير وأعظم أجراً من عبادة ألف شهر ليس فيها ليلة القدر."),
            AyahItem(97, 4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "تكثر فيها نزول الملائكة وجبريل عليه السلام بأمر الله بكل خير وبركة وتقدير."),
            AyahItem(97, 5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "هي ليلة أمن وسلامة وخير محض للمؤمنين حتى يطلع الفجر الصادق.")
        ),
        103 to listOf(
            AyahItem(103, 1, "وَالْعَصْرِ", "أقسم الله تعالى بالزمان والدهر لما فيه من العبر وتقلب الأحوال."),
            AyahItem(103, 2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "إن جنس الإنسان لفي خسارة ونقصان وهلاك في عمره وعمله."),
            AyahItem(103, 3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "إلا المؤمنين الصادقين العاملين للصالحات، الذين يوصي بعضهم بعضاً بالحق والثبات والصبر.")
        ),
        108 to listOf(
            AyahItem(108, 1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "إنا وهبناك أيها النبي الخير الكثير الدائم في الدنيا والآخرة، ومنه نهر الكوثر في الجنة والذرية المباركة."),
            AyahItem(108, 2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "فأخلص لربك الصلاة شكراً على نعمه، وانحر أضحيتك تقرباً إليه وحده."),
            AyahItem(108, 3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "إن مبغضك والطعّان فيك هو المقطوع الأثر والخير، أما ذكرك فباقٍ مرفوع.")
        ),
        112 to listOf(
            AyahItem(112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "قل أيها النبي: الله واحد أحد في ذاته وصفاته وأفعاله، لا شريك له ولا نظير."),
            AyahItem(112, 2, "اللَّهُ الصَّمَدُ", "السيد الكامل الذي تقصده جميع الخلائق في حوائجها وهو غني عن كل شيء."),
            AyahItem(112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "منزه عن الولد والوالد، لم يصدر عنه ولد ولم يتفرع عن أصل."),
            AyahItem(112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "وليس له مثيل ولا شبيه ولا مكافئ من خلقه أبداً.")
        ),
        113 to listOf(
            AyahItem(113, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "قل: أعتصم وألتجئ برب الصبح الذي يفلق ظلمة الليل بنور النهار."),
            AyahItem(113, 2, "مِن شَرِّ مَا خَلَقَ", "من شر وأذى جميع المخلوقات المؤذية."),
            AyahItem(113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "ومن شر الليل المظلم إذا اشتد سواده وما ينتشر فيه من الشرور."),
            AyahItem(113, 4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "ومن شر الساحرات والسحرة الذين ينفثون في العقد لإيذاء الناس."),
            AyahItem(113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "ومن شر كل حاسد يتمنى زوال النعمة ويسعى بالضرر.")
        ),
        114 to listOf(
            AyahItem(114, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "قل: ألتجئ وأتحصن بخالق الناس ومدبر شؤونهم."),
            AyahItem(114, 2, "مَلِكِ النَّاسِ", "المالك المتصرف في أمور البشر جميعاً."),
            AyahItem(114, 3, "إِلَٰهِ النَّاسِ", "المعبود بحق وحده لا إله غيره."),
            AyahItem(114, 4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "من شر الشيطان الذي يوسوس عند الغفلة ويتراجع ويختفي عند ذكر الله."),
            AyahItem(114, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "الذي يلقي الشكوك والشرور في قلوب البشر."),
            AyahItem(114, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "من شياطين الجن وشياطين الإنس أجمعين.")
        )
    )
}
