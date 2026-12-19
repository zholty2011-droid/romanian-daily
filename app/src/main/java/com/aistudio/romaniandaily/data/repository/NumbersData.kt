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
        NumberItem("1 000 000", "un milion", "один миллион", "ун милион", "numbers")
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
        NumberItem("00:00", "Este miezul nopții", "Сейчас полночь", "Есте мьезул нопций", "time")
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
        NumberItem("1 000 lei", "o mie de lei", "1 000 леев", "о мие де лей", "prices")
    )

    fun getItemsForDay(day: Int): List<NumberItem> {
        val d = (day - 1).coerceAtLeast(0)
        fun pickTwo(list: List<NumberItem>): List<NumberItem> {
            if (list.isEmpty()) return emptyList()
            if (list.size == 1) return list
            val first = list[(d * 2) % list.size]
            val second = list[(d * 2 + 1) % list.size]
            return if (first.digits == second.digits) listOf(first) else listOf(first, second)
        }
        return pickTwo(numbersList) + pickTwo(timeList) + pickTwo(pricesList)
    }
}
