package com.aistudio.romaniandaily

import com.aistudio.romaniandaily.data.model.CefrLevel
import com.aistudio.romaniandaily.data.model.NaturalLesson
import com.aistudio.romaniandaily.data.model.NaturalStep
import com.aistudio.romaniandaily.data.model.NaturalStepType
import com.aistudio.romaniandaily.data.repository.NaturalThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NaturalThemesTest {
    private val topics = listOf(
        "home", "food_drinks", "greetings_time", "clothes_colors", "city_shopping", "transport_travel",
        "daily_routine", "restaurant_social", "health_services", "housing_rent", "work_office",
        "hobbies_past", "experience_plans", "culture_traditions", "official_anc", "debate_b2"
    )

    private val lessons = topics.mapIndexed { i, topic ->
        NaturalLesson(
            lessonId = "L$i", title = "Тема $i", subtitleRu = "", level = CefrLevel.A0, topicId = topic,
            steps = (1..10).map { n ->
                NaturalStep("L${i}_$n", NaturalStepType.LISTEN_SCENE, "", romanianText = "Fraza $i $n", translationRu = "Фраза $i $n")
            }
        )
    }

    @Test
    fun everyTopicHasSixteenUniqueExamples() {
        val all = topics.flatMap { NaturalThemes.examplesFor(it) }
        topics.forEach { assertEquals(it, 16, NaturalThemes.examplesFor(it).size) }
        assertEquals("повторы фраз", all.size, all.map { it.ro }.toSet().size)
    }

    @Test
    fun eachThemeLastsThreeDays() {
        for (day in 0 until 48) {
            val t = NaturalThemes.forDay(lessons, day)!!
            assertEquals(day / 3 + 1, t.themeNumber)
            assertEquals(day % 3 + 1, t.part)
            assertTrue(t.lesson.steps.isNotEmpty())
        }
        assertEquals(1, NaturalThemes.forDay(lessons, 48)!!.themeNumber)
    }

    @Test
    fun quizStepsHaveOneCorrectOfFour() {
        for (day in 0 until 48) {
            val steps = NaturalThemes.forDay(lessons, day)!!.lesson.steps
            assertEquals(steps.size, steps.map { it.stepId }.toSet().size)
            steps.filter { it.type == NaturalStepType.RECOGNIZE_CONTEXT }.forEach { s ->
                assertEquals(s.stepId, 4, s.options.map { it.labelRu }.toSet().size)
                assertEquals(s.stepId, s.translationRu, s.options.single { it.isCorrect }.labelRu)
            }
        }
    }
}
