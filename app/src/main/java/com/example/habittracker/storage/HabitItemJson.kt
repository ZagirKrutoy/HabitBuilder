package com.example.habittracker.storage


import com.example.habittracker.model.Priority
import android.graphics.Color
import org.json.JSONObject
import java.util.Date

import com.example.habittracker.model.HabitItem
import com.example.habittracker.model.HabitCategory


private const val KEY_UID = "uid"
private const val KEY_TITLE = "title"
private const val KEY_DESCRIPTION = "description"
private const val KEY_CATEGORY = "category"
private const val KEY_TARGET_COUNT = "targetCount"
private const val KEY_COMPLETED_COUNT = "completedCount"
private const val KEY_DEADLINE = "deadline"
private const val KEY_COLOR = "color"

val HabitItem.json: JSONObject
    get() = JSONObject().apply {
        put(KEY_UID, uid)
        put(KEY_TITLE, title)
        if (priority != Priority.NORMAL) put("priority", priority.name)
        put("createdAt", createdAt)

        description?.let {
            put(KEY_DESCRIPTION, it)
        }

        if (category != HabitCategory.OTHER) {
            put(KEY_CATEGORY, category.name)
        }

        put(KEY_TARGET_COUNT, targetCount)

        if (completedCount != 0) {
            put(KEY_COMPLETED_COUNT, completedCount)
        }

        deadline?.let {
            put(KEY_DEADLINE, it.time)
        }

        if (color != Color.WHITE) {
            put(KEY_COLOR, color)
        }
    }

fun parse(json: JSONObject): HabitItem? {
    return try {
        val uid = json.optString(KEY_UID)
            .takeIf { it.isNotBlank() }
            ?: return null

        val title = json.optString(KEY_TITLE)
            .takeIf { it.isNotBlank() }
            ?: return null

        val targetCount = json.optInt(KEY_TARGET_COUNT, -1)

        if (targetCount <= 0) {
            return null
        }

        val completedCount = json.optInt(
            KEY_COMPLETED_COUNT,
            0
        )

        if (completedCount < 0 || completedCount > targetCount) {
            return null
        }

        val categoryName = json.optString(
            KEY_CATEGORY,
            HabitCategory.OTHER.name
        )

        val category = HabitCategory.values()
            .firstOrNull { it.name == categoryName }
            ?: return null

        val description = if (
            json.has(KEY_DESCRIPTION) &&
            !json.isNull(KEY_DESCRIPTION)
        ) {
            json.optString(KEY_DESCRIPTION)
        } else {
            null
        }

        val deadline = if (
            json.has(KEY_DEADLINE) &&
            !json.isNull(KEY_DEADLINE)
        ) {
            if (!json.has(KEY_DEADLINE) ||
                json.opt(KEY_DEADLINE) !is Number
            ) {
                return null
            }

            Date(json.getLong(KEY_DEADLINE))
        } else {
            null
        }

        val color = if (
            json.has(KEY_COLOR) &&
            !json.isNull(KEY_COLOR)
        ) {
            if (json.opt(KEY_COLOR) !is Number) {
                return null
            }

            json.getInt(KEY_COLOR)
        } else {
            Color.WHITE
        }

        HabitItem(
            uid = uid,
            title = title,
            description = description,
            category = category,
            targetCount = targetCount,
            completedCount = completedCount,
            deadline = deadline,
            priority = Priority.valueOf(json.optString("priority", "NORMAL")),
            createdAt = json.optLong("createdAt", 0L),
            color = color
        )
    } catch (exception: Exception) {
        null
    }
}


