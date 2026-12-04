package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.*
import org.json.JSONArray
import org.json.JSONObject

data class PackValidationStats(
    val packId: String,
    val version: Int,
    val title: String,
    val lessonsCount: Int,
    val stepsCount: Int,
    val storiesCount: Int,
    val chainsCount: Int
)

sealed class PackValidationResult {
    data class Valid(
        val pack: NaturalCoursePack,
        val stats: PackValidationStats,
        val checksPassed: List<String>
    ) : PackValidationResult()

    data class Invalid(
        val errors: List<String>,
        val checksPassed: List<String> = emptyList()
    ) : PackValidationResult()
}

object NaturalCourseParser {

    private val supportedStepTypes = NaturalStepType.entries.map { it.key.lowercase() }.toSet()
    private val supportedLevels = CefrLevel.entries.map { it.code.uppercase() }.toSet()

    fun parseAndValidate(jsonString: String): PackValidationResult {
        val errors = mutableListOf<String>()
        val passed = mutableListOf<String>()

        if (jsonString.isBlank()) {
            return PackValidationResult.Invalid(listOf("JSON-текст пуст. Вставьте содержимое контент-пакета."))
        }

        val root: JSONObject = try {
            JSONObject(jsonString.trim())
        } catch (e: Exception) {
            return PackValidationResult.Invalid(listOf("Ошибка синтаксиса JSON: ${e.localizedMessage ?: "некорректный формат"}"))
        }
        passed.add("Синтаксис JSON корректен")

        val packId = root.optString("pack_id", "").trim()
        val version = root.optInt("version", 0)
        val title = root.optString("title", "").trim()

        if (packId.isEmpty()) errors.add("Отсутствует обязательное поле «pack_id».")
        if (version <= 0) errors.add("Поле «version» должно быть положительным целым числом (>= 1).")
        if (title.isEmpty()) errors.add("Отсутствует название пакета «title».")

        if (packId.isNotEmpty() && version > 0 && title.isNotEmpty()) {
            passed.add("Метаданные пакета (ID: $packId, v$version) заполнены")
        }

        val lessonsArr = root.optJSONArray("lessons") ?: JSONArray()
        val storiesArr = root.optJSONArray("stories") ?: JSONArray()
        val chainsArr = root.optJSONArray("phrase_chains") ?: JSONArray()

        if (lessonsArr.length() == 0 && storiesArr.length() == 0 && chainsArr.length() == 0) {
            errors.add("Пакет не содержит ни уроков («lessons»), ни историй («stories»), ни цепочек фраз («phrase_chains»).")
        }

        // Parse stories first so lessons can validate story_id references
        val stories = mutableListOf<NaturalStory>()
        val storyIds = mutableSetOf<String>()
        for (i in 0 until storiesArr.length()) {
            val sObj = storiesArr.optJSONObject(i)
            if (sObj == null) {
                errors.add("История #$i имеет некорректный формат объекта.")
                continue
            }
            val storyId = sObj.optString("story_id", "").trim()
            val titleRo = sObj.optString("title_ro", "").trim()
            val titleRu = sObj.optString("title_ru", "").trim()
            val levelStr = sObj.optString("level", "A0").trim().uppercase()
            val coverEmoji = sObj.optString("cover_emoji", "📖").trim().ifEmpty { "📖" }

            if (storyId.isEmpty()) errors.add("У истории #$i отсутствует «story_id».")
            else if (!storyIds.add(storyId)) errors.add("Дубликат «story_id»: $storyId.")
            if (titleRo.isEmpty() || titleRu.isEmpty()) errors.add("У истории «$storyId» должны быть заполнены title_ro и title_ru.")
            if (!supportedLevels.contains(levelStr)) errors.add("У истории «$storyId» неизвестный уровень «$levelStr».")

            val linesArr = sObj.optJSONArray("lines") ?: JSONArray()
            val lines = mutableListOf<StoryLine>()
            for (l in 0 until linesArr.length()) {
                val lObj = linesArr.optJSONObject(l) ?: continue
                val ro = lObj.optString("ro", "").trim()
                val ru = lObj.optString("ru", "").trim()
                val emoji = lObj.optString("emoji", "").trim()
                if (ro.isEmpty() || ru.isEmpty()) {
                    errors.add("В истории «$storyId» строка #$l пустая.")
                } else {
                    lines.add(StoryLine(ro = ro, ru = ru, emoji = emoji))
                }
            }
            if (lines.isEmpty()) errors.add("В истории «$storyId» нет ни одной реплики («lines»).")

            val qArr = sObj.optJSONArray("questions") ?: JSONArray()
            val questions = mutableListOf<StoryQuestion>()
            for (qIdx in 0 until qArr.length()) {
                val qObj = qArr.optJSONObject(qIdx) ?: continue
                val qId = qObj.optString("id", "${storyId}_q_$qIdx").trim()
                val questionRu = qObj.optString("question_ru", "").trim()
                val optsArr = qObj.optJSONArray("options") ?: JSONArray()
                val opts = mutableListOf<String>()
                for (o in 0 until optsArr.length()) {
                    val optText = optsArr.optString(o, "").trim()
                    if (optText.isNotEmpty()) opts.add(optText)
                }
                val correctIndex = qObj.optInt("correct_index", -1)
                val explanationRu = qObj.optString("explanation_ru", "").trim()
                if (questionRu.isEmpty() || opts.size < 2 || correctIndex !in opts.indices) {
                    errors.add("В истории «$storyId» некорректный вопрос «$qId».")
                } else {
                    questions.add(
                        StoryQuestion(
                            id = qId,
                            questionRu = questionRu,
                            options = opts,
                            correctIndex = correctIndex,
                            explanationRu = explanationRu
                        )
                    )
                }
            }

            stories.add(
                NaturalStory(
                    storyId = storyId,
                    titleRo = titleRo,
                    titleRu = titleRu,
                    level = CefrLevel.fromCode(levelStr),
                    coverEmoji = coverEmoji,
                    lines = lines,
                    questions = questions
                )
            )
        }
        if (stories.isNotEmpty() && errors.isEmpty()) {
            passed.add("Истории (${stories.size}) и их вопросы прошли проверку")
        }

        // Parse lessons
        val lessons = mutableListOf<NaturalLesson>()
        val lessonIds = mutableSetOf<String>()
        var totalSteps = 0
        for (i in 0 until lessonsArr.length()) {
            val lObj = lessonsArr.optJSONObject(i)
            if (lObj == null) {
                errors.add("Урок #$i имеет некорректный формат объекта.")
                continue
            }
            val lessonId = lObj.optString("lesson_id", "").trim()
            val lTitle = lObj.optString("title", "").trim()
            val subtitleRu = lObj.optString("subtitle_ru", "").trim()
            val levelStr = lObj.optString("level", "A0").trim().uppercase()
            val topicId = lObj.optString("topic_id", "general").trim()
            val estimatedMin = lObj.optInt("estimated_minutes", 15).coerceIn(5, 60)

            if (lessonId.isEmpty()) errors.add("У урока #$i отсутствует «lesson_id».")
            else if (!lessonIds.add(lessonId)) errors.add("Дубликат «lesson_id»: $lessonId.")
            if (lTitle.isEmpty()) errors.add("У урока «$lessonId» отсутствует «title».")
            if (!supportedLevels.contains(levelStr)) errors.add("У урока «$lessonId» неизвестный уровень «$levelStr».")

            val stepsArr = lObj.optJSONArray("steps") ?: JSONArray()
            val steps = mutableListOf<NaturalStep>()
            val stepIds = mutableSetOf<String>()

            for (sIdx in 0 until stepsArr.length()) {
                val stObj = stepsArr.optJSONObject(sIdx) ?: continue
                val stepId = stObj.optString("step_id", "").trim()
                val typeStr = stObj.optString("type", "").trim().lowercase()
                val instructionRu = stObj.optString("instruction_ru", "").trim()
                val sceneEmoji = stObj.optString("scene_emoji", "🎧").trim().ifEmpty { "🎧" }
                val sceneTitleRu = stObj.optString("scene_title_ru", "").trim()
                val romanianText = stObj.optString("romanian_text", "").trim()
                val translationRu = stObj.optString("translation_ru", "").trim()
                val grammarNoteRu = stObj.optString("grammar_note_ru", "").trim()
                val storyIdRef = stObj.optString("story_id", "").trim()

                if (stepId.isEmpty()) errors.add("В уроке «$lessonId» у шага #$sIdx отсутствует «step_id».")
                else if (!stepIds.add(stepId)) errors.add("В уроке «$lessonId» дубликат «step_id»: $stepId.")

                if (!supportedStepTypes.contains(typeStr)) {
                    errors.add("В уроке «$lessonId» шаг «$stepId» имеет неподдерживаемый тип «$typeStr».")
                }
                if (romanianText.isEmpty() || translationRu.isEmpty()) {
                    errors.add("В уроке «$lessonId» шаг «$stepId» не содержит румынского текста или перевода.")
                }

                val optsArr = stObj.optJSONArray("options")
                val options = mutableListOf<NaturalOption>()
                if (optsArr != null) {
                    for (o in 0 until optsArr.length()) {
                        val oObj = optsArr.optJSONObject(o) ?: continue
                        options.add(
                            NaturalOption(
                                id = oObj.optString("id", "opt_$o"),
                                labelRu = oObj.optString("label_ru", "").trim(),
                                emoji = oObj.optString("emoji", "").trim(),
                                roHint = oObj.optString("ro_hint", "").trim(),
                                isCorrect = oObj.optBoolean("is_correct", false)
                            )
                        )
                    }
                }

                val stepType = NaturalStepType.fromKey(typeStr)
                if ((stepType == NaturalStepType.TPR_ACTION || stepType == NaturalStepType.RECOGNIZE_CONTEXT) &&
                    options.none { it.isCorrect }
                ) {
                    errors.add("В уроке «$lessonId» шаг «$stepId» требует хотя бы один вариант с is_correct=true.")
                }

                steps.add(
                    NaturalStep(
                        stepId = stepId,
                        type = stepType,
                        instructionRu = instructionRu.ifEmpty { "Послушайте фразу и разберите её смысл." },
                        sceneEmoji = sceneEmoji,
                        sceneTitleRu = sceneTitleRu,
                        romanianText = romanianText,
                        translationRu = translationRu,
                        grammarNoteRu = grammarNoteRu,
                        options = options,
                        storyId = storyIdRef
                    )
                )
            }

            if (steps.isEmpty()) {
                errors.add("Урок «$lessonId» не содержит шагов («steps»).")
            }
            totalSteps += steps.size

            lessons.add(
                NaturalLesson(
                    lessonId = lessonId,
                    title = lTitle,
                    subtitleRu = subtitleRu.ifEmpty { "Урок уровня $levelStr" },
                    level = CefrLevel.fromCode(levelStr),
                    topicId = topicId,
                    estimatedMinutes = estimatedMin,
                    steps = steps
                )
            )
        }
        if (lessons.isNotEmpty()) {
            passed.add("Проверены уроки (${lessons.size}) и уникальность ID шагов ($totalSteps)")
        }

        // Parse phrase chains
        val chains = mutableListOf<PhraseChain>()
        val chainIds = mutableSetOf<String>()
        for (i in 0 until chainsArr.length()) {
            val cObj = chainsArr.optJSONObject(i) ?: continue
            val chainId = cObj.optString("chain_id", "").trim()
            val coreWord = cObj.optString("core_word", "").trim()
            val coreRu = cObj.optString("core_translation_ru", "").trim()
            val emoji = cObj.optString("emoji", "💬").trim().ifEmpty { "💬" }
            val contextTag = cObj.optString("context_tag", "Базовая конструкция").trim()

            if (chainId.isEmpty()) errors.add("У цепочки #$i отсутствует «chain_id».")
            else if (!chainIds.add(chainId)) errors.add("Дубликат «chain_id»: $chainId.")
            if (coreWord.isEmpty() || coreRu.isEmpty()) errors.add("У цепочки «$chainId» отсутствуют core_word или core_translation_ru.")

            val stArr = cObj.optJSONArray("steps") ?: JSONArray()
            val expansionSteps = mutableListOf<PhraseExpansionStep>()
            for (s in 0 until stArr.length()) {
                val stObj = stArr.optJSONObject(s) ?: continue
                val ro = stObj.optString("romanian", "").trim()
                val ru = stObj.optString("translation_ru", "").trim()
                if (ro.isEmpty() || ru.isEmpty()) {
                    errors.add("В цепочке «$chainId» шаг #$s неполный.")
                } else {
                    expansionSteps.add(
                        PhraseExpansionStep(
                            levelNumber = stObj.optInt("level_number", s + 1),
                            romanian = ro,
                            translationRu = ru,
                            familiarPart = stObj.optString("familiar_part", "").trim(),
                            newPart = stObj.optString("new_part", "").trim(),
                            grammarPattern = stObj.optString("grammar_pattern", "").trim()
                        )
                    )
                }
            }
            if (expansionSteps.isEmpty()) errors.add("Цепочка «$chainId» не содержит шагов.")

            chains.add(
                PhraseChain(
                    chainId = chainId,
                    coreWord = coreWord,
                    coreTranslationRu = coreRu,
                    emoji = emoji,
                    contextTag = contextTag,
                    steps = expansionSteps.sortedBy { it.levelNumber }
                )
            )
        }
        if (chains.isNotEmpty()) {
            passed.add("Цепочки развития фраз (${chains.size}) валидны")
        }

        return if (errors.isEmpty()) {
            val pack = NaturalCoursePack(
                packId = packId,
                version = version,
                title = title,
                lessons = lessons,
                stories = stories,
                phraseChains = chains
            )
            PackValidationResult.Valid(
                pack = pack,
                stats = PackValidationStats(
                    packId = packId,
                    version = version,
                    title = title,
                    lessonsCount = lessons.size,
                    stepsCount = totalSteps,
                    storiesCount = stories.size,
                    chainsCount = chains.size
                ),
                checksPassed = passed
            )
        } else {
            PackValidationResult.Invalid(
                errors = errors.distinct(),
                checksPassed = passed
            )
        }
    }

