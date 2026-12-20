package com.tibhukebus.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tibhukebus.app.data.auth.SupabaseAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val loading: Boolean = false,
    val errorMessage: String? = null
)

/** Signing in changes the session, and the navigation reacts to that, so there is no "success" event here. */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: SupabaseAuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) =
        _state.update { it.copy(email = value, emailError = null, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, errorMessage = null) }

    fun togglePasswordVisible() = _state.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun onSignInClick() {
        val current = _state.value
        if (current.loading) return
        val emailError = AuthValidation.email(current.email)
        val passwordError = AuthValidation.required(current.password)
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        launchSignIn { auth.login(current.email.trim(), current.password) }
    }

    fun onGoogleToken(idToken: String, rawNonce: String) {
        if (_state.value.loading) return
        launchSignIn { auth.loginWithGoogle(idToken, rawNonce) }
    }

    fun onGoogleFailure(message: String) = _state.update { it.copy(errorMessage = message) }

    private fun launchSignIn(block: suspend () -> Result<*>) {
        _state.update { it.copy(loading = true, errorMessage = null) }
        viewModelScope.launch {
            block().onFailure { error ->
                _state.update { it.copy(errorMessage = error.message) }
            }
            _state.update { it.copy(loading = false) }
        }
    }
}
