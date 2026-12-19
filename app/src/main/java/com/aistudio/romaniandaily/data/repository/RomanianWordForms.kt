package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.Example
import com.aistudio.romaniandaily.data.model.NounFullForms
import com.aistudio.romaniandaily.data.model.WordForms

object RomanianWordForms {

    private fun m(sg: String, pl: String, defSg: String, defPl: String) =
        WordForms("un $sg", pl, defSg, defPl, "мужской род", kind = "noun")

    private fun f(sg: String, pl: String, defSg: String, defPl: String) =
        WordForms("o $sg", pl, defSg, defPl, "женский род", kind = "noun")

    private fun n(sg: String, pl: String, defSg: String, defPl: String) =
        WordForms("un $sg", pl, defSg, defPl, "средний род", kind = "noun")

    private fun uncount(sg: String, defSg: String, genderRu: String, plNote: String = "— (неисчисл.)"): WordForms {
        val fullGender = when (genderRu) {
            "м.р." -> "мужской род"
            "ж.р." -> "женский род"
            "ср.р." -> "средний род"
            else -> genderRu
        }
        return WordForms(sg, plNote, defSg, "—", fullGender, kind = "noun")
    }

    private fun adj(mSg: String, fSg: String, mPl: String, fPl: String, defMSg: String, defFSg: String) =
        WordForms(
            singular = "$mSg / $fSg",
            plural = "$mPl / $fPl",
            definiteSg = defMSg,
            definitePl = defFSg,
            genderRu = "прилагательное",
            sgLabel = "Ед. ч.",
            plLabel = "Мн. ч.",
            defLabel = "С арт.",
            headerRu = "СКЛОНЕНИЕ ПО РОДАМ И ЧИСЛАМ",
            kind = "adj"
        )

    private fun verb(sgForms: String, plForms: String, extraForm: String) =
        WordForms(
            singular = sgForms,
            plural = plForms,
            definiteSg = extraForm,
            definitePl = "",
            genderRu = "глагол",
            sgLabel = "Ед. ч.",
            plLabel = "Мн. ч.",
            defLabel = "Прош. / să",
            headerRu = "СПРЯЖЕНИЕ ГЛАГОЛА",
            kind = "verb"
        )

    private fun pron(sg: String, pl: String, extra: String, badge: String = "местоим."): WordForms {
        val fullBadge = when (badge) {
            "местоим." -> "местоимение"
            "числ." -> "числительное"
            else -> badge
        }
        return WordForms(
            singular = sg,
            plural = pl,
            definiteSg = extra,
            definitePl = "",
            genderRu = fullBadge,
            sgLabel = "Ед. ч.",
            plLabel = "Мн. ч.",
            defLabel = "Формы",
            headerRu = "ФОРМЫ СЛОВА",
            kind = "pron"
        )
    }

