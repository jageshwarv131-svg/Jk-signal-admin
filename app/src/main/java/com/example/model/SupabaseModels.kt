package com.example.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Profile(
    val id: String,
    val email: String?,
    val role: String?,
    @Json(name = "created_at") val createdAt: String?
)

@JsonClass(generateAdapter = true)
data class Signal(
    val id: String?,
    @Json(name = "bet_time") val betTime: String,
    val cashout: Double,
    val status: String, // "active", "expired", "pending"
    @Json(name = "created_at") val createdAt: String?,
    @Json(name = "updated_at") val updatedAt: String?
)

@JsonClass(generateAdapter = true)
data class AppSettings(
    val id: Int = 1,
    @Json(name = "registration_url") val registrationUrl: String,
    @Json(name = "game_login_url") val gameLoginUrl: String?,
    @Json(name = "updated_at") val updatedAt: String?
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String?,
    @Json(name = "expires_in") val expiresIn: Long?,
    @Json(name = "refresh_token") val refreshToken: String?,
    val user: AuthUser?
)

@JsonClass(generateAdapter = true)
data class AuthUser(
    val id: String,
    val email: String?
)
