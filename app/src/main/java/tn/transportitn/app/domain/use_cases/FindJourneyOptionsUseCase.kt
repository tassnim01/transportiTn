package tn.transportitn.app.domain.use_cases

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.transportitn.app.common.Resource
import tn.transportitn.app.domain.models.JourneyOption
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import javax.inject.Inject

/**
 * Pour chaque mode demandé, trouve la station la plus proche du départ et celle la plus proche
 * de l'arrivée. Aucune liaison, horaire ni tarif n'est supposé : ce sont des distances réelles
 * à vol d'oiseau entre des stations qui existent dans les données.
 */
class FindJourneyOptionsUseCase @Inject constructor(
    private val getStations: GetStationsUseCase,
    private val calculateDistance: CalculateDistanceUseCase
) {
    suspend operator fun invoke(
        origin: Station,
        destination: Station,
        types: Set<TransportType>
    ): List<JourneyOption> {
        val all = when (val result = getStations()) {
            is Resource.Success -> result.data
            is Resource.Error -> result.data.orEmpty()
            Resource.Loading -> emptyList()
        }.filter { it.hasName() }

        return withContext(Dispatchers.Default) {
            TransportType.entries
                .filter { it in types }
                .mapNotNull { type ->
                    val candidates = all.filter { it.type == type }
                    val board = candidates.minByOrNull { calculateDistance(origin, it) } ?: return@mapNotNull null
                    val alight = candidates.minByOrNull { calculateDistance(destination, it) } ?: return@mapNotNull null
                    if (board.id == alight.id) return@mapNotNull null

                    val boardMeters = calculateDistance(origin, board)
                    val alightMeters = calculateDistance(destination, alight)
                    if (boardMeters > MAX_ACCESS_METERS || alightMeters > MAX_ACCESS_METERS) {
                        return@mapNotNull null
                    }
                    JourneyOption(
                        type = type,
                        boardStation = board,
                        boardMeters = boardMeters,
                        alightStation = alight,
                        alightMeters = alightMeters,
                        betweenMeters = calculateDistance(board, alight)
                    )
                }
        }
    }

    private fun Station.hasName(): Boolean =
        name.isNotBlank() || nameFr != null || nameAr != null || nameEn != null

    private companion object {
        const val MAX_ACCESS_METERS = 10_000f
    }
}
