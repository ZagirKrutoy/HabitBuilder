package com.example.habittracker


import com.example.habittracker.model.HabitItem
import org.junit.Assert.*
import org.junit.Test

class HabitItemTest {

    @Test
    fun createHabit() {
        val habit = HabitItem(
            title = "Читать",
            targetCount = 100
        )

        assertEquals("Читать", habit.title)
        assertEquals(100, habit.targetCount)
        assertEquals(0, habit.completedCount)
        assertFalse(habit.isDone)
    }

    @Test
    fun uidIsGenerated() {
        val first = HabitItem(
            title = "Читать",
            targetCount = 100
        )

        val second = HabitItem(
            title = "Спорт",
            targetCount = 50
        )

        assertNotEquals(first.uid, second.uid)
    }

    @Test
    fun increaseProgress() {
        val habit = HabitItem(
            title = "Читать",
            targetCount = 100,
            completedCount = 37
        )

        val updated = habit.increaseProgress()

        assertEquals(37, habit.completedCount)
        assertEquals(38, updated.completedCount)
    }

    @Test
    fun decreaseProgress() {
        val habit = HabitItem(
            title = "Читать",
            targetCount = 100,
            completedCount = 37
        )

        val updated = habit.decreaseProgress()

        assertEquals(37, habit.completedCount)
        assertEquals(36, updated.completedCount)
    }

    @Test
    fun completedHabit() {
        val habit = HabitItem(
            title = "Читать",
            targetCount = 10,
            completedCount = 10
        )

        assertTrue(habit.isDone)
    }

    @Test
    fun progressIsCalculated() {
        val habit = HabitItem(
            title = "Читать",
            targetCount = 100,
            completedCount = 37
        )

        assertEquals(
            0.37f,
            habit.progress,
            0.001f
        )
    }

    @Test
    fun cannotIncreaseCompletedHabit() {
        val habit = HabitItem(
            title = "Читать",
            targetCount = 10,
            completedCount = 10
        )

        val updated = habit.increaseProgress()

        assertEquals(10, updated.completedCount)
    }

    @Test
    fun cannotDecreaseBelowZero() {
        val habit = HabitItem(
            title = "Читать",
            targetCount = 10
        )

        val updated = habit.decreaseProgress()

        assertEquals(0, updated.completedCount)
    }
}
