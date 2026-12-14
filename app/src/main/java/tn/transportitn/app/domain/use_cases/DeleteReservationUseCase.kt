package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.data.repositories.ReservationRepository
import javax.inject.Inject

class DeleteReservationUseCase @Inject constructor(
    private val repository: ReservationRepository
) {
    suspend operator fun invoke(id: String) = repository.delete(id)
}
