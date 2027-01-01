package com.example.domain

import androidx.compose.runtime.Immutable
import org.json.JSONObject
import kotlin.math.ln
import kotlin.math.pow

/**
 * Semantic feature keys tracked locally (100% on-device, private) so Raqeem's
 * Home screen adapts gently to the user's real daily worship habits — especially
 * helping elderly users and anyone who never opens the customization panel.
 */
enum class HomeFeatureKey(
    val id: String,
    val titleAr: String,
    val shortcutTag: String? = null,
    val primaryBlockId: String? = null
) {
    QURAN("quran", "المصحف الشريف", "shortcut_quran", RaqeemBlockIds.CONTINUE_READING),
    PRAYER_TIMES("prayer_times", "مواقيت الصلاة", "shortcut_timings", null),
    DUAS("duas", "الأدعية والزيارات", "shortcut_duas", RaqeemBlockIds.DUA_FARAJ_BLOCK),
    TASBEEH("tasbeeh", "المسبحة", "shortcut_tasbeeh", RaqeemBlockIds.MINI_TASBEEH),
    AUDIO_STUDIO("audio_studio", "استوديو الصوت", "shortcut_audio_studio", null),
    RAKAAT("rakaat", "عداد الركعات", "shortcut_rakaat", null),
    CALENDAR("calendar", "التقويم الهجري", "shortcut_calendar", RaqeemBlockIds.HIJRI_MOMENT),
    FARAIDI("faraidi", "فرائضي اليوم", null, RaqeemBlockIds.FARAIDI_TRACKER),
    QIBLA("qibla", "اتجاه القبلة", null, RaqeemBlockIds.QIBLA_GLANCE),
    KHATMAH("khatmah", "الختمة القرآنية", null, RaqeemBlockIds.KHATMAH_PROGRESS),
    FATIHA("fatiha", "سورة الفاتحة", null, RaqeemBlockIds.FATIHA_CAMPAIGN),
    ADHKAR("adhkar", "الأذكار والتعقيبات", null, RaqeemBlockIds.SALAWAT_COUNTER),
    SALAWAT("salawat", "الصلوات المحمدية", null, RaqeemBlockIds.SALAWAT_COUNTER),
    MEDIA("media", "خلفيات الهاتف", null, RaqeemBlockIds.WALLPAPERS_STRIP),
    VISITOR_GUIDE("visitor_guide", "دليل الزائر", null, RaqeemBlockIds.ARBAEEN_STEPS),
    DAILY_AYAH("daily_ayah", "آية اليوم", null, RaqeemBlockIds.DAILY_AYAH),
    WISDOM("wisdom", "نهج البلاغة", null, RaqeemBlockIds.IMAM_ALI_WISDOM);

    companion object {
        fun fromId(id: String?): HomeFeatureKey? = entries.firstOrNull { it.id == id }
    }
}

@Immutable
data class FeatureUsageRecord(
    val totalUses: Int = 0,
    val decayedScore: Double = 0.0,
    val lastEpochDay: Long = 0L,
    /**
     * 4 daily rhythm buckets:
     * 0 = Fajr/Morning (04..10)
     * 1 = Midday/Dhuhr-Asr (11..16)
     * 2 = Evening/Maghrib (17..20)
     * 3 = Night/Isha (21..03)
     */
    val timeBuckets: List<Int> = listOf(0, 0, 0, 0)
) {
    fun effectiveDecayedScore(nowEpochDay: Long): Double {
        if (decayedScore <= 0.0) return 0.0
        val elapsedDays = (nowEpochDay - lastEpochDay).coerceAtLeast(0L)
        if (elapsedDays == 0L) return decayedScore
        // Gentle 10-day half-life: recent habits rise smoothly, established habits persist
        val decayFactor = 0.5.pow(elapsedDays.toDouble() / HALF_LIFE_DAYS)
        return decayedScore * decayFactor
    }

    fun timeBucketShare(hourOfDay: Int): Double {
        val total = timeBuckets.sum()
        if (total < 3) return 0.0
        val bucket = bucketForHour(hourOfDay)
        return (timeBuckets.getOrElse(bucket) { 0 }.toDouble() / total.toDouble()).coerceIn(0.0, 1.0)
    }

    companion object {
        const val HALF_LIFE_DAYS = 10.0

        fun bucketForHour(hourOfDay: Int): Int = when (hourOfDay) {
            in 4..10 -> 0
            in 11..16 -> 1
            in 17..20 -> 2
            else -> 3
        }
    }
}

