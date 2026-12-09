package com.example.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.habittracker.ui.HabitEditor
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.model.HabitItem

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitTrackerTheme {
                Surface(Modifier.fillMaxSize().safeDrawingPadding()) {
                    var item by remember { mutableStateOf<HabitItem?>(null) }
                    HabitEditor(item, { item = it }, { finish() })
                }
            }
        }
    }
}
