package com.tibhukebus.app.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tibhukebus.app.BuildConfig
import com.tibhukebus.app.R
import com.tibhukebus.app.core.designsystem.components.AppTextField
import com.tibhukebus.app.core.designsystem.components.Banner
import com.tibhukebus.app.core.designsystem.components.PasswordField
import com.tibhukebus.app.core.designsystem.components.PrimaryButton
import kotlinx.coroutines.launch

/** After a successful sign-in the session changes and the navigation moves on by itself. */
@Composable
fun LoginScreen(
    onRegister: () -> Unit,
    onForgot: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val googleEnabled = BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()
    val googleNoAccount = stringResource(R.string.auth_google_no_account)
    val googleFailed = stringResource(R.string.auth_google_failed)

    AuthContainer {
        Spacer(Modifier.height(48.dp))
        AuthHeader(subtitle = stringResource(R.string.auth_tagline))
        Spacer(Modifier.height(32.dp))

        state.errorMessage?.let {
            Banner(text = it)
            Spacer(Modifier.height(12.dp))
        }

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
            showLabel = stringResource(R.string.auth_show_password),
            hideLabel = stringResource(R.string.auth_hide_password),
            error = state.passwordError.toMessage(),
            imeAction = ImeAction.Done,
            onDone = viewModel::onSignInClick,
            enabled = !state.loading
        )
        TextButton(onClick = onForgot, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.auth_forgot_password_link))
        }
        Spacer(Modifier.height(8.dp))

        PrimaryButton(
            text = stringResource(R.string.auth_sign_in),
            onClick = viewModel::onSignInClick,
            loading = state.loading
        )

        if (googleEnabled) {
            Spacer(Modifier.height(20.dp))
            OrDivider()
            Spacer(Modifier.height(20.dp))
            GoogleButton(
                enabled = !state.loading,
                onClick = {
                    scope.launch {
                        when (val result = GoogleSignIn.request(context, BuildConfig.GOOGLE_WEB_CLIENT_ID)) {
                            is GoogleSignInResult.Success ->
                                viewModel.onGoogleToken(result.idToken, result.rawNonce)
                            GoogleSignInResult.Cancelled -> Unit
                            GoogleSignInResult.NoAccount -> viewModel.onGoogleFailure(googleNoAccount)
                            GoogleSignInResult.Failed -> viewModel.onGoogleFailure(googleFailed)
                        }
                    }
                }
            )
        }

        Spacer(Modifier.height(24.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.auth_no_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onRegister) {
                Text(stringResource(R.string.auth_sign_up), fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
