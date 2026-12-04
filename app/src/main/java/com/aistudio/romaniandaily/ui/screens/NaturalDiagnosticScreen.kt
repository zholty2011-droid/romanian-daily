package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.data.repository.NaturalRoleplayData
import com.aistudio.romaniandaily.ui.components.DualSpeedAudioBar
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*

@Composable
fun NaturalDiagnosticScreen(
    lessons: List<NaturalLesson>,
    onSpeakNormal: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    onRecordAttempt: (skill: SkillType, itemId: String, isCorrect: Boolean, contextTag: String) -> Unit,
    onSaveDetectedLevel: (CefrLevel) -> Unit,
    onStartLesson: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = NaturalRoleplayData.diagnosticQuestions
    var currentIdx by remember { mutableIntStateOf(0) }
    val answersById = remember { mutableStateMapOf<String, Boolean>() }
    var selectedOpt by remember(currentIdx) { mutableStateOf<Int?>(null) }
    var revealAudioText by remember(currentIdx) { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }

    val currentQ = questions.getOrNull(currentIdx)

    if (isFinished || currentQ == null) {
        val levelScores = remember(isFinished) {
            CefrLevel.entries.associateWith { lvl ->
                val qs = questions.filter { it.level == lvl }
                val ok = qs.count { answersById[it.id] == true }
                ok to qs.size
            }
        }

        // Determine highest consecutive or solid level where >= 50% answered accurately, fallback A0
        val recommendedLevel = remember(levelScores) {
            var best = CefrLevel.A0
            for (lvl in CefrLevel.entries) {
                val (ok, total) = levelScores[lvl] ?: (0 to 0)
                if (total > 0 && ok >= (total + 1) / 2) {
                    best = lvl
                } else {
                    break
                }
            }
            best
        }

        LaunchedEffect(recommendedLevel) {
            onSaveDetectedLevel(recommendedLevel)
        }

        val matchingLesson = remember(lessons, recommendedLevel) {
            lessons.firstOrNull { it.level == recommendedLevel } ?: lessons.firstOrNull()
        }
        val totalCorrect = answersById.values.count { it }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TopBackButton(onBack = onBack, title = "Результат диагностики")
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = QuizletBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "🧭", fontSize = 44.sp)
                        Text(
                            text = "Рекомендуемый уровень: ${recommendedLevel.code}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${recommendedLevel.titleRu} — ${recommendedLevel.focusRu}",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Точность диагностики: $totalCorrect/${questions.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "РАЗБИВКА ПО УРОВНЯМ CEFR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuizletBlue,
                            letterSpacing = 0.8.sp
                        )
                        CefrLevel.entries.forEach { lvl ->
                            val (ok, total) = levelScores[lvl] ?: (0 to 0)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${lvl.code} • ${lvl.titleRu}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$ok/$total",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (ok == total) QuizletGreenDark else QuizletBlue
                                )
                            }
                        }
                    }
                }
            }

            if (matchingLesson != null) {
                item {
                    Button(
                        onClick = { onStartLesson(matchingLesson.lessonId) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuizletGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("btn_diag_start_recommended")
                    ) {
                        Text(
                            text = "Начать урок ${matchingLesson.lessonId}: ${matchingLesson.title}",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_diag_back_hub")
                ) {
                    Text("Вернуться в программу", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    LaunchedEffect(currentIdx, currentQ.id) {
        onSpeakNormal(currentQ.audioRo)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TopBackButton(
                onBack = onBack,
                title = "Диагностика • ${currentIdx + 1}/${questions.size}"
            )
        }

        item {
            ProgressBar(progress = (currentIdx + 1).toFloat() / questions.size.toFloat())
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = QuizletBlueSoft) {
                            Text(
                                text = "БЛОК ${currentQ.level.code}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = QuizletBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = currentQ.skill.titleRu.substringBefore(" ("),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = currentQ.promptRu,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    DualSpeedAudioBar(
                        onSpeakNormal = { onSpeakNormal(currentQ.audioRo) },
                        onSpeakSlow = { onSpeakSlow(currentQ.audioRo) }
                    )

                    if (currentQ.hideTextInitially) {
                        TextButton(
                            onClick = { revealAudioText = !revealAudioText },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (revealAudioText) "Скрыть текст аудио" else "Показать текст аудио")
                        }

                        AnimatedVisibility(visible = revealAudioText || selectedOpt != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = QuizletBlueSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentQ.audioRo,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuizletBlue,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        items(currentQ.optionsRoOrRu.size) { oIdx ->
            val optText = currentQ.optionsRoOrRu[oIdx]
            val isSel = selectedOpt == oIdx
            val isCorr = oIdx == currentQ.correctIndex
            val isAnswered = selectedOpt != null

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = when {
                    isAnswered && isCorr -> QuizletGreenSoft
                    isSel && !isCorr -> QuizletCoralSoft
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    1.4.dp,
                    when {
                        isAnswered && isCorr -> QuizletGreen
                        isSel && !isCorr -> QuizletCoral
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clickable {
                        if (selectedOpt == null) {
                            selectedOpt = oIdx
                            answersById[currentQ.id] = isCorr
                            onRecordAttempt(currentQ.skill, currentQ.id, isCorr, "diagnostic_${currentQ.level.code}")
                        }
                    }
                    .testTag("diag_opt_$oIdx")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = optText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (isAnswered && isCorr) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Верно",
                            tint = QuizletGreen
                        )
                    }
                }
            }
        }

        if (selectedOpt != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = QuizletYellowSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${currentQ.explanationRu}",
                        fontSize = 13.sp,
                        color = QuizletYellowDark,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        if (currentIdx < questions.lastIndex) {
                            currentIdx++
                        } else {
                            isFinished = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_diag_next")
                ) {
                    Text(
                        text = if (currentIdx < questions.lastIndex) "Следующий вопрос →" else "Показать мой уровень",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
