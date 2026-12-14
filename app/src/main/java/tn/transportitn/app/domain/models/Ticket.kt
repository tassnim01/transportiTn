package tn.transportitn.app.domain.models

enum class PaymentStatus {
    PENDING,
    PAID,
    CANCELLED
}

enum class TicketStatus {
    VALID,
    USED,
    EXPIRED,
    CANCELLED
}

data class Ticket(
    val ticketId: String,
    val ownerUid: String,
    val ownerName: String,
    val transportType: TransportType,
    val departureStationId: String,
    val departureStationName: String,
    val arrivalStationId: String,
    val arrivalStationName: String,
    val createdAt: Long,
    val travelDate: Long?,
    val travelTime: String?,
    val fare: String?,
    val paymentStatus: PaymentStatus,
    val ticketStatus: TicketStatus,
    val verificationToken: String,
    val isDemo: Boolean = true
)

data class NewTicket(
    val transportType: TransportType,
    val departureStationId: String,
    val departureStationName: String,
    val arrivalStationId: String,
    val arrivalStationName: String,
    val travelDate: Long?,
    val travelTime: String?,
    val fare: String?
)

enum class TicketError {
    NOT_LOGGED_IN,
    NOT_AUTHORIZED,
    TICKET_NOT_FOUND,
    ALREADY_PAID,
    ALREADY_USED,
    INVALID_TOKEN,
    UNSUPPORTED_MODE
}

sealed interface TicketResult {
    data class Success(val ticket: Ticket) : TicketResult
    data class Failure(val error: TicketError) : TicketResult
}

fun TransportType.isTicketable(): Boolean =
    this == TransportType.BUS || this == TransportType.TRAIN
