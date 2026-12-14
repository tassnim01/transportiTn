package tn.transportitn.app.ui.onboarding.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.transportitn.app.domain.use_cases.CompleteOnboardingUseCase
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboarding: CompleteOnboardingUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    /** « Commencer » comme « Passer » : on enregistre que l'onboarding a été vu. */
    fun onFinish() {
        viewModelScope.launch {
            completeOnboarding()
            _state.update { it.copy(isFinished = true) }
        }
    }
}