# Уроки 10–16 учебника «Limba – mijloc de integrare socială».
from helpers import *

LESSONS = []

# ---------------------------------------------------------------- Lecția 10
LESSONS.append(L(10, "După cumpărături", "За покупками: a da, a lua, a afla/a intra/a umbla, tot, цены", "A1", "🛒", [
    scene("🛍️", "Новый магазин",
          "Intru în magazin. E o varietate mare de mărfuri.",
          "Я вхожу в магазин. Здесь большое разнообразие товаров.",
          VOC("a afla — узнавать; a costa — стоить; a da — давать; a intra — входить; a lua — брать; "
              "a prefera — предпочитать; a umbla — ходить, бродить; adevăr — правда; ambalaj — упаковка; "
              "băutură — напиток; bomboană — конфета; calitate — качество; cumpărător — покупатель; "
              "cumpărătură — покупка; cutie — коробка; făină — мука; librărie — книжный магазин; marfă — товар; "
              "noutate — новинка, новость; preț — цена; produs — продукт; știre — новость; tren — поезд; "
              "varietate — разнообразие; zahăr — сахар; amabil — любезный; convenabil — выгодный; "
              "delicios — вкусный; ieftin — дешёвый; necesar — необходимый; scump — дорогой; "
              "întâmplător — случайно; tot — весь")),
    scene("💵", "A da и a lua",
          "Dau banii și iau cumpărătura.",
          "Я отдаю деньги и беру покупку.",
          "a da: dau, dai, dă, dăm, dați, dau;\na lua: iau, iei, ia, luăm, luați, iau.\n"
          "Выражения: a da telefon — звонить; a da examen — сдавать экзамен; a lua masa — обедать; "
          "a lua troleibuzul — сесть на троллейбус."),
    gap("🍦", "Форма a lua",
        "Tu ___ o înghețată.", "Ты берёшь мороженое.", ["iei", "iau", "ia", "luați"], "Tu → iei."),
    gap("📞", "Форма a da",
        "El ___ telefon acasă.", "Он звонит домой.", ["dă", "dau", "dai", "dăm"], "El/ea → dă. A da telefon — звонить."),
    scene("💡", "A afla, a intra, a umbla",
          "Aflu întâmplător că nu departe este un magazin nou.",
          "Я случайно узнаю, что недалеко есть новый магазин.",
          "У этих глаголов в 1-м лице ед. ч. -u, во 2-м -i:\n"
          "a afla: aflu, afli, află, aflăm, aflați, află;\n"
          "a intra: intru, intri, intră, intrăm, intrați, intră;\n"
          "a umbla: umblu, umbli, umblă, umblăm, umblați, umblă."),
    gap("🚪", "Форма a intra",
        "Noi ___ în magazin.", "Мы входим в магазин.", ["intrăm", "intru", "intră", "intrați"], "Noi → intrăm."),
    scene("📦", "Весь, вся, все",
          "Toate mărfurile sunt de calitate, dar nu toți vânzătorii sunt amabili.",
          "Все товары качественные, но не все продавцы любезные.",
          "Tot согласуется с существительным:\n• tot (м./ср. ед.): tot orașul, tot timpul;\n"
          "• toată (ж. ед.): toată ziua, toată marfa;\n• toți (м. мн.): toți copiii;\n"
          "• toate (ж./ср. мн.): toate mărfurile, toate prețurile."),
    gap("📅", "Tot, toată, toți, toate",
        "___ ziua studiază la bibliotecă.", "Весь день он занимается в библиотеке.",
        ["Toată", "Tot", "Toți", "Toate"], "Zi — жен. род, ед. ч. → toată ziua."),
    scene("🏷️", "Сколько стоит?",
          "Cât costă ciocolata? — Zece lei. E de calitate bună.",
          "Сколько стоит шоколад? — Десять леев. Он хорошего качества.",
          "Спросить цену:\n• Cât costă o pâine? — Сколько стоит хлеб?\n• La ce preț e acest costum? — Почём этот костюм?\n"
          "• Cum dați fructele? / Cu cât dați? — Почём фрукты? (на рынке)"),
    rec("🌾", "Узнайте смысл",
        "La ce preț e făina? — Trei lei.", "Почём мука? — Три лея.",
        [("Почём мука? — Три лея.", "💰", True), ("Где мука? — На полке.", "📍", False),
         ("Мука хорошая? — Да.", "👍", False), ("Сколько муки? — Три килограмма.", "⚖️", False)],
        "La ce preț…? — «по какой цене…?»"),
    story("story_lectia_10", "După cumpărături", "За покупками", "A1", "🛒",
          "Ascultați textul despre cumpărături.",
          [("Am nevoie de produse. Vreau produse de calitate și în ambalaj frumos.",
            "Мне нужны продукты. Я хочу качественные продукты в красивой упаковке.", "🛍️"),
           ("Aflu că la magazinul de lângă casa mea sunt produse ieftine. Intru.",
            "Я узнаю, что в магазине возле моего дома дешёвые продукты. Захожу.", "🏪"),
           ("E o varietate mare de mărfuri. Toate mărfurile sunt de calitate bună.",
            "Большое разнообразие товаров. Все товары хорошего качества.", "📦"),
           ("Sunt mulți cumpărători. Prețurile sunt convenabile.", "Много покупателей. Цены выгодные.", "👥"),
           ("— Cât costă zahărul? — Cinci lei. — E de calitate? — Da, e din România.",
            "— Сколько стоит сахар? — Пять леев. — Он качественный? — Да, он из Румынии.", "🍬"),
           ("— La ce preț e făina? — Trei lei. Este de la Iași.", "— Почём мука? — Три лея. Она из Ясс.", "🌾"),
           ("— Vreau și o cutie de bomboane. — Poftim. Cincisprezece lei.",
            "— Я хочу ещё коробку конфет. — Пожалуйста. Пятнадцать леев.", "🎁"),
           ("Vânzătorii sunt amabili. Eu iau cumpărătura.", "Продавцы любезные. Я забираю покупку.", "😊")],
          [("Сколько стоит сахар?", ["5 леев", "3 лея", "15 леев", "10 леев"], 0, "«Cât costă zahărul? — Cinci lei»."),
           ("Откуда мука?", ["Из Ясс", "Из Румынии в целом", "Из Украины", "Из Бухареста"], 0, "«Este de la Iași»."),
           ("Какие цены в магазине?", ["Выгодные", "Высокие", "Очень дорогие", "Не сказано"], 0,
            "«Prețurile sunt convenabile»."),
           ("Сколько стоит коробка конфет?", ["15 леев", "5 леев", "50 леев", "13 леев"], 0,
            "«Cincisprezece lei» — 15.")]),
    proverb("Cinstea nu se cumpără.", "Честь не покупается.", "cinste — честь, честность; se cumpără — покупается."),
]))

