package com.example.domain

import android.content.Context
import android.util.Base64
import androidx.compose.runtime.Immutable
import com.example.R
import com.example.domain.toArabicDigits
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

enum class HomeBackdropStyle(
    val id: String,
    val titleAr: String,
    val subtitleAr: String
) {
    LIVE_PRAYER_SKY(
        id = "live_prayer_sky",
        titleAr = "السماء الحيّة",
        subtitleAr = "تتبدّل ألوانها وإضاءتها تلقائياً مع أوقات الصلاة"
    ),
    SANCTUARY_AMBIENT(
        id = "sanctuary_ambient",
        titleAr = "رحاب العتبات",
        subtitleAr = "أجواء روحانية هادئة مستلهمة من العتبات المقدسة"
    ),
    KAABA_AMBIENT(
        id = "kaaba_ambient",
        titleAr = "أجواء الكعبة",
        subtitleAr = "خلفية مكيّة دافئة بإضاءة ذهبية لطيفة"
    ),
    QUIET_MINIMAL(
        id = "quiet_minimal",
        titleAr = "صافي هادئ",
        subtitleAr = "خلفية نظيفة جداً بوهج لوني خفيف"
    );

    companion object {
        fun fromId(id: String?): HomeBackdropStyle =
            entries.firstOrNull { it.id == id } ?: LIVE_PRAYER_SKY
    }
}

enum class DesktopWidgetTheme(
    val id: String,
    val titleAr: String,
    val subtitleAr: String
) {
    LIGHT_MARBLE("light_marble", "أبيض زمردي", "أبيض ناصع ولمسات زمردية أنيقة"),
    EMERALD_AURA("emerald_aura", "زمرد ملكي", "أخضر زمردي عميق ولمسات ذهبية"),
    OBSIDIAN_GLASS("obsidian_glass", "زجاج ليلي", "داكن أنيق بحواف زجاجية"),
    TWILIGHT_AMBER("twilight_amber", "شفق ذهبي", "ألوان الغسق الدافئة والذهبي");

    companion object {
        fun fromId(id: String?): DesktopWidgetTheme =
            entries.firstOrNull { it.id == id } ?: LIGHT_MARBLE
    }
}

