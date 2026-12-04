package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.*

object EnglishData {

    val words: List<Word> by lazy {
        listOf(
            // Day 1: Приветствия и базовая вежливость
            Word("en-1-1", "hello", "здравствуйте / привет", "хэлло́у", 1, listOf(
                Example("Hello, how are you today?", "Здравствуйте, как ваши дела сегодня?", "хэлло́у хау ар ю тудэ́й"),
                Example("Hello everyone!", "Всем привет!", "хэлло́у э́вриуан")
            )),
            Word("en-1-2", "thank you", "спасибо", "сэнк ю", 1, listOf(
                Example("Thank you very much for your help.", "Большое спасибо за вашу помощь.", "сэнк ю вэ́ри мач фор ёр хэлп"),
                Example("Thank you, have a nice day!", "Спасибо, хорошего дня!", "сэнк ю хэв э найс дэй")
            )),
            Word("en-1-3", "please", "пожалуйста (в просьбах)", "плиз", 1, listOf(
                Example("Could you help me, please?", "Не могли бы вы мне помочь, пожалуйста?", "куд ю хэлп ми плиз"),
                Example("A cup of tea, please.", "Чашку чая, пожалуйста.", "э кап ов ти плиз")
            )),
            Word("en-1-4", "excuse me", "извините (для привлечения внимания)", "экскью́з ми", 1, listOf(
                Example("Excuse me, where is the station?", "Извините, где находится вокзал?", "экскью́з ми уэ́р из зэ стэ́йшн"),
                Example("Excuse me, is this seat free?", "Простите, это место свободно?", "экскью́з ми из зис сит фри")
            )),
            Word("en-1-5", "sorry", "извините / мне жаль", "со́ри", 1, listOf(
                Example("I am so sorry I am late.", "Мне очень жаль, что я опоздал.", "ай эм со́у со́ри ай эм лэйт"),
                Example("Sorry about that.", "Извините за это.", "со́ри эба́ут зэт")
            )),
            Word("en-1-6", "goodbye", "до свидания", "гудба́й", 1, listOf(
                Example("Goodbye, see you tomorrow!", "До свидания, увидимся завтра!", "гудба́й си ю тумо́роу"),
                Example("Goodbye and take care.", "До свидания и берегите себя.", "гудба́й энд тэйк кэ́р")
            )),
            Word("en-1-7", "yes", "да", "йес", 1, listOf(
                Example("Yes, of course.", "Да, конечно.", "йес ов корс"),
                Example("Yes, I agree with you.", "Да, я согласен с вами.", "йес ай эгри́ уиз ю")
            )),
            Word("en-1-8", "no", "нет", "но́у", 1, listOf(
                Example("No problem at all.", "Вообще никаких проблем.", "но́у про́блем эт ол"),
                Example("No, thank you, I'm fine.", "Нет, спасибо, всё в порядке.", "но́у сэнк ю айм файн")
            )),
            Word("en-1-9", "welcome", "добро пожаловать", "уэ́лкам", 1, listOf(
                Example("Welcome to London!", "Добро пожаловать в Лондон!", "уэ́лкам ту ла́ндан"),
                Example("You are always welcome here.", "Вам здесь всегда рады.", "ю ар о́луэйз уэ́лкам хир")
            )),
            Word("en-1-10", "friend", "друг / подруга", "фрэнд", 1, listOf(
                Example("He is my best friend.", "Он мой лучший друг.", "хи из май бэст фрэнд"),
                Example("We are good friends.", "Мы хорошие друзья.", "уи ар гуд фрэндз")
            )),

            // Day 2: Вопросительные слова и знакомство
            Word("en-2-1", "what", "что / какой", "уот", 2, listOf(
                Example("What is your name?", "Как вас зовут?", "уот из ёр нэйм"),
                Example("What do you want to drink?", "Что вы хотите выпить?", "уот ду ю уо́нт ту дринк")
            )),
            Word("en-2-2", "where", "где / куда", "уэ́р", 2, listOf(
                Example("Where do you live?", "Где вы живёте?", "уэ́р ду ю лив"),
                Example("Where is the nearest pharmacy?", "Где ближайшая аптека?", "уэ́р из зэ ни́рист фа́рмаси")
            )),
            Word("en-2-3", "when", "когда", "уэн", 2, listOf(
                Example("When does the train arrive?", "Когда прибывает поезд?", "уэн даз зэ трэйн эра́йв"),
                Example("When can we meet?", "Когда мы можем встретиться?", "уэн кэн уи мит")
            )),
            Word("en-2-4", "why", "почему / зачем", "уай", 2, listOf(
                Example("Why are you studying English?", "Почему вы учите английский?", "уай ар ю ста́диинг и́нглиш"),
                Example("Why is the shop closed today?", "Почему магазин сегодня закрыт?", "уай из зэ шоп кло́узд тудэ́й")
            )),
            Word("en-2-5", "how", "как / каким образом", "хау", 2, listOf(
                Example("How much does this cost?", "Сколько это стоит?", "хау мач даз зис кост"),
                Example("How are things going?", "Как идут дела?", "хау ар сингз го́уинг")
            )),
            Word("en-2-6", "who", "кто", "ху", 2, listOf(
                Example("Who is that person?", "Кто тот человек?", "ху из зэт пёрсон"),
                Example("Who called you yesterday?", "Кто звонил тебе вчера?", "ху колд ю йе́стэрдэй")
            )),
            Word("en-2-7", "name", "имя", "нэйм", 2, listOf(
                Example("My name is Alex.", "Меня зовут Алекс.", "май нэйм из э́лекс"),
                Example("Could you spell your name?", "Не могли бы вы назвать имя по буквам?", "куд ю спэл ёр нэйм")
            )),
            Word("en-2-8", "meet", "встречать / знакомиться", "мит", 2, listOf(
                Example("Nice to meet you!", "Приятно познакомиться!", "найс ту мит ю"),
                Example("Let's meet at six o'clock.", "Давай встретимся в шесть часов.", "лэтс мит эт сикс окло́к")
            )),
            Word("en-2-9", "live", "жить", "лив", 2, listOf(
                Example("I live in a big city.", "Я живу в большом городе.", "ай лив ин э биг си́ти"),
                Example("Where do your parents live?", "Где живут ваши родители?", "уэ́р ду ёр пэ́рэнтс лив")
            )),
            Word("en-2-10", "speak", "говорить / разговаривать", "спик", 2, listOf(
                Example("Do you speak English?", "Вы говорите по-английски?", "ду ю спик и́нглиш"),
                Example("I speak a little English.", "Я немного говорю по-английски.", "ай спик э литл и́нглиш")
            )),

            // Day 3: В кафе, еда и напитки
            Word("en-3-1", "water", "вода", "уо́тэр", 3, listOf(
                Example("A glass of still water, please.", "Стакан негазированной воды, пожалуйста.", "э глас ов стил уо́тэр плиз"),
                Example("Do you drink enough water?", "Ты пьёшь достаточно воды?", "ду ю дринк ина́ф уо́тэр")
            )),
            Word("en-3-2", "coffee", "кофе", "ко́фи", 3, listOf(
                Example("I'd like a hot black coffee.", "Я бы хотел горячий черный кофе.", "айд лайк э хот блэк ко́фи"),
                Example("Coffee with milk and sugar, please.", "Кофе с молоком и сахаром, пожалуйста.", "ко́фи уиз милк энд шу́гар плиз")
            )),
            Word("en-3-3", "tea", "чай", "ти", 3, listOf(
                Example("Green tea or black tea?", "Зеленый или черный чай?", "грин ти ор блэк ти"),
                Example("Would you like some tea?", "Хотите чаю?", "вуд ю лайк сам ти")
            )),
            Word("en-3-4", "bread", "хлеб", "брэд", 3, listOf(
                Example("Fresh bread smells wonderful.", "Свежий хлеб пахнет чудесно.", "фрэш брэд смэлз уа́ндэрфул"),
                Example("Can we have some bread, please?", "Можно нам немного хлеба, пожалуйста?", "кэн уи хэв сам брэд плиз")
            )),
            Word("en-3-5", "breakfast", "завтрак", "брэ́кфаст", 3, listOf(
                Example("What do you usually eat for breakfast?", "Что ты обычно ешь на завтрак?", "уот ду ю ю́жуэли ит фор брэ́кфаст"),
                Example("Breakfast is included in the price.", "Завтрак включен в стоимость.", "брэ́кфаст из инклу́дид ин зэ прайс")
            )),
            Word("en-3-6", "lunch", "обед", "ланч", 3, listOf(
                Example("Let's go for lunch together.", "Пойдем пообедаем вместе.", "лэтс го́у фор ланч тугэ́зэр"),
                Example("I have lunch at one o'clock.", "Я обедаю в час дня.", "ай хэв ланч эт уан окло́к")
            )),
            Word("en-3-7", "dinner", "ужин", "ди́нэр", 3, listOf(
                Example("Dinner is ready, come to the table.", "Ужин готов, садитесь за стол.", "ди́нэр из рэ́ди кам ту зэ тэйбл"),
                Example("We cooked a delicious dinner.", "Мы приготовили вкусный ужин.", "уи кукт э дэли́шес ди́нэр")
            )),
            Word("en-3-8", "bill", "счёт (в ресторане)", "бил", 3, listOf(
                Example("Could we have the bill, please?", "Можно нам счет, пожалуйста?", "куд уи хэв зэ бил плиз"),
                Example("Is the tip included in the bill?", "Чаевые включены в счет?", "из зэ тип инклу́дид ин зэ бил")
            )),
            Word("en-3-9", "delicious", "очень вкусный", "дэли́шес", 3, listOf(
                Example("This soup is absolutely delicious!", "Этот суп невероятно вкусный!", "зис суп из э́бсолютли дэли́шес"),
                Example("Thank you for the delicious meal.", "Спасибо за вкусное угощение.", "сэнк ю фор зэ дэли́шес мил")
            )),
            Word("en-3-10", "menu", "меню", "мэ́нью", 3, listOf(
                Example("Could I see the dessert menu?", "Могу я взглянуть на десертное меню?", "куд ай си зэ дизё́рт мэ́нью"),
                Example("Everything on the menu looks great.", "Всё в меню выглядит отлично.", "э́врисинг он зэ мэ́нью лукс грэйт")
            )),

            // Day 4: Город, транспорт и ориентация
            Word("en-4-1", "street", "улица", "стрит", 4, listOf(
                Example("The hotel is on this street.", "Отель находится на этой улице.", "зэ хоутэ́л из он зис стрит"),
                Example("Cross the street carefully.", "Переходите улицу осторожно.", "крос зэ стрит кэ́рфули")
            )),
            Word("en-4-2", "bus", "автобус", "бас", 4, listOf(
                Example("Which bus goes to the center?", "Какой автобус идет в центр?", "уич бас го́уз ту зэ сэ́нтэр"),
                Example("The bus stops right here.", "Автобус останавливается прямо здесь.", "зэ бас стопс райт хир")
            )),
            Word("en-4-3", "train", "поезд", "трэйн", 4, listOf(
                Example("The train departs from platform two.", "Поезд отправляется со второй платформы.", "зэ трэйн дипа́ртс фром плэ́тформ ту"),
                Example("I take the train to work every day.", "Я каждый день езжу на работу на поезде.", "ай тэйк зэ трэйн ту уёрк э́ври дэй")
            )),
            Word("en-4-4", "station", "станция / вокзал", "стэ́йшн", 4, listOf(
                Example("Turn right after the railway station.", "Поверните направо после железнодорожного вокзала.", "тёрн райт а́фтэр зэ рэ́йлвэй стэ́йшн"),
                Example("We arrived at the subway station.", "Мы прибыли на станцию метро.", "уи эра́йвд эт зэ са́буэй стэ́йшн")
            )),
            Word("en-4-5", "airport", "аэропорт", "э́рпорт", 4, listOf(
                Example("How long does it take to get to the airport?", "Сколько времени занимает дорога в аэропорт?", "хау лонг даз ит тэйк ту гет ту зи э́рпорт"),
                Example("My flight departs from Terminal 2.", "Мой рейс вылетает из Терминала 2.", "май флайт дипа́ртс фром тэ́рминал ту")
            )),
            Word("en-4-6", "ticket", "билет", "ти́кит", 4, listOf(
                Example("One single ticket to London, please.", "Один билет в один конец до Лондона, пожалуйста.", "уан сингл ти́кит ту ла́ндан плиз"),
                Example("Do you have your ticket ready?", "Ваш билет наготове?", "ду ю хэв ёр ти́кит рэ́ди")
            )),
            Word("en-4-7", "left", "лево / налево", "лэфт", 4, listOf(
                Example("Turn left at the next traffic lights.", "Поверните налево на следующем светофоре.", "тёрн лэфт эт зэ нэкст трэ́фик лайтс"),
                Example("The bank is on your left side.", "Банк находится слева от вас.", "зэ бэнк из он ёр лэфт сайд")
            )),
            Word("en-4-8", "right", "право / направо / правильный", "райт", 4, listOf(
                Example("Turn right into King Street.", "Поверните направо на Кинг-стрит.", "тёрн райт и́нту кинг стрит"),
                Example("You are absolutely right.", "Вы совершенно правы.", "ю ар э́бсолютли райт")
            )),
            Word("en-4-9", "straight", "прямо", "стрэйт", 4, listOf(
                Example("Go straight ahead for two hundred meters.", "Идите прямо двести метров.", "го́у стрэйт эхэ́д фор ту ха́ндрэд ми́тэрз"),
                Example("Keep straight until the bridge.", "Продолжайте идти прямо до моста.", "кип стрэйт анти́л зэ бридж")
            )),
            Word("en-4-10", "near", "близко / рядом", "нир", 4, listOf(
                Example("Is there a supermarket near here?", "Здесь поблизости есть супермаркет?", "из зэр э су́пэрмаркет нир хир"),
                Example("We live near the park.", "Мы живем рядом с парком.", "уи лив нир зэ парк")
            )),

            // Day 5: Отель, проживание и комфорт
            Word("en-5-1", "hotel", "отель / гостиница", "хоутэ́л", 5, listOf(
                Example("I have a reservation at this hotel.", "У меня бронь в этом отеле.", "ай хэв э рэзэрвэ́йшн эт зис хоутэ́л"),
                Example("Is this a five-star hotel?", "Это пятизвездочный отель?", "из зис э файв стар хоутэ́л")
            )),
            Word("en-5-2", "room", "комната / номер", "рум", 5, listOf(
                Example("My room number is three hundred and four.", "Номер моей комнаты — 304.", "май рум на́мбэр из сри ха́ндрэд энд фор"),
                Example("Does the room have air conditioning?", "В номере есть кондиционер?", "даз зэ рум хэв эр конди́шэнинг")
            )),
            Word("en-5-3", "key", "ключ", "ки", 5, listOf(
                Example("Here is the key to your room.", "Вот ключ от вашего номера.", "хир из зэ ки ту ёр рум"),
                Example("I lost my room key card.", "Я потерял карточку-ключ от номера.", "ай лост май рум ки кард")
            )),
            Word("en-5-4", "passport", "паспорт", "па́спорт", 5, listOf(
                Example("May I see your passport, please?", "Могу я увидеть ваш паспорт, пожалуйста?", "мэй ай си ёр па́спорт плиз"),
                Example("Keep your passport in a safe place.", "Держите паспорт в безопасном месте.", "кип ёр па́спорт ин э сэйф плэйс")
            )),
            Word("en-5-5", "bathroom", "ванная комната", "ба́срум", 5, listOf(
                Example("Where is the bathroom, please?", "Подскажите, пожалуйста, где туалет?", "уэ́р из зэ ба́срум плиз"),
                Example("The bathroom has clean towels.", "В ванной есть чистые полотенца.", "зэ ба́срум хэз клин та́уэлз")
            )),
            Word("en-5-6", "wifi", "вай-фай / интернет", "уа́йфай", 5, listOf(
                Example("What is the Wi-Fi password?", "Какой пароль от вай-фая?", "уот из зэ уа́йфай па́сворд"),
                Example("The Wi-Fi connection is fast and stable.", "Соединение с интернетом быстрое и стабильное.", "зэ уа́йфай конэ́кшн из фаст энд стэйбл")
            )),
            Word("en-5-7", "clean", "чистый / убирать", "клин", 5, listOf(
                Example("Could someone clean our room, please?", "Не могли бы убрать наш номер, пожалуйста?", "куд са́муан клин а́уэр рум плиз"),
                Example("Everything in the room is neat and clean.", "В номере все аккуратно и чисто.", "э́врисинг ин зэ рум из нит энд клин")
            )),
            Word("en-5-8", "bed", "кровать", "бэд", 5, listOf(
                Example("A double bed with two pillows.", "Двуспальная кровать с двумя подушками.", "э дабл бэд уиз ту пи́лоуз"),
                Example("I am tired and going to bed.", "Я устал и иду спать.", "ай эм та́йэрд энд го́уинг ту бэд")
            )),
            Word("en-5-9", "door", "дверь", "дор", 5, listOf(
                Example("Please close the door behind you.", "Пожалуйста, закройте за собой дверь.", "плиз кло́уз зэ дор биха́йнд ю"),
                Example("Someone is knocking on the door.", "Кто-то стучит в дверь.", "са́муан из но́кинг он зэ дор")
            )),
            Word("en-5-10", "help", "помощь / помогать", "хэлп", 5, listOf(
                Example("Can I help you with your bags?", "Могу я помочь вам с сумками?", "кэн ай хэлп ю уиз ёр бэгз"),
                Example("I need some help with this document.", "Мне нужна помощь с этим документом.", "ай нид сам хэлп уиз зис до́кьюмент")
            )),

            // Day 6: Покупки и деньги
            Word("en-6-1", "money", "деньги", "ма́ни", 6, listOf(
                Example("Do you have cash money?", "У вас есть наличные деньги?", "ду ю хэв кэш ма́ни"),
                Example("Save money for the summer trip.", "Копи деньги на летнюю поездку.", "сэйв ма́ни фор зэ са́мэр трип")
            )),
            Word("en-6-2", "card", "банковская карта", "кард", 6, listOf(
                Example("Can I pay by credit card?", "Могу ли я расплатиться кредитной картой?", "кэн ай пэй бай крэ́дит кард"),
                Example("Insert or tap your card here.", "Вставьте или приложите карту сюда.", "инсё́рт ор тэп ёр кард хир")
            )),
            Word("en-6-3", "cash", "наличные", "кэш", 6, listOf(
                Example("We accept both cash and cards.", "Мы принимаем и наличные, и карты.", "уи эксэ́пт бо́ус кэш энд кардз"),
                Example("I only have cash on me.", "У меня с собой только наличные.", "ай о́унли хэв кэш он ми")
            )),
            Word("en-6-4", "price", "цена / стоимость", "прайс", 6, listOf(
                Example("What is the price of this jacket?", "Какова цена этой куртки?", "уот из зэ прайс ов зис джэ́кит"),
                Example("The price is very reasonable.", "Цена очень разумная.", "зэ прайс из вэ́ри ри́знэбл")
            )),
            Word("en-6-5", "buy", "покупать", "бай", 6, listOf(
                Example("I would like to buy a souvenir.", "Я хотел бы купить сувенир.", "ай вуд лайк ту бай э су́вэнир"),
                Example("Where can I buy a local SIM card?", "Где я могу купить местную SIM-карту?", "уэ́р кэн ай бай э ло́укал сим кард")
            )),
            Word("en-6-6", "shop", "магазин", "шоп", 6, listOf(
                Example("The grocery shop is open until ten.", "Продуктовый магазин открыт до десяти.", "зэ гро́усэри шоп из о́упэн анти́л тэн"),
                Example("Let's go shopping this weekend.", "Пойдем по магазинам на этих выходных.", "лэтс го́у шо́пинг зис уи́кэнд")
            )),
            Word("en-6-7", "expensive", "дорогой (по цене)", "икспэ́нсив", 6, listOf(
                Example("This restaurant is too expensive.", "Этот ресторан слишком дорогой.", "зис рэ́сторант из ту икспэ́нсив"),
                Example("Do you have a less expensive option?", "У вас есть менее дорогой вариант?", "ду ю хэв э лэс икспэ́нсив о́пшн")
            )),
            Word("en-6-8", "cheap", "дешёвый / недорогой", "чип", 6, listOf(
                Example("Public transport is quite cheap here.", "Общественный транспорт здесь довольно дешёвый.", "па́блик трэ́нспорт из куа́йт чип хир"),
                Example("A good product at a cheap price.", "Хороший товар по недорогой цене.", "э гуд про́дакт эт э чип прайс")
            )),
            Word("en-6-9", "receipt", "чек / квитанция", "риси́т", 6, listOf(
                Example("Would you like a receipt?", "Вам нужен чек?", "вуд ю лайк э риси́т"),
                Example("Keep the receipt for warranty.", "Сохраняйте чек для гарантии.", "кип зэ риси́т фор уо́ранти")
            )),
            Word("en-6-10", "bag", "пакет / сумка", "бэг", 6, listOf(
                Example("Do you need a shopping bag?", "Вам нужен пакет для покупок?", "ду ю нид э шо́пинг бэг"),
                Example("My bag is heavy with books.", "Моя сумка тяжелая из-за книг.", "май бэг из хэ́ви уиз букс")
            )),

            // Day 7: Время и календарь
            Word("en-7-1", "time", "время", "тайм", 7, listOf(
                Example("What time is it now?", "Который сейчас час?", "уот тайм из ит нау"),
                Example("I don't have much time today.", "У меня сегодня немного времени.", "ай до́унт хэв мач тайм тудэ́й")
            )),
            Word("en-7-2", "hour", "час (60 минут)", "а́уэр", 7, listOf(
                Example("The lesson lasts one hour.", "Урок длится один час.", "зэ лэ́сн ластс уан а́уэр"),
                Example("We will arrive in two hours.", "Мы прибудем через два часа.", "уи уил эра́йв ин ту а́уэрз")
            )),
            Word("en-7-3", "minute", "минута", "ми́нит", 7, listOf(
                Example("Wait five minutes, please.", "Подождите пять минут, пожалуйста.", "уэйт файв ми́нитс плиз"),
                Example("I'll be ready in a minute.", "Я буду готов через минуту.", "айл би рэ́ди ин э ми́нит")
            )),
            Word("en-7-4", "today", "сегодня", "тудэ́й", 7, listOf(
                Example("The weather is wonderful today.", "Погода сегодня чудесная.", "зэ уэ́зэр из уа́ндэрфул тудэ́й"),
                Example("Are you busy today?", "Ты занят сегодня?", "ар ю би́зи тудэ́й")
            )),
            Word("en-7-5", "tomorrow", "завтра", "тумо́роу", 7, listOf(
                Example("See you tomorrow morning!", "Увидимся завтра утром!", "си ю тумо́роу мо́рнинг"),
                Example("I have a job interview tomorrow.", "Завтра у меня собеседование.", "ай хэв э джоб и́нтэрвью тумо́роу")
            )),
            Word("en-7-6", "yesterday", "вчера", "йе́стэрдэй", 7, listOf(
                Example("We arrived in London yesterday.", "Мы приехали в Лондон вчера.", "уи эра́йвд ин ла́ндан йе́стэрдэй"),
                Example("It rained all day yesterday.", "Вчера весь день шел дождь.", "ит рэйнд ол дэй йе́стэрдэй")
            )),
            Word("en-7-7", "morning", "утро", "мо́рнинг", 7, listOf(
                Example("Good morning, have some coffee!", "Доброе утро, выпей кофе!", "гуд мо́рнинг хэв сам ко́фи"),
                Example("I usually run in the morning.", "Я обычно бегаю по утрам.", "ай ю́жуэли ран ин зэ мо́рнинг")
            )),
            Word("en-7-8", "evening", "вечер", "и́внинг", 7, listOf(
                Example("Good evening, welcome to our show.", "Добрый вечер, добро пожаловать на наше шоу.", "гуд и́внинг уэ́лкам ту а́уэр шо́у"),
                Example("Let's meet tomorrow evening.", "Давай встретимся завтра вечером.", "лэтс мит тумо́роу и́внинг")
            )),
            Word("en-7-9", "night", "ночь", "найт", 7, listOf(
                Example("Good night, sleep well!", "Доброй ночи, приятных снов!", "гуд найт слип уэл"),
                Example("The stars look bright at night.", "Ночью звезды светят ярко.", "зэ старз лук брайт эт найт")
            )),
            Word("en-7-10", "now", "сейчас / теперь", "нау", 7, listOf(
                Example("I am learning English right now.", "Прямо сейчас я учу английский.", "ай эм лё́рнинг и́нглиш райт нау"),
                Example("We need to leave now.", "Нам нужно уходить сейчас.", "уи нид ту лив нау")
            )),
            Word("en-8-1", "job", "работа / вакансия", "джоб", 8, listOf(
                Example("I love my new job.", "Я люблю свою новую работу.", "ай лав май нью джоб"),
                Example("She is looking for a job.", "Она ищет работу.", "ши из лу́кинг фор э джоб")
            )),
            Word("en-8-2", "office", "офис / кабинет", "о́фис", 8, listOf(
                Example("Our office is in the center.", "Наш офис в центре.", "а́уэр о́фис из ин зэ сэ́нтэр"),
                Example("I leave the office at six.", "Я ухожу из офиса в шесть.", "ай лив зи о́фис эт сикс")
            )),
            Word("en-8-3", "boss", "начальник / шеф", "бос", 8, listOf(
                Example("The boss approved our project.", "Начальник одобрил наш проект.", "зэ бос эпру́вд а́уэр про́джект"),
                Example("Speak with your boss first.", "Поговори сначала с начальником.", "спик уиз ёр бос фёрст")
            )),
            Word("en-8-4", "colleague", "коллега", "ко́лиг", 8, listOf(
                Example("My colleague helped me today.", "Мой коллега помог мне сегодня.", "май ко́лиг хэлпт ми тудэ́й"),
                Example("We are friendly colleagues.", "Мы дружные коллеги.", "уи ар фрэ́ндли ко́лигз")
            )),
            Word("en-8-5", "meeting", "совещание / встреча", "ми́тинг", 8, listOf(
                Example("The meeting starts in ten minutes.", "Совещание начнется через десять минут.", "зэ ми́тинг стартс ин тэн ми́нитс"),
                Example("We have a team meeting.", "У нас командная встреча.", "уи хэв э тим ми́тинг")
            )),
            Word("en-8-6", "project", "проект", "про́джект", 8, listOf(
                Example("This project is very important.", "Этот проект очень важен.", "зис про́джект из вэ́ри импо́ртант"),
                Example("We finished the project.", "Мы закончили проект.", "уи фи́ништ зэ про́джект")
            )),
            Word("en-8-7", "salary", "зарплата", "сэ́лэри", 8, listOf(
                Example("When do we get our salary?", "Когда мы получаем зарплату?", "уэн ду уи гет а́уэр сэ́лэри"),
                Example("A high salary is great.", "Высокая зарплата — это здорово.", "э хай сэ́лэри из грэйт")
            )),
            Word("en-8-8", "company", "компания / фирма", "ка́мпани", 8, listOf(
                Example("He works for an IT company.", "Он работает в IT-компании.", "хи уёркс фор эн ай-ти ка́мпани"),
                Example("Our company is growing.", "Наша компания растет.", "а́уэр ка́мпани из гро́уинг")
            )),
            Word("en-8-9", "manager", "менеджер / руководитель", "мэ́неджер", 8, listOf(
                Example("Ask the manager for assistance.", "Попросите менеджера о помощи.", "аск зэ мэ́неджер фор эси́стэнс"),
                Example("She is an account manager.", "Она менеджер по работе с клиентами.", "ши из эн экка́унт мэ́неджер")
            )),
            Word("en-8-10", "task", "задача / задание", "таск", 8, listOf(
                Example("I completed every task.", "Я выполнил каждую задачу.", "ай компли́тид э́ври таск"),
                Example("Let us divide the tasks.", "Давайте разделим задачи.", "лэт ас дива́йд зэ таскс")
            )),
            Word("en-9-1", "house", "дом (здание)", "хаус", 9, listOf(
                Example("They live in a beautiful house.", "Они живут в красивом доме.", "зэй лив ин э бью́тифул хаус"),
                Example("We bought a new house.", "Мы купили новый дом.", "уи бот э нью хаус")
            )),
            Word("en-9-2", "flat", "квартира", "флэт", 9, listOf(
                Example("My flat is on the third floor.", "Моя квартира на третьем этаже.", "май флэт из он зэ сёрд флор"),
                Example("They rent a small flat.", "Они снимают небольшую квартиру.", "зэй рэнт э смол флэт")
            )),
            Word("en-9-3", "kitchen", "кухня", "ки́тчен", 9, listOf(
                Example("Dinner smells great in the kitchen.", "На кухне вкусно пахнет ужином.", "ди́нэр смэлз грэйт ин зэ ки́тчен"),
                Example("We are sitting in the kitchen.", "Мы сидим на кухне.", "уи ар си́тинг ин зэ ки́тчен")
            )),
            Word("en-9-4", "bedroom", "спальня", "бэ́друм", 9, listOf(
                Example("The bedroom is very quiet.", "В спальне очень тихо.", "зэ бэ́друм из вэ́ри куа́йэт"),
                Example("Go to your bedroom and rest.", "Иди в спальню и отдохни.", "го́у ту ёр бэ́друм энд рэст")
            )),
            Word("en-9-5", "living room", "гостиная", "ли́винг рум", 9, listOf(
                Example("We watch TV in the living room.", "Мы смотрим телевизор в гостиной.", "уи уотч ти-ви ин зэ ли́винг рум"),
                Example("The living room is sunny.", "Гостиная солнечная.", "зэ ли́винг рум из са́ни")
            )),
            Word("en-9-6", "door", "дверь", "дор", 9, listOf(
                Example("Please close the front door.", "Пожалуйста, закройте входную дверь.", "плиз кло́уз зэ франт дор"),
                Example("Someone is knocking on the door.", "Кто-то стучит в дверь.", "са́муан из но́кинг он зэ дор")
            )),
            Word("en-9-7", "window", "окно", "уи́ндоу", 9, listOf(
                Example("Open the window for fresh air.", "Открой окно для свежего воздуха.", "о́упэн зэ уи́ндоу фор фрэш эр"),
                Example("The window looks at the garden.", "Окно выходит в сад.", "зэ уи́ндоу лукс эт зэ га́рдэн")
            )),
            Word("en-9-8", "table", "стол", "тэйбл", 9, listOf(
                Example("Put the cups on the table.", "Поставь чашки на стол.", "пут зэ капс он зэ тэйбл"),
                Example("We bought a wooden table.", "Мы купили деревянный стол.", "уи бот э ву́дэн тэйбл")
            )),
            Word("en-9-9", "chair", "стул", "чэр", 9, listOf(
                Example("Take a chair and sit down.", "Возьми стул и присаживайся.", "тэйк э чэр энд сит даун"),
                Example("This chair is comfortable.", "Этот стул удобный.", "зис чэр из ка́мфэртабл")
            )),
            Word("en-9-10", "bed", "кровать / постель", "бэд", 9, listOf(
                Example("It is time to go to bed.", "Пора ложиться спать.", "ит из тайм ту го́у ту бэд"),
                Example("The bed is soft and warm.", "Кровать мягкая и теплая.", "зэ бэд из софт энд уорм")
            )),
            Word("en-10-1", "family", "семья", "фэ́мили", 10, listOf(
                Example("My family is very close.", "Моя семья очень дружная.", "май фэ́мили из вэ́ри кло́ус"),
                Example("Family comes first.", "Семья на первом месте.", "фэ́мили камз фёрст")
            )),
            Word("en-10-2", "parents", "родители", "пэ́рэнтс", 10, listOf(
                Example("My parents live in Canada.", "Мои родители живут в Канаде.", "май пэ́рэнтс лив ин кэ́нэда"),
                Example("Call your parents tonight.", "Позвони родителям сегодня вечером.", "кол ёр пэ́рэнтс туна́йт")
            )),
            Word("en-10-3", "father", "отец / папа", "фа́зэр", 10, listOf(
                Example("My father taught me to drive.", "Мой отец научил меня водить.", "май фа́зэр тот ми ту драйв"),
                Example("He is a caring father.", "Он заботливый отец.", "хи из э кэ́ринг фа́зэр")
            )),
            Word("en-10-4", "mother", "мать / мама", "ма́зэр", 10, listOf(
                Example("My mother bakes tasty pies.", "Моя мама печет вкусные пироги.", "май ма́зэр бэйкс тэ́йсти пайз"),
                Example("I love my mother.", "Я люблю свою маму.", "ай лав май ма́зэр")
            )),
            Word("en-10-5", "son", "сын", "сан", 10, listOf(
                Example("Their son goes to school.", "Их сын ходит в школу.", "зэр сан го́уз ту скул"),
                Example("He is proud of his son.", "Он гордится своим сыном.", "хи из пра́уд ов хиз сан")
            )),
            Word("en-10-6", "daughter", "дочь", "до́тэр", 10, listOf(
                Example("Our daughter plays the piano.", "Наша дочь играет на пианино.", "а́уэр до́тэр плэйз зэ пиа́но"),
                Example("She has two daughters.", "У нее две дочери.", "ши хэз ту до́тэрз")
            )),
            Word("en-10-7", "brother", "брат", "бра́зэр", 10, listOf(
                Example("My brother lives in New York.", "Мой брат живет в Нью-Йорке.", "май бра́зэр ливз ин нью йорк"),
                Example("Do you have a brother?", "У тебя есть брат?", "ду ю хэв э бра́зэр")
            )),
            Word("en-10-8", "sister", "сестра", "си́стэр", 10, listOf(
                Example("My sister is an artist.", "Моя сестра — художник.", "май си́стэр из эн а́ртист"),
                Example("She looks like her sister.", "Она похожа на свою сестру.", "ши лукс лайк хёр си́стэр")
            )),
            Word("en-10-9", "child", "ребенок", "чайлд", 10, listOf(
                Example("Every child loves presents.", "Каждый ребенок любит подарки.", "э́ври чайлд лавз прэ́зэнтс"),
                Example("The child is sleeping.", "Ребенок спит.", "зэ чайлд из сли́пинг")
            )),
            Word("en-10-10", "children", "дети", "чи́лдрэн", 10, listOf(
                Example("Children are playing outside.", "Дети играют на улице.", "чи́лдрэн ар плэ́йинг аутса́йд"),
                Example("We have three children.", "У нас трое детей.", "уи хэв сри чи́лдрэн")
            )),
            Word("en-11-1", "city", "город (крупный)", "си́ти", 11, listOf(
                Example("London is a bustling city.", "Лондон — шумный город.", "ла́ндан из э ба́слинг си́ти"),
                Example("I like living in this city.", "Мне нравится жить в этом городе.", "ай лайк ли́винг ин зис си́ти")
            )),
            Word("en-11-2", "town", "городок", "таун", 11, listOf(
                Example("It is a peaceful small town.", "Это тихий маленький городок.", "ит из э пи́сфул смол таун"),
                Example("Let's drive into town.", "Давай поедем в центр городка.", "лэтс драйв и́нту таун")
            )),
            Word("en-11-3", "street", "улица", "стрит", 11, listOf(
                Example("Walk down this street.", "Идите прямо по этой улице.", "уок даун зис стрит"),
                Example("Our shop is on High Street.", "Наш магазин на Хай-стрит.", "а́уэр шоп из он хай стрит")
            )),
            Word("en-11-4", "square", "площадь", "скуэр", 11, listOf(
                Example("Meet me at the central square.", "Встреть меня на центральной площади.", "мит ми эт зэ сэ́нтрал скуэр"),
                Example("The square is full of flowers.", "Площадь полна цветов.", "зэ скуэр из фул ов фла́уэрз")
            )),
            Word("en-11-5", "park", "парк", "парк", 11, listOf(
                Example("Let us take a walk in the park.", "Давай прогуляемся в парке.", "лэт ас тэйк э уок ин зэ парк"),
                Example("Children love this park.", "Дети обожают этот парк.", "чи́лдрэн лав зис парк")
            )),
            Word("en-11-6", "bridge", "мост", "бридж", 11, listOf(
                Example("Cross the old stone bridge.", "Перейдите старый каменный мост.", "крос зи оулд стоун бридж"),
                Example("Tower Bridge is famous.", "Тауэрский мост знаменит.", "та́уэр бридж из фэ́ймос")
            )),
            Word("en-11-7", "building", "здание", "би́лдинг", 11, listOf(
                Example("That tall building is a bank.", "То высокое здание — банк.", "зэт тол би́лдинг из э бэнк"),
                Example("It is a historic building.", "Это историческое здание.", "ит из э хисто́рик би́лдинг")
            )),
            Word("en-11-8", "corner", "угол", "ко́рнэр", 11, listOf(
                Example("Turn left around the corner.", "Поверните налево за углом.", "тёрн лэфт эра́унд зэ ко́рнэр"),
                Example("The cafe is on the corner.", "Кафе находится на углу.", "зэ кэ́фэй из он зэ ко́рнэр")
            )),
            Word("en-11-9", "traffic", "движение / пробки", "трэ́фик", 11, listOf(
                Example("Traffic is heavy right now.", "Сейчас сильное движение.", "трэ́фик из хэ́ви райт нау"),
                Example("We were stuck in traffic.", "Мы застряли в пробке.", "уи уёр стак ин трэ́фик")
            )),
            Word("en-11-10", "road", "дорога", "роуд", 11, listOf(
                Example("This road leads to the beach.", "Эта дорога ведет к пляжу.", "зис роуд лидз ту зэ бич"),
                Example("Drive carefully on this road.", "Будьте осторожны на этой дороге.", "драйв кэ́рфули он зис роуд")
            )),
            Word("en-12-1", "bus", "автобус", "бас", 12, listOf(
                Example("The bus arrives at noon.", "Автобус прибудет в полдень.", "зэ бас эра́йвз эт нун"),
                Example("Catch the number seven bus.", "Садись на седьмой автобус.", "кэч зэ на́мбэр сэ́вн бас")
            )),
            Word("en-12-2", "train", "поезд", "трэйн", 12, listOf(
                Example("The train departs from platform two.", "Поезд отправляется со второй платформы.", "зэ трэйн дипа́ртс фром плэ́тформ ту"),
                Example("I prefer travelling by train.", "Я предпочитаю путешествовать на поезде.", "ай прифё́р трэ́вэлинг бай трэйн")
            )),
            Word("en-12-3", "car", "автомобиль / машина", "кар", 12, listOf(
                Example("Can you drive a car?", "Ты умеешь водить машину?", "кэн ю драйв э кар"),
                Example("Park your car over there.", "Припаркуйте машину вон там.", "парк ёр кар о́увэр зэр")
            )),
            Word("en-12-4", "taxi", "такси", "тэ́кси", 12, listOf(
                Example("Call a taxi to the airport.", "Вызовите такси в аэропорт.", "кол э тэ́кси ту зи э́рпорт"),
                Example("The taxi has arrived.", "Такси подъехало.", "зэ тэ́кси хэз эра́йвд")
            )),
            Word("en-12-5", "ticket", "билет", "ти́кит", 12, listOf(
                Example("One return ticket, please.", "Один билет туда и обратно, пожалуйста.", "уан ритё́рн ти́кит плиз"),
                Example("Do you have your ticket ready?", "Ваш билет наготове?", "ду ю хэв ёр ти́кит рэ́ди")
            )),
            Word("en-12-6", "station", "станция / вокзал", "стэ́йшн", 12, listOf(
                Example("Walk towards the central station.", "Идите в сторону центрального вокзала.", "уок тэуо́рдз зэ сэ́нтрал стэ́йшн"),
                Example("The station is very busy.", "На вокзале очень многолюдно.", "зэ стэ́йшн из вэ́ри би́зи")
            )),
            Word("en-12-7", "stop", "остановка / останавливать", "стоп", 12, listOf(
                Example("Next stop is Oxford Circus.", "Следующая остановка — Оксфорд-сёркус.", "нэкст стоп из о́ксфорд сё́ркас"),
                Example("Stop the car here, please.", "Остановите машину здесь, пожалуйста.", "стоп зэ кар хир плиз")
            )),
            Word("en-12-8", "flight", "рейс / полет", "флайт", 12, listOf(
                Example("Our flight is delayed by an hour.", "Наш рейс задерживается на час.", "а́уэр флайт из дилэ́йд бай эн а́уэр"),
                Example("Have a pleasant flight!", "Приятного полета!", "хэв э плэ́зэнт флайт")
            )),
            Word("en-12-9", "airport", "аэропорт", "э́рпорт", 12, listOf(
                Example("We must arrive at the airport early.", "Мы должны прибыть в аэропорт заранее.", "уи маст эра́йв эт зи э́рпорт ё́рли"),
                Example("The airport has free Wi-Fi.", "В аэропорту есть бесплатный Wi-Fi.", "зи э́рпорт хэз фри уай-фай")
            )),
            Word("en-12-10", "seat", "место / сиденье", "сит", 12, listOf(
                Example("Is this seat free?", "Это место свободно?", "из зис сит фри"),
                Example("Please take your seats.", "Пожалуйста, займите свои места.", "плиз тэйк ёр ситс")
            )),
            Word("en-13-1", "food", "еда / пища", "фуд", 13, listOf(
                Example("The food here is delicious.", "Еда здесь очень вкусная.", "зэ фуд хир из дили́шэс"),
                Example("We need to buy some food.", "Нам нужно купить еды.", "уи нид ту бай сам фуд")
            )),
            Word("en-13-2", "water", "вода", "уо́тэр", 13, listOf(
                Example("A glass of cold water, please.", "Стакан холодной воды, пожалуйста.", "э глас ов коулд уо́тэр плиз"),
                Example("Drink plenty of water.", "Пейте много воды.", "дринк плэ́нти ов уо́тэр")
            )),
            Word("en-13-3", "bread", "хлеб", "брэд", 13, listOf(
                Example("Fresh bread smells amazing.", "Свежий хлеб пахнет изумительно.", "фрэш брэд смэлз эмэ́йзинг"),
                Example("Would you like white bread?", "Хотите белый хлеб?", "вуд ю лайк уайт брэд")
            )),
            Word("en-13-4", "cheese", "сыр", "чиз", 13, listOf(
                Example("This French cheese is fantastic.", "Этот французский сыр фантастический.", "зис фрэнч чиз из фэнтэ́стик"),
                Example("Add some cheese to the pasta.", "Добавь сыр в пасту.", "эд сам чиз ту зэ па́ста")
            )),
            Word("en-13-5", "meat", "мясо", "мит", 13, listOf(
                Example("He does not eat red meat.", "Он не ест красное мясо.", "хи даз нот ит рэд мит"),
                Example("Is this meat fresh?", "Это мясо свежее?", "из зис мит фрэш")
            )),
            Word("en-13-6", "fish", "рыба", "фиш", 13, listOf(
                Example("Grilled fish with lemon.", "Рыба на гриле с лимоном.", "грилд фиш уиз лэ́мон"),
                Example("I love fresh sea fish.", "Я люблю свежую морскую рыбу.", "ай лав фрэш си фиш")
            )),
            Word("en-13-7", "apple", "яблоко", "эпл", 13, listOf(
                Example("An apple a day keeps the doctor away.", "Яблоко в день бережет здоровье.", "эн эпл э дэй кипс зэ до́ктэр эуэ́й"),
                Example("Would you like a green apple?", "Хочешь зеленое яблоко?", "вуд ю лайк э грин эпл")
            )),
            Word("en-13-8", "milk", "молоко", "милк", 13, listOf(
                Example("Do you take milk with your tea?", "Ты пьешь чай с молоком?", "ду ю тэйк милк уиз ёр ти"),
                Example("Buy a carton of milk.", "Купи пакет молока.", "бай э ка́ртон ов милк")
            )),
            Word("en-13-9", "sugar", "сахар", "шу́гэр", 13, listOf(
                Example("One spoon of sugar, please.", "Одну ложку сахара, пожалуйста.", "уан спун ов шу́гэр плиз"),
                Example("I drink coffee without sugar.", "Я пью кофе без сахара.", "ай дринк ко́фи уиза́ут шу́гэр")
            )),
            Word("en-13-10", "tea", "чай", "ти", 13, listOf(
                Example("Would you like a hot cup of tea?", "Хотите чашечку горячего чая?", "вуд ю лайк э хот кап ов ти"),
                Example("Green tea is healthy.", "Зеленый чай полезен.", "грин ти из хэ́лси")
            )),
            Word("en-14-1", "menu", "меню", "мэ́нью", 14, listOf(
                Example("May we see the menu, please?", "Можно посмотреть меню, пожалуйста?", "мэй уи си зэ мэ́нью плиз"),
                Example("The dessert menu looks great.", "Десертное меню выглядит отлично.", "зэ дизё́рт мэ́нью лукс грэйт")
            )),
            Word("en-14-2", "order", "заказ / заказывать", "о́рдэр", 14, listOf(
                Example("Are you ready to order?", "Вы готовы сделать заказ?", "ар ю рэ́ди ту о́рдэр"),
                Example("I would like to order soup.", "Я бы хотел заказать суп.", "ай вуд лайк ту о́рдэр суп")
            )),
            Word("en-14-3", "bill", "счет", "бил", 14, listOf(
                Example("Could we have the bill, please?", "Можно нам счет, пожалуйста?", "куд уи хэв зэ бил плиз"),
                Example("Check the bill carefully.", "Внимательно проверьте счет.", "чэк зэ бил кэ́рфули")
            )),
            Word("en-14-4", "waiter", "официант", "уэ́йтэр", 14, listOf(
                Example("The waiter was polite and prompt.", "Официант был вежлив и расторопен.", "зэ уэ́йтэр уоз пэла́йт энд промпт"),
                Example("Ask the waiter for napkins.", "Попроси официанта принести салфетки.", "аск зэ уэ́йтэр фор нэ́пкинз")
            )),
            Word("en-14-5", "tip", "чаевые", "тип", 14, listOf(
                Example("We left a generous tip.", "Мы оставили щедрые чаевые.", "уи лэфт э джэ́нэрэс тип"),
                Example("Is service included or should we tip?", "Обслуживание включено или оставить чаевые?", "из сё́рвис инклу́дид")
            )),
            Word("en-14-6", "spoon", "ложка", "спун", 14, listOf(
                Example("Can I have a clean spoon?", "Можно мне чистую ложку?", "кэн ай хэв э клин спун"),
                Example("A soup spoon.", "Суповая ложка.", "э суп спун")
            )),
            Word("en-14-7", "fork", "вилка", "форк", 14, listOf(
                Example("Pass me the fork, please.", "Передай мне вилку, пожалуйста.", "пас ми зэ форк плиз"),
                Example("Knife and fork.", "Нож и вилка.", "найф энд форк")
            )),
            Word("en-14-8", "knife", "нож", "найф", 14, listOf(
                Example("The steak knife is sharp.", "Нож для стейка острый.", "зэ стэйк найф из шарп"),
                Example("Be careful with that knife.", "Будь осторожен с этим ножом.", "би кэ́рфул уиз зэт найф")
            )),
            Word("en-14-9", "plate", "тарелка", "плэйт", 14, listOf(
                Example("Hot food on a warm plate.", "Горячая еда на теплой тарелке.", "хот фуд он э уорм плэйт"),
                Example("Clear the plates, please.", "Уберите тарелки, пожалуйста.", "клир зэ плэйтс плиз")
            )),
            Word("en-14-10", "glass", "стакан / бокал", "глас", 14, listOf(
                Example("A glass of dry red wine.", "Бокал сухого красного вина.", "э глас ов драй рэд уайн"),
                Example("Fill my glass with water.", "Наполни мой стакан водой.", "фил май глас уиз уо́тэр")
            )),
            Word("en-15-1", "shirt", "рубашка", "шёрт", 15, listOf(
                Example("He wears a crisp white shirt.", "Он носит свежую белую рубашку.", "хи уэрз э крисп уайт шёрт"),
                Example("Iron the shirt.", "Погладь рубашку.", "а́йэрн зэ шёрт")
            )),
            Word("en-15-2", "trousers", "брюки / штаны", "тра́узэрз", 15, listOf(
                Example("These black trousers fit well.", "Эти черные брюки отлично сидят.", "зиз блэк тра́узэрз фит уэл"),
                Example("I need new trousers.", "Мне нужны новые брюки.", "ай нид нью тра́узэрз")
            )),
            Word("en-15-3", "dress", "платье / одеваться", "дрэс", 15, listOf(
                Example("She bought a summer dress.", "Она купила летнее платье.", "ши бот э са́мэр дрэс"),
                Example("Get dressed quickly.", "Одевайся скорее.", "гет дрэст куи́кли")
            )),
            Word("en-15-4", "shoes", "обувь / туфли", "шуз", 15, listOf(
                Example("Take off your shoes here.", "Снимите здесь обувь.", "тэйк оф ёр шуз хир"),
                Example("Comfortable walking shoes.", "Удобная обувь для ходьбы.", "ка́мфэртабл уо́кинг шуз")
            )),
            Word("en-15-5", "jacket", "куртка / пиджак", "джэ́кит", 15, listOf(
                Example("Put on a warm jacket.", "Надень теплую куртку.", "пут он э уорм джэ́кит"),
                Example("Hang your jacket in the hall.", "Повесь куртку в прихожей.", "хэнг ёр джэ́кит ин зэ хол")
            )),
            Word("en-15-6", "coat", "пальто", "коут", 15, listOf(
                Example("A thick winter coat.", "Толстое зимнее пальто.", "э сик уи́нтэр коут"),
                Example("Button up your coat.", "Застегни пальто.", "ба́тн ап ёр коут")
            )),
            Word("en-15-7", "hat", "шляпа / шапка", "хэт", 15, listOf(
                Example("Wear a sun hat on the beach.", "Носи шляпу от солнца на пляже.", "уэр э сан хэт он зэ бич"),
                Example("Take your hat off inside.", "Сними шляпу в помещении.", "тэйк ёр хэт оф инса́йд")
            )),
            Word("en-15-8", "size", "размер", "сайз", 15, listOf(
                Example("What size do you wear?", "Какой размер вы носите?", "уот сайз ду ю уэр"),
                Example("Do you have size medium?", "У вас есть средний размер (M)?", "ду ю хэв сайз ми́диэм")
            )),
            Word("en-15-9", "wear", "носить (одежду)", "уэр", 15, listOf(
                Example("She likes to wear casual clothes.", "Она любит носить повседневную одежду.", "ши лайкс ту уэр кэ́жуэл кло́уз"),
                Example("I wear glasses for reading.", "Я ношу очки для чтения.", "ай уэр гла́сиз фор ри́динг")
            )),
            Word("en-15-10", "try on", "примерять", "трай он", 15, listOf(
                Example("Can I try on this jacket?", "Могу я примерить эту куртку?", "кэн ай трай он зис джэ́кит"),
                Example("The fitting room is over there.", "Примерочная вон там.", "зэ фи́тинг рум из о́увэр зэр")
            )),
            Word("en-16-1", "health", "здоровье", "хэлс", 16, listOf(
                Example("Good health is the greatest wealth.", "Крепкое здоровье — главное богатство.", "гуд хэлс из зэ грэ́йтэст уэлс"),
                Example("Take care of your health.", "Береги свое здоровье.", "тэйк кэр ов ёр хэлс")
            )),
            Word("en-16-2", "doctor", "врач / доктор", "до́ктэр", 16, listOf(
                Example("You should consult a doctor.", "Тебе стоит проконсультироваться с врачом.", "ю шуд кэнса́лт э до́ктэр"),
                Example("The doctor prescribed pills.", "Врач выписал таблетки.", "зэ до́ктэр приска́йбд пилз")
            )),
            Word("en-16-3", "hospital", "больница / госпиталь", "хо́спитал", 16, listOf(
                Example("The hospital is two miles away.", "Больница находится в двух милях.", "зэ хо́спитал из ту майлз эуэ́й"),
                Example("He was taken to the hospital.", "Его отвезли в больницу.", "хи уоз тэ́йкэн ту зэ хо́спитал")
            )),
            Word("en-16-4", "medicine", "лекарство / медицина", "мэ́дисин", 16, listOf(
                Example("Take this medicine after meals.", "Принимайте это лекарство после еды.", "тэйк зис мэ́дисин а́фтэр милз"),
                Example("Modern medicine helps.", "Современная медицина помогает.", "мо́дэрн мэ́дисин хэлпс")
            )),
            Word("en-16-5", "pain", "боль", "пэйн", 16, listOf(
                Example("Where do you feel the pain?", "Где вы чувствуете боль?", "уэр ду ю фил зэ пэйн"),
                Example("I have back pain.", "У меня болит спина.", "ай хэв бэк пэйн")
            )),
            Word("en-16-6", "headache", "головная боль", "хэ́дэйк", 16, listOf(
                Example("I have a terrible headache.", "У меня ужасно болит голова.", "ай хэв э тэ́рибл хэ́дэйк"),
                Example("Take an aspirin for headache.", "Прими аспирин от головной боли.", "тэйк эн э́спирин фор хэ́дэйк")
            )),
            Word("en-16-7", "cold", "простуда / холодный", "коулд", 16, listOf(
                Example("I caught a bad cold.", "Я сильно простудился.", "ай кот э бэд коулд"),
                Example("Drink warm lemon tea for cold.", "Пей теплый чай с лимоном от простуды.", "дринк уорм лэ́мон ти фор коулд")
            )),
            Word("en-16-8", "fever", "температура / жар", "фи́вэр", 16, listOf(
                Example("The child has a high fever.", "У ребенка высокая температура.", "зэ чайлд хэз э хай фи́вэр"),
                Example("My fever broke this morning.", "Мой жар спал сегодня утром.", "май фи́вэр броук зис мо́рнинг")
            )),
            Word("en-16-9", "pharmacy", "аптека", "фа́рмаси", 16, listOf(
                Example("Is there a pharmacy nearby?", "Здесь поблизости есть аптека?", "из зэр э фа́рмаси ни́рбай"),
                Example("The pharmacy is open late.", "Аптека открыта допоздна.", "зэ фа́рмаси из о́упэн лэйт")
            )),
            Word("en-16-10", "rest", "отдых / отдыхать", "рэст", 16, listOf(
                Example("You need complete rest.", "Вам нужен полный покой.", "ю нид компли́т рэст"),
                Example("Rest for a few days.", "Отдохните пару дней.", "рэст фор э фью дэйз")
            )),
            Word("en-17-1", "happy", "счастливый / радостный", "хэ́пи", 17, listOf(
                Example("I am very happy to see you.", "Я очень счастлив тебя видеть.", "ай эм вэ́ри хэ́пи ту си ю"),
                Example("We spent a happy day.", "Мы провели счастливый день.", "уи спэнт э хэ́пи дэй")
            )),
            Word("en-17-2", "sad", "грустный / печальный", "сэд", 17, listOf(
                Example("Why do you look so sad?", "Почему ты выглядишь таким грустным?", "уай ду ю лук соу сэд"),
                Example("It was a sad story.", "Это была грустная история.", "ит уоз э сэд сто́ри")
            )),
            Word("en-17-3", "tired", "уставший", "та́йэрд", 17, listOf(
                Example("I am exhausted and tired.", "Я истощен и устал.", "ай эм игзо́стид энд та́йэрд"),
                Example("You look tired after work.", "Ты выглядишь уставшим после работы.", "ю лук та́йэрд а́фтэр уёрк")
            )),
            Word("en-17-4", "angry", "злой / сердитый", "э́нгри", 17, listOf(
                Example("Do not be angry with me.", "Не сердись на меня.", "ду нот би э́нгри уиз ми"),
                Example("He became very angry.", "Он очень разозлился.", "хи бикэ́йм вэ́ри э́нгри")
            )),
            Word("en-17-5", "glad", "рад / довольный", "глэд", 17, listOf(
                Example("I am glad that you came.", "Я рад, что ты пришел.", "ай эм глэд зэт ю кэйм"),
                Example("Glad to meet you.", "Рад познакомиться.", "глэд ту мит ю")
            )),
            Word("en-17-6", "afraid", "испуганный / боящийся", "эфрэ́йд", 17, listOf(
                Example("Do not be afraid of mistakes.", "Не бойся ошибок.", "ду нот би эфрэ́йд ов мистэ́йкс"),
                Example("Are you afraid of dogs?", "Ты боишься собак?", "ар ю эфрэ́йд ов догз")
            )),
            Word("en-17-7", "surprised", "удивленный", "сёрпра́йзд", 17, listOf(
                Example("I was pleasantly surprised.", "Я был приятно удивлен.", "ай уоз плэ́зэнтли сёрпра́йзд"),
                Example("She looked surprised.", "Она выглядела удивленной.", "ши лукт сёрпра́йзд")
            )),
            Word("en-17-8", "calm", "спокойный", "кам", 17, listOf(
                Example("Stay calm and breathe slowly.", "Сохраняй спокойствие и дыши медленно.", "стэй кам энд бриз сло́ули"),
                Example("The sea is calm today.", "Море сегодня спокойное.", "зэ си из кам тудэ́й")
            )),
            Word("en-17-9", "love", "любовь / любить", "лав", 17, listOf(
                Example("Love makes life beautiful.", "Любовь делает жизнь прекрасной.", "лав мэйкс лайф бью́тифул"),
                Example("I love my family.", "Я люблю свою семью.", "ай лав май фэ́мили")
            )),
            Word("en-17-10", "hope", "надежда / надеяться", "хоуп", 17, listOf(
                Example("I hope everything will be fine.", "Я надеюсь, все будет хорошо.", "ай хоуп э́врисинг уил би файн"),
                Example("Never lose hope.", "Никогда не теряй надежду.", "нэ́вэр луз хоуп")
            )),
            Word("en-18-1", "weather", "погода", "уэ́зэр", 18, listOf(
                Example("What is the weather like?", "Какая сегодня погода?", "уот из зэ уэ́зэр лайк"),
                Example("The weather is lovely today.", "Погода сегодня прекрасная.", "зэ уэ́зэр из ла́вли тудэ́й")
            )),
            Word("en-18-2", "sun", "солнце", "сан", 18, listOf(
                Example("The sun is shining brightly.", "Солнце светит ярко.", "зэ сан из ша́йнинг бра́йтли"),
                Example("Rise with the sun.", "Вставай с солнцем.", "райз уиз зэ сан")
            )),
            Word("en-18-3", "rain", "дождь / идти (о дожде)", "рэйн", 18, listOf(
                Example("Take an umbrella, it will rain.", "Возьми зонт, пойдет дождь.", "тэйк эн амбрэ́ла ит уил рэйн"),
                Example("We walked in the warm rain.", "Мы гуляли под теплым дождем.", "уи уокт ин зэ уорм рэйн")
            )),
            Word("en-18-4", "snow", "снег / идти (о снеге)", "сноу", 18, listOf(
                Example("Look at the falling snow.", "Посмотри на падающий снег.", "лук эт зэ фо́линг сноу"),
                Example("Kids love playing in the snow.", "Дети любят играть в снегу.", "кидз лав плэ́йинг ин зэ сноу")
            )),
            Word("en-18-5", "wind", "ветер", "уинд", 18, listOf(
                Example("A cold wind is blowing from the north.", "Холодный ветер дует с севера.", "э коулд уинд из бло́уинг"),
                Example("The wind stopped.", "Ветер стих.", "зэ уинд стопт")
            )),
            Word("en-18-6", "warm", "теплый", "уорм", 18, listOf(
                Example("It is very warm this afternoon.", "Сегодня днем очень тепло.", "ит из вэ́ри уорм зис а́фтэрнун"),
                Example("Put on warm socks.", "Надень теплые носки.", "пут он уорм сокс")
            )),
            Word("en-18-7", "sky", "небо", "скай", 18, listOf(
                Example("The sky is blue and clear.", "Небо голубое и безоблачное.", "зэ скай из блу энд клир"),
                Example("Dark clouds covered the sky.", "Темные тучи затянули небо.", "дарк кла́удз ка́вэрд зэ скай")
            )),
            Word("en-18-8", "tree", "дерево", "три", 18, listOf(
                Example("Birds sing in the tall tree.", "Птицы поют на высоком дереве.", "бёрдз синг ин зэ тол три"),
                Example("We sat under an oak tree.", "Мы сидели под дубом.", "уи сэт а́ндэр эн оук три")
            )),
            Word("en-18-9", "flower", "цветок", "фла́уэр", 18, listOf(
                Example("She received a bouquet of flowers.", "Она получила букет цветов.", "ши риси́вд э букэ́й ов фла́уэрз"),
                Example("These yellow flowers smell sweet.", "Эти желтые цветы сладко пахнут.", "зиз йе́лоу фла́уэрз")
            )),
            Word("en-18-10", "sea", "море", "си", 18, listOf(
                Example("We spent our vacation by the sea.", "Мы провели отпуск на море.", "уи спэнт а́уэр вэкэ́йшн бай зэ си"),
                Example("The sea water is warm.", "Морская вода теплая.", "зэ си уо́тэр из уорм")
            )),
            Word("en-19-1", "phone", "телефон", "фоун", 19, listOf(
                Example("Answer the phone, please.", "Ответь на телефон, пожалуйста.", "а́нсэр зэ фоун плиз"),
                Example("I left my phone on the desk.", "Я оставил телефон на столе.", "ай лэфт май фоун он зэ дэск")
            )),
            Word("en-19-2", "computer", "компьютер", "кэмreader/кэмпью́тэр", 19, listOf(
                Example("I work on my computer daily.", "Я ежедневно работаю за компьютером.", "ай уёрк он май кэмпью́тэр"),
                Example("Restart your computer.", "Перезагрузите компьютер.", "риста́рт ёр кэмпью́тэр")
            )),
            Word("en-19-3", "internet", "интернет", "и́нтэрнэт", 19, listOf(
                Example("Connect to the wireless internet.", "Подключитесь к беспроводному интернету.", "кэнэ́кт ту зэ уа́йэрлэс и́нтэрнэт"),
                Example("I found it on the internet.", "Я нашел это в интернете.", "ай фаунд ит он зи и́нтэрнэт")
            )),
            Word("en-19-4", "message", "сообщение", "мэ́сидж", 19, listOf(
                Example("Send me a text message.", "Отправь мне текстовое сообщение.", "сэнд ми э тэкст мэ́сидж"),
                Example("I received your message.", "Я получил твое сообщение.", "ай риси́вд ёр мэ́сидж")
            )),
            Word("en-19-5", "screen", "экран / дисплей", "скрин", 19, listOf(
                Example("The laptop screen is high-resolution.", "Экран ноутбука с высоким разрешением.", "зэ лэ́птоп скрин из хай рэзэлю́шн"),
                Example("Do not touch the screen.", "Не трогай экран.", "ду нот тач зэ скрин")
            )),
            Word("en-19-6", "battery", "батарея / аккумулятор", "бэ́тэри", 19, listOf(
                Example("My phone battery is low.", "У меня садится батарея на телефоне.", "май фоун бэ́тэри из лоу"),
                Example("Charge the battery fully.", "Заряди батарею полностью.", "чардж зэ бэ́тэри фу́ли")
            )),
            Word("en-19-7", "call", "звонок / звонить", "кол", 19, listOf(
                Example("I will call you back shortly.", "Я перезвоню тебе в ближайшее время.", "ай уил кол ю бэк шо́ртли"),
                Example("She missed my call.", "Она пропустила мой звонок.", "ши мист май кол")
            )),
            Word("en-19-8", "send", "отправлять / посылать", "сэнд", 19, listOf(
                Example("Can you send the invoice now?", "Можешь отправить инвойс сейчас?", "кэн ю сэнд зи и́нвойс нау"),
                Example("I sent three letters.", "Я отправил три письма.", "ай сэнт сри лэ́тэрз")
            )),
            Word("en-19-9", "online", "онлайн / в сети", "о́нлайн", 19, listOf(
                Example("Buy tickets online to save time.", "Покупайте билеты онлайн для экономии времени.", "бай ти́китс о́нлайн"),
                Example("Are you online right now?", "Ты сейчас в сети?", "ар ю о́нлайн райт нау")
            )),
            Word("en-19-10", "password", "пароль", "па́суёрд", 19, listOf(
                Example("Enter your account password.", "Введите пароль от вашей учетной записи.", "э́нтэр ёр экка́унт па́суёрд"),
                Example("Never share your password.", "Никому не сообщайте свой пароль.", "нэ́вэр шэр ёр па́суёрд")
            )),
            Word("en-20-1", "school", "школа", "скул", 20, listOf(
                Example("Children go to school on weekdays.", "Дети ходят в школу по будням.", "чи́лдрэн го́у ту скул он уи́кдэйз"),
                Example("She works at a primary school.", "Она работает в начальной школе.", "ши уёркс эт э пра́ймэри скул")
            )),
            Word("en-20-2", "university", "университет", "юнивё́рсити", 20, listOf(
                Example("He studies medicine at university.", "Он изучает медицину в университете.", "хи ста́диз мэ́дисин эт юнивё́рсити"),
                Example("Apply to university.", "Подать документы в университет.", "эпла́й ту юнивё́рсити")
            )),
            Word("en-20-3", "teacher", "учитель / преподаватель", "ти́чэр", 20, listOf(
                Example("Our English teacher is patient.", "Наш учитель английского терпелив.", "а́уэр и́нглиш ти́чэр из пэ́йшэнт"),
                Example("Ask the teacher a question.", "Задайте учителю вопрос.", "аск зэ ти́чэр э куэ́счэн")
            )),
            Word("en-20-4", "student", "студент / ученик", "стью́дэнт", 20, listOf(
                Example("Every student passed the final exam.", "Каждый студент сдал выпускной экзамен.", "э́ври стью́дэнт паст зэ фа́йнал игзэ́м"),
                Example("She is a good student.", "Она хорошая студентка.", "ши из э гуд стью́дэнт")
            )),
            Word("en-20-5", "lesson", "урок / занятие", "лэ́сн", 20, listOf(
                Example("The lesson starts at ten sharp.", "Урок начинается ровно в десять.", "зэ лэ́сн стартс эт тэн шарп"),
                Example("Learn the lesson well.", "Хорошо усвой этот урок.", "лёрн зэ лэ́сн уэл")
            )),
            Word("en-20-6", "exam", "экзамен", "игзэ́м", 20, listOf(
                Example("I have an exam on Friday.", "У меня экзамен в пятницу.", "ай хэв эн игзэ́м он фра́йдэй"),
                Example("Prepare for the exam.", "Готовься к экзамену.", "припэ́р фор зи игзэ́м")
            )),
            Word("en-20-7", "language", "язык", "лэ́нгвидж", 20, listOf(
                Example("English is an international language.", "Английский — международный язык.", "и́нглиш из эн интэрнэ́шнал лэ́нгвидж"),
                Example("Practice speaking the language.", "Практикуйте разговорную речь на языке.", "прэ́ктис спи́кинг зэ лэ́нгвидж")
            )),
            Word("en-20-8", "learn", "учить / узнавать", "лёрн", 20, listOf(
                Example("I want to learn new words daily.", "Я хочу учить новые слова каждый день.", "ай уонт ту лёрн нью уёрдз дэ́йли"),
                Example("Learn from experience.", "Учись на опыте.", "лёрн фром экспи́риэнс")
            )),
            Word("en-20-9", "question", "вопрос", "куэ́счэн", 20, listOf(
                Example("May I ask you a quick question?", "Могу я задать вам быстрый вопрос?", "мэй ай аск ю э куик куэ́счэн"),
                Example("That is an excellent question.", "Это отличный вопрос.", "зэт из эн э́ксэлэнт куэ́счэн")
            )),
            Word("en-20-10", "answer", "ответ / отвечать", "а́нсэр", 20, listOf(
                Example("Give me an honest answer.", "Дай мне честный ответ.", "гив ми эн о́нэст а́нсэр"),
                Example("Answer the question, please.", "Ответьте на вопрос, пожалуйста.", "а́нсэр зэ куэ́счэн плиз")
            )),
            Word("en-21-1", "week", "неделя", "уик", 21, listOf(
                Example("See you next week.", "Увидимся на следующей неделе.", "си ю нэкст уик"),
                Example("I work five days a week.", "Я работаю пять дней в неделю.", "ай уёрк файв дэйз э уик")
            )),
            Word("en-21-2", "month", "месяц", "манс", 21, listOf(
                Example("We will move in one month.", "Мы переедем через месяц.", "уи уил мув ин уан манс"),
                Example("July is a warm summer month.", "Июль — теплый летний месяц.", "джула́й из э уорм са́мэр манс")
            )),
            Word("en-21-3", "year", "год", "йир", 21, listOf(
                Example("Happy New Year to all!", "С Новым годом всех!", "хэ́пи нью йир ту ол"),
                Example("I lived in Prague for a year.", "Я жил в Праге один год.", "ай ливд ин праг фор э йир")
            )),
            Word("en-21-4", "early", "рано / ранний", "ё́рли", 21, listOf(
                Example("I always wake up early.", "Я всегда просыпаюсь рано.", "ай о́луэйз уэйк ап ё́рли"),
                Example("Catch the early flight.", "Садись на ранний рейс.", "кэч зи ё́рли флайт")
            )),
            Word("en-21-5", "late", "поздно / поздний", "лэйт", 21, listOf(
                Example("Sorry I am ten minutes late.", "Извините, я опоздал на десять минут.", "со́ри ай эм тэн ми́нитс лэйт"),
                Example("Do not stay out too late.", "Не задерживайся допоздна.", "ду нот стэй аут ту лэйт")
            )),
            Word("en-21-6", "soon", "скоро / вскоре", "сун", 21, listOf(
                Example("We will arrive very soon.", "Мы прибудем очень скоро.", "уи уил эра́йв вэ́ри сун"),
                Example("Get well soon!", "Выздоравливай скорее!", "гет уэл сун")
            )),
            Word("en-21-7", "always", "всегда", "о́луэйз", 21, listOf(
                Example("She always arrives on time.", "Она всегда приходит вовремя.", "ши о́луэйз эра́йвз он тайм"),
                Example("I will always remember this day.", "Я всегда буду помнить этот день.", "ай уил о́луэйз римэ́мбэр зис дэй")
            )),
            Word("en-21-8", "never", "никогда", "нэ́вэр", 21, listOf(
                Example("Never give up on your dreams.", "Никогда не отказывайся от своей мечты.", "нэ́вэр гив ап он ёр дримз"),
                Example("He has never been to Spain.", "Он никогда не был в Испании.", "хи хэз нэ́вэр бин ту спэйн")
            )),
            Word("en-21-9", "sometimes", "иногда", "са́мтаймз", 21, listOf(
                Example("Sometimes we dine at a restaurant.", "Иногда мы ужинаем в ресторане.", "са́мтаймз уи дайн эт э рэ́сторант"),
                Example("It rains sometimes in summer.", "Иногда летом идет дождь.", "ит рэйнз са́мтаймз ин са́мэр")
            )),
            Word("en-21-10", "often", "часто", "о́фэн", 21, listOf(
                Example("How often do you exercise?", "Как часто вы тренируетесь?", "хау о́фэн ду ю э́ксэрсайз"),
                Example("I often read before sleep.", "Я часто читаю перед сном.", "ай о́фэн рид бифо́р слип")
            )),
            Word("en-22-1", "big", "большой / крупный", "биг", 22, listOf(
                Example("They live in a big house.", "Они живут в большом доме.", "зэй лив ин э биг хаус"),
                Example("A big responsibility.", "Большая ответственность.", "э биг риспэнсиби́лити")
            )),
            Word("en-22-2", "small", "маленький", "смол", 22, listOf(
                Example("A small gift with a big heart.", "Маленький подарок с большим сердцем.", "э смол гифт уиз э биг харт"),
                Example("The room is rather small.", "Комната довольно маленькая.", "зэ рум из ра́зэр смол")
            )),
            Word("en-22-3", "new", "новый", "нью", 22, listOf(
                Example("I bought a new phone today.", "Я купил сегодня новый телефон.", "ай бот э нью фоун тудэ́й"),
                Example("What is new with you?", "Что у тебя новенького?", "уот из нью уиз ю")
            )),
            Word("en-22-4", "old", "старый / давний", "оулд", 22, listOf(
                Example("An old friend visited me.", "Ко мне зашел старый друг.", "эн оулд фрэнд ви́зитид ми"),
                Example("How old are you?", "Сколько вам лет?", "хау оулд ар ю")
            )),
            Word("en-22-5", "good", "хороший / добрый", "гуд", 22, listOf(
                Example("Have a good weekend!", "Хороших выходных!", "хэв э гуд уи́кэнд"),
                Example("This idea is very good.", "Эта идея очень хорошая.", "зис айди́а из вэ́ри гуд")
            )),
            Word("en-22-6", "bad", "плохой", "бэд", 22, listOf(
                Example("That is not a bad solution.", "Это неплохое решение.", "зэт из нот э бэд сэлю́шн"),
                Example("Bad weather ruined the picnic.", "Плохая погода испортила пикник.", "бэд уэ́зэр ру́инд зэ пи́кник")
            )),
            Word("en-22-7", "easy", "легкий / простой", "и́зи", 22, listOf(
                Example("This exercise is quite easy.", "Это упражнение довольно простое.", "зис э́ксэрсайз из куайт и́зи"),
                Example("Take it easy!", "Не переживай! / Принимай проще!", "тэйк ит и́зи")
            )),
            Word("en-22-8", "difficult", "трудный / сложный", "ди́фиколт", 22, listOf(
                Example("Learning grammar can be difficult.", "Изучение грамматики может быть трудным.", "лё́рнинг грэ́мэр кэн би ди́фиколт"),
                Example("A difficult choice.", "Сложный выбор.", "э ди́фиколт чойс")
            )),
            Word("en-22-9", "fast", "быстрый / быстро", "фаст", 22, listOf(
                Example("He is a fast runner.", "Он быстрый бегун.", "хи из э фаст ра́нэр"),
                Example("Time flies so fast.", "Время летит так быстро.", "тайм флайз соу фаст")
            )),
            Word("en-22-10", "slow", "медленный / медленно", "слоу", 22, listOf(
                Example("The internet connection is slow.", "Интернет-соединение медленное.", "зи и́нтэрнэт кэнэ́кшн из слоу"),
                Example("Slow and steady wins.", "Тише едешь — дальше будешь.", "слоу энд стэ́ди уинз")
            )),
            Word("en-23-1", "money", "деньги", "ма́ни", 23, listOf(
                Example("Save your money wisely.", "Разумно экономь свои деньги.", "сэйв ёр ма́ни уа́йзли"),
                Example("Time is money.", "Время — деньги.", "тайм из ма́ни")
            )),
            Word("en-23-2", "bank", "банк", "бэнк", 23, listOf(
                Example("The bank closes at four.", "Банк закрывается в четыре.", "зэ бэнк кло́узиз эт фор"),
                Example("Where is the nearest bank?", "Где ближайший банк?", "уэр из зэ ни́рэст бэнк")
            )),
            Word("en-23-3", "card", "карта (банковская)", "кард", 23, listOf(
                Example("I pay by contactless card.", "Я плачу бесконтактной картой.", "ай пэй бай ко́нтэктлэс кард"),
                Example("Insert your card here.", "Вставьте карту сюда.", "инсё́рт ёр кард хир")
            )),
            Word("en-23-4", "cash", "наличные", "кэш", 23, listOf(
                Example("Do you accept cash?", "Вы принимаете наличные?", "ду ю эксэ́пт кэш"),
                Example("I need to withdraw cash.", "Мне нужно снять наличные.", "ай нид ту уиздро́ кэш")
            )),
            Word("en-23-5", "price", "цена / стоимость", "прайс", 23, listOf(
                Example("The price is reasonable.", "Цена разумная.", "зэ прайс из ри́знэбл"),
                Example("Ask about the total price.", "Спросите об итоговой цене.", "аск эба́ут зэ то́утл прайс")
            )),
            Word("en-23-6", "cheap", "дешевый", "чип", 23, listOf(
                Example("It is surprisingly cheap.", "Это удивительно дешево.", "ит из сёрпра́йзингли чип"),
                Example("A cheap hotel near the station.", "Недорогой отель рядом со станцией.", "э чип хоутэ́л нир зэ стэ́йшн")
            )),
            Word("en-23-7", "expensive", "дорогой (по цене)", "икспэ́нсив", 23, listOf(
                Example("This restaurant is too expensive.", "Этот ресторан слишком дорогой.", "зис рэ́сторант из ту икспэ́нсив"),
                Example("Expensive jewelry.", "Дорогие ювелирные украшения.", "икспэ́нсив джу́элри")
            )),
            Word("en-23-8", "pay", "платить / оплачивать", "пэй", 23, listOf(
                Example("Can I pay with credit card?", "Могу я оплатить кредитной картой?", "кэн ай пэй уиз крэ́дит кард"),
                Example("I will pay for dinner.", "Я заплачу за ужин.", "ай уил пэй фор ди́нэр")
            )),
            Word("en-23-9", "cost", "стоить / стоимость", "кост", 23, listOf(
                Example("How much does this cost?", "Сколько это стоит?", "хау мач даз зис кост"),
                Example("It costs ten dollars.", "Это стоит десять долларов.", "ит костс тэн до́ларз")
            )),
            Word("en-23-10", "save", "экономить / копить", "сэйв", 23, listOf(
                Example("I try to save money for travel.", "Я стараюсь копить деньги на путешествия.", "ай трай ту сэйв ма́ни"),
                Example("Save energy and turn off lights.", "Экономьте энергию и выключайте свет.", "сэйв э́нэрджи")
            )),
            Word("en-24-1", "speak", "говорить / владеть языком", "спик", 24, listOf(
                Example("Do you speak English?", "Вы говорите по-английски?", "ду ю спик и́нглиш"),
                Example("Speak louder, please.", "Говорите громче, пожалуйста.", "спик ла́удэр плиз")
            )),
            Word("en-24-2", "say", "сказать / произносить", "сэй", 24, listOf(
                Example("What did you say?", "Что ты сказал?", "уот дид ю сэй"),
                Example("Say hello to your mother.", "Передавай привет маме.", "сэй хэло́у ту ёр ма́зэр")
            )),
            Word("en-24-3", "tell", "рассказывать / сообщать", "тэл", 24, listOf(
                Example("Tell me the whole story.", "Расскажи мне всю историю.", "тэл ми зэ хоул сто́ри"),
                Example("Never tell a lie.", "Никогда не говори неправду.", "нэ́вэр тэл э лай")
            )),
            Word("en-24-4", "ask", "спрашивать / просить", "аск", 24, listOf(
                Example("Ask for help when needed.", "Обращайся за помощью, когда нужно.", "аск фор хэлп"),
                Example("May I ask something?", "Могу я кое-что спросить?", "мэй ай аск са́мсинг")
            )),
            Word("en-24-5", "explain", "объяснять", "иксплэ́йн", 24, listOf(
                Example("Please explain this rule again.", "Пожалуйста, объясните это правило еще раз.", "плиз иксплэ́йн зис рул эгэ́н"),
                Example("Can you explain why?", "Можешь объяснить, почему?", "кэн ю иксплэ́йн уай")
            )),
            Word("en-24-6", "understand", "понимать", "андэрстэ́нд", 24, listOf(
                Example("I understand everything clearly.", "Я все четко понимаю.", "ай андэрстэ́нд э́врисинг кли́рли"),
                Example("Do you understand me?", "Ты понимаешь меня?", "ду ю андэрстэ́нд ми")
            )),
            Word("en-24-7", "repeat", "повторять", "рипи́т", 24, listOf(
                Example("Could you repeat that, please?", "Не могли бы вы повторить это, пожалуйста?", "куд ю рипи́т зэт плиз"),
                Example("Repeat after me.", "Повторяйте за мной.", "рипи́т а́фтэр ми")
            )),
            Word("en-24-8", "listen", "слушать", "ли́сн", 24, listOf(
                Example("Listen carefully to the recording.", "Внимательно слушайте запись.", "ли́сн кэ́рфули ту зэ рико́рдинг"),
                Example("Listen to good music.", "Слушай хорошую музыку.", "ли́сн ту гуд мью́зик")
            )),
            Word("en-24-9", "talk", "разговаривать / беседовать", "ток", 24, listOf(
                Example("We talked for two hours.", "Мы разговаривали два часа.", "уи токт фор ту а́уэрз"),
                Example("Let us talk in private.", "Давай поговорим наедине.", "лэт ас ток ин пра́йвэт")
            )),
            Word("en-24-10", "hear", "слышать", "хир", 24, listOf(
                Example("Can you hear me now?", "Ты слышишь меня сейчас?", "кэн ю хир ми нау"),
                Example("I hear a strange noise.", "Я слышу странный шум.", "ай хир э стрэйндж нойз")
            )),
            Word("en-25-1", "go", "идти / ехать", "го́у", 25, listOf(
                Example("Let us go home.", "Пойдем домой.", "лэт ас го́у хоум"),
                Example("I go to work by bus.", "Я езжу на работу на автобусе.", "ай го́у ту уёрк бай бас")
            )),
            Word("en-25-2", "come", "приходить / приезжать", "кам", 25, listOf(
                Example("Come in and take off your coat.", "Входите и снимайте пальто.", "кам ин энд тэйк оф ёр коут"),
                Example("Will you come tomorrow?", "Ты придешь завтра?", "уил ю кам тумо́роу")
            )),
            Word("en-25-3", "run", "бежать / бегать", "ран", 25, listOf(
                Example("I run in the park every morning.", "Я бегаю в парке каждое утро.", "ай ран ин зэ парк"),
                Example("Run to catch the bus!", "Беги, чтобы успеть на автобус!", "ран ту кэч зэ бас")
            )),
            Word("en-25-4", "walk", "гулять / идти пешком", "уок", 25, listOf(
                Example("We walked five kilometers.", "Мы прошли пешком пять километров.", "уи уокт файв кило́митэз"),
                Example("A walk in the evening.", "Прогулка вечером.", "э уок ин зи и́внинг")
            )),
            Word("en-25-5", "turn", "поворачивать / поворот", "тёрн", 25, listOf(
                Example("Turn right at the traffic lights.", "Поверните направо на светофоре.", "тёрн райт эт зэ трэ́фик лайтс"),
                Example("Take the first turn left.", "Сделайте первый поворот налево.", "тэйк зэ фёрст тёрн лэфт")
            )),
            Word("en-25-6", "left", "левый / налево", "лэфт", 25, listOf(
                Example("On your left is the museum.", "Слева от вас — музей.", "он ёр лэфт из зэ мьюзи́эм"),
                Example("Turn left here.", "Поверните здесь налево.", "тёрн лэфт хир")
            )),
            Word("en-25-7", "right", "правый / направо / правильный", "райт", 25, listOf(
                Example("Turn right at the pharmacy.", "Поверните направо возле аптеки.", "тёрн райт эт зэ фа́рмаси"),
                Example("You are totally right.", "Вы абсолютно правы.", "ю ар то́утэли райт")
            )),
            Word("en-25-8", "straight", "прямо / прямой", "стрэйт", 25, listOf(
                Example("Go straight for two blocks.", "Идите прямо два квартала.", "го́у стрэйт фор ту блокс"),
                Example("A straight road ahead.", "Прямая дорога впереди.", "э стрэйт роуд эхэ́д")
            )),
            Word("en-25-9", "near", "близко / около", "нир", 25, listOf(
                Example("The station is very near.", "Станция очень близко.", "зэ стэ́йшн из вэ́ри нир"),
                Example("Live near the sea.", "Жить около моря.", "лив нир зэ си")
            )),
            Word("en-25-10", "far", "далеко / далекий", "фар", 25, listOf(
                Example("Is the airport far from here?", "Аэропорт далеко отсюда?", "из зи э́рпорт фар фром хир"),
                Example("Not too far away.", "Не слишком далеко.", "нот ту фар эуэ́й")
            )),
            Word("en-26-1", "wake up", "просыпаться", "уэйк ап", 26, listOf(
                Example("I wake up at seven every day.", "Я просыпаюсь в семь каждый день.", "ай уэйк ап эт сэ́вн"),
                Example("Wake up, sunshine!", "Просыпайся, солнышко!", "уэйк ап са́ншайн")
            )),
            Word("en-26-2", "get up", "вставать с постели", "гет ап", 26, listOf(
                Example("It is hard to get up on Mondays.", "Трудно вставать по понедельникам.", "ит из хард ту гет ап"),
                Example("I get up early.", "Я встаю рано.", "ай гет ап ё́рли")
            )),
            Word("en-26-3", "wash", "мыть / умываться", "уош", 26, listOf(
                Example("Wash your hands with soap.", "Мойте руки с мылом.", "уош ёр хэндз уиз соуп"),
                Example("I need to wash the dishes.", "Мне нужно помыть посуду.", "ай нид ту уош зэ ди́шиз")
            )),
            Word("en-26-4", "clean", "убирать / чистый", "клин", 26, listOf(
                Example("Keep your room clean.", "Держи свою комнату в чистоте.", "кип ёр рум клин"),
                Example("I clean the house on Saturday.", "Я убираю дом в субботу.", "ай клин зэ хаус он сэ́тэрдэй")
            )),
            Word("en-26-5", "cook", "готовить (еду) / повар", "кук", 26, listOf(
                Example("She cooks tasty pasta.", "Она готовит вкусную пасту.", "ши кукс тэ́йсти па́ста"),
                Example("He is a professional cook.", "Он профессиональный повар.", "хи из э профэ́шнал кук")
            )),
            Word("en-26-6", "drink", "пить / напиток", "дринк", 26, listOf(
                Example("Drink a glass of water.", "Выпей стакан воды.", "дринк э глас ов уо́тэр"),
                Example("What would you like to drink?", "Что вы хотите выпить?", "уот вуд ю лайк ту дринк")
            )),
            Word("en-26-7", "eat", "есть / кушать", "ит", 26, listOf(
                Example("Eat fresh fruit daily.", "Ешьте свежие фрукты каждый день.", "ит фрэш фрут дэ́йли"),
                Example("Let us eat lunch together.", "Давай пообедаем вместе.", "лэт ас ит ланч тугэ́зэр")
            )),
            Word("en-26-8", "sleep", "спать / сон", "слип", 26, listOf(
                Example("I usually sleep eight hours.", "Я обычно сплю восемь часов.", "ай ю́жуэли слип эйт а́уэрз"),
                Example("Go to sleep early.", "Ложись спать пораньше.", "го́у ту слип ё́рли")
            )),
            Word("en-26-9", "open", "открывать / открытый", "о́упэн", 26, listOf(
                Example("Open the door, please.", "Откройте дверь, пожалуйста.", "о́упэн зэ дор плиз"),
                Example("The museum is open today.", "Музей сегодня открыт.", "зэ мьюзи́эм из о́упэн тудэ́й")
            )),
            Word("en-26-10", "close", "закрывать / закрытый", "кло́уз", 26, listOf(
                Example("Close your eyes and make a wish.", "Закрой глаза и загадай желание.", "кло́уз ёр айз"),
                Example("The store is closed now.", "Магазин сейчас закрыт.", "зэ стор из кло́узд нау")
            )),
            Word("en-27-1", "color", "цвет", "ка́лэр", 27, listOf(
                Example("What is your favorite color?", "Какой твой любимый цвет?", "уот из ёр фэ́йворит ка́лэр"),
                Example("Bright colors make me happy.", "Яркие цвета поднимают мне настроение.", "брайт ка́лэрз мэйк ми хэ́пи")
            )),
            Word("en-27-2", "white", "белый", "уайт", 27, listOf(
                Example("A white shirt looks elegant.", "Белая рубашка выглядит элегантно.", "э уайт шёрт лукс э́лигант"),
                Example("Fresh white snow.", "Свежий белый снег.", "фрэш уайт сноу")
            )),
            Word("en-27-3", "black", "черный", "блэк", 27, listOf(
                Example("He drives a black car.", "Он водит черную машину.", "хи драйвз э блэк кар"),
                Example("A black coffee without sugar.", "Черный кофе без сахара.", "э блэк ко́фи уиза́ут шу́гэр")
            )),
            Word("en-27-4", "red", "красный", "рэд", 27, listOf(
                Example("Red roses in the garden.", "Красные розы в саду.", "рэд ро́узиз ин зэ га́рдэн"),
                Example("Stop at the red light.", "Остановитесь на красный свет.", "стоп эт зэ рэд лайт")
            )),
            Word("en-27-5", "blue", "синий / голубой", "блу", 27, listOf(
                Example("The clear blue sea.", "Чистое синее море.", "зэ клир блу си"),
                Example("She has blue eyes.", "У нее голубые глаза.", "ши хэз блу айз")
            )),
            Word("en-27-6", "green", "зеленый", "грин", 27, listOf(
                Example("Green leaves on trees.", "Зеленые листья на деревьях.", "грин ливз он триз"),
                Example("Drink green tea for health.", "Пей зеленый чай для здоровья.", "дринк грин ти фор хэлс")
            )),
            Word("en-27-7", "yellow", "желтый", "йе́лоу", 27, listOf(
                Example("A yellow taxi arrived.", "Приехало желтое такси.", "э йе́лоу тэ́кси эра́йвд"),
                Example("The warm yellow sun.", "Теплое желтое солнце.", "зэ уорм йе́лоу сан")
            )),
            Word("en-27-8", "brown", "коричневый", "браун", 27, listOf(
                Example("A warm brown leather belt.", "Теплый коричневый кожаный ремень.", "э уорм браун лэ́зэр бэлт"),
                Example("Brown eyes.", "Карие глаза.", "браун айз")
            )),
            Word("en-27-9", "gray", "серый", "грэй", 27, listOf(
                Example("Gray clouds brought rain.", "Серые тучи принесли дождь.", "грэй кла́удз брот рэйн"),
                Example("A stylish gray suit.", "Стильный серый костюм.", "э ста́йлиш грэй сьют")
            )),
            Word("en-27-10", "dark", "темный / темнота", "дарк", 27, listOf(
                Example("It gets dark very early in winter.", "Зимой темнеет очень рано.", "ит гетс дарк вэ́ри ё́рли"),
                Example("A dark blue jacket.", "Темно-синяя куртка.", "э дарк блу джэ́кит")
            )),
            Word("en-28-1", "profession", "профессия", "профэ́шн", 28, listOf(
                Example("Teaching is a noble profession.", "Преподавание — благородная профессия.", "ти́чинг из э но́убл профэ́шн"),
                Example("Choose your profession.", "Выбери свою профессию.", "чуз ёр профэ́шн")
            )),
            Word("en-28-2", "driver", "водитель / шофер", "дра́йвэр", 28, listOf(
                Example("The bus driver was polite.", "Водитель автобуса был вежлив.", "зэ бас дра́йвэр уоз пэла́йт"),
                Example("He is a careful driver.", "Он аккуратный водитель.", "хи из э кэ́рфул дра́йвэр")
            )),
            Word("en-28-3", "engineer", "инженер", "энджини́р", 28, listOf(
                Example("My brother is a civil engineer.", "Мой брат — инженер-строитель.", "май бра́зэр из э си́вил энджини́р"),
                Example("Engineers design solutions.", "Инженеры проектируют решения.", "энджини́рз диза́йн")
            )),
            Word("en-28-4", "programmer", "программист", "про́грэмэр", 28, listOf(
                Example("Programmers write efficient code.", "Программисты пишут эффективный код.", "про́грэмэрз райт коуд"),
                Example("She works as a programmer.", "Она работает программистом.", "ши уёркс эз э про́грэмэр")
            )),
            Word("en-28-5", "lawyer", "юрист / адвокат", "ло́йэр", 28, listOf(
                Example("Consult an experienced lawyer.", "Проконсультируйтесь с опытным юристом.", "кэнса́лт эн экспи́риэнст ло́йэр"),
                Example("The lawyer won the case.", "Адвокат выиграл дело.", "зэ ло́йэр уан зэ кэйс")
            )),
            Word("en-28-6", "artist", "художник", "а́ртист", 28, listOf(
                Example("The artist painted a portrait.", "Художник написал портрет.", "зи а́ртист пэ́йнтид э по́ртрит"),
                Example("Creative artists inspire us.", "Творческие художники вдохновляют нас.", "криэ́йтив а́ртистс")
            )),
            Word("en-28-7", "worker", "рабочий / работник", "уё́ркэр", 28, listOf(
                Example("A skilled construction worker.", "Квалифицированный строитель.", "э скилд кэнстра́кшн уё́ркэр"),
                Example("Hard workers succeed.", "Трудолюбивые работники добиваются успеха.", "хард уё́ркэрз сэкси́д")
            )),
            Word("en-28-8", "nurse", "медсестра / медбрат", "нёрс", 28, listOf(
                Example("The nurse gave me water.", "Медсестра принесла мне воды.", "зэ нёрс гэйв ми уо́тэр"),
                Example("She is a kind nurse.", "Она добрая медсестра.", "ши из э кайнд нёрс")
            )),
            Word("en-28-9", "chef", "шеф-повар", "шэф", 28, listOf(
                Example("The master chef prepared dinner.", "Мастер шеф-повар приготовил ужин.", "зэ ма́стэр шэф припэ́рд ди́нэр"),
                Example("Compliments to the chef!", "Комплименты шеф-повару!", "ко́мплимэнтс ту зэ шэф")
            )),
            Word("en-28-10", "career", "карьера", "кэри́р", 28, listOf(
                Example("Build a successful career.", "Построй успешную карьеру.", "билд э сэксэ́сфул кэри́р"),
                Example("A career in technology.", "Карьера в сфере технологий.", "э кэри́р ин тэкно́лэджи")
            )),
            Word("en-29-1", "animal", "животное", "э́нимэл", 29, listOf(
                Example("Protect wild animals and forests.", "Защищайте диких животных и леса.", "протэ́кт уайлд э́нимэлз"),
                Example("Do you have any animals?", "У вас есть животные?", "ду ю хэв э́ни э́нимэлз")
            )),
            Word("en-29-2", "dog", "собака / пес", "дог", 29, listOf(
                Example("A dog is man's best friend.", "Собака — лучший друг человека.", "э дог из мэнз бэст фрэнд"),
                Example("Walk the dog twice a day.", "Выгуливай собаку дважды в день.", "уок зэ дог туа́йс э дэй")
            )),
            Word("en-29-3", "cat", "кошка / кот", "кэт", 29, listOf(
                Example("The cat is purring on my lap.", "Кошка мурлычет у меня на коленях.", "зэ кэт из пё́ринг он май лэп"),
                Example("Feed the cat in the morning.", "Покорми кошку утром.", "фид зэ кэт")
            )),
            Word("en-29-4", "bird", "птица", "бёрд", 29, listOf(
                Example("Early birds catch the worm.", "Кто рано встает, тому Бог подает.", "ё́рли бёрдз кэч зэ уёрм"),
                Example("Listen to the birds singing.", "Послушай пение птиц.", "ли́сн ту зэ бёрдз си́нгинг")
            )),
            Word("en-29-5", "horse", "лошадь / конь", "хорс", 29, listOf(
                Example("Ride a horse in the valley.", "Кататься на лошади по долине.", "райд э хорс ин зэ вэ́ли"),
                Example("The brown horse is fast.", "Коричневая лошадь быстра.", "зэ браун хорс из фаст")
            )),
            Word("en-29-6", "forest", "лес", "фо́рист", 29, listOf(
                Example("Take a quiet walk in the forest.", "Спокойно погуляй в лесу.", "тэйк э куа́йэт уок ин зэ фо́рист"),
                Example("Pine trees in the forest.", "Сосны в лесу.", "пайн триз ин зэ фо́рист")
            )),
            Word("en-29-7", "river", "река", "ри́вэр", 29, listOf(
                Example("The river flows smoothly.", "Река плавно течет.", "зэ ри́вэр фло́уз сму́зли"),
                Example("Swim across the river.", "Переплыть реку.", "суи́м экро́с зэ ри́вэр")
            )),
            Word("en-29-8", "mountain", "гора", "ма́унтн", 29, listOf(
                Example("Climb to the top of the mountain.", "Поднимись на вершину горы.", "клайм ту зэ топ ов зэ ма́унтн"),
                Example("Fresh air in the mountains.", "Свежий воздух в горах.", "фрэш эр ин зэ ма́унтнз")
            )),
            Word("en-29-9", "wild", "дикий", "уайлд", 29, listOf(
                Example("Wild nature is stunning.", "Дикая природа потрясающа.", "уайлд нэ́йчэр из ста́нинг"),
                Example("Wild flowers grow here.", "Здесь растут полевые цветы.", "уайлд фла́уэрз гроу хир")
            )),
            Word("en-29-10", "pet", "домашний питомец", "пэт", 29, listOf(
                Example("Having a pet teaches kindness.", "Питомец учит доброте.", "хэ́винг э пэт ти́чиз ка́йнднэс"),
                Example("Take your pet to the vet.", "Отведи питомца к ветеринару.", "тэйк ёр пэт ту зэ вэт")
            )),
            Word("en-30-1", "goal", "цель / задача", "гоул", 30, listOf(
                Example("Set clear goals for your future.", "Ставь четкие цели на будущее.", "сэт клир гоулз фор ёр фью́чэр"),
                Example("Achieve every goal.", "Достигай каждой цели.", "эчи́в э́ври гоул")
            )),
            Word("en-30-2", "plan", "план / планировать", "плэн", 30, listOf(
                Example("What is your plan for the summer?", "Какой у тебя план на лето?", "уот из ёр плэн фор зэ са́мэр"),
                Example("Everything went according to plan.", "Все прошло по плану.", "э́врисинг уэнт эко́рдинг ту плэн")
            )),
            Word("en-30-3", "success", "успех / удача", "сэксэ́с", 30, listOf(
                Example("Hard work brings true success.", "Упорный труд приносит настоящий успех.", "хард уёрк брингз тру сэксэ́с"),
                Example("I wish you great success!", "Желаю тебе огромных успехов!", "ай уиш ю грэйт сэксэ́с")
            )),
            Word("en-30-4", "dream", "мечта / видеть сны", "дрим", 30, listOf(
                Example("Follow your biggest dream.", "Следуй за своей самой заветной мечтой.", "фо́лоу ёр би́гэст дрим"),
                Example("I had an amazing dream last night.", "Мне приснился потрясающий сон прошлой ночью.", "ай хэд эн эмэ́йзинг дрим")
            )),
            Word("en-30-5", "future", "будущее", "фью́чэр", 30, listOf(
                Example("The future belongs to those who learn.", "Будущее принадлежит тем, кто учится.", "зэ фью́чэр било́нгз ту зоуз"),
                Example("Think about your future.", "Подумай о своем будущем.", "синк эба́ут ёр фью́чэр")
            )),
            Word("en-30-6", "life", "жизнь", "лайф", 30, listOf(
                Example("Life is full of wonderful surprises.", "Жизнь полна чудесных сюрпризов.", "лайф из фул ов уа́ндэрфул сёрпра́йзиз"),
                Example("Enjoy every moment of life.", "Наслаждайся каждым мгновением жизни.", "энджо́й э́ври мо́умэнт")
            )),
            Word("en-30-7", "result", "результат / итог", "риза́лт", 30, listOf(
                Example("Consistent study delivers results.", "Регулярная учеба дает результаты.", "кэнси́стэнт ста́ди дэли́вэрз риза́лтс"),
                Example("We are proud of the result.", "Мы гордимся результатом.", "уи ар пра́уд ов зэ риза́лт")
            )),
            Word("en-30-8", "choice", "выбор", "чойс", 30, listOf(
                Example("Making the right choice.", "Сделать правильный выбор.", "мэ́йкинг зэ райт чойс"),
                Example("You have a free choice.", "У вас свободный выбор.", "ю хэв э фри чойс")
            )),
            Word("en-30-9", "start", "начало / начинать", "старт", 30, listOf(
                Example("A great journey starts with one step.", "Великое путешествие начинается с одного шага.", "э грэйт джё́рни стартс уиз уан стэп"),
                Example("Start your day with a smile.", "Начни свой день с улыбки.", "старт ёр дэй уиз э смайл")
            )),
            Word("en-30-10", "finish", "финиш / заканчивать", "фи́ниш", 30, listOf(
                Example("Congratulations on finishing thirty days!", "Поздравляем с завершением 30 дней курса!", "кэнгрэчулэ́йшнз он фи́нишинг сё́рти дэйз"),
                Example("Cross the finish line proudly.", "Гордо пересеки финишную черту.", "крос зэ фи́ниш лайн")
            ))
        )
    }

