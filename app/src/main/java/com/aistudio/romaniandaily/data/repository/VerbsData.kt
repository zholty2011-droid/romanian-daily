package com.aistudio.romaniandaily.data.repository

import android.content.Context
import com.aistudio.romaniandaily.data.model.AppLanguage
import com.aistudio.romaniandaily.data.model.VerbConjugation

object VerbsData {
    val pronounsRo = listOf("Eu", "Tu", "El / Ea", "Noi", "Voi", "Ei / Ele")
    val pronounsEn = listOf("I", "You", "He / She", "We", "You (all)", "They")
    val pronounsDe = listOf("ich", "du", "er / sie", "wir", "ihr", "sie / Sie")
    val pronounsRu = listOf("Я", "Ты", "Он / Она", "Мы", "Вы", "Они")

    fun getPronouns(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.ROMANIAN -> pronounsRo
        AppLanguage.ENGLISH -> pronounsEn
        AppLanguage.GERMAN -> pronounsDe
    }

    fun getLearnedVerbs(context: Context, lang: AppLanguage = AppLanguage.ROMANIAN): Set<String> {
        val prefs = context.getSharedPreferences("verbs_learned_${lang.code}", Context.MODE_PRIVATE)
        if (lang == AppLanguage.ROMANIAN) {
            val legacy = context.getSharedPreferences("romanian_daily_verbs", Context.MODE_PRIVATE)
                .getStringSet("learned_verb_infinitives", emptySet()) ?: emptySet()
            val current = prefs.getStringSet("learned_verb_infinitives", null)
            if (current != null) return current
            if (legacy.isNotEmpty()) {
                prefs.edit().putStringSet("learned_verb_infinitives", legacy).apply()
                return legacy
            }
        }
        return prefs.getStringSet("learned_verb_infinitives", emptySet()) ?: emptySet()
    }

    fun setVerbLearned(context: Context, infinitive: String, learned: Boolean, lang: AppLanguage = AppLanguage.ROMANIAN): Set<String> {
        val prefs = context.getSharedPreferences("verbs_learned_${lang.code}", Context.MODE_PRIVATE)
        val current = (getLearnedVerbs(context, lang)).toMutableSet()
        if (learned) {
            current.add(infinitive)
        } else {
            current.remove(infinitive)
        }
        prefs.edit().putStringSet("learned_verb_infinitives", current).apply()
        return current
    }

    fun toggleVerbLearned(context: Context, infinitive: String, lang: AppLanguage = AppLanguage.ROMANIAN): Set<String> {
        val current = getLearnedVerbs(context, lang)
        val isLearned = current.contains(infinitive)
        return setVerbLearned(context, infinitive, !isLearned, lang)
    }

    fun getVerbs(lang: AppLanguage): List<VerbConjugation> = when (lang) {
        AppLanguage.ROMANIAN -> verbs
        AppLanguage.ENGLISH -> englishVerbs
        AppLanguage.GERMAN -> germanVerbs
    }

    fun getVerbForDay(day: Int, lang: AppLanguage = AppLanguage.ROMANIAN): VerbConjugation {
        val list = getVerbs(lang)
        if (list.isEmpty()) return verbs.first()
        val index = (day - 1).coerceAtLeast(0) % list.size
        return list[index]
    }

