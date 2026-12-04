package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.*

object GermanData {

    val words: List<Word> by lazy {
        listOf(
            // Day 1: Приветствия и вежливость
            Word("de-1-1", "Hallo", "здравствуйте / привет", "ха́лло", 1, listOf(
                Example("Hallo! Wie geht es dir heute?", "Привет! Как твои дела сегодня?", "ха́лло ви гейт эс дир хо́йтэ"),
                Example("Hallo zusammen!", "Всем привет!", "ха́лло цуза́мэн")
            )),
            Word("de-1-2", "Danke", "спасибо", "да́нкэ", 1, listOf(
                Example("Danke schön für Ihre Hilfe.", "Большое спасибо за вашу помощь.", "да́нкэ шён фюр и́рэ хи́льфэ"),
                Example("Vielen Dank, einen schönen Tag noch!", "Большое спасибо, хорошего вам дня!", "фи́лен данк а́йнен шё́нен таг нох")
            )),
            Word("de-1-3", "Bitte", "пожалуйста", "би́ттэ", 1, listOf(
                Example("Ein Glas Wasser, bitte.", "Стакан воды, пожалуйста.", "айн глас ва́ссер би́ттэ"),
                Example("Bitte schön, nehmen Sie Platz.", "Пожалуйста, присаживайтесь.", "би́ттэ шён нэ́ймен зи платц")
            )),
            Word("de-1-4", "Entschuldigung", "извините / прошу прощения", "энтшу́льдигунг", 1, listOf(
                Example("Entschuldigung, wo ist der Bahnhof?", "Извините, где находится вокзал?", "энтшу́льдигунг во ист дэр ба́нхоф"),
                Example("Entschuldigung für die Verspätung.", "Извините за опоздание.", "энтшу́льдигунг фюр ди фэршпэ́тунг")
            )),
            Word("de-1-5", "Auf Wiedersehen", "до свидания", "ауф ви́дэрзейен", 1, listOf(
                Example("Auf Wiedersehen, bis morgen!", "До свидания, до завтра!", "ауф ви́дэрзейен бис мо́рген"),
                Example("Auf Wiedersehen und gute Reise!", "До свидания и счастливого пути!", "ауф ви́дэрзейен унт гу́тэ ра́йзэ")
            )),
            Word("de-1-6", "Ja", "да", "я", 1, listOf(
                Example("Ja, natürlich sehr gerne.", "Да, конечно с большим удовольствием.", "я натю́рлих зэр гэрнэ"),
                Example("Ja, ich verstehe alles.", "Да, я всё понимаю.", "я их фэрште́е а́ллес")
            )),
            Word("de-1-7", "Nein", "нет", "найн", 1, listOf(
                Example("Nein, vielen Dank, ich habe schon gegessen.", "Нет, большое спасибо, я уже поел.", "найн фи́лен данк их ха́бэ шон гэгэ́ссен"),
                Example("Nein, das ist kein Problem.", "Нет, это не проблема.", "найн дас ист кайн проблэйм")
            )),
            Word("de-1-8", "Guten Tag", "добрый день", "гу́тен таг", 1, listOf(
                Example("Guten Tag, wie kann ich Ihnen helfen?", "Добрый день, чем я могу вам помочь?", "гу́тен таг ви кан их и́нен хэ́льфен"),
                Example("Guten Tag allerseits!", "Добрый день всем!", "гу́тен таг а́ллерзайтс")
            )),
            Word("de-1-9", "Freund", "друг", "фройнд", 1, listOf(
                Example("Er ist mein bester Freund.", "Он мой лучший друг.", "эр ист майн бэ́стэр фройнд"),
                Example("Wir sind seit der Schule Freunde.", "Мы друзья со школы.", "вир зинт зайт дэр шу́лэ фро́йндэ")
            )),
            Word("de-1-10", "Willkommen", "добро пожаловать", "вилько́ммен", 1, listOf(
                Example("Herzlich willkommen in Berlin!", "Добро пожаловать в Берлин!", "хэ́рцлих вилько́ммен ин бэрли́н"),
                Example("Willkommen in unserem Restaurant.", "Добро пожаловать в наш ресторан.", "вилько́ммен ин у́нзэрем рэстора́н")
            )),

            // Day 2: Вопросы и знакомство
            Word("de-2-1", "Was", "что / какой", "вас", 2, listOf(
                Example("Was machen Sie beruflich?", "Кем вы работаете по профессии?", "вас ма́хен зи бэру́флих"),
                Example("Was möchten Sie trinken?", "Что вы хотите выпить?", "вас мё́хьтен зи три́нкен")
            )),
            Word("de-2-2", "Wo", "где", "во", 2, listOf(
                Example("Wo wohnen Sie in Deutschland?", "Где вы живёте в Германии?", "во во́нен зи ин до́йчланд"),
                Example("Wo ist die nächste Apotheke?", "Где ближайшая аптека?", "во ист ди нэ́хьстэ апотэ́кэ")
            )),
            Word("de-2-3", "Wann", "когда", "ван", 2, listOf(
                Example("Wann fährt der nächste Zug ab?", "Когда отправляется следующий поезд?", "ван фэрт дэр нэ́хьстэ цук ап"),
                Example("Wann haben Sie Zeit?", "Когда у вас есть время?", "ван ха́бен зи цайт")
            )),
            Word("de-2-4", "Warum", "почему / зачем", "вару́м", 2, listOf(
                Example("Warum lernen Sie Deutsch?", "Почему вы учите немецкий?", "вару́м лэ́рнен зи дойч"),
                Example("Warum ist das Museum heute geschlossen?", "Почему музей сегодня закрыт?", "вару́м ист дас музэ́ум хо́йтэ гэшло́ссен")
            )),
            Word("de-2-5", "Wie", "как", "ви", 2, listOf(
                Example("Wie heißen Sie?", "Как вас зовут?", "ви ха́йсен зи"),
                Example("Wie viel kostet das Ticket?", "Сколько стоит этот билет?", "ви филь ко́стэт дас ти́кэт")
            )),
            Word("de-2-6", "Wer", "кто", "вэр", 2, listOf(
                Example("Wer ist dieser Mann dort?", "Кто этот мужчина там?", "вэр ист ди́зэр ман дорт"),
                Example("Wer hat gerade angerufen?", "Кто только что звонил?", "вэр хат гэра́дэ а́нгэруфен")
            )),
            Word("de-2-7", "Name", "имя / фамилия", "на́мэ", 2, listOf(
                Example("Mein Name ist Thomas Müller.", "Меня зовут Томас Мюллер.", "майн на́мэ ист то́мас мю́ллер"),
                Example("Wie buchstabiert man Ihren Namen?", "Как пишется ваше имя по буквам?", "ви бухштаби́рт ман и́рен на́мен")
            )),
            Word("de-2-8", "wohnen", "жить / проживать", "во́нен", 2, listOf(
                Example("Ich wohne in einer gemütlichen Wohnung.", "Я живу в уютной квартире.", "их во́нэ ин а́йнэр гэмю́тлихен во́нунг"),
                Example("Wo wohnst du jetzt?", "Где ты сейчас живешь?", "во вонст ду йетцт")
            )),
            Word("de-2-9", "sprechen", "говорить", "шпрэ́хьен", 2, listOf(
                Example("Sprechen Sie Deutsch oder Englisch?", "Вы говорите по-немецки или по-английски?", "шпрэ́хьен зи дойч о́дэр э́нглиш"),
                Example("Ich spreche ein bisschen Deutsch.", "Я немного говорю по-немецки.", "их шпрэ́хье айн би́схен дойч")
            )),
            Word("de-2-10", "heißen", "зваться / иметь имя", "ха́йсен", 2, listOf(
                Example("Ich heiße Anna. Freut mich!", "Меня зовут Анна. Очень приятно!", "их ха́йсэ а́нна фройт мих"),
                Example("Wie heißt diese Straße?", "Как называется эта улица?", "ви хайст ди́зэ штра́ссэ")
            )),

            // Day 3: Еда и кафе (Essen und Trinken)
            Word("de-3-1", "Wasser", "вода (das Wasser)", "ва́ссер", 3, listOf(
                Example("Ein Glas stilles Wasser, bitte.", "Стакан негазированной воды, пожалуйста.", "айн глас шти́ллес ва́ссер би́ттэ"),
                Example("Das Wasser ist sehr frisch und kalt.", "Вода очень свежая и холодная.", "дас ва́ссер ист зэр фриш унт кальт")
            )),
            Word("de-3-2", "Kaffee", "кофе (der Kaffee)", "ка́фэ", 3, listOf(
                Example("Ich trinke gerne Kaffee mit Milch.", "Я с удовольствием пью кофе с молоком.", "их три́нкэ гэ́рнэ ка́фэ мит мильх"),
                Example("Einen großen Kaffee bitte zum Mitnehmen.", "Один большой кофе с собой, пожалуйста.", "а́йнен гро́ссен ка́фэ би́ттэ цум ми́тнэймен")
            )),
            Word("de-3-3", "Tee", "чай (der Tee)", "тэ", 3, listOf(
                Example("Möchten Sie schwarzen oder grünen Tee?", "Хотите черный или зеленый чай?", "мё́хьтен зи шва́рцен о́дэр грю́нен тэ"),
                Example("Eine Tasse Tee mit Zitrone.", "Чашка чая с лимоном.", "а́йнэ та́ссэ тэ мит цитро́нэ")
            )),
            Word("de-3-4", "Brot", "хлеб (das Brot)", "брот", 3, listOf(
                Example("Frisches deutsches Brot ist sehr lecker.", "Свежий немецкий хлеб очень вкусный.", "фри́шес до́йчес брот ист зэр лэ́кэр"),
                Example("Wir kaufen Brot in der Bäckerei.", "Мы покупаем хлеб в булочной.", "вир ка́уфен брот ин дэр бэкэра́й")
            )),
            Word("de-3-5", "Frühstück", "завтрак (das Frühstück)", "фрю́штюк", 3, listOf(
                Example("Das Frühstück wird ab sieben Uhr serviert.", "Завтрак подается с семи утра.", "дас фрю́штюк вирт ап зи́бен ур сэрви́рт"),
                Example("Was isst du gern zum Frühstück?", "Что ты любишь есть на завтрак?", "вас ист ду гэрн цум фрю́штюк")
            )),
            Word("de-3-6", "Mittagessen", "обед (das Mittagessen)", "ми́ттаг-эссен", 3, listOf(
                Example("Kommst du mit zum Mittagessen?", "Пойдешь со мной на обед?", "комст ду мит цум ми́ттаг-эссен"),
                Example("Wir machen jetzt Mittagspause.", "Мы сейчас делаем перерыв на обед.", "вир ма́хен йетцт ми́ттагс-па́узэ")
            )),
            Word("de-3-7", "Abendessen", "ужин (das Abendessen)", "а́бэнд-эссен", 3, listOf(
                Example("Um neunzehn Uhr gibt es Abendessen.", "В девятнадцать часов будет ужин.", "ум но́йнцэйн ур гипт эс а́бэнд-эссен"),
                Example("Heute koche ich das Abendessen.", "Сегодня я готовлю ужин.", "хо́йтэ ко́хэ их дас а́бэнд-эссен")
            )),
            Word("de-3-8", "Rechnung", "счёт (die Rechnung)", "рэ́хьнунг", 3, listOf(
                Example("Die Rechnung, bitte! Zusammen oder getrennt?", "Счёт, пожалуйста! Вместе или раздельно?", "ди рэ́хьнунг би́ттэ цуза́мэн о́дэр гэтрэ́нт"),
                Example("Wir möchten bitte zahlen.", "Мы бы хотели заплатить.", "вир мё́хьтен би́ттэ ца́лен")
            )),
            Word("de-3-9", "lecker", "вкусный / аппетитный", "лэ́кэр", 3, listOf(
                Example("Das Essen schmeckt wirklich sehr lecker.", "Еда на самом деле очень вкусная.", "дас э́ссен шмэкт ви́рклих зэр лэ́кэр"),
                Example("Dieser Kuchen ist fantastisch und lecker!", "Этот пирог просто фантастический и вкусный!", "ди́зэр ку́хен ист фанта́стиш")
            )),
            Word("de-3-10", "Speisekarte", "меню (die Speisekarte)", "шпа́йзэ-картэ", 3, listOf(
                Example("Könnten wir bitte die Speisekarte haben?", "Можно нам меню, пожалуйста?", "кё́ннтен вир би́ттэ ди шпа́йзэ-картэ ха́бен"),
                Example("Auf der Speisekarte gibt es viele Gerichte.", "В меню представлено много блюд.", "ауф дэр шпа́йзэ-картэ гипт эс фи́лэ гэри́хьтэ")
            )),

            // Day 4: Транспорт и город
            Word("de-4-1", "Straße", "улица (die Straße)", "штра́ссэ", 4, listOf(
                Example("Gehen Sie geradeaus durch diese Straße.", "Идите прямо по этой улице.", "ге́ен зи гэрадэа́ус дурх ди́зэ штра́ссэ"),
                Example("In welcher Straße liegt das Hotel?", "На какой улице расположен отель?", "ин вэ́льхер штра́ссэ ликт дас хотэ́ль")
            )),
            Word("de-4-2", "Bus", "автобус (der Bus)", "бус", 4, listOf(
                Example("Der Bus Nummer 100 fährt zum Alexanderplatz.", "Автобус номер 100 едет до Александерплац.", "дэр бус ну́ммэр ху́ндерт фэрт цум"),
                Example("Wann kommt der nächste Bus?", "Когда придет следующий автобус?", "ван комт дэр нэ́хьстэ бус")
            )),
            Word("de-4-3", "Zug", "поезд (der Zug)", "цук", 4, listOf(
                Example("Der Zug nach München fährt auf Gleis 4 ein.", "Поезд в Мюнхен прибывает на 4-й путь.", "дэр цук нах мю́нхен фэрт ауф гляйс фир"),
                Example("Wir reisen oft mit dem Zug.", "Мы часто путешествуем на поезде.", "вир ра́йзен офт мит дэм цук")
            )),
            Word("de-4-4", "Bahnhof", "вокзал (der Bahnhof)", "ба́нхоф", 4, listOf(
                Example("Treffen wir uns am Hauptbahnhof.", "Встретимся на Главном вокзале.", "трэ́ффен вир унс ам ха́упт-ба́нхоф"),
                Example("Der Bahnhof ist nur fünf Minuten entfernt.", "Вокзал находится всего в пяти минутах.", "дэр ба́нхоф ист нур фюнф мину́тен энтфэ́рнт")
            )),
            Word("de-4-5", "Flughafen", "аэропорт (der Flughafen)", "флю́гхафен", 4, listOf(
                Example("Wie komme ich am schnellsten zum Flughafen?", "Как мне быстрее всего добраться в аэропорт?", "ви ко́ммэ их ам шнэ́льстен цум флю́гхафен"),
                Example("Unser Flug geht um vierzehn Uhr.", "Наш вылет в четырнадцать часов.", "у́нзэр флюг гейт ум фи́рцэйн ур")
            )),
            Word("de-4-6", "Fahrkarte", "билет (die Fahrkarte / das Ticket)", "фа́р-картэ", 4, listOf(
                Example("Eine einfache Fahrkarte nach Frankfurt, bitte.", "Один билет в один конец до Франкфурта, пожалуйста.", "а́йнэ а́йнфахэ фа́р-картэ нах фра́нкфурт би́ттэ"),
                Example("Vergessen Sie nicht, die Fahrkarte zu entwerten.", "Не забудьте прокомпостировать билет.", "фэргэ́ссен зи нихт ди фаркартэ цу энтвэ́ртен")
            )),
            Word("de-4-7", "links", "налево / слева", "линкс", 4, listOf(
                Example("Biegen Sie an der Kreuzung nach links ab.", "Поверните на перекрестке налево.", "би́ген зи ан дэр кро́йцунг нах линкс ап"),
                Example("Das Museum befindet sich auf der linken Seite.", "Музей находится с левой стороны.", "дас музэ́ум бэфи́ндэт зих ауф дэр ли́нкен за́йтэ")
            )),
            Word("de-4-8", "rechts", "направо / справа", "рэхьтс", 4, listOf(
                Example("Nach dem Supermarkt rechts abbiegen.", "После супермаркета поверните направо.", "нах дэм зу́пэрмаркт рэхьтс а́пбиген"),
                Example("Der Eingang ist gleich rechts.", "Вход прямо справа.", "дэр а́йнганг ист гляйх рэхьтс")
            )),
            Word("de-4-9", "geradeaus", "прямо", "гэрадэа́ус", 4, listOf(
                Example("Fahren Sie immer geradeaus weiter.", "Езжайте всё время прямо.", "фа́рен зи и́ммэр гэрадэа́ус ва́йтэр"),
                Example("Etwa zweihundert Meter geradeaus gehen.", "Пройти около двухсот метров прямо.", "э́тва цва́йхундерт мэ́тэр гэрадэа́ус ге́ен")
            )),
            Word("de-4-10", "nah", "близко / рядом", "на", 4, listOf(
                Example("Das Hotel liegt sehr nah am Zentrum.", "Отель расположен очень близко к центру.", "дас хотэ́ль ликт зэр на ам цэ́нтрум"),
                Example("Ist eine U-Bahn-Station in der Nähe?", "Есть станция метро поблизости?", "ист а́йнэ у-бан-стацио́н ин дэр нэ́э")
            )),

            // Day 5: Отель и комната
            Word("de-5-1", "Hotel", "отель (das Hotel)", "хотэ́ль", 5, listOf(
                Example("Ich habe ein Zimmer in diesem Hotel gebucht.", "Я забронировал номер в этом отеле.", "их ха́бэ айн ци́ммэр ин ди́зэм хотэ́ль гэбу́хт"),
                Example("Das Hotel bietet kostenloses Frühstück.", "Отель предлагает бесплатный завтрак.", "дас хотэ́ль би́тэт ко́стэнлозэс фрю́штюк")
            )),
            Word("de-5-2", "Zimmer", "комната / номер (das Zimmer)", "ци́ммэр", 5, listOf(
                Example("Ein Doppelzimmer mit Balkon und Blick auf die Stadt.", "Двухместный номер с балконом и видом на город.", "айн до́ппэль-циммэр мит балко́н"),
                Example("Das Zimmer ist ruhig und sauber.", "Номер тихий и чистый.", "дас ци́ммэр ист ру́их унт за́убэр")
            )),
            Word("de-5-3", "Schlüssel", "ключ (der Schlüssel)", "шлю́ссель", 5, listOf(
                Example("Hier ist Ihr Zimmerschlüssel, Zimmer 204.", "Вот ваш ключ от номера, комната 204.", "хир ист ир ци́ммэр-шлюссель"),
                Example("Bitte geben Sie die Schlüsselkarte an der Rezeption ab.", "Пожалуйста, сдайте карту-ключ на стойке регистрации.", "би́ттэ ге́йбен зи ди шлю́ссель-картэ")
            )),
            Word("de-5-4", "Pass", "паспорт (der Pass / Reisepass)", "пас", 5, listOf(
                Example("Darf ich bitte Ihren Reisepass sehen?", "Разрешите взглянуть на ваш загранпаспорт?", "дарф их би́ттэ и́рен ра́йзэпас зэ́ен"),
                Example("Hier ist mein Pass und das Visum.", "Вот мой паспорт и виза.", "хир ист майн пас унт дас ви́зум")
            )),
            Word("de-5-5", "Badezimmer", "ванная комната (das Badezimmer)", "ба́дэ-циммэр", 5, listOf(
                Example("Das Badezimmer hat eine moderne Dusche.", "В ванной комнате есть современный душ.", "дас ба́дэ-циммэр хат а́йнэ модэ́рнэ ду́шэ"),
                Example("Wo finde ich die Toilette?", "Где находится туалет?", "во фи́ндэ их ди туалэ́ттэ")
            )),
            Word("de-5-6", "WLAN", "вай-фай / интернет (das WLAN)", "вэ-лан", 5, listOf(
                Example("Wie lautet das WLAN-Passwort?", "Какой пароль от сети Wi-Fi?", "ви ла́утэт дас вэ-лан па́сворт"),
                Example("Das WLAN ist im gesamten Haus kostenlos.", "Wi-Fi бесплатен на всей территории гостиницы.", "дас вэ-лан ист ко́стэнлос")
            )),
            Word("de-5-7", "sauber", "чистый", "за́убэр", 5, listOf(
                Example("Die Handtücher sind frisch und sauber.", "Полотенца свежие и чистые.", "ди ха́ндтюхэр зинт фриш унт за́убэр"),
                Example("Könnten Sie bitte das Zimmer reinigen?", "Не могли бы вы убрать номер?", "кё́ннтен зи би́ттэ дас ци́ммэр ра́йниген")
            )),
            Word("de-5-8", "Bett", "кровать (das Bett)", "бэт", 5, listOf(
                Example("Das Bett ist sehr bequem.", "Кровать очень удобная.", "дас бэт ист зэр бэкве́йм"),
                Example("Ich gehe jetzt ins Bett, gute Nacht!", "Я сейчас иду в кровать, спокойной ночи!", "их ге́е йетцт инс бэт гу́тэ нахт")
            )),
            Word("de-5-9", "Tür", "дверь (die Tür)", "тюр", 5, listOf(
                Example("Bitte schließen Sie die Tür leise.", "Пожалуйста, закрывайте дверь тихо.", "би́ттэ шли́ссен зи ди тюр ла́йзэ"),
                Example("Die Tür öffnet sich automatisch.", "Дверь открывается автоматически.", "ди тюр э́ффнэт зих аутома́тиш")
            )),
            Word("de-5-10", "Hilfe", "помощь (die Hilfe)", "хи́льфэ", 5, listOf(
                Example("Brauchen Sie Hilfe mit den Koffern?", "Вам нужна помощь с чемоданами?", "бра́ухен зи хи́льфэ мит дэн ко́ффэрн"),
                Example("Vielen Dank für Ihre freundliche Hilfe!", "Огромное спасибо за вашу доброжелательную помощь!", "фи́лен данк фюр и́рэ фро́йндлихэ хи́льфэ")
            )),

            // Day 6: Покупки и деньги
            Word("de-6-1", "Geld", "деньги (das Geld)", "гельт", 6, listOf(
                Example("Ich habe leider kein Bargeld dabei.", "К сожалению, у меня нет с собой наличных денег.", "их ха́бэ ля́йдэр кайн ба́ргельт даба́й"),
                Example("Geld abheben am Bankautomaten.", "Снять деньги в банкомате.", "гельт а́пхэйбен ам банк-аутома́тен")
            )),
            Word("de-6-2", "Karte", "карта (die Karte)", "ка́ртэ", 6, listOf(
                Example("Kann ich mit Karte zahlen?", "Могу ли я расплатиться картой?", "кан их мит ка́ртэ ца́лен"),
                Example("Halten Sie Ihre Karte an das Terminal.", "Приложите карту к терминалу.", "ха́льтен зи и́рэ картэ ан дас тэрмина́л")
            )),
            Word("de-6-3", "Preis", "цена (der Preis)", "прайс", 6, listOf(
                Example("Was ist der Endpreis inklusive Mehrwertsteuer?", "Какова итоговая цена с учетом НДС?", "вас ист дэр э́нтпрайс инклюзи́вэ"),
                Example("Der Preis ist sehr günstig.", "Цена очень выгодная.", "дэр прайс ист зэр гю́нстих")
            )),
            Word("de-6-4", "kaufen", "покупать", "ка́уфен", 6, listOf(
                Example("Ich möchte ein Andenken kaufen.", "Я хочу купить памятный сувенир.", "их мё́хьтэ айн а́ндэнкен ка́уфен"),
                Example("Wo kann man hier Fahrkarten kaufen?", "Где здесь можно купить билеты?", "во кан ман хир фа́ркартен ка́уфен")
            )),
            Word("de-6-5", "Geschäft", "магазин (das Geschäft / der Laden)", "гэшэ́фт", 6, listOf(
                Example("Das Geschäft öffnet morgens um neun Uhr.", "Магазин открывается в девять утра.", "дас гэшэ́фт э́ффнэт мо́ргенс ум нойн ур"),
                Example("In diesem Geschäft gibt es gute Rabatte.", "В этом магазине хорошие скидки.", "ин ди́зэм гэшэ́фт гипт эс гу́тэ раба́ттэ")
            )),
            Word("de-6-6", "teuer", "дорогой (по цене)", "то́йер", 6, listOf(
                Example("Dieses Restaurant ist mir zu teuer.", "Этот ресторан для меня слишком дорогой.", "ди́зэс рэстора́н ист мир цу то́йер"),
                Example("Gibt es ein weniger teures Hotel?", "Есть ли менее дорогая гостиница?", "гипт эс айн вэ́нигэр то́йрэс хотэ́ль")
            )),
            Word("de-6-7", "billig", "дешёвый / недорогой", "би́ллих", 6, listOf(
                Example("Dieses Ticket ist erstaunlich billig.", "Этот билет удивительно дешёвый.", "ди́зэс ти́кэт ист эршта́унлих би́ллих"),
                Example("Gute Qualität muss nicht immer teuer sein.", "Хорошее качество не обязательно должно быть дорогим.", "гу́тэ квалитэ́т мус нихт и́ммэр то́йер зайн")
            )),
            Word("de-6-8", "Quittung", "чек / квитанция (die Quittung / der Bon)", "кви́ттунг", 6, listOf(
                Example("Brauchen Sie die Quittung?", "Вам нужен чек?", "бра́ухен зи ди кви́ттунг"),
                Example("Hier ist Ihr Kassenbon, vielen Dank!", "Вот ваш кассовый чек, спасибо большое!", "хир ист ир ка́ссэнбон фи́лен данк")
            )),
            Word("de-6-9", "Tasche", "сумка / пакет (die Tasche)", "та́шэ", 6, listOf(
                Example("Brauchen Sie eine Tüte oder Tasche?", "Вам нужен пакет или сумка?", "бра́ухен зи а́йнэ тю́тэ о́дэр та́шэ"),
                Example("Ich habe meine Tasche im Zug vergessen.", "Я забыл свою сумку в поезде.", "их ха́бэ ма́йнэ та́шэ ин дэм цук фэргэ́ссен")
            )),
            Word("de-6-10", "Rabatt", "скидка (der Rabatt)", "раба́тт", 6, listOf(
                Example("Gibt es einen Rabatt für Studenten?", "Есть скидка для студентов?", "гипт эс а́йнен раба́тт фюр штудэ́нтен"),
                Example("Heute gibt es zwanzig Prozent Rabatt.", "Сегодня действует скидка 20 процентов.", "хо́йтэ гипт эс цва́нцихь процэ́нт раба́тт")
            )),

            // Day 7: Время и календарь
            Word("de-7-1", "Zeit", "время (die Zeit)", "цайт", 7, listOf(
                Example("Wie viel Uhr ist es? Wie spät ist es?", "Сколько сейчас времени? Который час?", "ви филь ур ист эс"),
                Example("Ich habe heute leider keine Zeit.", "К сожалению, у меня сегодня нет времени.", "их ха́бэ хо́йтэ ля́йдэр ка́йнэ цайт")
            )),
            Word("de-7-2", "Stunde", "час (die Stunde, 60 минут)", "шту́ндэ", 7, listOf(
                Example("Der Kurs dauert anderthalb Stunden.", "Занятие длится полтора часа.", "дэр курс да́уэрт а́ндэртхальп шту́нден"),
                Example("In einer Stunde bin ich fertig.", "Через один час я закончу.", "ин а́йнэр шту́ндэ бин их фэ́ртихь")
            )),
            Word("de-7-3", "Minute", "минута (die Minute)", "мину́тэ", 7, listOf(
                Example("Warten Sie bitte einen Augenblick, zwei Minuten.", "Подождите, пожалуйста, мгновение, две минуты.", "ва́ртен зи би́ттэ цвай мину́тен"),
                Example("Der Bus kommt in fünf Minuten.", "Автобус прибудет через 5 минут.", "дэр бус комт ин фюнф мину́тен")
            )),
            Word("de-7-4", "heute", "сегодня", "хо́йтэ", 7, listOf(
                Example("Heute ist das Wetter herrlich sonnig.", "Сегодня погода восхитительно солнечная.", "хо́йтэ ист дас вэ́ттэр хэ́ррлих зо́нних"),
                Example("Was hast du heute noch vor?", "Какие у тебя ещё планы на сегодня?", "вас хаст ду хо́йтэ нох фор")
            )),
            Word("de-7-5", "morgen", "завтра", "мо́рген", 7, listOf(
                Example("Bis morgen, schönen Feierabend!", "До завтра, приятного вечера после работы!", "бис мо́рген шё́нен фа́йэрабэнд"),
                Example("Morgen fahre ich nach Hamburg.", "Завтра я еду в Гамбург.", "мо́рген фа́рэ их нах ха́мбург")
            )),
            Word("de-7-6", "gestern", "вчера", "гэ́стэрн", 7, listOf(
                Example("Gestern habe ich ein interessantes Buch gelesen.", "Вчера я прочитал интересную книгу.", "гэ́стэрн ха́бэ их айн интэрэсса́нтэс бух гэле́зен"),
                Example("Gestern hat es den ganzen Tag geschneit.", "Вчера весь день шел снег.", "гэ́стэрн хат эс дэн га́нцен таг гэшна́йт")
            )),
            Word("de-7-7", "Morgen", "утро (der Morgen)", "мо́рген", 7, listOf(
                Example("Guten Morgen, haben Sie gut geschlafen?", "Доброе утро, вы хорошо спали?", "гу́тен мо́рген ха́бен зи гут гэшла́фен"),
                Example("Am Morgen trinke ich gern Espresso.", "По утрам я люблю пить эспрессо.", "ам мо́рген три́нкэ их гэрн эспрэ́ссо")
            )),
            Word("de-7-8", "Abend", "вечер (der Abend)", "а́бэнд", 7, listOf(
                Example("Guten Abend meine Damen und Herren!", "Добрый вечер, дамы и господа!", "гу́тен а́бэнд ма́йнэ да́мэн унт хэ́ррэн"),
                Example("Was machst du heute Abend?", "Что ты делаешь сегодня вечером?", "вас махст ду хо́йтэ а́бэнд")
            )),
            Word("de-7-9", "Nacht", "ночь (die Nacht)", "нахт", 7, listOf(
                Example("Gute Nacht und schlaf schön!", "Доброй ночи и приятных снов!", "гу́тэ нахт унт шлаф шён"),
                Example("In der Nacht kühlt es deutlich ab.", "Ночью становится заметно прохладнее.", "ин дэр нахт кюльт эс до́йтлих ап")
            )),
            Word("de-7-10", "jetzt", "сейчас / теперь", "йетцт", 7, listOf(
                Example("Jetzt verstehe ich diesen Satz endlich!", "Теперь я наконец-то понимаю это предложение!", "йетцт фэрште́е их ди́зэн затц э́нтлих"),
                Example("Wir müssen jetzt sofort losgehen.", "Нам нужно прямо сейчас выходить.", "вир мю́ссен йетцт зофо́рт ло́сгеен")
            )),
            Word("de-8-1", "Arbeit", "работа / труд (die Arbeit)", "а́рбайт", 8, listOf(
                Example("Ich mag meine neue Arbeit sehr.", "Мне очень нравится моя новая работа.", "их мак ма́йнэ но́йэ а́рбайт зэр"),
                Example("Er sucht eine gute Arbeit.", "Он ищет хорошую работу.", "эр зухт а́йнэ гу́тэ а́рбайт")
            )),
            Word("de-8-2", "Büro", "офис / кабинет (das Büro)", "бюро́", 8, listOf(
                Example("Unser Büro liegt im Stadtzentrum.", "Наш офис находится в центре города.", "у́нзэр бюро́ ликт им шта́тцэнтрум"),
                Example("Ich verlasse das Büro um sechs.", "Я выхожу из офиса в шесть.", "их фэрла́ссэ дас бюро́ ум зэкс")
            )),
            Word("de-8-3", "Chef", "начальник / шеф (der Chef)", "шэф", 8, listOf(
                Example("Der Chef hat das neue Projekt bestätigt.", "Шеф утвердил новый проект.", "дэр шэф хат дас но́йэ прое́кт бэштэ́тикт"),
                Example("Sprechen Sie zuerst mit dem Chef.", "Поговорите сначала с шефом.", "шпрэ́хен зи цуэ́рст мит дэм шэф")
            )),
            Word("de-8-4", "Kollege", "коллега (der Kollege)", "коле́гэ", 8, listOf(
                Example("Mein Kollege hat mir heute sehr geholfen.", "Мой коллега мне сегодня очень помог.", "майн коле́гэ хат мир хо́йтэ зэр гэхо́льфен"),
                Example("Wir haben nette Kollegen.", "У нас приятные коллеги.", "вир ха́бен нэ́ттэ коле́ген")
            )),
            Word("de-8-5", "Termin", "встреча / запись (der Termin)", "тэрми́н", 8, listOf(
                Example("Ich habe um zehn einen wichtigen Termin.", "В десять у меня важная встреча.", "их ха́бэ ум цэн а́йнен ви́хтиген тэрми́н"),
                Example("Können wir den Termin verschieben?", "Можем мы перенести встречу?", "кё́ннен вир дэн тэрми́н фэрши́бен")
            )),
            Word("de-8-6", "Projekt", "проект (das Projekt)", "прое́кт", 8, listOf(
                Example("Dieses Projekt ist sehr bedeutend.", "Этот проект очень значимый.", "ди́зэс прое́кт ист зэр бэдо́йтэнт"),
                Example("Wir haben das Projekt erfolgreich beendet.", "Мы успешно завершили проект.", "вир ха́бен дас прое́кт бээ́ндэт")
            )),
            Word("de-8-7", "Gehalt", "зарплата (das Gehalt)", "гэха́льт", 8, listOf(
                Example("Wann bekommen wir das Gehalt?", "Когда мы получим зарплату?", "ван бэко́ммен вир дас гэха́льт"),
                Example("Ein faires Gehalt ist wichtig.", "Справедливая зарплата важна.", "айн фа́йрэс гэха́льт ист ви́хтих")
            )),
            Word("de-8-8", "Firma", "компания / фирма (die Firma)", "фи́рма", 8, listOf(
                Example("Er arbeitet bei einer großen Firma.", "Он работает в крупной фирме.", "эр а́рбайтэт бай а́йнэр гро́сен фи́рма"),
                Example("Unsere Firma expandiert.", "Наша фирма расширяется.", "у́нзэрэ фи́рма экспанди́рт")
            )),
            Word("de-8-9", "Pause", "перерыв / пауза (die Pause)", "па́узэ", 8, listOf(
                Example("Machen wir eine kurze Kaffeepause.", "Давайте сделаем короткую паузу на кофе.", "ма́хен вир а́йнэ ку́рцэ ка́фэпаузэ"),
                Example("Die Pause dauert eine halbe Stunde.", "Перерыв длится полчаса.", "ди па́узэ да́уэрт а́йнэ ха́льбэ шту́ндэ")
            )),
            Word("de-8-10", "Aufgabe", "задача / задание (die Aufgabe)", "а́уфгабэ", 8, listOf(
                Example("Ich habe alle Aufgaben erledigt.", "Я выполнил все задачи.", "их ха́бэ а́ллэ а́уфгабен эрле́дихт"),
                Example("Eine schwierige Aufgabe.", "Трудная задача.", "а́йнэ шви́ригэ а́уфгабэ")
            )),
            Word("de-9-1", "Haus", "дом (das Haus)", "хаус", 9, listOf(
                Example("Sie wohnen in einem schönen Haus.", "Они живут в красивом доме.", "зи во́нен ин а́йнэм шё́нен хаус"),
                Example("Wir haben ein neues Haus gekauft.", "Мы купили новый дом.", "вир ха́бен айн но́йэс хаус гэка́уфт")
            )),
            Word("de-9-2", "Wohnung", "квартира (die Wohnung)", "во́нунг", 9, listOf(
                Example("Meine Wohnung liegt im dritten Stock.", "Моя квартира на третьем этаже.", "ма́йнэ во́нунг ликт им дри́ттэн шток"),
                Example("Sie mieten eine helle Wohnung.", "Они снимают светлую квартиру.", "зи ми́тен а́йнэ хэ́ллэ во́нунг")
            )),
            Word("de-9-3", "Küche", "кухня (die Küche)", "кю́хэ", 9, listOf(
                Example("Es riecht wunderbar in der Küche.", "На кухне пахнет замечательно.", "эс рихт ву́ндэрбар ин дэр кю́хэ"),
                Example("Wir sitzen zusammen in der Küche.", "Мы сидим вместе на кухне.", "вир зи́тцен цуза́ммен ин дэр кю́хэ")
            )),
            Word("de-9-4", "Zimmer", "комната (das Zimmer)", "ци́ммэр", 9, listOf(
                Example("Das Zimmer ist ruhig und gemütlich.", "Комната тихая и уютная.", "дас ци́ммэр ист ру́их унт гэмю́тлих"),
                Example("Ein Hotelzimmer mit Balkon.", "Номер в отеле с балконом.", "айн хотэ́льциммэр мит балко́н")
            )),
            Word("de-9-5", "Tür", "дверь (die Tür)", "тюр", 9, listOf(
                Example("Schließen Sie bitte die Eingangstür.", "Закройте, пожалуйста, входную дверь.", "шли́сен зи би́ттэ ди а́йнгангстюр"),
                Example("Jemand klopft an die Tür.", "Кто-то стучит в дверь.", "е́мант клопфт ан ди тюр")
            )),
            Word("de-9-6", "Fenster", "окно (das Fenster)", "фэ́нстэр", 9, listOf(
                Example("Öffnen Sie das Fenster für frische Luft.", "Откройте окно для свежего воздуха.", "э́ффнен зи дас фэ́нстэр"),
                Example("Das Fenster geht zum Garten.", "Окно выходит в сад.", "дас фэ́нстэр гейт цум га́ртэн")
            )),
            Word("de-9-7", "Tisch", "стол (der Tisch)", "тиш", 9, listOf(
                Example("Das Essen steht auf dem Tisch.", "Еда стоит на столе.", "дас э́ссен штэйт ауф дэм тиш"),
                Example("Wir brauchen einen größeren Tisch.", "Нам нужен стол побольше.", "вир бра́ухен а́йнен грё́сэрэн тиш")
            )),
            Word("de-9-8", "Stuhl", "стул (der Stuhl)", "штуль", 9, listOf(
                Example("Nehmen Sie bitte auf dem Stuhl Platz.", "Присаживайтесь, пожалуйста, на стул.", "не́мен зи би́ттэ ауф дэм штуль платц"),
                Example("Dieser Stuhl ist sehr bequem.", "Этот стул очень удобный.", "ди́зэр штуль ист зэр бэкве́м")
            )),
            Word("de-9-9", "Bett", "кровать / постель (das Bett)", "бэт", 9, listOf(
                Example("Es ist Zeit, ins Bett zu gehen.", "Пора идти в постель.", "эс ист цайт инс бэт цу ге́ен"),
                Example("Das Bett ist weich und warm.", "Постель мягкая и теплая.", "дас бэт ист вайх унт варм")
            )),
            Word("de-9-10", "Schlüssel", "ключ (der Schlüssel)", "шлю́ссель", 9, listOf(
                Example("Wo ist mein Hausschlüssel?", "Где мой ключ от дома?", "во ист майн ха́усшлюссель"),
                Example("Hier ist der Zimmerschlüssel.", "Вот ключ от номера.", "хир ист дэр ци́ммэршлюссель")
            )),
            Word("de-10-1", "Familie", "семья (die Familie)", "фами́лиэ", 10, listOf(
                Example("Meine Familie ist sehr herzlich.", "Моя семья очень радушная.", "ма́йнэ фами́лиэ ист зэр хэ́рцлих"),
                Example("Familie ist das Wichtigste.", "Семья — самое главное.", "фами́лиэ ист дас ви́хтихстэ")
            )),
            Word("de-10-2", "Eltern", "родители (die Eltern)", "э́льтэрн", 10, listOf(
                Example("Meine Eltern wohnen in München.", "Мои родители живут в Мюнхене.", "ма́йнэ э́льтэрн во́нен ин мю́нхен"),
                Example("Rufen Sie Ihre Eltern an.", "Позвоните родителям.", "ру́фен зи и́рэ э́льтэрн ан")
            )),
            Word("de-10-3", "Vater", "отец (der Vater)", "фа́тэр", 10, listOf(
                Example("Mein Vater kocht am Wochenende.", "Мой отец готовит на выходных.", "майн фа́тэр кохт ам во́хэнэндэ"),
                Example("Er ist ein vorbildlicher Vater.", "Он примерный отец.", "эр ист айн фо́рбильтлихэр фа́тэр")
            )),
            Word("de-10-4", "Mutter", "мать / мама (die Mutter)", "му́ттэр", 10, listOf(
                Example("Meine Mutter bäckt leckeren Kuchen.", "Моя мама печет вкусный пирог.", "ма́йнэ му́ттэр бэкт ле́кэрэн ку́хен"),
                Example("Ich habe meine Mutter lieb.", "Я люблю свою маму.", "их ха́бэ ма́йнэ му́ттэр лип")
            )),
            Word("de-10-5", "Sohn", "сын (der Sohn)", "зон", 10, listOf(
                Example("Ihr Sohn geht schon zur Schule.", "Их сын уже ходит в школу.", "ир зон гейт шон цур шу́лэ"),
                Example("Er ist sehr stolz auf seinen Sohn.", "Он очень гордится своим сыном.", "эр ист зэр штольц ауф за́йнен зон")
            )),
            Word("de-10-6", "Tochter", "дочь (die Tochter)", "то́хтэр", 10, listOf(
                Example("Unsere Tochter lernt fleißig Deutsch.", "Наша дочь прилежно учит немецкий.", "у́нзэрэ то́хтэр лёрнт фля́йсихь дойч"),
                Example("Sie hat zwei kleine Töchter.", "У нее две маленькие дочки.", "зи хат цвай кля́йнэ тё́хьтэр")
            )),
            Word("de-10-7", "Bruder", "брат (der Bruder)", "бру́дэр", 10, listOf(
                Example("Mein Bruder studiert in Berlin.", "Мой брат учится в Берлине.", "майн бру́дэр штуди́рт ин бэрли́н"),
                Example("Hast du einen Bruder?", "У тебя есть брат?", "хаст ду а́йнен бру́дэр")
            )),
            Word("de-10-8", "Schwester", "сестра (die Schwester)", "швэ́стэр", 10, listOf(
                Example("Meine Schwester ist Ärztin von Beruf.", "Моя сестра — врач по профессии.", "ма́йнэ швэ́стэр ист э́рцтин фон бэру́ф"),
                Example("Sie besucht ihre Schwester.", "Она навещает свою сестру.", "зи бэзу́хт и́рэ швэ́стэр")
            )),
            Word("de-10-9", "Kind", "ребенок (das Kind)", "кинт", 10, listOf(
                Example("Jedes Kind freut sich über Geschenke.", "Каждый ребенок радуется подаркам.", "е́дэс кинт фройт зих ю́бэр гэшэ́нкэ"),
                Example("Das Kind schläft friedlich.", "Ребенок мирно спит.", "дас кинт шлэфт фри́тлих")
            )),
            Word("de-10-10", "Kinder", "дети (die Kinder)", "ки́ндэр", 10, listOf(
                Example("Die Kinder spielen draußen im Park.", "Дети играют на улице в парке.", "ди ки́ндэр шпи́лен дра́усен им парк"),
                Example("Wir haben drei Kinder.", "У нас трое детей.", "вир ха́бен драй ки́ндэр")
            )),
            Word("de-11-1", "Stadt", "город (die Stadt)", "штат", 11, listOf(
                Example("Wien ist eine wunderschöne Stadt.", "Вена — прекрасный город.", "вин ист а́йнэ ву́ндэршёнэ штат"),
                Example("Ich wohne gern in dieser Stadt.", "Мне нравится жить в этом городе.", "их во́нэ гэрн ин ди́зэр штат")
            )),
            Word("de-11-2", "Straße", "улица (die Straße)", "штра́ссэ", 11, listOf(
                Example("Gehen Sie diese Straße geradeaus.", "Идите прямо по этой улице.", "ге́ен зи ди́зэ штра́ссэ гэра́дэаус"),
                Example("Die Straße ist sehr lebendig.", "Улица очень оживленная.", "ди штра́ссэ ист зэр ле́бэндихь")
            )),
            Word("de-11-3", "Platz", "площадь / место (der Platz)", "платц", 11, listOf(
                Example("Treffen wir uns am Marktplatz.", "Встретимся на Рыночной площади.", "трэ́ффен вир унс ам ма́рктплатц"),
                Example("Ist dieser Platz noch frei?", "Это место еще свободно?", "ист ди́зэр платц нох фрай")
            )),
            Word("de-11-4", "Park", "парк (der Park)", "парк", 11, listOf(
                Example("Lass uns im Stadtpark spazieren.", "Давай погуляем в городском парке.", "лас унс им штатпарк шпаци́рен"),
                Example("Der Park ist voller Blumen.", "В парке полно цветов.", "дэр парк ист фо́ллэр блу́мен")
            )),
            Word("de-11-5", "Brücke", "мост (die Brücke)", "брю́ккэ", 11, listOf(
                Example("Überqueren Sie die alte Brücke.", "Перейдите старый мост.", "юбэркве́рен зи ди а́льтэ брю́ккэ"),
                Example("Eine Brücke über den Fluss.", "Мост через реку.", "а́йнэ брю́ккэ ю́бэр дэн флус")
            )),
            Word("de-11-6", "Gebäude", "здание (das Gebäude)", "гэбо́йдэ", 11, listOf(
                Example("Das Rathaus ist ein historisches Gebäude.", "Ратуша — историческое здание.", "дас ра́тхаус ист айн хисто́ришэс гэбо́йдэ"),
                Example("Ein modernes Gebäude.", "Современное здание.", "айн модэ́рнэс гэбо́йдэ")
            )),
            Word("de-11-7", "Ecke", "угол (die Ecke)", "э́ккэ", 11, listOf(
                Example("Die Apotheke liegt gleich an der Ecke.", "Аптека прямо за углом.", "ди апотэ́кэ ликт гляйх ан дэр э́ккэ"),
                Example("Biegen Sie an der Ecke ab.", "Поверните на углу.", "би́ген зи ан дэр э́ккэ ап")
            )),
            Word("de-11-8", "Weg", "путь / дорога (der Weg)", "век", 11, listOf(
                Example("Können Sie mir den Weg zeigen?", "Не могли бы вы показать мне дорогу?", "кё́ннен зи мир дэн век ца́йген"),
                Example("Der Weg ist nicht weit.", "Путь недалекий.", "дэр век ист нихт вайт")
            )),
            Word("de-11-9", "Ampel", "светофор (die Ampel)", "а́мпель", 11, listOf(
                Example("Warten Sie an der roten Ampel.", "Подождите на красный свет светофора.", "ва́ртен зи ан дэр ро́тен а́мпель"),
                Example("Bei Grün dürfen Sie gehen.", "На зеленый можно идти.", "бай грюн дю́рфен зи ге́ен")
            )),
            Word("de-11-10", "Kreuzung", "перекресток (die Kreuzung)", "кро́йцунг", 11, listOf(
                Example("An der nächsten Kreuzung biegen Sie links ab.", "На следующем перекрестке поверните налево.", "ан дэр нэ́хстэн кро́йцунг"),
                Example("Vorsicht an der Kreuzung.", "Осторожно на перекрестке.", "фо́рзихьт ан дэр кро́йцунг")
            )),
            Word("de-12-1", "Bus", "автобус (der Bus)", "бус", 12, listOf(
                Example("Der Bus Nummer fünf fährt zum Zentrum.", "Пятый автобус едет в центр.", "дэр бус ну́ммэр фюнф фэрт цум цэ́нтрум"),
                Example("Wann kommt der nächste Bus?", "Когда придет следующий автобус?", "ван комт дэр нэ́хстэ бус")
            )),
            Word("de-12-2", "Zug", "поезд (der Zug)", "цук", 12, listOf(
                Example("Der Zug fährt von Gleis vier ab.", "Поезд отправляется с четвертого пути.", "дэр цук фэрт фон гляйс фир ап"),
                Example("Ich reise lieber mit dem Zug.", "Я предпочитаю путешествовать на поезде.", "их ра́йзэ ли́бэр мит дэм цук")
            )),
            Word("de-12-3", "Auto", "автомобиль / машина (das Auto)", "а́уто", 12, listOf(
                Example("Können Sie Auto fahren?", "Вы умеете водить машину?", "кё́ннен зи а́уто фа́рен"),
                Example("Mein Auto steht auf dem Parkplatz.", "Моя машина стоит на парковке.", "майн а́уто штэйт ауф дэм па́ркплатц")
            )),
            Word("de-12-4", "Taxi", "такси (das Taxi)", "та́кси", 12, listOf(
                Example("Rufen Sie mir bitte ein Taxi.", "Вызовите мне, пожалуйста, такси.", "ру́фен зи мир би́ттэ айн та́кси"),
                Example("Wir fahren mit dem Taxi.", "Мы поедем на такси.", "вир фа́рен мит дэм та́кси")
            )),
            Word("de-12-5", "Fahrkarte", "проездной билет (die Fahrkarte)", "фа́ркартэ", 12, listOf(
                Example("Eine Fahrkarte hin und zurück, bitte.", "Один билет туда и обратно, пожалуйста.", "а́йнэ фа́ркартэ хин унт цюрю́к"),
                Example("Haben Sie Ihre Fahrkarte?", "У вас есть билет?", "ха́бен зи и́рэ фа́ркартэ")
            )),
            Word("de-12-6", "Bahnhof", "вокзал (der Bahnhof)", "ба́нхоф", 12, listOf(
                Example("Wie weit ist es zum Hauptbahnhof?", "Как далеко до главного вокзала?", "ви вайт ист эс цум ха́уптбанхоф"),
                Example("Treffen wir uns am Bahnhof.", "Встретимся на вокзале.", "трэ́ффен вир унс ам ба́нхоф")
            )),
            Word("de-12-7", "Haltestelle", "остановка (die Haltestelle)", "ха́льтэштэллэ", 12, listOf(
                Example("Die nächste Haltestelle heißt Rathaus.", "Следующая остановка называется «Ратуша».", "ди нэ́хстэ ха́льтэштэллэ хайст ра́тхаус"),
                Example("Steigen wir hier aus.", "Выходим здесь.", "шта́йген вир хир аус")
            )),
            Word("de-12-8", "Flug", "рейс / полет (der Flug)", "флук", 12, listOf(
                Example("Unser Flug hat leider Verspätung.", "Наш рейс, к сожалению, задерживается.", "у́нзэр флук хат ля́йдэр фэршпэ́тунг"),
                Example("Guten Flug und gute Reise!", "Хорошего полета и доброго пути!", "гу́тен флук унт гу́тэ ра́йзэ")
            )),
            Word("de-12-9", "Flughafen", "аэропорт (der Flughafen)", "флу́кхафен", 12, listOf(
                Example("Der Flughafen ist modern und groß.", "Аэропорт современный и большой.", "дэр флу́кхафен ист модэ́рн унт грос"),
                Example("Wir müssen zum Flughafen.", "Нам нужно в аэропорт.", "вир мю́ссен цум флу́кхафен")
            )),
            Word("de-12-10", "Gleis", "железнодорожный путь / платформа (das Gleis)", "гляйс", 12, listOf(
                Example("Der ICE kommt auf Gleis zwei an.", "Поезд ICE прибывает на путь номер два.", "дэр и-цэ-э комт ауф гляйс цвай ан"),
                Example("Achtung an Gleis drei.", "Внимание на третьем пути.", "а́хтунг ан гляйс драй")
            )),
            Word("de-13-1", "Essen", "еда / прием пищи (das Essen)", "э́ссен", 13, listOf(
                Example("Das Essen schmeckt ausgezeichnet.", "Еда на вкус превосходна.", "дас э́ссен шмэкт а́усгэцайхнэт"),
                Example("Wir kaufen Essen für heute Abend.", "Мы покупаем еду на сегодняшний вечер.", "вир ка́уфен э́ссен")
            )),
            Word("de-13-2", "Wasser", "вода (das Wasser)", "ва́ссэр", 13, listOf(
                Example("Ein Glas stilles Wasser, bitte.", "Стакан негазированной воды, пожалуйста.", "айн глас шти́ллэс ва́ссэр би́ттэ"),
                Example("Trinken Sie viel Wasser.", "Пейте много воды.", "три́нкен зи филь ва́ссэр")
            )),
            Word("de-13-3", "Brot", "хлеб (das Brot)", "брот", 13, listOf(
                Example("Frisches deutsches Brot ist weltberühmt.", "Свежий немецкий хлеб всемирно известен.", "фри́шэс до́йчэс брот ист вэ́льтбэрюмт"),
                Example("Ein Laib Schwarzbrot.", "Буханка черного хлеба.", "айн лайп шва́рцброт")
            )),
            Word("de-13-4", "Käse", "сыр (der Käse)", "кэ́зэ", 13, listOf(
                Example("Möchten Sie etwas Käse zum Frühstück?", "Хотите немного сыра к завтраку?", "мё́хьтен зи э́твас кэ́зэ"),
                Example("Schweizer Käse schmeckt mild.", "Швейцарский сыр мягкий на вкус.", "шва́йцэр кэ́зэ")
            )),
            Word("de-13-5", "Fleisch", "мясо (das Fleisch)", "флайш", 13, listOf(
                Example("Ich esse selten rotes Fleisch.", "Я редко ем красное мясо.", "их э́ссэ зэ́льтэн ро́тэс флайш"),
                Example("Ist dieses Fleisch frisch?", "Это мясо свежее?", "ист ди́зэс флайш фриш")
            )),
            Word("de-13-6", "Fisch", "рыба (der Fisch)", "фиш", 13, listOf(
                Example("Gebratener Fisch mit Kartoffeln.", "Жареная рыба с картофелем.", "гэбра́тэнэр фиш мит карто́ффэльн"),
                Example("Ich esse gern frischen Fisch.", "Я люблю есть свежую рыбу.", "их э́ссэ гэрн фри́шэн фиш")
            )),
            Word("de-13-7", "Apfel", "яблоко (der Apfel)", "а́пфель", 13, listOf(
                Example("Ich esse jeden Tag einen Apfel.", "Я каждый день ем яблоко.", "их э́ссэ е́дэн так а́йнен а́пфель"),
                Example("Ein saftiger roter Apfel.", "Сочное красное яблоко.", "айн за́фтигэр ро́тэр а́пфель")
            )),
            Word("de-13-8", "Milch", "молоко (die Milch)", "мильхь", 13, listOf(
                Example("Trinken Sie Kaffee mit Milch?", "Вы пьете кофе с молоком?", "три́нкен зи ка́фэ мит мильхь"),
                Example("Eine Packung frische Milch.", "Пакет свежего молока.", "а́йнэ па́кунг фри́шэ мильхь")
            )),
            Word("de-13-9", "Zucker", "сахар (der Zucker)", "цу́кэр", 13, listOf(
                Example("Ohne Zucker, bitte.", "Без сахара, пожалуйста.", "о́нэ цу́кэр би́ттэ"),
                Example("Ein Stück Zucker im Tee.", "Кусочек сахара в чае.", "айн штюк цу́кэр им тэ")
            )),
            Word("de-13-10", "Tee", "чай (der Tee)", "тэ", 13, listOf(
                Example("Eine Tasse heißer Pfefferminztee.", "Чашка горячего мятного чая.", "а́йнэ та́ссэ ха́йсэр пфэ́ффэрминтцтэ"),
                Example("Schwarzer oder grüner Tee?", "Черный или зеленый чай?", "шва́рцэр о́дэр грюнэр тэ")
            )),
            Word("de-14-1", "Speisekarte", "меню (die Speisekarte)", "шпа́йзэкартэ", 14, listOf(
                Example("Bringen Sie uns bitte die Speisekarte.", "Принесите нам, пожалуйста, меню.", "бри́нген зи унс би́ттэ ди шпа́йзэкартэ"),
                Example("Was steht auf der Speisekarte?", "Что есть в меню?", "вас штэйт ауф дэр шпа́йзэкартэ")
            )),
            Word("de-14-2", "bestellen", "заказывать", "бэштэ́ллен", 14, listOf(
                Example("Wir möchten gern bestellen.", "Мы бы хотели сделать заказ.", "вир мё́хьтен гэрн бэштэ́ллен"),
                Example("Was möchten Sie bestellen?", "Что вы хотите заказать?", "вас мё́хьтен зи бэштэ́ллен")
            )),
            Word("de-14-3", "Rechnung", "счет (die Rechnung)", "ре́хьнунг", 14, listOf(
                Example("Zusammen oder getrennt?", "Вместе или раздельно?", "цуза́ммен о́дэр гэтрэ́нт"),
                Example("Die Rechnung, bitte.", "Счет, пожалуйста.", "ди ре́хьнунг би́ттэ")
            )),
            Word("de-14-4", "Kellner", "официант (der Kellner)", "ке́льнэр", 14, listOf(
                Example("Der Kellner ist sehr aufmerksam.", "Официант очень внимателен.", "дэр ке́льнэр ист зэр а́уфмэркзам"),
                Example("Wir rufen den Kellner.", "Мы зовем официанта.", "вир ру́фен дэн ке́льнэр")
            )),
            Word("de-14-5", "Trinkgeld", "чаевые (das Trinkgeld)", "три́нкгельт", 14, listOf(
                Example("Stimmt so, das ist für Sie.", "Сдачи не надо, это вам.", "штимт зо дас ист фюр зи"),
                Example("Ein angemessenes Trinkgeld geben.", "Дать приличные чаевые.", "айн а́нгэмэссэнэс три́нкгельт")
            )),
            Word("de-14-6", "Löffel", "ложка (der Löffel)", "лё́ффэль", 14, listOf(
                Example("Ein Suppenlöffel, bitte.", "Суповую ложку, пожалуйста.", "айн зу́ппэнлёффэль би́ттэ"),
                Example("Hier ist ein sauberer Löffel.", "Вот чистая ложка.", "хир ист айн за́убэрэр лё́ффэль")
            )),
            Word("de-14-7", "Gabel", "вилка (die Gabel)", "га́бель", 14, listOf(
                Example("Messer und Gabel.", "Нож и вилка.", "мэ́ссэр унт га́бель"),
                Example("Geben Sie mir bitte eine Gabel.", "Дайте мне, пожалуйста, вилку.", "ге́бен зи мир би́ттэ а́йнэ га́бель")
            )),
            Word("de-14-8", "Messer", "нож (das Messer)", "мэ́ссэр", 14, listOf(
                Example("Das Messer schneidet sehr gut.", "Нож очень хорошо режет.", "дас мэ́ссэр шна́йдэт зэр гут"),
                Example("Vorsicht, das Messer ist scharf.", "Осторожно, нож острый.", "фо́рзихьт дас мэ́ссэр ист шарф")
            )),
            Word("de-14-9", "Teller", "тарелка (der Teller)", "те́ллэр", 14, listOf(
                Example("Ein tiefer Teller für die Suppe.", "Глубокая тарелка для супа.", "айн ти́фэр те́ллэр фюр ди зу́ппэ"),
                Example("Der Teller ist heiß.", "Тарелка горячая.", "дэр те́ллэр ист хайс")
            )),
            Word("de-14-10", "Glas", "стакан / бокал (das Glas)", "глас", 14, listOf(
                Example("Ein Glas trockener Rotwein, bitte.", "Бокал сухого красного вина, пожалуйста.", "айн глас тро́кэнэр ро́твайн"),
                Example("Füllen Sie das Glas mit Wasser.", "Наполните стакан водой.", "фю́ллен зи дас глас мит ва́ссэр")
            )),
            Word("de-15-1", "Hemd", "рубашка (das Hemd)", "хэмт", 15, listOf(
                Example("Er trägt ein weißes Hemd.", "Он носит белую рубашку.", "эр трэкт айн ва́йсэс хэмт"),
                Example("Bügeln Sie das Hemd.", "Погладьте рубашку.", "бю́гельн зи дас хэмт")
            )),
            Word("de-15-2", "Hose", "брюки / штаны (die Hose)", "хо́зэ", 15, listOf(
                Example("Diese schwarze Hose passt perfekt.", "Эти черные брюки сидят идеально.", "ди́зэ шва́рцэ хо́зэ паст пэрфэ́кт"),
                Example("Ich brauche eine neue Hose.", "Мне нужны новые брюки.", "их бра́ухэ а́йнэ но́йэ хо́зэ")
            )),
            Word("de-15-3", "Kleid", "платье (das Kleid)", "клайт", 15, listOf(
                Example("Ein wunderschönes Sommerkleid.", "Прекрасное летнее платье.", "айн ву́ндэршёнэс зо́ммэрклайт"),
                Example("Sie kauft ein blaues Kleid.", "Она покупает синее платье.", "зи ка́уфт айн бла́уэс клайт")
            )),
            Word("de-15-4", "Schuh", "туфля / ботинок (der Schuh)", "шу", 15, listOf(
                Example("Ziehen Sie bitte die Schuhe aus.", "Снимите, пожалуйста, обувь.", "ци́ен зи би́ттэ ди шу́э аус"),
                Example("Bequeme Schuhe zum Wandern.", "Удобная обувь для пеших прогулок.", "бэкве́мэ шу́э цум ва́ндэрн")
            )),
            Word("de-15-5", "Jacke", "куртка / пиджак (die Jacke)", "я́ккэ", 15, listOf(
                Example("Zieh eine warme Jacke an.", "Надень теплую куртку.", "ци а́йнэ ва́рмэ я́ккэ ан"),
                Example("Die Jacke hängt an der Garderobe.", "Куртка висит на вешалке.", "ди я́ккэ хэнгт ан дэр гардэро́бэ")
            )),
            Word("de-15-6", "Mantel", "пальто (der Mantel)", "ма́нтель", 15, listOf(
                Example("Ein dicker Mantel für den Winter.", "Толстое пальто для зимы.", "айн ди́кэр ма́нтель фюр дэн ви́нтэр"),
                Example("Der Mantel hält warm.", "Пальто держит тепло.", "дэр ма́нтель хэльт варм")
            )),
            Word("de-15-7", "Mütze", "шапка (die Mütze)", "мю́тцэ", 15, listOf(
                Example("Vergiss im Winter deine Mütze nicht.", "Не забудь зимой свою шапку.", "фэрги́с им ви́нтэр да́йнэ мю́тцэ нихт"),
                Example("Eine gestrickte Mütze.", "Вязаная шапка.", "а́йнэ гэштри́ктэ мю́тцэ")
            )),
            Word("de-15-8", "Größe", "размер (die Größe)", "грё́ссэ", 15, listOf(
                Example("Welche Größe tragen Sie?", "Какой размер вы носите?", "вэ́льхэ грё́ссэ тра́ген зи"),
                Example("Haben Sie Größe M?", "У вас есть размер M?", "ха́бен зи грё́ссэ эм")
            )),
            Word("de-15-9", "tragen", "носить (одежду)", "тра́ген", 15, listOf(
                Example("Sie trägt elegante Kleidung.", "Она носит элегантную одежду.", "зи трэкт элэга́нтэ кля́йдунг"),
                Example("Er trägt eine Brille.", "Он носит очки.", "эр трэкт а́йнэ бри́ллэ")
            )),
            Word("de-15-10", "anprobieren", "примерять", "а́нпробирен", 15, listOf(
                Example("Darf ich diese Jacke anprobieren?", "Могу я примерить эту куртку?", "дарф их ди́зэ я́ккэ а́нпробирен"),
                Example("Die Umkleidekabine ist dort drüben.", "Примерочная вон там.", "ди у́мкляйдэкабинэ")
            )),
            Word("de-16-1", "Gesundheit", "здоровье (die Gesundheit)", "гэзу́нтхайт", 16, listOf(
                Example("Gesundheit ist das höchste Gut.", "Здоровье — наивысшее благо.", "гэзу́нтхайт ист дас хё́хьстэ гут"),
                Example("Bleiben Sie gesund!", "Будьте здоровы!", "бля́йбен зи гэзу́нт")
            )),
            Word("de-16-2", "Arzt", "врач / доктор (der Arzt)", "арцт", 16, listOf(
                Example("Sie sollten zum Arzt gehen.", "Вам следует сходить к врачу.", "зи зо́льтен цум арцт ге́ен"),
                Example("Der Arzt verschreibt Medikamente.", "Врач выписывает лекарства.", "дэр арцт фэршра́йпт мэдикаме́нтэ")
            )),
            Word("de-16-3", "Krankenhaus", "больница (das Krankenhaus)", "кра́нкэнхаус", 16, listOf(
                Example("Das Krankenhaus liegt um die Ecke.", "Больница находится за углом.", "дас кра́нкэнхаус ликт ум ди э́ккэ"),
                Example("Er liegt im Krankenhaus.", "Он лежит в больнице.", "эр ликт им кра́нкэнхаус")
            )),
            Word("de-16-4", "Medikament", "лекарство (das Medikament)", "мэдикаме́нт", 16, listOf(
                Example("Nehmen Sie dieses Medikament nach dem Essen.", "Принимайте это лекарство после еды.", "не́мен зи ди́зэс мэдикаме́нт"),
                Example("Wirksame Medikamente.", "Эффективные лекарства.", "ви́ркзамэ мэдикаме́нтэ")
            )),
            Word("de-16-5", "Schmerz", "боль (der Schmerz)", "шмэрц", 16, listOf(
                Example("Wo genau haben Sie Schmerzen?", "Где именно у вас боли?", "во гэна́у ха́бен зи шмэ́рцен"),
                Example("Ich habe starke Rückenschmerzen.", "У меня сильные боли в спине.", "их ха́бэ шта́ркэ рю́кэншмэрцен")
            )),
            Word("de-16-6", "Kopfschmerzen", "головная боль (die Kopfschmerzen)", "ко́пфшмэрцен", 16, listOf(
                Example("Ich habe seit gestern Kopfschmerzen.", "У меня со вчерашнего дня болит голова.", "их ха́бэ зайт гэ́стэрн ко́пфшмэрцен"),
                Example("Haben Sie Tabletten gegen Kopfschmerzen?", "У вас есть таблетки от головной боли?", "ха́бен зи таблэ́ттэн")
            )),
            Word("de-16-7", "Erkältung", "простуда (die Erkältung)", "эркэ́льтунг", 16, listOf(
                Example("Ich habe eine schwere Erkältung.", "У меня сильная простуда.", "их ха́бэ а́йнэ шве́рэ эркэ́льтунг"),
                Example("Trinken Sie Kräutertee bei Erkältung.", "Пейте травяной чай при простуде.", "три́нкен зи кройтэртэ")
            )),
            Word("de-16-8", "Fieber", "температура / жар (das Fieber)", "фи́бэр", 16, listOf(
                Example("Das Kind hat hohes Fieber.", "У ребенка высокая температура.", "дас кинт хат хо́эс фи́бэр"),
                Example("Das Fieber ist gesunken.", "Температура спала.", "дас фи́бэр ист гэзу́нкен")
            )),
            Word("de-16-9", "Apotheke", "аптека (die Apotheke)", "апотэ́кэ", 16, listOf(
                Example("Wo ist die Notdienstapotheke?", "Где дежурная аптека?", "во ист ди но́тдинстапотэкэ"),
                Example("Kaufen Sie Salbe in der Apotheke.", "Купите мазь в аптеке.", "ка́уфен зи за́льбэ")
            )),
            Word("de-16-10", "Ruhe", "покой / отдых (die Ruhe)", "ру́э", 16, listOf(
                Example("Sie brauchen jetzt viel Ruhe.", "Вам сейчас нужен покой.", "зи бра́ухен йетцт филь ру́э"),
                Example("Gute Besserung und ruhige Erholung!", "Скорейшего выздоровления и спокойного отдыха!", "гу́тэ бэ́ссэрунг")
            )),
            Word("de-17-1", "glücklich", "счастливый", "глю́клих", 17, listOf(
                Example("Ich bin heute überglücklich.", "Я сегодня безгранично счастлив.", "их бин хо́йтэ ю́бэрглюклих"),
                Example("Ein glückliches Leben.", "Счастливая жизнь.", "айн глю́клихэс ле́бен")
            )),
            Word("de-17-2", "traurig", "грустный / печальный", "тра́урих", 17, listOf(
                Example("Warum bist du so traurig?", "Почему ты такой грустный?", "вару́м бист ду зо тра́урих"),
                Example("Eine traurige Nachricht.", "Печальная новость.", "а́йнэ тра́уригэ на́хрихьт")
            )),
            Word("de-17-3", "müde", "уставший", "мю́дэ", 17, listOf(
                Example("Ich bin nach der Arbeit sehr müde.", "Я очень устал после работы.", "их бин нах дэр а́рбайт зэр мю́дэ"),
                Example("Schlaf gut, wenn du müde bist.", "Спи крепко, если устал.", "шлаф гут вэн ду мю́дэ бист")
            )),
            Word("de-17-4", "böse", "сердитый / злой", "бё́зэ", 17, listOf(
                Example("Sei bitte nicht böse auf mich.", "Не сердись на меня, пожалуйста.", "зай би́ттэ нихт бё́зэ ауф михь"),
                Example("Er war sehr böse darüber.", "Он был очень зол из-за этого.", "эр вар зэр бё́зэ дарю́бэр")
            )),
            Word("de-17-5", "froh", "рад / доволен", "фро", 17, listOf(
                Example("Ich bin froh, dass du hier bist.", "Я рад, что ты здесь.", "их бин фро дас ду хир бист"),
                Example("Frohe Feiertage!", "Счастливых праздников!", "фро́э фа́йэртагэ")
            )),
            Word("de-17-6", "Angst", "страх (die Angst)", "ангст", 17, listOf(
                Example("Keine Angst, alles wird gut.", "Не бойся, все будет хорошо.", "ка́йнэ ангст а́ллэс вирт гут"),
                Example("Ich habe Angst vor Hunden.", "Я боюсь собак.", "их ха́бэ ангст фор ху́ндэн")
            )),
            Word("de-17-7", "überrascht", "удивленный", "юбэрра́шт", 17, listOf(
                Example("Ich war positiv überrascht.", "Я был приятно удивлен.", "их вар позити́ф юбэрра́шт"),
                Example("Sie sah überrascht aus.", "Она выглядела удивленной.", "зи за юбэрра́шт аус")
            )),
            Word("de-17-8", "ruhig", "спокойный / тихо", "ру́их", 17, listOf(
                Example("Bleiben Sie ruhig und gelassen.", "Оставайтесь спокойным и невозмутимым.", "бля́йбен зи ру́их унт гэла́ссэн"),
                Example("Ein ruhiger Abend zu Hause.", "Спокойный вечер дома.", "айн ру́ихэр а́бэнд")
            )),
            Word("de-17-9", "Liebe", "любовь (die Liebe)", "ли́бэ", 17, listOf(
                Example("Liebe verleiht Flügel.", "Любовь окрыляет.", "ли́бэ фэрля́йт флю́гель"),
                Example("Ich liebe meine Familie über alles.", "Я люблю свою семью больше всего на свете.", "их ли́бэ ма́йнэ фами́лиэ")
            )),
            Word("de-17-10", "Hoffnung", "надежда (die Hoffnung)", "хо́фнунг", 17, listOf(
                Example("Die Hoffnung stirbt zuletzt.", "Надежда умирает последней.", "ди хо́фнунг штирпт цуле́цт"),
                Example("Wir haben große Hoffnung.", "У нас большие надежды.", "вир ха́бен гро́сэ хо́фнунг")
            )),
            Word("de-18-1", "Wetter", "погода (das Wetter)", "вэ́ттэр", 18, listOf(
                Example("Wie ist das Wetter heute?", "Какая сегодня погода?", "ви ист дас вэ́ттэр хо́йтэ"),
                Example("Das Wetter ist herrlich.", "Погода прекрасная.", "дас вэ́ттэр ист хэ́ррлих")
            )),
            Word("de-18-2", "Sonne", "солнце (die Sonne)", "зо́ннэ", 18, listOf(
                Example("Die Sonne scheint den ganzen Tag.", "Солнце светит целый день.", "ди зо́ннэ шайнт дэн га́нцен так"),
                Example("Sonne tut der Seele gut.", "Солнце радует душу.", "зо́ннэ тут дэр зе́лэ гут")
            )),
            Word("de-18-3", "Regen", "дождь (der Regen)", "ре́ген", 18, listOf(
                Example("Nimm einen Schirm mit, es gibt Regen.", "Возьми зонт, будет дождь.", "ним а́йнен ширм мит эс гипт ре́ген"),
                Example("Warmer Sommerregen.", "Теплый летний дождь.", "ва́рмэр зо́ммэрреген")
            )),
            Word("de-18-4", "Schnee", "снег (der Schnee)", "шнэ", 18, listOf(
                Example("Im Winter fällt weißer Schnee.", "Зимой падает белый снег.", "им ви́нтэр фэльт ва́йсэр шнэ"),
                Example("Kinder spielen im Schnee.", "Дети играют в снегу.", "ки́ндэр шпи́лен им шнэ")
            )),
            Word("de-18-5", "Wind", "ветер (der Wind)", "винт", 18, listOf(
                Example("Ein kalter Wind weht aus dem Norden.", "Холодный ветер дует с севера.", "айн ка́льтэр винт вейт аус дэм но́рдэн"),
                Example("Der Wind hat nachgelassen.", "Ветер утих.", "дэр винт хат на́хгэлассэн")
            )),
            Word("de-18-6", "warm", "теплый / тепло", "варм", 18, listOf(
                Example("Heute ist es angenehm warm.", "Сегодня приятно тепло.", "хо́йтэ ист эс а́нгэнэм варм"),
                Example("Zieh dich warm an.", "Оденься теплее.", "ци дихь варм ан")
            )),
            Word("de-18-7", "Himmel", "небо (der Himmel)", "хи́ммель", 18, listOf(
                Example("Der Himmel ist wolkenlos blau.", "Небо безоблачно синее.", "дэр хи́ммель ист во́лькэнлоз бла́у"),
                Example("Sterne am Himmel.", "Звезды на небе.", "штэ́рнэ ам хи́ммель")
            )),
            Word("de-18-8", "Baum", "дерево (der Baum)", "баум", 18, listOf(
                Example("Ein alter Apfelbaum im Garten.", "Старая яблоня в саду.", "айн а́льтэр а́пфельбаум"),
                Example("Vögel singen auf dem Baum.", "Птицы поют на дереве.", "фё́гель зи́нген ауф дэм баум")
            )),
            Word("de-18-9", "Blume", "цветок (die Blume)", "блу́мэ", 18, listOf(
                Example("Ein bunter Strauß frischer Blumen.", "Пестрый букет свежих цветов.", "айн бу́нтэр штраус фри́шэр блу́мен"),
                Example("Blumen im Frühling.", "Цветы весной.", "блу́мен им фрю́линг")
            )),
            Word("de-18-10", "Meer", "море (das Meer)", "мэр", 18, listOf(
                Example("Wir fahren im Sommer ans Meer.", "Летом мы поедем на море.", "вир фа́рен им зо́ммэр анс мэр"),
                Example("Das Meer ist ruhig und blau.", "Море спокойное и синее.", "дас мэр ист ру́их унт бла́у")
            )),
            Word("de-19-1", "Handy", "мобильный телефон (das Handy)", "хэ́нди", 19, listOf(
                Example("Wo habe ich mein Handy hingelegt?", "Куда я положил свой мобильный?", "во ха́бэ их майн хэ́нди"),
                Example("Geh bitte an dein Handy.", "Ответь, пожалуйста, на телефон.", "гей би́ттэ ан дайн хэ́нди")
            )),
            Word("de-19-2", "Computer", "компьютер (der Computer)", "компью́тэр", 19, listOf(
                Example("Ich arbeite täglich am Computer.", "Я ежедневно работаю за компьютером.", "их а́рбайтэ тэ́клихь ам компью́тэр"),
                Example("Ein schneller Computer.", "Быстрый компьютер.", "айн шнэ́ллэр компью́тэр")
            )),
            Word("de-19-3", "Internet", "интернет (das Internet)", "и́нтэрнэт", 19, listOf(
                Example("Gibt es hier freies Internet?", "Здесь есть бесплатный интернет?", "гипт эс хир фра́йэс и́нтэрнэт"),
                Example("Ich habe es im Internet gelesen.", "Я прочитал это в интернете.", "их ха́бэ эс им и́нтэрнэт гэле́зен")
            )),
            Word("de-19-4", "Nachricht", "сообщение / новость (die Nachricht)", "на́хрихьт", 19, listOf(
                Example("Schicken Sie mir eine kurze Nachricht.", "Отправьте мне короткое сообщение.", "ши́ккен зи мир а́йнэ ку́рцэ на́хрихьт"),
                Example("Die Nachrichten im Radio.", "Новости по радио.", "ди на́хрихтэн им ра́дио")
            )),
            Word("de-19-5", "Bildschirm", "экран / монитор (der Bildschirm)", "би́льтширм", 19, listOf(
                Example("Der Bildschirm ist sehr scharf.", "Экран очень четкий.", "дэр би́льтширм ист зэр шарф"),
                Example("Schauen Sie auf den Bildschirm.", "Посмотрите на экран.", "ша́уэн зи ауф дэн би́льтширм")
            )),
            Word("de-19-6", "Akku", "аккумулятор / батарея (der Akku)", "а́кку", 19, listOf(
                Example("Mein Handy-Akku ist fast leer.", "Батарея моего телефона почти разряжена.", "майн хэ́нди-акку ист фаст лер"),
                Example("Den Akku aufladen.", "Зарядить аккумулятор.", "дэн а́кку а́уфладен")
            )),
            Word("de-19-7", "anrufen", "звонить по телефону", "а́нруфен", 19, listOf(
                Example("Ich rufe dich heute Abend an.", "Я позвоню тебе сегодня вечером.", "их ру́фэ дихь хо́йтэ а́бэнд ан"),
                Example("Ruf die Auskunft an.", "Позвони в справочную.", "руф ди а́ускунфт ан")
            )),
            Word("de-19-8", "senden", "отправлять / посылать", "зэ́ндэн", 19, listOf(
                Example("Ich sende Ihnen die Datei per E-Mail.", "Я отправлю вам файл по электронной почте.", "их зэ́ндэ и́нэн ди дата́й"),
                Example("Ein Paket senden.", "Отправить посылку.", "айн пакэ́т зэ́ндэн")
            )),
            Word("de-19-9", "online", "онлайн / в сети", "о́нлайн", 19, listOf(
                Example("Buchen Sie die Tickets online.", "Бронируйте билеты онлайн.", "бу́хен зи ди ти́кэтс о́нлайн"),
                Example("Sind Sie gerade online?", "Вы сейчас в сети?", "зинт зи гэра́дэ о́нлайн")
            )),
            Word("de-19-10", "Passwort", "пароль (das Passwort)", "па́сворт", 19, listOf(
                Example("Geben Sie bitte Ihr Passwort ein.", "Введите, пожалуйста, ваш пароль.", "ге́бен зи би́ттэ ир па́сворт айн"),
                Example("Ein sicheres Passwort wählen.", "Выбрать надежный пароль.", "айн зи́хэрэс па́сворт")
            )),
            Word("de-20-1", "Schule", "школа (die Schule)", "шу́лэ", 20, listOf(
                Example("Die Kinder gehen um acht zur Schule.", "Дети идут в восемь в школу.", "ди ки́ндэр ге́ен ум ахт цур шу́лэ"),
                Example("Eine gute Schule.", "Хорошая школа.", "а́йнэ гу́тэ шу́лэ")
            )),
            Word("de-20-2", "Universität", "университет (die Universität)", "унивэрзитэ́т", 20, listOf(
                Example("Er studiert Informatik an der Universität.", "Он изучает информатику в университете.", "эр штуди́рт информа́тик"),
                Example("Die älteste Universität.", "Старейший университет.", "ди э́льтэстэ унивэрзитэ́т")
            )),
            Word("de-20-3", "Lehrer", "учитель / преподаватель (der Lehrer)", "ле́рэр", 20, listOf(
                Example("Unser Deutschlehrer erklärt sehr verständlich.", "Наш учитель немецкого объясняет очень понятно.", "у́нзэр до́йчлерэр эрклё́рт"),
                Example("Fragen Sie den Lehrer.", "Спросите учителя.", "фра́ген зи дэн ле́рэр")
            )),
            Word("de-20-4", "Student", "студент (der Student)", "штудэ́нт", 20, listOf(
                Example("Fleißige Studenten bestehen die Prüfung.", "Прилежные студенты сдают экзамен.", "фля́йсигэ штудэ́нтен бэштэ́ен"),
                Example("Ich bin Student im dritten Semester.", "Я студент третьего семестра.", "их бин штудэ́нт")
            )),
            Word("de-20-5", "Unterricht", "урок / занятия (der Unterricht)", "у́нтэррихьт", 20, listOf(
                Example("Der Unterricht beginnt pünktlich um neun.", "Урок начинается пунктуально в девять.", "дэр у́нтэррихьт бэги́нт пю́нктлих"),
                Example("Wir haben heute keinen Unterricht.", "У нас сегодня нет занятий.", "вир ха́бен хо́йтэ ка́йнен")
            )),
            Word("de-20-6", "Prüfung", "экзамен (die Prüfung)", "прю́фунг", 20, listOf(
                Example("Viel Erfolg bei der Prüfung!", "Больших успехов на экзамене!", "филь эрфо́льк бай дэр прю́фунг"),
                Example("Ich habe die Prüfung bestanden.", "Я сдал экзамен.", "их ха́бэ ди прю́фунг бэшта́ндэн")
            )),
            Word("de-20-7", "Sprache", "язык / речь (die Sprache)", "шпра́хэ", 20, listOf(
                Example("Deutsch ist eine ausdrucksvolle Sprache.", "Немецкий — выразительный язык.", "дойч ист а́йнэ а́усдруксфоллэ шпра́хэ"),
                Example("Fremdsprachen öffnen Türen.", "Иностранные языки открывают двери.", "фре́мтшпрахен")
            )),
            Word("de-20-8", "lernen", "учить / обучаться", "ле́рнен", 20, listOf(
                Example("Ich lerne jeden Tag zehn neue Wörter.", "Я каждый день учу десять новых слов.", "их ле́рнэ е́дэн так цэн но́йэ вё́ртэр"),
                Example("Man lernt nie aus.", "Век живи — век учись.", "ман лёрнт ни аус")
            )),
            Word("de-20-9", "Frage", "вопрос (die Frage)", "фра́гэ", 20, listOf(
                Example("Darf ich Ihnen eine kurze Frage stellen?", "Могу я задать вам короткий вопрос?", "дарф их и́нэн а́йнэ ку́рцэ фра́гэ штэ́ллен"),
                Example("Eine interessante Frage.", "Интересный вопрос.", "а́йнэ интэрэсса́нтэ фра́гэ")
            )),
            Word("de-20-10", "Antwort", "ответ (die Antwort)", "а́нтворт", 20, listOf(
                Example("Geben Sie mir bitte eine ehrliche Antwort.", "Дайте мне, пожалуйста, честный ответ.", "ге́бен зи мир би́ттэ а́йнэ э́рлихэ а́нтворт"),
                Example("Ich kenne die Antwort nicht.", "Я не знаю ответа.", "их ке́ннэ ди а́нтворт нихт")
            )),
            Word("de-21-1", "Woche", "неделя (die Woche)", "во́хэ", 21, listOf(
                Example("Bis nächste Woche, mach's gut!", "До следующей недели, счастливо!", "бис нэ́хстэ во́хэ махс гут"),
                Example("Ich arbeite fünf Tage die Woche.", "Я работаю пять дней в неделю.", "их а́рбайтэ фюнф та́гэ")
            )),
            Word("de-21-2", "Monat", "месяц (der Monat)", "мо́нат", 21, listOf(
                Example("Wir ziehen in einem Monat um.", "Мы переезжаем через месяц.", "вир ци́ен ин а́йнэм мо́нат ум"),
                Example("Der Juli ist ein schöner Sommermonat.", "Июль — прекрасный летний месяц.", "дэр ю́ли ист айн зо́ммэрмонат")
            )),
            Word("de-21-3", "Jahr", "год (das Jahr)", "яр", 21, listOf(
                Example("Ein frohes und gesundes neues Jahr!", "Счастливого и здорового нового года!", "айн фро́эс унт гэзу́ндэс но́йэс яр"),
                Example("Ich habe ein Jahr in Wien gelebt.", "Я прожил год в Вене.", "их ха́бэ айн яр ин вин гэле́пт")
            )),
            Word("de-21-4", "früh", "рано / ранний", "фрю", 21, listOf(
                Example("Ich stehe sonntags früh auf.", "По воскресеньям я встаю рано.", "их штэ́э зо́ннтакс фрю ауф"),
                Example("Ein früher Morgenspaziergang.", "Ранняя утренняя прогулка.", "айн фрю́эр мо́ргэншпацирганг")
            )),
            Word("de-21-5", "spät", "поздно / поздний", "шпэт", 21, listOf(
                Example("Entschuldigen Sie bitte die Verspätung.", "Извините, пожалуйста, за опоздание.", "энтшу́льдиген зи ди фэршпэ́тунг"),
                Example("Es ist schon sehr spät.", "Уже очень поздно.", "эс ист шон зэр шпэт")
            )),
            Word("de-21-6", "bald", "скоро / вскоре", "бальт", 21, listOf(
                Example("Kommen Sie bald wieder!", "Приходите скорее снова!", "ко́ммен зи бальт ви́дэр"),
                Example("Gute Besserung, bis bald!", "Выздоравливай, до скорого!", "гу́тэ бэ́ссэрунг бис бальт")
            )),
            Word("de-21-7", "immer", "всегда", "и́ммэр", 21, listOf(
                Example("Er ist immer pünktlich und hilfsbereit.", "Он всегда пунктуален и готов помочь.", "эр ист и́ммэр пю́нктлих"),
                Example("Für immer im Gedächtnis.", "Навсегда в памяти.", "фюр и́ммэр")
            )),
            Word("de-21-8", "nie", "никогда", "ни", 21, listOf(
                Example("Gib deine Träume niemals auf.", "Никогда не отказывайся от своих мечтаний.", "гип да́йнэ троймэ ни́мальс ауф"),
                Example("Ich war noch nie in Berlin.", "Я еще никогда не был в Берлине.", "их вар нох ни ин бэрли́н")
            )),
            Word("de-21-9", "manchmal", "иногда", "ма́нхьмаль", 21, listOf(
                Example("Manchmal essen wir im Restaurant.", "Иногда мы едим в ресторане.", "ма́нхьмаль э́ссен вир им рэстора́н"),
                Example("Manchmal regnet es im Sommer.", "Иногда летом идет дождь.", "ма́нхьмаль ре́гнэт эс")
            )),
            Word("de-21-10", "oft", "часто", "офт", 21, listOf(
                Example("Wie oft treibst du Sport?", "Как часто ты занимаешься спортом?", "ви офт трайпст ду спорт"),
                Example("Ich lese oft vor dem Schlafen.", "Я часто читаю перед сном.", "их ле́зэ офт фор дэм шла́фен")
            )),
            Word("de-22-1", "groß", "большой / высокий", "грос", 22, listOf(
                Example("Berlin ist eine sehr große Stadt.", "Берлин — очень большой город.", "бэрли́н ист а́йнэ зэр гро́сэ штат"),
                Example("Er ist ein großer Mann.", "Он высокий мужчина.", "эр ист айн гро́сэр ман")
            )),
            Word("de-22-2", "klein", "маленький", "кляйн", 22, listOf(
                Example("Ein kleines Geschenk von Herzen.", "Маленький подарок от чистого сердца.", "айн кля́йнэс гэшэ́нк"),
                Example("Das Zimmer ist etwas klein.", "Комната немного маловата.", "дас ци́ммэр ист э́твас кляйн")
            )),
            Word("de-22-3", "neu", "новый", "ной", 22, listOf(
                Example("Ich habe ein neues Fahrrad gekauft.", "Я купил новый велосипед.", "их ха́бэ айн но́йэс фа́ррат гэка́уфт"),
                Example("Was gibt es Neues?", "Что новенького?", "вас гипт эс но́йэс")
            )),
            Word("de-22-4", "alt", "старый / давний", "альт", 22, listOf(
                Example("Eine alte Stadtmauer.", "Старая городская стена.", "а́йнэ а́льтэ шта́тмауэр"),
                Example("Wie alt bist du?", "Сколько тебе лет?", "ви альт бист ду")
            )),
            Word("de-22-5", "gut", "хороший / добрый", "гут", 22, listOf(
                Example("Schönes Wochenende und gute Erholung!", "Прекрасных выходных и хорошего отдыха!", "шё́нэс во́хэнэндэ"),
                Example("Das ist eine sehr gute Idee.", "Это очень хорошая идея.", "дас ист а́йнэ зэр гу́тэ идээ́")
            )),
            Word("de-22-6", "schlecht", "плохой", "шлехьт", 22, listOf(
                Example("Das Wetter ist heute leider schlecht.", "Погода сегодня, к сожалению, плохая.", "дас вэ́ттэр ист хо́йтэ ля́йдэр шлехьт"),
                Example("Gar nicht schlecht!", "Совсем неплохо!", "гар нихт шлехьт")
            )),
            Word("de-22-7", "einfach", "простой / легко", "а́йнфах", 22, listOf(
                Example("Diese Übung ist ganz einfach.", "Это упражнение совсем простое.", "ди́зэ ю́бунг ист ганц а́йнфах"),
                Example("Ganz einfach zu bedienen.", "Очень просто в управлении.", "ганц а́йнфах")
            )),
            Word("de-22-8", "schwierig", "сложный / трудный", "шви́рих", 22, listOf(
                Example("Die deutsche Grammatik ist manchmal schwierig.", "Немецкая грамматика иногда трудна.", "ди до́йчэ грамма́тик ист шви́рих"),
                Example("Eine schwierige Entscheidung.", "Трудное решение.", "а́йнэ шви́ригэ")
            )),
            Word("de-22-9", "schnell", "быстрый / быстро", "шнель", 22, listOf(
                Example("Der Zug fährt sehr schnell.", "Поезд едет очень быстро.", "дэр цук фэрт зэр шнель"),
                Example("Kommen Sie bitte schnell!", "Приходите, пожалуйста, скорее!", "ко́ммен зи би́ттэ шнель")
            )),
            Word("de-22-10", "langsam", "медленный / медленно", "ла́нгзам", 22, listOf(
                Example("Sprechen Sie bitte etwas langsamer.", "Говорите, пожалуйста, немного медленнее.", "шпрэ́хен зи би́ттэ э́твас ла́нгзамэр"),
                Example("Langsam aber sicher.", "Медленно, но верно.", "ла́нгзам а́бэр зи́хэр")
            )),
            Word("de-23-1", "Geld", "деньги (das Geld)", "гельт", 23, listOf(
                Example("Sparen Sie Ihr Geld vernünftig.", "Экономьте свои деньги разумно.", "шпа́рен зи ир гельт фэрню́нфтихь"),
                Example("Zeit ist Geld.", "Время — деньги.", "цайт ист гельт")
            )),
            Word("de-23-2", "Bank", "банк / скамья (die Bank)", "банк", 23, listOf(
                Example("Die Bank schließt um sechzehn Uhr.", "Банк закрывается в шестнадцать часов.", "ди банк шли́ст ум зэ́хьцэн ур"),
                Example("Wo ist die nächste Bank?", "Где ближайший банк?", "во ист ди нэ́хстэ банк")
            )),
            Word("de-23-3", "Karte", "карта (die Karte)", "ка́ртэ", 23, listOf(
                Example("Kann ich mit Karte zahlen?", "Могу я оплатить картой?", "кан их мит ка́ртэ ца́лен"),
                Example("Stecken Sie die Karte ein.", "Вставьте карту.", "штэ́ккен зи ди ка́ртэ айн")
            )),
            Word("de-23-4", "Bargeld", "наличные (das Bargeld)", "ба́ргельт", 23, listOf(
                Example("Akzeptieren Sie auch Bargeld?", "Вы принимаете также наличные?", "акцэпти́рен зи аух ба́ргельт"),
                Example("Ich habe leider kein Bargeld.", "У меня, к сожалению, нет наличных.", "их ха́бэ ля́йдэр кайн ба́ргельт")
            )),
            Word("de-23-5", "Preis", "цена (der Preis)", "прайс", 23, listOf(
                Example("Der Preis ist sehr fair.", "Цена очень справедливая.", "дэр прайс ист зэр фэр"),
                Example("Fragen Sie nach dem Preis.", "Спросите о цене.", "фра́ген зи нах дэм прайс")
            )),
            Word("de-23-6", "billig", "дешевый", "би́ллихь", 23, listOf(
                Example("Das Ticket ist überraschend billig.", "Билет удивительно дешевый.", "дас ти́кэт ист юбэрра́шэнт би́ллихь"),
                Example("Ein billiges Hotel.", "Недорогой отель.", "айн би́ллигэс хотэ́ль")
            )),
            Word("de-23-7", "teuer", "дорогой (по цене)", "то́йэр", 23, listOf(
                Example("Dieses Restaurant ist zu teuer.", "Этот ресторан слишком дорогой.", "ди́зэс рэстора́н ист цу то́йэр"),
                Example("Eine teure Uhr.", "Дорогие часы.", "а́йнэ то́йрэ ур")
            )),
            Word("de-23-8", "zahlen", "платить / оплачивать", "ца́лен", 23, listOf(
                Example("Ich möchte bitte zahlen.", "Я бы хотел расплатиться, пожалуйста.", "их мё́хьтэ би́ттэ ца́лен"),
                Example("Wir zahlen bar.", "Мы платим наличными.", "вир ца́лен бар")
            )),
            Word("de-23-9", "kosten", "стоить", "ко́стэн", 23, listOf(
                Example("Wie viel kostet das?", "Сколько это стоит?", "ви филь ко́стэт дас"),
                Example("Das kostet fünfzehn Euro.", "Это стоит пятнадцать евро.", "дас ко́стэт фю́нфцэн о́йро")
            )),
            Word("de-23-10", "sparen", "копить / экономить", "шпа́рен", 23, listOf(
                Example("Ich spare Geld für den Urlaub.", "Я коплю деньги на отпуск.", "их шпа́рэ гельт фюр дэн у́рлауп"),
                Example("Energie sparen.", "Экономить энергию.", "энерги́ шпа́рен")
            )),
            Word("de-24-1", "sprechen", "говорить / разговаривать", "шпрэ́хен", 24, listOf(
                Example("Sprechen Sie Deutsch oder Englisch?", "Вы говорите по-немецки или по-английски?", "шпрэ́хен зи дойч о́дэр э́нглиш"),
                Example("Sprechen Sie bitte laut.", "Говорите громче, пожалуйста.", "шпрэ́хен зи би́ттэ лаут")
            )),
            Word("de-24-2", "sagen", "сказать / произносить", "за́ген", 24, listOf(
                Example("Was haben Sie gerade gesagt?", "Что вы только что сказали?", "вас ха́бен зи гэра́дэ гэза́кт"),
                Example("Sagen Sie herzliche Grüße.", "Передавайте теплый привет.", "за́ген зи хэ́рцлихэ грё́сэ")
            )),
            Word("de-24-3", "erzählen", "рассказывать", "эрцэ́лен", 24, listOf(
                Example("Erzählen Sie mir die ganze Geschichte.", "Расскажите мне всю историю.", "эрцэ́лен зи мир ди га́нцэ гэши́хьтэ"),
                Example("Eine Anekdote erzählen.", "Рассказать анекдот.", "а́йнэ анэкдо́тэ")
            )),
            Word("de-24-4", "fragen", "спрашивать", "фра́ген", 24, listOf(
                Example("Darf ich Sie etwas fragen?", "Могу я вас кое-что спросить?", "дарф их зи э́твас фра́ген"),
                Example("Fragen kostet nichts.", "За спрос денег не берут.", "фра́ген ко́стэт нихтс")
            )),
            Word("de-24-5", "erklären", "объяснять", "эркле́рен", 24, listOf(
                Example("Können Sie diese Regel erklären?", "Можете объяснить это правило?", "кё́ннен зи ди́зэ ре́гель эркле́рен"),
                Example("Ich erkläre es dir gerne.", "Я с удовольствием объясню тебе это.", "их эркле́рэ эс дир гэрн")
            )),
            Word("de-24-6", "verstehen", "понимать", "фэрште́ен", 24, listOf(
                Example("Ich verstehe Sie sehr gut.", "Я вас очень хорошо понимаю.", "их фэрште́э зи зэр гут"),
                Example("Verstehen Sie mich?", "Вы понимаете меня?", "фэрште́ен зи михь")
            )),
            Word("de-24-7", "wiederholen", "повторять", "ви́дэрхолен", 24, listOf(
                Example("Könnten Sie das bitte wiederholen?", "Не могли бы вы повторить это, пожалуйста?", "кё́нтэн зи дас би́ттэ ви́дэрхолен"),
                Example("Wiederholen Sie nach mir.", "Повторяйте за мной.", "ви́дэрхолен зи нах мир")
            )),
            Word("de-24-8", "hören", "слышать / слушать", "хё́рен", 24, listOf(
                Example("Hören Sie die schöne Musik?", "Слышите красивую музыку?", "хё́рен зи ди шё́нэ музи́к"),
                Example("Ich höre dir aufmerksam zu.", "Я внимательно тебя слушаю.", "их хё́рэ дир цу")
            )),
            Word("de-24-9", "unterhalten", "беседовать / общаться", "у́нтэрхальтен", 24, listOf(
                Example("Wir haben uns lange unterhalten.", "Мы долго беседовали.", "вир ха́бен унс ла́нгэ у́нтэрхальтэн"),
                Example("Sich gut unterhalten.", "Приятно пообщаться.", "зих гут у́нтэрхальтен")
            )),
            Word("de-24-10", "bedeuten", "означать / значить", "бэдо́йтэн", 24, listOf(
                Example("Was bedeutet dieses Wort?", "Что означает это слово?", "вас бэдо́йтэт ди́зэс ворт"),
                Example("Das bedeutet mir sehr viel.", "Это значит для меня очень много.", "дас бэдо́йтэт мир зэр филь")
            )),
            Word("de-25-1", "gehen", "идти / ходить", "ге́ен", 25, listOf(
                Example("Lass uns nach Hause gehen.", "Пойдем домой.", "лас унс нах ха́узэ ге́ен"),
                Example("Wie geht es Ihnen?", "Как ваши дела?", "ви гейт эс и́нэн")
            )),
            Word("de-25-2", "kommen", "приходить / приезжать", "ко́ммен", 25, listOf(
                Example("Kommen Sie bitte herein.", "Проходите, пожалуйста.", "ко́ммен зи би́ттэ хэра́йн"),
                Example("Woher kommen Sie?", "Откуда вы родом?", "вохэ́р ко́ммен зи")
            )),
            Word("de-25-3", "laufen", "бежать / идти пешком", "ла́уфен", 25, listOf(
                Example("Ich laufe jeden Morgen im Park.", "Я каждое утро бегаю в парке.", "их ла́уфэ е́дэн мо́рген им парк"),
                Example("Wir laufen zu Fuß.", "Мы идем пешком.", "вир ла́уфен цу фус")
            )),
            Word("de-25-4", "spazieren", "гулять / прогуливаться", "шпаци́рен", 25, listOf(
                Example("Wir spazieren gern am Abend.", "Мы любим гулять по вечерам.", "вир шпаци́рен гэрн ам а́бэнд"),
                Example("Einen Spaziergang machen.", "Совершить прогулку.", "а́йнен шпаци́рганг")
            )),
            Word("de-25-5", "biegen", "поворачивать", "би́ген", 25, listOf(
                Example("Biegen Sie nach rechts ab.", "Поверните направо.", "би́ген зи нах рэхьтс ап"),
                Example("Biegen Sie an der Kreuzung ab.", "Поверните на перекрестке.", "би́ген зи ан дэр кро́йцунг")
            )),
            Word("de-25-6", "links", "слева / налево", "линкс", 25, listOf(
                Example("Auf der linken Seite sehen Sie die Kirche.", "С левой стороны вы увидите церковь.", "ауф дэр ли́нкэн за́йтэ"),
                Example("Biegen Sie links ab.", "Поверните налево.", "би́ген зи линкс ап")
            )),
            Word("de-25-7", "rechts", "справа / направо", "рэхьтс", 25, listOf(
                Example("Die Bank befindet sich rechts.", "Банк находится справа.", "ди банк бэфи́ндэт зих рэхьтс"),
                Example("Biegen Sie rechts ab.", "Поверните направо.", "би́ген зи рэхьтс ап")
            )),
            Word("de-25-8", "geradeaus", "прямо", "гэра́дэаус", 25, listOf(
                Example("Gehen Sie immer geradeaus weiter.", "Идите все время прямо.", "ге́ен зи и́ммэр гэра́дэаус ва́йтэр"),
                Example("Zweihundert Meter geradeaus.", "Двести метров прямо.", "цва́йхундэрт ме́тэр")
            )),
            Word("de-25-9", "nah", "близко / близкий", "на", 25, listOf(
                Example("Der Bahnhof ist ganz nah.", "Вокзал совсем близко.", "дэр ба́нхоф ист ганц на"),
                Example("In der Nähe wohnen.", "Жить поблизости.", "ин дэр нэ́э во́нен")
            )),
            Word("de-25-10", "weit", "далеко / далекий", "вайт", 25, listOf(
                Example("Ist der Flughafen weit von hier?", "Аэропорт далеко отсюда?", "ист дэр флу́кхафен вайт фон хир"),
                Example("Nicht weit weg.", "Недалеко.", "нихт вайт вэк")
            )),
            Word("de-26-1", "aufwachen", "просыпаться", "а́уфвахен", 26, listOf(
                Example("Ich wache um sieben Uhr auf.", "Я просыпаюсь в семь часов.", "их ва́хэ ум зи́бэн ур ауф"),
                Example("Vom Wecker aufwachen.", "Проснуться от будильника.", "фом вэ́ккэр а́уфвахен")
            )),
            Word("de-26-2", "aufstehen", "вставать с постели", "а́уфштэен", 26, listOf(
                Example("Er steht jeden Tag früh auf.", "Он каждый день встает рано.", "эр штэйт е́дэн так фрю ауф"),
                Example("Ich stehe gleich auf.", "Я сейчас встаю.", "их штэ́э гляйх ауф")
            )),
            Word("de-26-3", "waschen", "мыть / стирать", "ва́шен", 26, listOf(
                Example("Waschen Sie sich die Hände mit Seife.", "Помойте руки с мылом.", "ва́шен зи зих ди хэ́ндэ"),
                Example("Die Wäsche waschen.", "Стирать белье.", "ди вэ́шэ ва́шен")
            )),
            Word("de-26-4", "putzen", "чистить / убирать", "пу́тцен", 26, listOf(
                Example("Ich putze mir die Zähne.", "Я чищу зубы.", "их пу́тцэ мир ди цэ́нэ"),
                Example("Die Wohnung gründlich putzen.", "Тщательно убрать квартиру.", "ди во́нунг пу́тцен")
            )),
            Word("de-26-5", "kochen", "готовить (еду) / варить", "ко́хен", 26, listOf(
                Example("Er kocht hervorragende Spaghetti.", "Он варит великолепные спагетти.", "эр кохт хэрфо́ррагэндэ спаге́тти"),
                Example("Kochendes Wasser.", "Кипящая вода.", "ко́хэндэс ва́ссэр")
            )),
            Word("de-26-6", "trinken", "пить", "три́нкен", 26, listOf(
                Example("Ich trinke morgens schwarzen Kaffee.", "По утрам я пью черный кофе.", "их три́нкэ мо́ргэнс шва́рцэн ка́фэ"),
                Example("Viel Wasser trinken.", "Пить много воды.", "филь ва́ссэр три́нкен")
            )),
            Word("de-26-7", "essen", "есть / кушать", "э́ссен", 26, listOf(
                Example("Wir essen um achtzehn Uhr zu Abend.", "Мы ужинаем в восемнадцать часов.", "вир э́ссен ум а́хтцэн ур"),
                Example("Gesundes Essen.", "Здоровая еда.", "гэзу́ндэс э́ссен")
            )),
            Word("de-26-8", "schlafen", "спать", "шла́фен", 26, listOf(
                Example("Ich schlafe gewöhnlich acht Stunden.", "Я обычно сплю восемь часов.", "их шла́фэ гэвё́нлих ахт шту́нден"),
                Example("Schlaf gut!", "Приятного сна!", "шлаф гут")
            )),
            Word("de-26-9", "öffnen", "открывать", "э́ффнен", 26, listOf(
                Example("Öffnen Sie bitte die Tür.", "Откройте, пожалуйста, дверь.", "э́ффнен зи би́ттэ ди тюр"),
                Example("Ein Konto eröffnen.", "Открыть счет в банке.", "айн ко́нто эрэ́ффнен")
            )),
            Word("de-26-10", "schließen", "закрывать", "шли́сен", 26, listOf(
                Example("Schließen Sie das Fenster, es ist kalt.", "Закройте окно, холодно.", "шли́сен зи дас фэ́нстэр"),
                Example("Das Geschäft schließt um zwanzig Uhr.", "Магазин закрывается в двадцать часов.", "дас гэшэ́фт шли́ст")
            )),
            Word("de-27-1", "Farbe", "цвет (die Farbe)", "фа́рбэ", 27, listOf(
                Example("Welche ist deine Lieblingsfarbe?", "Какой твой любимый цвет?", "вэ́льхэ ист да́йнэ ли́блингсфарбэ"),
                Example("Bunte Farben bringen Freude.", "Яркие цвета приносят радость.", "бу́нтэ фа́рбэн")
            )),
            Word("de-27-2", "weiß", "белый", "вайс", 27, listOf(
                Example("Ein weißes Hemd wirkt elegant.", "Белая рубашка выглядит элегантно.", "айн ва́йсэс хэмт виркт элэга́нт"),
                Example("Weißer Schnee im Winter.", "Белый снег зимой.", "ва́йсэр шнэ им ви́нтэр")
            )),
            Word("de-27-3", "schwarz", "черный", "шварц", 27, listOf(
                Example("Er fährt ein schwarzes Auto.", "Он водит черную машину.", "эр фэрт айн шва́рцэс а́уто"),
                Example("Schwarzer Tee mit Zitrone.", "Черный чай с лимоном.", "шва́рцэр тэ мит цитро́нэ")
            )),
            Word("de-27-4", "rot", "красный", "рот", 27, listOf(
                Example("Rote Rosen im Garten.", "Красные розы в саду.", "ро́тэ ро́зен им га́ртэн"),
                Example("Bei Rot muss man anhalten.", "На красный нужно остановиться.", "бай рот мус ман а́нхальтэн")
            )),
            Word("de-27-5", "blau", "синий / голубой", "блау", 27, listOf(
                Example("Das weite blaue Meer.", "Широкое синее море.", "дас ва́йтэ бла́уэ мэр"),
                Example("Blauer Himmel.", "Синее небо.", "бла́уэр хи́ммель")
            )),
            Word("de-27-6", "grün", "зеленый", "грюн", 27, listOf(
                Example("Grüne Blätter an den Bäumen.", "Зеленые листья на деревьях.", "грю́нэ блэ́ттэр ан дэн бо́ймэн"),
                Example("Grüner Tee schmeckt erfrischend.", "Зеленый чай освежает.", "грюнэр тэ")
            )),
            Word("de-27-7", "gelb", "желтый", "гельп", 27, listOf(
                Example("Ein gelbes Taxi hält an.", "Желтое такси останавливается.", "айн ге́льбэс та́кси хэльт ан"),
                Example("Die gelbe Sonne wärmt.", "Желтое солнце греет.", "ди ге́льбэ зо́ннэ вэрмт")
            )),
            Word("de-27-8", "braun", "коричневый", "браун", 27, listOf(
                Example("Ein brauner Ledergürtel.", "Коричневый кожаный ремень.", "айн бра́унэр ле́дэргюртэль"),
                Example("Braune Augen.", "Карие глаза.", "бра́унэ а́уген")
            )),
            Word("de-27-9", "grau", "серый", "грау", 27, listOf(
                Example("Graue Wolken am Himmel.", "Серые тучи на небе.", "гра́уэ во́лькэн ам хи́ммель"),
                Example("Ein eleganter grauer Anzug.", "Элегантный серый костюм.", "айн элэга́нтэр гра́уэр а́нцук")
            )),
            Word("de-27-10", "dunkel", "темный", "ду́нкель", 27, listOf(
                Example("Im Winter wird es früh dunkel.", "Зимой рано темнеет.", "им ви́нтэр вирт эс фрю ду́нкель"),
                Example("Dunkelblau gefällt mir.", "Темно-синий мне нравится.", "ду́нкельблау гэфэ́льт мир")
            )),
            Word("de-28-1", "Beruf", "профессия / специальность (der Beruf)", "бэру́ф", 28, listOf(
                Example("Was sind Sie von Beruf?", "Кто вы по профессии?", "вас зинт зи фон бэру́ф"),
                Example("Ein interessanter Beruf.", "Интересная профессия.", "айн интэрэсса́нтэр бэру́ф")
            )),
            Word("de-28-2", "Fahrer", "водитель (der Fahrer)", "фа́рэр", 28, listOf(
                Example("Der Busfahrer war sehr freundlich.", "Водитель автобуса был очень дружелюбен.", "дэр бу́сфарэр вар зэр фро́йнтлих"),
                Example("Ein vorsichtiger Fahrer.", "Осторожный водитель.", "айн фо́рзихьтигэр фа́рэр")
            )),
            Word("de-28-3", "Ingenieur", "инженер (der Ingenieur)", "инжэньё́р", 28, listOf(
                Example("Mein Bruder arbeitet als Ingenieur.", "Мой брат работает инженером.", "майн бру́дэр а́рбайтэт альс инжэньё́р"),
                Example("Deutsche Ingenieure sind weltweit geschätzt.", "Немецкие инженеры ценятся во всем мире.", "до́йчэ инжэньё́рэ")
            )),
            Word("de-28-4", "Programmierer", "программист (der Programmierer)", "программи́рэр", 28, listOf(
                Example("Programmierer entwickeln neue Software.", "Программисты разрабатывают новый софт.", "программи́рэр энтви́ккельн"),
                Example("Ich arbeite als Programmierer.", "Я работаю программистом.", "их а́рбайтэ альс программи́рэр")
            )),
            Word("de-28-5", "Anwalt", "адвокат / юрист (der Anwalt)", "а́нвальт", 28, listOf(
                Example("Fragen Sie einen erfahrenen Anwalt.", "Проконсультируйтесь с опытным адвокатом.", "фра́ген зи а́йнен эрфа́рэнэн а́нвальт"),
                Example("Der Anwalt vertritt den Klienten.", "Адвокат представляет клиента.", "дэр а́нвальт фэртри́т")
            )),
            Word("de-28-6", "Künstler", "художник / деятель искусств (der Künstler)", "кю́нстлер", 28, listOf(
                Example("Der Künstler malt ein Gemälde.", "Художник пишет картину.", "дэр кю́нстлер мальт айн гэмэ́льдэ"),
                Example("Kreative Künstler.", "Творческие художники.", "креати́вэ кю́нстлер")
            )),
            Word("de-28-7", "Arbeiter", "рабочий / работник (der Arbeiter)", "а́рбайтэр", 28, listOf(
                Example("Fleißige Arbeiter bauen das Haus.", "Прилежные рабочие строят дом.", "фля́йсигэ а́рбайтэр ба́уэн дас хаус"),
                Example("Ein erfahrener Arbeiter.", "Опытный работник.", "айн эрфа́рэнэр а́рбайтэр")
            )),
            Word("de-28-8", "Krankenschwester", "медсестра (die Krankenschwester)", "кра́нкэншвэстэр", 28, listOf(
                Example("Die Krankenschwester hilft den Patienten.", "Медсестра помогает пациентам.", "ди кра́нкэншвэстэр хилфт"),
                Example("Eine fürsorgliche Krankenschwester.", "Заботливая медсестра.", "а́йнэ фюрзо́рклихьэ")
            )),
            Word("de-28-9", "Koch", "повар (der Koch)", "кох", 28, listOf(
                Example("Der Koch bereitet köstliche Gerichte zu.", "Повар готовит восхитительные блюда.", "дэр кох бэра́йтэт кё́стлихэ гэри́хьтэ"),
                Example("Ein berühmter Küchenchef.", "Знаменитый шеф-повар.", "айн бэрю́мтэр кю́хэншэф")
            )),
            Word("de-28-10", "Karriere", "карьера (die Karriere)", "карье́рэ", 28, listOf(
                Example("Eine erfolgreiche Karriere aufbauen.", "Построить успешную карьеру.", "а́йнэ эрфо́лькрайхэ карье́рэ"),
                Example("Große Chancen für die Karriere.", "Большие шансы для карьеры.", "гро́сэ ша́нсэн")
            )),
            Word("de-29-1", "Tier", "животное (das Tier)", "тир", 29, listOf(
                Example("Schützen wir wilde Tiere und Wälder.", "Защитим диких животных и леса.", "шю́тцен вир ви́льдэ ти́рэ"),
                Example("Haben Sie Haustiere?", "У вас есть домашние животные?", "ха́бен зи ха́устирэ")
            )),
            Word("de-29-2", "Hund", "собака / пес (der Hund)", "хунт", 29, listOf(
                Example("Der Hund ist der beste Freund des Menschen.", "Собака — лучший друг человека.", "дэр хунт ист дэр бэ́стэ фройнт"),
                Example("Gehen Sie mit dem Hund Gassi.", "Погуляйте с собакой.", "ге́ен зи мит дэм хунт")
            )),
            Word("de-29-3", "Katze", "кошка / кот (die Katze)", "ка́тцэ", 29, listOf(
                Example("Die Katze schnurrt auf meinem Schoß.", "Кошка мурлычет у меня на коленях.", "ди ка́тцэ шнурт ауф ма́йнэм шос"),
                Example("Füttern Sie die Katze morgens.", "Кормите кошку по утрам.", "фю́ттэрн зи ди ка́тцэ")
            )),
            Word("de-29-4", "Vogel", "птица (der Vogel)", "фо́гель", 29, listOf(
                Example("Ein kleiner Vogel singt im Garten.", "Маленькая птичка поет в саду.", "айн кля́йнэр фо́гель зинкт им га́ртэн"),
                Example("Zugvögel fliegen nach Süden.", "Перелетные птицы летят на юг.", "цу́кфёгель")
            )),
            Word("de-29-5", "Pferd", "лошадь / конь (das Pferd)", "пфэрт", 29, listOf(
                Example("Auf einem edlen Pferd reiten.", "Ездить верхом на благородной лошади.", "ауф а́йнэм э́длен пфэрт ра́йтэн"),
                Example("Ein braunes Pferd.", "Коричневая лошадь.", "айн бра́унэс пфэрт")
            )),
            Word("de-29-6", "Wald", "лес (der Wald)", "вальт", 29, listOf(
                Example("Ein entspannender Spaziergang im Wald.", "Расслабляющая прогулка по лесу.", "айн энтшпа́ннэндэр шпаци́рганг им вальт"),
                Example("Der Schwarzwald ist berühmt.", "Шварцвальд знаменит.", "дэр шва́рцвальт")
            )),
            Word("de-29-7", "Fluss", "река (der Fluss)", "флус", 29, listOf(
                Example("Die Donau ist ein langer europäischer Fluss.", "Дунай — длинная европейская река.", "ди до́нау ист айн ла́нгэр флус"),
                Example("Schwimmen im Fluss.", "Купаться в реке.", "шви́ммен им флус")
            )),
            Word("de-29-8", "Berg", "гора (der Berg)", "бэрк", 29, listOf(
                Example("Wir wandern in den Alpen auf die Berge.", "Мы идем в поход в Альпах на горы.", "вир ва́ндэрн ин дэн а́льпен"),
                Example("Frische Luft in den Bergen.", "Свежий воздух в горах.", "фри́шэ луфт ин дэн бэ́рген")
            )),
            Word("de-29-9", "wild", "дикий", "вильт", 29, listOf(
                Example("Wilde Natur fasziniert die Menschen.", "Дикая природа восхищает людей.", "ви́льдэ нату́р фасцини́рт"),
                Example("Wilde Blumen am Wegrand.", "Полевые цветы у края дороги.", "ви́льдэ блу́мен")
            )),
            Word("de-29-10", "Haustier", "домашнее животное (das Haustier)", "ха́устир", 29, listOf(
                Example("Ein Haustier bringt viel Freude ins Haus.", "Питомец приносит много радости в дом.", "айн ха́устир бринкт филь фро́йдэ"),
                Example("Katzen und Hunde als Haustiere.", "Кошки и собаки как домашние животные.", "ка́тцэн унт ху́ндэ")
            )),
            Word("de-30-1", "Ziel", "цель (das Ziel)", "циль", 30, listOf(
                Example("Setzen Sie sich klare Ziele im Leben.", "Ставьте себе четкие цели в жизни.", "зэ́тцен зи зих кла́рэ ци́лэ"),
                Example("Das Ziel erreichen.", "Достичь цели.", "дас циль эрра́йхен")
            )),
            Word("de-30-2", "Plan", "план (der Plan)", "план", 30, listOf(
                Example("Alles läuft nach Plan.", "Все идет по плану.", "а́ллэс лойфт нах план"),
                Example("Haben Sie Pläne für das Wochenende?", "У вас есть планы на выходные?", "ха́бен зи плэ́нэ")
            )),
            Word("de-30-3", "Erfolg", "успех / удача (der Erfolg)", "эрфо́льк", 30, listOf(
                Example("Harte Arbeit bringt echten Erfolg.", "Упорный труд приносит настоящий успех.", "ха́ртэ а́рбайт бринкт э́хьтэн эрфо́льк"),
                Example("Ich wünsche Ihnen viel Erfolg!", "Желаю вам больших успехов!", "их вю́ншэ и́нэн филь эрфо́льк")
            )),
            Word("de-30-4", "Traum", "мечта / сон (der Traum)", "траум", 30, listOf(
                Example("Verwirklichen Sie Ihren Traum.", "Осуществите свою мечту.", "фэрви́рклихьен зи и́рэн траум"),
                Example("Ein schöner Traum.", "Прекрасный сон.", "айн шё́нэр траум")
            )),
            Word("de-30-5", "Zukunft", "будущее (die Zukunft)", "цу́кунфт", 30, listOf(
                Example("Die Zukunft gehört den Mutigen.", "Будущее принадлежит смелым.", "ди цу́кунфт гэхё́рт дэн му́тиген"),
                Example("Blick in die Zukunft.", "Взгляд в будущее.", "блик ин ди цу́кунфт")
            )),
            Word("de-30-6", "Leben", "жизнь (das Leben)", "ле́бен", 30, listOf(
                Example("Das Leben ist voller schöner Momente.", "Жизнь полна прекрасных моментов.", "дас ле́бен ист фо́ллэр шё́нэр момэ́нтэ"),
                Example("Genieße das Leben!", "Наслаждайся жизнью!", "гэни́сэ дас ле́бен")
            )),
            Word("de-30-7", "Ergebnis", "результат / итог (das Ergebnis)", "эргэ́пнис", 30, listOf(
                Example("Regelmäßiges Lernen bringt Ergebnisse.", "Регулярная учеба приносит результаты.", "ре́гельмэсигэс ле́рнен бринкт"),
                Example("Ein stolzes Ergebnis.", "Достойный гордости результат.", "айн што́льцэс эргэ́пнис")
            )),
            Word("de-30-8", "Wahl", "выбор (die Wahl)", "валь", 30, listOf(
                Example("Sie haben die freie Wahl.", "У вас свободный выбор.", "зи ха́бен ди фра́йэ валь"),
                Example("Die richtige Wahl treffen.", "Сделать правильный выбор.", "ди ри́хьтигэ валь")
            )),
            Word("de-30-9", "Anfang", "начало (der Anfang)", "а́нфанг", 30, listOf(
                Example("Aller Anfang ist schwer, aber es lohnt sich.", "Всякое начало трудно, но оно того стоит.", "а́ллэр а́нфанг ист швер"),
                Example("Ein guter Anfang.", "Хорошее начало.", "айн гу́тэр а́нфанг")
            )),
            Word("de-30-10", "Abschluss", "завершение / окончание (der Abschluss)", "а́пшлюс", 30, listOf(
                Example("Herzlichen Glückwunsch zum Abschluss von dreißig Tagen!", "Сердечно поздравляем с завершением 30 дней курса!", "хэ́рцлихэн глю́квунш"),
                Example("Ein erfolgreicher Abschluss.", "Успешное окончание.", "айн эрфо́лькрайхэр а́пшлюс")
            ))
        )
    }

