package com.example.domain

import android.content.Context
import androidx.compose.runtime.Immutable
import com.example.data.local.OfflineQuranStore
import com.example.data.local.QuranSearchHit
import com.example.data.seed.AdhkarAndSeasonsCatalog
import com.example.data.seed.DuasCatalog
import com.example.data.seed.QuranCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class UnifiedSearchScope(val id: String, val labelAr: String) {
    ALL("all", "الكل"),
    QURAN("quran", "القرآن"),
    DUAS("duas", "الأدعية والزيارات"),
    ADHKAR("adhkar", "الأذكار"),
    TOOLS("tools", "الأدوات")
}

enum class QuickToolTarget {
    MUSHAF,
    QURAN,
    PRAYER_TIMES,
    QIBLA,
    TASBEEH,
    RAKAAT,
    FARAIDI,
    KHATMAH,
    ADHKAR,
    DUAS,
    AUDIO_STUDIO,
    CALENDAR,
    VISITOR_GUIDE
}

@Immutable
sealed interface UnifiedSearchResult {
    val stableKey: String

    @Immutable
    data class ToolHit(
        val id: String,
        val titleAr: String,
        val subtitleAr: String,
        val target: QuickToolTarget
    ) : UnifiedSearchResult {
        override val stableKey: String = "tool_$id"
    }

    @Immutable
    data class SurahHit(
        val surah: SurahMeta
    ) : UnifiedSearchResult {
        override val stableKey: String = "surah_${surah.number}"
    }

    @Immutable
    data class AyahHit(
        val hit: QuranSearchHit
    ) : UnifiedSearchResult {
        override val stableKey: String = "ayah_${hit.surahNumber}_${hit.numberInSurah}"
    }

    @Immutable
    data class DuaHit(
        val dua: DuaItem,
        val matchedSnippet: String? = null
    ) : UnifiedSearchResult {
        override val stableKey: String = "dua_${dua.id}"
    }

    @Immutable
    data class DhikrHit(
        val dhikr: DhikrItem
    ) : UnifiedSearchResult {
        override val stableKey: String = "dhikr_${dhikr.id}"
    }
}

private data class IndexedTool(
    val hit: UnifiedSearchResult.ToolHit,
    val normalizedKeywords: String
)

private data class IndexedSurah(
    val surah: SurahMeta,
    val normalizedName: String
)

private data class IndexedDua(
    val dua: DuaItem,
    val normalizedTitle: String,
    val normalizedSub: String,
    val normalizedBody: String
)

private data class IndexedDhikr(
    val dhikr: DhikrItem,
    val normalizedTitle: String,
    val normalizedBody: String
)

/**
 * 100% Offline Unified Search Engine across Raqeem:
 * - Diacritic-normalized Arabic matching across 114 Surahs, 6,236 Quran Ayahs, Duas & Ziyarat,
 *   Adhkar, and Daily Worship Tools.
 * - Lazy one-time index construction with zero startup cost and sub-10ms query latency.
 */
object UnifiedOfflineSearchEngine {

