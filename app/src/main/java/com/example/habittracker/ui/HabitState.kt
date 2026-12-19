package com.example.habittracker.ui

import com.example.habittracker.model.HabitItem

sealed interface Operation {
    data object Loading : Operation
    data object Ready : Operation
    data class Saving(val uid: String) : Operation
    data class Deleting(val uid: String) : Operation
    data class Failed(val message: String) : Operation
}

data class HabitState(
    val items: List<HabitItem> = emptyList(),
    val operation: Operation = Operation.Loading,
    val pendingDeletes: List<String> = emptyList()
) {
    val visibleItems get() = items.filterNot { it.uid in pendingDeletes }
}

sealed interface HabitAction {
    data object Load : HabitAction
    data class Save(val item: HabitItem) : HabitAction
    data class AddBrick(val uid: String) : HabitAction
    data class Delete(val uid: String) : HabitAction
    data class Undo(val uid: String) : HabitAction
    data class CommitDelete(val uid: String) : HabitAction
    data class Loaded(val items: List<HabitItem>) : HabitAction
    data object Finished : HabitAction
    data class Failed(val message: String) : HabitAction
}

// Pending deletions survive database emissions. The row stays in Room until the
// snackbar resolves, so undo never has to reconstruct an old version.
fun reduce(state: HabitState, action: HabitAction): HabitState = when (action) {
    HabitAction.Load -> state.copy(operation = Operation.Loading)
    is HabitAction.Save -> state.copy(operation = Operation.Saving(action.item.uid))
    is HabitAction.AddBrick -> state.copy(operation = Operation.Saving(action.uid))
    is HabitAction.Loaded -> state.copy(items = action.items)
    is HabitAction.Delete -> state.copy(pendingDeletes = (state.pendingDeletes + action.uid).distinct())
    is HabitAction.Undo -> state.copy(pendingDeletes = state.pendingDeletes - action.uid)
    is HabitAction.CommitDelete -> state.copy(operation = Operation.Deleting(action.uid))
    HabitAction.Finished -> {
        val deleted = (state.operation as? Operation.Deleting)?.uid
        state.copy(
            operation = Operation.Ready,
            items = state.items.filterNot { it.uid == deleted },
            pendingDeletes = state.pendingDeletes.filterNot { it == deleted }
        )
    }
    is HabitAction.Failed -> {
        val failed = (state.operation as? Operation.Deleting)?.uid
        state.copy(operation = Operation.Failed(action.message),
            pendingDeletes = state.pendingDeletes.filterNot { it == failed })
    }
}