    val grammarRules: List<GrammarRule> by lazy {
        listOf(
            GrammarRule(1, "Три рода и артикли (der, die, das)", listOf(
                "В немецком языке существительные имеют 3 рода: мужской (der), женский (die) и средний (das).",
                "der Mann (мужчина), der Kaffee (кофе), der Bus (автобус).",
                "die Frau (женщина), die Straße (улица), die Rechnung (счёт).",
                "das Kind (ребёнок), das Wasser (вода), das Hotel (отель).",
                "Неопределённый артикль: ein (м.р./ср.р.) и eine (ж.р.).",
                "Все существительные в немецком пишутся с БОЛЬШОЙ буквы!"
            )),
            GrammarRule(2, "Спряжение глаголов в настоящем времени (Präsens)", listOf(
                "Основа глагола + личные окончания (lernen — учить):",
                "ich lerne (я учу), du lernst (ты учишь), er/sie/es lernt (он/она/оно учит).",
                "wir lernen (мы учим), ihr lernt (вы учите), sie/Sie lernen (они/Вы учите).",
                "Неправильные глаголы меняют корневую гласную во 2 и 3 лице: sprechen → du sprichst, er spricht; fahren → du fährst."
            )),
            GrammarRule(3, "Винительный падеж (Akkusativ)", listOf(
                "Akkusativ отвечает на вопросы «Кого? Что?» (Wen? Was?).",
                "В Akkusativ меняется ТОЛЬКО мужской род: der → den, ein → einen!",
                "Женский род остаётся die / eine, средний род остаётся das / ein.",
                "Пример: Ich habe einen Schlüssel (У меня есть ключ — der Schlüssel). Ich trinke einen Kaffee."
            )),
            GrammarRule(4, "Модальные глаголы (können, müssen, möchten)", listOf(
                "können — мочь/уметь: ich kann, du kannst, er kann, wir können.",
                "müssen — быть должным/обязанным: ich muss, du musst, er muss.",
                "möchten — желать/хотеть бы: ich möchte (я бы хотел), wir möchten.",
                "Рамочная конструкция: модальный глагол на 2-м месте, а смысловой инфинитив — в САМОМ КОНЦЕ!",
                "Пример: Ich möchte ein Glas Wasser trinken."
            )),
            GrammarRule(5, "Порядок слов в немецком предложении", listOf(
                "В повествовательном предложении спрягаемый глагол ВСЕГДА стоит на 2-й позиции!",
                "Heute gehe ich in die Stadt (Сегодня иду я в город).",
                "В вопросе без вопросительного слова глагол выходит на 1-е место: Sprechen Sie Deutsch?",
                "В вопросе с вопросительным словом: 1) Вопрос 2) Глагол: Wo wohnen Sie?"
            )),
            GrammarRule(6, "Отрицание: nicht и kein", listOf(
                "kein (keine/keinen) отрицает существительные с неопределённым артиклем или без артикля: Ich habe kein Geld (У меня нет денег).",
                "nicht отрицает глаголы, прилагательные или определённые существительные: Das ist nicht teuer (Это не дорого). Ich verstehe nicht."
            )),
            GrammarRule(7, "Дательный падеж (Dativ)", listOf(
                "Dativ отвечает на вопросы «Кому? Где?» (Wem? Wo?).",
                "Артикли в Dativ: der/das → dem, die → der, во мн. числе → den (+n).",
                "Предлоги всегда требующие Dativ: aus, bei, mit, nach, seit, von, zu.",
                "Пример: mit dem Bus (на автобусе), nach der Arbeit (после работы), zum Bahnhof (на вокзал)."
            )),
            GrammarRule(8, "Глаголы с отделяемыми приставками (Trennbare Verben)", listOf(
                "Приставки ab-, an-, auf-, aus-, ein-, mit-, vor-, zu- в Präsens отделяются и уходят в САМЫЙ КОНЕЦ предложения!",
                "anfangen (начинать): Der Kurs fängt um neun Uhr an.",
                "aufstehen (вставать): Ich stehe um sieben Uhr auf.",
                "einkaufen (делать покупки): Wir kaufen im Supermarkt ein."
            )),
            GrammarRule(9, "Предлоги двойного управления (Wechselpräpositionen)", listOf(
                "Предлоги an, auf, hinter, in, neben, über, unter, vor, zwischen:",
                "Куда? (Wohin? Направление, движение) -> AKKUSATIV: Ich lege das Buch auf den Tisch.",
                "Где? (Wo? Местоположение, покой) -> DATIV: Das Buch liegt auf dem Tisch.",
                "Глаголы: stellen/stehen (ставить/стоять), legen/liegen (класть/лежать), setzen/sitzen (сажать/сидеть)."
            )),
            GrammarRule(10, "Притяжательные местоимения (Possessivpronomen)", listOf(
                "mein (мой), dein (твой), sein (его), ihr (её), unser (наш), euer (ваш), ihr / Ihr (их / Ваш).",
                "Склоняются как неопределенный артикль ein / eine / ein:",
                "Мужской род в Akkusativ: meinen Vater, deinen Bruder.",
                "В Dativ: mit meinem Vater, mit meiner Mutter."
            )),
            GrammarRule(11, "Указание дороги и предлоги с Dativ", listOf(
                "nach links (налево), nach rechts (направо), geradeaus (прямо).",
                "bis zu + Dativ: bis zur Kreuzung (до перекрестка), bis zum Bahnhof (до вокзала).",
                "an + Dativ: an der Ecke (на углу), an der Ampel (у светофора).",
                "gegenüber von + Dativ: gegenüber der Bank (напротив банка)."
            )),
            GrammarRule(12, "Глаголы движения: fahren, fliegen, einsteigen", listOf(
                "fahren (ехать): ich fahre, du fährst, er fährt, wir fahren.",
                "einsteigen (садиться в транспорт): Steigen Sie bitte ein!",
                "aussteigen (выходить): Wir steigen an der nächsten Station aus.",
                "umsteigen (пересаживаться): Sie müssen in Frankfurt umsteigen."
            )),
            GrammarRule(13, "Употребление глагола essen и trinken", listOf(
                "Глагол essen меняет корневую гласную во 2 и 3 лице: ich esse, du isst, er isst, wir essen, ihr esst, sie essen.",
                "Глагол trinken спрягается правильно: ich trinke, du trinkst, er trinkt, wir trinken.",
                "Конструкция gern haben / mögen: Ich mag Käse (Я люблю сыр). Ich esse gern Fisch (Я с удовольствием ем рыбу)."
            )),
            GrammarRule(14, "Оплата в ресторане в Германии", listOf(
                "«Die Rechnung, bitte!» — Счет, пожалуйста!",
                "«Zusammen oder getrennt?» — Вместе или раздельно? В Германии принято платить раздельно (getrennt).",
                "«Stimmt so!» — Сдачи не нужно! (Стандартный способ оставить чаевые).",
                "Обычно чаевые составляют 5-10% от суммы счета."
            )),
            GrammarRule(15, "Склонение прилагательных с неопределенным артиклем", listOf(
                "После ein / eine / ein окончания прилагательных в Nominativ:",
                "Мужской род: ein schöner Mantel (-er).",
                "Женский род: eine warme Jacke (-e).",
                "Средний род: ein neues Hemd (-es).",
                "В Akkusativ мужской род получает -en: einen schwarzen Schuh."
            )),
            GrammarRule(16, "Выражение самочувствия и болезней", listOf(
                "«Mir tut der Kopf weh» — У меня болит голова (глагол wehtun).",
                "«Ich habe Kopfschmerzen / Halsschmerzen» — У меня болит голова / горло.",
                "«Wie fühlen Sie sich?» — «Ich fühle mich nicht wohl» (Я чувствую себя неважно).",
                "Вежливое пожелание: «Gute Besserung!» (Скорейшего выздоровления!)."
            )),
            GrammarRule(17, "Возвратные глаголы (Reflexive Verben)", listOf(
                "Возвратное местоимение sich меняется по лицам:",
                "ich freue mich (я радуюсь), du freust dich (ты радуешься), er freut sich (он радуется).",
                "wir freuen uns (мы радуемся), ihr freut euch (вы радуетесь), sie freuen sich (они радуются).",
                "Пример: Ich fühle mich gut (Я хорошо себя чувствую)."
            )),
            GrammarRule(18, "Безличные конструкции с 'es' о погоде", listOf(
                "«Es regnet» — Идет дождь. «Es schneit» — Идет снег.",
                "«Es ist warm / kalt / sonnig / windig» — Тепло / холодно / солнечно / ветрено.",
                "«Es gibt...» — Имеется / есть: Es gibt heute ein Gewitter (Сегодня будет гроза)."
            )),
            GrammarRule(19, "Сложные существительные (Komposita)", listOf(
                "В немецком слова легко объединяются в одно длинное слово!",
                "Род сложного слова ВСЕГДА определяется по ПОСЛЕДНЕМУ слову:",
                "das Telefon + das Buch = das Telefonbuch (телефонная книга).",
                "die Hand + das Tuch = das Handtuch (полотенце для рук)."
            )),
            GrammarRule(20, "Прошедшее разговорное время (Perfekt)", listOf(
                "Образуется вспомогательным глаголом haben или sein + Partizip II (ge-...-t / ge-...-en):",
                "С haben (большинство глаголов): Ich habe gelernt (Я учил). Wir haben gefragt.",
                "С sein (движение и смена состояния): Ich bin gefahren (Я поехал). Er ist aufgestanden.",
                "Вспомогательный глагол стоит на 2-м месте, а Partizip II — в САМОМ КОНЦЕ предложения!"
            )),
            GrammarRule(21, "Обозначение времени и предлоги (um, am, im)", listOf(
                "um используется для точного времени: um acht Uhr (в восемь часов).",
                "am используется для дней недели и времени суток: am Montag (в понедельник), am Morgen (утром), am Wochenende.",
                "im используется для месяцев и времен года: im Juli (в июле), im Sommer (летом), im Jahr 2026."
            )),
            GrammarRule(22, "Степени сравнения в немецком (Komparativ и Superlativ)", listOf(
                "Сравнительная степень образуется суффиксом -er: schnell → schneller (быстрее); klein → kleiner.",
                "Корневые гласные a, o, u часто получают умлаут: alt → älter; groß → größer.",
                "Превосходная степень: am schnellsten (быстрее всего); am besten (лучше всего).",
                "Исключения: gut → besser → am besten; viel → mehr → am meisten; gern → lieber → am liebsten."
            )),
            GrammarRule(23, "Вопросы о цене и валюта в Германии", listOf(
                "«Wie viel kostet das?» / «Was kostet das?» — Сколько это стоит?",
                "Ответ: «Das macht zwanzig Euro» / «Das kostet fünf Euro fünfzig».",
                "«Kann ich kontaktlos zahlen?» — Могу я оплатить бесконтактно?",
                "В Германии евро произносится как [о́йро], а центы — [цэнт]."
            )),
            GrammarRule(24, "Вежливые просьбы с глаголом 'könnten'", listOf(
                "Форма könnten (Konjunktiv II) звучит максимально вежливо и уважительно:",
                "«Könnten Sie das bitte wiederholen?» — Не могли бы вы повторить?",
                "«Könnten Sie mir bitte helfen?» — Не могли бы вы мне помочь?",
                "«Dürfte ich Sie kurz stören?» — Могу ли я побеспокоить вас на минутку?"
            )),
            GrammarRule(25, "Повелительное наклонение в немецком (Imperativ)", listOf(
                "Вежливая форма на «Sie»: Infinitiv + Sie: «Gehen Sie geradeaus!»; «Biegen Sie links ab!»",
                "Дружеская форма на «du»: основа глагола без -en: «Geh!» (Иди!); «Komm!» (Приходи!).",
                "Форма на «ihr» (вы, друзья): «Geht!»; «Lauft!»",
                "Для совместного действия: «Gehen wir!» (Пойдемте!)."
            )),
            GrammarRule(26, "Модальные глаголы: müssen, dürfen, sollen", listOf(
                "müssen — быть должным по необходимости: Ich muss heute arbeiten.",
                "dürfen — иметь разрешение: Hier darf man parken (Здесь разрешено парковаться).",
                "nicht dürfen — строго запрещено: Hier darf man nicht rauchen!",
                "sollen — следовать совету/поручению: Du sollst mehr schlafen."
            )),
            GrammarRule(27, "Склонение прилагательных без артикля", listOf(
                "Если перед существительным нет артикля, прилагательное принимает родовое окончание артикля:",
                "Мужской род: guter Kaffee (-er как der).",
                "Женский род: frische Milch (-e как die).",
                "Средний род: kaltes Wasser (-es как das).",
                "Множественное число: süße Äpfel (-e как die)."
            )),
            GrammarRule(28, "Обозначение профессий и суффикс -in", listOf(
                "При ответе на вопрос «Was sind Sie von Beruf?» предлог и артикль НЕ ставятся:",
                "«Ich bin Lehrer» / «Ich arbeite als Ingenieur».",
                "Для женщин к профессии добавляется суффикс -in:",
                "der Lehrer -> die Lehrerin; der Arzt -> die Ärztin; der Kollege -> die Kollegin."
            )),
            GrammarRule(29, "Родительный падеж (Genitiv)", listOf(
                "Genitiv отвечает на вопрос «Чей? Кого? Чего?» (Wessen?):",
                "Артикли: der/das -> des (+s/es): der Freund des Menschen (друг человека); des Vaters.",
                "die (женский и мн. число) -> der: das Buch der Mutter (книга мамы).",
                "Предлоги с Genitiv: während (во время), wegen (из-за), trotz (несмотря на)."
            )),
            GrammarRule(30, "Условные предложения с wenn (Konditionalsätze)", listOf(
                "Придаточное предложение с wenn (если/когда) ставит глагол в САМЫЙ КОНЕЦ:",
                "«Wenn du jeden Tag Deutsch lernst, sprichst du bald fließend!» (Если ты учишь немецкий каждый день, ты скоро заговоришь бегло!).",
                "Обратите внимание: главное предложение после запятой начинается со спрягаемого глагола (sprichst du...)!"
            ))
        )
    }

