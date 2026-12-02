package com.example.data

import android.content.Context
import com.example.model.AppSettings
import com.example.model.LoginRequest
import com.example.model.Profile
import com.example.model.Signal
import com.example.network.SupabaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AdminRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("jk_admin_session", Context.MODE_PRIVATE)

    var accessToken: String?
        get() = prefs.getString("access_token", null)
        set(value) = prefs.edit().putString("access_token", value).apply()

    var adminEmail: String?
        get() = prefs.getString("admin_email", null)
        set(value) = prefs.edit().putString("admin_email", value).apply()

    var isAdmin: Boolean
        get() = prefs.getBoolean("is_admin", false)
        set(value) = prefs.edit().putBoolean("is_admin", value).apply()

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    suspend fun loginAdmin(email: String, pass: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val api = SupabaseClient.getApiService(context)
            val key = SupabaseClient.getSupabaseKey(context)
            val response = api.login(key, LoginRequest(email, pass))
            if (response.isSuccessful && response.body() != null) {
                val auth = response.body()!!
                val token = auth.accessToken
                val userId = auth.user?.id ?: return@withContext Result.failure(Exception("User ID not found in authentication response"))
                
                accessToken = token
                adminEmail = auth.user.email ?: email

                // Fetch profile using exact matching id with authenticated session token
                val profileResp = api.getProfileById(key, "Bearer $token", "eq.$userId", "id,email,role")
                if (profileResp.isSuccessful && profileResp.body() != null) {
                    val profilesList = profileResp.body()!!
                    val userProfile = profilesList.firstOrNull()
                    
                    if (userProfile == null) {
                        clearSession()
                        Result.failure(Exception("Authorization failed: No profile found in public.profiles for user ID $userId."))
                    } else if (userProfile.role?.lowercase() == "admin") {
                        isAdmin = true
                        Result.success(true)
                    } else {
                        clearSession()
                        Result.failure(Exception("Access Denied: User role is '${userProfile.role ?: "none"}', not 'admin'."))
                    }
                } else {
                    val errCode = profileResp.code()
                    val errBody = profileResp.errorBody()?.string() ?: "Unknown error"
                    clearSession()
                    Result.failure(Exception("Failed to fetch user profile (HTTP $errCode): $errBody"))
                }
            } else {
                val errCode = response.code()
                val errorMsg = response.errorBody()?.string() ?: "Invalid login credentials."
                Result.failure(Exception("Login failed (HTTP $errCode): $errorMsg"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchProfiles(): Result<List<Profile>> = withContext(Dispatchers.IO) {
        try {
            val api = SupabaseClient.getApiService(context)
            val key = SupabaseClient.getSupabaseKey(context)
            val token = accessToken ?: return@withContext Result.failure(Exception("Not authenticated"))
            val response = api.getProfiles(key, "Bearer $token")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load profiles: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchSignals(): Result<List<Signal>> = withContext(Dispatchers.IO) {
        try {
            val api = SupabaseClient.getApiService(context)
            val key = SupabaseClient.getSupabaseKey(context)
            val token = accessToken ?: return@withContext Result.failure(Exception("Not authenticated"))
            val response = api.getSignals(key, "Bearer $token")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load signals: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun publishSignal(betTime: String, cashout: Double): Result<Signal> = withContext(Dispatchers.IO) {
        try {
            val api = SupabaseClient.getApiService(context)
            val key = SupabaseClient.getSupabaseKey(context)
            val token = accessToken ?: return@withContext Result.failure(Exception("Not authenticated"))
            val authHeader = "Bearer $token"

            // 1. Fetch current signals to expire any active ones
            val currentSignals = api.getSignals(key, authHeader).body() ?: emptyList()
            for (sig in currentSignals) {
                if (sig.status.lowercase() == "active" && sig.id != null) {
                    api.updateSignal(key, authHeader, "eq.${sig.id}", "return=representation", mapOf("status" to "expired"))
                }
            }

            // 2. Insert new active signal
            val newSignal = Signal(
                id = null,
                betTime = betTime,
                cashout = cashout,
                status = "active",
                createdAt = null,
                updatedAt = null
            )
            val insertResp = api.createSignal(key, authHeader, "return=representation", newSignal)
            if (insertResp.isSuccessful && insertResp.body()?.isNotEmpty() == true) {
                Result.success(insertResp.body()!!.first())
            } else {
                Result.failure(Exception("Failed to publish signal: ${insertResp.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSignalStatus(signalId: String, newStatus: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val api = SupabaseClient.getApiService(context)
            val key = SupabaseClient.getSupabaseKey(context)
            val token = accessToken ?: return@withContext Result.failure(Exception("Not authenticated"))
            val response = api.updateSignal(key, "Bearer $token", "eq.$signalId", "return=representation", mapOf("status" to newStatus))
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to update signal status: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSignal(signalId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val api = SupabaseClient.getApiService(context)
            val key = SupabaseClient.getSupabaseKey(context)
            val token = accessToken ?: return@withContext Result.failure(Exception("Not authenticated"))
            val response = api.deleteSignal(key, "Bearer $token", "eq.$signalId")
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to delete signal: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchAppSettings(): Result<AppSettings?> = withContext(Dispatchers.IO) {
        try {
            val api = SupabaseClient.getApiService(context)
            val key = SupabaseClient.getSupabaseKey(context)
            val token = accessToken ?: return@withContext Result.failure(Exception("Not authenticated"))
            val response = api.getAppSettings(key, "Bearer $token")
            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                Result.success(response.body()!!.first())
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAppSettings(registrationUrl: String, gameLoginUrl: String?): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val api = SupabaseClient.getApiService(context)
            val key = SupabaseClient.getSupabaseKey(context)
            val token = accessToken ?: return@withContext Result.failure(Exception("Not authenticated"))
            val body = mapOf(
                "registration_url" to registrationUrl,
                "game_login_url" to (gameLoginUrl ?: "")
            )
            val response = api.updateAppSettings(key, "Bearer $token", "eq.1", "return=representation", body)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to update app settings: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
