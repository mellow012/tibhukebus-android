package com.tibhukebus.app.feature.bookings

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tibhukebus.app.R
import com.tibhukebus.app.core.designsystem.components.EmptyState
import com.tibhukebus.app.core.designsystem.components.ScreenScaffold

/** Placeholder until the bookings round: lists the user's booking requests, confirmations and tickets. */
@Composable
fun BookingsScreen() {
    ScreenScaffold(title = stringResource(R.string.bookings_title)) { padding ->
        EmptyState(
            icon = Icons.Outlined.ConfirmationNumber,
            title = stringResource(R.string.bookings_empty_title),
            message = stringResource(R.string.bookings_empty_message),
            modifier = Modifier.padding(padding)
        )
    }
}