    val grammarRules: List<GrammarRule> by lazy {
        listOf(
            GrammarRule(1, "Глагол to be (am / is / are)", listOf(
                "I am (I'm) — я есть: I am Alex. I am happy.",
                "He / She / It is — он / она / оно: He is a teacher. It is cold.",
                "We / You / They are — мы / вы / они: We are ready. You are welcome.",
                "Отрицание: I am not, He is not (isn't), They are not (aren't).",
                "Вопрос выносит глагол вперёд: Are you ready? Is he at home?"
            )),
            GrammarRule(2, "Артикли a, an и the", listOf(
                "a используется перед согласными звуками: a car, a book, a house.",
                "an используется перед гласными звуками: an apple, an hour, an idea.",
                "the (определенный артикль) указывает на конкретный предмет, понятный собеседникам: the key (от моего номера), the station.",
                "С неисчисляемыми понятиями во множественном числе a/an не ставится: water, tea, music."
            )),
            GrammarRule(3, "Present Simple (Настоящее простое время)", listOf(
                "Используется для привычек, фактов и регулярных действий.",
                "Для I / We / You / They глагол в базовой форме: I work, we live.",
                "Для He / She / It добавляется окончание -s/-es: He works, she speaks, it costs.",
                "Отрицание: I do not (don't) know. He does not (doesn't) understand.",
                "Вопросы: Do you speak English? Where does she live?"
            )),
            GrammarRule(4, "Модальные глаголы can, must, should", listOf(
                "Can — физическая возможность или умение: I can speak English. Can you help me?",
                "Must — строгая необходимость или правило: You must wear a seatbelt.",
                "Should — дружеский совет или рекомендация: You should drink more water.",
                "После модальных глаголов частица 'to' НЕ ставится: I can do it (не I can to do)."
            )),
            GrammarRule(5, "Past Simple (Прошедшее простое время)", listOf(
                "Правильные глаголы получают окончание -ed: work → worked, live → lived.",
                "Неправильные глаголы имеют вторую форму: go → went, see → saw, buy → bought, have → had.",
                "Отрицание всегда с didn't + начальная форма: I didn't see him yesterday.",
                "Вопрос: Did you like the movie? Where did you go?"
            )),
            GrammarRule(6, "Будущее время: Will и to be going to", listOf(
                "Will выражает спонтанные решения или прогнозы: I will help you with the bags.",
                "to be going to выражает заранее спланированные намерения: I am going to visit London.",
                "Отрицание: I will not (won't) forget. We are not going to leave."
            )),
            GrammarRule(7, "Предлоги времени и места (in, on, at)", listOf(
                "at для точного времени и точек: at 5 o'clock, at the station, at night.",
                "on для дней недели и поверхностей: on Monday, on the table, on the street.",
                "in для месяцев, годов, времен года и пространств: in July, in 2026, in London, in the room."
            )),
            GrammarRule(8, "Present Continuous (Настоящее длительное)", listOf(
                "Образуется с помощью глагола to be (am/is/are) + глагол с окончанием -ing.",
                "Указывает на действие, происходящее прямо сейчас: I am working now.",
                "Указатели времени: now, right now, at the moment, currently.",
                "Отрицание: I am not sleeping. He isn't watching TV."
            )),
            GrammarRule(9, "Конструкция There is / There are", listOf(
                "Используется для указания на нахождение предмета: There is a book on the table.",
                "There is — для единственного числа, There are — для множественного: There are chairs.",
                "Вопрос строится перестановкой: Is there a shower in the room? Are there towels?",
                "Отрицание: There is no sugar. There aren't any free tables."
            )),
            GrammarRule(10, "Притяжательный падеж ('s)", listOf(
                "Принадлежность кому-то выражается апострофом и буквой s: Tom's car, my sister's dog.",
                "Если слово уже оканчивается на s во множественном числе, ставится только апостроф: parents' house.",
                "Для неодушевленных предметов чаще используется предлог of: the name of the street."
            )),
            GrammarRule(11, "Указательные местоимения (this, that, these, those)", listOf(
                "This (этот, эта, это) — рядом в единственном числе: this book.",
                "That (тот, та, то) — вдали в единственном числе: that house.",
                "These (эти) — рядом во множественном числе: these keys.",
                "Those (те) — вдали во множественном числе: those cars."
            )),
            GrammarRule(12, "Предлоги движения (to, from, into, out of)", listOf(
                "to обозначает направление: go to London, walk to school.",
                "from обозначает исходную точку: come from Paris, fly from Berlin.",
                "into обозначает движение внутрь: get into the car, walk into the cafe.",
                "out of — движение наружу: get out of the taxi."
            )),
            GrammarRule(13, "Исчисляемые и неисчисляемые существительные", listOf(
                "Исчисляемые можно посчитать: an apple, three apples. Используем many / few.",
                "Неисчисляемые нельзя посчитать поштучно: water, bread, milk, money. Используем much / little.",
                "Some используется в утверждениях: I have some water / some apples.",
                "Any используется в вопросах и отрицаниях: Do you have any tea? I don't have any water."
            )),
            GrammarRule(14, "Вежливые просьбы с Would like и Could", listOf(
                "I would like (I'd like) звучит гораздо вежливее, чем I want: I would like coffee, please.",
                "Could I have...? — Можно мне...?: Could I have the bill, please?",
                "Could you...? — Не могли бы вы...?: Could you bring some water?",
                "May I...? — Разрешите мне...?: May I sit here?"
            )),
            GrammarRule(15, "Степени сравнения прилагательных (Degrees of Comparison)", listOf(
                "Короткие слова получают суффикс -er / -est: fast → faster → fastest; cheap → cheaper → cheapest.",
                "Длинные слова используют more / most: comfortable → more comfortable → most comfortable.",
                "Исключения: good → better → best; bad → worse → worst.",
                "Сравнение с чем-то: This shirt is bigger than that one."
            )),
            GrammarRule(16, "Глагол have got / have (выражение симптомов)", listOf(
                "Для выражения симптомов и недугов используют have (got): I have a headache, I have a cold.",
                "Для частей тела: My leg hurts (У меня болит нога), I feel sick (Меня тошнит / я неважно себя чувствую).",
                "Совет врача: You must stay in bed, you should take vitamins."
            )),
            GrammarRule(17, "Прилагательные на -ed и -ing", listOf(
                "-ed описывает состояние или чувство человека: I am bored (Мне скучно), She is interested.",
                "-ing описывает свойство предмета или ситуации: The movie is boring (Фильм скучный), An interesting book.",
                "Сравните: I am tired (Я устал) — My work is tiring (Моя работа утомительна)."
            )),
            GrammarRule(18, "Безличные предложения о погоде (It is...)", listOf(
                "Погода и состояние окружающей среды выражаются конструкцией It is (It's): It's sunny, It's cold, It's raining.",
                "It rained yesterday (Вчера шел дождь). It will snow tomorrow (Завтра пойдет снег).",
                "Для выражения температуры: It is twenty degrees outside."
            )),
            GrammarRule(19, "Глаголы с предлогами (Phrasal Verbs)", listOf(
                "Фразовые глаголы состоят из глагола и предлога, меняющего значение:",
                "turn on / turn off — включить / выключить (turn on the light).",
                "log in / log out — войти в систему / выйти.",
                "call back — перезвонить; pick up — поднять трубку / забрать."
            )),
            GrammarRule(20, "Present Perfect (Настоящее совершенное)", listOf(
                "Образуется с помощью have / has + 3-я форма глагола (V3 / ed): I have learned 50 words.",
                "Указывает на результат к настоящему моменту без указания точного времени в прошлом.",
                "Слова-маркеры: already (уже), yet (еще), ever (когда-либо), never (никогда), just (только что).",
                "Пример: Have you ever visited London? I have already finished my homework."
            )),
            GrammarRule(21, "Наречия частотности (Adverbs of Frequency)", listOf(
                "Наречия частотности (always, usually, often, sometimes, never) ставятся перед основным глаголом:",
                "I always drink coffee in the morning.",
                "Но после глагола to be: He is always cheerful.",
                "В вопросах: Do you often travel abroad?"
            )),
            GrammarRule(22, "Усилительные наречия (very, really, quite, too)", listOf(
                "Very / really усиливают признак: very good, really delicious.",
                "Quite означает 'довольно': quite interesting (довольно интересно).",
                "Too означает 'слишком' (избыточность): too expensive (слишком дорого), too fast.",
                "Enough означает 'достаточно' и ставится ПОСЛЕ прилагательного: warm enough, good enough."
            )),
            GrammarRule(23, "Вопросы о стоимости (How much / How many)", listOf(
                "How much is this? / How much does it cost? — Сколько это стоит?",
                "How much используется с неисчисляемыми существительными: How much money do you have?",
                "How many используется с исчисляемыми: How many cups of coffee did you drink?",
                "Ответ: It costs ten euros / It is twenty pounds."
            )),
            GrammarRule(24, "Разница между Say, Tell, Speak и Talk", listOf(
                "Say используется, когда цитируют слова: He said that he was busy.",
                "Tell требует указания адресата (кому говорят): Tell me, tell him, tell us.",
                "Speak используется для языков и официальной речи: I speak German; Speak slowly.",
                "Talk используется для взаимной беседы: We talked about work."
            )),
            GrammarRule(25, "Повелительное наклонение (Imperative)", listOf(
                "Для инструкций, просьб и указания дороги глагол ставится в начальной форме: Go straight, Turn left.",
                "Для вежливости добавляют please в начале или конце: Turn right, please.",
                "Отрицательный приказ образуется с Don't: Don't touch, Don't worry.",
                "Для совместного действия используют Let's: Let's go, Let's take a taxi."
            )),
            GrammarRule(26, "Модальный глагол Need to и Have to", listOf(
                "Have to выражает внешнюю обязанность: I have to work tomorrow (Я обязан/мне нужно работать).",
                "Need to выражает личную потребность: I need to buy some milk (Мне нужно купить молока).",
                "Отрицание: Don't have to означает 'не обязательно': You don't have to pay now.",
                "Прошедшее время: I had to wake up early."
            )),
            GrammarRule(27, "Порядок прилагательных в английском", listOf(
                "При нескольких прилагательных перед существительным действует строгий порядок:",
                "1. Мнение (nice, beautiful) -> 2. Размер (big, small) -> 3. Возраст (new, old) -> 4. Цвет (blue, black) -> 5. Материал (wooden, silk).",
                "Пример: A beautiful big old red wooden house.",
                "Цвета всегда стоят ближе к существительному, чем оценочные слова."
            )),
            GrammarRule(28, "Неопределенный артикль с профессиями", listOf(
                "В английском языке перед названиями профессий ОБЯЗАТЕЛЬНО ставится артикль a / an:",
                "I am a teacher (не I am teacher).",
                "She is an engineer. He works as a driver.",
                "Во множественном числе артикль опускается: They are doctors."
            )),
            GrammarRule(29, "Пассивный залог (Passive Voice)", listOf(
                "Образуется глаголом to be + V3 (Participle II): English is spoken all over the world.",
                "Используется, когда важно действие или объект, а не тот, кто его совершает.",
                "Исполнитель вводится предлогом by: The book was written by an expert.",
                "Пример: Rooms are cleaned daily."
            )),
            GrammarRule(30, "Условные предложения первого типа (First Conditional)", listOf(
                "Выражают реальные условия в будущем: If + Present Simple, will + глагол.",
                "Пример: If you study every day, you will master English (Если ты будешь учиться каждый день, ты освоишь английский).",
                "Обратите внимание: в придаточном после If используется настоящее время (не will!): If it rains, we will stay at home."
            ))
        )
    }

