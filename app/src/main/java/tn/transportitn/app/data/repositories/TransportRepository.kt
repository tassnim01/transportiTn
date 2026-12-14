package tn.transportitn.app.data.repositories

import tn.transportitn.app.common.Resource
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType

/** Contrat d'accès aux stations de transport. */
interface TransportRepository {
    suspend fun getStations(): Resource<List<Station>>
    suspend fun getStationsByType(type: TransportType): Resource<List<Station>>
    suspend fun searchStations(query: String): Resource<List<Station>>
}
