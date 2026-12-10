package com.example.buckshotandcrosses.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PumpLogicTest {
    @Test
    fun resolvePump_withBlankShell_consumesShellAndKeepsTurn() {
        val result = resolvePump(
            shells = listOf(ShellType.BLANK, ShellType.X),
            currentTurn = Turn.PLAYER,
        )

        requireNotNull(result)
        assertEquals(ShellType.BLANK, result.ejectedShell)
        assertEquals(listOf(ShellType.X), result.remainingShells)
        assertEquals(Turn.PLAYER, result.nextTurn)
    }

    @Test
    fun resolvePump_withLiveShell_consumesShellAndPassesTurn() {
        val result = resolvePump(
            shells = listOf(ShellType.X, ShellType.BLANK),
            currentTurn = Turn.PLAYER,
        )

        requireNotNull(result)
        assertEquals(ShellType.X, result.ejectedShell)
        assertEquals(listOf(ShellType.BLANK), result.remainingShells)
        assertEquals(Turn.DEALER, result.nextTurn)
    }

    @Test
    fun resolvePump_withNoShells_returnsNull() {
        val result = resolvePump(
            shells = emptyList(),
            currentTurn = Turn.PLAYER,
        )

        assertNull(result)
    }

    @Test
    fun shouldDealerPump_whenBlankIsMostLikely_returnsTrue() {
        val shouldPump = shouldDealerPump(
            shells = listOf(ShellType.BLANK, ShellType.BLANK, ShellType.X),
        )

        assertTrue(shouldPump)
    }

    @Test
    fun shouldDealerPump_whenLiveShellIsMostLikely_returnsFalse() {
        val shouldPump = shouldDealerPump(
            shells = listOf(ShellType.X, ShellType.X, ShellType.BLANK),
        )

        assertFalse(shouldPump)
    }
}
