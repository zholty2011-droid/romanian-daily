package com.aistudio.romaniandaily.data.model

enum class PetSpecies(
    val key: String,
    val titleRu: String,
    val defaultName: String,
    val emoji: String,
    val taglineRu: String,
    val traitRu: String
) {
    URSULET(
        key = "ursulet",
        titleRu = "Карпатский мишка",
        defaultName = "Ursuleț",
        emoji = "🐻",
        taglineRu = "Добрый лесной друг, любит мёд и упорно учит слова.",
        traitRu = "+20% к сытости от угощений"
    ),
    VULPITA(
        key = "vulpita",
        titleRu = "Рыжая лисичка",
        defaultName = "Vulpița",
        emoji = "🦊",
        taglineRu = "Смышлёная и быстрая, обожает игры и новые фразы.",
        traitRu = "+20% к радости в мини-играх"
    ),
    PISICUTA(
        key = "pisicuta",
        titleRu = "Уютный котёнок",
        defaultName = "Pisicuța",
        emoji = "🐱",
        taglineRu = "Мурлычет под румынские истории и бережёт силы.",
        traitRu = "Быстрее восстанавливает энергию"
    ),
    LUPUSOR(
        key = "lupusor",
        titleRu = "Горный волчонок",
        defaultName = "Lupușor",
        emoji = "🐺",
        taglineRu = "Верный хранитель серии дней и смелый спутник.",
        traitRu = "Дополнительный опыт за уроки"
    );

    companion object {
        fun fromKey(key: String?): PetSpecies? =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) }
    }
}

enum class PetStage(
    val minLevel: Int,
    val titleRu: String,
    val romanianTitle: String,
    val scaleFactor: Float
) {
    BABY(1, "Малыш", "Pui", 0.78f),
    JUNIOR(3, "Подросток", "Tânăr", 0.88f),
    ADEPT(6, "Знаток", "Voinic", 0.96f),
    MASTER(10, "Мастер", "Maestru", 1.03f),
    LEGEND(15, "Легенда Карпат", "Legendă", 1.10f);

    companion object {
        fun forLevel(level: Int): PetStage {
            return entries.lastOrNull { level >= it.minLevel } ?: BABY
        }
    }
}

enum class PetAccessory(
    val key: String,
    val titleRu: String,
    val minLevel: Int
) {
    NONE("none", "Без аксессуара", 1),
    SCARF("scarf", "Шарф-триколор", 2),
    HAT("hat", "Карпатская шляпа", 4),
    MEDAL("medal", "Золотой медальон", 7),
    CROWN("crown", "Корона легенды", 12);

    companion object {
        fun fromKey(key: String?): PetAccessory =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class PetMood(
    val titleRu: String,
    val phraseRo: String,
    val phraseRu: String
) {
    ECSTATIC(
        titleRu = "В восторге",
        phraseRo = "Bravo! Îmi place să cresc cu tine!",
        phraseRu = "Браво! Мне так нравится расти вместе с тобой!"
    ),
    HAPPY(
        titleRu = "Доволен",
        phraseRo = "Bună! Hai să mai învățăm un cuvânt!",
        phraseRu = "Привет! Давай выучим ещё одно слово!"
    ),
    HUNGRY(
        titleRu = "Проголодался",
        phraseRo = "Mi-e foame! Dă-mi o gustare, te rog!",
        phraseRu = "Я проголодался! Угости меня, пожалуйста!"
    ),
    SLEEPY(
        titleRu = "Сонный",
        phraseRo = "Am obosit puțin... Să ne odihnim!",
        phraseRu = "Я немного устал... Давай отдохнём!"
    ),
    SAD(
        titleRu = "Скучает",
        phraseRo = "Mi-a fost dor de tine! Hai la joacă!",
        phraseRu = "Я соскучился по тебе! Давай поиграем!"
    )
}

data class PetTreat(
    val id: String,
    val emoji: String,
    val nameRu: String,
    val nameRo: String,
    val costCoins: Int,
    val hungerGain: Int,
    val happinessGain: Int,
    val xpGain: Int
)

object PetCatalog {
    val treats = listOf(
        PetTreat(
            id = "afine",
            emoji = "🫐",
            nameRu = "Лесные ягоды",
            nameRo = "Afine de munte",
            costCoins = 5,
            hungerGain = 18,
            happinessGain = 6,
            xpGain = 8
        ),
        PetTreat(
            id = "placinta",
            emoji = "🥐",
            nameRu = "Плацинда с брынзой",
            nameRo = "Plăcintă cu brânză",
            costCoins = 12,
            hungerGain = 36,
            happinessGain = 14,
            xpGain = 16
        ),
        PetTreat(
            id = "miere",
            emoji = "🍯",
            nameRu = "Карпатский мёд",
            nameRo = "Miere din Carpați",
            costCoins = 20,
            hungerGain = 55,
            happinessGain = 24,
            xpGain = 28
        )
    )
}

data class PetBonusEvent(
    val id: Long = System.currentTimeMillis(),
    val xpDelta: Int,
    val coinsDelta: Int,
    val reasonRu: String,
    val leveledUpTo: Int? = null,
    val evolvedToStage: PetStage? = null
)

data class PetState(
    val species: PetSpecies? = null,
    val name: String = "",
    val xp: Int = 0,
    val coins: Int = 0,
    val hunger: Int = 85,
    val happiness: Int = 85,
    val energy: Int = 90,
    val equippedAccessory: PetAccessory = PetAccessory.NONE,
    val lastUpdatedMillis: Long = 0L,
    val totalPetsCount: Int = 0,
    val totalFeedsCount: Int = 0,
    val totalDaysRewarded: Int = 0,
    val totalLevelsRewarded: Int = 0,
    val totalTasksRewarded: Int = 0
) {
    val isAdopted: Boolean get() = species != null

    val level: Int
        get() = computeLevel(xp).first

    val xpInCurrentLevel: Int
        get() = computeLevel(xp).second

    val xpNeededForNextLevel: Int
        get() = computeLevel(xp).third

    val levelProgress: Float
        get() = if (xpNeededForNextLevel > 0) {
            (xpInCurrentLevel.toFloat() / xpNeededForNextLevel.toFloat()).coerceIn(0f, 1f)
        } else 0f

    val stage: PetStage
        get() = PetStage.forLevel(level)

    val mood: PetMood
        get() = when {
            hunger < 35 -> PetMood.HUNGRY
            energy < 25 -> PetMood.SLEEPY
            happiness < 35 -> PetMood.SAD
            hunger >= 80 && happiness >= 80 && energy >= 60 -> PetMood.ECSTATIC
            else -> PetMood.HAPPY
        }

    val needsCare: Boolean
        get() = isAdopted && (hunger < 45 || happiness < 45 || energy < 30)

    companion object {
        fun xpForLevelStep(level: Int): Int = 60 + level * 25

        fun computeLevel(totalXp: Int): Triple<Int, Int, Int> {
            var level = 1
            var remaining = totalXp.coerceAtLeast(0)
            while (true) {
                val needed = xpForLevelStep(level)
                if (remaining < needed) {
                    return Triple(level, remaining, needed)
                }
                remaining -= needed
                level++
            }
        }
    }
}