    val phrases: List<Phrase> by lazy {
        listOf(
            Phrase("de-p1", "home", "Guten Morgen! Hast du gut geschlafen?", "Доброе утро! Ты хорошо спал?"),
            Phrase("de-p2", "home", "Das Frühstück steht schon auf dem Tisch.", "Завтрак уже на столе."),
            Phrase("de-p3", "home", "Könntest du bitte das Licht ausschalten?", "Не мог бы ты выключить свет, пожалуйста?"),
            Phrase("de-p4", "home", "Ich koche frischen Kaffee für uns.", "Я сварю для нас свежий кофе."),
            Phrase("de-p5", "out", "Entschuldigung, wie komme ich zum Hauptbahnhof?", "Извините, как мне добраться до главного вокзала?"),
            Phrase("de-p6", "out", "Stimmt so, vielen Dank!", "Сдачи не надо (оставьте себе), спасибо!"),
            Phrase("de-p7", "out", "Ist dieser Platz noch frei?", "Это место ещё свободно?"),
            Phrase("de-p8", "out", "Wo befindet sich die nächste U-Bahn-Station?", "Где находится ближайшая станция метро?"),
            Phrase("de-p9", "work", "Lassen Sie uns einen Termin für morgen vereinbaren.", "Давайте согласуем встречу на завтра."),
            Phrase("de-p10", "work", "Ich habe Ihnen die Unterlagen per E-Mail gesendet.", "Я отправил вам документы по электронной почте.")
        )
    }

