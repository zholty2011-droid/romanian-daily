package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.local.NaturalItemStateEntity
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.ui.components.DualSpeedAudioBar
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hearing

@Composable
fun StoriesScreen(
    stories: List<NaturalStory>,
    itemStates: List<NaturalItemStateEntity> = emptyList(),
    onSpeakNormal: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    onRecordAttempt: (skill: SkillType, itemId: String, isCorrect: Boolean, contextTag: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStoryId by remember { mutableStateOf<String?>(null) }
    var selectedLevel by remember { mutableStateOf<CefrLevel?>(null) }

    val selectedStory = stories.find { it.storyId == selectedStoryId }
    val solvedQuestionIds = remember(itemStates) {
        itemStates.filter { it.correctCount > 0 }.map { it.itemId }.toSet()
    }

    if (selectedStory == null) {
        val filteredStories = remember(stories, selectedLevel) {
            if (selectedLevel == null) stories else stories.filter { it.level == selectedLevel }
        }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TopBackButton(onBack = onBack, title = "Мини-истории")
            }

            item {
                Column {
                    Text(
                        text = "Понятные истории A0–B2",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Слушайте связную речь целиком или построчно. Включите режим чистого аудирования, чтобы понимать на слух до чтения.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null },
                            label = { Text("Все (${stories.size})", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("story_filter_all")
                        )
                    }
                    items(CefrLevel.entries) { lvl ->
                        val count = stories.count { it.level == lvl }
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text("${lvl.code} ($count)", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("story_filter_${lvl.code}")
                        )
                    }
                }
            }

            items(filteredStories, key = { it.storyId }) { story ->
                val isCompleted = story.questions.isNotEmpty() && story.questions.all { solvedQuestionIds.contains(it.id) }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.2.dp,
                        if (isCompleted) QuizletGreen.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    ),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedStoryId = story.storyId }
                        .testTag("story_card_${story.storyId}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = story.coverEmoji, fontSize = 36.sp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = QuizletBlueSoft
                                ) {
                                    Text(
                                        text = "${story.level.code} • ${story.lines.size} фраз",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = QuizletBlue,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "История пройдена",
                                        tint = QuizletGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = story.titleRo,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = story.titleRu,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Interactive Story Reader + Pure Listening Mode + Comprehension Questions
        val revealedLines = remember(selectedStory.storyId) { mutableStateMapOf<Int, Boolean>() }
        val revealedRoLines = remember(selectedStory.storyId) { mutableStateMapOf<Int, Boolean>() }
        val selectedAnswers = remember(selectedStory.storyId) { mutableStateMapOf<String, Int>() }
        var pureListeningMode by remember(selectedStory.storyId) { mutableStateOf(false) }
        val fullStoryRo = remember(selectedStory) { selectedStory.lines.joinToString(" ") { it.ro } }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TopBackButton(
                    onBack = { selectedStoryId = null },
                    title = selectedStory.level.code
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = selectedStory.coverEmoji, fontSize = 34.sp)
                            Column {
                                Text(
                                    text = selectedStory.titleRo,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = selectedStory.titleRu,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        DualSpeedAudioBar(
                            onSpeakNormal = { onSpeakNormal(fullStoryRo) },
                            onSpeakSlow = { onSpeakSlow(fullStoryRo) },
                            normalLabel = "Вся история",
                            slowLabel = "Вся медленно"
                        )

                        // Pure Listening Mode toggle
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (pureListeningMode) QuizletBlueSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(
                                1.dp,
                                if (pureListeningMode) QuizletBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    pureListeningMode = !pureListeningMode
                                    if (pureListeningMode) revealedRoLines.clear()
                                }
                                .testTag("btn_toggle_pure_listening")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Hearing,
                                    contentDescription = "Режим чистого аудирования",
                                    tint = if (pureListeningMode) QuizletBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (pureListeningMode) "Чистое аудирование ВКЛ" else "Режим чистого аудирования",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (pureListeningMode) QuizletBlue else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (pureListeningMode) "Румынский текст скрыт до нажатия на строку" else "Скрыть текст и сначала понять на слух",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(selectedStory.lines.size) { index ->
                val line = selectedStory.lines[index]
                val isRevealed = revealedLines[index] == true
                val isRoVisible = !pureListeningMode || revealedRoLines[index] == true

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!isRoVisible) {
                                        revealedRoLines[index] = true
                                    } else {
                                        onSpeakNormal(line.ro)
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (line.emoji.isNotEmpty()) {
                                    Text(text = line.emoji, fontSize = 22.sp)
                                }
                                if (isRoVisible) {
                                    Text(
                                        text = line.ro,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = QuizletBlueSoft,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "🎧 Послушайте строку ${index + 1} • Нажмите, чтобы показать текст",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = QuizletBlue,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onSpeakNormal(line.ro) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("story_line_normal_$index")
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Обычно", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Обычно", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { onSpeakSlow(line.ro) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("story_line_slow_$index")
                            ) {
                                Icon(Icons.Default.SlowMotionVideo, contentDescription = "Медленно", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Медленно", fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = { revealedLines[index] = !isRevealed },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("story_line_translate_$index")
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = "Перевод", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isRevealed) "Скрыть" else "Перевод", fontSize = 12.sp)
                            }
                        }

                        AnimatedVisibility(visible = isRevealed) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = QuizletBlueSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = line.ru,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = QuizletBlue,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (selectedStory.questions.isNotEmpty()) {
                item {
                    Text(
                        text = "ВОПРОСЫ НА ПОНИМАНИЕ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuizletBlue,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(selectedStory.questions, key = { it.id }) { q ->
                    val chosen = selectedAnswers[q.id]
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = q.questionRu,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            q.options.forEachIndexed { oIdx, optText ->
                                val isSel = chosen == oIdx
                                val isCorr = oIdx == q.correctIndex
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isSel && isCorr -> QuizletGreenSoft
                                        isSel && !isCorr -> QuizletCoralSoft
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    },
                                    border = BorderStroke(
                                        1.2.dp,
                                        when {
                                            isSel && isCorr -> QuizletGreen
                                            isSel && !isCorr -> QuizletCoral
                                            else -> Color.Transparent
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (chosen == null) {
                                                selectedAnswers[q.id] = oIdx
                                                onRecordAttempt(
                                                    SkillType.COMPREHENSION,
                                                    q.id,
                                                    isCorr,
                                                    "story_${selectedStory.level.code}"
                                                )
                                            }
                                        }
                                        .testTag("story_quiz_${q.id}_$oIdx")
                                ) {
                                    Text(
                                        text = optText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                            if (chosen != null && q.explanationRu.isNotEmpty()) {
                                Text(
                                    text = "💬 ${q.explanationRu}",
                                    fontSize = 12.sp,
                                    color = QuizletBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
