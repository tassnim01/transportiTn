package tn.transportitn.app.ui.reservation.state_holder

import tn.transportitn.app.domain.models.Reservation

data class ReservationsState(
    val isLoading: Boolean = true,
    val reservations: List<Reservation> = emptyList()
)
