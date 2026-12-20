package com.tibhukebus.app.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tibhukebus.app.R
import com.tibhukebus.app.core.designsystem.components.AppTextField
import com.tibhukebus.app.core.designsystem.components.Banner
import com.tibhukebus.app.core.designsystem.components.PasswordField
import com.tibhukebus.app.core.designsystem.components.PrimaryButton

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val showLabel = stringResource(R.string.auth_show_password)
    val hideLabel = stringResource(R.string.auth_hide_password)

    AuthContainer {
        AuthBackButton(onBack)
        AuthHeader(
            subtitle = stringResource(R.string.auth_register_title),
            logoWidth = 160.dp
        )
        Spacer(Modifier.height(24.dp))

        state.errorMessage?.let {
            Banner(text = it)
            Spacer(Modifier.height(12.dp))
        }
        state.infoMessage?.let {
            Banner(text = it, isError = false)
            Spacer(Modifier.height(12.dp))
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                value = state.firstName,
                onValueChange = viewModel::onFirstNameChange,
                label = stringResource(R.string.auth_first_name),
                error = state.firstNameError.toMessage(),
                modifier = Modifier.weight(1f),
                enabled = !state.loading
            )
            AppTextField(
                value = state.lastName,
                onValueChange = viewModel::onLastNameChange,
                label = stringResource(R.string.auth_last_name),
                error = state.lastNameError.toMessage(),
                modifier = Modifier.weight(1f),
                enabled = !state.loading
            )
        }
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = state.phone,
            onValueChange = viewModel::onPhoneChange,
            label = stringResource(R.string.auth_phone),
            leadingIcon = Icons.Filled.Phone,
            error = state.phoneError.toMessage(),
            keyboardType = KeyboardType.Phone,
            enabled = !state.loading
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.auth_email),
            leadingIcon = Icons.Filled.Email,
            error = state.emailError.toMessage(),
            keyboardType = KeyboardType.Email,
            enabled = !state.loading
        )
        Spacer(Modifier.height(12.dp))
        PasswordField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.auth_password),
            visible = state.passwordVisible,
            onToggleVisible = viewModel::togglePasswordVisible,
            showLabel = showLabel,
            hideLabel = hideLabel,
            error = state.passwordError.toMessage(),
            imeAction = ImeAction.Next,
            enabled = !state.loading
        )
        Spacer(Modifier.height(12.dp))
        PasswordField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = stringResource(R.string.auth_confirm_password),
            visible = state.passwordVisible,
            onToggleVisible = viewModel::togglePasswordVisible,
            showLabel = showLabel,
            hideLabel = hideLabel,
            error = state.confirmPasswordError.toMessage(),
            imeAction = ImeAction.Done,
            onDone = viewModel::onRegisterClick,
            enabled = !state.loading
        )
        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = stringResource(R.string.auth_register_action),
            onClick = viewModel::onRegisterClick,
            loading = state.loading
        )

        Spacer(Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.auth_have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.auth_sign_in), fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
