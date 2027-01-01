package com.example.data.seed

import android.content.Context
import com.example.R
import com.example.data.local.OfflineQuranStore
import com.example.domain.DuaCategory
import com.example.domain.DuaItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Calendar
import java.util.zip.GZIPInputStream

/**
 * Complete offline library of 228 authentic, unabridged, fully-vocalized Duas, Ziyarat,
 * Munajat, the complete 54 supplications of Al-Sahifa al-Sajjadiya, Taqibat, Recommended Prayers,
 * Ahraz/Needs, and Monthly Acts — loaded from the compressed res/raw/duas_library_v1.bin bundle.
 *
 * Performance architecture:
 * - Zero DEX bloat (raw GZIP TSV ~516 KB expands to 1.21M+ Arabic chars on demand or IO prewarm)
 * - O(1) lookup by ID via HashMap
 * - Precomputed diacritic-normalized Arabic search index for instant keyboard search
 */
object DuasCatalog {

    private val loadLock = Any()
    private val prewarmScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var cachedDuas: List<DuaItem>? = null

    @Volatile
    private var cachedById: Map<String, DuaItem> = emptyMap()

    @Volatile
    private var cachedMetaSearch: Map<String, String> = emptyMap()

    @Volatile
    private var cachedContentSearch: Map<String, String> = emptyMap()

    fun attachContext(context: Context) {
        val ctx = context.applicationContext ?: context
        appContext = ctx
    }

    fun prewarmAsync(context: Context) {
        attachContext(context)
        if (cachedDuas != null) return
        prewarmScope.launch {
            ensureLoaded()
        }
    }

    val allDuas: List<DuaItem>
        get() = ensureLoaded()

    fun duaForToday(calendar: Calendar): DuaItem {
        val dow = calendar.get(Calendar.DAY_OF_WEEK)
        val list = ensureLoaded()
        return list.firstOrNull { it.category == DuaCategory.DAILY && it.dayOfWeek == dow }
            ?: list.first()
    }

    fun duaById(id: String): DuaItem? {
        ensureLoaded()
        return cachedById[id]
    }

    fun countByCategory(category: DuaCategory): Int =
        ensureLoaded().count { it.category == category }

    /**
     * Diacritic-insensitive, hamza-unified Arabic search across title, subtitle, source, and body.
     * Ranks metadata matches (title/subtitle/source) ahead of body-only matches for crisp UX.
     */
    fun searchDuas(
        query: String,
        categoryId: String = "all",
        onlyFavorites: Boolean = false,
        favoriteIds: Set<String> = emptySet()
    ): List<DuaItem> {
        val list = ensureLoaded()
        val normalizedQuery = OfflineQuranStore.normalizeArabicForSearch(query)
        val base = list.filter { dua ->
            val matchCat = categoryId == "all" || dua.category.id == categoryId
            val matchFav = !onlyFavorites || favoriteIds.contains(dua.id)
            matchCat && matchFav
        }
        if (normalizedQuery.isEmpty()) return base

        val tokens = normalizedQuery.split(' ').filter { it.isNotEmpty() }
        val metaIndex = cachedMetaSearch
        val contentIndex = cachedContentSearch
        val metaHits = ArrayList<DuaItem>()
        val bodyHits = ArrayList<DuaItem>()

        for (dua in base) {
            val meta = metaIndex[dua.id] ?: ""
            if (tokens.all { meta.contains(it) }) {
                metaHits.add(dua)
            } else {
                val body = contentIndex[dua.id] ?: ""
                if (tokens.all { meta.contains(it) || body.contains(it) }) {
                    bodyHits.add(dua)
                }
            }
        }
        return if (bodyHits.isEmpty()) metaHits else metaHits + bodyHits
    }

    private fun ensureLoaded(): List<DuaItem> {
        cachedDuas?.let { return it }
        synchronized(loadLock) {
            cachedDuas?.let { return it }
            val loaded = loadFromRawBundle(appContext)
            val finalList = if (loaded.isNotEmpty()) loaded else fallbackDuas
            val byId = HashMap<String, DuaItem>(finalList.size * 2)
            val metaMap = HashMap<String, String>(finalList.size * 2)
            val bodyMap = HashMap<String, String>(finalList.size * 2)
            for (item in finalList) {
                byId[item.id] = item
                metaMap[item.id] = OfflineQuranStore.normalizeArabicForSearch(
                    "${item.titleAr} ${item.subtitleAr} ${item.sourceAr} ${item.shrineLocationAr.orEmpty()}"
                )
                bodyMap[item.id] = OfflineQuranStore.normalizeArabicForSearch(item.contentAr)
            }
            cachedById = byId
            cachedMetaSearch = metaMap
            cachedContentSearch = bodyMap
            if (loaded.isNotEmpty()) {
                cachedDuas = finalList
            }
            return finalList
        }
    }