    val grammarQuestions: List<GrammarQuestion> by lazy {
        listOf(
            GrammarQuestion("de-q1", "art", "Какой артикль у слова «Wasser» (вода)?", listOf("der", "die", "das", "den"), 2, "Слово Wasser в немецком среднего рода: das Wasser."),
            GrammarQuestion("de-q2", "verb", "Как правильно проспрягать: «du ___ (lernen)»?", listOf("lerne", "lernst", "lernt", "lernen"), 1, "Для местоимения du окончание -st: lernst."),
            GrammarQuestion("de-q3", "akk", "Выберите форму в Akkusativ: «Ich kaufe ___ (der) Schlüssel.»", listOf("der", "den", "dem", "des"), 1, "В винительном падеже (Akkusativ) мужской род der переходит в den."),
            GrammarQuestion("de-q4", "neg", "Как сказать: «У меня нет времени»?", listOf("Ich habe nicht Zeit", "Ich habe keine Zeit", "Ich habe kein Zeit", "Ich habe nie Zeit"), 1, "Слово Zeit женского рода (die Zeit), поэтому отрицание — keine Zeit."),
            GrammarQuestion("de-q5", "modal", "Выберите правильный порядок слов с möchten:", listOf("Ich möchte trinken ein Wasser", "Ich trinken möchte ein Wasser", "Ich möchte ein Wasser trinken", "Ein Wasser ich trinken möchte"), 2, "В рамочной конструкции смысловой инфинитив trinken уходит в самый конец: Ich möchte ein Wasser trinken.")
        )
    }

