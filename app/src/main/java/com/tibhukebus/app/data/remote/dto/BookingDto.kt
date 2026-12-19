package com.tibhukebus.app.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * PLACEHOLDER: every field is optional until we have the real /api/bookings JSON.
 * Replace with the real shape in the bookings round.
 */
@Serializable
data class BookingListResponse(
    val success: Boolean = true,
    val data: List<BookingDto> = emptyList()
)

@Serializable
data class BookingDto(
    val id: String? = null,
    val bookingStatus: String? = null,
    val paymentStatus: String? = null
)
