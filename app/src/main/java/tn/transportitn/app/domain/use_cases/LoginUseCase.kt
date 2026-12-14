package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.data.repositories.AuthRepository
import tn.transportitn.app.domain.models.AuthError
import tn.transportitn.app.domain.models.AuthResult
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        if (email.isBlank()) return AuthResult.Failure(AuthError.INVALID_EMAIL)
        if (password.isEmpty()) return AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        return repository.login(email, password)
    }
}
