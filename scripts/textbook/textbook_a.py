# Уроки 3–9 учебника «Limba – mijloc de integrare socială».
# Формат: см. build.py (L, scene, rec, gap, tpr, rep, exp, story, proverb).
from helpers import *

LESSONS = []

# ---------------------------------------------------------------- Lecția 3
LESSONS.append(L(3, "Noi suntem împreună", "Мы вместе: этот/эта, кто? что?, предметы в учебном зале", "A0", "🏫", [
    scene("🏫", "Учебный зал",
          "Suntem împreună la lecție. Aceasta este o sală de curs.",
          "Мы вместе на уроке. Это учебный зал.",
          VOC("bancă — парта, скамья; burete — губка; caiet — тетрадь; carte — книга; clădire — здание; "
              "creion — карандаш; cretă — мел; curs — курс; cursant — слушатель курсов; dicționar — словарь; "
              "fereastră — окно; floare — цветок; lecție — урок; manual — учебник; masă — стол; perete — стена; "
              "pix — ручка; radieră — ластик; sală — зал; scaun — стул; stilou — перьевая ручка; tablă — доска; "
              "tablou — картина; ușă — дверь; împreună — вместе; pe — на; lângă — возле")),
    scene("✏️", "Этот и эта",
          "Acesta este un creion, iar aceasta este o carte.",
          "Это карандаш, а это книга.",
          "Указательное местоимение (ед. ч.):\n"
          "• acesta — «этот, это» для мужского и среднего рода (un creion, un scaun);\n"
          "• aceasta — «эта» для женского рода (o carte, o masă).\n"
          "Разговорно сокращают: acesta → ăsta, aceasta → asta; este → e, -i: «Acesta-i un pix»."),
    gap("🪟", "Выберите местоимение",
        "___ este o fereastră.", "Это окно.",
        ["Aceasta", "Acesta", "Cine", "Ce"],
        "Fereastră — женского рода (o fereastră), поэтому aceasta."),
    gap("🧽", "Выберите местоимение",
        "___ este un burete.", "Это губка.",
        ["Acesta", "Aceasta", "Cine", "Unde"],
        "Burete — мужского рода (un burete), поэтому acesta. Род в румынском и русском часто не совпадает!"),
    scene("❓", "Кто? Что?",
          "Cine este acesta? — Acesta este un domn. El este Armen.",
          "Кто это? — Это господин. Он — Армен.",
          "Вопросительные местоимения:\n• cine? — кто? (о людях)\n• ce? — что? (о предметах)\n"
          "Cine este aceasta? — Aceasta este Elena.\nCe este acesta? — Acesta este un tablou."),
    gap("📓", "Кто или что?",
        "___ este pe masă? — Pe masă este un caiet.", "Что на столе? — На столе тетрадь.",
        ["Ce", "Cine", "Acesta", "Aceasta"],
        "Спрашиваем о предмете — используем ce?"),
    rec("👩", "Узнайте смысл",
        "Cine este aceasta? — Aceasta este Maria. Ea e juristă.",
        "Кто это? — Это Мария. Она юрист.",
        [("Кто это? — Это Мария, она юрист.", "👩‍⚖️", True),
         ("Что это? — Это книга Марии.", "📕", False),
         ("Где Мария? — Мария у доски.", "🧑‍🏫", False),
         ("Кто это? — Это Ион, он инженер.", "👷", False)],
        "Ea e juristă: e = este. Профессии женского рода часто образуются суффиксом: jurist → juristă."),
    tpr("🖐️", "Команда преподавателя",
        "Arătați tabla, vă rog!", "Покажите, пожалуйста, доску!",
        [("Показать на доску", "🟩", True), ("Открыть окно", "🪟", False),
         ("Сесть на стул", "🪑", False), ("Взять мел", "🖍️", False)],
        "Arătați — вежливая форма «покажите»; vă rog — «пожалуйста» (на «вы»)."),
    exp("🌼", "Рост фразы",
        "O bancă. → Lângă fereastră este o bancă. → Pe bancă sunt un caiet, un creion și un dicționar.",
        "Парта. → Возле окна парта. → На парте тетрадь, карандаш и словарь.",
        "lângă — возле, pe — на. Когда предметов несколько, глагол во мн. ч.: sunt."),
    rep("🗣️", "Скажите вслух",
        "Acesta este un cursant, iar aceasta este o cursantă.",
        "Это слушатель курсов, а это слушательница.",
        "Союз iar — «а» при сопоставлении: «Acesta-i un stilou, iar aceasta e o floare»."),
    story("story_lectia_03", "Noi suntem împreună", "Мы вместе", "A0", "🏫",
          "Ascultați textul și răspundeți la întrebări.",
          [("Suntem împreună la lecție.", "Мы вместе на уроке.", "🧑‍🎓"),
           ("Aceasta este o sală de curs.", "Это учебный зал.", "🏫"),
           ("Aici este un profesor și acolo este un cursant.", "Здесь преподаватель, а там слушатель.", "🧑‍🏫"),
           ("Cine este aceasta? Aceasta este Elena. Ea este la lecție.", "Кто это? Это Елена. Она на уроке.", "👩"),
           ("Ce este acesta? Acesta este un tablou.", "Что это? Это картина.", "🖼️"),
           ("Aceasta este o masă. Lângă masă este un scaun.", "Это стол. Возле стола стул.", "🪑"),
           ("Aceasta e o tablă, iar aceasta-i o carte.", "Это доска, а это книга.", "🟩"),
           ("Ce este lângă fereastră? O bancă.", "Что возле окна? Парта.", "🪟"),
           ("Pe bancă sunt un caiet, un creion, un dicționar, un manual și un stilou.",
            "На парте тетрадь, карандаш, словарь, учебник и перьевая ручка.", "📚")],
          [("Где находятся люди из текста?", ["В учебном зале", "Дома", "В магазине", "На улице"], 0,
            "«Aceasta este o sală de curs» — это учебный зал."),
           ("Что стоит возле стола?", ["Стул", "Парта", "Шкаф", "Доска"], 0, "«Lângă masă este un scaun»."),
           ("Что стоит возле окна?", ["Парта", "Стул", "Картина", "Цветок"], 0, "«Ce este lângă fereastră? O bancă»."),
           ("Чего НЕТ на парте?", ["Цветка", "Тетради", "Словаря", "Учебника"], 0,
            "На парте: caiet, creion, dicționar, manual, stilou — цветка нет.")]),
    proverb("Unde-s doi, puterea crește.", "Где двое — там и сила растёт.",
            "Unde-s = unde sunt. В разговорной речи sunt часто сокращается до -s."),
]))

