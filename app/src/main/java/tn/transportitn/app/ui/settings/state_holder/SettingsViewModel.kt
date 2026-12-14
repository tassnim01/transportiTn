package tn.transportitn.app.ui.settings.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.transportitn.app.domain.models.AppLanguage
import tn.transportitn.app.domain.use_cases.GetLanguageUseCase
import tn.transportitn.app.domain.use_cases.SetLanguageUseCase
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getLanguage: GetLanguageUseCase,
    private val setLanguage: SetLanguageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.update { it.copy(language = getLanguage()) }
        }
    }

    fun onLanguageSelected(language: AppLanguage) {
        if (language == _state.value.language) return
        viewModelScope.launch {
            setLanguage(language)
            _state.update { it.copy(language = language, recreateRequired = true) }
        }
    }

    /** Appelé juste avant de recréer l'écran, pour ne pas le recréer en boucle. */
    fun onRecreateHandled() {
        _state.update { it.copy(recreateRequired = false) }
    }
}