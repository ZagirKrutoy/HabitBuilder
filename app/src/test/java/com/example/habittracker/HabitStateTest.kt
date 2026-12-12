package com.example.habittracker

import com.example.habittracker.ui.*
import com.example.habittracker.model.HabitItem
import org.junit.Assert.*
import org.junit.Test

class HabitStateTest {
    @Test fun failedRefreshKeepsVisibleHouses() {
        val items = listOf(HabitItem(title = "Читать", targetCount = 3))
        val old = reduce(HabitState(), HabitAction.Loaded(items))
        val result = reduce(old, HabitAction.Failed("Ошибка"))
        assertEquals(items, result.items)
        assertFalse(result.loading)
        assertEquals("Ошибка", result.error)
    }
}
