package com.tibhukebus.app.foundation.network

import com.tibhukebus.app.data.remote.dto.BookingDto
import com.tibhukebus.app.data.remote.dto.BookingListResponse
import com.tibhukebus.app.data.remote.dto.TripListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("api/search/schedules")
    suspend fun searchSchedules(
        @Query("origin") origin: String? = null,
        @Query("destination") destination: String? = null,
        @Query("date") date: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null,
        @Query("sortBy") sortBy: String? = null
    ): Response<TripListResponse>

    @GET("api/bookings")
    suspend fun getBookings(): Response<BookingListResponse>

    @GET("api/bookings/{id}")
    suspend fun getBooking(@Path("id") id: String): Response<BookingDto>
}