    private val nounFormsMap: Map<String, WordForms> = mapOf(
        // Part 1
        "pâine" to f("pâine", "pâini", "pâinea", "pâinile"),
        "apă" to f("apă", "ape", "apa", "apele"),
        "cafea" to f("cafea", "cafele", "cafeaua", "cafelele"),
        "lapte" to uncount("lapte", "laptele", "м.р."),
        "zahăr" to uncount("zahăr", "zahărul", "ср.р.", "zahăruri"),
        "sare" to uncount("sare", "sarea", "ж.р.", "săruri"),
        "preț" to n("preț", "prețuri", "prețul", "prețurile"),
        "bon" to n("bon", "bonuri", "bonul", "bonurile"),
        "autobuz" to n("autobuz", "autobuze", "autobuzul", "autobuzele"),
        "tren" to n("tren", "trenuri", "trenul", "trenurile"),
        "stație" to f("stație", "stații", "stația", "stațiile"),
        "bilet" to n("bilet", "bilete", "biletul", "biletele"),
        "aeroport" to n("aeroport", "aeroporturi", "aeroportul", "aeroporturile"),
        "plecare" to f("plecare", "plecări", "plecarea", "plecările"),
        "sosire" to f("sosire", "sosiri", "sosirea", "sosirile"),
        "hartă" to f("hartă", "hărți", "harta", "hărțile"),
        "stradă" to f("stradă", "străzi", "strada", "străzile"),
        "semafor" to n("semafor", "semafoare", "semaforul", "semafoarele"),
        "stânga" to uncount("stânga", "stânga", "ж.р."),
        "dreapta" to uncount("dreapta", "dreapta", "ж.р."),
        "colț" to n("colț", "colțuri", "colțul", "colțurile"),
        "pod" to n("pod", "poduri", "podul", "podurile"),
        "centru" to n("centru", "centre", "centrul", "centrele"),
        "ieșire" to f("ieșire", "ieșiri", "ieșirea", "ieșirile"),
        "casă" to f("casă", "case", "casa", "casele"),
        "apartament" to n("apartament", "apartamente", "apartamentul", "apartamentele"),
        "cameră" to f("cameră", "camere", "camera", "camerele"),
        "baie" to f("baie", "băi", "baia", "băile"),
        "bucătărie" to f("bucătărie", "bucătării", "bucătăria", "bucătăriile"),
        "pat" to n("pat", "paturi", "patul", "paturile"),
        "cheie" to f("cheie", "chei", "cheia", "cheile"),
        "ușă" to f("ușă", "uși", "ușa", "ușile"),
        "fereastră" to f("fereastră", "ferestre", "fereastra", "ferestrele"),
        "curent" to m("curent", "curenți", "curentul", "curenții"),
        "oră" to f("oră", "ore", "ora", "orele"),
        "minut" to n("minut", "minute", "minutul", "minutele"),
        "dimineață" to f("dimineață", "dimineți", "dimineața", "diminețile"),
        "dimineața" to f("dimineață", "dimineți", "dimineața", "diminețile"),
        "seară" to f("seară", "seri", "seara", "serile"),
        "seara" to f("seară", "seri", "seara", "serile"),
        "noapte" to f("noapte", "nopți", "noaptea", "nopțile"),
        "zi" to f("zi", "zile", "ziua", "zilele"),
        "săptămână" to f("săptămână", "săptămâni", "săptămâna", "săptămânile"),
        "lună" to f("lună", "luni", "luna", "lunile"),
        "muncă" to f("muncă", "munci", "munca", "muncile"),
        "șef" to m("șef", "șefi", "șeful", "șefii"),
        "coleg" to m("coleg", "colegi", "colegul", "colegii"),
        "pauză" to f("pauză", "pauze", "pauza", "pauzele"),
        "program" to n("program", "programe", "programul", "programele"),
        "salariu" to n("salariu", "salarii", "salariul", "salariile"),
        "contract" to n("contract", "contracte", "contractul", "contractele"),
        "întâlnire" to f("întâlnire", "întâlniri", "întâlnirea", "întâlnirile"),
        "sarcină" to f("sarcină", "sarcini", "sarcina", "sarcinile"),
        "telefon" to n("telefon", "telefoane", "telefonul", "telefoanele"),
        "mesaj" to n("mesaj", "mesaje", "mesajul", "mesajele"),
        "e-mail" to n("e-mail", "e-mailuri", "e-mailul", "e-mailurile"),
        "internet" to uncount("internet", "internetul", "ср.р."),
        "parolă" to f("parolă", "parole", "parola", "parolele"),
        "aplicație" to f("aplicație", "aplicații", "aplicația", "aplicațiile"),
        "semnal" to n("semnal", "semnale", "semnalul", "semnalele"),
        "încărcător" to n("încărcător", "încărcătoare", "încărcătorul", "încărcătoarele"),
        "rețea" to f("rețea", "rețele", "rețeaua", "rețelele"),
        "cont" to n("cont", "conturi", "contul", "conturile"),
        "doctor" to m("doctor", "doctori", "doctorul", "doctorii"),
        "farmacie" to f("farmacie", "farmacii", "farmacia", "farmaciile"),
        "durere" to f("durere", "dureri", "durerea", "durerile"),
        "febră" to f("febră", "febre", "febra", "febrele"),
        "răceală" to f("răceală", "răceli", "răceala", "răcelile"),
        "rețetă" to f("rețetă", "rețete", "rețeta", "rețetele"),
        "pastilă" to f("pastilă", "pastile", "pastila", "pastilele"),
        "stomac" to n("stomac", "stomacuri", "stomacul", "stomacurile"),
        "cap" to n("cap", "capete", "capul", "capetele"),
        "odihnă" to uncount("odihnă", "odihna", "ж.р."),

        // Part 2
        "meniu" to n("meniu", "meniuri", "meniul", "meniurile"),
        "notă" to f("notă", "note", "nota", "notele"),
        "nota" to f("notă", "note", "nota", "notele"),
        "masă" to f("masă", "mese", "masa", "mesele"),
        "ospătar" to m("ospătar", "ospătari", "ospătarul", "ospătarii"),
        "fel" to n("fel", "feluri", "felul", "felurile"),
        "desert" to n("desert", "deserturi", "desertul", "deserturile"),
        "băutură" to f("băutură", "băuturi", "băutura", "băuturile"),
        "apă plată" to f("apă plată", "ape plate", "apa plată", "apele plate"),
        "apă minerală" to f("apă minerală", "ape minerale", "apa minerală", "apele minerale"),
        "mărime" to f("mărime", "mărimi", "mărimea", "mărimile"),
        "haine" to f("haină", "haine", "haina", "hainele"),
        "haină" to f("haină", "haine", "haina", "hainele"),
        "pantofi" to m("pantof", "pantofi", "pantoful", "pantofii"),
        "cămașă" to f("cămașă", "cămăși", "cămașa", "cămășile"),
        "pantaloni" to m("pantalon", "pantaloni", "pantalonul", "pantalonii"),
        "reducere" to f("reducere", "reduceri", "reducerea", "reducerile"),
        "probă" to f("probă", "probe", "proba", "probele"),
        "calitate" to f("calitate", "calități", "calitatea", "calitățile"),
        "schimb" to n("schimb", "schimburi", "schimbul", "schimburile"),
        "returnare" to f("returnare", "returnări", "returnarea", "returnările"),
        "bani" to m("ban", "bani", "banul", "banii"),
        "numerar" to uncount("numerar", "numerarul", "ср.р."),
        "card" to n("card", "carduri", "cardul", "cardurile"),
        "bancă" to f("bancă", "bănci", "banca", "băncile"),
        "transfer" to n("transfer", "transferuri", "transferul", "transferurile"),
        "curs" to n("curs", "cursuri", "cursul", "cursurile"),
        "factură" to f("factură", "facturi", "factura", "facturile"),
        "chirie" to f("chirie", "chirii", "chiria", "chiriile"),
        "depozit" to n("depozit", "depozite", "depozitul", "depozitele"),
        "împrumut" to n("împrumut", "împrumuturi", "împrumutul", "împrumuturile"),
        "hotel" to n("hotel", "hoteluri", "hotelul", "hotelurile"),
        "recepție" to f("recepție", "recepții", "recepția", "recepțiile"),
        "înregistrare" to f("înregistrare", "înregistrări", "înregistrarea", "înregistrările"),
        "mic dejun" to n("mic dejun", "mic dejunuri", "micul dejun", "mic dejunurile"),
        "lift" to n("lift", "lifturi", "liftul", "lifturile"),
        "etaj" to n("etaj", "etaje", "etajul", "etajele"),
        "bagaj" to n("bagaj", "bagaje", "bagajul", "bagajele"),
        "valiză" to f("valiză", "valize", "valiza", "valizele"),
        "vedere" to f("vedere", "vederi", "vederea", "vederile"),
        "vreme" to f("vreme", "vremuri", "vremea", "vremurile"),
        "soare" to m("soare", "sori", "soarele", "sorii"),
        "ploaie" to f("ploaie", "ploi", "ploaia", "ploile"),
        "vânt" to n("vânt", "vânturi", "vântul", "vânturile"),
        "nori" to m("nor", "nori", "norul", "norii"),
        "nor" to m("nor", "nori", "norul", "norii"),
        "frig" to uncount("frig", "frigul", "ср.р.", "friguri"),
        "temperatură" to f("temperatură", "temperaturi", "temperatura", "temperaturile"),
        "zăpadă" to f("zăpadă", "zăpezi", "zăpada", "zăpezile"),
        "umbrelă" to f("umbrelă", "umbrele", "umbrela", "umbrelele"),
        "sete" to uncount("sete", "setea", "ж.р."),
        "cuțit" to n("cuțit", "cuțite", "cuțitul", "cuțitele"),
        "furculiță" to f("furculiță", "furculițe", "furculița", "furculițele"),
        "lingură" to f("lingură", "linguri", "lingura", "lingurile"),
        "farfurie" to f("farfurie", "farfurii", "farfuria", "farfuriile"),
        "tigaie" to f("tigaie", "tigăi", "tigaia", "tigăile"),
        "oală" to f("oală", "oale", "oala", "oalele"),
        "cuptor" to n("cuptor", "cuptoare", "cuptorul", "cuptoarele"),
        "frigider" to n("frigider", "frigidere", "frigiderul", "frigiderele"),
        "ingrediente" to n("ingredient", "ingrediente", "ingredientul", "ingredientele"),
        "piper" to uncount("piper", "piperul", "ср.р.", "piperuri"),
        "detergent" to m("detergent", "detergenți", "detergentul", "detergenții"),
        "săpun" to n("săpun", "săpunuri", "săpunul", "săpunurile"),
        "prosop" to n("prosop", "prosoape", "prosopul", "prosoapele"),
        "mănuși" to f("mănușă", "mănuși", "mănușa", "mănușile"),
        "gunoi" to n("gunoi", "gunoaie", "gunoiul", "gunoaiele"),
        "dezinfectant" to m("dezinfectant", "dezinfectanți", "dezinfectantul", "dezinfectanții"),
        "curățenie" to uncount("curățenie", "curățenia", "ж.р."),
        "ajutor" to n("ajutor", "ajutoare", "ajutorul", "ajutoarele"),
        "problemă" to f("problemă", "probleme", "problema", "problemele"),
        "reparație" to f("reparație", "reparații", "reparația", "reparațiile"),
        "înlocuire" to f("înlocuire", "înlocuiri", "înlocuirea", "înlocuirile"),
        "garanție" to f("garanție", "garanții", "garanția", "garanțiile"),
        "plângere" to f("plângere", "plângeri", "plângerea", "plângerile"),
        "confirmare" to f("confirmare", "confirmări", "confirmarea", "confirmările"),
        "livrare" to f("livrare", "livrări", "livrarea", "livrările"),

        // Part 3
        "jumătate" to f("jumătate", "jumătăți", "jumătatea", "jumătățile"),
        "luni" to uncount("luni", "lunea", "ж.р.", "luni"),
        "marți" to uncount("marți", "marțea", "ж.р.", "marți"),
        "miercuri" to uncount("miercuri", "miercurea", "ж.р.", "miercuri"),
        "joi" to uncount("joi", "joia", "ж.р.", "joi"),
        "vineri" to uncount("vineri", "vinerea", "ж.р.", "vineri"),
        "sâmbătă" to f("sâmbătă", "sâmbete", "sâmbăta", "sâmbetele"),
        "duminică" to f("duminică", "duminici", "duminica", "duminicile"),
        "weekend" to n("weekend", "weekenduri", "weekendul", "weekendurile"),
        "sărbătoare" to f("sărbătoare", "sărbători", "sărbătoarea", "sărbătorile"),
        "concediu" to n("concediu", "concedii", "concediul", "concediile"),
        "magazin" to n("magazin", "magazine", "magazinul", "magazinele"),
        "piață" to f("piață", "piețe", "piața", "piețele"),
        "parcare" to f("parcare", "parcări", "parcarea", "parcările"),
        "spital" to n("spital", "spitale", "spitalul", "spitalele"),
        "poliție" to f("poliție", "poliții", "poliția", "polițiile"),
        "muzeu" to n("muzeu", "muzee", "muzeul", "muzeele"),
        "gară" to f("gară", "gări", "gara", "gările"),
        "autogară" to f("autogară", "autogări", "autogara", "autogările"),
        "bibliotecă" to f("bibliotecă", "biblioteci", "biblioteca", "bibliotecile"),
        "primărie" to f("primărie", "primării", "primăria", "primăriile"),
        "prieten" to m("prieten", "prieteni", "prietenul", "prietenii"),
        "familie" to f("familie", "familii", "familia", "familiile"),
        "soț" to m("soț", "soți", "soțul", "soții"),
        "soție" to f("soție", "soții", "soția", "soțiile"),
        "copil" to m("copil", "copii", "copilul", "copiii"),
        "mamă" to f("mamă", "mame", "mama", "mamele"),
        "tată" to m("tată", "tați", "tatăl", "tații"),
        "vecin" to m("vecin", "vecini", "vecinul", "vecinii"),
        "petrecere" to f("petrecere", "petreceri", "petrecerea", "petrecerile"),
        "cadou" to n("cadou", "cadouri", "cadoul", "cadourile"),
        "urgență" to f("urgență", "urgențe", "urgența", "urgențele"),
        "pericol" to n("pericol", "pericole", "pericolul", "pericolele"),
        "foc" to n("foc", "focuri", "focul", "focurile"),
        "accident" to n("accident", "accidente", "accidentul", "accidentele"),
        "ambulanță" to f("ambulanță", "ambulanțe", "ambulanța", "ambulanțele"),
        "pompieri" to m("pompier", "pompieri", "pompierul", "pompierii"),
        "act" to n("act", "acte", "actul", "actele"),
        "portofel" to n("portofel", "portofele", "portofelul", "portofelele"),
        "televizor" to n("televizor", "televizoare", "televizorul", "televizoarele"),
        "calculator" to n("calculator", "calculatoare", "calculatorul", "calculatoarele"),
        "tastatură" to f("tastatură", "tastaturi", "tastatura", "tastaturile"),
        "mouse" to n("mouse", "mouse-uri", "mouse-ul", "mouse-urile"),
        "ecran" to n("ecran", "ecrane", "ecranul", "ecranele"),
        "imprimantă" to f("imprimantă", "imprimante", "imprimanta", "imprimantele"),
        "cablu" to n("cablu", "cabluri", "cablul", "cablurile"),
        "priză" to f("priză", "prize", "priza", "prizele"),
        "baterie" to f("baterie", "baterii", "bateria", "bateriile"),
        "setări" to f("setare", "setări", "setarea", "setările"),
        "zbor" to n("zbor", "zboruri", "zborul", "zborurile"),
        "poartă" to f("poartă", "porți", "poarta", "porțile"),
        "îmbarcare" to f("îmbarcare", "îmbarcări", "îmbarcarea", "îmbarcările"),
        "securitate" to uncount("securitate", "securitatea", "ж.р."),
        "bagaj de mână" to n("bagaj de mână", "bagaje de mână", "bagajul de mână", "bagajele de mână"),
        "întârziere" to f("întârziere", "întârzieri", "întârzierea", "întârzierile"),
        "escală" to f("escală", "escale", "escala", "escalele"),
        "loc" to n("loc", "locuri", "locul", "locurile"),
        "centură" to f("centură", "centuri", "centura", "centurile"),
        "pașaport" to n("pașaport", "pașapoarte", "pașaportul", "pașapoartele"),
        "ofertă" to f("ofertă", "oferte", "oferta", "ofertele"),
        "termen" to n("termen", "termene", "termenul", "termenele"),
        "condiții" to f("condiție", "condiții", "condiția", "condițiile"),
        "semnătură" to f("semnătură", "semnături", "semnătura", "semnăturile"),
        "document" to n("document", "documente", "documentul", "documentele"),
        "proiect" to n("proiect", "proiecte", "proiectul", "proiectele"),
        "buget" to n("buget", "bugete", "bugetul", "bugetele"),
        "cost" to n("cost", "costuri", "costul", "costurile"),
        "fact" to n("fact", "facte", "factul", "factele"),
        "decizie" to f("decizie", "decizii", "decizia", "deciziile"),
        "obicei" to n("obicei", "obiceiuri", "obiceiul", "obiceiurile"),
        "plan" to n("plan", "planuri", "planul", "planurile"),
        "obiectiv" to n("obiectiv", "obiective", "obiectivul", "obiectivele"),
        "rutină" to f("rutină", "rutine", "rutina", "rutinele"),
        "energie" to f("energie", "energii", "energia", "energiile"),
        "motivație" to f("motivație", "motivații", "motivația", "motivațiile"),
        "relaxare" to f("relaxare", "relaxări", "relaxarea", "relaxările"),
        "priorități" to f("prioritate", "priorități", "prioritatea", "prioritățile"),
        "schimbare" to f("schimbare", "schimbări", "schimbarea", "schimbările"),
        "rezultat" to n("rezultat", "rezultate", "rezultatul", "rezultatele"),

        // Part 4 & 5
        "noroc" to n("noroc", "noroace", "norocul", "noroacele"),
        "sănătate" to uncount("sănătate", "sănătatea", "ж.р."),
        "frate" to m("frate", "frați", "fratele", "frații"),
        "soră" to f("soră", "surori", "sora", "surorile"),
        "prietenă" to f("prietenă", "prietene", "prietena", "prietenele"),
        "om" to m("om", "oameni", "omul", "oamenii"),
        "bărbat" to m("bărbat", "bărbați", "bărbatul", "bărbații"),
        "femeie" to f("femeie", "femei", "femeia", "femeile"),
        "an" to m("an", "ani", "anul", "anii"),
        "timp" to n("timp", "timpuri", "timpul", "timpurile"),
        "ceai" to n("ceai", "ceaiuri", "ceaiul", "ceaiurile"),
        "mâncare" to f("mâncare", "mâncăruri", "mâncarea", "mâncărurile"),
        "carne" to f("carne", "cărnuri", "carnea", "cărnurile"),
        "brânză" to f("brânză", "brânzeturi", "brânza", "brânzeturile"),
        "ou" to n("ou", "ouă", "oul", "ouăle"),
        "fruct" to n("fruct", "fructe", "fructul", "fructele"),
        "scaun" to n("scaun", "scaune", "scaunul", "scaunele"),
        "restaurant" to n("restaurant", "restaurante", "restaurantul", "restaurantele"),
        "supă" to f("supă", "supe", "supa", "supele"),
        "salată" to f("salată", "salate", "salata", "salatele"),
        "vin" to n("vin", "vinuri", "vinul", "vinurile"),
        "bere" to f("bere", "beri", "berea", "berile"),
        "oraș" to n("oraș", "orașe", "orașul", "orașele"),
        "școală" to f("școală", "școli", "școala", "școlile"),
        "biserică" to f("biserică", "biserici", "biserica", "bisericile"),
        "parc" to n("parc", "parcuri", "parcul", "parcurile"),
        "mașină" to f("mașină", "mașini", "mașina", "mașinile"),
        "tramvai" to n("tramvai", "tramvaie", "tramvaiul", "tramvaiele"),
        "metrou" to n("metrou", "metrouri", "metroul", "metrourile"),
        "avion" to n("avion", "avioane", "avionul", "avioanele"),
        "cer" to n("cer", "ceruri", "cerul", "cerurile"),
        "corp" to n("corp", "corpuri", "corpul", "corpurile"),
        "mână" to f("mână", "mâini", "mâna", "mâinile"),
        "picior" to n("picior", "picioare", "piciorul", "picioarele"),
        "ochi" to m("ochi", "ochi", "ochiul", "ochii"),
        "ureche" to f("ureche", "urechi", "urechea", "urechile"),
        "inimă" to f("inimă", "inimi", "inima", "inimile"),
        "medic" to m("medic", "medici", "medicul", "medicii"),
        "serviciu" to n("serviciu", "servicii", "serviciul", "serviciile"),
        "birou" to n("birou", "birouri", "biroul", "birourile"),
        "carte" to f("carte", "cărți", "cartea", "cărțile"),
        "lecție" to f("lecție", "lecții", "lecția", "lecțiile"),
        "rochie" to f("rochie", "rochii", "rochia", "rochiile"),
        "șosetă" to f("șosetă", "șosete", "șoseta", "șosetele"),
        "pălărie" to f("pălărie", "pălării", "pălăria", "pălăriile"),
        "geacă" to f("geacă", "geci", "geaca", "gecile"),
        "câine" to m("câine", "câini", "câinele", "câinii"),
        "pisică" to f("pisică", "pisici", "pisica", "pisicile"),
        "pasăre" to f("pasăre", "păsări", "pasărea", "păsările"),
        "pește" to m("pește", "pești", "peștele", "peștii"),
        "cal" to m("cal", "cai", "calul", "caii"),
        "vacă" to f("vacă", "vaci", "vaca", "vacile"),
        "pădure" to f("pădure", "păduri", "pădurea", "pădurile"),
        "floare" to f("floare", "flori", "floarea", "florile"),
        "copac" to m("copac", "copaci", "copacul", "copacii"),
        "munte" to m("munte", "munți", "muntele", "munții"),
        "vacanță" to f("vacanță", "vacanțe", "vacanța", "vacanțele"),
        "drum" to n("drum", "drumuri", "drumul", "drumurile"),
        "viză" to f("viză", "vize", "viza", "vizele"),
        "plajă" to f("plajă", "plaje", "plaja", "plajele"),
        "site" to n("site", "site-uri", "site-ul", "site-urile"),
        "frică" to f("frică", "frici", "frica", "fricile"),
        "iubire" to f("iubire", "iubiri", "iubirea", "iubirile"),
        "bucurie" to f("bucurie", "bucurii", "bucuria", "bucuriile"),
        "chitanță" to f("chitanță", "chitanțe", "chitanța", "chitanțele"),
        "film" to n("film", "filme", "filmul", "filmele"),
        "muzică" to uncount("muzică", "muzica", "ж.р."),
        "sport" to n("sport", "sporturi", "sportul", "sporturile"),
        "joc" to n("joc", "jocuri", "jocul", "jocurile"),
        "teatru" to n("teatru", "teatre", "teatrul", "teatrele"),
        "răspuns" to n("răspuns", "răspunsuri", "răspunsul", "răspunsurile"),
        "întrebare" to f("întrebare", "întrebări", "întrebarea", "întrebările"),
        "exemplu" to n("exemplu", "exemple", "exemplul", "exemplele"),
        "idee" to f("idee", "idei", "ideea", "ideile"),
        "lucru" to n("lucru", "lucruri", "lucrul", "lucrurile"),
        "nevoie" to f("nevoie", "nevoi", "nevoia", "nevoile"),
        "cuvânt" to n("cuvânt", "cuvinte", "cuvântul", "cuvintele"),
        "limbă" to f("limbă", "limbi", "limba", "limbile"),
        "sfârșit" to n("sfârșit", "sfârșituri", "sfârșitul", "sfârșiturile"),

        // Common nouns from Natural Course A0–B2
        "măr" to n("măr", "mere", "mărul", "merele"),
        "roșie" to f("roșie", "roșii", "roșia", "roșiile"),
        "kilogram" to n("kilogram", "kilograme", "kilogramul", "kilogramele"),
        "pahar" to n("pahar", "pahare", "paharul", "paharele"),
        "peron" to n("peron", "peroane", "peronul", "peroanele"),
        "linie" to f("linie", "linii", "linia", "liniile"),
        "canapea" to f("canapea", "canapele", "canapeaua", "canapelele"),
        "geantă" to f("geantă", "genți", "geanta", "gențile"),
        "unt" to uncount("unt", "untul", "ср.р."),
        "lămâie" to f("lămâie", "lămâi", "lămâia", "lămâile"),
        "croissant" to n("croissant", "croissante", "croissantul", "croissantele"),
        "cafenea" to f("cafenea", "cafenele", "cafeneaua", "cafenelele"),
        "pulover" to n("pulover", "pulovere", "puloverul", "puloverele"),
        "bluză" to f("bluză", "bluze", "bluza", "bluzele"),
        "pungă" to f("pungă", "pungi", "punga", "pungile"),
        "brutărie" to f("brutărie", "brutării", "brutaria", "brutăriile"),
        "ceapă" to f("ceapă", "cepe", "ceapa", "cepele"),
        "vagon" to n("vagon", "vagoane", "vagonul", "vagoanele"),
        "destinație" to f("destinație", "destinații", "destinația", "destinațiile"),
        "prânz" to n("prânz", "prânzuri", "prânzul", "prânzurile"),
        "duș" to n("duș", "dușuri", "dușul", "dușurile"),
        "cină" to f("cină", "cine", "cina", "cinele"),
        "sală" to f("sală", "săli", "sala", "sălile"),
        "lumină" to f("lumină", "lumini", "lumina", "luminile"),
        "rezervare" to f("rezervare", "rezervări", "rezervarea", "rezervările"),
        "legumă" to f("legumă", "legume", "leguma", "legumele"),
        "terasă" to f("terasă", "terase", "terasa", "terasele"),
        "fântână" to f("fântână", "fântâni", "fântâna", "fântânile"),
        "bancnotă" to f("bancnotă", "bancnote", "bancnota", "bancnotele"),
        "gât" to n("gât", "gâturi", "gâtul", "gâturile"),
        "sirop" to n("sirop", "siropuri", "siropul", "siropurile"),
        "programare" to f("programare", "programări", "programarea", "programările"),
        "asigurare" to f("asigurare", "asigurări", "asigurarea", "asigurările"),
        "consultație" to f("consultație", "consultații", "consultația", "consultațiile"),
        "echipă" to f("echipă", "echipe", "echipa", "echipele"),
        "ședință" to f("ședință", "ședințe", "ședința", "ședințele"),
        "experiență" to f("experiență", "experiențe", "experiența", "experiențele"),
        "raport" to n("raport", "rapoarte", "raportul", "rapoartele"),
        "prezentare" to f("prezentare", "prezentări", "prezentarea", "prezentările"),
        "curier" to m("curier", "curieri", "curierul", "curierii"),
        "pagină" to f("pagină", "pagini", "pagina", "paginile"),
        "companie" to f("companie", "companii", "compania", "companiile"),
        "bicicletă" to f("bicicletă", "biciclete", "bicicleta", "bicicletele"),
        "lac" to n("lac", "lacuri", "lacul", "lacurile"),
        "concert" to n("concert", "concerte", "concertul", "concertele"),
        "fotografie" to f("fotografie", "fotografii", "fotografia", "fotografiile"),
        "excursie" to f("excursie", "excursii", "excursia", "excursiile"),
        "atmosferă" to f("atmosferă", "atmosfere", "atmosfera", "atmosferele"),
        "priveliște" to f("priveliște", "priveliști", "priveliștea", "priveliștile"),
        "călătorie" to f("călătorie", "călătorii", "călătoria", "călătoriile"),
        "rucsac" to n("rucsac", "rucsacuri", "rucsacul", "rucsacurile"),
        "cabană" to f("cabană", "cabane", "cabana", "cabanele"),
        "tradiție" to f("tradiție", "tradiții", "tradiția", "tradițiile"),
        "oaspete" to m("oaspete", "oaspeți", "oaspetele", "oaspeții"),
        "țară" to f("țară", "țări", "țara", "țările"),
        "drept" to n("drept", "drepturi", "dreptul", "drepturile"),
        "lege" to f("lege", "legi", "legea", "legile"),
        "cetățenie" to f("cetățenie", "cetățenii", "cetățenia", "cetățeniile"),
        "certificat" to n("certificat", "certificate", "certificatul", "certificatele"),
        "oportunitate" to f("oportunitate", "oportunități", "oportunitatea", "oportunitățile"),
        "echilibru" to n("echilibru", "echilibre", "echilibrul", "echilibrele"),
        "concluzie" to f("concluzie", "concluzii", "concluzia", "concluziile"),
        "perspectivă" to f("perspectivă", "perspective", "perspectiva", "perspectivele"),
        "obstacol" to n("obstacol", "obstacole", "obstacolul", "obstacolele"),
        "capitală" to f("capitală", "capitale", "capitala", "capitalele")
    )