    val verbs = listOf(
        VerbConjugation(
            infinitive = "a fi",
            translation = "быть, являться",
            present = listOf("sunt", "ești", "este / e", "suntem", "sunteți", "sunt"),
            perfectCompus = listOf("am fost", "ai fost", "a fost", "am fost", "ați fost", "au fost"),
            viitor = listOf("voi fi", "vei fi", "va fi", "vom fi", "veți fi", "vor fi"),
            exampleRo = "Eu sunt din Chișinău și învăț limba română.",
            exampleRu = "Я из Кишинёва и учу румынский язык."
        ),
        VerbConjugation(
            infinitive = "a avea",
            translation = "иметь",
            present = listOf("am", "ai", "are", "avem", "aveți", "au"),
            perfectCompus = listOf("am avut", "ai avut", "a avut", "am avut", "ați avut", "au avut"),
            viitor = listOf("voi avea", "vei avea", "va avea", "vom avea", "veți avea", "vor avea"),
            exampleRo = "Noi avem multe întrebări pentru profesor.",
            exampleRu = "У нас много вопросов к преподавателю."
        ),
        VerbConjugation(
            infinitive = "a vrea",
            translation = "хотеть",
            present = listOf("vreau", "vrei", "vrea", "vrem", "vreți", "vor"),
            perfectCompus = listOf("am vrut", "ai vrut", "a vrut", "am vrut", "ați vrut", "au vrut"),
            viitor = listOf("voi vrea", "vei vrea", "va vrea", "vom vrea", "veți vrea", "vor vrea"),
            exampleRo = "Vreau să vorbesc fluent în română.",
            exampleRu = "Я хочу бегло говорить по-румынски."
        ),
        VerbConjugation(
            infinitive = "a putea",
            translation = "мочь, уметь",
            present = listOf("pot", "poți", "poate", "putem", "puteți", "pot"),
            perfectCompus = listOf("am putut", "ai putut", "a putut", "am putut", "ați putut", "au putut"),
            viitor = listOf("voi putea", "vei putea", "va putea", "vom putea", "veți putea", "vor putea"),
            exampleRo = "Puteți să repetați, vă rog?",
            exampleRu = "Можете повторить, пожалуйста?"
        ),
        VerbConjugation(
            infinitive = "a ști",
            translation = "знать",
            present = listOf("știu", "știi", "știe", "știm", "știți", "știu"),
            perfectCompus = listOf("am știut", "ai știut", "a știut", "am știut", "ați știut", "au știut"),
            viitor = listOf("voi ști", "vei ști", "va ști", "vom ști", "veți ști", "vor ști"),
            exampleRo = "Știu răspunsul la această întrebare.",
            exampleRu = "Я знаю ответ на этот вопрос."
        ),
        VerbConjugation(
            infinitive = "a face",
            translation = "делать",
            present = listOf("fac", "faci", "face", "facem", "faceți", "fac"),
            perfectCompus = listOf("am făcut", "ai făcut", "a făcut", "am făcut", "ați făcut", "au făcut"),
            viitor = listOf("voi face", "vei face", "va face", "vom face", "veți face", "vor face"),
            exampleRo = "Ce faci în acest weekend?",
            exampleRu = "Что ты делаешь в эти выходные?"
        ),
        VerbConjugation(
            infinitive = "a merge",
            translation = "идти, ехать",
            present = listOf("merg", "mergi", "merge", "mergem", "mergeți", "merg"),
            perfectCompus = listOf("am mers", "ai mers", "a mers", "am mers", "ați mers", "au mers"),
            viitor = listOf("voi merge", "vei merge", "va merge", "vom merge", "veți merge", "vor merge"),
            exampleRo = "Mergem la București săptămâna viitoare.",
            exampleRu = "Мы едем в Бухарест на следующей неделе."
        ),
        VerbConjugation(
            infinitive = "a veni",
            translation = "приходить, приезжать",
            present = listOf("vin", "vii", "vine", "venim", "veniți", "vin"),
            perfectCompus = listOf("am venit", "ai venit", "a venit", "am venit", "ați venit", "au venit"),
            viitor = listOf("voi veni", "vei veni", "va veni", "vom veni", "veți veni", "vor veni"),
            exampleRo = "De unde vii așa târziu?",
            exampleRu = "Откуда ты идёшь так поздно?"
        ),
        VerbConjugation(
            infinitive = "a mânca",
            translation = "есть, кушать",
            present = listOf("mănânc", "mănânci", "mănâncă", "mâncăm", "mâncați", "mănâncă"),
            perfectCompus = listOf("am mâncat", "ai mâncat", "a mâncat", "am mâncat", "ați mâncat", "au mâncat"),
            viitor = listOf("voi mânca", "vei mânca", "va mânca", "vom mânca", "veți mânca", "vor mânca"),
            exampleRo = "Dimineața mănânc micul dejun și beau cafea.",
            exampleRu = "Утром я завтракаю и пью кофе."
        ),
        VerbConjugation(
            infinitive = "a vorbi",
            translation = "говорить, разговаривать",
            present = listOf("vorbesc", "vorbești", "vorbește", "vorbim", "vorbiți", "vorbesc"),
            perfectCompus = listOf("am vorbit", "ai vorbit", "a vorbit", "am vorbit", "ați vorbit", "au vorbit"),
            viitor = listOf("voi vorbi", "vei vorbi", "va vorbi", "vom vorbi", "veți vorbi", "vor vorbi"),
            exampleRo = "Dumneavoastră vorbiți limba română?",
            exampleRu = "Вы говорите по-румынски?"
        ),
        VerbConjugation(
            infinitive = "a înțelege",
            translation = "понимать",
            present = listOf("înțeleg", "înțelegi", "înțelege", "înțelegem", "înțelegeți", "înțeleg"),
            perfectCompus = listOf("am înțeles", "ai înțeles", "a înțeles", "am înțeles", "ați înțeles", "au înțeles"),
            viitor = listOf("voi înțelege", "vei înțelege", "va înțelege", "vom înțelege", "veți înțelege", "vor înțelege"),
            exampleRo = "Înțeleg aproape tot când vorbiți rar.",
            exampleRu = "Я понимаю почти всё, когда вы говорите медленно."
        ),
        VerbConjugation(
            infinitive = "a da",
            translation = "давать",
            present = listOf("dau", "dai", "dă", "dăm", "dați", "dau"),
            perfectCompus = listOf("am dat", "ai dat", "a dat", "am dat", "ați dat", "au dat"),
            viitor = listOf("voi da", "vei da", "va da", "vom da", "veți da", "vor da"),
            exampleRo = "Vă rog să-mi dați chitanța.",
            exampleRu = "Пожалуйста, дайте мне квитанцию."
        ),
        VerbConjugation(
            infinitive = "a lua",
            translation = "брать, взять",
            present = listOf("iau", "iei", "ia", "luăm", "luați", "iau"),
            perfectCompus = listOf("am luat", "ai luat", "a luat", "am luat", "ați luat", "au luat"),
            viitor = listOf("voi lua", "vei lua", "va lua", "vom lua", "veți lua", "vor lua"),
            exampleRo = "Eu iau un bilet până la gară.",
            exampleRu = "Я беру билет до вокзала."
        ),
        VerbConjugation(
            infinitive = "a vedea",
            translation = "видеть",
            present = listOf("văd", "vezi", "vede", "vedem", "vedeți", "văd"),
            perfectCompus = listOf("am văzut", "ai văzut", "a văzut", "am văzut", "ați văzut", "au văzut"),
            viitor = listOf("voi vedea", "vei vedea", "va vedea", "vom vedea", "veți vedea", "vor vedea"),
            exampleRo = "Ne vedem mâine la ora zece!",
            exampleRu = "Увидимся завтра в десять часов!"
        ),
        VerbConjugation(
            infinitive = "a citi",
            translation = "читать",
            present = listOf("citesc", "citești", "citește", "citim", "citiți", "citesc"),
            perfectCompus = listOf("am citit", "ai citit", "a citit", "am citit", "ați citit", "au citit"),
            viitor = listOf("voi citi", "vei citi", "va citi", "vom citi", "veți citi", "vor citi"),
            exampleRo = "Citesc presa română în fiecare zi.",
            exampleRu = "Я читаю румынскую прессу каждый день."
        ),
        VerbConjugation(
            infinitive = "a scrie",
            translation = "писать",
            present = listOf("scriu", "scrii", "scrie", "scriem", "scrieți", "scriu"),
            perfectCompus = listOf("am scris", "ai scris", "a scris", "am scris", "ați scris", "au scris"),
            viitor = listOf("voi scrie", "vei scrie", "va scrie", "vom scrie", "veți scrie", "vor scrie"),
            exampleRo = "Scriu o cerere oficială către autorități.",
            exampleRu = "Я пишу официальное заявление в органы."
        ),
        VerbConjugation(
            infinitive = "a cumpăra",
            translation = "покупать",
            present = listOf("cumpăr", "cumpări", "cumpără", "cumpărăm", "cumpărați", "cumpără"),
            perfectCompus = listOf("am cumpărat", "ai cumpărat", "a cumpărat", "am cumpărat", "ați cumpărat", "au cumpărat"),
            viitor = listOf("voi cumpăra", "vei cumpăra", "va cumpăra", "vom cumpăra", "veți cumpăra", "vor cumpăra"),
            exampleRo = "Cumpăr pâine și lapte de la magazin.",
            exampleRu = "Я покупаю хлеб и молоко в магазине."
        ),
        VerbConjugation(
            infinitive = "a lucra",
            translation = "работать",
            present = listOf("lucrez", "lucrezi", "lucrează", "lucrăm", "lucrați", "lucrează"),
            perfectCompus = listOf("am lucrat", "ai lucrat", "a lucrat", "am lucrat", "ați lucrat", "au lucrat"),
            viitor = listOf("voi lucra", "vei lucra", "va lucra", "vom lucra", "veți lucra", "vor lucra"),
            exampleRo = "Lucrez de la distanță într-o companie internațională.",
            exampleRu = "Я работаю удаленно в международной компании."
        ),
        VerbConjugation(
            infinitive = "a pleca",
            translation = "уходить, уезжать",
            present = listOf("plec", "pleci", "pleacă", "plecăm", "plecați", "pleacă"),
            perfectCompus = listOf("am plecat", "ai plecat", "a plecat", "am plecat", "ați plecat", "au plecat"),
            viitor = listOf("voi pleca", "vei pleca", "va pleca", "vom pleca", "veți pleca", "vor pleca"),
            exampleRo = "Trenul pleacă în zece minute.",
            exampleRu = "Поезд отправляется через десять минут."
        ),
        VerbConjugation(
            infinitive = "a ajunge",
            translation = "прибывать, добираться, хватать",
            present = listOf("ajung", "ajungi", "ajunge", "ajungem", "ajungeți", "ajung"),
            perfectCompus = listOf("am ajuns", "ai ajuns", "a ajuns", "am ajuns", "ați ajuns", "au ajuns"),
            viitor = listOf("voi ajunge", "vei ajunge", "va ajunge", "vom ajunge", "veți ajunge", "vor ajunge"),
            exampleRo = "Când ajungem la aeroport?",
            exampleRu = "Когда мы прибудем в аэропорт?"
        ),
        VerbConjugation(
            infinitive = "a rămâne",
            translation = "оставаться",
            present = listOf("rămân", "rămâi", "rămâne", "rămânem", "rămâneți", "rămân"),
            perfectCompus = listOf("am rămas", "ai rămas", "a rămas", "am rămas", "ați rămas", "au rămas"),
            viitor = listOf("voi rămâne", "vei rămâne", "va rămâne", "vom rămâne", "veți rămâne", "vor rămâne"),
            exampleRo = "Rămânem acasă în această seară.",
            exampleRu = "Мы остаемся дома сегодня вечером."
        ),
        VerbConjugation(
            infinitive = "a locui",
            translation = "жить, проживать",
            present = listOf("locuiesc", "locuiești", "locuiește", "locuim", "locuiți", "locuiesc"),
            perfectCompus = listOf("am locuit", "ai locuit", "a locuit", "am locuit", "ați locuit", "au locuit"),
            viitor = listOf("voi locui", "vei locui", "va locui", "vom locui", "veți locui", "vor locui"),
            exampleRo = "Unde locuiești în prezent?",
            exampleRu = "Где ты сейчас проживаешь?"
        ),
        VerbConjugation(
            infinitive = "a trăi",
            translation = "жить, существовать",
            present = listOf("trăiesc", "trăiești", "trăiește", "trăim", "trăiți", "trăiesc"),
            perfectCompus = listOf("am trăit", "ai trăit", "a trăit", "am trăit", "ați trăit", "au trăit"),
            viitor = listOf("voi trăi", "vei trăi", "va trăi", "vom trăi", "veți trăi", "vor trăi"),
            exampleRo = "Trăiască România independentă!",
            exampleRu = "Да здравствует независимая Румыния!"
        ),
        VerbConjugation(
            infinitive = "a învăța",
            translation = "учить, изучать",
            present = listOf("învăț", "înveți", "învață", "învățăm", "învățați", "învață"),
            perfectCompus = listOf("am învățat", "ai învățat", "a învățat", "am învățat", "ați învățat", "au învățat"),
            viitor = listOf("voi învăța", "vei învăța", "va învăța", "vom învăța", "veți învăța", "vor învăța"),
            exampleRo = "Învăț cuvinte noi în fiecare zi.",
            exampleRu = "Я учу новые слова каждый день."
        ),
        VerbConjugation(
            infinitive = "a întreba",
            translation = "спрашивать",
            present = listOf("întreb", "întrebi", "întreabă", "întrebăm", "întrebați", "întreabă"),
            perfectCompus = listOf("am întrebat", "ai întrebat", "a întrebat", "am întrebat", "ați întrebat", "au întrebat"),
            viitor = listOf("voi întreba", "vei întreba", "va întreba", "vom întreba", "veți întreba", "vor întreba"),
            exampleRo = "Vreau să întreb cât costă biletul.",
            exampleRu = "Я хочу спросить, сколько стоит билет."
        ),
        VerbConjugation(
            infinitive = "a răspunde",
            translation = "отвечать",
            present = listOf("răspund", "răspunzi", "răspunde", "răspundem", "răspundeți", "răspund"),
            perfectCompus = listOf("am răspuns", "ai răspuns", "a răspuns", "am răspuns", "ați răspuns", "au răspuns"),
            viitor = listOf("voi răspunde", "vei răspunde", "va răspunde", "vom răspunde", "veți răspunde", "vor răspunde"),
            exampleRo = "El răspunde prompt la toate întrebările.",
            exampleRu = "Он быстро отвечает на все вопросы."
        ),
        VerbConjugation(
            infinitive = "a iubi",
            translation = "любить",
            present = listOf("iubesc", "iubești", "iubește", "iubim", "iubiți", "iubesc"),
            perfectCompus = listOf("am iubit", "ai iubit", "a iubit", "am iubit", "ați iubit", "au iubit"),
            viitor = listOf("voi iubi", "vei iubi", "va iubi", "vom iubi", "veți iubi", "vor iubi"),
            exampleRo = "Te iubesc foarte mult.",
            exampleRu = "Я тебя очень люблю."
        ),
        VerbConjugation(
            infinitive = "a ajuta",
            translation = "помогать",
            present = listOf("ajut", "ajuți", "ajută", "ajutăm", "ajutați", "ajută"),
            perfectCompus = listOf("am ajutat", "ai ajutat", "a ajutat", "am ajutat", "ați ajutat", "au ajutat"),
            viitor = listOf("voi ajuta", "vei ajuta", "va ajuta", "vom ajuta", "veți ajuta", "vor ajuta"),
            exampleRo = "Mă puteți ajuta cu această problemă?",
            exampleRu = "Можете мне помочь с этой проблемой?"
        ),
        VerbConjugation(
            infinitive = "a căuta",
            translation = "искать",
            present = listOf("caut", "cauți", "caută", "căutăm", "căutați", "caută"),
            perfectCompus = listOf("am căutat", "ai căutat", "a căutat", "am căutat", "ați căutat", "au căutat"),
            viitor = listOf("voi căuta", "vei căuta", "va căuta", "vom căuta", "veți căuta", "vor căuta"),
            exampleRo = "Caut hotelul cel mai apropiat.",
            exampleRu = "Я ищу ближайшую гостиницу."
        ),
        VerbConjugation(
            infinitive = "a găsi",
            translation = "находить",
            present = listOf("găsesc", "găsești", "găsește", "găsim", "găsiți", "găsesc"),
            perfectCompus = listOf("am găsit", "ai găsit", "a găsit", "am găsit", "ați găsit", "au găsit"),
            viitor = listOf("voi găsi", "vei găsi", "va găsi", "vom găsi", "veți găsi", "vor găsi"),
            exampleRo = "Am găsit cheile pe masă.",
            exampleRu = "Я нашел ключи на столе."
        ),
        VerbConjugation(
            infinitive = "a deschide",
            translation = "открывать",
            present = listOf("deschid", "deschizi", "deschide", "deschidem", "deschideți", "deschid"),
            perfectCompus = listOf("am deschis", "ai deschis", "a deschis", "am deschis", "ați deschis", "au deschis"),
            viitor = listOf("voi deschide", "vei deschide", "va deschide", "vom deschide", "veți deschide", "vor deschide"),
            exampleRo = "Deschideți fereastra, vă rog.",
            exampleRu = "Откройте окно, пожалуйста."
        ),
        VerbConjugation(
            infinitive = "a închide",
            translation = "закрывать",
            present = listOf("închid", "închizi", "închide", "închidem", "închideți", "închid"),
            perfectCompus = listOf("am închis", "ai închis", "a închis", "am închis", "ați închis", "au închis"),
            viitor = listOf("voi închide", "vei închide", "va închide", "vom închide", "veți închide", "vor închide"),
            exampleRo = "Magazinul se închide la ora opt.",
            exampleRu = "Магазин закрывается в восемь часов."
        ),
        VerbConjugation(
            infinitive = "a începe",
            translation = "начинать, начинаться",
            present = listOf("încep", "începi", "începe", "începem", "începeți", "încep"),
            perfectCompus = listOf("am început", "ai început", "a început", "am început", "ați început", "au început"),
            viitor = listOf("voi începe", "vei începe", "va începe", "vom începe", "veți începe", "vor începe"),
            exampleRo = "Lecția începe acum.",
            exampleRu = "Урок начинается сейчас."
        ),
        VerbConjugation(
            infinitive = "a termina",
            translation = "заканчивать",
            present = listOf("termin", "termini", "termină", "terminăm", "terminați", "termină"),
            perfectCompus = listOf("am terminat", "ai terminat", "a terminat", "am terminat", "ați terminat", "au terminat"),
            viitor = listOf("voi termina", "vei termina", "va termina", "vom termina", "veți termina", "vor termina"),
            exampleRo = "Termin lucrul la ora șase.",
            exampleRu = "Я заканчиваю работу в шесть часов."
        ),
        VerbConjugation(
            infinitive = "a trimite",
            translation = "отправлять, посылать",
            present = listOf("trimit", "trimiți", "trimite", "trimitem", "trimiteți", "trimit"),
            perfectCompus = listOf("am trimis", "ai trimis", "a trimis", "am trimis", "ați trimis", "au trimis"),
            viitor = listOf("voi trimite", "vei trimite", "va trimite", "vom trimite", "veți trimite", "vor trimite"),
            exampleRo = "Vă trimit documentele prin e-mail.",
            exampleRu = "Я отправляю вам документы по электронной почте."
        ),
        VerbConjugation(
            infinitive = "a primi",
            translation = "получать, принимать",
            present = listOf("primesc", "primești", "primește", "primim", "primiți", "primesc"),
            perfectCompus = listOf("am primit", "ai primit", "a primit", "am primit", "ați primit", "au primit"),
            viitor = listOf("voi primi", "vei primi", "va primi", "vom primi", "veți primi", "vor primi"),
            exampleRo = "Ați primit confirmarea plății?",
            exampleRu = "Вы получили подтверждение оплаты?"
        ),
        VerbConjugation(
            infinitive = "a plăti",
            translation = "платить, оплачивать",
            present = listOf("plătesc", "plătești", "plătește", "plătim", "plătiți", "plătesc"),
            perfectCompus = listOf("am plătit", "ai plătit", "a plătit", "am plătit", "ați plătit", "au plătit"),
            viitor = listOf("voi plăti", "vei plăti", "va plăti", "vom plăti", "veți plăti", "vor plăti"),
            exampleRo = "Pot plăti cu cardul bancar?",
            exampleRu = "Могу ли я оплатить банковской картой?"
        ),
        VerbConjugation(
            infinitive = "a costa",
            translation = "стоить",
            present = listOf("cost", "coști", "costă", "costăm", "costați", "costă"),
            perfectCompus = listOf("am costat", "ai costat", "a costat", "am costat", "ați costat", "au costat"),
            viitor = listOf("voi costa", "vei costa", "va costa", "vom costa", "veți costa", "vor costa"),
            exampleRo = "Cât costă o cafea și un croissant?",
            exampleRu = "Сколько стоит кофе и круассан?"
        ),
        VerbConjugation(
            infinitive = "a bea",
            translation = "пить",
            present = listOf("beau", "bei", "bea", "bem", "beți", "beau"),
            perfectCompus = listOf("am băut", "ai băut", "a băut", "am băut", "ați băut", "au băut"),
            viitor = listOf("voi bea", "vei bea", "va bea", "vom bea", "veți bea", "vor bea"),
            exampleRo = "Noi bem apă plată cu lămâie.",
            exampleRu = "Мы пьем негазированную воду с лимоном."
        ),
        VerbConjugation(
            infinitive = "a dormi",
            translation = "спать",
            present = listOf("dorm", "dormi", "doarme", "dormim", "dormiți", "dorm"),
            perfectCompus = listOf("am dormit", "ai dormit", "a dormit", "am dormit", "ați dormit", "au dormit"),
            viitor = listOf("voi dormi", "vei dormi", "va dormi", "vom dormi", "veți dormi", "vor dormi"),
            exampleRo = "Copilul doarme liniștit în cameră.",
            exampleRu = "Ребенок спокойно спит в комнате."
        ),
        VerbConjugation(
            infinitive = "a auzi",
            translation = "слышать",
            present = listOf("aud", "auzi", "aude", "auzim", "auziți", "aud"),
            perfectCompus = listOf("am auzit", "ai auzit", "a auzit", "am auzit", "ați auzit", "au auzit"),
            viitor = listOf("voi auzi", "vei auzi", "va auzi", "vom auzi", "veți auzi", "vor auzi"),
            exampleRo = "Mă auziți bine la telefon?",
            exampleRu = "Вы меня хорошо слышите по телефону?"
        ),
        VerbConjugation(
            infinitive = "a asculta",
            translation = "слушать",
            present = listOf("ascult", "asculți", "ascultă", "ascultăm", "ascultați", "ascultă"),
            perfectCompus = listOf("am ascultat", "ai ascultat", "a ascultat", "am ascultat", "ați ascultat", "au ascultat"),
            viitor = listOf("voi asculta", "vei asculta", "va asculta", "vom asculta", "veți asculta", "vor asculta"),
            exampleRo = "Ascult știri la radio în limba română.",
            exampleRu = "Я слушаю новости по радио на румынском языке."
        ),
        VerbConjugation(
            infinitive = "a privi",
            translation = "смотреть, глядеть",
            present = listOf("privesc", "privești", "privește", "privim", "priviți", "privesc"),
            perfectCompus = listOf("am privit", "ai privit", "a privit", "am privit", "ați privit", "au privit"),
            viitor = listOf("voi privi", "vei privi", "va privi", "vom privi", "veți privi", "vor privi"),
            exampleRo = "Privim peisajul de la fereastră.",
            exampleRu = "Мы смотрим на пейзаж из окна."
        ),
        VerbConjugation(
            infinitive = "a crede",
            translation = "верить, думать, полагать",
            present = listOf("cred", "crezi", "crede", "credem", "credeți", "cred"),
            perfectCompus = listOf("am crezut", "ai crezut", "a crezut", "am crezut", "ați crezut", "au crezut"),
            viitor = listOf("voi crede", "vei crede", "va crede", "vom crede", "veți crede", "vor crede"),
            exampleRo = "Cred că vremea va fi frumoasă mâine.",
            exampleRu = "Я думаю, что завтра погода будет хорошей."
        ),
        VerbConjugation(
            infinitive = "a spera",
            translation = "надеяться",
            present = listOf("sper", "speri", "speră", "sperăm", "sperați", "speră"),
            perfectCompus = listOf("am sperat", "ai sperat", "a sperat", "am sperat", "ați sperat", "au sperat"),
            viitor = listOf("voi spera", "vei spera", "va spera", "vom spera", "veți spera", "vor spera"),
            exampleRo = "Sper să obțin cetățenia română cât mai curând.",
            exampleRu = "Надеюсь получить румынское гражданство как можно скорее."
        ),
        VerbConjugation(
            infinitive = "a aștepta",
            translation = "ждать, ожидать",
            present = listOf("aștept", "aștepți", "așteaptă", "așteptăm", "așteptați", "așteaptă"),
            perfectCompus = listOf("am așteptat", "ai așteptat", "a așteptat", "am așteptat", "ați așteptat", "au așteptat"),
            viitor = listOf("voi aștepta", "vei aștepta", "va aștepta", "vom aștepta", "veți aștepta", "vor aștepta"),
            exampleRo = "Vă aștept la intrarea principală.",
            exampleRu = "Я жду вас у главного входа."
        ),
        VerbConjugation(
            infinitive = "a uita",
            translation = "забывать",
            present = listOf("uit", "uiți", "uită", "uităm", "uitați", "uită"),
            perfectCompus = listOf("am uitat", "ai uitat", "a uitat", "am uitat", "ați uitat", "au uitat"),
            viitor = listOf("voi uita", "vei uita", "va uita", "vom uita", "veți uita", "vor uita"),
            exampleRo = "Nu uita să iei actele cu tine.",
            exampleRu = "Не забудь взять документы с собой."
        ),
        VerbConjugation(
            infinitive = "a câștiga",
            translation = "выигрывать, зарабатывать",
            present = listOf("câștig", "câștigi", "câștigă", "câștigăm", "câștigați", "câștigă"),
            perfectCompus = listOf("am câștigat", "ai câștigat", "a câștigat", "am câștigat", "ați câștigat", "au câștigat"),
            viitor = listOf("voi câștiga", "vei câștiga", "va câștiga", "vom câștiga", "veți câștiga", "vor câștiga"),
            exampleRo = "Echipa noastră va câștiga meciul.",
            exampleRu = "Наша команда выиграет матч."
        )
    )

