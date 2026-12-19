package com.example.habittracker.ui

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.toRoute
import androidx.navigation.compose.*
import kotlinx.serialization.Serializable
import com.example.habittracker.model.HabitItem

@Serializable private data object GoalList
@Serializable private data class Editor(val uid: String? = null)
@Serializable private data class HouseDetails(val uid: String)

@Composable
fun HabitNavigation(items: List<HabitItem>, save: (HabitItem) -> Unit, delete: (String) -> Unit, addBrick: (String) -> Unit) {
    val nav = rememberNavController()
    var createdUid by rememberSaveable { mutableStateOf<String?>(null) }
    fun edit(uid: String?) {
        nav.navigate(Editor(uid)) { launchSingleTop = true }
    }
    NavHost(nav, startDestination = GoalList) {
        composable<GoalList>() {
            Goals(
                items = items,
                onAdd = { edit(null) },
                onEdit = { edit(it) },
                onOpen = { nav.navigate(HouseDetails(it)) { launchSingleTop = true } },
                onDelete = delete,
                onBrick = addBrick,
                createdUid = createdUid,
                onCreatedVisible = { createdUid = null }
            )
        }
        composable<Editor> {
            val uid = it.toRoute<Editor>().uid
            val item = items.find { goal -> goal.uid == uid }
            if (uid == null || item != null) HabitEditor(item, { goal ->
                if (uid == null) createdUid = goal.uid
                save(goal)
                nav.popBackStack()
            }, { nav.popBackStack() })
        }
        composable<HouseDetails> {
            val uid = it.toRoute<HouseDetails>().uid
            val goal = items.find { goal -> goal.uid == uid }
            if (goal != null) GoalDetail(goal, { addBrick(goal.uid) }, { edit(goal.uid) }, { nav.popBackStack() })
        }
    }
}
