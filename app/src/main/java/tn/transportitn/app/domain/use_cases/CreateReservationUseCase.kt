package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.common.Constants
import tn.transportitn.app.data.repositories.ReservationRepository
import tn.transportitn.app.domain.models.NewReservation
import tn.transportitn.app.domain.models.ReservationError
import tn.transportitn.app.domain.models.ReservationResult
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.domain.models.isReservable
import javax.inject.Inject

class CreateReservationUseCase @Inject constructor(
    private val repository: ReservationRepository
) {
    /** [nowMillis] est un paramètre pour pouvoir tester la règle « pas de date passée ». */
    suspend operator fun invoke(
        type: TransportType,
        fromName: String,
        toName: String,
        dateMillis: Long?,
        passengers: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): ReservationResult {
        if (!type.isReservable()) return ReservationResult.Failure(ReservationError.UNSUPPORTED_MODE)
        if (dateMillis == null) return ReservationResult.Failure(ReservationError.DATE_MISSING)

        val todayStart = nowMillis - (nowMillis % Constants.MILLIS_PER_DAY)
        if (dateMillis < todayStart) return ReservationResult.Failure(ReservationError.DATE_IN_PAST)

        if (passengers !in 1..Constants.RESERVATION_MAX_PASSENGERS) {
            return ReservationResult.Failure(ReservationError.INVALID_PASSENGERS)
        }
        return repository.create(NewReservation(type, fromName, toName, dateMillis, passengers))
    }
}
