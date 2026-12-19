package com.example.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import com.example.habittracker.ui.*
import com.example.habittracker.ui.theme.HabitTrackerTheme

class MainActivity : ComponentActivity() {
    private val model: HabitViewModel by viewModels { (application as HabitApplication).graph.factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitTrackerTheme {
                Surface(Modifier.fillMaxSize().safeDrawingPadding()) {
                    val state by model.state.collectAsStateWithLifecycle()
                    val notices = remember { SnackbarHostState() }
                    LaunchedEffect(model) { model.events.collect { notices.showSnackbar(it) } }
                    val pending = state.pendingDeletes.firstOrNull()
                    LaunchedEffect(pending) {
                        if (pending == null) return@LaunchedEffect
                        val title = state.items.find { it.uid == pending }?.title.orEmpty()
                        val result = notices.showSnackbar(
                            message = "Цель «${title.take(40)}» удалена",
                            actionLabel = "Отменить",
                            duration = SnackbarDuration.Short
                        )
                        val action = if (result == SnackbarResult.ActionPerformed) {
                            HabitAction.Undo(pending)
                        } else {
                            HabitAction.CommitDelete(pending)
                        }
                        model.dispatch(action)
                    }
                    Scaffold(snackbarHost = { SnackbarHost(notices) }) { inset ->
                        Box(Modifier.padding(inset)) {

                            HabitNavigation(state.visibleItems,
                                { model.dispatch(HabitAction.Save(it)) },
                                { model.dispatch(HabitAction.Delete(it)) },
                                { model.dispatch(HabitAction.AddBrick(it)) })
                            when (state.operation) {
                                Operation.Loading, is Operation.Saving, is Operation.Deleting ->
                                    LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
                                Operation.Ready, is Operation.Failed -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}
