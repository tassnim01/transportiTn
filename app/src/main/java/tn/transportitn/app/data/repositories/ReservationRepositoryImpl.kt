package tn.transportitn.app.data.repositories

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import tn.transportitn.app.data.data_sources.remote.FirebaseAuthDataSource
import tn.transportitn.app.data.data_sources.remote.ReservationsRemoteDataSource
import tn.transportitn.app.data.data_sources.remote.dto.RemoteReservationDto
import tn.transportitn.app.data.data_sources.remote.dto.toDomainOrNull
import tn.transportitn.app.domain.models.NewReservation
import tn.transportitn.app.domain.models.Reservation
import tn.transportitn.app.domain.models.ReservationError
import tn.transportitn.app.domain.models.ReservationResult

class ReservationRepositoryImpl(
    private val remote: ReservationsRemoteDataSource,
    private val auth: FirebaseAuthDataSource
) : ReservationRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeReservations(): Flow<List<Reservation>> =
        auth.uid.flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else remote.observe(uid).map { list -> list.mapNotNull { it.toDomainOrNull() } }
        }

    override suspend fun create(reservation: NewReservation): ReservationResult {
        val uid = auth.uid.value ?: return ReservationResult.Failure(ReservationError.NOT_LOGGED_IN)
        val id = remote.newId(uid)
        // Le code commence toujours par DEMO : il ne peut pas être pris pour une vraie référence
        val code = "DEMO-" + id.take(6).uppercase()
        remote.add(
            uid,
            RemoteReservationDto(
                id = id,
                code = code,
                type = reservation.type.name,
                fromName = reservation.fromName,
                toName = reservation.toName,
                dateMillis = reservation.dateMillis,
                passengers = reservation.passengers,
                createdAt = System.currentTimeMillis()
            )
        )
        return ReservationResult.Success(code)
    }

    override suspend fun delete(id: String) {
        val uid = auth.uid.value ?: return
        remote.remove(uid, id)
    }
}
