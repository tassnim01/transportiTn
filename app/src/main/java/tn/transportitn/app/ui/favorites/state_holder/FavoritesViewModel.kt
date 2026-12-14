package tn.transportitn.app.ui.favorites.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import tn.transportitn.app.common.Resource
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.use_cases.GetFavoriteStationsUseCase
import tn.transportitn.app.domain.use_cases.ToggleFavoriteUseCase
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    getFavoriteStations: GetFavoriteStationsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritesState())
    val state: StateFlow<FavoritesState> = _state.asStateFlow()

    init {
        getFavoriteStations().onEach { result ->
            _state.value = when (result) {
                is Resource.Loading -> _state.value.copy(isLoading = true)
                is Resource.Success -> FavoritesState(isLoading = false, stations = result.data.orEmpty())
                is Resource.Error -> FavoritesState(
                    isLoading = false,
                    stations = result.data.orEmpty(),
                    errorMessage = result.message
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onRemove(station: Station) {
        viewModelScope.launch { toggleFavorite(station) }
    }
}