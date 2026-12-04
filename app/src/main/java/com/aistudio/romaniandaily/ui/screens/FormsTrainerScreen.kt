package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.AdjectiveForms
import com.aistudio.romaniandaily.data.model.GenderForms
import com.aistudio.romaniandaily.data.model.Word
import com.aistudio.romaniandaily.data.repository.AdjectiveFullForms
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import com.aistudio.romaniandaily.ui.components.AdjectiveFormsTable
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.SpeakerButton
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*

/** Какую форму спрашиваем: род, число, с артиклем или без. */
private data class FormSlot(val gender: Char, val plural: Boolean, val articled: Boolean) {
    fun pick(forms: AdjectiveForms): String {
        val g: GenderForms = when (gender) {
            'm' -> forms.m
            'f' -> forms.f
            else -> forms.n
        }
        return when {
            !plural && !articled -> g.sg
            !plural && articled -> g.sgDef
            plural && !articled -> g.pl
            else -> g.plDef
        }
    }

    val genderLabel: String
        get() = when (gender) {
            'm' -> "муж. род"
            'f' -> "жен. род"
            else -> "ср. род"
        }
    val numberLabel: String get() = if (plural) "мн. ч." else "ед. ч."
    val articleLabel: String get() = if (articled) "с артиклем" else "без артикля"
}

private val ALL_SLOTS: List<FormSlot> = buildList {
    for (g in listOf('m', 'f', 'n')) for (pl in listOf(false, true)) for (art in listOf(false, true)) {
        add(FormSlot(g, pl, art))
    }
}

/** Полные формы, только если слово в курсе действительно прилагательное. */
private fun adjectiveFormsOf(w: Word): AdjectiveForms? {
    if (RomanianWordForms.getForms(w.word)?.kind != "adj") return null
    return AdjectiveFullForms.get(w.word)
}

private data class FormQuestion(
    val word: Word,
    val forms: AdjectiveForms,
    val slot: FormSlot,
    val answer: String,
    val options: List<String>
)

/** 0 = все формы, 1 = только без артикля, 2 = только с артиклем */
private fun buildQuestions(words: List<Word>, mode: Int, count: Int): List<FormQuestion> {
    val slots = when (mode) {
        1 -> ALL_SLOTS.filter { !it.articled }
        2 -> ALL_SLOTS.filter { it.articled }
        else -> ALL_SLOTS
    }
    val candidates = words.flatMap { w ->
        val forms = adjectiveFormsOf(w) ?: return@flatMap emptyList<FormQuestion>()
        slots.mapNotNull { slot ->
            val answer = slot.pick(forms)
            if (answer.isEmpty()) return@mapNotNull null
            // Варианты — только настоящие формы этого же слова, без выдуманных
            val others = ALL_SLOTS.map { it.pick(forms) }
                .filter { it.isNotEmpty() && it != answer }
                .distinct()
                .shuffled()
                .take(3)
            if (others.isEmpty()) return@mapNotNull null
            FormQuestion(w, forms, slot, answer, (others + answer).shuffled())
        }
    }
    // Не больше одного вопроса на слово, пока слова не закончились
    val byWord = candidates.groupBy { it.word.id }.values.map { it.shuffled() }.shuffled()
    val result = mutableListOf<FormQuestion>()
    var round = 0
    while (result.size < count) {
        var added = false
        for (list in byWord) {
            if (round < list.size && result.size < count) {
                result.add(list[round]); added = true
            }
        }
        if (!added) break
        round++
    }
    return result
}

@Composable
fun FormsTrainerScreen(
    words: List<Word>,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adjectives = remember(words) { words.filter { adjectiveFormsOf(it) != null }.distinctBy { it.word } }
    if (adjectives.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("В словаре нет прилагательных с формами.", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Назад") }
            }
        }
        return
    }

    var mode by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(adjectives, mode, round) { buildQuestions(adjectives, mode, 12) }
    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var picked by remember(questions) { mutableStateOf<String?>(null) }
    var correctCount by remember(questions) { mutableIntStateOf(0) }
    val wrongWords = remember(questions) { mutableStateListOf<String>() }

    val scrollState = rememberScrollState()

    // Итог
    if (currentIndex >= questions.size) {
        val pct = if (questions.isNotEmpty()) 100 * correctCount / questions.size else 0
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Формы прилагательных", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = "$correctCount/${questions.size} • $pct%",
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp),
                color = if (pct >= 75) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            if (wrongWords.isNotEmpty()) {
                Text(
                    text = "Повторить: " + wrongWords.distinct().joinToString(", "),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            } else {
                Text("Без ошибок!", style = MaterialTheme.typography.bodyLarge, color = AppPalette.success)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { round++ },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("forms_again_button"),
                shape = CircleShape
            ) { Text("Ещё раунд", fontWeight = FontWeight.Bold) }
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) { Text("К практике", fontWeight = FontWeight.Bold) }
        }
        return
    }

    val q = questions[currentIndex]
    val forms = q.forms

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TopBackButton(onBack = onBack)

        ModeSwitch(
            options = listOf("Все", "Без артикля", "С артиклем"),
            selected = mode,
            onSelect = { if (it != mode) mode = it }
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "Вопрос ${currentIndex + 1}/${questions.size}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Верно: $correctCount",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        ProgressBar(progress = (currentIndex + 1).toFloat() / questions.size)

        // Карточка вопроса
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = q.word.word,
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp, fontFamily = FontFamily.Serif),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SpeakerButton(onClick = { onSpeak(q.word.word) })
                }
                Text(
                    text = q.word.translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tag(q.slot.genderLabel)
                    Tag(q.slot.numberLabel)
                    Tag(q.slot.articleLabel)
                }
            }
        }

        // Варианты
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            q.options.forEach { opt ->
                val isRight = opt == q.answer
                val isPicked = opt == picked
                val (bg, fg) = when {
                    picked == null -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.onSurface
                    isRight -> AppPalette.successContainer to AppPalette.success
                    isPicked -> AppPalette.dangerContainer to AppPalette.danger
                    else -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = picked == null) {
                            picked = opt
                            if (opt == q.answer) correctCount++ else wrongWords.add(q.word.word)
                            onSpeak(q.answer)
                        },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = fg,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                }
            }
        }

        if (picked != null) {
            AdjectiveFormsTable(forms = forms, onSpeak = onSpeak)
            Button(
                onClick = {
                    currentIndex++
                    picked = null
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("forms_next_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) {
                Text("Далее", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun Tag(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun ModeSwitch(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { i, text ->
            val isSel = i == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (isSel) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
