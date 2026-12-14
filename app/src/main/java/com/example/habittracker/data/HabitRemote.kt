package com.example.habittracker.data

import com.example.habittracker.model.HabitItem
import kotlinx.coroutines.delay
import timber.log.Timber

interface HabitRemote {
    suspend fun load(): List<HabitItem>?
    suspend fun save(item: HabitItem)
    suspend fun delete(uid: String)
}

class SimulatedRemote : HabitRemote {
    override suspend fun load(): List<HabitItem>? {
        simulate("load")
        return null
    }
    override suspend fun save(item: HabitItem) = simulate("save ${item.uid}")
    override suspend fun delete(uid: String) = simulate("delete $uid")
    private suspend fun simulate(operation: String) {
        Timber.d("Backend: %s", operation)
        delay(150)
    }
}
