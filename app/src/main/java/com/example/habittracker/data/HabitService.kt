package com.example.habittracker.data

import com.example.habittracker.model.HabitItem
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class HabitService(private val cache: HabitCache, private val sync: CourseSync) {
    val items = cache.items
    private val operations = Mutex()

    suspend fun load() = operations.withLock {
        cache.initialize()
        sync.restore(cache)
        sync.synchronize(cache)
    }
    suspend fun save(item: HabitItem) = operations.withLock {
        store(item)
    }

    suspend fun addBrick(uid: String) = operations.withLock {
        val current = cache.get(uid) ?: return@withLock
        if (!current.isDone) store(current.increaseProgress())
    }

    private suspend fun store(item: HabitItem) {
        sync.stage(item.uid, item)
        cache.save(item)
        sync.synchronize(cache)
    }
    suspend fun delete(uid: String) = operations.withLock {
        sync.stage(uid, null)
        cache.delete(uid)
        sync.synchronize(cache)
    }
}

