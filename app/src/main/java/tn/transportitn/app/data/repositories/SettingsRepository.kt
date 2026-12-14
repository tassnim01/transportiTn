package tn.transportitn.app.data.repositories

import tn.transportitn.app.domain.models.AppLanguage

interface SettingsRepository {
    /** Langue choisie ; sans choix, celle du téléphone si elle est gérée, sinon le français. */
    suspend fun getLanguage(): AppLanguage

    suspend fun setLanguage(language: AppLanguage)
    suspend fun isOnboardingCompleted(): Boolean
    suspend fun completeOnboarding()
}