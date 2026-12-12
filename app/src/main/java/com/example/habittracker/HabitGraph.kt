package com.example.habittracker

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.data.HabitService
import com.example.habittracker.storage.HabitStorage
import com.example.habittracker.ui.HabitViewModel

class HabitGraph(context: Context) {
    private val service = HabitService(HabitStorage(context))
    val factory = viewModelFactory { initializer { HabitViewModel(service) } }
}
