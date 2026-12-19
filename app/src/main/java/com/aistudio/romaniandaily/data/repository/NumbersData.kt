package com.aistudio.romaniandaily.data.repository

data class NumberItem(
    val digits: String,
    val ro: String,
    val ru: String,
    val phonetics: String,
    val category: String // "numbers", "time", "prices"
)

object NumbersData {
    val numbersList = listOf(
        NumberItem("0", "zero", "ноль", "зеро", "numbers"),
        NumberItem("1", "unu / una", "один / одна", "уну / уна", "numbers"),
        NumberItem("2", "doi / două", "два / две", "дой / доуэ", "numbers"),
        NumberItem("3", "trei", "три", "трей", "numbers"),
        NumberItem("4", "patru", "четыре", "патру", "numbers"),
        NumberItem("5", "cinci", "пять", "чинчь", "numbers"),
        NumberItem("6", "șase", "шесть", "шасе", "numbers"),
        NumberItem("7", "șapte", "семь", "шапте", "numbers"),
        NumberItem("8", "opt", "восемь", "опт", "numbers"),
        NumberItem("9", "nouă", "девять", "ноуэ", "numbers"),
        NumberItem("10", "zece", "десять", "зече", "numbers"),
        NumberItem("11", "unsprezece", "одиннадцать", "унспрезече", "numbers"),
        NumberItem("12", "doisprezece", "двенадцать", "дойспрезече", "numbers"),
        NumberItem("15", "cincisprezece", "пятнадцать", "чинчиспрезече", "numbers"),
        NumberItem("20", "douăzeci", "двадцать", "доуэзечь", "numbers"),
        NumberItem("25", "douăzeci și cinci", "двадцать пять", "доуэзечь ши чинчь", "numbers"),
        NumberItem("30", "treizeci", "тридцать", "трейзечь", "numbers"),
        NumberItem("50", "cincizeci", "пятьдесят", "чинчизечь", "numbers"),
        NumberItem("100", "o sută", "сто", "о сутэ", "numbers"),
        NumberItem("200", "două sute", "двести", "доуэ суте", "numbers"),
        NumberItem("500", "cinci sute", "пятьсот", "чинчь суте", "numbers"),
        NumberItem("1 000", "o mie", "одна тысяча", "о мие", "numbers"),
        NumberItem("1 000 000", "un milion", "один миллион", "ун милион", "numbers"),
        NumberItem("13", "treisprezece", "тринадцать", "трейспрезече", "numbers"),
        NumberItem("14", "paisprezece", "четырнадцать", "пайспрезече", "numbers"),
        NumberItem("16", "șaisprezece", "шестнадцать", "шайспрезече", "numbers"),
        NumberItem("17", "șaptesprezece", "семнадцать", "шаптеспрезече", "numbers"),
        NumberItem("18", "optsprezece", "восемнадцать", "оптспрезече", "numbers"),
        NumberItem("19", "nouăsprezece", "девятнадцать", "ноуэспрезече", "numbers"),
        NumberItem("21", "douăzeci și unu", "двадцать один", "доуэзечь ши уну", "numbers"),
        NumberItem("22", "douăzeci și doi", "двадцать два", "доуэзечь ши дой", "numbers"),
        NumberItem("33", "treizeci și trei", "тридцать три", "трейзечь ши трей", "numbers"),
        NumberItem("40", "patruzeci", "сорок", "патрузечь", "numbers"),
        NumberItem("47", "patruzeci și șapte", "сорок семь", "патрузечь ши шапте", "numbers"),
        NumberItem("60", "șaizeci", "шестьдесят", "шайзечь", "numbers"),
        NumberItem("70", "șaptezeci", "семьдесят", "шаптезечь", "numbers"),
        NumberItem("80", "optzeci", "восемьдесят", "оптзечь", "numbers"),
        NumberItem("90", "nouăzeci", "девяносто", "ноуэзечь", "numbers"),
        NumberItem("101", "o sută unu", "сто один", "о сутэ уну", "numbers"),
        NumberItem("300", "trei sute", "триста", "трей суте", "numbers"),
        NumberItem("1 500", "o mie cinci sute", "тысяча пятьсот", "о мие чинчь суте", "numbers"),
        NumberItem("2 000", "două mii", "две тысячи", "доуэ мий", "numbers"),
        NumberItem("10 000", "zece mii", "десять тысяч", "зече мий", "numbers"),
        NumberItem("2026", "două mii douăzeci și șase", "две тысячи двадцать шесть", "доуэ мий доуэзечь ши шасе", "numbers")
    )