    val phrases: List<Phrase> by lazy {
        listOf(
            Phrase("en-p1", "home", "Good morning! Did you sleep well?", "Доброе утро! Ты хорошо спал?"),
            Phrase("en-p2", "home", "Breakfast is on the table.", "Завтрак на столе."),
            Phrase("en-p3", "home", "Could you turn off the lights, please?", "Не мог бы ты выключить свет, пожалуйста?"),
            Phrase("en-p4", "home", "I'm going to make some fresh tea.", "Я собираюсь заварить свежий чай."),
            Phrase("en-p5", "out", "Excuse me, how do I get to the city center?", "Извините, как мне добраться до центра города?"),
            Phrase("en-p6", "out", "Could you please tell me where the nearest ATM is?", "Подскажите, пожалуйста, где ближайший банкомат?"),
            Phrase("en-p7", "out", "Keep the change, thank you.", "Оставьте сдачу себе, спасибо."),
            Phrase("en-p8", "out", "Is this seat taken?", "Это место занято?"),
            Phrase("en-p9", "work", "Let's schedule a brief meeting for tomorrow.", "Давайте запланируем короткую встречу на завтра."),
            Phrase("en-p10", "work", "I sent you the presentation via email.", "Я отправил вам презентацию по электронной почте.")
        )
    }

