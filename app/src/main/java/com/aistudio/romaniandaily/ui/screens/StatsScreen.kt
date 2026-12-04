package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.aistudio.romaniandaily.data.local.NaturalItemStateEntity
import com.aistudio.romaniandaily.data.model.LearningItemState
import com.aistudio.romaniandaily.data.model.SkillMetricSummary
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StatsScreen(
    totalWords: Int,
    learnedCount: Int,
    attempts: Int,
    correct: Int,
    streak: Int,
    dueSrsCount: Int,
    wrongCount: Int,
    studyDays: Set<String>,
    skillMetrics: List<SkillMetricSummary> = emptyList(),
    itemStates: List<NaturalItemStateEntity> = emptyList(),
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val accuracy = if (attempts > 0) (100 * correct) / attempts else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TopBackButton(onBack = onBack)

        Text(
            text = "Статистика и навыки",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Streak Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "АКТИВНОСТЬ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$streak ${if (streak == 1) "день" else "дней"} подряд",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(text = "🔥", fontSize = 36.sp)
            }
        }

        // 3 Key Metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatMetricTile(
                title = "Выучено",
                value = "$learnedCount",
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                title = "Всего",
                value = "$totalWords",
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                title = "Точность",
                value = if (attempts >= 3) "$accuracy%" else "—",
                modifier = Modifier.weight(1f)
            )
        }

        // 5 Separate Skills (Romanian Naturally Section 17)
        if (skillMetrics.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stats_five_skills_card"),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "ПЯТЬ ОТДЕЛЬНЫХ НАВЫКОВ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuizletBlue,
                        letterSpacing = 1.sp
                    )

                    skillMetrics.forEach { metric ->
                        val pct = metric.accuracyPercent
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = metric.skill.titleRu,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (pct != null) "$pct% (${metric.correct}/${metric.attempts})"
                                    else "Недостаточно данных (${metric.attempts}/3)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        pct == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                        pct >= 75 -> QuizletGreenDark
                                        pct >= 50 -> QuizletYellowDark
                                        else -> QuizletCoralDark
                                    }
                                )
                            }
                            Text(
                                text = metric.skill.descriptionRu,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = { (pct ?: 0) / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = when {
                                    pct == null -> MaterialTheme.colorScheme.surfaceVariant
                                    pct >= 75 -> QuizletGreen
                                    pct >= 50 -> QuizletYellow
                                    else -> QuizletCoral
                                },
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = QuizletBlueSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Как считается: каждый навык учитывается отдельно (минимум 3 попытки для оценки). Результаты показывают прогресс внутри приложения и не являются официальной сертификацией CEFR.",
                            fontSize = 11.sp,
                            color = QuizletBlue,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // 6 Learning Item States Breakdown (Section 9.1)
        if (itemStates.isNotEmpty()) {
            val stateCounts = remember(itemStates) {
                LearningItemState.entries.associateWith { st ->
                    itemStates.count { it.state.equals(st.key, ignoreCase = true) }
                }
            }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stats_item_states_card"),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "СОСТОЯНИЯ УЧЕБНЫХ ЭЛЕМЕНТОВ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuizletBlue,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Статус «Освоен» присваивается только после подтверждения в нескольких разных контекстах.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LearningItemState.entries.forEach { state ->
                        val count = stateCounts[state] ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${state.titleRu} (${state.key})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$count",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (state == LearningItemState.MASTERED && count > 0) QuizletGreenDark else QuizletBlue
                            )
                        }
                    }
                }
            }
        }

        // Repetition System Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ИНТЕРВАЛЫ ПОВТОРЕНИЙ (SRS)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "5 мин → 1 → 2 → 4 → 7 → 14+ дней",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Сегодня к повторению: $dueSrsCount слов",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (dueSrsCount > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                if (wrongCount > 0) {
                    Text(
                        text = "Сложных слов: $wrongCount (снимаются после 3 верных ответов подряд)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppPalette.danger
                    )
                }
            }
        }

        // 8-Week Activity Calendar Grid
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "КАЛЕНДАРЬ ЗА 8 НЕДЕЛЬ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                CalendarHeatmap(studyDays = studyDays)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun StatMetricTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CalendarHeatmap(studyDays: Set<String>) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val today = Calendar.getInstance()

    // 8 columns (weeks), each column has 7 days (Mon..Sun)
    val weeks = remember(studyDays) {
        val list = mutableListOf<List<String>>()
        val cal = Calendar.getInstance()
        // align to end of current week
        val currentDayOfWeek = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // 0=Mon, 6=Sun
        cal.add(Calendar.DAY_OF_YEAR, -((7 * 7) + currentDayOfWeek)) // 8 weeks back from Monday

        for (w in 0 until 8) {
            val weekDays = mutableListOf<String>()
            for (d in 0 until 7) {
                weekDays.add(sdf.format(cal.time))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            list.add(weekDays)
        }
        list
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        weeks.forEach { week ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                week.forEach { dateIso ->
                    val isStudied = studyDays.contains(dateIso)
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isStudied) AppPalette.success
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }
        }
    }
}
