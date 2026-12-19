package com.tibhukebus.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TripListResponse(
    val success: Boolean = true,
    val data: List<TripDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class PaginationDto(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val pages: Int = 1
)

/**
 * One bookable departure from GET /api/search/schedules.
 * Only [id] is required, so one malformed row cannot break the whole page; the mapper drops unusable rows.
 * Times are local Malawi time strings; [departureDateTime] and [cutoffDateTime] are UTC instants.
 * [departureTime] and [arrivalTime] are placeholders while [timeConfirmed] is false.
 */
@Serializable
data class TripDto(
    val id: String,
    val companyId: String? = null,
    val routeId: String? = null,
    val price: Double = 0.0,
    val isManaged: Boolean = false,
    val availableSeats: Int? = null,
    val totalSeats: Int? = null,
    val slotsLeft: Int? = null,
    val status: String? = null,
    val tripStatus: String? = null,
    val departureDateTime: String? = null,
    val date: String? = null,
    val departureTime: String? = null,
    val arrivalTime: String? = null,
    val arrivalDate: String? = null,
    val duration: Double? = null,
    val distance: Double? = null,
    val companyName: String? = null,
    val companyLogo: String? = null,
    val origin: String? = null,
    val destination: String? = null,
    val routeType: String? = null,
    val busType: String? = null,
    val amenities: List<String> = emptyList(),
    val bookingEnabled: Boolean = true,
    val timeConfirmed: Boolean = true,
    val cutoffDateTime: String? = null
)