    private val baseOtherWordFormsMap: Map<String, WordForms> = mapOf(
        // Adjectives (decline by gender, number, and definite article)
        "bun" to adj("bun", "bună", "buni", "bune", "bunul", "buna"),
        "ieftin" to adj("ieftin", "ieftină", "ieftini", "ieftine", "ieftinul", "ieftina"),
        "scump" to adj("scump", "scumpă", "scumpi", "scumpe", "scumpul", "scumpa"),
        "urgent" to adj("urgent", "urgentă", "urgenți", "urgente", "urgentul", "urgenta"),
        "picant" to adj("picant", "picantă", "picanți", "picante", "picantul", "picanta"),
        "rezervat" to adj("rezervat", "rezervată", "rezervați", "rezervate", "rezervatul", "rezervata"),
        "cald" to adj("cald", "caldă", "calzi", "calde", "caldul", "calda"),
        "fericit" to adj("fericit", "fericită", "fericiți", "fericite", "fericitul", "fericita"),
        "trist" to adj("trist", "tristă", "triști", "triste", "tristul", "trista"),
        "obosit" to adj("obosit", "obosită", "obosiți", "obosite", "obositul", "obosita"),
        "flămând" to adj("flămând", "flămândă", "flămânzi", "flămânde", "flămândul", "flămânda"),
        "stresat" to adj("stresat", "stresată", "stresați", "stresate", "stresatul", "stresata"),
        "surprins" to adj("surprins", "surprinsă", "surprinși", "surprinse", "surprinsul", "surprinsa"),
        "nervos" to adj("nervos", "nervoasă", "nervoși", "nervoase", "nervosul", "nervoasa"),
        "liniștit" to adj("liniștit", "liniștită", "liniștiți", "liniștite", "liniștitul", "liniștita"),
        "speriat" to adj("speriat", "speriată", "speriați", "speriate", "speriatul", "speriata"),
        "curat" to adj("curat", "curată", "curați", "curate", "curatul", "curata"),
        "murdar" to adj("murdar", "murdară", "murdari", "murdare", "murdarul", "murdara"),
        "stricat" to adj("stricat", "stricată", "stricați", "stricate", "stricatul", "stricata"),
        "pierdut" to adj("pierdut", "pierdută", "pierduți", "pierdute", "pierdutul", "pierduta"),
        "încântat" to adj("încântat", "încântată", "încântați", "încântate", "încântatul", "încântata"),
        "gustos" to adj("gustos", "gustoasă", "gustoși", "gustoase", "gustosul", "gustoasa"),
        "sănătos" to adj("sănătos", "sănătoasă", "sănătoși", "sănătoase", "sănătosul", "sănătoasa"),
        "mare" to adj("mare", "mare", "mari", "mari", "marele", "marea"),
        "mic" to adj("mic", "mică", "mici", "mici", "micul", "mica"),
        "nou" to adj("nou", "nouă", "noi", "noi", "noul", "noua"),
        "vechi" to adj("vechi", "veche", "vechi", "vechi", "vechiul", "vechea"),
        "frumos" to adj("frumos", "frumoasă", "frumoși", "frumoase", "frumosul", "frumoasa"),
        "urât" to adj("urât", "urâtă", "urâți", "urâte", "urâtul", "urâta"),
        "tânăr" to adj("tânăr", "tânără", "tineri", "tinere", "tânărul", "tânăra"),
        "bătrân" to adj("bătrân", "bătrână", "bătrâni", "bătrâne", "bătrânul", "bătrâna"),
        "supărat" to adj("supărat", "supărată", "supărați", "supărate", "supăratul", "supărata"),

        // Verbs (conjugations across singular & plural + past/subjunctive)
        "a fi" to verb("eu sunt, tu ești, el este", "noi suntem, voi sunteți, ei sunt", "am fost • să fie"),
        "a avea" to verb("eu am, tu ai, el are", "noi avem, voi aveți, ei au", "am avut • să aibă"),
        "a face" to verb("eu fac, tu faci, el face", "noi facem, voi faceți, ei fac", "am făcut • să facă"),
        "a merge" to verb("eu merg, tu mergi, el merge", "noi mergem, voi mergeți, ei merg", "am mers • să meargă"),
        "a veni" to verb("eu vin, tu vii, el vine", "noi venim, voi veniți, ei vin", "am venit • să vină"),
        "a lua" to verb("eu iau, tu iei, el ia", "noi luăm, voi luați, ei iau", "am luat • să ia"),
        "a da" to verb("eu dau, tu dai, el dă", "noi dăm, voi dați, ei dau", "am dat • să dea"),
        "a pune" to verb("eu pun, tu pui, el pune", "noi punem, voi puneți, ei pun", "am pus • să pună"),
        "a spune" to verb("eu spun, tu spui, el spune", "noi spunem, voi spuneți, ei spun", "am spus • să spună"),
        "a vedea" to verb("eu văd, tu vezi, el vede", "noi vedem, voi vedeți, ei văd", "am văzut • să vadă"),
        "a auzi" to verb("eu aud, tu auzi, el aude", "noi auzim, voi auziți, ei aud", "am auzit • să audă"),
        "a ști" to verb("eu știu, tu știi, el știe", "noi știm, voi știți, ei știu", "am știut • să știe"),
        "a vorbi" to verb("eu vorbesc, tu vorbești, el vorbește", "noi vorbim, voi vorbiți, ei vorbesc", "am vorbit • să vorbească"),
        "a mânca" to verb("eu mănânc, tu mănânci, el mănâncă", "noi mâncăm, voi mâncați, ei mănâncă", "am mâncat • să mănânce"),
        "a bea" to verb("eu beau, tu bei, el bea", "noi bem, voi beți, ei beau", "am băut • să bea"),
        "a dormi" to verb("eu dorm, tu dormi, el doarme", "noi dormim, voi dormiți, ei dorm", "am dormit • să doarmă"),
        "a lucra" to verb("eu lucrez, tu lucrezi, el lucrează", "noi lucrăm, voi lucrați, ei lucrează", "am lucrat • să lucreze"),
        "a citi" to verb("eu citesc, tu citești, el citește", "noi citim, voi citiți, ei citesc", "am citit • să citească"),
        "a scrie" to verb("eu scriu, tu scrii, el scrie", "noi scriem, voi scrieți, ei scriu", "am scris • să scrie"),
        "a învăța" to verb("eu învăț, tu înveți, el învață", "noi învățăm, voi învățați, ei învață", "am învățat • să învețe"),
        "a locui" to verb("eu locuiesc, tu locuiești, el locuiește", "noi locuim, voi locuiți, ei locuiesc", "am locuit • să locuiască"),
        "a găti" to verb("eu gătesc, tu gătești, el gătește", "noi gătim, voi gătiți, ei gătesc", "am gătit • să gătească"),
        "a spăla" to verb("eu spăl, tu speli, el spală", "noi spălăm, voi spălați, ei spală", "am spălat • să spele"),
        "spăla" to verb("eu spăl, tu speli, el spală", "noi spălăm, voi spălați, ei spală", "am spălat • să spele"),
        "a curăța" to verb("eu curăț, tu cureți, el curăță", "noi curățăm, voi curățați, ei curăță", "am curățat • să curețe"),
        "a cumpăra" to verb("eu cumpăr, tu cumperi, el cumpără", "noi cumpărăm, voi cumpărați, ei cumpără", "am cumpărat • să cumpere"),
        "a plăti" to verb("eu plătesc, tu plătești, el plătește", "noi plătim, voi plătiți, ei plătesc", "am plătit • să plătească"),
        "a deschide" to verb("eu deschid, tu deschizi, el deschide", "noi deschidem, voi deschideți, ei deschid", "am deschis • să deschidă"),
        "a închide" to verb("eu închid, tu închizi, el închide", "noi închidem, voi închideți, ei închid", "am închis • să închidă"),
        "a căuta" to verb("eu caut, tu cauți, el caută", "noi căutăm, voi căutați, ei caută", "am căutat • să caute"),
        "a găsi" to verb("eu găsesc, tu găsești, el găsește", "noi găsim, voi găsiți, ei găsesc", "am găsit • să găsească"),
        "a călători" to verb("eu călătoresc, tu călătorești, el călătorește", "noi călătorim, voi călătoriți, ei călătoresc", "am călătorit • să călătorească"),
        "a trimite" to verb("eu trimit, tu trimiți, el trimite", "noi trimitem, voi trimiteți, ei trimit", "am trimis • să trimită"),
        "a descărca" to verb("eu descarc, tu descarci, el descarcă", "noi descărcăm, voi descărcați, ei descarcă", "am descărcat • să descarce"),
        "a iubi" to verb("eu iubesc, tu iubești, el iubește", "noi iubim, voi iubiți, ei iubesc", "am iubit • să iubească"),
        "a plăcea" to verb("îmi place, îți place, îi place", "ne place / ne plac, vă plac, le plac", "mi-a plăcut • să placă"),
        "a dori" to verb("eu doresc, tu dorești, el dorește", "noi dorim, voi doriți, ei doresc", "am dorit • să dorească"),
        "vreau" to verb("eu vreau, tu vrei, el vrea", "noi vrem, voi vreți, ei vor", "am vrut • să vrea"),
        "am nevoie" to verb("am nevoie, ai nevoie, are nevoie", "avem nevoie, aveți nevoie, au nevoie", "am avut nevoie • să aibă nevoie"),
        "a putea" to verb("eu pot, tu poți, el poate", "noi putem, voi puteți, ei pot", "am putut • să poată"),
        "funcționează" to verb("el/ea funcționează", "ei/ele funcționează", "a funcționat • să funcționeze"),
        "sună" to verb("eu sun, tu suni, el sună", "noi sunăm, voi sunați, ei sună", "am sunat • să sune"),
        "a costa" to verb("el/ea costă", "ei/ele costă", "a costat • să coste"),
        "a economisi" to verb("eu economisesc, tu economisești, el economisește", "noi economisim, voi economisiți, ei economisesc", "am economisit • să economisească"),
        "a vinde" to verb("eu vând, tu vinzi, el vinde", "noi vindem, voi vindeți, ei vând", "am vândut • să vândă"),
        "a alege" to verb("eu aleg, tu alegi, el alege", "noi alegem, voi alegeți, ei aleg", "am ales • să aleagă"),
        "a pleca" to verb("eu plec, tu pleci, el pleacă", "noi plecăm, voi plecați, ei pleacă", "am plecat • să plece"),
        "a ajunge" to verb("eu ajung, tu ajungi, el ajunge", "noi ajungem, voi ajungeți, ei ajung", "am ajuns • să ajungă"),
        "a intra" to verb("eu intru, tu intri, el intră", "noi intrăm, voi intrați, ei intră", "am intrat • să intre"),
        "a ieși" to verb("eu ies, tu ieși, el iese", "noi ieșim, voi ieșiți, ei ies", "am ieșit • să iasă"),
        "a urca" to verb("eu urc, tu urci, el urcă", "noi urcăm, voi urcați, ei urcă", "am urcat • să urce"),
        "a coborî" to verb("eu cobor, tu cobori, el coboară", "noi coborâm, voi coborâți, ei coboară", "am coborât • să coboare"),
        "a sta" to verb("eu stau, tu stai, el stă", "noi stăm, voi stați, ei stau", "am stat • să stea"),
        "a alerga" to verb("eu alerg, tu alergi, el aleargă", "noi alergăm, voi alergați, ei aleargă", "am alergat • să alerge"),
        "a se plimba" to verb("mă plimb, te plimbi, se plimbă", "ne plimbăm, vă plimbați, se plimbă", "m-am plimbat • să se plimbe"),
        "a se întoarce" to verb("mă întorc, te întorci, se întoarce", "ne întoarcem, vă întoarceți, se întorc", "m-am întors • să se întoarcă"),
        "a cânta" to verb("eu cânt, tu cânți, el cântă", "noi cântăm, voi cântați, ei cântă", "am cântat • să cânte"),
        "a dansa" to verb("eu dansez, tu dansezi, el dansează", "noi dansăm, voi dansați, ei dansează", "am dansat • să danseze"),
        "a juca" to verb("eu joc, tu joci, el joacă", "noi jucăm, voi jucați, ei joacă", "am jucat • să joace"),
        "a privi" to verb("eu privesc, tu privești, el privește", "noi privim, voi priviți, ei privesc", "am privit • să privească"),
        "a asculta" to verb("eu ascult, tu asculți, el ascultă", "noi ascultăm, voi ascultați, ei ascultă", "am ascultat • să asculte"),
        "a reuși" to verb("eu reușesc, tu reușești, el reușește", "noi reușim, voi reușiți, ei reușesc", "am reușit • să reușească"),
        "a înțelege" to verb("eu înțeleg, tu înțelegi, el înțelege", "noi înțelegem, voi înțelegeți, ei înțeleg", "am înțeles • să înțeleagă"),
        "a uita" to verb("eu uit, tu uiți, el uită", "noi uităm, voi uitați, ei uită", "am uitat • să uite"),
        "a repeta" to verb("eu repet, tu repeți, el repetă", "noi repetăm, voi repetați, ei repetă", "am repetat • să repete"),
        "a trebui" to verb("trebuie (ед. ч.)", "trebuie (мн. ч.)", "a trebuit • să trebuiască"),
        "a întreba" to verb("eu întreb, tu întrebi, el întreabă", "noi întrebăm, voi întrebați, ei întreabă", "am întrebat • să întrebe"),
        "a răspunde" to verb("eu răspund, tu răspunzi, el răspunde", "noi răspundem, voi răspundeți, ei răspund", "am răspuns • să răspundă"),
        "a ajuta" to verb("eu ajut, tu ajuți, el ajută", "noi ajutăm, voi ajutați, ei ajută", "am ajutat • să ajute"),
        "a începe" to verb("eu încep, tu începi, el începe", "noi începem, voi începeți, ei încep", "am început • să înceapă"),
        "a termina" to verb("eu termin, tu termini, el termină", "noi terminăm, voi terminați, ei termină", "am terminat • să termine"),
        "a gândi" to verb("eu gândesc, tu gândești, el gândește", "noi gândim, voi gândiți, ei gândesc", "am gândit • să gândească"),
        "a crede" to verb("eu cred, tu crezi, el crede", "noi credem, voi credeți, ei cred", "am crezut • să creadă"),

        // Pronouns & Numerals
        "eu" to pron("eu (я)", "noi (мы)", "pe mine, îmi, mie"),
        "tu" to pron("tu (ты)", "voi (вы)", "pe tine, îți, ție"),
        "el" to pron("el (он)", "ei (они, м.)", "pe el, îl, lui"),
        "ea" to pron("ea (она)", "ele (они, ж.)", "pe ea, o, ei"),
        "noi" to pron("eu (я)", "noi (мы)", "pe noi, ne, nouă"),
        "voi" to pron("tu (ты)", "voi (вы)", "pe voi, vă, vouă"),
        "ei" to pron("el / ea", "ei / ele (они)", "pe ei, îi, lor"),
        "unu" to pron("unu (м.) / una (ж.)", "unul / una (с арт.)", "primul / prima", "числ."),
        "doi" to pron("doi (м.) / două (ж., ср.)", "ambii / ambele", "al doilea / a doua", "числ."),
        "trei" to pron("trei (м./ж.)", "toți trei / toate trei", "al treilea / a treia", "числ."),
        "patru" to pron("patru (м./ж.)", "toți patru", "al patrulea / a patra", "числ."),
        "cinci" to pron("cinci (м./ж.)", "toți cinci", "al cincilea / a cincea", "числ."),
        "șase" to pron("șase (м./ж.)", "toți șase", "al șaselea / a șasea", "числ."),
        "șapte" to pron("șapte (м./ж.)", "toți șapte", "al șaptelea / a șaptea", "числ."),
        "opt" to pron("opt (м./ж.)", "toți opt", "al optulea / a opta", "числ."),
        "nouă" to pron("nouă (числ. 9) / nou, nouă (новый)", "noi (новые)", "al nouălea / a noua", "числ."),
        "zece" to pron("zece (10)", "zeci (десятки)", "al zecelea / a zecea", "числ.")
    )