    private val indexedTools: List<IndexedTool> by lazy {
        listOf(
            IndexedTool(
                UnifiedSearchResult.ToolHit("mushaf", "المصحف الشريف", "متابعة القراءة بالصفحات مع التفسير والتحفيظ", QuickToolTarget.MUSHAF),
                OfflineQuranStore.normalizeArabicForSearch("المصحف الشريف قراءة صفحات القرآن مصحف المدينة تحفيظ")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("prayer", "مواقيت الصلاة والأذان", "الأوقات الخمسة، تنبيه قبل الأذان، المؤذن وسجل القضاء", QuickToolTarget.PRAYER_TIMES),
                OfflineQuranStore.normalizeArabicForSearch("مواقيت الصلاة الاذان اوقات الصلاة الفجر الظهر العصر المغرب العشاء منبه")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("qibla", "اتجاه القبلة والمراقد", "بوصلة دقيقة للكعبة المشرفة والعتبات المقدسة", QuickToolTarget.QIBLA),
                OfflineQuranStore.normalizeArabicForSearch("القبلة اتجاه القبلة بوصلة الكعبة العتبات كربلاء النجف")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("faraidi", "فرائضي وقضاء الفوائت", "تأشير الصلوات الخمس، السلسلة اليومية وقضاء الفوائت", QuickToolTarget.FARAIDI),
                OfflineQuranStore.normalizeArabicForSearch("فرائضي قضاء الفوائت الصلوات الفائتة الصيام القضاء")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("tasbeeh", "المسبحة الإلكترونية", "تسبيح الزهراء والأذكار اليومية مع العداد اللمسي", QuickToolTarget.TASBEEH),
                OfflineQuranStore.normalizeArabicForSearch("المسبحة تسبيح الزهراء سبحان الله الحمد لله الله اكبر عداد")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("rakaat", "عداد الركعات والسجدات", "عدّ تلقائي بالاستشعار للركعات والسجدات أثناء الصلاة", QuickToolTarget.RAKAAT),
                OfflineQuranStore.normalizeArabicForSearch("عداد الركعات السجدات الصلاة السهو")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("khatmah", "الختمة القرآنية", "متابعة الأجزاء الثلاثين وخطة الختمة اليومية", QuickToolTarget.KHATMAH),
                OfflineQuranStore.normalizeArabicForSearch("الختمة القرانية ختم القرآن الاجزاء ورد يومي")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("audio", "استوديو الصوتيات والتلاوات", "تلاوات وأدعية بدون إنترنت، تكرار A-B ووضع القيادة", QuickToolTarget.AUDIO_STUDIO),
                OfflineQuranStore.normalizeArabicForSearch("استوديو الصوتيات تلاوات مشغل الصوت ادعية صوتية بدون انترنت")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("adhkar", "أذكار الصباح والمساء", "الأذكار اليومية وأذكار النوم والسفر وأذكارك الخاصة", QuickToolTarget.ADHKAR),
                OfflineQuranStore.normalizeArabicForSearch("الاذكار اذكار الصباح المساء النوم السفر الفرج")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("duas", "مكتبة الأدعية والزيارات", "دعاء كميل، زيارة عاشوراء، التعقيبات وأعمال الشهور", QuickToolTarget.DUAS),
                OfflineQuranStore.normalizeArabicForSearch("الادعية الزيارات تعقيبات دعاء كميل زيارة عاشوراء الصباح")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("calendar", "التقويم الهجري والمناسبات", "التاريخ الهجري والمناسبات الإسلامية والأعمال الشهرية", QuickToolTarget.CALENDAR),
                OfflineQuranStore.normalizeArabicForSearch("التقويم الهجري المناسبات الشهور رمضان محرم شعبان")
            ),
            IndexedTool(
                UnifiedSearchResult.ToolHit("visitor", "دليل الزائر والعتبات", "آداب الزيارة ومواقع العتبات المقدسة والمزارات", QuickToolTarget.VISITOR_GUIDE),
                OfflineQuranStore.normalizeArabicForSearch("دليل الزائر العتبات كربلاء النجف الكاظمية سامراء مشهد")
            )
        )
    }

    private val indexedSurahs: List<IndexedSurah> by lazy {
        QuranCatalog.allSurahs.map { surah ->
            IndexedSurah(
                surah = surah,
                normalizedName = OfflineQuranStore.normalizeArabicForSearch("${surah.nameAr} سورة ${surah.nameAr} ${surah.nameEn}")
            )
        }
    }

    private val indexedDuas: List<IndexedDua> by lazy {
        DuasCatalog.allDuas.map { dua ->
            IndexedDua(
                dua = dua,
                normalizedTitle = OfflineQuranStore.normalizeArabicForSearch(dua.titleAr),
                normalizedSub = OfflineQuranStore.normalizeArabicForSearch("${dua.subtitleAr} ${dua.category.titleAr} ${dua.sourceAr}"),
                normalizedBody = OfflineQuranStore.normalizeArabicForSearch(dua.contentAr)
            )
        }
    }

    private val indexedAdhkar: List<IndexedDhikr> by lazy {
        AdhkarAndSeasonsCatalog.allAdhkar.map { dhikr ->
            IndexedDhikr(
                dhikr = dhikr,
                normalizedTitle = OfflineQuranStore.normalizeArabicForSearch("${dhikr.titleAr} ${dhikr.category.titleAr}"),
                normalizedBody = OfflineQuranStore.normalizeArabicForSearch("${dhikr.textAr} ${dhikr.virtueAr}")
            )
        }
    }

    fun quickEssentialShortcuts(): List<UnifiedSearchResult.ToolHit> =
        indexedTools.take(8).map { it.hit }