# ---------------------------------------------------------------- Lecția 11
LESSONS.append(L(11, "La munte", "В горах: глаголы II спряжения, a putea + инфинитив, se poate", "A1", "⛰️", [
    scene("🧳", "Сборы",
          "Familia Ionescu pleacă la munte. Mama aranjează hainele în valiză.",
          "Семья Ионеску едет в горы. Мама укладывает одежду в чемодан.",
          VOC("a apărea — появляться; a aranja — укладывать; a bea — пить; a cădea — падать; "
              "a dispărea — исчезать; a încăpea — помещаться; a înregistra — регистрировать; a mânca — есть; "
              "a pleca — уезжать; a putea — мочь; a rezerva — бронировать; a tăcea — молчать; "
              "a urca — подниматься; a vedea — видеть; aer — воздух; agenție — агентство; "
              "autocar — междугородний автобус; cazare — размещение; cheie — ключ; călătorie — путешествие; "
              "copac — дерево; limbă — язык; loc — место; lună — луна, месяц; munte — гора; nor — облако; "
              "oboseală — усталость; plimbare — прогулка; portbagaj — багажник; recepție — ресепшн; "
              "soare — солнце; somn — сон; stațiune — курорт; traseu — маршрут; valiză — чемодан; "
              "vârf — вершина; adânc — глубокий; curat — чистый; fermecător — очаровательный; "
              "străin — иностранный; repede — быстро; când? — когда?; de ce? — почему?")),
    scene("👀", "Глаголы II спряжения",
          "Ce vezi? — Văd niște munți și un autocar.",
          "Что ты видишь? — Я вижу горы и автобус.",
          "Окончания: -, -i, -e, -em, -eți, -.\n"
          "a vedea: văd, vezi, vede, vedem, vedeți, văd;\n"
          "a apărea: apar, apari, apare, apărem, apăreți, apar (так же a dispărea);\n"
          "a cădea: cad, cazi, cade, cădem, cădeți, cad; a tăcea: tac, taci, tace, tăcem, tăceți, tac;\n"
          "a bea: beau, bei, bea, bem, beți, beau."),
    gap("🍺", "Форма a bea",
        "Turiștii ___ bere.", "Туристы пьют пиво.", ["beau", "bea", "bem", "beți"], "Ei → beau."),
    gap("🌥️", "Форма a dispărea",
        "Soarele ___ după nori.", "Солнце исчезает за облаками.",
        ["dispare", "dispar", "dispari", "dispărem"], "El (soarele) → dispare."),
    gap("🧭", "Форма a vedea",
        "Tu ___ turiștii?", "Ты видишь туристов?", ["vezi", "vede", "văd", "vedeți"], "Tu → vezi (d → z перед i)."),
    scene("🏨", "A putea + инфинитив",
          "Pot rezerva un loc la hotel?",
          "Могу я забронировать место в гостинице?",
          "a putea: pot, poți, poate, putem, puteți, pot + глагол без «a»: pot lucra, putem semna.\n"
          "Se poate…? — Можно…?  Da, se poate. — Да, можно.  Nu se poate. — Нельзя."),
    gap("🖋️", "Форма a putea",
        "Noi ___ semna contractul.", "Мы можем подписать договор.", ["putem", "pot", "poate", "puteți"], "Noi → putem."),
    rec("🚫", "Узнайте смысл",
        "Se poate intra aici? — Nu, nu se poate.", "Можно сюда войти? — Нет, нельзя.",
        [("Можно войти? — Нет, нельзя.", "🚫", True), ("Ты можешь войти? — Нет, не могу.", "🙅", False),
         ("Где вход? — Здесь.", "🚪", False), ("Кто входит? — Никто.", "👤", False)],
        "Se poate + глагол — безличное «можно»."),
    scene("🚌", "Как? Быстро, медленно",
          "Autocarul urcă încet, iar turiștii văd bine munții.",
          "Автобус медленно поднимается, а туристы хорошо видят горы.",
          "Cum? — как? repede (быстро), încet (медленно), bine (хорошо), rău (плохо), atent (внимательно).\n"
          "Cât? — сколько? mult (много), puțin (мало)."),
    story("story_lectia_11", "La munte", "В горах", "A1", "⛰️",
          "Ascultați povestea familiei Ionescu.",
          [("Familia Ionescu pleacă la munte.", "Семья Ионеску едет в горы.", "🏔️"),
           ("Mama aranjează hainele în valiză.", "Мама укладывает одежду в чемодан.", "🧳"),
           ("Tata dă un telefon la agenția de turism și rezervă bilete de călătorie.",
            "Папа звонит в турагентство и бронирует билеты.", "📞"),
           ("Mama rezervă locuri la hotel. Ei pleacă la o stațiune balneară.",
            "Мама бронирует места в гостинице. Они едут на бальнеологический курорт.", "🏨"),
           ("Dimineața soarele apare de după un vârf de munte.", "Утром солнце появляется из-за горной вершины.", "🌄"),
           ("Autocarul urcă în serpentină. Peisajul este fermecător.", "Автобус поднимается по серпантину. Пейзаж очаровательный.", "🚌"),
           ("Iată stațiunea. Dan ia cheia de la recepție.", "Вот и курорт. Дан берёт ключ на ресепшне.", "🔑"),
           ("După cazare familia ia masa. Apoi ei stau la aer curat.", "После заселения семья обедает. Потом они гуляют на свежем воздухе.", "🌲"),
           ("După o plimbare lungă ei cad de oboseală. La aer curat somnul este adânc.",
            "После долгой прогулки они валятся с ног от усталости. На свежем воздухе сон глубокий.", "😴")],
          [("Кто бронирует билеты?", ["Папа", "Мама", "Дан", "Агент"], 0, "«Tata… rezervă bilete de călătorie»."),
           ("Куда едет семья?", ["На бальнеологический курорт в горах", "На море", "В столицу", "К бабушке"], 0,
            "«la o stațiune balneară»."),
           ("Что Дан берёт на ресепшне?", ["Ключ", "Билеты", "Чемодан", "Карту"], 0, "«Dan ia cheia de la recepție»."),
           ("Какой сон на свежем воздухе?", ["Глубокий", "Короткий", "Беспокойный", "Плохой"], 0,
            "«somnul este adânc»: adânc — глубокий.")]),
    proverb("Minte sănătoasă în corp sănătos.", "В здоровом теле — здоровый дух.",
            "minte — ум, разум; corp — тело; sănătos/sănătoasă — здоровый/здоровая."),
]))

