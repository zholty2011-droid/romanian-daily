package com.aistudio.romaniandaily

import com.aistudio.romaniandaily.data.model.Word
import com.aistudio.romaniandaily.data.repository.CitizenshipData
import com.aistudio.romaniandaily.data.repository.DailyPlan
import com.aistudio.romaniandaily.data.repository.StudiedVocabulary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseContentTest {
    @Test
    fun dialogsHaveUniqueIdsAndFullLines() {
        val d = CitizenshipData.dialogs
        assertEquals(d.size, d.map { it.id }.toSet().size)
        assertEquals(d.size, CitizenshipData.dailyDialogs.size)
        d.forEach { s ->
            s.lines.forEach { l -> assertTrue(s.id, l.ro.isNotBlank() && l.ru.isNotBlank() && l.transcription.isNotBlank()) }
        }
    }

    @Test
    fun studiedVocabularyKnowsOnlyPastDays() {
        val words = listOf(
            Word("w1", "pâine", "хлеб", day = 1),
            Word("w2", "cafea", "кофе", day = 2)
        )
        val v = StudiedVocabulary.build(words, upToDay = 1)
        assertTrue(v.isKnownSentence("O pâine."))
        assertFalse(v.isKnownSentence("O cafea."))
        assertFalse(v.hasNoFutureWords("cafea"))
    }

    @Test
    fun dailyPlanSplitsListEvenlyAcrossDays() {
        val days = (1..50).toList()
        val phrases = (1..100).toList()
        val parts = days.map { DailyPlan.sliceForDay(phrases, days, it) }
        assertTrue(parts.all { it.size == 2 })
        assertEquals(phrases, parts.flatten())
        assertEquals(0, DailyPlan.dayPosition(days, 51))
        val words = listOf(Word("a", "a", "a", day = 2), Word("b", "b", "b", day = 1))
        assertEquals(listOf(1, 2), DailyPlan.courseDays(words))
        assertEquals("a", DailyPlan.wordsForDay(words, 2).single().id)
    }
}
