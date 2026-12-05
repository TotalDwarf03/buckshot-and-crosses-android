package com.example.buckshotandcrosses.game

enum class ShellType {
    X,
    O,
    BLANK,
}

data class GameState(
    val board: List<ShellType?> = List(9) { null },
    val shells: List<ShellType> = emptyList(),
)

data class ShotResolution(
    val board: List<ShellType?>,
    val firedShell: ShellType,
    val wasMarkPlaced: Boolean,
    val isWin: Boolean,
    val isDraw: Boolean,
)