# ---------------------------------------------------------------- Lecția 12
LESSONS.append(L(12, "La teatru", "В театре: глаголы III спряжения, тот/та, когда? утром, вечером", "A1", "🎭", [
    scene("🎭", "Любители театра",
          "Radu și Dana sunt mari amatori de teatru.",
          "Раду и Дана — большие любители театра.",
          VOC("a aduce — приносить; a ajunge — добираться; a aplauda — аплодировать; a cere — просить; "
              "a cunoaște — знать (быть знакомым); a duce — нести, отводить; a face — делать; a începe — начинать; "
              "a înțelege — понимать; a merge — идти, ехать; a rămâne — оставаться; a răspunde — отвечать; "
              "a scrie — писать; a spune — говорить; a trece — проходить; amator — любитель; decor — декорация; "
              "lucru — вещь, работа; prieten — друг; propunere — предложение; spectacol — спектакль; "
              "spectator — зритель; acela, aceea — тот, та; fiecare — каждый; interesant — интересный; "
              "astă seară — сегодня вечером; devreme — рано; târziu — поздно; înainte — вперёд; "
              "înapoi — назад; pe jos — пешком; până la — до")),
    scene("🚎", "Глаголы III спряжения",
          "Eu merg cu troleibuzul, iar ei merg cu mașina.",
          "Я еду на троллейбусе, а они едут на машине.",
          "Окончания: -, -i, -e, -em, -eți, - (формы eu и ei совпадают).\n"
          "a merge: merg, mergi, merge, mergem, mergeți, merg;\na face: fac, faci, face, facem, faceți, fac;\n"
          "a spune: spun, spui, spune, spunem, spuneți, spun;\n"
          "a rămâne: rămân, rămâi, rămâne, rămânem, rămâneți, rămân;\n"
          "a scrie: scriu, scrii, scrie, scriem, scrieți, scriu."),
    gap("🤔", "Форма глагола",
        "Eu nu ___ ce spui.", "Я не понимаю, что ты говоришь.",
        ["înțeleg", "înțelege", "înțelegi", "înțelegem"], "Eu → основа без окончания: înțeleg."),
    gap("🎬", "Форма глагола",
        "Spectacolul ___ la ora opt.", "Спектакль начинается в восемь.",
        ["începe", "încep", "începi", "începem"], "El (spectacolul) → începe."),
    gap("🏙️", "Форма глагола",
        "Vara noi ___ în oraș.", "Летом мы остаёмся в городе.",
        ["rămânem", "rămân", "rămâne", "rămâneți"], "Noi → -em: rămânem."),
    scene("👉", "Этот и тот",
          "Care este fratele tău: acesta sau acela?",
          "Который твой брат: этот или тот?",
          "Указательные местоимения удалённости:\n• acela — тот (м./ср.), aceea — та (ж.);\n"
          "• aceia — те (м.), acelea — те (ж./ср.).\nПосле существительного: băiatul acela, fata aceea, trenurile acelea."),
    gap("👩‍🎤", "Тот или та?",
        "Femeia ___ este actriță.", "Та женщина — актриса.", ["aceea", "acela", "aceia", "acelea"],
        "Femeie — жен. род, ед. ч. → aceea."),
    scene("🌅", "Когда?",
          "Dimineața fac gimnastică, ziua sunt la serviciu, iar seara ascult muzică.",
          "Утром я делаю зарядку, днём я на работе, а вечером слушаю музыку.",
          "Când? — когда? dimineața (утром), ziua (днём), seara (вечером);\n"
          "în fiecare zi / dimineață / seară — каждый день / утро / вечер; în fiecare an / lună — каждый год / месяц."),
    rec("🏖️", "Узнайте смысл",
        "Merg în fiecare an la mare.", "Я каждый год езжу на море.",
        [("Я каждый год езжу на море.", "🏖️", True), ("Я сегодня еду на море.", "🚗", False),
         ("Я каждый день хожу на море.", "🌊", False), ("Я год не был на море.", "📅", False)],
        "în fiecare an — каждый год; la mare — на море."),
    tpr("🎟️", "В кассе театра",
        "Luați două bilete și cereți un program!", "Возьмите два билета и попросите программку!",
        [("Взять два билета и программку", "🎟️", True), ("Сдать пальто в гардероб", "🧥", False),
         ("Купить чай в буфете", "☕", False), ("Подняться на балкон", "🪜", False)],
        "a cere — просить: cer, ceri, cere, cerem, cereți, cer."),
    story("story_lectia_12", "Prietenii merg la teatru", "Друзья идут в театр", "A1", "🎭",
          "Ascultați povestea despre teatru.",
          [("Astăzi, după serviciu, Radu și Dana merg la teatru.", "Сегодня после работы Раду и Дана идут в театр.", "🎭"),
           ("În seara asta la Teatrul Național este un spectacol de Ion Luca Caragiale.",
            "Сегодня вечером в Национальном театре спектакль по Иону Луке Караджале.", "🏛️"),
           ("Ei iau troleibuzul numărul zece și merg opt stații.", "Они садятся на троллейбус номер десять и едут восемь остановок.", "🚎"),
           ("— Domnișoară, aveți bilete la spectacolul de astă seară? — Da, avem, dar numai la balcon.",
            "— Девушка, у вас есть билеты на сегодняшний вечерний спектакль? — Да, есть, но только на балкон.", "🎟️"),
           ("Prietenii iau două bilete și cer un program.", "Друзья берут два билета и просят программку.", "📜"),
           ("Ei trec pe la garderobă și intră în sala de spectacole.", "Они заходят в гардероб и входят в зрительный зал.", "🧥"),
           ("Peste zece minute începe spectacolul.", "Через десять минут начинается спектакль.", "⏰"),
           ("În antract prietenii merg la bufet, unde iau un ceai cu biscuiți.",
            "В антракте друзья идут в буфет, где берут чай с печеньем.", "☕"),
           ("Când cade cortina, spectatorii aplaudă.", "Когда опускается занавес, зрители аплодируют.", "👏"),
           ("După spectacol prietenii merg pe jos spre casă. Seara târziu ajung acasă.",
            "После спектакля друзья идут домой пешком. Поздно вечером они добираются домой.", "🌙")],
          [("На каком транспорте едут друзья?", ["На троллейбусе №10", "На автобусе", "На машине", "Пешком"], 0,
            "«Ei iau troleibuzul numărul zece»."),
           ("Где их места?", ["На балконе", "В партере", "В ложе", "В первом ряду"], 0, "«numai la balcon»."),
           ("Что делают друзья в антракте?", ["Пьют чай с печеньем в буфете", "Уходят домой", "Покупают программку", "Звонят домой"], 0,
            "«În antract… iau un ceai cu biscuiți»."),
           ("Как друзья возвращаются домой?", ["Пешком", "На троллейбусе", "На такси", "На машине"], 0,
            "«merg pe jos spre casă»: pe jos — пешком.")]),
    proverb("Orice lucru este bun la timpul său.", "Всякому делу своё время.",
            "orice — любой, всякий; la timpul său — в своё время."),
]))

