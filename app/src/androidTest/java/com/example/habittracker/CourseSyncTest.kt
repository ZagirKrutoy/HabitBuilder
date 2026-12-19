package com.example.habittracker

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.habittracker.data.*
import com.example.habittracker.model.HabitItem
import com.example.habittracker.storage.HabitStorage
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withTimeout
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.UUID

class CourseSyncTest {
    @Test fun queuedCreateSurvivesRestartAndRetriesAgainstFreshRevision() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = UUID.randomUUID().toString()
        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        val cache = FileHabitCache(HabitStorage(context, "$name.json"))
        var remote: JsonObject? = null
        var revision = 4
        var conflict = true
        var offline = true
        val methods = mutableListOf<String>()
        val started = CountDownLatch(1)
        val resume = CountDownLatch(1)
        var blockNext = false
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            if (offline) throw IOException("offline")
            if (blockNext) {
                blockNext = false
                started.countDown()
                check(resume.await(10, TimeUnit.SECONDS))
            }
            val request = chain.request()
            methods.add(request.method)
            var code = 200
            val result = JsonObject()
            if (request.method == "GET") {
                result.add("objects", com.google.gson.JsonArray().apply { remote?.let { add(it) } })
            } else {
                assertEquals(revision.toString(), request.header("X-Last-Known-Revision"))
                revision++
                if (conflict) {
                    conflict = false
                    code = 400
                    result.addProperty("error", "unsynchronizedData")
                } else if (request.method == "DELETE") {
                    result.add("object", remote)
                    remote = null
                } else {
                    val buffer = Buffer()
                    requireNotNull(request.body).writeTo(buffer)
                    remote = JsonParser.parseString(buffer.readUtf8()).asJsonObject
                    result.add("object", remote)
                }
            }
            result.addProperty("revision", revision)
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code).message("test")
                .body(result.toString().toResponseBody("application/json".toMediaType())).build()
        }.build()
        val api = Retrofit.Builder().baseUrl("https://example.invalid/").client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(ObjectApi::class.java)
        try {
            val service = HabitService(cache, CourseSync(api, prefs))
            val goal = HabitItem(title = "Шаги", targetCount = 2)
            service.save(goal)
            try {
                service.synchronize()
                fail("Expected network error")
            } catch (_: IOException) {
                // Pending changes must survive a restart.
            }
            assertEquals(goal, cache.get(goal.uid))
            offline = false
            val restarted = HabitService(cache, CourseSync(api, prefs))
            restarted.load()
            restarted.synchronize()
            blockNext = true
            val slow = launch(Dispatchers.IO) { restarted.synchronize() }
            try {
                assertTrue(started.await(5, TimeUnit.SECONDS))
                withTimeout(3000) { restarted.addBrick(goal.uid) }
                assertEquals(1, cache.get(goal.uid)?.completedCount)
            } finally {
                resume.countDown()
            }
            slow.join()
            assertEquals(1, cache.get(goal.uid)?.completedCount)
            restarted.synchronize()
            assertEquals(1, remote?.getAsJsonObject("payload")?.get("completedCount")?.asInt)
            restarted.delete(goal.uid)
            restarted.synchronize()
            assertNull(remote)
            assertNull(cache.get(goal.uid))
            assertEquals(listOf("GET", "POST", "GET", "POST", "GET", "GET", "PUT", "GET", "DELETE"), methods)
        } finally {
            context.deleteFile("$name.json")
            context.deleteSharedPreferences(name)
        }
    }
}
