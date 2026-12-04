package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.local.NaturalLessonProgressEntity
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*

@Composable
fun NaturalCourseHubScreen(
    lessons: List<NaturalLesson>,
    storiesCount: Int,
    chainsCount: Int,
    dueNaturalCount: Int = 0,
    detectedLevel: CefrLevel? = null,
    lessonProgress: Map<String, NaturalLessonProgressEntity>,
    recommendation: AdaptiveRecommendation,
    onStartLesson: (String) -> Unit,
    onOpenStories: () -> Unit,
    onOpenPhraseExpansion: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenRoleplay: () -> Unit,
    onOpenDiagnostic: () -> Unit,
    onOpenContentPacks: () -> Unit,
    onLaunchRecommendation: (AdaptiveRecommendation) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevel by remember { mutableStateOf<CefrLevel?>(null) }

    val filteredLessons = remember(lessons, selectedLevel) {
        if (selectedLevel == null) lessons else lessons.filter { it.level == selectedLevel }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TopBackButton(onBack = onBack, title = "Romanian Naturally")
        }

        item {
            Column {
                Text(
                    text = "Большая программа A0–B2",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Интенсивные уроки от базы до свободной речи: слушание, действия TPR, рост фраз и многошаговые истории.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Big Program Overview Stats Card
        item {
            val totalSteps = remember(lessons) { lessons.sumOf { it.steps.size } }
            val totalMinutes = remember(lessons) { lessons.sumOf { it.estimatedMinutes } }
            val completedLessonsCount = remember(lessons, lessonProgress) {
                lessons.count { lessonProgress[it.lessonId]?.isCompleted == true }
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, QuizletBlue.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$completedLessonsCount/${lessons.size}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuizletBlue
                        )
                        Text("Уроков", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$totalSteps",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuizletGreen
                        )
                        Text("Шагов", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$storiesCount / $chainsCount",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuizletYellowDark
                        )
                        Text("Историй/цепочек", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "~${(totalMinutes / 60.0).let { String.format("%.1f", it) }} ч",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Интенсив", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Adaptive Engine Hero Recommendation Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = QuizletBlue,
                shadowElevation = 3.dp,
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
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "🧭 АДАПТИВНЫЙ ШАГ • ${recommendation.badgeText.uppercase()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = recommendation.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Text(
                        text = recommendation.reasonRu,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 18.sp
                    )

                    Button(
                        onClick = { onLaunchRecommendation(recommendation) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = QuizletBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_start_adaptive_rec")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Запустить рекомендованный шаг",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Перейти к занятию",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Core Methodology Modules (Stories, Phrase Expansion, SRS Review, Roleplay, Diagnostic)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubFeatureTile(
                        emoji = "📖",
                        title = "Истории",
                        subtitle = "$storiesCount мини-текстов",
                        onClick = onOpenStories,
                        testTag = "btn_open_stories",
                        modifier = Modifier.weight(1f)
                    )
                    HubFeatureTile(
                        emoji = "🪜",
                        title = "Рост фраз",
                        subtitle = "$chainsCount цепочек",
                        onClick = onOpenPhraseExpansion,
                        testTag = "btn_open_phrase_expansion",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubFeatureTile(
                        emoji = "🔁",
                        title = "Повторение SRS",
                        subtitle = if (dueNaturalCount > 0) "К повтору: $dueNaturalCount эл." else "Контекстный перенос",
                        onClick = onOpenReview,
                        testTag = "btn_open_natural_review",
                        modifier = Modifier.weight(1f)
                    )
                    HubFeatureTile(
                        emoji = "🎭",
                        title = "Живые диалоги",
                        subtitle = "7 сценариев TBL",
                        onClick = onOpenRoleplay,
                        testTag = "btn_open_natural_roleplay",
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = QuizletYellowSoft,
                    border = BorderStroke(1.dp, QuizletYellowDark.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenDiagnostic)
                        .testTag("btn_open_natural_diagnostic")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "🎯", fontSize = 24.sp)
                            Column {
                                Text(
                                    text = if (detectedLevel != null) {
                                        "Ваш уровень: ${detectedLevel.code} (${detectedLevel.titleRu})"
                                    } else {
                                        "Определить уровень (A0–B2)"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = QuizletYellowDark
                                )
                                Text(
                                    text = if (detectedLevel != null) {
                                        "Пройти быструю диагностику заново (10 шагов)"
                                    } else {
                                        "10 вопросов на слух и смысл для выбора старта"
                                    },
                                    fontSize = 12.sp,
                                    color = QuizletYellowDark.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Открыть диагностику",
                            tint = QuizletYellowDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenContentPacks)
                    .testTag("btn_open_content_packs")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Управление пакетами контента",
                            tint = QuizletBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "JSON-пакеты контента",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Проверка и безопасный импорт офлайн-уроков",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Level filter pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "УРОКИ КУРСА ПО УРОВНЯМ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuizletBlue,
                    letterSpacing = 1.sp
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null },
                            label = { Text("Все (${lessons.size})", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("filter_level_all")
                        )
                    }
                    items(CefrLevel.entries) { lvl ->
                        val count = lessons.count { it.level == lvl }
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text("${lvl.code} ($count)", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("filter_level_${lvl.code}")
                        )
                    }
                }
            }
        }

        items(filteredLessons, key = { it.lessonId }) { lesson ->
            val progress = lessonProgress[lesson.lessonId]
            val isCompleted = progress?.isCompleted == true
            val doneSteps = progress?.completedSteps ?: 0
            val totalSteps = lesson.steps.size.coerceAtLeast(1)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.2.dp,
                    if (isCompleted) QuizletGreen.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                ),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartLesson(lesson.lessonId) }
                    .testTag("lesson_card_${lesson.lessonId}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = QuizletBlueSoft
                            ) {
                                Text(
                                    text = "${lesson.level.code} • ${lesson.lessonId}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = QuizletBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "~${lesson.estimatedMinutes} мин • ${lesson.steps.size} шагов",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Урок пройден",
                                tint = QuizletGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Text(
                        text = lesson.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = lesson.subtitleRu,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (doneSteps > 0 || isCompleted) {
                        LinearProgressIndicator(
                            progress = { (doneSteps.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = if (isCompleted) QuizletGreen else QuizletBlue,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HubFeatureTile(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
