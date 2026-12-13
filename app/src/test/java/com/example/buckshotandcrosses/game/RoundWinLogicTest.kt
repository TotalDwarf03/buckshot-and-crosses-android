package com.example.buckshotandcrosses.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoundWinLogicTest {
    @Test
    fun applyPlayerRoundWinProgress_whenPlayerWins_incrementsRoundWins() {
        val result = applyPlayerRoundWinProgress(currentRoundWins = 0, playerWonRound = true)

        assertEquals(1, result.currentRoundWins)
        assertFalse(result.isPlayerVictorious)
    }

    @Test
    fun applyPlayerRoundWinProgress_whenPlayerReachesTwoWins_setsVictorious() {
        val result = applyPlayerRoundWinProgress(currentRoundWins = 1, playerWonRound = true)

        assertEquals(2, result.currentRoundWins)
        assertTrue(result.isPlayerVictorious)
    }

    @Test
    fun applyPlayerRoundWinProgress_whenAlreadyAtTarget_doesNotExceedRequiredWins() {
        val result = applyPlayerRoundWinProgress(currentRoundWins = 2, playerWonRound = true)

        assertEquals(2, result.currentRoundWins)
        assertTrue(result.isPlayerVictorious)
    }

    @Test
    fun applyPlayerRoundWinProgress_whenPlayerDoesNotWin_keepsRoundWins() {
        val result = applyPlayerRoundWinProgress(currentRoundWins = 1, playerWonRound = false)

        assertEquals(1, result.currentRoundWins)
        assertFalse(result.isPlayerVictorious)
    }

    @Test
    fun roundWinConstants_matchGameDesign() {
        assertEquals(0, INITIAL_ROUND_WINS)
        assertEquals(2, REQUIRED_ROUND_WINS)
    }
}
