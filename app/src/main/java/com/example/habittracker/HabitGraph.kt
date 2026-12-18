package com.example.habittracker

import android.content.Context
import androidx.room.Room
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.data.*
import com.example.habittracker.storage.HabitStorage
import com.example.habittracker.ui.HabitViewModel
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class HabitGraph(context: Context) {
    private val token = BuildConfig.COURSE_TOKEN
    private val api = if (token.isBlank()) null else {
        val http = OkHttpClient.Builder().addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("Authorization", "Bearer $token").build())
        }.build()
        Retrofit.Builder().baseUrl("https://hive.mrdekk.ru/todo/").client(http)
            .addConverterFactory(GsonConverterFactory.create()).build().create(ObjectApi::class.java)
    }
    private val sync = CourseSync(api, context.getSharedPreferences("course-sync", Context.MODE_PRIVATE))
    private val database = Room.databaseBuilder(context, HabitDatabase::class.java, "habits.db")
        .addMigrations(priorityMigration).build()
    private val service = HabitService(RoomHabitCache(database, HabitStorage(context)), sync)
    val factory = viewModelFactory { initializer { HabitViewModel(service) } }
}


