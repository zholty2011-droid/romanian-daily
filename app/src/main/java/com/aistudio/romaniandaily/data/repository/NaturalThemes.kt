package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.NaturalLesson
import com.aistudio.romaniandaily.data.model.NaturalOption
import com.aistudio.romaniandaily.data.model.NaturalStep
import com.aistudio.romaniandaily.data.model.NaturalStepType

/** Пример фразы по теме. */
data class ThemeExample(val ro: String, val ru: String, val emoji: String = "")

/** Что показывает этап 10 в конкретный день: тема, номер урока в теме и шаги урока. */
data class NaturalThemeDay(
    val lesson: NaturalLesson,
    val baseLesson: NaturalLesson,
    val themeNumber: Int,
    val themesTotal: Int,
    val part: Int,
    val partsTotal: Int,
    /** Все фразы темы: из первого урока и дополнительные примеры. */
    val allExamples: List<ThemeExample>
) {
    val partTitleRu: String get() = NaturalThemes.PART_TITLES[(part - 1).coerceIn(0, NaturalThemes.PART_TITLES.lastIndex)]
}

/**
 * Этап 10 как большая тема: каждая тема курса длится [PARTS] дня.
 *  1-й урок — исходный урок курса целиком (сцены, действия, история);
 *  2-й урок — «Примеры из жизни»: новые фразы по теме;
 *  3-й урок — «Закрепление»: повтор фраз 1-го урока и ещё новые примеры.
 */
object NaturalThemes {
    const val PARTS = 3
    val PART_TITLES = listOf("Знакомство с темой", "Примеры из жизни", "Закрепление")
    private const val REVIEW_STEPS = 3

    fun forDay(lessons: List<NaturalLesson>, dayPos: Int): NaturalThemeDay? {
        if (lessons.isEmpty()) return null
        val cycle = lessons.size * PARTS
        val idx = ((dayPos % cycle) + cycle) % cycle
        val themeIdx = idx / PARTS
        val part = idx % PARTS + 1
        val base = lessons[themeIdx]
        val examples = examplesFor(base.topicId)
        val half = (examples.size + 1) / 2

        val steps = when {
            examples.isEmpty() || part == 1 -> base.steps
            part == 2 -> exampleSteps(base, examples, 0 until half, part)
            else -> reviewSteps(base, examples) + exampleSteps(base, examples, half until examples.size, part)
        }.ifEmpty { base.steps }

        val lessonPhrases = base.steps
            .filter { it.romanianText.isNotBlank() && it.translationRu.isNotBlank() }
            .map { ThemeExample(it.romanianText, it.translationRu, it.sceneEmoji) }
        return NaturalThemeDay(
            lesson = base.copy(steps = steps),
            baseLesson = base,
            themeNumber = themeIdx + 1,
            themesTotal = lessons.size,
            part = part,
            partsTotal = PARTS,
            allExamples = (lessonPhrases + examples).distinctBy { it.ro }
        )
    }

    fun examplesFor(topicId: String): List<ThemeExample> = examples[topicId].orEmpty()

    private fun exampleSteps(
        base: NaturalLesson,
        examples: List<ThemeExample>,
        range: IntRange,
        part: Int
    ): List<NaturalStep> {
        val pool = examples.map { it.ru }
        val cycle = if (part == 2) {
            listOf(NaturalStepType.LISTEN_SCENE, NaturalStepType.RECOGNIZE_CONTEXT, NaturalStepType.SPEAK_REPEAT, NaturalStepType.RECOGNIZE_CONTEXT)
        } else {
            listOf(NaturalStepType.RECOGNIZE_CONTEXT, NaturalStepType.SPEAK_REPEAT, NaturalStepType.RECOGNIZE_CONTEXT, NaturalStepType.LISTEN_SCENE)
        }
        return range.mapIndexed { n, i ->
            val ex = examples[i]
            val type = cycle[n % cycle.size]
            NaturalStep(
                stepId = "${base.lessonId}_p${part}_ex${i + 1}",
                type = type,
                instructionRu = when (type) {
                    NaturalStepType.LISTEN_SCENE -> "Новый пример из жизни по теме."
                    NaturalStepType.SPEAK_REPEAT -> "Повторяйте за диктором, копируя интонацию."
                    else -> "Не смотрите в перевод — попробуйте понять на слух."
                },
                sceneEmoji = ex.emoji.ifEmpty { "💬" },
                sceneTitleRu = "${PART_TITLES[part - 1]} · пример ${n + 1} из ${range.count()}",
                romanianText = ex.ro,
                translationRu = ex.ru,
                options = if (type == NaturalStepType.RECOGNIZE_CONTEXT) options(ex.ru, pool, i) else emptyList()
            )
        }
    }

