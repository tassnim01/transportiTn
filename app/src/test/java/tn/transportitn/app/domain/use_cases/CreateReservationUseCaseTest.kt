package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import tn.transportitn.app.common.Constants
import tn.transportitn.app.data.repositories.ReservationRepository
import tn.transportitn.app.domain.models.NewReservation
import tn.transportitn.app.domain.models.Reservation
import tn.transportitn.app.domain.models.ReservationError
import tn.transportitn.app.domain.models.ReservationResult
import tn.transportitn.app.domain.models.TransportType

class CreateReservationUseCaseTest {

    private class FakeReservationRepository : ReservationRepository {
        var created: NewReservation? = null
        override fun observeReservations(): Flow<List<Reservation>> = flowOf(emptyList())
        override suspend fun create(reservation: NewReservation): ReservationResult {
            created = reservation
            return ReservationResult.Success("DEMO-TEST01")
        }
        override suspend fun delete(id: String) = Unit
    }

    private val repository = FakeReservationRepository()
    private val useCase = CreateReservationUseCase(repository)

    // 2026-12-10 à midi UTC ; « aujourd'hui » à minuit UTC = 2026-12-10T00:00:00Z
    private val now = 1_796_904_000_000L
    private val today = now - now % Constants.MILLIS_PER_DAY
    private val day = Constants.MILLIS_PER_DAY

    private suspend fun book(
        type: TransportType = TransportType.TRAIN,
        date: Long? = today + day,
        passengers: Int = 2
    ) = useCase(type, "Tunis", "Sousse", date, passengers, now)

    private fun errorOf(result: ReservationResult) = (result as ReservationResult.Failure).error

    @Test
    fun metro_isNotReservable() = runBlocking {
        assertEquals(ReservationError.UNSUPPORTED_MODE, errorOf(book(type = TransportType.METRO)))
        assertEquals(null, repository.created)
    }

    @Test
    fun missingDate_isRejected() = runBlocking {
        assertEquals(ReservationError.DATE_MISSING, errorOf(book(date = null)))
    }

    @Test
    fun yesterday_isRejected() = runBlocking {
        assertEquals(ReservationError.DATE_IN_PAST, errorOf(book(date = today - day)))
    }

    @Test
    fun today_isAccepted() = runBlocking {
        assertTrue(book(date = today) is ReservationResult.Success)
    }

    @Test
    fun zeroPassengers_isRejected() = runBlocking {
        assertEquals(ReservationError.INVALID_PASSENGERS, errorOf(book(passengers = 0)))
    }

    @Test
    fun tooManyPassengers_isRejected() = runBlocking {
        val tooMany = Constants.RESERVATION_MAX_PASSENGERS + 1
        assertEquals(ReservationError.INVALID_PASSENGERS, errorOf(book(passengers = tooMany)))
    }

    @Test
    fun validBooking_isForwardedToRepository() = runBlocking {
        val result = book(type = TransportType.BUS, date = today + 2 * day, passengers = 3)
        assertEquals("DEMO-TEST01", (result as ReservationResult.Success).code)
        assertEquals(
            NewReservation(TransportType.BUS, "Tunis", "Sousse", today + 2 * day, 3),
            repository.created
        )
    }
}
