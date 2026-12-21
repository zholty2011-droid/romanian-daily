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

import kotlin.math.abs

private enum class NumberQuizMode {
    LISTEN_PICK_VALUE,
    READ_PICK_RO
}

private data class DailyNumberQuizItem(
    val item: NumberItem,
    val options: List<NumberItem>,
    val mode: NumberQuizMode
)

private fun parseNumberValue(digits: String): Long? =
    digits.filter { it.isDigit() }.toLongOrNull()

private fun parsePriceValue(digits: String): Double? =
    digits.replace("lei", "", ignoreCase = true)
        .replace(" ", "")
        .replace(",", ".")
        .trim()
        .toDoubleOrNull()

private fun parseTimeMinutes(digits: String): Int? {
    val parts = digits.trim().split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    return h * 60 + m
}

private fun isTeenTyConfusion(a: Long, b: Long): Boolean {
    val pairs = listOf(12L to 20L, 13L to 30L, 14L to 40L, 15L to 50L, 16L to 60L, 17L to 70L, 18L to 80L, 19L to 90L)
    return pairs.any { (x, y) -> (a == x && b == y) || (a == y && b == x) }
}

private fun pickHardDistractors(target: NumberItem, fullPool: List<NumberItem>): List<NumberItem> {
    val candidates = when (target.category) {
        "days" -> {
            val isWeekday = NumbersData.weekdaysList.any { it.digits == target.digits }
            if (isWeekday) NumbersData.weekdaysList else NumbersData.relativeDaysList
        }
        else -> fullPool
    }.filter { it.digits != target.digits }

    val scored = when (target.category) {
        "numbers" -> {
            val tv = parseNumberValue(target.digits) ?: 0L
            candidates.sortedBy { c ->
                val cv = parseNumberValue(c.digits) ?: 0L
                val teenPenalty = if (isTeenTyConfusion(tv, cv)) 0L else 10_000L
                val sameLenPenalty = if (target.digits.replace(" ", "").length == c.digits.replace(" ", "").length) 0L else 5_000L
                val sameLastDigit = if (tv >= 10 && cv >= 10 && tv % 10 == cv % 10) 0L else 1_000L
                teenPenalty + sameLenPenalty + sameLastDigit + abs(tv - cv).coerceAtMost(999L)
            }
        }
        "time" -> {
            val tm = parseTimeMinutes(target.digits) ?: 0
            val th = tm / 60
            val tmin = tm % 60
            candidates.sortedBy { c ->
                val cm = parseTimeMinutes(c.digits) ?: 0
                val ch = cm / 60
                val cmin = cm % 60
                val hourDiff = minOf(abs(th - ch), 12 - abs(th - ch).coerceAtMost(12))
                val sameMinPenalty = if (tmin == cmin) 0 else 40
                val sameHourPenalty = if (th == ch || abs(th - ch) == 1) 0 else 60
                val bothHalfOrQuarter = if ((tmin in listOf(15, 30, 45)) && (cmin in listOf(15, 30, 45))) 0 else 30
                sameHourPenalty + sameMinPenalty + bothHalfOrQuarter + hourDiff * 5
            }
        }
        "prices" -> {
            val tp = parsePriceValue(target.digits) ?: 0.0
            val targetHasBani = target.digits.contains(",")
            val targetNearDeBoundary = tp in 11.0..25.0
            candidates.sortedBy { c ->
                val cp = parsePriceValue(c.digits) ?: 0.0
                val cHasBani = c.digits.contains(",")
                val baniPenalty = if (targetHasBani == cHasBani) 0.0 else 500.0
                val deBoundaryPenalty = if (targetNearDeBoundary && cp in 11.0..25.0) 0.0 else if (targetNearDeBoundary) 200.0 else 0.0
                baniPenalty + deBoundaryPenalty + abs(tp - cp)
            }
        }
        "days" -> {
            val tRo = target.ro.lowercase()
            candidates.sortedBy { c ->
                val cRo = c.ro.lowercase()
                when {
                    tRo.contains("ieri") && (cRo.contains("ieri") || cRo.contains("mâine") || cRo.contains("azi")) -> 0
                    tRo.contains("mâine") && (cRo.contains("mâine") || cRo.contains("ieri") || cRo.contains("azi")) -> 0
                    tRo.contains("săptămâna") && cRo.contains("săptămâna") -> 0
                    tRo.contains("dimineață") && (cRo.contains("dimineață") || cRo.contains("seară")) -> 0
                    tRo.contains("seară") && (cRo.contains("dimineață") || cRo.contains("seară")) -> 0
                    else -> 10
                }
            }
        }
        else -> candidates.shuffled()
    }

    return scored.take(7).shuffled().take(3)
}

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
            dailyItems.shuffled().mapIndexed { idx, target ->
                val categoryPool = when (target.category) {
                    "time" -> NumbersData.timeList
                    "prices" -> NumbersData.pricesList
                    "days" -> NumbersData.daysList
                    else -> NumbersData.numbersList
                }
                val others = pickHardDistractors(target, categoryPool)
                val opts = (others + target).shuffled()
                val mode = if (idx % 2 == 0) NumberQuizMode.LISTEN_PICK_VALUE else NumberQuizMode.READ_PICK_RO
                DailyNumberQuizItem(target, opts, mode)
            }
        }
    }

    LaunchedEffect(quizIndex, isQuizMode) {
        if (isQuizMode && quizIndex in quizQuestions.indices) {
            val currentQ = quizQuestions[quizIndex]
            if (currentQ.mode == NumberQuizMode.LISTEN_PICK_VALUE) {
                onSpeak(currentQ.item.ro)
            }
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
                    text = if (quizCompleted) finishButtonText else "🎧 Сложная проверка (${dailyItems.size})",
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
                        color = AppPalette.success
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
                    val isReadMode = q.mode == NumberQuizMode.READ_PICK_RO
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
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = if (isReadMode) "ПЕРЕВЕДИТЕ НА РУМЫНСКИЙ" else "НА СЛУХ · БЕЗ ПОДСКАЗОК",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            if (isReadMode) {
                                Text(
                                    text = q.item.digits,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                if (q.item.category == "prices" || q.item.category == "time") {
                                    Text(
                                        text = when (q.item.category) {
                                            "prices" -> "Обратите внимание на предлог «de» и «bani»"
                                            else -> "Обратите внимание на «și» и «fără»"
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                if (isAnswered) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    IconButton(
                                        onClick = { onSpeak(q.item.ro) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .testTag("btn_daily_number_speak")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Прослушать правильный ответ",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${q.item.ru} · [${q.item.phonetics}]",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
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
                    }

                    q.options.forEach { opt ->
                        val isPicked = selectedDigits == opt.digits
                        val isCorrect = opt.digits == q.item.digits
                        val bg = when {
                            isAnswered && isCorrect -> AppPalette.successContainer
                            isAnswered && isPicked && !isCorrect -> AppPalette.dangerContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val border = when {
                            isAnswered && isCorrect -> AppPalette.success
                            isAnswered && isPicked && !isCorrect -> AppPalette.danger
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
                                    if (isReadMode) onSpeak(q.item.ro)
                                    onAnswer(q.item.digits, ok)
                                }
                                .testTag("daily_num_opt_${opt.digits}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isReadMode) opt.ro else opt.digits,
                                        fontSize = if (isReadMode) 15.sp else 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            isAnswered && isCorrect -> AppPalette.success
                                            isAnswered && isPicked && !isCorrect -> AppPalette.danger
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (isAnswered) {
                                        Text(
                                            text = if (isReadMode) "${opt.digits} · ${opt.ru}" else opt.ru,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (isAnswered) {
                                    if (isCorrect) {
                                        Icon(Icons.Default.Check, contentDescription = "Верно", tint = AppPalette.success)
                                    } else if (isPicked) {
                                        Icon(Icons.Default.Close, contentDescription = "Неверно", tint = AppPalette.danger)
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
