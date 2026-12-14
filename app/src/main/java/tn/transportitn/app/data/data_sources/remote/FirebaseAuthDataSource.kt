package tn.transportitn.app.data.data_sources.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tn.transportitn.app.domain.models.User

class FirebaseAuthDataSource(private val auth: FirebaseAuth) {

    private val _user = MutableStateFlow(auth.currentUser?.toDomainUser())
    private val _uid = MutableStateFlow(auth.currentUser?.uid)

    /** Utilisateur connecté (null si personne). */
    val user: StateFlow<User?> = _user.asStateFlow()

    /** Identifiant Firebase de l'utilisateur connecté, utilisé comme clé des favoris distants. */
    val uid: StateFlow<String?> = _uid.asStateFlow()

    init {
        auth.addAuthStateListener { refresh(it.currentUser) }
    }

    private fun refresh(firebaseUser: FirebaseUser?) {
        _user.value = firebaseUser?.toDomainUser()
        _uid.value = firebaseUser?.uid
    }

    suspend fun register(name: String, email: String, password: String) {
        val created = auth.createUserWithEmailAndPassword(email, password).await().user ?: return
        try {
            val profile = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
            created.updateProfile(profile).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Le compte existe : sans nom enregistré, l'affichage se rabat sur le début de l'e-mail
        }
        refresh(auth.currentUser)
    }

    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    fun logout() = auth.signOut()

    fun setDemoUser(demoUser: User) {
        _user.value = demoUser
        _uid.value = "DEMO-UID-${demoUser.email}"
    }
}

private fun FirebaseUser.toDomainUser(): User {
    val mail = email.orEmpty()
    val role = if (mail.contains("responsible", true) || mail.contains("agent", true) || mail.contains("admin", true) || mail.contains("controleur", true) || mail.contains("controller", true)) "RESPONSIBLE" else "CLIENT"
    return User(
        email = mail,
        displayName = displayName?.takeIf { it.isNotBlank() } ?: mail.substringBefore('@'),
        role = role
    )
}
