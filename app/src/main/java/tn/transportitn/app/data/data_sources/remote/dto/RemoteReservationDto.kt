package tn.transportitn.app.data.data_sources.remote.dto

import tn.transportitn.app.domain.models.Reservation
import tn.transportitn.app.domain.models.TransportType

/** Une réservation de simulation telle qu'elle est stockée dans Firestore. */
data class RemoteReservationDto(
    val id: String,
    val code: String,
    val type: String,
    val fromName: String,
    val toName: String,
    val dateMillis: Long,
    val passengers: Int,
    val createdAt: Long,
    val status: String = STATUS_DEMO,
    val pendingSync: Boolean = false
) {
    companion object {
        const val STATUS_DEMO = "DEMO"
    }
}

fun RemoteReservationDto.toDomainOrNull(): Reservation? {
    val transportType = TransportType.entries.firstOrNull { it.name == type } ?: return null
    return Reservation(
        id = id,
        code = code,
        type = transportType,
        fromName = fromName,
        toName = toName,
        dateMillis = dateMillis,
        passengers = passengers,
        createdAt = createdAt,
        isSynced = !pendingSync
    )
}
