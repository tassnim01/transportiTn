package tn.transportitn.app.ui.journey.ui_elements

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.JourneyOption
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.domain.models.isReservable
import tn.transportitn.app.domain.models.isTicketable
import tn.transportitn.app.ui.journey.state_holder.JourneyField
import tn.transportitn.app.ui.journey.state_holder.JourneyViewModel
import tn.transportitn.app.ui.station_list.ui_elements.displayName
import tn.transportitn.app.ui.station_list.ui_elements.subtitle
import tn.transportitn.app.ui.station_list.ui_elements.TypeBadge
import tn.transportitn.app.ui.theme.BrandBlue
import tn.transportitn.app.ui.theme.BrandIce
import tn.transportitn.app.ui.theme.BrandMist
import tn.transportitn.app.ui.theme.BrandNavy
import tn.transportitn.app.ui.theme.BrandOrange
import tn.transportitn.app.ui.theme.color
import tn.transportitn.app.ui.theme.icon
import tn.transportitn.app.ui.theme.labelRes
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JourneyScreen(
    onBack: () -> Unit,
    onShowOnMap: (Station) -> Unit,
    onReserve: (TransportType, String, String) -> Unit,
    onGetTicket: (TransportType, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JourneyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picking = state.picking
    val results = state.results
    val details = if (results != null) state.selectedOption else null

    BackHandler(enabled = picking != null || details != null || results != null) {
        when {
            picking != null -> viewModel.onPickerDismiss()
            details != null -> viewModel.onBackFromDetails()
            else -> viewModel.onBackFromResults()
        }
    }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    stringResource(
                        when {
                            picking == JourneyField.ORIGIN -> R.string.journey_pick_origin
                            picking == JourneyField.DESTINATION -> R.string.journey_pick_destination
                            details != null -> R.string.journey_details_title
                            results != null -> R.string.journey_results_title
                            else -> R.string.journey_search_title
                        }
                    ),
                    fontWeight = FontWeight.SemiBold
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        when {
                            picking != null -> viewModel.onPickerDismiss()
                            details != null -> viewModel.onBackFromDetails()
                            results != null -> viewModel.onBackFromResults()
                            else -> onBack()
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.journey_back))
                }
            }
        )

        when {
            picking != null -> StationPicker(
                query = state.query,
                isSearching = state.isSearching,
                showEmpty = state.canSearchStations && !state.isSearching && state.suggestions.isEmpty(),
                suggestions = state.suggestions,
                onQueryChange = viewModel::onQueryChange,
                onStationClick = viewModel::onStationChosen
            )

            details != null -> DetailsContent(
                option = details,
                origin = state.origin,
                destination = state.destination,
                isFavorite = details.boardStation.uniqueKey in state.favoriteKeys,
                onFavoriteToggle = { viewModel.onFavoriteToggle(details.boardStation) },
                onShowOnMap = { onShowOnMap(details.boardStation) },
                onReserve = onReserve,
                onGetTicket = onGetTicket
            )

            results != null -> ResultsContent(
                origin = state.origin,
                destination = state.destination,
                distanceMeters = state.distanceMeters,
                options = results,
                onOptionClick = viewModel::onOptionSelected
            )

            else -> SearchForm(
                origin = state.origin,
                destination = state.destination,
                selectedTypes = state.selectedTypes,
                canSubmit = state.canSubmit && !state.isComputing,
                isComputing = state.isComputing,
                onPickOrigin = { viewModel.onPick(JourneyField.ORIGIN) },
                onPickDestination = { viewModel.onPick(JourneyField.DESTINATION) },
                onSwap = viewModel::onSwap,
                onToggleType = viewModel::onToggleType,
                onSubmit = viewModel::onSubmit,
                onClear = viewModel::onClear
            )
        }
    }
}

// ---------------------------------------------------------------- Formulaire (écran 5)

