package com.example.habittracker

import com.example.habittracker.ui.*
import com.example.habittracker.model.HabitItem
import org.junit.Assert.*
import org.junit.Test

class HabitStateTest {
    @Test fun failedRefreshKeepsVisibleHouses() {
        val items = listOf(HabitItem(title = "Читать", targetCount = 3))
        val old = reduce(HabitState(), HabitAction.Loaded(items))
        val result = reduce(old, HabitAction.Failed("Ошибка"))
        assertEquals(items, result.items)
        assertEquals(Operation.Failed("Ошибка"), result.operation)
    }

    @Test fun undoUsesTheLatestRowAndKeepsOtherPendingDeletes() {
        val first = HabitItem(title = "Шаги", targetCount = 3)
        val second = first.copy(uid = "2")
        val initial = HabitState(listOf(first, second))
        val hidden = reduce(reduce(initial, HabitAction.Delete(first.uid)), HabitAction.Delete(second.uid))
        val updated = reduce(hidden, HabitAction.Loaded(listOf(first.increaseProgress(), second)))
        assertTrue(updated.visibleItems.isEmpty())
        val restored = reduce(updated, HabitAction.Undo(first.uid))
        assertEquals(listOf(first.increaseProgress()), restored.visibleItems)
        val deleting = reduce(restored, HabitAction.CommitDelete(second.uid))
        assertEquals(Operation.Deleting(second.uid), deleting.operation)
        assertEquals(listOf(first.increaseProgress()), reduce(deleting, HabitAction.Finished).items)
    }
}