    val timeList = listOf(
        NumberItem("14:00", "Este ora două", "Сейчас два часа дня", "Есте ора доуэ", "time"),
        NumberItem("14:15", "Este ora două și un sfert", "Сейчас два пятнадцать (четверть третьего)", "Есте ора доуэ ши ун сферт", "time"),
        NumberItem("14:30", "Este ora două și jumătate", "Сейчас половина третьего (два тридцать)", "Есте ора доуэ ши жумитате", "time"),
        NumberItem("14:45", "Este ora trei fără un sfert", "Сейчас без пятнадцати три", "Есте ора трей фэрэ ун сферт", "time"),
        NumberItem("10:10", "Este ora zece și zece minute", "Сейчас десять часов десять минут", "Есте ора зече ши зече минуте", "time"),
        NumberItem("08:00", "Este ora opt dimineața", "Сейчас восемь утра", "Есте ора опт диминяца", "time"),
        NumberItem("18:00", "Este ora șase seara", "Сейчас шесть вечера", "Есте ора шасе сяра", "time"),
        NumberItem("12:00", "Este miezul zilei / prânzul", "Сейчас полдень", "Есте мьезул зилей", "time"),
        NumberItem("00:00", "Este miezul nopții", "Сейчас полночь", "Есте мьезул нопций", "time"),
        NumberItem("09:00", "Este ora nouă", "Сейчас девять часов", "Есте ора ноуэ", "time"),
        NumberItem("13:00", "Este ora unu", "Сейчас час дня", "Есте ора уну", "time"),
        NumberItem("07:30", "Este ora șapte și jumătate", "Сейчас половина восьмого", "Есте ора шапте ши жумэтате", "time"),
        NumberItem("12:30", "Este ora douăsprezece și jumătate", "Сейчас половина первого", "Есте ора доуэспрезече ши жумэтате", "time"),
        NumberItem("11:20", "Este ora unsprezece și douăzeci", "Сейчас одиннадцать двадцать", "Есте ора унспрезече ши доуэзечь", "time"),
        NumberItem("15:05", "Este ora trei și cinci minute", "Сейчас три часа пять минут", "Есте ора трей ши чинчь минуте", "time"),
        NumberItem("16:50", "Este ora cinci fără zece", "Сейчас без десяти пять", "Есте ора чинчь фэрэ зече", "time"),
        NumberItem("17:40", "Este ora șase fără douăzeci", "Сейчас без двадцати шесть", "Есте ора шасе фэрэ доуэзечь", "time"),
        NumberItem("06:45", "Este ora șapte fără un sfert", "Сейчас без четверти семь", "Есте ора шапте фэрэ ун сферт", "time"),
        NumberItem("21:00", "Este ora nouă seara", "Сейчас девять вечера", "Есте ора ноуэ сяра", "time"),
        NumberItem("10:00", "La ora zece", "В десять часов", "Ла ора зече", "time"),
        NumberItem("08:15", "La ora opt și un sfert", "В четверть девятого", "Ла ора опт ши ун сферт", "time"),
        NumberItem("19:30", "La ora șapte și jumătate seara", "В половине восьмого вечера", "Ла ора шапте ши жумэтате сяра", "time")
    )

    val pricesList = listOf(
        NumberItem("5 lei", "cinci lei", "5 леев", "чинчь лей", "prices"),
        NumberItem("12 lei", "doisprezece lei", "12 леев (без 'de')", "дойспрезече лей", "prices"),
        NumberItem("20 lei", "douăzeci de lei", "20 леев (с предлогом 'de')", "доуэзечь де лей", "prices"),
        NumberItem("35 lei", "treizeci și cinci de lei", "35 леев", "трейзечь ши чинчь де лей", "prices"),
        NumberItem("50 lei", "cincizeci de lei", "50 леев", "чинчизечь де лей", "prices"),
        NumberItem("99 lei", "nouăzeci și nouă de lei", "99 леев", "ноуэзечь ши ноуэ де лей", "prices"),
        NumberItem("150 lei", "o sută cincizeci de lei", "150 леев", "о сутэ чинчизечь де лей", "prices"),
        NumberItem("500 lei", "cinci sute de lei", "500 леев", "чинчь суте де лей", "prices"),
        NumberItem("1 000 lei", "o mie de lei", "1 000 леев", "о мие де лей", "prices"),
        NumberItem("1 leu", "un leu", "1 лей", "ун леу", "prices"),
        NumberItem("2 lei", "doi lei", "2 лея", "дой лей", "prices"),
        NumberItem("7 lei", "șapte lei", "7 леев", "шапте лей", "prices"),
        NumberItem("10 lei", "zece lei", "10 леев", "зече лей", "prices"),
        NumberItem("15 lei", "cincisprezece lei", "15 леев (до 19 — без 'de')", "чинчиспрезече лей", "prices"),
        NumberItem("19 lei", "nouăsprezece lei", "19 леев", "ноуэспрезече лей", "prices"),
        NumberItem("21 lei", "douăzeci și unu de lei", "21 лей (от 20 — с 'de')", "доуэзечь ши уну де лей", "prices"),
        NumberItem("45 lei", "patruzeci și cinci de lei", "45 леев", "патрузечь ши чинчь де лей", "prices"),
        NumberItem("80 lei", "optzeci de lei", "80 леев", "оптзечь де лей", "prices"),
        NumberItem("100 lei", "o sută de lei", "100 леев", "о сутэ де лей", "prices"),
        NumberItem("250 lei", "două sute cincizeci de lei", "250 леев", "доуэ суте чинчизечь де лей", "prices"),
        NumberItem("2 000 lei", "două mii de lei", "2 000 леев", "доуэ мий де лей", "prices"),
        NumberItem("0,50 lei", "cincizeci de bani", "50 бань (поллея)", "чинчизечь де бань", "prices"),
        NumberItem("3,50 lei", "trei lei și cincizeci de bani", "3 лея 50 бань", "трей лей ши чинчизечь де бань", "prices"),
        NumberItem("1,20 lei", "un leu și douăzeci de bani", "1 лей 20 бань", "ун леу ши доуэзечь де бань", "prices")
    )

