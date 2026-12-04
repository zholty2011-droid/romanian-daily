package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.AdjectiveForms
import com.aistudio.romaniandaily.data.model.GenderForms

/**
 * Полные формы прилагательных курса: м./ж./ср. род, ед./мн. число,
 * без артикля и с определённым артиклем. Только реальные формы;
 * средний род: ед. ч. = мужской, мн. ч. = женский.
 */
object AdjectiveFullForms {
    private fun a(ms: String, fs: String, mp: String, fp: String, msd: String, fsd: String, mpd: String, fpd: String) =
        AdjectiveForms(
            m = GenderForms(ms, msd, mp, mpd),
            f = GenderForms(fs, fsd, fp, fpd),
            n = GenderForms(ms, msd, fp, fpd)
        )

    val map: Map<String, AdjectiveForms> = mapOf(
        "ieftin" to a("ieftin", "ieftină", "ieftini", "ieftine", "ieftinul", "ieftina", "ieftinii", "ieftinele"),
        "scump" to a("scump", "scumpă", "scumpi", "scumpe", "scumpul", "scumpa", "scumpii", "scumpele"),
        "rău" to a("rău", "rea", "răi", "rele", "răul", "reaua", "răii", "relele"),
        "urgent" to a("urgent", "urgentă", "urgenți", "urgente", "urgentul", "urgenta", "urgenții", "urgentele"),
        "picant" to a("picant", "picantă", "picanți", "picante", "picantul", "picanta", "picanții", "picantele"),
        "rezervat" to a("rezervat", "rezervată", "rezervați", "rezervate", "rezervatul", "rezervata", "rezervații", "rezervatele"),
        "cald" to a("cald", "caldă", "calzi", "calde", "caldul", "calda", "calzii", "caldele"),
        "fericit" to a("fericit", "fericită", "fericiți", "fericite", "fericitul", "fericita", "fericiții", "fericitele"),
        "trist" to a("trist", "tristă", "triști", "triste", "tristul", "trista", "triștii", "tristele"),
        "obosit" to a("obosit", "obosită", "obosiți", "obosite", "obositul", "obosita", "obosiții", "obositele"),
        "flămând" to a("flămând", "flămândă", "flămânzi", "flămânde", "flămândul", "flămânda", "flămânzii", "flămândele"),
        "stresat" to a("stresat", "stresată", "stresați", "stresate", "stresatul", "stresata", "stresații", "stresatele"),
        "surprins" to a("surprins", "surprinsă", "surprinși", "surprinse", "surprinsul", "surprinsa", "surprinșii", "surprinsele"),
        "nervos" to a("nervos", "nervoasă", "nervoși", "nervoase", "nervosul", "nervoasa", "nervoșii", "nervoasele"),
        "liniștit" to a("liniștit", "liniștită", "liniștiți", "liniștite", "liniștitul", "liniștita", "liniștiții", "liniștitele"),
        "speriat" to a("speriat", "speriată", "speriați", "speriate", "speriatul", "speriata", "speriații", "speriatele"),
        "curat" to a("curat", "curată", "curați", "curate", "curatul", "curata", "curații", "curatele"),
        "murdar" to a("murdar", "murdară", "murdari", "murdare", "murdarul", "murdara", "murdarii", "murdarele"),
        "stricat" to a("stricat", "stricată", "stricați", "stricate", "stricatul", "stricata", "stricații", "stricatele"),
        "pierdut" to a("pierdut", "pierdută", "pierduți", "pierdute", "pierdutul", "pierduta", "pierduții", "pierdutele"),
        "încântat" to a("încântat", "încântată", "încântați", "încântate", "încântatul", "încântata", "încântații", "încântatele"),
        "gustos" to a("gustos", "gustoasă", "gustoși", "gustoase", "gustosul", "gustoasa", "gustoșii", "gustoasele"),
        "sănătos" to a("sănătos", "sănătoasă", "sănătoși", "sănătoase", "sănătosul", "sănătoasa", "sănătoșii", "sănătoasele"),
        "mare" to a("mare", "mare", "mari", "mari", "marele", "marea", "marii", "marile"),
        "mic" to a("mic", "mică", "mici", "mici", "micul", "mica", "micii", "micile"),
        "bun" to a("bun", "bună", "buni", "bune", "bunul", "buna", "bunii", "bunele"),
        "nou" to a("nou", "nouă", "noi", "noi", "noul", "noua", "noii", "noile"),
        "vechi" to a("vechi", "veche", "vechi", "vechi", "vechiul", "vechea", "vechii", "vechile"),
        "frumos" to a("frumos", "frumoasă", "frumoși", "frumoase", "frumosul", "frumoasa", "frumoșii", "frumoasele"),
        "urât" to a("urât", "urâtă", "urâți", "urâte", "urâtul", "urâta", "urâții", "urâtele"),
        "tânăr" to a("tânăr", "tânără", "tineri", "tinere", "tânărul", "tânăra", "tinerii", "tinerele"),
        "bătrân" to a("bătrân", "bătrână", "bătrâni", "bătrâne", "bătrânul", "bătrâna", "bătrânii", "bătrânele"),
        "supărat" to a("supărat", "supărată", "supărați", "supărate", "supăratul", "supărata", "supărații", "supăratele")
    )

    /** Ищет по слову («bun») или по строке форм из WordForms («bun / bună»). */
    fun get(raw: String): AdjectiveForms? {
        val key = raw.substringBefore("/").trim().lowercase()
        return map[key]
    }
}
