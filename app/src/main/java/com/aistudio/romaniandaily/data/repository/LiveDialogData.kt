package com.aistudio.romaniandaily.data.repository

/** Вариант ответа ученика. */
data class LiveReply(val ro: String, val ru: String, private val tr: String = "") {
    val transcription: String get() = tr.ifEmpty { RomanianTranscriber.transcribe(ro) }
}

/**
 * Один обмен репликами: собеседник говорит [partnerRo], ученик отвечает сам.
 * [must] — смысловые группы ответа: из каждой группы в ответе должно быть хотя бы одно слово
 * (начала слов без диакритики; слова до 3 букв совпадают целиком, если нет «*» в конце).
 * Если групп нет, ответ сравнивается только с образцами.
 */
data class LiveTurn(
    val partnerRo: String,
    val partnerRu: String,
    val goalRu: String,
    val replies: List<LiveReply>,
    val must: List<List<String>> = emptyList(),
    private val partnerTr: String = ""
) {
    val partnerTranscription: String get() = partnerTr.ifEmpty { RomanianTranscriber.transcribe(partnerRo) }
}

data class LiveDialog(
    val id: String,
    val topicId: String,
    val icon: String,
    val titleRu: String,
    val titleRo: String,
    val descriptionRu: String,
    val partnerName: String,
    val turns: List<LiveTurn>,
    /** Последняя реплика собеседника, если она есть. */
    val closingRo: String = "",
    val closingRu: String = ""
)

data class LiveTopic(val id: String, val icon: String, val titleRu: String, val titleRo: String, val descriptionRu: String)

/** [answers] — строки вида «румынский = перевод»; [must] — «слово|слово; слово». */
internal fun liveTurn(ro: String, ru: String, goal: String, must: String, vararg answers: String) = LiveTurn(
    partnerRo = ro,
    partnerRu = ru,
    goalRu = goal,
    replies = answers.map { LiveReply(it.substringBefore(" = "), it.substringAfter(" = ")) },
    must = must.split(';').map { g -> g.split('|').map { it.trim() }.filter { it.isNotEmpty() } }.filter { it.isNotEmpty() }
)

/** Большая тема «Общение в жизни»: диалоги, в которых ученик пишет ответы сам. */
object LiveDialogData {
    const val TOPIC_SHOP = "shop"
    const val TOPIC_COURIER = "courier"
    const val TOPIC_DOCTOR = "doctor"
    const val TOPIC_PHARMACY = "pharmacy"
    const val TOPIC_BANK = "bank"
    const val TOPIC_POST = "post"
    const val TOPIC_OTHER = "other"

    val topics = listOf(
        LiveTopic(TOPIC_SHOP, "🛒", "В магазине с продавцом", "La magazin", "Найти товар, взвесить, примерить, заплатить, вернуть."),
        LiveTopic(TOPIC_COURIER, "📦", "С курьером", "Cu curierul", "Звонок, адрес, оплата, перенос доставки, проблемы с посылкой."),
        LiveTopic(TOPIC_DOCTOR, "🩺", "У врача", "La medic", "Запись, симптомы, анализы, стоматолог, педиатр, звонок 112."),
        LiveTopic(TOPIC_PHARMACY, "💊", "В аптеке", "La farmacie", "Рецепт, лекарства без рецепта, как принимать, аналоги."),
        LiveTopic(TOPIC_BANK, "🏦", "В банке", "La bancă", "Счёт, карта, банкомат, перевод, обмен валюты, звонок мошенника."),
        LiveTopic(TOPIC_POST, "📮", "На почте", "La poștă", "Письма, посылки, извещение, марки, оплата счетов.")
    )