# ---------------------------------------------------------------- Lecția 4
LESSONS.append(L(4, "Sunt acasă", "Дома: множественное число, niște, эти, вежливые местоимения", "A0", "🏠", [
    scene("🏠", "Моя квартира",
          "Sunt acasă. În apartament sunt un antreu, o bucătărie, un dormitor, un salon și o baie.",
          "Я дома. В квартире есть прихожая, кухня, спальня, гостиная и ванная.",
          VOC("antreu — прихожая; apartament — квартира; baie — ванная; bloc — многоэтажный дом; "
              "bucătărie — кухня; cadă — ванна; cameră — комната; canapea — диван; chiuvetă — раковина; "
              "covor — ковёр; cuier — вешалка; dormitor — спальня; dulap — шкаф; fotoliu — кресло; "
              "frigider — холодильник; mobilă — мебель; noptieră — тумбочка; oglindă — зеркало; pat — кровать; "
              "podea — пол; raft — полка; revistă — журнал; robinet — кран; salon — гостиная; tavan — потолок; "
              "ziar — газета; acasă — дома; acum — сейчас; aproape — близко; departe — далеко; sub — под; "
              "pentru — для")),
    scene("🛋️", "Один — несколько",
          "Aici este un fotoliu, acolo sunt niște fotolii.",
          "Здесь одно кресло, там несколько кресел.",
          "Множественное число:\n"
          "• муж.: profesor → profesori, părinte → părinți, ministru → miniștri;\n"
          "• жен.: casă → case, bancă → bănci, clădire → clădiri, cafea → cafele;\n"
          "• ср.: pix → pixuri, oraș → orașe, tablou → tablouri, fotoliu → fotolii, teatru → teatre.\n"
          "Неопределённый артикль: un / o → во мн. ч. niște («какие-то, несколько»)."),
    gap("🛏️", "Поставьте во мн. число",
        "În dormitor sunt două ___.", "В спальне два дивана.",
        ["canapele", "canapea", "canapeli", "canapeauri"],
        "Существительные на -ea образуют мн. ч. на -ele: canapea → canapele, cafea → cafele."),
    gap("🖊️", "Поставьте во мн. число",
        "Pe masă sunt niște ___.", "На столе несколько ручек.",
        ["pixuri", "pixi", "pixe", "pix"],
        "Pix — среднего рода, мн. ч. на -uri: pix → pixuri, tablou → tablouri."),
    scene("👨‍💼", "Эти",
          "Acesta este un domn. Aceștia sunt niște domni.",
          "Это господин. Это господа.",
          "Указательное местоимение во мн. ч.:\n• aceștia — эти (муж. род);\n• acestea — эти (жен. и ср. род).\n"
          "Чередования при образовании мн. ч.: d → z (oglindă → oglinzi), t → ț (cursant → cursanți), "
          "st → șt (jurist → juriști), s → ș (rus → ruși), oa → o (școală → școli)."),
    gap("🪞", "Выберите местоимение",
        "___ sunt niște oglinzi.", "Это зеркала.",
        ["Acestea", "Aceștia", "Acesta", "Aceasta"],
        "Oglindă — жен. род, мн. ч. oglinzi (d → z). Для жен. рода во мн. ч. — acestea."),
    rec("🎩", "Вежливое местоимение",
        "Dumnealui este economist.", "Он (уважительно) — экономист.",
        [("Он (вежливо) — экономист.", "👨‍💼", True), ("Вы — экономист.", "🫵", False),
         ("Она (вежливо) — экономист.", "👩‍💼", False), ("Они — экономисты.", "👥", False)],
        "Вежливые местоимения:\n• dumneata — ты (вежливо, к знакомому);\n• dumneavoastră — Вы;\n"
        "• dumnealui — он; dumneaei — она; dumnealor — они (уважительно)."),
    rec("🤝", "Узнайте смысл",
        "Cine sunteți dumneavoastră? — Sunt arhitect.", "Кто вы? — Я архитектор.",
        [("Кто вы? — Я архитектор.", "📐", True), ("Кто он? — Он архитектор.", "👷", False),
         ("Где вы? — Я дома.", "🏠", False), ("Кто они? — Они архитекторы.", "👥", False)],
        "С dumneavoastră глагол во 2-м лице мн. ч.: sunteți, aveți."),
    exp("🧥", "Рост фразы",
        "Un cuier. → În antreu este un cuier. → În antreu este un cuier, iar lângă cuier este o oglindă.",
        "Вешалка. → В прихожей вешалка. → В прихожей вешалка, а возле вешалки зеркало.",
        "Порядок «место + este + предмет» очень частый: În antreu este…, Pe noptieră este…"),
    rep("🗣️", "Скажите вслух",
        "Dumnealor sunt medici, iar dumneaei este manager.",
        "Они — врачи, а она — менеджер.",
        "Medic → medici: c перед i читается как «ч» — «медичь»."),
    story("story_lectia_04", "Acasă", "Дома", "A0", "🏠",
          "Ascultați descrierea apartamentului.",
          [("Sunt acasă.", "Я дома.", "🏠"),
           ("În apartament sunt un antreu, o bucătărie, un dormitor, un salon și o baie.",
            "В квартире прихожая, кухня, спальня, гостиная и ванная.", "🚪"),
           ("În antreu este un cuier. Lângă cuier este o oglindă.", "В прихожей вешалка. Возле вешалки зеркало.", "🪞"),
           ("Pe noptieră este un telefon.", "На тумбочке телефон.", "☎️"),
           ("În bucătărie sunt o masă, niște scaune, un frigider, o chiuvetă și mobilă de bucătărie.",
            "На кухне стол, стулья, холодильник, раковина и кухонная мебель.", "🍳"),
           ("În dormitor sunt un dulap și niște noptiere.", "В спальне шкаф и тумбочки.", "🛏️"),
           ("Pe noptiere sunt niște reviste și niște ziare.", "На тумбочках журналы и газеты.", "📰"),
           ("Pe perete este un tablou.", "На стене картина.", "🖼️"),
           ("În salon sunt o canapea, niște fotolii, o masă și niște scaune.",
            "В гостиной диван, кресла, стол и стулья.", "🛋️"),
           ("În baie sunt o cadă, o chiuvetă și o oglindă.", "В ванной ванна, раковина и зеркало.", "🛁")],
          [("Что находится возле вешалки?", ["Зеркало", "Шкаф", "Телефон", "Картина"], 0,
            "«Lângă cuier este o oglindă»."),
           ("Где лежат журналы и газеты?", ["На тумбочках", "На столе", "На диване", "В шкафу"], 0,
            "«Pe noptiere sunt niște reviste și niște ziare»."),
           ("Что есть в гостиной?", ["Диван и кресла", "Ванна и раковина", "Холодильник", "Шкаф и тумбочки"], 0,
            "«În salon sunt o canapea, niște fotolii…»."),
           ("Сколько комнат перечислено в квартире (вместе с прихожей и ванной)?", ["Пять", "Три", "Четыре", "Шесть"], 0,
            "antreu, bucătărie, dormitor, salon, baie — пять.")]),
    proverb("Acasă este ca în rai.", "Дома — как в раю.", "ca — «как» при сравнении; rai — рай."),
]))

