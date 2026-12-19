package com.tibhukebus.app.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.tibhukebus.app.R

/** The tabs of the bottom navigation bar. */
enum class MainTab(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    Trips("trips", R.string.tab_trips, Icons.Outlined.DirectionsBus, Icons.Filled.DirectionsBus),
    Bookings("bookings", R.string.tab_bookings, Icons.Outlined.ConfirmationNumber, Icons.Filled.ConfirmationNumber),
    Account("account", R.string.tab_account, Icons.Outlined.Person, Icons.Filled.Person)
}
