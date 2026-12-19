package com.example.habittracker.data

import android.content.SharedPreferences
import com.example.habittracker.model.HabitItem
import com.example.habittracker.storage.json
import com.example.habittracker.storage.parse
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID

// The service serializes access. Pending entries hold the latest desired state per UUID.
// A null payload is a deletion. Acknowledged entries can safely be replayed after a crash.
class CourseSync(private val api: ObjectApi?, private val prefs: SharedPreferences) {
    private val network = Mutex()
    private val pendingKey = "pending"
    private fun pending() = JSONObject(prefs.getString(pendingKey, "{}") ?: "{}")

    private fun persist(editor: SharedPreferences.Editor) {
        if (!editor.commit()) throw IOException("Не удалось записать очередь")
    }

    suspend fun stage(uid: String, item: HabitItem?) = withContext(Dispatchers.IO) {
        val changes = pending().put(uid, item?.json ?: JSONObject.NULL)
        persist(prefs.edit().putString(pendingKey, changes.toString()))
    }

    suspend fun restore(cache: HabitCache) = withContext(Dispatchers.IO) {
        val changes = pending()
        if (!prefs.getBoolean("initialized", false)) {
            cache.items.first().forEach { if (!changes.has(it.uid)) changes.put(it.uid, it.json) }
            persist(prefs.edit().putString(pendingKey, changes.toString()).putBoolean("initialized", true))
        }
        changes.keys().forEach { uid ->
            if (changes.isNull(uid)) cache.delete(uid)
            else cache.save(requireNotNull(parse(changes.getJSONObject(uid))))
        }
    }

    // Snapshot the pending changes and commit the response under the same lock
    // as local edits. No HTTP call holds the local lock.
    suspend fun synchronize(cache: HabitCache, local: Mutex) = withContext(Dispatchers.IO) {
        val client = api ?: return@withContext
        network.withLock {
            val snapshot = local.withLock { pending().toString() }
            val result = try {
                exchange(client, JSONObject(snapshot))
            } catch (e: HttpException) {
                if (e.code() != 400 || e.response()?.errorBody()?.string()?.contains("unsynchronizedData") != true) throw e
                exchange(client, JSONObject(snapshot))
            }
            local.withLock {
                // A later edit has its own queued sync. Keep it and discard this stale response.
                if (pending().toString() == snapshot) {
                    cache.replace(result)
                    persist(prefs.edit().remove(pendingKey))
                }
            }
        }
    }

    private suspend fun exchange(client: ObjectApi, changes: JSONObject): List<HabitItem> {
        val response = client.list()
        var revision = response.get("revision").asLong
        val objects = response.getAsJsonArray("objects").associate { element ->
            val obj = element.asJsonObject
            obj.get("id").asString to obj
        }.toMutableMap()
        val device = prefs.getString("device", null) ?: UUID.randomUUID().toString().also {
            persist(prefs.edit().putString("device", it))
        }
        for (uid in changes.keys().asSequence().toList()) {
            val existing = objects[uid]
            if (changes.isNull(uid)) {
                if (existing != null) {
                    revision = client.delete(uid, revision).get("revision").asLong
                    objects.remove(uid)
                }
            } else {
                val json = changes.getJSONObject(uid)
                val payload = JsonParser.parseString(json.toString())
                if (payload != existing?.get("payload")) {
                    val body = JsonObject().apply {
                        addProperty("id", uid)
                        add("payload", payload)
                        addProperty("created_at", json.getLong("createdAt") / 1000)
                        addProperty("changed_at", System.currentTimeMillis() / 1000)
                        addProperty("last_updated_by", device)
                    }
                    val result = if (existing == null) client.create(revision, body) else client.update(uid, revision, body)
                    revision = result.get("revision").asLong
                    objects[uid] = result.getAsJsonObject("object")
                }
            }
        }
        return objects.mapNotNull { (uid, obj) ->
            val payload = obj.get("payload")
            if (payload?.isJsonObject != true || !payload.asJsonObject.has("targetCount")) return@mapNotNull null
            parse(JSONObject(payload.toString()).put("uid", uid))
                ?: throw IOException("Invalid goal in server response")
        }
    }
}