# ---------------------------------------------------------------- Lecția 5
LESSONS.append(L(5, "Îmbrăcămintea", "Одежда: определённый артикль, прилагательные с 4 формами, где?", "A0", "👗", [
    scene("👔", "Шкаф с одеждой",
          "Iată un dulap. În dulap este îmbrăcăminte pentru bărbați și pentru femei.",
          "Вот шкаф. В шкафу одежда для мужчин и для женщин.",
          VOC("bluză — блузка; cămașă — рубашка; căciulă — шапка; cravată — галстук; fular — шарф; fustă — юбка; "
              "impermeabil — плащ; îmbrăcăminte — одежда; mănușă — перчатка; palton — пальто; pantaloni — брюки; "
              "pulover — свитер; rochie — платье; tricou — футболка; alb — белый; albastru — синий; bun — хороший; "
              "comod — удобный; elegant — элегантный; frumos — красивый; galben — жёлтый; modern — современный; "
              "negru — чёрный; rău — плохой; scurt — короткий; cum? — как?; unde? — где?; "
              "de asemenea — также; iată — вот")),
    scene("🤵", "Определённый артикль",
          "Ce este acesta? — Acesta este un costum. Costumul este comod.",
          "Что это? — Это костюм. Костюм удобный.",
          "Определённый артикль пишется в конце слова:\n"
          "• муж./ср.: băiat → băiatul, creion → creionul, frate → fratele, tablou → tabloul;\n"
          "• жен.: fată → fata, floare → floarea, lecție → lecția, cafea → cafeaua;\n"
          "• мн. ч.: băieți → băieții, fete → fetele, creioane → creioanele.\n"
          "Сначала «un costum» (какой-то), потом «costumul» (этот, уже известный)."),
    gap("👕", "Определённая форма",
        "Iată o cămașă. ___ este albă.", "Вот рубашка. Рубашка белая.",
        ["Cămașa", "Cămașă", "Cămașul", "Cămășile"],
        "Женский род на -ă: -ă → -a (cămașă → cămașa)."),
    gap("🧥", "Определённая форма",
        "Iată un palton. ___ este negru.", "Вот пальто. Пальто чёрное.",
        ["Paltonul", "Paltona", "Paltonle", "Palton"],
        "Мужской/средний род на согласный: + -ul (palton → paltonul)."),
    scene("👗", "Прилагательное: 4 формы",
          "Băiatul este bun. Fata este bună. Băieții sunt buni. Fetele sunt bune.",
          "Мальчик хороший. Девочка хорошая. Мальчики хорошие. Девочки хорошие.",
          "Прилагательные с 4 формами:\n• bun — bună — buni — bune;\n• frumos — frumoasă — frumoși — frumoase;\n"
          "• negru — neagră — negri — negre; albastru — albastră — albaștri — albastre.\n"
          "Средний род: в ед. ч. как мужской (scaun bun), во мн. ч. как женский (scaune bune)."),
    gap("🟡", "Согласуйте прилагательное",
        "Fusta este ___.", "Юбка жёлтая.",
        ["galbenă", "galben", "galbeni", "galbene"],
        "Fustă — жен. род, ед. ч. → galbenă."),
    gap("👖", "Согласуйте прилагательное",
        "Pantalonii sunt ___.", "Брюки чёрные.",
        ["negri", "negru", "neagră", "negre"],
        "Pantaloni — муж. род, мн. ч. → negri (negru → negri)."),
    rec("📍", "Где?",
        "Unde este Mihai? — Mihai e în cameră.", "Где Михай? — Михай в комнате.",
        [("Где Михай? — Михай в комнате.", "🚪", True), ("Кто это? — Это Михай.", "🙋", False),
         ("Какой Михай? — Михай хороший.", "👍", False), ("Где пальто? — Пальто в шкафу.", "🧥", False)],
        "Unde? — где? Ответ: în cameră, la bucătărie, pe scaun, aici, acolo, aproape, departe."),
    rep("🗣️", "Скажите вслух",
        "Cravata este albastră, iar mănușile sunt negre.",
        "Галстук синий, а перчатки чёрные.",
        "Mănușă → mănuși → mănușile: жен. род во мн. ч. получает артикль -le."),
    story("story_lectia_05", "Îmbrăcămintea", "Одежда", "A0", "👗",
          "Ascultați textul despre îmbrăcăminte.",
          [("Iată un dulap. Ce este în dulap? În dulap este îmbrăcăminte.", "Вот шкаф. Что в шкафу? В шкафу одежда.", "🚪"),
           ("Cămașa, pantalonii, cravata sunt pentru bărbați.", "Рубашка, брюки, галстук — для мужчин.", "👔"),
           ("Bluza, rochia, fusta sunt pentru femei.", "Блузка, платье, юбка — для женщин.", "👗"),
           ("Căciula, paltonul, impermeabilul, puloverul și fularul sunt și pentru bărbați, și pentru femei.",
            "Шапка, пальто, плащ, свитер и шарф — и для мужчин, и для женщин.", "🧣"),
           ("Îmbrăcămintea din dulap este modernă și comodă.", "Одежда в шкафу современная и удобная.", "✨"),
           ("În antreu este un cuier. În cuier sunt un palton, un impermeabil și o căciulă.",
            "В прихожей вешалка. На вешалке пальто, плащ и шапка.", "🧥"),
           ("Pe un scaun este un pulover. Sub pulover este o cravată.", "На стуле свитер. Под свитером галстук.", "🪑")],
          [("Что из одежды названо мужским?", ["Рубашка, брюки, галстук", "Блузка и юбка", "Платье", "Только шапка"], 0,
            "«Cămașa, pantalonii, cravata sunt pentru bărbați»."),
           ("Какая одежда в шкафу?", ["Современная и удобная", "Старая", "Только зимняя", "Дорогая"], 0,
            "«modernă și comodă»."),
           ("Где лежит галстук?", ["Под свитером", "На вешалке", "В шкафу", "На столе"], 0,
            "«Sub pulover este o cravată»: sub — под.")]),
    proverb("Frumusețea va salva lumea.", "Красота спасёт мир.", "Frumusețe — красота (от frumos — красивый)."),
]))