@Immutable
data class HomeUsageProfile(
    val records: Map<String, FeatureUsageRecord> = emptyMap(),
    val dismissedSuggestionIds: Set<String> = emptySet()
) {
    val totalInteractions: Int
        get() = records.values.sumOf { it.totalUses }

    fun recordUse(
        featureId: String,
        nowEpochDay: Long,
        hourOfDay: Int,
        weight: Double = 1.0
    ): HomeUsageProfile {
        if (featureId.isBlank()) return this
        val safeWeight = weight.coerceIn(0.25, 4.0)
        val existing = records[featureId] ?: FeatureUsageRecord()
        val decayedPrev = existing.effectiveDecayedScore(nowEpochDay)
        val bucket = FeatureUsageRecord.bucketForHour(hourOfDay)
        val nextBuckets = MutableList(4) { idx ->
            val current = existing.timeBuckets.getOrElse(idx) { 0 }
            if (idx == bucket) (current + 1).coerceAtMost(10_000) else current
        }
        val updated = FeatureUsageRecord(
            totalUses = (existing.totalUses + 1).coerceAtMost(100_000),
            decayedScore = (decayedPrev + safeWeight).coerceAtMost(500.0),
            lastEpochDay = nowEpochDay.coerceAtLeast(existing.lastEpochDay),
            timeBuckets = nextBuckets
        )
        return copy(records = records + (featureId to updated))
    }

    fun dismissSuggestion(blockId: String): HomeUsageProfile =
        copy(dismissedSuggestionIds = dismissedSuggestionIds + blockId)

    fun encodeJson(): String {
        val root = JSONObject()
        val recObj = JSONObject()
        records.forEach { (id, rec) ->
            recObj.put(
                id,
                JSONObject().apply {
                    put("n", rec.totalUses)
                    put("s", rec.decayedScore)
                    put("d", rec.lastEpochDay)
                    put("b0", rec.timeBuckets.getOrElse(0) { 0 })
                    put("b1", rec.timeBuckets.getOrElse(1) { 0 })
                    put("b2", rec.timeBuckets.getOrElse(2) { 0 })
                    put("b3", rec.timeBuckets.getOrElse(3) { 0 })
                }
            )
        }
        root.put("records", recObj)
        if (dismissedSuggestionIds.isNotEmpty()) {
            root.put("dismissed", dismissedSuggestionIds.joinToString(","))
        }
        return root.toString()
    }

    companion object {
        val EMPTY = HomeUsageProfile()

        fun decodeJson(raw: String?): HomeUsageProfile {
            if (raw.isNullOrBlank()) return EMPTY
            return runCatching {
                val root = JSONObject(raw)
                val recObj = root.optJSONObject("records")
                val map = mutableMapOf<String, FeatureUsageRecord>()
                if (recObj != null) {
                    val keys = recObj.keys()
                    while (keys.hasNext()) {
                        val id = keys.next()
                        val item = recObj.optJSONObject(id) ?: continue
                        map[id] = FeatureUsageRecord(
                            totalUses = item.optInt("n", 0).coerceAtLeast(0),
                            decayedScore = item.optDouble("s", 0.0).coerceAtLeast(0.0),
                            lastEpochDay = item.optLong("d", 0L).coerceAtLeast(0L),
                            timeBuckets = listOf(
                                item.optInt("b0", 0).coerceAtLeast(0),
                                item.optInt("b1", 0).coerceAtLeast(0),
                                item.optInt("b2", 0).coerceAtLeast(0),
                                item.optInt("b3", 0).coerceAtLeast(0)
                            )
                        )
                    }
                }
                val dismissedRaw = root.optString("dismissed", "")
                val dismissed = dismissedRaw
                    .split(',')
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .toSet()
                HomeUsageProfile(records = map, dismissedSuggestionIds = dismissed)
            }.getOrDefault(EMPTY)
        }
    }
}

