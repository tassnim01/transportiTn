package tn.transportitn.app.ui.reservation.state_holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.transportitn.app.common.Constants
import tn.transportitn.app.domain.models.ReservationResult
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.domain.use_cases.CreateReservationUseCase
import tn.transportitn.app.domain.use_cases.ObserveCurrentUserUseCase
import javax.inject.Inject

@HiltViewModel
class ReservationFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val createReservation: CreateReservationUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        ReservationFormState(
            type = TransportType.entries.firstOrNull {
                it.name == savedStateHandle.get<String>(Constants.PARAM_TRANSPORT_TYPE)
            } ?: TransportType.TRAIN,
            fromName = savedStateHandle.get<String>(Constants.PARAM_FROM_NAME).orEmpty(),
            toName = savedStateHandle.get<String>(Constants.PARAM_TO_NAME).orEmpty()
        )
    )
    val state: StateFlow<ReservationFormState> = _state.asStateFlow()

    init {
        observeCurrentUser()
            .onEach { user -> _state.update { it.copy(isLoggedIn = user != null) } }
            .launchIn(viewModelScope)
    }

    fun onDateSelected(dateMillis: Long) =
        _state.update { it.copy(dateMillis = dateMillis, error = null) }

    fun onPassengersChange(delta: Int) = _state.update {
        it.copy(
            passengers = (it.passengers + delta).coerceIn(1, Constants.RESERVATION_MAX_PASSENGERS),
            error = null
        )
    }

    fun onSubmit() {
        val current = _state.value
        if (current.isSubmitting) return
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }
            val result = createReservation(
                type = current.type,
                fromName = current.fromName,
                toName = current.toName,
                dateMillis = current.dateMillis,
                passengers = current.passengers
            )
            when (result) {
                is ReservationResult.Success -> _state.update { it.copy(isSubmitting = false, isDone = true) }
                is ReservationResult.Failure -> _state.update { it.copy(isSubmitting = false, error = result.error) }
            }
        }
    }
}
