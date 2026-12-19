package com.tibhukebus.app.feature.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.tibhukebus.app.R
import com.tibhukebus.app.core.designsystem.components.EmptyState
import com.tibhukebus.app.core.designsystem.components.ErrorState
import com.tibhukebus.app.core.designsystem.components.LoadingState
import com.tibhukebus.app.core.designsystem.components.ScreenScaffold
import com.tibhukebus.app.core.designsystem.theme.Spacing
import com.tibhukebus.app.feature.trips.components.TripCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripListScreen(viewModel: TripListViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    ScreenScaffold(title = stringResource(R.string.trips_title)) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))

            state.error != null && state.trips.isEmpty() -> ErrorState(
                message = state.error.orEmpty(),
                retryLabel = stringResource(R.string.action_retry),
                onRetry = viewModel::retry,
                modifier = Modifier.padding(padding)
            )

            state.trips.isEmpty() -> EmptyState(
                icon = Icons.Outlined.DirectionsBus,
                title = stringResource(R.string.trips_empty_title),
                message = stringResource(R.string.trips_empty_message),
                modifier = Modifier.padding(padding)
            )

            else -> PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(Spacing.Screen),
                    verticalArrangement = Arrangement.spacedBy(Spacing.ListGap)
                ) {
                    items(state.trips, key = { it.id }) { trip -> TripCard(trip) }
                }
            }
        }
    }
}
