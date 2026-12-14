package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.common.Resource
import tn.transportitn.app.data.repositories.TransportRepository
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import javax.inject.Inject

/** Retourne les stations d'un seul moyen de transport. */
class GetStationsByTypeUseCase @Inject constructor(
    private val repository: TransportRepository
) {
    suspend operator fun invoke(type: TransportType): Resource<List<Station>> =
        repository.getStationsByType(type)
}