@Composable
private fun SearchForm(
    origin: Station?,
    destination: Station?,
    selectedTypes: Set<TransportType>,
    canSubmit: Boolean,
    isComputing: Boolean,
    onPickOrigin: () -> Unit,
    onPickDestination: () -> Unit,
    onSwap: () -> Unit,
    onToggleType: (TransportType) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StationField(
                    label = stringResource(R.string.journey_origin),
                    station = origin,
                    pinColor = BrandBlue,
                    onClick = onPickOrigin
                )
                StationField(
                    label = stringResource(R.string.journey_destination),
                    station = destination,
                    pinColor = BrandOrange,
                    onClick = onPickDestination
                )
            }
            FilledIconButton(
                onClick = onSwap,
                enabled = origin != null || destination != null,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = BrandBlue),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .size(40.dp)
            ) {
                Icon(Icons.Filled.SwapVert, stringResource(R.string.journey_swap))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TransportType.entries.forEach { type ->
                ModeTile(
                    type = type,
                    selected = type in selectedTypes,
                    onToggle = { onToggleType(type) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Button(
            onClick = onSubmit,
            enabled = canSubmit,
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (isComputing) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
                Text(stringResource(R.string.journey_search_button), fontWeight = FontWeight.SemiBold)
            }
        }

        OutlinedButton(
            onClick = onClear,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(stringResource(R.string.journey_clear))
        }

        if (origin == null && destination == null) {
            Image(
                painter = painterResource(R.drawable.route_map_illustration),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
            )
        }
    }
}

@Composable
private fun StationField(
    label: String,
    station: Station?,
    pinColor: Color,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 64.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = pinColor)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (station == null) stringResource(R.string.journey_choose_station)
                    else displayName(station),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (station == null) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ModeTile(
    type: TransportType,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = if (selected) BrandBlue else BrandIce
    val content = if (selected) Color.White else BrandNavy
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(type.icon, contentDescription = null, tint = content, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(type.labelRes),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = content
        )
    }
}

// ---------------------------------------------------------------- Sélecteur de station

@Composable
private fun StationPicker(
    query: String,
    isSearching: Boolean,
    showEmpty: Boolean,
    suggestions: List<Station>,
    onQueryChange: (String) -> Unit,
    onStationClick: (Station) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.journey_search_hint)) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    )
    if (isSearching) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (showEmpty) {
        Text(
            stringResource(R.string.journey_no_results),
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(suggestions, key = { "${it.type}-${it.id}" }) { station ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onStationClick(station) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TypeBadge(type = station.type, size = 36.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(displayName(station), style = MaterialTheme.typography.bodyLarge)
                    Text(subtitle(station), style = MaterialTheme.typography.bodySmall)
                }
            }
            HorizontalDivider()
        }
    }
}

// ---------------------------------------------------------------- Résultats (écran 6)

