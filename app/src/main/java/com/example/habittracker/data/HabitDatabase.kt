package com.example.habittracker.data

import androidx.room.*
import com.example.habittracker.model.*
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Entity(tableName = "habits")
data class HabitRow(
    @PrimaryKey val uid: String, val title: String, val description: String?,
    val category: String, val targetCount: Int, val completedCount: Int,
    val deadline: Long?, val color: Int, val createdAt: Long, val priority: Int
) {
    fun model() = HabitItem(uid, title, description, HabitCategory.valueOf(category), targetCount,
        completedCount, deadline?.let(::Date), color, createdAt, when (priority) { 0 -> Priority.LOW; 2 -> Priority.HIGH; else -> Priority.NORMAL })
}

fun HabitItem.row() = HabitRow(uid, title, description, category.name, targetCount, completedCount,
    deadline?.time, color, createdAt, when (priority) { Priority.LOW -> 0; Priority.NORMAL -> 1; Priority.HIGH -> 2 })

@Entity(tableName = "imports")
data class ImportRecord(@PrimaryKey val name: String)

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt, uid") fun observe(): Flow<List<HabitRow>>
    @Query("SELECT * FROM habits WHERE uid = :uid") suspend fun get(uid: String): HabitRow?
    @Upsert suspend fun save(item: HabitRow)
    @Upsert suspend fun saveAll(items: List<HabitRow>)
    @Query("DELETE FROM habits WHERE uid = :uid") suspend fun delete(uid: String)
    @Query("DELETE FROM habits") suspend fun clear()
    @Query("SELECT EXISTS(SELECT 1 FROM imports WHERE name = 'habits.json')") suspend fun imported(): Boolean
    @Insert suspend fun markImported(record: ImportRecord)
}

@Database(entities = [HabitRow::class, ImportRecord::class], version = 2, exportSchema = true)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habits(): HabitDao
}

