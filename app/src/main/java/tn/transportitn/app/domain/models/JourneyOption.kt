package tn.transportitn.app.domain.models

/** Pour un mode : station la plus proche du départ et station la plus proche de l'arrivée. */
data class JourneyOption(
    val type: TransportType,
    val boardStation: Station,
    val boardMeters: Float,
    val alightStation: Station,
    val alightMeters: Float,
    val betweenMeters: Float
)
