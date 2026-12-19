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

// Versions before server sync also used numeric IDs and "habit-<number>".
private val legacyId = Regex("""(?:habit-)?[0-9]+""")

private fun JSONObject.integer(key: String): Long = when (val value = opt(key)) {
    is Int -> value.toLong()
    is Long -> value
    else -> throw IllegalArgumentException("Expected integer for $key")
}

private fun JSONObject.intValue(key: String): Int {
    val value = integer(key)
    require(value in Int.MIN_VALUE..Int.MAX_VALUE)
    return value.toInt()
}

private fun JSONObject.string(key: String) = requireNotNull(opt(key) as? String)

fun parse(json: JSONObject): HabitItem? {
    return try {
        val uid = json.string(KEY_UID)
        if (!legacyId.matches(uid)) {
            require(java.util.UUID.fromString(uid).toString().equals(uid, ignoreCase = true))
        }
        HabitItem(
            uid = uid,
            title = json.string(KEY_TITLE),
            description = if (json.isNull(KEY_DESCRIPTION)) null else json.string(KEY_DESCRIPTION),
            category = if (json.has(KEY_CATEGORY)) HabitCategory.valueOf(json.string(KEY_CATEGORY)) else HabitCategory.OTHER,
            targetCount = json.intValue(KEY_TARGET_COUNT),
            completedCount = if (json.has(KEY_COMPLETED_COUNT)) json.intValue(KEY_COMPLETED_COUNT) else 0,
            deadline = if (json.isNull(KEY_DEADLINE)) null else Date(json.integer(KEY_DEADLINE)),
            priority = if (json.has("priority")) Priority.valueOf(json.string("priority")) else Priority.NORMAL,
            createdAt = if (json.has("createdAt")) json.integer("createdAt") else 0L,
            color = if (json.has(KEY_COLOR)) json.intValue(KEY_COLOR) else Color.WHITE
        )
    } catch (error: IllegalArgumentException) {
        null
    }
}
