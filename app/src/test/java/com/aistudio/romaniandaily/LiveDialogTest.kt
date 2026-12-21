package com.aistudio.romaniandaily

import com.aistudio.romaniandaily.data.repository.LiveAnswerChecker
import com.aistudio.romaniandaily.data.repository.LiveDialogData
import com.aistudio.romaniandaily.data.repository.LiveReply
import com.aistudio.romaniandaily.data.repository.LiveVerdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveDialogTest {
    private fun turn(id: String, i: Int) = LiveDialogData.find(id)!!.turns[i]
    private fun verdict(id: String, i: Int, text: String) = LiveAnswerChecker.check(turn(id, i), text).verdict

    @Test
    fun contentIsComplete() {
        val d = LiveDialogData.dialogs
        assertEquals(12, LiveDialogData.byTopic("shop").size)
        assertEquals(8, LiveDialogData.byTopic("courier").size)
        assertEquals(10, LiveDialogData.byTopic("doctor").size)
        assertEquals(6, LiveDialogData.byTopic("pharmacy").size)
        assertEquals(7, LiveDialogData.byTopic("bank").size)
        assertEquals(6, LiveDialogData.byTopic("post").size)
        assertEquals(d.size, LiveDialogData.topics.sumOf { LiveDialogData.byTopic(it.id).size })
        val all = d + LiveDialogData.otherDialogs
        assertEquals(all.size, all.map { it.id }.toSet().size)
        all.forEach { x -> assertTrue(x.id, x.turns.isNotEmpty()) }
        d.flatMap { it.turns }.forEach { t ->
            assertTrue(t.partnerRo, t.replies.size >= 3 && t.must.isNotEmpty())
            t.replies.forEach { assertTrue(it.ro, it.ro.isNotBlank() && it.ru.isNotBlank() && it.ro != it.ru) }
        }
    }

    /** Каждый образец проходит и по ключевым словам, а не только сравнением с самим собой. */
    @Test
    fun everySampleIsAccepted() {
        val bad = mutableListOf<String>()
        (LiveDialogData.dialogs + LiveDialogData.otherDialogs).forEach { d ->
            d.turns.forEach { t ->
                t.replies.forEach { r ->
                    if (LiveAnswerChecker.check(t, r.ro).verdict != LiveVerdict.GOOD) bad += "sample ${d.id}: ${r.ro}"
                    if (t.must.isNotEmpty()) {
                        // образец-заглушка с тем же знаком отрицания, но без общих слов
                        val neg = LiveAnswerChecker.normalize(r.ro).split(' ').any { it in listOf("nu", "n", "nimic", "nicio", "fara") }
                        val stub = t.copy(replies = listOf(LiveReply(if (neg) "nu xxxx" else "xxxx", "")))
                        if (LiveAnswerChecker.check(stub, r.ro).verdict != LiveVerdict.GOOD) bad += "must ${d.id}: ${r.ro}"
                    }
                }
            }
        }
        assertEquals(bad.joinToString("\n"), 0, bad.size)
    }

    @Test
    fun ownWordsAndTyposAreAccepted() {
        assertEquals(LiveVerdict.GOOD, verdict("shop_veggies", 1, "vreau 2 kg va rog"))
        assertEquals(LiveVerdict.GOOD, verdict("shop_veggies", 0, "buna, cat costa rosiile astea?"))
        assertEquals(LiveVerdict.GOOD, verdict("courier_reschedule", 1, "Veniți mâine la 18, vă rog"))
        assertEquals(LiveVerdict.GOOD, verdict("shop_checkout", 2, "platesc cu cadrul") .let { if (it == LiveVerdict.GOOD) it else verdict("shop_checkout", 2, "platesc cu cardu") })
        assertEquals("Două kilograme, vă rog.", LiveAnswerChecker.check(turn("shop_veggies", 1), "doua kilograme va rog").spelling)
    }

    @Test
    fun wrongAnswersAreNotAccepted() {
        assertEquals(LiveVerdict.CLOSE, verdict("shop_veggies", 1, "două, vă rog"))
        assertEquals(LiveVerdict.CLOSE, verdict("shop_veggies", 1, "nu vreau două kilograme"))
        assertEquals(LiveVerdict.WRONG, verdict("shop_veggies", 1, "bună seara"))
        assertEquals(LiveVerdict.CYRILLIC, verdict("shop_veggies", 1, "два килограмма"))
        assertEquals(LiveVerdict.EMPTY, verdict("shop_veggies", 1, "  ?! "))
    }

    /** Распознаватель речи пишет числа цифрами и без знаков препинания. */
    @Test
    fun spokenAnswersAreAccepted() {
        assertEquals(LiveVerdict.GOOD, verdict("shop_deli", 0, "aș dori 300 de grame de cașcaval vă rog"))
        assertEquals(LiveVerdict.GOOD, verdict("shop_phone", 1, "până la 1.000 de lei"))
        assertEquals(LiveVerdict.GOOD, verdict("courier_reschedule", 1, "mâine după ora 18:00"))
        val t = turn("shop_veggies", 1)
        assertEquals("două kilograme", LiveAnswerChecker.pickSpoken(t, listOf("două programe", "două kilograme")))
        assertEquals("bună seara", LiveAnswerChecker.pickSpoken(t, listOf("bună seara", "bună sara")))
        assertEquals("", LiveAnswerChecker.pickSpoken(t, emptyList()))
    }

    @Test
    fun bankAndPostAnswersInOwnWords() {
        assertEquals(LiveVerdict.GOOD, verdict("bank_lost_card", 0, "buna ziua, nu gasesc cardul, l-am pierdut"))
        assertEquals(LiveVerdict.GOOD, verdict("bank_transfer", 1, "500 de lei"))
        assertEquals(LiveVerdict.GOOD, verdict("post_stamps", 0, "vreau 2 timbre va rog"))
        assertEquals(LiveVerdict.WRONG, verdict("bank_account", 0, "unde este gara"))
        // Код из SMS мошеннику называть нельзя
        assertTrue(verdict("bank_scam", 1, "codul este 1234") != LiveVerdict.GOOD)
        assertTrue(verdict("bank_scam", 1, "da, vă spun codul") != LiveVerdict.GOOD)
    }

    @Test
    fun healthAnswersInOwnWords() {
        assertEquals(LiveVerdict.GOOD, verdict("doctor_cold", 0, "ma doare gatul si am tuse de ieri"))
        assertEquals(LiveVerdict.GOOD, verdict("doctor_cold", 2, "ieri am avut 38 de grade"))
        assertEquals(LiveVerdict.GOOD, verdict("pharmacy_headache", 0, "vreau ceva pentru cap, ma doare"))
        assertEquals(LiveVerdict.CLOSE, verdict("doctor_cold", 0, "mă doare gâtul"))
        assertEquals(LiveVerdict.WRONG, verdict("pharmacy_prescription", 0, "unde este gara"))
    }

    @Test
    fun dailyOrderFollowsTopicsWithoutRepeats() {
        val order = (1..50).map { LiveDialogData.forDay(it) }
        assertTrue(order.take(12).all { it.topicId == "shop" })
        assertTrue(order.subList(12, 20).all { it.topicId == "courier" })
        assertTrue(order.subList(20, 30).all { it.topicId == "doctor" })
        assertTrue(order.subList(30, 36).all { it.topicId == "pharmacy" })
        assertTrue(order.subList(36, 43).all { it.topicId == "bank" })
        assertTrue(order.subList(43, 49).all { it.topicId == "post" })
        assertEquals(50, order.map { it.id }.toSet().size)
    }
}
