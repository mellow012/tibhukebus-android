package com.tibhukebus.app.data

import com.tibhukebus.app.core.util.formatClock
import com.tibhukebus.app.core.util.formatDuration
import com.tibhukebus.app.core.util.formatGrouped
import com.tibhukebus.app.core.util.formatMwk
import com.tibhukebus.app.core.util.formatShortDate
import com.tibhukebus.app.data.mapper.toTrip
import com.tibhukebus.app.data.remote.dto.TripDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

class TripMapperTest {

    private val now = Instant.parse("2026-12-18T12:00:00Z")

    /** Mirrors a real unconfirmed-time managed trip (Ulemu Bus Service, Lilongwe to Cape Town). */
    private fun unconfirmed() = TripDto(
        id = "beb8eb1a", price = 350000.0, isManaged = true, slotsLeft = 10,
        status = "active", tripStatus = "scheduled",
        date = "2026-12-19", departureTime = "08:00", arrivalTime = "02:00", arrivalDate = "2026-12-21",
        duration = 2520.0, distance = 5200.0, companyName = "Ulemu Bus Service",
        origin = "Lilongwe", destination = "Cape Town", routeType = "cross_border",
        bookingEnabled = true, timeConfirmed = false, cutoffDateTime = "2026-12-19T04:00:00.000Z"
    )

    /** Mirrors a real confirmed-time managed trip (BeForward). */
    private fun confirmed() = unconfirmed().copy(
        id = "ccdb518f", price = 270000.0, companyName = "BeForward",
        date = "2026-12-21", departureTime = "10:00", arrivalTime = "18:00", arrivalDate = "2026-12-22",
        duration = 1920.0, distance = 3800.0, timeConfirmed = true,
        cutoffDateTime = "2026-12-21T06:00:00.000Z"
    )

    @Test
    fun `unconfirmed trip hides the placeholder times but keeps dates`() {
        val trip = unconfirmed().toTrip(now)!!

        assertFalse(trip.timeConfirmed)
        assertNull(trip.departureTime)
        assertNull(trip.arrivalTime)
        assertEquals(LocalDate.of(2026, 12, 19), trip.departureDate)
        assertEquals(2, trip.arrivalDayOffset)
    }

    @Test
    fun `confirmed trip keeps its times and a one day offset`() {
        val trip = confirmed().toTrip(now)!!

        assertTrue(trip.timeConfirmed)
        assertEquals(LocalTime.of(10, 0), trip.departureTime)
        assertEquals(LocalTime.of(18, 0), trip.arrivalTime)
        assertEquals(1, trip.arrivalDayOffset)
    }

    @Test
    fun `seats come from slotsLeft for managed trips and availableSeats otherwise`() {
        assertEquals(10, unconfirmed().toTrip(now)!!.seatsLeft)
        assertEquals(7, unconfirmed().copy(slotsLeft = null, availableSeats = 7).toTrip(now)!!.seatsLeft)
        assertEquals(0, unconfirmed().copy(slotsLeft = null, availableSeats = null).toTrip(now)!!.seatsLeft)
    }

    @Test
    fun `operator, price, route type and managed flag are mapped`() {
        val trip = unconfirmed().toTrip(now)!!

        assertEquals("Ulemu Bus Service", trip.operatorName)
        assertEquals(350000L, trip.priceMwk)
        assertTrue(trip.isCrossBorder)
        assertTrue(trip.isManaged)
        assertEquals(2520, trip.durationMinutes)
        assertEquals(5200, trip.distanceKm)
    }

    @Test
    fun `a trip is bookable only before the cutoff and with seats left`() {
        assertTrue(unconfirmed().toTrip(now)!!.isBookable)
        assertFalse(unconfirmed().toTrip(Instant.parse("2026-12-19T04:00:01Z"))!!.isBookable)
        assertFalse(unconfirmed().copy(slotsLeft = 0).toTrip(now)!!.isBookable)
        assertFalse(unconfirmed().copy(bookingEnabled = false).toTrip(now)!!.isBookable)
        assertFalse(unconfirmed().copy(tripStatus = "departed").toTrip(now)!!.isBookable)
    }

    @Test
    fun `a trip without a usable date is dropped instead of breaking the list`() {
        assertNull(unconfirmed().copy(date = "not-a-date").toTrip(now))
        assertNull(unconfirmed().copy(date = null).toTrip(now))
        assertNull(unconfirmed().copy(origin = null).toTrip(now))
        assertNull(unconfirmed().copy(destination = " ").toTrip(now))
        assertNotNull(unconfirmed().copy(arrivalDate = null, arrivalTime = null).toTrip(now))
        assertEquals(0, unconfirmed().copy(arrivalDate = null).toTrip(now)!!.arrivalDayOffset)
    }

    @Test
    fun `missing operator name falls back`() {
        assertEquals("Unknown operator", unconfirmed().copy(companyName = null).toTrip(now)!!.operatorName)
    }

    @Test
    fun `formatters match the web`() {
        assertEquals("MWK 350,000", formatMwk(350000))
        assertEquals("5,200", formatGrouped(5200))
        assertEquals("42h", formatDuration(2520))
        assertEquals("32h", formatDuration(1920))
        assertEquals("32h 30m", formatDuration(1950))
        assertEquals("19 Dec", formatShortDate(LocalDate.of(2026, 12, 19)))
        assertEquals("08:05", formatClock(LocalTime.of(8, 5)))
    }
}
