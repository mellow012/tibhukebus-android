package com.tibhukebus.app.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tibhukebus.app.R
import com.tibhukebus.app.core.designsystem.components.AppTextField
import com.tibhukebus.app.core.designsystem.components.Banner
import com.tibhukebus.app.core.designsystem.components.PrimaryButton

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    AuthContainer {
        AuthBackButton(onBack)
        AuthHeader(
            subtitle = stringResource(R.string.auth_forgot_title),
            logoWidth = 160.dp
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.auth_forgot_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))

        state.errorMessage?.let {
            Banner(text = it)
            Spacer(Modifier.height(12.dp))
        }
        if (state.sent) {
            Banner(text = stringResource(R.string.auth_forgot_sent), isError = false)
            Spacer(Modifier.height(12.dp))
        }

        AppTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.auth_email),
            leadingIcon = Icons.Filled.Email,
            error = state.emailError.toMessage(),
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
            onDone = viewModel::onSendClick,
            enabled = !state.loading
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = stringResource(R.string.auth_forgot_action),
            onClick = viewModel::onSendClick,
            loading = state.loading
        )
        Spacer(Modifier.height(24.dp))
    }
}
