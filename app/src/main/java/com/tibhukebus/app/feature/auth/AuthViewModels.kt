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

@HiltViewModel
class LoginViewModel @Inject constructor(private val auth: SupabaseAuthRepository) : ViewModel() {
    data class State(val email: String = "", val password: String = "", val loading: Boolean = false, val error: String? = null, val loggedIn: Boolean = false)
    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    fun updateEmail(value: String) = _state.update { it.copy(email = value, error = null) }
    fun updatePassword(value: String) = _state.update { it.copy(password = value, error = null) }
    fun clearError() = _state.update { it.copy(error = null) }

    fun login() {
        val current = _state.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _state.update { it.copy(error = "Enter your email and password") }; return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            auth.login(current.email.trim(), current.password).fold(
                { _state.update { it.copy(loading = false, loggedIn = true) } },
                { error -> _state.update { it.copy(loading = false, error = error.message ?: "Sign in failed") } }
            )
        }
    }
}

@HiltViewModel
class RegisterViewModel @Inject constructor(private val auth: SupabaseAuthRepository) : ViewModel() {
    data class State(val email: String = "", val password: String = "", val firstName: String = "", val lastName: String = "", val phone: String = "", val loading: Boolean = false, val error: String? = null, val registered: Boolean = false)
    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    fun updateEmail(value: String) = _state.update { it.copy(email = value, error = null) }
    fun updatePassword(value: String) = _state.update { it.copy(password = value, error = null) }
    fun updateFirstName(value: String) = _state.update { it.copy(firstName = value) }
    fun updateLastName(value: String) = _state.update { it.copy(lastName = value) }
    fun updatePhone(value: String) = _state.update { it.copy(phone = value) }
    fun clearError() = _state.update { it.copy(error = null) }

    fun register() {
        val current = _state.value
        if (current.email.isBlank() || current.password.length < 6) {
            _state.update { it.copy(error = "Enter a valid email and password (at least 6 characters)") }; return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            auth.register(current.email.trim(), current.password, current.firstName.trim(), current.lastName.trim(), current.phone.trim()).fold(
                { _state.update { it.copy(loading = false, registered = true) } },
                { error -> _state.update { it.copy(loading = false, error = error.message ?: "Registration failed") } }
            )
        }
    }
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(private val auth: SupabaseAuthRepository) : ViewModel() {
    data class State(val email: String = "", val loading: Boolean = false, val sent: Boolean = false, val error: String? = null)
    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    fun updateEmail(value: String) = _state.update { it.copy(email = value, error = null) }
    fun clearError() = _state.update { it.copy(error = null) }

    fun send() {
        if (_state.value.email.isBlank()) {
            _state.update { it.copy(error = "Enter your email") }; return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            auth.forgotPassword(_state.value.email.trim()).fold(
                { _state.update { it.copy(loading = false, sent = true) } },
                { error -> _state.update { it.copy(loading = false, error = error.message ?: "Request failed") } }
            )
        }
    }
}
