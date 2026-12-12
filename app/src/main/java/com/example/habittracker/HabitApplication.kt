package com.example.habittracker

import android.app.Application
import timber.log.Timber

class HabitApplication : Application() {
    val graph by lazy { HabitGraph(this) }
    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
    }
}

