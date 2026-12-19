package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.repository.NumberItem
import com.aistudio.romaniandaily.data.repository.NumbersData
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.SpeakerButton
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*

private data class DailyNumberQuizItem(
    val item: NumberItem,
    val options: List<NumberItem>
)

@Composable
fun DailyNumbersStepScreen(
    currentDay: Int,
    onSpeak: (String) -> Unit,
    onFinishStep: () -> Unit,
    onSkipStep: () -> Unit,
    onBack: () -> Unit,
    onAnswer: (String, Boolean) -> Unit = { _, _ -> },
    stepLabel: String = "День $currentDay • Числа, время и цены",
    finishButtonText: String = "Далее: Аудирование",
    modifier: Modifier = Modifier
) {
    val dailyItems = remember(currentDay) {
        NumbersData.getItemsForDay(currentDay)
    }

    var isQuizMode by remember(currentDay) { mutableStateOf(false) }
    var quizCompleted by remember(currentDay) { mutableStateOf(false) }
    var quizIndex by remember(currentDay, isQuizMode) { mutableIntStateOf(0) }
    var score by remember(currentDay, isQuizMode) { mutableIntStateOf(0) }
    var selectedDigits by remember(currentDay, isQuizMode, quizIndex) { mutableStateOf<String?>(null) }
    var isAnswered by remember(currentDay, isQuizMode, quizIndex) { mutableStateOf(false) }

    val quizQuestions = remember(dailyItems, isQuizMode) {
        if (!isQuizMode) {
            emptyList()
        } else {
            dailyItems.map { target ->
                val categoryPool = when (target.category) {
                    "time" -> NumbersData.timeList
                    "prices" -> NumbersData.pricesList
                    "days" -> NumbersData.daysList
                    else -> NumbersData.numbersList
                }
                val others = categoryPool.filter { it.digits != target.digits }.shuffled().take(3)
                val opts = (others + target).shuffled()
                DailyNumberQuizItem(target, opts)
            }
        }
    }

    LaunchedEffect(quizIndex, isQuizMode) {
        if (isQuizMode && quizIndex in quizQuestions.indices) {
            onSpeak(quizQuestions[quizIndex].item.ro)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        TopBackButton(
            onBack = {
                if (isQuizMode) {
                    isQuizMode = false
                } else {
                    onBack()
                }
            },
            onSkip = onSkipStep
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stepLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Числа, время, цены и дни",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "🔢 ${dailyItems.size} тем",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!isQuizMode) {
            Text(
                text = "Нажмите на карточку, чтобы прослушать число, время, цену или день, затем пройдите мини-проверку.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(dailyItems, key = { "${it.category}_${it.digits}" }) { item ->
                    val catBadge = when (item.category) {
                        "time" -> "⏰ Время"
                        "prices" -> "🏷️ Цена"
                        "days" -> "📅 День"
                        else -> "1️⃣ Число"
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSpeak(item.ro) }
                            .testTag("daily_number_card_${item.digits}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.widthIn(min = 66.dp)
                            ) {
                                Text(
                                    text = item.digits,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = catBadge,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = item.ro,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${item.ru} · [${item.phonetics}]",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            SpeakerButton(onClick = { onSpeak(item.ro) })
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (quizCompleted) {
                        onFinishStep()
                    } else {
                        isQuizMode = true
                    }
                },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("btn_daily_numbers_primary")
            ) {
                Text(
                    text = if (quizCompleted) finishButtonText else "🎧 Проверить на слух (${dailyItems.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (quizIndex < quizQuestions.size) {
            val q = quizQuestions[quizIndex]
            val progress = (quizIndex + 1).toFloat() / quizQuestions.size.toFloat()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Проверка ${quizIndex + 1} из ${quizQuestions.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Верно: $score",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoodGreenLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                ProgressBar(progress = progress)
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            IconButton(
                                onClick = { onSpeak(q.item.ro) },
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("btn_daily_number_speak")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Прослушать ещё раз",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Что вы услышали?",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isAnswered) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = q.item.ro,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "[${q.item.phonetics}]",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    q.options.forEach { opt ->
                        val isPicked = selectedDigits == opt.digits
                        val isCorrect = opt.digits == q.item.digits
                        val bg = when {
                            isAnswered && isCorrect -> GoodGreenSoftLight
                            isAnswered && isPicked && !isCorrect -> BadRedSoftLight
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val border = when {
                            isAnswered && isCorrect -> GoodGreenLight
                            isAnswered && isPicked && !isCorrect -> BadRedLight
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.5.dp, border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isAnswered) {
                                    selectedDigits = opt.digits
                                    isAnswered = true
                                    val ok = opt.digits == q.item.digits
                                    if (ok) score++
                                    onAnswer(q.item.digits, ok)
                                }
                                .testTag("daily_num_opt_${opt.digits}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = opt.digits,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            isAnswered && isCorrect -> GoodGreenLight
                                            isAnswered && isPicked && !isCorrect -> BadRedLight
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Text(
                                        text = opt.ru,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isAnswered) {
                                    if (isCorrect) {
                                        Icon(Icons.Default.Check, contentDescription = "Верно", tint = GoodGreenLight)
                                    } else if (isPicked) {
                                        Icon(Icons.Default.Close, contentDescription = "Неверно", tint = BadRedLight)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        if (quizIndex == quizQuestions.lastIndex) {
                            quizCompleted = true
                        }
                        selectedDigits = null
                        isAnswered = false
                        quizIndex++
                    },
                    enabled = isAnswered,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("btn_daily_number_next")
                ) {
                    Text(
                        text = if (!isAnswered) "Выберите ответ" else if (quizIndex == quizQuestions.lastIndex) "Завершить проверку" else "Дальше",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Числа, время и цены пройдены!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Верно распознано: $score из ${quizQuestions.size}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = onFinishStep,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("btn_daily_numbers_finish")
                ) {
                    Text(finishButtonText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
