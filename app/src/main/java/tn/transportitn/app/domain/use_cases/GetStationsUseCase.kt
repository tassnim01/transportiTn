package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.common.Resource
import tn.transportitn.app.data.repositories.TransportRepository
import tn.transportitn.app.domain.models.Station
import javax.inject.Inject

/** Retourne toutes les stations (bus, train et métro). */
class GetStationsUseCase @Inject constructor(
    private val repository: TransportRepository
) {
    suspend operator fun invoke(): Resource<List<Station>> = repository.getStations()
}