    // Любое прилагательное из AdjectiveFullForms узнаётся и склоняется,
    // даже если его нет в списке выше: достаточно добавить его в один файл.
    private val otherWordFormsMap: Map<String, WordForms> = baseOtherWordFormsMap +
        AdjectiveFullForms.map
            .filterKeys { it !in baseOtherWordFormsMap }
            .mapValues { (_, a) -> adj(a.m.sg, a.f.sg, a.m.pl, a.f.pl, a.m.sgDef, a.f.sgDef) }

    /**
     * Косвенная форма женского рода в ед. ч. — та, что идёт после «unei»
     * (unei case, unei stații, unei cărni). Обычно совпадает с мн. ч.,
     * но не у слов с мн. ч. на -uri и не у неисчисляемых.
     */
    private val femObliqueOverrides = mapOf(
        "carne" to "cărni",
        "mâncare" to "mâncări",
        "vreme" to "vremi",
        "sare" to "sări",
        "muzică" to "muzici",
        "sănătate" to "sănătăți",
        "securitate" to "securități"
    )

    private fun femObliqueSg(baseSg: String, plural: String?): String? {
        femObliqueOverrides[baseSg]?.let { return it }
        if (plural != null && !plural.endsWith("uri")) return plural
        return when {
            baseSg.endsWith("ie") -> baseSg.dropLast(1) + "i"
            baseSg.endsWith("ă") -> baseSg.dropLast(1) + "e"
            baseSg.endsWith("e") -> baseSg
            else -> null
        }
    }

