package tn.transportitn.app.ui.settings.state_holder

import tn.transportitn.app.domain.models.AppLanguage

data class SettingsState(
    /** null tant que la langue n'est pas lue. */
    val language: AppLanguage? = null,
    /** Vrai juste après un changement de langue : l'écran doit être recréé. */
    val recreateRequired: Boolean = false
)