# ---------------------------------------------------------------- Lecția 6
LESSONS.append(L(6, "În familie", "В семье: глагол a avea, притяжательные мой/твой/наш", "A0", "👨‍👩‍👧", [
    scene("👨‍👩‍👧‍👦", "Наша семья",
          "Aceasta este familia noastră. Eu am părinți, un frate, surori și bunici.",
          "Это наша семья. У меня есть родители, брат, сёстры, дедушка и бабушка.",
          VOC("bunic — дедушка; bunică — бабушка; copil — ребёнок; familie — семья; fecior / fiu — сын; "
              "fiică — дочь; frate — брат; mamă — мама; mătușă (tanti) — тётя; membru — член; "
              "nepot — внук, племянник; părinte — родитель; nume — фамилия; prenume — имя; noroc — удача; "
              "rudă — родственник; soră — сестра; soț — муж; soție — жена; tată — отец; unchi — дядя; "
              "bătrân — старый (о людях); bogat — богатый; bolnav — больной; deștept — умный; "
              "harnic — трудолюбивый; sănătos — здоровый; sărac — бедный; scund — низкий; slab — худой; "
              "tânăr — молодой; bine — хорошо")),
    scene("🙋", "Глагол a avea",
          "Eu am o soră. Tu ai un frate. El are un unchi.",
          "У меня есть сестра. У тебя есть брат. У него есть дядя.",
          "A avea — иметь (по-русски «у меня есть»):\n"
          "eu am, tu ai, el/ea are, noi avem, voi aveți, ei/ele au.\n"
          "Отрицание: n-am, n-ai, n-are, n-avem, n-aveți, n-au (= nu am, nu ai…)."),
    gap("👪", "Форма a avea",
        "Noi ___ rude în Constanța.", "У нас есть родственники в Констанце.",
        ["avem", "au", "aveți", "are"], "Noi → avem."),
    gap("🚫", "Отрицательная форма",
        "Ei ___ frați.", "У них нет братьев.",
        ["n-au", "n-are", "n-avem", "n-am"], "Ei/ele → au, отрицание n-au."),
    scene("💞", "Мой, моя, мои",
          "Fratele meu este economist, iar sora mea este medic.",
          "Мой брат — экономист, а моя сестра — врач.",
          "Притяжательные стоят ПОСЛЕ существительного с артиклем:\n"
          "• meu / mea / mei / mele — мой, моя, мои;\n• tău / ta / tăi / tale — твой;\n"
          "• său / sa / săi / sale = lui (его), ei (её);\n• nostru / noastră / noștri / noastre — наш;\n"
          "• vostru / voastră / voștri / voastre — ваш;\n• lor — их (не меняется)."),
    gap("👨‍⚕️", "Притяжательное",
        "Părinții ___ sunt medici.", "Мои родители — врачи.",
        ["mei", "meu", "mea", "mele"], "Părinți — муж. род, мн. ч. → mei."),
    gap("👭", "Притяжательное",
        "Surorile ___ sunt la colegiu.", "Наши сёстры в колледже.",
        ["noastre", "nostru", "noastră", "noștri"], "Surori — жен. род, мн. ч. → noastre."),
    rec("⚖️", "Узнайте смысл",
        "Fiul lui este jurist.", "Его сын — юрист.",
        [("Его сын — юрист.", "👨‍⚖️", True), ("Её сын — юрист.", "👩", False),
         ("Мой сын — юрист.", "🙋", False), ("Их сын — юрист.", "👥", False)],
        "lui — его, ei — её, lor — их. Эти формы не меняются по роду: fiul lui, fiica lui."),
    rep("🗣️", "Диалог",
        "Ce este tatăl tău? — Tatăl meu este medic.",
        "Кем работает твой отец? — Мой отец — врач.",
        "Ce este…? — вопрос о профессии («кто он по профессии?»). Tată → tatăl (особая форма с артиклем)."),
    story("story_lectia_06", "Familia noastră", "Наша семья", "A0", "👨‍👩‍👧",
          "Ascultați textul despre familie.",
          [("Aceasta este familia noastră.", "Это наша семья.", "👨‍👩‍👧‍👦"),
           ("Eu am părinți, un frate, surori și bunici.", "У меня есть родители, брат, сёстры, дедушка и бабушка.", "👪"),
           ("Părinții mei sunt medici, fratele meu este student.", "Мои родители — врачи, мой брат — студент.", "🩺"),
           ("Surorile mele sunt la colegiu.", "Мои сёстры учатся в колледже.", "🎓"),
           ("Bunicii noștri sunt bătrâni, dar sănătoși.", "Наши дедушка и бабушка пожилые, но здоровые.", "👴"),
           ("Bunicul este scund. Tatăl meu este tânăr.", "Дедушка невысокий. Мой отец молодой.", "🧔"),
           ("Avem o familie mare.", "У нас большая семья.", "❤️"),
           ("Apartamentul nostru este bun. Avem trei camere și bucătărie.",
            "Наша квартира хорошая. У нас три комнаты и кухня.", "🏢"),
           ("Blocul nostru este lângă circ.", "Наш дом возле цирка.", "🎪")],
          [("Кем работают родители рассказчика?", ["Врачами", "Учителями", "Инженерами", "Юристами"], 0,
            "«Părinții mei sunt medici»."),
           ("Какие дедушка и бабушка?", ["Пожилые, но здоровые", "Молодые", "Больные", "Богатые"], 0,
            "«bătrâni, dar sănătoși»."),
           ("Сколько комнат в квартире?", ["Три", "Две", "Четыре", "Одна"], 0, "«Avem trei camere și bucătărie»."),
           ("Где находится их дом?", ["Возле цирка", "Возле театра", "Возле парка", "В центре"], 0,
            "«Blocul nostru este lângă circ».")]),
    proverb("Ai casă, ai masă.", "Есть дом — есть и стол.",
            "Ai — «у тебя есть» (от a avea). Пословица: свой дом — основа достатка."),
]))