    fun getCaseDeclensions(forms: WordForms): Pair<String, String>? {
        if (forms.kind != "noun") return null
        val baseSg = forms.singular.removePrefix("un ").removePrefix("o ").trim()
        if (baseSg.isEmpty()) return null
        // У сочетаний («apă plată») падеж меняет оба слова — правилами не выводится.
        if (baseSg.contains(' ')) return null
        val isFem = forms.genderRu == "женский род"
        val hasPl = forms.plural.isNotEmpty() && !forms.plural.startsWith("—")
        val hasDefPl = forms.definitePl.isNotEmpty() && !forms.definitePl.startsWith("—")

        val genDatSg = if (isFem) {
            val oblique = femObliqueSg(baseSg, forms.plural.trim().takeIf { hasPl })
            when {
                oblique == null -> ""
                oblique.endsWith("ii") -> oblique.dropLast(1) + "ei"
                else -> oblique + "i"
            }
        } else {
            val defSg = forms.definiteSg.trim()
            when {
                defSg.endsWith("le") -> defSg.dropLast(2) + "lui"
                defSg.endsWith("l") -> defSg + "ui"
                else -> ""
            }
        }

        val genDatPl = if (hasDefPl) {
            val defPl = forms.definitePl.trim()
            when {
                defPl.endsWith("le") -> defPl.dropLast(2) + "lor"
                defPl.endsWith("ii") -> defPl.dropLast(2) + "ilor"
                defPl.endsWith("i") -> defPl + "lor"
                else -> ""
            }
        } else {
            ""
        }

        if (genDatSg.isEmpty() && genDatPl.isEmpty()) return null
        return genDatSg to genDatPl
    }

