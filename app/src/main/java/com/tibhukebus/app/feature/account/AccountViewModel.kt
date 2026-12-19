package com.tibhukebus.app.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tibhukebus.app.data.auth.SupabaseAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val auth: SupabaseAuthRepository
) : ViewModel() {

    val email: StateFlow<String?> = auth.session
        .map { it?.user?.email }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), auth.session.value?.user?.email)

    fun logout() = auth.logout()
}
