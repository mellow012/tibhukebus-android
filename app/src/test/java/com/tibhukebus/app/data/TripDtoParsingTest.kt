package com.tibhukebus.app.data

import com.tibhukebus.app.data.remote.dto.TripListResponse
import com.tibhukebus.app.foundation.network.foundationJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Parses a trimmed copy of the real GET /api/search/schedules response. */
class TripDtoParsingTest {

    private val sample = """
    {"success":true,"data":[
      {"id":"beb8eb1a-ab48-40d0-a8ab-8dfce0d03244","companyId":"ddf4206b","busId":null,"routeId":"94904124",
       "price":350000,"isManaged":true,"availableSeats":null,"totalSeats":null,"status":"active","tripStatus":"scheduled",
       "departureDateTime":"2026-12-19T06:00:00.000Z","date":"2026-12-19","departureTime":"08:00","arrivalTime":"02:00",
       "duration":2520,"distance":5200,"companyName":"Ulemu Bus Service","companyLogo":null,"companyReviewCount":0,
       "origin":"Lilongwe","destination":"Cape Town","routeType":"cross_border","busNumber":"Managed","busType":"Managed",
       "amenities":[],"bookingEnabled":true,"isPartner":true,"slotsLeft":10,"timeConfirmed":false,
       "cutoffDateTime":"2026-12-19T04:00:00.000Z","arrivalDate":"2026-12-21"}
    ],"pagination":{"page":1,"limit":20,"total":26,"pages":2}}
    """.trimIndent()

    @Test
    fun `real response parses with every field in the right place`() {
        val response = foundationJson().decodeFromString<TripListResponse>(sample)
        val trip = response.data.single()

        assertTrue(response.success)
        assertEquals(26, response.pagination?.total)
        assertEquals(2, response.pagination?.pages)
        assertEquals("Ulemu Bus Service", trip.companyName)
        assertEquals(350000.0, trip.price, 0.0)
        assertEquals(10, trip.slotsLeft)
        assertNull(trip.availableSeats)
        assertFalse(trip.timeConfirmed)
        assertEquals("cross_border", trip.routeType)
        assertEquals(2520.0, trip.duration!!, 0.0)
    }

    @Test
    fun `nulls and unknown fields do not break parsing`() {
        val json = """{"success":true,"data":[{"id":"x","date":"2026-12-19","origin":"A","destination":"B",
            "amenities":null,"somethingNew":123}]}"""
        val trip = foundationJson().decodeFromString<TripListResponse>(json).data.single()

        assertEquals(emptyList<String>(), trip.amenities)
    }
}