    val dialogs: List<DialogScenario> by lazy {
        listOf(
            DialogScenario(
                id = "de_cafe",
                titleRu = "В немецкой кофейне",
                titleRo = "Im Café und Bäckerei",
                icon = "☕",
                description = "Заказ традиционного кофе, штруделя и оплата картой.",
                lines = listOf(
                    DialogLine("Kellner", false, "Guten Tag! Was darf es für Sie sein?", "Добрый день! Что для вас принести?", "гу́тен таг вас дарф эс фюр зи зайн"),
                    DialogLine("Sie", true, "Guten Tag! Ich hätte gerne einen Cappuccino und ein Stück Apfelstrudel.", "Добрый день! Я бы хотел капучино и кусочек яблочного штруделя.", "их хэ́ттэ гэ́рнэ а́йнен капучи́но"),
                    DialogLine("Kellner", false, "Sehr gerne. Mit Sahne oder Vanilleeis zum Strudel?", "С удовольствием. Со взбитыми сливками или ванильным мороженым к штруделю?", "зэр гэ́рнэ мит за́нэ о́дэр вани́ль-айс"),
                    DialogLine("Sie", true, "Mit Vanilleeis, bitte. Was kostet das zusammen?", "С ванильным мороженым, пожалуйста. Сколько это вместе стоит?", "мит вани́ль-айс би́ттэ вас ко́стэт дас"),
                    DialogLine("Kellner", false, "Das macht zusammen sieben Euro achtzig.", "Вместе получается семь евро восемьдесят центов.", "дас махт цуза́мэн зи́бен о́йро а́хтцихь"),
                    DialogLine("Sie", true, "Kann ich kontaktlos mit Karte zahlen?", "Могу я бесконтактно оплатить картой?", "кан их конта́ктлос мит ка́ртэ ца́лен"),
                    DialogLine("Kellner", false, "Ja, natürlich! Halten Sie die Karte einfach hier dran. Guten Appetit!", "Да, конечно! Просто приложите карту сюда. Приятного аппетита!", "я натю́рлих гу́тен аппэти́т")
                )
            ),
            DialogScenario(
                id = "de_hotel",
                titleRu = "Заселение в отель",
                titleRo = "Im Hotel einchecken",
                icon = "🏨",
                description = "Регистрация заезда, карточка от номера и завтрак.",
                lines = listOf(
                    DialogLine("Rezeptionistin", false, "Guten Tag, herzlich willkommen im Hotel Central! Haben Sie eine Reservierung?", "Добрый день, добро пожаловать в отель Централь! У вас есть бронирование?", "вилько́ммен ха́бен зи а́йнэ рэзэрви́рунг"),
                    DialogLine("Sie", true, "Guten Tag! Ja, mein Name ist Alex Schmidt. Ich habe ein Doppelzimmer gebucht.", "Добрый день! Да, меня зовут Алекс Шмидт. Я забронировал двухместный номер.", "майн на́мэ ист а́лекс их ха́бэ айн ци́ммэр гэбу́хт"),
                    DialogLine("Rezeptionistin", false, "Sehr schön. Darf ich bitte Ihren Personalausweis oder Reisepass sehen?", "Прекрасно. Разрешите взглянуть на ваше удостоверение личности или паспорт?", "дарф их би́ттэ и́рен ра́йзэпас зэ́ен"),
                    DialogLine("Sie", true, "Hier ist mein Reisepass. Ist das Frühstück im Preis inbegriffen?", "Вот мой паспорт. Завтрак включен в стоимость?", "хир ист майн пас ист дас фрю́штюк инбэгри́ффен"),
                    DialogLine("Rezeptionistin", false, "Ja, das reichhaltige Buffet ist von 6:30 bis 10:30 Uhr geöffnet. Hier ist Ihre Schlüsselkarte, Zimmer 312.", "Да, шведский стол открыт с 6:30 до 10:30. Вот ваша ключ-карта, номер 312.", "хир ист и́рэ шлю́ссель-картэ ци́ммэр дри ха́ндерт цвёльф"),
                    DialogLine("Sie", true, "Vielen Dank! Wo finde ich den Fahrstuhl?", "Большое спасибо! Где находится лифт?", "фи́лен данк во фи́ндэ их дэн фар-штуль"),
                    DialogLine("Rezeptionistin", false, "Gleich um die Ecke rechts. Ich wünsche Ihnen einen angenehmen Aufenthalt!", "Сразу за углом направо. Желаю вам приятного пребывания!", "гляйх ум ди э́ккэ рэхьтс а́нгэнэймен а́уфэнтхальт")
                )
            ),
            DialogScenario(
                id = "de_directions",
                titleRu = "Как пройти на вокзал",
                titleRo = "Nach dem Weg fragen",
                icon = "🗺️",
                description = "Ориентация в городе, поиск вокзала и остановок.",
                lines = listOf(
                    DialogLine("Sie", true, "Entschuldigung, können Sie mir bitte helfen? Wie komme ich zum Hauptbahnhof?", "Извините, вы не могли бы мне помочь? Как мне пройти к вокзалу?", "энтшу́льдигунг кё́ннен зи мир би́ттэ хэ́льфен"),
                    DialogLine("Passant", false, "Gehen Sie diese Straße etwa zweihundert Meter geradeaus bis zur Kreuzung.", "Идите по этой улице около 200 метров прямо до перекрёстка.", "ге́ен зи ди́зэ штра́ссэ гэрадэа́ус"),
                    DialogLine("Sie", true, "Und dann an der Kreuzung?", "А затем на перекрёстке?", "унт дан ан дэр кро́йцунг"),
                    DialogLine("Passant", false, "Biegen Sie nach links ab, am Postamt vorbei. Der Bahnhof ist direkt vor Ihnen.", "Поверните налево, мимо здания почты. Вокзал будет прямо перед вами.", "би́ген зи нах линкс ап дэр ба́нхоф ист дирэ́кт фор и́нен"),
                    DialogLine("Sie", true, "Super, vielen herzlichen Dank für Ihre freundliche Hilfe!", "Супер, огромное спасибо за вашу любезную помощь!", "фи́лен хэ́рцлихен данк фюр и́рэ хи́льфэ"),
                    DialogLine("Passant", false, "Keine Ursache! Einen schönen Tag noch!", "Не за что! Хорошего вам дня!", "ка́йнэ у́рзахэ а́йнен шё́нен таг нох")
                )
            )
        )
    }
}
