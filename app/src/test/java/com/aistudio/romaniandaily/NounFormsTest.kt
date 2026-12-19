package com.aistudio.romaniandaily

import com.aistudio.romaniandaily.data.repository.AdjectiveFullForms
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class NounFormsTest {
    private fun table(word: String) =
        RomanianWordForms.getNounTable(requireNotNull(RomanianWordForms.getForms(word)) { "нет форм для $word" })!!

    @Test
    fun feminineNounHasArticlesAndPlural() {
        val t = table("pâine")
        assertEquals("o pâine", t.indefSg)
        assertEquals("niște pâini", t.indefPl)
        assertEquals("pâinea", t.defSg)
        assertEquals("pâinile", t.defPl)
        assertEquals("unei pâini", t.genIndefSg)
        assertEquals("pâinii", t.genDefSg)
    }

    @Test
    fun irregularFeminineObliqueForm() {
        val t = table("carne")
        assertEquals("unei cărni", t.genIndefSg)
        assertEquals("cărnii", t.genDefSg)
    }

    @Test
    fun masculinePluralDefinite() {
        assertEquals("copiii", table("copil").defPl)
    }

    @Test
    fun adjectiveHasAllGenders() {
        val forms = RomanianWordForms.getForms("negru")!!
        val a = AdjectiveFullForms.get(forms.singular)
        assertNotNull(a)
        assertEquals("neagră", a!!.f.sg)
    }
}
