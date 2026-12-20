package com.tibhukebus.app.data.auth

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

/** Sign-in with a Google ID token obtained on the phone. [nonce] is the raw (unhashed) nonce. */
@Serializable
data class IdTokenRequest(
    val provider: String,
    @SerialName("id_token") val idToken: String,
    val nonce: String? = null
)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class AuthSession(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("expires_in") val expiresIn: Long = 3600,
    /** Absolute expiry, epoch seconds. Filled in from the server or computed when the session is saved. */
    @SerialName("expires_at") val expiresAt: Long? = null,
    val user: AuthUser? = null
)

@Serializable
data class AuthUser(
    val id: String,
    val email: String? = null,
    @SerialName("phone") val phone: String? = null
)

/**
 * Supabase sign-up answer. When email confirmation is switched on, the tokens are
 * missing (the answer is just the new user), so everything here is optional.
 */
@Serializable
data class SignUpResponse(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("expires_in") val expiresIn: Long = 3600,
    @SerialName("expires_at") val expiresAt: Long? = null,
    val user: AuthUser? = null
) {
    fun toSessionOrNull(): AuthSession? =
        if (accessToken != null && refreshToken != null) {
            AuthSession(
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresIn = expiresIn,
                expiresAt = expiresAt,
                user = user
            )
        } else {
            null
        }
}
