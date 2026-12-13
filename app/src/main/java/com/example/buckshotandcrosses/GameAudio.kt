package com.example.buckshotandcrosses

enum class GameSoundEffect {
    BLANK_SHOT,
    LIVE_SHOT,
    CIGARETTE,
    DEALER_TALK,
    FLASHLIGHT,
    ITEM_PICKUP,
    JAMMER,
    LOAD_SHELL,
    LOSE_HEALTH,
    PUMP_SHOTGUN,
    ROUND_LIGHT,
    VODKA,
}

data class GameAudioEvent(
    val id: Long,
    val effect: GameSoundEffect,
)


