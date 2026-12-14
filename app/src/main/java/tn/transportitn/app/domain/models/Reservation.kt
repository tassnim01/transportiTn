package tn.transportitn.app.domain.models

/** Réservation de SIMULATION : elle n'a aucune valeur de billet. */
data class Reservation(
    val id: String,
    val code: String,
    val type: TransportType,
    val fromName: String,
    val toName: String,
    /** Jour du voyage, en millisecondes UTC à minuit (valeur du sélecteur de date). */
    val dateMillis: Long,
    val passengers: Int,
    val createdAt: Long,
    /** false tant que l'écriture n'a pas été confirmée par le serveur. */
    val isSynced: Boolean
)

data class NewReservation(
    val type: TransportType,
    val fromName: String,
    val toName: String,
    val dateMillis: Long,
    val passengers: Int
)

enum class ReservationError {
    NOT_LOGGED_IN,
    DATE_MISSING,
    DATE_IN_PAST,
    INVALID_PASSENGERS,
    UNSUPPORTED_MODE
}

sealed interface ReservationResult {
    data class Success(val code: String) : ReservationResult
    data class Failure(val error: ReservationError) : ReservationResult
}

/** Seuls le train et le bus sont proposés à la réservation (simulation). */
fun TransportType.isReservable(): Boolean =
    this == TransportType.BUS || this == TransportType.TRAIN
