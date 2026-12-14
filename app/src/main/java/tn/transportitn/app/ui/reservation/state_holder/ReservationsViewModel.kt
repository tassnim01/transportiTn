package tn.transportitn.app.ui.reservation.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import tn.transportitn.app.domain.use_cases.DeleteReservationUseCase
import tn.transportitn.app.domain.use_cases.ObserveReservationsUseCase
import javax.inject.Inject

@HiltViewModel
class ReservationsViewModel @Inject constructor(
    observeReservations: ObserveReservationsUseCase,
    private val deleteReservation: DeleteReservationUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ReservationsState())
    val state: StateFlow<ReservationsState> = _state.asStateFlow()

    init {
        observeReservations()
            .onEach { list -> _state.value = ReservationsState(isLoading = false, reservations = list) }
            .launchIn(viewModelScope)
    }

    fun onDelete(id: String) {
        viewModelScope.launch { deleteReservation(id) }
    }
}
