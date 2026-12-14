package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.common.Resource
import tn.transportitn.app.data.repositories.TransportRepository
import tn.transportitn.app.domain.models.Station
import javax.inject.Inject

/** Recherche des stations par nom. Une recherche vide retourne une liste vide. */
class SearchStationsUseCase @Inject constructor(
    private val repository: TransportRepository
) {
    suspend operator fun invoke(query: String): Resource<List<Station>> =
        repository.searchStations(query)
}
