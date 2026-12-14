package tn.transportitn.app.data.data_sources.local

import android.os.Build
import android.util.Base64
import tn.transportitn.app.common.Constants
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hachage de mot de passe PBKDF2 avec sel aléatoire.
 * Le résultat est enregistré sous la forme "algorithme:itérations:hash", ce qui permet
 * de vérifier un ancien hash même si les paramètres changent plus tard.
 */
object PasswordHasher {
    private const val KEY_LENGTH_BITS = 256
    private val random = SecureRandom()

    fun newSalt(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hash(password: String, salt: String): String {
        val algorithm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            "PBKDF2WithHmacSHA256"
        } else {
            "PBKDF2WithHmacSHA1"
        }
        val derived = derive(algorithm, password, salt, Constants.PBKDF2_ITERATIONS)
        return "$algorithm:${Constants.PBKDF2_ITERATIONS}:" + Base64.encodeToString(derived, Base64.NO_WRAP)
    }

    fun verify(password: String, salt: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 3) return false
        val iterations = parts[1].toIntOrNull() ?: return false
        val expected = runCatching { Base64.decode(parts[2], Base64.NO_WRAP) }.getOrNull() ?: return false
        val actual = runCatching { derive(parts[0], password, salt, iterations) }.getOrNull() ?: return false
        return MessageDigest.isEqual(expected, actual)
    }

    private fun derive(algorithm: String, password: String, salt: String, iterations: Int): ByteArray {
        val spec = PBEKeySpec(
            password.toCharArray(),
            Base64.decode(salt, Base64.NO_WRAP),
            iterations,
            KEY_LENGTH_BITS
        )
        try {
            return SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