    private fun loadFromRawBundle(context: Context?): List<DuaItem> {
        val ctx = context ?: return emptyList()
        return runCatching {
            val result = ArrayList<DuaItem>(240)
            ctx.resources.openRawResource(R.raw.duas_library_v1).use { raw ->
                GZIPInputStream(raw, 16 * 1024).use { gz ->
                    BufferedReader(InputStreamReader(gz, Charsets.UTF_8), 32 * 1024).use { reader ->
                        var line: String? = reader.readLine()
                        while (line != null) {
                            if (line.isNotEmpty()) {
                                val parts = line.split('\t')
                                if (parts.size >= 9) {
                                    val id = parts[0]
                                    val category = DuaCategory.fromId(parts[1]) ?: DuaCategory.FAMOUS
                                    val title = unescapeTsv(parts[2])
                                    val subtitle = unescapeTsv(parts[3])
                                    val source = unescapeTsv(parts[4])
                                    val dayInt = parts[5].toIntOrNull() ?: 0
                                    val bgRes = resolveBackgroundRes(parts[6])
                                    val shrine = unescapeTsv(parts[7]).ifBlank { null }
                                    val content = unescapeTsv(parts[8])
                                    result.add(
                                        DuaItem(
                                            id = id,
                                            titleAr = title,
                                            subtitleAr = subtitle,
                                            category = category,
                                            dayOfWeek = if (dayInt in 1..7) dayInt else null,
                                            contentAr = content,
                                            sourceAr = source,
                                            backgroundRes = bgRes,
                                            shrineLocationAr = shrine
                                        )
                                    )
                                }
                            }
                            line = reader.readLine()
                        }
                    }
                }
            }
            result
        }.getOrDefault(emptyList())
    }

    private fun unescapeTsv(raw: String): String {
        if (!raw.contains('\\')) return raw
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val ch = raw[i]
            if (ch == '\\' && i + 1 < raw.length) {
                when (raw[i + 1]) {
                    'n' -> {
                        sb.append('\n')
                        i += 2
                    }
                    '\\' -> {
                        sb.append('\\')
                        i += 2
                    }
                    else -> {
                        sb.append(ch)
                        i += 1
                    }
                }
            } else {
                sb.append(ch)
                i += 1
            }
        }
        return sb.toString()
    }

    private fun resolveBackgroundRes(key: String): Int? = when (key) {
        "sanctuary" -> R.drawable.img_hero_sanctuary_1798542810713
        "shrine" -> R.drawable.img_wallpaper_shrine_1798542814551
        "najaf" -> R.drawable.img_ziyarat_najaf_1798554791110
        "abbas" -> R.drawable.img_ziyarat_abbas_1798554791690
        "samarra" -> R.drawable.img_ziyarat_samarra_1798554793819
        "arbaeen" -> R.drawable.img_ziyarat_arbaeen_1798554792633
        "kaaba" -> R.drawable.img_wallpaper_kaaba_1798542810704
        else -> null
    }

    /**
     * Minimal emergency fallback used only if invoked in a headless JVM unit test without Android Context.
     */
    private val fallbackDuas: List<DuaItem> = listOf(
        DuaItem(
            id = "dua_faraj",
            titleAr = "دعاء الفرج (إلهي عظم البلاء)",
            subtitleAr = "دعاء تفريج الكروب وتعجيل فرج الإمام المهدي (عج)",
            category = DuaCategory.FAMOUS,
            sourceAr = "مفاتيح الجنان",
            contentAr = "اللّهُمَّ كُنْ لِوَلِيِّكَ الْحُجَّةِ بْنِ الْحَسَنِ صَلَواتُكَ عَلَيْهِ وَعَلى آبائِهِ، فِي هذِهِ السّاعَةِ وَفِي كُلِّ ساعَةٍ، وَلِيّاً وَحافِظاً وَقائِداً وَناصِراً وَدَلِيلاً وَعَيْناً، حَتّى تُسْكِنَهُ أَرْضَكَ طَوْعاً وَتُمَتِّعَهُ فِيها طَوِيلاً."
        )
    )
}
