package com.example.buckshotandcrosses.game

const val INITIAL_ROUND_WINS = 0
const val REQUIRED_ROUND_WINS = 2

data class RoundWinProgress(
    val currentRoundWins: Int,
    val isPlayerVictorious: Boolean,
)

fun applyPlayerRoundWinProgress(
    currentRoundWins: Int,
    playerWonRound: Boolean,
): RoundWinProgress {
    if (!playerWonRound) {
        val normalizedWins = currentRoundWins.coerceAtLeast(0)
        return RoundWinProgress(
            currentRoundWins = normalizedWins,
            isPlayerVictorious = normalizedWins >= REQUIRED_ROUND_WINS,
        )
    }

    val updatedWins = (currentRoundWins + 1).coerceAtMost(REQUIRED_ROUND_WINS)
    return RoundWinProgress(
        currentRoundWins = updatedWins,
        isPlayerVictorious = updatedWins >= REQUIRED_ROUND_WINS,
    )
}
