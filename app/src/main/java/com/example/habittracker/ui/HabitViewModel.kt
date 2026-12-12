package com.example.habittracker.ui

import androidx.lifecycle.ViewModel
import com.example.habittracker.data.HabitService
import kotlinx.coroutines.flow.*

class HabitViewModel(private val service: HabitService) : ViewModel() {
    private val current = MutableStateFlow(HabitState())
    val state = current.asStateFlow()

    init { dispatch(HabitAction.Load) }

    fun dispatch(action: HabitAction) {
        current.update { reduce(it, action) }
        try {
            val result = when (action) {
                HabitAction.Load -> service.load()
                is HabitAction.Save -> service.save(action.item)
                is HabitAction.Delete -> service.delete(action.uid)
                is HabitAction.Loaded, is HabitAction.Failed -> return
            }
            dispatch(HabitAction.Loaded(result))
        } catch (e: java.io.IOException) {
            dispatch(HabitAction.Failed("Не удалось сохранить или прочитать цели"))
        }
    }
}
