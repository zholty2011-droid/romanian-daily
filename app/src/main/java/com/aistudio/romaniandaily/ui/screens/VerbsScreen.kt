package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.AppLanguage
import com.aistudio.romaniandaily.data.model.VerbConjugation
import com.aistudio.romaniandaily.data.model.VerbTense
import com.aistudio.romaniandaily.data.repository.VerbsData
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.components.VerbWriteDrill
import com.aistudio.romaniandaily.ui.components.VerbWriteDrillActionDock
import com.aistudio.romaniandaily.ui.components.VerbWriteTask
import com.aistudio.romaniandaily.ui.components.rememberVerbWriteDrillState
import com.aistudio.romaniandaily.ui.theme.*
import kotlin.random.Random

private enum class VerbFilterMode { ALL, LEARNED, UNLEARNED }

private data class VerbQuizQuestion(
    val verb: VerbConjugation,
    val pronounIndex: Int,
    val tense: VerbTense,
    val correctAnswer: String,
    val options: List<String>
)

@Composable
fun VerbsScreen(
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    currentLanguage: AppLanguage = AppLanguage.ROMANIAN,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Справочник, 1 = Тренажёр, 2 = Письмо
    var searchQuery by remember { mutableStateOf("") }
    var selectedTense by remember { mutableStateOf(VerbTense.PRESENT) }
    var filterCategory by remember { mutableIntStateOf(0) } // 0 = Все, 1 = Выученные, 2 = На изучении

    val allVerbs = remember(currentLanguage) { VerbsData.getVerbs(currentLanguage) }

    // Persistent learned verbs state
    var learnedVerbs by remember(currentLanguage) {
        mutableStateOf(VerbsData.getLearnedVerbs(context, currentLanguage))
    }

    // Quiz & writing filter mode (ALL / LEARNED / UNLEARNED)
    var trainingVerbFilter by remember { mutableStateOf(VerbFilterMode.ALL) }
    var quizSeed by remember { mutableIntStateOf(0) }

    val quizQuestions = remember(quizSeed, trainingVerbFilter, currentLanguage) {
        val pool = when (trainingVerbFilter) {
            VerbFilterMode.ALL -> allVerbs
            VerbFilterMode.LEARNED -> allVerbs.filter { learnedVerbs.contains(it.infinitive) }
            VerbFilterMode.UNLEARNED -> allVerbs.filter { !learnedVerbs.contains(it.infinitive) }
        }
        if (pool.isEmpty()) emptyList() else generateQuizQuestions(pool, currentLanguage)
    }

    // Письмо: до 10 случайных форм (глагол × время × лицо)
    var writeTense by remember { mutableStateOf<VerbTense?>(null) }
    var writeSeed by remember { mutableIntStateOf(0) }
    val writeTasks = remember(writeSeed, writeTense, trainingVerbFilter, currentLanguage) {
        val pool = when (trainingVerbFilter) {
            VerbFilterMode.ALL -> allVerbs
            VerbFilterMode.LEARNED -> allVerbs.filter { learnedVerbs.contains(it.infinitive) }
            VerbFilterMode.UNLEARNED -> allVerbs.filter { !learnedVerbs.contains(it.infinitive) }
        }
        generateWriteTasks(pool, writeTense)
    }

    // Quiz state
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswered by remember { mutableStateOf(false) }

    val allVerbsCount = allVerbs.size
    val learnedCount = remember(allVerbs, learnedVerbs) {
        allVerbs.count { learnedVerbs.contains(it.infinitive) }
    }
    val learnedProgress = if (allVerbsCount > 0) learnedCount.toFloat() / allVerbsCount else 0f

    fun resetQuizForFilter(mode: VerbFilterMode) {
        trainingVerbFilter = mode
        currentQuestionIndex = 0
        score = 0
        selectedOption = null
        isAnswered = false
        quizSeed++
        writeSeed++
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        TopBackButton(onBack = onBack)

        Spacer(modifier = Modifier.height(4.dp))

        // Compact Header: Title and counter badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Спряжение глаголов",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$allVerbsCount важнейших глаголов с примерами",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Surface(
                shape = CircleShape,
                color = GoodGreenSoftLight,
                border = BorderStroke(1.dp, GoodGreenLight.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoodGreenLight, modifier = Modifier.size(13.dp))
                    Text(
                        text = "$learnedCount/$allVerbsCount",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoodGreenLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Compact segmented tabs: Справочник / Тренажёр
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selectedTab == 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedTab = 0 }
                    .testTag("tab_verbs_table")
            ) {
                Text(
                    text = "📖 Справочник (${allVerbsCount})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedTab == 0) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selectedTab == 1) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedTab = 1 }
                    .testTag("tab_verbs_quiz")
            ) {
                Text(
                    text = "🎯 Тренажёр форм",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedTab == 1) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selectedTab == 2) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedTab = 2 }
                    .testTag("tab_verbs_write")
            ) {
                Text(
                    text = "✍️ Письмо",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedTab == 2) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (selectedTab == 0) {
            val filteredVerbs = remember(searchQuery, filterCategory, learnedVerbs, allVerbs) {
                allVerbs.filter { verb ->
                    val matchesSearch = if (searchQuery.isBlank()) true else {
                        verb.infinitive.contains(searchQuery, ignoreCase = true) ||
                        verb.translation.contains(searchQuery, ignoreCase = true)
                    }
                    val matchesCategory = when (filterCategory) {
                        1 -> learnedVerbs.contains(verb.infinitive)
                        2 -> !learnedVerbs.contains(verb.infinitive)
                        else -> true
                    }
                    matchesSearch && matchesCategory
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header item: Overall learned progress bar
                item(key = "header_progress") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Выучено глаголов:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$learnedCount из $allVerbsCount (${(learnedProgress * 100).toInt()}%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { learnedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                            color = if (learnedProgress >= 0.7f) GoodGreenLight else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )
                    }
                }

                // Header item: Tense Selector
                item(key = "header_tenses") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VerbTense.values().forEach { tense ->
                            val isSelected = selectedTense == tense
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedTense = tense }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = tense.getTitle(currentLanguage),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = tense.titleRu,
                                        fontSize = 9.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Header item: Search input & Filter Chips
                item(key = "header_search_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Поиск (a fi, haben, делать)...", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Очистить", modifier = Modifier.size(14.dp))
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_verb_search"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = filterCategory == 0,
                                onClick = { filterCategory = 0 },
                                label = { Text("Все ($allVerbsCount)", fontSize = 11.sp) },
                                modifier = Modifier.testTag("chip_verbs_all")
                            )
                            FilterChip(
                                selected = filterCategory == 1,
                                onClick = { filterCategory = 1 },
                                label = { Text("Выученные ($learnedCount)", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(13.dp)) },
                                modifier = Modifier.testTag("chip_verbs_learned")
                            )
                            FilterChip(
                                selected = filterCategory == 2,
                                onClick = { filterCategory = 2 },
                                label = { Text("На изучении (${allVerbsCount - learnedCount})", fontSize = 11.sp) },
                                modifier = Modifier.testTag("chip_verbs_learning")
                            )
                        }
                    }
                }

                if (filteredVerbs.isEmpty()) {
                    item(key = "empty_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (filterCategory == 1) "Вы пока не отметили ни один глагол как выученный.\nНажмите «Выучить» на любой карточке!"
                                else "Ничего не найдено по вашему запросу",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(filteredVerbs, key = { it.infinitive }) { verb ->
                        val isLearned = learnedVerbs.contains(verb.infinitive)
                        VerbCard(
                            verb = verb,
                            tense = selectedTense,
                            isLearned = isLearned,
                            currentLanguage = currentLanguage,
                            onToggleLearned = {
                                learnedVerbs = VerbsData.toggleVerbLearned(context, verb.infinitive, currentLanguage)
                            },
                            onSpeak = onSpeak
                        )
                    }
                }
            }
        } else if (selectedTab == 1) {
            // Practice Quiz tab
            if (quizQuestions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VerbTrainingFilterRow(
                        selectedMode = trainingVerbFilter,
                        allCount = allVerbsCount,
                        learnedCount = learnedCount,
                        testTagPrefix = "verb_quiz_filter",
                        onSelectMode = { mode ->
                            if (mode != trainingVerbFilter) resetQuizForFilter(mode)
                        }
                    )
                    VerbFilterEmptyState(
                        mode = trainingVerbFilter,
                        onOpenDictionary = {
                            filterCategory = if (trainingVerbFilter == VerbFilterMode.LEARNED) 0 else 1
                            selectedTab = 0
                        },
                        onTrainAll = { resetQuizForFilter(VerbFilterMode.ALL) }
                    )
                }
            } else if (currentQuestionIndex < quizQuestions.size) {
                val q = quizQuestions[currentQuestionIndex]
                val pronouns = VerbsData.getPronouns(currentLanguage)
                val pronounRo = pronouns.getOrElse(q.pronounIndex) { "" }
                val pronounRu = VerbsData.pronounsRu.getOrElse(q.pronounIndex) { "" }
                val isVerbLearned = learnedVerbs.contains(q.verb.infinitive)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val quizScrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(quizScrollState),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Header info & mode filter
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Вопрос ${currentQuestionIndex + 1} из ${quizQuestions.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Правильно: $score",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppPalette.success
                            )
                        }

                        // Filter option for quiz (All / Learned / Unlearned)
                        VerbTrainingFilterRow(
                            selectedMode = trainingVerbFilter,
                            allCount = allVerbsCount,
                            learnedCount = learnedCount,
                            testTagPrefix = "verb_quiz_filter",
                            onSelectMode = { mode ->
                                if (mode != trainingVerbFilter) resetQuizForFilter(mode)
                            }
                        )

                        // Question Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = q.tense.getTitle(currentLanguage) + " (" + q.tense.titleRu + ")",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }

                                    if (isVerbLearned) {
                                        Surface(
                                            shape = CircleShape,
                                            color = GoodGreenSoftLight
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = GoodGreenLight, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Выучен", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoodGreenLight)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "$pronounRo + ${q.verb.infinitive}",
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "$pronounRu + ${q.verb.translation}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Выберите форму глагола:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Options
                        q.options.forEach { opt ->
                            val isPicked = selectedOption == opt
                            val isCorrectOpt = opt == q.correctAnswer

                            val bgColor = when {
                                isAnswered && isCorrectOpt -> GoodGreenSoftLight
                                isAnswered && isPicked && !isCorrectOpt -> BadRedSoftLight
                                else -> MaterialTheme.colorScheme.surface
                            }

                            val borderColor = when {
                                isAnswered && isCorrectOpt -> GoodGreenLight
                                isAnswered && isPicked && !isCorrectOpt -> BadRedLight
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isAnswered) {
                                        selectedOption = opt
                                        isAnswered = true
                                        if (opt == q.correctAnswer) {
                                            score++
                                        }
                                        onSpeak("$pronounRo $opt")
                                    }
                                    .testTag("verb_option_$opt")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$pronounRo $opt",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isAnswered && isCorrectOpt -> GoodGreenLight
                                            isAnswered && isPicked && !isCorrectOpt -> BadRedLight
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )

                                    if (isAnswered) {
                                        if (isCorrectOpt) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = GoodGreenLight)
                                        } else if (isPicked) {
                                            Icon(Icons.Default.Close, contentDescription = null, tint = BadRedLight)
                                        }
                                    }
                                }
                            }
                        }

                        // Toggle verb learned status right during quiz after answering
                        if (isAnswered) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isVerbLearned) AppPalette.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable {
                                        learnedVerbs = VerbsData.setVerbLearned(
                                            context = context,
                                            infinitive = q.verb.infinitive,
                                            learned = !isVerbLearned,
                                            lang = currentLanguage
                                        )
                                    }
                                    .testTag("btn_mark_learned_in_quiz")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (isVerbLearned) Icons.Default.CheckCircle else Icons.Outlined.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = if (isVerbLearned) AppPalette.success else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isVerbLearned) {
                                            "«${q.verb.infinitive}» выучен · убрать из выученных"
                                        } else {
                                            "Отметить «${q.verb.infinitive}» как выученный"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isVerbLearned) AppPalette.success else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Bottom Action Bar: Always docked and visible without overflowing
                    Surface(
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isAnswered) {
                                    selectedOption = null
                                    isAnswered = false
                                    currentQuestionIndex++
                                }
                            },
                            enabled = isAnswered,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_verb_next")
                        ) {
                            Text(
                                text = if (isAnswered) "Следующий вопрос" else "Выберите ответ выше",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // Completed
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🎉 Тренировка завершена!",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Правильно: $score из ${quizQuestions.size}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Всего выучено: $learnedCount из $allVerbsCount глаголов",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            currentQuestionIndex = 0
                            score = 0
                            selectedOption = null
                            isAnswered = false
                            quizSeed++
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Пройти ещё раз")
                    }
                }
            }
        } else {
            // Письмо: набрать форму глагола по памяти
            val writeScroll = rememberScrollState()
            val writePronouns = remember(currentLanguage) { VerbsData.getPronouns(currentLanguage) }
            if (writeTasks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VerbTrainingFilterRow(
                        selectedMode = trainingVerbFilter,
                        allCount = allVerbsCount,
                        learnedCount = learnedCount,
                        testTagPrefix = "verb_write_filter",
                        onSelectMode = { mode ->
                            if (mode != trainingVerbFilter) resetQuizForFilter(mode)
                        }
                    )
                    VerbFilterEmptyState(
                        mode = trainingVerbFilter,
                        onOpenDictionary = {
                            filterCategory = if (trainingVerbFilter == VerbFilterMode.LEARNED) 0 else 1
                            selectedTab = 0
                        },
                        onTrainAll = { resetQuizForFilter(VerbFilterMode.ALL) }
                    )
                }
            } else {
                val writeDrillState = rememberVerbWriteDrillState(
                    tasks = writeTasks,
                    pronouns = writePronouns,
                    onSpeak = onSpeak
                )
                LaunchedEffect(writeDrillState.index) {
                    writeScroll.scrollTo(0)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(writeScroll),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf<VerbTense?>(null, VerbTense.PRESENT, VerbTense.PERFECT_COMPUS, VerbTense.VIITOR).forEach { t ->
                            FilterChip(
                                selected = writeTense == t,
                                onClick = { writeTense = t; writeSeed++ },
                                label = { Text(t?.titleRo ?: "Все времена", fontSize = 11.sp) }
                            )
                        }
                    }
                    VerbTrainingFilterRow(
                        selectedMode = trainingVerbFilter,
                        allCount = allVerbsCount,
                        learnedCount = learnedCount,
                        testTagPrefix = "verb_write_filter",
                        onSelectMode = { mode ->
                            if (mode != trainingVerbFilter) resetQuizForFilter(mode)
                        }
                    )
                    VerbWriteDrill(
                        state = writeDrillState,
                        onSpeak = onSpeak,
                        onRestart = { writeSeed++ },
                        showVerbName = true,
                        showInlineActionDock = false
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                VerbWriteDrillActionDock(
                    state = writeDrillState,
                    onRestart = { writeSeed++ }
                )
            }
        }
    }
}

