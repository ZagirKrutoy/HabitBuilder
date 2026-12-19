package com.example.habittracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.HabitImportException
import com.example.habittracker.data.HabitService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber

class HabitViewModel(private val service: HabitService) : ViewModel() {
    private val current = MutableStateFlow(HabitState())
    val state = current.asStateFlow()
    private val commands = Channel<HabitAction>(Channel.UNLIMITED)
    private val refresh = Channel<Unit>(Channel.CONFLATED)
    private val notices = Channel<String>(Channel.BUFFERED)
    val events = notices.receiveAsFlow()

    init {
        viewModelScope.launch {
            service.items.catch { report(it) }.collect { applyAction(HabitAction.Loaded(it)) }
        }
        viewModelScope.launch {
            for (action in commands) {
                try {
                    execute(action)
                } catch (error: Exception) {
                    report(error)
                }
            }
        }
        viewModelScope.launch {
            for (request in refresh) {
                try {
                    service.synchronize()
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    Timber.w(error, "Sync failed")
                    notices.send("Синхронизация не удалась. Локальные изменения сохранены.")
                }
            }
        }
        dispatch(HabitAction.Load)
    }

    fun dispatch(action: HabitAction) {
        commands.trySend(action)
    }

    private fun applyAction(action: HabitAction) {
        current.update { reduce(it, action) }
    }

    private suspend fun execute(action: HabitAction) {
        val pending = current.value.pendingDeletes
        if (action is HabitAction.CommitDelete && action.uid != pending.firstOrNull()) return
        if (action is HabitAction.Undo && action.uid != pending.firstOrNull()) return
        applyAction(action)
        when (action) {
            HabitAction.Load -> service.load()
            is HabitAction.Save -> service.save(action.item)
            is HabitAction.AddBrick -> service.addBrick(action.uid)
            is HabitAction.CommitDelete -> service.delete(action.uid)
            is HabitAction.Delete, is HabitAction.Undo, is HabitAction.Loaded,
            HabitAction.Finished, is HabitAction.Failed -> return
        }
        applyAction(HabitAction.Finished)
        refresh.trySend(Unit)
    }

    private suspend fun report(error: Throwable) {
        if (error is CancellationException) throw error
        Timber.w(error, "Habit operation failed")
        val message = if (error is HabitImportException) {
            "Не удалось импортировать habits.json. При следующем запуске повторим попытку."
        } else {
            "Не удалось прочитать или сохранить цели."
        }
        applyAction(HabitAction.Failed(message))
        notices.send(message)
    }
}
