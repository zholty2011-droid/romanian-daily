package com.aistudio.romaniandaily.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.VerbConjugation
import com.aistudio.romaniandaily.data.model.VerbTense
import com.aistudio.romaniandaily.data.repository.VerbsData
import com.aistudio.romaniandaily.ui.theme.*

/** Одно задание: написать форму глагола для лица [person] (0..5) во времени [tense]. */
data class VerbWriteTask(
    val verb: VerbConjugation,
    val tense: VerbTense,
    val person: Int
) {
    /** Форма из таблицы, как она записана в данных (может быть «este / e»). */
    val form: String
        get() = when (tense) {
            VerbTense.PRESENT -> verb.present
            VerbTense.PERFECT_COMPUS -> verb.perfectCompus
            VerbTense.VIITOR -> verb.viitor
        }.getOrElse(person) { "" }

    /** Допустимые ответы: каждый вариант через «/», с местоимением или без. */
    fun accepted(pronoun: String): List<String> {
        val variants = form.split("/").map { normalizeVerbAnswer(it) }.filter { it.isNotEmpty() }
        val pronVariants = pronoun.split("/").map { normalizeVerbAnswer(it) }.filter { it.isNotEmpty() }
        return (variants + variants.flatMap { v -> pronVariants.map { "$it $v" } }).distinct()
    }
}

fun normalizeVerbAnswer(text: String): String =
    text.trim().replace("\\s+".toRegex(), " ").lowercase()

/** Все 6 лиц одного глагола в одном времени, в случайном порядке. */
fun verbTasksForTense(verb: VerbConjugation, tense: VerbTense): List<VerbWriteTask> =
    (0..5).map { VerbWriteTask(verb, tense, it) }
        .filter { it.form.isNotBlank() }
        .shuffled()

/**
 * Письменная тренировка спряжения: показывается лицо и время, ответ набирается
 * буквами (как на этапе «Письмо») или с клавиатуры, затем «Проверить».
 */
@Composable
fun VerbWriteDrill(
    tasks: List<VerbWriteTask>,
    pronouns: List<String>,
    onSpeak: (String) -> Unit,
    onFinished: (correct: Int, total: Int) -> Unit = { _, _ -> },
    onRestart: (() -> Unit)? = null,
    showVerbName: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (tasks.isEmpty()) return

    var index by remember(tasks) { mutableIntStateOf(0) }
    var userText by remember(tasks) { mutableStateOf("") }
    var checked by remember(tasks) { mutableStateOf(false) }
    var success by remember(tasks) { mutableStateOf(false) }
    var hint by remember(tasks) { mutableIntStateOf(0) }
    var correctCount by remember(tasks) { mutableIntStateOf(0) }
    val mistakes = remember(tasks) { mutableStateListOf<String>() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (index >= tasks.size) {
            // Итог
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (mistakes.isEmpty()) AppPalette.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Написано верно: $correctCount из ${tasks.size}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (mistakes.isEmpty()) AppPalette.success else MaterialTheme.colorScheme.onSurface
                    )
                    if (mistakes.isNotEmpty()) {
                        Text(
                            text = "Повторить: " + mistakes.joinToString(", "),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (onRestart != null) {
                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = CircleShape
                ) { Text("Ещё раз", fontWeight = FontWeight.Bold) }
            }
            return@Column
        }

        val task = tasks[index]
        val pronoun = pronouns.getOrElse(task.person) { "" }
        val pronounRu = VerbsData.pronounsRu.getOrElse(task.person) { "" }
        val target = task.form.split("/").first().trim()
        val accepted = remember(task, pronoun) { task.accepted(pronoun) }

        val bankLetters = remember(task) {
            val chars = target.filter { it.isLetter() }.map { it.toString() }.toMutableList()
            chars.addAll(listOf("a", "e", "i", "o", "u", "r", "s", "t", "ă", "î").shuffled().take(4))
            chars.shuffled()
        }

        // Задание
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${index + 1}/${tasks.size} • ${task.tense.titleRo} (${task.tense.titleRu.lowercase()})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (showVerbName) {
                    Text(
                        text = "${task.verb.infinitive} — ${task.verb.translation}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "$pronoun … ?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = pronounRu,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (hint > 0 && !checked) {
                    Text(
                        text = "Подсказка: " + target.take(hint.coerceAtMost(target.length)) + "…",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        LetterPad(
            currentText = userText,
            bankLetters = bankLetters,
            onLetterClick = { ch -> if (!checked) userText += ch },
            onSpaceClick = { if (!checked && userText.isNotEmpty() && !userText.endsWith(" ")) userText += " " },
            onBackspace = { if (!checked && userText.isNotEmpty()) userText = userText.dropLast(1) }
        )

        OutlinedTextField(
            value = userText,
            onValueChange = { if (!checked) userText = it },
            placeholder = { Text("Или введите с клавиатуры...") },
            modifier = Modifier.fillMaxWidth().testTag("verb_write_input"),
            singleLine = true,
            enabled = !checked
        )

        if (!checked && hint < 3) {
            Text(
                text = "Ещё подсказка",
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { hint++ }
                    .padding(8.dp)
            )
        }

        if (checked) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (success) AppPalette.successContainer else AppPalette.dangerContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (success) "Правильно! $pronoun ${task.form}"
                        else "Неверно. Правильно: $pronoun ${task.form}",
                        fontWeight = FontWeight.Bold,
                        color = if (success) AppPalette.success else AppPalette.danger,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    SpeakerButton(onClick = { onSpeak("$pronoun $target") })
                }
            }
        }

        if (!checked) {
            Button(
                onClick = {
                    success = normalizeVerbAnswer(userText) in accepted
                    checked = true
                    if (success) {
                        correctCount++
                        onSpeak("$pronoun $target")
                    } else {
                        mistakes.add("$pronoun ${task.form}")
                    }
                },
                enabled = userText.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("verb_write_check"),
                shape = CircleShape
            ) { Text("Проверить", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        } else {
            Button(
                onClick = {
                    index++
                    userText = ""
                    checked = false
                    success = false
                    hint = 0
                    if (index >= tasks.size) onFinished(correctCount, tasks.size)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("verb_write_next"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) {
                Text(
                    text = if (index == tasks.size - 1) "Завершить" else "Далее",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
