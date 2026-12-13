package com.example.buckshotandcrosses.game

enum class GameItem(
    val displayName: String,
    val tooltip: String,
) {
    JAMMER(
        displayName = "Jammer",
        tooltip = "Skips dealer's next turn.",
    ),
    FLASHLIGHT(
        displayName = "Flashlight",
        tooltip = "Shows the chambered round without using it.",
    ),
    CIGARETTE_PACK(
        displayName = "Cigarette Pack",
        tooltip = "Increase health by 1.",
    ),
    EXPIRED_VODKA(
        displayName = "Expired Vodka",
        tooltip = "Pump without passing your turn.",
    ),
}
