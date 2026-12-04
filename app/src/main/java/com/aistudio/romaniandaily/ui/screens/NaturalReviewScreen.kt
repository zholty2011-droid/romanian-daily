package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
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
import com.aistudio.romaniandaily.data.local.NaturalItemStateEntity
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.ui.components.DualSpeedAudioBar
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.SentenceWordFormsSection
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*
import org.json.JSONArray

private enum class ReviewFilter(val label: String) {
    DUE("К повторению"),
    LEARNING("Изучаются"),
    STABLE("Устойчивые"),
    MASTERED("Освоены"),
    ALL("Все")
}

@Composable
fun NaturalReviewScreen(
    studyItems: List<NaturalStudyItem>,
    itemStates: List<NaturalItemStateEntity>,
    onSpeakNormal: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    onRecordAttempt: (skill: SkillType, itemId: String, isCorrect: Boolean, contextTag: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val itemLookup = remember(studyItems) { studyItems.associateBy { it.itemId } }
    val stateById = remember(itemStates) { itemStates.associateBy { it.itemId } }
    val now = remember(itemStates) { System.currentTimeMillis() }

    val trackedItems = remember(itemStates, itemLookup) {
        itemStates.mapNotNull { st ->
            itemLookup[st.itemId]?.let { study -> st to study }
        }.sortedBy { (st, _) -> st.nextDueAt }
    }

    val dueTracked = remember(trackedItems, now) {
        trackedItems.filter { (st, _) ->
            st.nextDueAt in 1..now && st.state != LearningItemState.MASTERED.key
        }
    }

    // Active Context-Transfer Drill Session
    var isDrillActive by remember { mutableStateOf(false) }
    var drillQueue by remember { mutableStateOf<List<NaturalStudyItem>>(emptyList()) }
    var drillIndex by remember { mutableIntStateOf(0) }
    var drillCorrectCount by remember { mutableIntStateOf(0) }
    var selectedAnswerRu by remember(drillIndex, isDrillActive) { mutableStateOf<String?>(null) }
    var showRoText by remember(drillIndex, isDrillActive) { mutableStateOf(false) }
    var showNoteHint by remember(drillIndex, isDrillActive) { mutableStateOf(false) }

    fun startContextTransferSession() {
        val candidates = if (dueTracked.isNotEmpty()) {
            dueTracked.map { it.second }
        } else if (trackedItems.isNotEmpty()) {
            trackedItems
                .filter { it.first.state != LearningItemState.MASTERED.key }
                .ifEmpty { trackedItems }
                .sortedBy { it.first.contextsSeen }
                .map { it.second }
        } else {
            studyItems.shuffled()
        }
        drillQueue = candidates.distinctBy { it.itemId }.take(10)
        drillIndex = 0
        drillCorrectCount = 0
        selectedAnswerRu = null
        showRoText = false
        showNoteHint = false
        isDrillActive = drillQueue.isNotEmpty()
    }

    if (isDrillActive) {
        val currentItem = drillQueue.getOrNull(drillIndex)
        if (currentItem == null) {
            // Session Complete Summary
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "🎯", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Повторение в новом контексте завершено!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Точных узнаваний: $drillCorrectCount из ${drillQueue.size}.\nКаждая конструкция получила подтверждение в новом контексте для перехода в состояние MASTERED.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = { isDrillActive = false },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_review_session_done")
                ) {
                    Text("К очереди повторения", fontWeight = FontWeight.Bold)
                }
            }
            return
        }

        val optionsRu = remember(currentItem.itemId, studyItems) {
            val distractors = studyItems
                .filter {
                    it.itemId != currentItem.itemId &&
                    it.translationRu.isNotBlank() &&
                    !it.translationRu.equals(currentItem.translationRu, ignoreCase = true)
                }
                .shuffled()
                .take(3)
                .map { it.translationRu }
            (distractors + currentItem.translationRu).distinct().shuffled()
        }

        LaunchedEffect(drillIndex, currentItem.itemId) {
            onSpeakNormal(currentItem.romanian)
        }

        val currentEntity = stateById[currentItem.itemId]
        val contextsCount = currentEntity?.contextsSeen ?: 0
        val currentState = currentEntity?.let { LearningItemState.fromKey(it.state) } ?: LearningItemState.NEW

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TopBackButton(
                    onBack = { isDrillActive = false },
                    title = "Повторение • ${drillIndex + 1}/${drillQueue.size}"
                )
            }

            item {
                ProgressBar(progress = (drillIndex + 1).toFloat() / drillQueue.size.coerceAtLeast(1).toFloat())
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, QuizletBlue.copy(alpha = 0.3f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = QuizletBlueSoft) {
                                Text(
                                    text = "${currentItem.level.code} • ${currentState.titleRu}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = QuizletBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Контекстов: $contextsCount/2+",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (contextsCount >= 2) QuizletGreenDark else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(text = currentItem.emoji, fontSize = 40.sp)

                        Text(
                            text = "Узнайте смысл конструкции на слух в новом контексте:",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        DualSpeedAudioBar(
                            onSpeakNormal = { onSpeakNormal(currentItem.romanian) },
                            onSpeakSlow = { onSpeakSlow(currentItem.romanian) }
                        )

                        TextButton(
                            onClick = { showRoText = !showRoText },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_review_reveal_ro")
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showRoText) "Скрыть румынский текст" else "Показать румынский текст")
                        }

                        AnimatedVisibility(visible = showRoText || selectedAnswerRu != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = QuizletBlueSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = currentItem.romanian,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = QuizletBlue,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                SentenceWordFormsSection(
                                    sentence = currentItem.romanian,
                                    onSpeak = onSpeakNormal
                                )
                            }
                        }
                    }
                }
            }

            items(optionsRu.size) { oIdx ->
                val optRu = optionsRu[oIdx]
                val isSelected = selectedAnswerRu == optRu
                val isCorrect = optRu == currentItem.translationRu
                val isAnswered = selectedAnswerRu != null

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        isAnswered && isCorrect -> QuizletGreenSoft
                        isSelected && !isCorrect -> QuizletCoralSoft
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        1.4.dp,
                        when {
                            isAnswered && isCorrect -> QuizletGreen
                            isSelected && !isCorrect -> QuizletCoral
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clickable {
                            if (selectedAnswerRu == null) {
                                selectedAnswerRu = optRu
                                if (isCorrect) drillCorrectCount++
                                onRecordAttempt(
                                    SkillType.COMPREHENSION,
                                    currentItem.itemId,
                                    isCorrect,
                                    "srs_context_transfer"
                                )
                                if (!isCorrect) {
                                    onSpeakSlow(currentItem.romanian)
                                    showNoteHint = true
                                }
                            }
                        }
                        .testTag("review_opt_$oIdx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = optRu,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrect) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Верно",
                                tint = QuizletGreen
                            )
                        }
                    }
                }
            }

            if (selectedAnswerRu != null) {
                if (currentItem.noteRu.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = QuizletYellowSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "💡 ${currentItem.noteRu}",
                                fontSize = 13.sp,
                                color = QuizletYellowDark,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { drillIndex++ },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_review_next")
                    ) {
                        Text(
                            text = if (drillIndex == drillQueue.lastIndex) "Завершить повторение" else "Дальше",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        return
    }

    // Queue Overview Mode
    var selectedFilter by remember { mutableStateOf(ReviewFilter.DUE) }

    val filteredList = remember(trackedItems, selectedFilter, now) {
        when (selectedFilter) {
            ReviewFilter.DUE -> trackedItems.filter { (st, _) ->
                st.nextDueAt in 1..now && st.state != LearningItemState.MASTERED.key
            }
            ReviewFilter.LEARNING -> trackedItems.filter { (st, _) ->
                st.state in listOf(LearningItemState.NEW.key, LearningItemState.INTRODUCED.key, LearningItemState.LEARNING.key, LearningItemState.REVIEW.key)
            }
            ReviewFilter.STABLE -> trackedItems.filter { (st, _) ->
                st.state == LearningItemState.STABLE.key
            }
            ReviewFilter.MASTERED -> trackedItems.filter { (st, _) ->
                st.state == LearningItemState.MASTERED.key
            }
            ReviewFilter.ALL -> trackedItems
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TopBackButton(onBack = onBack, title = "Повторение (SRS)")
        }

        item {
            Column {
                Text(
                    text = "Интервальное повторение и контексты",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Элемент становится «Освоенным» только после узнавания в 2 и более разных контекстах и 4+ точных повторений.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Launch Context-Transfer Drill CTA
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = QuizletBlue,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (dueTracked.isNotEmpty()) {
                            "К повторению сейчас: ${dueTracked.size} эл."
                        } else {
                            "Тренировка переноса в новый контекст"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Слушайте румынскую фразу без перевода и проверяйте понимание, чтобы укрепить долговременную память.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Button(
                        onClick = { startContextTransferSession() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = QuizletBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_start_srs_transfer")
                    ) {
                        Icon(
                            imageVector = if (dueTracked.isNotEmpty()) Icons.Default.Refresh else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Запустить повторение на слух", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ReviewFilter.entries) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("review_filter_${filter.name}")
                    )
                }
            }
        }

        if (filteredList.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "🌱", fontSize = 32.sp)
                        Text(
                            text = if (trackedItems.isEmpty()) {
                                "Очередь пока пуста"
                            } else {
                                "В этой категории пока нет элементов"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Пройдите урок A0–B2, историю или запустите тренировку выше — конструкции появятся здесь с точным расписанием повторений.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredList, key = { it.first.itemId }) { (entity, item) ->
                val stateEnum = LearningItemState.fromKey(entity.state)
                val isDue = entity.nextDueAt in 1..now && stateEnum != LearningItemState.MASTERED
                val stateColor = when (stateEnum) {
                    LearningItemState.MASTERED -> QuizletGreen
                    LearningItemState.STABLE -> QuizletBlue
                    LearningItemState.REVIEW -> QuizletYellowDark
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val contextsList = remember(entity.contextTagsJson) {
                    val list = mutableListOf<String>()
                    try {
                        val arr = JSONArray(entity.contextTagsJson)
                        for (i in 0 until arr.length()) list.add(arr.getString(i))
                    } catch (_: Exception) {}
                    list
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isDue) QuizletCoral.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = item.emoji, fontSize = 24.sp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stateEnum.titleRu,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = stateColor
                                )
                                Text(
                                    text = "• ${item.level.code}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (isDue) {
                                    Text(
                                        text = "• Пора!",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuizletCoralDark
                                    )
                                }
                            }
                            Text(
                                text = item.romanian,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.translationRu,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Контекстов: ${entity.contextsSeen} (${contextsList.joinToString(", ").ifEmpty { item.topicTag }}) • Верно: ${entity.correctCount}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onSpeakNormal(item.romanian) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Озвучить фразу",
                                tint = QuizletBlue
                            )
                        }
                    }
                }
            }
        }
    }
}
