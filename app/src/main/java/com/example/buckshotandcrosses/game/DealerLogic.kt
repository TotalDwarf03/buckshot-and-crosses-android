package com.example.buckshotandcrosses.game

fun dealerTurn(
    state: GameState,
): ShotResolution {
    // Get the most likely shell to be shot next
    // If the function returns null, an error has happened so return a blank shot and trigger a draw
    val assumedShell = mostLikelyShell(state.shells) ?: return ShotResolution(
        board = state.board,
        firedShell = ShellType.BLANK,
        wasMarkPlaced = false,
        isWin = false,
        isDraw = true,
    )

    // Get playable (empty) grid cells
    val playableCellIndices = state.board.mapIndexedNotNull { index, shell ->
        if (shell == null) index else null
    }

    // If there are no playable cells, trigger a draw
    if (playableCellIndices.isEmpty()) {
        return ShotResolution(
            board = state.board,
            firedShell = assumedShell,
            wasMarkPlaced = false,
            isWin = false,
            isDraw = true,
        )
    }

    // Find winning and defensive moves
    val winningCell = findWinningCell(state.board, playableCellIndices, assumedShell)
    val defensiveCell = findDefensiveCell(state.board, playableCellIndices, assumedShell)

    // Pick target cells (winning moves -> defensive moves -> random move)
    val targetCell = winningCell ?: defensiveCell ?: playableCellIndices.random()

    return resolveShot(
        board = state.board,
        shell = assumedShell,
        cellIndex = targetCell,
    )
}

private fun mostLikelyShell(shells: List<ShellType>): ShellType? {
    if (shells.isEmpty()) return null

    val shellPriority = listOf(ShellType.X, ShellType.O, ShellType.BLANK)
    return shellPriority
        .maxByOrNull { candidate -> shells.count { it == candidate } }
}

private fun findWinningCell(
    board: List<ShellType?>,
    playableCellIndices: List<Int>,
    shell: ShellType,
): Int? {
    if (shell == ShellType.BLANK) return null

    return playableCellIndices.firstOrNull { cellIndex ->
        resolveShot(board, shell, cellIndex).isWin
    }
}

private fun findDefensiveCell(
    board: List<ShellType?>,
    playableCellIndices: List<Int>,
    shell: ShellType,
): Int? {
    if (shell == ShellType.BLANK) return null

    val opponentShell = when (shell) {
        ShellType.X -> ShellType.O
        ShellType.O -> ShellType.X
        ShellType.BLANK -> return null
    }

    return playableCellIndices.firstOrNull { cellIndex ->
        resolveShot(board, opponentShell, cellIndex).isWin
    }
}
