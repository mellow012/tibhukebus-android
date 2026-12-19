package com.tibhukebus.app.feature.trips.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tibhukebus.app.R
import com.tibhukebus.app.core.util.formatClock
import com.tibhukebus.app.core.util.formatDuration
import com.tibhukebus.app.core.util.formatGrouped
import com.tibhukebus.app.core.util.formatMwk
import com.tibhukebus.app.core.util.formatShortDate
import com.tibhukebus.app.domain.model.Trip

@Composable
fun TripCard(trip: Trip, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OperatorHeader(trip)
            RoutePanel(trip)
            DetailChips(trip)
        }
    }
}

@Composable
private fun OperatorHeader(trip: Trip) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = trip.operatorName.firstOrNull()?.uppercase() ?: "?",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = trip.operatorName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trip.isManaged) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Text(
                        text = stringResource(R.string.trip_managed),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatMwk(trip.priceMwk),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.trip_per_person),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RoutePanel(trip: Trip) {
    val timeTbc = stringResource(R.string.trip_time_tbc)
    val departure = trip.departureTime?.let(::formatClock) ?: timeTbc
    val arrivalTime = trip.arrivalTime?.let(::formatClock) ?: timeTbc
    val dayOffset = trip.arrivalDayOffset
    val arrival = when {
        dayOffset == 1 -> "$arrivalTime · ${stringResource(R.string.trip_day_offset_one)}"
        dayOffset > 1 -> "$arrivalTime · ${stringResource(R.string.trip_day_offset_many, dayOffset)}"
        else -> arrivalTime
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Endpoint(
                city = trip.origin,
                detail = departure,
                alignEnd = false,
                modifier = Modifier.weight(1f)
            )
            Column(
                modifier = Modifier.padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                trip.durationMinutes?.let {
                    Text(
                        text = formatDuration(it),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Endpoint(
                city = trip.destination,
                detail = arrival,
                alignEnd = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun Endpoint(city: String, detail: String, alignEnd: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        val textAlign = if (alignEnd) TextAlign.End else TextAlign.Start
        Text(
            text = city,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = textAlign
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = textAlign
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailChips(trip: Trip) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InfoChip(Icons.Outlined.DateRange, formatShortDate(trip.departureDate))
        if (trip.seatsLeft > 0) {
            val seats = if (trip.seatsLeft == 1) {
                stringResource(R.string.trip_seats_left_one)
            } else {
                stringResource(R.string.trip_seats_left_many, trip.seatsLeft)
            }
            InfoChip(Icons.Outlined.Person, seats)
        }
        trip.distanceKm?.let {
            InfoChip(Icons.Outlined.Place, stringResource(R.string.trip_distance_km, formatGrouped(it.toLong())))
        }
        if (trip.isCrossBorder) {
            InfoChip(Icons.Outlined.Public, stringResource(R.string.trip_cross_border))
        }
        if (!trip.isBookable) {
            InfoChip(
                icon = null,
                text = stringResource(R.string.trip_booking_closed),
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun InfoChip(
    icon: ImageVector?,
    text: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = tint)
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, color = tint)
        }
    }
}
