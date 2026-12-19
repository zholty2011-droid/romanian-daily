package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.Word

/** Что входит в конкретный день курса: слова, номер дня в курсе, доля общего списка. */
object DailyPlan {
    /** Номера дней курса по словам, по возрастанию. */
    fun courseDays(words: List<Word>): List<Int> =
        words.map { it.day }.distinct().sorted().ifEmpty { listOf(1) }

    /** Слова дня; если день пустой — первые 10 слов. */
    fun wordsForDay(words: List<Word>, day: Int): List<Word> =
        words.filter { it.day == day }.ifEmpty { words.take(10) }

    /** Позиция дня в курсе (0, 1, 2…). Для дня вне курса — по кругу. */
    fun dayPosition(allDays: List<Int>, currentDay: Int): Int {
        val totalDays = allDays.size.coerceAtLeast(1)
        val idx = allDays.indexOf(currentDay)
        return if (idx >= 0) idx else (currentDay - 1).coerceAtLeast(0) % totalDays
    }

    /** Делит список поровну между днями курса и возвращает часть для [currentDay]. */
    fun <T> sliceForDay(items: List<T>, allDays: List<Int>, currentDay: Int): List<T> {
        if (items.isEmpty()) return emptyList()
        val totalDays = allDays.size.coerceAtLeast(1)
        val dayPos = dayPosition(allDays, currentDay)
        val startIdx = (dayPos * items.size) / totalDays
        val endIdx = ((dayPos + 1) * items.size) / totalDays
        return if (endIdx > startIdx) items.subList(startIdx, endIdx) else listOf(items[dayPos % items.size])
    }
}
