package com.aistudio.romaniandaily

import com.aistudio.romaniandaily.data.repository.NumbersData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NumbersDataTest {
    @Test
    fun listsHaveNoDuplicateCards() {
        with(NumbersData) {
            for (list in listOf(numbersList, timeList, pricesList, daysList)) {
                val dups = list.groupBy { it.digits }.filter { it.value.size > 1 }.keys
                assertTrue("повторы: $dups", dups.isEmpty())
            }
        }
    }

    @Test
    fun everyDayHasSixteenUniqueItems() {
        for (day in 1..50) {
            val items = NumbersData.getItemsForDay(day)
            assertEquals("день $day", 16, items.size)
            val keys = items.map { it.category + "_" + it.digits }
            assertEquals("день $day: повтор карточки", keys.size, keys.toSet().size)
        }
    }
}
