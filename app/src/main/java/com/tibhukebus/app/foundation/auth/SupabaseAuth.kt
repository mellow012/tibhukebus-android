package com.tibhukebus.app.foundation.auth

import com.tibhukebus.app.BuildConfig
import com.tibhukebus.app.core.util.runCatchingCancellable
import com.tibhukebus.app.foundation.network.AccessTokenStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import retrofit2.HttpException
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.IOException

sealed class SessionState {
    /** Kept for the splash screen round; the session is now known synchronously at startup. */
    object Loading : SessionState()
    object Unauthenticated : SessionState()
    data class Authenticated(val session: AuthSession) : SessionState()
}

/** An auth failure whose message is safe to show to the user. */
class AuthException(message: String) : Exception(message)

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
    ): SignUpResponse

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
) : AccessTokenStore {

    val session = sessionStore.session

    val sessionState: StateFlow<SessionState> = session
        .map { it.toState() }
        .stateIn(
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            started = SharingStarted.Eagerly,
            initialValue = session.value.toState()
        )

    override val accessToken: String? get() = sessionStore.accessToken
    override fun isExpiringSoon(): Boolean = sessionStore.isExpiringSoon()
    override fun clear() = logout()

    suspend fun login(email: String, password: String): Result<AuthSession> =
        runCatchingCancellable {
            val session = service.passwordLogin(
                anonKey = BuildConfig.SUPABASE_ANON_KEY,
                body = PasswordRequest(email, password)
            )
            sessionStore.save(session)
            session
        }.mapFailure { it.toAuthException(registering = false) }

    suspend fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        phone: String
    ): Result<AuthSession> =
        runCatchingCancellable {
            val response = service.signUp(
                anonKey = BuildConfig.SUPABASE_ANON_KEY,
                body = PasswordRequest(
                    email,
                    password,
                    mapOf("first_name" to firstName, "last_name" to lastName, "phone" to phone)
                )
            )
            val session = response.toSessionOrNull()
                ?: throw AuthException("Account created. Check your email to confirm it, then sign in.")
            sessionStore.save(session)
            session
        }.mapFailure { it.toAuthException(registering = true) }

    suspend fun forgotPassword(email: String): Result<Unit> =
        runCatchingCancellable {
            service.recover(BuildConfig.SUPABASE_ANON_KEY, RecoveryRequest(email))
        }.mapFailure { it.toAuthException(registering = false) }

    /** Returns the new session, or null when there is nothing to refresh or refreshing failed. */
    suspend fun refreshSession(): AuthSession? =
        runCatchingCancellable {
            val refreshToken = sessionStore.refreshToken() ?: return@runCatchingCancellable null
            val session = service.refresh(
                anonKey = BuildConfig.SUPABASE_ANON_KEY,
                body = RefreshRequest(refreshToken)
            )
            sessionStore.save(session)
            session
        }.getOrNull()

    fun logout() = sessionStore.clear()
}

private fun AuthSession?.toState(): SessionState =
    if (this == null) SessionState.Unauthenticated else SessionState.Authenticated(this)

private inline fun <T> Result<T>.mapFailure(transform: (Throwable) -> Throwable): Result<T> =
    fold(onSuccess = { Result.success(it) }, onFailure = { Result.failure(transform(it)) })

private fun Throwable.toAuthException(registering: Boolean): Throwable = when (this) {
    is AuthException -> this
    is HttpException -> AuthException(
        when (code()) {
            400, 401 -> if (registering) {
                "We couldn't create the account. The email may already be registered."
            } else {
                "Invalid email or password."
            }
            422 -> "Please check your details and try again."
            429 -> "Too many attempts. Please wait a moment and try again."
            else -> "Something went wrong (${code()}). Please try again."
        }
    )
    is IOException -> AuthException("No internet connection. Check your network and try again.")
    else -> this
}
