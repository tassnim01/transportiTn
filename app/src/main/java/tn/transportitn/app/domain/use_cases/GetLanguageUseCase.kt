package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.data.repositories.SettingsRepository
import tn.transportitn.app.domain.models.AppLanguage
import javax.inject.Inject

class GetLanguageUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(): AppLanguage = repository.getLanguage()
}