package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.data.repositories.AuthRepository
import tn.transportitn.app.domain.models.User
import javax.inject.Inject

class ObserveCurrentUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): Flow<User?> = repository.observeCurrentUser()
}
