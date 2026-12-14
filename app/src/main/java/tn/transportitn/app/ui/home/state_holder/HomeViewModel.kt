
package tn.transportitn.app.ui.home.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.transportitn.app.common.Resource
import tn.transportitn.app.domain.use_cases.GetCityOverviewsUseCase
import tn.transportitn.app.domain.use_cases.GetStationsUseCase
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCityOverviews: GetCityOverviewsUseCase,
    private val getStations: GetStationsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val overviews = getCityOverviews()

            when (val result = getStations()) {
                is Resource.Success -> {
                    _state.value = HomeState(
                        isLoading = false,
                        cityOverviews = overviews,
                        previewStations = result.data
                    )
                }

                is Resource.Error -> {
                    _state.value = HomeState(
                        isLoading = false,
                        cityOverviews = overviews,
                        previewStations = result.data.orEmpty()
                    )
                }

                Resource.Loading -> {
                    _state.value = HomeState(
                        isLoading = false,
                        cityOverviews = overviews
                    )
                }
            }
        }
    }
}
