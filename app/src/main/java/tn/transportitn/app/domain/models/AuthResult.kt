package tn.transportitn.app.domain.models

enum class AuthError {
    NAME_REQUIRED,
    INVALID_EMAIL,
    WEAK_PASSWORD,
    PASSWORDS_DONT_MATCH,
    EMAIL_ALREADY_USED,
    INVALID_CREDENTIALS,
    NETWORK,
    UNKNOWN
}

sealed interface AuthResult {
    data class Success(val user: User) : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}
