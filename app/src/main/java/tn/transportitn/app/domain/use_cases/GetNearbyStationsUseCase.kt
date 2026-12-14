package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.transportitn.app.common.Resource
import tn.transportitn.app.data.repositories.TransportRepository
import tn.transportitn.app.domain.models.NearbyStation
import tn.transportitn.app.domain.models.Station
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import javax.inject.Inject

/**
 * Stations les plus proches d'une station donnée, triées par distance.
 * - les arrêts sans nom sont ignorés ;
 * - les doublons (même nom et même type, par exemple les deux côtés d'une rue) ne comptent qu'une fois ;
 * - la station d'origine et ses homonymes de même type sont exclus.
 */
class GetNearbyStationsUseCase @Inject constructor(
    private val repository: TransportRepository
) {

    suspend operator fun invoke(
        origin: Station,
        limit: Int = DEFAULT_LIMIT,
        maxDistanceMeters: Double = DEFAULT_MAX_DISTANCE_METERS
    ): Resource<List<NearbyStation>> =
        when (val result = repository.getStations()) {
            is Resource.Success ->
                Resource.Success(findNearby(result.data, origin, limit, maxDistanceMeters))
            is Resource.Error ->
                Resource.Error(
                    result.message,
                    result.data?.let { findNearby(it, origin, limit, maxDistanceMeters) }
                )
            Resource.Loading -> Resource.Loading
        }

    private suspend fun findNearby(
        stations: List<Station>,
        origin: Station,
        limit: Int,
        maxDistanceMeters: Double
    ): List<NearbyStation> = withContext(Dispatchers.Default) {
        stations.asSequence()
            .filter { it.id != origin.id }
            .filter { it.name.isNotBlank() }
            .filterNot { it.type == origin.type && it.name.equals(origin.name, ignoreCase = true) }
            .map { NearbyStation(it, distanceMeters(origin, it)) }
            .filter { it.distanceMeters <= maxDistanceMeters }
            .sortedBy { it.distanceMeters }
            .distinctBy { it.station.type to it.station.name.trim().lowercase() }
            .take(limit)
            .toList()
    }

    /** Distance à vol d'oiseau (formule de haversine), sans dépendance Android. */
    private fun distanceMeters(a: Station, b: Station): Double {
        val lat1 = a.latitude * PI / 180
        val lat2 = b.latitude * PI / 180
        val dLat = lat2 - lat1
        val dLon = (b.longitude - a.longitude) * PI / 180
        val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return 2 * EARTH_RADIUS_METERS * asin(min(1.0, sqrt(h)))
    }

    private companion object {
        const val DEFAULT_LIMIT = 5
        const val DEFAULT_MAX_DISTANCE_METERS = 1500.0
        const val EARTH_RADIUS_METERS = 6_371_000.0
    }
}
