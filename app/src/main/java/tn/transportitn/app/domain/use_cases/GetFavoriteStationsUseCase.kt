package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import tn.transportitn.app.common.Resource
import tn.transportitn.app.data.repositories.FavoritesRepository
import tn.transportitn.app.data.repositories.TransportRepository
import tn.transportitn.app.domain.models.Station
import javax.inject.Inject

/** Stations favorites (les plus récentes d'abord), résolues depuis les données locales. */
class GetFavoriteStationsUseCase @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
    private val transportRepository: TransportRepository
) {
    operator fun invoke(): Flow<Resource<List<Station>>> = flow {
        emit(Resource.Loading)
        val result = transportRepository.getStations()
        val stations: List<Station> = when (result) {
            is Resource.Success -> result.data
            is Resource.Error -> result.data.orEmpty()
            Resource.Loading -> emptyList()
        }
        val byKey: Map<String, Station> = stations.associateBy { station -> station.uniqueKey }

        emitAll(
            favoritesRepository.observeFavoriteKeys().map<List<String>, Resource<List<Station>>> { keys ->
                val favorites: List<Station> = keys.mapNotNull { key -> byKey[key] }
                if (result is Resource.Error && favorites.isEmpty() && keys.isNotEmpty()) {
                    Resource.Error<List<Station>>(result.message ?: "", favorites)
                } else {
                    Resource.Success<List<Station>>(favorites)
                }
            }
        )
    }
}
