package com.aistudio.romaniandaily

import com.aistudio.romaniandaily.data.model.PetSpecies
import com.aistudio.romaniandaily.data.model.PetState
import com.aistudio.romaniandaily.util.PetPreferences
import org.junit.Assert.assertEquals
import org.junit.Test

class PetPreferencesTest {
    private val hour = 3_600_000L

    /** Иначе при запуске пустой питомец сохранялся поверх выбранного. */
    @Test
    fun emptyPetIsNeverChangedByTime() {
        val empty = PetState()
        assertEquals(empty, PetPreferences.applyElapsedTime(empty, 100 * hour))
    }

    @Test
    fun adoptedPetSurvivesLongAbsence() {
        val pet = PetState(species = PetSpecies.VULPITA, name = "Rița", xp = 120, coins = 40, lastUpdatedMillis = hour)
        val later = PetPreferences.applyElapsedTime(pet, 1000 * hour)
        assertEquals(PetSpecies.VULPITA, later.species)
        assertEquals("Rița", later.name)
        assertEquals(120, later.xp)
        assertEquals(40, later.coins)
        assertEquals(15, later.hunger)
    }
}
