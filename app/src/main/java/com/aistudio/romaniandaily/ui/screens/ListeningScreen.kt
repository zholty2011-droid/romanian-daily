package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.Word
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.components.WordFormsInlineBar
import com.aistudio.romaniandaily.ui.theme.*

data class ListeningQuizItem(
    val word: Word,
    val options: List<Word>
)

@Composable
fun ListeningScreen(
    wordsPool: List<Word>,
    onSpeak: (String) -> Unit,
    onAnswer: (wordId: String, isCorrect: Boolean) -> Unit,
    onBack: () -> Unit,
    onFinish: (() -> Unit)? = null,
    onSkipStep: (() -> Unit)? = null,
    stepTitle: String? = null,
    finishButtonText: String = "Вернуться в меню",
    maxQuestions: Int = 18,
    prioritizeFirst: Boolean = false,
    distractorPool: List<Word> = emptyList(),
    modifier: Modifier = Modifier
) {
    val items = remember(wordsPool, maxQuestions, prioritizeFirst, distractorPool) {
        val base = wordsPool.distinctBy { it.id }
        val questions = if (base.isEmpty()) {
            emptyList()
        } else if (base.size >= maxQuestions) {
            if (prioritizeFirst) base.take(maxQuestions).shuffled()
            else base.shuffled().take(maxQuestions)
        } else {
            val repeated = mutableListOf<Word>()
            while (repeated.size < maxQuestions) {
                val batch = base.shuffled()
                for (w in batch) {
                    if (repeated.size >= maxQuestions) break
                    if (repeated.lastOrNull()?.id != w.id || base.size == 1) {
                        repeated.add(w)
                    }
                }
            }
            repeated
        }
        val optionSource = if (base.size >= 4) base else (base + distractorPool).distinctBy { it.id }
        questions.map { target ->
            val wrong = optionSource.filter { it.id != target.id }.shuffled().take(3)
            val allOptions = (wrong + target).shuffled()
            ListeningQuizItem(word = target, options = allOptions)
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var correctScore by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()

    // Reset per-question state and auto speak when question changes
    LaunchedEffect(currentIndex) {
        selectedOptionIndex = null
        isAnswered = false
        if (currentIndex < items.size) {
            onSpeak(items[currentIndex].word.word)
        }
    }

    if (items.isEmpty() || currentIndex >= items.size) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Аудирование завершено!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Правильно на слух: $correctScore из ${items.size}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = {
                    if (onFinish != null) onFinish() else onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = CircleShape
            ) {
                Text(finishButtonText, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val item = items[currentIndex]
    val correctIndex = item.options.indexOfFirst { it.id == item.word.id }
    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TopBackButton(onBack = onBack, title = stepTitle ?: "", onSkip = onSkipStep)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Аудирование: Слушай и выбирай",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${currentIndex + 1}/${items.size}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ProgressBar(progress = (currentIndex + 1).toFloat() / items.size.toFloat())
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Listening Audio Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "СЛУШАЙТЕ И ВЫБЕРИТЕ ПЕРЕВОД",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Large Audio Play Button
                    IconButton(
                        onClick = { onSpeak(item.word.word) },
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Воспроизвести румынское слово",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Нажмите, чтобы повторить звук",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isAnswered) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = item.word.word,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (item.word.transcription.isNotEmpty()) {
                            Text(
                                text = "[${item.word.transcription}]",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        val isRomanian = !item.word.id.startsWith("en-") && !item.word.id.startsWith("de-")
                        val wordForms = (item.word.forms ?: if (isRomanian) RomanianWordForms.getForms(item.word.word) else null)
                            ?.takeIf { it.kind != "verb" }
                        if (wordForms != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            WordFormsInlineBar(
                                forms = wordForms,
                                onSpeak = onSpeak
                            )
                        }
                    }
                }
            }

            // Options List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item.options.forEachIndexed { idx, opt ->
                    val isSelected = selectedOptionIndex == idx
                    val isTarget = idx == correctIndex

                    val (bgColor, textColor) = when {
                        !isAnswered -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.onSurface
                        isTarget -> AppPalette.successContainer to AppPalette.success
                        isSelected -> AppPalette.dangerContainer to AppPalette.danger
                        else -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isAnswered) {
                                selectedOptionIndex = idx
                                isAnswered = true
                                val correct = idx == correctIndex
                                if (correct) correctScore++
                                onAnswer(item.word.id, correct)
                                onSpeak(item.word.word)
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = opt.translation,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                            if (isAnswered && isTarget) {
                                Text(
                                    text = "✓",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppPalette.success
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Fixed Bottom Action Button (always visible)
        if (isAnswered) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    currentIndex++
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (currentIndex == items.size - 1) "Посмотреть результат" else "Дальше →",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
