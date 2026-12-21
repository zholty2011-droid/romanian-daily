package com.aistudio.romaniandaily.data.repository

enum class LiveVerdict { GOOD, CLOSE, WRONG, CYRILLIC, EMPTY }

data class LiveCheck(
    val verdict: LiveVerdict,
    val messageRu: String,
    /** Правильное написание, если ответ верный, но с опечаткой или без диакритики. */
    val spelling: String? = null
)

/**
 * Проверка ответа, написанного своими словами, без интернета: сравнение с образцами
 * и поиск ключевых слов. Диакритика и мелкие опечатки не мешают. Грамматику целиком
 * проверка не оценивает — для этого ученику показываются образцы.
 */
object LiveAnswerChecker {
    private const val SIMILAR = 0.8
    private const val PARTLY = 0.45
    private val negations = setOf("nu", "n", "nici", "nimic", "nicio", "niciun", "fara")

    /** Из вариантов распознанной речи — первый верный, иначе самый вероятный. */
    fun pickSpoken(turn: LiveTurn, variants: List<String>): String =
        variants.firstOrNull { check(turn, it).verdict == LiveVerdict.GOOD } ?: variants.firstOrNull().orEmpty()

    fun normalize(text: String): String = text.lowercase()
        .replace(Regex("(?<=\\d)[.,](?=\\d{3}(?!\\d))"), "") // 1.000 → 1000
        .map { c ->
            when (c) {
                'ă', 'â' -> 'a'
                'î' -> 'i'
                'ș', 'ş' -> 's'
                'ț', 'ţ' -> 't'
                else -> if (c.isLetterOrDigit()) c else ' '
            }
        }
        .joinToString("").trim().replace(Regex("\\s+"), " ")

    fun check(turn: LiveTurn, answer: String): LiveCheck {
        if (answer.isBlank()) return LiveCheck(LiveVerdict.EMPTY, "Напишите ответ.")
        if (answer.any { it in '\u0400'..'\u04FF' }) {
            return LiveCheck(LiveVerdict.CYRILLIC, "Напишите по-румынски, латинскими буквами. Можно без ă, ș, ț.")
        }
        val norm = normalize(answer)
        val tokens = norm.split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return LiveCheck(LiveVerdict.EMPTY, "Напишите ответ.")

        val negative = isNegative(tokens)
        val scored = turn.replies.map { it to similarity(tokens, normalize(it.ro).split(' ')) }
        val sameSense = scored.filter { isNegative(normalize(it.first.ro).split(' ')) == negative }
        val best = sameSense.maxByOrNull { it.second }
        val missing = turn.must.filter { group -> group.none { matches(it, norm, tokens) } }
        if (best != null && (best.second > 0.95 || best.second >= SIMILAR && missing.isEmpty())) {
            val exact = best.first.ro
            return LiveCheck(
                LiveVerdict.GOOD, "Отлично, вас поймут!",
                spelling = exact.takeIf { best.second > 0.95 && plain(it) != plain(answer) }
            )
        }

        if (turn.must.isNotEmpty() && missing.isEmpty()) {
            return if (sameSense.isEmpty()) {
                LiveCheck(LiveVerdict.CLOSE, "Нужные слова есть, но смысл другой: проверьте, нужно ли здесь отрицание «nu».")
            } else {
                LiveCheck(LiveVerdict.GOOD, "Хорошо, смысл понятен! Сравните с образцами ниже.")
            }
        }

        val top = scored.maxOf { it.second }
        if (missing.size < turn.must.size || top >= PARTLY) {
            val words = missing.mapNotNull { exampleWord(turn, it) }.distinct()
            val tail = if (words.isEmpty()) "Проверьте слова и попробуйте ещё раз." else "Не хватает, например: ${words.joinToString(", ") { "«$it»" }}."
            return LiveCheck(LiveVerdict.CLOSE, "Почти! $tail")
        }
        return LiveCheck(LiveVerdict.WRONG, "Пока не похоже на ответ к этому заданию. Перечитайте задание или откройте подсказку.")
    }