enum class HomeLayoutPreset(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val enablesSmartOrdering: Boolean
) {
    ELDERLY_CALM(
        id = "elderly_calm",
        titleAr = "مبسّط لكبار السن",
        subtitleAr = "بطاقات كبيرة وواضحة للقرآن والفرائض والدعاء والمسبحة بدون ازدحام",
        enablesSmartOrdering = true
    ),
    BALANCED_DEFAULT(
        id = "balanced_default",
        titleAr = "متوازن يومي",
        subtitleAr = "التوزيع الافتراضي الهادئ بين التلاوة والفرائض والآية اليومية",
        enablesSmartOrdering = true
    ),
    QURAN_FOCUS(
        id = "quran_focus",
        titleAr = "تركيز القرآن والختمة",
        subtitleAr = "متابعة السورة، تقدّم الختمة، آية اليوم، وإهداء الفاتحة في المقدمة",
        enablesSmartOrdering = false
    ),
    DHIKR_AND_ZIYARAT(
        id = "dhikr_and_ziyarat",
        titleAr = "الذكر والزيارات",
        subtitleAr = "المسبحة، الصلوات المحمدية، دعاء الفرج، التقويم الهجري، ودليل الزائر",
        enablesSmartOrdering = false
    );

    fun buildLayout(): List<HomeBlockConfig> = when (this) {
        ELDERLY_CALM -> listOf(
            HomeBlockConfig(RaqeemBlockIds.CONTINUE_READING, BlockSize.STANDARD, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.FARAIDI_TRACKER, BlockSize.STANDARD, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.DUA_FARAJ_BLOCK, BlockSize.STANDARD, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.MINI_TASBEEH, BlockSize.STANDARD, enabled = true, pinned = false)
        )
        BALANCED_DEFAULT -> RaqeemBlockCatalog.defaultHomeLayout()
        QURAN_FOCUS -> listOf(
            HomeBlockConfig(RaqeemBlockIds.CONTINUE_READING, BlockSize.STANDARD, enabled = true, pinned = true),
            HomeBlockConfig(RaqeemBlockIds.KHATMAH_PROGRESS, BlockSize.STANDARD, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.DAILY_AYAH, BlockSize.STANDARD, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.FATIHA_CAMPAIGN, BlockSize.STANDARD, enabled = true, pinned = false)
        )
        DHIKR_AND_ZIYARAT -> listOf(
            HomeBlockConfig(RaqeemBlockIds.MINI_TASBEEH, BlockSize.STANDARD, enabled = true, pinned = true),
            HomeBlockConfig(RaqeemBlockIds.SALAWAT_COUNTER, BlockSize.STANDARD, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.DUA_FARAJ_BLOCK, BlockSize.STANDARD, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.HIJRI_MOMENT, BlockSize.COMPACT, enabled = true, pinned = false),
            HomeBlockConfig(RaqeemBlockIds.ARBAEEN_STEPS, BlockSize.COMPACT, enabled = true, pinned = false)
        )
    }
}

@Immutable
data class SmartRankedBlocksResult(
    val orderedBlocks: List<HomeBlockConfig>,
    val smartPromotedIds: Set<String> = emptySet(),
    val isSmartActive: Boolean = false
)

@Immutable
data class SmartHomeSuggestion(
    val blockId: String,
    val blockTitleAr: String,
    val reasonAr: String,
    val defaultSize: BlockSize
)

@Immutable
data class TopHabitSummary(
    val featureKey: HomeFeatureKey,
    val usesCount: Int,
    val score: Double
)

/**
 * Pure, deterministic, 100% offline adaptive ranking engine for Raqeem's Home screen.
 *
 * Design principles (elderly-first & anti-jitter):
 * 1. Pinned cards NEVER move — user intent always wins.
 * 2. Requires a warm-up threshold (>= 2 meaningful uses) before promoting any item,
 *    preventing jarring reshuffles after a single accidental tap.
 * 3. Combines recency-decayed usage frequency + time-of-day habit affinity + a gentle
 *    manual-position anchor so cards only reorder when a real habit emerges.
 */
object SmartHomeRankingEngine {

    private const val MIN_USES_TO_PROMOTE = 2
    private const val MIN_USES_FOR_SUGGESTION = 4

