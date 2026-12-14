package tn.transportitn.app.ui.settings.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import tn.transportitn.app.domain.models.User
import tn.transportitn.app.domain.use_cases.LogoutUseCase
import tn.transportitn.app.domain.use_cases.ObserveCurrentUserUseCase
import javax.inject.Inject

@HiltViewModel
class AccountViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val logout: LogoutUseCase
) : ViewModel() {

    val user: StateFlow<User?> = observeCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onLogout() {
        viewModelScope.launch { logout() }
    }
}
