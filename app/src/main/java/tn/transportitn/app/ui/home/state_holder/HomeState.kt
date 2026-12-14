package tn.transportitn.app.ui.home.state_holder

import tn.transportitn.app.domain.models.CityOverview
import tn.transportitn.app.domain.models.Station

data class HomeState(
    val isLoading: Boolean = true,
    val cityOverviews: List<CityOverview> = emptyList(),
    val previewStations: List<Station> = emptyList()
)