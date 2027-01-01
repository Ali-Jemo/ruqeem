package com.example.domain

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.TimeZone
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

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
    val timeBuckets: List<Int> = listOf(0, 0, 0, 0),
    /**
     * Rolling 21-day daily usage history: localEpochDay -> uses recorded on that day.
     * Lets the engine reward genuine multi-day daily routines over single-day bursts.
     */
    val dailyHistory: Map<Long, Int> = emptyMap(),
    /**
     * 7-day weekly worship rhythm (0 = Sunday .. 6 = Saturday) for weekly rituals
     * such as Thursday night / Friday Duas and Surah Al-Kahf.
     */
    val weekdayCounts: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0),
    val firstEpochDay: Long = 0L
) {
    fun effectiveDecayedScore(nowEpochDay: Long): Double {
        if (decayedScore <= 0.0) return 0.0
        val elapsedDays = (nowEpochDay - lastEpochDay).coerceAtLeast(0L)
        if (elapsedDays == 0L) return decayedScore
        // Gentle 14-day half-life: established senior routines persist calmly across short breaks
        val decayFactor = 0.5.pow(elapsedDays.toDouble() / HALF_LIFE_DAYS)
        return decayedScore * decayFactor
    }

    fun timeBucketShare(hourOfDay: Int): Double {
        val total = timeBuckets.sum()
        if (total < 3) return 0.0
        val bucket = bucketForHour(hourOfDay)
        return (timeBuckets.getOrElse(bucket) { 0 }.toDouble() / total.toDouble()).coerceIn(0.0, 1.0)
    }

    fun weekdayShare(epochDay: Long): Double {
        val total = weekdayCounts.sum()
        if (total < 4) return 0.0
        val weekday = weekdayForEpochDay(epochDay)
        return (weekdayCounts.getOrElse(weekday) { 0 }.toDouble() / total.toDouble()).coerceIn(0.0, 1.0)
    }

    fun activeDaysInWindow(nowEpochDay: Long, windowDays: Int = 14): Int {
        if (dailyHistory.isEmpty() || windowDays <= 0) return 0
        val minDay = nowEpochDay - (windowDays - 1).toLong()
        var active = 0
        dailyHistory.forEach { (day, count) ->
            if (count > 0 && day in minDay..nowEpochDay) {
                active++
            }
        }
        return active
    }

    fun usesInWindow(nowEpochDay: Long, windowDays: Int = 14): Int {
        if (dailyHistory.isEmpty() || windowDays <= 0) return 0
        val minDay = nowEpochDay - (windowDays - 1).toLong()
        var sum = 0
        dailyHistory.forEach { (day, count) ->
            if (count > 0 && day in minDay..nowEpochDay) {
                sum += count
            }
        }
        return sum
    }

    /**
     * Consecutive active days ending today (or yesterday so an elder's daily morning
     * habit does not lose its streak before they tap today).
     */
    fun currentStreakDays(nowEpochDay: Long): Int {
        if (dailyHistory.isEmpty()) return 0
        val anchorDay = when {
            (dailyHistory[nowEpochDay] ?: 0) > 0 -> nowEpochDay
            (dailyHistory[nowEpochDay - 1L] ?: 0) > 0 -> nowEpochDay - 1L
            else -> return 0
        }
        var streak = 0
        var cursor = anchorDay
        while (streak < HISTORY_WINDOW_DAYS && (dailyHistory[cursor] ?: 0) > 0) {
            streak++
            cursor--
        }
        return streak
    }

    /**
     * Normalized 0..1 daily consistency combining last 7 days (65%) and last 14 days (35%).
     */
    fun dailyConsistencyRate(nowEpochDay: Long): Double {
        if (dailyHistory.isEmpty()) return 0.0
        val last7 = activeDaysInWindow(nowEpochDay, 7).toDouble() / 7.0
        val last14 = activeDaysInWindow(nowEpochDay, 14).toDouble() / 14.0
        return (last7 * 0.65 + last14 * 0.35).coerceIn(0.0, 1.0)
    }

    /**
     * Rolling 21-day recency-weighted score with per-day logarithmic repetition saturation.
     *
     * Why saturation matters for elderly users:
     * Opening Quran once every day for 5 days produces a much higher score than
     * tapping another screen 12 times in a single session — protecting daily habits
     * from one-off bursts or accidental browsing.
     */
    fun dailyWeightedHistoryScore(nowEpochDay: Long): Double {
        if (dailyHistory.isEmpty()) return 0.0
        val minDay = nowEpochDay - (HISTORY_WINDOW_DAYS - 1).toLong()
        var score = 0.0
        dailyHistory.forEach { (day, count) ->
            if (count > 0 && day in minDay..nowEpochDay) {
                val ageDays = (nowEpochDay - day).coerceAtLeast(0L)
                // First use on a day = 1.0; extra uses on the SAME day saturate logarithmically (max 2.35/day)
                val saturatedDayStrength = (1.0 + ln(count.toDouble()) * 0.55).coerceAtMost(2.35)
                val recencyWeight = 0.5.pow(ageDays.toDouble() / DAILY_HISTORY_HALF_LIFE_DAYS)
                score += saturatedDayStrength * recencyWeight
            }
        }
        return score
    }

    fun hasRecentHistory(nowEpochDay: Long): Boolean {
        if (dailyHistory.isEmpty()) return false
        val minDay = nowEpochDay - (HISTORY_WINDOW_DAYS - 1).toLong()
        return dailyHistory.any { (day, count) -> count > 0 && day in minDay..nowEpochDay }
    }

    fun dominantPeriodAr(): String? {
        val total = timeBuckets.sum()
        if (total < 3) return null
        var bestIdx = 0
        var bestCount = 0
        for (i in 0 until 4) {
            val c = timeBuckets.getOrElse(i) { 0 }
            if (c > bestCount) {
                bestCount = c
                bestIdx = i
            }
        }
        if (bestCount.toDouble() / total.toDouble() < 0.45) return null
        return periodLabelAr(bestIdx)
    }

    companion object {
        const val HALF_LIFE_DAYS = 14.0
        const val DAILY_HISTORY_HALF_LIFE_DAYS = 7.0
        const val HISTORY_WINDOW_DAYS = 21

        fun bucketForHour(hourOfDay: Int): Int = when (hourOfDay) {
            in 4..10 -> 0
            in 11..16 -> 1
            in 17..20 -> 2
            else -> 3
        }

        fun periodLabelAr(bucket: Int): String = when (bucket) {
            0 -> "صباحاً"
            1 -> "ظهراً"
            2 -> "مساءً"
            else -> "ليلاً"
        }

        /**
         * Pure deterministic weekday from epochDay (1970-01-01 = Thursday -> index 4).
         * Returns 0 = Sunday .. 6 = Saturday.
         */
        fun weekdayForEpochDay(epochDay: Long): Int = (((epochDay + 4L) % 7L) + 7L).toInt() % 7
    }
}

