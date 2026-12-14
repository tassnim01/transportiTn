package tn.transportitn.app.ui.favorites.state_holder

import tn.transportitn.app.domain.models.Station

data class FavoritesState(
    val isLoading: Boolean = true,
    val stations: List<Station> = emptyList(),
    val errorMessage: String? = null
)