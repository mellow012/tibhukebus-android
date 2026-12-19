package com.tibhukebus.app.domain.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

data class Trip(
    val id: String,
    val operatorName: String,
    val origin: String,
    val destination: String,
    val departureDate: LocalDate,
    /** Null until the operator confirms the departure time. */
    val departureTime: LocalTime?,
    val arrivalDate: LocalDate?,
    val arrivalTime: LocalTime?,
    val durationMinutes: Int?,
    val distanceKm: Int?,
    val priceMwk: Long,
    val seatsLeft: Int,
    val isManaged: Boolean,
    val isCrossBorder: Boolean,
    val isBookable: Boolean
) {
    val timeConfirmed: Boolean get() = departureTime != null

    /** Whole days between departure and arrival, never negative. */
    val arrivalDayOffset: Int
        get() = arrivalDate
            ?.let { ChronoUnit.DAYS.between(departureDate, it).toInt() }
            ?.coerceAtLeast(0)
            ?: 0
}