@Immutable
data class DailyHabitMetrics(
    val totalUses: Int,
    val activeDaysLast7: Int,
    val activeDaysLast14: Int,
    val currentStreakDays: Int,
    val dailyConsistencyRate: Double,
    val isEstablishedHabit: Boolean,
    val dominantPeriodAr: String?
)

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
        val nextBuckets = List(4) { idx ->
            val current = existing.timeBuckets.getOrElse(idx) { 0 }
            if (idx == bucket) (current + 1).coerceAtMost(10_000) else current
        }

        val weekday = FeatureUsageRecord.weekdayForEpochDay(nowEpochDay)
        val nextWeekdays = List(7) { idx ->
            val current = existing.weekdayCounts.getOrElse(idx) { 0 }
            if (idx == weekday) (current + 1).coerceAtMost(10_000) else current
        }

        val latestDay = nowEpochDay.coerceAtLeast(existing.lastEpochDay)
        val minKeepDay = latestDay - (FeatureUsageRecord.HISTORY_WINDOW_DAYS - 1).toLong()
        val nextHistory = LinkedHashMap<Long, Int>(existing.dailyHistory.size + 1)
        existing.dailyHistory.forEach { (day, count) ->
            if (count > 0 && day in minKeepDay..latestDay) {
                nextHistory[day] = count
            }
        }
        val prevDayCount = nextHistory[nowEpochDay] ?: 0
        if (nowEpochDay >= minKeepDay) {
            nextHistory[nowEpochDay] = (prevDayCount + 1).coerceAtMost(500)
        }

        val firstDay = when {
            existing.firstEpochDay <= 0L -> nowEpochDay
            nowEpochDay < existing.firstEpochDay -> nowEpochDay
            else -> existing.firstEpochDay
        }

        val updated = FeatureUsageRecord(
            totalUses = (existing.totalUses + 1).coerceAtMost(100_000),
            decayedScore = (decayedPrev + safeWeight).coerceAtMost(500.0),
            lastEpochDay = latestDay,
            timeBuckets = nextBuckets,
            dailyHistory = nextHistory,
            weekdayCounts = nextWeekdays,
            firstEpochDay = firstDay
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
                    if (rec.firstEpochDay > 0L) put("fd", rec.firstEpochDay)
                    put("b0", rec.timeBuckets.getOrElse(0) { 0 })
                    put("b1", rec.timeBuckets.getOrElse(1) { 0 })
                    put("b2", rec.timeBuckets.getOrElse(2) { 0 })
                    put("b3", rec.timeBuckets.getOrElse(3) { 0 })
                    if (rec.dailyHistory.isNotEmpty()) {
                        val hObj = JSONObject()
                        rec.dailyHistory.forEach { (day, count) ->
                            if (count > 0) hObj.put(day.toString(), count)
                        }
                        if (hObj.length() > 0) put("h", hObj)
                    }
                    if (rec.weekdayCounts.any { it > 0 }) {
                        val wArr = JSONArray()
                        for (i in 0 until 7) {
                            wArr.put(rec.weekdayCounts.getOrElse(i) { 0 })
                        }
                        put("w", wArr)
                    }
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
                        val historyObj = item.optJSONObject("h")
                        val historyMap = if (historyObj != null) {
                            buildMap<Long, Int> {
                                val hKeys = historyObj.keys()
                                while (hKeys.hasNext()) {
                                    val dayStr = hKeys.next()
                                    val day = dayStr.toLongOrNull() ?: continue
                                    val cnt = historyObj.optInt(dayStr, 0)
                                    if (cnt > 0) put(day, cnt)
                                }
                            }
                        } else {
                            emptyMap()
                        }
                        val wArr = item.optJSONArray("w")
                        val weekdays = if (wArr != null && wArr.length() >= 7) {
                            List(7) { idx -> wArr.optInt(idx, 0).coerceAtLeast(0) }
                        } else {
                            listOf(0, 0, 0, 0, 0, 0, 0)
                        }
                        map[id] = FeatureUsageRecord(
                            totalUses = item.optInt("n", 0).coerceAtLeast(0),
                            decayedScore = item.optDouble("s", 0.0).coerceAtLeast(0.0),
                            lastEpochDay = item.optLong("d", 0L).coerceAtLeast(0L),
                            timeBuckets = listOf(
                                item.optInt("b0", 0).coerceAtLeast(0),
                                item.optInt("b1", 0).coerceAtLeast(0),
                                item.optInt("b2", 0).coerceAtLeast(0),
                                item.optInt("b3", 0).coerceAtLeast(0)
                            ),
                            dailyHistory = historyMap,
                            weekdayCounts = weekdays,
                            firstEpochDay = item.optLong("fd", 0L).coerceAtLeast(0L)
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
    val smartPromotionReasons: Map<String, String> = emptyMap(),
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
    val score: Double,
    val activeDaysLast14: Int = 0,
    val currentStreakDays: Int = 0,
    val consistencyPercent: Int = 0,
    val dominantPeriodAr: String? = null,
    val habitTagAr: String = "نشاط حديث"
)

/**
 * Pure, deterministic, 100% offline adaptive ranking engine for Raqeem's Home screen.
 *
 * Design principles (elderly-first, daily-routine-accurate & anti-jitter):
 * 1. Pinned cards NEVER move — user intent always wins.
 * 2. Requires a warm-up threshold (>= 2 meaningful uses) before promoting any item,
 *    preventing jarring reshuffles after a single accidental tap.
 * 3. Uses a rolling 21-day daily usage history with per-day logarithmic repetition
 *    saturation so consistent multi-day worship habits (e.g. Quran every morning)
 *    reliably outrank single-day browsing bursts.
 * 4. Rewards consecutive daily streaks, 7/14-day consistency, time-of-day rhythm,
 *    and day-of-week rituals (e.g., Thursday night / Friday Duas).
 * 5. Protects spatial memory for elderly users via a calm manual-position anchor
 *    and a multi-day routine stability bonus so core daily cards stay predictable.
 */
object SmartHomeRankingEngine {

    private const val MIN_USES_TO_PROMOTE = 2
    private const val MIN_USES_FOR_SINGLE_DAY_SUGGESTION = 4
    private const val MIN_USES_FOR_MULTI_DAY_SUGGESTION = 3

    /**
     * Local calendar epoch day (accounts for local timezone offset so late-night worship
     * between 00:00 and 03:00 in UTC+3/UTC+4 zones counts toward the correct local day).
     */
    fun localEpochDay(
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long = (nowMs + timeZone.getOffset(nowMs)) / 86_400_000L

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

    fun analyzeFeatureHabit(
        featureId: String,
        profile: HomeUsageProfile,
        nowEpochDay: Long
    ): DailyHabitMetrics {
        val rec = profile.records[featureId]
            ?: return DailyHabitMetrics(
                totalUses = 0,
                activeDaysLast7 = 0,
                activeDaysLast14 = 0,
                currentStreakDays = 0,
                dailyConsistencyRate = 0.0,
                isEstablishedHabit = false,
                dominantPeriodAr = null
            )
        val active7 = rec.activeDaysInWindow(nowEpochDay, 7)
        val active14 = rec.activeDaysInWindow(nowEpochDay, 14)
        val streak = rec.currentStreakDays(nowEpochDay)
        val consistency = rec.dailyConsistencyRate(nowEpochDay)
        val established = active14 >= 3 || streak >= 2
        return DailyHabitMetrics(
            totalUses = rec.totalUses,
            activeDaysLast7 = active7,
            activeDaysLast14 = active14,
            currentStreakDays = streak,
            dailyConsistencyRate = consistency,
            isEstablishedHabit = established,
            dominantPeriodAr = rec.dominantPeriodAr()
        )
    }

    fun featureScore(
        featureId: String,
        profile: HomeUsageProfile,
        nowEpochDay: Long,
        hourOfDay: Int
    ): Double {
        val rec = profile.records[featureId] ?: return 0.0
        if (rec.totalUses < MIN_USES_TO_PROMOTE) return 0.0

        val decayed = rec.effectiveDecayedScore(nowEpochDay)
        val lifetimeFamiliarity = ln(1.0 + rec.totalUses.toDouble()) * 0.38

        val baseFrequency = if (rec.hasRecentHistory(nowEpochDay)) {
            val historyScore = rec.dailyWeightedHistoryScore(nowEpochDay)
            // Daily history dominates so true daily repetition beats one-day bursts,
            // while modest decayed + lifetime weight still distinguishes same-day intensity cleanly.
            val burstCappedDecayed = ln(1.0 + decayed) * 0.85
            (historyScore * 1.30) + burstCappedDecayed + lifetimeFamiliarity
        } else {
            // Backward-compatible fallback for legacy profiles or older usage (> 21 days ago)
            (decayed * 0.85) + lifetimeFamiliarity
        }

        val streakDays = rec.currentStreakDays(nowEpochDay)
        val streakBonus = if (streakDays >= 2) ln(streakDays.toDouble()) * 1.25 else 0.0
        val consistencyBonus = rec.dailyConsistencyRate(nowEpochDay) * 2.6

        val timeAffinity = rec.timeBucketShare(hourOfDay) * 0.32
        // Reward weekly rituals (e.g. Friday / Thursday night) only when usage exceeds uniform 1/7 baseline
        val weekdayShare = rec.weekdayShare(nowEpochDay)
        val weekdayBoost = ((weekdayShare - (1.0 / 7.0)).coerceAtLeast(0.0) * 0.55).coerceAtMost(0.24)
        val rhythmMultiplier = 1.0 + timeAffinity + weekdayBoost

        val elapsedSinceLast = (nowEpochDay - rec.lastEpochDay).coerceAtLeast(0L)
        val stalenessFactor = if (elapsedSinceLast > FeatureUsageRecord.HISTORY_WINDOW_DAYS) {
            val extraDays = (elapsedSinceLast - FeatureUsageRecord.HISTORY_WINDOW_DAYS).toDouble()
            0.5.pow(extraDays / 18.0).coerceAtLeast(0.20)
        } else {
            1.0
        }

        return (baseFrequency + streakBonus + consistencyBonus) * rhythmMultiplier * stalenessFactor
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

    private fun primaryBlockMetrics(
        blockId: String,
        profile: HomeUsageProfile,
        nowEpochDay: Long
    ): DailyHabitMetrics {
        val primaryFeature = blockSignalMap[blockId]?.firstOrNull()?.first ?: "block_$blockId"
        val primary = analyzeFeatureHabit(primaryFeature, profile, nowEpochDay)
        val direct = analyzeFeatureHabit("block_$blockId", profile, nowEpochDay)
        return if (direct.activeDaysLast14 > primary.activeDaysLast14 || direct.totalUses > primary.totalUses) {
            direct
        } else {
            primary
        }
    }

    private fun buildPromotionReasonAr(
        blockId: String,
        profile: HomeUsageProfile,
        nowEpochDay: Long,
        hourOfDay: Int
    ): String {
        val metrics = primaryBlockMetrics(blockId, profile, nowEpochDay)
        val primaryFeature = blockSignalMap[blockId]?.firstOrNull()?.first ?: "block_$blockId"
        val rec = profile.records[primaryFeature] ?: profile.records["block_$blockId"]
        return when {
            metrics.currentStreakDays >= 3 ->
                "عادتك اليومية • ${toArabicDigits(metrics.currentStreakDays)} أيام متتالية"
            metrics.activeDaysLast7 >= 3 ->
                "متكرر يومياً • ${toArabicDigits(metrics.activeDaysLast7)} أيام هذا الأسبوع"
            metrics.activeDaysLast14 >= 3 ->
                "من عاداتك المتكررة • ${toArabicDigits(metrics.activeDaysLast14)} أيام"
            rec != null && rec.timeBucketShare(hourOfDay) >= 0.55 && rec.totalUses >= 4 ->
                "معتاد ${FeatureUsageRecord.periodLabelAr(FeatureUsageRecord.bucketForHour(hourOfDay))}"
            else -> "الأكثر استخداماً لك"
        }
    }

    /**
     * Ranks enabled Home sheet blocks cleanly:
     * - If smartEnabled == false OR user is in Edit Mode, returns exact manual order.
     * - Pinned blocks remain locked at the top in their exact manual order.
     * - Unpinned blocks are ranked by daily-history usage affinity + elderly-friendly
     *   established-habit stability bonus + gentle manual-order anchor to prevent jitter.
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
                smartPromotionReasons = emptyMap(),
                isSmartActive = smartEnabled
            )
        }

        val pinned = sheetBlocks.filter { it.pinned }
        val unpinned = sheetBlocks.filterNot { it.pinned }
        if (unpinned.size <= 1) {
            return SmartRankedBlocksResult(
                orderedBlocks = pinned + unpinned,
                smartPromotedIds = emptySet(),
                smartPromotionReasons = emptyMap(),
                isSmartActive = true
            )
        }

        val manualIndexMap = unpinned.mapIndexed { idx, b -> b.id to idx }.toMap()
        val maxManualIdx = (unpinned.size - 1).coerceAtLeast(1)

        data class ScoredBlock(
            val block: HomeBlockConfig,
            val manualIndex: Int,
            val usageAffinity: Double,
            val stabilityBonus: Double,
            val finalScore: Double
        )

        val scored = unpinned.mapIndexed { idx, block ->
            val usage = blockAffinityScore(block.id, profile, nowEpochDay, hourOfDay)
            val metrics = primaryBlockMetrics(block.id, profile, nowEpochDay)
            // Elderly spatial-memory protection: established multi-day habits stay stably anchored
            val stabilityBonus = if (metrics.isEstablishedHabit) 1.25 else 0.0
            // Gentle anchor (0.0 .. 1.45): keeps manual order calm until a clear usage habit emerges
            val manualAnchor = ((maxManualIdx - idx).toDouble() / maxManualIdx.toDouble()) * 1.45
            ScoredBlock(
                block = block,
                manualIndex = idx,
                usageAffinity = usage,
                stabilityBonus = stabilityBonus,
                finalScore = usage + stabilityBonus + manualAnchor
            )
        }

        val sortedUnpinned = scored
            .sortedWith(compareByDescending<ScoredBlock> { it.finalScore }.thenBy { it.manualIndex })
            .map { it.block }

        // Track blocks that genuinely rose above their original manual position thanks to user habits
        val promoted = mutableSetOf<String>()
        val reasons = mutableMapOf<String, String>()
        sortedUnpinned.forEachIndexed { newIdx, block ->
            val oldIdx = manualIndexMap[block.id] ?: newIdx
            val usage = blockAffinityScore(block.id, profile, nowEpochDay, hourOfDay)
            if (newIdx < oldIdx && usage >= 1.8) {
                promoted.add(block.id)
                reasons[block.id] = buildPromotionReasonAr(block.id, profile, nowEpochDay, hourOfDay)
            }
        }
        // Also highlight the #1 unpinned block if it has strong usage (>= 3.0) or established daily habit
        sortedUnpinned.firstOrNull()?.let { top ->
            val topUsage = blockAffinityScore(top.id, profile, nowEpochDay, hourOfDay)
            val topMetrics = primaryBlockMetrics(top.id, profile, nowEpochDay)
            if (topUsage >= 3.0 || (topMetrics.isEstablishedHabit && topUsage >= 2.0)) {
                promoted.add(top.id)
                reasons.putIfAbsent(top.id, buildPromotionReasonAr(top.id, profile, nowEpochDay, hourOfDay))
            }
        }

        return SmartRankedBlocksResult(
            orderedBlocks = pinned + sortedUnpinned,
            smartPromotedIds = promoted,
            smartPromotionReasons = reasons,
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
            val stability = if (key != null && analyzeFeatureHabit(key.id, profile, nowEpochDay).isEstablishedHabit) {
                1.0
            } else {
                0.0
            }
            val anchor = ((maxIdx - idx).toDouble() / maxIdx.toDouble()) * 1.25
            Triple(item, idx, usage + stability + anchor)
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
                if (score <= 0.0) return@mapNotNull null
                val metrics = analyzeFeatureHabit(key.id, profile, nowEpochDay)
                val habitTag = when {
                    metrics.currentStreakDays >= 3 -> "عادة يومية"
                    metrics.activeDaysLast7 >= 3 -> "متكرر هذا الأسبوع"
                    metrics.activeDaysLast14 >= 2 -> "متكرر مؤخراً"
                    else -> "نشاط حديث"
                }
                TopHabitSummary(
                    featureKey = key,
                    usesCount = rec.totalUses,
                    score = score,
                    activeDaysLast14 = metrics.activeDaysLast14,
                    currentStreakDays = metrics.currentStreakDays,
                    consistencyPercent = (metrics.dailyConsistencyRate * 100.0).roundToInt().coerceIn(0, 100),
                    dominantPeriodAr = metrics.dominantPeriodAr,
                    habitTagAr = habitTag
                )
            }
            .sortedByDescending { it.score }
            .take(limit)
    }

    /**
     * Finds at most ONE high-value hidden Home block that matches a feature the user
     * opens frequently — prioritizing genuine multi-day daily routines so elderly or
     * casual users can pin it to Home with a single tap.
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

        data class Candidate(
            val featureKey: HomeFeatureKey,
            val blockId: String,
            val metrics: DailyHabitMetrics,
            val score: Double
        )

        val best = candidates
            .filter { (_, blockId) ->
                blockId !in enabledIds && blockId !in profile.dismissedSuggestionIds
            }
            .mapNotNull { (featureKey, blockId) ->
                val rec = profile.records[featureKey.id] ?: return@mapNotNull null
                val metrics = analyzeFeatureHabit(featureKey.id, profile, nowEpochDay)
                val qualifiesMultiDay = metrics.activeDaysLast14 >= 2 && rec.totalUses >= MIN_USES_FOR_MULTI_DAY_SUGGESTION
                val qualifiesSingleDay = rec.totalUses >= MIN_USES_FOR_SINGLE_DAY_SUGGESTION
                if (!qualifiesMultiDay && !qualifiesSingleDay) return@mapNotNull null
                val score = featureScore(featureKey.id, profile, nowEpochDay, hourOfDay) +
                    if (metrics.isEstablishedHabit) 1.5 else 0.0
                Candidate(featureKey, blockId, metrics, score)
            }
            .maxByOrNull { it.score }
            ?: return null

        val meta = RaqeemBlockCatalog.findBuiltIn(best.blockId) ?: return null
        val reason = when {
            best.metrics.currentStreakDays >= 3 ->
                "تستخدم «${best.featureKey.titleAr}» يومياً منذ ${toArabicDigits(best.metrics.currentStreakDays)} أيام — أضفها هنا بلمسة واحدة لتصل إليها فوراً."
            best.metrics.activeDaysLast14 >= 2 ->
                "لاحظ رقيم انتظامك على «${best.featureKey.titleAr}» (${toArabicDigits(best.metrics.activeDaysLast14)} أيام مؤخراً) — يمكنك إضافتها للرئيسية بلمسة واحدة."
            else ->
                "لاحظ رقيم أنك تستخدم «${best.featureKey.titleAr}» كثيراً — يمكنك إضافتها هنا بضغطة واحدة لسهولة الوصول."
        }
        return SmartHomeSuggestion(
            blockId = meta.id,
            blockTitleAr = meta.titleAr,
            reasonAr = reason,
            defaultSize = BlockSize.STANDARD
        )
    }

    /**
     * Returns true when Audio Studio is clearly a stronger recent daily habit than Daily Wird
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
        val audioMetrics = analyzeFeatureHabit(HomeFeatureKey.AUDIO_STUDIO.id, profile, nowEpochDay)
        val wirdBaseline =
            featureScore(HomeFeatureKey.QURAN.id, profile, nowEpochDay, hourOfDay) * 0.55 +
                featureScore(HomeFeatureKey.FARAIDI.id, profile, nowEpochDay, hourOfDay) * 0.55 +
                featureScore(HomeFeatureKey.ADHKAR.id, profile, nowEpochDay, hourOfDay) * 0.45
        val audioUses = profile.records[HomeFeatureKey.AUDIO_STUDIO.id]?.totalUses ?: 0
        val qualifies = audioUses >= 4 || (audioMetrics.activeDaysLast14 >= 3 && audioUses >= 3)
        return qualifies && audioScore > wirdBaseline + 2.5
    }
}
