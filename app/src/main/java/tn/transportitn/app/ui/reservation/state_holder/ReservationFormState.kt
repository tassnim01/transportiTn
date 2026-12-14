package tn.transportitn.app.ui.reservation.state_holder

import tn.transportitn.app.domain.models.ReservationError
import tn.transportitn.app.domain.models.TransportType

data class ReservationFormState(
    val type: TransportType = TransportType.TRAIN,
    val fromName: String = "",
    val toName: String = "",
    val dateMillis: Long? = null,
    val passengers: Int = 1,
    val isLoggedIn: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: ReservationError? = null,
    val isDone: Boolean = false
)
