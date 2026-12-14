package tn.transportitn.app.data.repositories

import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.domain.models.NewReservation
import tn.transportitn.app.domain.models.Reservation
import tn.transportitn.app.domain.models.ReservationResult

interface ReservationRepository {
    fun observeReservations(): Flow<List<Reservation>>
    suspend fun create(reservation: NewReservation): ReservationResult
    suspend fun delete(id: String)
}