enum class DesktopWidgetSize(
    val id: String,
    val labelAr: String,
    val cellsLabel: String
) {
    COMPACT("compact", "مدمج", "٢ × ٢"),
    STANDARD("standard", "قياسي", "٤ × ٢"),
    LARGE("large", "موسّع", "٤ × ٣");

    fun next(): DesktopWidgetSize = when (this) {
        COMPACT -> STANDARD
        STANDARD -> LARGE
        LARGE -> COMPACT
    }

    companion object {
        fun fromId(id: String?): DesktopWidgetSize =
            entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

@Immutable
data class DesktopWidgetStyleConfig(
    val opacity: Float = 0.92f,
    val accentHex: Long? = null,
    val bgTintHex: Long? = null,
    val size: DesktopWidgetSize = DesktopWidgetSize.STANDARD
)

enum class BlockSize(
    val id: String,
    val labelAr: String,
    val spanColumns: Int
) {
    COMPACT("compact", "مدمج", 1),
    STANDARD("standard", "قياسي", 2),
    EXPANDED("expanded", "موسّع", 2);

    fun nextSize(): BlockSize = when (this) {
        COMPACT -> STANDARD
        STANDARD -> EXPANDED
        EXPANDED -> COMPACT
    }

    companion object {
        fun fromId(id: String?): BlockSize =
            entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

enum class BlockOrigin(val labelAr: String) {
    OFFICIAL("رقيم الرسمي"),
    COMMUNITY("بلوك مجتمعي"),
    USER("إضافتي الخاصة")
}

@Immutable
data class HomeBlockConfig(
    val id: String,
    val size: BlockSize = BlockSize.STANDARD,
    val enabled: Boolean = true,
    val opacity: Float = 0.92f,
    val tintHex: Long? = null
)

@Immutable
data class BuiltInBlockMeta(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val authorAr: String,
    val origin: BlockOrigin,
    val defaultSize: BlockSize,
    val categoryAr: String,
    val supportsCompact: Boolean = true
)

@Immutable
data class CustomBlockPlugin(
    val id: String,
    val titleAr: String,
    val bodyAr: String,
    val authorAr: String = "مجتمع رقيم",
    val accentHex: Long = 0xFF0D7A5FL,
    val hasCounter: Boolean = false,
    val counterValue: Int = 0,
    val targetCount: Int = 33
) {
    fun toJsonObject(): JSONObject = JSONObject().apply {
        put("id", id)
        put("titleAr", titleAr)
        put("bodyAr", bodyAr)
        put("authorAr", authorAr)
        put("accentHex", accentHex)
        put("hasCounter", hasCounter)
        put("counterValue", counterValue)
        put("targetCount", targetCount)
    }

    fun encodeShareCode(): String {
        val raw = toJsonObject().toString().toByteArray(Charsets.UTF_8)
        val encoded = Base64.encodeToString(raw, Base64.NO_WRAP)
        return "RAQEEM_BLOCK:$encoded"
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): CustomBlockPlugin? {
            val title = obj.optString("titleAr").trim()
            if (title.isEmpty()) return null
            val id = obj.optString("id").ifBlank { "user_${System.currentTimeMillis()}" }
            return CustomBlockPlugin(
                id = id,
                titleAr = title.take(60),
                bodyAr = obj.optString("bodyAr").trim().take(280),
                authorAr = obj.optString("authorAr").trim().ifBlank { "مجتمع رقيم" }.take(40),
                accentHex = obj.optLong("accentHex", 0xFF0D7A5FL),
                hasCounter = obj.optBoolean("hasCounter", false),
                counterValue = obj.optInt("counterValue", 0).coerceAtLeast(0),
                targetCount = obj.optInt("targetCount", 33).coerceIn(1, 10000)
            )
        }

        fun decodeShareCode(input: String): CustomBlockPlugin? {
            val trimmed = input.trim()
            val payload = if (trimmed.startsWith("RAQEEM_BLOCK:")) {
                trimmed.removePrefix("RAQEEM_BLOCK:").trim()
            } else {
                trimmed
            }
            return runCatching {
                val jsonStr = if (payload.startsWith("{")) {
                    payload
                } else {
                    String(Base64.decode(payload, Base64.DEFAULT), Charsets.UTF_8)
                }
                val parsed = fromJsonObject(JSONObject(jsonStr)) ?: return null
                parsed.copy(id = "community_${System.currentTimeMillis()}")
            }.getOrNull()
        }
    }
}

object RaqeemBlockIds {
    const val PRAYER_HERO = "prayer_hero"
    const val QUICK_ACTIONS = "quick_actions"
    const val CONTINUE_READING = "continue_reading"
    const val MINI_TASBEEH = "mini_tasbeeh"
    const val HIJRI_MOMENT = "hijri_moment"
    const val FARAIDI_TRACKER = "faraidi_tracker"
    const val DAILY_AYAH = "daily_ayah"
    const val FATIHA_CAMPAIGN = "fatiha_campaign"
    const val WALLPAPERS_STRIP = "wallpapers_strip"
    const val QIBLA_GLANCE = "qibla_glance"
    const val IMAM_ALI_WISDOM = "imam_ali_wisdom"
    const val SALAWAT_COUNTER = "salawat_counter"
    const val KHATMAH_PROGRESS = "khatmah_progress"
    const val ARBAEEN_STEPS = "arbaeen_steps"
    const val DUA_FARAJ_BLOCK = "dua_faraj_block"
}

object RaqeemBlockCatalog {

    val allBuiltIn: List<BuiltInBlockMeta> = listOf(
        BuiltInBlockMeta(
            id = RaqeemBlockIds.PRAYER_HERO,
            titleAr = "أوقات الصلاة والعدّ التنازلي",
            descriptionAr = "يعرض الصلاة القادمة والعدّ التنازلي وشريط الصلوات الخمس بتدرج حيّ.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.EXPANDED,
            categoryAr = "الصلاة"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.QUICK_ACTIONS,
            titleAr = "الوصول السريع والأعمال اليومية",
            descriptionAr = "أزرار القرآن والقبلة والأدعية والمسبحة مع شريط أعمال ودعاء اليوم.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.EXPANDED,
            categoryAr = "التنقل"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.CONTINUE_READING,
            titleAr = "متابعة تلاوة القرآن",
            descriptionAr = "عودة فورية لآخر سورة وآية توقفت عندها مع ملخص الختمة.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.STANDARD,
            categoryAr = "القرآن"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.MINI_TASBEEH,
            titleAr = "المسبحة التفاعلية الفورية",
            descriptionAr = "سبّح مباشرة من الواجهة الرئيسية بلمسة واحدة مع اهتزاز لطيف وحفظ تلقائي.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.COMPACT,
            categoryAr = "الأذكار"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.HIJRI_MOMENT,
            titleAr = "التقويم الهجري والمناسبة",
            descriptionAr = "يعرض اليوم الهجري وأقرب مناسبة إسلامية قادمة بأناقة.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.COMPACT,
            categoryAr = "التقويم"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.FARAIDI_TRACKER,
            titleAr = "فرائضي اليوم",
            descriptionAr = "توثيق يومي سريع للصلوات الخمس مع رابط مباشر لقضاء الفوائت.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.STANDARD,
            categoryAr = "الصلاة"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.DAILY_AYAH,
            titleAr = "آية اليوم",
            descriptionAr = "آية قرآنية متجددة يومياً بخط أميري مع إمكانية المشاركة الفورية.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.STANDARD,
            categoryAr = "القرآن"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.FATIHA_CAMPAIGN,
            titleAr = "قراءة سورة الفاتحة",
            descriptionAr = "شارك في إهداء سورة الفاتحة لأرواح المؤمنين وتابع عدد مشاركاتك.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.STANDARD,
            categoryAr = "الختمات"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.WALLPAPERS_STRIP,
            titleAr = "خلفيات الهاتف",
            descriptionAr = "شريط سريع لأجمل الخلفيات الإسلامية والعتبات المقدسة.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.STANDARD,
            categoryAr = "الوسائط",
            supportsCompact = false
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.QIBLA_GLANCE,
            titleAr = "مؤشر القبلة السريع",
            descriptionAr = "درجة القبلة الدقيقة لمدينتك مع فتح مباشر للبوصلة والواقع المعزز.",
            authorAr = "فريق رقيم",
            origin = BlockOrigin.OFFICIAL,
            defaultSize = BlockSize.COMPACT,
            categoryAr = "القبلة"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.IMAM_ALI_WISDOM,
            titleAr = "حِكم من نهج البلاغة",
            descriptionAr = "حكمة يومية منتقاة من كلام الإمام علي (ع) مع زر للتبديل والمشاركة.",
            authorAr = "مجتمع النجف الأشرف",
            origin = BlockOrigin.COMMUNITY,
            defaultSize = BlockSize.STANDARD,
            categoryAr = "المجتمع"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.SALAWAT_COUNTER,
            titleAr = "عدّاد الصلوات المحمدية",
            descriptionAr = "بلوك تفاعلي سريع لتسجيل الصلوات على محمد وآل محمد طوال اليوم.",
            authorAr = "مبادرة أهل الخير • كربلاء",
            origin = BlockOrigin.COMMUNITY,
            defaultSize = BlockSize.COMPACT,
            categoryAr = "المجتمع"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.KHATMAH_PROGRESS,
            titleAr = "مؤشر الختمة القرآنية",
            descriptionAr = "شريط تقدّم حي للأجزاء المنجزة من الختمة مع وصول مباشر للأجزاء.",
            authorAr = "فريق الختمة • بغداد",
            origin = BlockOrigin.COMMUNITY,
            defaultSize = BlockSize.COMPACT,
            categoryAr = "المجتمع"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.ARBAEEN_STEPS,
            titleAr = "رفيق الزائر وخطوات المشي",
            descriptionAr = "يعرض خطواتك المسجّلة في المسير ويفتح دليل الزائر بضغطة واحدة.",
            authorAr = "موكب الزائرين • كربلاء",
            origin = BlockOrigin.COMMUNITY,
            defaultSize = BlockSize.COMPACT,
            categoryAr = "المجتمع"
        ),
        BuiltInBlockMeta(
            id = RaqeemBlockIds.DUA_FARAJ_BLOCK,
            titleAr = "دعاء الفرج اليومي",
            descriptionAr = "بطاقة روحانية لقراءة دعاء الفرج (اللهم كن لوليك) مباشرة من الواجهة.",
            authorAr = "مجتمع رقيم • البصرة",
            origin = BlockOrigin.COMMUNITY,
            defaultSize = BlockSize.STANDARD,
            categoryAr = "المجتمع"
        )
    )

    fun defaultHomeLayout(): List<HomeBlockConfig> = listOf(
        HomeBlockConfig(RaqeemBlockIds.CONTINUE_READING, BlockSize.STANDARD, true),
        HomeBlockConfig(RaqeemBlockIds.FARAIDI_TRACKER, BlockSize.STANDARD, true),
        HomeBlockConfig(RaqeemBlockIds.FATIHA_CAMPAIGN, BlockSize.STANDARD, true),
        HomeBlockConfig(RaqeemBlockIds.DAILY_AYAH, BlockSize.STANDARD, true),
        HomeBlockConfig(RaqeemBlockIds.WALLPAPERS_STRIP, BlockSize.EXPANDED, true)
    )

    fun findBuiltIn(id: String): BuiltInBlockMeta? = allBuiltIn.firstOrNull { it.id == id }

    private val wisdomLoadLock = Any()
    private val wisdomPrewarmScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var wisdomAppContext: Context? = null

    @Volatile
    private var cachedWisdoms: List<Pair<String, String>>? = null

    fun attachContext(context: Context) {
        wisdomAppContext = context.applicationContext ?: context
    }

    fun prewarmWisdomsAsync(context: Context) {
        attachContext(context)
        if (cachedWisdoms != null) return
        wisdomPrewarmScope.launch {
            imamAliWisdoms
        }
    }

    private val fallbackWisdoms: List<Pair<String, String>> = listOf(
        "قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ" to "نهج البلاغة • الحكمة ٨١",
        "إِذَا قَدَرْتَ عَلَى عَدُوِّكَ فَاجْعَلِ الْعَفْوَ عَنْهُ شُكْراً لِلْقُدْرَةِ عَلَيْهِ" to "نهج البلاغة • الحكمة ١١",
        "مَنْ نَصَبَ نَفْسَهُ لِلنَّاسِ إِمَاماً فَلْيَبْدَأْ بِتَعْلِيمِ نَفْسِهِ قَبْلَ تَعْلِيمِ غَيْرِهِ" to "نهج البلاغة • الحكمة ٧٣",
        "الْعِلْمُ خَيْرٌ مِنَ الْمَالِ، الْعِلْمُ يَحْرُسُكَ وَأَنْتَ تَحْرُسُ الْمَالَ" to "نهج البلاغة • الحكمة ١٤٧",
        "طُوبَى لِمَنْ ذَلَّ فِي نَفْسِهِ، وَطَابَ كَسْبُهُ، وَصَلَحَتْ سَرِيرَتُهُ" to "نهج البلاغة • الحكمة ١٢٣",
        "لَا يَسْتَحْيِيَنَّ أَحَدٌ إِذَا سُئِلَ عَمَّا لَا يَعْلَمُ أَنْ يَقُولَ: لَا أَعْلَمُ" to "نهج البلاغة • الحكمة ٨٢",
        "أَعْجَزُ النَّاسِ مَنْ عَجَزَ عَنِ اكْتِسَابِ الْإِخْوَانِ، وَأَعْجَزُ مِنْهُ مَنْ ضَيَّعَ مَنْ ظَفِرَ بِهِ مِنْهُمْ" to "نهج البلاغة • الحكمة ١٢"
    )

    val imamAliWisdoms: List<Pair<String, String>>
        get() {
            cachedWisdoms?.let { return it }
            synchronized(wisdomLoadLock) {
                cachedWisdoms?.let { return it }
                val ctx = wisdomAppContext ?: return fallbackWisdoms
                val loaded = runCatching {
                    val items = ArrayList<Pair<String, String>>(480)
                    ctx.resources.openRawResource(R.raw.wisdoms_library_v1).use { raw ->
                        GZIPInputStream(raw, 8 * 1024).use { gz ->
                            BufferedReader(InputStreamReader(gz, Charsets.UTF_8), 16 * 1024).use { reader ->
                                var line: String? = reader.readLine()
                                while (line != null) {
                                    val tab = line.indexOf('\t')
                                    if (tab > 0 && tab + 1 < line.length) {
                                        val num = line.substring(0, tab).trim()
                                        val body = line.substring(tab + 1)
                                            .replace("\\n", "\n")
                                            .replace("\\\\", "\\")
                                            .trim()
                                        if (body.isNotEmpty()) {
                                            items.add(body to "نهج البلاغة • الحكمة ${toArabicDigits(num)}")
                                        }
                                    }
                                    line = reader.readLine()
                                }
                            }
                        }
                    }
                    items
                }.getOrDefault(emptyList())
                if (loaded.isNotEmpty()) {
                    cachedWisdoms = loaded
                    return loaded
                }
                return fallbackWisdoms
            }
        }

    fun encodeLayout(blocks: List<HomeBlockConfig>): String {
        val arr = JSONArray()
        blocks.forEach { block ->
            arr.put(
                JSONObject().apply {
                    put("id", block.id)
                    put("size", block.size.id)
                    put("enabled", block.enabled)
                    put("opacity", block.opacity.toDouble())
                    if (block.tintHex != null) put("tintHex", block.tintHex)
                }
            )
        }
        return arr.toString()
    }

    fun decodeLayout(json: String?): List<HomeBlockConfig> {
        if (json.isNullOrBlank()) return defaultHomeLayout()
        return runCatching {
            val arr = JSONArray(json)
            val result = mutableListOf<HomeBlockConfig>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                if (id.isNotBlank()) {
                    result.add(
                        HomeBlockConfig(
                            id = id,
                            size = BlockSize.fromId(obj.optString("size")),
                            enabled = obj.optBoolean("enabled", true),
                            opacity = obj.optDouble("opacity", 0.92).toFloat().coerceIn(0.25f, 1.0f),
                            tintHex = if (obj.has("tintHex") && !obj.isNull("tintHex")) obj.optLong("tintHex") else null
                        )
                    )
                }
            }
            result.ifEmpty { defaultHomeLayout() }
        }.getOrElse { defaultHomeLayout() }
    }

    fun encodeDesktopStyles(styles: Map<String, DesktopWidgetStyleConfig>): String {
        val root = JSONObject()
        styles.forEach { (widgetId, cfg) ->
            root.put(
                widgetId,
                JSONObject().apply {
                    put("opacity", cfg.opacity.toDouble())
                    if (cfg.accentHex != null) put("accentHex", cfg.accentHex)
                    if (cfg.bgTintHex != null) put("bgTintHex", cfg.bgTintHex)
                    put("size", cfg.size.id)
                }
            )
        }
        return root.toString()
    }

    fun decodeDesktopStyles(json: String?): Map<String, DesktopWidgetStyleConfig> {
        if (json.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(json)
            val map = mutableMapOf<String, DesktopWidgetStyleConfig>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val obj = root.optJSONObject(key) ?: continue
                map[key] = DesktopWidgetStyleConfig(
                    opacity = obj.optDouble("opacity", 0.92).toFloat().coerceIn(0.25f, 1.0f),
                    accentHex = if (obj.has("accentHex") && !obj.isNull("accentHex")) obj.optLong("accentHex") else null,
                    bgTintHex = if (obj.has("bgTintHex") && !obj.isNull("bgTintHex")) obj.optLong("bgTintHex") else null,
                    size = DesktopWidgetSize.fromId(obj.optString("size"))
                )
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun encodeCustomPlugins(plugins: List<CustomBlockPlugin>): String {
        val arr = JSONArray()
        plugins.forEach { arr.put(it.toJsonObject()) }
        return arr.toString()
    }

    fun decodeCustomPlugins(json: String?): List<CustomBlockPlugin> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            val list = mutableListOf<CustomBlockPlugin>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                CustomBlockPlugin.fromJsonObject(obj)?.let { list.add(it) }
            }
            list
        }.getOrDefault(emptyList())
    }
}