# ---------------------------------------------------------------- Lecția 7
LESSONS.append(L(7, "Portrete", "Портреты: прилагательные с 3 и 2 формами, a vrea, числа 1–19, a avea nevoie de", "A1", "🧑‍🎨", [
    scene("🧑", "Портрет коллеги",
          "Acesta este colegul meu Victor. El este înalt și slab, are ochi negri și păr blond.",
          "Это мой коллега Виктор. Он высокий и худой, у него чёрные глаза и светлые волосы.",
          VOC("a vrea — хотеть; a avea nevoie de — нуждаться в; ajutor — помощь; an — год; atenție — внимание; "
              "ban / bani — монета / деньги; bere — пиво; ciocolată — шоколад; față — лицо; înghețată — мороженое; "
              "leu — лей; ochi — глаз, глаза; păr — волосы; pâine — хлеб; blond — светловолосый; "
              "brunet — темноволосый; cuminte — послушный; dulce — сладкий; gras — толстый; înalt — высокий; "
              "larg — широкий; lung — длинный; mare — большой; mic — маленький; nou — новый; vechi — старый; "
              "verde — зелёный; câți, câte — сколько")),
    scene("🏡", "Прилагательные: 3 и 2 формы",
          "Casa este mică, iar camerele sunt mici.",
          "Дом маленький, и комнаты маленькие.",
          "3 формы: mic — mică — mici (мн. ч. одинаково для обоих родов); vechi — veche — vechi.\n"
          "2 формы: mare — mari; verde — verzi (ед. ч. одинаково для м. и ж. рода).\n"
          "Примеры: băiat mare — băieți mari; casă mare — case mari; perete verde — pereți verzi."),
    gap("🟩", "Согласуйте прилагательное",
        "Pereții sunt ___.", "Стены зелёные.",
        ["verzi", "verde", "verdă", "verdi"], "Verde — 2 формы: verde (ед. ч.) / verzi (мн. ч.), d → z."),
    gap("🛋️", "Согласуйте прилагательное",
        "Canapeaua este ___.", "Диван старый.",
        ["veche", "vechi", "vechie", "vech"], "Vechi — vechi (м.), veche (ж.), vechi (мн. ч.). Canapea — жен. род."),
    scene("🍦", "Глагол a vrea",
          "Eu vreau o bere, iar copilul vrea o înghețată.",
          "Я хочу пиво, а ребёнок хочет мороженое.",
          "A vrea — хотеть: eu vreau, tu vrei, el/ea vrea, noi vrem, voi vreți, ei/ele vor."),
    gap("🍵", "Форма a vrea",
        "Ei ___ ceai.", "Они хотят чаю.", ["vor", "vrea", "vrem", "vreți"], "Ei/ele → vor."),
    scene("🔢", "Числа 1–19 и «сколько?»",
          "Câți copii sunt aici? — Aici sunt doisprezece copii.",
          "Сколько здесь детей? — Здесь двенадцать детей.",
          "1 unu/una, 2 doi/două, 3 trei, 4 patru, 5 cinci, 6 șase, 7 șapte, 8 opt, 9 nouă, 10 zece;\n"
          "11 unsprezece, 12 doisprezece/douăsprezece, 13 treisprezece, 14 paisprezece, 15 cincisprezece, "
          "16 șaisprezece, 17 șaptesprezece, 18 optsprezece, 19 nouăsprezece.\n"
          "Câți? — с муж. родом (câți băieți), câte? — с жен. и ср. (câte fete, câte creioane)."),
    gap("📚", "Câți или câte?",
        "___ cărți sunt pe masă?", "Сколько книг на столе?",
        ["Câte", "Câți", "Cât", "Ce"], "Carte — жен. род, поэтому câte."),
    rec("🆘", "Узнайте смысл",
        "Am nevoie de ajutorul tău.", "Мне нужна твоя помощь.",
        [("Мне нужна твоя помощь.", "🤝", True), ("Я хочу тебе помочь.", "🙋", False),
         ("Тебе нужна моя помощь.", "🫵", False), ("У меня есть твоя помощь.", "✅", False)],
        "A avea nevoie de… — нуждаться в…: am nevoie de bani, ai nevoie de cărți, are nevoie de ajutor."),
    exp("📖", "Рост фразы",
        "Un dicționar. → Am nevoie de un dicționar. → De ce ai nevoie? — Am nevoie de un dicționar nou.",
        "Словарь. → Мне нужен словарь. → Что тебе нужно? — Мне нужен новый словарь.",
        "De ce ai nevoie? — «Что тебе нужно?» (дословно: в чём у тебя нужда?)."),
    story("story_lectia_07", "Portret de bărbat, portret de femeie", "Портрет мужчины, портрет женщины", "A1", "🧑‍🎨",
          "Ascultați portretul familiei lui Victor.",
          [("Acesta este colegul meu. Numele lui este Victor Dumbravă. El este inginer.",
            "Это мой коллега. Его фамилия — Виктор Думбравэ. Он инженер.", "👷"),
           ("El este înalt și slab. Are ochi negri și păr blond.", "Он высокий и худой. У него чёрные глаза и светлые волосы.", "🧑"),
           ("Aici este casa lui. Este o casă mare și frumoasă.", "Вот его дом. Это большой и красивый дом.", "🏡"),
           ("Lângă casă este un garaj. În garaj este o mașină nouă.", "Возле дома гараж. В гараже новая машина.", "🚗"),
           ("Iată și soția lui. Ea este înaltă și frumoasă.", "А вот и его жена. Она высокая и красивая.", "👩"),
           ("Ea este o femeie harnică. Ea este profesoară.", "Она трудолюбивая женщина. Она учительница.", "👩‍🏫"),
           ("Aceștia sunt copiii lor: Radu și Mihaela.", "Это их дети: Раду и Михаэла.", "👧"),
           ("Radu are zece ani, iar Mihaela opt ani. Ei sunt elevi cuminți.",
            "Раду десять лет, а Михаэле восемь. Они послушные ученики.", "🎒"),
           ("Acum părinții sunt la serviciu, iar copiii lor la școală.", "Сейчас родители на работе, а их дети в школе.", "🏫")],
          [("Кем работает Виктор?", ["Инженером", "Врачом", "Учителем", "Журналистом"], 0, "«El este inginer»."),
           ("Как выглядит Виктор?", ["Высокий и худой, светловолосый", "Низкий и полный", "Темноволосый", "С голубыми глазами"], 0,
            "«înalt și slab… păr blond»."),
           ("Кем работает жена Виктора?", ["Учительницей", "Инженером", "Библиотекарем", "Врачом"], 0,
            "«Ea este profesoară»."),
           ("Сколько лет Михаэле?", ["Восемь", "Десять", "Семь", "Девять"], 0, "«Mihaela opt ani»: opt — 8.")]),
    proverb("N-aduce anul ce aduce ceasul.", "Не принесёт год того, что принесёт час.",
            "Всё может измениться в один миг. N-aduce = nu aduce."),
]))

