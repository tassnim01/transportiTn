package tn.transportitn.app.ui.journey.state_holder

import tn.transportitn.app.domain.models.JourneyOption
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType

enum class JourneyField { ORIGIN, DESTINATION }

data class JourneyState(
    val origin: Station? = null,
    val destination: Station? = null,
    val selectedTypes: Set<TransportType> = TransportType.entries.toSet(),
    val picking: JourneyField? = null,
    val query: String = "",
    val suggestions: List<Station> = emptyList(),
    val isSearching: Boolean = false,
    val isComputing: Boolean = false,
    /** null = pas encore de recherche ; liste vide = recherche faite sans résultat. */
    val results: List<JourneyOption>? = null,
    val selectedOption: JourneyOption? = null,
    val favoriteKeys: Set<String> = emptySet(),
    val distanceMeters: Float? = null
) {
    val canSearchStations: Boolean get() = query.trim().length >= 2
    val canSubmit: Boolean get() = origin != null && destination != null && selectedTypes.isNotEmpty()
}