    private val shop = listOf(
        LiveDialog(
            "shop_find", TOPIC_SHOP, "🔎", "Найти товар", "Caut un produs",
            "Спросить у продавца, где лежит товар, и уточнить детали.", "Vânzătoare",
            listOf(
                liveTurn("Bună ziua! Vă pot ajuta?", "Добрый день! Вам помочь?",
                    "Поздоровайтесь и скажите, что ищете молоко.", "caut|gasesc|unde|nevoie; lapte",
                    "Bună ziua! Caut laptele. = Добрый день! Я ищу молоко.",
                    "Bună ziua! Unde găsesc laptele, vă rog? = Добрый день! Где найти молоко, пожалуйста?",
                    "Da, vă rog. Unde este laptele? = Да, пожалуйста. Где молоко?",
                    "Bună ziua! Am nevoie de lapte. = Добрый день! Мне нужно молоко."),
                liveTurn("Laptele este la raionul trei, lângă iaurturi.", "Молоко в третьем отделе, рядом с йогуртами.",
                    "Вы не расслышали. Попросите повторить или говорить медленнее.", "repeta|rar|inca o data|inteles|inteleg|auzit",
                    "Puteți repeta, vă rog? = Можете повторить, пожалуйста?",
                    "Scuzați-mă, nu am înțeles. = Извините, я не понял(а).",
                    "Mai rar, vă rog. = Помедленнее, пожалуйста.",
                    "Încă o dată, vă rog. = Ещё раз, пожалуйста."),
                liveTurn("Sigur. Raionul trei, în dreapta, lângă iaurturi.", "Конечно. Третий отдел, справа, рядом с йогуртами.",
                    "Поблагодарите и спросите, есть ли молоко без лактозы.", "aveti|exista|este|gasesc; lactoza",
                    "Mulțumesc! Aveți și lapte fără lactoză? = Спасибо! А молоко без лактозы у вас есть?",
                    "Mulțumesc. Există lapte fără lactoză? = Спасибо. Есть молоко без лактозы?",
                    "Am înțeles, mulțumesc. Unde găsesc lapte fără lactoză? = Понятно, спасибо. Где найти молоко без лактозы?"),
                liveTurn("Da, este pe raftul de sus. Mai căutați ceva?", "Да, оно на верхней полке. Ищете что-нибудь ещё?",
                    "Скажите, что вам нужны ещё яйца.", "oua*",
                    "Da, caut și ouă. = Да, ищу ещё яйца.",
                    "Mai am nevoie de ouă. = Мне ещё нужны яйца.",
                    "Da, unde sunt ouăle? = Да, где яйца?",
                    "Aș mai vrea niște ouă. = Я бы хотел(а) ещё яиц."),
                liveTurn("Ouăle sunt lângă casă.", "Яйца возле кассы.",
                    "Поблагодарите за помощь и попрощайтесь.", "multumesc|mersi",
                    "Mulțumesc pentru ajutor! O zi bună! = Спасибо за помощь! Хорошего дня!",
                    "Mulțumesc frumos! La revedere! = Большое спасибо! До свидания!",
                    "Mersi mult! O zi frumoasă! = Большое спасибо! Прекрасного дня!")
            ), "Cu plăcere! O zi bună!", "Пожалуйста! Хорошего дня!"
        ),
        LiveDialog(
            "shop_deli", TOPIC_SHOP, "🧀", "Сыр и колбаса на развес", "La raionul de mezeluri",
            "Попросить нужный вес, попробовать, попросить нарезать.", "Vânzător",
            listOf(
                liveTurn("Bună ziua! Ce doriți?", "Добрый день! Что желаете?",
                    "Попросите 300 граммов сыра.", "300|trei sute; branza|cascaval|telemea",
                    "Bună ziua! Trei sute de grame de brânză, vă rog. = Добрый день! Триста граммов сыра, пожалуйста.",
                    "Aș dori trei sute de grame de cașcaval. = Я бы хотел(а) триста граммов твёрдого сыра.",
                    "Îmi dați trei sute de grame de telemea, vă rog? = Дадите мне триста граммов телемя, пожалуйста?"),
                liveTurn("Avem brânză de vacă și brânză de oaie. Pe care o doriți?", "У нас есть коровий и овечий сыр. Какой желаете?",
                    "Спросите, можно ли попробовать.", "gust|incerc|prob",
                    "Pot să gust, vă rog? = Можно попробовать, пожалуйста?",
                    "Aș putea să gust puțin? = Можно мне попробовать немного?",
                    "Se poate gusta? = Можно попробовать?",
                    "Aș vrea să gust din amândouă. = Я бы хотел(а) попробовать оба."),
                liveTurn("Sigur, poftiți! Cum vi se pare?", "Конечно, прошу! Как вам?",
                    "Скажите, что вкусно и вы берёте этот сыр.", "bun*|bine|gustoas|delicioas|place; iau|vreau|doresc|dori",
                    "Este foarte bună. O iau pe aceasta. = Очень вкусный. Беру этот.",
                    "Îmi place, o iau. = Мне нравится, беру.",
                    "E delicioasă! Vreau din aceasta. = Очень вкусно! Хочу этот.",
                    "E gustoasă, aș dori din asta. = Вкусный, я бы взял(а) этот."),
                liveTurn("Este puțin peste, trei sute douăzeci de grame. E în regulă?", "Чуть больше, триста двадцать граммов. Ничего?",
                    "Согласитесь и попросите нарезать.", "felii|tai",
                    "Da, e în regulă. O puteți tăia felii, vă rog? = Да, хорошо. Можете нарезать ломтиками, пожалуйста?",
                    "Da, sigur. Feliată, vă rog. = Да, конечно. Нарезанный, пожалуйста.",
                    "Nicio problemă. Mi-o tăiați felii subțiri? = Ничего страшного. Нарежете тонкими ломтиками?"),
                liveTurn("Imediat. Altceva?", "Сейчас. Что-нибудь ещё?",
                    "Скажите, что больше ничего не нужно.", "nu|atat|tot|nimic",
                    "Nu, mulțumesc, atât. = Нет, спасибо, это всё.",
                    "Asta e tot, mulțumesc. = Это всё, спасибо.",
                    "Nimic altceva, mulțumesc. = Больше ничего, спасибо.")
            ), "Poftiți! Plătiți la casă.", "Прошу! Оплата на кассе."
        ),
        LiveDialog(
            "shop_veggies", TOPIC_SHOP, "🍅", "Овощи и фрукты", "La legume și fructe",
            "Спросить цену, выбрать, назвать вес.", "Vânzătoare",
            listOf(
                liveTurn("Bună ziua! Ce vă dau?", "Добрый день! Что вам дать?",
                    "Спросите, сколько стоят помидоры.", "cat|pret; rosii",
                    "Bună ziua! Cât costă roșiile? = Добрый день! Сколько стоят помидоры?",
                    "Cât costă un kilogram de roșii? = Сколько стоит килограмм помидоров?",
                    "Cu cât sunt roșiile? = Почём помидоры?",
                    "Ce preț au roșiile? = Какая цена у помидоров?"),
                liveTurn("Opt lei kilogramul. Sunt proaspete, de azi.", "Восемь леев за килограмм. Свежие, сегодняшние.",
                    "Попросите два килограмма.", "doua|2; kil*|kg",
                    "Două kilograme, vă rog. = Два килограмма, пожалуйста.",
                    "Vreau două kilograme, vă rog. = Хочу два килограмма, пожалуйста.",
                    "Îmi dați două kilograme? = Дадите мне два килограмма?",
                    "Bine, iau două kilograme. = Хорошо, беру два килограмма."),
                liveTurn("Doriți roșii mai coapte sau mai tari?", "Вам помидоры поспелее или потвёрже?",
                    "Выберите: поспелее или потвёрже.", "coapt|tari|tare",
                    "Mai coapte, vă rog. = Поспелее, пожалуйста.",
                    "Mai tari, sunt pentru salată. = Потвёрже, они для салата.",
                    "Le vreau coapte, pentru sos. = Хочу спелые, для соуса.",
                    "Nu prea coapte, vă rog. = Не слишком спелые, пожалуйста."),
                liveTurn("Poftiți. Mai doriți ceva? Avem și mere dulci.", "Прошу. Что-нибудь ещё? Есть и сладкие яблоки.",
                    "Попросите килограмм яблок.", "kil*|kg; mere",
                    "Da, un kilogram de mere, vă rog. = Да, килограмм яблок, пожалуйста.",
                    "Dați-mi și un kilogram de mere. = Дайте ещё килограмм яблок.",
                    "Bine, iau și un kilogram de mere. = Хорошо, возьму и килограмм яблок."),
                liveTurn("În total, douăzeci și doi de lei.", "Всего двадцать два лея.",
                    "Протяните деньги и попросите пакет.", "punga|sacosa",
                    "Poftiți. Îmi dați și o pungă, vă rog? = Вот, пожалуйста. Дадите ещё пакет?",
                    "Poftiți banii. Aveți o pungă? = Вот деньги. У вас есть пакет?",
                    "Aș vrea și o pungă, vă rog. = Мне ещё пакет, пожалуйста.")
            ), "Sigur, poftiți. Vă mai așteptăm!", "Конечно, прошу. Приходите ещё!"
        ),
        LiveDialog(
            "shop_bread", TOPIC_SHOP, "🥖", "В хлебном отделе", "La raionul de pâine",
            "Свежесть, сколько штук, попросить нарезать.", "Vânzătoare",
            listOf(
                liveTurn("Bună dimineața! Cu ce vă servesc?", "Доброе утро! Что вам подать?",
                    "Спросите, свежий ли хлеб.", "proaspat|azi|cald; paine",
                    "Bună dimineața! Pâinea este proaspătă? = Доброе утро! Хлеб свежий?",
                    "E proaspătă pâinea? = Хлеб свежий?",
                    "Pâinea este de azi? = Хлеб сегодняшний?",
                    "Aveți pâine caldă? = У вас есть тёплый хлеб?"),
                liveTurn("Da, abia am scos-o din cuptor. Albă sau integrală?", "Да, только что из печи. Белый или цельнозерновой?",
                    "Выберите хлеб: белый или цельнозерновой.", "alba|integrala|neagra",
                    "Integrală, vă rog. = Цельнозерновой, пожалуйста.",
                    "O pâine albă, vă rog. = Один белый, пожалуйста.",
                    "Vreau una albă și una integrală. = Хочу один белый и один цельнозерновой."),
                liveTurn("O tai felii?", "Нарезать?",
                    "Ответьте, нужно нарезать или нет.", "da|nu|intreaga|felii|taiata",
                    "Da, vă rog, felii subțiri. = Да, пожалуйста, тонкими ломтиками.",
                    "Nu, mulțumesc, o iau întreagă. = Нет, спасибо, возьму целым.",
                    "Da, tăiată, vă rog. = Да, нарезанный, пожалуйста."),
                liveTurn("Poftiți. Mai doriți ceva dulce?", "Прошу. Хотите ещё что-нибудь сладкое?",
                    "Попросите две булочки и спросите, с чем они.", "doua|doi|2; cu ce|umplutur",
                    "Da, două cornuri. Cu ce sunt? = Да, два рогалика. С чем они?",
                    "Două brioșe, vă rog. Cu ce sunt umplute? = Две булочки, пожалуйста. С какой начинкой?",
                    "Aș lua două cornuri. Ce umplutură au? = Я бы взял(а) два рогалика. Какая у них начинка?"),
                liveTurn("Sunt cu ciocolată și cu gem.", "С шоколадом и с джемом.",
                    "Выберите начинку.", "ciocolata|gem|amandoua|fiecare",
                    "Cu ciocolată, vă rog. = С шоколадом, пожалуйста.",
                    "Unul cu ciocolată și unul cu gem. = Один с шоколадом и один с джемом.",
                    "Pe amândouă cu gem, vă rog. = Оба с джемом, пожалуйста.")
            ), "Poftiți! Poftă bună!", "Прошу! Приятного аппетита!"
        ),
        LiveDialog(
            "shop_checkout", TOPIC_SHOP, "💳", "На кассе", "La casă",
            "Карта магазина, пакет, оплата, чек.", "Casieră",
            listOf(
                liveTurn("Bună ziua! Aveți card de fidelitate?", "Добрый день! У вас есть карта магазина?",
                    "Скажите, что карты у вас нет.", "nu|n-am|fara",
                    "Bună ziua! Nu, nu am. = Добрый день! Нет, нету.",
                    "Nu, nu am card. = Нет, карты нет.",
                    "Nu, mulțumesc. = Нет, спасибо."),
                liveTurn("Doriți o pungă?", "Пакет нужен?",
                    "Ответьте: нужен большой пакет или у вас есть свой.", "da|nu|punga|sacosa|mare",
                    "Da, una mare, vă rog. = Да, большой, пожалуйста.",
                    "Nu, mulțumesc, am sacoșa mea. = Нет, спасибо, у меня своя сумка.",
                    "Da, o pungă, vă rog. = Да, пакет, пожалуйста."),
                liveTurn("Plătiți cash sau cu cardul?", "Платите наличными или картой?",
                    "Скажите, что платите картой.", "card",
                    "Cu cardul, vă rog. = Картой, пожалуйста.",
                    "Plătesc cu cardul. = Плачу картой.",
                    "Cu cardul, dacă se poate. = Картой, если можно."),
                liveTurn("Apropiați cardul, vă rog. Nu a mers, mai încercați o dată.", "Приложите карту, пожалуйста. Не прошло, попробуйте ещё раз.",
                    "Спросите, можно ли вставить карту или ввести PIN.", "introduc|pin|bag",
                    "Pot să introduc cardul? = Можно вставить карту?",
                    "Trebuie să introduc PIN-ul? = Нужно ввести PIN-код?",
                    "Bine, introduc cardul. = Хорошо, вставлю карту."),
                liveTurn("Gata, a mers. Doriți bonul?", "Готово, прошло. Чек нужен?",
                    "Попросите чек или откажитесь от него.", "da|nu|bon*",
                    "Da, vă rog. = Да, пожалуйста.",
                    "Nu, mulțumesc, nu am nevoie. = Нет, спасибо, не нужен.",
                    "Da, îmi dați bonul, vă rog. = Да, дайте мне чек, пожалуйста.")
            ), "Mulțumim! O zi bună!", "Спасибо! Хорошего дня!"
        ),
        LiveDialog(
            "shop_cash", TOPIC_SHOP, "💵", "Наличные и сдача", "Plata cu bani cash",
            "Заплатить купюрой, проверить сдачу, вежливо указать на ошибку.", "Casier",
            listOf(
                liveTurn("Totalul este treizeci și patru de lei.", "Итого тридцать четыре лея.",
                    "Скажите, что платите наличными.", "cash|numerar|bani",
                    "Plătesc cash. = Плачу наличными.",
                    "Cash, vă rog. = Наличными, пожалуйста.",
                    "Plătesc în numerar. = Плачу наличными."),
                liveTurn("Bine. Aveți mărunt?", "Хорошо. Мелочь есть?",
                    "Скажите, что мелочи нет, есть только сто леев.", "nu|n-am|doar|numai; suta|100",
                    "Nu, am doar o sută de lei. = Нет, у меня только сто леев.",
                    "Îmi pare rău, nu am mărunt, doar o sută de lei. = Извините, мелочи нет, только сто леев.",
                    "Am numai o bancnotă de o sută. = У меня только купюра в сто."),
                liveTurn("Nicio problemă. Poftiți restul, cincizeci și șase de lei.", "Ничего страшного. Вот сдача, пятьдесят шесть леев.",
                    "Сдача неверная. Вежливо скажите, что должно быть шестьдесят шесть.", "rest|cred|gresi|trebui|scuza; saizeci|66",
                    "Scuzați-mă, cred că restul este șaizeci și șase de lei. = Извините, думаю, сдача шестьдесят шесть леев.",
                    "Cred că ați greșit, restul trebuie să fie șaizeci și șase. = Кажется, вы ошиблись, сдача должна быть шестьдесят шесть.",
                    "Mă scuzați, trebuia să primesc șaizeci și șase de lei. = Извините, я должен(на) был(а) получить шестьдесят шесть леев."),
                liveTurn("Aveți dreptate, îmi cer scuze! Poftiți încă zece lei.", "Вы правы, прошу прощения! Вот ещё десять леев.",
                    "Скажите, что ничего страшного, и поблагодарите.", "problema|nimic|multumesc|mersi",
                    "Nicio problemă, mulțumesc! = Ничего страшного, спасибо!",
                    "Nu-i nimic, mulțumesc. = Ничего, спасибо.",
                    "E în regulă, mulțumesc! = Всё в порядке, спасибо!")
            ), "Mulțumesc pentru înțelegere!", "Спасибо за понимание!"
        ),
        LiveDialog(
            "shop_clothes", TOPIC_SHOP, "👕", "Примерить одежду", "La magazinul de haine",
            "Размер, цвет, примерочная, решение.", "Vânzătoare",
            listOf(
                liveTurn("Bună! Căutați ceva anume?", "Здравствуйте! Ищете что-то конкретное?",
                    "Скажите, что ищете чёрную куртку.", "geaca|jachet; neagr|negr",
                    "Da, caut o geacă neagră. = Да, ищу чёрную куртку.",
                    "Aș vrea o geacă neagră. = Я бы хотел(а) чёрную куртку.",
                    "Bună ziua! Aveți jachete negre? = Добрый день! У вас есть чёрные куртки?"),
                liveTurn("Avem câteva modele. Ce mărime purtați?", "Есть несколько моделей. Какой размер носите?",
                    "Назовите свой размер (например, M).", "m|s|l|xl|xs|xxl|marime|36|38|40|42|44|46|48|50|52|54",
                    "Port mărimea M. = Ношу размер M.",
                    "Mărimea L, vă rog. = Размер L, пожалуйста.",
                    "Nu sunt sigur, cred că M. = Не уверен, думаю, M.",
                    "De obicei port S. = Обычно ношу S."),
                liveTurn("Poftiți, aceasta este mărimea dumneavoastră.", "Прошу, это ваш размер.",
                    "Спросите, где можно примерить.", "prob|cabina|incerc",
                    "Unde pot să o probez? = Где можно её примерить?",
                    "Unde este cabina de probă? = Где примерочная?",
                    "Pot să o probez, vă rog? = Можно её примерить, пожалуйста?"),
                liveTurn("Cabina este în spate, pe stânga. Cum vă vine?", "Примерочная сзади слева. Как вам?",
                    "Скажите, что мала, и попросите размер побольше.", "mare|mic|stramt",
                    "Este prea mică. Aveți o mărime mai mare? = Слишком маленькая. Есть размер побольше?",
                    "Mă strânge puțin. Aveți ceva mai mare? = Немного жмёт. Есть что-нибудь побольше?",
                    "E strâmtă. Îmi aduceți una mai mare, vă rog? = Тесная. Принесёте побольше, пожалуйста?"),
                liveTurn("Sigur, poftiți. Aceasta vă vine perfect!", "Конечно, прошу. Эта сидит идеально!",
                    "Согласитесь и спросите цену.", "cat|pret",
                    "Da, îmi place. Cât costă? = Да, мне нравится. Сколько стоит?",
                    "E perfectă! Ce preț are? = Идеально! Какая цена?",
                    "Îmi vine bine. Cât costă geaca? = Хорошо сидит. Сколько стоит куртка?"),
                liveTurn("Două sute de lei, acum e la reducere.", "Двести леев, сейчас со скидкой.",
                    "Скажите, берёте вы её или подумаете.", "iau|cumpar|gand|scump",
                    "Bine, o iau! = Хорошо, беру!",
                    "Mulțumesc, mă mai gândesc. = Спасибо, я ещё подумаю.",
                    "E cam scumpă pentru mine. = Для меня дороговато.",
                    "Perfect, o cumpăr. = Отлично, покупаю.")
            ), "Vă mulțumesc! Casa este la intrare.", "Спасибо! Касса у входа."
        ),
        LiveDialog(
            "shop_shoes", TOPIC_SHOP, "👟", "Купить обувь", "La magazinul de pantofi",
            "Другой цвет и размер, удобно или жмёт.", "Vânzător",
            listOf(
                liveTurn("Bună ziua! Vă place un model?", "Добрый день! Понравилась какая-то модель?",
                    "Скажите, что вам нравятся эти кроссовки, и спросите ваш размер (42).", "42|patruzeci",
                    "Da, îmi plac acești adidași. Aveți mărimea patruzeci și doi? = Да, мне нравятся эти кроссовки. Есть сорок второй размер?",
                    "Aveți adidașii aceștia pe patruzeci și doi? = Есть эти кроссовки сорок второго размера?",
                    "Bună ziua! Caut mărimea patruzeci și doi. = Добрый день! Ищу сорок второй размер."),
                liveTurn("Da, avem. Pe alb sau pe negru?", "Да, есть. Белые или чёрные?",
                    "Выберите цвет.", "alb*|negr",
                    "Pe negru, vă rog. = Чёрные, пожалуйста.",
                    "Îi vreau pe cei albi. = Хочу белые.",
                    "Aș vrea să-i văd pe amândoi, alb și negru. = Хочу посмотреть оба, белые и чёрные."),
                liveTurn("Poftiți. Sunt comozi?", "Прошу. Удобные?",
                    "Скажите, удобно вам или жмёт.", "comozi|comod|strang|mari|mici|bine|bun*",
                    "Da, sunt foarte comozi. = Да, очень удобные.",
                    "Nu, mă strâng puțin. = Нет, немного жмут.",
                    "Sunt cam mari. = Великоваты.",
                    "Da, îmi vin bine. = Да, хорошо сидят."),
                liveTurn("Avem și o jumătate de număr mai mare, dacă doriți.", "Есть и на полразмера больше, если хотите.",
                    "Попросите принести или скажите, что эти подходят.", "da|nu|aduce|incerc|probez|iau|bun*|bine",
                    "Da, aș vrea să încerc. = Да, хочу попробовать.",
                    "Nu, mulțumesc, aceștia sunt buni. = Нет, спасибо, эти подходят.",
                    "Îmi aduceți și mărimea aceea, vă rog? = Принесёте и тот размер, пожалуйста?"),
                liveTurn("Bine. Ați hotărât?", "Хорошо. Вы решили?",
                    "Скажите, что берёте их, и спросите, можно ли вернуть, если не подойдут.", "return|schimb|aduc|inapoi",
                    "Da, îi iau. Pot să-i returnez dacă nu-mi vin? = Да, беру. Могу вернуть, если не подойдут?",
                    "Îi iau. Se pot schimba? = Беру. Их можно обменять?",
                    "Da, îi cumpăr. Pot să-i aduc înapoi, dacă e nevoie? = Да, покупаю. Могу принести обратно, если что?")
            ), "Da, în paisprezece zile, cu bonul.", "Да, в течение четырнадцати дней, с чеком."
        ),
        LiveDialog(
            "shop_return", TOPIC_SHOP, "🔄", "Вернуть товар", "Vreau să returnez un produs",
            "Объяснить причину, показать чек, выбрать возврат или обмен.", "Vânzătoare",
            listOf(
                liveTurn("Bună ziua! Cu ce vă ajut?", "Добрый день! Чем помочь?",
                    "Скажите, что хотите вернуть этот товар.", "return|inapoi; acest|asta|produs|il|o",
                    "Bună ziua! Vreau să returnez acest produs. = Добрый день! Хочу вернуть этот товар.",
                    "Aș dori să returnez produsul acesta. = Я бы хотел(а) вернуть этот товар.",
                    "Aș vrea să dau înapoi acest produs. = Я бы хотел(а) вернуть этот товар."),
                liveTurn("Care este problema?", "В чём проблема?",
                    "Объясните: он не работает.", "nu merge|nu functioneaza|stricat|defect|nu porneste",
                    "Nu funcționează. = Не работает.",
                    "Nu merge, este defect. = Не работает, он неисправен.",
                    "S-a stricat după două zile. = Сломался через два дня.",
                    "Nu pornește. = Не включается."),
                liveTurn("Îmi pare rău. Aveți bonul?", "Мне жаль. Чек у вас есть?",
                    "Скажите, что чек есть, и отдайте его.", "da|poftiti|bon*|uitati",
                    "Da, poftiți bonul. = Да, вот чек.",
                    "Da, îl am. Poftiți. = Да, есть. Вот, пожалуйста.",
                    "Sigur, acesta este bonul. = Конечно, вот чек."),
                liveTurn("Doriți alt produs sau banii înapoi?", "Хотите другой товар или вернуть деньги?",
                    "Попросите вернуть деньги или обменять.", "bani|alt|schimb",
                    "Aș vrea banii înapoi, vă rog. = Я бы хотел(а) вернуть деньги, пожалуйста.",
                    "Prefer alt produs, vă rog. = Лучше другой товар, пожалуйста.",
                    "Vreau să-l schimb cu altul. = Хочу обменять на другой."),
                liveTurn("Desigur. Completați acest formular, vă rog.", "Разумеется. Заполните эту форму, пожалуйста.",
                    "Попросите помочь заполнить форму.", "ajut|complet|scri",
                    "Mă puteți ajuta să-l completez? = Можете помочь мне её заполнить?",
                    "Ce trebuie să scriu aici? = Что здесь нужно написать?",
                    "Mă ajutați, vă rog? Nu vorbesc bine română. = Поможете, пожалуйста? Я плохо говорю по-румынски.")
            ), "Sigur, vă ajut imediat.", "Конечно, сейчас помогу."
        ),
        LiveDialog(
            "shop_price", TOPIC_SHOP, "🏷️", "Цена на кассе не та", "Prețul este greșit",
            "Спокойно сказать, что на полке другая цена.", "Casieră",
            listOf(
                liveTurn("Cafeaua costă treizeci de lei.", "Кофе стоит тридцать леев.",
                    "Скажите, что на полке цена двадцать пять леев.", "raft|eticheta|pret|scrie; douazeci|25",
                    "Scuzați-mă, la raft scrie douăzeci și cinci de lei. = Извините, на полке написано двадцать пять леев.",
                    "Pe etichetă prețul este douăzeci și cinci de lei. = На ценнике двадцать пять леев.",
                    "Cred că prețul e greșit. La raft era douăzeci și cinci. = Думаю, цена неверная. На полке было двадцать пять."),
                liveTurn("Sunteți sigur? Poate oferta a expirat.", "Вы уверены? Может, акция закончилась.",
                    "Попросите проверить цену.", "verific|control|uita",
                    "Puteți verifica, vă rog? = Можете проверить, пожалуйста?",
                    "Da, sunt sigur. Verificați, vă rog. = Да, уверен. Проверьте, пожалуйста.",
                    "Am o poză cu eticheta. Vă uitați, vă rog? = У меня есть фото ценника. Посмотрите, пожалуйста?"),
                liveTurn("Un moment... Aveți dreptate, îmi cer scuze.", "Минутку... Вы правы, прошу прощения.",
                    "Поблагодарите и скажите, что ничего страшного.", "multumesc|mersi|problema|nimic|regula",
                    "Nicio problemă, mulțumesc. = Ничего страшного, спасибо.",
                    "Mulțumesc că ați verificat. = Спасибо, что проверили.",
                    "E în regulă, se întâmplă. = Всё в порядке, бывает."),
                liveTurn("Vă corectez bonul. Mai cumpărați ceva?", "Исправлю вам чек. Ещё что-то берёте?",
                    "Скажите, что это всё и вы платите картой.", "card",
                    "Nu, atât. Plătesc cu cardul. = Нет, это всё. Плачу картой.",
                    "Asta e tot. Cu cardul, vă rog. = Это всё. Картой, пожалуйста.",
                    "Nu, mulțumesc. Pot plăti cu cardul? = Нет, спасибо. Можно оплатить картой?")
            ), "Sigur, apropiați cardul.", "Конечно, приложите карту."
        ),
        LiveDialog(
            "shop_phone", TOPIC_SHOP, "📱", "Магазин техники", "La magazinul de electronice",
            "Бюджет, сравнение, гарантия.", "Vânzător",
            listOf(
                liveTurn("Bună ziua! Cu ce vă pot ajuta?", "Добрый день! Чем могу помочь?",
                    "Скажите, что вам нужен телефон, и попросите совет.", "telefon",
                    "Bună ziua! Caut un telefon. Ce îmi recomandați? = Добрый день! Ищу телефон. Что посоветуете?",
                    "Am nevoie de un telefon nou. Mă puteți ajuta? = Мне нужен новый телефон. Поможете?",
                    "Vreau să cumpăr un telefon. = Хочу купить телефон."),
                liveTurn("Ce buget aveți?", "Какой у вас бюджет?",
                    "Скажите: до тысячи леев.", "mie|1000",
                    "Până într-o mie de lei. = До тысячи леев.",
                    "Cam o mie de lei. = Примерно тысяча леев.",
                    "Nu mai mult de o mie de lei. = Не больше тысячи леев."),
                liveTurn("Vă recomand modelul acesta. Ce este important pentru dumneavoastră?", "Советую эту модель. Что для вас важно?",
                    "Скажите, что важна хорошая батарея или камера.", "bateri|camera|memori|ecran",
                    "Vreau o baterie bună. = Хочу хорошую батарею.",
                    "Pentru mine este importantă camera. = Для меня важна камера.",
                    "Bateria să țină mult și să aibă memorie mare. = Чтобы батарея долго держалась и было много памяти."),
                liveTurn("Atunci este o alegere bună. Bateria ține două zile.", "Тогда это хороший выбор. Батарея держит два дня.",
                    "Спросите про гарантию.", "garanti",
                    "Ce garanție are? = Какая у него гарантия?",
                    "Are garanție? = У него есть гарантия?",
                    "Cât timp este garanția? = На какой срок гарантия?"),
                liveTurn("Doi ani. Îl luați?", "Два года. Берёте?",
                    "Скажите «да» или что хотите подумать.", "da|iau|gand|cumpar",
                    "Da, îl iau. = Да, беру.",
                    "Mă mai gândesc, mulțumesc. = Я ещё подумаю, спасибо.",
                    "Da, dar aș vrea și o husă. = Да, но я бы хотел(а) ещё чехол.")
            ), "Foarte bine! Vă aștept la casă, dacă vă hotărâți.", "Очень хорошо! Жду вас на кассе, если решите."
        ),
        LiveDialog(
            "shop_gift", TOPIC_SHOP, "🎁", "Выбрать подарок", "Caut un cadou",
            "Рассказать, для кого подарок, попросить дешевле, упаковать.", "Vânzătoare",
            listOf(
                liveTurn("Bună ziua! Căutați un cadou?", "Добрый день! Ищете подарок?",
                    "Скажите, что ищете подарок для мамы.", "mama; cadou|da|pentru",
                    "Da, caut un cadou pentru mama. = Да, ищу подарок для мамы.",
                    "Da, pentru mama mea. = Да, для моей мамы.",
                    "Aș vrea un cadou pentru mama, de ziua ei. = Хочу подарок маме на день рождения."),
                liveTurn("Ce îi place?", "Что ей нравится?",
                    "Скажите, что ей нравятся цветы, чай или книги.", "flori|ceai|cart|citeas|gati|bijuteri|parfum|muzic",
                    "Îi plac florile. = Ей нравятся цветы.",
                    "Îi place ceaiul. = Ей нравится чай.",
                    "Îi place să citească. = Ей нравится читать.",
                    "Îi plac parfumurile și bijuteriile. = Ей нравятся духи и украшения."),
                liveTurn("Avem acest set frumos. Costă o sută cincizeci de lei.", "Есть вот этот красивый набор. Стоит сто пятьдесят леев.",
                    "Скажите, что дорого, и попросите что-нибудь дешевле.", "ieftin|scump",
                    "E cam scump. Aveți ceva mai ieftin? = Дороговато. Есть что-нибудь подешевле?",
                    "Aveți ceva mai ieftin, vă rog? = Есть что-нибудь подешевле, пожалуйста?",
                    "Este frumos, dar prea scump pentru mine. = Красиво, но для меня слишком дорого."),
                liveTurn("Da, acesta costă optzeci de lei.", "Да, вот этот стоит восемьдесят леев.",
                    "Скажите, что берёте, и попросите упаковать в подарок.", "impachet|ambal|cadou",
                    "Îl iau. Îl puteți împacheta, vă rog? = Беру. Можете упаковать, пожалуйста?",
                    "Perfect. Îl ambalați pentru cadou? = Отлично. Упакуете в подарок?",
                    "Bine, îl iau. Aș vrea să fie împachetat frumos. = Хорошо, беру. Хочу, чтобы было красиво упаковано."),
                liveTurn("Sigur. Hârtie roșie sau albastră?", "Конечно. Бумага красная или синяя?",
                    "Выберите цвет бумаги.", "rosi|albastr",
                    "Roșie, vă rog. = Красная, пожалуйста.",
                    "Albastră, este culoarea ei preferată. = Синяя, это её любимый цвет.",
                    "Cea roșie este mai frumoasă. = Красная красивее.")
            ), "Gata! Sper să-i placă!", "Готово! Надеюсь, ей понравится!"
        )
    )

