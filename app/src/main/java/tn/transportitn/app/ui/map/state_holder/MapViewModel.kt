package tn.transportitn.app.ui.map.state_holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.transportitn.app.common.Constants
import tn.transportitn.app.common.Resource
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.domain.use_cases.GetNearbyStationsUseCase
import tn.transportitn.app.domain.use_cases.GetStationsByTypeUseCase
import tn.transportitn.app.domain.use_cases.GetStationsUseCase
import tn.transportitn.app.domain.use_cases.ObserveFavoriteKeysUseCase
import tn.transportitn.app.domain.use_cases.ToggleFavoriteUseCase
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getStations: GetStationsUseCase,
    private val getStationsByType: GetStationsByTypeUseCase,
    private val getNearbyStations: GetNearbyStationsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val observeFavoriteKeys: ObserveFavoriteKeysUseCase
) : ViewModel() {

    // Le filtre de départ vient de la route de navigation (map?type=BUS)
    private val _uiState = MutableStateFlow(
        MapState(
            selectedType = savedStateHandle
                .get<String>(Constants.PARAM_TRANSPORT_TYPE)
                .toTransportType()
        )
    )
    val uiState: StateFlow<MapState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var nearbyJob: Job? = null

    init {
        loadStations()
        viewModelScope.launch {
            observeFavoriteKeys().collect { keys ->
                _uiState.update { it.copy(favoriteKeys = keys.toSet()) }
            }
        }
    }

    private fun loadStations() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val type = _uiState.value.selectedType
            val result = if (type == null) getStations() else getStationsByType(type)
            when (result) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, stations = result.data)
                }
                // Erreur partielle : on affiche quand même les stations qui ont pu être chargées
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        stations = result.data.orEmpty(),
                        errorMessage = result.message
                    )
                }
                Resource.Loading -> Unit
            }
        }
    }

    /** Change le filtre (null = tous les modes) et recharge les stations. */
    fun onTypeSelected(type: TransportType?) {
        if (type == _uiState.value.selectedType) return
        _uiState.update { it.copy(selectedType = type) }
        loadStations()
    }

    /** Appelé par l'écran une fois le message d'erreur affiché, pour ne pas le répéter. */
    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Un point de la carte, ou un résultat de recherche, a été choisi.
     * Si la station est hors du filtre actif (cas de la recherche), le filtre est levé.
     */
    fun onStationSelected(stationId: String) {
        viewModelScope.launch {
            val station = _uiState.value.stations.firstOrNull { it.id == stationId }
                ?: allStations().firstOrNull { it.id == stationId }
                ?: return@launch
            val filter = _uiState.value.selectedType
            if (filter != null && station.type != filter) onTypeSelected(null)
            selectStation(station)
        }
    }

    /** Une carte « Stations proches » a été touchée. */
    fun onNearbyStationSelected(station: Station) {
        selectStation(station)
    }

    fun onStationDismissed() {
        nearbyJob?.cancel()
        _uiState.update { it.copy(selectedStation = null, nearbyStations = emptyList()) }
    }
    fun onFavoriteToggle(station: Station) {
        viewModelScope.launch { toggleFavorite(station) }
    }

    private fun selectStation(station: Station) {
        nearbyJob?.cancel()
        _uiState.update { it.copy(selectedStation = station, nearbyStations = emptyList()) }
        nearbyJob = viewModelScope.launch {
            val nearby = when (val result = getNearbyStations(station)) {
                is Resource.Success -> result.data
                is Resource.Error -> result.data.orEmpty()
                Resource.Loading -> return@launch
            }
            _uiState.update { it.copy(nearbyStations = nearby) }
        }
    }

    private suspend fun allStations(): List<Station> = when (val result = getStations()) {
        is Resource.Success -> result.data
        is Resource.Error -> result.data.orEmpty()
        Resource.Loading -> emptyList()
    }

    private fun String?.toTransportType(): TransportType? =
        this?.let { name -> TransportType.entries.firstOrNull { it.name == name } }

}
