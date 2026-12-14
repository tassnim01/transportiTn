package tn.transportitn.app.domain.models

/** Villes proposées sur l'accueil (coordonnées du centre-ville). */
enum class City(val latitude: Double, val longitude: Double) {
    TUNIS(36.8065, 10.1815),
    SOUSSE(35.8256, 10.6369),
    SFAX(34.7406, 10.7603)
}