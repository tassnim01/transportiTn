package tn.transportitn.app.ui.ticket.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.Ticket
import tn.transportitn.app.domain.models.TicketStatus
import tn.transportitn.app.ui.ticket.state_holder.TicketFilter
import tn.transportitn.app.ui.ticket.state_holder.TicketsViewModel
import tn.transportitn.app.ui.theme.BrandBlue
import tn.transportitn.app.ui.theme.color
import tn.transportitn.app.ui.theme.icon
import tn.transportitn.app.ui.theme.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(
    onBack: () -> Unit,
    onTicketClick: (String) -> Unit,
    onBuyTicketClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TicketsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val filteredTickets = remember(state.tickets, state.selectedFilter) {
        when (state.selectedFilter) {
            TicketFilter.ALL -> state.tickets
            TicketFilter.VALID -> state.tickets.filter { it.ticketStatus == TicketStatus.VALID }
            TicketFilter.USED -> state.tickets.filter { it.ticketStatus == TicketStatus.USED }
        }
    }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = if (state.isResponsible) "Tickets des clients" else stringResource(R.string.tickets_title),
                    fontWeight = FontWeight.SemiBold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back))
                }
            },
            actions = {
                if (!state.isResponsible) {
                    IconButton(onClick = onBuyTicketClick) {
                        Icon(Icons.Default.Add, contentDescription = "Acheter un ticket")
                    }
                }
            }
        )

        ScrollableTabRow(
            selectedTabIndex = state.selectedFilter.ordinal,
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = state.selectedFilter == TicketFilter.ALL,
                onClick = { viewModel.onFilterSelected(TicketFilter.ALL) },
                text = { Text(stringResource(R.string.ticket_filter_all)) }
            )
            Tab(
                selected = state.selectedFilter == TicketFilter.VALID,
                onClick = { viewModel.onFilterSelected(TicketFilter.VALID) },
                text = { Text(stringResource(R.string.ticket_filter_valid)) }
            )
            Tab(
                selected = state.selectedFilter == TicketFilter.USED,
                onClick = { viewModel.onFilterSelected(TicketFilter.USED) },
                text = { Text(stringResource(R.string.ticket_filter_used)) }
            )
        }

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            filteredTickets.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text(
                    stringResource(R.string.reservations_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredTickets, key = { it.ticketId }) { ticket ->
                    TicketCard(ticket = ticket, onClick = { onTicketClick(ticket.ticketId) })
                }
            }
        }
    }
}

@Composable
private fun TicketCard(ticket: Ticket, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(40.dp)
                        .background(ticket.transportType.color, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(ticket.transportType.icon, contentDescription = null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Ticket #${ticket.verificationToken}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${ticket.departureStationName} → ${ticket.arrivalStationName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TicketStatusChip(ticket.ticketStatus)
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(ticket.transportType.labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                PaymentStatusChip(ticket.paymentStatus)
            }
        }
    }
}
