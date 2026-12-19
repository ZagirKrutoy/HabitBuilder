package com.example.habittracker.ui

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.habittracker.model.HabitItem

@Composable
fun HabitNavigation(items: List<HabitItem>, save: (HabitItem) -> Unit, delete: (String) -> Unit, addBrick: (String) -> Unit) {
    val nav = rememberNavController()
    var createdUid by rememberSaveable { mutableStateOf<String?>(null) }
    fun edit(uid: String?) {
        nav.navigate(if (uid == null) "edit" else "edit?uid=$uid") { launchSingleTop = true }
    }
    NavHost(nav, startDestination = "goals") {
        composable("goals") {
            Goals(
                items = items,
                onAdd = { edit(null) },
                onEdit = { edit(it) },
                onOpen = { nav.navigate("house/$it") { launchSingleTop = true } },
                onDelete = delete,
                onBrick = addBrick,
                createdUid = createdUid,
                onCreatedVisible = { createdUid = null }
            )
        }
        composable("edit?uid={uid}", arguments = listOf(navArgument("uid") { type = NavType.StringType; nullable = true; defaultValue = null })) {
            val uid = it.arguments?.getString("uid")
            val item = items.find { goal -> goal.uid == uid }
            if (uid == null || item != null) HabitEditor(item, { goal ->
                if (uid == null) createdUid = goal.uid
                save(goal)
                nav.popBackStack()
            }, { nav.popBackStack() })
        }
        composable("house/{uid}") {
            val goal = items.find { goal -> goal.uid == it.arguments?.getString("uid") }
            if (goal != null) GoalDetail(goal, { addBrick(goal.uid) }, { edit(goal.uid) }, { nav.popBackStack() })
        }
    }
}
