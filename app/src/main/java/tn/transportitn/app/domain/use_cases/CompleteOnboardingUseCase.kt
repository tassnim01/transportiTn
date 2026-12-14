package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.data.repositories.SettingsRepository
import javax.inject.Inject

class CompleteOnboardingUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke() = repository.completeOnboarding()
}