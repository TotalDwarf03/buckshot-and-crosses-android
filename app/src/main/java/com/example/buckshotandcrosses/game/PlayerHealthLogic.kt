package com.example.buckshotandcrosses.game

const val INITIAL_PLAYER_HEALTH = 2
const val MAX_PLAYER_HEALTH = 3

data class PlayerHealthState(
    val currentHealth: Int,
    val isPlayerDefeated: Boolean,
)

fun applyDealerRoundToPlayerHealth(
    currentHealth: Int,
    dealerWon: Boolean,
): PlayerHealthState {
    if (!dealerWon) {
        return PlayerHealthState(
            currentHealth = currentHealth.coerceAtLeast(0),
            isPlayerDefeated = currentHealth <= 0,
        )
    }

    val updatedHealth = (currentHealth - 1).coerceAtLeast(0)
    return PlayerHealthState(
        currentHealth = updatedHealth,
        isPlayerDefeated = updatedHealth == 0,
    )
}
