package com.aistudio.romaniandaily.data.model

data class VerbConjugation(
    val infinitive: String,
    val translation: String,
    val present: List<String>, // [eu, tu, el/ea, noi, voi, ei/ele]
    val perfectCompus: List<String>, // [am fost, ai fost...]
    val viitor: List<String>, // [voi fi, vei fi...]
    val exampleRo: String,
    val exampleRu: String
)

enum class VerbTense(val titleRo: String, val titleRu: String) {
    PRESENT("Prezent", "Настоящее"),
    PERFECT_COMPUS("Perfect compus", "Прошедшее"),
    VIITOR("Viitor", "Будущее");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ROMANIAN -> titleRo
        AppLanguage.ENGLISH -> when (this) {
            PRESENT -> "Present"
            PERFECT_COMPUS -> "Past"
            VIITOR -> "Future"
        }
        AppLanguage.GERMAN -> when (this) {
            PRESENT -> "Präsens"
            PERFECT_COMPUS -> "Perfekt"
            VIITOR -> "Futur I"
        }
    }
}