    val SAMPLE_PACK_JSON = """
        {
          "pack_id": "custom_cafe_pack_v1",
          "version": 1,
          "title": "Мини-пакет: Кофе и круассан",
          "lessons": [
            {
              "lesson_id": "A0_custom_cafe",
              "title": "Dimineața la cafenea",
              "subtitle_ru": "Утренний заказ в румынской кофейне",
              "level": "A0",
              "topic_id": "cafe",
              "estimated_minutes": 10,
              "steps": [
                {
                  "step_id": "A0_custom_cafe_01",
                  "type": "listen_scene",
                  "instruction_ru": "Послушайте фразу целиком и представьте утреннюю кофейню.",
                  "scene_emoji": "☕",
                  "scene_title_ru": "Утренний кофе",
                  "romanian_text": "Bună dimineața! O cafea cu lapte, vă rog.",
                  "translation_ru": "Доброе утро! Кофе с молоком, пожалуйста.",
                  "grammar_note_ru": "«cu lapte» означает «с молоком»."
                },
                {
                  "step_id": "A0_custom_cafe_02",
                  "type": "tpr_action",
                  "instruction_ru": "Что просит сделать бариста?",
                  "scene_emoji": "🥐",
                  "scene_title_ru": "На кассе",
                  "romanian_text": "Luați un croissant cald.",
                  "translation_ru": "Возьмите тёплый круассан.",
                  "options": [
                    {"id": "1", "label_ru": "Взять тёплый круассан", "emoji": "🥐", "is_correct": true},
                    {"id": "2", "label_ru": "Открыть дверь", "emoji": "🚪", "is_correct": false},
                    {"id": "3", "label_ru": "Оплатить билет", "emoji": "🎫", "is_correct": false}
                  ]
                }
              ]
            }
          ],
          "phrase_chains": [
            {
              "chain_id": "chain_cafea_custom",
              "core_word": "Cafea",
              "core_translation_ru": "Кофе",
              "emoji": "☕",
              "context_tag": "Кофейня",
              "steps": [
                {
                  "level_number": 1,
                  "romanian": "O cafea.",
                  "translation_ru": "Кофе.",
                  "familiar_part": "",
                  "new_part": "O cafea",
                  "grammar_pattern": "артикль ж.р. + слово"
                },
                {
                  "level_number": 2,
                  "romanian": "Aș dori o cafea cu lapte, vă rog.",
                  "translation_ru": "Я хотел бы кофе с молоком, пожалуйста.",
                  "familiar_part": "o cafea",
                  "new_part": "Aș dori ... cu lapte, vă rog",
                  "grammar_pattern": "вежливый заказ"
                }
              ]
            }
          ]
        }
    """.trimIndent()
}
