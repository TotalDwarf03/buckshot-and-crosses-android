package com.example.buckshotandcrosses.game

const val MIN_SHELL_COUNT = 3
const val MAX_SHELL_COUNT = 5

private val winningCombinations = listOf(
    listOf(0, 1, 2),
    listOf(3, 4, 5),
    listOf(6, 7, 8),
    listOf(0, 3, 6),
    listOf(1, 4, 7),
    listOf(2, 5, 8),
    listOf(0, 4, 8),
    listOf(2, 4, 6),
)

fun generateShells(): List<ShellType> {
    val shellTypes = listOf(ShellType.X, ShellType.O, ShellType.BLANK)

    // Keep between MIN and MAX shells, always including at least one X and one O.
    val shellCount = (MIN_SHELL_COUNT..MAX_SHELL_COUNT).random()
    val shells = mutableListOf(ShellType.X, ShellType.O)
    repeat(shellCount - 2) {
        shells.add(shellTypes.random())
    }
    shells.shuffle()

    return shells
}

fun buildSortedShellPreview(shells: List<ShellType>): List<ShellType> {
    val shellSortOrder = mapOf(
        ShellType.X to 0,
        ShellType.O to 1,
        ShellType.BLANK to 2,
    )

    // Reveal in deterministic order so players see composition, not firing order.
    return shells.sortedBy { shellSortOrder[it] ?: Int.MAX_VALUE }
}

fun resolveShot(
    board: List<ShellType?>,
    shell: ShellType,
    cellIndex: Int,
): ShotResolution {
    if (shell == ShellType.BLANK) {
        return ShotResolution(
            board = board,
            firedShell = shell,
            wasMarkPlaced = false,
            isWin = false,
            isDraw = false,
        )
    }

    val updatedBoard = board.toMutableList().apply {
        this[cellIndex] = shell
    }

    val win = checkWin(updatedBoard, cellIndex)
    val draw = updatedBoard.all { it != null }

    return ShotResolution(
        board = updatedBoard,
        firedShell = shell,
        wasMarkPlaced = true,
        isWin = win,
        isDraw = draw,
    )
}

fun checkWin(board: List<ShellType?>, cellIndex: Int): Boolean {
    for (combination in winningCombinations.filter { cellIndex in it }) {
        val uniqueValues =
            setOf(board[combination[0]], board[combination[1]], board[combination[2]])

        if (uniqueValues.size == 1 && uniqueValues.first() != null) {
            return true
        }
    }
    return false
}