    /** Дни недели. В поле digits — короткая подпись для карточки. */
    val weekdaysList = listOf(
        NumberItem("пн", "luni", "понедельник", "луни", "days"),
        NumberItem("вт", "marți", "вторник", "марць", "days"),
        NumberItem("ср", "miercuri", "среда", "мьеркурь", "days"),
        NumberItem("чт", "joi", "четверг", "жой", "days"),
        NumberItem("пт", "vineri", "пятница", "винерь", "days"),
        NumberItem("сб", "sâmbătă", "суббота", "сымбэтэ", "days"),
        NumberItem("вс", "duminică", "воскресенье", "думиникэ", "days")
    )

    /** Слова времени: вчера, сегодня, завтра и т. п. */
    val relativeDaysList = listOf(
        NumberItem("сегодня", "azi / astăzi", "сегодня", "азь / астэзь", "days"),
        NumberItem("−1 день", "ieri", "вчера", "ерь", "days"),
        NumberItem("+1 день", "mâine", "завтра", "мыйне", "days"),
        NumberItem("+2 дня", "poimâine", "послезавтра", "поймыйне", "days"),
        NumberItem("−2 дня", "alaltăieri", "позавчера", "алалтэерь", "days"),
        NumberItem("+1 утро", "mâine dimineață", "завтра утром", "мыйне диминяцэ", "days"),
        NumberItem("−1 вечер", "ieri seară", "вчера вечером", "ерь сярэ", "days"),
        NumberItem("эта нед.", "săptămâna aceasta", "на этой неделе", "сэптэмына ачаста", "days"),
        NumberItem("+1 нед.", "săptămâna viitoare", "на следующей неделе", "сэптэмына вийтоаре", "days"),
        NumberItem("−1 нед.", "săptămâna trecută", "на прошлой неделе", "сэптэмына трекутэ", "days"),
        NumberItem("выходные", "în weekend", "на выходных", "ын уикенд", "days"),
        NumberItem("каждый день", "în fiecare zi", "каждый день", "ын фиекаре зи", "days"),
        NumberItem("по пн", "lunea", "по понедельникам", "луня", "days"),
        NumberItem("пн утром", "luni dimineață", "в понедельник утром", "луни диминяцэ", "days"),
        NumberItem("в пт", "vinerea aceasta", "в эту пятницу", "винеря ачаста", "days")
    )

    /** Дни недели и слова времени вместе — для вкладки «Дни» и вариантов ответа. */
    val daysList: List<NumberItem> get() = weekdaysList + relativeDaysList

    /** Сколько карточек каждой категории (числа, время, цены) показывать за день. */
    const val ITEMS_PER_CATEGORY = 4

    fun getItemsForDay(day: Int): List<NumberItem> {
        val d = (day - 1).coerceAtLeast(0)
        fun pick(list: List<NumberItem>, count: Int = ITEMS_PER_CATEGORY): List<NumberItem> {
            if (list.isEmpty()) return emptyList()
            val n = count.coerceAtMost(list.size)
            return (0 until n).map { i -> list[(d * n + i) % list.size] }.distinctBy { it.digits }
        }
        // «Дни»: 2 дня недели + 2 слова времени (вчера, завтра…)
        val days = pick(weekdaysList, 2) + pick(relativeDaysList, 2)
        return pick(numbersList) + pick(timeList) + pick(pricesList) + days
    }
}
