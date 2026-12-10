package com.example.buckshotandcrosses.game

enum class ShellType {
    X,
    O,
    BLANK,
}

enum class Turn {
    PLAYER,
    DEALER,
}

data class GameState(
    val board: List<ShellType?> = List(9) { null },
    val shells: List<ShellType> = emptyList(),
    val turn: Turn = Turn.PLAYER,
)

data class ShotResolution(
    val board: List<ShellType?>,
    val firedShell: ShellType,
    val wasMarkPlaced: Boolean,
    val isWin: Boolean,
    val isDraw: Boolean,
)
