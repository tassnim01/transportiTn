package tn.transportitn.app.data.repositories

import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.domain.models.NewTicket
import tn.transportitn.app.domain.models.Ticket
import tn.transportitn.app.domain.models.TicketResult

interface TicketRepository {
    fun observeMyTickets(): Flow<List<Ticket>>
    fun observeAllTickets(): Flow<List<Ticket>>
    suspend fun createTicket(newTicket: NewTicket): TicketResult
    suspend fun getTicketByToken(token: String): TicketResult
    suspend fun confirmCashPayment(ticketId: String, ownerUid: String): TicketResult
    suspend fun markAsUsed(ticketId: String, ownerUid: String): TicketResult
    suspend fun cancelTicket(ticketId: String): TicketResult
}
