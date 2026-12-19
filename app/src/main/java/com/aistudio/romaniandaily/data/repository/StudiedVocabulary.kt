package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.Word

/**
 * Лексика, которую ученик уже прошёл к дню N: слова дней 1..N во всех формах
 * (pâine → pâinea, pâini, pâinile; bun → bună, bunii…; a fi → sunt, este…)
 * плюс служебные слова, без которых не построить ни одной фразы.
 *
 * Нужна, чтобы этапы урока не показывали предложения со словами из будущих дней.
 */
class StudiedVocabulary private constructor(
    private val known: Set<String>,
    private val firstDayOf: Map<String, Int>,
    val upToDay: Int
) {
    /** Все слова предложения уже пройдены или служебные. */
    fun isKnownSentence(text: String): Boolean =
        tokens(text).all { it in known || it.all(Char::isDigit) }

    /**
     * В тексте нет слов курса из будущих дней. Слова вне курса (cel, al…)
     * не мешают — так проверяем варианты ответов в грамматических вопросах.
     */
    fun hasNoFutureWords(text: String): Boolean =
        tokens(text).none { t -> t !in known && (firstDayOf[t] ?: 0) > upToDay }

    companion object {
        /** Служебные слова: артикли, местоимения, частые предлоги и союзы, формы a fi / a avea. */
        val coreWords: Set<String> = setOf(
            "un", "o", "niște", "unui", "unei", "unor",
            "eu", "tu", "el", "ea", "noi", "voi", "ei", "ele", "dumneavoastră", "dvs",
            "mă", "te", "se", "ne", "vă", "îl", "îi", "le", "îmi", "îți", "mi", "ți", "mie", "ție", "lui", "lor",
            "meu", "mea", "mei", "mele", "tău", "ta", "tăi", "tale", "său", "sa", "nostru", "noastră", "vostru", "voastră",
            "sunt", "ești", "este", "e", "suntem", "sunteți", "fi", "fost",
            "am", "ai", "are", "avem", "aveți", "au", "avea",
            "a", "al", "ale", "cel", "cea", "cei", "cele",
            "nu", "da", "și", "sau", "dar", "că", "să", "mai", "foarte", "prea",
            "în", "la", "pe", "cu", "de", "din", "pentru", "fără", "spre", "până",
            "acest", "această", "acești", "aceste", "asta", "ăsta", "acesta", "aceasta",
            "ce", "cine", "care", "unde", "când", "cum", "cât", "câtă", "câți", "câte"
        )

        private val tokenRegex = Regex("[^\\p{L}\\d]+")

        fun tokens(text: String): List<String> =
            text.lowercase()
                .replace(Regex("\\([^)]*\\)"), " ")
                .split(tokenRegex)
                .filter { it.isNotEmpty() }

        /** Все формы слова, которые считаем пройденными вместе с ним. */
        private fun formsOf(w: Word): List<String> {
            val out = mutableListOf(w.word)
            val wf = w.forms ?: RomanianWordForms.getForms(w.word)
            if (wf != null) {
                out += listOf(wf.singular, wf.plural, wf.definiteSg, wf.definitePl)
                RomanianWordForms.getNounTable(wf)?.let { t ->
                    out += listOf(t.genIndefSg, t.genIndefPl, t.genDefSg, t.genDefPl)
                }
                AdjectiveFullForms.get(wf.singular)?.let { a ->
                    listOf(a.m, a.f, a.n).forEach { g -> out += listOf(g.sg, g.sgDef, g.pl, g.plDef) }
                }
            }
            return out
        }

        fun build(allWords: List<Word>, upToDay: Int): StudiedVocabulary {
            val known = HashSet(coreWords)
            val firstDay = HashMap<String, Int>()
            for (w in allWords) {
                val toks = formsOf(w).flatMap { tokens(it) }
                for (t in toks) {
                    val prev = firstDay[t]
                    if (prev == null || w.day < prev) firstDay[t] = w.day
                }
                if (w.day <= upToDay) known += toks
            }
            return StudiedVocabulary(known, firstDay, upToDay)
        }
    }
}
