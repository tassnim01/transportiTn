package tn.transportitn.app.ui.ticket_scanner.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tn.transportitn.app.domain.models.Ticket
import tn.transportitn.app.domain.models.TicketResult
import tn.transportitn.app.domain.use_cases.ConfirmCashPaymentUseCase
import tn.transportitn.app.domain.use_cases.GetTicketByTokenUseCase
import tn.transportitn.app.domain.use_cases.MarkTicketAsUsedUseCase
import javax.inject.Inject

data class ResponsibleState(
    val isLoading: Boolean = false,
    val scannedTicket: Ticket? = null,
    val error: String? = null,
    val paymentConfirmed: Boolean = false,
    val boardingValidated: Boolean = false
)

@HiltViewModel
class ResponsibleViewModel @Inject constructor(
    private val getTicketByToken: GetTicketByTokenUseCase,
    private val confirmCashPayment: ConfirmCashPaymentUseCase,
    private val markAsUsed: MarkTicketAsUsedUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ResponsibleState())
    val state: StateFlow<ResponsibleState> = _state.asStateFlow()

    fun verifyToken(token: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, paymentConfirmed = false, boardingValidated = false) }
            when (val result = getTicketByToken(token.trim())) {
                is TicketResult.Success -> _state.update { it.copy(isLoading = false, scannedTicket = result.ticket) }
                is TicketResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error.name, scannedTicket = null) }
            }
        }
    }

    fun confirmPayment() {
        val ticket = _state.value.scannedTicket ?: return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            when (val result = confirmCashPayment(ticket.ticketId, ticket.ownerUid)) {
                is TicketResult.Success -> _state.update { it.copy(isLoading = false, paymentConfirmed = true, scannedTicket = result.ticket) }
                is TicketResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error.name) }
            }
        }
    }

    fun validateBoarding() {
        val ticket = _state.value.scannedTicket ?: return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            when (val result = markAsUsed(ticket.ticketId, ticket.ownerUid)) {
                is TicketResult.Success -> _state.update { it.copy(isLoading = false, boardingValidated = true, scannedTicket = result.ticket) }
                is TicketResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error.name) }
            }
        }
    }

    fun resetScan() {
        _state.value = ResponsibleState()
    }
}
