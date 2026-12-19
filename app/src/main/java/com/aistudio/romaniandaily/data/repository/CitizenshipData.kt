package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.CitizenshipQA
import com.aistudio.romaniandaily.data.model.CitizenshipTopic
import com.aistudio.romaniandaily.data.model.DialogLine
import com.aistudio.romaniandaily.data.model.DialogScenario

object CitizenshipData {
    val oathTextRo = """
        Jur să fiu devotat patriei și poporului român,
        să apăr drepturile și interesele naționale,
        să respect Constituția și legile României.
    """.trimIndent()

    val oathTextRu = """
        Клянусь быть преданным родине и румынскому народу,
        защищать национальные права и интересы,
        соблюдать Конституцию и законы Румынии.
    """.trimIndent()

    val oathLines = listOf(
        Pair("Jur să fiu devotat patriei și poporului român,", "Клянусь быть преданным родине и румынскому народу,"),
        Pair("să apăr drepturile și interesele naționale,", "защищать национальные права и интересы,"),
        Pair("să respect Constituția și legile României.", "соблюдать Конституцию и законы Румынии.")
    )

    val oathPhonetics = listOf(
        "Жур сэ фиу девотат патрией ши попорулуй ромын,",
        "сэ апэр дрептуриле ши интереселе национале,",
        "сэ респект Конституция ши леджиле Ромынией."
    )

    val topics = listOf(
        CitizenshipTopic(
            id = "personal",
            titleRu = "О себе и семье",
            titleRo = "Despre sine și familie",
            icon = "👤",
            questions = listOf(
                CitizenshipQA(
                    id = "p1",
                    qRo = "Cum vă numiți?",
                    qRu = "Как вас зовут?",
                    qTrans = "Кум вэ нумиць?",
                    aRo = "Mă numesc [Numele]. Sunt din [Orașul].",
                    aRu = "Меня зовут [Имя]. Я из [Город].",
                    aTrans = "Мэ нумеск [Имя]. Сунт дин [Город].",
                    tip = "Отвечайте спокойно, чётко произносите фамилию и имя."
                ),
                CitizenshipQA(
                    id = "p2",
                    qRo = "Câți ani aveți?",
                    qRu = "Сколько вам лет?",
                    qTrans = "Кыць ань авець?",
                    aRo = "Am [număr] de ani.",
                    aRu = "Мне [число] лет.",
                    aTrans = "Ам [число] де ань.",
                    tip = "Не забудьте предлог 'de' после чисел от 20 (например: Am treizeci de ani)."
                ),
                CitizenshipQA(
                    id = "p3",
                    qRo = "Care este starea dumneavoastră civilă?",
                    qRu = "Каково ваше семейное положение?",
                    qTrans = "Каре есте старя думнявоастрэ чивилэ?",
                    aRo = "Sunt căsătorit(ă) / Sunt celibatar(ă) / Sunt divorțat(ă).",
                    aRu = "Я женат (замужем) / Холост (не замужем) / В разводе.",
                    aTrans = "Сунт кэсэторит(э) / Сунт челибатар(э).",
                    tip = "Мужчины говорят căsătorit, женщины — căsătorită."
                ),
                CitizenshipQA(
                    id = "p4",
                    qRo = "Aveți copii?",
                    qRu = "У вас есть дети?",
                    qTrans = "Авець копий?",
                    aRo = "Da, am un fiu și o fiică / Nu, nu am copii.",
                    aRu = "Да, у меня есть сын и дочь / Нет, у меня нет детей.",
                    aTrans = "Да, ам ун фиу ши о фийкэ / Ну, ну ам копий."
                ),
                CitizenshipQA(
                    id = "p5",
                    qRo = "Ce profesie aveți / Cu ce vă ocupați?",
                    qRu = "Какая у вас профессия / Чем занимаетесь?",
                    qTrans = "Че професие авець / Ку че вэ окупаць?",
                    aRo = "Sunt inginer / programator / medic / economist.",
                    aRu = "Я инженер / программист / врач / экономист.",
                    aTrans = "Сунт инжинер / програматор / медик."
                ),
                CitizenshipQA(
                    id = "p6",
                    qRo = "De ce doriți cetățenia română?",
                    qRu = "Почему вы хотите румынское гражданство?",
                    qTrans = "Де че дориць четэцения ромынэ?",
                    aRo = "Doresc să restabilesc dreptul istoric al familiei mele și să trăiesc în armonie cu valorile românești.",
                    aRu = "Желаю восстановить историческое право моей семьи и жить в согласии с румынскими ценностями.",
                    aTrans = "Дореск сэ рестабилеск дрептул историк ал фамилией меле..."
                )
            )
        ),
        CitizenshipTopic(
            id = "symbols",
            titleRu = "Символы Румынии",
            titleRo = "Simbolurile naționale",
            icon = "🇷🇴",
            questions = listOf(
                CitizenshipQA(
                    id = "s1",
                    qRo = "Care sunt culorile drapelului României?",
                    qRu = "Каковы цвета флага Румынии?",
                    qTrans = "Каре сунт кулориле драпелулуй Ромынией?",
                    aRo = "Culorile sunt albastru, galben și roșu (vertical, de la lance).",
                    aRu = "Цвета: синий, жёлтый и красный (вертикально от древка).",
                    aTrans = "Кулориле сунт албастру, галбен ши рошу."
                ),
                CitizenshipQA(
                    id = "s2",
                    qRo = "Care este imnul național al României?",
                    qRu = "Какой национальный гимн Румынии?",
                    qTrans = "Каре есте имнул национал ал Ромынией?",
                    aRo = "Imnul național este «Deșteaptă-te, române!» (versuri de Andrei Mureșanu).",
                    aRu = "Национальный гимн — «Deșteaptă-te, române!» (слова Андрея Мурешану).",
                    aTrans = "Имнул национал есте Дештяптэ-те, ромыне!"
                ),
                CitizenshipQA(
                    id = "s3",
                    qRo = "Când este Ziua Națională a României?",
                    qRu = "Когда Национальный день Румынии?",
                    qTrans = "Кынд есте Зиуа Националэ а Ромынией?",
                    aRo = "Ziua Națională este pe 1 Decembrie (Marea Unire din 1918).",
                    aRu = "Национальный день — 1 декабря (Великое объединение 1918 года).",
                    aTrans = "Зиуа Националэ есте пе уну дечембрие."
                ),
                CitizenshipQA(
                    id = "s4",
                    qRo = "Care este capitala României?",
                    qRu = "Какая столица Румынии?",
                    qTrans = "Каре есте капитала Ромынией?",
                    aRo = "Capitala României este municipiul București.",
                    aRu = "Столица Румынии — муниципий Бухарест.",
                    aTrans = "Капитала Ромынией есте муничипиул Букурешть."
                ),
                CitizenshipQA(
                    id = "s5",
                    qRo = "Ce monedă are România?",
                    qRu = "Какая валюта в Румынии?",
                    qTrans = "Че монедэ аре Ромыния?",
                    aRo = "Moneda națională este leul românesc (RON), divizat în bani.",
                    aRu = "Национальная валюта — румынский лей (RON), делится на баны.",
                    aTrans = "Монеда националэ есте леул ромынеск."
                )
            )
        ),
        CitizenshipTopic(
            id = "geography",
            titleRu = "География и природа",
            titleRo = "Geografia României",
            icon = "🏔️",
            questions = listOf(
                CitizenshipQA(
                    id = "g1",
                    qRo = "Ce munți traversează România?",
                    qRu = "Какие горы пересекают Румынию?",
                    qTrans = "Че мунць траверсязэ Ромыния?",
                    aRo = "Munții Carpați (Carpații Orientali, Meridionali și Occidentali).",
                    aRu = "Карпатские горы (Восточные, Южные и Западные Карпаты).",
                    aTrans = "Мунций Карпаць."
                ),
                CitizenshipQA(
                    id = "g2",
                    qRo = "Ce mare mărginește România la est?",
                    qRu = "Какое море омывает Румынию на востоке?",
                    qTrans = "Че маре мэрджинеште Ромыния ла ест?",
                    aRo = "Marea Neagră.",
                    aRu = "Чёрное море.",
                    aTrans = "Маря Нягрэ."
                ),
                CitizenshipQA(
                    id = "g3",
                    qRo = "Care este cel mai important fluviu din România?",
                    qRu = "Какая самая важная река (водная артерия) в Румынии?",
                    qTrans = "Каре есте чел май важник флувиу дин Ромыния?",
                    aRo = "Fluviul Dunărea, care se varsă în Marea Neagră prin Delta Dunării.",
                    aRu = "Река Дунай, которая впадает в Чёрное море через дельту Дуная.",
                    aTrans = "Флувиул Дунэря."
                ),
                CitizenshipQA(
                    id = "g4",
                    qRo = "Cu ce țări se învecinează România?",
                    qRu = "С какими странами граничит Румыния?",
                    qTrans = "Ку че цэрь се ынвечинязэ Ромыния?",
                    aRo = "Cu Ucraina, Republica Moldova, Bulgaria, Serbia și Ungaria.",
                    aRu = "С Украиной, Молдовой, Болгарией, Сербией и Венгрией.",
                    aTrans = "Ку Украина, Република Молдова, Булгария, Сербия ши Унгария."
                )
            )
        ),
        CitizenshipTopic(
            id = "commission",
            titleRu = "Типовые вопросы комиссии",
            titleRo = "Întrebări frecvente la comisie",
            icon = "⚖️",
            questions = listOf(
                CitizenshipQA(
                    id = "c1",
                    qRo = "Înțelegeți limba română?",
                    qRu = "Вы понимаете румынский язык?",
                    qTrans = "Ынцеледжець лимба ромынэ?",
                    aRo = "Da, înțeleg și vorbesc puțin. Învăț în fiecare zi.",
                    aRu = "Да, понимаю и немного говорю. Учу каждый день.",
                    aTrans = "Да, ынцелег ши ворбеск пуцин. Ынвэц ын фиекаре зи.",
                    tip = "Никогда не говорите просто 'Nu'. Всегда показывайте готовность говорить."
                ),
                CitizenshipQA(
                    id = "c2",
                    qRo = "Cum ați ajuns astăzi aici?",
                    qRu = "Как вы добрались сегодня сюда?",
                    qTrans = "Кум аць ажунс астэзь айчь?",
                    aRo = "Am venit cu trenul / cu mașina / cu avionul.",
                    aRu = "Я приехал на поезде / на машине / на самолёте.",
                    aTrans = "Ам венит ку тренул / ку машиина / ку авионул."
                ),
                CitizenshipQA(
                    id = "c3",
                    qRo = "Ce zi este astăzi? Cum este vremea afară?",
                    qRu = "Какой сегодня день? Какая погода на улице?",
                    qTrans = "Че зи есте астэзь? Кум есте время афарэ?",
                    aRo = "Astăzi este [luni/marți/miercuri/joi/vineri]. Vremea este frumoasă / caldă / ploioasă.",
                    aRu = "Сегодня [день недели]. Погода хорошая / теплая / дождливая.",
                    aTrans = "Астэзь есте... Время есте фрумоасэ."
                ),
                CitizenshipQA(
                    id = "c4",
                    qRo = "Vă rog să luați loc și să semnați aici.",
                    qRu = "Пожалуйста, присаживайтесь и распишитесь здесь.",
                    qTrans = "Вэ рог сэ луаць лок ши сэ семнаць айчь.",
                    aRo = "Mulțumesc frumos! Cu plăcere.",
                    aRu = "Большое спасибо! С удовольствием.",
                    aTrans = "Мульцумеск фрумос!"
                )
            )
        )
    )

