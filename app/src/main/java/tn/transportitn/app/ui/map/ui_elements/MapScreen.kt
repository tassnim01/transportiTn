package tn.transportitn.app.ui.map.ui_elements

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tn.transportitn.app.R
import tn.transportitn.app.common.Constants
import tn.transportitn.app.ui.map.state_holder.MapViewModel

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    selectedStationId: String? = null,
    onSelectedStationHandled: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    focusLatitude: Double? = null,
    focusLongitude: Double? = null
) {
    val context = LocalContext.current
    val mapState = rememberMapViewState()

    val viewModel: MapViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val permissionDeniedMsg = stringResource(R.string.map_location_permission_denied)

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            viewModel.onErrorShown()
        }
    }
    val selectedStation = uiState.selectedStation

    LaunchedEffect(selectedStation?.id) {
        selectedStation?.let { mapState.focusOn(it.latitude, it.longitude) }
    }

    LaunchedEffect(selectedStationId) {
        selectedStationId?.let { id ->
            viewModel.onStationSelected(id)
            onSelectedStationHandled()
        }
    }

    LaunchedEffect(focusLatitude, focusLongitude) {
        if (focusLatitude != null && focusLongitude != null) {
            mapState.focusOn(focusLatitude, focusLongitude, Constants.CITY_FOCUS_ZOOM)
        }
    }

    var sheetHeightPx by remember { mutableIntStateOf(0) }
    LaunchedEffect(selectedStation == null, sheetHeightPx) {
        mapState.setBottomOverlay(if (selectedStation == null) 0 else sheetHeightPx)
    }
    val sheetHeightDp = with(LocalDensity.current) { sheetHeightPx.toDp() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) {
            mapState.showUserLocation(context)
        } else {
            Toast.makeText(context, permissionDeniedMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val onLocateClick: () -> Unit = {
        if (hasLocationPermission(context)) {
            mapState.showUserLocation(context)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        MapLibreMapView(
            state = mapState,
            stations = uiState.stations,
            onStationClick = viewModel::onStationSelected,
            modifier = Modifier.fillMaxSize()
        )

        selectedStation?.let { station ->
            StationInfoSheet(
                station = station,
                nearbyStations = uiState.nearbyStations,
                onNearbyClick = viewModel::onNearbyStationSelected,
                onClose = viewModel::onStationDismissed,
                isFavorite = station.uniqueKey in uiState.favoriteKeys,
                onFavoriteToggle = { viewModel.onFavoriteToggle(station) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { sheetHeightPx = it.height }
            )
        }

        MapTopBar(
            onBackClick = onBackClick,
            onLocateClick = onLocateClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        MapTypeFilterChips(
            selectedType = uiState.selectedType,
            onTypeSelected = viewModel::onTypeSelected,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 72.dp, start = 16.dp, end = 72.dp)
        )

        MapCircleButton(
            icon = Icons.Default.Search,
            contentDescription = stringResource(R.string.action_search),
            onClick = onSearchClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 72.dp, end = 16.dp)
        )

        MapZoomControls(
            onZoomIn = mapState::zoomIn,
            onZoomOut = mapState::zoomOut,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, bottom = if (selectedStation == null) 0.dp else sheetHeightDp)
        )
    }
}

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
