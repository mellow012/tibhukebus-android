package com.tibhukebus.app.foundation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tibhukebus.app.foundation.auth.SupabaseAuthRepository
import com.tibhukebus.app.foundation.network.ApiService
import com.tibhukebus.app.foundation.network.TripDto
import com.tibhukebus.app.foundation.network.toNetworkResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val api: ApiService,
    private val auth: SupabaseAuthRepository
) : ViewModel() {
    data class State(val loading: Boolean = true, val trips: List<TripDto> = emptyList(), val error: String? = null)
    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val response = api.searchSchedules().toNetworkResponse()
                val trips = response.data ?: response.schedules ?: response.trips ?: emptyList()
                _state.update { it.copy(loading = false, trips = trips) }
            } catch (t: Throwable) {
                _state.update { it.copy(loading = false, error = t.message ?: "Unable to load trips") }
            }
        }
    }

    fun logout() = auth.logout()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel(), onLoggedOut: () -> Unit) {
    val state by vm.state.collectAsState()
    Scaffold(topBar = {
        TopAppBar(title = { Text("Available trips") }, actions = {
            androidx.compose.material3.TextButton(onClick = { vm.logout(); onLoggedOut() }) { Text("Log out") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (state.loading) {
                CircularProgressIndicator()
            } else if (state.error != null) {
                Text(state.error ?: "")
                Spacer(Modifier.height(8.dp)); Button(onClick = vm::load) { Text("Retry") }
            } else if (state.trips.isEmpty()) {
                Text("No trips available")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.trips) { trip ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                val route = trip.route ?: listOfNotNull(trip.origin, trip.destination).joinToString(" → ")
                                Text(route.ifBlank { "Route unavailable" }, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text("Date: ${trip.date ?: trip.departureDate ?: "Not supplied"}")
                                Text("Operator: ${trip.operatorName ?: trip.companyName ?: "Unknown"}")
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Price: ${trip.price?.let { "MWK %.2f".format(it) } ?: "—"}", fontWeight = FontWeight.Medium)
                                    Text("Seats: ${trip.seatsLeft ?: trip.availableSeats ?: 0}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
