package com.aistudio.romaniandaily.data.model

enum class CefrLevel(val code: String, val titleRu: String, val focusRu: String) {
    A0("A0", "Подготовка", "Звуки, базовые слова, простые команды"),
    A1("A1", "Базовый", "Бытовые темы и простые диалоги"),
    A2("A2", "Предпороговый", "Повседневные задачи и длинные фразы"),
    B1("B1", "Пороговый", "Рассказы, объяснения, опыт и планы"),
    B2("B2", "Продвинутый", "Сложные темы и естественная речь");

    companion object {
        fun fromCode(code: String): CefrLevel =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: A0
    }
}

enum class SkillType(val key: String, val titleRu: String, val descriptionRu: String) {
    LISTENING(
        key = "listening",
        titleRu = "Аудирование (Listening)",
        descriptionRu = "Распознавание звучащей румынской речи на слух"
    ),
    VOCABULARY(
        key = "vocabulary",
        titleRu = "Словарный запас (Vocabulary)",
        descriptionRu = "Узнавание и воспроизведение слов и фраз"
    ),
    COMPREHENSION(
        key = "comprehension",
        titleRu = "Понимание контекста (Comprehension)",
        descriptionRu = "Понимание предложений, команд и мини-историй"
    ),
    SPEAKING(
        key = "speaking",
        titleRu = "Самостоятельная речь (Speaking)",
        descriptionRu = "Сборка фраз и ответы в диалоговых ситуациях"
    ),
    PRONUNCIATION(
        key = "pronunciation",
        titleRu = "Произношение (Pronunciation)",
        descriptionRu = "Практика устного повторения и распознавания речи"
    )
}

enum class LearningItemState(val key: String, val titleRu: String) {
    NEW("NEW", "Новый"),
    INTRODUCED("INTRODUCED", "Показан"),
    LEARNING("LEARNING", "Изучается"),
    REVIEW("REVIEW", "На повторении"),
    STABLE("STABLE", "Устойчиво"),
    MASTERED("MASTERED", "Освоен");

    companion object {
        fun fromKey(key: String): LearningItemState =
            entries.find { it.key.equals(key, ignoreCase = true) } ?: NEW
    }
}

enum class NaturalStepType(val key: String, val badgeRu: String) {
    LISTEN_SCENE("listen_scene", "Слушать и понимать"),
    TPR_ACTION("tpr_action", "Действие (TPR)"),
    RECOGNIZE_CONTEXT("recognize", "Узнать в контексте"),
    PHRASE_EXPANSION("phrase_expansion", "Рост фразы"),
    STORY("story", "Мини-история"),
    SPEAK_REPEAT("repeat", "Повторение вслух");

    companion object {
        fun fromKey(key: String): NaturalStepType =
            entries.find { it.key.equals(key, ignoreCase = true) } ?: LISTEN_SCENE
    }
}

data class NaturalOption(
    val id: String,
    val labelRu: String,
    val emoji: String = "",
    val roHint: String = "",
    val isCorrect: Boolean = false
)

data class NaturalStep(
    val stepId: String,
    val type: NaturalStepType,
    val instructionRu: String,
    val sceneEmoji: String = "🎧",
    val sceneTitleRu: String = "",
    val romanianText: String,
    val translationRu: String,
    val grammarNoteRu: String = "",
    val options: List<NaturalOption> = emptyList(),
    val storyId: String = ""
)

data class NaturalLesson(
    val lessonId: String,
    val title: String,
    val subtitleRu: String,
    val level: CefrLevel,
    val topicId: String,
    val estimatedMinutes: Int = 15,
    val steps: List<NaturalStep>
)

data class StoryLine(
    val ro: String,
    val ru: String,
    val emoji: String = ""
)

data class StoryQuestion(
    val id: String,
    val questionRu: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationRu: String
)

data class NaturalStory(
    val storyId: String,
    val titleRo: String,
    val titleRu: String,
    val level: CefrLevel,
    val coverEmoji: String,
    val lines: List<StoryLine>,
    val questions: List<StoryQuestion>
)

data class PhraseExpansionStep(
    val levelNumber: Int,
    val romanian: String,
    val translationRu: String,
    val familiarPart: String,
    val newPart: String,
    val grammarPattern: String
)

data class PhraseChain(
    val chainId: String,
    val coreWord: String,
    val coreTranslationRu: String,
    val emoji: String,
    val contextTag: String,
    val steps: List<PhraseExpansionStep>
)

data class NaturalCoursePack(
    val packId: String,
    val version: Int,
    val title: String,
    val lessons: List<NaturalLesson>,
    val stories: List<NaturalStory>,
    val phraseChains: List<PhraseChain>
)

data class SkillMetricSummary(
    val skill: SkillType,
    val attempts: Int,
    val correct: Int
) {
    val isSufficientData: Boolean
        get() = attempts >= 3

    val accuracyPercent: Int?
        get() = if (isSufficientData && attempts > 0) ((correct * 100f) / attempts).toInt() else null
}

data class AdaptiveRecommendation(
    val targetRoute: String,
    val targetLessonId: String? = null,
    val title: String,
    val reasonRu: String,
    val focusSkill: SkillType,
    val badgeText: String
)

data class NaturalStudyItem(
    val itemId: String,
    val romanian: String,
    val translationRu: String,
    val noteRu: String = "",
    val level: CefrLevel = CefrLevel.A0,
    val topicTag: String = "general",
    val sourceType: String = "lesson",
    val emoji: String = "🇷🇴"
)

data class RoleplayResponseOption(
    val romanian: String,
    val translationRu: String,
    val isNaturalBest: Boolean,
    val feedbackRu: String
)

data class RoleplayTurn(
    val turnId: String,
    val partnerRo: String,
    val partnerRu: String,
    val goalRu: String,
    val targetReplyRo: String,
    val targetReplyRu: String,
    val wordChunks: List<String>,
    val alternativesRo: List<String>,
    val options: List<RoleplayResponseOption>,
    val culturalTipRu: String = ""
)

data class RoleplayScenario(
    val scenarioId: String,
    val titleRu: String,
    val titleRo: String,
    val level: CefrLevel,
    val emoji: String,
    val settingRu: String,
    val turns: List<RoleplayTurn>
)

data class DiagnosticQuestion(
    val id: String,
    val level: CefrLevel,
    val skill: SkillType,
    val promptRu: String,
    val audioRo: String,
    val hideTextInitially: Boolean,
    val optionsRoOrRu: List<String>,
    val correctIndex: Int,
    val explanationRu: String
)