    /** Повтор: 3 фразы из первого урока темы — выбрать их значение. */
    private fun reviewSteps(base: NaturalLesson, examples: List<ThemeExample>): List<NaturalStep> {
        val candidates = base.steps.filter {
            it.romanianText.isNotBlank() && it.translationRu.isNotBlank() &&
                it.type != NaturalStepType.STORY && it.type != NaturalStepType.TPR_ACTION
        }
        if (candidates.isEmpty()) return emptyList()
        val count = minOf(REVIEW_STEPS, candidates.size)
        val chosen = (0 until count).map { candidates[it * candidates.size / count] }
        val pool = base.steps.map { it.translationRu }.filter { it.isNotBlank() } + examples.map { it.ru }
        return chosen.mapIndexed { n, s ->
            NaturalStep(
                stepId = "${base.lessonId}_p3_review${n + 1}",
                type = NaturalStepType.RECOGNIZE_CONTEXT,
                instructionRu = "Эта фраза была в первом уроке темы. Помните, что она значит?",
                sceneEmoji = s.sceneEmoji,
                sceneTitleRu = "Вспомним урок 1 · ${n + 1} из $count",
                romanianText = s.romanianText,
                translationRu = s.translationRu,
                grammarNoteRu = s.grammarNoteRu,
                options = options(s.translationRu, pool, n + 7)
            )
        }
    }

    private fun options(correct: String, pool: List<String>, seed: Int): List<NaturalOption> {
        val others = pool.filter { it != correct }.distinct()
        val wrong = mutableListOf<String>()
        var k = 0
        while (wrong.size < 3 && k < others.size) {
            val cand = others[(seed * 5 + 1 + k * 3) % others.size]
            if (cand !in wrong) wrong += cand
            k++
        }
        val labels = wrong.toMutableList()
        labels.add(seed % (labels.size + 1), correct)
        return labels.mapIndexed { i, label ->
            NaturalOption(id = "opt_${i + 1}", labelRu = label, isCorrect = label == correct)
        }
    }

    private fun e(ro: String, ru: String, emoji: String) = ThemeExample(ro, ru, emoji)

