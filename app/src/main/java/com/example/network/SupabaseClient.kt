package com.example.network

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object SupabaseClient {
    private const val PREF_NAME = "supabase_admin_prefs"
    private const val KEY_URL = "supabase_url"
    private const val KEY_KEY = "supabase_key"

    // Default Supabase URL & Key configured for JK Signal Name
    const val DEFAULT_URL = "https://ysdxnqictecfjvwuppuz.supabase.co"
    const val DEFAULT_KEY = "sb_publishable_b0-gSDzaab-ztz5wPW_Vbw_ZcZgh-ZM"

    fun getSupabaseUrl(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_URL, DEFAULT_URL) ?: DEFAULT_URL
    }

    fun getSupabaseKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_KEY, DEFAULT_KEY) ?: DEFAULT_KEY
    }

    fun saveCredentials(context: Context, url: String, key: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_URL, url.trimEnd('/')).putString(KEY_KEY, key.trim()).apply()
        retrofitInstance = null // reset instance
    }

    private var retrofitInstance: Retrofit? = null

    fun getApiService(context: Context): SupabaseApiService {
        val currentInstance = retrofitInstance
        if (currentInstance != null) {
            return currentInstance.create(SupabaseApiService::class.java)
        }

        var baseUrl = getSupabaseUrl(context)
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/"
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

        retrofitInstance = retrofit
        return retrofit.create(SupabaseApiService::class.java)
    }
}