@Composable
private fun VerbCard(
    verb: VerbConjugation,
    tense: VerbTense,
    isLearned: Boolean,
    currentLanguage: AppLanguage,
    onToggleLearned: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val forms = when (tense) {
        VerbTense.PRESENT -> verb.present
        VerbTense.PERFECT_COMPUS -> verb.perfectCompus
        VerbTense.VIITOR -> verb.viitor
    }
    val pronouns = VerbsData.getPronouns(currentLanguage)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (isLearned) 1.5.dp else 1.dp,
            if (isLearned) GoodGreenLight.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        ),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Top Row: Verb name + translation + actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = verb.infinitive,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isLearned) {
                            Surface(
                                shape = CircleShape,
                                color = GoodGreenSoftLight
                            ) {
                                Text(
                                    text = "Выучен",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoodGreenLight,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = verb.translation,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Mark as learned toggle button
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isLearned) GoodGreenSoftLight else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (isLearned) GoodGreenLight else Color.Transparent),
                        modifier = Modifier
                            .clickable { onToggleLearned() }
                            .testTag("btn_toggle_learned_${verb.infinitive}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (isLearned) Icons.Default.CheckCircle else Icons.Outlined.CheckCircleOutline,
                                contentDescription = if (isLearned) "Выучен" else "Отметить как выученный",
                                tint = if (isLearned) GoodGreenLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isLearned) "Выучен" else "Выучить",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLearned) GoodGreenLight else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // TTS audio button
                    IconButton(
                        onClick = {
                            val fullConjugation = forms.mapIndexed { idx, f -> "${pronouns.getOrElse(idx) { "" }} $f" }.joinToString(", ")
                            onSpeak(fullConjugation)
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Озвучить всё спряжение",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2-Column Conjugation Grid (Left: 0,1,2 Singular, Right: 3,4,5 Plural)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Left: Singular
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0..2) {
                        if (i < forms.size) {
                            val pro = pronouns.getOrElse(i) { "" }
                            val form = forms[i]
                            val proRu = VerbsData.pronounsRu.getOrElse(i) { "" }
                            VerbFormCell(
                                pronoun = pro,
                                form = form,
                                pronounRu = proRu,
                                onClick = { onSpeak("$pro $form") }
                            )
                        }
                    }
                }

                // Right: Plural
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 3..5) {
                        if (i < forms.size) {
                            val pro = pronouns.getOrElse(i) { "" }
                            val form = forms[i]
                            val proRu = VerbsData.pronounsRu.getOrElse(i) { "" }
                            VerbFormCell(
                                pronoun = pro,
                                form = form,
                                pronounRu = proRu,
                                onClick = { onSpeak("$pro $form") }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Contextual example (compact)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSpeak(verb.exampleRo) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = verb.exampleRo,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = verb.exampleRu,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Озвучить пример",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(15.dp)
                            .padding(start = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VerbFormCell(
    pronoun: String,
    form: String,
    pronounRu: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Text(
                    text = pronoun,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = form,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = pronounRu,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun VerbTrainingFilterRow(
    selectedMode: VerbFilterMode,
    allCount: Int,
    learnedCount: Int,
    testTagPrefix: String,
    onSelectMode: (VerbFilterMode) -> Unit
) {
    val unlearnedCount = (allCount - learnedCount).coerceAtLeast(0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChip(
            selected = selectedMode == VerbFilterMode.ALL,
            onClick = { onSelectMode(VerbFilterMode.ALL) },
            label = { Text("Все ($allCount)", fontSize = 11.sp) },
            modifier = Modifier.testTag("${testTagPrefix}_all")
        )
        FilterChip(
            selected = selectedMode == VerbFilterMode.LEARNED,
            onClick = { onSelectMode(VerbFilterMode.LEARNED) },
            label = { Text("Выученные ($learnedCount)", fontSize = 11.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
            },
            modifier = Modifier.testTag("${testTagPrefix}_learned")
        )
        FilterChip(
            selected = selectedMode == VerbFilterMode.UNLEARNED,
            onClick = { onSelectMode(VerbFilterMode.UNLEARNED) },
            label = { Text("Невыученные ($unlearnedCount)", fontSize = 11.sp) },
            modifier = Modifier.testTag("${testTagPrefix}_unlearned")
        )
    }
}

@Composable
private fun VerbFilterEmptyState(
    mode: VerbFilterMode,
    onOpenDictionary: () -> Unit,
    onTrainAll: () -> Unit
) {
    val isLearnedMode = mode == VerbFilterMode.LEARNED
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isLearnedMode) Icons.Outlined.CheckCircleOutline else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (isLearnedMode) MaterialTheme.colorScheme.primary else AppPalette.success,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = if (isLearnedMode) {
                    "Пока нет выученных глаголов"
                } else {
                    "Все глаголы уже выучены!"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                text = if (isLearnedMode) {
                    "Откройте «Справочник» и нажмите «Выучить» на нужных глаголах — тогда их можно будет тренировать отдельно."
                } else {
                    "Вы отметили все глаголы как выученные. Можно закрепить их в режиме «Выученные» или тренировать все подряд."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onOpenDictionary,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_verb_empty_open_dict")
            ) {
                Text("Открыть справочник", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onTrainAll,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_verb_empty_train_all")
            ) {
                Text("Тренировать все глаголы", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun generateWriteTasks(
    pool: List<VerbConjugation>,
    selectedTense: VerbTense?,
    targetCount: Int = 10
): List<VerbWriteTask> {
    if (pool.isEmpty()) return emptyList()
    val maxTasks = minOf(targetCount, pool.size * 3)
    val usedKeys = mutableSetOf<Triple<String, VerbTense, Int>>()
    val tasks = mutableListOf<VerbWriteTask>()
    val tenses = if (selectedTense != null) listOf(selectedTense) else VerbTense.values().toList()

    // Pass through shuffled pool repeatedly until target reached or combinations exhausted
    var pass = 0
    while (tasks.size < maxTasks && pass < 6) {
        pass++
        for (verb in pool.shuffled()) {
            if (tasks.size >= maxTasks) break
            var attempt = 0
            while (attempt < 10) {
                attempt++
                val tense = tenses.random()
                val person = Random.nextInt(6)
                val key = Triple(verb.infinitive, tense, person)
                if (key !in usedKeys) {
                    val candidate = VerbWriteTask(verb = verb, tense = tense, person = person)
                    if (candidate.form.isNotBlank()) {
                        usedKeys.add(key)
                        tasks.add(candidate)
                        break
                    }
                }
            }
        }
    }
    return tasks
}

private fun generateQuizQuestions(
    pool: List<VerbConjugation>,
    language: AppLanguage = AppLanguage.ROMANIAN
): List<VerbQuizQuestion> {
    if (pool.isEmpty()) return emptyList()
    val list = mutableListOf<VerbQuizQuestion>()
    val usedKeys = mutableSetOf<Triple<String, VerbTense, Int>>()
    val allVerbs = VerbsData.getVerbs(language)
    val targetCount = minOf(15, pool.size * 4)

    var pass = 0
    while (list.size < targetCount && pass < 6) {
        pass++
        for (verb in pool.shuffled()) {
            if (list.size >= targetCount) break
            var pickedTense = VerbTense.values().random()
            var pickedPerson = Random.nextInt(6)
            var found = false
            var attempt = 0
            while (attempt < 12 && !found) {
                attempt++
                val t = VerbTense.values().random()
                val p = Random.nextInt(6)
                if (Triple(verb.infinitive, t, p) !in usedKeys) {
                    pickedTense = t
                    pickedPerson = p
                    found = true
                }
            }
            if (!found) continue
            usedKeys.add(Triple(verb.infinitive, pickedTense, pickedPerson))

            val correct = when (pickedTense) {
                VerbTense.PRESENT -> verb.present[pickedPerson]
                VerbTense.PERFECT_COMPUS -> verb.perfectCompus[pickedPerson]
                VerbTense.VIITOR -> verb.viitor[pickedPerson]
            }

            // Wrong options from other forms of same verb or other verbs
            val otherForms = when (pickedTense) {
                VerbTense.PRESENT -> verb.present.filter { it != correct }
                VerbTense.PERFECT_COMPUS -> verb.perfectCompus.filter { it != correct }
                VerbTense.VIITOR -> verb.viitor.filter { it != correct }
            }
            val distractors = otherForms.shuffled().take(3).toMutableList()
            var guard = 0
            while (distractors.size < 3 && guard < 40) {
                guard++
                val randomOther = allVerbs.random().present.random()
                if (randomOther != correct && !distractors.contains(randomOther)) {
                    distractors.add(randomOther)
                }
            }

            val options = (distractors + correct).shuffled()
            list.add(VerbQuizQuestion(verb, pickedPerson, pickedTense, correct, options))
        }
    }
    return list
}
