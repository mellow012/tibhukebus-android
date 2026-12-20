package com.tibhukebus.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tibhukebus.app.data.auth.EmailConfirmationRequiredException
import com.tibhukebus.app.data.auth.SupabaseAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val firstNameError: FieldError? = null,
    val lastNameError: FieldError? = null,
    val phoneError: FieldError? = null,
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val confirmPasswordError: FieldError? = null,
    val loading: Boolean = false,
    val errorMessage: String? = null,
    /** Shown in green: the account exists but must be confirmed from an email first. */
    val infoMessage: String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val auth: SupabaseAuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onFirstNameChange(v: String) = _state.update { it.copy(firstName = v, firstNameError = null, errorMessage = null) }
    fun onLastNameChange(v: String) = _state.update { it.copy(lastName = v, lastNameError = null, errorMessage = null) }
    fun onPhoneChange(v: String) = _state.update { it.copy(phone = v, phoneError = null, errorMessage = null) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null, errorMessage = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, errorMessage = null) }
    fun onConfirmPasswordChange(v: String) =
        _state.update { it.copy(confirmPassword = v, confirmPasswordError = null, errorMessage = null) }

    fun togglePasswordVisible() = _state.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun onRegisterClick() {
        val s = _state.value
        if (s.loading) return
        val firstNameError = AuthValidation.required(s.firstName)
        val lastNameError = AuthValidation.required(s.lastName)
        val phoneError = AuthValidation.phone(s.phone)
        val emailError = AuthValidation.email(s.email)
        val passwordError = AuthValidation.password(s.password)
        val confirmError = AuthValidation.confirmPassword(s.password, s.confirmPassword)
        if (listOf(firstNameError, lastNameError, phoneError, emailError, passwordError, confirmError).any { it != null }) {
            _state.update {
                it.copy(
                    firstNameError = firstNameError,
                    lastNameError = lastNameError,
                    phoneError = phoneError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }

        _state.update { it.copy(loading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            auth.register(
                email = s.email.trim(),
                password = s.password,
                firstName = s.firstName.trim(),
                lastName = s.lastName.trim(),
                phone = s.phone.trim()
            ).onFailure { error ->
                _state.update {
                    if (error is EmailConfirmationRequiredException) {
                        it.copy(infoMessage = error.message)
                    } else {
                        it.copy(errorMessage = error.message)
                    }
                }
            }
            _state.update { it.copy(loading = false) }
        }
    }
}