    val englishVerbs = listOf(
        VerbConjugation(
            infinitive = "to be",
            translation = "быть, являться",
            present = listOf("am", "are", "is", "are", "are", "are"),
            perfectCompus = listOf("was", "were", "was", "were", "were", "were"),
            viitor = listOf("will be", "will be", "will be", "will be", "will be", "will be"),
            exampleRo = "I am very happy to see you today.",
            exampleRu = "Я очень рад видеть вас сегодня."
        ),
        VerbConjugation(
            infinitive = "to have",
            translation = "иметь",
            present = listOf("have", "have", "has", "have", "have", "have"),
            perfectCompus = listOf("had", "had", "had", "had", "had", "had"),
            viitor = listOf("will have", "will have", "will have", "will have", "will have", "will have"),
            exampleRo = "We have many questions for the teacher.",
            exampleRu = "У нас много вопросов к преподавателю."
        ),
        VerbConjugation(
            infinitive = "to do",
            translation = "делать",
            present = listOf("do", "do", "does", "do", "do", "do"),
            perfectCompus = listOf("did", "did", "did", "did", "did", "did"),
            viitor = listOf("will do", "will do", "will do", "will do", "will do", "will do"),
            exampleRo = "I do my homework every morning.",
            exampleRu = "Я делаю домашнюю работу каждое утро."
        ),
        VerbConjugation(
            infinitive = "to go",
            translation = "идти, ехать",
            present = listOf("go", "go", "goes", "go", "go", "go"),
            perfectCompus = listOf("went", "went", "went", "went", "went", "went"),
            viitor = listOf("will go", "will go", "will go", "will go", "will go", "will go"),
            exampleRo = "They go to work by bus.",
            exampleRu = "Они ездят на работу на автобусе."
        ),
        VerbConjugation(
            infinitive = "to want",
            translation = "хотеть",
            present = listOf("want", "want", "wants", "want", "want", "want"),
            perfectCompus = listOf("wanted", "wanted", "wanted", "wanted", "wanted", "wanted"),
            viitor = listOf("will want", "will want", "will want", "will want", "will want", "will want"),
            exampleRo = "I want to speak English fluently.",
            exampleRu = "Я хочу бегло говорить по-английски."
        ),
        VerbConjugation(
            infinitive = "to speak",
            translation = "говорить",
            present = listOf("speak", "speak", "speaks", "speak", "speak", "speak"),
            perfectCompus = listOf("spoke", "spoke", "spoke", "spoke", "spoke", "spoke"),
            viitor = listOf("will speak", "will speak", "will speak", "will speak", "will speak", "will speak"),
            exampleRo = "She speaks three foreign languages.",
            exampleRu = "Она говорит на трёх иностранных языках."
        ),
        VerbConjugation(
            infinitive = "to know",
            translation = "знать",
            present = listOf("know", "know", "knows", "know", "know", "know"),
            perfectCompus = listOf("knew", "knew", "knew", "knew", "knew", "knew"),
            viitor = listOf("will know", "will know", "will know", "will know", "will know", "will know"),
            exampleRo = "I know the answer to this question.",
            exampleRu = "Я знаю ответ на этот вопрос."
        ),
        VerbConjugation(
            infinitive = "to see",
            translation = "видеть",
            present = listOf("see", "see", "sees", "see", "see", "see"),
            perfectCompus = listOf("saw", "saw", "saw", "saw", "saw", "saw"),
            viitor = listOf("will see", "will see", "will see", "will see", "will see", "will see"),
            exampleRo = "We see each other every weekend.",
            exampleRu = "Мы видимся каждые выходные."
        ),
        VerbConjugation(
            infinitive = "to take",
            translation = "брать, занимать (время)",
            present = listOf("take", "take", "takes", "take", "take", "take"),
            perfectCompus = listOf("took", "took", "took", "took", "took", "took"),
            viitor = listOf("will take", "will take", "will take", "will take", "will take", "will take"),
            exampleRo = "Please take your documents with you.",
            exampleRu = "Пожалуйста, возьмите документы с собой."
        ),
        VerbConjugation(
            infinitive = "to come",
            translation = "приходить, приезжать",
            present = listOf("come", "come", "comes", "come", "come", "come"),
            perfectCompus = listOf("came", "came", "came", "came", "came", "came"),
            viitor = listOf("will come", "will come", "will come", "will come", "will come", "will come"),
            exampleRo = "He comes home at six in the evening.",
            exampleRu = "Он приходит домой в шесть вечера."
        )
    )