    /**
     * Maps each built-in Home block to its contributing feature signals and weights.
     */
    private val blockSignalMap: Map<String, List<Pair<String, Double>>> = mapOf(
        RaqeemBlockIds.CONTINUE_READING to listOf(
            HomeFeatureKey.QURAN.id to 1.0,
            HomeFeatureKey.KHATMAH.id to 0.35
        ),
        RaqeemBlockIds.FARAIDI_TRACKER to listOf(
            HomeFeatureKey.FARAIDI.id to 1.0,
            HomeFeatureKey.PRAYER_TIMES.id to 0.35,
            HomeFeatureKey.RAKAAT.id to 0.25
        ),
        RaqeemBlockIds.MINI_TASBEEH to listOf(
            HomeFeatureKey.TASBEEH.id to 1.0,
            HomeFeatureKey.ADHKAR.id to 0.30
        ),
        RaqeemBlockIds.HIJRI_MOMENT to listOf(
            HomeFeatureKey.CALENDAR.id to 1.0
        ),
        RaqeemBlockIds.DAILY_AYAH to listOf(
            HomeFeatureKey.DAILY_AYAH.id to 1.0,
            HomeFeatureKey.QURAN.id to 0.30
        ),
        RaqeemBlockIds.FATIHA_CAMPAIGN to listOf(
            HomeFeatureKey.FATIHA.id to 1.0,
            HomeFeatureKey.DUAS.id to 0.20
        ),
        RaqeemBlockIds.WALLPAPERS_STRIP to listOf(
            HomeFeatureKey.MEDIA.id to 1.0
        ),
        RaqeemBlockIds.QIBLA_GLANCE to listOf(
            HomeFeatureKey.QIBLA.id to 1.0,
            HomeFeatureKey.PRAYER_TIMES.id to 0.20
        ),
        RaqeemBlockIds.IMAM_ALI_WISDOM to listOf(
            HomeFeatureKey.WISDOM.id to 1.0,
            HomeFeatureKey.DUAS.id to 0.25
        ),
        RaqeemBlockIds.SALAWAT_COUNTER to listOf(
            HomeFeatureKey.SALAWAT.id to 1.0,
            HomeFeatureKey.ADHKAR.id to 0.45,
            HomeFeatureKey.TASBEEH.id to 0.25
        ),
        RaqeemBlockIds.KHATMAH_PROGRESS to listOf(
            HomeFeatureKey.KHATMAH.id to 1.0,
            HomeFeatureKey.QURAN.id to 0.40
        ),
        RaqeemBlockIds.ARBAEEN_STEPS to listOf(
            HomeFeatureKey.VISITOR_GUIDE.id to 1.0
        ),
        RaqeemBlockIds.DUA_FARAJ_BLOCK to listOf(
            HomeFeatureKey.DUAS.id to 1.0,
            HomeFeatureKey.ADHKAR.id to 0.30
        )
    )

    private val shortcutTagToFeature: Map<String, HomeFeatureKey> = HomeFeatureKey.entries
        .mapNotNull { key -> key.shortcutTag?.let { it to key } }
        .toMap()

    fun featureScore(
        featureId: String,
        profile: HomeUsageProfile,
        nowEpochDay: Long,
        hourOfDay: Int
    ): Double {
        val rec = profile.records[featureId] ?: return 0.0
        if (rec.totalUses < MIN_USES_TO_PROMOTE) return 0.0
        val decayed = rec.effectiveDecayedScore(nowEpochDay)
        val lifetimeBoost = ln(1.0 + rec.totalUses.toDouble()) * 0.45
        val timeAffinity = 1.0 + (rec.timeBucketShare(hourOfDay) * 0.35)
        return (decayed + lifetimeBoost) * timeAffinity
    }

    fun blockAffinityScore(
        blockId: String,
        profile: HomeUsageProfile,
        nowEpochDay: Long,
        hourOfDay: Int
    ): Double {
        // Direct block interactions (e.g. custom blocks or direct card taps)
        val directScore = featureScore("block_$blockId", profile, nowEpochDay, hourOfDay)
        val signals = blockSignalMap[blockId]
        val signalScore = signals?.sumOf { (featureId, weight) ->
            featureScore(featureId, profile, nowEpochDay, hourOfDay) * weight
        } ?: 0.0
        return directScore + signalScore
    }

