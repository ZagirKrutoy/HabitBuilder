package com.example.habittracker.data

import com.example.habittracker.model.HabitItem
import com.example.habittracker.storage.HabitStorage

class HabitService(private val storage: HabitStorage) {
    fun load(): List<HabitItem> {
        storage.load()
        return storage.items
    }
    fun save(item: HabitItem): List<HabitItem> {
        storage.add(item)
        storage.save()
        return storage.items
    }
    fun delete(uid: String): List<HabitItem> {
        storage.remove(uid)
        storage.save()
        return storage.items
    }
}
