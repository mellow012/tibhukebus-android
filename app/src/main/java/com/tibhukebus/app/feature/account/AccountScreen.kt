package com.tibhukebus.app.feature.account

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tibhukebus.app.R
import com.tibhukebus.app.core.designsystem.components.ScreenScaffold
import com.tibhukebus.app.core.designsystem.components.SecondaryButton
import com.tibhukebus.app.core.designsystem.theme.Spacing

private const val SUPPORT_WHATSAPP_URL = "https://wa.me/265883344063"

@Composable
fun AccountScreen(viewModel: AccountViewModel = hiltViewModel()) {
    val email by viewModel.email.collectAsState()
    val uriHandler = LocalUriHandler.current

    ScreenScaffold(title = stringResource(R.string.account_title)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Spacing.Screen, vertical = Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large)
        ) {
            ProfileHeader(email = email)

            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.account_support)) },
                    supportingContent = { Text(stringResource(R.string.account_support_hint)) },
                    leadingContent = {
                        Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null)
                    },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.clip(MaterialTheme.shapes.large).clickable {
                        uriHandler.openUri(SUPPORT_WHATSAPP_URL)
                    }
                )
            }

            SecondaryButton(
                text = stringResource(R.string.account_log_out),
                onClick = viewModel::logout
            )
        }
    }
}

@Composable
private fun ProfileHeader(email: String?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = email?.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        if (email != null) {
            Text(text = email, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
