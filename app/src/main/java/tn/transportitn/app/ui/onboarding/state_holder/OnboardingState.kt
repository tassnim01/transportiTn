package tn.transportitn.app.ui.onboarding.state_holder

data class OnboardingState(
    /** Vrai une fois « onboarding vu » enregistré : l'écran peut passer à l'accueil. */
    val isFinished: Boolean = false
)