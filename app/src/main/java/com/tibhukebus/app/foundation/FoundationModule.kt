package com.tibhukebus.app.foundation

import android.content.Context
import com.tibhukebus.app.BuildConfig
import com.tibhukebus.app.foundation.auth.SessionStore
import com.tibhukebus.app.foundation.auth.SupabaseAuthRepository
import com.tibhukebus.app.foundation.auth.SupabaseAuthService
import com.tibhukebus.app.foundation.network.ApiService
import com.tibhukebus.app.foundation.network.AuthInterceptor
import com.tibhukebus.app.foundation.network.JsonGuardInterceptor
import com.tibhukebus.app.foundation.network.foundationJson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FoundationModule {

    @Provides
    @Singleton
    fun provideSessionStore(@ApplicationContext context: Context): SessionStore = SessionStore(context)

    @Provides
    @Singleton
    @Named("supabase")
    fun provideSupabaseRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.SUPABASE_URL.trimEnd('/') + "/")
        .addConverterFactory(foundationJson().asConverterFactory("application/json".toMediaType()))
        .client(baseClient().addDebugLogging().build())
        .build()

    @Provides
    @Singleton
    fun provideSupabaseAuthService(@Named("supabase") retrofit: Retrofit): SupabaseAuthService =
        retrofit.create(SupabaseAuthService::class.java)

    @Provides
    @Singleton
    fun provideSupabaseAuthRepository(
        sessionStore: SessionStore,
        service: SupabaseAuthService
    ): SupabaseAuthRepository = SupabaseAuthRepository(sessionStore, service)

    @Provides
    @Singleton
    fun provideApiRetrofit(authRepository: SupabaseAuthRepository): Retrofit {
        val client = baseClient()
            // A redirect from the API means a login or protection page, never data: surface it, do not follow it.
            .followRedirects(false)
            .followSslRedirects(false)
            .addInterceptor(AuthInterceptor(authRepository) {
                runBlocking { authRepository.refreshSession()?.accessToken }
            })
            .addInterceptor(JsonGuardInterceptor())
            .addDebugLogging()
            .build()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(foundationJson().asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService = retrofit.create(ApiService::class.java)

    /** Slow mobile networks need more patience than OkHttp's 10 second defaults. */
    private fun baseClient(): OkHttpClient.Builder = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)

    /** Debug builds log headers only (never bodies, so no passwords) with secrets redacted. */
    private fun OkHttpClient.Builder.addDebugLogging(): OkHttpClient.Builder = apply {
        if (BuildConfig.DEBUG) {
            addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.HEADERS
                    redactHeader("Authorization")
                    redactHeader("apikey")
                }
            )
        }
    }
}
