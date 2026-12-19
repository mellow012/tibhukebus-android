package com.tibhukebus.app.feature.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tibhukebus.app.core.util.toUserMessage
import com.tibhukebus.app.data.repository.TripRepository
import com.tibhukebus.app.domain.model.Trip
import com.tibhukebus.app.foundation.auth.SupabaseAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripListUiState(
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val trips: List<Trip> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class TripListViewModel @Inject constructor(
    private val trips: TripRepository,
    private val auth: SupabaseAuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TripListUiState())
    val state: StateFlow<TripListUiState> = _state.asStateFlow()

    init {
        fetch(initial = true)
    }

    fun retry() = fetch(initial = true)

    fun refresh() = fetch(initial = false)

    fun logout() = auth.logout()

    private fun fetch(initial: Boolean) {
        viewModelScope.launch {
            _state.update {
                if (initial) it.copy(loading = true, error = null) else it.copy(refreshing = true)
            }
            trips.search().fold(
                onSuccess = { page ->
                    _state.update {
                        it.copy(loading = false, refreshing = false, trips = page.trips, error = null)
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(loading = false, refreshing = false, error = error.toUserMessage())
                    }
                }
            )
        }
    }
}
