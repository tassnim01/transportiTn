package tn.transportitn.app.data.repositories

import android.database.sqlite.SQLiteConstraintException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import tn.transportitn.app.data.data_sources.local.PasswordHasher
import tn.transportitn.app.data.data_sources.local.SessionLocalDataSource
import tn.transportitn.app.data.data_sources.local.UserDao
import tn.transportitn.app.data.data_sources.local.dto.UserEntity
import tn.transportitn.app.data.data_sources.local.dto.toUser
import tn.transportitn.app.domain.models.AuthError
import tn.transportitn.app.domain.models.AuthResult
import tn.transportitn.app.domain.models.User

class AuthRepositoryImpl(
    private val dao: UserDao,
    private val session: SessionLocalDataSource
) : AuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCurrentUser(): Flow<User?> =
        session.currentEmail.flatMapLatest { email ->
            if (email == null) flowOf(null)
            else dao.observeByEmail(email).map { it?.toUser() }
        }

    override suspend fun register(displayName: String, email: String, password: String): AuthResult =
        withContext(Dispatchers.Default) {
            val key = normalize(email)
            if (dao.findByEmail(key) != null) {
                return@withContext AuthResult.Failure(AuthError.EMAIL_ALREADY_USED)
            }
            val salt = PasswordHasher.newSalt()
            val entity = UserEntity(
                email = key,
                displayName = displayName.trim(),
                passwordHash = PasswordHasher.hash(password, salt),
                salt = salt,
                createdAt = System.currentTimeMillis()
            )
            try {
                dao.insert(entity)
            } catch (e: SQLiteConstraintException) {
                return@withContext AuthResult.Failure(AuthError.EMAIL_ALREADY_USED)
            }
            session.setCurrentEmail(key)
            AuthResult.Success(entity.toUser())
        }

    override suspend fun login(email: String, password: String): AuthResult =
        withContext(Dispatchers.Default) {
            val key = normalize(email)
            val entity = dao.findByEmail(key)
            // Même erreur pour « e-mail inconnu » et « mauvais mot de passe »
            if (entity == null || !PasswordHasher.verify(password, entity.salt, entity.passwordHash)) {
                return@withContext AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
            }
            session.setCurrentEmail(key)
            AuthResult.Success(entity.toUser())
        }

    override suspend fun logout() {
        session.setCurrentEmail(null)
    }

    private fun normalize(email: String): String = email.trim().lowercase()
}