# ---------------------------------------------------------------- Lecția 13
LESSONS.append(L(13, "În vizită la prieteni", "В гостях: глаголы IV спряжения, числа 20–1000, возраст", "A1", "🍲", [
    scene("🍽️", "У нас гости",
          "Astăzi familia Rotaru are oaspeți. Mama pune masa.",
          "Сегодня у семьи Ротару гости. Мама накрывает на стол.",
          VOC("a auzi — слышать; a coborî — спускаться, выходить (из транспорта); a deveni — становиться; "
              "a dormi — спать; a ieși — выходить; a invita — приглашать; a lua loc — садиться; a ști — знать; "
              "a veni — приходить; ciorbă — чорба (кислый суп); cuțit — нож; cuvânt — слово; farfurie — тарелка; "
              "furculiță — вилка; lingură — ложка; mâncare — еда; oaspete — гость; pahar — стакан, бокал; "
              "poftă — аппетит; sarma — голубец; scară — лестница; tacâm — столовый прибор; vizită — визит; "
              "zgomot — шум; nimic — ничего; cald — тёплый, горячий; gustos — вкусный; rece — холодный; "
              "afară — на улице, наружу; de obicei — обычно; Poftă bună! — Приятного аппетита!; "
              "a pune masa — накрыть на стол")),
    scene("🚶", "Глаголы IV спряжения",
          "Ieși afară? — Da, ies.",
          "Ты выходишь на улицу? — Да, выхожу.",
          "Окончания: -, -i, -e, -im, -iți, -.\n"
          "a dormi: dorm, dormi, doarme, dormim, dormiți, dorm;\na veni: vin, vii, vine, venim, veniți, vin;\n"
          "a ști: știu, știi, știe, știm, știți, știu;\na auzi: aud, auzi, aude, auzim, auziți, aud;\n"
          "a ieși: ies, ieși, iese, ieșim, ieșiți, ies."),
    gap("🚪", "Форма a veni",
        "Radu ___ în vizită.", "Раду приходит в гости.", ["vine", "vin", "vii", "venim"], "El → vine."),
    gap("😴", "Форма a dormi",
        "Copilul ___ bine.", "Ребёнок хорошо спит.", ["doarme", "dorm", "dormi", "dormim"],
        "El → doarme (o → oa под ударением)."),
    gap("📖", "Форма a ști",
        "Voi ___ lecția?", "Вы знаете урок?", ["știți", "știm", "știe", "știu"], "Voi → știți."),
    scene("🪜", "Глагол a coborî",
          "Oaspeții coboară din mașină și urcă scările.",
          "Гости выходят из машины и поднимаются по лестнице.",
          "Глаголы на -î: a coborî — cobor, cobori, coboară, coborâm, coborâți, coboară.\n"
          "Cobor la universitate — я выхожу (из транспорта) у университета."),
    scene("💯", "Числа 20–1000",
          "Douăzeci de copaci, o sută de creioane, două mii de lei.",
          "Двадцать деревьев, сто карандашей, две тысячи леев.",
          "20 douăzeci, 30 treizeci, 40 patruzeci, 50 cincizeci, 60 șaizeci, 70 șaptezeci, 80 optzeci, 90 nouăzeci;\n"
          "21 douăzeci și unu, 34 treizeci și patru; 100 o sută, 200 două sute; 1000 o mie, 2000 două mii.\n"
          "Важно: от 20 и выше между числом и словом ставится «de»: zece elevi, но douăzeci de elevi."),
    gap("🧑‍🎓", "Нужно ли «de»?",
        "În sală sunt treizeci ___ elevi.", "В зале тридцать учеников.",
        ["de", "și", "cu", "la"], "После чисел от 20 — «de»: treizeci de elevi."),
    scene("🎂", "Возраст",
          "Câți ani ai? — Am douăzeci și unu de ani.",
          "Сколько тебе лет? — Мне двадцать один год.",
          "Возраст выражается глаголом a avea: Câți ani ai/aveți/are? — Am 20 de ani. Are 60 de ani.\n"
          "До 19 — без de: Am nouăsprezece ani."),
    rec("👴", "Сколько лет?",
        "Bunicul meu are șaptezeci și cinci de ani.", "Моему дедушке семьдесят пять лет.",
        [("75 лет", "👴", True), ("57 лет", "🧔", False), ("70 лет", "👨‍🦳", False), ("65 лет", "👨", False)],
        "șaptezeci — 70, cinci — 5: 70 + 5 = 75."),
    story("story_lectia_13", "Astăzi avem oaspeți", "Сегодня у нас гости", "A1", "🍲",
          "Ascultați povestea despre oaspeți.",
          [("Astăzi familia Rotaru are oaspeți.", "Сегодня у семьи Ротару гости.", "🏠"),
           ("În vizită la ei vine Radu cu doi prieteni din Paris.", "К ним в гости приходит Раду с двумя друзьями из Парижа.", "🗼"),
           ("Mama pune masa. Ea are nevoie de ajutor.", "Мама накрывает на стол. Ей нужна помощь.", "🍽️"),
           ("De obicei, Dan aduce tacâmurile: farfurii, pahare, linguri, furculițe și cuțite.",
            "Обычно Дан приносит приборы: тарелки, бокалы, ложки, вилки и ножи.", "🍴"),
           ("Oaspeții coboară din mașină, urcă scările și iau loc la masă.",
            "Гости выходят из машины, поднимаются по лестнице и садятся за стол.", "🚗"),
           ("Împreună cu oaspeții sunt șapte persoane.", "Вместе с гостями — семь человек.", "👥"),
           ("La masă au sarmale, plăcinte și vin roșu. Totul este cald și gustos.",
            "На столе голубцы, пироги и красное вино. Всё горячее и вкусное.", "🥟"),
           ("Oaspeții mănâncă cu poftă.", "Гости едят с аппетитом.", "😋"),
           ("După masă ei ies la plimbare în parcul din centru.", "После обеда они выходят на прогулку в парк в центре.", "🌳"),
           ("În drum spre parc trec pe lângă monumentul lui Ștefan cel Mare.",
            "По дороге в парк они проходят мимо памятника Штефану Великому.", "🗿")],
          [("Откуда друзья Раду?", ["Из Парижа", "Из Бухареста", "Из Рима", "Из Ясс"], 0, "«doi prieteni din Paris»."),
           ("Что приносит Дан?", ["Столовые приборы", "Еду", "Вино", "Цветы"], 0, "«Dan aduce tacâmurile»."),
           ("Сколько человек за столом?", ["Семь", "Пять", "Шесть", "Восемь"], 0, "«sunt șapte persoane»."),
           ("Куда все идут после обеда?", ["В парк в центре", "В театр", "Домой к Раду", "В музей"], 0,
            "«ies la plimbare în parcul din centru».")]),
    proverb("Mâncăm pentru a trăi, nu trăim pentru a mânca.", "Мы едим, чтобы жить, а не живём, чтобы есть.",
            "pentru a + глагол — «чтобы…»."),
]))