    val germanVerbs = listOf(
        VerbConjugation(
            infinitive = "sein",
            translation = "быть, являться",
            present = listOf("bin", "bist", "ist", "sind", "seid", "sind"),
            perfectCompus = listOf("war", "warst", "war", "waren", "wart", "waren"),
            viitor = listOf("werde sein", "wirst sein", "wird sein", "werden sein", "werdet sein", "werden sein"),
            exampleRo = "Ich bin sehr froh, Sie kennenzulernen.",
            exampleRu = "Я очень рад с вами познакомиться."
        ),
        VerbConjugation(
            infinitive = "haben",
            translation = "иметь",
            present = listOf("habe", "hast", "hat", "haben", "habt", "haben"),
            perfectCompus = listOf("hatte", "hattest", "hatte", "hatten", "hattet", "hatten"),
            viitor = listOf("werde haben", "wirst haben", "wird haben", "werden haben", "werdet haben", "werden haben"),
            exampleRo = "Wir haben eine wichtige Frage.",
            exampleRu = "У нас есть важный вопрос."
        ),
        VerbConjugation(
            infinitive = "machen",
            translation = "делать",
            present = listOf("mache", "machst", "macht", "machen", "macht", "machen"),
            perfectCompus = listOf("machte", "machtest", "machte", "machten", "machtet", "machten"),
            viitor = listOf("werde machen", "wirst machen", "wird machen", "werden machen", "werdet machen", "werden machen"),
            exampleRo = "Was machst du heute Abend?",
            exampleRu = "Что ты делаешь сегодня вечером?"
        ),
        VerbConjugation(
            infinitive = "gehen",
            translation = "идти",
            present = listOf("gehe", "gehst", "geht", "gehen", "geht", "gehen"),
            perfectCompus = listOf("ging", "gingst", "ging", "gingen", "gingt", "gingen"),
            viitor = listOf("werde gehen", "wirst gehen", "wird gehen", "werden gehen", "werdet gehen", "werden gehen"),
            exampleRo = "Ich gehe jeden Tag zur Arbeit.",
            exampleRu = "Я каждый день хожу на работу."
        ),
        VerbConjugation(
            infinitive = "sprechen",
            translation = "говорить",
            present = listOf("spreche", "sprichst", "spricht", "sprechen", "sprecht", "sprechen"),
            perfectCompus = listOf("sprach", "sprachst", "sprach", "sprachen", "spracht", "sprachen"),
            viitor = listOf("werde sprechen", "wirst sprechen", "wird sprechen", "werden sprechen", "werdet sprechen", "werden sprechen"),
            exampleRo = "Ich spreche ein bisschen Deutsch.",
            exampleRu = "Я немного говорю по-немецки."
        ),
        VerbConjugation(
            infinitive = "wollen",
            translation = "хотеть",
            present = listOf("will", "willst", "will", "wollen", "wollt", "wollen"),
            perfectCompus = listOf("wollte", "wolltest", "wollte", "wollten", "wolltet", "wollten"),
            viitor = listOf("werde wollen", "wirst wollen", "wird wollen", "werden wollen", "werdet wollen", "werden wollen"),
            exampleRo = "Wir wollen die Stadt besichtigen.",
            exampleRu = "Мы хотим осмотреть город."
        ),
        VerbConjugation(
            infinitive = "können",
            translation = "мочь, уметь",
            present = listOf("kann", "kannst", "kann", "können", "könnt", "können"),
            perfectCompus = listOf("konnte", "konntest", "konnte", "konnten", "konntet", "konnten"),
            viitor = listOf("werde können", "wirst können", "wird können", "werden können", "werdet können", "werden können"),
            exampleRo = "Können Sie mir bitte helfen?",
            exampleRu = "Не могли бы вы мне помочь?"
        ),
        VerbConjugation(
            infinitive = "wissen",
            translation = "знать (факт)",
            present = listOf("weiß", "weißt", "weiß", "wissen", "wisst", "wissen"),
            perfectCompus = listOf("wusste", "wusstest", "wusste", "wussten", "wusstet", "wussten"),
            viitor = listOf("werde wissen", "wirst wissen", "wird wissen", "werden wissen", "werdet wissen", "werden wissen"),
            exampleRo = "Ich weiß genau, wo das ist.",
            exampleRu = "Я точно знаю, где это."
        )
    )
}
