package com.tibhukebus.app.data.mapper

import com.tibhukebus.app.data.remote.dto.TripDto
import com.tibhukebus.app.domain.model.Trip
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** Returns null when the trip has no usable date or route, so one bad row never breaks the list. */
fun TripDto.toTrip(now: Instant = Instant.now()): Trip? {
    val departureDate = parseDate(date) ?: return null
    val from = origin?.takeIf { it.isNotBlank() } ?: return null
    val to = destination?.takeIf { it.isNotBlank() } ?: return null
    val seats = slotsLeft ?: availableSeats ?: 0
    val cutoff = cutoffDateTime?.let(::parseInstant)
    val open = bookingEnabled &&
        (status == null || status == "active") &&
        (tripStatus == null || tripStatus == "scheduled") &&
        seats > 0 &&
        (cutoff == null || now.isBefore(cutoff))

    return Trip(
        id = id,
        operatorName = companyName?.takeIf { it.isNotBlank() } ?: "Unknown operator",
        origin = from,
        destination = to,
        departureDate = departureDate,
        departureTime = if (timeConfirmed) parseTime(departureTime) else null,
        arrivalDate = parseDate(arrivalDate),
        arrivalTime = if (timeConfirmed) parseTime(arrivalTime) else null,
        durationMinutes = duration?.roundToInt()?.takeIf { it > 0 },
        distanceKm = distance?.roundToInt()?.takeIf { it > 0 },
        priceMwk = price.roundToLong(),
        seatsLeft = seats,
        isManaged = isManaged,
        isCrossBorder = routeType == "cross_border",
        isBookable = open
    )
}

private fun parseDate(value: String?): LocalDate? =
    value?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

private fun parseTime(value: String?): LocalTime? =
    value?.let { runCatching { LocalTime.parse(it) }.getOrNull() }

private fun parseInstant(value: String): Instant? =
    runCatching { Instant.parse(value) }.getOrNull()
