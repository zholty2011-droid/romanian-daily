package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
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
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.data.repository.NaturalThemeDay
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import com.aistudio.romaniandaily.ui.components.DualSpeedAudioBar
import com.aistudio.romaniandaily.ui.components.NaturalThemeCard
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.SentenceWordFormsSection
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.components.WordFormsPanel
import com.aistudio.romaniandaily.ui.theme.*

@Composable
fun NaturalLessonScreen(
    lesson: NaturalLesson,
    stories: List<NaturalStory>,
    onSpeakNormal: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    onRecordAttempt: (skill: SkillType, itemId: String, isCorrect: Boolean, contextTag: String) -> Unit,
    onSaveProgress: (lessonId: String, completedSteps: Int, totalSteps: Int, isCompleted: Boolean, scorePct: Int) -> Unit,
    onBack: () -> Unit,
    stepTitlePrefix: String? = null,
    onFinishStep: (() -> Unit)? = null,
    onSkipStep: (() -> Unit)? = null,
    finishButtonText: String = "Вернуться к урокам",
    theme: NaturalThemeDay? = null,
    modifier: Modifier = Modifier
) {
    val steps = lesson.steps
    if (steps.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            TopBackButton(onBack = onBack, onSkip = onSkipStep)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("В этом уроке пока нет шагов.")
                Button(
                    onClick = { onFinishStep?.invoke() ?: onBack() },
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (onFinishStep != null) finishButtonText else "Назад")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        return
    }

    val lessonKey = "${lesson.lessonId}_${steps.firstOrNull()?.stepId ?: ""}_${steps.size}"
    var currentIndex by remember(lessonKey) { mutableIntStateOf(0) }
    var isLessonFinished by remember(lessonKey) { mutableStateOf(false) }
    var finishedEarly by remember(lessonKey) { mutableStateOf(false) }
    var autoPlayAudio by remember(lessonKey) { mutableStateOf(true) }
    var showTranslation by remember(lessonKey, currentIndex) { mutableStateOf(false) }
    var showGrammarNote by remember(lessonKey, currentIndex) { mutableStateOf(false) }
    var showFullStoryLines by remember(lessonKey, currentIndex) { mutableStateOf(false) }
    var showWordForms by remember(lessonKey, currentIndex) { mutableStateOf(false) }
    var showIntro by remember(lessonKey) { mutableStateOf(true) }

    var selectedOptionId by remember(lessonKey, currentIndex) { mutableStateOf<String?>(null) }
    var optionWasCorrect by remember(lessonKey, currentIndex) { mutableStateOf<Boolean?>(null) }
    var oralPracticed by remember(lessonKey, currentIndex) { mutableStateOf(false) }
    var selectedStoryAnswers by remember(lessonKey, currentIndex) { mutableStateOf<Map<Int, Int>>(emptyMap()) }

    var interactiveTotal by remember(lessonKey) { mutableIntStateOf(0) }
    var interactiveCorrect by remember(lessonKey) { mutableIntStateOf(0) }

    val scrollState = rememberScrollState()

    LaunchedEffect(lessonKey, currentIndex, autoPlayAudio, isLessonFinished) {
        if (autoPlayAudio && !isLessonFinished && currentIndex in steps.indices) {
            onSpeakNormal(steps[currentIndex].romanianText)
        }
    }

    fun completeAndExit(early: Boolean) {
        val doneSteps = if (early) currentIndex.coerceAtLeast(1) else steps.size
        val scorePct = if (interactiveTotal > 0) (interactiveCorrect * 100) / interactiveTotal else 100
        onSaveProgress(lesson.lessonId, doneSteps, steps.size, !early, scorePct)
        finishedEarly = early
        isLessonFinished = true
    }

    fun advanceToNext() {
        val next = currentIndex + 1
        val scorePct = if (interactiveTotal > 0) (interactiveCorrect * 100) / interactiveTotal else 100
        if (next >= steps.size) {
            onSaveProgress(lesson.lessonId, steps.size, steps.size, true, scorePct)
            finishedEarly = false
            isLessonFinished = true
        } else {
            onSaveProgress(lesson.lessonId, next, steps.size, false, scorePct)
            currentIndex = next
        }
    }

    if (isLessonFinished) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = if (finishedEarly) "🌿" else "🎉", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = when {
                    theme != null -> "Урок ${theme.part} из ${theme.partsTotal} пройден!"
                    onFinishStep != null -> "Этап пройден!"
                    finishedEarly -> "Занятие завершено раньше"
                    else -> "Урок ${lesson.lessonId} пройден!"
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when {
                    theme != null && theme.part < theme.partsTotal ->
                        "Тема «${theme.baseLesson.title}»: «${theme.partTitleRu}» готово. " +
                            "В следующий день — урок ${theme.part + 1}: «${com.aistudio.romaniandaily.data.repository.NaturalThemes.PART_TITLES[theme.part]}»."
                    theme != null ->
                        "Тема «${theme.baseLesson.title}» пройдена полностью! В следующий день начнётся новая тема."
                    onFinishStep != null -> "Вы прошли «${lesson.title}» (${steps.size} шагов)."
                    finishedEarly -> "Прогресс сохранён без штрафов. Вы можете продолжить в удобное время."
                    else -> "Отличная работа! Материал добавлен в расписание интервального повторения."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { onFinishStep?.invoke() ?: onBack() },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_lesson_done_back")
            ) {
                Text(finishButtonText, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val step = steps[currentIndex]
    val linkedStory = remember(step.storyId, stories) {
        if (step.storyId.isNotEmpty()) stories.find { it.storyId == step.storyId } else null
    }
    val storyQuestions = linkedStory?.questions.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        TopBackButton(
            onBack = onBack,
            title = "${stepTitlePrefix ?: lesson.lessonId} • Шаг ${currentIndex + 1}/${steps.size}",
            onSkip = onSkipStep ?: { completeAndExit(early = true) },
            skipText = if (onSkipStep != null) "Пропустить" else "Завершить раньше"
        )

        Spacer(modifier = Modifier.height(8.dp))

        ProgressBar(progress = (currentIndex + 1).toFloat() / steps.size.toFloat())

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

        // Step badge, level & autoplay toggle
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
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = step.type.badgeRu.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = lesson.level.code,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = CircleShape,
                color = if (autoPlayAudio) AppPalette.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (autoPlayAudio) AppPalette.success.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .clickable { autoPlayAudio = !autoPlayAudio }
                    .testTag("btn_toggle_autoplay")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (autoPlayAudio) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = "Автоозвучка шагов",
                        tint = if (autoPlayAudio) AppPalette.success else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (autoPlayAudio) "Автозвук ВКЛ" else "Автозвук ВЫКЛ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (autoPlayAudio) AppPalette.success else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Карточка темы — на первом шаге урока
        if (theme != null && currentIndex == 0) {
            NaturalThemeCard(theme = theme, onSpeak = onSpeakNormal)
        }

        // Короткое объяснение этапа — на первом шаге, пока не закрыли
        if (currentIndex == 0 && showIntro) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("natural_intro")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Как проходить этот этап",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = (if (theme != null) "Каждая тема идёт ${theme.partsTotal} дня: знакомство, примеры из жизни и закрепление. " else "") +
                            "Сегодня ${steps.size} шагов. " +
                            "Слушайте фразу (🐢 — медленно) и старайтесь понять смысл по картинке и знакомым словам. " +
                            "Перевод можно открыть кнопкой «Показать перевод». " +
                            "На каждом шаге сверху написано, что нужно сделать.",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    TextButton(
                        onClick = { showIntro = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            "Понятно",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Что делать на этом шаге — простыми словами
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("natural_task")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Задание",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = naturalTaskText(step.type),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                val hint = cleanNaturalHint(step.instructionRu)
                if (hint.isNotEmpty()) {
                    Text(
                        text = hint,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Core Scene & Phrase Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = step.sceneEmoji, fontSize = 44.sp)

                if (step.sceneTitleRu.isNotEmpty()) {
                    Text(
                        text = step.sceneTitleRu,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // For RECOGNIZE_CONTEXT / TPR_ACTION, keep the Romanian text prominent for listening + reading
                Text(
                    text = step.romanianText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    lineHeight = 29.sp
                )

                val stepNounForms = remember(step.romanianText) {
                    RomanianWordForms.getForms(step.romanianText)?.takeIf { it.kind != "verb" }
                }
                // Формы слов — по кнопке, чтобы задание и варианты ответа были видны сразу
                TextButton(
                    onClick = { showWordForms = !showWordForms },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("btn_toggle_word_forms")
                ) {
                    Text(
                        text = if (showWordForms) "Скрыть формы слов ▲" else "Формы слов ▼",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AnimatedVisibility(visible = showWordForms) {
                    if (stepNounForms != null) {
                        WordFormsPanel(
                            forms = stepNounForms,
                            onSpeak = onSpeakNormal
                        )
                    } else {
                        SentenceWordFormsSection(
                            sentence = step.romanianText,
                            onSpeak = onSpeakNormal,
                            includeVerbs = false
                        )
                    }
                }

                DualSpeedAudioBar(
                    onSpeakNormal = { onSpeakNormal(step.romanianText) },
                    onSpeakSlow = { onSpeakSlow(step.romanianText) }
                )

                // On-demand translation (hidden by default per Section 16.2)
                TextButton(
                    onClick = { showTranslation = !showTranslation },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_toggle_translation")
                ) {
                    Icon(
                        imageVector = if (showTranslation) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showTranslation) "Скрыть перевод" else "Показать перевод",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showTranslation) "Скрыть перевод" else "Показать перевод",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                AnimatedVisibility(visible = showTranslation) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = step.translationRu,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Interactive Activity by Step Type
        when (step.type) {
            NaturalStepType.TPR_ACTION, NaturalStepType.RECOGNIZE_CONTEXT -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    step.options.forEach { opt ->
                        val isSelected = selectedOptionId == opt.id
                        val bgColor = when {
                            isSelected && opt.isCorrect -> AppPalette.successContainer
                            isSelected && !opt.isCorrect -> AppPalette.dangerContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val borderColor = when {
                            isSelected && opt.isCorrect -> AppPalette.success
                            isSelected && !opt.isCorrect -> AppPalette.danger
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(1.5.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clickable {
                                    if (optionWasCorrect != true) {
                                        selectedOptionId = opt.id
                                        optionWasCorrect = opt.isCorrect
                                        interactiveTotal++
                                        if (opt.isCorrect) interactiveCorrect++
                                        val skill = if (step.type == NaturalStepType.TPR_ACTION) {
                                            SkillType.COMPREHENSION
                                        } else {
                                            SkillType.VOCABULARY
                                        }
                                        onRecordAttempt(skill, step.stepId, opt.isCorrect, lesson.topicId)
                                    }
                                }
                                .testTag("natural_option_${opt.id}")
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (opt.emoji.isNotEmpty()) {
                                        Text(text = opt.emoji, fontSize = 22.sp)
                                    }
                                    Text(
                                        text = opt.labelRu,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (isSelected && opt.isCorrect) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Верно",
                                        tint = AppPalette.success
                                    )
                                }
                            }
                        }
                    }

                    if (optionWasCorrect == false) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Спокойная подсказка: не торопитесь. Прослушайте медленную версию и обратите внимание на смысл сцены.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                                OutlinedButton(
                                    onClick = {
                                        onSpeakSlow(step.romanianText)
                                        showGrammarNote = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_scaffolding_slow_hint")
                                ) {
                                    Text(
                                        text = "🐢 Медленное аудио + пояснение",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            NaturalStepType.SPEAK_REPEAT -> {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Повторите фразу вслух без спешки. Если сейчас неудобно говорить — можно спокойно пропустить устную практику.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                oralPracticed = true
                                onRecordAttempt(SkillType.PRONUNCIATION, step.stepId, true, lesson.topicId)
                                advanceToNext()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppPalette.success,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_oral_practiced")
                        ) {
                            Text("Повторил(а) вслух — далее", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { advanceToNext() },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_skip_oral")
                        ) {
                            Text("Пропустить устную практику", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            NaturalStepType.STORY -> {
                if (linkedStory != null) {
                    val fullStoryText = remember(linkedStory) {
                        linkedStory.lines.joinToString(" ") { it.ro }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ИСТОРИЯ ЦЕЛИКОМ (${linkedStory.lines.size} РЕПЛИК)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.8.sp
                                )
                                TextButton(
                                    onClick = { showFullStoryLines = !showFullStoryLines },
                                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                                ) {
                                    Text(
                                        text = if (showFullStoryLines) "Свернуть строки ▲" else "Разбор по строкам ▼",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            DualSpeedAudioBar(
                                onSpeakNormal = { onSpeakNormal(fullStoryText) },
                                onSpeakSlow = { onSpeakSlow(fullStoryText) },
                                normalLabel = "Вся история",
                                slowLabel = "Медленно"
                            )

                            AnimatedVisibility(visible = showFullStoryLines) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    linkedStory.lines.forEach { line ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onSpeakNormal(line.ro) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (line.emoji.isNotEmpty()) {
                                                    Text(text = line.emoji, fontSize = 18.sp)
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = line.ro,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (showTranslation) {
                                                        Text(
                                                            text = line.ru,
                                                            fontSize = 12.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = "Озвучить строку",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    storyQuestions.forEachIndexed { qIndex, storyQuestion ->
                        val selectedOpt = selectedStoryAnswers[qIndex]
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "ПРОВЕРКА ПОНИМАНИЯ (${qIndex + 1}/${storyQuestions.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = storyQuestion.questionRu,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                storyQuestion.options.forEachIndexed { idx, optText ->
                                    val isSel = selectedOpt == idx
                                    val isCorr = idx == storyQuestion.correctIndex
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isSel && isCorr -> AppPalette.successContainer
                                            isSel && !isCorr -> AppPalette.dangerContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        },
                                        border = BorderStroke(
                                            1.2.dp,
                                            when {
                                                isSel && isCorr -> AppPalette.success
                                                isSel && !isCorr -> AppPalette.danger
                                                else -> Color.Transparent
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (selectedOpt == null) {
                                                    selectedStoryAnswers = selectedStoryAnswers + (qIndex to idx)
                                                    interactiveTotal++
                                                    if (isCorr) interactiveCorrect++
                                                    onRecordAttempt(SkillType.COMPREHENSION, storyQuestion.id, isCorr, lesson.topicId)
                                                } else if (selectedOpt != storyQuestion.correctIndex) {
                                                    selectedStoryAnswers = selectedStoryAnswers + (qIndex to idx)
                                                }
                                            }
                                            .testTag("story_q_${qIndex}_opt_$idx")
                                    ) {
                                        Text(
                                            text = optText,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                                if (selectedOpt != null && storyQuestion.explanationRu.isNotEmpty()) {
                                    Text(
                                        text = storyQuestion.explanationRu,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            NaturalStepType.LISTEN_SCENE, NaturalStepType.PHRASE_EXPANSION -> {
                // Passive/comprehensible input confirmation
            }
        }

        // Short Grammar Note (after comprehension, per Section 1.2 #7)
        if (step.grammarNoteRu.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showGrammarNote = !showGrammarNote }
                    .testTag("btn_grammar_note")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (showGrammarNote) "💡 Короткое пояснение ▲" else "💡 Показать пояснение конструкции ▼",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    AnimatedVisibility(visible = showGrammarNote) {
                        Text(
                            text = step.grammarNoteRu,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(top = 6.dp),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Fixed Bottom Next Step Button (except SPEAK_REPEAT which has explicit Done / Skip buttons)
        if (step.type != NaturalStepType.SPEAK_REPEAT) {
            Spacer(modifier = Modifier.height(8.dp))
            val needsCorrectSelection = (step.type == NaturalStepType.TPR_ACTION || step.type == NaturalStepType.RECOGNIZE_CONTEXT) && optionWasCorrect != true
            Button(
                onClick = {
                    if (step.type == NaturalStepType.LISTEN_SCENE) {
                        onRecordAttempt(SkillType.LISTENING, step.stepId, true, lesson.topicId)
                    } else if (step.type == NaturalStepType.PHRASE_EXPANSION) {
                        onRecordAttempt(SkillType.SPEAKING, step.stepId, true, lesson.topicId)
                    }
                    advanceToNext()
                },
                enabled = !needsCorrectSelection,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("btn_next_natural_step")
            ) {
                Text(
                    text = when {
                        needsCorrectSelection -> "Сначала выберите ответ выше ↑"
                        currentIndex == steps.lastIndex -> if (onFinishStep != null) "Завершить этап" else "Завершить урок"
                        else -> "Дальше"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** Что нужно сделать на шаге — одной фразой, без терминов. */
internal fun naturalTaskText(type: NaturalStepType): String = when (type) {
    NaturalStepType.LISTEN_SCENE ->
        "Послушайте фразу и постарайтесь понять смысл. Если непонятно — откройте перевод. Затем нажмите «Дальше»."
    NaturalStepType.TPR_ACTION ->
        "Послушайте просьбу на румынском и выберите ниже, что нужно сделать."
    NaturalStepType.RECOGNIZE_CONTEXT ->
        "Послушайте фразу и выберите ниже, что она значит."
    NaturalStepType.PHRASE_EXPANSION ->
        "Фраза стала длиннее. Послушайте, прочитайте её вслух и нажмите «Дальше»."
    NaturalStepType.STORY ->
        "Прослушайте историю («Вся история») и ответьте на вопросы под ней."
    NaturalStepType.SPEAK_REPEAT ->
        "Послушайте фразу и повторите её вслух. Потом нажмите зелёную кнопку внизу."
}

/** Подсказка из курса без методических терминов вроде «(метод TPR)». */
internal fun cleanNaturalHint(instruction: String): String =
    instruction.replace(Regex("\\s*\\((метод )?TPR\\)"), "").trim()

