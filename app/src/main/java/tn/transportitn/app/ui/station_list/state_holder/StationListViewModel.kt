package tn.transportitn.app.ui.station_list.state_holder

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
import tn.transportitn.app.domain.use_cases.SearchStationsUseCase
import javax.inject.Inject

@HiltViewModel
class StationListViewModel @Inject constructor(
    private val searchStations: SearchStationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StationListState())
    val uiState: StateFlow<StationListState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        searchJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.length < StationListState.MIN_QUERY_LENGTH) {
            _uiState.update {
                it.copy(results = emptyList(), isSearching = false, errorMessage = null)
            }
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            delay(DEBOUNCE_MILLIS) // attend la fin de la frappe ; annulé si l'utilisateur retape
            val (found, error) = when (val result = searchStations(trimmed)) {
                is Resource.Success -> result.data to null
                is Resource.Error -> result.data.orEmpty() to result.message
                Resource.Loading -> return@launch
            }
            _uiState.update {
                it.copy(
                    results = found.take(MAX_RESULTS),
                    isSearching = false,
                    errorMessage = error
                )
            }
        }
    }

    private companion object {
        private const val DEBOUNCE_MILLIS = 250L
        private const val MAX_RESULTS = 100
    }
}
