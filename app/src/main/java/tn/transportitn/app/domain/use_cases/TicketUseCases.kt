package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.data.repositories.TicketRepository
import tn.transportitn.app.domain.models.NewTicket
import tn.transportitn.app.domain.models.Ticket
import tn.transportitn.app.domain.models.TicketError
import tn.transportitn.app.domain.models.TicketResult
import tn.transportitn.app.domain.models.isTicketable
import javax.inject.Inject

class CreateTicketUseCase @Inject constructor(
    private val repository: TicketRepository
) {
    suspend operator fun invoke(newTicket: NewTicket): TicketResult {
        if (!newTicket.transportType.isTicketable()) {
            return TicketResult.Failure(TicketError.UNSUPPORTED_MODE)
        }
        return repository.createTicket(newTicket)
    }
}

class ObserveMyTicketsUseCase @Inject constructor(
    private val repository: TicketRepository
) {
    operator fun invoke(): Flow<List<Ticket>> = repository.observeMyTickets()
}

class ObserveAllTicketsUseCase @Inject constructor(
    private val repository: TicketRepository
) {
    operator fun invoke(): Flow<List<Ticket>> = repository.observeAllTickets()
}

class GetTicketByTokenUseCase @Inject constructor(
    private val repository: TicketRepository
) {
    suspend operator fun invoke(token: String): TicketResult = repository.getTicketByToken(token)
}

class ConfirmCashPaymentUseCase @Inject constructor(
    private val repository: TicketRepository
) {
    suspend operator fun invoke(ticketId: String, ownerUid: String): TicketResult =
        repository.confirmCashPayment(ticketId, ownerUid)
}

class MarkTicketAsUsedUseCase @Inject constructor(
    private val repository: TicketRepository
) {
    suspend operator fun invoke(ticketId: String, ownerUid: String): TicketResult =
        repository.markAsUsed(ticketId, ownerUid)
}