# ---------------------------------------------------------------- Lecția 14
LESSONS.append(L(14, "Lecturi pentru suflet", "Чтение для души: глаголы IV спряжения с суффиксом -esc, длительность", "A1", "📚", [
    scene("📖", "Отдых для души",
          "Când obosesc, am nevoie de odihnă pentru suflet.",
          "Когда я устаю, мне нужен отдых для души.",
          VOC("a citi — читать; a construi — строить; a folosi — использовать; a găsi — находить; "
              "a gândi — думать; a glumi — шутить; a greși — ошибаться; a hotărî — решать; "
              "a lipsi — отсутствовать; a locui — жить; a mulțumi — благодарить; a munci — трудиться; "
              "a obosi — уставать; a primi — получать; a răsfoi — листать; a vorbi — говорить; capitală — столица; "
              "cetățean — гражданин; chestiune — вопрос; dispoziție — настроение; eveniment — событие; "
              "lectură — чтение; liniște — тишина; odihnă — отдых; plăcere — удовольствие; poezie — поэзия; "
              "proză — проза; suflet — душа; știință — наука; viitor — будущее; cineva — кто-то; ceva — что-то; "
              "atunci — тогда; deja — уже; încă — ещё; niciodată — никогда; totdeauna — всегда; "
              "românește — по-румынски; rusește — по-русски")),
    scene("📰", "Глаголы с суффиксом -esc",
          "Citesc presa în fiecare dimineață.",
          "Я читаю прессу каждое утро.",
          "Суффикс -esc/-ești/-ește в ед. ч. и в 3-м лице мн. ч.:\n"
          "a citi: citesc, citești, citește, citim, citiți, citesc;\n"
          "a răsfoi: răsfoiesc, răsfoiești, răsfoiește, răsfoim, răsfoiți, răsfoiesc;\n"
          "a hotărî: hotărăsc, hotărăști, hotărăște, hotărâm, hotărâți, hotărăsc.\n"
          "Так же: a vorbi, a primi, a găsi, a greși, a munci, a obosi, a folosi."),
    gap("✉️", "Форма глагола",
        "El ___ o scrisoare.", "Он получает письмо.", ["primește", "primesc", "primești", "primim"], "El → -ește."),
    gap("✅", "Форма глагола",
        "Tu nu ___ niciodată.", "Ты никогда не ошибаешься.", ["greșești", "greșesc", "greșește", "greșim"],
        "Tu → -ești. Niciodată требует отрицания nu: nu greșești niciodată."),
    gap("🗣️", "Форма глагола",
        "Noi ___ românește.", "Мы говорим по-румынски.", ["vorbim", "vorbesc", "vorbește", "vorbiți"],
        "Noi → -im, без суффикса."),
    scene("⏳", "Как долго?",
          "Ion muncește toată luna, iar cursanții învață tot anul.",
          "Ион трудится весь месяц, а слушатели учатся весь год.",
          "Cât timp? — сколько времени? mult, puțin, totdeauna (всегда), toată ziua, toată luna, tot anul.\n"
          "încă — ещё; deja — уже: Copilul este încă mic. — Copilul este deja mare."),
    rec("🧒", "Узнайте смысл",
        "Copilul este încă mic.", "Ребёнок ещё маленький.",
        [("Ребёнок ещё маленький.", "🧒", True), ("Ребёнок уже большой.", "🧑", False),
         ("Ребёнок всегда маленький.", "👶", False), ("Ребёнок снова маленький.", "🔄", False)],
        "încă — ещё; deja — уже."),
    rec("🎯", "Узнайте смысл",
        "El nu greșește niciodată.", "Он никогда не ошибается.",
        [("Он никогда не ошибается.", "🎯", True), ("Он всегда ошибается.", "❌", False),
         ("Он иногда ошибается.", "🤷", False), ("Он ещё не ошибся.", "⏳", False)],
        "Двойное отрицание нормально для румынского: nu … niciodată, nu … nimic."),
    tpr("📒", "Просьба библиотекаря",
        "Răsfoiți revista, vă rog!", "Полистайте, пожалуйста, журнал!",
        [("Полистать журнал", "📒", True), ("Прочитать книгу вслух", "📖", False),
         ("Написать письмо", "✉️", False), ("Закрыть словарь", "📕", False)],
        "a răsfoi — листать (журнал, альбом), a citi — читать."),
    rep("🏛️", "В библиотеке",
        "Vreau o carte de poezii în limba română. — Iată o carte de Mihai Eminescu.",
        "Я хочу книгу стихов на румынском языке. — Вот книга Михая Эминеску.",
        "Михай Эминеску — великий румынский поэт. Ответ на «Mulțumesc» — «Cu plăcere»."),
    story("story_lectia_14", "Lecturi pentru suflet", "Чтение для души", "A1", "📚",
          "Ascultați textul despre lectură.",
          [("Când obosesc, am nevoie de odihnă pentru suflet. Găsesc odihna în lectură.",
            "Когда я устаю, мне нужен отдых для души. Я нахожу отдых в чтении.", "📖"),
           ("Pentru suflet prefer o carte bună de poezie sau de proză.", "Для души я предпочитаю хорошую книгу стихов или прозы.", "📚"),
           ("Sunt zile când sufletul cere proză. Atunci citesc din Mihail Sadoveanu sau Liviu Rebreanu.",
            "Бывают дни, когда душа просит прозы. Тогда я читаю Михаила Садовяну или Ливиу Ребряну.", "📘"),
           ("Citesc și românește, și rusește: Tolstoi, Cehov.", "Я читаю и по-румынски, и по-русски: Толстого, Чехова.", "🌍"),
           ("Sunt zile când sufletul vrea poezie: atunci citesc din Mihai Eminescu.",
            "Бывают дни, когда душа хочет поэзии: тогда я читаю Михая Эминеску.", "🌙"),
           ("Din ziare aflu știrile și totdeauna sunt un om informat.", "Из газет я узнаю новости и всегда в курсе событий.", "📰"),
           ("Din reviste aflu multe lucruri noi din știință și tehnică.", "Из журналов я узнаю много нового о науке и технике.", "🔬"),
           ("Citesc mult și învăț multe cuvinte noi. Învăț totdeauna.",
            "Я много читаю и учу много новых слов. Я учусь всегда.", "✨")],
          [("Где рассказчик находит отдых для души?", ["В чтении", "В спорте", "В путешествиях", "В музыке"], 0,
            "«Găsesc odihna în lectură»."),
           ("Кого рассказчик читает, когда душа хочет поэзии?", ["Эминеску", "Чехова", "Садовяну", "Толстого"], 0,
            "«atunci citesc din Mihai Eminescu»."),
           ("Откуда он узнаёт новости?", ["Из газет", "Из журналов", "Из книг", "По телевизору"], 0,
            "«Din ziare aflu știrile»."),
           ("На каких языках он читает?", ["На румынском и русском", "Только на румынском", "На английском", "На французском"], 0,
            "«Citesc și românește, și rusește».")]),
    proverb("Gusturile nu se discută.", "О вкусах не спорят.", "gust — вкус; a discuta — обсуждать."),
]))

