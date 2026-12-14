package tn.transportitn.app.ui.settings.ui_elements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tn.transportitn.app.domain.models.AppLanguage
import tn.transportitn.app.ui.settings.state_holder.AccountViewModel
import tn.transportitn.app.ui.settings.state_holder.SettingsState

/** Réglages : langue et à propos. Sans logique : l'état et les actions viennent de l'appelant. */
@Composable
fun SettingsScreen(
    state: SettingsState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onResponsibleClick: () -> Unit,
    modifier: Modifier = Modifier,
    accountViewModel: AccountViewModel = hiltViewModel()
) {
    val user by accountViewModel.user.collectAsStateWithLifecycle()

    SettingsContent(
        language = state.language ?: AppLanguage.FRENCH,
        onLanguageSelected = onLanguageSelected,
        user = user,
        onLoginClick = onLoginClick,
        onRegisterClick = onRegisterClick,
        onLogoutClick = accountViewModel::onLogout,
        onResponsibleClick = onResponsibleClick,
        modifier = modifier
    )
}
