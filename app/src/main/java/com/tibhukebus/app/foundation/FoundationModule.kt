package com.tibhukebus.app.foundation

import android.content.Context
import com.tibhukebus.app.BuildConfig
import com.tibhukebus.app.foundation.auth.SessionStore
import com.tibhukebus.app.foundation.auth.SupabaseAuthRepository
import com.tibhukebus.app.foundation.auth.SupabaseAuthService
import com.tibhukebus.app.foundation.network.ApiService
import com.tibhukebus.app.foundation.network.AuthInterceptor
import com.tibhukebus.app.foundation.network.foundationJson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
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
        .client(OkHttpClient.Builder().apply {
            if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.HEADERS
                redactHeader("Authorization")
            })
        }.build())
        .build()

    @Provides
    @Singleton
    fun provideSupabaseAuthService(@Named("supabase") retrofit: Retrofit): SupabaseAuthService =
        retrofit.create(SupabaseAuthService::class.java)

    @Provides
    @Singleton
    fun provideSupabaseAuthRepository(sessionStore: SessionStore, service: SupabaseAuthService): SupabaseAuthRepository =
        SupabaseAuthRepository(sessionStore, service)

    @Provides
    @Singleton
    fun provideApiRetrofit(authRepository: SupabaseAuthRepository): Retrofit {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(authRepository, BuildConfig.SUPABASE_ANON_KEY))
            .apply {
                if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.HEADERS
                    redactHeader("Authorization")
                })
            }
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
}
