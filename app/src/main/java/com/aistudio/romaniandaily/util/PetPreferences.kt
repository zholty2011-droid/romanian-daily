package com.aistudio.romaniandaily.util

import android.content.Context
import com.aistudio.romaniandaily.data.model.PetAccessory
import com.aistudio.romaniandaily.data.model.PetSpecies
import com.aistudio.romaniandaily.data.model.PetState

object PetPreferences {
    private const val PREFS_NAME = "romanian_pet_prefs"
    private const val KEY_SPECIES = "pet_species"
    private const val KEY_NAME = "pet_name"
    private const val KEY_XP = "pet_xp"
    private const val KEY_COINS = "pet_coins"
    private const val KEY_HUNGER = "pet_hunger"
    private const val KEY_HAPPINESS = "pet_happiness"
    private const val KEY_ENERGY = "pet_energy"
    private const val KEY_ACCESSORY = "pet_accessory"
    private const val KEY_LAST_UPDATED = "pet_last_updated"
    private const val KEY_TOTAL_PETS = "pet_total_pets"
    private const val KEY_TOTAL_FEEDS = "pet_total_feeds"
    private const val KEY_TOTAL_DAYS = "pet_total_days"
    private const val KEY_TOTAL_LEVELS = "pet_total_levels"
    private const val KEY_TOTAL_TASKS = "pet_total_tasks"

    fun load(context: Context): PetState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val species = PetSpecies.fromKey(prefs.getString(KEY_SPECIES, null))
        val rawState = PetState(
            species = species,
            name = prefs.getString(KEY_NAME, species?.defaultName ?: "") ?: "",
            xp = prefs.getInt(KEY_XP, 0).coerceAtLeast(0),
            coins = prefs.getInt(KEY_COINS, 0).coerceAtLeast(0),
            hunger = prefs.getInt(KEY_HUNGER, 85).coerceIn(10, 100),
            happiness = prefs.getInt(KEY_HAPPINESS, 85).coerceIn(10, 100),
            energy = prefs.getInt(KEY_ENERGY, 90).coerceIn(10, 100),
            equippedAccessory = PetAccessory.fromKey(prefs.getString(KEY_ACCESSORY, null)),
            lastUpdatedMillis = prefs.getLong(KEY_LAST_UPDATED, System.currentTimeMillis()),
            totalPetsCount = prefs.getInt(KEY_TOTAL_PETS, 0),
            totalFeedsCount = prefs.getInt(KEY_TOTAL_FEEDS, 0),
            totalDaysRewarded = prefs.getInt(KEY_TOTAL_DAYS, 0),
            totalLevelsRewarded = prefs.getInt(KEY_TOTAL_LEVELS, 0),
            totalTasksRewarded = prefs.getInt(KEY_TOTAL_TASKS, 0)
        )
        val decayed = applyElapsedTime(rawState, System.currentTimeMillis())
        if (decayed != rawState) {
            save(context, decayed)
        }
        return decayed
    }

    fun save(context: Context, state: PetState) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SPECIES, state.species?.key)
            .putString(KEY_NAME, state.name)
            .putInt(KEY_XP, state.xp)
            .putInt(KEY_COINS, state.coins)
            .putInt(KEY_HUNGER, state.hunger.coerceIn(0, 100))
            .putInt(KEY_HAPPINESS, state.happiness.coerceIn(0, 100))
            .putInt(KEY_ENERGY, state.energy.coerceIn(0, 100))
            .putString(KEY_ACCESSORY, state.equippedAccessory.key)
            .putLong(KEY_LAST_UPDATED, state.lastUpdatedMillis)
            .putInt(KEY_TOTAL_PETS, state.totalPetsCount)
            .putInt(KEY_TOTAL_FEEDS, state.totalFeedsCount)
            .putInt(KEY_TOTAL_DAYS, state.totalDaysRewarded)
            .putInt(KEY_TOTAL_LEVELS, state.totalLevelsRewarded)
            .putInt(KEY_TOTAL_TASKS, state.totalTasksRewarded)
            .apply()
    }

    fun applyElapsedTime(state: PetState, nowMillis: Long): PetState {
        // Питомца нет — менять и сохранять нечего
        if (!state.isAdopted) return state
        if (state.lastUpdatedMillis <= 0L) {
            return state.copy(lastUpdatedMillis = nowMillis)
        }
        val elapsedMs = (nowMillis - state.lastUpdatedMillis).coerceAtLeast(0L)
        val elapsedHours = (elapsedMs / 3_600_000L).toInt()
        if (elapsedHours < 2) return state

        // Gentle real-time decay every 2h so returning feels alive without being harsh
        val steps = (elapsedHours / 2).coerceAtMost(24)
        val hungerLoss = steps * 3
        val happinessLoss = steps * 2
        val energyRecovery = if (state.species == PetSpecies.PISICUTA) steps * 5 else steps * 3

        return state.copy(
            hunger = (state.hunger - hungerLoss).coerceIn(15, 100),
            happiness = (state.happiness - happinessLoss).coerceIn(20, 100),
            energy = (state.energy + energyRecovery).coerceIn(15, 100),
            lastUpdatedMillis = nowMillis
        )
    }

    fun reset(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}