    /**
     * Таблица существительного для этапа «Слова»: род, без артикля,
     * неопределённый артикль (un / o → niște), определённый артикль
     * и родительный/дательный падеж (unui / unei / unor и -ului / -ei / -lor).
     */
    fun getNounTable(forms: WordForms): NounFullForms? {
        if (forms.kind != "noun") return null
        val singular = forms.singular.trim()
        val countable = singular.startsWith("un ") || singular.startsWith("o ")
        val bareSg = singular.removePrefix("un ").removePrefix("o ").trim()
        if (bareSg.isEmpty()) return null
        fun real(s: String) = s.trim().takeIf { it.isNotEmpty() && !it.startsWith("—") }
        val pl = real(forms.plural)
        val isFem = forms.genderRu == "женский род"
        val multiWord = bareSg.contains(' ')
        val caseForms = getCaseDeclensions(forms)

        val genIndefSg = when {
            !countable || multiWord -> ""
            isFem -> femObliqueSg(bareSg, pl?.takeIf { !it.contains(' ') })?.let { "unei $it" }.orEmpty()
            else -> "unui $bareSg"
        }
        return NounFullForms(
            genderRu = forms.genderRu,
            bareSg = bareSg,
            barePl = pl.orEmpty(),
            indefSg = if (countable) singular else "",
            indefPl = pl?.let { "niște $it" }.orEmpty(),
            defSg = real(forms.definiteSg).orEmpty(),
            defPl = real(forms.definitePl).orEmpty(),
            genIndefSg = genIndefSg,
            genIndefPl = if (pl != null && !multiWord) "unor $pl" else "",
            genDefSg = caseForms?.first.orEmpty(),
            genDefPl = caseForms?.second.orEmpty()
        )
    }

