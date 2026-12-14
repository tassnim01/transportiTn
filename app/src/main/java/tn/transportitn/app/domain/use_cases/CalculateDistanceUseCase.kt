package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.domain.models.Station
import javax.inject.Inject
import kotlin.math.*

/** Distance à vol d'oiseau (haversine) entre deux stations, en mètres. */
class CalculateDistanceUseCase @Inject constructor() {
    operator fun invoke(from: Station, to: Station): Float {
        val r = 6_371_000.0
        val dLat = Math.toRadians(to.latitude - from.latitude)
        val dLon = Math.toRadians(to.longitude - from.longitude)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(from.latitude)) * cos(Math.toRadians(to.latitude)) * sin(dLon / 2).pow(2)
        return (2 * r * asin(sqrt(a))).toFloat()
    }
}