package tn.transportitn.app.ui.reservation.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tn.transportitn.app.R
import tn.transportitn.app.common.Constants
import tn.transportitn.app.domain.models.ReservationError
import tn.transportitn.app.ui.reservation.state_holder.ReservationFormViewModel
import tn.transportitn.app.ui.theme.BrandBlue
import tn.transportitn.app.ui.theme.color
import tn.transportitn.app.ui.theme.icon
import tn.transportitn.app.ui.theme.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationFormScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReservationFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.isDone) {
        if (state.isDone) onDone()
    }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.reservation_title), fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back))
                }
            }
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DemoBanner()

            // Trajet (lecture seule)
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .background(state.type.color, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(state.type.icon, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "${state.fromName} → ${state.toName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            stringResource(state.type.labelRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Date
            OutlinedCard(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DateRange, contentDescription = null, tint = BrandBlue)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            stringResource(R.string.reservation_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = state.dateMillis?.let { formatReservationDate(it) }
                                ?: stringResource(R.string.reservation_choose_date),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Passagers
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.reservation_passengers),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(
                    onClick = { viewModel.onPassengersChange(-1) },
                    enabled = state.passengers > 1
                ) {
                    Icon(Icons.Filled.Remove, stringResource(R.string.reservation_passengers_decrease))
                }
                Text(
                    "${state.passengers}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                FilledTonalIconButton(
                    onClick = { viewModel.onPassengersChange(1) },
                    enabled = state.passengers < Constants.RESERVATION_MAX_PASSENGERS
                ) {
                    Icon(Icons.Filled.Add, stringResource(R.string.reservation_passengers_increase))
                }
            }

            state.error?.let { error ->
                Text(
                    stringResource(error.messageRes(), Constants.RESERVATION_MAX_PASSENGERS),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (!state.isLoggedIn) {
                ElevatedCard(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            stringResource(R.string.reservation_login_required),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedButton(onClick = onLoginClick) {
                            Text(stringResource(R.string.profile_login))
                        }
                    }
                }
            }

            Button(
                onClick = viewModel::onSubmit,
                enabled = state.isLoggedIn && !state.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text(stringResource(R.string.reservation_confirm), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showDatePicker) {
        val todayStartUtc = remember {
            System.currentTimeMillis().let { it - it % Constants.MILLIS_PER_DAY }
        }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.dateMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayStartUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let(viewModel::onDateSelected)
                    showDatePicker = false
                }) { Text(stringResource(R.string.reservation_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.reservation_cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun ReservationError.messageRes(): Int = when (this) {
    ReservationError.NOT_LOGGED_IN -> R.string.reservation_error_not_logged_in
    ReservationError.DATE_MISSING -> R.string.reservation_error_date_missing
    ReservationError.DATE_IN_PAST -> R.string.reservation_error_date_past
    ReservationError.INVALID_PASSENGERS -> R.string.reservation_error_passengers
    ReservationError.UNSUPPORTED_MODE -> R.string.reservation_error_mode
}
