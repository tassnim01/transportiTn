package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.data.repositories.ReservationRepository
import tn.transportitn.app.domain.models.Reservation
import javax.inject.Inject

class ObserveReservationsUseCase @Inject constructor(
    private val repository: ReservationRepository
) {
    operator fun invoke(): Flow<List<Reservation>> = repository.observeReservations()
}