    private val courier = listOf(
        LiveDialog(
            "courier_call", TOPIC_COURIER, "📞", "Курьер звонит", "Curierul sună",
            "Ответить на звонок и договориться о времени.", "Curier",
            listOf(
                liveTurn("Alo, bună ziua! Sunt curierul. Am un colet pentru dumneavoastră.", "Алло, добрый день! Это курьер. У меня для вас посылка.",
                    "Поздоровайтесь и спросите, когда он приедет.", "cand|ora|cat timp|cat",
                    "Bună ziua! Când ajungeți? = Добрый день! Когда вы приедете?",
                    "Bună ziua! La ce oră veniți? = Добрый день! Во сколько приедете?",
                    "Bună ziua! În cât timp ajungeți? = Добрый день! Через сколько вы будете?"),
                liveTurn("Ajung în douăzeci de minute. Sunteți acasă?", "Буду через двадцать минут. Вы дома?",
                    "Скажите, что вы дома и ждёте.", "acasa|astept|da",
                    "Da, sunt acasă. Vă aștept. = Да, я дома. Жду вас.",
                    "Da, vă aștept. = Да, жду вас.",
                    "Sunt acasă toată ziua. = Я дома весь день."),
                liveTurn("La ce etaj stați?", "На каком этаже живёте?",
                    "Назовите этаж и квартиру.", "etaj|parter|apartament",
                    "La etajul trei, apartamentul doisprezece. = На третьем этаже, квартира двенадцать.",
                    "Stau la parter, apartamentul doi. = Живу на первом этаже, квартира два.",
                    "Etajul cinci. Avem lift. = Пятый этаж. Есть лифт."),
                liveTurn("Merge interfonul?", "Домофон работает?",
                    "Скажите, что домофон не работает и пусть он позвонит.", "suna|telefon; nu|stricat",
                    "Nu merge. Sunați-mă când ajungeți. = Не работает. Позвоните мне, когда приедете.",
                    "E stricat. Sunați-mă și cobor. = Сломан. Позвоните мне, и я спущусь.",
                    "Nu, sunați-mă la telefon, vă rog. = Нет, позвоните мне по телефону, пожалуйста.")
            ), "Perfect, vă sun când ajung.", "Отлично, позвоню, когда приеду."
        ),
        LiveDialog(
            "courier_door", TOPIC_COURIER, "🚪", "Получить посылку", "La ușă cu curierul",
            "Назвать имя, подписать, поблагодарить.", "Curier",
            listOf(
                liveTurn("Bună ziua! Am un colet pentru familia Popescu.", "Добрый день! Посылка для семьи Попеску.",
                    "Подтвердите, что это вы.", "da|eu|aici|mine",
                    "Bună ziua! Da, eu sunt. = Добрый день! Да, это я.",
                    "Da, e pentru mine. = Да, это для меня.",
                    "Da, aici este. = Да, это здесь."),
                liveTurn("Îmi spuneți numele complet, vă rog?", "Назовите полное имя, пожалуйста.",
                    "Назовите своё имя и фамилию.", "numesc|sunt|numele|popescu|cheama",
                    "Mă numesc Andrei Popescu. = Меня зовут Андрей Попеску.",
                    "Sunt Ana Popescu. = Я Ана Попеску.",
                    "Numele meu este Maria Popescu. = Моё имя Мария Попеску."),
                liveTurn("Mulțumesc. Semnați aici, vă rog.", "Спасибо. Распишитесь здесь, пожалуйста.",
                    "Попросите ручку или спросите, где подписать.", "pix|unde|stilou|semnez",
                    "Unde semnez? = Где подписать?",
                    "Aveți un pix, vă rog? = У вас есть ручка, пожалуйста?",
                    "Sigur. Semnez aici? = Конечно. Подписать здесь?"),
                liveTurn("Aici, jos. Coletul este cam greu.", "Здесь, внизу. Посылка тяжеловата.",
                    "Попросите поставить её в коридоре или скажите, что справитесь.", "pune|lasa|hol|usa|descurc|ajut|iau",
                    "Îl puteți pune în hol, vă rog? = Можете поставить в коридоре, пожалуйста?",
                    "Lăsați-l lângă ușă, vă rog. = Оставьте у двери, пожалуйста.",
                    "Nu e problemă, mă descurc. = Не проблема, справлюсь."),
                liveTurn("Gata. O zi bună!", "Готово. Хорошего дня!",
                    "Поблагодарите и попрощайтесь.", "multumesc|mersi",
                    "Mulțumesc mult! O zi bună! = Большое спасибо! Хорошего дня!",
                    "Mulțumesc, la revedere! = Спасибо, до свидания!",
                    "Mersi, spor la treabă! = Спасибо, удачной работы!")
            )
        ),
        LiveDialog(
            "courier_pay", TOPIC_COURIER, "💰", "Оплата при получении", "Plata ramburs",
            "Уточнить сумму, заплатить картой или наличными.", "Curier",
            listOf(
                liveTurn("Bună ziua! Coletul este cu plata la livrare.", "Добрый день! Посылка с оплатой при получении.",
                    "Спросите, сколько нужно заплатить.", "cat|suma",
                    "Cât trebuie să plătesc? = Сколько нужно заплатить?",
                    "Cât este, vă rog? = Сколько, пожалуйста?",
                    "Ce sumă am de plată? = Какая сумма к оплате?",
                    "Cât costă în total? = Сколько всего?"),
                liveTurn("O sută douăzeci de lei.", "Сто двадцать леев.",
                    "Спросите, можно ли картой.", "card",
                    "Pot să plătesc cu cardul? = Можно оплатить картой?",
                    "Se poate cu cardul? = Можно картой?",
                    "Aveți POS? Vreau să plătesc cu cardul. = У вас есть терминал? Хочу оплатить картой."),
                liveTurn("Îmi pare rău, terminalul nu merge. Doar cash.", "Извините, терминал не работает. Только наличные.",
                    "Скажите, что у вас есть наличные, но только двести леев.", "doua sute|200",
                    "Bine, am doar două sute de lei. = Хорошо, у меня только двести леев.",
                    "Am cash, dar numai două sute de lei. Aveți rest? = Наличные есть, но только двести леев. У вас есть сдача?",
                    "Poftiți două sute. Aveți să-mi dați rest? = Вот двести. Найдётся сдача?"),
                liveTurn("Da, am rest. Poftiți optzeci de lei.", "Да, сдача есть. Вот восемьдесят леев.",
                    "Поблагодарите и попросите чек.", "bon*|chitanta|factura",
                    "Mulțumesc. Îmi dați și bonul, vă rog? = Спасибо. Дадите ещё чек, пожалуйста?",
                    "Mersi. Aveți o chitanță? = Спасибо. У вас есть квитанция?",
                    "Mulțumesc! Factura este în colet? = Спасибо! Счёт в посылке?")
            ), "Factura este în colet. O zi bună!", "Счёт в посылке. Хорошего дня!"
        ),
        LiveDialog(
            "courier_reschedule", TOPIC_COURIER, "📅", "Вас нет дома", "Nu sunt acasă",
            "Перенести доставку или оставить посылку соседу.", "Curier",
            listOf(
                liveTurn("Bună ziua! Sunt la ușă cu un colet, dar nu răspunde nimeni.", "Добрый день! Я у двери с посылкой, но никто не открывает.",
                    "Извинитесь и скажите, что вы не дома, а на работе.", "nu sunt|serviciu|munca|lucru|plecat",
                    "Îmi pare rău, nu sunt acasă, sunt la serviciu. = Извините, я не дома, я на работе.",
                    "Scuze, sunt la muncă acum. = Извините, я сейчас на работе.",
                    "Îmi cer scuze, nu sunt acasă. = Прошу прощения, меня нет дома."),
                liveTurn("Când pot să revin?", "Когда мне вернуться?",
                    "Предложите: завтра после шести.", "maine; sase|6|18",
                    "Puteți veni mâine după ora șase? = Можете приехать завтра после шести?",
                    "Mâine, după șase, vă rog. = Завтра, после шести, пожалуйста.",
                    "Mâine seară, după ora șase, sunt acasă. = Завтра вечером, после шести, я дома."),
                liveTurn("Mâine livrez doar până la ora cinci.", "Завтра я доставляю только до пяти.",
                    "Попросите оставить посылку соседу.", "vecin",
                    "Puteți lăsa coletul la vecin? = Можете оставить посылку у соседа?",
                    "Atunci lăsați-l la vecina mea, vă rog. = Тогда оставьте у моей соседки, пожалуйста.",
                    "Îl puteți da vecinului de la apartamentul cinci? = Можете отдать соседу из пятой квартиры?"),
                liveTurn("Bine. Cum îl cheamă pe vecin?", "Хорошо. Как зовут соседа?",
                    "Назовите имя соседа и номер квартиры.", "apartament|cheama|domnul|doamna|numeste",
                    "Îl cheamă Ion, apartamentul cinci. = Его зовут Ион, квартира пять.",
                    "Domnul Ionescu, la apartamentul cinci. = Господин Ионеску, квартира пять.",
                    "Se numește Ion și stă vizavi, la apartamentul șase. = Его зовут Ион, он живёт напротив, в шестой квартире."),
                liveTurn("Perfect, i-l las lui.", "Отлично, оставлю ему.",
                    "Поблагодарите: вы очень помогли.", "multumesc|mersi",
                    "Mulțumesc mult, m-ați ajutat! = Большое спасибо, вы мне помогли!",
                    "Vă mulțumesc pentru ajutor! = Спасибо вам за помощь!",
                    "Mersi mult, sunteți foarte amabil! = Большое спасибо, вы очень любезны!")
            ), "Cu plăcere! O zi bună!", "Пожалуйста! Хорошего дня!"
        ),
        LiveDialog(
            "courier_address", TOPIC_COURIER, "🗺️", "Курьер не может найти дом", "Curierul nu găsește adresa",
            "Уточнить адрес и объяснить дорогу.", "Curier",
            listOf(
                liveTurn("Alo, nu găsesc adresa. Unde stați exact?", "Алло, не нахожу адрес. Где вы точно живёте?",
                    "Назовите улицу и номер дома.", "strada|bulevard|numarul|bloc",
                    "Strada Florilor, numărul zece. = Улица Флорилор, номер десять.",
                    "Stau pe strada Florilor, numărul zece, blocul A. = Живу на улице Флорилор, десять, корпус А.",
                    "Adresa este strada Florilor, numărul zece. = Адрес: улица Флорилор, десять."),
                liveTurn("Sunt pe strada Florilor, lângă o farmacie.", "Я на улице Флорилор, возле аптеки.",
                    "Скажите: идите прямо, потом налево.", "drept|inainte; stanga",
                    "Mergeți drept înainte, apoi la stânga. = Идите прямо, потом налево.",
                    "Mergeți înainte și faceți la stânga. = Идите вперёд и поверните налево.",
                    "Drept înainte și prima la stânga. = Прямо и первый поворот налево."),
                liveTurn("Bine. Ce văd acolo?", "Хорошо. Что я там увижу?",
                    "Объясните: дом напротив школы.", "scoala|scoli; vizavi|langa|fata",
                    "Blocul este vizavi de școală. = Дом напротив школы.",
                    "Este un bloc alb, vizavi de școală. = Это белый дом напротив школы.",
                    "Blocul este lângă școală, în fața parcului. = Дом рядом со школой, перед парком."),
                liveTurn("Am ajuns. La ce scară?", "Приехал. Какой подъезд?",
                    "Назовите подъезд или скажите, что спускаетесь.", "scara|cobor|vin",
                    "Scara B, interfon doisprezece. = Подъезд B, домофон двенадцать.",
                    "Scara doi. Vă deschid acum. = Второй подъезд. Сейчас открою.",
                    "Așteptați, vă rog, cobor eu. = Подождите, пожалуйста, я спущусь.")
            ), "Bine, vă aștept jos.", "Хорошо, жду вас внизу."
        ),
        LiveDialog(
            "courier_locker", TOPIC_COURIER, "🔐", "Постамат", "Coletul din locker",
            "Код не пришёл или ячейка не открывается: позвонить в поддержку.", "Operator",
            listOf(
                liveTurn("Bună ziua! Serviciul de curierat, cu ce vă ajut?", "Добрый день! Служба доставки, чем помочь?",
                    "Скажите, что вы не получили код для постамата.", "cod*; nu|n-am",
                    "Bună ziua! Nu am primit codul pentru locker. = Добрый день! Я не получил(а) код для постамата.",
                    "N-am primit codul pentru colet. = Я не получил(а) код для посылки.",
                    "Nu a venit codul prin SMS. = Код не пришёл по SMS."),
                liveTurn("Îmi spuneți numărul coletului, vă rog?", "Назовите номер посылки, пожалуйста.",
                    "Попросите подождать минутку и скажите, что ищете номер.", "moment|secunda|minut|imediat|caut|numarul",
                    "Un moment, vă rog, îl caut. = Минутку, пожалуйста, ищу.",
                    "O secundă, vă rog. = Секунду, пожалуйста.",
                    "Imediat. Numărul este unu, doi, trei, patru. = Сейчас. Номер: один, два, три, четыре."),
                liveTurn("Mulțumesc. V-am retrimis codul. L-ați primit?", "Спасибо. Я отправил код ещё раз. Получили?",
                    "Скажите, что получили, но ячейка не открывается.", "nu se deschide|nu merge|blocat|nu pot",
                    "Da, dar ușa nu se deschide. = Да, но дверца не открывается.",
                    "L-am primit, dar nu merge. = Получил(а), но не работает.",
                    "Da, dar lockerul este blocat. = Да, но постамат заблокирован."),
                liveTurn("Îmi pare rău. O deschid eu de aici. Este deschisă acum?", "Мне жаль. Я открою её отсюда. Сейчас открыта?",
                    "Скажите, что открылась и вы забрали посылку.", "deschis|luat|merge|am coletul",
                    "Da, s-a deschis! Am luat coletul. = Да, открылась! Я забрал(а) посылку.",
                    "Da, acum merge. Mulțumesc! = Да, теперь работает. Спасибо!",
                    "Este deschisă, am coletul. = Открыта, посылка у меня.")
            ), "Mă bucur! Vă mai pot ajuta? O zi bună!", "Рад помочь! Хорошего дня!"
        ),
        LiveDialog(
            "courier_damaged", TOPIC_COURIER, "⚠️", "Посылка повреждена", "Coletul este deteriorat",
            "Проверить посылку при курьере и отказаться от неё.", "Curier",
            listOf(
                liveTurn("Bună ziua! Poftiți coletul.", "Добрый день! Вот ваша посылка.",
                    "Скажите, что коробка повреждена.", "rupt|deterior|lovit|stricat|spart|desfac",
                    "Cutia este ruptă. = Коробка порвана.",
                    "Scuzați-mă, coletul este deteriorat. = Извините, посылка повреждена.",
                    "Cutia e lovită, uitați-vă aici. = Коробка помята, посмотрите здесь."),
                liveTurn("Da, văd. Așa am primit-o de la depozit.", "Да, вижу. Такой я получил её со склада.",
                    "Спросите, можно ли открыть посылку и проверить.", "deschid|verific|desfac|uit",
                    "Pot să deschid coletul acum? = Можно открыть посылку сейчас?",
                    "Aș vrea să verific ce este înăuntru. = Я бы хотел(а) проверить, что внутри.",
                    "Îl pot verifica înainte să semnez? = Можно проверить её, прежде чем подписать?"),
                liveTurn("Sigur, verificați. Este totul în regulă?", "Конечно, проверьте. Всё в порядке?",
                    "Скажите, что чашка разбита.", "spart|stricat|ciob; cana|ceasca|paharul",
                    "Nu, cana este spartă. = Нет, кружка разбита.",
                    "Nu, ceașca s-a spart. = Нет, чашка разбилась.",
                    "Din păcate, nu. Cana e spartă. = К сожалению, нет. Кружка разбита."),
                liveTurn("Îmi pare rău. Primiți coletul sau îl refuzați?", "Мне жаль. Принимаете посылку или отказываетесь?",
                    "Скажите, что отказываетесь от посылки.", "refuz|nu il|nu-l|nu vreau|nu primesc|inapoi",
                    "Îl refuz, vă rog. = Отказываюсь, пожалуйста.",
                    "Nu-l primesc, mulțumesc. = Не принимаю, спасибо.",
                    "Vreau să-l trimiteți înapoi. = Хочу, чтобы вы отправили её обратно."),
                liveTurn("Am înțeles. Scriu că este deteriorat.", "Понял. Напишу, что повреждена.",
                    "Спросите, когда вам вернут деньги.", "cand|cat; bani",
                    "Când primesc banii înapoi? = Когда я получу деньги обратно?",
                    "În cât timp primesc banii? = Через сколько получу деньги?",
                    "Și banii când îi primesc? = А деньги когда получу?")
            ), "În câteva zile. Contactați și magazinul.", "Через несколько дней. Свяжитесь и с магазином."
        ),
        LiveDialog(
            "courier_send", TOPIC_COURIER, "✉️", "Отправить посылку", "Vreau să trimit un colet",
            "Куда, что внутри, сколько стоит и когда придёт.", "Curier",
            listOf(
                liveTurn("Bună ziua! Trimiteți sau ridicați un colet?", "Добрый день! Отправляете или забираете посылку?",
                    "Скажите, что хотите отправить посылку в Клуж.", "trimit; cluj",
                    "Vreau să trimit un colet la Cluj. = Хочу отправить посылку в Клуж.",
                    "Aș dori să trimit acest colet la Cluj, vă rog. = Я бы хотел(а) отправить эту посылку в Клуж, пожалуйста.",
                    "Trimit un colet la Cluj. = Отправляю посылку в Клуж."),
                liveTurn("Ce este în colet?", "Что в посылке?",
                    "Скажите, что внутри (например, одежда и книги).", "haine|cart|jucari|document|cadou|pantofi|mancare",
                    "Sunt haine și cărți. = Одежда и книги.",
                    "Niște cărți pentru un prieten. = Книги для друга.",
                    "Un cadou și câteva jucării. = Подарок и несколько игрушек.",
                    "Doar documente. = Только документы."),
                liveTurn("Este ceva fragil?", "Есть что-то хрупкое?",
                    "Ответьте: есть хрупкое или нет.", "da|nu|nimic|fragil|sticla|grija",
                    "Nu, nimic fragil. = Нет, ничего хрупкого.",
                    "Da, aveți grijă, vă rog. = Да, осторожнее, пожалуйста.",
                    "Da, este un pahar de sticlă. = Да, там стеклянный стакан."),
                liveTurn("Cântărește două kilograme.", "Весит два килограмма.",
                    "Спросите, сколько стоит доставка.", "cat|pret",
                    "Cât costă livrarea? = Сколько стоит доставка?",
                    "Cât costă să-l trimit? = Сколько стоит отправить?",
                    "Ce preț are transportul? = Какая цена доставки?"),
                liveTurn("Douăzeci și cinci de lei.", "Двадцать пять леев.",
                    "Спросите, когда посылка придёт.", "cand|cat; ajung|dureaza|livr|primes",
                    "Când ajunge coletul? = Когда придёт посылка?",
                    "Cât durează livrarea? = Сколько длится доставка?",
                    "Bine. În cât timp ajunge la Cluj? = Хорошо. Через сколько придёт в Клуж?")
            ), "Mâine sau poimâine. Poftiți chitanța!", "Завтра или послезавтра. Вот квитанция!"
        )
    )

