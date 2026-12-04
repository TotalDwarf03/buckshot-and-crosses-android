package com.example.buckshotandcrosses

import org.junit.Assert.assertTrue
import org.junit.Test

class ShellGenerationTest {
    val repeats = 30

    @Test
    fun generateShells_sizeIsAlwaysBetweenThreeAndFive() {
        repeat(repeats) {
            val shells = generateShells()
            assertTrue("Expected 3..5 shells, got ${shells.size}", shells.size in 3..5)
        }
    }

    @Test
    fun generateShells_alwaysContainsAtLeastOneXAndOneO() {
        repeat(repeats) {
            val shells = generateShells()
            assertTrue("Missing x in $shells", shells.contains("x"))
            assertTrue("Missing o in $shells", shells.contains("o"))
        }
    }
}

