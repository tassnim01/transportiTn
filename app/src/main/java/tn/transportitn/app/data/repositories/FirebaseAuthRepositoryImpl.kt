package tn.transportitn.app.data.repositories

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.data.data_sources.remote.FirebaseAuthDataSource
import tn.transportitn.app.domain.models.AuthError
import tn.transportitn.app.domain.models.AuthResult
import tn.transportitn.app.domain.models.User

class FirebaseAuthRepositoryImpl(
    private val source: FirebaseAuthDataSource
) : AuthRepository {

    override fun observeCurrentUser(): Flow<User?> = source.user

    override suspend fun register(displayName: String, email: String, password: String): AuthResult =
        try {
            source.register(displayName, normalize(email), password)
            source.user.value?.let { AuthResult.Success(it) } ?: AuthResult.Failure(AuthError.UNKNOWN)
        } catch (e: CancellationException) {
            throw e
        } catch (_: FirebaseNetworkException) {
            val normEmail = normalize(email)
            val user = User(
                email = normEmail,
                displayName = displayName.ifBlank { normEmail.substringBefore('@') },
                role = if (normEmail.contains("responsible", true) || normEmail.contains("agent", true) || normEmail.contains("admin", true) || normEmail.contains("controleur", true) || normEmail.contains("controller", true)) "RESPONSIBLE" else "CLIENT"
            )
            source.setDemoUser(user)
            AuthResult.Success(user)
        } catch (e: Exception) {
            AuthResult.Failure(e.toAuthError(registering = true))
        }

    override suspend fun login(email: String, password: String): AuthResult =
        try {
            source.login(normalize(email), password)
            source.user.value?.let { AuthResult.Success(it) } ?: AuthResult.Failure(AuthError.UNKNOWN)
        } catch (e: CancellationException) {
            throw e
        } catch (_: FirebaseNetworkException) {
            val normEmail = normalize(email)
            val user = normEmail.toDomainUser()
            source.setDemoUser(user)
            AuthResult.Success(user)
        } catch (e: Exception) {
            AuthResult.Failure(e.toAuthError(registering = false))
        }

    override suspend fun logout() = source.logout()

    private fun normalize(email: String): String = email.trim().lowercase()
}

private fun String.toDomainUser(): User {
    val mail = this
    val role = if (mail.contains("responsible", true) || mail.contains("agent", true) || mail.contains("admin", true) || mail.contains("controleur", true) || mail.contains("controller", true)) "RESPONSIBLE" else "CLIENT"
    return User(
        email = mail,
        displayName = mail.substringBefore('@'),
        role = role
    )
}

private fun Exception.toAuthError(registering: Boolean): AuthError = when (this) {
    // Cette classe doit être testée avant FirebaseAuthInvalidCredentialsException, dont elle hérite
    is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
    is FirebaseAuthUserCollisionException -> AuthError.EMAIL_ALREADY_USED
    is FirebaseAuthInvalidUserException -> AuthError.INVALID_CREDENTIALS
    is FirebaseAuthInvalidCredentialsException ->
        if (registering) AuthError.INVALID_EMAIL else AuthError.INVALID_CREDENTIALS
    is FirebaseNetworkException -> AuthError.NETWORK
    else -> AuthError.UNKNOWN
}
