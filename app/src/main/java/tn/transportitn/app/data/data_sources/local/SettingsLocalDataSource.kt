package tn.transportitn.app.data.data_sources.local

import android.content.Context
import tn.transportitn.app.common.Constants

/** Préférences de l'utilisateur, stockées dans un petit fichier SharedPreferences. */
class SettingsLocalDataSource(context: Context) {

    private val prefs =
        context.getSharedPreferences(Constants.PREFS_SETTINGS, Context.MODE_PRIVATE)

    /** Code de langue choisi ("fr", "ar", "en"), ou null si l'utilisateur n'a jamais choisi. */
    fun getLanguageTag(): String? = prefs.getString(Constants.PREF_LANGUAGE, null)

    fun setLanguageTag(tag: String) {
        prefs.edit().putString(Constants.PREF_LANGUAGE, tag).apply()
    }
    fun isOnboardingCompleted(): Boolean =
        prefs.getBoolean(Constants.PREF_ONBOARDING_COMPLETED, false)

    fun setOnboardingCompleted() {
        prefs.edit().putBoolean(Constants.PREF_ONBOARDING_COMPLETED, true).apply()
    }
}