package tn.transportitn.app.data.repositories

import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.domain.models.AuthResult
import tn.transportitn.app.domain.models.User

interface AuthRepository {
    fun observeCurrentUser(): Flow<User?>
    suspend fun register(displayName: String, email: String, password: String): AuthResult
    suspend fun login(email: String, password: String): AuthResult
    suspend fun logout()
}
