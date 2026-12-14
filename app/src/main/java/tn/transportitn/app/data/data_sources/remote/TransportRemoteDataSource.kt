package tn.transportitn.app.data.data_sources.remote

import tn.transportitn.app.common.Constants
import tn.transportitn.app.data.data_sources.remote.dto.toStationOrNull
import tn.transportitn.app.domain.models.Station

class TransportRemoteDataSource(private val api: OverpassApi) {

    /** Télécharge les stations depuis OpenStreetMap. Lève une exception en cas d'échec réseau. */
    suspend fun fetchStations(): List<Station> =
        api.query(Constants.OVERPASS_QUERY)
            .elements
            .mapNotNull { it.toStationOrNull() }
            .distinctBy { it.uniqueKey }
}