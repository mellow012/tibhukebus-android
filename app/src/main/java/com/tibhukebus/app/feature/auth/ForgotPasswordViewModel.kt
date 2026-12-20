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

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: FieldError? = null,
    val loading: Boolean = false,
    val sent: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val auth: SupabaseAuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ForgotPasswordUiState())
    val state: StateFlow<ForgotPasswordUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) =
        _state.update { it.copy(email = value, emailError = null, errorMessage = null, sent = false) }

    fun onSendClick() {
        val s = _state.value
        if (s.loading) return
        val emailError = AuthValidation.email(s.email)
        if (emailError != null) {
            _state.update { it.copy(emailError = emailError) }
            return
        }
        _state.update { it.copy(loading = true, errorMessage = null, sent = false) }
        viewModelScope.launch {
            auth.forgotPassword(s.email.trim())
                .onSuccess { _state.update { it.copy(sent = true) } }
                .onFailure { error -> _state.update { it.copy(errorMessage = error.message) } }
            _state.update { it.copy(loading = false) }
        }
    }
}
