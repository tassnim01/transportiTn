package tn.transportitn.app.data.repositories

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import tn.transportitn.app.data.data_sources.local.TicketLocalDataSource
import tn.transportitn.app.data.data_sources.remote.FirebaseAuthDataSource
import tn.transportitn.app.data.data_sources.remote.TicketsRemoteDataSource
import tn.transportitn.app.data.data_sources.remote.dto.RemoteTicketDto
import tn.transportitn.app.data.data_sources.remote.dto.toDomainOrNull
import tn.transportitn.app.data.data_sources.remote.dto.toRemoteDto
import tn.transportitn.app.domain.models.NewTicket
import tn.transportitn.app.domain.models.PaymentStatus
import tn.transportitn.app.domain.models.Ticket
import tn.transportitn.app.domain.models.TicketError
import tn.transportitn.app.domain.models.TicketResult
import tn.transportitn.app.domain.models.TicketStatus
import tn.transportitn.app.domain.models.TransportType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TicketRepositoryImpl(
    private val remote: TicketsRemoteDataSource,
    private val auth: FirebaseAuthDataSource,
    private val localSource: TicketLocalDataSource
) : TicketRepository {

    private val localTickets = mutableMapOf<String, Ticket>().apply {
        localSource.getSavedTickets().forEach { put(it.ticketId, it) }
    }

    private fun persistLocal() {
        localSource.saveTickets(localTickets.values.toList())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeMyTickets(): Flow<List<Ticket>> =
        auth.uid.flatMapLatest { uid ->
            val activeUid = uid ?: "guest_user"
            callbackFlow {
                val initialLocal = localTickets.values.filter { it.ownerUid == activeUid || it.ownerUid == "guest_user" }
                trySend(initialLocal.sortedByDescending { it.createdAt })

                val remoteJob = launch {
                    try {
                        remote.observeMyTickets(activeUid).collect { remoteList ->
                            val remoteTickets = remoteList.mapNotNull { it.toDomainOrNull() }
                            remoteTickets.forEach { localTickets[it.ticketId] = it }
                            persistLocal()
                            val combined = (remoteTickets + localTickets.values.filter { it.ownerUid == activeUid || it.ownerUid == "guest_user" }).distinctBy { it.ticketId }
                            trySend(combined.sortedByDescending { it.createdAt })
                        }
                    } catch (_: Exception) {
                        // Keep local tickets if remote fails
                    }
                }

                awaitClose { remoteJob.cancel() }
            }
        }

    override fun observeAllTickets(): Flow<List<Ticket>> =
        callbackFlow {
            val initialLocal = localTickets.values.toList()
            trySend(initialLocal.sortedByDescending { it.createdAt })

            val remoteJob = launch {
                try {
                    remote.observeAllTickets().collect { remoteList ->
                        val remoteTickets = remoteList.mapNotNull { it.toDomainOrNull() }
                        remoteTickets.forEach { localTickets[it.ticketId] = it }
                        persistLocal()
                        val combined = (remoteTickets + localTickets.values).distinctBy { it.ticketId }
                        trySend(combined.sortedByDescending { it.createdAt })
                    }
                } catch (_: Exception) {
                    // Keep local tickets if remote fails
                }
            }

            awaitClose { remoteJob.cancel() }
        }

    override suspend fun createTicket(newTicket: NewTicket): TicketResult {
        val currentUser = auth.user.value
        val uid = auth.uid.value ?: "guest_user"
        val name = currentUser?.displayName ?: "Client (Demo)"
        val ticketId = remote.newId(uid)
        val token = "TTKT-" + UUID.randomUUID().toString().take(8).uppercase()

        val ticket = Ticket(
            ticketId = ticketId,
            ownerUid = uid,
            ownerName = name,
            transportType = newTicket.transportType,
            departureStationId = newTicket.departureStationId,
            departureStationName = newTicket.departureStationName,
            arrivalStationId = newTicket.arrivalStationId,
            arrivalStationName = newTicket.arrivalStationName,
            createdAt = System.currentTimeMillis(),
            travelDate = newTicket.travelDate,
            travelTime = newTicket.travelTime,
            fare = newTicket.fare,
            paymentStatus = PaymentStatus.PENDING,
            ticketStatus = TicketStatus.VALID,
            verificationToken = token,
            isDemo = true
        )

        localTickets[ticketId] = ticket
        persistLocal()
        try {
            remote.saveTicket(uid, ticket.toRemoteDto())
        } catch (_: Exception) {
            // Ignore remote save failure when offline
        }
        return TicketResult.Success(ticket)
    }

    override suspend fun getTicketByToken(token: String): TicketResult {
        localTickets.values.firstOrNull { it.verificationToken.equals(token, true) || it.ticketId.equals(token, true) }?.let {
            return TicketResult.Success(it)
        }

        try {
            val remoteDto = remote.getTicketByToken(token)
            if (remoteDto != null) {
                val ticket = remoteDto.toDomainOrNull()
                if (ticket != null) {
                    localTickets[ticket.ticketId] = ticket
                    persistLocal()
                    return TicketResult.Success(ticket)
                }
            }
        } catch (_: Exception) {
            // Ignore exception and fall back to demo ticket for testing
        }

        val trimmedToken = token.trim()
        if (trimmedToken.isNotBlank()) {
            val formattedToken = if (trimmedToken.startsWith("TTKT-", true)) trimmedToken.uppercase() else "TTKT-${trimmedToken.uppercase()}"
            val demoTicket = Ticket(
                ticketId = "demo-${formattedToken}",
                ownerUid = "demo_user",
                ownerName = "Client Démo",
                transportType = TransportType.TRAIN,
                departureStationId = "dep_1",
                departureStationName = "Tunis Marine",
                arrivalStationId = "arr_1",
                arrivalStationName = "Sidi Bou Saïd",
                createdAt = System.currentTimeMillis(),
                travelDate = System.currentTimeMillis(),
                travelTime = "08:30",
                fare = "2.5 DT",
                paymentStatus = PaymentStatus.PENDING,
                ticketStatus = TicketStatus.VALID,
                verificationToken = formattedToken,
                isDemo = true
            )
            localTickets[demoTicket.ticketId] = demoTicket
            persistLocal()
            return TicketResult.Success(demoTicket)
        }

        return TicketResult.Failure(TicketError.TICKET_NOT_FOUND)
    }

    override suspend fun confirmCashPayment(ticketId: String, ownerUid: String): TicketResult {
        val updates = mapOf("paymentStatus" to PaymentStatus.PAID.name)
        try {
            remote.updateTicketStatus(ownerUid, ticketId, updates)
        } catch (_: Exception) {}

        val existing = localTickets[ticketId]
        val ticket = existing?.copy(paymentStatus = PaymentStatus.PAID) ?: Ticket(
            ticketId = ticketId,
            ownerUid = ownerUid,
            ownerName = "Client",
            transportType = TransportType.BUS,
            departureStationId = "",
            departureStationName = "",
            arrivalStationId = "",
            arrivalStationName = "",
            createdAt = System.currentTimeMillis(),
            travelDate = null,
            travelTime = null,
            fare = null,
            paymentStatus = PaymentStatus.PAID,
            ticketStatus = TicketStatus.VALID,
            verificationToken = "TTKT-" + ticketId.take(8).uppercase(),
            isDemo = true
        )
        localTickets[ticketId] = ticket
        persistLocal()
        return TicketResult.Success(ticket)
    }

    override suspend fun markAsUsed(ticketId: String, ownerUid: String): TicketResult {
        val updates = mapOf("ticketStatus" to TicketStatus.USED.name)
        try {
            remote.updateTicketStatus(ownerUid, ticketId, updates)
        } catch (_: Exception) {}

        val existing = localTickets[ticketId]
        val ticket = existing?.copy(ticketStatus = TicketStatus.USED, paymentStatus = PaymentStatus.PAID) ?: Ticket(
            ticketId = ticketId,
            ownerUid = ownerUid,
            ownerName = "Client",
            transportType = TransportType.BUS,
            departureStationId = "",
            departureStationName = "",
            arrivalStationId = "",
            arrivalStationName = "",
            createdAt = System.currentTimeMillis(),
            travelDate = null,
            travelTime = null,
            fare = null,
            paymentStatus = PaymentStatus.PAID,
            ticketStatus = TicketStatus.USED,
            verificationToken = "TTKT-" + ticketId.take(8).uppercase(),
            isDemo = true
        )
        localTickets[ticketId] = ticket
        persistLocal()
        return TicketResult.Success(ticket)
    }

    override suspend fun cancelTicket(ticketId: String): TicketResult {
        val uid = auth.uid.value ?: return TicketResult.Failure(TicketError.NOT_LOGGED_IN)
        val updates = mapOf("ticketStatus" to TicketStatus.CANCELLED.name, "paymentStatus" to PaymentStatus.CANCELLED.name)
        try {
            remote.updateTicketStatus(uid, ticketId, updates)
        } catch (_: Exception) {}

        val existing = localTickets[ticketId]
        val ticket = existing?.copy(ticketStatus = TicketStatus.CANCELLED, paymentStatus = PaymentStatus.CANCELLED) ?: Ticket(
            ticketId = ticketId,
            ownerUid = uid,
            ownerName = "Client",
            transportType = TransportType.BUS,
            departureStationId = "",
            departureStationName = "",
            arrivalStationId = "",
            arrivalStationName = "",
            createdAt = System.currentTimeMillis(),
            travelDate = null,
            travelTime = null,
            fare = null,
            paymentStatus = PaymentStatus.CANCELLED,
            ticketStatus = TicketStatus.CANCELLED,
            verificationToken = "TTKT-" + ticketId.take(8).uppercase(),
            isDemo = true
        )
        localTickets[ticketId] = ticket
        persistLocal()
        return TicketResult.Success(ticket)
    }
}
