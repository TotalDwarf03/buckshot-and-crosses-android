package com.example.buckshotandcrosses.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DealerLogicTest {
    @Test
    fun dealerTurn_usesMostLikelyShellAndTakesWinningMove() {
        val board = listOf(
            ShellType.X, ShellType.X, null,
            null, ShellType.O, null,
            null, null, null,
        )

        val result = dealerTurn(
            GameState(
                board = board,
                shells = listOf(ShellType.X, ShellType.X, ShellType.O),
            ),
        )

        assertEquals(ShellType.X, result.firedShell)
        assertEquals(ShellType.X, result.board[2])
        assertTrue(result.isWin)
    }

    @Test
    fun dealerTurn_takesDefensiveMoveWhenOpponentCanWin() {
        val board = listOf(
            ShellType.O, ShellType.O, null,
            null, ShellType.X, null,
            null, null, null,
        )

        val result = dealerTurn(
            GameState(
                board = board,
                shells = listOf(ShellType.X, ShellType.O, ShellType.X),
            ),
        )

        assertEquals(ShellType.X, result.firedShell)
        assertEquals(ShellType.X, result.board[2])
        assertFalse(result.isWin)
    }

    @Test
    fun dealerTurn_choosesRandomPlayableCellWhenNoTacticalMoveExists() {
        val board = listOf(
            ShellType.X, ShellType.O, ShellType.X,
            ShellType.O, ShellType.X, ShellType.O,
            ShellType.O, ShellType.X, null,
        )

        val result = dealerTurn(
            GameState(
                board = board,
                shells = listOf(ShellType.O, ShellType.O, ShellType.X),
            ),
        )

        assertEquals(ShellType.O, result.firedShell)
        assertEquals(ShellType.O, result.board[8])
    }

    @Test
    fun dealerTurn_withNoShells_returnsNoOpDrawResolution() {
        val board = List<ShellType?>(9) { null }

        val result = dealerTurn(GameState(board = board, shells = emptyList()))

        assertEquals(board, result.board)
        assertEquals(ShellType.BLANK, result.firedShell)
        assertFalse(result.wasMarkPlaced)
        assertFalse(result.isWin)
        assertTrue(result.isDraw)
    }
}
