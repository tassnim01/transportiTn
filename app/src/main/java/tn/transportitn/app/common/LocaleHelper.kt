package tn.transportitn.app.common

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    /**
     * Applique la langue choisie dans les réglages, avec le sens d'écriture (RTL pour l'arabe).
     * Sans choix enregistré, l'application suit la langue du téléphone.
     */
    fun wrap(base: Context): Context {
        val tag = base.getSharedPreferences(Constants.PREFS_SETTINGS, Context.MODE_PRIVATE)
            .getString(Constants.PREF_LANGUAGE, null) ?: return base

        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)

        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return base.createConfigurationContext(configuration)
    }
}