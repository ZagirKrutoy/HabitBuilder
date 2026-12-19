package com.example.habittracker.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class BrickLayoutTest {
    @Test fun roofRowHasRoomForTheLastBrick() {
        val ten = BrickLayout(10)
        assertEquals(listOf(3, 4, 3), (0 until ten.rows).map(ten::columns))
        assertEquals(2, ten.fullRows(9))
        assertEquals(3, ten.fullRows(10))
        val eleven = BrickLayout(11)
        assertEquals(listOf(4, 3, 4), (0 until eleven.rows).map(eleven::columns))
    }

    @Test fun capacityIsExactEvenAtTheLimits() {
        for (total in listOf(1, 2, 4, 31, 100, Int.MAX_VALUE)) {
            val layout = BrickLayout(total)
            assertEquals(0, layout.capacity(0))
            assertEquals(total, layout.capacity(layout.rows))
            assertEquals(layout.rows - 1, layout.fullRows(total - 1))
        }
    }
}