    val grammarQuestions: List<GrammarQuestion> by lazy {
        listOf(
            GrammarQuestion("en-q1", "be", "Как правильно сказать: «Они дома»?", listOf("They is at home", "They are at home", "They am at home", "They be at home"), 1, "С местоимением they всегда употребляется are."),
            GrammarQuestion("en-q2", "art", "Выберите правильный артикль: «He ate ___ apple.»", listOf("a", "an", "the", "—"), 1, "Перед словом apple, начинающимся с гласного звука [æ], ставится an."),
            GrammarQuestion("en-q3", "present", "Как правильно сказать: «Она работает в банке»?", listOf("She work in a bank", "She works in a bank", "She working in a bank", "She is work in a bank"), 1, "В Present Simple для he/she/it к глаголу добавляется окончание -s: works."),
            GrammarQuestion("en-q4", "past", "Прошедшая форма неправильного глагола «go»:", listOf("goed", "gone", "went", "was go"), 2, "Вторая форма глагола go в Past Simple — went."),
            GrammarQuestion("en-q5", "modal", "Как правильно сказать совет другу?", listOf("You should to sleep", "You should sleep", "You must to sleep", "You should sleeping"), 1, "После модального глагола should употребляется инфинитив без частицы to.")
        )
    }

    val dialogs: List<DialogScenario> by lazy {
        listOf(
            DialogScenario(
                id = "en_cafe",
                titleRu = "В кофейне",
                titleRo = "At the Coffee Shop",
                icon = "☕",
                description = "Заказ напитков, выбор десерта и оплата картой.",
                lines = listOf(
                    DialogLine("Barista", false, "Hi there! What can I get started for you today?", "Привет! Что для вас приготовить сегодня?", "хай зэр уот кэн ай гет ста́ртид"),
                    DialogLine("You", true, "Hi! I'd like a large cappuccino with oat milk, please.", "Привет! Я бы хотел большой капучино на овсяном молоке, пожалуйста.", "хай айд лайк э лардж каппучи́но"),
                    DialogLine("Barista", false, "Sure thing. Would you like any pastries or cookies with that?", "Конечно. Хотите выпечку или печенье к кофе?", "шур синг вуд ю лайк э́ни пэ́йстриз"),
                    DialogLine("You", true, "Yes, a warm chocolate croissant, please.", "Да, теплый шоколадный круассан, пожалуйста.", "йес э уорм чо́клит круаса́н плиз"),
                    DialogLine("Barista", false, "That will be six pounds fifty. Cash or card?", "С вас шесть фунтов пятьдесят. Наличные или карта?", "зэт уил би сикс паундз фи́фти"),
                    DialogLine("You", true, "Card, please. Here you go.", "Картой, пожалуйста. Вот, держите.", "кард плиз хир ю го́у"),
                    DialogLine("Barista", false, "Payment went through! Have a wonderful day!", "Оплата прошла! Чудесного вам дня!", "пэ́ймент уэнт сру хэв э уа́ндэрфул дэй")
                )
            ),
            DialogScenario(
                id = "en_hotel",
                titleRu = "Заселение в отель",
                titleRo = "Hotel Check-in",
                icon = "🏨",
                description = "Регистрация прибытия, получение ключа и пароля от Wi-Fi.",
                lines = listOf(
                    DialogLine("Receptionist", false, "Good afternoon! Welcome to the Grand Hotel. How may I help you?", "Добрый день! Добро пожаловать в Гранд Отель. Чем могу помочь?", "гуд а́фтэрнун уэ́лкам"),
                    DialogLine("You", true, "Good afternoon. I have a room reservation under the name Alex Smith.", "Добрый день. У меня забронирован номер на имя Алекс Смит.", "ай хэв э рум рэзэрвэ́йшн"),
                    DialogLine("Receptionist", false, "Yes, I found your booking for three nights. May I have your passport?", "Да, я нашел ваше бронирование на три ночи. Можно ваш паспорт?", "йес ай фаунд ёр бу́кинг"),
                    DialogLine("You", true, "Here is my passport and credit card.", "Вот мой паспорт и кредитная карта.", "хир из май па́спорт"),
                    DialogLine("Receptionist", false, "Thank you. Your room is 402 on the fourth floor. The elevator is to the left.", "Спасибо. Ваш номер 402 на четвертом этаже. Лифт слева.", "ёр рум из фор о́у ту"),
                    DialogLine("You", true, "What time is breakfast served in the morning?", "В какое время утром подается завтрак?", "уот тайм из брэ́кфаст сёрвд"),
                    DialogLine("Receptionist", false, "Breakfast is from seven to ten in the main restaurant. Enjoy your stay!", "Завтрак с семи до десяти в главном ресторане. Приятного отдыха!", "брэ́кфаст из фром сэ́вн ту тэн")
                )
            ),
            DialogScenario(
                id = "en_airport",
                titleRu = "В аэропорту: паспортный контроль",
                titleRo = "At the Airport & Customs",
                icon = "✈️",
                description = "Ответы на стандартные вопросы офицера пограничной службы.",
                lines = listOf(
                    DialogLine("Officer", false, "Good day. Passport and arrival card, please.", "Добрый день. Паспорт и миграционную карту, пожалуйста.", "па́спорт энд эра́йвл кард плиз"),
                    DialogLine("You", true, "Good day, officer. Here are all my documents.", "Добрый день, офицер. Вот все мои документы.", "гуд дэй о́фисэр хир ар май до́кьюментс"),
                    DialogLine("Officer", false, "What is the primary purpose of your visit to the country?", "Какова основная цель вашего визита в страну?", "уот из зэ пра́ймэри пё́рпос"),
                    DialogLine("You", true, "I am here on vacation for sightseeing and visiting friends.", "Я здесь в отпуске для осмотра достопримечательностей и встречи с друзьями.", "ай эм хир он вэкэ́йшн"),
                    DialogLine("Officer", false, "How long do you plan to stay?", "Как долго вы планируете оставаться?", "хау лонг ду ю плэн ту стэй"),
                    DialogLine("You", true, "I will stay for ten days. I have a return ticket on June 15th.", "Я останусь на десять дней. У меня обратный билет на 15 июня.", "ай уил стэй фор тэн дэйз"),
                    DialogLine("Officer", false, "Everything is in order. Stamp placed, welcome to the UK!", "Все в порядке. Штамп поставлен, добро пожаловать в Великобританию!", "э́врисинг из ин о́рдэр уэ́лкам")
                )
            )
        )
    }
}
