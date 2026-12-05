package com.example.habittracker.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

import com.example.habittracker.model.HabitItem
import com.example.habittracker.model.HabitCategory

class HabitStorage(
    context: Context,
    private val fileName: String = "habits.json"
) {

    private val file: File = File(
        context.filesDir,
        fileName
    )

    private val habits = mutableListOf<HabitItem>()

    val items: List<HabitItem>
        get() = habits.toList()

    fun add(item: HabitItem) {
        timber.log.Timber.d("add habits")
        val index = habits.indexOfFirst {
            it.uid == item.uid
        }

        if (index >= 0) {
            habits[index] = item
        } else {
            habits.add(item)
        }
    }

    fun remove(uid: String): Boolean {
        timber.log.Timber.d("remove habits")
        return habits.removeAll {
            it.uid == uid
        }
    }

    fun get(uid: String): HabitItem? {
        return habits.firstOrNull {
            it.uid == uid
        }
    }

    fun save() {
        timber.log.Timber.d("save habits")
        val jsonArray = JSONArray()

        habits.forEach { habit ->
            jsonArray.put(habit.json)
        }

        file.writeText(
            jsonArray.toString(2),
            Charsets.UTF_8
        )
    }

    fun load() {
        timber.log.Timber.d("load habits")
        if (!file.exists()) {
            habits.clear()
            return
        }

        try {
            val content = file.readText(
                Charsets.UTF_8
            )

            val jsonArray = JSONArray(content)

            val loadedHabits = mutableListOf<HabitItem>()

            for (index in 0 until jsonArray.length()) {
                val value = jsonArray.opt(index)

                if (value !is JSONObject) {
                    continue
                }

                val habit = parse(value)

                if (habit != null) {
                    loadedHabits.add(habit)
                }
            }

            habits.clear()
            habits.addAll(
                loadedHabits.distinctBy { it.uid }
            )

        } catch (exception: Exception) {
            habits.clear()
        }
    }
}