# ---------------------------------------------------------------- Lecția 15
LESSONS.append(L(15, "O întâlnire de afaceri", "Деловая встреча: личные местоимения в винительном падеже (меня, тебя, его…)", "A1", "🤝", [
    scene("🏦", "Деловая встреча",
          "Dan are o întâlnire de afaceri cu o doamnă pe care n-o cunoaște.",
          "У Дана деловая встреча с дамой, которую он не знает.",
          VOC("a admira — любоваться; a ajuta — помогать; a anunța — сообщать; a aștepta — ждать; a căuta — искать; "
              "a chema — звать; a crede — верить, думать; a cumpăra — покупать; a întâlni — встречать; "
              "a întâmpina — встречать (прибывающих); a lăuda — хвалить; a observa — замечать; "
              "a recunoaște — узнавать; a vinde — продавать; afacere — дело, бизнес; domeniu — область; "
              "întâlnire — встреча; înțelegere — соглашение; om — человек; câțiva, câteva — несколько; "
              "orice — что угодно, любой; oricine — кто угодно; pe cine? — кого?; pe cineva — кого-то; "
              "calm — спокойный; important — важный; altfel — иначе; așa — так; reciproc — взаимный")),
    scene("👂", "Меня, тебя, его…",
          "Tu mă asculți? — Da, te ascult cu mare atenție.",
          "Ты меня слушаешь? — Да, я слушаю тебя очень внимательно.",
          "Краткие формы (перед глаголом): mă — меня, te — тебя, îl — его, o — её,\n"
          "ne — нас, vă — вас, îi — их (м.), le — их (ж.).\n"
          "Полные формы для выделения: pe mine, pe tine, pe el, pe ea, pe noi, pe voi, pe ei, pe ele.\n"
          "Pe mine mă cheamă Ana. — Меня зовут Ана."),
    gap("👧", "Выберите местоимение",
        "Pe ea ___ cheamă Lina.", "Её зовут Лина.", ["o", "îl", "le", "îi"], "Pe ea → o."),
    gap("👦", "Выберите местоимение",
        "Pe băiatul meu ___ cheamă Petru.", "Моего сына зовут Петру.", ["îl", "o", "îi", "le"],
        "Băiat — муж. род, ед. ч. → îl."),
    gap("👭", "Выберите местоимение",
        "Pe ele nu ___ aștept.", "Их (девушек) я не жду.", ["le", "îi", "o", "vă"], "Pe ele → le."),
    scene("🙅", "Отрицание с местоимением",
          "O căutați pe Elena? — N-o caut pe Elena, îl caut pe Dan.",
          "Вы ищете Елену? — Я ищу не Елену, я ищу Дана.",
          "С отрицанием формы сливаются: nu + îl = nu-l; nu + o = n-o; nu + îi = nu-i;\n"
          "nu mă, nu te, nu ne, nu vă, nu le — без изменений."),
    rec("⌛", "Узнайте смысл",
        "Nu-l aștept, e târziu.", "Я его не жду, уже поздно.",
        [("Я его не жду, уже поздно.", "⌛", True), ("Я её не жду, уже поздно.", "👩", False),
         ("Он меня не ждёт, уже поздно.", "🙋", False), ("Я их не жду, ещё рано.", "👥", False)],
        "nu-l = nu + îl — «его не»."),
    rec("☎️", "Узнайте смысл",
        "Te caută un bărbat la telefon.", "Тебя к телефону спрашивает мужчина.",
        [("Тебя к телефону спрашивает мужчина.", "☎️", True), ("Ты ищешь мужчину по телефону.", "🔎", False),
         ("Мужчина звонит мне.", "📱", False), ("Мужчина ищет телефон.", "📵", False)],
        "te — тебя. Подлежащее (un bărbat) может стоять после глагола."),
    scene("⚖️", "Прав или не прав",
          "Aveți dreptate. — Nu, cred că greșesc.",
          "Вы правы. — Нет, думаю, я ошибаюсь.",
          "a avea dreptate — быть правым: Tu ai dreptate. El n-are dreptate.\n"
          "Sunt de acord. — Я согласен. Cred că greșiți. — Думаю, вы ошибаетесь."),
    rec("🤨", "Узнайте смысл",
        "Cred că nu aveți dreptate.", "Думаю, вы неправы.",
        [("Думаю, вы неправы.", "🤨", True), ("Думаю, вы правы.", "👍", False),
         ("Верю, что вы честный.", "🤝", False), ("У вас нет такого права.", "📜", False)],
        "Dreptate — правота (не «право»: «право» — drept)."),
    story("story_lectia_15", "O întâlnire de afaceri", "Деловая встреча", "A1", "🤝",
          "Ascultați povestea despre o întâlnire.",
          [("Ana Grigorescu este un specialist bun. Acum ea este o femeie de afaceri.",
            "Ана Григореску — хороший специалист. Сейчас она бизнес-леди.", "👩‍💼"),
           ("Ea are o librărie. Ea cumpără cărți la un preț convenabil și le vinde.",
            "У неё книжный магазин. Она покупает книги по выгодной цене и продаёт их.", "📚"),
           ("Dan Vasilescu lucrează la o firmă care vinde cărți.", "Дан Василеску работает в фирме, которая продаёт книги.", "🏢"),
           ("Este ora nouă și patruzeci și cinci. Lângă Banca Națională stă un bărbat înalt.",
            "Девять сорок пять. Возле Национального банка стоит высокий мужчина.", "🏦"),
           ("Are în mână un ziar. Privește la ceas. Așteaptă pe cineva.",
            "У него в руке газета. Он смотрит на часы. Он кого-то ждёт.", "⌚"),
           ("El are o întâlnire cu o doamnă pe care n-o cunoaște.", "У него встреча с дамой, которую он не знает.", "❓"),
           ("Spre el vine o doamnă, dar el n-o observă.", "К нему идёт дама, но он её не замечает.", "🚶‍♀️"),
           ("— Cum o cheamă? — Ana Grigorescu. — Pe mine mă cheamă Ana și eu sunt Grigorescu!",
            "— Как её зовут? — Ана Григореску. — Меня зовут Ана, и я Григореску!", "😄"),
           ("E colega lui de școală. Acum ei au o afacere convenabilă.",
            "Это его школьная подруга. Теперь у них выгодное совместное дело.", "🤝")],
          [("Чем занимается Ана?", ["У неё книжный магазин", "Она работает в банке", "Она учительница", "Она журналист"], 0,
            "«Ea are o librărie»."),
           ("Во сколько встреча?", ["В 9:45", "В 9:00", "В 10:45", "В 8:45"], 0, "«ora nouă și patruzeci și cinci»."),
           ("Где ждёт Дан?", ["Возле Национального банка", "В кафе", "В книжном магазине", "На вокзале"], 0,
            "«Lângă Banca Națională»."),
           ("Кем оказалась дама?", ["Его школьной подругой", "Его сестрой", "Его начальницей", "Незнакомкой"], 0,
            "«E colega lui de școală».")]),
    proverb("Învață în tinerețe, ca să știi la bătrânețe.", "Учись в молодости, чтобы знать в старости.",
            "tinerețe — молодость, bătrânețe — старость; ca să — чтобы."),
]))

