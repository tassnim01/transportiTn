package tn.transportitn.app.ui.station_list.state_holder

import tn.transportitn.app.domain.models.Station

data class StationListState(
    val query: String = "",
    val results: List<Station> = emptyList(),
    val isSearching: Boolean = false,
    val errorMessage: String? = null
) {
    /** Vrai si la saisie est assez longue pour lancer une recherche. */
    val canSearch: Boolean get() = query.trim().length >= MIN_QUERY_LENGTH

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}