    private val examples: Map<String, List<ThemeExample>> = mapOf(
        "home" to listOf(
            e("Dormitorul este mic, dar frumos.", "Спальня маленькая, но красивая.", "🛏️"),
            e("Bucătăria este lângă sufragerie.", "Кухня рядом с гостиной.", "🍳"),
            e("Baia este în dreapta.", "Ванная справа.", "🚿"),
            e("Am o soră și un frate.", "У меня есть сестра и брат.", "👨‍👩‍👧"),
            e("Bunica locuiește cu noi.", "Бабушка живёт с нами.", "👵"),
            e("Unde sunt cheile mele?", "Где мои ключи?", "🔑"),
            e("Aprinde lumina, te rog.", "Включи свет, пожалуйста.", "💡"),
            e("Închide fereastra, e frig.", "Закрой окно, холодно.", "🪟"),
            e("Stăm pe canapea și ne uităm la televizor.", "Мы сидим на диване и смотрим телевизор.", "🛋️"),
            e("Pisica doarme pe pat.", "Кошка спит на кровати.", "🐱"),
            e("Astăzi fac curat în casă.", "Сегодня я убираю дом.", "🧹"),
            e("Locuim într-un apartament cu două camere.", "Мы живём в двухкомнатной квартире.", "🏢"),
            e("Copilul se joacă în camera lui.", "Ребёнок играет в своей комнате.", "👶"),
            e("Masa este în bucătărie.", "Стол на кухне.", "🍽️"),
            e("Cine este la ușă?", "Кто там за дверью?", "🚪"),
            e("Noapte bună, dragii mei!", "Спокойной ночи, мои дорогие!", "🌙")
        ),
        "food_drinks" to listOf(
            e("O cafea cu lapte, vă rog.", "Кофе с молоком, пожалуйста.", "☕"),
            e("Vreau un ceai fără zahăr.", "Я хочу чай без сахара.", "🫖"),
            e("La micul dejun mănânc pâine cu unt.", "На завтрак я ем хлеб с маслом.", "🥐"),
            e("Fac o omletă cu brânză.", "Я делаю омлет с сыром.", "🍳"),
            e("Merele sunt foarte dulci.", "Яблоки очень сладкие.", "🍎"),
            e("Un pahar de apă plată, vă rog.", "Стакан негазированной воды, пожалуйста.", "💧"),
            e("Supa este prea fierbinte.", "Суп слишком горячий.", "🍲"),
            e("Îmi dai sarea, te rog?", "Передашь мне соль, пожалуйста?", "🧂"),
            e("Nu mai avem lapte.", "У нас закончилось молоко.", "🥛"),
            e("Mi-e foame. Ce mâncăm?", "Я голоден. Что будем есть?", "😋"),
            e("Mi-e sete, vreau un suc.", "Хочу пить, хочу сок.", "🥤"),
            e("Prăjitura este delicioasă!", "Пирожное очень вкусное!", "🍰"),
            e("Pentru mine, o salată, vă rog.", "Мне салат, пожалуйста.", "🥗"),
            e("Nu beau alcool, mulțumesc.", "Я не пью алкоголь, спасибо.", "🍷"),
            e("Nota, vă rog!", "Счёт, пожалуйста!", "🧾"),
            e("Poftă bună!", "Приятного аппетита!", "🍽️")
        ),
        "greetings_time" to listOf(
            e("Bună dimineața! Ce faceți?", "Доброе утро! Как поживаете?", "👋"),
            e("Bine, mulțumesc. Și dumneavoastră?", "Хорошо, спасибо. А вы?", "🙂"),
            e("Mă numesc Ana. Încântată!", "Меня зовут Ана. Очень приятно!", "🤝"),
            e("De unde ești? — Sunt din Spania.", "Откуда ты? — Я из Испании.", "🌍"),
            e("Cât e ceasul? — E ora trei.", "Который час? — Три часа.", "🕒"),
            e("Ne vedem la șapte și jumătate.", "Увидимся в половине восьмого.", "🕢"),
            e("Azi este luni, mâine este marți.", "Сегодня понедельник, завтра вторник.", "📅"),
            e("Câți ani ai? — Am douăzeci și cinci de ani.", "Сколько тебе лет? — Мне двадцать пять.", "🎂"),
            e("Scuzați-mă, nu înțeleg.", "Извините, я не понимаю.", "🤷"),
            e("Puteți vorbi mai rar, vă rog?", "Можете говорить медленнее, пожалуйста?", "🐢"),
            e("Bună seara! Ne vedem mâine.", "Добрый вечер! Увидимся завтра.", "🌆"),
            e("La revedere și o zi bună!", "До свидания и хорошего дня!", "👋"),
            e("Mulțumesc frumos! — Cu plăcere!", "Большое спасибо! — Пожалуйста!", "🙏"),
            e("Magazinul se deschide la ora nouă.", "Магазин открывается в девять часов.", "⏰"),
            e("În weekend nu lucrez.", "На выходных я не работаю.", "🗓️"),
            e("Îmi pare bine de cunoștință.", "Рад познакомиться.", "😊")
        ),
        "clothes_colors" to listOf(
            e("Am un tricou alb și o geacă neagră.", "У меня белая футболка и чёрная куртка.", "👕"),
            e("Rochia roșie este foarte frumoasă.", "Красное платье очень красивое.", "👗"),
            e("Pantalonii sunt prea lungi.", "Брюки слишком длинные.", "👖"),
            e("Ce mărime aveți la pantofi? — Patruzeci și doi.", "Какой у вас размер обуви? — Сорок второй.", "👟"),
            e("Ia-ți haina, afară e frig.", "Надень пальто, на улице холодно.", "🧥"),
            e("Fularul verde este al meu.", "Зелёный шарф — мой.", "🧣"),
            e("El poartă ochelari.", "Он носит очки.", "👓"),
            e("Ea are părul lung și ochii albaștri.", "У неё длинные волосы и голубые глаза.", "👱‍♀️"),
            e("Pot să probez această cămașă?", "Можно примерить эту рубашку?", "🪞"),
            e("Șosetele sunt gri.", "Носки серые.", "🧦"),
            e("Mă doare mâna.", "У меня болит рука.", "🤕"),
            e("Fratele meu este înalt și slab.", "Мой брат высокий и худой.", "🧍"),
            e("Care este culoarea ta preferată? — Albastru.", "Какой твой любимый цвет? — Синий.", "🎨"),
            e("Cât costă geaca asta?", "Сколько стоит эта куртка?", "🏷️"),
            e("Am pierdut o mănușă.", "Я потерял перчатку.", "🧤"),
            e("Cămașa este prea mică. Aveți o mărime mai mare?", "Рубашка слишком маленькая. У вас есть размер побольше?", "👔")
        ),
        "city_shopping" to listOf(
            e("Scuzați-mă, unde este stația de metrou?", "Извините, где станция метро?", "🗺️"),
            e("Mergeți drept înainte, apoi la dreapta.", "Идите прямо, потом направо.", "➡️"),
            e("Banca este vizavi de farmacie.", "Банк напротив аптеки.", "🏦"),
            e("Este departe de aici? — Nu, cinci minute pe jos.", "Это далеко отсюда? — Нет, пять минут пешком.", "📍"),
            e("Un kilogram de piept de pui, vă rog.", "Килограмм куриной грудки, пожалуйста.", "🍗"),
            e("Roșiile sunt proaspete?", "Помидоры свежие?", "🍅"),
            e("Pot să plătesc cu cardul?", "Можно оплатить картой?", "💳"),
            e("Plătesc cash.", "Я плачу наличными.", "💵"),
            e("Vreți bonul? — Da, vă rog.", "Вам нужен чек? — Да, пожалуйста.", "🧾"),
            e("Aveți o pungă?", "У вас есть пакет?", "🛍️"),
            e("Produsul acesta e la reducere?", "Этот товар со скидкой?", "🏷️"),
            e("La ce oră închideți?", "Во сколько вы закрываетесь?", "⏰"),
            e("Supermarketul e deschis non-stop.", "Супермаркет работает круглосуточно.", "🏪"),
            e("E prea scump pentru mine.", "Это слишком дорого для меня.", "💰"),
            e("Vreau să returnez acest produs.", "Я хочу вернуть этот товар.", "🔄"),
            e("Unde găsesc laptele? — La raionul trei.", "Где найти молоко? — В третьем ряду.", "🛒")
        ),
        "transport_travel" to listOf(
            e("Un bilet dus-întors până la Brașov, vă rog.", "Билет туда и обратно до Брашова, пожалуйста.", "🎫"),
            e("De la ce linie pleacă trenul?", "С какого пути отправляется поезд?", "🚆"),
            e("Trenul are o întârziere de douăzeci de minute.", "Поезд опаздывает на двадцать минут.", "⏱️"),
            e("Unde schimb metroul?", "Где мне сделать пересадку в метро?", "🚇"),
            e("Ce autobuz merge la gară?", "Какой автобус идёт до вокзала?", "🚌"),
            e("La aeroport, vă rog.", "В аэропорт, пожалуйста.", "🚕"),
            e("Bagajul meu s-a pierdut.", "Мой багаж потерялся.", "🧳"),
            e("Pașaportul, vă rog.", "Паспорт, пожалуйста.", "🛂"),
            e("Locul acesta este liber?", "Это место свободно?", "💺"),
            e("Cât durează drumul până la Cluj?", "Сколько длится дорога до Клужа?", "🗺️"),
            e("Coborâm la următoarea stație.", "Мы выходим на следующей остановке.", "🚏"),
            e("Am cumpărat biletul online.", "Я купил билет онлайн.", "📱"),
            e("Zborul a fost anulat.", "Рейс отменили.", "✈️"),
            e("Închiriez o mașină pentru trei zile.", "Я беру машину напрокат на три дня.", "🚗"),
            e("Unde este cea mai apropiată benzinărie?", "Где ближайшая заправка?", "⛽"),
            e("Am o rezervare pe numele Popescu.", "У меня бронь на имя Попеску.", "🏨")
        ),
        "daily_routine" to listOf(
            e("Mă trezesc la ora șapte.", "Я просыпаюсь в семь часов.", "⏰"),
            e("Fac duș și mă îmbrac.", "Я принимаю душ и одеваюсь.", "🚿"),
            e("Mă spăl pe dinți după micul dejun.", "Я чищу зубы после завтрака.", "🪥"),
            e("Merg la serviciu pe jos.", "Я хожу на работу пешком.", "🚶"),
            e("Lucrez de la nouă la cinci.", "Я работаю с девяти до пяти.", "💼"),
            e("La prânz mănânc un sandviș.", "На обед я ем сэндвич.", "🥪"),
            e("Mă întorc acasă seara.", "Я возвращаюсь домой вечером.", "🏠"),
            e("Gătesc cina pentru familie.", "Я готовлю ужин для семьи.", "🍝"),
            e("După cină mă uit la un film.", "После ужина я смотрю фильм.", "📺"),
            e("Înainte de culcare citesc puțin.", "Перед сном я немного читаю.", "📖"),
            e("Mă culc pe la unsprezece.", "Я ложусь спать около одиннадцати.", "😴"),
            e("Dimineața alerg în parc.", "Утром я бегаю в парке.", "🏃"),
            e("Sâmbăta facem cumpărături.", "По субботам мы ходим за покупками.", "🛒"),
            e("Duminica mă odihnesc.", "По воскресеньям я отдыхаю.", "🧺"),
            e("Sunt obosit după o zi lungă.", "Я устал после долгого дня.", "😫"),
            e("De obicei beau cafea, dar azi beau ceai.", "Обычно я пью кофе, но сегодня пью чай.", "🔁")
        ),
        "restaurant_social" to listOf(
            e("Aș dori să rezerv o masă pentru patru persoane.", "Я хотел бы забронировать столик на четверых.", "📞"),
            e("Pentru diseară, la ora opt.", "На сегодняшний вечер, на восемь часов.", "🕗"),
            e("Ne aduceți meniul, vă rog?", "Принесёте нам меню, пожалуйста?", "📋"),
            e("Ce ne recomandați?", "Что вы нам посоветуете?", "🤔"),
            e("Vreau sarmale cu mămăligă.", "Я хочу сармале с мамалыгой.", "🥘"),
            e("Este picant?", "Это острое?", "🌶️"),
            e("Friptura bine făcută, vă rog.", "Мясо хорошо прожаренное, пожалуйста.", "🥩"),
            e("Încă o bere, vă rog.", "Ещё одно пиво, пожалуйста.", "🍺"),
            e("Mâncarea a fost excelentă!", "Еда была отличной!", "😋"),
            e("Plătim separat.", "Мы платим отдельно.", "💳"),
            e("Păstrați restul.", "Сдачи не нужно.", "💶"),
            e("Vrei să vii la ziua mea sâmbătă?", "Хочешь прийти на мой день рождения в субботу?", "🎉"),
            e("Sigur, cu mare plăcere!", "Конечно, с большим удовольствием!", "✅"),
            e("Îmi pare rău, nu pot, am treabă.", "Извини, не могу, у меня дела.", "🙁"),
            e("Noroc! În sănătatea ta!", "Будем! За твоё здоровье!", "🥂"),
            e("Ce deserturi aveți?", "Какие у вас десерты?", "🍰")
        ),
        "health_services" to listOf(
            e("Am febră de ieri.", "У меня температура со вчерашнего дня.", "🤒"),
            e("Tușesc și mă doare gâtul.", "Я кашляю, и у меня болит горло.", "🤧"),
            e("Aș vrea o programare la medicul de familie.", "Я бы хотел записаться к семейному врачу.", "📅"),
            e("De când aveți aceste simptome?", "Как давно у вас эти симптомы?", "🩺"),
            e("Luați câte o pastilă de trei ori pe zi.", "Принимайте по одной таблетке три раза в день.", "💊"),
            e("Vă dau o rețetă.", "Я выпишу вам рецепт.", "📝"),
            e("Unde este cea mai apropiată farmacie?", "Где ближайшая аптека?", "🏥"),
            e("Mi-am rupt piciorul.", "Я сломал ногу.", "🦵"),
            e("Sunați la 112!", "Звоните 112!", "🚑"),
            e("Mă doare o măsea.", "У меня болит зуб.", "🦷"),
            e("Aveți ceva pentru durerea de cap?", "У вас есть что-нибудь от головной боли?", "🩹"),
            e("Sunt alergic la penicilină.", "У меня аллергия на пенициллин.", "⚠️"),
            e("Trebuie să faceți niște analize de sânge.", "Вам нужно сдать анализы крови.", "🧪"),
            e("Stați în pat câteva zile și beți multe lichide.", "Полежите несколько дней в постели и пейте много жидкости.", "🛌"),
            e("Am nevoie de un concediu medical.", "Мне нужен больничный.", "📄"),
            e("Mă simt mult mai bine acum.", "Сейчас я чувствую себя гораздо лучше.", "💪")
        ),
        "housing_rent" to listOf(
            e("Caut un apartament cu două camere de închiriat.", "Ищу двухкомнатную квартиру в аренду.", "🏠"),
            e("Cât este chiria pe lună?", "Сколько стоит аренда в месяц?", "💶"),
            e("Utilitățile sunt incluse în preț?", "Коммунальные услуги включены в цену?", "🧾"),
            e("Garanția este de o chirie.", "Залог — сумма одной месячной аренды.", "🔐"),
            e("Când putem semna contractul?", "Когда мы можем подписать договор?", "📝"),
            e("Apartamentul este mobilat?", "Квартира с мебелью?", "🛋️"),
            e("Curge robinetul din baie.", "В ванной течёт кран.", "🚰"),
            e("Nu merge centrala, nu avem apă caldă.", "Не работает котёл, у нас нет горячей воды.", "🔥"),
            e("Proprietarul trimite mâine un instalator.", "Хозяин завтра пришлёт сантехника.", "🔧"),
            e("Factura la curent a venit prea mare.", "Счёт за электричество пришёл слишком большой.", "⚡"),
            e("Se acceptă animale de companie?", "Можно с домашними животными?", "🐶"),
            e("Există loc de parcare?", "Есть парковочное место?", "🅿️"),
            e("Blocul are lift?", "В доме есть лифт?", "🏢"),
            e("Ne mutăm la sfârșitul lunii.", "Мы переезжаем в конце месяца.", "📦"),
            e("Vecinii sunt liniștiți.", "Соседи тихие.", "🤫"),
            e("Plătesc chiria până pe data de cinci.", "Я плачу аренду до пятого числа.", "📅")
        ),
        "work_office" to listOf(
            e("Am un interviu de angajare mâine.", "У меня завтра собеседование.", "💼"),
            e("Am trimis CV-ul săptămâna trecută.", "Я отправил резюме на прошлой неделе.", "📄"),
            e("Vorbiți-mi despre experiența dumneavoastră.", "Расскажите мне о вашем опыте.", "🗣️"),
            e("Programul este de la nouă la șase.", "График с девяти до шести.", "⏰"),
            e("Avem o ședință online la ora zece.", "У нас онлайн-совещание в десять.", "💻"),
            e("Îți trimit un e-mail cu detaliile.", "Я отправлю тебе письмо с подробностями.", "📧"),
            e("Termenul limită este vineri.", "Крайний срок — пятница.", "📆"),
            e("Poți să mă ajuți cu acest raport?", "Можешь помочь мне с этим отчётом?", "🙋"),
            e("Hai la o cafea în pauză!", "Пойдём выпьем кофе в перерыве!", "☕"),
            e("Îmi iau concediu în august.", "Я беру отпуск в августе.", "🏖️"),
            e("Salariul se plătește la sfârșitul lunii.", "Зарплату выплачивают в конце месяца.", "💰"),
            e("Lucrez de acasă două zile pe săptămână.", "Я работаю из дома два дня в неделю.", "🏠"),
            e("Șeful este în ședință, revine mai târziu.", "Начальник на совещании, вернётся позже.", "📞"),
            e("Am terminat proiectul la timp.", "Я закончил проект вовремя.", "✅"),
            e("Colegii mei sunt foarte prietenoși.", "Мои коллеги очень дружелюбные.", "🤝"),
            e("Semnați aici, vă rog.", "Подпишите здесь, пожалуйста.", "📋")
        ),
        "hobbies_past" to listOf(
            e("Ieri am jucat fotbal cu prietenii.", "Вчера я играл в футбол с друзьями.", "⚽"),
            e("Aseară am văzut un film foarte bun.", "Вчера вечером я посмотрел очень хороший фильм.", "🎬"),
            e("Am citit o carte despre istoria României.", "Я прочитал книгу об истории Румынии.", "📚"),
            e("Sâmbătă am mers cu bicicleta în parc.", "В субботу я катался на велосипеде в парке.", "🚴"),
            e("Am învățat să cânt la chitară.", "Я научился играть на гитаре.", "🎸"),
            e("Weekendul trecut am fost la munte.", "В прошлые выходные я был в горах.", "🏔️"),
            e("Am gătit ceva nou: ciorbă de perișoare.", "Я приготовил что-то новое: чорбу с фрикадельками.", "🍲"),
            e("Ea a pictat un tablou frumos.", "Она нарисовала красивую картину.", "🎨"),
            e("Am înotat o oră la piscină.", "Я плавал час в бассейне.", "🏊"),
            e("Am fost la un concert în aer liber.", "Я был на концерте под открытым небом.", "🎵"),
            e("Am făcut multe poze.", "Я сделал много фотографий.", "📸"),
            e("Duminică n-am făcut nimic, m-am odihnit.", "В воскресенье я ничего не делал, отдыхал.", "😴"),
            e("Ce ai făcut în weekend?", "Что ты делал на выходных?", "❓"),
            e("Am jucat jocuri de societate până târziu.", "Мы играли в настольные игры допоздна.", "🎲"),
            e("Ne-am plimbat pe malul lacului.", "Мы гуляли по берегу озера.", "🌳"),
            e("Weekendul viitor vreau să merg la teatru.", "В следующие выходные хочу пойти в театр.", "🎭")
        ),
        "experience_plans" to listOf(
            e("Deși a plouat toată ziua, excursia a fost minunată.", "Хотя весь день шёл дождь, поездка была чудесной.", "🌧️"),
            e("Am ales Delta Dunării deoarece iubesc natura.", "Я выбрал дельту Дуная, потому что люблю природу.", "🏞️"),
            e("Dacă am timp, vreau să vizitez Maramureșul.", "Если будет время, хочу съездить в Марамуреш.", "🗺️"),
            e("Plănuim să plecăm în Italia vara viitoare.", "Мы планируем поехать в Италию следующим летом.", "🎒"),
            e("N-am mai fost niciodată într-un loc atât de liniștit.", "Я никогда ещё не был в таком тихом месте.", "💭"),
            e("Cel mai mult m-a impresionat ospitalitatea oamenilor.", "Больше всего меня впечатлило гостеприимство людей.", "😮"),
            e("Îmi amintesc prima mea călătorie singur.", "Я помню своё первое путешествие в одиночку.", "📖"),
            e("Am pierdut trenul, așa că am rămas încă o noapte.", "Я опоздал на поезд, поэтому остался ещё на одну ночь.", "🚂"),
            e("Ar fi grozav să mergem cu cortul la mare.", "Было бы здорово поехать с палаткой на море.", "🏕️"),
            e("Încă nu m-am hotărât unde să merg.", "Я ещё не решил, куда поехать.", "🤔"),
            e("Cred că merită să vezi Transfăgărășanul măcar o dată.", "Думаю, Трансфэгэрэшан стоит увидеть хотя бы раз.", "💡"),
            e("Pe drum ne-am rătăcit, dar un localnic ne-a ajutat.", "По дороге мы заблудились, но местный житель нам помог.", "🧭"),
            e("Am economisit bani tot anul pentru această călătorie.", "Я копил деньги весь год на эту поездку.", "💶"),
            e("A fost o experiență pe care n-o voi uita niciodată.", "Это был опыт, который я никогда не забуду.", "✨"),
            e("Imediat ce termin proiectul, îmi iau o vacanță.", "Как только закончу проект, возьму отпуск.", "📅"),
            e("Am stat pe plajă până a răsărit soarele.", "Мы сидели на пляже, пока не взошло солнце.", "🌅")
        ),
        "culture_traditions" to listOf(
            e("De 1 Martie le oferim femeilor mărțișoare.", "1 марта мы дарим женщинам мэрцишоры.", "🌸"),
            e("De Paște ciocnim ouă roșii și spunem „Hristos a înviat!”.", "На Пасху мы бьёмся красными яйцами и говорим «Христос воскрес!».", "🥚"),
            e("De Crăciun copiii merg cu colindul.", "На Рождество дети ходят колядовать.", "🎄"),
            e("De Revelion ne strângem cu prietenii și ne uităm la artificii.", "На Новый год мы собираемся с друзьями и смотрим фейерверк.", "🎆"),
            e("Ziua Națională a României este pe 1 decembrie.", "Национальный день Румынии — 1 декабря.", "🇷🇴"),
            e("La mulți ani și multă sănătate!", "С днём рождения, крепкого здоровья!", "🎂"),
            e("Ziua numelui este la fel de importantă ca ziua de naștere.", "Именины так же важны, как день рождения.", "🕯️"),
            e("La nunțile românești se dansează hora.", "На румынских свадьбах танцуют хору.", "💒"),
            e("Țuica se servește de obicei la începutul mesei.", "Цуйку обычно подают в начале застолья.", "🥃"),
            e("Castelul Bran este legat de legenda lui Dracula.", "Замок Бран связан с легендой о Дракуле.", "🏰"),
            e("Sibiul a fost Capitală Culturală Europeană în 2007.", "Сибиу был культурной столицей Европы в 2007 году.", "🎭"),
            e("Ia este bluza tradițională românească.", "Ия — традиционная румынская блуза.", "🧶"),
            e("Bunica face cozonac în fiecare an de sărbători.", "Бабушка каждый год на праздники печёт козонак.", "🥧"),
            e("Mănăstirile pictate din Bucovina fac parte din patrimoniul UNESCO.", "Расписные монастыри Буковины входят в наследие ЮНЕСКО.", "⛪"),
            e("La petrecerile de la sat se cântă muzică populară.", "На деревенских праздниках звучит народная музыка.", "🎻"),
            e("Sărbători fericite!", "Счастливых праздников!", "🙌")
        ),
        "official_anc" to listOf(
            e("Am depus dosarul pentru cetățenie la ANC.", "Я подал документы на гражданство в ANC.", "🏛️"),
            e("Ce acte trebuie să aduc?", "Какие документы мне нужно принести?", "📑"),
            e("Actele trebuie traduse și legalizate la notar.", "Документы нужно перевести и заверить у нотариуса.", "🖋️"),
            e("Aș dori să deschid un cont bancar.", "Я хотел бы открыть банковский счёт.", "🏦"),
            e("Aveți nevoie de buletin sau de pașaport.", "Вам нужно удостоверение личности или паспорт.", "🪪"),
            e("Interviul este programat peste trei luni.", "Собеседование назначено через три месяца.", "📅"),
            e("Trebuie să cunosc imnul național și Constituția.", "Я должен знать государственный гимн и Конституцию.", "🇷🇴"),
            e("Imnul național începe cu versul „Deșteaptă-te, române!”.", "Гимн начинается со строки «Проснись, румын!».", "🎤"),
            e("Capitala României este București.", "Столица Румынии — Бухарест.", "🏙️"),
            e("Președintele este ales pentru un mandat de cinci ani.", "Президента избирают на пять лет.", "🗳️"),
            e("La final se depune jurământul de credință față de România.", "В конце приносят присягу на верность Румынии.", "📜"),
            e("Cât durează până primesc răspunsul?", "Сколько ждать ответа?", "⏳"),
            e("Am pierdut cardul și vreau să-l blochez.", "Я потерял карту и хочу её заблокировать.", "💳"),
            e("Taxa se plătește la ghișeu sau online.", "Пошлину оплачивают в окошке или онлайн.", "🧾"),
            e("Completați formularul cu majuscule.", "Заполните бланк заглавными буквами.", "📋"),
            e("Felicitări, sunteți cetățean român!", "Поздравляем, вы гражданин Румынии!", "🎉")
        ),
        "debate_b2" to listOf(
            e("Din punctul meu de vedere, munca de acasă are mai multe avantaje.", "С моей точки зрения, у удалённой работы больше преимуществ.", "💬"),
            e("Pe de o parte e comod, pe de altă parte te izolează.", "С одной стороны, это удобно, с другой — изолирует.", "⚖️"),
            e("Nu sunt de acord cu tine în privința asta.", "Я не согласен с тобой в этом вопросе.", "🤨"),
            e("Ai dreptate până la un punct.", "Ты прав, но лишь отчасти.", "👍"),
            e("Dacă aș avea mai mult timp, aș învăța și alte limbi.", "Если бы у меня было больше времени, я бы выучил и другие языки.", "🔮"),
            e("Ar trebui să protejăm mediul mai mult decât o facem acum.", "Нам стоило бы защищать природу больше, чем сейчас.", "🌍"),
            e("Studiile arată că orașele mari devin tot mai scumpe.", "Исследования показывают, что большие города становятся всё дороже.", "📊"),
            e("Asta e o sabie cu două tăișuri.", "Это палка о двух концах.", "🗡️"),
            e("Nu te grăbi, graba strică treaba.", "Не спеши: поспешишь — людей насмешишь.", "🐢"),
            e("Să găsim un compromis care să convină tuturor.", "Давайте найдём компромисс, который устроит всех.", "🤝"),
            e("Trebuie să recunosc că m-ai convins.", "Должен признать, ты меня убедил.", "❗"),
            e("Problema nu e lipsa banilor, ci felul în care sunt cheltuiți.", "Проблема не в нехватке денег, а в том, как их тратят.", "🎯"),
            e("Cu alte cuvinte, totul depinde de context.", "Другими словами, всё зависит от контекста.", "💡"),
            e("Se spune că tinerii citesc din ce în ce mai puțin.", "Говорят, что молодёжь читает всё меньше и меньше.", "🗞️"),
            e("Oricum ar fi, merită să încercăm.", "Как бы то ни было, стоит попробовать.", "😌"),
            e("În concluzie, ambele variante au argumente solide.", "В заключение: у обоих вариантов есть веские аргументы.", "🧩")
        )
    )
}
