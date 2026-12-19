package com.tibhukebus.app.data.repository

import com.tibhukebus.app.core.util.runCatchingCancellable
import com.tibhukebus.app.data.mapper.toTrip
import com.tibhukebus.app.domain.model.Trip
import com.tibhukebus.app.foundation.network.ApiService
import com.tibhukebus.app.foundation.network.bodyOrThrow
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

data class TripPage(val trips: List<Trip>, val page: Int, val totalPages: Int) {
    val hasMore: Boolean get() = page < totalPages
}

@Singleton
class TripRepository @Inject constructor(private val api: ApiService) {

    suspend fun search(
        origin: String? = null,
        destination: String? = null,
        date: String? = null,
        page: Int = 1,
        limit: Int = 20
    ): Result<TripPage> = runCatchingCancellable {
        val body = api.searchSchedules(origin, destination, date, page, limit).bodyOrThrow()
        val now = Instant.now()
        TripPage(
            trips = body.data.mapNotNull { it.toTrip(now) },
            page = body.pagination?.page ?: page,
            totalPages = body.pagination?.pages ?: 1
        )
    }
}
