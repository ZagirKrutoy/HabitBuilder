package com.example.habittracker

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.habittracker.model.HabitItem
import com.example.habittracker.storage.HabitStorage
import org.junit.Assert
import org.junit.Test
import java.io.File
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class HabitStorageTest {

    private fun createStorage(
        fileName: String
    ): HabitStorage {
        val context =
            ApplicationProvider.getApplicationContext<
                    Context
                    >()

        return HabitStorage(
            context = context,
            fileName = fileName
        )
    }

    @Test
    fun addHabit() {
        val storage = createStorage("test-add.json")

        val habit = HabitItem(
            title = "Читать",
            targetCount = 100
        )

        storage.add(habit)

        Assert.assertEquals(1, storage.items.size)
    }

    @Test
    fun replaceHabitWithSameUid() {
        val storage = createStorage("test-replace.json")

        val habit = HabitItem(
            uid = "habit-1",
            title = "Читать",
            targetCount = 100
        )

        storage.add(habit)

        val updated = habit.copy(
            completedCount = 10
        )

        storage.add(updated)

        Assert.assertEquals(1, storage.items.size)

        Assert.assertEquals(
            10,
            storage.items.first().completedCount
        )
    }

    @Test
    fun removeHabit() {
        val storage = createStorage("test-remove.json")

        val habit = HabitItem(
            uid = "habit-1",
            title = "Читать",
            targetCount = 100
        )

        storage.add(habit)

        Assert.assertTrue(
            storage.remove("habit-1")
        )

        Assert.assertTrue(storage.items.isEmpty())
    }

    @Test
    fun removeMissingHabit() {
        val storage = createStorage("test-missing.json")

        Assert.assertFalse(
            storage.remove("unknown")
        )
    }

    @Test
    fun saveAndLoad() {
        val fileName = "test-save-load.json"

        val context =
            ApplicationProvider.getApplicationContext<
                    Context
                    >()

        val file = File(
            context.filesDir,
            fileName
        )

        file.delete()

        val storage = createStorage(fileName)

        val habit = HabitItem(
            uid = "habit-1",
            title = "Читать",
            targetCount = 100,
            completedCount = 37
        )

        storage.add(habit)
        storage.save()

        val loadedStorage = createStorage(fileName)

        loadedStorage.load()

        Assert.assertEquals(
            listOf(habit),
            loadedStorage.items
        )

        file.delete()
    }

    @Test
    fun missingFileLoadsEmptyList() {
        val storage = createStorage(
            "missing-file.json"
        )

        storage.load()

        Assert.assertTrue(storage.items.isEmpty())
    }

    @Test
    fun malformedFileDoesNotCrash() {
        val context =
            ApplicationProvider.getApplicationContext<
                    Context
                    >()

        val file = File(
            context.filesDir,
            "malformed.json"
        )

        file.writeText(
            "this is not valid json"
        )

        val storage = createStorage(
            "malformed.json"
        )

        storage.load()

        Assert.assertTrue(storage.items.isEmpty())

        file.delete()
    }

    @Test
    fun invalidHabitIsSkipped() {
        val context =
            ApplicationProvider.getApplicationContext<
                    Context
                    >()

        val file = File(
            context.filesDir,
            "invalid-habit.json"
        )

        file.writeText(
            """
            [
                {
                    "uid": "1",
                    "title": "Читать",
                    "targetCount": 100
                },
                {
                    "uid": "2",
                    "targetCount": 100
                }
            ]
            """.trimIndent()
        )

        val storage = createStorage(
            "invalid-habit.json"
        )

        storage.load()

        Assert.assertEquals(1, storage.items.size)

        Assert.assertEquals(
            "Читать",
            storage.items.first().title
        )

        file.delete()
    }
}