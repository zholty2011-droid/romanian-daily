package com.aistudio.romaniandaily.data.repository

import com.aistudio.romaniandaily.data.model.*

object NaturalRoleplayData {

    val scenarios: List<RoleplayScenario> = listOf(
        RoleplayScenario(
            scenarioId = "rp_cafe",
            titleRu = "Заказ в кофейне",
            titleRo = "La cafenea",
            level = CefrLevel.A0,
            emoji = "☕",
            settingRu = "Вы в уютной кофейне в Бухаресте. Задача — вежливо поздороваться, заказать напиток, попросить воду и оплатить.",
            turns = listOf(
                RoleplayTurn(
                    turnId = "rp_cafe_1",
                    partnerRo = "Bună dimineața! Cu ce vă pot servi astăzi?",
                    partnerRu = "Доброе утро! Чем могу вам помочь сегодня?",
                    goalRu = "Поздоровайтесь и вежливо закажите большой кофе с молоком.",
                    targetReplyRo = "Bună dimineața! Aș dori o cafea mare cu lapte, vă rog.",
                    targetReplyRu = "Доброе утро! Я бы хотел(а) большой кофе с молоком, пожалуйста.",
                    wordChunks = listOf("Bună dimineața!", "Aș dori", "o cafea mare", "cu lapte,", "vă rog."),
                    alternativesRo = listOf(
                        "Vreau o cafea cu lapte, vă rog.",
                        "Îmi dați o cafea mare cu lapte?"
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Bună dimineața! Aș dori o cafea mare cu lapte, vă rog.",
                            translationRu = "Доброе утро! Я бы хотел(а) большой кофе с молоком, пожалуйста.",
                            isNaturalBest = true,
                            feedbackRu = "Идеально! «Aș dori...» — самая естественная и вежливая форма заказа."
                        ),
                        RoleplayResponseOption(
                            romanian = "Dă-mi o cafea acum.",
                            translationRu = "Дай мне кофе сейчас.",
                            isNaturalBest = false,
                            feedbackRu = "Звучит слишком резко: в румынской кофейне к незнакомым обращаются на «vă rog» и «aș dori»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Unde este gara, vă rog?",
                            translationRu = "Где находится вокзал, пожалуйста?",
                            isNaturalBest = false,
                            feedbackRu = "Фраза вежливая, но не подходит по смыслу заказа в кофейне."
                        )
                    ),
                    culturalTipRu = "В Румынии конструкция «Aș dori...» (я бы хотел) звучит мягче и естественнее, чем прямое «Vreau...»."
                ),
                RoleplayTurn(
                    turnId = "rp_cafe_2",
                    partnerRo = "Cu siguranță! Aici sau la pachet?",
                    partnerRu = "Конечно! Здесь или с собой?",
                    goalRu = "Ответьте, что останетесь здесь, и попросите стакан негазированной воды.",
                    targetReplyRo = "Aici, vă rog. Și un pahar cu apă plată.",
                    targetReplyRu = "Здесь, пожалуйста. И стакан воды без газа.",
                    wordChunks = listOf("Aici,", "vă rog.", "Și un pahar", "cu apă plată."),
                    alternativesRo = listOf(
                        "Beau aici. Îmi aduceți și o apă plată?",
                        "Pentru aici, plus o apă plată."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Aici, vă rog. Și un pahar cu apă plată.",
                            translationRu = "Здесь, пожалуйста. И стакан воды без газа.",
                            isNaturalBest = true,
                            feedbackRu = "Отлично! В Румынии важно уточнять: «apă plată» (без газа) или «apă minerală» (с газом)."
                        ),
                        RoleplayResponseOption(
                            romanian = "La pachet, dar stau la masă.",
                            translationRu = "С собой, но я сяду за столик.",
                            isNaturalBest = false,
                            feedbackRu = "Противоречие: если остаётесь в кафе — говорите «Aici»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu vreau să mănânc nimic.",
                            translationRu = "Я не хочу ничего есть.",
                            isNaturalBest = false,
                            feedbackRu = "Бариста спрашивал о напитке здесь или с собой, а не о еде."
                        )
                    ),
                    culturalTipRu = "«La pachet» буквально значит «в упаковку», так в Румынии говорят «с собой»."
                ),
                RoleplayTurn(
                    turnId = "rp_cafe_3",
                    partnerRo = "Imediat! Doriți și ceva dulce lângă cafea?",
                    partnerRu = "Сейчас сделаю! Хотите что-нибудь сладкое к кофе?",
                    goalRu = "Вежливо откажитесь и поблагодарите.",
                    targetReplyRo = "Nu, mulțumesc, doar cafeaua și apa.",
                    targetReplyRu = "Нет, спасибо, только кофе и воду.",
                    wordChunks = listOf("Nu, mulțumesc,", "doar cafeaua", "și apa."),
                    alternativesRo = listOf(
                        "Astăzi nu, mulțumesc frumos.",
                        "Nu e nevoie, mulțumesc."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Nu, mulțumesc, doar cafeaua și apa.",
                            translationRu = "Нет, спасибо, только кофе и воду.",
                            isNaturalBest = true,
                            feedbackRu = "Замечательно! Артикли -a в конце («cafeaua», «apa») обозначают конкретный заказ."
                        ),
                        RoleplayResponseOption(
                            romanian = "Da, nu vreau nimic.",
                            translationRu = "Да, ничего не хочу.",
                            isNaturalBest = false,
                            feedbackRu = "Если отказываетесь, начинайте чётко с «Nu, mulțumesc»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Cât costă biletul?",
                            translationRu = "Сколько стоит билет?",
                            isNaturalBest = false,
                            feedbackRu = "Здесь речь о десерте в кофейне, а не о билете."
                        )
                    ),
                    culturalTipRu = "Обратите внимание на определённый артикль на конце: cafea → cafeaua, apă → apa."
                ),
                RoleplayTurn(
                    turnId = "rp_cafe_4",
                    partnerRo = "Poftiți! Totalul este douăzeci și doi de lei.",
                    partnerRu = "Пожалуйста (угощайтесь)! Итого двадцать два лея.",
                    goalRu = "Спросите, можно ли оплатить картой, и поблагодарите.",
                    targetReplyRo = "Pot plăti cu cardul? Mulțumesc frumos!",
                    targetReplyRu = "Могу ли я оплатить картой? Большое спасибо!",
                    wordChunks = listOf("Pot plăti", "cu cardul?", "Mulțumesc", "frumos!"),
                    alternativesRo = listOf(
                        "Primiți plata cu cardul?",
                        "Cu cardul, vă rog. O zi bună!"
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Pot plăti cu cardul? Mulțumesc frumos!",
                            translationRu = "Могу ли я оплатить картой? Большое спасибо!",
                            isNaturalBest = true,
                            feedbackRu = "Безупречно! Короткая и живая фраза для любой кассы."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu am card, am pantofi.",
                            translationRu = "У меня нет карты, у меня есть туфли.",
                            isNaturalBest = false,
                            feedbackRu = "Слово «pantofi» (туфли) здесь не подходит."
                        ),
                        RoleplayResponseOption(
                            romanian = "Unde locuiți?",
                            translationRu = "Где вы живёте?",
                            isNaturalBest = false,
                            feedbackRu = "На кассе достаточно спросить про оплату картой («cu cardul») или наличными («cash / numerar»)."
                        )
                    ),
                    culturalTipRu = "«Poftiți!» используется при подаче еды, сдачи или приглашении войти — аналог «Пожалуйста, возьмите / проходите»."
                )
            )
        ),
        RoleplayScenario(
            scenarioId = "rp_market",
            titleRu = "Покупки на рынке",
            titleRo = "La piață",
            level = CefrLevel.A1,
            emoji = "🧺",
            settingRu = "Вы на фермерском рынке (piața agroalimentară). Нужно узнать цену, выбрать свежие овощи и рассчитаться.",
            turns = listOf(
                RoleplayTurn(
                    turnId = "rp_market_1",
                    partnerRo = "Bună ziua! Avem roșii foarte dulci astăzi!",
                    partnerRu = "Добрый день! У нас сегодня очень сладкие помидоры!",
                    goalRu = "Поздоровайтесь и спросите, сколько стоит один килограмм помидоров.",
                    targetReplyRo = "Bună ziua! Cât costă un kilogram de roșii?",
                    targetReplyRu = "Добрый день! Сколько стоит килограмм помидоров?",
                    wordChunks = listOf("Bună ziua!", "Cât costă", "un kilogram", "de roșii?"),
                    alternativesRo = listOf(
                        "Bună! Cu cât dați kilogramul de roșii?",
                        "Ce preț au roșiile?"
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Bună ziua! Cât costă un kilogram de roșii?",
                            translationRu = "Добрый день! Сколько стоит килограмм помидоров?",
                            isNaturalBest = true,
                            feedbackRu = "Точно! После меры веса всегда ставится предлог «de»: un kilogram de roșii."
                        ),
                        RoleplayResponseOption(
                            romanian = "Cât este ceasul acum?",
                            translationRu = "Который сейчас час?",
                            isNaturalBest = false,
                            feedbackRu = "Вы спросили время вместо цены («Cât costă»)."
                        ),
                        RoleplayResponseOption(
                            romanian = "Roșiile sunt albastre.",
                            translationRu = "Помидоры синие.",
                            isNaturalBest = false,
                            feedbackRu = "Фраза грамматически верна, но не решает задачу покупки."
                        )
                    ),
                    culturalTipRu = "Связка «de» обязательна между мерой и продуктом: un kilogram de mere, o sticlă de apă."
                ),
                RoleplayTurn(
                    turnId = "rp_market_2",
                    partnerRo = "Zece lei kilogramul, sunt din grădină!",
                    partnerRu = "Десять леев килограмм, они прямо с грядки!",
                    goalRu = "Попросите взвесить два килограмма и спросите, есть ли свежий сыр.",
                    targetReplyRo = "Dați-mi două kilograme, vă rog. Aveți și brânză proaspătă?",
                    targetReplyRu = "Дайте мне два килограмма, пожалуйста. А свежий сыр у вас есть?",
                    wordChunks = listOf("Dați-mi", "două kilograme,", "vă rog.", "Aveți și brânză proaspătă?"),
                    alternativesRo = listOf(
                        "Vreau două kilograme de roșii și puțină brânză.",
                        "Puneți-mi două kilograme, vă rog."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Dați-mi două kilograme, vă rog. Aveți și brânză proaspătă?",
                            translationRu = "Дайте мне два килограмма, пожалуйста. А свежий сыр у вас есть?",
                            isNaturalBest = true,
                            feedbackRu = "Молодец! Слово «kilogram» в множественном числе среднего рода: două kilograme."
                        ),
                        RoleplayResponseOption(
                            romanian = "Doi kilograme, vă rog.",
                            translationRu = "Два килограмма (ошибка в роде).",
                            isNaturalBest = false,
                            feedbackRu = "«Kilogram» — среднего рода, поэтому с двойкой правильно «două kilograme», а не «doi»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu am nevoie de casă.",
                            translationRu = "Мне не нужен дом.",
                            isNaturalBest = false,
                            feedbackRu = "Не подходит по ситуации на рынке."
                        )
                    ),
                    culturalTipRu = "Средний род в румынском: 1 = un kilogram (как мужской), 2+ = două kilograme (как женский)."
                ),
                RoleplayTurn(
                    turnId = "rp_market_3",
                    partnerRo = "Da, am telemea proaspătă. Doriți să gustați?",
                    partnerRu = "Да, есть свежая брынза (телемя). Хотите попробовать?",
                    goalRu = "С удовольствием согласитесь попробовать кусочек.",
                    targetReplyRo = "Da, cu plăcere! O bucățică mică, vă rog.",
                    targetReplyRu = "Да, с удовольствием! Маленький кусочек, пожалуйста.",
                    wordChunks = listOf("Da,", "cu plăcere!", "O bucățică mică,", "vă rog."),
                    alternativesRo = listOf(
                        "Sigur, mulțumesc mult!",
                        "Da, vreau să gust puțin."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Da, cu plăcere! O bucățică mică, vă rog.",
                            translationRu = "Да, с удовольствием! Маленький кусочек, пожалуйста.",
                            isNaturalBest = true,
                            feedbackRu = "Очень естественно! «Cu plăcere» (с удовольствием) часто звучит на рынках."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu înțeleg trenul.",
                            translationRu = "Я не понимаю поезд.",
                            isNaturalBest = false,
                            feedbackRu = "Не относится к дегустации сыра."
                        ),
                        RoleplayResponseOption(
                            romanian = "Sunt la farmacie.",
                            translationRu = "Я в аптеке.",
                            isNaturalBest = false,
                            feedbackRu = "Вы находитесь на рынке, а не в аптеке."
                        )
                    ),
                    culturalTipRu = "Телемя (telemea) — традиционный румынский рассольный сыр, на рынке его почти всегда дают попробовать."
                )
            )
        ),
        RoleplayScenario(
            scenarioId = "rp_station",
            titleRu = "На вокзале (Gara de Nord)",
            titleRo = "La gară",
            level = CefrLevel.A1,
            emoji = "🚆",
            settingRu = "Вы покупаете билет на поезд в Брашов и уточняете время отправления и путь.",
            turns = listOf(
                RoleplayTurn(
                    turnId = "rp_station_1",
                    partnerRo = "Bună ziua! Unde doriți să călătoriți?",
                    partnerRu = "Добрый день! Куда вы хотите поехать?",
                    goalRu = "Скажите, что нужен один билет туда и обратно до Брашова.",
                    targetReplyRo = "Un bilet dus-întors până la Brașov, vă rog.",
                    targetReplyRu = "Один билет туда и обратно до Брашова, пожалуйста.",
                    wordChunks = listOf("Un bilet", "dus-întors", "până la Brașov,", "vă rog."),
                    alternativesRo = listOf(
                        "Aș dori un bilet la Brașov, dus și întors.",
                        "Un bilet dus-întors pentru Brașov."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Un bilet dus-întors până la Brașov, vă rog.",
                            translationRu = "Один билет туда и обратно до Брашова, пожалуйста.",
                            isNaturalBest = true,
                            feedbackRu = "Супер! «Dus-întors» — стандартное выражение для билета туда и обратно."
                        ),
                        RoleplayResponseOption(
                            romanian = "Un bilet numai aici, vă rog.",
                            translationRu = "Один билет только здесь.",
                            isNaturalBest = false,
                            feedbackRu = "Для поездки в одну сторону говорят «numai dus», а туда-обратно — «dus-întors»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Când vine medicul?",
                            translationRu = "Когда придёт врач?",
                            isNaturalBest = false,
                            feedbackRu = "В кассе вокзала спрашивают о поезде и билетах."
                        )
                    ),
                    culturalTipRu = "Полезная пара: «doar dus» (в одну сторону) и «dus-întors» (туда и обратно)."
                ),
                RoleplayTurn(
                    turnId = "rp_station_2",
                    partnerRo = "Următorul tren pleacă la ora paisprezece și zece.",
                    partnerRu = "Следующий поезд отправляется в 14:10.",
                    goalRu = "Уточните, с какого пути отправляется поезд и есть ли опоздание.",
                    targetReplyRo = "De la ce peron pleacă și dacă are întârziere?",
                    targetReplyRu = "С какой платформы он отправляется и нет ли опоздания?",
                    wordChunks = listOf("De la ce peron", "pleacă", "și dacă are", "întârziere?"),
                    alternativesRo = listOf(
                        "La ce linie este trenul?",
                        "Trenul pleacă la timp? De la ce peron?"
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "De la ce peron pleacă și dacă are întârziere?",
                            translationRu = "С какой платформы он отправляется и нет ли опоздания?",
                            isNaturalBest = true,
                            feedbackRu = "Отлично! На вокзале ключевые слова: «peron» (платформа), «linie» (путь), «întârziere» (задержка)."
                        ),
                        RoleplayResponseOption(
                            romanian = "De ce dormiți aici?",
                            translationRu = "Почему вы здесь спите?",
                            isNaturalBest = false,
                            feedbackRu = "Это не вопрос про платформу и расписание."
                        ),
                        RoleplayResponseOption(
                            romanian = "Unde pot cumpăra mere?",
                            translationRu = "Где я могу купить яблоки?",
                            isNaturalBest = false,
                            feedbackRu = "Сейчас важно узнать платформу отправления поезда."
                        )
                    ),
                    culturalTipRu = "На табло вокзала (CFR) часто пишут «Linia» (номер пути) и «Întârziere» (задержка в минутах)."
                ),
                RoleplayTurn(
                    turnId = "rp_station_3",
                    partnerRo = "Pleacă de la linia cinci, fără întârziere. Drum bun!",
                    partnerRu = "Отправляется с пятого пути, без задержки. Счастливого пути!",
                    goalRu = "Поблагодарите и попрощайтесь.",
                    targetReplyRo = "Vă mulțumesc foarte mult! O zi frumoasă!",
                    targetReplyRu = "Большое вам спасибо! Хорошего дня!",
                    wordChunks = listOf("Vă mulțumesc", "foarte mult!", "O zi", "frumoasă!"),
                    alternativesRo = listOf(
                        "Mulțumesc, la revedere!",
                        "Mulțumesc frumos, să aveți o zi bună!"
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Vă mulțumesc foarte mult! O zi frumoasă!",
                            translationRu = "Большое вам спасибо! Хорошего дня!",
                            isNaturalBest = true,
                            feedbackRu = "Прекрасно! Очень вежливое и тёплое завершение разговора."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu este corect.",
                            translationRu = "Это неправильно.",
                            isNaturalBest = false,
                            feedbackRu = "В ответ на «Drum bun!» (счастливого пути) естественно поблагодарить."
                        ),
                        RoleplayResponseOption(
                            romanian = "Mai vreau o supă.",
                            translationRu = "Хочу ещё один суп.",
                            isNaturalBest = false,
                            feedbackRu = "Не подходит для завершения диалога на вокзале."
                        )
                    ),
                    culturalTipRu = "«Drum bun!» — классическое пожелание счастливой дороги."
                )
            )
        ),
        RoleplayScenario(
            scenarioId = "rp_pharmacy",
            titleRu = "В аптеке",
            titleRo = "La farmacie",
            level = CefrLevel.A2,
            emoji = "💊",
            settingRu = "У вас заболела голова и першит горло. Объясните симптомы фармацевту и уточните дозировку.",
            turns = listOf(
                RoleplayTurn(
                    turnId = "rp_pharm_1",
                    partnerRo = "Bună ziua! Cu ce vă pot ajuta?",
                    partnerRu = "Добрый день! Чем могу вам помочь?",
                    goalRu = "Скажите, что у вас болит голова и горло, и попросите что-нибудь эффективное.",
                    targetReplyRo = "Mă doare capul și am dureri în gât. Ce îmi recomandați?",
                    targetReplyRu = "У меня болит голова и болит горло. Что вы мне порекомендуете?",
                    wordChunks = listOf("Mă doare capul", "și am dureri în gât.", "Ce îmi", "recomandați?"),
                    alternativesRo = listOf(
                        "Am durere de cap și de gât de ieri.",
                        "Aveți ceva pentru durere de cap și gât?"
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Mă doare capul și am dureri în gât. Ce îmi recomandați?",
                            translationRu = "У меня болит голова и болит горло. Что вы мне порекомендуете?",
                            isNaturalBest = true,
                            feedbackRu = "Отлично! Конструкция «Mă doare...» (ед. число) / «Mă dor...» (мн. число) — базовая для жалоб."
                        ),
                        RoleplayResponseOption(
                            romanian = "Eu doare capul acum.",
                            translationRu = "Грамматическая ошибка с местоимением.",
                            isNaturalBest = false,
                            feedbackRu = "С глаголом «a durea» нужно винительное местоимение: «Mă doare capul» (меня болит голова)."
                        ),
                        RoleplayResponseOption(
                            romanian = "Vreau o cameră cu vedere la mare.",
                            translationRu = "Хочу номер с видом на море.",
                            isNaturalBest = false,
                            feedbackRu = "Это фраза для отеля, а не для аптеки."
                        )
                    ),
                    culturalTipRu = "В Румынии фармацевты (farmacist) часто консультируют по лёгким симптомам без рецепта."
                ),
                RoleplayTurn(
                    turnId = "rp_pharm_2",
                    partnerRo = "Aveți febră sau alergie la vreun medicament?",
                    partnerRu = "У вас есть температура или аллергия на какое-либо лекарство?",
                    goalRu = "Скажите, что температуры нет и аллергий тоже нет.",
                    targetReplyRo = "Nu am febră și nu am nicio alergie.",
                    targetReplyRu = "У меня нет температуры и нет никакой аллергии.",
                    wordChunks = listOf("Nu am febră", "și nu am", "nicio alergie."),
                    alternativesRo = listOf(
                        "Fără febră și nu sunt alergic la nimic.",
                        "Nu, nu am nici febră, nici alergii."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Nu am febră și nu am nicio alergie.",
                            translationRu = "У меня нет температуры и нет никакой аллергии.",
                            isNaturalBest = true,
                            feedbackRu = "Точно! В румынском двойное отрицание обязательно: «NU am NICIO alergie»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Am nicio alergie.",
                            translationRu = "Не хватает частицы «nu» перед глаголом.",
                            isNaturalBest = false,
                            feedbackRu = "При использовании «nicio / niciun» перед глаголом всегда ставится «nu»: «Nu am nicio...»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Trenul are întârziere.",
                            translationRu = "Поезд опаздывает.",
                            isNaturalBest = false,
                            feedbackRu = "Фармацевт спрашивал про температуру и аллергию."
                        )
                    ),
                    culturalTipRu = "Двойное отрицание (nu ... nimic / nicio / niciodată) — строгое правило румынского языка."
                ),
                RoleplayTurn(
                    turnId = "rp_pharm_3",
                    partnerRo = "Vă recomand aceste comprimate și un spray de gât.",
                    partnerRu = "Рекомендую эти таблетки и спрей для горла.",
                    goalRu = "Спросите, сколько таблеток нужно принимать в день — до или после еды.",
                    targetReplyRo = "Câte comprimate trebuie să iau pe zi, înainte sau după masă?",
                    targetReplyRu = "Сколько таблеток мне принимать в день, до или после еды?",
                    wordChunks = listOf("Câte comprimate", "trebuie să iau pe zi,", "înainte sau", "după masă?"),
                    alternativesRo = listOf(
                        "Cum se iau aceste pastile? După mâncare?",
                        "De câte ori pe zi le iau?"
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Câte comprimate trebuie să iau pe zi, înainte sau după masă?",
                            translationRu = "Сколько таблеток мне принимать в день, до или после еды?",
                            isNaturalBest = true,
                            feedbackRu = "Превосходно! Очень точный и полезный практический вопрос."
                        ),
                        RoleplayResponseOption(
                            romanian = "Unde este masa dumneavoastră?",
                            translationRu = "Где ваш стол?",
                            isNaturalBest = false,
                            feedbackRu = "«Masă» значит и «стол», и «приём пищи», но в контексте лекарств говорят «înainte/după masă»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Aștept autobuzul 7.",
                            translationRu = "Жду автобус 7.",
                            isNaturalBest = false,
                            feedbackRu = "Не подходит по теме дозировки лекарства."
                        )
                    ),
                    culturalTipRu = "Сослагательное наклонение «trebuie să iau» (мне нужно принять) — одна из главных конструкций уровня A2."
                )
            )
        ),
        RoleplayScenario(
            scenarioId = "rp_apartment",
            titleRu = "Аренда квартиры",
            titleRo = "Închirierea unui apartament",
            level = CefrLevel.B1,
            emoji = "🏠",
            settingRu = "Вы звоните или встречаетесь с владельцем квартиры в Клуже: обсуждаете коммунальные, залог и договор.",
            turns = listOf(
                RoleplayTurn(
                    turnId = "rp_apt_1",
                    partnerRo = "Apartamentul are două camere și este complet mobilat.",
                    partnerRu = "В квартире две комнаты, и она полностью меблирована.",
                    goalRu = "Спросите, включены ли коммунальные услуги в стоимость аренды и какова цена зимой.",
                    targetReplyRo = "Utilitățile sunt incluse în chirie sau se plătesc separat?",
                    targetReplyRu = "Коммунальные услуги включены в аренду или оплачиваются отдельно?",
                    wordChunks = listOf("Utilitățile", "sunt incluse în chirie", "sau se plătesc", "separat?"),
                    alternativesRo = listOf(
                        "Cât costă întreținerea pe lună iarna?",
                        "Prețul include și cheltuielile cu utilitățile?"
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Utilitățile sunt incluse în chirie sau se plătesc separat?",
                            translationRu = "Коммунальные услуги включены в аренду или оплачиваются отдельно?",
                            isNaturalBest = true,
                            feedbackRu = "Блестяще! Именно так формулируют вопрос на румынском рынке аренды."
                        ),
                        RoleplayResponseOption(
                            romanian = "Câte camere are autobuzul?",
                            translationRu = "Сколько комнат в автобусе?",
                            isNaturalBest = false,
                            feedbackRu = "Бессмысленно для разговора об аренде."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu am fost niciodată la mare.",
                            translationRu = "Я никогда не был на море.",
                            isNaturalBest = false,
                            feedbackRu = "Не отвечает на вопрос о квартире."
                        )
                    ),
                    culturalTipRu = "В Румынии в объявлениях часто делят: «chirie» (аренда) + «întreținere» (содержание дома) + «utilități» (свет, газ, вода)."
                ),
                RoleplayTurn(
                    turnId = "rp_apt_2",
                    partnerRo = "Se plătesc separat. Avem nevoie și de o garanție de o lună.",
                    partnerRu = "Оплачиваются отдельно. Также нужен залог за один месяц.",
                    goalRu = "Уточните, заключаете ли вы официальный договор, регистрируемый в налоговой (ANAF).",
                    targetReplyRo = "Înțeleg. Putem semna un contract oficial înregistrat la ANAF?",
                    targetReplyRu = "Понимаю. Можем ли мы подписать официальный договор с регистрацией в ANAF?",
                    wordChunks = listOf("Înțeleg.", "Putem semna", "un contract oficial", "înregistrat la ANAF?"),
                    alternativesRo = listOf(
                        "Contractul de închiriere va fi oficial?",
                        "Am nevoie de contract înregistrat pentru documente."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Înțeleg. Putem semna un contract oficial înregistrat la ANAF?",
                            translationRu = "Понимаю. Можем ли мы подписать официальный договор с регистрацией в ANAF?",
                            isNaturalBest = true,
                            feedbackRu = "Отлично! Для ВНЖ и официальных документов в Румынии важно упоминать контракт в ANAF."
                        ),
                        RoleplayResponseOption(
                            romanian = "Contractul este o cafea bună.",
                            translationRu = "Договор — это хороший кофе.",
                            isNaturalBest = false,
                            feedbackRu = "Неуместная шутка на деловой встрече."
                        ),
                        RoleplayResponseOption(
                            romanian = "Garanția doare capul.",
                            translationRu = "Неправильное согласование.",
                            isNaturalBest = false,
                            feedbackRu = "Здесь важно спокойно обсудить договор («contract de închiriere»)."
                        )
                    ),
                    culturalTipRu = "Регистрация договора аренды в ANAF защищает права обоих сторон и нужна для прописки (flotant / reședință)."
                )
            )
        ),
        RoleplayScenario(
            scenarioId = "rp_office",
            titleRu = "Обсуждение задач на работе",
            titleRo = "Ședința de echipă",
            level = CefrLevel.B1,
            emoji = "💼",
            settingRu = "Коллега просит вас подготовить отчёт сегодня, но вы загружены другими задачами. Договоритесь о сроках вежливо.",
            turns = listOf(
                RoleplayTurn(
                    turnId = "rp_office_1",
                    partnerRo = "Crezi că putem trimite raportul final până la ora cinci?",
                    partnerRu = "Думаешь, мы сможем отправить финальный отчёт до пяти часов?",
                    goalRu = "Вежливо объясните, что сегодня плотный график, и предложите отправить черновик сегодня, а финал завтра утром.",
                    targetReplyRo = "Astăzi am câteva ședințe, dar pot trimite o variantă preliminară diseară și raportul final mâine dimineață.",
                    targetReplyRu = "Сегодня у меня несколько встреч, но я могу прислать черновик вечером, а финальный отчёт завтра утром.",
                    wordChunks = listOf("Astăzi am câteva ședințe,", "dar pot trimite", "o variantă preliminară diseară", "și raportul final mâine dimineață."),
                    alternativesRo = listOf(
                        "Este destul de strâns termenul. Mâine la prima oră ar fi în regulă?",
                        "Prefer să verific datele atent și să îl trimit mâine dimineață."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Astăzi am câteva ședințe, dar pot trimite o variantă preliminară diseară și raportul final mâine dimineață.",
                            translationRu = "Сегодня у меня несколько встреч, но могу отправить черновик вечером и финал завтра утром.",
                            isNaturalBest = true,
                            feedbackRu = "Профессионально и конструктивно! Предложение компромисса звучит отлично."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu fac nimic astăzi, sunt obosit.",
                            translationRu = "Я сегодня ничего не делаю, устал.",
                            isNaturalBest = false,
                            feedbackRu = "Для рабочей коммуникации лучше предложить конкретный альтернативный срок."
                        ),
                        RoleplayResponseOption(
                            romanian = "Unde este gara de nord?",
                            translationRu = "Где Северный вокзал?",
                            isNaturalBest = false,
                            feedbackRu = "Вопрос не связан с проектом."
                        )
                    ),
                    culturalTipRu = "На рабочем румынском «mâine la prima oră» (завтра с самого утра) — очень популярная деловая фраза."
                ),
                RoleplayTurn(
                    turnId = "rp_office_2",
                    partnerRo = "Perfect, atunci ne auzim mâine la nouă să revizuim cifrele.",
                    partnerRu = "Отлично, тогда созвонимся/спишемся завтра в девять, чтобы перепроверить цифры.",
                    goalRu = "Подтвердите договорённость и скажите, что пришлёте приглашение в календарь.",
                    targetReplyRo = "De acord! Trimit imediat invitația în calendar pentru mâine la nouă.",
                    targetReplyRu = "Договорились! Сейчас отправлю приглашение в календарь на завтра на девять.",
                    wordChunks = listOf("De acord!", "Trimit imediat", "invitația în calendar", "pentru mâine la nouă."),
                    alternativesRo = listOf(
                        "Sigur, ne auzim mâine dimineață la ora nouă.",
                        "Bine, pun ședința în calendar."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "De acord! Trimit imediat invitația în calendar pentru mâine la nouă.",
                            translationRu = "Договорились! Сейчас отправлю приглашение в календарь на завтра на девять.",
                            isNaturalBest = true,
                            feedbackRu = "Точно в цель! «Ne auzim» буквально «услышимся» — естественный аналог «свяжемся»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu știu ce este ora nouă.",
                            translationRu = "Я не знаю, что такое девять часов.",
                            isNaturalBest = false,
                            feedbackRu = "Лучше чётко подтвердить встречу: «De acord!»."
                        ),
                        RoleplayResponseOption(
                            romanian = "Vreau un bilet dus-întors.",
                            translationRu = "Хочу билет туда и обратно.",
                            isNaturalBest = false,
                            feedbackRu = "Не относится к рабочему созвону."
                        )
                    ),
                    culturalTipRu = "«Ne auzim!» в повседневной и деловой речи Румынии часто заменяет сухое «Vom comunica»."
                )
            )
        ),
        RoleplayScenario(
            scenarioId = "rp_anc",
            titleRu = "Собеседование ANC (Гражданство)",
            titleRo = "Interviul pentru cetățenie",
            level = CefrLevel.B2,
            emoji = "🇷🇴",
            settingRu = "Финальный этап — разговор с комиссией. Ответьте уверенно, развёрнуто и естественно о себе и связи с Румынией.",
            turns = listOf(
                RoleplayTurn(
                    turnId = "rp_anc_1",
                    partnerRo = "Bună ziua! De ce doriți să obțineți cetățenia română?",
                    partnerRu = "Добрый день! Почему вы хотите получить румынское гражданство?",
                    goalRu = "Ответьте связно: упомяните уважение к культуре, языку и планы на будущее.",
                    targetReplyRo = "Respect profund istoria și cultura României și vreau să contribui activ la comunitate.",
                    targetReplyRu = "Я глубоко уважаю историю и культуру Румынии и хочу активно участвовать в жизни общества.",
                    wordChunks = listOf("Respect profund", "istoria și cultura României", "și vreau să contribui", "activ la comunitate."),
                    alternativesRo = listOf(
                        "Îmi iubesc rădăcinile și îmi doresc să trăiesc și să muncesc în România.",
                        "Mă simt legat de valorile europene și de cultura românească."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Respect profund istoria și cultura României și vreau să contribui activ la comunitate.",
                            translationRu = "Я глубоко уважаю историю и культуру Румынии и хочу активно вносить вклад в общество.",
                            isNaturalBest = true,
                            feedbackRu = "Сильный, зрелый ответ уровня B1–B2 без шаблонных заученных фраз!"
                        ),
                        RoleplayResponseOption(
                            romanian = "Pentru că vreau doar un document rapid.",
                            translationRu = "Потому что хочу просто быстрый документ.",
                            isNaturalBest = false,
                            feedbackRu = "На собеседовании ожидают мотивацию, связанную с языком, культурой и страной."
                        ),
                        RoleplayResponseOption(
                            romanian = "Cât costă o cafea?",
                            translationRu = "Сколько стоит кофе?",
                            isNaturalBest = false,
                            feedbackRu = "Неуместный вопрос перед комиссией."
                        )
                    ),
                    culturalTipRu = "На собеседовании в ANC ценят уверенный темп, уважительное «dumneavoastră» и личные формулировки."
                ),
                RoleplayTurn(
                    turnId = "rp_anc_2",
                    partnerRo = "Ce locuri din România ați vizitat sau doriți să vizitați?",
                    partnerRu = "Какие места в Румынии вы посетили или хотите посетить?",
                    goalRu = "Назовите конкретные регионы или города и объясните, почему они вам интересны.",
                    targetReplyRo = "Am fost la Brașov și Sibiu și mi-ar plăcea să descopăr și Maramureșul.",
                    targetReplyRu = "Я был в Брашове и Сибиу, и мне хотелось бы открыть для себя также Марамуреш.",
                    wordChunks = listOf("Am fost la", "Brașov și Sibiu", "și mi-ar plăcea", "să descopăr și Maramureșul."),
                    alternativesRo = listOf(
                        "Admir Delta Dunării și orașele istorice din Transilvania.",
                        "Mi-a plăcut foarte mult Iașiul pentru atmosfera sa culturală."
                    ),
                    options = listOf(
                        RoleplayResponseOption(
                            romanian = "Am fost la Brașov și Sibiu și mi-ar plăcea să descopăr și Maramureșul.",
                            translationRu = "Я был в Брашове и Сибиу, и мне бы хотелось открыть для себя также Марамуреш.",
                            isNaturalBest = true,
                            feedbackRu = "Прекрасно! Конструкция «mi-ar plăcea să...» (мне бы хотелось) показывает свободное владение языком."
                        ),
                        RoleplayResponseOption(
                            romanian = "Nu știu niciun oraș.",
                            translationRu = "Я не знаю ни одного города.",
                            isNaturalBest = false,
                            feedbackRu = "Комиссия ожидает знакомства с географией и культурой Румынии."
                        ),
                        RoleplayResponseOption(
                            romanian = "Dau două kilograme de roșii.",
                            translationRu = "Даю два килограмма помидоров.",
                            isNaturalBest = false,
                            feedbackRu = "Перепутали сценарий с рынком!"
                        )
                    ),
                    culturalTipRu = "С названиями городов предлог направления и местонахождения обычно «la»: «la Brașov», «la Iași», «la Cluj»."
                )
            )
        )
    )

    val diagnosticQuestions: List<DiagnosticQuestion> = listOf(
        // A0 (2 questions)
        DiagnosticQuestion(
            id = "diag_a0_1",
            level = CefrLevel.A0,
            skill = SkillType.LISTENING,
            promptRu = "Послушайте фразу и выберите её точный смысл:",
            audioRo = "Bună dimineața! Deschid ușa și intru în casă.",
            hideTextInitially = true,
            optionsRoOrRu = listOf(
                "Доброе утро! Я открываю дверь и захожу в дом.",
                "Спокойной ночи! Я закрываю окно и ложусь спать.",
                "Добрый вечер! Я иду покупать билет на поезд."
            ),
            correctIndex = 0,
            explanationRu = "«Deschid ușa» — открываю дверь, «intru în casă» — захожу в дом."
        ),
        DiagnosticQuestion(
            id = "diag_a0_2",
            level = CefrLevel.A0,
            skill = SkillType.VOCABULARY,
            promptRu = "Как вежливо попросить стакан воды в кафе?",
            audioRo = "Un pahar cu apă, vă rog.",
            hideTextInitially = false,
            optionsRoOrRu = listOf(
                "Un pahar cu apă, vă rog.",
                "Cât este ceasul acum?",
                "Unde este farmacia?"
            ),
            correctIndex = 0,
            explanationRu = "«Un pahar cu apă, vă rog» — базовый вежливый запрос."
        ),
        // A1 (2 questions)
        DiagnosticQuestion(
            id = "diag_a1_1",
            level = CefrLevel.A1,
            skill = SkillType.LISTENING,
            promptRu = "Послушайте реплику на вокзале. Что говорит кассир?",
            audioRo = "Trenul spre Brașov pleacă de la linia trei la ora zece.",
            hideTextInitially = true,
            optionsRoOrRu = listOf(
                "Поезд в Брашов отправляется с 3-го пути в 10 часов.",
                "Поезд из Брашова опоздал на три часа.",
                "Билет в Брашов стоит тридцать леев."
            ),
            correctIndex = 0,
            explanationRu = "«Pleacă de la linia trei la ora zece» — отправляется с 3-го пути в 10:00."
        ),
        DiagnosticQuestion(
            id = "diag_a1_2",
            level = CefrLevel.A1,
            skill = SkillType.COMPREHENSION,
            promptRu = "Выберите грамматически естественную фразу для покупки 2 кг яблок:",
            audioRo = "Aș dori două kilograme de mere, vă rog.",
            hideTextInitially = false,
            optionsRoOrRu = listOf(
                "Aș dori două kilograme de mere, vă rog.",
                "Aș dori doi kilograme mere, vă rog.",
                "Aș dori un kilograme cu mere."
            ),
            correctIndex = 0,
            explanationRu = "Килограмм — существительное среднего рода (un kilogram / două kilograme), плюс связка «de»."
        ),
        // A2 (2 questions)
        DiagnosticQuestion(
            id = "diag_a2_1",
            level = CefrLevel.A2,
            skill = SkillType.LISTENING,
            promptRu = "Послушайте жалобу пациента. Что у него болит?",
            audioRo = "De ieri mă doare capul și nu am putut dormi bine.",
            hideTextInitially = true,
            optionsRoOrRu = listOf(
                "Со вчерашнего дня болит голова и не смог хорошо выспаться.",
                "У него болит рука и он хочет попить кофе.",
                "Он просит рецепт на капли для глаз на завтра."
            ),
            correctIndex = 0,
            explanationRu = "«Mă doare capul» — болит голова; «nu am putut dormi» — не смог уснуть."
        ),
        DiagnosticQuestion(
            id = "diag_a2_2",
            level = CefrLevel.A2,
            skill = SkillType.SPEAKING,
            promptRu = "Как сказать «Мне нужно пойти к врачу завтра утром» (используя сослагательное să)?",
            audioRo = "Trebuie să merg la medic mâine dimineață.",
            hideTextInitially = false,
            optionsRoOrRu = listOf(
                "Trebuie să merg la medic mâine dimineață.",
                "Trebuie mergând la medic mâine.",
                "Eu trebuie că merg la medic."
            ),
            correctIndex = 0,
            explanationRu = "После «trebuie» в румынском всегда идёт частица «să» + глагол."
        ),
        // B1 (2 questions)
        DiagnosticQuestion(
            id = "diag_b1_1",
            level = CefrLevel.B1,
            skill = SkillType.COMPREHENSION,
            promptRu = "Послушайте фрагмент о жилье и выберите верный вывод:",
            audioRo = "Chiria pare accesibilă, dar iarna întreținerea crește destul de mult.",
            hideTextInitially = true,
            optionsRoOrRu = listOf(
                "Аренда кажется доступной, но зимой коммунальные расходы заметно растут.",
                "Зимой аренда становится бесплатной из-за ремонта.",
                "Хозяин квартиры запрещает включать отопление зимой."
            ),
            correctIndex = 0,
            explanationRu = "«Accesibilă» — доступная; «întreținerea crește» — коммунальные расходы растут."
        ),
        DiagnosticQuestion(
            id = "diag_b1_2",
            level = CefrLevel.B1,
            skill = SkillType.SPEAKING,
            promptRu = "Как вежливо предложить перенести срок задачи на завтра?",
            audioRo = "Dacă sunteți de acord, putem finaliza raportul mâine dimineață.",
            hideTextInitially = false,
            optionsRoOrRu = listOf(
                "Dacă sunteți de acord, putem finaliza raportul mâine dimineață.",
                "Eu nu vreau să lucrez astăzi deloc.",
                "Raportul a plecat ieri cu trenul."
            ),
            correctIndex = 0,
            explanationRu = "Условная связка «Dacă sunteți de acord...» делает деловую просьбу мягкой и профессиональной."
        ),
        // B2 (2 questions)
        DiagnosticQuestion(
            id = "diag_b2_1",
            level = CefrLevel.B2,
            skill = SkillType.LISTENING,
            promptRu = "Послушайте аргумент из дискуссии. Какую мысль выражает говорящий?",
            audioRo = "Deși investițiile inițiale sunt ridicate, pe termen lung orașul va beneficia enorm.",
            hideTextInitially = true,
            optionsRoOrRu = listOf(
                "Хотя начальные вложения велики, в долгосрочной перспективе город сильно выиграет.",
                "Инвестиции не имеют смысла, потому что бюджет пуст.",
                "Город решил отказаться от любых долгосрочных планов."
            ),
            correctIndex = 0,
            explanationRu = "«Deși» — хотя; «pe termen lung» — в долгосрочной перспективе; «va beneficia enorm» — получит огромную выгоду."
        ),
        DiagnosticQuestion(
            id = "diag_b2_2",
            level = CefrLevel.B2,
            skill = SkillType.COMPREHENSION,
            promptRu = "Выберите наиболее точный вариант формулировки гипотетического желания:",
            audioRo = "Mi-ar plăcea să aprofundez cultura locală înainte de a lua o decizie.",
            hideTextInitially = false,
            optionsRoOrRu = listOf(
                "Mi-ar plăcea să aprofundez cultura locală înainte de a lua o decizie.",
                "Îmi place să aprofundat cultura locală ieri.",
                "Am plăcut cultura locală dacă voi merge."
            ),
            correctIndex = 0,
            explanationRu = "«Mi-ar plăcea să...» (мне бы хотелось) + «înainte de a + инфинитив» — зрелая конструкция B2."
        )
    )
}
