package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.common.Constants
import tn.transportitn.app.data.repositories.AuthRepository
import tn.transportitn.app.domain.models.AuthError
import tn.transportitn.app.domain.models.AuthResult
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AuthResult {
        if (name.trim().length < Constants.NAME_MIN_LENGTH) return AuthResult.Failure(AuthError.NAME_REQUIRED)
        if (!EMAIL_REGEX.matches(email.trim())) return AuthResult.Failure(AuthError.INVALID_EMAIL)
        if (password.length < Constants.PASSWORD_MIN_LENGTH) return AuthResult.Failure(AuthError.WEAK_PASSWORD)
        if (password != confirmPassword) return AuthResult.Failure(AuthError.PASSWORDS_DONT_MATCH)
        return repository.register(name, email, password)
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
