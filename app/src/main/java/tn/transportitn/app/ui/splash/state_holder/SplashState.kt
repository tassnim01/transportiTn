package tn.transportitn.app.ui.splash.state_holder

data class SplashState(
    /** null tant que le splash est affiché ; sinon, l'onboarding a-t-il déjà été vu ? */
    val isOnboardingCompleted: Boolean? = null
)