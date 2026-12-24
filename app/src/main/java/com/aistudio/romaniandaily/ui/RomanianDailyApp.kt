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
import com.aistudio.romaniandaily.data.repository.RomanianRepository
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import com.aistudio.romaniandaily.data.repository.StudiedVocabulary
import com.aistudio.romaniandaily.data.repository.DailyPlan
import com.aistudio.romaniandaily.data.repository.LiveDialogData
import com.aistudio.romaniandaily.data.repository.NaturalThemes
import com.aistudio.romaniandaily.ui.components.TtsVoiceBanner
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
import com.aistudio.romaniandaily.social.Buddy
import com.aistudio.romaniandaily.social.FriendsRepository
import com.aistudio.romaniandaily.social.LocalProgressSnapshot
import com.aistudio.romaniandaily.social.NotificationKind
import com.aistudio.romaniandaily.social.PublicProfile
import com.aistudio.romaniandaily.social.SocialAuthHelper
import com.aistudio.romaniandaily.social.SocialConfig
import com.aistudio.romaniandaily.util.NotificationHelper
import com.aistudio.romaniandaily.util.TtsManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RomanianDailyApp(
    repository: RomanianRepository,
    ttsManager: TtsManager,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    // rememberSaveable — чтобы поворот экрана не выкидывал на главную посреди урока
    var currentScreen by rememberSaveable { mutableStateOf("home") }

    // Repository states
    val currentLanguage by repository.currentLanguage.collectAsState()
    val words by repository.wordsFlow.collectAsState()
    val phrases by repository.phrasesFlow.collectAsState()
    val learnedIds by repository.learnedWordIds.collectAsState()
    val wrongIds by repository.wrongIds.collectAsState()
    val currentDay by repository.currentDay.collectAsState()
    val savedStep by repository.currentStep.collectAsState()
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

    val allDays = remember(words) { DailyPlan.courseDays(words) }

    val dailyWords = remember(words, currentDay) { DailyPlan.wordsForDay(words, currentDay) }

    val dailyPhrases = remember(phrases, currentDay, allDays) {
        DailyPlan.sliceForDay(phrases, allDays, currentDay)
    }

    // Этап 12: каждая тема курса идёт 3 дня (знакомство → примеры из жизни → закрепление)
    val dailyNaturalTheme = remember(naturalLessons, currentDay, allDays) {
        NaturalThemes.forDay(naturalLessons, DailyPlan.dayPosition(allDays, currentDay))
    }
    val dailyNaturalLesson = dailyNaturalTheme?.lesson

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

    // Comprehensive Daily lesson 12-step flow (Study first -> Check after):
    // Phase 1 (Study): 1=Words, 2=Sentences, 3=Phrases, 4=Dialog, 5=Grammar, 6=Verb, 7=Numbers/Time/Prices
    // Phase 2 (Check): 8=Write, 9=Listening, 10=Pronunciation, 11=Sentence Builder, 12=Natural
    var dailyStep by rememberSaveable { mutableIntStateOf(1) }
    val ttsAvailability by ttsManager.availability.collectAsState()
    val ttsStatusDetail by ttsManager.statusDetailRu.collectAsState()
    var ttsBannerDismissed by rememberSaveable { mutableStateOf(false) }
    val appContext = LocalContext.current
    var showDayFinishedDialog by remember { mutableStateOf(false) }
    var finishedLastCourseDay by remember { mutableStateOf(false) }

    // Firebase Auth + Study Buddies state (all Firestore access strictly gated behind currentUser != null)
    val socialReady = remember { SocialConfig.isAvailable(appContext) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(if (socialReady) Firebase.auth.currentUser else null) }
    DisposableEffect(Unit) {
        if (!socialReady) return@DisposableEffect onDispose { }
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }
    LaunchedEffect(Unit) {
        if (socialReady) SocialAuthHelper.attemptAutoSignIn(appContext)
    }

    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
    val localProgress = remember(currentUser?.displayName, currentDay, learnedIds.size, streak, petState, todayIso) {
        LocalProgressSnapshot(
            displayName = currentUser?.displayName.orEmpty().ifBlank { "Ученик" },
            currentDay = currentDay.coerceIn(1, 500),
            learnedWordsCount = learnedIds.size.coerceIn(0, 20000),
            streak = streak.coerceIn(0, 10000),
            petName = petState.name.take(40),
            petEmoji = (petState.species?.emoji ?: "🐾").take(4),
            petLevel = petState.level.coerceIn(1, 500),
            lastActiveDate = todayIso
        )
    }

    val socialUid = currentUser?.uid
    val friendsRepo = remember(appContext.applicationContext, socialUid) {
        if (socialUid != null) FriendsRepository(appContext.applicationContext) else null
    }
    var mySocialProfile by remember(socialUid) { mutableStateOf<PublicProfile?>(null) }
    var socialBuddies by remember(socialUid) { mutableStateOf<List<Buddy>>(emptyList()) }

    LaunchedEffect(socialUid, friendsRepo) {
        val repo = friendsRepo ?: return@LaunchedEffect
        launch {
            repo.observeMyProfile()
                .catch { /* logged inside repository */ }
                .collect { mySocialProfile = it }
        }
        launch {
            repo.observeBuddies()
                .catch { /* logged inside repository */ }
                .collect { socialBuddies = it }
        }
        launch {
            repo.observeNotifications()
                .catch { /* logged inside repository */ }
                .collect { list ->
                    list.filter { !it.seen }.forEach { notif ->
                        if (notif.id.isNotBlank()) {
                            NotificationHelper.sendFriendNotification(
                                context = appContext,
                                notifDocId = notif.id,
                                senderName = notif.senderName,
                                message = notif.message,
                                kind = notif.kind
                            )
                        }
                    }
                }
        }
    }

    // Auto-sync user progress to Firestore whenever learning metrics change while signed in.
    LaunchedEffect(
        socialUid,
        mySocialProfile?.friendCode,
        localProgress.currentDay,
        localProgress.learnedWordsCount,
        localProgress.streak,
        localProgress.petLevel,
        localProgress.petName,
        localProgress.petEmoji
    ) {
        val repo = friendsRepo ?: return@LaunchedEffect
        val profile = mySocialProfile ?: return@LaunchedEffect
        delay(1200L)
        repo.syncMyProgress(
            localProgress.copy(displayName = profile.displayName),
            currentProfile = profile
        )
    }

    // Пропущенные этапы дня: если их слишком много, день не засчитывается
    val lastCourseDay = allDays.maxOrNull() ?: 1
    var skippedSteps by remember(currentDay) { mutableStateOf(repository.skippedSteps(currentDay)) }
    var catchUpMode by rememberSaveable { mutableStateOf(false) }
    var showTooManySkipsDialog by remember { mutableStateOf(false) }
    var showCourseCompleteDialog by remember { mutableStateOf(false) }

    // Этап урока сохраняется в базе: можно выйти и продолжить с того же места
    LaunchedEffect(currentScreen, dailyStep) {
        if (currentScreen == "daily_flow") repository.setStep(dailyStep)
    }

    fun nextDailyStep(next: Int): Int =
        if (catchUpMode) {
            (skippedSteps.filter { it > dailyStep }.minOrNull() ?: TOTAL_DAILY_STEPS).coerceAtLeast(next)
        } else {
            next
        }

    fun completeStep(next: Int) {
        if (dailyStep in skippedSteps) {
            skippedSteps = skippedSteps - dailyStep
            repository.saveSkippedSteps(currentDay, skippedSteps)
        }
        dailyStep = nextDailyStep(next)
    }

    fun skipStep(next: Int) {
        skippedSteps = skippedSteps + dailyStep
        repository.saveSkippedSteps(currentDay, skippedSteps)
        dailyStep = nextDailyStep(next)
    }

    fun finishDay(skippedLast: Boolean) {
        skippedSteps = if (skippedLast) skippedSteps + TOTAL_DAILY_STEPS else skippedSteps - TOTAL_DAILY_STEPS
        repository.saveSkippedSteps(currentDay, skippedSteps)
        if (skippedSteps.size > MAX_SKIPPED_DAILY_STEPS) {
            showTooManySkipsDialog = true
            return
        }
        catchUpMode = false
        finishedLastCourseDay = currentDay >= lastCourseDay
        val completedDay = currentDay
        val nextStreak = streak + 1
        coroutineScope.launch {
            repository.advanceDay()
            val repo = friendsRepo
            val profile = mySocialProfile
            if (repo != null && profile != null) {
                repo.broadcastLessonMilestone(
                    myDisplayName = profile.displayName,
                    kind = NotificationKind.DAY_DONE,
                    message = "${profile.displayName} завершил(а) День $completedDay в Romanian Daily! 🎉",
                    acceptedBuddies = socialBuddies
                )
                if (nextStreak >= 3) {
                    repo.broadcastLessonMilestone(
                        myDisplayName = profile.displayName,
                        kind = NotificationKind.STREAK,
                        message = "У ${profile.displayName} уже $nextStreak дн. подряд без пропусков! 🔥",
                        acceptedBuddies = socialBuddies
                    )
                }
            }
        }
        showDayFinishedDialog = true
        currentScreen = "home"
    }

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

    fun startDailyFlow(forceFromStart: Boolean = false) {
        if (currentDay > lastCourseDay) {
            showCourseCompleteDialog = true
            return
        }
        catchUpMode = false
        if (forceFromStart) {
            dailyStep = 1
            coroutineScope.launch { repository.setStep(1) }
        } else {
            dailyStep = repository.currentStep.value.coerceIn(1, TOTAL_DAILY_STEPS)
        }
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
                        onClose = { currentScreen = "home" },
                        onSelectStep = { chosen ->
                            dailyStep = chosen.coerceIn(1, TOTAL_DAILY_STEPS)
                        }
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
                            Column(modifier = Modifier.fillMaxSize()) {
                                if (!ttsBannerDismissed) {
                                    TtsVoiceBanner(
                                        availability = ttsAvailability,
                                        detailRu = ttsStatusDetail,
                                        onInstallVoice = { ttsManager.openInstallTtsData(appContext) },
                                        onRecheck = { ttsManager.refreshDiagnostics() },
                                        onDismiss = { ttsBannerDismissed = true }
                                    )
                                }
                                HomeScreen(
                                    currentDay = currentDay.coerceAtMost(lastCourseDay),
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
                                    onStartDayFromBeginning = { startDailyFlow(forceFromStart = true) },
                                    savedStep = savedStep,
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
                                    wrongCount = wrongIds.size,
                                    modifier = Modifier.weight(1f)
                                )
                            }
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
                                    // Phase 1 (Study) — Step 1: New Words
                                    LessonScreen(
                                        words = dailyWords,
                                        stepTitle = "День $currentDay • Этап 1/12: Слова (карточки)",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onMarkWord = { wordId, isKnown ->
                                            coroutineScope.launch {
                                                repository.markResult(wordId, isKnown)
                                                repository.recordSkillAttempt(SkillType.VOCABULARY, wordId, isKnown, "daily_lesson")
                                            }
                                        },
                                        onFinishStep = {
                                            repository.grantPetBonus(xp = 15, coins = 8, happinessBoost = 4, reasonRu = "Этап 1: Новые слова")
                                            completeStep(2)
                                        },
                                        onSkipStep = { skipStep(2) },
                                        onBack = { currentScreen = "home" }
                                    )
                                }
                                2 -> {
                                    // Phase 1 (Study) — Step 2: Daily Examples & Sentences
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
                                        title = "День $currentDay • Этап 2/12: Предложения",
                                        showWordForms = false,
                                        finishButtonText = "Далее: Фразы дня",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onMark = { wordId, exRo, isKnown ->
                                            coroutineScope.launch {
                                                repository.markExample(wordId, exRo, isKnown)
                                                repository.recordSkillAttempt(SkillType.COMPREHENSION, wordId, isKnown, "daily_examples")
                                            }
                                        },
                                        onFinish = {
                                            repository.grantPetBonus(xp = 15, coins = 8, happinessBoost = 4, reasonRu = "Этап 2: Предложения")
                                            completeStep(3)
                                        },
                                        onSkipStep = { skipStep(3) },
                                        onBack = { dailyStep = 1 }
                                    )
                                }
                                3 -> {
                                    // Phase 1 (Study) — Step 3: Daily Phrases (100 phrases distributed across the course days)
                                    PhrasesStudyScreen(
                                        phrases = dailyPhrases,
                                        stepTitle = "День $currentDay • Этап 3/12: Фразы дня",
                                        finishButtonText = "Далее: Живой диалог",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onMarkPhrase = { phrase, isKnown ->
                                            coroutineScope.launch {
                                                repository.recordSkillAttempt(SkillType.COMPREHENSION, phrase.id, isKnown, "daily_phrases")
                                            }
                                        },
                                        onFinish = {
                                            repository.grantPetBonus(xp = 15, coins = 8, happinessBoost = 4, reasonRu = "Этап 3: Фразы дня")
                                            completeStep(4)
                                        },
                                        onSkipStep = { skipStep(4) },
                                        onBack = { dailyStep = 2 }
                                    )
                                }
                                4 -> {
                                    // Phase 1 (Study) — Step 4: Dialog of the day (порядок тем — в LiveDialogData)
                                    DialogsScreen(
                                        initialScenarioId = LiveDialogData.forDay(currentDay).id,
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onStopSpeaking = { ttsManager.stop() },
                                        finishButtonText = "Далее: Грамматика",
                                        onFinish = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 4: Живой диалог")
                                            completeStep(5)
                                        },
                                        onSkipStep = { skipStep(5) },
                                        onBack = { dailyStep = 3 }
                                    )
                                }
                                5 -> {
                                    // Phase 1 (Study) — Step 5: Grammar rule of the day (theory first, then short check)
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

                                    // Только пройденная лексика: слова дней 1..currentDay во всех формах + служебные слова.
                                    val studied = remember(words, currentDay, currentLanguage) {
                                        if (currentLanguage == AppLanguage.ROMANIAN) {
                                            StudiedVocabulary.build(words, currentDay)
                                        } else null
                                    }
                                    val allowedQuestions = repository.grammarQuestions.filter { q ->
                                        studied?.hasNoFutureWords(q.opts.joinToString(" ") + " " + q.why) ?: true
                                    }
                                    val tagged = if (tagForDay != null) {
                                        allowedQuestions.filter { it.tag == tagForDay }
                                    } else emptyList()
                                    val remaining = allowedQuestions.filter { q ->
                                        tagged.none { it.id == q.id }
                                    }
                                    val offset = if (remaining.isNotEmpty()) {
                                        ((currentDay - 1) * 5) % remaining.size
                                    } else 0
                                    val rotatedRemaining = if (remaining.isNotEmpty()) {
                                        remaining.drop(offset) + remaining.take(offset)
                                    } else emptyList()
                                    val dayQuestions = (tagged + rotatedRemaining).take(15)

                                    val dayRuleExamples = remember(currentDay, dailyWords, words, studied) {
                                        val collected = LinkedHashMap<String, Example>()
                                        fun addEx(ex: Example) {
                                            if (ex.ro.isNotBlank() && !collected.containsKey(ex.ro) &&
                                                (studied?.isKnownSentence(ex.ro) ?: true)
                                            ) {
                                                collected[ex.ro] = ex
                                            }
                                        }
                                        dailyWords.forEach { w ->
                                            w.examples.forEach { addEx(it) }
                                            RomanianWordForms.getDeclinedSentenceExamples(w.word, w.forms)
                                                .forEach { addEx(it) }
                                        }
                                        if (collected.size < 15 && words.isNotEmpty()) {
                                            // Добираем только из уже пройденных дней, не из будущих.
                                            val otherWords = words.filter { w ->
                                                dailyWords.none { it.id == w.id } &&
                                                    (studied == null || w.day < currentDay)
                                            }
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
                                        stepLabel = "День $currentDay • Этап 5/12: Грамматика",
                                        finishButtonText = "Далее: Глагол дня",
                                        onFinishStep = {
                                            repository.grantPetBonus(xp = 20, coins = 12, happinessBoost = 5, reasonRu = "Этап 5: Грамматика")
                                            completeStep(6)
                                        },
                                        onSkipStep = { skipStep(6) },
                                        onBack = { dailyStep = 4 }
                                    )
                                }
                                6 -> {
                                    // Phase 1 (Study) — Step 6: Verb of the day (conjugation table first, then drill)
                                    DailyVerbStepScreen(
                                        currentDay = currentDay,
                                        currentLanguage = currentLanguage,
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        stepLabel = "День $currentDay • Этап 6/12: Глагол дня",
                                        finishButtonText = "Далее: Числа и время",
                                        onFinishStep = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 6: Глагол дня")
                                            completeStep(7)
                                        },
                                        onSkipStep = { skipStep(7) },
                                        onBack = { dailyStep = 5 }
                                    )
                                }
                                7 -> {
                                    // Phase 1 (Study) — Step 7: Numbers, Time, Prices, and Days (cards first, then check)
                                    DailyNumbersStepScreen(
                                        currentDay = currentDay,
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        stepLabel = "День $currentDay • Этап 7/12: Числа, время и цены",
                                        finishButtonText = "Далее: Проверка (Письмо)",
                                        onAnswer = { itemDigits, isCorrect ->
                                            coroutineScope.launch {
                                                repository.recordSkillAttempt(SkillType.LISTENING, "num_$itemDigits", isCorrect, "daily_numbers")
                                            }
                                        },
                                        onFinishStep = {
                                            repository.grantPetBonus(xp = 15, coins = 8, happinessBoost = 4, reasonRu = "Этап 7: Числа, время и цены")
                                            completeStep(8)
                                        },
                                        onSkipStep = { skipStep(8) },
                                        onBack = { dailyStep = 6 }
                                    )
                                }
                                8 -> {
                                    // Phase 2 (Check) — Step 8: Spelling / Writing test
                                    WriteScreen(
                                        words = dailyWords,
                                        allWords = words,
                                        currentLanguage = currentLanguage,
                                        targetCount = 20,
                                        isWriteRussian = false,
                                        stepTitle = "День $currentDay • Этап 8/12: Правописание",
                                        finishButtonText = "Далее: Аудирование",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onAnswer = { wordId, isCorrect ->
                                            coroutineScope.launch {
                                                repository.markResult(wordId, isCorrect)
                                                repository.recordSkillAttempt(SkillType.VOCABULARY, wordId, isCorrect, "daily_write")
                                            }
                                        },
                                        onFinish = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 8: Правописание")
                                            completeStep(9)
                                        },
                                        onSkipStep = { skipStep(9) },
                                        onBack = { dailyStep = 7 }
                                    )
                                }
                                9 -> {
                                    // Phase 2 (Check) — Step 9: Listening comprehension (strictly today's words)
                                    ListeningScreen(
                                        wordsPool = dailyWords.ifEmpty { words.take(10) },
                                        distractorPool = words,
                                        maxQuestions = 18,
                                        prioritizeFirst = true,
                                        stepTitle = "День $currentDay • Этап 9/12: Аудирование",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onAnswer = { wordId, isCorrect ->
                                            coroutineScope.launch {
                                                repository.markResult(wordId, isCorrect)
                                                repository.recordSkillAttempt(SkillType.LISTENING, wordId, isCorrect, "daily_listening")
                                            }
                                        },
                                        finishButtonText = "Далее: Произношение",
                                        onFinish = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 9: Аудирование")
                                            completeStep(10)
                                        },
                                        onSkipStep = { skipStep(10) },
                                        onBack = { dailyStep = 8 }
                                    )
                                }
                                10 -> {
                                    // Phase 2 (Check) — Step 10: Pronunciation of today's words and examples
                                    PronunciationScreen(
                                        currentLanguage = currentLanguage,
                                        wordsPool = dailyWords.ifEmpty { words.take(10) },
                                        prioritizeWordsPool = true,
                                        maxExercises = 12,
                                        stepTitle = "День $currentDay • Этап 10/12: Произношение",
                                        finishButtonText = "Далее: Конструктор фраз",
                                        onSpeak = { text -> ttsManager.speakNormal(text) },
                                        onSpeakSlow = { text -> ttsManager.speakSlow(text) },
                                        onEvaluated = { phraseRo, isGood ->
                                            coroutineScope.launch {
                                                repository.recordSkillAttempt(SkillType.PRONUNCIATION, phraseRo, isGood, "daily_pronunciation")
                                            }
                                        },
                                        onFinish = {
                                            repository.grantPetBonus(xp = 18, coins = 10, happinessBoost = 5, reasonRu = "Этап 10: Произношение")
                                            completeStep(11)
                                        },
                                        onSkipStep = { skipStep(11) },
                                        onBack = { dailyStep = 9 }
                                    )
                                }
                                11 -> {
                                    // Phase 2 (Check) — Step 11: Sentence Builder (now after words, sentences, verb!)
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
                                        stepTitle = "День $currentDay • Этап 11/12: Конструктор",
                                        onSpeak = { text -> ttsManager.speak(text) },
                                        onAnswer = { sentenceRo, isCorrect ->
                                            coroutineScope.launch {
                                                repository.recordSkillAttempt(SkillType.SPEAKING, sentenceRo, isCorrect, "daily_sentence_builder")
                                            }
                                        },
                                        finishButtonText = "Далее: Сцены на румынском",
                                        onFinish = {
                                            repository.grantPetBonus(xp = 20, coins = 10, happinessBoost = 5, reasonRu = "Этап 11: Конструктор")
                                            completeStep(12)
                                        },
                                        onSkipStep = { skipStep(12) },
                                        onBack = { dailyStep = 10 }
                                    )
                                }
                                12 -> {
                                    // Phase 2 (Check) — Step 12: Final step — Romanian Naturally Course slice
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
                                            stepTitlePrefix = "День $currentDay • Тема ${dailyNaturalTheme?.themeNumber ?: 1}/${dailyNaturalTheme?.themesTotal ?: 1} • Урок ${dailyNaturalTheme?.part ?: 1}/${dailyNaturalTheme?.partsTotal ?: 1}",
                                            theme = dailyNaturalTheme,
                                            finishButtonText = "Завершить день 🎉",
                                            onFinishStep = {
                                                repository.grantPetBonus(xp = 20, coins = 12, happinessBoost = 6, reasonRu = "Этап 12: Курс Natural")
                                                finishDay(skippedLast = false)
                                            },
                                            onSkipStep = { finishDay(skippedLast = true) },
                                            onBack = { dailyStep = 11 }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { finishDay(skippedLast = false) }
                                    }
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
                                lastBackupLabel = repository.getLastBackupLabel(),
                                onExportJson = { repository.exportBackupJson() },
                                onImportJson = { json -> repository.importBackupJson(json) },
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
                                onStopSpeaking = { ttsManager.stop() },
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

                        "friends" -> {
                            FriendsScreen(
                                currentUser = currentUser,
                                localProgress = localProgress,
                                onBack = { currentScreen = "home" }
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

            // День не засчитан: пропущено слишком много этапов
            if (showTooManySkipsDialog) {
                TooManySkipsDialog(
                    skippedCount = skippedSteps.size,
                    onCatchUp = {
                        showTooManySkipsDialog = false
                        catchUpMode = true
                        dailyStep = skippedSteps.minOrNull() ?: 1
                        currentScreen = "daily_flow"
                    },
                    onLater = {
                        showTooManySkipsDialog = false
                        currentScreen = "home"
                    }
                )
            }

            // Все дни курса пройдены
            if (showCourseCompleteDialog) {
                CourseCompleteDialog(
                    lastCourseDay = lastCourseDay,
                    onRestart = {
                        showCourseCompleteDialog = false
                        coroutineScope.launch { repository.setDay(1, resetStep = true) }
                        repository.saveSkippedSteps(1, emptySet())
                    },
                    onPractice = {
                        showCourseCompleteDialog = false
                        currentScreen = "practice"
                    },
                    onDismiss = { showCourseCompleteDialog = false }
                )
            }

            // Поздравление по завершении дня
            if (showDayFinishedDialog) {
                DayFinishedDialog(
                    streak = streak,
                    finishedLastCourseDay = finishedLastCourseDay,
                    petAdopted = petState.isAdopted,
                    petName = petState.name,
                    onContinue = {
                        showDayFinishedDialog = false
                        currentScreen = "home"
                    }
                )
            }
            }
        }
    }
}