    private fun plain(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    private fun isNegative(tokens: List<String>) = tokens.any { it in negations }

    /** Слово из образцов, которое закрывает недостающую группу. */
    private fun exampleWord(turn: LiveTurn, group: List<String>): String? {
        for (reply in turn.replies) {
            for (w in reply.ro.split(' ')) {
                val n = normalize(w)
                if (n.isNotEmpty() && group.any { matches(it, n, n.split(' ')) }) return w.trim { !it.isLetterOrDigit() }.lowercase()
            }
        }
        return group.firstOrNull()?.trimEnd('*')
    }

    private fun matches(stem: String, norm: String, tokens: List<String>): Boolean {
        val s = normalize(stem)
        return when {
            ' ' in s -> " $norm ".contains(" $s ")
            s.length <= 3 -> if (stem.endsWith('*')) tokens.any { it.startsWith(s) } else s in tokens
            else -> tokens.any { it.startsWith(s) || (s.length >= 5 && it.length >= s.length - 1 && distance(it.take(s.length), s) <= 1) }
        }
    }

    /** Доля совпавших слов (F1) с допуском одной опечатки в словах от 4 букв. */
    private fun similarity(a: List<String>, b: List<String>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val rest = b.toMutableList()
        var hits = 0
        for (t in a) {
            val i = rest.indexOf(t).takeIf { it >= 0 }
                ?: rest.indexOfFirst { it.length >= 4 && t.length >= 4 && distance(it, t) <= 1 }
            if (i >= 0) {
                rest.removeAt(i)
                hits++
            }
        }
        return 2.0 * hits / (a.size + b.size)
    }

    private fun distance(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1)
            cur[0] = i
            for (j in 1..b.length) {
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
            }
            prev = cur
        }
        return prev[b.length]
    }
}

/** Русская транскрипция румынского текста по правилам чтения. */
object RomanianTranscriber {
    private val vowels = "aăâîeiou"
    private val exceptions = mapOf(
        "online" to "онлайн", "weekend" to "уикенд", "locker" to "локер", "mail" to "мейл",
        // инфинитивы: конечное -i произносится полностью
        "dori" to "дори", "plăti" to "плэти", "vorbi" to "ворби", "citi" to "чити", "găsi" to "гэси",
        "opri" to "опри", "primi" to "прими", "ieri" to "йерь", "vreți" to "врець", "scări" to "скэрь"
    )

    fun transcribe(text: String): String =
        Regex("[\\p{L}]+|[^\\p{L}]+").findAll(text).joinToString("") { m ->
            if (m.value[0].isLetter()) word(m.value) else m.value
        }

    private fun word(src: String): String {
        if (src.length > 1 && src.all { it.isUpperCase() }) return src // SMS, PIN, POS
        val w = src.lowercase()
        exceptions[w]?.let { return if (src[0].isUpperCase()) it.replaceFirstChar { c -> c.uppercase() } else it }
        val out = StringBuilder()
        var i = 0
        while (i < w.length) {
            val c = w[i]
            val n = w.getOrNull(i + 1)
            val n2 = w.getOrNull(i + 2)
            val last = i == w.lastIndex
            when {
                (c == 'c' || c == 'g') && n == 'h' && (n2 == 'e' || n2 == 'i') -> {
                    out.append(if (c == 'c') 'к' else 'г'); i += 2; continue
                }
                (c == 'c' || c == 'g') && (n == 'e' || n == 'i') -> {
                    out.append(if (c == 'c') "ч" else "дж")
                    // ci/gi и ce/ge перед гласной только смягчают согласную
                    if ((n == 'i' && n2 != null && n2 in "aăou") || (n == 'e' && n2 == 'a')) { i += 2; continue }
                }
                c == 'l' && (n == 'ț' || n == 'ţ') -> out.append("ль")
                c == 'i' && n == 'e' && i > 0 && w[i - 1] in vowels -> Unit // trebuie → требуе
                c == 'e' && n == 'a' -> { out.append("я"); i += 2; continue }
                c == 'i' && n == 'a' && i > 0 -> { out.append(if (n2 == null || w[i - 1] !in vowels) "ия" else "я"); i += 2; continue }
                c == 'i' && n == 'a' -> { out.append("я"); i += 2; continue }
                c == 'i' && n == 'u' && i > 0 && w[i - 1] in vowels -> { out.append("ю"); i += 2; continue }
                c == 'i' && i > 0 && w[i - 1] in vowels -> out.append("й")
                c == 'i' && last && w.length > 2 && w.dropLast(1).any { it in vowels } && !(w[i - 1] in "lr" && w[i - 2] !in vowels) -> out.append("ь")
                else -> out.append(
                    when (c) {
                        'a' -> "а"; 'ă' -> "э"; 'â', 'î' -> "ы"; 'b' -> "б"; 'c' -> "к"; 'd' -> "д"; 'e' -> "е"
                        'f' -> "ф"; 'g' -> "г"; 'h' -> "х"; 'i' -> "и"; 'j' -> "ж"; 'k' -> "к"; 'l' -> "л"; 'm' -> "м"
                        'n' -> "н"; 'o' -> "о"; 'p' -> "п"; 'q' -> "к"; 'r' -> "р"; 's' -> "с"; 'ș', 'ş' -> "ш"
                        't' -> "т"; 'ț', 'ţ' -> "ц"; 'u' -> "у"; 'v' -> "в"; 'w' -> "в"; 'x' -> "кс"; 'y' -> "и"; 'z' -> "з"
                        else -> c.toString()
                    }
                )
            }
            i++
        }
        val r = out.toString()
        return if (src[0].isUpperCase()) r.replaceFirstChar { it.uppercase() } else r
    }
}
