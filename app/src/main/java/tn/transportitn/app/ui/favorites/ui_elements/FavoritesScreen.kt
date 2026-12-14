package tn.transportitn.app.ui.favorites.ui_elements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.ui.favorites.state_holder.FavoritesViewModel
import tn.transportitn.app.ui.station_list.ui_elements.TypeBadge
import tn.transportitn.app.ui.station_list.ui_elements.displayName
import tn.transportitn.app.ui.station_list.ui_elements.subtitle

@Composable
fun FavoritesScreen(
    onStationClick: (Station) -> Unit,
    onOpenMapClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.favorites_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }

            state.stations.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.favorites_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.favorites_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onOpenMapClick) {
                    Text(stringResource(R.string.favorites_open_map))
                }
            }

            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(state.stations, key = { it.uniqueKey }) { station ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onStationClick(station) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TypeBadge(station.type, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(displayName(station), style = MaterialTheme.typography.bodyLarge)
                            Text(subtitle(station), style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { viewModel.onRemove(station) }) {
                            Icon(
                                Icons.Filled.Favorite,
                                contentDescription = stringResource(R.string.favorite_remove),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
