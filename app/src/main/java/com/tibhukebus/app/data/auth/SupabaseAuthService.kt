package com.tibhukebus.app.data.auth

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseAuthService {
    @POST("auth/v1/token")
    suspend fun passwordLogin(
        @Query("grant_type") grantType: String = "password",
        @Header("apikey") anonKey: String,
        @Body body: PasswordRequest
    ): AuthSession

    @POST("auth/v1/token")
    suspend fun idTokenLogin(
        @Query("grant_type") grantType: String = "id_token",
        @Header("apikey") anonKey: String,
        @Body body: IdTokenRequest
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
