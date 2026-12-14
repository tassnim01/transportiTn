package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.transportitn.app.common.Resource
import tn.transportitn.app.data.repositories.TransportRepository
import tn.transportitn.app.domain.models.City
import tn.transportitn.app.domain.models.CityOverview
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import javax.inject.Inject
import kotlin.math.*

/** Compte les vraies stations situées à moins de 15 km du centre de chaque ville. */
class GetCityOverviewsUseCase @Inject constructor(
    private val repository: TransportRepository
) {
    suspend operator fun invoke(): List<CityOverview> {
        val result = repository.getStations()
        val stations: List<Station> = when (result) {
            is Resource.Success -> result.data
            is Resource.Error -> result.data.orEmpty()
            Resource.Loading -> emptyList()
        }
        return withContext(Dispatchers.Default) {
            City.entries.map { city ->
                val nearby = stations.filter { station -> distanceKm(city, station) <= RADIUS_KM }
                CityOverview(
                    city = city,
                    busCount = nearby.count { it.type == TransportType.BUS },
                    trainCount = nearby.count { it.type == TransportType.TRAIN },
                    metroCount = nearby.count { it.type == TransportType.METRO }
                )
            }
        }
    }

    private fun distanceKm(city: City, station: Station): Double {
        val dLat = Math.toRadians(station.latitude - city.latitude)
        val dLon = Math.toRadians(station.longitude - city.longitude)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(city.latitude)) * cos(Math.toRadians(station.latitude)) * sin(dLon / 2).pow(2)
        return 2 * 6371.0 * asin(sqrt(a))
    }

    private companion object {
        const val RADIUS_KM = 15.0
    }
}
