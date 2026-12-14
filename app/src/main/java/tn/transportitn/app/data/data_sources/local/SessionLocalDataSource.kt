package tn.transportitn.app.data.data_sources.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tn.transportitn.app.common.Constants

/** Mémorise quel compte est connecté (l'e-mail), pour rester connecté après un redémarrage. */
class SessionLocalDataSource(context: Context) {
    private val prefs = context.getSharedPreferences(Constants.PREFS_SESSION, Context.MODE_PRIVATE)
    private val _currentEmail = MutableStateFlow(prefs.getString(Constants.PREF_CURRENT_EMAIL, null))
    val currentEmail: StateFlow<String?> = _currentEmail.asStateFlow()

    fun setCurrentEmail(email: String?) {
        val editor = prefs.edit()
        if (email == null) editor.remove(Constants.PREF_CURRENT_EMAIL)
        else editor.putString(Constants.PREF_CURRENT_EMAIL, email)
        editor.apply()
        _currentEmail.value = email
    }
}
