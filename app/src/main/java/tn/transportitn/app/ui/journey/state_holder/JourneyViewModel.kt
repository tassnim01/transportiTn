package tn.transportitn.app.ui.journey.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.transportitn.app.common.Resource
import tn.transportitn.app.domain.models.JourneyOption
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.domain.use_cases.CalculateDistanceUseCase
import tn.transportitn.app.domain.use_cases.FindJourneyOptionsUseCase
import tn.transportitn.app.domain.use_cases.ObserveFavoriteKeysUseCase
import tn.transportitn.app.domain.use_cases.SearchStationsUseCase
import tn.transportitn.app.domain.use_cases.ToggleFavoriteUseCase
import javax.inject.Inject

@HiltViewModel
class JourneyViewModel @Inject constructor(
    private val searchStations: SearchStationsUseCase,
    private val calculateDistance: CalculateDistanceUseCase,
    private val findJourneyOptions: FindJourneyOptionsUseCase,
    private val observeFavoriteKeys: ObserveFavoriteKeysUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(JourneyState())
    val state: StateFlow<JourneyState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            observeFavoriteKeys().collect { keys ->
                _state.update { it.copy(favoriteKeys = keys.toSet()) }
            }
        }
    }

    // --- Sélecteur de station ---

    fun onPick(field: JourneyField) {
        _state.update { it.copy(picking = field, query = "", suggestions = emptyList()) }
    }

    fun onPickerDismiss() {
        searchJob?.cancel()
        _state.update { it.copy(picking = null, query = "", suggestions = emptyList(), isSearching = false) }
    }

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _state.update { it.copy(suggestions = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            _state.update { it.copy(isSearching = true) }
            delay(250)
            val results = when (val res = searchStations(query)) {
                is Resource.Success -> res.data.take(50)
                is Resource.Error -> res.data.orEmpty().take(50)
                Resource.Loading -> emptyList()
            }
            _state.update { it.copy(suggestions = results, isSearching = false) }
        }
    }

    fun onStationChosen(station: Station) {
        _state.update { current ->
            when (current.picking) {
                JourneyField.ORIGIN -> current.copy(origin = station)
                JourneyField.DESTINATION -> current.copy(destination = station)
                null -> current
            }.copy(picking = null, query = "", suggestions = emptyList(), results = null, selectedOption = null, distanceMeters = null)
        }
    }

    // --- Formulaire ---

    fun onSwap() {
        _state.update {
            it.copy(origin = it.destination, destination = it.origin, results = null, selectedOption = null, distanceMeters = null)
        }
    }

    /** Active ou désactive un mode ; au moins un mode doit rester actif. */
    fun onToggleType(type: TransportType) {
        _state.update { current ->
            val types = current.selectedTypes
            val updated = when {
                type in types && types.size > 1 -> types - type
                type !in types -> types + type
                else -> types
            }
            current.copy(selectedTypes = updated, results = null, selectedOption = null)
        }
    }

    fun onClear() {
        _state.update {
            it.copy(origin = null, destination = null, results = null, selectedOption = null, distanceMeters = null)
        }
    }

    // --- Recherche ---

    fun onSubmit() {
        val current = _state.value
        val origin = current.origin ?: return
        val destination = current.destination ?: return
        if (current.selectedTypes.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(isComputing = true) }
            val options = findJourneyOptions(origin, destination, current.selectedTypes)
            _state.update {
                it.copy(
                    isComputing = false,
                    results = options,
                    selectedOption = null,
                    distanceMeters = calculateDistance(origin, destination)
                )
            }
        }
    }

    fun onBackFromResults() {
        _state.update { it.copy(results = null, selectedOption = null) }
    }

    fun onOptionSelected(option: JourneyOption) {
        _state.update { it.copy(selectedOption = option) }
    }

    fun onBackFromDetails() {
        _state.update { it.copy(selectedOption = null) }
    }

    fun onFavoriteToggle(station: Station) {
        viewModelScope.launch { toggleFavorite(station) }
    }
}
