package com.example.buckshotandcrosses.game

const val INVENTORY_SLOT_COUNT = 2

fun addItemToInventoryIfSpace(
    slots: List<GameItem?>,
    itemToAdd: GameItem,
): List<GameItem?> {
    val emptyIndex = slots.indexOfFirst { it == null }
    if (emptyIndex == -1) return slots

    return slots.toMutableList().apply {
        this[emptyIndex] = itemToAdd
    }
}
