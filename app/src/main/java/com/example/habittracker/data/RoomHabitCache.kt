package com.example.habittracker.data

import androidx.room.withTransaction
import com.example.habittracker.model.HabitItem
import com.example.habittracker.storage.HabitStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class HabitImportException : java.io.IOException("Не удалось прочитать файл целей")

class RoomHabitCache(private val db: HabitDatabase, private val legacy: HabitStorage) : HabitCache {
    private val dao = db.habits()
    override val items = dao.observe().map { rows -> rows.map(HabitRow::model) }

    override suspend fun initialize() = withContext(Dispatchers.IO) {
        db.withTransaction {
            if (!dao.imported()) {
                if (!legacy.load()) throw HabitImportException()
                dao.saveAll(legacy.items.map(HabitItem::row))
                dao.markImported(ImportRecord("habits.json"))
            }
        }
    }
    override suspend fun get(uid: String) = dao.get(uid)?.model()
    override suspend fun save(item: HabitItem) = dao.save(item.row())
    override suspend fun delete(uid: String) = dao.delete(uid)
    override suspend fun replace(items: List<HabitItem>) = db.withTransaction {
        dao.clear()
        dao.saveAll(items.map(HabitItem::row))
    }
}
