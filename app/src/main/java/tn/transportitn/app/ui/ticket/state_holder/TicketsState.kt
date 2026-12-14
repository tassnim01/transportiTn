package tn.transportitn.app.ui.ticket.state_holder

import tn.transportitn.app.domain.models.Ticket

data class TicketsState(
    val isLoading: Boolean = false,
    val tickets: List<Ticket> = emptyList(),
    val selectedFilter: TicketFilter = TicketFilter.ALL,
    val error: String? = null,
    val isResponsible: Boolean = false
)

enum class TicketFilter {
    ALL,
    VALID,
    USED
}
