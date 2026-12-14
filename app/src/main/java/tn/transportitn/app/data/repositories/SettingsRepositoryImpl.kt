package tn.transportitn.app.data.repositories

import tn.transportitn.app.data.data_sources.local.SettingsLocalDataSource
import tn.transportitn.app.domain.models.AppLanguage
import java.util.Locale

class SettingsRepositoryImpl(
    private val localDataSource: SettingsLocalDataSource
) : SettingsRepository {

    override suspend fun getLanguage(): AppLanguage =
        AppLanguage.fromTag(localDataSource.getLanguageTag())
            ?: AppLanguage.fromTag(Locale.getDefault().language)
            ?: AppLanguage.FRENCH

    override suspend fun setLanguage(language: AppLanguage) {
        localDataSource.setLanguageTag(language.tag)
    }
    override suspend fun isOnboardingCompleted(): Boolean =
        localDataSource.isOnboardingCompleted()

    override suspend fun completeOnboarding() {
        localDataSource.setOnboardingCompleted()
    }
}