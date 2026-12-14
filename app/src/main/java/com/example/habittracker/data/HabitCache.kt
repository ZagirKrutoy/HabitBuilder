package com.example.habittracker.data

import com.example.habittracker.model.HabitItem
import com.example.habittracker.storage.HabitStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext

interface HabitCache {
    val items: Flow<List<HabitItem>>
    suspend fun initialize()
    suspend fun get(uid: String): HabitItem?
    suspend fun replace(items: List<HabitItem>)
    suspend fun save(item: HabitItem)
    suspend fun delete(uid: String)
}

class FileHabitCache(private val storage: HabitStorage) : HabitCache {
    private val current = MutableStateFlow(emptyList<HabitItem>())
    override val items = current.asStateFlow()
    override suspend fun initialize() = withContext(Dispatchers.IO) {
        storage.load()
        current.value = storage.items
    }
    override suspend fun get(uid: String) = current.value.find { it.uid == uid }
    override suspend fun replace(items: List<HabitItem>) = write {
        storage.items.forEach { storage.remove(it.uid) }
        items.forEach(storage::add)
    }
    override suspend fun save(item: HabitItem) = write { storage.add(item) }
    override suspend fun delete(uid: String) = write { storage.remove(uid) }

    private suspend fun write(change: () -> Unit) = withContext(Dispatchers.IO) {
        change()
        storage.save()
        current.value = storage.items
    }
}
