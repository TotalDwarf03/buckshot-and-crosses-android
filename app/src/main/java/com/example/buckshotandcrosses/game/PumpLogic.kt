package com.example.buckshotandcrosses.game

data class PumpResolution(
    val ejectedShell: ShellType,
    val remainingShells: List<ShellType>,
    val nextTurn: Turn,
)

fun resolvePump(shells: List<ShellType>, currentTurn: Turn): PumpResolution? {
    val ejectedShell = shells.firstOrNull() ?: return null
    val remainingShells = shells.drop(1)
    val nextTurn = if (ejectedShell == ShellType.BLANK) {
        currentTurn
    } else {
        currentTurn.nextTurn()
    }

    return PumpResolution(
        ejectedShell = ejectedShell,
        remainingShells = remainingShells,
        nextTurn = nextTurn,
    )
}

fun shouldDealerPump(shells: List<ShellType>): Boolean = mostLikelyShell(shells) == ShellType.BLANK

private fun Turn.nextTurn(): Turn = when (this) {
    Turn.PLAYER -> Turn.DEALER
    Turn.DEALER -> Turn.PLAYER
}