# ---------------------------------------------------------------- Lecția 8
LESSONS.append(L(8, "La studii", "Учёба: глаголы I спряжения без суффикса, a sta, который час?", "A1", "🎓", [
    scene("🏛️", "Университет",
          "Universitatea este o instituție de învățământ superior.",
          "Университет — это высшее учебное заведение.",
          VOC("a asculta — слушать; a explica — объяснять; a întârzia — опаздывать; a întreba — спрашивать; "
              "a învăța — учить(ся); a repeta — повторять; a rezolva — решать; a sta — стоять, сидеть, жить; "
              "absolvent — выпускник; catedră — кафедра; examen — экзамен; exercițiu — упражнение; "
              "facultate — факультет; liceu — лицей; materie — предмет, материал; orar — расписание; "
              "oră — час, урок; sesiune — сессия; sfert — четверть; jumătate — половина; specialitate — специальность; "
              "studii — образование; azi, astăzi — сегодня; fix — ровно; mult — много; puțin — мало; "
              "spațios — просторный; cu — с; fără — без; sau — или")),
    scene("👨‍🏫", "Глаголы I спряжения",
          "Profesorul explică lecția, iar studenții ascultă.",
          "Преподаватель объясняет урок, а студенты слушают.",
          "Окончания: -, -i, -ă, -ăm, -ați, -ă.\n"
          "a asculta: ascult, asculți, ascultă, ascultăm, ascultați, ascultă;\n"
          "a învăța: învăț, înveți, învață, învățăm, învățați, învață;\n"
          "a întreba: întreb, întrebi, întreabă, întrebăm, întrebați, întreabă.\n"
          "Внимание: t + i → ți (asculți), формы 3-го лица ед. и мн. ч. совпадают."),
    gap("🎓", "Форма глагола",
        "Noi ___ la universitate.", "Мы учимся в университете.",
        ["învățăm", "învață", "înveți", "învățați"], "Noi → окончание -ăm."),
    gap("🎧", "Форма глагола",
        "Tu ___ muzică.", "Ты слушаешь музыку.",
        ["asculți", "ascult", "ascultă", "ascultați"], "Tu → -i, при этом t + i = ți: asculți."),
    scene("⏰", "A sta и a întârzia",
          "Maria stă departe, de aceea întârzie la lecție.",
          "Мария живёт далеко, поэтому опаздывает на урок.",
          "a sta: stau, stai, stă, stăm, stați, stau (стоять, сидеть, а также «жить где-то»);\n"
          "a întârzia: întârzii, întârzii, întârzie, întârziem, întârziați, întârzie."),
    gap("🍽️", "Форма a sta",
        "Ei ___ la masă.", "Они сидят за столом.", ["stau", "stă", "stăm", "stați"], "Ei/ele → stau."),
    scene("🕘", "Который час?",
          "Cât e ceasul? — Este ora nouă și jumătate.",
          "Который час? — Половина десятого (9:30).",
          "Ce oră este? / Cât e ceasul? — Который час?\n"
          "• Este ora nouă fix — ровно девять;\n• ora douăsprezece și un sfert — 12:15;\n"
          "• ora nouă și jumătate — 9:30;\n• ora optsprezece fără un sfert — 17:45;\n"
          "• ora opt și douăzeci de minute — 8:20; ora opt fără zece minute — 7:50."),
    rec("🕖", "Сколько времени?",
        "Este ora opt fără zece minute.", "Без десяти восемь.",
        [("7:50", "🕗", True), ("8:10", "🕗", False), ("8:50", "🕘", False), ("7:30", "🕢", False)],
        "fără — «без»: opt fără zece = без десяти восемь."),
    rec("🕛", "Сколько времени?",
        "E ora douăsprezece și un sfert.", "Четверть первого.",
        [("12:15", "🕛", True), ("11:45", "🕚", False), ("12:30", "🕧", False), ("12:00", "🕛", False)],
        "și un sfert — «и четверть» (+15 минут), și jumătate — +30 минут."),
    rep("🗣️", "Скажите вслух",
        "După cursuri stau la bibliotecă și repet materia.",
        "После занятий я сижу в библиотеке и повторяю материал.",
        "repet — от a repeta; e в корне меняется: tu repeți, el repetă."),
    story("story_lectia_08", "La studii", "На учёбе", "A1", "🎓",
          "Ascultați textul despre studenți.",
          [("Universitatea este o instituție de învățământ superior.", "Университет — высшее учебное заведение.", "🏛️"),
           ("Ea are multe facultăți și specialități: biologie, chimie, ziaristică.",
            "В нём много факультетов и специальностей: биология, химия, журналистика.", "🧪"),
           ("La universitate învață mulți studenți. Ei au cursuri după orar.",
            "В университете учится много студентов. У них занятия по расписанию.", "📅"),
           ("Astăzi studenții sunt într-o sală spațioasă. Ei stau la mese.",
            "Сегодня студенты в просторном зале. Они сидят за столами.", "🏫"),
           ("Profesorul întreabă cine întârzie.", "Преподаватель спрашивает, кто опаздывает.", "❓"),
           ("El explică lecția, iar studenții ascultă.", "Он объясняет урок, а студенты слушают.", "👨‍🏫"),
           ("După ore studenții sunt la bibliotecă. Ei repetă materia.",
            "После занятий студенты в библиотеке. Они повторяют материал.", "📚"),
           ("Sesiunea e aproape. Studenții au puțin timp.", "Сессия близко. У студентов мало времени.", "⏳")],
          [("Где сегодня студенты?", ["В просторном зале", "В парке", "Дома", "В столовой"], 0,
            "«într-o sală spațioasă»."),
           ("Что спрашивает преподаватель?", ["Кто опаздывает", "Кто знает урок", "Где учебник", "Который час"], 0,
            "«Profesorul întreabă cine întârzie»."),
           ("Что студенты делают после занятий?", ["Повторяют материал в библиотеке", "Идут в театр", "Спят", "Работают"], 0,
            "«După ore studenții sunt la bibliotecă. Ei repetă materia»."),
           ("Почему у студентов мало времени?", ["Скоро сессия", "Много работы", "Далеко живут", "Много занятий"], 0,
            "«Sesiunea e aproape»."), ]),
    proverb("Ai carte, ai parte.", "Есть знания — есть и удача.",
            "Carte здесь — «образование, грамотность», parte — «доля, удача»."),
]))

