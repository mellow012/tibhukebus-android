package com.tibhukebus.app.foundation.network

import android.util.Log
import com.tibhukebus.app.BuildConfig
import com.tibhukebus.app.foundation.auth.SupabaseAuthRepository
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

fun foundationJson() = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

@Serializable
data class ScheduleSearchResponse(
    val data: List<TripDto>? = null,
    val schedules: List<TripDto>? = null,
    val trips: List<TripDto>? = null
)

@Serializable
data class TripDto(
    val id: String,
    val route: String? = null,
    val origin: String? = null,
    val destination: String? = null,
    val date: String? = null,
    @SerialName("departure_date") val departureDate: String? = null,
    @SerialName("operator_name") val operatorName: String? = null,
    @SerialName("company_name") val companyName: String? = null,
    val price: Double? = null,
    @SerialName("seats_left") val seatsLeft: Int? = null,
    @SerialName("available_seats") val availableSeats: Int? = null
)

@Serializable
data class BookingListResponse(
    val data: List<BookingDto>
)

@Serializable
data class BookingDto(
    val id: String,
    val reference: String,
    val status: String,
    @SerialName("total_amount") val totalAmount: Double,
    @SerialName("created_at") val createdAt: String
)

class AuthInterceptor(
    private val authRepository: SupabaseAuthRepository,
    private val supabaseKey: String
) : Interceptor {
    private val lock = ReentrantLock()

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val session = authRepository.session.value
        
        val authenticatedRequest = originalRequest.newBuilder()
            .apply {
                if (originalRequest.url.host.endsWith("supabase.co")) {
                    header("apikey", supabaseKey)
                }
                session?.accessToken?.let { header("Authorization", "Bearer $it") }
            }
            .build()

        val response = chain.proceed(authenticatedRequest)

        if (BuildConfig.DEBUG && !response.isSuccessful) {
            val contentType = response.body?.contentType()?.toString() ?: ""
            if (!contentType.contains("application/json", ignoreCase = true)) {
                val source = response.peekBody(300).source()
                try {
                    val snippet = source.readUtf8()
                    Log.w("AuthInterceptor", "Non-JSON error from ${originalRequest.url}: $snippet")
                } catch (e: Exception) {
                    Log.e("AuthInterceptor", "Failed to read body snippet", e)
                }
            }
        }

        if (response.code == 401) {
            lock.withLock {
                val currentSession = authRepository.session.value
                if (currentSession != null && currentSession.accessToken == session?.accessToken) {
                    val newSession = runBlocking { authRepository.refreshSession() }
                    if (newSession != null) {
                        response.close()
                        val retryRequest = originalRequest.newBuilder()
                            .apply {
                                if (originalRequest.url.host.endsWith("supabase.co")) {
                                    header("apikey", supabaseKey)
                                }
                                header("Authorization", "Bearer ${newSession.accessToken}")
                            }
                            .build()
                        return chain.proceed(retryRequest)
                    } else {
                        authRepository.logout()
                    }
                }
            }
        }

        return response
    }
}
