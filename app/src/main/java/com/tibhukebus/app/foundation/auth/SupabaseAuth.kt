package com.tibhukebus.app.foundation.auth

import com.tibhukebus.app.BuildConfig
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

sealed class SessionState {
    object Loading : SessionState()
    object Unauthenticated : SessionState()
    data class Authenticated(val session: AuthSession) : SessionState()
}

interface SupabaseAuthService {
    @POST("auth/v1/token")
    suspend fun passwordLogin(
        @Query("grant_type") grantType: String = "password",
        @Header("apikey") anonKey: String,
        @Body body: PasswordRequest
    ): AuthSession

    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") anonKey: String,
        @Body body: PasswordRequest
    ): AuthSession

    @POST("auth/v1/recover")
    suspend fun recover(
        @Header("apikey") anonKey: String,
        @Body body: RecoveryRequest
    )

    @POST("auth/v1/token")
    suspend fun refresh(
        @Query("grant_type") grantType: String = "refresh_token",
        @Header("apikey") anonKey: String,
        @Body body: RefreshRequest
    ): AuthSession
}

class SupabaseAuthRepository(
    private val sessionStore: SessionStore,
    private val service: SupabaseAuthService
) {
    val session = sessionStore.session

    val sessionState: StateFlow<SessionState> = session.map { session ->
        if (session == null) SessionState.Unauthenticated else SessionState.Authenticated(session)
    }.stateIn(
        scope = CoroutineScope(Dispatchers.Main),
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SessionState.Loading
    )

    suspend fun login(email: String, password: String): Result<AuthSession> = runCatching {
        val session = service.passwordLogin(anonKey = BuildConfig.SUPABASE_ANON_KEY, body = PasswordRequest(email, password))
        sessionStore.save(session)
        session
    }

    suspend fun register(email: String, password: String, firstName: String, lastName: String, phone: String): Result<AuthSession> = runCatching {
        val session = service.signUp(
            anonKey = BuildConfig.SUPABASE_ANON_KEY,
            body = PasswordRequest(email, password, mapOf("first_name" to firstName, "last_name" to lastName, "phone" to phone))
        )
        sessionStore.save(session)
        session
    }

    suspend fun forgotPassword(email: String): Result<Unit> = runCatching {
        service.recover(BuildConfig.SUPABASE_ANON_KEY, RecoveryRequest(email))
        Unit
    }

    suspend fun refreshSession(): AuthSession? = runCatching {
        val refreshToken = sessionStore.refreshToken() ?: return@runCatching null
        val session = service.refresh(anonKey = BuildConfig.SUPABASE_ANON_KEY, body = RefreshRequest(refreshToken))
        sessionStore.save(session)
        session
    }.getOrNull()

    fun logout() = sessionStore.clear()

    fun refreshSessionSync(): String? {
        val refreshToken = sessionStore.refreshToken() ?: return null
        val json = Json { ignoreUnknownKeys = true }
        val body = json.encodeToString(RefreshRequest.serializer(), RefreshRequest(refreshToken))
            .toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(BuildConfig.SUPABASE_URL.trimEnd('/') + "/auth/v1/token?grant_type=refresh_token")
            .post(body)
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
            .build()

        return try {
            OkHttpClient().newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    sessionStore.clear()
                    null
                } else {
                    val session = json.decodeFromString(AuthSession.serializer(), response.body.string())
                    sessionStore.save(session)
                    session.accessToken
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
