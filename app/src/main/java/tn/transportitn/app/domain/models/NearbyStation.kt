package tn.transportitn.app.domain.models

/** Une station proche d'une autre, avec sa distance à vol d'oiseau en mètres. */
data class NearbyStation(
    val station: Station,
    val distanceMeters: Double
)