    private fun normalizeDigitsToLatin(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun extractMatchedSnippet(contentAr: String, rawQuery: String): String? {
        val firstToken = rawQuery.trim().split(Regex("\\s+")).firstOrNull { it.length >= 2 } ?: return null
        val normToken = OfflineQuranStore.normalizeArabicForSearch(firstToken)
        if (normToken.isEmpty()) return null
        val lines = contentAr.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        val hitLine = lines.firstOrNull {
            OfflineQuranStore.normalizeArabicForSearch(it).contains(normToken)
        } ?: return null
        return if (hitLine.length > 110) hitLine.take(107) + "…" else hitLine
    }

    suspend fun search(
        context: Context,
        query: String,
        scope: UnifiedSearchScope = UnifiedSearchScope.ALL,
        maxResults: Int = 55
    ): List<UnifiedSearchResult> = withContext(Dispatchers.Default) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return@withContext when (scope) {
                UnifiedSearchScope.ALL, UnifiedSearchScope.TOOLS -> quickEssentialShortcuts()
                UnifiedSearchScope.QURAN -> QuranCatalog.allSurahs.take(8).map { UnifiedSearchResult.SurahHit(it) }
                UnifiedSearchScope.DUAS -> DuasCatalog.allDuas.take(8).map { UnifiedSearchResult.DuaHit(it) }
                UnifiedSearchScope.ADHKAR -> AdhkarAndSeasonsCatalog.allAdhkar.take(8).map { UnifiedSearchResult.DhikrHit(it) }
            }
        }

        val latinNumber = normalizeDigitsToLatin(trimmed).toIntOrNull()
        val normalized = OfflineQuranStore.normalizeArabicForSearch(trimmed)
        val tokens = normalized.split(' ').filter { it.isNotBlank() }
        if (tokens.isEmpty() && latinNumber == null) return@withContext emptyList()

        val results = ArrayList<UnifiedSearchResult>(maxResults)

        // 1. Tools (instant direct jump)
        if (scope == UnifiedSearchScope.ALL || scope == UnifiedSearchScope.TOOLS) {
            for (item in indexedTools) {
                if (tokens.isNotEmpty() && tokens.all { item.normalizedKeywords.contains(it) }) {
                    results.add(item.hit)
                }
            }
        }

        // 2. Surahs (by name or number 1..114)
        if (scope == UnifiedSearchScope.ALL || scope == UnifiedSearchScope.QURAN) {
            val surahLimit = if (scope == UnifiedSearchScope.QURAN) 15 else 6
            var addedSurahs = 0
            for (item in indexedSurahs) {
                val matchesNum = latinNumber != null && item.surah.number == latinNumber
                val matchesName = tokens.isNotEmpty() && tokens.all { item.normalizedName.contains(it) }
                if (matchesNum || matchesName) {
                    results.add(UnifiedSearchResult.SurahHit(item.surah))
                    addedSurahs++
                    if (addedSurahs >= surahLimit) break
                }
            }
        }

        // 3. Duas & Ziyarat (title prioritized, then subtitle/source, then body text)
        if (scope == UnifiedSearchScope.ALL || scope == UnifiedSearchScope.DUAS) {
            val duaLimit = if (scope == UnifiedSearchScope.DUAS) 24 else 10
            val titleHits = ArrayList<UnifiedSearchResult.DuaHit>()
            val bodyHits = ArrayList<UnifiedSearchResult.DuaHit>()
            for (item in indexedDuas) {
                if (tokens.isEmpty()) break
                when {
                    tokens.all { item.normalizedTitle.contains(it) || item.normalizedSub.contains(it) } -> {
                        titleHits.add(UnifiedSearchResult.DuaHit(item.dua, matchedSnippet = null))
                    }
                    tokens.all { item.normalizedBody.contains(it) } -> {
                        bodyHits.add(
                            UnifiedSearchResult.DuaHit(
                                dua = item.dua,
                                matchedSnippet = extractMatchedSnippet(item.dua.contentAr, trimmed)
                            )
                        )
                    }
                }
            }
            (titleHits + bodyHits).take(duaLimit).forEach { results.add(it) }
        }

        // 4. Adhkar
        if (scope == UnifiedSearchScope.ALL || scope == UnifiedSearchScope.ADHKAR) {
            val dhikrLimit = if (scope == UnifiedSearchScope.ADHKAR) 20 else 8
            var addedDhikr = 0
            for (item in indexedAdhkar) {
                if (tokens.isNotEmpty() && tokens.all { item.normalizedTitle.contains(it) || item.normalizedBody.contains(it) }) {
                    results.add(UnifiedSearchResult.DhikrHit(item.dhikr))
                    addedDhikr++
                    if (addedDhikr >= dhikrLimit) break
                }
            }
        }

        // 5. Full 6,236-Ayah Offline Quran Search (when query >= 2 chars)
        if ((scope == UnifiedSearchScope.ALL || scope == UnifiedSearchScope.QURAN) && normalized.length >= 2) {
            val ayahLimit = if (scope == UnifiedSearchScope.QURAN) 35 else 18
            val ayahHits = runCatching {
                OfflineQuranStore.searchAyahs(context, trimmed, limit = ayahLimit)
            }.getOrDefault(emptyList())
            for (hit in ayahHits) {
                results.add(UnifiedSearchResult.AyahHit(hit))
            }
        }

        results.take(maxResults)
    }
}
