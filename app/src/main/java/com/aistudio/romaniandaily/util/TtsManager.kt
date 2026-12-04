package com.aistudio.romaniandaily.util

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class TtsAvailability {
    INITIALIZING,
    READY_NATIVE,
    READY_FALLBACK,
    NO_ENGINE_OR_DATA
}

class TtsManager(private val context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var speechRate = 0.85f
    private var currentLocale: Locale = Locale("ro", "RO")
    private var activeSpokenLocale: Locale? = null
    private var triedGoogleTtsFallback = false
    private var currentEnginePackage: String? = null

    private val pendingUtterances = mutableListOf<Pair<String, Float?>>()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _availability = MutableStateFlow(TtsAvailability.INITIALIZING)
    val availability: StateFlow<TtsAvailability> = _availability.asStateFlow()

    private val _statusDetailRu = MutableStateFlow("Инициализация голосового движка...")
    val statusDetailRu: StateFlow<String> = _statusDetailRu.asStateFlow()

    private val _isMediaMuted = MutableStateFlow(false)
    val isMediaMuted: StateFlow<Boolean> = _isMediaMuted.asStateFlow()

    init {
        initTts(enginePackage = null)
    }

    private fun initTts(enginePackage: String?) {
        val startInit = {
            try {
                isReady = false
                _availability.value = TtsAvailability.INITIALIZING
                try {
                    tts?.stop()
                    tts?.shutdown()
                } catch (_: Exception) {
                }
                currentEnginePackage = enginePackage
                tts = if (enginePackage.isNullOrBlank()) {
                    TextToSpeech(appContext, this)
                } else {
                    TextToSpeech(appContext, this, enginePackage)
                }
            } catch (e: Exception) {
                Log.e("TtsManager", "Failed to instantiate TextToSpeech (engine=$enginePackage)", e)
                _availability.value = TtsAvailability.NO_ENGINE_OR_DATA
                _statusDetailRu.value = "Не удалось запустить голосовой движок на устройстве."
            }
        }

        if (Looper.myLooper() == Looper.getMainLooper()) {
            startInit()
        } else {
            mainHandler.post(startInit)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val ttsEngine = tts ?: return
            try {
                ttsEngine.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
            } catch (e: Exception) {
                Log.w("TtsManager", "Failed to set AudioAttributes", e)
            }

            setupProgressListener(ttsEngine)

            // If default engine lacks native language, try Google TTS engine once if installed
            if (!triedGoogleTtsFallback && !hasNativeSupport(ttsEngine, currentLocale)) {
                val hasGoogleTts = try {
                    ttsEngine.engines.any { it.name == GOOGLE_TTS_PACKAGE }
                } catch (_: Exception) {
                    false
                }
                if (hasGoogleTts && currentEnginePackage != GOOGLE_TTS_PACKAGE) {
                    triedGoogleTtsFallback = true
                    Log.d("TtsManager", "Default TTS engine lacks ${currentLocale.language}, switching to Google TTS")
                    initTts(GOOGLE_TTS_PACKAGE)
                    return
                }
            }

            applyLocaleWithFallback(ttsEngine, currentLocale)
            ttsEngine.setSpeechRate(speechRate)
            isReady = true
            checkMediaVolume()

            synchronized(pendingUtterances) {
                if (pendingUtterances.isNotEmpty()) {
                    val last = pendingUtterances.last()
                    pendingUtterances.clear()
                    speak(last.first, last.second)
                }
            }
        } else {
            Log.e("TtsManager", "TTS initialization failed with status=$status, engine=$currentEnginePackage")
            if (!triedGoogleTtsFallback && currentEnginePackage != GOOGLE_TTS_PACKAGE) {
                triedGoogleTtsFallback = true
                initTts(GOOGLE_TTS_PACKAGE)
            } else {
                isReady = false
                _availability.value = TtsAvailability.NO_ENGINE_OR_DATA
                _statusDetailRu.value = "Голосовой движок (TTS) не найден или отключён в настройках Android."
            }
        }
    }

    private fun setupProgressListener(ttsEngine: TextToSpeech) {
        ttsEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
                Log.w("TtsManager", "Utterance playback error: $utteranceId")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _isSpeaking.value = false
                Log.w("TtsManager", "Utterance playback error: $utteranceId, code: $errorCode")
                // Code -4/-1 often means missing voice data for selected locale; switch to fallback automatically
                if (errorCode == TextToSpeech.ERROR_NOT_INSTALLED_YET || errorCode == TextToSpeech.ERROR_SYNTHESIS) {
                    mainHandler.post {
                        tts?.let { engine ->
                            if (_availability.value == TtsAvailability.READY_NATIVE) {
                                applyFallbackLocale(engine, currentLocale)
                            }
                        }
                    }
                }
            }
        })
    }

    private fun isVoiceInstalled(voice: android.speech.tts.Voice): Boolean {
        val features = try {
            voice.features
        } catch (_: Exception) {
            null
        }
        return features == null || !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
    }

    private fun hasNativeSupport(ttsEngine: TextToSpeech, locale: Locale): Boolean {
        val candidates = buildNativeCandidates(locale)
        return candidates.any { cand ->
            try {
                ttsEngine.isLanguageAvailable(cand) >= TextToSpeech.LANG_AVAILABLE
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun buildNativeCandidates(locale: Locale): List<Locale> {
        val list = mutableListOf(locale, Locale(locale.language))
        if (locale.language.equals("ro", ignoreCase = true)) {
            list.add(Locale("ro", "MD"))
        }
        return list.distinct()
    }

    private fun pickInstalledVoice(ttsEngine: TextToSpeech, targetLocale: Locale): android.speech.tts.Voice? {
        return try {
            val allVoices = ttsEngine.voices?.filter { isVoiceInstalled(it) }.orEmpty()
            allVoices.firstOrNull { voice ->
                voice.locale.language.equals(targetLocale.language, ignoreCase = true) &&
                    voice.locale.country.equals(targetLocale.country, ignoreCase = true) &&
                    !voice.isNetworkConnectionRequired
            } ?: allVoices.firstOrNull { voice ->
                voice.locale.language.equals(targetLocale.language, ignoreCase = true) &&
                    !voice.isNetworkConnectionRequired
            } ?: allVoices.firstOrNull { voice ->
                voice.locale.language.equals(targetLocale.language, ignoreCase = true)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun applyLocaleWithFallback(ttsEngine: TextToSpeech, requested: Locale) {
        try {
            // 1. Try native candidates
            for (candidate in buildNativeCandidates(requested)) {
                val avail = try {
                    ttsEngine.isLanguageAvailable(candidate)
                } catch (_: Exception) {
                    TextToSpeech.LANG_NOT_SUPPORTED
                }
                if (avail >= TextToSpeech.LANG_AVAILABLE) {
                    val res = ttsEngine.setLanguage(candidate)
                    if (res >= TextToSpeech.LANG_AVAILABLE) {
                        val matchingVoice = pickInstalledVoice(ttsEngine, candidate)
                        if (matchingVoice != null) {
                            try {
                                ttsEngine.voice = matchingVoice
                            } catch (_: Exception) {
                            }
                        }

                        activeSpokenLocale = candidate
                        _availability.value = TtsAvailability.READY_NATIVE
                        _statusDetailRu.value = "Активен голос: ${candidate.displayLanguage} (${candidate.toLanguageTag()})"
                        Log.d("TtsManager", "Using native TTS locale: $candidate, voice=${matchingVoice?.name}")
                        return
                    }
                }
            }

            // 2. Native voice missing/unsupported — pick an installed fallback voice so audio still works!
            applyFallbackLocale(ttsEngine, requested)
        } catch (e: Exception) {
            Log.e("TtsManager", "Error applying locale $requested", e)
            applyFallbackLocale(ttsEngine, requested)
        }
    }

    private fun applyFallbackLocale(ttsEngine: TextToSpeech, requested: Locale) {
        val fallbackCandidates = mutableListOf(
            Locale("it", "IT"),
            Locale("es", "ES"),
            Locale("fr", "FR"),
            Locale("pt", "PT"),
            Locale("de", "DE"),
            Locale.US,
            Locale("en", "GB"),
            Locale.ENGLISH,
            Locale("ru", "RU")
        )
        try {
            ttsEngine.defaultVoice?.takeIf { isVoiceInstalled(it) }?.locale?.let { fallbackCandidates.add(it) }
            ttsEngine.voices?.filter { isVoiceInstalled(it) && !it.isNetworkConnectionRequired }
                ?.forEach { fallbackCandidates.add(it.locale) }
            ttsEngine.availableLanguages?.forEach { fallbackCandidates.add(it) }
        } catch (_: Exception) {
        }

        for (fallback in fallbackCandidates.distinct()) {
            try {
                if (ttsEngine.isLanguageAvailable(fallback) >= TextToSpeech.LANG_AVAILABLE) {
                    val res = ttsEngine.setLanguage(fallback)
                    if (res >= TextToSpeech.LANG_AVAILABLE) {
                        pickInstalledVoice(ttsEngine, fallback)?.let { v ->
                            try {
                                ttsEngine.voice = v
                            } catch (_: Exception) {
                            }
                        }
                        activeSpokenLocale = fallback
                        _availability.value = TtsAvailability.READY_FALLBACK
                        _statusDetailRu.value =
                            "Языковой пакет «${requested.displayLanguage}» не установлен на устройстве. Используется резервный голос (${fallback.displayName})."
                        Log.w("TtsManager", "Romanian TTS unavailable; fell back to $fallback")
                        return
                    }
                }
            } catch (_: Exception) {
            }
        }

        // Last resort: check if defaultVoice can still synthesize
        val fallbackDefault = try {
            ttsEngine.defaultVoice?.takeIf { isVoiceInstalled(it) }
        } catch (_: Exception) {
            null
        }
        if (fallbackDefault != null) {
            try {
                ttsEngine.voice = fallbackDefault
                activeSpokenLocale = fallbackDefault.locale
                _availability.value = TtsAvailability.READY_FALLBACK
                _statusDetailRu.value =
                    "Румынский голос не найден. Используется голос устройства (${fallbackDefault.locale.displayName})."
                return
            } catch (_: Exception) {
            }
        }

        activeSpokenLocale = Locale.getDefault()
        _availability.value = TtsAvailability.NO_ENGINE_OR_DATA
        _statusDetailRu.value = "На устройстве не установлены голосовые пакеты TTS. Нажмите «Установить голос»."
    }

    fun refreshDiagnostics() {
        checkMediaVolume()
        if (!isReady || _availability.value == TtsAvailability.NO_ENGINE_OR_DATA) {
            triedGoogleTtsFallback = false
            initTts(null)
        } else {
            tts?.let { applyLocaleWithFallback(it, currentLocale) }
        }
    }

    fun setLanguageLocale(locale: Locale) {
        currentLocale = locale
        if (isReady) {
            tts?.let { applyLocaleWithFallback(it, locale) }
        }
    }

    fun setRate(rate: Float) {
        speechRate = rate.coerceIn(0.5f, 1.5f)
        if (isReady) {
            tts?.setSpeechRate(speechRate)
        }
    }

    fun getRate(): Float = speechRate

    /**
     * Natural speed playback for immersion (Romanian Naturally dual-speed audio).
     * Does not overwrite the user's saved speechRate preference.
     */
    fun speakNormal(text: String) {
        speak(text, rateOverride = maxOf(speechRate, 0.95f))
    }

    /**
     * Slow articulated playback without altering saved speechRate setting.
     */
    fun speakSlow(text: String) {
        speak(text, rateOverride = 0.60f)
    }

    fun checkMediaVolume(): Boolean {
        return try {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val vol = am?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 1
            val muted = vol == 0
            _isMediaMuted.value = muted
            muted
        } catch (_: Exception) {
            false
        }
    }

    fun speak(text: String, rateOverride: Float? = null) {
        if (text.isBlank()) return

        val cleanedText = sanitizeForSpeech(text)
        if (cleanedText.isBlank()) return

        checkMediaVolume()

        if (!isReady) {
            Log.w("TtsManager", "TTS not ready yet, queuing text: $cleanedText")
            synchronized(pendingUtterances) {
                pendingUtterances.add(cleanedText to rateOverride)
            }
            if (tts == null) {
                initTts(currentEnginePackage)
            }
            return
        }

        val engine = tts ?: run {
            initTts(currentEnginePackage)
            return
        }

        try {
            val textToSpeak = if (
                _availability.value == TtsAvailability.READY_FALLBACK &&
                currentLocale.language.equals("ro", ignoreCase = true) &&
                activeSpokenLocale?.language.equals("en", ignoreCase = true)
            ) {
                adaptRomanianForEnglishFallback(cleanedText)
            } else {
                cleanedText
            }

            engine.setSpeechRate((rateOverride ?: speechRate).coerceIn(0.5f, 1.5f))

            val params = Bundle().apply {
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            val utteranceId = "Utterance_${System.currentTimeMillis()}"
            // Note: QUEUE_FLUSH already stops any active speech cleanly without binder stop()/speak() race
            val result = engine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (result == TextToSpeech.ERROR) {
                Log.w("TtsManager", "TTS speak returned ERROR for '$textToSpeak', retrying with fallback recovery")
                applyFallbackLocale(engine, currentLocale)
                val retryResult = engine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, params, "${utteranceId}_retry")
                if (retryResult == TextToSpeech.ERROR) {
                    initTts(null)
                }
            }
        } catch (e: Exception) {
            Log.e("TtsManager", "Exception during TTS speak", e)
        }
    }

    private fun sanitizeForSpeech(raw: String): String {
        return raw
            .replace("→", ". ")
            .replace("•", ", ")
            .replace(Regex("\\[.*?\\]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun adaptRomanianForEnglishFallback(text: String): String {
        return text
            .replace("ș", "sh").replace("Ș", "Sh")
            .replace("ş", "sh").replace("Ş", "Sh")
            .replace("ț", "ts").replace("Ț", "Ts")
            .replace("ţ", "ts").replace("Ţ", "Ts")
            .replace("ă", "a").replace("Ă", "A")
            .replace("â", "i").replace("Â", "I")
            .replace("î", "i").replace("Î", "I")
    }

    fun openInstallTtsData(activityContext: Context) {
        try {
            val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(installIntent)
        } catch (_: Exception) {
            openTtsSettings(activityContext)
        }
    }

    fun openTtsSettings(activityContext: Context) {
        try {
            val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallback = Intent(android.provider.Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activityContext.startActivity(fallback)
            } catch (_: Exception) {
            }
        }
    }

    fun stop() {
        try {
            tts?.stop()
            _isSpeaking.value = false
        } catch (e: Exception) {
            Log.e("TtsManager", "Error stopping TTS", e)
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e("TtsManager", "Error shutting down TTS", e)
        } finally {
            tts = null
            isReady = false
            _isSpeaking.value = false
        }
    }

    companion object {
        private const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"
    }
}
