package tn.transportitn.app.ui.ticket.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import tn.transportitn.app.data.repositories.AuthRepository
import tn.transportitn.app.data.repositories.TicketRepository
import tn.transportitn.app.domain.models.NewTicket
import tn.transportitn.app.domain.models.Ticket
import tn.transportitn.app.domain.models.TicketResult
import tn.transportitn.app.domain.use_cases.ObserveAllTicketsUseCase
import tn.transportitn.app.domain.use_cases.ObserveMyTicketsUseCase
import javax.inject.Inject

@HiltViewModel
class TicketsViewModel @Inject constructor(
    private val observeMyTickets: ObserveMyTicketsUseCase,
    private val observeAllTickets: ObserveAllTicketsUseCase,
    authRepository: AuthRepository,
    private val repository: TicketRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TicketsState())
    val state: StateFlow<TicketsState> = _state.asStateFlow()

    init {
        @OptIn(ExperimentalCoroutinesApi::class)
        authRepository.observeCurrentUser()
            .onEach { user ->
                _state.update { it.copy(isResponsible = user?.isResponsible == true) }
            }
            .flatMapLatest { user ->
                if (user?.isResponsible == true) observeAllTickets()
                else observeMyTickets()
            }
            .onEach { list ->
                _state.update { it.copy(isLoading = false, tickets = list) }
            }
            .launchIn(viewModelScope)
    }

    fun onFilterSelected(filter: TicketFilter) {
        _state.update { it.copy(selectedFilter = filter) }
    }

    suspend fun createTicket(newTicket: NewTicket): TicketResult {
        return repository.createTicket(newTicket)
    }

    suspend fun getTicketById(ticketId: String): Ticket? {
        return _state.value.tickets.firstOrNull { it.ticketId == ticketId }
    }
}
