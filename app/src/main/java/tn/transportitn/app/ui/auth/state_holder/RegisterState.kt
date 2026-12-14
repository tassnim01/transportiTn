package tn.transportitn.app.ui.auth.state_holder

import tn.transportitn.app.domain.models.AuthError

data class RegisterState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    val isRegistered: Boolean = false
)
