package com.aistudio.romaniandaily.ui

import androidx.compose.foundation.BorderStroke
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.data.repository.CitizenshipData
import com.aistudio.romaniandaily.data.repository.RomanianRepository
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import com.aistudio.romaniandaily.data.repository.VerbsData
import com.aistudio.romaniandaily.ui.components.AppBottomNavigation
import com.aistudio.romaniandaily.ui.components.AppHeader
import com.aistudio.romaniandaily.ui.components.DailyStepper
import com.aistudio.romaniandaily.ui.components.IconBadge
import com.aistudio.romaniandaily.ui.components.PetArtwork
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.SpeakerButton
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.screens.*
import com.aistudio.romaniandaily.ui.theme.AppPalette
import com.aistudio.romaniandaily.ui.theme.RomanianDailyTheme
import com.aistudio.romaniandaily.util.TtsManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RomanianDailyApp(
    repository: RomanianRepository,
    ttsManager: TtsManager,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf("home") }

    // Repository states
    val currentLanguage by repository.currentLanguage.collectAsState()
    val words by repository.wordsFlow.collectAsState()
    val phrases by repository.phrasesFlow.collectAsState()
    val learnedIds by repository.learnedWordIds.collectAsState()
    val wrongIds by repository.wrongIds.collectAsState()
    val currentDay by repository.currentDay.collectAsState()
    val streak by repository.streak.collectAsState()
    val attempts by repository.attempts.collectAsState()
    val correct by repository.correct.collectAsState()
    val studyDays by repository.studyDays.collectAsState()

    // Romanian Naturally states
    val naturalLessons by repository.naturalLessonsFlow.collectAsState()
    val naturalStories by repository.naturalStoriesFlow.collectAsState()
    val phraseChains by repository.phraseChainsFlow.collectAsState()
    val activePackMeta by repository.activePackMetaFlow.collectAsState()
    val importedPacks by repository.importedPacksFlow.collectAsState()
    val skillMetrics by repository.skillMetricsFlow.collectAsState()
    val itemStates by repository.itemStatesFlow.collectAsState()
    val lessonProgress by repository.lessonProgressFlow.collectAsState()
    val naturalStudyItems by repository.naturalStudyItemsFlow.collectAsState()
    val detectedNaturalLevel by repository.detectedNaturalLevelFlow.collectAsState()
    val adaptiveRecommendation by repository.adaptiveRecommendation.collectAsState()
    val petState by repository.petState.collectAsState()
    val petBonusEvent by repository.petBonusEvent.collectAsState()
    var levelUpDialogEvent by remember { mutableStateOf<PetBonusEvent?>(null) }

    LaunchedEffect(petBonusEvent?.id) {
        val evt = petBonusEvent ?: return@LaunchedEffect
        if (evt.leveledUpTo != null) {
            levelUpDialogEvent = evt
        }
        delay(3000L)
        if (petBonusEvent?.id == evt.id) {
            repository.consumePetBonusEvent()
        }
    }

    val dueSrsCount = remember(words, repository.dueSrsWords()) {
        repository.dueSrsWords().size
    }

    val allDays = remember(words) {
        words.map { it.day }.distinct().sorted().ifEmpty { listOf(1) }
    }

    val dailyWords = remember(words, currentDay) {
        words.filter { it.day == currentDay }.ifEmpty { words.take(10) }
    }

    val dailyPhrases = remember(phrases, currentDay, allDays) {
        if (phrases.isEmpty()) {
            emptyList()
        } else {
            val totalDays = allDays.size.coerceAtLeast(1)
            val dayPos = allDays.indexOf(currentDay).let {
                if (it >= 0) it else ((currentDay - 1).coerceAtLeast(0) % totalDays)
            }
            val startIdx = (dayPos * phrases.size) / totalDays
            val endIdx = ((dayPos + 1) * phrases.size) / totalDays
            if (endIdx > startIdx) {
                phrases.subList(startIdx, endIdx)
            } else {
                listOf(phrases[dayPos % phrases.size])
            }
        }
    }

    val dailyNaturalLesson = remember(naturalLessons, currentDay, allDays) {
        if (naturalLessons.isEmpty()) {
            null
        } else {
            val totalDays = allDays.size.coerceAtLeast(1)
            val dayPos = allDays.indexOf(currentDay).let {
                if (it >= 0) it else ((currentDay - 1).coerceAtLeast(0) % totalDays)
            }
            val flatSteps = naturalLessons.flatMap { lesson ->
                lesson.steps.map { step -> lesson to step }
            }
            if (flatSteps.isEmpty()) {
                null
            } else {
                val startIdx = (dayPos * flatSteps.size) / totalDays
                val endIdx = ((dayPos + 1) * flatSteps.size) / totalDays
                val slice = if (endIdx > startIdx) {
                    flatSteps.subList(startIdx, endIdx)
                } else {
                    listOf(flatSteps[dayPos % flatSteps.size])
                }
                val primaryLesson = slice.first().first
                primaryLesson.copy(steps = slice.map { it.second })
            }
        }
    }

    // Dynamic practice state
    var quizItems by remember { mutableStateOf<List<QuizItem>>(emptyList()) }
    var isQuizRoToRu by remember { mutableStateOf(true) }
    var isExamMode by remember { mutableStateOf(false) }

    var writeWords by remember { mutableStateOf<List<Word>>(emptyList()) }
    var isWriteRussian by remember { mutableStateOf(false) }

    var cardsWords by remember { mutableStateOf<List<Word>>(emptyList()) }

    var exampleItems by remember { mutableStateOf<List<ExampleItem>>(emptyList()) }
    var examplesTitle by remember { mutableStateOf("Примеры дня") }

    var customStudyPhrases by remember { mutableStateOf<List<Phrase>>(emptyList()) }

    var activeNaturalLessonId by remember { mutableStateOf("A0_001") }
    var naturalReturnRoute by remember { mutableStateOf("home") }
    var practiceReturnRoute by remember { mutableStateOf("practice") }

    // Comprehensive Daily lesson 11-step flow:
    // 1=Words, 2=Write, 3=Grammar, 4=Verb, 5=Numbers/Time/Prices,
    // 6=Listening, 7=Sentence Builder, 8=Dialog, 9=Phrases, 10=Natural, 11=Sentences/Examples
    var dailyStep by remember { mutableIntStateOf(1) }
    var showDayFinishedDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentLanguage) {
        ttsManager.setLanguageLocale(currentLanguage.javaLocale)
    }

    fun launchAdaptiveRecommendation(rec: AdaptiveRecommendation) {
        if (rec.targetRoute == "natural_lesson" && !rec.targetLessonId.isNullOrBlank()) {
            activeNaturalLessonId = rec.targetLessonId
            currentScreen = "natural_lesson"
        } else {
            naturalReturnRoute = currentScreen
            currentScreen = rec.targetRoute
        }
    }

    // Handle system back navigation to navigate back within the app instead of closing
    BackHandler(enabled = currentScreen != "home") {
        when (currentScreen) {
            "daily_flow" -> {
                if (dailyStep > 1) {
                    dailyStep--
                } else {
                    currentScreen = "home"
                }
            }
            "natural_lesson" -> {
                currentScreen = "natural_hub"
            }
            "stories", "phrase_expansion", "content_pack", "natural_review", "natural_roleplay", "natural_diagnostic" -> {
                currentScreen = naturalReturnRoute
            }
            "natural_hub" -> {
                currentScreen = if (naturalReturnRoute == "practice") "practice" else "home"
            }
            "cards", "quiz", "write", "examples", "listening", "sentence_builder", "sprint",
            "grammar_overview", "grammar_quiz", "pairs_game", "verbs", "forms_trainer", "numbers", "pronunciation",
            "citizenship", "dialogs", "phrases" -> {
                currentScreen = practiceReturnRoute
            }
            "phrases_study" -> {
                currentScreen = "phrases"
            }
            else -> {
                currentScreen = "home"
            }
        }
    }

    fun startDailyFlow() {
        dailyStep = 1
        currentScreen = "daily_flow"
    }

    fun generateQuizItems(sourceWords: List<Word>, isRoToRu: Boolean, count: Int, choicesCount: Int): List<QuizItem> {
        val pool = if (sourceWords.isNotEmpty()) sourceWords else words
        val shuffledPool = pool.shuffled().take(count)
        return shuffledPool.map { targetWord ->
            val otherChoices = words.filter { it.id != targetWord.id }.shuffled().take(choicesCount - 1)
            val options = (otherChoices + targetWord).shuffled()
            QuizItem(word = targetWord, options = options)
        }
    }

    fun startQuiz(sourceWords: List<Word>, isRoToRu: Boolean, count: Int, choicesCount: Int, isExam: Boolean = false) {
        isQuizRoToRu = isRoToRu
        isExamMode = isExam
        quizItems = generateQuizItems(sourceWords, isRoToRu, count, choicesCount)
        currentScreen = "quiz"
    }

    RomanianDailyTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                // Шапка: на ежедневном уроке — индикатор этапов, иначе — бренд и серия
                if (currentScreen == "daily_flow") {
                    DailyStepper(
                        day = currentDay,
                        step = dailyStep,
                        onClose = { currentScreen = "home" }
                    )
                } else {
                    AppHeader(
                        streak = streak,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onTitleClick = { currentScreen = "home" },
                        coins = petState.coins,
                        onPetClick = { currentScreen = "pet" }
                    )
                }

                // Screen body
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val navKey = if (currentScreen == "daily_flow") "daily_flow:$dailyStep" else currentScreen
                    AnimatedContent(
                        targetState = navKey,
                        transitionSpec = {
                            (fadeIn(tween(220, delayMillis = 60)) +
                                slideInVertically(tween(260)) { it / 24 }) togetherWith
                                fadeOut(tween(120))
                        },
                        label = "screen",
                        modifier = Modifier.fillMaxSize()
                    ) { key ->
                    val screen = key.substringBefore(':')
                    val step = key.substringAfter(':', "1").toIntOrNull() ?: 1
                    when (screen) {
                        "home" -> {
                            HomeScreen(
                                currentDay = currentDay,
                                dailyWords = dailyWords,
                                dailyPhrases = dailyPhrases,
                                allWordsCount = words.size,
                                learnedCount = learnedIds.size,
                                dueSrsCount = dueSrsCount,
                                allDays = allDays,
                                onSelectDay = { day ->
                                    coroutineScope.launch { repository.setDay(day) }
                                },
                                onStartDay = { startDailyFlow() },
                                onNavigate = { route ->
                                    when (route) {
                                        "natural_hub", "stories", "phrase_expansion", "content_pack", "natural_review" -> {
                                            naturalReturnRoute = "home"
                                            currentScreen = route
                                        }
                                        "verbs", "numbers", "pronunciation", "pairs_game", "citizenship", "dialogs", "phrases" -> {
                                            practiceReturnRoute = "home"
                                            currentScreen = route
                                        }
                                        else -> {
                                            currentScreen = route
                                        }
                                    }
                                },
                                onSpeak = { text -> ttsManager.speak(text) },
                                petState = petState,
                                onQuickPet = { repository.petCompanion() },
                                streak = streak,
                                wrongCount = wrongIds.size
                            )
                        }

                        "pet" -> {
                            PetScreen(
                                petState = petState,
                                wordsPool = dailyWords.ifEmpty { words },
                                onAdoptPet = { species, customName ->
                                    repository.adoptPet(species, customName)
                                },
                                onRenamePet = { newName ->
                                    repository.renamePet(newName)
                                },
                                onPetCompanion = {
                                    repository.petCompanion()
                                },
                                onFeedPet = { treat ->
                                    repository.feedPet(treat)
                                },
                                onPlayWithPet = { bonusWon ->
                                    repository.playWithPet(bonusWon)
                                },
                                onRestPet = {
                                    repository.restPet()
                                },
                                onEquipAccessory = { acc ->
                                    repository.equipPetAccessory(acc)
                                },
                                onSpeak = { text -> ttsManager.speak(text) },
                                onStartDailyLesson = { startDailyFlow() }
                            )
                        }

                        "daily_flow" -> {
                            when (step) {
                                1 -> {
                                    LessonScreen(
                                        words = dailyWords,
                                        stepTitle = "День $currentDay • Этап 1/11: Новые слова",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onMarkWord = { wordId, isKnown ->
                                            coroutineScope.launch {
                                                repository.markResult(wordId, isKnown)
                                                repository.recordSkillAttempt(SkillType.VOCABULARY, wordId, isKnown, "daily_lesson")
                                            }
                                        },
                                        onFinishStep = {
                                            repository.grantPetBonus(xp = 15, coins = 8, happinessBoost = 4, reasonRu = "Этап 1: Новые слова")
                                            dailyStep = 2
                                        },
                                        onSkipStep = { dailyStep = 2 },
                                        onBack = { currentScreen = "home" }
                                    )
                                }
                                2 -> {
                                    WriteScreen(
                                        words = dailyWords,
                                        allWords = words,
                                        currentLanguage = currentLanguage,
                                        targetCount = 20,
                                        isWriteRussian = false,
                                        stepTitle = "День $currentDay • Этап 2/11: Правописание",
                                        finishButtonText = "Далее: Грамматика",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onAnswer = { wordId, isCorrect ->
                                            coroutineScope.launch {
                                                repository.markResult(wordId, isCorrect)
                                                repository.recordSkillAttempt(SkillType.VOCABULARY, wordId, isCorrect, "daily_write")
                                            }
                                        },
                                        onFinish = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 2: Правописание")
                                            dailyStep = 3
                                        },
                                        onSkipStep = { dailyStep = 3 },
                                        onBack = { dailyStep = 1 }
                                    )
                                }
                                3 -> {
                                    val rule = repository.grammarRules.find { it.day == currentDay }
                                        ?: repository.grammarRules.firstOrNull()

                                    val tagForDay = when (currentDay) {
                                        1 -> "polite"
                                        2 -> "time"
                                        3 -> "art"
                                        4 -> "dir"
                                        5 -> "dir"
                                        6 -> "prep"
                                        7 -> "time"
                                        9 -> "fi"
                                        10 -> "shop"
                                        11 -> "cafe"
                                        12 -> "feel"
                                        17 -> "îâ"
                                        18 -> "polite"
                                        19 -> "neg"
                                        20 -> "să"
                                        24 -> "poss"
                                        31 -> "polite"
                                        33 -> "pron"
                                        34 -> "time"
                                        35 -> "fi"
                                        37 -> "prep"
                                        38 -> "feel"
                                        else -> null
                                    }

                                    val tagged = if (tagForDay != null) {
                                        repository.grammarQuestions.filter { it.tag == tagForDay }
                                    } else emptyList()
                                    val remaining = repository.grammarQuestions.filter { q ->
                                        tagged.none { it.id == q.id }
                                    }
                                    val offset = if (remaining.isNotEmpty()) {
                                        ((currentDay - 1) * 5) % remaining.size
                                    } else 0
                                    val rotatedRemaining = if (remaining.isNotEmpty()) {
                                        remaining.drop(offset) + remaining.take(offset)
                                    } else emptyList()
                                    val dayQuestions = (tagged + rotatedRemaining).take(15)

                                    val dayRuleExamples = remember(currentDay, dailyWords, words) {
                                        val collected = LinkedHashMap<String, Example>()
                                        fun addEx(ex: Example) {
                                            if (ex.ro.isNotBlank() && !collected.containsKey(ex.ro)) {
                                                collected[ex.ro] = ex
                                            }
                                        }
                                        dailyWords.forEach { w ->
                                            w.examples.forEach { addEx(it) }
                                            RomanianWordForms.getDeclinedSentenceExamples(w.word, w.forms)
                                                .forEach { addEx(it) }
                                        }
                                        if (collected.size < 15 && words.isNotEmpty()) {
                                            val otherWords = words.filter { w -> dailyWords.none { it.id == w.id } }
                                            val wOffset = ((currentDay - 1) * 5) % otherWords.size.coerceAtLeast(1)
                                            val rotatedWords = otherWords.drop(wOffset) + otherWords.take(wOffset)
                                            for (w in rotatedWords) {
                                                if (collected.size >= 15) break
                                                w.examples.forEach { if (collected.size < 15) addEx(it) }
                                                if (collected.size < 15) {
                                                    RomanianWordForms.getDeclinedSentenceExamples(w.word, w.forms)
                                                        .forEach { if (collected.size < 15) addEx(it) }
                                                }
                                            }
                                        }
                                        collected.values.take(15)
                                    }

                                    DailyGrammarStepScreen(
                                        currentDay = currentDay,
                                        rule = rule,
                                        questions = dayQuestions,
                                        ruleExamples = dayRuleExamples,
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        stepLabel = "День $currentDay • Этап 3/11: Грамматика",
                                        finishButtonText = "Далее: Глагол дня",
                                        onFinishStep = {
                                            repository.grantPetBonus(xp = 20, coins = 12, happinessBoost = 5, reasonRu = "Этап 3: Грамматика")
                                            dailyStep = 4
                                        },
                                        onSkipStep = { dailyStep = 4 },
                                        onBack = { dailyStep = 2 }
                                    )
                                }
                                4 -> {
                                    // Step 4: Verb of the day — conjugation (Prezent / Perfect compus / Viitor) + write drill
                                    DailyVerbStepScreen(
                                        currentDay = currentDay,
                                        currentLanguage = currentLanguage,
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        stepLabel = "День $currentDay • Этап 4/11: Глагол дня",
                                        finishButtonText = "Далее: Числа и время",
                                        onFinishStep = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 4: Глагол дня")
                                            dailyStep = 5
                                        },
                                        onSkipStep = { dailyStep = 5 },
                                        onBack = { dailyStep = 3 }
                                    )
                                }
                                5 -> {
                                    // Step 5: Numbers, Time, and Prices of the day
                                    DailyNumbersStepScreen(
                                        currentDay = currentDay,
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        stepLabel = "День $currentDay • Этап 5/11: Числа, время и цены",
                                        finishButtonText = "Далее: Аудирование",
                                        onAnswer = { itemDigits, isCorrect ->
                                            coroutineScope.launch {
                                                repository.recordSkillAttempt(SkillType.LISTENING, "num_$itemDigits", isCorrect, "daily_numbers")
                                            }
                                        },
                                        onFinishStep = {
                                            repository.grantPetBonus(xp = 15, coins = 8, happinessBoost = 4, reasonRu = "Этап 5: Числа, время и цены")
                                            dailyStep = 6
                                        },
                                        onSkipStep = { dailyStep = 6 },
                                        onBack = { dailyStep = 4 }
                                    )
                                }
                                6 -> {
                                    // Step 6: Listening comprehension (strictly today's words)
                                    ListeningScreen(
                                        wordsPool = dailyWords.ifEmpty { words.take(10) },
                                        distractorPool = words,
                                        maxQuestions = 18,
                                        prioritizeFirst = true,
                                        stepTitle = "День $currentDay • Этап 6/11: Слух",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onAnswer = { wordId, isCorrect ->
                                            coroutineScope.launch {
                                                repository.markResult(wordId, isCorrect)
                                                repository.recordSkillAttempt(SkillType.LISTENING, wordId, isCorrect, "daily_listening")
                                            }
                                        },
                                        finishButtonText = "Далее: Конструктор фраз",
                                        onFinish = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 6: Аудирование")
                                            dailyStep = 7
                                        },
                                        onSkipStep = { dailyStep = 7 },
                                        onBack = { dailyStep = 5 }
                                    )
                                }
                                7 -> {
                                    // Step 7: Sentence Builder (strictly today's words)
                                    val dayVerb = remember(currentDay, currentLanguage) {
                                        VerbsData.getVerbForDay(currentDay, currentLanguage)
                                    }
                                    val dayVerbTokens = remember(dayVerb) {
                                        (listOf(dayVerb.infinitive) + dayVerb.present)
                                            .flatMap { it.lowercase().split(Regex("[\\s/]+")) }
                                            .filter { it.isNotBlank() }
                                            .toSet()
                                    }
                                    SentenceBuilderScreen(
                                        wordsPool = dailyWords.ifEmpty { words.take(10) },
                                        extraKnownTokens = dayVerbTokens,
                                        maxPuzzles = 5,
                                        stepTitle = "День $currentDay • Этап 7/11: Конструктор",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onAnswer = { sentenceRo, isCorrect ->
                                            coroutineScope.launch {
                                                repository.recordSkillAttempt(SkillType.SPEAKING, sentenceRo, isCorrect, "daily_sentence_builder")
                                            }
                                        },
                                        finishButtonText = "Далее: Живой диалог",
                                        onFinish = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 7: Конструктор")
                                            dailyStep = 8
                                        },
                                        onSkipStep = { dailyStep = 8 },
                                        onBack = { dailyStep = 6 }
                                    )
                                }
                                8 -> {
                                    // Step 8: Dialog of the day
                                    val scenarioIndex = ((currentDay - 1) % CitizenshipData.dialogs.size.coerceAtLeast(1))
                                    val scenario = CitizenshipData.dialogs.getOrNull(scenarioIndex)
                                        ?: CitizenshipData.dialogs.first()

                                    DialogsScreen(
                                        initialScenarioId = scenario.id,
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        finishButtonText = "Далее: Фразы дня",
                                        onFinish = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 8: Живой диалог")
                                            dailyStep = 9
                                        },
                                        onSkipStep = { dailyStep = 9 },
                                        onBack = { dailyStep = 7 }
                                    )
                                }
                                9 -> {
                                    // Step 9: Daily Phrases (100 phrases distributed across the course days)
                                    PhrasesStudyScreen(
                                        phrases = dailyPhrases,
                                        stepTitle = "День $currentDay • Этап 9/11: Фразы дня",
                                        finishButtonText = "Далее: Курс Natural",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onMarkPhrase = { phrase, isKnown ->
                                            coroutineScope.launch {
                                                repository.recordSkillAttempt(SkillType.COMPREHENSION, phrase.id, isKnown, "daily_phrases")
                                            }
                                        },
                                        onFinish = {
                                            repository.grantPetBonus(xp = 15, coins = 8, happinessBoost = 4, reasonRu = "Этап 9: Фразы дня")
                                            dailyStep = 10
                                        },
                                        onSkipStep = { dailyStep = 10 },
                                        onBack = { dailyStep = 8 }
                                    )
                                }
                                10 -> {
                                    // Step 10: Romanian Naturally Course slice (4 immersion steps per day covering A0-B2)
                                    if (dailyNaturalLesson != null) {
                                        NaturalLessonScreen(
                                            lesson = dailyNaturalLesson,
                                            stories = naturalStories,
                                            onSpeakNormal = { text -> ttsManager.speakNormal(text) },
                                            onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                            onRecordAttempt = { skill, itemId, isOk, tag ->
                                                coroutineScope.launch {
                                                    repository.recordSkillAttempt(skill, itemId, isOk, tag)
                                                }
                                            },
                                            onSaveProgress = { _, _, _, _, _ -> },
                                            stepTitlePrefix = "День $currentDay · Natural (${dailyNaturalLesson.lessonId})",
                                            finishButtonText = "Далее: Предложения",
                                            onFinishStep = {
                                                repository.grantPetBonus(xp = 20, coins = 12, happinessBoost = 6, reasonRu = "Этап 10: Курс Natural")
                                                dailyStep = 11
                                            },
                                            onSkipStep = { dailyStep = 11 },
                                            onBack = { dailyStep = 9 }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { dailyStep = 11 }
                                    }
                                }
                                11 -> {
                                    // Step 11: Final Daily Examples & Sentences
                                    val dailyExamples = dailyWords.flatMap { w ->
                                        w.examples.map { ex -> ExampleItem(word = w, example = ex) }
                                    }.ifEmpty {
                                        dailyPhrases.ifEmpty { phrases.take(6) }.map { p ->
                                            ExampleItem(
                                                word = Word(id = p.id, word = p.ro, translation = p.ru),
                                                example = Example(ro = p.ro, ru = p.ru)
                                            )
                                        }
                                    }

                                    ExamplesScreen(
                                        items = dailyExamples,
                                        title = "День $currentDay • Этап 11/11: Предложения",
                                        showWordForms = false,
                                        finishButtonText = "Завершить день 🎉",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onMark = { wordId, exRo, isKnown ->
                                            coroutineScope.launch {
                                                repository.markExample(wordId, exRo, isKnown)
                                                repository.recordSkillAttempt(SkillType.COMPREHENSION, wordId, isKnown, "daily_examples")
                                            }
                                        },
                                        onFinish = {
                                            coroutineScope.launch {
                                                repository.advanceDay()
                                            }
                                            showDayFinishedDialog = true
                                            currentScreen = "home"
                                        },
                                        onSkipStep = {
                                            coroutineScope.launch {
                                                repository.advanceDay()
                                            }
                                            showDayFinishedDialog = true
                                            currentScreen = "home"
                                        },
                                        onBack = { dailyStep = 10 }
                                    )
                                }
                            }
                        }

                        "practice" -> {
                            val unknownCount = words.sumOf { w ->
                                w.examples.count { repository.exampleStatus(w.id, it.ro) == "unknow" }
                            }

                            PracticeScreen(
                                currentDay = currentDay,
                                wrongCount = wrongIds.size,
                                unknownExamplesCount = unknownCount,
                                onStartTestDay = { roToRu, cnt, opts ->
                                    practiceReturnRoute = "practice"
                                    startQuiz(dailyWords, roToRu, cnt, opts)
                                },
                                onStartTestAllDays = { roToRu, cnt, opts ->
                                    practiceReturnRoute = "practice"
                                    val unlocked = words.filter { it.day <= currentDay }
                                    startQuiz(unlocked, roToRu, cnt, opts)
                                },
                                onStartCardsDay = {
                                    practiceReturnRoute = "practice"
                                    cardsWords = dailyWords
                                    currentScreen = "cards"
                                },
                                onStartExamplesDay = { onlyUnknown ->
                                    practiceReturnRoute = "practice"
                                    val list = mutableListOf<ExampleItem>()
                                    val targetPool = if (onlyUnknown) words else dailyWords
                                    targetPool.forEach { w ->
                                        w.examples.forEach { ex ->
                                            val status = repository.exampleStatus(w.id, ex.ro)
                                            if (!onlyUnknown || status == "unknow") {
                                                list.add(ExampleItem(word = w, example = ex))
                                            }
                                        }
                                    }
                                    exampleItems = list
                                    examplesTitle = if (onlyUnknown) "Примеры, которые не помню" else "Примеры дня"
                                    currentScreen = "examples"
                                },
                                onStartWrite = { isRussian ->
                                    practiceReturnRoute = "practice"
                                    writeWords = dailyWords
                                    isWriteRussian = isRussian
                                    currentScreen = "write"
                                },
                                onStartListening = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "listening"
                                },
                                onStartSentenceBuilder = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "sentence_builder"
                                },
                                onStartSprint = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "sprint"
                                },
                                onStartCitizenship = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "citizenship"
                                },
                                onStartDialogs = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "dialogs"
                                },
                                onStartGrammarQuiz = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "grammar_quiz"
                                },
                                onStartGrammarOverview = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "grammar_overview"
                                },
                                onStartPhrases = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "phrases"
                                },
                                onStartExam = {
                                    practiceReturnRoute = "practice"
                                    startQuiz(words, isRoToRu = true, count = 20, choicesCount = 4, isExam = true)
                                },
                                onRetryWrong = {
                                    practiceReturnRoute = "practice"
                                    val wrongWords = words.filter { wrongIds.contains(it.id) }
                                    startQuiz(wrongWords, isRoToRu = true, count = wrongWords.size, choicesCount = 4)
                                },
                                onStartPairs = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "pairs_game"
                                },
                                onStartPronunciation = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "pronunciation"
                                },
                                onStartVerbs = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "verbs"
                                },
                                onStartFormsTrainer = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "forms_trainer"
                                },
                                onStartNumbers = {
                                    practiceReturnRoute = "practice"
                                    currentScreen = "numbers"
                                },
                                onStartNaturalHub = {
                                    naturalReturnRoute = "practice"
                                    currentScreen = "natural_hub"
                                },
                                onStartStories = {
                                    naturalReturnRoute = "practice"
                                    currentScreen = "stories"
                                },
                                onStartPhraseExpansion = {
                                    naturalReturnRoute = "practice"
                                    currentScreen = "phrase_expansion"
                                },
                                onStartContentPacks = {
                                    naturalReturnRoute = "practice"
                                    currentScreen = "content_pack"
                                }
                            )
                        }

                        "quiz" -> {
                            QuizScreen(
                                items = quizItems,
                                isRoToRu = isQuizRoToRu,
                                isExamMode = isExamMode,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onAnswer = { _, wordId, isCorrect ->
                                    coroutineScope.launch { repository.markResult(wordId, isCorrect) }
                                },
                                onRetryWrong = {
                                    val failedWords = quizItems.filter { it.isCorrect == false }.map { it.word }
                                    if (failedWords.isNotEmpty()) {
                                        startQuiz(failedWords, isQuizRoToRu, failedWords.size, 4)
                                    }
                                },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "cards" -> {
                            CardsScreen(
                                words = cardsWords,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onAnswer = { wordId, isKnown ->
                                    coroutineScope.launch { repository.markResult(wordId, isKnown) }
                                },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "write" -> {
                            WriteScreen(
                                words = writeWords,
                                allWords = words,
                                currentLanguage = currentLanguage,
                                targetCount = 20,
                                isWriteRussian = isWriteRussian,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onAnswer = { wordId, isCorrect ->
                                    coroutineScope.launch { repository.markResult(wordId, isCorrect) }
                                },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "examples" -> {
                            ExamplesScreen(
                                items = exampleItems,
                                title = examplesTitle,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onMark = { wordId, exRo, isKnown ->
                                    coroutineScope.launch { repository.markExample(wordId, exRo, isKnown) }
                                },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "grammar_overview" -> {
                            GrammarRulesOverviewScreen(
                                rules = repository.grammarRules,
                                words = words,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onStartQuiz = { currentScreen = "grammar_quiz" },
                                onBack = { currentScreen = "practice" }
                            )
                        }

                        "grammar_quiz" -> {
                            GrammarQuizScreen(
                                questions = repository.grammarQuestions,
                                onBack = { currentScreen = "practice" }
                            )
                        }

                        "phrases" -> {
                            PhrasesScreen(
                                phrases = phrases,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onStudyPhrases = { selPhrases ->
                                    customStudyPhrases = selPhrases
                                    currentScreen = "phrases_study"
                                },
                                onWritePhrase = { _ -> },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "phrases_study" -> {
                            PhrasesStudyScreen(
                                phrases = customStudyPhrases.ifEmpty { phrases.take(10) },
                                onSpeak = { text -> ttsManager.speak(text) },
                                onFinish = { currentScreen = "phrases" },
                                onBack = { currentScreen = "phrases" }
                            )
                        }

                        "dictionary" -> {
                            DictionaryScreen(
                                words = words,
                                learnedIds = learnedIds,
                                wrongIds = wrongIds,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onToggleLearned = { wordId ->
                                    coroutineScope.launch { repository.toggleLearned(wordId) }
                                },
                                onBack = { currentScreen = "home" }
                            )
                        }

                        "stats" -> {
                            StatsScreen(
                                totalWords = words.size,
                                learnedCount = learnedIds.size,
                                attempts = attempts,
                                correct = correct,
                                streak = streak,
                                dueSrsCount = dueSrsCount,
                                wrongCount = wrongIds.size,
                                studyDays = studyDays,
                                skillMetrics = skillMetrics,
                                itemStates = itemStates,
                                onBack = { currentScreen = "home" }
                            )
                        }

                        "settings" -> {
                            SettingsScreen(
                                currentSpeechRate = ttsManager.getRate(),
                                isDarkTheme = isDarkTheme,
                                onSpeechRateChange = { rate -> ttsManager.setRate(rate) },
                                onTestSound = { ttsManager.speak("Bună ziua, cum ești?") },
                                onToggleTheme = onToggleTheme,
                                onResetProgress = {
                                    coroutineScope.launch { repository.resetToDefaultCourse() }
                                },
                                petName = petState.name,
                                onBack = { currentScreen = "home" }
                            )
                        }

                        "import" -> {
                            CustomWordsScreen(
                                onImport = { text, replace ->
                                    coroutineScope.launch { repository.importCustomWords(text, replace) }
                                },
                                onResetToDefault = {
                                    coroutineScope.launch { repository.resetToDefaultCourse() }
                                },
                                onBack = { currentScreen = "home" }
                            )
                        }

                        "citizenship" -> {
                            CitizenshipScreen(
                                onSpeak = { text -> ttsManager.speak(text) },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "dialogs" -> {
                            DialogsScreen(
                                onSpeak = { text -> ttsManager.speak(text) },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "listening" -> {
                            val unlockedPool = words.filter { it.day <= currentDay }.ifEmpty { dailyWords }
                            ListeningScreen(
                                wordsPool = unlockedPool,
                                distractorPool = words,
                                maxQuestions = 18,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onAnswer = { wordId, isCorrect ->
                                    coroutineScope.launch { repository.markResult(wordId, isCorrect) }
                                },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "sentence_builder" -> {
                            val unlockedPool = words.filter { it.day <= currentDay }.ifEmpty { dailyWords }
                            SentenceBuilderScreen(
                                wordsPool = unlockedPool,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "sprint" -> {
                            SprintScreen(
                                wordsPool = words,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onFinish = { score ->
                                    if (score > 0) {
                                        repository.grantPetBonus(
                                            xp = (score * 2).coerceIn(10, 40),
                                            coins = score.coerceIn(5, 25),
                                            happinessBoost = 8,
                                            reasonRu = "Блиц-спринт завершён!"
                                        )
                                    }
                                    currentScreen = practiceReturnRoute
                                },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "pairs_game" -> {
                            PairsGameScreen(
                                wordsPool = words,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onFinish = {
                                    repository.grantPetBonus(
                                        xp = 18,
                                        coins = 10,
                                        happinessBoost = 8,
                                        reasonRu = "Подбор пар пройден!"
                                    )
                                    currentScreen = practiceReturnRoute
                                },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "forms_trainer" -> {
                            FormsTrainerScreen(
                                words = words,
                                onSpeak = { text -> ttsManager.speak(text) },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "verbs" -> {
                            VerbsScreen(
                                onSpeak = { text -> ttsManager.speak(text) },
                                onBack = { currentScreen = practiceReturnRoute },
                                currentLanguage = currentLanguage
                            )
                        }

                        "numbers" -> {
                            NumbersAndPricesScreen(
                                onSpeak = { text -> ttsManager.speak(text) },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "pronunciation" -> {
                            PronunciationScreen(
                                currentLanguage = currentLanguage,
                                wordsPool = words,
                                onSpeak = { text -> ttsManager.speakNormal(text) },
                                onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                onEvaluated = { phraseRo, isGood ->
                                    coroutineScope.launch {
                                        repository.recordSkillAttempt(SkillType.PRONUNCIATION, phraseRo, isGood, "pronunciation")
                                    }
                                },
                                onBack = { currentScreen = practiceReturnRoute }
                            )
                        }

                        "natural_hub" -> {
                            val nowMillis = remember(itemStates) { System.currentTimeMillis() }
                            val dueNaturalCount = remember(itemStates, nowMillis) {
                                itemStates.count {
                                    it.nextDueAt in 1..nowMillis && it.state != LearningItemState.MASTERED.key
                                }
                            }
                            NaturalCourseHubScreen(
                                lessons = naturalLessons,
                                storiesCount = naturalStories.size,
                                chainsCount = phraseChains.size,
                                dueNaturalCount = dueNaturalCount,
                                detectedLevel = detectedNaturalLevel,
                                lessonProgress = lessonProgress,
                                recommendation = adaptiveRecommendation,
                                onStartLesson = { lessonId ->
                                    activeNaturalLessonId = lessonId
                                    currentScreen = "natural_lesson"
                                },
                                onOpenStories = {
                                    naturalReturnRoute = "natural_hub"
                                    currentScreen = "stories"
                                },
                                onOpenPhraseExpansion = {
                                    naturalReturnRoute = "natural_hub"
                                    currentScreen = "phrase_expansion"
                                },
                                onOpenReview = {
                                    naturalReturnRoute = "natural_hub"
                                    currentScreen = "natural_review"
                                },
                                onOpenRoleplay = {
                                    naturalReturnRoute = "natural_hub"
                                    currentScreen = "natural_roleplay"
                                },
                                onOpenDiagnostic = {
                                    naturalReturnRoute = "natural_hub"
                                    currentScreen = "natural_diagnostic"
                                },
                                onOpenContentPacks = {
                                    naturalReturnRoute = "natural_hub"
                                    currentScreen = "content_pack"
                                },
                                onLaunchRecommendation = { rec ->
                                    launchAdaptiveRecommendation(rec)
                                },
                                onBack = {
                                    currentScreen = if (naturalReturnRoute == "practice") "practice" else "home"
                                }
                            )
                        }

                        "natural_lesson" -> {
                            val lesson = naturalLessons.find { it.lessonId == activeNaturalLessonId }
                                ?: naturalLessons.firstOrNull()
                            if (lesson != null) {
                                NaturalLessonScreen(
                                    lesson = lesson,
                                    stories = naturalStories,
                                    onSpeakNormal = { text -> ttsManager.speakNormal(text) },
                                    onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                    onRecordAttempt = { skill, itemId, isOk, tag ->
                                        coroutineScope.launch {
                                            repository.recordSkillAttempt(skill, itemId, isOk, tag)
                                        }
                                    },
                                    onSaveProgress = { lessonId, completedSteps, totalSteps, isDone, score ->
                                        coroutineScope.launch {
                                            repository.saveNaturalLessonProgress(
                                                lessonId = lessonId,
                                                completedSteps = completedSteps,
                                                totalSteps = totalSteps,
                                                isCompleted = isDone,
                                                scorePct = score
                                            )
                                        }
                                    },
                                    onBack = { currentScreen = "natural_hub" }
                                )
                            } else {
                                LaunchedEffect(Unit) { currentScreen = "natural_hub" }
                            }
                        }

                        "stories" -> {
                            StoriesScreen(
                                stories = naturalStories,
                                itemStates = itemStates,
                                onSpeakNormal = { text -> ttsManager.speakNormal(text) },
                                onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                onRecordAttempt = { skill, itemId, isOk, tag ->
                                    coroutineScope.launch {
                                        repository.recordSkillAttempt(skill, itemId, isOk, tag)
                                    }
                                },
                                onBack = { currentScreen = naturalReturnRoute }
                            )
                        }

                        "phrase_expansion" -> {
                            PhraseExpansionScreen(
                                chains = phraseChains,
                                onSpeakNormal = { text -> ttsManager.speakNormal(text) },
                                onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                onRecordAttempt = { skill, itemId, isOk, tag ->
                                    coroutineScope.launch {
                                        repository.recordSkillAttempt(skill, itemId, isOk, tag)
                                    }
                                },
                                onBack = { currentScreen = naturalReturnRoute }
                            )
                        }

                        "natural_review" -> {
                            NaturalReviewScreen(
                                studyItems = naturalStudyItems,
                                itemStates = itemStates,
                                onSpeakNormal = { text -> ttsManager.speakNormal(text) },
                                onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                onRecordAttempt = { skill, itemId, isOk, tag ->
                                    coroutineScope.launch {
                                        repository.recordSkillAttempt(skill, itemId, isOk, tag)
                                    }
                                },
                                onBack = { currentScreen = naturalReturnRoute }
                            )
                        }

                        "natural_roleplay" -> {
                            NaturalRoleplayScreen(
                                onSpeakNormal = { text -> ttsManager.speakNormal(text) },
                                onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                onRecordAttempt = { skill, itemId, isOk, tag ->
                                    coroutineScope.launch {
                                        repository.recordSkillAttempt(skill, itemId, isOk, tag)
                                    }
                                },
                                onBack = { currentScreen = "natural_hub" }
                            )
                        }

                        "natural_diagnostic" -> {
                            NaturalDiagnosticScreen(
                                lessons = naturalLessons,
                                onSpeakNormal = { text -> ttsManager.speakNormal(text) },
                                onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                onRecordAttempt = { skill, itemId, isOk, tag ->
                                    coroutineScope.launch {
                                        repository.recordSkillAttempt(skill, itemId, isOk, tag)
                                    }
                                },
                                onSaveDetectedLevel = { lvl ->
                                    coroutineScope.launch {
                                        repository.saveDetectedNaturalLevel(lvl)
                                        repository.grantPetBonus(
                                            xp = 35,
                                            coins = 20,
                                            happinessBoost = 10,
                                            reasonRu = "Уровень ${lvl.code} определён!"
                                        )
                                    }
                                },
                                onStartLesson = { lessonId ->
                                    activeNaturalLessonId = lessonId
                                    currentScreen = "natural_lesson"
                                },
                                onBack = { currentScreen = "natural_hub" }
                            )
                        }

                        "content_pack" -> {
                            ContentPackScreen(
                                activeMeta = activePackMeta,
                                importedPacks = importedPacks,
                                onImportPack = { jsonStr ->
                                    repository.importNaturalContentPack(jsonStr)
                                },
                                onDeletePack = { packId ->
                                    coroutineScope.launch {
                                        repository.deleteImportedContentPack(packId)
                                    }
                                },
                                onBack = { currentScreen = naturalReturnRoute }
                            )
                        }
                    }
                    }
                }

                // Нижняя навигация на основных вкладках
                val isTabScreen = currentScreen in listOf("home", "pet", "practice", "dictionary", "stats")
                if (isTabScreen) {
                    AppBottomNavigation(
                        currentRoute = currentScreen,
                        onNavigate = { route -> currentScreen = route }
                    )
                }
            }

            // Floating Tamagotchi Bonus Banner
            AnimatedVisibility(
                visible = petBonusEvent != null && !showDayFinishedDialog && levelUpDialogEvent == null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 64.dp, start = 20.dp, end = 20.dp)
            ) {
                petBonusEvent?.let { evt ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onBackground,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = petState.species?.emoji ?: "🐾", fontSize = 18.sp)
                            Text(
                                text = buildString {
                                    append(evt.reasonRu)
                                    if (evt.xpDelta > 0) append(" · +${evt.xpDelta} XP")
                                    if (evt.coinsDelta > 0) append(" · +${evt.coinsDelta} 🪙")
                                },
                                color = MaterialTheme.colorScheme.background,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Level-up / Evolution Celebration Dialog
            levelUpDialogEvent?.let { lvlEvt ->
                val sp = petState.species
                AlertDialog(
                    onDismissRequest = { levelUpDialogEvent = null },
                    icon = {
                        if (sp != null) {
                            PetArtwork(
                                species = sp,
                                stage = petState.stage,
                                mood = PetMood.ECSTATIC,
                                accessory = petState.equippedAccessory,
                                reactionTrigger = lvlEvt.leveledUpTo ?: 1,
                                modifier = Modifier.size(110.dp)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = if (lvlEvt.evolvedToStage != null) {
                                "Питомец вырос: ${lvlEvt.evolvedToStage.titleRu}!"
                            } else {
                                "Новый уровень питомца: ${lvlEvt.leveledUpTo}!"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    },
                    text = {
                        Text(
                            text = "${petState.name} становится умнее и сильнее вместе с вашим прогрессом в румынском!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    levelUpDialogEvent = null
                                    currentScreen = "pet"
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("К питомцу")
                            }
                            Button(
                                onClick = { levelUpDialogEvent = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Ура!", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )
            }

            // Поздравление по завершении дня
            if (showDayFinishedDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showDayFinishedDialog = false
                        currentScreen = "home"
                    },
                    icon = {
                        IconBadge(
                            icon = Icons.Rounded.EmojiEvents,
                            tint = MaterialTheme.colorScheme.secondary,
                            background = MaterialTheme.colorScheme.secondaryContainer,
                            size = 64.dp
                        )
                    },
                    title = {
                        Text(
                            "День завершён!",
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                    },
                    text = {
                        val petRewardLine = if (petState.isAdopted) {
                            "\nБонус питомцу ${petState.name}: +75 XP · +40 🪙 · сытость +15%"
                        } else {
                            "\nБонус к прогрессу: +75 XP · +40 🪙 (выберите питомца во вкладке «Питомец»!)"
                        }
                        Text(
                            "Отличная работа! Серия: $streak 🔥\nСледующий день курса уже открыт.$petRewardLine",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDayFinishedDialog = false
                                currentScreen = "home"
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Продолжить", fontWeight = FontWeight.Bold)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(28.dp)
                )
            }
            }
        }
    }
}

@Composable
fun PhrasesStudyScreen(
    phrases: List<Phrase>,
    onSpeak: (String) -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    stepTitle: String? = null,
    onSkipStep: (() -> Unit)? = null,
    finishButtonText: String = "Завершить",
    onMarkPhrase: ((Phrase, Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (phrases.isEmpty()) {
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
                Text(
                    text = "Фразы для этого шага не найдены.",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = if (onSkipStep != null) onFinish else onBack,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (onSkipStep != null) finishButtonText else "Назад")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        return
    }

    var idx by remember(phrases) { mutableIntStateOf(0) }
    var isRevealed by remember(phrases) { mutableStateOf(false) }
    var knownCount by remember(phrases) { mutableIntStateOf(0) }

    if (idx >= phrases.size) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Фразы пройдены!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (onMarkPhrase != null) {
                    "Вы повторили ${phrases.size} фраз (уверенно: $knownCount)."
                } else {
                    "Вы изучили ${phrases.size} полезных разговорных фраз."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("btn_phrases_finish"),
                shape = CircleShape
            ) {
                Text(finishButtonText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val phrase = phrases[idx]
    val progress = (idx + 1).toFloat() / phrases.size.toFloat()
    val placeLabel = when (phrase.place) {
        "home" -> "🏠 Дома"
        "custom" -> "✍️ Своя фраза"
        else -> "🚶 На людях"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TopBackButton(onBack = onBack, onSkip = onSkipStep)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (!stepTitle.isNullOrBlank()) "$stepTitle • ${idx + 1}/${phrases.size}" else "Фраза ${idx + 1}/${phrases.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ProgressBar(progress = progress)
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = placeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = phrase.ro,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, lineHeight = 32.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SpeakerButton(onClick = { onSpeak(phrase.ro) })

                    if (isRevealed) {
                        Spacer(modifier = Modifier.height(22.dp))
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(0.75f),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = phrase.ru,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (!isRevealed) {
            Button(
                onClick = {
                    isRevealed = true
                    onSpeak(phrase.ro)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("phrase_reveal_button"),
                shape = CircleShape
            ) {
                Text("Показать перевод", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else if (onMarkPhrase != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onMarkPhrase(phrase, false)
                        idx++
                        isRevealed = false
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("phrase_unknown_button"),
                    shape = CircleShape
                ) {
                    Text("Не помню", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        knownCount++
                        onMarkPhrase(phrase, true)
                        idx++
                        isRevealed = false
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("phrase_known_button"),
                    shape = CircleShape
                ) {
                    Text("Знаю", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Button(
                onClick = {
                    idx++
                    isRevealed = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("phrase_next_button"),
                shape = CircleShape
            ) {
                Text(if (idx == phrases.size - 1) finishButtonText else "Далее", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
