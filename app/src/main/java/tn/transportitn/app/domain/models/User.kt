package tn.transportitn.app.domain.models

data class User(
    val email: String,
    val displayName: String,
    val role: String = "CLIENT"
) {
    val isResponsible: Boolean
        get() = role.equals("RESPONSIBLE", ignoreCase = true) ||
                email.contains("responsible", ignoreCase = true) ||
                email.contains("agent", ignoreCase = true) ||
                email.contains("admin", ignoreCase = true) ||
                email.contains("controleur", ignoreCase = true) ||
                email.contains("controller", ignoreCase = true)
}
