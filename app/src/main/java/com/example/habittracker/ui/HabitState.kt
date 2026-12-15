package com.example.habittracker.ui

import com.example.habittracker.model.HabitItem

// Список получает снимок целей и отправляет команды редактора, просмотра и удаления.
// Редактор отдаёт сохранённую цель. Дом отправляет подтверждённое выполнение.
// Только сервис обращается к хранилищу. Навигация зависит от маршрута и uid.
data class HabitState(val items: List<HabitItem> = emptyList(), val loading: Boolean = true, val error: String? = null)

sealed interface HabitAction {
    data object Load : HabitAction
    data class Save(val item: HabitItem) : HabitAction
    data class AddBrick(val uid: String) : HabitAction
    data class Delete(val uid: String) : HabitAction
    data class Loaded(val items: List<HabitItem>) : HabitAction
    data class Failed(val message: String) : HabitAction
}

fun reduce(state: HabitState, action: HabitAction): HabitState = when (action) {
    HabitAction.Load -> state.copy(loading = true, error = null)
    is HabitAction.Save, is HabitAction.AddBrick, is HabitAction.Delete -> state.copy(error = null)
    is HabitAction.Loaded -> HabitState(items = action.items, loading = false)
    is HabitAction.Failed -> state.copy(loading = false, error = action.message)
}

