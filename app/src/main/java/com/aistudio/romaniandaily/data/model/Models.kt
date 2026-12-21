package com.aistudio.romaniandaily.data.model

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val title: String,
    val flag: String,
    val shortName: String,
    val appTitle: String,
    val greeting: String,
    val targetLabel: String,
    val localeLanguage: String,
    val localeCountry: String,
    val dbId: Int
) {
    ROMANIAN("ro", "Румынский", "🇷🇴", "RO", "Romanian Daily", "Bună ziua!", "Румынский", "ro", "RO", 1),
    ENGLISH("en", "Английский", "🇬🇧", "EN", "English Daily", "Hello!", "Английский", "en", "US", 2),
    GERMAN("de", "Немецкий", "🇩🇪", "DE", "Deutsch Daily", "Guten Tag!", "Немецкий", "de", "DE", 3);

    val javaLocale: Locale
        get() = Locale(localeLanguage, localeCountry)

    val flagEmoji: String
        get() = flag

    val displayNameRu: String
        get() = title

    val nativeName: String
        get() = when (this) {
            ROMANIAN -> "Română"
            ENGLISH -> "English"
            GERMAN -> "Deutsch"
        }

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: ROMANIAN
        }
    }
}

data class Example(
    val ro: String,
    val ru: String,
    val transcription: String = ""
)

data class WordForms(
    val singular: String,
    val plural: String,
    val definiteSg: String,
    val definitePl: String = "",
    val genderRu: String = "",
    val sgLabel: String = "Ед. ч.",
    val plLabel: String = "Мн. ч.",
    val defLabel: String = "Опр. арт.",
    val headerRu: String = "ЧИСЛО И РОД",
    val kind: String = "noun"
)

data class Word(
    val id: String,
    val word: String,
    val translation: String,
    val transcription: String = "",
    val day: Int = 1,
    val examples: List<Example> = emptyList(),
    val forms: WordForms? = null
)

data class Phrase(
    val id: String,
    val place: String, // "home", "out", or "custom"
    val ro: String,
    val ru: String
)

data class GrammarRule(
    val day: Int,
    val title: String,
    val notes: List<String>
)

data class GrammarQuestion(
    val id: String,
    val tag: String,
    val q: String,
    val opts: List<String>,
    val a: Int, // index of correct answer
    val why: String
)

data class SrsEntry(
    val box: Int = 0,
    val dueDate: String = "" // YYYY-MM-DD
)

data class QuizItem(
    val word: Word,
    val options: List<Word> = emptyList(),
    var pickedId: String? = null,
    var isCorrect: Boolean? = null
)

data class WriteItem(
    val word: Word,
    var userAnswer: String = "",
    var isChecked: Boolean? = null,
    var hintLevel: Int = 0,
    var bankLetters: List<String> = emptyList()
)

data class ExampleItem(
    val word: Word,
    val example: Example,
    var userChoice: String? = null
)

data class DailyLessonStage(
    val step: Int,
    val shortTitle: String,
    val fullTitle: String,
    val icon: String
)

/** Этапов в ежедневном уроке. */
const val TOTAL_DAILY_STEPS = 12

/** Сколько этапов можно пропустить, чтобы день всё равно засчитался. */
const val MAX_SKIPPED_DAILY_STEPS = 5

val DAILY_LESSON_STAGES = listOf(
    DailyLessonStage(1, "Слова", "Новые слова", "📖"),
    DailyLessonStage(2, "Карточки", "3D Карточки", "🗂️"),
    DailyLessonStage(3, "Тест", "Заучивание (Тест)", "🧠"),
    DailyLessonStage(4, "Подбор", "Подбор пар", "⏱️"),
    DailyLessonStage(5, "Письмо", "Правописание", "✍️"),
    DailyLessonStage(6, "Грамматика", "Грамматика дня", "📐"),
    DailyLessonStage(7, "Глагол", "Глагол дня", "⚡"),
    DailyLessonStage(8, "Слух", "Аудирование", "🎧"),
    DailyLessonStage(9, "Речь", "Произношение", "🎤"),
    DailyLessonStage(10, "Фразы", "Конструктор фраз", "🧩"),
    DailyLessonStage(11, "Диалог", "Живой диалог", "💬"),
    DailyLessonStage(12, "Примеры", "Предложения", "📝"),
    DailyLessonStage(13, "Спринт", "Блиц-спринт", "🚀")
)

/** Одна строка таблицы прилагательного: ед. и мн. число, без артикля и с определённым артиклем. */
data class GenderForms(
    val sg: String,
    val sgDef: String,
    val pl: String,
    val plDef: String
)

/**
 * Полные формы существительного: род, формы без артикля,
 * с неопределённым (un / o, niște) и определённым артиклем,
 * а также родительный/дательный падеж. Пустая строка — формы нет.
 */
data class NounFullForms(
    val genderRu: String,
    val bareSg: String,
    val barePl: String,
    val indefSg: String,
    val indefPl: String,
    val defSg: String,
    val defPl: String,
    val genIndefSg: String,
    val genIndefPl: String,
    val genDefSg: String,
    val genDefPl: String
)

/** Полные формы прилагательного: мужской, женский и средний род. */
data class AdjectiveForms(
    val m: GenderForms,
    val f: GenderForms,
    val n: GenderForms
)
