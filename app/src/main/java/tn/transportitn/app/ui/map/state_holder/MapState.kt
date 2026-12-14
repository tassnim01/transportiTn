package tn.transportitn.app.ui.map.state_holder

import tn.transportitn.app.domain.models.NearbyStation
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType

data class MapState(
    val isLoading: Boolean = true,
    val stations: List<Station> = emptyList(),
    val errorMessage: String? = null,
    /** Filtre actif ; null = tous les modes. */
    val selectedType: TransportType? = null,
    val selectedStation: Station? = null,
    val nearbyStations: List<NearbyStation> = emptyList(),
    val favoriteKeys: Set<String> = emptySet(),
)