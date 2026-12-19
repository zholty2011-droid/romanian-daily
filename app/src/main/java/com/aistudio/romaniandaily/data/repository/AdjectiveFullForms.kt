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
        "supărat" to a("supărat", "supărată", "supărați", "supărate", "supăratul", "supărata", "supărații", "supăratele"),

        // Частые прилагательные из примеров и диалогов
        "liber" to a("liber", "liberă", "liberi", "libere", "liberul", "libera", "liberii", "liberele"),
        "ocupat" to a("ocupat", "ocupată", "ocupați", "ocupate", "ocupatul", "ocupata", "ocupații", "ocupatele"),
        "deschis" to a("deschis", "deschisă", "deschiși", "deschise", "deschisul", "deschisa", "deschișii", "deschisele"),
        "închis" to a("închis", "închisă", "închiși", "închise", "închisul", "închisa", "închișii", "închisele"),
        "greu" to a("greu", "grea", "grei", "grele", "greul", "greaua", "greii", "grelele"),
        "ușor" to a("ușor", "ușoară", "ușori", "ușoare", "ușorul", "ușoara", "ușorii", "ușoarele"),
        "important" to a("important", "importantă", "importanți", "importante", "importantul", "importanta", "importanții", "importantele"),
        "interesant" to a("interesant", "interesantă", "interesanți", "interesante", "interesantul", "interesanta", "interesanții", "interesantele"),
        "bolnav" to a("bolnav", "bolnavă", "bolnavi", "bolnave", "bolnavul", "bolnava", "bolnavii", "bolnavele"),
        "sigur" to a("sigur", "sigură", "siguri", "sigure", "sigurul", "sigura", "sigurii", "sigurele"),
        "simplu" to a("simplu", "simplă", "simpli", "simple", "simplul", "simpla", "simplii", "simplele"),
        "corect" to a("corect", "corectă", "corecți", "corecte", "corectul", "corecta", "corecții", "corectele"),
        "greșit" to a("greșit", "greșită", "greșiți", "greșite", "greșitul", "greșita", "greșiții", "greșitele"),
        "rapid" to a("rapid", "rapidă", "rapizi", "rapide", "rapidul", "rapida", "rapizii", "rapidele"),
        "rece" to a("rece", "rece", "reci", "reci", "recele", "recea", "recii", "recile"),
        "fierbinte" to a("fierbinte", "fierbinte", "fierbinți", "fierbinți", "fierbintele", "fierbintea", "fierbinții", "fierbințile"),
        "lung" to a("lung", "lungă", "lungi", "lungi", "lungul", "lunga", "lungii", "lungile"),
        "scurt" to a("scurt", "scurtă", "scurți", "scurte", "scurtul", "scurta", "scurții", "scurtele"),
        "înalt" to a("înalt", "înaltă", "înalți", "înalte", "înaltul", "înalta", "înalții", "înaltele"),
        "plin" to a("plin", "plină", "plini", "pline", "plinul", "plina", "plinii", "plinele"),
        "gol" to a("gol", "goală", "goi", "goale", "golul", "goala", "goii", "goalele"),
        "gras" to a("gras", "grasă", "grași", "grase", "grasul", "grasa", "grașii", "grasele"),
        "slab" to a("slab", "slabă", "slabi", "slabe", "slabul", "slaba", "slabii", "slabele"),
        "drag" to a("drag", "dragă", "dragi", "dragi", "dragul", "draga", "dragii", "dragile"),
        "alb" to a("alb", "albă", "albi", "albe", "albul", "alba", "albii", "albele"),
        "negru" to a("negru", "neagră", "negri", "negre", "negrul", "neagra", "negrii", "negrele"),
        "roșu" to a("roșu", "roșie", "roșii", "roșii", "roșul", "roșia", "roșiii", "roșiile"),
        "verde" to a("verde", "verde", "verzi", "verzi", "verdele", "verdea", "verzii", "verzile"),
        "albastru" to a("albastru", "albastră", "albaștri", "albastre", "albastrul", "albastra", "albaștrii", "albastrele"),
        "galben" to a("galben", "galbenă", "galbeni", "galbene", "galbenul", "galbena", "galbenii", "galbenele")
    )

    /** Ищет по слову («bun») или по строке форм из WordForms («bun / bună»). */
    fun get(raw: String): AdjectiveForms? {
        val key = raw.substringBefore("/").trim().lowercase()
        return map[key]
    }
}