# ---------------------------------------------------------------- Lecția 16
LESSONS.append(L(16, "Caut un prieten", "Ищу друга: винительный падеж с pe, предлоги, как часто?", "A1", "🫂", [
    scene("🫂", "Настоящая дружба",
          "Consider că prietenia adevărată este o relație frumoasă.",
          "Я считаю, что настоящая дружба — это прекрасные отношения.",
          VOC("a accepta — принимать; a apăra — защищать; a aprecia — ценить; a certa — ругать; "
              "a conduce — вести, провожать; a considera — считать; a contrazice — возражать; "
              "a convinge — убеждать; a păstra — хранить; a prețui — ценить; a stima — уважать; "
              "a susține — поддерживать; artă — искусство; domiciliu — место жительства; drum — дорога; "
              "experiență — опыт; prietenie — дружба; relație — отношения; sentiment — чувство; stimă — уважение; "
              "des, deseori, adesea — часто; rar — редко; uneori — иногда; zilnic — ежедневно; "
              "lunar — ежемесячно; anual — ежегодно; adevărat — настоящий; fals — фальшивый; sincer — искренний; "
              "singur — один; trainic — прочный; alături de — рядом с; aproape de — близко к; "
              "în loc de — вместо; la nevoie — в беде")),
    scene("👁️", "Кого? Что?",
          "Văd un copac. Văd un student. Îl văd pe prietenul meu.",
          "Я вижу дерево. Я вижу студента. Я вижу своего друга.",
          "Винительный падеж (прямое дополнение):\n• предметы — без предлога: Văd (ce?) un munte.\n"
          "• незнакомые люди — можно с pe: Aștept pe un student.\n"
          "• знакомые люди и имена — pe + повтор местоимением: Îl contrazic pe Radu. O stimez pe Rodica. "
          "Le întreb pe colegele voastre."),
    gap("🔎", "Выберите местоимение",
        "___ caut pe prietenul tău.", "Я ищу твоего друга.", ["Îl", "O", "Le", "Îi"],
        "Prietenul — муж. род, ед. ч. → îl … pe prietenul."),
    gap("👩", "Выберите предлог",
        "O așteptăm ___ mama.", "Мы ждём маму.", ["pe", "la", "cu", "de"], "Знакомое лицо в вин. падеже — с pe."),
    scene("🎭", "Предлоги с винительным",
          "Merg la teatru cu prietenul meu. Fără prieteni este greu.",
          "Я иду в театр со своим другом. Без друзей тяжело.",
          "pe (кого), la (к, в), fără (без), după (за, после), cu (с), de (о, от), despre (о):\n"
          "Mama vine după copil. — Мама приходит за ребёнком.\nAm nevoie de un prieten bun.\n"
          "Составные: alături de (рядом с), aproape de (близко к), în loc de (вместо)."),
    rec("📰", "Узнайте смысл",
        "În loc de un ziar, el ia o revistă.", "Вместо газеты он берёт журнал.",
        [("Вместо газеты он берёт журнал.", "📰", True), ("Кроме газеты он берёт журнал.", "➕", False),
         ("Рядом с газетой лежит журнал.", "📎", False), ("Он берёт газету и журнал.", "🗞️", False)],
        "în loc de — вместо."),
    gap("🏛️", "Выберите предлог",
        "Casa este aproape ___ universitate.", "Дом находится близко к университету.",
        ["de", "la", "cu", "pe"], "aproape de — близко к."),
    scene("📆", "Как часто?",
          "Vorbesc rar cu managerul, dar merg deseori la teatru cu prietenul meu.",
          "Я редко разговариваю с менеджером, но часто хожу в театр со своим другом.",
          "Cât de des? — Как часто? rar (редко), uneori (иногда), des / deseori (часто), "
          "zilnic (ежедневно), lunar (ежемесячно), anual (ежегодно), periodic (периодически)."),
    rec("🗓️", "Узнайте смысл",
        "Managerul organizează ședințe lunar.", "Менеджер проводит совещания каждый месяц.",
        [("Менеджер проводит совещания каждый месяц.", "🗓️", True),
         ("Менеджер проводит совещания каждый день.", "📅", False),
         ("Менеджер проводит совещания раз в год.", "🎆", False),
         ("Менеджер редко проводит совещания.", "🐢", False)],
        "lunar — ежемесячно (от lună — месяц), zilnic — от zi, anual — от an."),
    rep("🗣️", "Скажите вслух",
        "Alături de un prieten bun este bine.", "Рядом с хорошим другом — хорошо.",
        "alături de — рядом с (о поддержке, близости)."),
    story("story_lectia_16", "Îl caut pe prietenul meu", "Ищу своего друга", "A1", "🫂",
          "Ascultați textul despre prietenie.",
          [("Consider că prietenia adevărată este o relație frumoasă.", "Я считаю, что настоящая дружба — прекрасные отношения.", "💛"),
           ("Apreciez mult sentimentul acesta.", "Я очень ценю это чувство.", "🤍"),
           ("Colegul meu de serviciu este un asemenea prieten. Este redactor la un ziar.",
            "Мой коллега по работе — именно такой друг. Он редактор в газете.", "📰"),
           ("Deseori am nevoie de ajutorul lui. El este un om bun la suflet.",
            "Мне часто нужна его помощь. Он человек с добрым сердцем.", "🤝"),
           ("În seara aceasta mergem cu soția la spectacolul «Îl caut pe prietenul meu».",
            "Сегодня вечером мы с женой идём на спектакль «Ищу своего друга».", "🎭"),
           ("Este un spectacol despre doi prieteni vechi.", "Это спектакль о двух старых друзьях.", "👬"),
           ("Stima lor este reciprocă. Fiecare îl ajută pe prietenul său.",
            "Их уважение взаимно. Каждый помогает своему другу.", "🫶"),
           ("Actorii sunt talentați, spectatorii apreciază mult spectacolul.",
            "Актёры талантливые, зрители высоко ценят спектакль.", "🌟"),
           ("Ei îi aplaudă pe actori și pe regizor.", "Они аплодируют актёрам и режиссёру.", "👏")],
          [("Кем работает друг рассказчика?", ["Редактором газеты", "Актёром", "Режиссёром", "Менеджером"], 0,
            "«Este redactor la un ziar»."),
           ("Куда рассказчик идёт сегодня вечером?", ["На спектакль с женой", "К другу в гости", "В редакцию", "В кино"], 0,
            "«mergem cu soția la spectacolul…»."),
           ("О чём спектакль?", ["О двух старых друзьях", "О семье", "О работе в газете", "О путешествии"], 0,
            "«despre doi prieteni vechi»."),
           ("Каково уважение героев друг к другу?", ["Взаимное", "Фальшивое", "Слабое", "Одностороннее"], 0,
            "«Stima lor este reciprocă».")]),
    proverb("Prietenul adevărat la nevoie se cunoaște.", "Друг познаётся в беде.",
            "la nevoie — в нужде, в беде; se cunoaște — познаётся."),
]))
