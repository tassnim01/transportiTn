package tn.transportitn.app.ui.auth.state_holder

import tn.transportitn.app.domain.models.AuthError

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    val isLoggedIn: Boolean = false
)
