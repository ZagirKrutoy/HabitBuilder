package com.example.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
                    val state by model.state.collectAsState()
                    Column {
                        state.error?.let { Text(it) }
                        HabitNavigation(state.items, { model.dispatch(HabitAction.Save(it)) },
                            { model.dispatch(HabitAction.Delete(it)) })
                    }
                }
            }
        }
    }
}
