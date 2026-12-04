package com.example.habittracker.model

import android.graphics.Color
import java.util.Date
import java.util.UUID

enum class Priority { LOW, NORMAL, HIGH }

data class HabitItem(
    val uid: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val category: HabitCategory = HabitCategory.OTHER,
    val targetCount: Int,
    val completedCount: Int = 0,
    val deadline: Date? = null,
    val color: Int = Color.WHITE,
    val createdAt: Long = System.currentTimeMillis(),
    val priority: Priority = Priority.NORMAL
) {

    init {
        require(title.isNotBlank()) {
            "Название привычки не должно быть пустым"
        }

        require(targetCount > 0) {
            "Цель должна содержать хотя бы одно выполнение"
        }

        require(completedCount >= 0) {
            "Количество выполнений не может быть отрицательным"
        }

        require(completedCount <= targetCount) {
            "Количество выполнений не может превышать цель"
        }
    }

    val isDone: Boolean
        get() = completedCount >= targetCount

    val progress: Float
        get() = completedCount.toFloat() / targetCount

    fun increaseProgress(): HabitItem {
        if (isDone) {
            return this
        }

        return copy(
            completedCount = completedCount + 1
        )
    }

    fun decreaseProgress(): HabitItem {
        if (completedCount == 0) {
            return this
        }

        return copy(
            completedCount = completedCount - 1
        )
    }
}

