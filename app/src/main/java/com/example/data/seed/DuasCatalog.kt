package com.example.data.seed

import com.example.domain.DuaCategory
import com.example.domain.DuaItem
import java.util.Calendar

/**
 * Unified offline catalog of complete authentic Duas, Ziyarat, Taqibat, and Monthly Worship Acts.
 * Modularized across dedicated seed providers to keep full texts crisp, searchable, and maintainable.
 */
object DuasCatalog {

    val allDuas: List<DuaItem> = buildList {
        addAll(DuasDailyAndTaqibatSeed.dailyDuas)
        addAll(DuasFamousPart1Seed.items)
        addAll(ZiyaratFullSeed.items)
        addAll(DuasFamousPart2Seed.items)
        addAll(DuasDailyAndTaqibatSeed.taqibatDuas)
        addAll(DuasDailyAndTaqibatSeed.monthlyActs)
    }

    fun duaForToday(calendar: Calendar): DuaItem {
        val dow = calendar.get(Calendar.DAY_OF_WEEK)
        return allDuas.firstOrNull { it.category == DuaCategory.DAILY && it.dayOfWeek == dow }
            ?: allDuas.first()
    }

    fun duaById(id: String): DuaItem? = allDuas.firstOrNull { it.id == id }
}
