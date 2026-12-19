package com.tibhukebus.app.foundation.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PasswordRequest(
    val email: String,
    val password: String,
    @SerialName("data") val data: Map<String, String> = emptyMap()
)

@Serializable
data class RecoveryRequest(val email: String)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class AuthSession(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("expires_in") val expiresIn: Long = 3600,
    val user: AuthUser? = null
)

@Serializable
data class AuthUser(
    val id: String,
    val email: String? = null,
    @SerialName("phone") val phone: String? = null
)