    val dialogs = listOf(
        DialogScenario(
            id = "cafe",
            titleRu = "В кафе / Ресторане",
            titleRo = "La cafenea și restaurant",
            icon = "☕",
            description = "Заказ кофе, напитков и десерта с оплатой картой или наличными.",
            lines = listOf(
                DialogLine("Chelner", false, "Bună ziua! Cu ce vă pot ajuta?", "Добрый день! Чем могу вам помочь?", "Бунэ зиуа! Ку че вэ пот ажута?"),
                DialogLine("Dumneavoastră", true, "Bună ziua! O cafea cu lapte și un croissant, vă rog.", "Добрый день! Кофе с молоком и круассан, пожалуйста.", "Бунэ зиуа! О кафеа ку лапте ши ун круасан, вэ рог."),
                DialogLine("Chelner", false, "Doriți zahăr la cafea?", "Желаете сахар к кофе?", "Дориць захэр ла кафеа?"),
                DialogLine("Dumneavoastră", true, "Fără zahăr, mulțumesc. Cât costă?", "Без сахара, спасибо. Сколько стоит?", "Фэрэ захэр, мульцумеск. Кыт костэ?"),
                DialogLine("Chelner", false, "Costă cincisprezece lei în total.", "Пятнадцать лей всего.", "Костэ чинчиспрезече лей ын тотал."),
                DialogLine("Dumneavoastră", true, "Pot plăti cu cardul?", "Могу я оплатить картой?", "Пот плэти ку кардул?"),
                DialogLine("Chelner", false, "Da, desigur! Apropiați cardul aici. Poftă bună!", "Да, конечно! Приложите карту сюда. Приятного аппетита!", "Да, десигур! Пофтэ бунэ!")
            )
        ),
        DialogScenario(
            id = "airport",
            titleRu = "В аэропорту и на границе",
            titleRo = "La aeroport și vamă",
            icon = "✈️",
            description = "Паспортный контроль, цель визита и багаж.",
            lines = listOf(
                DialogLine("Polițist de frontieră", false, "Bună ziua. Pașaportul dumneavoastră, vă rog.", "Добрый день. Ваш паспорт, пожалуйста.", "Бунэ зиуа. Пашапортул думнявоастрэ, вэ рог."),
                DialogLine("Dumneavoastră", true, "Bună ziua. Poftim pașaportul și actele.", "Добрый день. Вот паспорт и документы.", "Бунэ зиуа. Пофтим пашапортул ши актеле."),
                DialogLine("Polițist de frontieră", false, "Care este scopul călătoriei dumneavoastră?", "Какова цель вашей поездки?", "Каре есте скопул кэлэторией?"),
                DialogLine("Dumneavoastră", true, "Turism și vizitarea familiei. Voi sta două săptămâni.", "Туризм и посещение семьи. Я пробуду две недели.", "Туризм ши визитаря фамилией."),
                DialogLine("Polițist de frontieră", false, "Aveți ceva de declarat la vamă?", "Есть что-то для таможенной декларации?", "Авець чева де декларат ла вамэ?"),
                DialogLine("Dumneavoastră", true, "Nu, doar lucruri personale.", "Нет, только личные вещи.", "Ну, доар лукрурь персонале."),
                DialogLine("Polițist de frontieră", false, "Totul este în regulă. Ședere plăcută în România!", "Всё в порядке. Приятного пребывания в Румынии!", "Тотул есте ын регулэ. Шедере плэкутэ!")
            )
        ),
        DialogScenario(
            id = "shop",
            titleRu = "В магазине и аптеке",
            titleRo = "La magazin și farmacie",
            icon = "🛍️",
            description = "Поиск нужного товара, размер, цена и чек.",
            lines = listOf(
                DialogLine("Vânzător", false, "Bună ziua, căutați ceva anume?", "Добрый день, ищете что-то конкретное?", "Бунэ зиуа, кэутаць чева ануме?"),
                DialogLine("Dumneavoastră", true, "Bună ziua! Unde pot găsi apă plată și fructe?", "Добрый день! Где я могу найти негазированную воду и фрукты?", "Унде пот гэси апэ платэ ши фрукте?"),
                DialogLine("Vânzător", false, "Apa este pe rândul trei, iar fructele la intrare.", "Вода в третьем ряду, а фрукты у входа.", "Апа есте пе рындул трей..."),
                DialogLine("Dumneavoastră", true, "Mulțumesc! Aveți și o pungă, vă rog?", "Спасибо! Есть ли у вас пакет, пожалуйста?", "Мульцумеск! Авець ши о пунгэ?"),
                DialogLine("Vânzător", false, "Desigur, una mare sau mică?", "Конечно, большой или маленький?", "Десигур, уна маре сау микэ?"),
                DialogLine("Dumneavoastră", true, "O pungă mare. Iată banii.", "Большой пакет. Вот деньги.", "О пунгэ маре. Ятэ баний."),
                DialogLine("Vânzător", false, "Iată restul și bonul fiscal. O zi bună!", "Вот сдача и фискальный чек. Хорошего дня!", "Ятэ рестул ши бонул фискал.")
            )
        ),
        DialogScenario(
            id = "doctor",
            titleRu = "У врача / В аптеке",
            titleRo = "La medic și sănătate",
            icon = "🩺",
            description = "Объяснить симптомы, самочувствие и получить рекомендации.",
            lines = listOf(
                DialogLine("Medic", false, "Bună ziua! Ce vă supără? Ce simptome aveți?", "Добрый день! Что вас беспокоит? Какие симптомы?", "Бунэ зиуа! Че вэ супэрэ?"),
                DialogLine("Dumneavoastră", true, "Mă doare capul și am febră de ieri.", "У меня болит голова и температура со вчерашнего дня.", "Мэ доаре капул ши ам фебрэ де йерь."),
                DialogLine("Medic", false, "Aveți tuse sau dureri în gât?", "Есть кашель или боли в горле?", "Авець тусе сау дурерь ын гыт?"),
                DialogLine("Dumneavoastră", true, "Da, mă doare și gâtul când înghit.", "Да, болит и горло, когда глотаю.", "Да, мэ доаре ши гытул кынд ынгхит."),
                DialogLine("Medic", false, "Luați acest medicament de două ori pe zi după masă.", "Принимайте это лекарство два раза в день после еды.", "Луаць ачест медикамент..."),
                DialogLine("Dumneavoastră", true, "Mulțumesc mult, domnule doctor!", "Большое спасибо, доктор!", "Мульцумеск мулт!")
            )
        ),
        DialogScenario(
            id = "hotel",
            titleRu = "Отель и аренда жилья",
            titleRo = "La hotel și cazare",
            icon = "🏨",
            description = "Заселение, ключ от номера, Wi-Fi и завтрак.",
            lines = listOf(
                DialogLine("Recepționer", false, "Bună ziua, bine ați venit! Aveți o rezervare?", "Добрый день, добро пожаловать! У вас есть бронь?", "Бунэ зиуа, бине аць венит!"),
                DialogLine("Dumneavoastră", true, "Bună ziua! Da, am rezervat o cameră pentru două nopți pe numele Popescu.", "Добрый день! Да, я забронировал номер на две ночи на фамилию Попеску.", "Ам резерват о камерэ пентру доуэ нопць..."),
                DialogLine("Recepționer", false, "Perfect. Iată cheia dumneavoastră, camera 305 la etajul trei.", "Отлично. Вот ваш ключ, номер 305 на третьем этаже.", "Перфект. Ятэ кея думнявоастрэ..."),
                DialogLine("Dumneavoastră", true, "Mulțumesc. La ce oră se servește micul dejun?", "Спасибо. В какое время подаётся завтрак?", "Ла че орэ се сервеште микул дежун?"),
                DialogLine("Recepționer", false, "Micul dejun este între orele șapte și zece dimineața.", "Завтрак с семи до десяти утра.", "Микул дежун есте ынтре ореле шапте ши зече..."),
                DialogLine("Dumneavoastră", true, "Care este parola de la Wi-Fi, vă rog?", "Какой пароль от Wi-Fi, пожалуйста?", "Каре есте парола де ла Вай-Фай?"),
                DialogLine("Recepționer", false, "Parola este scrisă pe cartonașul cheii. Sejur plăcut!", "Пароль написан на вкладыше ключа. Приятного пребывания!", "Парола есте скрисэ... Сежур плэкут!")
            )
        ),
        DialogScenario(
            id = "taxi",
            titleRu = "В такси и ориентирование в городе",
            titleRo = "În taxi și pe stradă",
            icon = "🚕",
            description = "Адрес поездки, просьба остановиться и уточнение маршрута.",
            lines = listOf(
                DialogLine("Șofer de taxi", false, "Bună ziua! Unde mergem?", "Добрый день! Куда едем?", "Бунэ зиуа! Унде мерджем?"),
                DialogLine("Dumneavoastră", true, "Bună ziua! La Gara de Nord, vă rog. Mă grăbesc puțin.", "Добрый день! До Северного вокзала, пожалуйста. Я немного спешу.", "Ла Гара де Норд, вэ рог. Мэ грэбеск пуцин."),
                DialogLine("Șofer de taxi", false, "Nicio problemă, ajungem în cincisprezece minute.", "Без проблем, доедем за 15 минут.", "Ничо проблемэ, ажунджем..."),
                DialogLine("Dumneavoastră", true, "Puteți opri aici la colț, lângă farmacie?", "Можете остановиться здесь на углу, возле аптеки?", "Путець опри айчь ла колц?"),
                DialogLine("Șofer de taxi", false, "Sigur, am oprit. Cursa costă douăzeci și cinci de lei.", "Конечно, остановился. Поездка стоит 25 лей.", "Сигур, ам оприт. Курса костэ..."),
                DialogLine("Dumneavoastră", true, "Mulțumesc! Păstrați restul. O zi bună!", "Спасибо! Сдачи не надо (оставьте сдачу). Хорошего дня!", "Мульцумеск! Пэстраць рестул.")
            )
        ),
        DialogScenario(
            id = "train",
            titleRu = "На вокзале (Gara CFR)",
            titleRo = "La gara de tren",
            icon = "🚆",
            description = "Покупка билета на поезд, выбор вагона и время отправления.",
            lines = listOf(
                DialogLine("Casier", false, "Bună ziua, cu ce vă pot ajuta?", "Добрый день, чем могу помочь?", "Бунэ зиуа, ку че вэ пот ажута?"),
                DialogLine("Dumneavoastră", true, "Aș dori un bilet până la Brașov pentru astăzi, vă rog.", "Я хотел бы билет до Брашова на сегодня, пожалуйста.", "Аш дори ун билет пынэ ла Брашов..."),
                DialogLine("Casier", false, "La clasa întâi sau a doua? Trenul InterRegio pleacă la paisprezece treizeci.", "В первый или второй класс? Поезд InterRegio отправляется в 14:30.", "Ла класа ынтый сау а доуа?"),
                DialogLine("Dumneavoastră", true, "La clasa a doua, la fereastră, dacă este posibil.", "Во второй класс, у окна, если возможно.", "Ла класа а доуа, ла фереастрэ..."),
                DialogLine("Casier", false, "Da, locul patruzeci și doi. De pe ce peron pleacă este afișat pe tabelă.", "Да, место 42. С какого перрона отправляется — показано на табло.", "Да, локул патрузечь ши дой..."),
                DialogLine("Dumneavoastră", true, "Mulțumesc frumos! Călătorie plăcută!", "Большое спасибо!", "Мульцумеск фрумос!")
            )
        ),
        DialogScenario(
            id = "bank",
            titleRu = "В банке и обмен валюты",
            titleRo = "La bancă și schimb valutar",
            icon = "💳",
            description = "Открытие счёта, обмен валюты и снятие в банкомате.",
            lines = listOf(
                DialogLine("Funcționar bancar", false, "Bună ziua! Cu ce vă pot fi de folos?", "Добрый день! Чем могу быть полезен?", "Бунэ зиуа! Ку че вэ пот фи де фолос?"),
                DialogLine("Dumneavoastră", true, "Bună ziua. Doresc să deschid un cont bancar în lei.", "Добрый день. Я хочу открыть банковский счёт в леях.", "Дореск сэ дескид ун конт банкар ын лей."),
                DialogLine("Funcționar bancar", false, "Aveți pașaportul și permisul de ședere sau CNP-ul?", "У вас есть паспорт и вид на жительство или CNP?", "Авець пашапортул ши пермисул...?"),
                DialogLine("Dumneavoastră", true, "Da, am toate actele originale aici.", "Да, все оригиналы документов у меня здесь.", "Да, ам тоате актеле оригинале айчь."),
                DialogLine("Funcționar bancar", false, "Vă rog să completați această cerere și să semnați la final.", "Пожалуйста, заполните это заявление и распишитесь в конце.", "Вэ рог сэ комплетаць ачастэ черере..."),
                DialogLine("Dumneavoastră", true, "Mulțumesc! Când va fi gata cardul bancar?", "Спасибо! Когда будет готова банковская карта?", "Кынд ва фи гата кардул банкар?"),
                DialogLine("Funcționar bancar", false, "Cardul va fi gata în cinci zile lucrătoare.", "Карта будет готова через пять рабочих дней.", "Кардул ва фи гата ын чинчь зиле...")
            )
        ),
        DialogScenario(
            id = "anc_oath",
            titleRu = "Присяга ANC / Вопросы комиссии",
            titleRo = "Jurământul de credință ANC",
            icon = "🇷🇴",
            description = "Вопросы консула/комиссии при сдаче присяги на гражданство Румынии.",
            lines = listOf(
                DialogLine("Președintele comisiei", false, "Bună ziua. Cum vă numiți și din ce localitate proveniți?", "Добрый день. Как вас зовут и из какого вы города?", "Бунэ зиуа. Кум вэ нумиць?"),
                DialogLine("Dumneavoastră", true, "Bună ziua, domnule președinte! Mă numesc Alexandru și sunt din Chișinău.", "Добрый день, господин председатель! Меня зовут Александр, я из Кишинёва.", "Бунэ зиуа, домнуле прешединте!"),
                DialogLine("Președintele comisiei", false, "De cât timp învățați limba română?", "Сколько времени вы учите румынский язык?", "Де кыт тимп ынвэцаць лимба ромынэ?"),
                DialogLine("Dumneavoastră", true, "Învăț limba română de mai mult de un an, în fiecare zi.", "Я учу румынский язык больше года, каждый день.", "Ынвэц лимба ромынэ де май мулт де ун ан."),
                DialogLine("Președintele comisiei", false, "Ce simbolizează culorile drapelului României?", "Что символизируют цвета флага Румынии?", "Че симболизязэ кулориле драпелулуй?"),
                DialogLine("Dumneavoastră", true, "Albastru este cerul și libertatea, galbenul este holda bogată, iar roșul este sângele eroilor.", "Синий — небо и свобода, жёлтый — золотые нивы, красный — кровь героев.", "Албастру есте черул, галбенул..."),
                DialogLine("Președintele comisiei", false, "Foarte bine. Sunteți gata să citiți jurământul?", "Очень хорошо. Вы готовы прочитать присягу?", "Фоарте бине. Сунтець гата?"),
                DialogLine("Dumneavoastră", true, "Jur să fiu devotat patriei și poporului român, să apăr drepturile și interesele naționale!", "Клянусь быть преданным родине и румынскому народу, защищать национальные права и интересы!", "Жур сэ фиу девотат патрией ши попорулуй ромын!")
            )
        ),
        DialogScenario(
            id = "restaurant_traditional",
            titleRu = "Традиционный ужин в ресторане",
            titleRo = "Cină tradițională românească",
            icon = "🍲",
            description = "Заказ традиционных блюд: ciorbă de burtă, sarmale, mămăligă и papanași.",
            lines = listOf(
                DialogLine("Ospătar", false, "Bună seara! Aveți o masă rezervată sau doriți la geam?", "Добрый вечер! У вас забронирован столик или хотите у окна?", "Бунэ сяра! Авець о масэ резерватэ?"),
                DialogLine("Dumneavoastră", true, "Bună seara! O masă pentru două persoane lângă geam, vă rog.", "Добрый вечер! Столик на двоих у окна, пожалуйста.", "О масэ пентру доуэ персоане лынгэ джам."),
                DialogLine("Ospătar", false, "Poftiți meniul. Ce doriți să serviți ca fel principal?", "Вот меню. Что желаете на основное блюдо?", "Пофтиць мениул. Че дориць сэ сервиць?"),
                DialogLine("Dumneavoastră", true, "Recomandați-mi vă rog o ciorbă tradițională și sarmale cu mămăliguță.", "Посоветуйте, пожалуйста, традиционную чорбу и сармале с мамалыгой.", "Рекомандаць-ми вэ рог о чорбэ..."),
                DialogLine("Ospătar", false, "Ciorba rădăuțeană este excelentă astăzi! Doriți și desert?", "Чорба рэдэуцянэ сегодня превосходная! Хотите десерт?", "Чорба рэдэуцянэ есте екселентэ!"),
                DialogLine("Dumneavoastră", true, "Da, papanași cu smântână și dulceață de afine, vă rog.", "Да, папанаши со сметаной и черничным вареньем, пожалуйста.", "Да, папанашь ку смынтынэ ши дулчацэ..."),
                DialogLine("Dumneavoastră", true, "Ne aduceți și nota de plată când terminați? Mulțumim!", "Принесёте нам счёт, когда закончите? Спасибо!", "Не адучець ши нота де платэ? Мульцумим!")
            )
        ),
        DialogScenario(
            id = "pharmacy_care",
            titleRu = "В аптеке: лекарства от простуды",
            titleRo = "La farmacie pentru tratament",
            icon = "💊",
            description = "Покупка лекарств от боли в горле, температуры и витаминов.",
            lines = listOf(
                DialogLine("Farmacist", false, "Bună ziua! Cu ce vă pot fi de folos astăzi?", "Добрый день! Чем могу помочь вам сегодня?", "Бунэ зиуа! Ку че вэ пот фи де фолос?"),
                DialogLine("Dumneavoastră", true, "Bună ziua! Mă simt rău, am roșu în gât și strănut des.", "Добрый день! Плохо себя чувствую, болит горло и часто чихаю.", "Мэ симт рэу, ам рошу ын гыт..."),
                DialogLine("Farmacist", false, "Aveți și febră mare sau doar frisoane ușoare?", "У вас высокая температура или только лёгкий озноб?", "Авець ши фебрэ маре?"),
                DialogLine("Dumneavoastră", true, "Doar treizeci și șapte cu cinci. Aveți pastile de supt pentru gât?", "Только 37,5. У вас есть леденцы для рассасывания для горла?", "Доар трейзечь ши шапте ку чинчь..."),
                DialogLine("Farmacist", false, "Da, luați aceste comprimate cu miere și lămâie și paracetamol.", "Да, возьмите эти таблетки с мёдом и лимоном и парацетамол.", "Да, луаць ачесте компримате..."),
                DialogLine("Dumneavoastră", true, "Câte pastile trebuie să iau pe zi?", "Сколько таблеток нужно принимать в день?", "Кыте пастиле требуе сэ яу пе зи?"),
                DialogLine("Farmacist", false, "Câte una la fiecare șase ore, după mâncare. Multă sănătate!", "По одной каждые шесть часов после еды. Здоровья вам!", "Кыте уна ла фиекаре шасе оре. Мултэ сэнэтате!")
            )
        ),
        DialogScenario(
            id = "rent_apartment",
            titleRu = "Аренда квартиры и коммуналка",
            titleRo = "Închirierea unui apartament",
            icon = "🔑",
            description = "Обсуждение аренды с хозяином, залога и коммунальных услуг.",
            lines = listOf(
                DialogLine("Proprietar", false, "Bună ziua! Ați venit să vizionați apartamentul cu două camere?", "Добрый день! Вы пришли посмотреть двухкомнатную квартиру?", "Бунэ зиуа! Аць венит сэ визионаць?"),
                DialogLine("Dumneavoastră", true, "Bună ziua! Da, arată foarte curat și luminos. Cât este chiria lunară?", "Добрый день! Да, выглядит очень чисто и светло. Сколько аренда в месяц?", "Кыт есте кирия лунарэ?"),
                DialogLine("Proprietar", false, "Chiria este patru sute de euro pe lună, plus o lună garanție.", "Аренда 400 евро в месяц, плюс один месяц залог.", "Кирия есте патру суте де еуро..."),
                DialogLine("Dumneavoastră", true, "Cheltuielile de întreținere sunt incluse sau se plătesc separat?", "Коммунальные платежи включены или оплачиваются отдельно?", "Келтуиелиле де ынтрецинере сунт инклусе?"),
                DialogLine("Proprietar", false, "Întreținerea și lumina se plătesc separat, după consum.", "Коммуналка и свет оплачиваются отдельно по счётчику.", "Ынтрецинеря ши лумина се плэтеск сепарат."),
                DialogLine("Dumneavoastră", true, "Putem semna contractul oficial de închiriere începând de luni?", "Мы можем подписать официальный договор аренды с понедельника?", "Путем семна контрактул официал?"),
                DialogLine("Proprietar", false, "Sigur că da, voi pregăti actele necesare.", "Конечно да, я подготовлю необходимые документы.", "Сигур кэ да, вой прегэти актеле.")
            )
        ),
        DialogScenario(
            id = "city_directions",
            titleRu = "Ориентация в городе / Как пройти",
            titleRo = "Orientare în oraș și întrebări pe stradă",
            icon = "🗺️",
            description = "Как дойти до станции метро, центральной площади или музея.",
            lines = listOf(
                DialogLine("Dumneavoastră", true, "Vă rog să mă scuzați, cum pot ajunge la cea mai apropiată stație de metrou?", "Извините, пожалуйста, как мне добраться до ближайшей станции метро?", "Вэ рог сэ мэ скузаць, кум пот ажундже...?"),
                DialogLine("Trecător", false, "Bună ziua! Mergeți drept înainte până la semafor, apoi faceți dreapta.", "Добрый день! Идите прямо до светофора, затем поверните направо.", "Мерджець дрепт ынэинте пынэ ла семафор..."),
                DialogLine("Dumneavoastră", true, "Este departe de mers pe jos sau e mai bine să iau autobuzul?", "Это далеко пешком или лучше сесть на автобус?", "Есте департе де мерс пе жос?"),
                DialogLine("Trecător", false, "Nu, sunt doar cinci minute de mers pe jos, clădirea este mare cu sigla albastră.", "Нет, всего пять минут пешком, здание большое с синей вывеской.", "Ну, сунт доар чинчь минуте..."),
                DialogLine("Dumneavoastră", true, "Vă mulțumesc foarte mult pentru ajutor!", "Большое спасибо за помощь!", "Вэ мульцумеск фоарте мулт!"),
                DialogLine("Trecător", false, "Cu plăcere! O zi minunată vă doresc!", "Пожалуйста! Чудесного вам дня желаю!", "Ку плэчере! О зи минунатэ!")
            )
        ),
        DialogScenario(
            id = "clothes_shopping",
            titleRu = "В магазине одежды и примерочной",
            titleRo = "La magazinul de haine",
            icon = "👕",
            description = "Выбор размера, примерка в кабинке и оплата на кассе.",
            lines = listOf(
                DialogLine("Asistent", false, "Bună ziua! Căutați o mărime anume?", "Добрый день! Ищете определенный размер?", "Бунэ зиуа! Кэутаць о мэриме ануме?"),
                DialogLine("Dumneavoastră", true, "Bună ziua! Îmi place această cămașă. Aveți mărimea M pe albastru?", "Добрый день! Мне нравится эта рубашка. Есть размер M в синем цвете?", "Ымь плаче ачастэ кэмашэ..."),
                DialogLine("Asistent", false, "Da, avem! Poftiți, cabina de probă este liberă în spate.", "Да, есть! Вот, примерочная свободна сзади.", "Да, авем! Кабина де пробэ есте либерэ..."),
                DialogLine("Dumneavoastră", true, "Îmi vine perfect! Unde este casa de marcat?", "Она мне идеально подходит! Где касса?", "Ымь вине перфект! Унде есте каса?"),
                DialogLine("Asistent", false, "Casa este chiar lângă intrare. Doriți să încercați și o curea?", "Касса прямо у входа. Хотите примерить и ремень?", "Каса есте кяр лынгэ интраре."),
                DialogLine("Dumneavoastră", true, "Nu, mulțumesc, doar cămașa pentru astăzi. O iau!", "Нет, спасибо, только рубашку на сегодня. Я её беру!", "Ну, мульцумеск, доар кэмаша.")
            )
        ),

        // ── Повседневные ситуации (в EVERYDAY_DIALOG_IDS) ──
        DialogScenario(
            id = "neighbor",
            titleRu = "Знакомство с соседкой",
            titleRo = "Vecinii din bloc",
            icon = "🏢",
            description = "Познакомиться с соседкой и узнать, когда вывозят мусор.",
            lines = listOf(
                DialogLine("Vecina", false, "Bună ziua! Sunteți noul vecin de la etajul doi?", "Добрый день! Вы новый сосед со второго этажа?", "Бунэ зиуа! Сунтець ноул вечин де ла етажул дой?"),
                DialogLine("Dumneavoastră", true, "Da, m-am mutat săptămâna trecută. Mă numesc Andrei.", "Да, я переехал на прошлой неделе. Меня зовут Андрей.", "Да, м-ам мутат сэптэмына трекутэ. Мэ нумеск Андрей."),
                DialogLine("Vecina", false, "Încântată! Eu sunt Maria, stau la etajul trei.", "Очень приятно! Я Мария, живу на третьем этаже.", "Ынкынтатэ! Еу сунт Мария, стау ла етажул трей."),
                DialogLine("Dumneavoastră", true, "Îmi puteți spune când se ridică gunoiul?", "Подскажете, когда вывозят мусор?", "Ымь путець спуне кынд се ридикэ гуноюл?"),
                DialogLine("Vecina", false, "Gunoiul se ridică marțea și vinerea, dimineața.", "Мусор вывозят по вторникам и пятницам утром.", "Гуноюл се ридикэ марця ши винеря, диминяца."),
                DialogLine("Dumneavoastră", true, "Mulțumesc mult! Dacă aveți nevoie de ceva, sunați la ușa mea.", "Большое спасибо! Если что-то понадобится, звоните мне в дверь.", "Мульцумеск мулт! Дакэ авець невое де чева, сунаць ла уша мя."),
                DialogLine("Vecina", false, "La fel și dumneavoastră. Bine ați venit în bloc!", "И вы тоже. Добро пожаловать в наш дом!", "Ла фел ши думнявоастрэ. Бине аць венит ын блок!")
            )
        ),
        DialogScenario(
            id = "supermarket",
            titleRu = "На кассе в супермаркете",
            titleRo = "La casa de marcat",
            icon = "🛒",
            description = "Карта лояльности, пакет, оплата картой и чек.",
            lines = listOf(
                DialogLine("Casieră", false, "Bună ziua! Aveți card de fidelitate?", "Добрый день! У вас есть карта лояльности?", "Бунэ зиуа! Авець кард де фиделитате?"),
                DialogLine("Dumneavoastră", true, "Nu, nu am. Îmi dați și o pungă, vă rog?", "Нет, нету. Дадите мне ещё пакет, пожалуйста?", "Ну, ну ам. Ымь даць ши о пунгэ, вэ рог?"),
                DialogLine("Casieră", false, "Sigur. Punga costă cincizeci de bani. Totalul este patruzeci și doi de lei.", "Конечно. Пакет стоит 50 бань. Итого 42 лея.", "Сигур. Пунга костэ чинчизечь де бань. Тоталул есте патрузечь ши дой де лей."),
                DialogLine("Dumneavoastră", true, "Plătesc cu cardul. Merge contactless?", "Плачу картой. Можно бесконтактно?", "Плэтеск ку кардул. Мердже контактлес?"),
                DialogLine("Casieră", false, "Da, apropiați cardul de aparat. Doriți bonul?", "Да, приложите карту к терминалу. Чек нужен?", "Да, апропияць кардул де апарат. Дориць бонул?"),
                DialogLine("Dumneavoastră", true, "Da, vă rog. O zi bună!", "Да, пожалуйста. Хорошего дня!", "Да, вэ рог. О зи бунэ!"),
                DialogLine("Casieră", false, "Mulțumim, la fel!", "Спасибо, и вам!", "Мульцумим, ла фел!")
            )
        ),
        DialogScenario(
            id = "market",
            titleRu = "На рынке: овощи и фрукты",
            titleRo = "La piață",
            icon = "🍅",
            description = "Спросить цену, выбрать овощи и посчитать сумму.",
            lines = listOf(
                DialogLine("Vânzătoare", false, "Roșii proaspete, castraveți, ardei! Ce doriți?", "Свежие помидоры, огурцы, перец! Что желаете?", "Роший проаспете, кастравець, ардей! Че дориць?"),
                DialogLine("Dumneavoastră", true, "Cât costă un kilogram de roșii?", "Сколько стоит килограмм помидоров?", "Кыт костэ ун килограм де роший?"),
                DialogLine("Vânzătoare", false, "Opt lei kilogramul. Sunt de la țară, foarte gustoase.", "Восемь лей за килограмм. Деревенские, очень вкусные.", "Опт лей килограмул. Сунт де ла царэ, фоарте густоасе."),
                DialogLine("Dumneavoastră", true, "Atunci vreau două kilograme de roșii și un castravete.", "Тогда мне два килограмма помидоров и один огурец.", "Атунчь вряу доуэ килограме де роший ши ун кастравете."),
                DialogLine("Vânzătoare", false, "Poftiți. Mai doriți ceva? Avem și mere bune.", "Пожалуйста. Что-нибудь ещё? Есть и хорошие яблоки.", "Пофтиць. Май дориць чева? Авем ши мере буне."),
                DialogLine("Dumneavoastră", true, "Nu, mulțumesc. Cât fac toate?", "Нет, спасибо. Сколько за всё?", "Ну, мульцумеск. Кыт фак тоате?"),
                DialogLine("Vânzătoare", false, "Optsprezece lei, vă rog.", "Восемнадцать лей, пожалуйста.", "Оптспрезече лей, вэ рог.")
            )
        ),
        DialogScenario(
            id = "bakery",
            titleRu = "В пекарне утром",
            titleRo = "La brutărie",
            icon = "🥖",
            description = "Купить хлеб, бублики и что-нибудь сладкое.",
            lines = listOf(
                DialogLine("Vânzător", false, "Bună dimineața! Ce vă dau?", "Доброе утро! Что вам дать?", "Бунэ диминяца! Че вэ дау?"),
                DialogLine("Dumneavoastră", true, "Bună dimineața! O pâine albă și doi covrigi, vă rog.", "Доброе утро! Белый хлеб и два бублика, пожалуйста.", "Бунэ диминяца! О пыйне албэ ши дой коврижь, вэ рог."),
                DialogLine("Vânzător", false, "Pâinea e caldă, abia a ieșit din cuptor.", "Хлеб тёплый, только что из печи.", "Пыйня е калдэ, абия а ешит дин куптор."),
                DialogLine("Dumneavoastră", true, "Super! Aveți și ceva dulce, cu brânză?", "Отлично! А есть что-нибудь сладкое, с творогом?", "Супер! Авець ши чева дулче, ку брынзэ?"),
                DialogLine("Vânzător", false, "Da, avem plăcintă cu brânză dulce. Câte bucăți doriți?", "Да, есть пирог со сладким творогом. Сколько штук?", "Да, авем плэчинтэ ку брынзэ дулче. Кыте букэць дориць?"),
                DialogLine("Dumneavoastră", true, "O bucată. Cât costă tot?", "Одну. Сколько стоит всё?", "О букатэ. Кыт костэ тот?"),
                DialogLine("Vânzător", false, "Unsprezece lei. Poftă bună!", "Одиннадцать лей. Приятного аппетита!", "Унспрезече лей. Пофтэ бунэ!")
            )
        ),
        DialogScenario(
            id = "appointment_call",
            titleRu = "Запись к врачу по телефону",
            titleRo = "Programare la medic prin telefon",
            icon = "📞",
            description = "Позвонить в клинику, выбрать время и продиктовать номер.",
            lines = listOf(
                DialogLine("Recepționeră", false, "Clinica Sănătatea, bună ziua! Cu ce vă pot ajuta?", "Клиника «Здоровье», добрый день! Чем могу помочь?", "Клиника Сэнэтатя, бунэ зиуа! Ку че вэ пот ажута?"),
                DialogLine("Dumneavoastră", true, "Bună ziua! Aș dori o programare la medicul de familie.", "Добрый день! Я хотела бы записаться к семейному врачу.", "Бунэ зиуа! Аш дори о програмаре ла медикул де фамилие."),
                DialogLine("Recepționeră", false, "Avem loc mâine la ora zece sau joi după-amiază.", "Есть место завтра в десять или в четверг после обеда.", "Авем лок мыйне ла ора зече сау жой дупэ-амязэ."),
                DialogLine("Dumneavoastră", true, "Mâine la zece este perfect.", "Завтра в десять — отлично.", "Мыйне ла зече есте перфект."),
                DialogLine("Recepționeră", false, "Cum vă numiți și care este numărul dumneavoastră de telefon?", "Как вас зовут и какой у вас номер телефона?", "Кум вэ нумиць ши каре есте нумэрул думнявоастрэ де телефон?"),
                DialogLine("Dumneavoastră", true, "Mă numesc Elena Rusu. Numărul este zero șapte doi doi, unu doi trei, patru cinci șase.", "Меня зовут Елена Русу. Номер 0722 123 456.", "Мэ нумеск Елена Русу. Нумэрул есте зеро шапте дой дой, уну дой трей, патру чинчь шасе."),
                DialogLine("Recepționeră", false, "Gata, sunteți programată. Vă rugăm să veniți cu zece minute mai devreme.", "Готово, вы записаны. Просим прийти на десять минут раньше.", "Гата, сунтець програматэ. Вэ ругэм сэ вениць ку зече минуте май девреме.")
            )
        ),
        DialogScenario(
            id = "courier",
            titleRu = "Курьер привёз посылку",
            titleRo = "Curierul la ușă",
            icon = "📦",
            description = "Получить посылку, оплатить наложенный платёж и расписаться.",
            lines = listOf(
                DialogLine("Curier", false, "Bună ziua! Am un colet pentru dumneavoastră.", "Добрый день! У меня для вас посылка.", "Бунэ зиуа! Ам ун колет пентру думнявоастрэ."),
                DialogLine("Dumneavoastră", true, "Minunat! Trebuie să plătesc ceva?", "Замечательно! Мне нужно что-то платить?", "Минунат! Требуе сэ плэтеск чева?"),
                DialogLine("Curier", false, "Da, este cu plata la livrare: o sută douăzeci de lei.", "Да, оплата при получении: 120 лей.", "Да, есте ку плата ла ливраре: о сутэ доуэзечь де лей."),
                DialogLine("Dumneavoastră", true, "Pot plăti cu cardul sau doar numerar?", "Можно картой или только наличными?", "Пот плэти ку кардул сау доар нумерар?"),
                DialogLine("Curier", false, "Și cu cardul. Semnați aici, vă rog.", "Можно и картой. Распишитесь здесь, пожалуйста.", "Ши ку кардул. Семнаць айчь, вэ рог."),
                DialogLine("Dumneavoastră", true, "Gata. Mulțumesc și spor la treabă!", "Готово. Спасибо и удачной работы!", "Гата. Мульцумеск ши спор ла трябэ!")
            )
        ),
        DialogScenario(
            id = "first_workday",
            titleRu = "Первый день на новой работе",
            titleRo = "Prima zi la serviciu",
            icon = "💼",
            description = "Знакомство с начальницей и коллегой, рабочий график.",
            lines = listOf(
                DialogLine("Șefa", false, "Bună dimineața! Bine ai venit în echipă!", "Доброе утро! Добро пожаловать в команду!", "Бунэ диминяца! Бине ай венит ын екипэ!"),
                DialogLine("Dumneavoastră", true, "Bună dimineața! Mulțumesc, mă bucur să fiu aici.", "Доброе утро! Спасибо, я рад быть здесь.", "Бунэ диминяца! Мульцумеск, мэ букур сэ фиу айчь."),
                DialogLine("Șefa", false, "Acesta este biroul tău, iar el este Mihai, colegul tău.", "Это твой стол, а это Михай, твой коллега.", "Ачеста есте бироул тэу, яр ел есте Михай, колегул тэу."),
                DialogLine("Dumneavoastră", true, "Încântat, Mihai! La ce oră începe programul?", "Очень приятно, Михай! Во сколько начинается рабочий день?", "Ынкынтат, Михай! Ла че орэ ынчепе програмул?"),
                DialogLine("Mihai", false, "Programul este de la nouă la cinci, cu o pauză de masă la prânz.", "Работаем с девяти до пяти, с перерывом на обед.", "Програмул есте де ла ноуэ ла чинчь, ку о паузэ де масэ ла прынз."),
                DialogLine("Dumneavoastră", true, "Perfect. Dacă am întrebări, te pot întreba pe tine?", "Отлично. Если будут вопросы, можно спрашивать тебя?", "Перфект. Дакэ ам ынтребэрь, те пот ынтреба пе тине?"),
                DialogLine("Mihai", false, "Sigur, oricând! Hai să-ți arăt unde este bucătăria.", "Конечно, в любое время! Давай покажу, где кухня.", "Сигур, орикынд! Хай сэ-ць арэт унде есте букэтэрия.")
            )
        ),
        DialogScenario(
            id = "plumber",
            titleRu = "Вызов сантехника",
            titleRo = "Chemăm instalatorul",
            icon = "🔧",
            description = "Описать поломку, назвать адрес и договориться о времени.",
            lines = listOf(
                DialogLine("Dumneavoastră", true, "Bună ziua! Am o problemă: curge apa de la chiuveta din bucătărie.", "Добрый день! У меня проблема: течёт вода из раковины на кухне.", "Бунэ зиуа! Ам о проблемэ: курдже апа де ла кювета дин букэтэрие."),
                DialogLine("Instalator", false, "Înțeleg. Care este adresa dumneavoastră?", "Понимаю. Какой у вас адрес?", "Ынцелег. Каре есте адреса думнявоастрэ?"),
                DialogLine("Dumneavoastră", true, "Strada Florilor numărul șapte, apartamentul doisprezece.", "Улица Флорилор, дом семь, квартира двенадцать.", "Страда Флорилор нумэрул шапте, апартаментул дойспрезече."),
                DialogLine("Instalator", false, "Pot să vin astăzi după ora patru. Vă convine?", "Могу прийти сегодня после четырёх. Вам удобно?", "Пот сэ вин астэзь дупэ ора патру. Вэ конвине?"),
                DialogLine("Dumneavoastră", true, "Da, îmi convine. Cât costă deplasarea?", "Да, удобно. Сколько стоит выезд?", "Да, ымь конвине. Кыт костэ депласаря?"),
                DialogLine("Instalator", false, "Deplasarea este cincizeci de lei, iar reparația o vedem la fața locului.", "Выезд — 50 лей, а ремонт оценим на месте.", "Депласаря есте чинчизечь де лей, яр репарация о ведем ла фаца локулуй."),
                DialogLine("Dumneavoastră", true, "Bine, vă aștept. Mulțumesc!", "Хорошо, жду вас. Спасибо!", "Бине, вэ аштепт. Мульцумеск!")
            )
        ),
        DialogScenario(
            id = "barber",
            titleRu = "В парикмахерской",
            titleRo = "La frizerie",
            icon = "💈",
            description = "Объяснить, как подстричь, и расплатиться.",
            lines = listOf(
                DialogLine("Frizer", false, "Bună ziua! Luați loc. Cum vreți să vă tund?", "Добрый день! Присаживайтесь. Как вас подстричь?", "Бунэ зиуа! Луаць лок. Кум вряць сэ вэ тунд?"),
                DialogLine("Dumneavoastră", true, "Mai scurt pe părți și puțin deasupra, vă rog.", "Покороче по бокам и чуть-чуть сверху, пожалуйста.", "Май скурт пе пэрць ши пуцин деасупра, вэ рог."),
                DialogLine("Frizer", false, "Doriți să vă spăl și părul?", "Голову тоже помыть?", "Дориць сэ вэ спэл ши пэрул?"),
                DialogLine("Dumneavoastră", true, "Da, vă rog. Cât durează?", "Да, пожалуйста. Сколько это займёт?", "Да, вэ рог. Кыт дурязэ?"),
                DialogLine("Frizer", false, "Cam treizeci de minute. ... Gata! Vă place așa?", "Около получаса. ... Готово! Вам так нравится?", "Кам трейзечь де минуте. ... Гата! Вэ плаче аша?"),
                DialogLine("Dumneavoastră", true, "Da, arată foarte bine! Cât vă datorez?", "Да, очень хорошо! Сколько я вам должен?", "Да, арятэ фоарте бине! Кыт вэ даторез?"),
                DialogLine("Frizer", false, "Șaizeci de lei. Vă mai așteptăm!", "Шестьдесят лей. Ждём вас снова!", "Шайзечь де лей. Вэ май аштептэм!")
            )
        ),
        DialogScenario(
            id = "bus",
            titleRu = "В автобусе: билет и остановка",
            titleRo = "În autobuz",
            icon = "🚌",
            description = "Узнать маршрут, оплатить проезд и спросить, где выходить.",
            lines = listOf(
                DialogLine("Dumneavoastră", true, "Scuzați-mă, autobuzul acesta merge spre centru?", "Извините, этот автобус идёт в центр?", "Скузаци-мэ, аутобузул ачеста мердже спре чентру?"),
                DialogLine("Șofer", false, "Da, dar trebuie să validați biletul sau cardul.", "Да, но нужно прокомпостировать билет или карту.", "Да, дар требуе сэ валидаць билетул сау кардул."),
                DialogLine("Dumneavoastră", true, "Unde pot cumpăra un bilet?", "Где можно купить билет?", "Унде пот кумпэра ун билет?"),
                DialogLine("Șofer", false, "Puteți plăti direct cu cardul bancar la aparatul de lângă ușă.", "Можно оплатить банковской картой в аппарате у двери.", "Путець плэти директ ку кардул банкар ла апаратул де лынгэ ушэ."),
                DialogLine("Dumneavoastră", true, "La ce stație trebuie să cobor pentru Piața Unirii?", "На какой остановке мне выйти к площади Унирии?", "Ла че стацие требуе сэ кобор пентру Пяца Унирий?"),
                DialogLine("Șofer", false, "Peste patru stații. Vă anunț eu.", "Через четыре остановки. Я вам скажу.", "Песте патру стаций. Вэ анунц еу."),
                DialogLine("Dumneavoastră", true, "Mulțumesc frumos!", "Большое спасибо!", "Мульцумеск фрумос!")
            )
        ),
        DialogScenario(
            id = "weekend_plans",
            titleRu = "Планы на выходные с подругой",
            titleRo = "Planuri pentru weekend",
            icon = "🎬",
            description = "Договориться сходить в кино: день, время и место встречи.",
            lines = listOf(
                DialogLine("Prietena", false, "Salut! Ce faci în weekend?", "Привет! Что делаешь на выходных?", "Салут! Че фачь ын уикенд?"),
                DialogLine("Dumneavoastră", true, "Încă nu știu. Sâmbătă dimineață fac curățenie, apoi sunt liber.", "Ещё не знаю. В субботу утром убираюсь, потом свободен.", "Ынкэ ну штиу. Сымбэтэ диминяцэ фак курэцение, апой сунт либер."),
                DialogLine("Prietena", false, "Vrei să mergem la un film sâmbătă seara?", "Хочешь, сходим в кино в субботу вечером?", "Врей сэ мерджем ла ун филм сымбэтэ сяра?"),
                DialogLine("Dumneavoastră", true, "Da, cu plăcere! La ce oră?", "Да, с удовольствием! Во сколько?", "Да, ку плэчере! Ла че орэ?"),
                DialogLine("Prietena", false, "Filmul începe la opt. Ne vedem la șapte și jumătate la intrare.", "Фильм в восемь. Встретимся в половине восьмого у входа.", "Филмул ынчепе ла опт. Не ведем ла шапте ши жумэтате ла интраре."),
                DialogLine("Dumneavoastră", true, "Perfect. Iau eu biletele online.", "Отлично. Я куплю билеты онлайн.", "Перфект. Яу еу билетеле онлайн."),
                DialogLine("Prietena", false, "Super! Ne vedem sâmbătă!", "Супер! Увидимся в субботу!", "Супер! Не ведем сымбэтэ!")
            )
        ),
        DialogScenario(
            id = "sim_card",
            titleRu = "Покупка SIM-карты",
            titleRo = "La operatorul de telefonie",
            icon = "📱",
            description = "Выбрать тариф с интернетом и оформить SIM-карту по паспорту.",
            lines = listOf(
                DialogLine("Consultant", false, "Bună ziua! Cu ce vă pot ajuta?", "Добрый день! Чем могу помочь?", "Бунэ зиуа! Ку че вэ пот ажута?"),
                DialogLine("Dumneavoastră", true, "Bună ziua! Aș vrea o cartelă SIM cu internet.", "Добрый день! Мне нужна SIM-карта с интернетом.", "Бунэ зиуа! Аш вря о картелэ сим ку интернет."),
                DialogLine("Consultant", false, "Avem un abonament cu treizeci de gigabytes pe lună, la douăzeci și cinci de lei.", "Есть тариф: 30 гигабайт в месяц за 25 лей.", "Авем ун абонамент ку трейзечь де гигабайць пе лунэ, ла доуэзечь ши чинчь де лей."),
                DialogLine("Dumneavoastră", true, "Sunt incluse și minute în rețea?", "А минуты внутри сети включены?", "Сунт инклусе ши минуте ын рецея?"),
                DialogLine("Consultant", false, "Da, minute nelimitate în rețea. Am nevoie de un act de identitate.", "Да, безлимит внутри сети. Мне нужен документ, удостоверяющий личность.", "Да, минуте нелимитате ын рецея. Ам невое де ун акт де идентитате."),
                DialogLine("Dumneavoastră", true, "Poftiți pașaportul.", "Вот паспорт.", "Пофтиць пашапортул."),
                DialogLine("Consultant", false, "Mulțumesc. Cartela va fi activă în cinci minute.", "Спасибо. Карта заработает через пять минут.", "Мульцумеск. Картела ва фи активэ ын чинчь минуте.")
            )
        ),
        DialogScenario(
            id = "weather_talk",
            titleRu = "Разговор о погоде с коллегой",
            titleRo = "Despre vreme, la birou",
            icon = "❄️",
            description = "Поговорить о холоде и снеге, выпить горячего чаю.",
            lines = listOf(
                DialogLine("Colega", false, "Ce frig e azi! Ai văzut câtă zăpadă a căzut?", "Как холодно сегодня! Видел, сколько снега выпало?", "Че фриг е азь! Ай вэзут кытэ зэпадэ а кэзут?"),
                DialogLine("Dumneavoastră", true, "Da, am venit pe jos și mi-au înghețat mâinile.", "Да, я шёл пешком, и у меня замёрзли руки.", "Да, ам венит пе жос ши ми-ау ынгецат мыйниле."),
                DialogLine("Colega", false, "Vrei un ceai cald? Tocmai am făcut.", "Хочешь горячего чаю? Я только что заварила.", "Врей ун чай калд? Токмай ам фэкут."),
                DialogLine("Dumneavoastră", true, "Da, mulțumesc, cu lămâie dacă se poate.", "Да, спасибо, с лимоном, если можно.", "Да, мульцумеск, ку лэмые дакэ се поате."),
                DialogLine("Colega", false, "Am auzit că mâine va fi și mai frig, minus zece grade.", "Говорят, завтра будет ещё холоднее, минус десять.", "Ам аузит кэ мыйне ва фи ши май фриг, минус зече граде."),
                DialogLine("Dumneavoastră", true, "Atunci mâine iau autobuzul și o căciulă!", "Тогда завтра поеду на автобусе и в шапке!", "Атунчь мыйне яу аутобузул ши о кэчулэ!")
            )
        ),
        DialogScenario(
            id = "kindergarten",
            titleRu = "Разговор с воспитательницей",
            titleRo = "La grădiniță",
            icon = "🧸",
            description = "Узнать, как прошёл день ребёнка, и что принести завтра.",
            lines = listOf(
                DialogLine("Educatoarea", false, "Bună ziua! Sunteți mama lui Luca?", "Добрый день! Вы мама Луки?", "Бунэ зиуа! Сунтець мама луй Лука?"),
                DialogLine("Dumneavoastră", true, "Da, eu sunt. Cum s-a purtat azi?", "Да, это я. Как он сегодня себя вёл?", "Да, еу сунт. Кум с-а пуртат азь?"),
                DialogLine("Educatoarea", false, "Foarte bine! A mâncat tot și s-a jucat frumos cu ceilalți copii.", "Очень хорошо! Всё съел и хорошо играл с другими детьми.", "Фоарте бине! А мынкат тот ши с-а жукат фрумос ку чейалць копий."),
                DialogLine("Dumneavoastră", true, "Mă bucur. A dormit la prânz?", "Я рада. Он спал днём?", "Мэ букур. А дормит ла прынз?"),
                DialogLine("Educatoarea", false, "Da, o oră și jumătate. Mâine avem serbare, vă rog să-i aduceți o cămașă albă.", "Да, полтора часа. Завтра утренник, принесите ему, пожалуйста, белую рубашку.", "Да, о орэ ши жумэтате. Мыйне авем сербаре, вэ рог сэ-й адучець о кэмашэ албэ."),
                DialogLine("Dumneavoastră", true, "Sigur, nu uit. La revedere și mulțumesc!", "Конечно, не забуду. До свидания и спасибо!", "Сигур, ну уйт. Ла реведере ши мульцумеск!")
            )
        ),
        DialogScenario(
            id = "food_delivery",
            titleRu = "Заказ еды по телефону",
            titleRo = "Comandă de mâncare la telefon",
            icon = "🍕",
            description = "Заказать пиццу и напитки, продиктовать адрес и узнать сумму.",
            lines = listOf(
                DialogLine("Operatoare", false, "Pizzeria Bella, bună seara!", "Пиццерия «Белла», добрый вечер!", "Пицерия Бела, бунэ сяра!"),
                DialogLine("Dumneavoastră", true, "Bună seara! Aș vrea să comand o pizza mare cu ciuperci și o salată.", "Добрый вечер! Я хочу заказать большую пиццу с грибами и салат.", "Бунэ сяра! Аш вря сэ команд о пица маре ку чуперчь ши о салатэ."),
                DialogLine("Operatoare", false, "Doriți și ceva de băut?", "Что-нибудь выпить?", "Дориць ши чева де бэут?"),
                DialogLine("Dumneavoastră", true, "Da, două sucuri de portocale. În cât timp ajunge comanda?", "Да, два апельсиновых сока. Через сколько привезут заказ?", "Да, доуэ сукурь де портокале. Ын кыт тимп ажундже команда?"),
                DialogLine("Operatoare", false, "În aproximativ patruzeci de minute. Care este adresa?", "Примерно через сорок минут. Какой адрес?", "Ын апроксиматив патрузечь де минуте. Каре есте адреса?"),
                DialogLine("Dumneavoastră", true, "Bulevardul Unirii numărul zece, scara B, apartamentul cinci.", "Бульвар Унирий, дом 10, подъезд Б, квартира 5.", "Булевардул Унирий нумэрул зече, скара бе, апартаментул чинчь."),
                DialogLine("Operatoare", false, "Am notat. Totalul este nouăzeci și cinci de lei, plătiți la livrare.", "Записала. Итого 95 лей, оплата при доставке.", "Ам нотат. Тоталул есте ноуэзечь ши чинчь де лей, плэтиць ла ливраре.")
            )
        ),
        DialogScenario(
            id = "gym",
            titleRu = "Абонемент в спортзал",
            titleRo = "La sala de sport",
            icon = "🏋️",
            description = "Узнать цену абонемента, часы работы и что взять с собой.",
            lines = listOf(
                DialogLine("Recepționer", false, "Bună ziua! Doriți un abonament?", "Добрый день! Хотите абонемент?", "Бунэ зиуа! Дориць ун абонамент?"),
                DialogLine("Dumneavoastră", true, "Da. Cât costă un abonament lunar?", "Да. Сколько стоит абонемент на месяц?", "Да. Кыт костэ ун абонамент лунар?"),
                DialogLine("Recepționer", false, "O sută cincizeci de lei pe lună, cu acces nelimitat.", "150 лей в месяц, безлимитный доступ.", "О сутэ чинчизечь де лей пе лунэ, ку акчес нелимитат."),
                DialogLine("Dumneavoastră", true, "Sala este deschisă și duminica?", "Зал открыт и по воскресеньям?", "Сала есте дескисэ ши думиника?"),
                DialogLine("Recepționer", false, "Da, în weekend suntem deschiși de la opt la opt.", "Да, на выходных работаем с восьми до восьми.", "Да, ын уикенд сунтем дескишь де ла опт ла опт."),
                DialogLine("Dumneavoastră", true, "Bine, îl iau. Am nevoie de prosop?", "Хорошо, беру. Нужно полотенце?", "Бине, ыл яу. Ам невое де просоп?"),
                DialogLine("Recepționer", false, "Da, vă rugăm să aveți un prosop și încălțăminte de sală.", "Да, пожалуйста, возьмите полотенце и сменную спортивную обувь.", "Да, вэ ругэм сэ авець ун просоп ши ынкэлцэминте де салэ.")
            )
        )
    )

    private val EVERYDAY_DIALOG_IDS = setOf(
        "neighbor", "supermarket", "market", "bakery", "appointment_call", "courier",
        "first_workday", "plumber", "barber", "bus", "weekend_plans", "sim_card",
        "weather_talk", "kindergarten", "food_delivery", "gym"
    )

    /**
     * Порядок диалогов для этапа 8 ежедневного урока: тематические и бытовые
     * сценарии чередуются, чтобы жизненные ситуации встречались с первых дней.
     */
    val dailyDialogs: List<DialogScenario> by lazy {
        val (everyday, themed) = dialogs.partition { it.id in EVERYDAY_DIALOG_IDS }
        val out = mutableListOf<DialogScenario>()
        for (i in 0 until maxOf(everyday.size, themed.size)) {
            themed.getOrNull(i)?.let { out += it }
            everyday.getOrNull(i)?.let { out += it }
        }
        out
    }
}
