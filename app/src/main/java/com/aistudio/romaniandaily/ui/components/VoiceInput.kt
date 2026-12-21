package com.aistudio.romaniandaily.ui.components

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/** Голосовой ввод: распознаёт речь и отдаёт варианты текста, самый вероятный — первым. */
class VoiceInputController internal constructor(
    private val context: Context,
    private val languageTag: String
) {
    var isListening by mutableStateOf(false)
        private set
    var errorRu by mutableStateOf<String?>(null)
        internal set

    internal var onPartial: (String) -> Unit = {}
    internal var onResult: (List<String>) -> Unit = {}
    internal var launchDialog: (Intent) -> Unit = {}
    internal var askPermission: () -> Unit = {}

    private var recognizer: SpeechRecognizer? = null

    fun start() {
        errorRu = null
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            // Нет службы распознавания — пробуем системное окно голосового ввода
            openSystemDialog()
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) listen() else askPermission()
    }

    /** Закончить говорить: то, что уже сказано, будет распознано. */
    fun stop() {
        recognizer?.stopListening()
    }

    /** Прервать без результата. */
    fun cancel() {
        isListening = false
        recognizer?.destroy()
        recognizer = null
    }

    internal fun onPermission(granted: Boolean) {
        if (granted) {
            listen()
        } else {
            errorRu = "Нет доступа к микрофону. Разрешите его в настройках телефона или напишите ответ."
        }
    }

    private fun listen() {
        cancel()
        try {
            val r = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = r
            r.setRecognitionListener(Listener(r))
            isListening = true
            r.startListening(intent())
        } catch (_: Exception) {
            cancel()
            openSystemDialog()
        }
    }

    private fun openSystemDialog() {
        try {
            launchDialog(intent())
        } catch (_: ActivityNotFoundException) {
            errorRu = "На телефоне нет распознавания речи. Установите приложение Google или напишите ответ."
        }
    }

    private fun intent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Говорите по-румынски")
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        // Ученику нужно время подумать между словами
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
    }

    /** События от уже отменённого распознавателя пропускаются. */
    private inner class Listener(private val owner: SpeechRecognizer) : RecognitionListener {
        private val active get() = recognizer === owner

        override fun onPartialResults(partialResults: Bundle?) {
            val text = texts(partialResults).firstOrNull() ?: return
            if (active) onPartial(text)
        }

        override fun onResults(results: Bundle?) {
            if (!active) return
            cancel()
            val list = texts(results)
            if (list.isEmpty()) errorRu = NOT_HEARD else onResult(list)
        }

        override fun onError(error: Int) {
            if (!active) return
            cancel()
            errorRu = when (error) {
                SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> NOT_HEARD
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT, SpeechRecognizer.ERROR_SERVER ->
                    "Для распознавания речи нужен интернет. Можно написать ответ."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                    "Нет доступа к микрофону. Разрешите его в настройках телефона."
                ERROR_LANGUAGE_NOT_SUPPORTED, ERROR_LANGUAGE_UNAVAILABLE ->
                    "Телефон не распознаёт румынскую речь. Добавьте румынский язык в голосовом вводе Google."
                else -> "Не получилось распознать речь. Попробуйте ещё раз."
            }
        }

        private fun texts(b: Bundle?) =
            b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty().filter { it.isNotBlank() }

        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private companion object {
        const val NOT_HEARD = "Не расслышал. Нажмите на микрофон и скажите ещё раз."

        // Константы SpeechRecognizer из API 31, а minSdk ниже
        const val ERROR_LANGUAGE_NOT_SUPPORTED = 12
        const val ERROR_LANGUAGE_UNAVAILABLE = 13
    }
}

@Composable
fun rememberVoiceInput(
    languageTag: String,
    onPartial: (String) -> Unit,
    onResult: (List<String>) -> Unit
): VoiceInputController {
    val context = LocalContext.current
    val controller = remember(languageTag) { VoiceInputController(context, languageTag) }

    val dialogLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val list = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty().filter { it.isNotBlank() }
            if (list.isNotEmpty()) controller.onResult(list)
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        controller.onPermission(granted)
    }

    SideEffect {
        controller.onPartial = onPartial
        controller.onResult = onResult
        controller.launchDialog = { dialogLauncher.launch(it) }
        controller.askPermission = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
    }
    DisposableEffect(controller) { onDispose { controller.cancel() } }
    return controller
}
