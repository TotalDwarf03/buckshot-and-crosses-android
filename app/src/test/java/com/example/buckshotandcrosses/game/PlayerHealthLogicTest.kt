package com.example.buckshotandcrosses.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerHealthLogicTest {
    @Test
    fun applyDealerRoundToPlayerHealth_whenDealerWins_reducesHealthByOne() {
        val result = applyDealerRoundToPlayerHealth(currentHealth = 2, dealerWon = true)

        assertEquals(1, result.currentHealth)
        assertFalse(result.isPlayerDefeated)
    }

    @Test
    fun applyDealerRoundToPlayerHealth_whenDealerWinsAtOneHealth_setsDefeated() {
        val result = applyDealerRoundToPlayerHealth(currentHealth = 1, dealerWon = true)

        assertEquals(0, result.currentHealth)
        assertTrue(result.isPlayerDefeated)
    }

    @Test
    fun applyDealerRoundToPlayerHealth_whenDealerWins_neverDropsBelowZero() {
        val result = applyDealerRoundToPlayerHealth(currentHealth = 0, dealerWon = true)

        assertEquals(0, result.currentHealth)
        assertTrue(result.isPlayerDefeated)
    }

    @Test
    fun applyDealerRoundToPlayerHealth_whenDealerDoesNotWin_keepsHealth() {
        val result = applyDealerRoundToPlayerHealth(currentHealth = 2, dealerWon = false)

        assertEquals(2, result.currentHealth)
        assertFalse(result.isPlayerDefeated)
    }

    @Test
    fun healthConstants_matchGameDesign() {
        assertEquals(2, INITIAL_PLAYER_HEALTH)
        assertEquals(3, MAX_PLAYER_HEALTH)
    }
}