@Composable
private fun ResultsContent(
    origin: Station?,
    destination: Station?,
    distanceMeters: Float?,
    options: List<JourneyOption>,
    onOptionClick: (JourneyOption) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if (origin != null && destination != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${displayName(origin)} → ${displayName(destination)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (distanceMeters != null) {
                        Text(
                            stringResource(R.string.journey_straight_line) + " : " + formatMeters(distanceMeters),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrandIce
            ) {
                Text(
                    stringResource(R.string.journey_results_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandNavy,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        if (options.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.journey_results_empty),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        items(options, key = { it.type.name }) { option ->
            OptionCard(option = option, onDetails = { onOptionClick(option) })
        }
    }
}

@Composable
private fun OptionCard(option: JourneyOption, onDetails: () -> Unit) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(44.dp)
                        .background(option.type.color, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(option.type.icon, contentDescription = null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "${displayName(option.boardStation)} → ${displayName(option.alightStation)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(option.type.labelRes) + " · " +
                            stringResource(R.string.journey_option_between, formatMeters(option.betweenMeters)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                stringResource(R.string.journey_option_board_dist, formatMeters(option.boardMeters)),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                stringResource(R.string.journey_option_alight_dist, formatMeters(option.alightMeters)),
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onDetails, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.journey_see_details))
            }
        }
    }
}

// ---------------------------------------------------------------- Détails (écran 7)

private data class TimelineStop(val key: String, val name: String, val caption: String)

@Composable
private fun DetailsContent(
    option: JourneyOption,
    origin: Station?,
    destination: Station?,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onShowOnMap: () -> Unit,
    onReserve: (TransportType, String, String) -> Unit,
    onGetTicket: (TransportType, String, String, String, String) -> Unit
) {
    val boardName = displayName(option.boardStation)
    val alightName = displayName(option.alightStation)
    val originName = origin?.let { displayName(it) }
    val destinationName = destination?.let { displayName(it) }

    val originCaption = stringResource(R.string.journey_origin)
    val destinationCaption = stringResource(R.string.journey_destination)
    val boardCaption = stringResource(R.string.journey_option_board_dist, formatMeters(option.boardMeters))
    val alightCaption = stringResource(R.string.journey_option_alight_dist, formatMeters(option.alightMeters))

    val rawStops = buildList {
        if (origin != null && originName != null) add(TimelineStop(origin.uniqueKey, originName, originCaption))
        add(TimelineStop(option.boardStation.uniqueKey, boardName, boardCaption))
        add(TimelineStop(option.alightStation.uniqueKey, alightName, alightCaption))
        if (destination != null && destinationName != null) {
            add(TimelineStop(destination.uniqueKey, destinationName, destinationCaption))
        }
    }
    // Une station qui serait répétée deux fois de suite n'est affichée qu'une fois
    val stops = rawStops.filterIndexed { index, stop -> index == 0 || stop.key != rawStops[index - 1].key }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Image(
            painter = painterResource(heroIllustration(option.type)),
            contentDescription = null, // décoratif
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )

        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Titre et mode
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (originName != null && destinationName != null) "$originName → $destinationName"
                    else "$boardName → $alightName",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = option.type.color) {
                    Text(
                        stringResource(option.type.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Station d'embarquement, distance entre les deux stations, station la plus proche de l'arrivée
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        boardName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                    Text(
                        originCaption,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        formatMeters(option.betweenMeters),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue
                    )
                    Text(
                        stringResource(R.string.journey_details_air_distance),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        alightName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        textAlign = TextAlign.End
                    )
                    Text(
                        destinationCaption,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Chronologie verticale des arrêts
            Column {
                stops.forEachIndexed { index, stop ->
                    val isLast = index == stops.lastIndex
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        Column(
                            Modifier
                                .fillMaxHeight()
                                .width(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier
                                    .padding(top = 4.dp)
                                    .size(12.dp)
                                    .background(BrandBlue, CircleShape)
                            )
                            if (!isLast) {
                                Box(
                                    Modifier
                                        .width(2.dp)
                                        .weight(1f)
                                        .background(BrandMist)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.padding(bottom = if (isLast) 0.dp else 16.dp)) {
                            Text(
                                stop.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                stop.caption,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Surface(shape = RoundedCornerShape(12.dp), color = BrandIce) {
                Text(
                    stringResource(R.string.journey_results_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandNavy,
                    modifier = Modifier.padding(12.dp)
                )
            }

            OutlinedButton(
                onClick = onFavoriteToggle,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) MaterialTheme.colorScheme.error else LocalContentColor.current
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(
                        if (isFavorite) R.string.journey_details_favorite_remove
                        else R.string.journey_details_favorite_add
                    )
                )
            }

            if (option.type.isTicketable()) {
                Button(
                    onClick = { onGetTicket(option.type, option.boardStation.id, boardName, option.alightStation.id, alightName) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(stringResource(R.string.journey_ticket_button), fontWeight = FontWeight.SemiBold)
                }
            }

            if (option.type.isReservable()) {
                OutlinedButton(
                    onClick = { onReserve(option.type, boardName, alightName) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(stringResource(R.string.journey_reserve_button))
                }
            }

            Button(
                onClick = onShowOnMap,
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(stringResource(R.string.journey_see_on_map), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Illustration décorative du mode (pas une photo du trajet). */
@DrawableRes
private fun heroIllustration(type: TransportType): Int = when (type) {
    TransportType.BUS -> R.drawable.transport_bus
    TransportType.TRAIN -> R.drawable.transport_train
    TransportType.METRO -> R.drawable.transport_metro
}

private fun formatMeters(meters: Float): String =
    if (meters < 1000f) "${meters.toInt()} m"
    else String.format(Locale.getDefault(), "%.1f km", meters / 1000f)