    /**
     * Ranks enabled Home sheet blocks cleanly:
     * - If smartEnabled == false OR user is in Edit Mode, returns exact manual order.
     * - Pinned blocks remain locked at the top in their exact manual order.
     * - Unpinned blocks are ranked by usage affinity + gentle manual-order anchor to prevent jitter.
     */
    fun rankHomeBlocks(
        sheetBlocks: List<HomeBlockConfig>,
        profile: HomeUsageProfile,
        smartEnabled: Boolean,
        nowEpochDay: Long,
        hourOfDay: Int
    ): SmartRankedBlocksResult {
        if (!smartEnabled || sheetBlocks.size <= 1 || profile.totalInteractions < MIN_USES_TO_PROMOTE) {
            return SmartRankedBlocksResult(
                orderedBlocks = sheetBlocks,
                smartPromotedIds = emptySet(),
                isSmartActive = smartEnabled
            )
        }

        val pinned = sheetBlocks.filter { it.pinned }
        val unpinned = sheetBlocks.filterNot { it.pinned }
        if (unpinned.size <= 1) {
            return SmartRankedBlocksResult(
                orderedBlocks = pinned + unpinned,
                smartPromotedIds = emptySet(),
                isSmartActive = true
            )
        }

        val manualIndexMap = unpinned.mapIndexed { idx, b -> b.id to idx }.toMap()
        val maxManualIdx = (unpinned.size - 1).coerceAtLeast(1)

        data class ScoredBlock(
            val block: HomeBlockConfig,
            val manualIndex: Int,
            val usageAffinity: Double,
            val finalScore: Double
        )

        val scored = unpinned.mapIndexed { idx, block ->
            val usage = blockAffinityScore(block.id, profile, nowEpochDay, hourOfDay)
            // Gentle anchor (0.0 .. 1.35): keeps manual order intact until real habit emerges
            val manualAnchor = ((maxManualIdx - idx).toDouble() / maxManualIdx.toDouble()) * 1.35
            ScoredBlock(
                block = block,
                manualIndex = idx,
                usageAffinity = usage,
                finalScore = usage + manualAnchor
            )
        }

        val sortedUnpinned = scored
            .sortedWith(compareByDescending<ScoredBlock> { it.finalScore }.thenBy { it.manualIndex })
            .map { it.block }

        // Track blocks that genuinely rose above their original manual position thanks to user habits
        val promoted = mutableSetOf<String>()
        sortedUnpinned.forEachIndexed { newIdx, block ->
            val oldIdx = manualIndexMap[block.id] ?: newIdx
            val usage = blockAffinityScore(block.id, profile, nowEpochDay, hourOfDay)
            if (newIdx < oldIdx && usage >= 1.8) {
                promoted.add(block.id)
            }
        }
        // Also highlight the #1 unpinned block if it has strong usage (>= 3.0)
        sortedUnpinned.firstOrNull()?.let { top ->
            if (blockAffinityScore(top.id, profile, nowEpochDay, hourOfDay) >= 3.0) {
                promoted.add(top.id)
            }
        }

        return SmartRankedBlocksResult(
            orderedBlocks = pinned + sortedUnpinned,
            smartPromotedIds = promoted,
            isSmartActive = true
        )
    }

    /**
     * Orders the header quick shortcuts based on user usage while ALWAYS keeping
     * `"shortcut_customize"` anchored at the very end so it is easy to find.
     */
    fun <T> rankHeaderShortcuts(
        items: List<T>,
        tagOf: (T) -> String,
        profile: HomeUsageProfile,
        smartEnabled: Boolean,
        nowEpochDay: Long,
        hourOfDay: Int
    ): List<T> {
        if (!smartEnabled || items.size <= 2 || profile.totalInteractions < MIN_USES_TO_PROMOTE) {
            return items
        }
        val customizeItem = items.firstOrNull { tagOf(it) == "shortcut_customize" }
        val rankable = items.filterNot { tagOf(it) == "shortcut_customize" }
        val maxIdx = (rankable.size - 1).coerceAtLeast(1)

        val sorted = rankable.mapIndexed { idx, item ->
            val tag = tagOf(item)
            val key = shortcutTagToFeature[tag]
            val usage = key?.let { featureScore(it.id, profile, nowEpochDay, hourOfDay) } ?: 0.0
            val anchor = ((maxIdx - idx).toDouble() / maxIdx.toDouble()) * 1.15
            Triple(item, idx, usage + anchor)
        }
            .sortedWith(compareByDescending<Triple<T, Int, Double>> { it.third }.thenBy { it.second })
            .map { it.first }

        return if (customizeItem != null) sorted + customizeItem else sorted
    }

