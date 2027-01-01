package com.example.data.seed

import com.example.domain.DuaCategory
import com.example.domain.DuaItem
import java.util.Calendar

/**
 * Unified offline catalog of complete authentic Duas, Ziyarat, Taqibat, and Monthly Worship Acts.
 * Modularized across dedicated seed providers to keep full texts crisp, searchable, and maintainable.
 */
object DuasCatalog {

    val allDuas: List<DuaItem> by lazy {
        buildList {
            addAll(DuasDailyAndTaqibatSeed.dailyDuas)
            addAll(DuasFamousPart1Seed.items)
            addAll(ZiyaratFullSeed.items)
            addAll(DuasFamousPart2Seed.items)
            addAll(DuasEnrichedLibrarySeed.items)
            addAll(DuasDailyAndTaqibatSeed.taqibatDuas)
            addAll(DuasDailyAndTaqibatSeed.monthlyActs)
        }
    }

    fun duaForDayOfWeek(dayOfWeek: Int): DuaItem =
        DuasDailyAndTaqibatSeed.dailyDuas.firstOrNull { it.dayOfWeek == dayOfWeek }
            ?: DuasDailyAndTaqibatSeed.dailyDuas.first()

    fun duaForToday(calendar: Calendar): DuaItem =
        duaForDayOfWeek(calendar.get(Calendar.DAY_OF_WEEK))

    fun duaById(id: String): DuaItem? = allDuas.firstOrNull { it.id == id }

    private val arabicDiacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    private fun normalizeArabic(text: String): String =
        arabicDiacriticsRegex.replace(text, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .lowercase()
            .trim()

    fun searchDuas(
        query: String,
        categoryId: String = "all",
        onlyFavorites: Boolean = false,
        favoriteIds: Set<String> = emptySet()
    ): List<DuaItem> {
        val normQuery = normalizeArabic(query)
        val targetCategory = if (categoryId == "all" || categoryId.isBlank()) null else DuaCategory.fromId(categoryId)
        return allDuas.filter { dua ->
            if (onlyFavorites && dua.id !in favoriteIds) return@filter false
            if (targetCategory != null && dua.category != targetCategory) return@filter false
            if (normQuery.isEmpty()) return@filter true
            normalizeArabic(dua.titleAr).contains(normQuery) ||
                normalizeArabic(dua.subtitleAr).contains(normQuery) ||
                normalizeArabic(dua.sourceAr).contains(normQuery) ||
                normalizeArabic(dua.contentAr).contains(normQuery)
        }
    }
}
