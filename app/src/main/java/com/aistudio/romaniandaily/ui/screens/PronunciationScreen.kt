package com.aistudio.romaniandaily.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.aistudio.romaniandaily.data.model.AppLanguage
import com.aistudio.romaniandaily.data.model.Word
import com.aistudio.romaniandaily.data.repository.CitizenshipData
import com.aistudio.romaniandaily.ui.components.DualSpeedAudioBar
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*

data class PronunciationExercise(
    val ro: String,
    val ru: String,
    val phonetics: String,
    val category: String
)

@Composable
fun PronunciationScreen(
    currentLanguage: AppLanguage = AppLanguage.ROMANIAN,
    wordsPool: List<Word>,
    onSpeak: (String) -> Unit,
    onSpeakSlow: ((String) -> Unit)? = null,
    onEvaluated: ((phraseRo: String, isGood: Boolean) -> Unit)? = null,
    onBack: () -> Unit,
    stepTitle: String? = null,
    prioritizeWordsPool: Boolean = false,
    maxExercises: Int = 18,
    finishButtonText: String = "Далее: Конструктор фраз ⏩",
    onFinish: (() -> Unit)? = null,
    onSkipStep: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val exercises = remember(wordsPool, currentLanguage, prioritizeWordsPool, maxExercises) {
        val list = mutableListOf<PronunciationExercise>()

        if (prioritizeWordsPool && wordsPool.isNotEmpty()) {
            wordsPool.take(maxExercises).forEach { w ->
                list.add(
                    PronunciationExercise(
                        ro = w.word,
                        ru = w.translation,
                        phonetics = w.transcription.ifEmpty { w.word },
                        category = "Слово урока"
                    )
                )
                w.examples.firstOrNull()?.let { ex ->
                    if (list.size < maxExercises) {
                        list.add(
                            PronunciationExercise(
                                ro = ex.ro,
                                ru = ex.ru,
                                phonetics = ex.transcription.ifEmpty { ex.ro },
                                category = "Фраза урока"
                            )
                        )
                    }
                }
            }
        }

        if (!prioritizeWordsPool || list.size < 3) {
            when (currentLanguage) {
                AppLanguage.ROMANIAN -> {
                    if (!prioritizeWordsPool) {
                        CitizenshipData.oathLines.forEachIndexed { index, pair ->
                            list.add(
                                PronunciationExercise(
                                    ro = pair.first.replace(Regex("[.,;]"), "").trim(),
                                    ru = pair.second,
                                    phonetics = CitizenshipData.oathPhonetics[index],
                                    category = "Присяга ANC"
                                )
                            )
                        }
                    }
                    list.add(PronunciationExercise("Bună ziua, mă numesc Andrei", "Добрый день, меня зовут Андрей", "Бунэ зиуа, мэ нумеск Андрей", "Приветствие"))
                    list.add(PronunciationExercise("Vorbesc puțin limba română", "Я немного говорю по-румынски", "Ворбеск пуцин лимба ромынэ", "Разговор"))
                    list.add(PronunciationExercise("Vă rog frumos să repetați întrebarea", "Пожалуйста, повторите вопрос", "Вэ рог фрумос сэ репетаць ынтребаря", "Просьба"))
                    if (!prioritizeWordsPool) {
                        list.add(PronunciationExercise("Doresc să depun jurământul de credință", "Желаю принять присягу на верность", "Дореск сэ депун журэмынтул де крединцэ", "Комиссия"))
                        list.add(PronunciationExercise("Trăiască România", "Да здравствует Румыния!", "Трэяскэ Ромыния", "Патриотизм"))
                    }
                }
                AppLanguage.ENGLISH -> {
                    list.add(PronunciationExercise("Hello, my name is Alex", "Добрый день, меня зовут Алекс", "Хеллоу, май нейм из Алекс", "Приветствие"))
                    list.add(PronunciationExercise("I am learning English every day", "Я учу английский каждый день", "Ай эм лёрнинг инглиш эври дэй", "Обучение"))
                    list.add(PronunciationExercise("Could you please repeat that?", "Не могли бы вы повторить?", "Куд ю плиз рипит зэт?", "Просьба"))
                    list.add(PronunciationExercise("Nice to meet you", "Приятно познакомиться", "Найс ту мит ю", "Знакомство"))
                    list.add(PronunciationExercise("Have a wonderful day!", "Замечательного дня!", "Хэв э вандерфул дэй!", "Пожелание"))
                }
                AppLanguage.GERMAN -> {
                    list.add(PronunciationExercise("Guten Tag, ich heiße Alex", "Добрый день, меня зовут Алекс", "Гутен таг, их хайсе Алекс", "Приветствие"))
                    list.add(PronunciationExercise("Ich lerne jeden Tag Deutsch", "Я учу немецкий каждый день", "Их лерне йеден таг дойч", "Обучение"))
                    list.add(PronunciationExercise("Können Sie das bitte wiederholen?", "Не могли бы вы повторить?", "Кённен зи дас битте видерхолен?", "Просьба"))
                    list.add(PronunciationExercise("Freut mich, Sie kennenzulernen", "Приятно познакомиться", "Фройт мих, зи кенненцулернен", "Знакомство"))
                    list.add(PronunciationExercise("Einen schönen Tag noch!", "Хорошего дня!", "Айнен шёнен таг нох!", "Пожелание"))
                }
            }
            if (!prioritizeWordsPool) {
                wordsPool.take(12).forEach { w ->
                    list.add(
                        PronunciationExercise(
                            ro = w.word,
                            ru = w.translation,
                            phonetics = w.transcription,
                            category = "Слова курса"
                        )
                    )
                }
            }
        }
        list.take(maxExercises)
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var recognizedText by remember { mutableStateOf<String?>(null) }
    var accuracyPercent by remember { mutableStateOf<Int?>(null) }
    var isListening by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    val currentExercise = exercises.getOrNull(currentIndex) ?: exercises.first()

    fun evaluateSpoken(spoken: String?) {
        isListening = false
        isProcessing = false
        if (!spoken.isNullOrBlank()) {
            recognizedText = spoken
            // Calculate match percentage
            val targetWords = currentExercise.ro.lowercase()
                .replace(Regex("[^a-zăîâșț0-9\\s]"), "")
                .split("\\s+".toRegex())
                .filter { it.isNotBlank() }
            val userWords = spoken.lowercase()
                .replace(Regex("[^a-zăîâșț0-9\\s]"), "")
                .split("\\s+".toRegex())
                .filter { it.isNotBlank() }

            var matchedCount = 0
            targetWords.forEach { tw ->
                if (userWords.any { uw -> uw == tw || uw.contains(tw) || tw.contains(uw) }) {
                    matchedCount++
                }
            }
            val pct = if (targetWords.isNotEmpty()) (matchedCount * 100) / targetWords.size else 0
            accuracyPercent = pct.coerceIn(0, 100)
            onEvaluated?.invoke(currentExercise.ro, pct >= 70)
        } else {
            Toast.makeText(context, "Речь не распознана, попробуйте еще раз", Toast.LENGTH_SHORT).show()
        }
    }

    // Fallback system dialog launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        isProcessing = false
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            evaluateSpoken(spoken)
        }
    }

    // Direct SpeechRecognizer instance for instant stop and fast endOfSpeech response
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    DisposableEffect(context) {
        val recognizer = if (SpeechRecognizer.isRecognitionAvailable(context)) {
            try {
                SpeechRecognizer.createSpeechRecognizer(context)
            } catch (_: Exception) {
                null
            }
        } else null
        speechRecognizer = recognizer

        onDispose {
            try {
                recognizer?.destroy()
            } catch (_: Exception) {}
        }
    }

    fun buildSpeechIntent(): Intent {
        val langTag = when (currentLanguage) {
            AppLanguage.ROMANIAN -> "ro-RO"
            AppLanguage.ENGLISH -> "en-US"
            AppLanguage.GERMAN -> "de-DE"
        }
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
            putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf(currentLanguage.code))
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Произнесите: ${currentExercise.ro}")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            // Critical: minimize silence wait times to instantly shut off mic when user stops speaking
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 400L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 500L)
            putExtra("android.speech.extras.SPEECH_INPUT_MINIMUM_LENGTH_MILLIS", 500L)
            putExtra("android.speech.extras.SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS", 500L)
            putExtra("android.speech.extras.SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS", 400L)
        }
    }

    fun stopListeningImmediately() {
        if (isListening) {
            isListening = false
            isProcessing = true
            try {
                speechRecognizer?.stopListening()
            } catch (_: Exception) {}
        }
    }

    fun startListeningFlow() {
        if (isListening) {
            stopListeningImmediately()
            return
        }

        recognizedText = null
        accuracyPercent = null
        val recognizer = speechRecognizer

        if (recognizer != null && SpeechRecognizer.isRecognitionAvailable(context)) {
            try {
                isListening = true
                isProcessing = false
                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        isProcessing = false
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        // Immediately inform user and shut down active mic state
                        isListening = false
                        isProcessing = true
                    }
                    override fun onError(error: Int) {
                        isListening = false
                        isProcessing = false
                        // Fallback to launcher dialog if speech recognition error
                        if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                            Toast.makeText(context, "Звук не обнаружен. Нажмите ещё раз", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        evaluateSpoken(matches?.firstOrNull())
                    }
                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!partial.isNullOrBlank()) {
                            recognizedText = partial
                        }
                    }
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                recognizer.startListening(buildSpeechIntent())
            } catch (_: Exception) {
                isListening = false
                isProcessing = false
                speechLauncher.launch(buildSpeechIntent())
            }
        } else {
            isListening = true
            try {
                speechLauncher.launch(buildSpeechIntent())
            } catch (_: Exception) {
                isListening = false
                Toast.makeText(context, "Голосовой ввод недоступен на этом устройстве", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startListeningFlow()
        } else {
            Toast.makeText(context, "Для распознавания речи требуется разрешение на микрофон", Toast.LENGTH_LONG).show()
        }
    }

    fun onMicClicked() {
        if (isListening) {
            stopListeningImmediately()
            return
        }
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            startListeningFlow()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Pulsing animation when listening
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val micButtonColor by animateColorAsState(
        targetValue = when {
            isListening -> BadRedLight
            isProcessing -> MaterialTheme.colorScheme.secondary
            else -> MaterialTheme.colorScheme.primary
        },
        label = "mic_color"
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(18.dp)
    ) {
        TopBackButton(onBack = onBack, title = stepTitle ?: "", onSkip = onSkipStep)

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Произношение",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Быстрый микрофон с моментальной остановкой",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${currentIndex + 1}/${exercises.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Exercise Card
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = currentExercise.category.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = currentExercise.ro,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = currentExercise.ru,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "[ ${currentExercise.phonetics} ]",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Dual-speed reference playback (Normal & Slow)
                DualSpeedAudioBar(
                    onSpeakNormal = { onSpeak(currentExercise.ro) },
                    onSpeakSlow = { (onSpeakSlow ?: onSpeak)(currentExercise.ro) },
                    normalLabel = "Эталон обычно",
                    slowLabel = "Эталон медленно"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Feedback / Result Area
        if (accuracyPercent != null) {
            val pct = accuracyPercent!!
            val isGood = pct >= 70
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isGood) AppPalette.successContainer else AppPalette.dangerContainer,
                border = BorderStroke(1.dp, if (isGood) AppPalette.success else AppPalette.danger),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (pct >= 90) "🌟 Слова распознаны уверенно!"
                        else if (pct >= 70) "👍 Речь разборчива!"
                        else "🔄 Попробуйте произнести ещё раз",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGood) AppPalette.success else AppPalette.danger
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Совпадение распознанных слов: $pct%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (!recognizedText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Распознано (ASR): «$recognizedText»",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Обычный Speech-to-Text оценивает разборчивость слов, а не фонемы или акцент.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Big Microphone Button with Quick Stop
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(100.dp)
            ) {
                // Pulse background circle
                if (isListening) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(BadRedLight.copy(alpha = 0.25f))
                    )
                }

                IconButton(
                    onClick = { onMicClicked() },
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(micButtonColor)
                        .testTag("btn_mic")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isListening) "Остановить запись" else "Сказать в микрофон",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Instant status text and quick stop guide
            if (isListening) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(BadRedLight)
                    )
                    Text(
                        text = "Слушаю... Нажмите кнопку, чтобы завершить",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BadRedLight
                    )
                }
            } else if (isProcessing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Обработка речи...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                Text(
                    text = "Нажмите на микрофон и произнесите фразу",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick Stop Pill Button during listening
            AnimatedVisibility(visible = isListening) {
                Button(
                    onClick = { stopListeningImmediately() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = BadRedLight),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .testTag("btn_mic_stop_pill")
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Готово (завершить запись)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Navigation Footer: Previous / Next
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    if (currentIndex > 0) {
                        stopListeningImmediately()
                        currentIndex--
                        recognizedText = null
                        accuracyPercent = null
                    }
                },
                enabled = currentIndex > 0,
                shape = CircleShape
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Назад")
            }

            val isLast = currentIndex >= exercises.size - 1
            Button(
                onClick = {
                    if (!isLast) {
                        stopListeningImmediately()
                        currentIndex++
                        recognizedText = null
                        accuracyPercent = null
                    } else if (onFinish != null) {
                        stopListeningImmediately()
                        onFinish()
                    }
                },
                enabled = !isLast || onFinish != null,
                shape = CircleShape
            ) {
                Text(if (isLast && onFinish != null) "Завершить этап" else "Следующая")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }

        if (onFinish != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    stopListeningImmediately()
                    onFinish()
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_pronunciation_finish_step")
            ) {
                Text(finishButtonText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
