package com.aistudio.romaniandaily.data.repository

import android.content.Context
import com.aistudio.romaniandaily.data.local.*
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.util.LanguagePreferences
import com.aistudio.romaniandaily.util.PetPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class RomanianRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val dao = db.progressDao()

    private val _builtInWords = mutableListOf<Word>()
    private val _grammarRules = mutableListOf<GrammarRule>()
    private val _builtInPhrases = mutableListOf<Phrase>()
    private val _grammarQuestions = mutableListOf<GrammarQuestion>()

    private val _wordsState = MutableStateFlow<List<Word>>(emptyList())
    val wordsFlow: StateFlow<List<Word>> = _wordsState.asStateFlow()

    private val _phrasesState = MutableStateFlow<List<Phrase>>(emptyList())
    val phrasesFlow: StateFlow<List<Phrase>> = _phrasesState.asStateFlow()

    val grammarRules: List<GrammarRule> get() = _grammarRules
    val grammarQuestions: List<GrammarQuestion> get() = _grammarQuestions

    private val _learnedWordIds = MutableStateFlow<Set<String>>(emptySet())
    val learnedWordIds: StateFlow<Set<String>> = _learnedWordIds.asStateFlow()

    private val _wrongIds = MutableStateFlow<Set<String>>(emptySet())
    val wrongIds: StateFlow<Set<String>> = _wrongIds.asStateFlow()

    private val _currentDay = MutableStateFlow(1)
    val currentDay: StateFlow<Int> = _currentDay.asStateFlow()

    private val _currentStep = MutableStateFlow(1)
    val currentStep: StateFlow<Int> = _currentStep.asStateFlow()

    private val _lastScreen = MutableStateFlow("home")
    val lastScreen: StateFlow<String> = _lastScreen.asStateFlow()

    private val _customWords = MutableStateFlow<List<CustomWordEntity>>(emptyList())
    val customWords: StateFlow<List<CustomWordEntity>> = _customWords.asStateFlow()

    private val _streak = MutableStateFlow(0)
    val streak: StateFlow<Int> = _streak.asStateFlow()

    private val _attempts = MutableStateFlow(0)
    val attempts: StateFlow<Int> = _attempts.asStateFlow()

    private val _correct = MutableStateFlow(0)
    val correct: StateFlow<Int> = _correct.asStateFlow()

    private val _exampleMarks = MutableStateFlow<Map<String, String>>(emptyMap())
    val exampleMarks: StateFlow<Map<String, String>> = _exampleMarks.asStateFlow()

    private val _srsMap = MutableStateFlow<Map<String, SrsEntry>>(emptyMap())
    val srsMap: StateFlow<Map<String, SrsEntry>> = _srsMap.asStateFlow()

    private val _hardStreak = MutableStateFlow<Map<String, Int>>(emptyMap())

    private val _studyDays = MutableStateFlow<Set<String>>(emptySet())
    val studyDays: StateFlow<Set<String>> = _studyDays.asStateFlow()

    private val _currentLanguage = MutableStateFlow<AppLanguage>(LanguagePreferences.getLanguage(context))
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _romanianWords = mutableListOf<Word>()
    private val _romanianRules = mutableListOf<GrammarRule>()
    private val _romanianPhrases = mutableListOf<Phrase>()
    private val _romanianQuestions = mutableListOf<GrammarQuestion>()

    private var lastStudyDate: String? = null

    private val srsBoxes = intArrayOf(1, 3, 7, 14, 30, 60)
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    // Romanian Naturally StateFlows
    private val _naturalLessons = MutableStateFlow<List<NaturalLesson>>(emptyList())
    val naturalLessonsFlow: StateFlow<List<NaturalLesson>> = _naturalLessons.asStateFlow()

    private val _naturalStories = MutableStateFlow<List<NaturalStory>>(emptyList())
    val naturalStoriesFlow: StateFlow<List<NaturalStory>> = _naturalStories.asStateFlow()

    private val _phraseChains = MutableStateFlow<List<PhraseChain>>(emptyList())
    val phraseChainsFlow: StateFlow<List<PhraseChain>> = _phraseChains.asStateFlow()

    private val _activePackMeta = MutableStateFlow<PackValidationStats?>(null)
    val activePackMetaFlow: StateFlow<PackValidationStats?> = _activePackMeta.asStateFlow()

    private val _importedPacks = MutableStateFlow<List<ImportedContentPackEntity>>(emptyList())
    val importedPacksFlow: StateFlow<List<ImportedContentPackEntity>> = _importedPacks.asStateFlow()

    private val _skillMetrics = MutableStateFlow<List<SkillMetricSummary>>(
        SkillType.entries.map { SkillMetricSummary(it, 0, 0) }
    )
    val skillMetricsFlow: StateFlow<List<SkillMetricSummary>> = _skillMetrics.asStateFlow()

    private val _itemStates = MutableStateFlow<List<NaturalItemStateEntity>>(emptyList())
    val itemStatesFlow: StateFlow<List<NaturalItemStateEntity>> = _itemStates.asStateFlow()

    private val _lessonProgress = MutableStateFlow<Map<String, NaturalLessonProgressEntity>>(emptyMap())
    val lessonProgressFlow: StateFlow<Map<String, NaturalLessonProgressEntity>> = _lessonProgress.asStateFlow()

    private val _naturalStudyItems = MutableStateFlow<List<NaturalStudyItem>>(emptyList())
    val naturalStudyItemsFlow: StateFlow<List<NaturalStudyItem>> = _naturalStudyItems.asStateFlow()

    private val naturalPrefs by lazy {
        context.getSharedPreferences("romanian_naturally_prefs", Context.MODE_PRIVATE)
    }
    private val _detectedNaturalLevel = MutableStateFlow<CefrLevel?>(
        naturalPrefs.getString("detected_level", null)?.let { CefrLevel.fromCode(it) }
    )
    val detectedNaturalLevelFlow: StateFlow<CefrLevel?> = _detectedNaturalLevel.asStateFlow()

    private val _adaptiveRecommendation = MutableStateFlow(
        AdaptiveRecommendation(
            targetRoute = "natural_hub",
            targetLessonId = "A0_001",
            title = "Начать урок A0_001: Casa mea",
            reasonRu = "Сначала слушание и понимание в контексте, затем действие и короткая история.",
            focusSkill = SkillType.LISTENING,
            badgeText = "Natural Approach"
        )
    )
    val adaptiveRecommendation: StateFlow<AdaptiveRecommendation> = _adaptiveRecommendation.asStateFlow()

    // Tamagotchi Pet Companion State
    // Загружается сразу, а не в initialize(): onResume() срабатывает раньше и сохранил бы пустого питомца поверх настоящего
    private val _petState = MutableStateFlow(PetPreferences.load(context))
    val petState: StateFlow<PetState> = _petState.asStateFlow()

    private val _petBonusEvent = MutableStateFlow<PetBonusEvent?>(null)
    val petBonusEvent: StateFlow<PetBonusEvent?> = _petBonusEvent.asStateFlow()

    suspend fun initialize() = withContext(Dispatchers.IO) {
        val lang = LanguagePreferences.getLanguage(context)
        _currentLanguage.value = lang
        loadLanguageData(lang)
        loadProgressFromDb()
        refreshCombinedWords()
        refreshCombinedPhrases()
        loadNaturalCourseAndMetrics()
    }

    suspend fun setLanguage(newLanguage: AppLanguage) = withContext(Dispatchers.IO) {
        if (_currentLanguage.value == newLanguage) return@withContext
        persistProgress()
        _currentLanguage.value = newLanguage
        LanguagePreferences.setLanguage(context, newLanguage)
        loadLanguageData(newLanguage)
        loadProgressFromDb()
        refreshCombinedWords()
        refreshCombinedPhrases()
    }

    fun getDialogs(): List<DialogScenario> {
        return when (_currentLanguage.value) {
            AppLanguage.ROMANIAN -> CitizenshipData.dialogs
            AppLanguage.ENGLISH -> EnglishData.dialogs
            AppLanguage.GERMAN -> GermanData.dialogs
        }
    }

    private fun loadLanguageData(lang: AppLanguage) {
        _builtInWords.clear()
        _grammarRules.clear()
        _builtInPhrases.clear()
        _grammarQuestions.clear()

        when (lang) {
            AppLanguage.ROMANIAN -> {
                ensureRomanianAssetsLoaded()
                _builtInWords.addAll(_romanianWords)
                _grammarRules.addAll(_romanianRules)
                _builtInPhrases.addAll(_romanianPhrases)
                _grammarQuestions.addAll(_romanianQuestions)
            }
            AppLanguage.ENGLISH -> {
                _builtInWords.addAll(EnglishData.words)
                _grammarRules.addAll(EnglishData.grammarRules)
                _builtInPhrases.addAll(EnglishData.phrases)
                _grammarQuestions.addAll(EnglishData.grammarQuestions)
            }
            AppLanguage.GERMAN -> {
                _builtInWords.addAll(GermanData.words)
                _grammarRules.addAll(GermanData.grammarRules)
                _builtInPhrases.addAll(GermanData.phrases)
                _grammarQuestions.addAll(GermanData.grammarQuestions)
            }
        }
    }

    private fun ensureRomanianAssetsLoaded() {
        if (_romanianWords.isNotEmpty()) return

        // 1. Words parts 1 to 5
        for (i in 1..5) {
            try {
                val filename = "words-part$i.json"
                val jsonStr = context.assets.open(filename).bufferedReader().use { it.readText() }
                val arr = JSONArray(jsonStr)
                for (j in 0 until arr.length()) {
                    val obj = arr.getJSONObject(j)
                    val id = obj.optString("id", "$i-$j")
                    val word = obj.optString("word", "").trim()
                    val translation = obj.optString("translation", "").trim()
                    val transcription = obj.optString("transcription", "").trim()
                    val day = obj.optInt("day", 1)

                    val examples = mutableListOf<Example>()
                    val exArr = obj.optJSONArray("examples")
                    if (exArr != null) {
                        for (k in 0 until exArr.length()) {
                            val exObj = exArr.getJSONObject(k)
                            examples.add(
                                Example(
                                    ro = exObj.optString("ro", "").trim(),
                                    ru = exObj.optString("ru", "").trim(),
                                    transcription = exObj.optString("transcription", "").trim()
                                )
                            )
                        }
                    }
                    _romanianWords.add(
                        Word(
                            id = id,
                            word = word,
                            translation = translation,
                            transcription = transcription,
                            day = day,
                            examples = examples,
                            forms = RomanianWordForms.getForms(word)
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // 2. Grammar rules
        try {
            val gStr = context.assets.open("grammar.json").bufferedReader().use { it.readText() }
            val gObj = JSONObject(gStr)
            val keys = gObj.keys()
            val list = mutableListOf<GrammarRule>()
            while (keys.hasNext()) {
                val key = keys.next()
                val dayNum = key.toIntOrNull() ?: 1
                val arr = gObj.getJSONArray(key)
                val title = if (arr.length() > 0) arr.getString(0) else "Правила дня $dayNum"
                val notes = mutableListOf<String>()
                for (n in 1 until arr.length()) {
                    notes.add(arr.getString(n))
                }
                list.add(GrammarRule(day = dayNum, title = title, notes = notes))
            }
            list.sortBy { it.day }
            _romanianRules.clear()
            _romanianRules.addAll(list)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. Phrases
        try {
            val pStr = context.assets.open("phrases.json").bufferedReader().use { it.readText() }
            val pArr = JSONArray(pStr)
            val list = mutableListOf<Phrase>()
            for (i in 0 until pArr.length()) {
                val obj = pArr.getJSONObject(i)
                list.add(
                    Phrase(
                        id = obj.optString("id", "p-$i"),
                        place = obj.optString("place", "home"),
                        ro = obj.optString("ro", ""),
                        ru = obj.optString("ru", "")
                    )
                )
            }
            _romanianPhrases.clear()
            _romanianPhrases.addAll(list)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 4. Quiz
        try {
            val qStr = context.assets.open("quiz.json").bufferedReader().use { it.readText() }
            val qArr = JSONArray(qStr)
            val list = mutableListOf<GrammarQuestion>()
            for (i in 0 until qArr.length()) {
                val obj = qArr.getJSONObject(i)
                val opts = mutableListOf<String>()
                val optsArr = obj.getJSONArray("opts")
                for (o in 0 until optsArr.length()) {
                    opts.add(optsArr.getString(o))
                }
                list.add(
                    GrammarQuestion(
                        id = obj.optString("id", "q-$i"),
                        tag = obj.optString("tag", "grammar"),
                        q = obj.optString("q", ""),
                        opts = opts,
                        a = obj.optInt("a", 0),
                        why = obj.optString("why", "")
                    )
                )
            }
            _romanianQuestions.clear()
            _romanianQuestions.addAll(list)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun loadProgressFromDb() {
        val langId = _currentLanguage.value.dbId
        val p = dao.getProgress(langId) ?: ProgressEntity(id = langId)
        _currentDay.value = p.currentDay.coerceAtLeast(1)
        _currentStep.value = p.currentStep.coerceIn(1, TOTAL_DAILY_STEPS)
        _lastScreen.value = if (p.lastScreen.isNotBlank()) p.lastScreen else "home"
        _streak.value = p.streak
        lastStudyDate = p.lastStudyDate
        _attempts.value = p.attempts
        _correct.value = p.correct

        // learned
        val learnedSet = mutableSetOf<String>()
        try {
            val lArr = JSONArray(p.learnedIdsJson)
            for (i in 0 until lArr.length()) learnedSet.add(lArr.getString(i))
        } catch (_: Exception) {}
        _learnedWordIds.value = learnedSet

        // wrong
        val wrongSet = mutableSetOf<String>()
        try {
            val wArr = JSONArray(p.wrongIdsJson)
            for (i in 0 until wArr.length()) wrongSet.add(wArr.getString(i))
        } catch (_: Exception) {}
        _wrongIds.value = wrongSet

        // example marks
        val exMap = mutableMapOf<String, String>()
        try {
            val exObj = JSONObject(p.exampleMarksJson)
            val keys = exObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                exMap[k] = exObj.getString(k)
            }
        } catch (_: Exception) {}
        _exampleMarks.value = exMap

        // srs
        val sMap = mutableMapOf<String, SrsEntry>()
        try {
            val sObj = JSONObject(p.srsMapJson)
            val keys = sObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val entryObj = sObj.getJSONObject(k)
                sMap[k] = SrsEntry(
                    box = entryObj.optInt("box", 0),
                    dueDate = entryObj.optString("dueDate", "")
                )
            }
        } catch (_: Exception) {}
        _srsMap.value = sMap

        // hard streak
        val hMap = mutableMapOf<String, Int>()
        try {
            val hObj = JSONObject(p.hardStreakJson)
            val keys = hObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                hMap[k] = hObj.getInt(k)
            }
        } catch (_: Exception) {}
        _hardStreak.value = hMap

        // study days
        val days = dao.getAllStudyDays().toSet()
        _studyDays.value = days
    }

    private suspend fun persistProgress() = withContext(Dispatchers.IO) {
        val lArr = JSONArray()
        _learnedWordIds.value.forEach { lArr.put(it) }

        val wArr = JSONArray()
        _wrongIds.value.forEach { wArr.put(it) }

        val exObj = JSONObject()
        _exampleMarks.value.forEach { (k, v) -> exObj.put(k, v) }

        val sObj = JSONObject()
        _srsMap.value.forEach { (k, v) ->
            val entryObj = JSONObject()
            entryObj.put("box", v.box)
            entryObj.put("dueDate", v.dueDate)
            sObj.put(k, entryObj)
        }

        val hObj = JSONObject()
        _hardStreak.value.forEach { (k, v) -> hObj.put(k, v) }

        dao.saveProgress(
            ProgressEntity(
                id = _currentLanguage.value.dbId,
                currentDay = _currentDay.value,
                currentStep = _currentStep.value,
                lastScreen = _lastScreen.value,
                streak = _streak.value,
                lastStudyDate = lastStudyDate,
                attempts = _attempts.value,
                correct = _correct.value,
                learnedIdsJson = lArr.toString(),
                wrongIdsJson = wArr.toString(),
                exampleMarksJson = exObj.toString(),
                srsMapJson = sObj.toString(),
                hardStreakJson = hObj.toString()
            )
        )
    }

    suspend fun refreshCombinedWords() = withContext(Dispatchers.IO) {
        val custom = dao.getCustomWords()
        _customWords.value = custom
        if (custom.isEmpty()) {
            _wordsState.value = _builtInWords
        } else {
            val isRomanian = _currentLanguage.value == AppLanguage.ROMANIAN
            val customMapped = custom.map {
                Word(
                    id = it.id,
                    word = it.word,
                    translation = it.translation,
                    transcription = it.transcription,
                    day = it.day,
                    examples = emptyList(),
                    forms = if (isRomanian) RomanianWordForms.getForms(it.word) else null
                )
            }
            _wordsState.value = _builtInWords + customMapped
        }
    }

    suspend fun refreshCombinedPhrases() = withContext(Dispatchers.IO) {
        // Collect custom phrases if any
        _phrasesState.value = _builtInPhrases
    }

    fun todayISO(): String {
        return isoFormat.format(Date())
    }

    private fun addDaysISO(baseIso: String, days: Int): String {
        return try {
            val cal = Calendar.getInstance()
            cal.time = isoFormat.parse(baseIso) ?: Date()
            cal.add(Calendar.DAY_OF_YEAR, days)
            isoFormat.format(cal.time)
        } catch (_: Exception) {
            todayISO()
        }
    }

    fun dueSrsWords(): List<Word> {
        val today = todayISO()
        val srs = _srsMap.value
        return _wordsState.value.filter { w ->
            val entry = srs[w.id]
            entry != null && entry.dueDate.isNotEmpty() && entry.dueDate <= today
        }
    }

    suspend fun markResult(wordId: String, isOk: Boolean) {
        _attempts.value += 1
        if (isOk) _correct.value += 1

        val currentLearned = _learnedWordIds.value.toMutableSet()
        val currentWrong = _wrongIds.value.toMutableSet()
        val currentHard = _hardStreak.value.toMutableMap()
        val currentSrs = _srsMap.value.toMutableMap()

        if (isOk) {
            currentLearned.add(wordId)
            val count = (currentHard[wordId] ?: 0) + 1
            currentHard[wordId] = count
            if (count >= 3) {
                currentWrong.remove(wordId)
                currentHard.remove(wordId)
            }
        } else {
            currentWrong.add(wordId)
            currentHard[wordId] = 0
        }

        // Apply SRS Leitner box calculation
        val entry = currentSrs[wordId] ?: SrsEntry(box = 0, dueDate = todayISO())
        val newBox = if (isOk) {
            (entry.box + 1).coerceAtMost(srsBoxes.size)
        } else {
            (entry.box - 1).coerceAtLeast(0)
        }
        val intervalDays = if (newBox == 0) 0 else srsBoxes[newBox - 1]
        val newDueDate = addDaysISO(todayISO(), intervalDays)
        currentSrs[wordId] = SrsEntry(box = newBox, dueDate = newDueDate)

        _learnedWordIds.value = currentLearned
        _wrongIds.value = currentWrong
        _hardStreak.value = currentHard
        _srsMap.value = currentSrs

        recordTodayStudy()
        persistProgress()
        grantPetBonusInternal(
            xp = if (isOk) 6 else 2,
            coins = if (isOk) 3 else 1,
            happinessBoost = if (isOk) 2 else 0,
            reasonRu = if (isOk) "Верный ответ" else "Старание в задании",
            showBanner = false,
            countAsTask = true
        )
    }

    suspend fun toggleLearned(wordId: String) {
        val set = _learnedWordIds.value.toMutableSet()
        if (set.contains(wordId)) {
            set.remove(wordId)
        } else {
            set.add(wordId)
        }
        _learnedWordIds.value = set
        persistProgress()
    }

    suspend fun markExample(wordId: String, ro: String, know: Boolean) {
        val key = "$wordId::$ro"
        val map = _exampleMarks.value.toMutableMap()
        map[key] = if (know) "know" else "unknow"
        _exampleMarks.value = map
        persistProgress()
        grantPetBonusInternal(
            xp = if (know) 4 else 2,
            coins = if (know) 2 else 1,
            happinessBoost = if (know) 1 else 0,
            reasonRu = "Разбор примера",
            showBanner = false,
            countAsTask = true
        )
    }

    fun exampleStatus(wordId: String, ro: String): String? {
        return _exampleMarks.value["$wordId::$ro"]
    }

    suspend fun recordTodayStudy() {
        val today = todayISO()
        if (lastStudyDate != today) {
            val calToday = Calendar.getInstance()
            val isConsecutive = lastStudyDate?.let { last ->
                val calLast = Calendar.getInstance()
                isoFormat.parse(last)?.let { calLast.time = it }
                calLast.add(Calendar.DAY_OF_YEAR, 1)
                isoFormat.format(calLast.time) == today
            } ?: false

            if (isConsecutive) {
                _streak.value += 1
            } else if (lastStudyDate == null) {
                _streak.value = 1
            } else {
                _streak.value = 1
            }
            lastStudyDate = today
        }
        val set = _studyDays.value.toMutableSet()
        if (!set.contains(today)) {
            set.add(today)
            _studyDays.value = set
            withContext(Dispatchers.IO) {
                dao.insertStudyDay(StudyDayEntity(today))
            }
        }
        persistProgress()
    }

    suspend fun setDay(day: Int, resetStep: Boolean = false) {
        if (_currentDay.value != day || resetStep) {
            _currentDay.value = day
            _currentStep.value = 1
        }
        persistProgress()
    }

    suspend fun setStep(step: Int) {
        _currentStep.value = step.coerceIn(1, TOTAL_DAILY_STEPS)
        persistProgress()
    }

    private val dailyFlowPrefs by lazy {
        context.getSharedPreferences("daily_flow_prefs", Context.MODE_PRIVATE)
    }

    /** Этапы дня [day], пропущенные кнопкой «Пропустить». */
    fun skippedSteps(day: Int): Set<Int> {
        if (dailyFlowPrefs.getInt("day", -1) != day) return emptySet()
        return dailyFlowPrefs.getString("skipped", "").orEmpty()
            .split(',')
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
    }

    fun saveSkippedSteps(day: Int, steps: Set<Int>) {
        dailyFlowPrefs.edit()
            .putInt("day", day)
            .putString("skipped", steps.sorted().joinToString(","))
            .apply()
    }

    suspend fun setScreen(screen: String) {
        _lastScreen.value = screen
        persistProgress()
    }

    suspend fun advanceDay() {
        _currentDay.value += 1
        _currentStep.value = 1
        recordTodayStudy()
        persistProgress()
        grantPetBonusInternal(
            xp = 75,
            coins = 40,
            hungerBoost = 15,
            happinessBoost = 20,
            reasonRu = "День курса завершён!",
            showBanner = true,
            countAsDay = true
        )
    }

    suspend fun addSingleCustomWord(word: String, translation: String, transcription: String): Boolean = withContext(Dispatchers.IO) {
        val cleanWord = word.trim()
        val cleanTranslation = translation.trim()
        if (cleanWord.isEmpty() || cleanTranslation.isEmpty()) return@withContext false

        val assignedDay = _currentDay.value
        val newEntity = CustomWordEntity(
            id = "custom-${System.currentTimeMillis()}-${(100..999).random()}",
            word = cleanWord,
            translation = cleanTranslation,
            transcription = transcription.trim(),
            day = assignedDay
        )
        dao.insertCustomWord(newEntity)
        refreshCombinedWords()
        persistProgress()
        true
    }

    suspend fun deleteCustomWord(id: String) = withContext(Dispatchers.IO) {
        dao.deleteCustomWord(id)
        refreshCombinedWords()
        persistProgress()
    }

    suspend fun importCustomWords(text: String, replace: Boolean): Int = withContext(Dispatchers.IO) {
        val lines = text.lines()
        val newWords = mutableListOf<CustomWordEntity>()
        var dayCursor = if (replace) 1 else ((_wordsState.value.maxOfOrNull { it.day } ?: 1) + 1)
        var countInDay = 0

        val delimiters = listOf(" — ", " – ", " - ", "—", "–", "-", "\t", ";", ":", "=")

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) continue

            var wordRo = ""
            var rest = ""

            // Find matching delimiter
            for (delim in delimiters) {
                val idx = trimmed.indexOf(delim)
                if (idx > 0) {
                    wordRo = trimmed.substring(0, idx).trim()
                    rest = trimmed.substring(idx + delim.length).trim()
                    break
                }
            }

            // Fallback to comma if only 1 comma on line
            if (wordRo.isEmpty() && trimmed.count { it == ',' } == 1) {
                val parts = trimmed.split(',')
                if (parts.size == 2) {
                    wordRo = parts[0].trim()
                    rest = parts[1].trim()
                }
            }

            if (wordRo.isNotEmpty() && rest.isNotEmpty()) {
                var transcription = ""
                val trMatch = Regex("\\[(.*?)\\]|\\((.*?)\\)").find(rest)
                if (trMatch != null) {
                    transcription = trMatch.groupValues[1].ifEmpty { trMatch.groupValues[2] }
                    rest = rest.replace(trMatch.value, "").trim()
                }

                // Remove surrounding quotes if CSV
                wordRo = wordRo.removeSurrounding("\"").removeSurrounding("'").trim()
                rest = rest.removeSurrounding("\"").removeSurrounding("'").trim()

                if (wordRo.isNotEmpty() && rest.isNotEmpty()) {
                    newWords.add(
                        CustomWordEntity(
                            id = "custom-${System.currentTimeMillis()}-${newWords.size}-${(10..99).random()}",
                            word = wordRo,
                            translation = rest,
                            transcription = transcription,
                            day = dayCursor
                        )
                    )
                    countInDay++
                    if (countInDay >= 10) {
                        dayCursor++
                        countInDay = 0
                    }
                }
            }
        }

        if (newWords.isNotEmpty()) {
            if (replace) {
                dao.clearCustomWords()
                _currentDay.value = 1
                _currentStep.value = 1
                _learnedWordIds.value = emptySet()
                _wrongIds.value = emptySet()
            }
            dao.insertCustomWords(newWords)
            refreshCombinedWords()
            persistProgress()
        }
        newWords.size
    }

    suspend fun resetToDefaultCourse() = withContext(Dispatchers.IO) {
        dao.clearCustomWords()
        dao.clearSkillMetrics()
        dao.clearItemStates()
        dao.clearLessonProgress()
        _currentDay.value = 1
        _currentStep.value = 1
        _learnedWordIds.value = emptySet()
        _wrongIds.value = emptySet()
        _exampleMarks.value = emptyMap()
        _srsMap.value = emptyMap()
        _hardStreak.value = emptyMap()
        PetPreferences.reset(context)
        _petState.value = PetState()
        _petBonusEvent.value = null
        refreshCombinedWords()
        persistProgress()
        refreshNaturalMetricsFromDb()
    }

    // =========================================================================
    // ROMANIAN NATURALLY ENGINE: OFFLINE JSON PACKS, 5 SKILLS, 6 STATES, ADAPTIVE
    // =========================================================================

    private suspend fun loadNaturalCourseAndMetrics() = withContext(Dispatchers.IO) {
        val basePack = loadBuiltInNaturalPack()
        val imported = dao.getImportedPacks()
        _importedPacks.value = imported

        val lessonsMap = linkedMapOf<String, NaturalLesson>()
        val storiesMap = linkedMapOf<String, NaturalStory>()
        val chainsMap = linkedMapOf<String, PhraseChain>()

        basePack?.let { pack ->
            pack.lessons.forEach { lessonsMap[it.lessonId] = it }
            pack.stories.forEach { storiesMap[it.storyId] = it }
            pack.phraseChains.forEach { chainsMap[it.chainId] = it }
        }

        // Merge imported packs idempotently without duplicating IDs or clearing progress
        imported.reversed().forEach { entity ->
            val res = NaturalCourseParser.parseAndValidate(entity.jsonContent)
            if (res is PackValidationResult.Valid) {
                res.pack.lessons.forEach { lessonsMap[it.lessonId] = it }
                res.pack.stories.forEach { storiesMap[it.storyId] = it }
                res.pack.phraseChains.forEach { chainsMap[it.chainId] = it }
            }
        }

        val finalLessons = lessonsMap.values.toList()
        val finalStories = storiesMap.values.toList()
        val finalChains = chainsMap.values.toList()

        _naturalLessons.value = finalLessons
        _naturalStories.value = finalStories
        _phraseChains.value = finalChains
        _naturalStudyItems.value = buildStudyItemsCatalog(finalLessons, finalStories, finalChains)
        _activePackMeta.value = PackValidationStats(
            packId = basePack?.packId ?: "romanian_naturally_core_v1",
            version = basePack?.version ?: 1,
            title = basePack?.title ?: "Romanian Naturally Core",
            lessonsCount = finalLessons.size,
            stepsCount = finalLessons.sumOf { it.steps.size },
            storiesCount = finalStories.size,
            chainsCount = finalChains.size
        )

        refreshNaturalMetricsFromDb()
    }

    private fun buildStudyItemsCatalog(
        lessons: List<NaturalLesson>,
        stories: List<NaturalStory>,
        chains: List<PhraseChain>
    ): List<NaturalStudyItem> {
        val map = linkedMapOf<String, NaturalStudyItem>()
        lessons.forEach { lesson ->
            lesson.steps.forEach { step ->
                if (step.romanianText.isNotBlank()) {
                    map[step.stepId] = NaturalStudyItem(
                        itemId = step.stepId,
                        romanian = step.romanianText,
                        translationRu = step.translationRu,
                        noteRu = step.grammarNoteRu.ifEmpty { step.instructionRu },
                        level = lesson.level,
                        topicTag = lesson.topicId,
                        sourceType = "lesson",
                        emoji = step.sceneEmoji.ifEmpty { "🎧" }
                    )
                }
            }
        }
        chains.forEach { chain ->
            chain.steps.forEach { step ->
                val id = "${chain.chainId}_${step.levelNumber}"
                map[id] = NaturalStudyItem(
                    itemId = id,
                    romanian = step.romanian,
                    translationRu = step.translationRu,
                    noteRu = step.grammarPattern,
                    level = CefrLevel.A1,
                    topicTag = chain.chainId,
                    sourceType = "chain",
                    emoji = chain.emoji
                )
            }
        }
        stories.forEach { story ->
            story.questions.forEachIndexed { idx, q ->
                val matchedLine = story.lines.getOrNull(idx % story.lines.size.coerceAtLeast(1))
                if (matchedLine != null) {
                    map[q.id] = NaturalStudyItem(
                        itemId = q.id,
                        romanian = matchedLine.ro,
                        translationRu = matchedLine.ru,
                        noteRu = q.explanationRu,
                        level = story.level,
                        topicTag = story.storyId,
                        sourceType = "story",
                        emoji = story.coverEmoji
                    )
                }
            }
        }
        NaturalRoleplayData.scenarios.forEach { sc ->
            sc.turns.forEach { turn ->
                map[turn.turnId] = NaturalStudyItem(
                    itemId = turn.turnId,
                    romanian = turn.targetReplyRo,
                    translationRu = turn.targetReplyRu,
                    noteRu = turn.culturalTipRu,
                    level = sc.level,
                    topicTag = sc.scenarioId,
                    sourceType = "roleplay",
                    emoji = sc.emoji
                )
            }
        }
        return map.values.toList()
    }

    suspend fun saveDetectedNaturalLevel(level: CefrLevel) = withContext(Dispatchers.IO) {
        naturalPrefs.edit().putString("detected_level", level.code).apply()
        _detectedNaturalLevel.value = level
        refreshNaturalMetricsFromDb()
    }

    private fun loadBuiltInNaturalPack(): NaturalCoursePack? {
        return try {
            val jsonStr = context.assets.open("natural_course.json").bufferedReader().use { it.readText() }
            when (val res = NaturalCourseParser.parseAndValidate(jsonStr)) {
                is PackValidationResult.Valid -> res.pack
                is PackValidationResult.Invalid -> null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private suspend fun refreshNaturalMetricsFromDb() {
        val rawSkills = dao.getSkillMetrics().associateBy { it.skillKey }
        _skillMetrics.value = SkillType.entries.map { skill ->
            val entity = rawSkills[skill.key]
            SkillMetricSummary(
                skill = skill,
                attempts = entity?.attempts ?: 0,
                correct = entity?.correct ?: 0
            )
        }
        _itemStates.value = dao.getAllItemStates()
        _lessonProgress.value = dao.getAllLessonProgress().associateBy { it.lessonId }
        _adaptiveRecommendation.value = computeAdaptiveRecommendation()
    }

    suspend fun recordSkillAttempt(
        skill: SkillType,
        itemId: String,
        isCorrect: Boolean,
        contextTag: String = "practice"
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existingSkill = dao.getSkillMetric(skill.key) ?: SkillMetricsEntity(skillKey = skill.key)
        dao.upsertSkillMetric(
            existingSkill.copy(
                attempts = existingSkill.attempts + 1,
                correct = existingSkill.correct + if (isCorrect) 1 else 0,
                lastUpdatedAt = now
            )
        )

        if (itemId.isNotBlank()) {
            val existingItem = dao.getItemState(itemId) ?: NaturalItemStateEntity(itemId = itemId)
            val tags = mutableSetOf<String>()
            try {
                val arr = JSONArray(existingItem.contextTagsJson)
                for (i in 0 until arr.length()) tags.add(arr.getString(i))
            } catch (_: Exception) {}
            if (contextTag.isNotBlank()) tags.add(contextTag)

            val tagsArr = JSONArray()
            tags.forEach { tagsArr.put(it) }
            val distinctContexts = tags.size

            val newCorrect = existingItem.correctCount + if (isCorrect) 1 else 0
            val newWrong = existingItem.wrongCount + if (isCorrect) 0 else 1
            val currentState = LearningItemState.fromKey(existingItem.state)

            val (nextState, nextIntervalMinutes) = if (!isCorrect) {
                LearningItemState.LEARNING to 5
            } else {
                when (currentState) {
                    LearningItemState.NEW -> LearningItemState.INTRODUCED to (24 * 60)
                    LearningItemState.INTRODUCED -> LearningItemState.LEARNING to (24 * 60)
                    LearningItemState.LEARNING -> {
                        if (newCorrect >= 2) LearningItemState.REVIEW to (2 * 24 * 60)
                        else LearningItemState.LEARNING to (24 * 60)
                    }
                    LearningItemState.REVIEW -> {
                        if (newCorrect >= 3) LearningItemState.STABLE to (4 * 24 * 60)
                        else LearningItemState.REVIEW to (2 * 24 * 60)
                    }
                    LearningItemState.STABLE -> {
                        // Never promote to MASTERED from a single test: requires >= 2 distinct contexts & >= 4 confirmations
                        if (distinctContexts >= 2 && newCorrect >= 4) LearningItemState.MASTERED to (14 * 24 * 60)
                        else LearningItemState.STABLE to (7 * 24 * 60)
                    }
                    LearningItemState.MASTERED -> LearningItemState.MASTERED to (30 * 24 * 60)
                }
            }

            dao.upsertItemState(
                existingItem.copy(
                    state = nextState.key,
                    contextsSeen = distinctContexts,
                    contextTagsJson = tagsArr.toString(),
                    correctCount = newCorrect,
                    wrongCount = newWrong,
                    intervalMinutes = nextIntervalMinutes,
                    nextDueAt = now + nextIntervalMinutes * 60_000L,
                    lastReviewedAt = now
                )
            )
        }

        recordTodayStudy()
        refreshNaturalMetricsFromDb()
        val pairedWithMarkResult = contextTag in setOf("daily_lesson", "daily_write", "daily_listening")
        if (!pairedWithMarkResult) {
            grantPetBonusInternal(
                xp = if (isCorrect) 6 else 2,
                coins = if (isCorrect) 3 else 1,
                happinessBoost = if (isCorrect) 2 else 0,
                reasonRu = "Практика навыка",
                showBanner = false,
                countAsTask = true
            )
        }
    }

    suspend fun saveNaturalLessonProgress(
        lessonId: String,
        completedSteps: Int,
        totalSteps: Int,
        isCompleted: Boolean,
        scorePct: Int
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getLessonProgress(lessonId)
        val mergedCompleted = (existing?.isCompleted == true) || isCompleted
        val mergedSteps = maxOf(existing?.completedSteps ?: 0, completedSteps)
        dao.upsertLessonProgress(
            NaturalLessonProgressEntity(
                lessonId = lessonId,
                completedSteps = mergedCompleted.let { if (it) totalSteps else mergedSteps },
                totalSteps = totalSteps,
                isCompleted = mergedCompleted,
                lastScorePct = scorePct,
                completedAt = System.currentTimeMillis()
            )
        )
        recordTodayStudy()
        refreshNaturalMetricsFromDb()
        if (isCompleted) {
            val firstCompletion = existing?.isCompleted != true
            grantPetBonusInternal(
                xp = if (firstCompletion) 55 else 20,
                coins = if (firstCompletion) 30 else 10,
                hungerBoost = if (firstCompletion) 10 else 0,
                happinessBoost = if (firstCompletion) 15 else 6,
                reasonRu = if (firstCompletion) "Уровень $lessonId пройден!" else "Повторение урока $lessonId",
                showBanner = true,
                countAsLevel = firstCompletion
            )
        }
    }

    suspend fun importNaturalContentPack(jsonStr: String): PackValidationResult = withContext(Dispatchers.IO) {
        val validation = NaturalCourseParser.parseAndValidate(jsonStr)
        if (validation is PackValidationResult.Valid) {
            dao.insertImportedPack(
                ImportedContentPackEntity(
                    packId = validation.stats.packId,
                    version = validation.stats.version,
                    title = validation.stats.title,
                    jsonContent = jsonStr.trim(),
                    importedAt = System.currentTimeMillis()
                )
            )
            loadNaturalCourseAndMetrics()
        }
        validation
    }

    suspend fun deleteImportedContentPack(packId: String) = withContext(Dispatchers.IO) {
        dao.deleteImportedPack(packId)
        loadNaturalCourseAndMetrics()
    }

    fun computeAdaptiveRecommendation(): AdaptiveRecommendation {
        val lessons = _naturalLessons.value
        val progress = _lessonProgress.value
        val skills = _skillMetrics.value
        val items = _itemStates.value
        val now = System.currentTimeMillis()

        val dueItemsCount = items.count { it.nextDueAt in 1..now && it.state != LearningItemState.MASTERED.key }
        val nextLesson = lessons.firstOrNull { progress[it.lessonId]?.isCompleted != true } ?: lessons.firstOrNull()

        val sufficientSkills = skills.filter { it.isSufficientData }
        val weakestSkill = sufficientSkills.minByOrNull { it.accuracyPercent ?: 100 }

        if (weakestSkill != null && (weakestSkill.accuracyPercent ?: 100) < 70) {
            return when (weakestSkill.skill) {
                SkillType.LISTENING -> AdaptiveRecommendation(
                    targetRoute = "natural_lesson",
                    targetLessonId = nextLesson?.lessonId,
                    title = "Сфокусируйтесь на аудировании (${weakestSkill.accuracyPercent}%)",
                    reasonRu = "Сейчас аудирование ограничивает понимание. Включайте медленный темп без штрафа и повторяйте сцены.",
                    focusSkill = SkillType.LISTENING,
                    badgeText = "Listening Focus"
                )
                SkillType.COMPREHENSION -> AdaptiveRecommendation(
                    targetRoute = "stories",
                    targetLessonId = null,
                    title = "Короткая история на понимание (${weakestSkill.accuracyPercent}%)",
                    reasonRu = "Отдельные слова знакомы, но фразы в связной речи требуют практики. Послушайте мини-историю и проверьте смысл.",
                    focusSkill = SkillType.COMPREHENSION,
                    badgeText = "Comprehensible Input"
                )
                SkillType.SPEAKING -> AdaptiveRecommendation(
                    targetRoute = "phrase_expansion",
                    targetLessonId = null,
                    title = "Пошаговый рост фразы (${weakestSkill.accuracyPercent}%)",
                    reasonRu = "Расширяйте короткие знакомые фразы от 1 слова до целого предложения без перегрузки.",
                    focusSkill = SkillType.SPEAKING,
                    badgeText = "Постепенная речь"
                )
                SkillType.PRONUNCIATION -> AdaptiveRecommendation(
                    targetRoute = "pronunciation",
                    targetLessonId = null,
                    title = "Спокойная практика вслух (${weakestSkill.accuracyPercent}%)",
                    reasonRu = "Прослушайте эталон на обычной и медленной скорости и сравните произнесённые слова.",
                    focusSkill = SkillType.PRONUNCIATION,
                    badgeText = "Произношение"
                )
                SkillType.VOCABULARY -> AdaptiveRecommendation(
                    targetRoute = "natural_lesson",
                    targetLessonId = nextLesson?.lessonId,
                    title = "Закрепить слова в контексте (${weakestSkill.accuracyPercent}%)",
                    reasonRu = "Чтобы не заучивать списки изолированно, пройдите урок с действиями TPR и живыми сценами.",
                    focusSkill = SkillType.VOCABULARY,
                    badgeText = "Контекст"
                )
            }
        }

        if (dueItemsCount >= 3) {
            return AdaptiveRecommendation(
                targetRoute = "natural_review",
                targetLessonId = null,
                title = "Очередь интервального повторения ($dueItemsCount эл.)",
                reasonRu = "Конструкции готовы к проверке в новом контексте. Пройдите перенос смысла, чтобы перевести их в «Освоено».",
                focusSkill = SkillType.COMPREHENSION,
                badgeText = "Интервальное повторение"
            )
        }

        if (nextLesson != null) {
            val doneSteps = progress[nextLesson.lessonId]?.completedSteps ?: 0
            val actionLabel = if (doneSteps > 0) "Продолжить урок" else "Начать урок"
            return AdaptiveRecommendation(
                targetRoute = "natural_lesson",
                targetLessonId = nextLesson.lessonId,
                title = "$actionLabel ${nextLesson.lessonId}: ${nextLesson.title}",
                reasonRu = "Рекомендуемый следующий блок (${nextLesson.level.code}): слушание сцен, команды TPR, рост фраз и мини-история.",
                focusSkill = SkillType.LISTENING,
                badgeText = "Уровень ${nextLesson.level.code}"
            )
        }

        return AdaptiveRecommendation(
            targetRoute = "phrase_expansion",
            targetLessonId = null,
            title = "Расширение фраз и мини-истории",
            reasonRu = "Базовые уроки пройдены! Закрепляйте конструкции в новых контекстах до состояния MASTERED.",
            focusSkill = SkillType.SPEAKING,
            badgeText = "Практика"
        )
    }

    // =========================================================================
    // TAMAGOTCHI PET COMPANION & BONUS SYSTEM
    // =========================================================================

    fun refreshPetElapsedTime() {
        val updated = PetPreferences.applyElapsedTime(_petState.value, System.currentTimeMillis())
        if (updated != _petState.value) {
            _petState.value = updated
            PetPreferences.save(context, updated)
        }
    }

    fun adoptPet(species: PetSpecies, customName: String = species.defaultName) {
        val cur = _petState.value
        val cleanName = customName.trim().ifEmpty { species.defaultName }
        val isFirstAdoption = !cur.isAdopted
        val next = cur.copy(
            species = species,
            name = cleanName,
            coins = if (isFirstAdoption) (cur.coins + 35) else cur.coins,
            hunger = if (isFirstAdoption) 85 else cur.hunger,
            happiness = if (isFirstAdoption) 88 else cur.happiness,
            energy = if (isFirstAdoption) 92 else cur.energy,
            lastUpdatedMillis = System.currentTimeMillis()
        )
        _petState.value = next
        PetPreferences.save(context, next)
        if (isFirstAdoption) {
            _petBonusEvent.value = PetBonusEvent(
                xpDelta = 0,
                coinsDelta = 35,
                reasonRu = "Питомец $cleanName выбран! Стартовые монеты на лакомства"
            )
        }
    }

    fun renamePet(newName: String) {
        val cur = _petState.value
        val clean = newName.trim()
        if (!cur.isAdopted || clean.isEmpty()) return
        val next = cur.copy(name = clean, lastUpdatedMillis = System.currentTimeMillis())
        _petState.value = next
        PetPreferences.save(context, next)
    }

    fun equipPetAccessory(accessory: PetAccessory) {
        val cur = _petState.value
        if (!cur.isAdopted || cur.level < accessory.minLevel) return
        val next = cur.copy(equippedAccessory = accessory, lastUpdatedMillis = System.currentTimeMillis())
        _petState.value = next
        PetPreferences.save(context, next)
    }

    fun petCompanion(): Boolean {
        val cur = _petState.value
        if (!cur.isAdopted) return false
        val oldLevel = cur.level
        val oldStage = cur.stage
        val nextXp = cur.xp + 3
        val nextState = cur.copy(
            xp = nextXp,
            happiness = (cur.happiness + 8).coerceIn(0, 100),
            totalPetsCount = cur.totalPetsCount + 1,
            lastUpdatedMillis = System.currentTimeMillis()
        )
        savePetAndMaybeEmitLevelUp(nextState, oldLevel, oldStage, 3, 0, "Забота о питомце", forceBanner = false)
        return true
    }

    fun feedPet(treat: PetTreat): Boolean {
        val cur = _petState.value
        if (!cur.isAdopted || cur.coins < treat.costCoins) return false
        val oldLevel = cur.level
        val oldStage = cur.stage
        val hungerMultiplier = if (cur.species == PetSpecies.URSULET) 1.2f else 1.0f
        val hungerDelta = (treat.hungerGain * hungerMultiplier).toInt()
        val nextState = cur.copy(
            coins = cur.coins - treat.costCoins,
            xp = cur.xp + treat.xpGain,
            hunger = (cur.hunger + hungerDelta).coerceIn(0, 100),
            happiness = (cur.happiness + treat.happinessGain).coerceIn(0, 100),
            totalFeedsCount = cur.totalFeedsCount + 1,
            lastUpdatedMillis = System.currentTimeMillis()
        )
        savePetAndMaybeEmitLevelUp(
            nextState = nextState,
            oldLevel = oldLevel,
            oldStage = oldStage,
            xpDelta = treat.xpGain,
            coinsDelta = 0,
            reasonRu = "Угощение: ${treat.nameRu}",
            forceBanner = true
        )
        return true
    }

    fun playWithPet(bonusMiniGameWon: Boolean = false): Boolean {
        val cur = _petState.value
        if (!cur.isAdopted || cur.energy < 10) return false
        val oldLevel = cur.level
        val oldStage = cur.stage
        val joyMult = if (cur.species == PetSpecies.VULPITA) 1.2f else 1.0f
        val baseJoy = if (bonusMiniGameWon) 28 else 20
        val xpGain = if (bonusMiniGameWon) 18 else 10
        val coinsGain = if (bonusMiniGameWon) 8 else 2
        val nextState = cur.copy(
            xp = cur.xp + xpGain,
            coins = cur.coins + coinsGain,
            happiness = (cur.happiness + (baseJoy * joyMult).toInt()).coerceIn(0, 100),
            energy = (cur.energy - 12).coerceIn(0, 100),
            hunger = (cur.hunger - 4).coerceIn(10, 100),
            lastUpdatedMillis = System.currentTimeMillis()
        )
        savePetAndMaybeEmitLevelUp(
            nextState = nextState,
            oldLevel = oldLevel,
            oldStage = oldStage,
            xpDelta = xpGain,
            coinsDelta = coinsGain,
            reasonRu = if (bonusMiniGameWon) "Победа в игре с питомцем!" else "Весёлая игра",
            forceBanner = true
        )
        return true
    }

    fun restPet(): Boolean {
        val cur = _petState.value
        if (!cur.isAdopted) return false
        val oldLevel = cur.level
        val oldStage = cur.stage
        val energyGain = if (cur.species == PetSpecies.PISICUTA) 42 else 32
        val nextState = cur.copy(
            xp = cur.xp + 4,
            energy = (cur.energy + energyGain).coerceIn(0, 100),
            happiness = (cur.happiness + 5).coerceIn(0, 100),
            lastUpdatedMillis = System.currentTimeMillis()
        )
        savePetAndMaybeEmitLevelUp(
            nextState = nextState,
            oldLevel = oldLevel,
            oldStage = oldStage,
            xpDelta = 4,
            coinsDelta = 0,
            reasonRu = "Питомец отдохнул",
            forceBanner = false
        )
        return true
    }

    fun grantPetBonus(
        xp: Int,
        coins: Int,
        hungerBoost: Int = 0,
        happinessBoost: Int = 0,
        reasonRu: String,
        showBanner: Boolean = true
    ) {
        grantPetBonusInternal(
            xp = xp,
            coins = coins,
            hungerBoost = hungerBoost,
            happinessBoost = happinessBoost,
            reasonRu = reasonRu,
            showBanner = showBanner
        )
    }

    private fun grantPetBonusInternal(
        xp: Int,
        coins: Int,
        hungerBoost: Int = 0,
        happinessBoost: Int = 0,
        reasonRu: String,
        showBanner: Boolean = false,
        countAsDay: Boolean = false,
        countAsLevel: Boolean = false,
        countAsTask: Boolean = false
    ) {
        val cur = _petState.value
        val oldLevel = cur.level
        val oldStage = cur.stage
        val bonusXp = if (cur.species == PetSpecies.LUPUSOR && (countAsDay || countAsLevel)) (xp * 1.15f).toInt() else xp
        val nextState = cur.copy(
            xp = cur.xp + bonusXp,
            coins = cur.coins + coins,
            hunger = if (cur.isAdopted) (cur.hunger + hungerBoost).coerceIn(0, 100) else cur.hunger,
            happiness = if (cur.isAdopted) (cur.happiness + happinessBoost).coerceIn(0, 100) else cur.happiness,
            totalDaysRewarded = cur.totalDaysRewarded + if (countAsDay) 1 else 0,
            totalLevelsRewarded = cur.totalLevelsRewarded + if (countAsLevel) 1 else 0,
            totalTasksRewarded = cur.totalTasksRewarded + if (countAsTask) 1 else 0,
            lastUpdatedMillis = System.currentTimeMillis()
        )
        savePetAndMaybeEmitLevelUp(
            nextState = nextState,
            oldLevel = oldLevel,
            oldStage = oldStage,
            xpDelta = bonusXp,
            coinsDelta = coins,
            reasonRu = reasonRu,
            forceBanner = showBanner
        )
    }

    private fun savePetAndMaybeEmitLevelUp(
        nextState: PetState,
        oldLevel: Int,
        oldStage: PetStage,
        xpDelta: Int,
        coinsDelta: Int,
        reasonRu: String,
        forceBanner: Boolean
    ) {
        _petState.value = nextState
        PetPreferences.save(context, nextState)
        val newLevel = nextState.level
        val newStage = nextState.stage
        val leveledUpTo = if (nextState.isAdopted && newLevel > oldLevel) newLevel else null
        val evolvedTo = if (nextState.isAdopted && newStage != oldStage) newStage else null
        if (forceBanner || leveledUpTo != null) {
            _petBonusEvent.value = PetBonusEvent(
                xpDelta = xpDelta,
                coinsDelta = coinsDelta,
                reasonRu = reasonRu,
                leveledUpTo = leveledUpTo,
                evolvedToStage = evolvedTo
            )
        }
    }

    fun consumePetBonusEvent() {
        _petBonusEvent.value = null
    }

    // =========================================================================
    // FULL PROGRESS BACKUP & RESTORE (SAF JSON, ZERO STORAGE PERMISSIONS)
    // =========================================================================

    fun getLastBackupLabel(): String? {
        val ts = dailyFlowPrefs.getLong("last_backup_at", 0L)
        if (ts <= 0L) return null
        return SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(ts))
    }

    private fun saveLastBackupNow() {
        dailyFlowPrefs.edit().putLong("last_backup_at", System.currentTimeMillis()).apply()
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        persistProgress()
        val root = JSONObject()
        root.put("format", "romanian_daily_backup")
        root.put("version", 1)
        root.put("createdAtMillis", System.currentTimeMillis())
        root.put("activeLanguage", _currentLanguage.value.code)

        // All languages' progress rows
        val progressArr = JSONArray()
        AppLanguage.entries.forEach { lang ->
            val p = dao.getProgress(lang.dbId) ?: return@forEach
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("currentDay", p.currentDay)
            obj.put("currentStep", p.currentStep)
            obj.put("lastScreen", p.lastScreen)
            obj.put("streak", p.streak)
            obj.put("lastStudyDate", p.lastStudyDate ?: JSONObject.NULL)
            obj.put("attempts", p.attempts)
            obj.put("correct", p.correct)
            obj.put("learnedIdsJson", p.learnedIdsJson)
            obj.put("wrongIdsJson", p.wrongIdsJson)
            obj.put("exampleMarksJson", p.exampleMarksJson)
            obj.put("srsMapJson", p.srsMapJson)
            obj.put("hardStreakJson", p.hardStreakJson)
            progressArr.put(obj)
        }
        root.put("userProgress", progressArr)

        // Study days
        val daysArr = JSONArray()
        dao.getAllStudyDays().forEach { daysArr.put(it) }
        root.put("studyDays", daysArr)

        // Custom words
        val wordsArr = JSONArray()
        dao.getCustomWords().forEach { w ->
            wordsArr.put(JSONObject().apply {
                put("id", w.id)
                put("word", w.word)
                put("translation", w.translation)
                put("transcription", w.transcription)
                put("day", w.day)
            })
        }
        root.put("customWords", wordsArr)

        // Custom phrases
        val phrasesArr = JSONArray()
        dao.getCustomPhrases().forEach { ph ->
            phrasesArr.put(JSONObject().apply {
                put("id", ph.id)
                put("place", ph.place)
                put("ro", ph.ro)
                put("ru", ph.ru)
            })
        }
        root.put("customPhrases", phrasesArr)

        // Skill metrics
        val skillsArr = JSONArray()
        dao.getSkillMetrics().forEach { s ->
            skillsArr.put(JSONObject().apply {
                put("skillKey", s.skillKey)
                put("attempts", s.attempts)
                put("correct", s.correct)
                put("lastUpdatedAt", s.lastUpdatedAt)
            })
        }
        root.put("skillMetrics", skillsArr)

        // Natural item states
        val itemsArr = JSONArray()
        dao.getAllItemStates().forEach { item ->
            itemsArr.put(JSONObject().apply {
                put("itemId", item.itemId)
                put("state", item.state)
                put("contextsSeen", item.contextsSeen)
                put("contextTagsJson", item.contextTagsJson)
                put("correctCount", item.correctCount)
                put("wrongCount", item.wrongCount)
                put("intervalMinutes", item.intervalMinutes)
                put("nextDueAt", item.nextDueAt)
                put("lastReviewedAt", item.lastReviewedAt)
            })
        }
        root.put("naturalItemStates", itemsArr)

        // Natural lesson progress
        val lessonsArr = JSONArray()
        dao.getAllLessonProgress().forEach { lp ->
            lessonsArr.put(JSONObject().apply {
                put("lessonId", lp.lessonId)
                put("completedSteps", lp.completedSteps)
                put("totalSteps", lp.totalSteps)
                put("isCompleted", lp.isCompleted)
                put("lastScorePct", lp.lastScorePct)
                put("completedAt", lp.completedAt)
            })
        }
        root.put("naturalLessonProgress", lessonsArr)

        // Daily flow skipped steps
        root.put("dailyFlow", JSONObject().apply {
            put("day", dailyFlowPrefs.getInt("day", -1))
            put("skipped", dailyFlowPrefs.getString("skipped", "").orEmpty())
        })

        // Natural detected level
        root.put("naturalPrefs", JSONObject().apply {
            val lvl = naturalPrefs.getString("detected_level", null)
            put("detectedLevel", lvl ?: JSONObject.NULL)
        })

        // Learned verbs per language
        val verbsObj = JSONObject()
        AppLanguage.entries.forEach { lang ->
            val setArr = JSONArray()
            VerbsData.getLearnedVerbs(context, lang).forEach { setArr.put(it) }
            verbsObj.put(lang.code, setArr)
        }
        root.put("learnedVerbs", verbsObj)

        // Finished live dialogs
        root.put("liveDialogsDone", JSONArray().apply {
            LiveDialogProgress.done(context).forEach { put(it) }
        })

        // Pet state
        val pet = _petState.value
        root.put("pet", JSONObject().apply {
            put("species", pet.species?.key ?: JSONObject.NULL)
            put("name", pet.name)
            put("xp", pet.xp)
            put("coins", pet.coins)
            put("hunger", pet.hunger)
            put("happiness", pet.happiness)
            put("energy", pet.energy)
            put("equippedAccessory", pet.equippedAccessory.key)
            put("lastUpdatedMillis", pet.lastUpdatedMillis)
            put("totalPetsCount", pet.totalPetsCount)
            put("totalFeedsCount", pet.totalFeedsCount)
            put("totalDaysRewarded", pet.totalDaysRewarded)
            put("totalLevelsRewarded", pet.totalLevelsRewarded)
            put("totalTasksRewarded", pet.totalTasksRewarded)
        })

        saveLastBackupNow()
        root.toString(2)
    }

    suspend fun importBackupJson(jsonStr: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonStr.trim())
            val format = root.optString("format", "")
            val looksValid = format == "romanian_daily_backup" ||
                root.has("userProgress") ||
                root.has("studyDays") ||
                root.has("pet")
            if (!looksValid) {
                return@withContext Result.failure(IllegalArgumentException("Это не файл резервной копии Romanian Daily."))
            }

            // 1. User progress for all languages
            val progressArr = root.optJSONArray("userProgress")
            var restoredDaysCount = 0
            if (progressArr != null) {
                for (i in 0 until progressArr.length()) {
                    val obj = progressArr.getJSONObject(i)
                    val lastDate = if (obj.isNull("lastStudyDate")) null else obj.optString("lastStudyDate", "").ifBlank { null }
                    dao.saveProgress(
                        ProgressEntity(
                            id = obj.optInt("id", 1),
                            currentDay = obj.optInt("currentDay", 1).coerceAtLeast(1),
                            currentStep = obj.optInt("currentStep", 1).coerceIn(1, TOTAL_DAILY_STEPS),
                            lastScreen = obj.optString("lastScreen", "home").ifBlank { "home" },
                            streak = obj.optInt("streak", 0).coerceAtLeast(0),
                            lastStudyDate = lastDate,
                            attempts = obj.optInt("attempts", 0).coerceAtLeast(0),
                            correct = obj.optInt("correct", 0).coerceAtLeast(0),
                            learnedIdsJson = obj.optString("learnedIdsJson", "[]"),
                            wrongIdsJson = obj.optString("wrongIdsJson", "[]"),
                            exampleMarksJson = obj.optString("exampleMarksJson", "{}"),
                            srsMapJson = obj.optString("srsMapJson", "{}"),
                            hardStreakJson = obj.optString("hardStreakJson", "{}")
                        )
                    )
                }
            }

            // 2. Study days
            root.optJSONArray("studyDays")?.let { arr ->
                dao.clearStudyDays()
                for (i in 0 until arr.length()) {
                    val d = arr.optString(i, "").trim()
                    if (d.isNotEmpty()) {
                        dao.insertStudyDay(StudyDayEntity(d))
                        restoredDaysCount++
                    }
                }
            }

            // 3. Custom words
            var restoredWordsCount = 0
            root.optJSONArray("customWords")?.let { arr ->
                dao.clearCustomWords()
                val words = mutableListOf<CustomWordEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    words.add(
                        CustomWordEntity(
                            id = o.optString("id", "restored-$i"),
                            word = o.optString("word", ""),
                            translation = o.optString("translation", ""),
                            transcription = o.optString("transcription", ""),
                            day = o.optInt("day", 1)
                        )
                    )
                }
                if (words.isNotEmpty()) {
                    dao.insertCustomWords(words)
                    restoredWordsCount = words.size
                }
            }

            // 4. Custom phrases
            root.optJSONArray("customPhrases")?.let { arr ->
                dao.clearCustomPhrases()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertCustomPhrase(
                        CustomPhraseEntity(
                            id = o.optString("id", "restored-p-$i"),
                            place = o.optString("place", "home"),
                            ro = o.optString("ro", ""),
                            ru = o.optString("ru", "")
                        )
                    )
                }
            }

            // 5. Skill metrics
            root.optJSONArray("skillMetrics")?.let { arr ->
                dao.clearSkillMetrics()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val key = o.optString("skillKey", "")
                    if (key.isNotEmpty()) {
                        dao.upsertSkillMetric(
                            SkillMetricsEntity(
                                skillKey = key,
                                attempts = o.optInt("attempts", 0),
                                correct = o.optInt("correct", 0),
                                lastUpdatedAt = o.optLong("lastUpdatedAt", 0L)
                            )
                        )
                    }
                }
            }

            // 6. Natural item states
            root.optJSONArray("naturalItemStates")?.let { arr ->
                dao.clearItemStates()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val id = o.optString("itemId", "")
                    if (id.isNotEmpty()) {
                        dao.upsertItemState(
                            NaturalItemStateEntity(
                                itemId = id,
                                state = o.optString("state", "NEW"),
                                contextsSeen = o.optInt("contextsSeen", 0),
                                contextTagsJson = o.optString("contextTagsJson", "[]"),
                                correctCount = o.optInt("correctCount", 0),
                                wrongCount = o.optInt("wrongCount", 0),
                                intervalMinutes = o.optInt("intervalMinutes", 5),
                                nextDueAt = o.optLong("nextDueAt", 0L),
                                lastReviewedAt = o.optLong("lastReviewedAt", 0L)
                            )
                        )
                    }
                }
            }

            // 7. Natural lesson progress
            root.optJSONArray("naturalLessonProgress")?.let { arr ->
                dao.clearLessonProgress()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val id = o.optString("lessonId", "")
                    if (id.isNotEmpty()) {
                        dao.upsertLessonProgress(
                            NaturalLessonProgressEntity(
                                lessonId = id,
                                completedSteps = o.optInt("completedSteps", 0),
                                totalSteps = o.optInt("totalSteps", 0),
                                isCompleted = o.optBoolean("isCompleted", false),
                                lastScorePct = o.optInt("lastScorePct", 0),
                                completedAt = o.optLong("completedAt", 0L)
                            )
                        )
                    }
                }
            }

            // 8. Daily flow prefs
            root.optJSONObject("dailyFlow")?.let { df ->
                dailyFlowPrefs.edit()
                    .putInt("day", df.optInt("day", -1))
                    .putString("skipped", df.optString("skipped", ""))
                    .apply()
            }

            // 9. Natural detected level
            root.optJSONObject("naturalPrefs")?.let { np ->
                val lvlStr = if (np.isNull("detectedLevel")) null else np.optString("detectedLevel", "").ifBlank { null }
                naturalPrefs.edit().putString("detected_level", lvlStr).apply()
                _detectedNaturalLevel.value = lvlStr?.let { CefrLevel.fromCode(it) }
            }

            // 10. Learned verbs per language
            root.optJSONObject("learnedVerbs")?.let { vo ->
                AppLanguage.entries.forEach { lang ->
                    vo.optJSONArray(lang.code)?.let { arr ->
                        val set = mutableSetOf<String>()
                        for (i in 0 until arr.length()) {
                            val inf = arr.optString(i, "").trim()
                            if (inf.isNotEmpty()) set.add(inf)
                        }
                        context.getSharedPreferences("verbs_learned_${lang.code}", Context.MODE_PRIVATE)
                            .edit()
                            .putStringSet("learned_verb_infinitives", set)
                            .apply()
                    }
                }
            }

            // Finished live dialogs (нет в старых копиях — тогда отметки не трогаем)
            root.optJSONArray("liveDialogsDone")?.let { arr ->
                val ids = (0 until arr.length()).map { arr.optString(it, "") }.filter { it.isNotBlank() }.toSet()
                LiveDialogProgress.setDone(context, ids)
            }

            // 11. Pet state
            var petSummary = ""
            root.optJSONObject("pet")?.let { po ->
                val speciesKey = if (po.isNull("species")) null else po.optString("species", "").ifBlank { null }
                val restoredPet = PetState(
                    species = PetSpecies.fromKey(speciesKey),
                    name = po.optString("name", ""),
                    xp = po.optInt("xp", 0).coerceAtLeast(0),
                    coins = po.optInt("coins", 0).coerceAtLeast(0),
                    hunger = po.optInt("hunger", 85).coerceIn(10, 100),
                    happiness = po.optInt("happiness", 85).coerceIn(10, 100),
                    energy = po.optInt("energy", 90).coerceIn(10, 100),
                    equippedAccessory = PetAccessory.fromKey(po.optString("equippedAccessory", null)),
                    lastUpdatedMillis = po.optLong("lastUpdatedMillis", System.currentTimeMillis()),
                    totalPetsCount = po.optInt("totalPetsCount", 0),
                    totalFeedsCount = po.optInt("totalFeedsCount", 0),
                    totalDaysRewarded = po.optInt("totalDaysRewarded", 0),
                    totalLevelsRewarded = po.optInt("totalLevelsRewarded", 0),
                    totalTasksRewarded = po.optInt("totalTasksRewarded", 0)
                )
                PetPreferences.save(context, restoredPet)
                _petState.value = restoredPet
                if (restoredPet.isAdopted) {
                    petSummary = ", питомец ${restoredPet.name} (ур. ${restoredPet.level})"
                }
            }

            // 12. Active language & reload all flows
            val activeLangCode = root.optString("activeLanguage", _currentLanguage.value.code)
            val lang = AppLanguage.fromCode(activeLangCode)
            _currentLanguage.value = lang
            LanguagePreferences.setLanguage(context, lang)
            loadLanguageData(lang)
            loadProgressFromDb()
            refreshCombinedWords()
            refreshCombinedPhrases()
            refreshNaturalMetricsFromDb()

            val learnedTotal = _learnedWordIds.value.size
            val wordsPart = if (restoredWordsCount > 0) ", своих слов: $restoredWordsCount" else ""
            Result.success(
                "Восстановлено: день ${_currentDay.value}, выучено $learnedTotal слов, дней занятий: $restoredDaysCount$wordsPart$petSummary."
            )
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Не удалось прочитать файл копии: ${e.message ?: "ошибка формата"}"))
        }
    }
}
