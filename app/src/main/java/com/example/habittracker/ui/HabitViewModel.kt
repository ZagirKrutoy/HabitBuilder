package com.example.habittracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.HabitService
import com.example.habittracker.data.HabitImportException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber

class HabitViewModel(private val service: HabitService) : ViewModel() {
    private val current = MutableStateFlow(HabitState())
    val state = current.asStateFlow()
    private val notices = Channel<String>(Channel.BUFFERED)
    val events = notices.receiveAsFlow()

    init {
        viewModelScope.launch {
            service.items.catch { report(it) }.collect { dispatch(HabitAction.Loaded(it)) }
        }
        dispatch(HabitAction.Load)
    }

    private suspend fun report(error: Throwable) {
        if (error is CancellationException) throw error
        Timber.w(error, "Habit operation failed")
        val message = if (error is HabitImportException) {
            "Не удалось импортировать habits.json. При следующем запуске повторим попытку."
        } else {
            "Ошибка при работе с данными. Проверьте подключение и повторите попытку."
        }
        dispatch(HabitAction.Failed(message))
        notices.send(message)
    }

    fun dispatch(action: HabitAction) {
        current.update { reduce(it, action) }
        viewModelScope.launch {
            try {
                when (action) {
                    HabitAction.Load -> service.load()
                    is HabitAction.Save -> service.save(action.item)
                    is HabitAction.AddBrick -> service.addBrick(action.uid)
                    is HabitAction.Delete -> service.delete(action.uid)
                    is HabitAction.Loaded, is HabitAction.Failed -> Unit
                }
            } catch (e: Exception) {
                report(e)
            }
        }
    }
}
