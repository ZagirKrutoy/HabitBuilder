package com.example.habittracker.data

import com.google.gson.JsonObject
import retrofit2.http.*

interface ObjectApi {
    @GET("objects") suspend fun list(): JsonObject
    @POST("objects") suspend fun create(@Header("X-Last-Known-Revision") revision: Long, @Body body: JsonObject): JsonObject
    @PUT("objects/{id}") suspend fun update(@Path("id") uid: String, @Header("X-Last-Known-Revision") revision: Long, @Body body: JsonObject): JsonObject
    @DELETE("objects/{id}") suspend fun delete(@Path("id") uid: String, @Header("X-Last-Known-Revision") revision: Long): JsonObject
}