    /**
     * Returns the user's top daily features (for transparent feedback inside the Customizer sheet).
     */
    fun topUsedFeatures(
        profile: HomeUsageProfile,
        nowEpochDay: Long,
        hourOfDay: Int,
        limit: Int = 3
    ): List<TopHabitSummary> {
        return HomeFeatureKey.entries
            .mapNotNull { key ->
                val rec = profile.records[key.id] ?: return@mapNotNull null
                if (rec.totalUses < MIN_USES_TO_PROMOTE) return@mapNotNull null
                val score = featureScore(key.id, profile, nowEpochDay, hourOfDay)
                if (score <= 0.0) null else TopHabitSummary(key, rec.totalUses, score)
            }
            .sortedByDescending { it.score }
            .take(limit)
    }

    /**
     * Finds at most ONE high-value hidden Home block that matches a feature the user
     * opens frequently — letting elderly or casual users add it to Home with a single tap!
     */
    fun findSmartBlockSuggestion(
        allConfiguredBlocks: List<HomeBlockConfig>,
        profile: HomeUsageProfile,
        smartEnabled: Boolean,
        nowEpochDay: Long,
        hourOfDay: Int
    ): SmartHomeSuggestion? {
        if (!smartEnabled) return null
        val enabledIds = allConfiguredBlocks.filter { it.enabled }.map { it.id }.toSet()

        val candidates = listOf(
            HomeFeatureKey.TASBEEH to RaqeemBlockIds.MINI_TASBEEH,
            HomeFeatureKey.DUAS to RaqeemBlockIds.DUA_FARAJ_BLOCK,
            HomeFeatureKey.KHATMAH to RaqeemBlockIds.KHATMAH_PROGRESS,
            HomeFeatureKey.QIBLA to RaqeemBlockIds.QIBLA_GLANCE,
            HomeFeatureKey.CALENDAR to RaqeemBlockIds.HIJRI_MOMENT,
            HomeFeatureKey.SALAWAT to RaqeemBlockIds.SALAWAT_COUNTER,
            HomeFeatureKey.VISITOR_GUIDE to RaqeemBlockIds.ARBAEEN_STEPS,
            HomeFeatureKey.QURAN to RaqeemBlockIds.CONTINUE_READING,
            HomeFeatureKey.FARAIDI to RaqeemBlockIds.FARAIDI_TRACKER
        )

        val best = candidates
            .filter { (_, blockId) ->
                blockId !in enabledIds && blockId !in profile.dismissedSuggestionIds
            }
            .mapNotNull { (featureKey, blockId) ->
                val rec = profile.records[featureKey.id] ?: return@mapNotNull null
                if (rec.totalUses < MIN_USES_FOR_SUGGESTION) return@mapNotNull null
                val score = featureScore(featureKey.id, profile, nowEpochDay, hourOfDay)
                Triple(featureKey, blockId, score)
            }
            .maxByOrNull { it.third }
            ?: return null

        val meta = RaqeemBlockCatalog.findBuiltIn(best.second) ?: return null
        return SmartHomeSuggestion(
            blockId = meta.id,
            blockTitleAr = meta.titleAr,
            reasonAr = "لاحظ رقيم أنك تستخدم «${best.first.titleAr}» كثيراً — يمكنك إضافتها هنا بضغطة واحدة لسهولة الوصول.",
            defaultSize = BlockSize.STANDARD
        )
    }

    /**
     * Returns true when Audio Studio is clearly a stronger recent habit than Daily Wird
     * so the Audio Hub card rises gracefully above the Wird card in Zone 2.
     */
    fun shouldPrioritizeAudioHub(
        profile: HomeUsageProfile,
        smartEnabled: Boolean,
        nowEpochDay: Long,
        hourOfDay: Int
    ): Boolean {
        if (!smartEnabled) return false
        val audioScore = featureScore(HomeFeatureKey.AUDIO_STUDIO.id, profile, nowEpochDay, hourOfDay)
        val wirdBaseline =
            featureScore(HomeFeatureKey.QURAN.id, profile, nowEpochDay, hourOfDay) * 0.55 +
                featureScore(HomeFeatureKey.FARAIDI.id, profile, nowEpochDay, hourOfDay) * 0.55 +
                featureScore(HomeFeatureKey.ADHKAR.id, profile, nowEpochDay, hourOfDay) * 0.45
        val audioUses = profile.records[HomeFeatureKey.AUDIO_STUDIO.id]?.totalUses ?: 0
        return audioUses >= 4 && audioScore > wirdBaseline + 2.5
    }
}
