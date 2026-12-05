package com.example.buckshotandcrosses.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildSortedShellPreviewTest {
    @Test
    fun buildSortedShellPreview_ordersShellsAsXThenOThenBlank() {
        val sorted = buildSortedShellPreview(
            listOf(ShellType.BLANK, ShellType.O, ShellType.X, ShellType.BLANK, ShellType.O),
        )

        assertEquals(
            listOf(ShellType.X, ShellType.O, ShellType.O, ShellType.BLANK, ShellType.BLANK),
            sorted,
        )
    }
}

class ResolveShotTest {
    @Test
    fun resolveShot_blankShell_doesNotChangeBoardOrEndRound() {
        val board = listOf(
            ShellType.X, null, null,
            null, ShellType.O, null,
            null, null, null,
        )

        val result = resolveShot(board = board, shell = ShellType.BLANK, cellIndex = 1)

        assertEquals(board, result.board)
        assertEquals(ShellType.BLANK, result.firedShell)
        assertFalse(result.wasMarkPlaced)
        assertFalse(result.isWin)
        assertFalse(result.isDraw)
    }

    @Test
    fun resolveShot_liveShell_placesMarkOnBoard() {
        val board = List<ShellType?>(9) { null }

        val result = resolveShot(board = board, shell = ShellType.X, cellIndex = 4)

        assertEquals(ShellType.X, result.board[4])
        assertTrue(result.wasMarkPlaced)
        assertFalse(result.isWin)
        assertFalse(result.isDraw)
    }

    @Test
    fun resolveShot_winningMove_setsIsWinTrue() {
        val board = listOf(
            ShellType.X, ShellType.X, null,
            null, null, null,
            null, null, null,
        )

        val result = resolveShot(board = board, shell = ShellType.X, cellIndex = 2)

        assertTrue(result.isWin)
        assertFalse(result.isDraw)
    }

    @Test
    fun resolveShot_finalCellNoWin_setsIsDrawTrue() {
        val board = listOf(
            ShellType.X, ShellType.O, ShellType.X,
            ShellType.X, ShellType.O, ShellType.O,
            ShellType.O, ShellType.X, null,
        )

        val result = resolveShot(board = board, shell = ShellType.X, cellIndex = 8)

        assertFalse(result.isWin)
        assertTrue(result.isDraw)
    }
}

class CheckWinTest {
    @Test
    fun checkWin_returnsTrueWhenLineIsComplete() {
        val board = listOf(
            ShellType.X, ShellType.X, ShellType.X,
            null, null, null,
            null, null, null,
        )

        assertTrue(checkWin(board, cellIndex = 2))
    }

    @Test
    fun checkWin_returnsFalseWhenLineIsMixed() {
        val board = listOf(
            ShellType.X, ShellType.O, ShellType.X,
            null, null, null,
            null, null, null,
        )

        assertFalse(checkWin(board, cellIndex = 2))
    }
}

class ShellGenerationTest {
    private val repeats = 30

    @Test
    fun generateShells_sizeIsAlwaysBetweenThreeAndFive() {
        repeat(repeats) {
            val shells = generateShells()
            assertTrue(
                "Expected $MIN_SHELL_COUNT..$MAX_SHELL_COUNT shells, got ${shells.size}",
                shells.size in MIN_SHELL_COUNT..MAX_SHELL_COUNT,
            )
        }
    }

    @Test
    fun generateShells_alwaysContainsAtLeastOneXAndOneO() {
        repeat(repeats) {
            val shells = generateShells()
            assertTrue("Missing X in $shells", shells.contains(ShellType.X))
            assertTrue("Missing O in $shells", shells.contains(ShellType.O))
        }
    }
}
