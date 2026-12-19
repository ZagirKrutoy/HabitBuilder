package com.example.habittracker.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

import com.example.habittracker.model.HabitItem
import timber.log.Timber
import java.io.IOException
import org.json.JSONException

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
        Timber.d("add habits")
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
        Timber.d("remove habits")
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
        Timber.d("save habits")
        val jsonArray = JSONArray()

        habits.forEach { habit ->
            jsonArray.put(habit.json)
        }

        file.writeText(
            jsonArray.toString(2),
            Charsets.UTF_8
        )
    }

    fun load(): Boolean {
        if (!file.exists()) {
            habits.clear()
            return true
        }
        val records = try {
            JSONArray(file.readText())
        } catch (error: IOException) {
            Timber.e(error, "Cannot read %s", fileName)
            return false
        } catch (error: JSONException) {
            Timber.e(error, "Invalid JSON in %s", fileName)
            return false
        }
        val loaded = mutableListOf<HabitItem>()
        for (index in 0 until records.length()) {
            val record = records.opt(index) as? JSONObject
            val habit = record?.let(::parse)
            if (habit == null) {
                Timber.w("Skipping invalid record %d in %s", index, fileName)
            } else {
                loaded.add(habit)
            }
        }
        if (records.length() > 0 && loaded.isEmpty()) return false
        habits.clear()
        habits.addAll(loaded.distinctBy { it.uid })
        return true
    }
}