    /** Все диалоги большой темы: магазин, курьер, врач, аптека, банк, почта. */
    val dialogs: List<LiveDialog> = shop + courier +
        LiveHealthDialogs.doctor + LiveHealthDialogs.pharmacy +
        LiveBankPostDialogs.bank + LiveBankPostDialogs.post

    fun byTopic(topicId: String): List<LiveDialog> = dialogs.filter { it.topicId == topicId }

    /** Обычный диалог из [CitizenshipData] в том же виде: реплики ученика становятся заданиями. */
    fun fromScenario(s: com.aistudio.romaniandaily.data.model.DialogScenario): LiveDialog {
        val turns = mutableListOf<LiveTurn>()
        val pending = mutableListOf<com.aistudio.romaniandaily.data.model.DialogLine>()
        for (line in s.lines) {
            if (line.isUser) {
                turns += LiveTurn(
                    partnerRo = pending.joinToString(" ") { it.ro },
                    partnerRu = pending.joinToString(" ") { it.ru },
                    goalRu = "Скажите по-румынски: «${line.ru}»",
                    replies = listOf(LiveReply(line.ro, line.ru, line.transcription)),
                    partnerTr = pending.joinToString(" ") { it.transcription }
                )
                pending.clear()
            } else {
                pending += line
            }
        }
        return LiveDialog(
            id = s.id,
            topicId = TOPIC_OTHER,
            icon = s.icon,
            titleRu = s.titleRu,
            titleRo = s.titleRo,
            descriptionRu = s.description,
            partnerName = s.lines.firstOrNull { !it.isUser }?.speaker ?: "",
            turns = turns,
            closingRo = pending.joinToString(" ") { it.ro },
            closingRu = pending.joinToString(" ") { it.ru }
        )
    }

    /** Остальные диалоги раздела — в них тоже можно писать ответы. */
    val otherDialogs: List<LiveDialog> by lazy { CitizenshipData.dailyDialogs.map(::fromScenario) }

    fun find(id: String): LiveDialog? = dialogs.find { it.id == id } ?: otherDialogs.find { it.id == id }

    /** Диалог этапа 8: магазин, курьер, врач, аптека, банк, почта, затем остальные ситуации. */
    fun forDay(day: Int): LiveDialog {
        val all = dialogs + otherDialogs
        return all[(day - 1).coerceAtLeast(0) % all.size]
    }
}
