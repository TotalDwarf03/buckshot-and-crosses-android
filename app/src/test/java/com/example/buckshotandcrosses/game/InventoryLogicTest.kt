package com.example.buckshotandcrosses.game

import org.junit.Assert.assertEquals
import org.junit.Test

class InventoryLogicTest {
    @Test
    fun addItemToInventoryIfSpace_putsItemInFirstEmptySlot() {
        val slots = listOf<GameItem?>(null, GameItem.JAMMER)

        val result = addItemToInventoryIfSpace(slots, GameItem.FLASHLIGHT)

        assertEquals(listOf(GameItem.FLASHLIGHT, GameItem.JAMMER), result)
    }

    @Test
    fun addItemToInventoryIfSpace_whenNoSpace_keepsSlotsUnchanged() {
        val slots = listOf(GameItem.JAMMER, GameItem.FLASHLIGHT)

        val result = addItemToInventoryIfSpace(slots, GameItem.CIGARETTE_PACK)

        assertEquals(slots, result)
    }

    @Test
    fun inventorySlotCount_matchesDesign() {
        assertEquals(2, INVENTORY_SLOT_COUNT)
    }
}
