package com.example.habittracker

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.data.*
import com.example.habittracker.model.Priority
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class RoomMigrationTest {
    @Test fun upgradePreservesFieldsAndConvertsAllPriorities() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "migration-${UUID.randomUUID()}"
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val schema = assets.open("${HabitDatabase::class.java.name}/1.json").bufferedReader().use {
            JSONObject(it.readText()).getJSONObject("database")
        }
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { old ->
            val entities = schema.getJSONArray("entities")
            for (index in 0 until entities.length()) {
                val entity = entities.getJSONObject(index)
                old.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", entity.getString("tableName")))
            }
            for (priority in listOf("LOW", "NORMAL", "HIGH")) {
                old.execSQL("INSERT INTO habits VALUES (?, 'Читать', NULL, 'OTHER', 3, 2, NULL, -1, 123, ?)",
                    arrayOf(priority, priority))
            }
            old.version = 1
        }
        val db = Room.databaseBuilder(context, HabitDatabase::class.java, name)
            .addMigrations(priorityMigration).build()
        try {
            for (priority in Priority.entries) {
                val goal = requireNotNull(db.habits().get(priority.name)).model()
                assertEquals(priority, goal.priority)
                assertEquals(2, goal.completedCount)
                assertEquals(123L, goal.createdAt)
                assertNull(goal.deadline)
            }
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
    }
}
