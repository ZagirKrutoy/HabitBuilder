package com.example.habittracker.data

import com.example.habittracker.model.HabitItem
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class HabitService(private val cache: HabitCache, private val remote: HabitRemote) {
    val items = cache.items
    private val operations = Mutex()

    suspend fun load() = operations.withLock {
        cache.initialize()
        remote.load()?.let { cache.replace(it) }
    }
    suspend fun save(item: HabitItem) = operations.withLock {
        cache.save(item)
        remote.save(item)
    }
    suspend fun delete(uid: String) = operations.withLock {
        cache.delete(uid)
        remote.delete(uid)
    }
}
