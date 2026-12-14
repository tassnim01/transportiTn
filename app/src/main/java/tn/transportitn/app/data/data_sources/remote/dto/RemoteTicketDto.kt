package tn.transportitn.app.data.data_sources.remote.dto

import tn.transportitn.app.domain.models.PaymentStatus
import tn.transportitn.app.domain.models.Ticket
import tn.transportitn.app.domain.models.TicketStatus
import tn.transportitn.app.domain.models.TransportType

data class RemoteTicketDto(
    val ticketId: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val transportType: String = "",
    val departureStationId: String = "",
    val departureStationName: String = "",
    val arrivalStationId: String = "",
    val arrivalStationName: String = "",
    val createdAt: Long = 0L,
    val travelDate: Long? = null,
    val travelTime: String? = null,
    val fare: String? = null,
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val ticketStatus: String = TicketStatus.VALID.name,
    val verificationToken: String = "",
    val isDemo: Boolean = true
)

fun RemoteTicketDto.toDomainOrNull(): Ticket? {
    val type = TransportType.entries.firstOrNull { it.name == transportType } ?: return null
    val pStatus = runCatching { PaymentStatus.valueOf(paymentStatus) }.getOrDefault(PaymentStatus.PENDING)
    val tStatus = runCatching { TicketStatus.valueOf(ticketStatus) }.getOrDefault(TicketStatus.VALID)
    return Ticket(
        ticketId = ticketId,
        ownerUid = ownerUid,
        ownerName = ownerName,
        transportType = type,
        departureStationId = departureStationId,
        departureStationName = departureStationName,
        arrivalStationId = arrivalStationId,
        arrivalStationName = arrivalStationName,
        createdAt = createdAt,
        travelDate = travelDate,
        travelTime = travelTime,
        fare = fare,
        paymentStatus = pStatus,
        ticketStatus = tStatus,
        verificationToken = verificationToken,
        isDemo = isDemo
    )
}

fun Ticket.toRemoteDto(): RemoteTicketDto = RemoteTicketDto(
    ticketId = ticketId,
    ownerUid = ownerUid,
    ownerName = ownerName,
    transportType = transportType.name,
    departureStationId = departureStationId,
    departureStationName = departureStationName,
    arrivalStationId = arrivalStationId,
    arrivalStationName = arrivalStationName,
    createdAt = createdAt,
    travelDate = travelDate,
    travelTime = travelTime,
    fare = fare,
    paymentStatus = paymentStatus.name,
    ticketStatus = ticketStatus.name,
    verificationToken = verificationToken,
    isDemo = isDemo
)
