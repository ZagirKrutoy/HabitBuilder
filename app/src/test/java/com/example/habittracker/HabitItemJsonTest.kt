package com.example.habittracker

import android.graphics.Color
import com.example.habittracker.model.HabitCategory
import com.example.habittracker.model.HabitItem
import com.example.habittracker.storage.json
import com.example.habittracker.storage.parse
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class HabitItemJsonTest {

    @Test
    fun serializeAndParseHabit() {
        val habit = HabitItem(
            uid = "habit-1",
            title = "Читать",
            description = "Перед сном",
            category = HabitCategory.EDUCATION,
            targetCount = 100,
            completedCount = 37,
            color = Color.RED
        )

        val restored = parse(habit.json)

        assertEquals(habit, restored)
    }

    @Test
    fun defaultValuesAreNotSaved() {
        val habit = HabitItem(
            uid = "habit-1",
            title = "Читать",
            targetCount = 100
        )

        val json = habit.json

        assertFalse(json.has("category"))
        assertFalse(json.has("completedCount"))
        assertFalse(json.has("color"))
        assertFalse(json.has("deadline"))
    }

    @Test
    fun missingOptionalFieldsUseDefaults() {
        val json = JSONObject()
            .put("uid", "habit-1")
            .put("title", "Читать")
            .put("targetCount", 100)

        val habit = parse(json)

        assertNotNull(habit)

        assertEquals(
            HabitCategory.OTHER,
            habit?.category
        )

        assertEquals(
            0,
            habit?.completedCount
        )
    }

    @Test
    fun missingTitleReturnsNull() {
        val json = JSONObject()
            .put("uid", "habit-1")
            .put("targetCount", 100)

        assertNull(parse(json))
    }

    @Test
    fun invalidTargetReturnsNull() {
        val json = JSONObject()
            .put("uid", "habit-1")
            .put("title", "Читать")
            .put("targetCount", 0)

        assertNull(parse(json))
    }

    @Test
    fun completedCountCannotExceedTarget() {
        val json = JSONObject()
            .put("uid", "habit-1")
            .put("title", "Читать")
            .put("targetCount", 100)
            .put("completedCount", 101)

        assertNull(parse(json))
    }

    @Test
    fun unknownCategoryReturnsNull() {
        val json = JSONObject()
            .put("uid", "habit-1")
            .put("title", "Читать")
            .put("targetCount", 100)
            .put("category", "UNKNOWN")

        assertNull(parse(json))
    }

    @Test
    fun roundTripKeepsDateAndColor() {
        val habit = HabitItem(
            uid = "habit-1",
            title = "Читать",
            targetCount = 100,
            completedCount = 37,
            deadline = java.util.Date(1000L),
            color = Color.RED
        )

        val restored = parse(habit.json)

        assertEquals(habit, restored)
    }

    @Test fun rejectsCoercionAndInvalidIds() {
        val goal = HabitItem(title = "Шаги", targetCount = 10)
        for ((key, value) in listOf(
            "uid" to "bad-id", "uid" to 123, "title" to 42, "targetCount" to "3",
            "completedCount" to 1.5, "color" to Long.MAX_VALUE, "description" to false,
            "deadline" to "tomorrow", "createdAt" to JSONObject.NULL
        )) {
            assertNull(key, parse(goal.json.put(key, value)))
        }
    }
}