# ---------------------------------------------------------------- Lecția 9
LESSONS.append(L(9, "O zi la serviciu", "Рабочий день: глаголы I спряжения с суффиксом -ez, профессии", "A1", "💼", [
    scene("📰", "Знакомьтесь: Дан",
          "Prenumele meu e Dan. Lucrez la o redacție. Sunt ziarist.",
          "Меня зовут Дан. Я работаю в редакции. Я журналист.",
          VOC("a angaja — нанимать; a completa — заполнять; a concedia — увольнять; a desena — рисовать; "
              "a examina — рассматривать; a executa — выполнять; a lucra — работать; a nota — записывать; "
              "a organiza — организовывать; a schița — набрасывать (план); a semna — подписывать; "
              "a studia — изучать; a verifica — проверять; act — документ; agendă — ежедневник; "
              "anticameră — приёмная; calculator — компьютер; cerere — заявление; concurs — конкурс; "
              "conducător — руководитель; formular — бланк; muncitor — рабочий; oficiu — офис; "
              "parter — первый этаж; post — должность; secretară — секретарь; serviciu — работа; "
              "ședință — совещание; translator — переводчик; atent — внимательный; binevoitor — доброжелательный; "
              "exigent — требовательный; punctual — пунктуальный; vacant — вакантный; de unde — откуда; "
              "în calitate de — в качестве")),
    scene("✍️", "Глаголы с суффиксом -ez",
          "Șeful semnează contractul, iar secretara notează numele în agendă.",
          "Начальник подписывает договор, а секретарь записывает фамилии в ежедневник.",
          "Многие глаголы I спряжения получают суффикс -ez / -ea-:\n"
          "a semna: semnez, semnezi, semnează, semnăm, semnați, semnează;\n"
          "a studia: studiez, studiezi, studiază, studiem, studiați, studiază.\n"
          "Так же: a lucra (lucrez), a organiza, a nota, a completa, a desena, a verifica."),
    gap("🧪", "Форма глагола",
        "Eu ___ chimia la universitate.", "Я изучаю химию в университете.",
        ["studiez", "studiu", "studiază", "studiem"], "Eu → -ez: studiez."),
    gap("🏆", "Форма глагола",
        "Colegii ___ un concurs.", "Коллеги организуют конкурс.",
        ["organizează", "organizăm", "organizezi", "organiza"], "Ei (colegii) → -ează."),
    gap("📝", "Форма глагола",
        "Noi ___ contractul.", "Мы подписываем договор.",
        ["semnăm", "semnează", "semnezi", "semnați"], "Noi → -ăm, суффикс -ez во мн. ч. исчезает."),
    scene("🧑‍⚖️", "Профессия",
          "Ce este el de profesie? — Dan lucrează în calitate de avocat.",
          "Кто он по профессии? — Дан работает адвокатом.",
          "О профессии: Ce este el (de profesie)? — El este ziarist.\n"
          "Lucrează în calitate de… — работает в качестве…\nCe profesie are Dana? — Dana este bibliotecară."),
    rec("🏢", "Узнайте смысл",
        "Unde lucrează prietenul tău? — Prietenul meu lucrează la universitate.",
        "Где работает твой друг? — Мой друг работает в университете.",
        [("Где работает твой друг? — В университете.", "🏛️", True),
         ("Где учится твой друг? — В университете.", "🎓", False),
         ("Кем работает твой друг? — Преподавателем.", "👨‍🏫", False),
         ("Откуда твой друг? — Из Бухареста.", "🗺️", False)],
        "Unde? — где? Место действия: la universitate, la oficiu, în birou, în oraș."),
    rec("🧥", "Узнайте смысл",
        "De unde ai paltonul acesta elegant? — De la supermarket.",
        "Откуда у тебя это элегантное пальто? — Из супермаркета.",
        [("Откуда у тебя это пальто? — Из супермаркета.", "🛍️", True),
         ("Где твоё пальто? — В супермаркете.", "📍", False),
         ("Сколько стоит пальто? — Недорого.", "💰", False),
         ("Какое у тебя пальто? — Элегантное.", "✨", False)],
        "De unde? — откуда? Ответ с de la: de la magazin, de la bibliotecă."),
    exp("📋", "Рост фразы",
        "Un post. → Un post vacant. → Azi organizăm un concurs pentru un post vacant.",
        "Должность. → Вакантная должность. → Сегодня мы проводим конкурс на вакантную должность.",
        "pentru — «для, на»: un concurs pentru un post."),
    story("story_lectia_09", "O zi la serviciu", "Один день на работе", "A1", "💼",
          "Ascultați povestea lui Dan.",
          [("Prenumele meu e Dan. Lucrez la o redacție. Sunt ziarist.", "Меня зовут Дан. Я работаю в редакции. Я журналист.", "📰"),
           ("La ora nouă suntem la oficiu.", "В девять часов мы в офисе.", "🕘"),
           ("Oficiul nostru este pe strada Alba-Iulia 8, la parter.", "Наш офис на улице Алба-Юлия, 8, на первом этаже.", "🏢"),
           ("Șeful stă în biroul său, secretara este în anticameră.", "Начальник сидит в своём кабинете, секретарь — в приёмной.", "🚪"),
           ("Azi organizăm un concurs pentru un post vacant.", "Сегодня мы проводим конкурс на вакантную должность.", "📋"),
           ("Avem trei candidați: un băiat și două fete.", "У нас три кандидата: парень и две девушки.", "👥"),
           ("Șeful examinează documentele. Secretara notează în agendă numele lor.",
            "Начальник рассматривает документы. Секретарь записывает их фамилии в ежедневник.", "🗂️"),
           ("Eu studiez ziarul de dimineață. Colegul meu Mihai schițează un plan.",
            "Я изучаю утреннюю газету. Мой коллега Михай набрасывает план.", "✏️"),
           ("Azi avem ședință la ora zece. Noi suntem punctuali.", "Сегодня у нас совещание в десять. Мы пунктуальны.", "⏰"),
           ("După ședință, șeful angajează un coleg nou, Ion Vasilescu.",
            "После совещания начальник нанимает нового коллегу, Иона Василеску.", "🤝")],
          [("Кем работает Дан?", ["Журналистом", "Секретарём", "Начальником", "Переводчиком"], 0, "«Sunt ziarist»."),
           ("На каком этаже офис?", ["На первом", "На втором", "На третьем", "В подвале"], 0, "«la parter» — на первом этаже."),
           ("Сколько кандидатов на должность?", ["Три", "Два", "Четыре", "Один"], 0, "«Avem trei candidați»."),
           ("Во сколько совещание?", ["В десять", "В девять", "В восемь", "В двенадцать"], 0, "«ședință la ora zece»."),
           ("Что делает секретарь?", ["Записывает фамилии кандидатов", "Подписывает договор", "Рисует план", "Читает газету"], 0,
            "«Secretara notează în agendă numele lor».")]),
    proverb("Cine primăvara nu lucrează, în lipsă iernează.", "Кто весной не работает, тот зимует в нужде.",
            "primăvara — весной, iarna — зимой; a ierna — зимовать; lipsă — нехватка, нужда."),
]))
