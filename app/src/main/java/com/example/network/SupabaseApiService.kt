package com.example.network

import com.example.model.AppSettings
import com.example.model.AuthResponse
import com.example.model.LoginRequest
import com.example.model.Profile
import com.example.model.Signal
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApiService {

    @POST("auth/v1/token?grant_type=password")
    suspend fun login(
        @Header("apikey") apiKey: String,
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("rest/v1/profiles")
    suspend fun getProfiles(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*"
    ): Response<List<Profile>>

    @GET("rest/v1/profiles")
    suspend fun getProfileById(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idEq: String, // e.g. "eq.<userId>"
        @Query("select") select: String = "id,email,role"
    ): Response<List<Profile>>

    @GET("rest/v1/signals")
    suspend fun getSignals(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Signal>>

    @POST("rest/v1/signals")
    suspend fun createSignal(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body signal: Signal
    ): Response<List<Signal>>

    @PATCH("rest/v1/signals")
    suspend fun updateSignal(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idEq: String, // e.g. "eq.uuid"
        @Header("Prefer") prefer: String = "return=representation",
        @Body signal: Map<String, Any>
    ): Response<List<Signal>>

    @DELETE("rest/v1/signals")
    suspend fun deleteSignal(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idEq: String
    ): Response<ResponseBody>

    @GET("rest/v1/app_settings")
    suspend fun getAppSettings(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idEq: String = "eq.1",
        @Query("select") select: String = "*"
    ): Response<List<AppSettings>>

    @PATCH("rest/v1/app_settings")
    suspend fun updateAppSettings(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idEq: String = "eq.1",
        @Header("Prefer") prefer: String = "return=representation",
        @Body settings: Map<String, Any>
    ): Response<List<AppSettings>>
}