    fun getDeclinedSentenceExamples(
        rawWord: String,
        formsOverride: WordForms? = null
    ): List<Example> {
        val forms = formsOverride ?: getForms(rawWord) ?: return emptyList()
        val results = mutableListOf<Example>()

        when (forms.kind) {
            "noun" -> {
                val baseSg = forms.singular.removePrefix("un ").removePrefix("o ").trim()
                val pl = forms.plural.takeIf { it.isNotEmpty() && !it.startsWith("—") }?.trim()
                val caseForms = getCaseDeclensions(forms)
                val genDatSg = caseForms?.first.orEmpty()
                val genDatPl = caseForms?.second.orEmpty()

                if (!pl.isNullOrEmpty()) {
                    results.add(
                        Example(
                            ro = "${forms.singular.replaceFirstChar { it.uppercase() }} → mai multe $pl.",
                            ru = "Ед. и мн. число: ${forms.singular} → $pl"
                        )
                    )
                }
                if (genDatSg.isNotEmpty() && genDatPl.isNotEmpty()) {
                    results.add(
                        Example(
                            ro = "Aceasta este forma $genDatSg (ед.) și a $genDatPl (мн.).",
                            ru = "Род./Дат. падеж: $genDatSg (ед.) • $genDatPl (мн.)"
                        )
                    )
                } else if (genDatSg.isNotEmpty()) {
                    results.add(
                        Example(
                            ro = "Vorbim despre forma $genDatSg (din «$baseSg»).",
                            ru = "Род./Дат. падеж (ед. ч.): $genDatSg"
                        )
                    )
                }
            }
            "adj" -> {
                val sgForms = forms.singular.split("/").map { it.trim() }.filter { it.isNotEmpty() }
                val plForms = forms.plural.split("/").map { it.trim() }.filter { it.isNotEmpty() }
                val mSg = sgForms.getOrNull(0).orEmpty()
                val fSg = sgForms.getOrNull(1) ?: mSg
                val mPl = plForms.getOrNull(0).orEmpty()
                val fPl = plForms.getOrNull(1) ?: mPl

                if (mSg.isNotEmpty() && fSg.isNotEmpty()) {
                    results.add(
                        Example(
                            ro = "Un loc $mSg și o zi $fSg.",
                            ru = "Согласование по роду (ед. ч.): $mSg (м.р.) • $fSg (ж.р.)"
                        )
                    )
                }
                if (mPl.isNotEmpty() && fPl.isNotEmpty()) {
                    results.add(
                        Example(
                            ro = "Oameni $mPl și lucruri $fPl.",
                            ru = "Множ. число: $mPl (м.р.) • $fPl (ж.р.)"
                        )
                    )
                }
                if (forms.definiteSg.isNotEmpty() && forms.definitePl.isNotEmpty()) {
                    results.add(
                        Example(
                            ro = "${forms.definiteSg.replaceFirstChar { it.uppercase() }} și ${forms.definitePl} sunt aici.",
                            ru = "С определённым артиклем: ${forms.definiteSg} (м.р.) • ${forms.definitePl} (ж.р.)"
                        )
                    )
                }
            }
            "verb" -> {
                val sgList = forms.singular.split(",")
                    .map { it.replace(Regex("\\([^)]*\\)"), "").trim() }
                    .filter { it.isNotEmpty() }
                val plList = forms.plural.split(",")
                    .map { it.replace(Regex("\\([^)]*\\)"), "").trim() }
                    .filter { it.isNotEmpty() }
                val extraParts = forms.definiteSg.split("•")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }

                val sg1 = sgList.getOrNull(0).orEmpty()
                val sg3 = sgList.getOrNull(2) ?: sgList.getOrNull(1) ?: sg1
                val pl1 = plList.getOrNull(0).orEmpty()
                val pl2 = plList.getOrNull(1).orEmpty()
                val past = extraParts.getOrNull(0).orEmpty()
                val subj = extraParts.getOrNull(1).orEmpty()

                if (sg1.isNotEmpty()) {
                    val sent = if (sg3.isNotEmpty() && sg3 != sg1) {
                        "${sg1.replaceFirstChar { it.uppercase() }} acum, iar $sg3 mereu."
                    } else {
                        "Astăzi $sg1 foarte bine."
                    }
                    results.add(
                        Example(
                            ro = sent,
                            ru = "Настоящее время (ед. ч.): ${forms.singular}"
                        )
                    )
                }
                if (pl1.isNotEmpty()) {
                    val sent = if (pl2.isNotEmpty() && pl2 != pl1) {
                        "${pl1.replaceFirstChar { it.uppercase() }} astăzi, iar $pl2 mâine."
                    } else {
                        "${pl1.replaceFirstChar { it.uppercase() }} împreună."
                    }
                    results.add(
                        Example(
                            ro = sent,
                            ru = "Множ. число: ${forms.plural}"
                        )
                    )
                }
                if (past.isNotEmpty() && subj.isNotEmpty()) {
                    results.add(
                        Example(
                            ro = "Ieri $past, iar acum trebuie $subj.",
                            ru = "Прошедшее ($past) и форма с «să» ($subj)"
                        )
                    )
                }
            }
            "pron" -> {
                val sgClean = forms.singular.replace(Regex("\\([^)]*\\)"), "").trim()
                val plClean = forms.plural.replace(Regex("\\([^)]*\\)"), "").trim()
                if (sgClean.isNotEmpty() && plClean.isNotEmpty()) {
                    results.add(
                        Example(
                            ro = "${sgClean.split("/").first().trim().replaceFirstChar { it.uppercase() }} → ${plClean.split("/").first().trim()}.",
                            ru = "Сравнение форм: ${forms.singular} • ${forms.plural}"
                        )
                    )
                }
                if (forms.definiteSg.isNotEmpty()) {
                    results.add(
                        Example(
                            ro = "Forme în context: ${forms.definiteSg}.",
                            ru = "Косвенные / порядковые формы: ${forms.definiteSg}"
                        )
                    )
                }
            }
        }
        return results
    }

    // Reverse lookup for surface forms (nouns + case declensions, adjectives, verbs, pronouns)
    private val surfaceFormLookup: Map<String, Pair<String, WordForms>> by lazy {
        val map = LinkedHashMap<String, Pair<String, WordForms>>()
        for ((key, forms) in nounFormsMap) {
            val baseSg = forms.singular
                .removePrefix("un ")
                .removePrefix("o ")
                .trim()
                .lowercase()
            val caseForms = getCaseDeclensions(forms)
            val candidates = listOf(
                key.lowercase(),
                baseSg,
                forms.plural.lowercase(),
                forms.definiteSg.lowercase(),
                forms.definitePl.lowercase(),
                caseForms?.first?.lowercase().orEmpty(),
                caseForms?.second?.lowercase().orEmpty()
            )
            for (c in candidates) {
                if (c.isBlank() || c.startsWith("—") || c.contains(" ")) continue
                if (!map.containsKey(c)) {
                    map[c] = baseSg to forms
                }
            }
        }
        for ((key, forms) in otherWordFormsMap) {
            val baseLabel = key.lowercase()
            val rawChunks = listOf(
                key,
                forms.singular,
                forms.plural,
                forms.definiteSg,
                forms.definitePl
            )
            for (chunk in rawChunks) {
                val tokens = chunk.lowercase()
                    .replace(Regex("\\([^)]*\\)"), " ")
                    .split(Regex("[,/•\\s]+"))
                for (t in tokens) {
                    val clean = t.trim()
                    if (clean.length < 3 || clean in setOf("eu", "tu", "el", "ea", "noi", "voi", "ei", "ele", "să", "am", "ai", "au", "mă", "te", "se", "ne", "vă", "îmi", "îți", "îi", "le", "pe")) continue
                    if (!map.containsKey(clean)) {
                        map[clean] = baseLabel to forms
                    }
                }
            }
            if (!map.containsKey(baseLabel)) {
                map[baseLabel] = baseLabel to forms
            }
        }
        map
    }

    private val invariantStandaloneWords = setOf(
        "mulțumesc", "bună", "poate", "rău", "bine",
        "cât", "puțin", "mult", "destul", "da", "nu", "salut"
    )

    fun getForms(rawWord: String): WordForms? {
        val cleaned = rawWord.trim().lowercase()
            .removePrefix("un ")
            .removePrefix("o ")
            .removeSuffix(".")
            .removeSuffix("!")
            .removeSuffix("?")
            .trim()
        if (cleaned in invariantStandaloneWords) return null
        return nounFormsMap[cleaned] ?: otherWordFormsMap[cleaned] ?: surfaceFormLookup[cleaned]?.second
    }

    /**
     * Extracts unique Romanian declined/inflected words found in any sentence
     * (matching nouns + case forms, adjectives, verbs, and pronouns).
     */
    fun extractNounsFromSentence(sentence: String, limit: Int = 5): List<Pair<String, WordForms>> {
        if (sentence.isBlank()) return emptyList()
        val seen = HashSet<String>()
        val results = mutableListOf<Pair<String, WordForms>>()
        val tokens = sentence.lowercase()
            .replace("→", " ")
            .split(Regex("[^\\p{L}-]+"))
        for (rawToken in tokens) {
            val token = rawToken.trim('-')
            if (token.length < 2) continue
            val match = surfaceFormLookup[token] ?: continue
            if (seen.add(match.second.singular)) {
                results.add(match.first to match.second)
                if (results.size >= limit) break
            }
        }
        return results
    }
}
