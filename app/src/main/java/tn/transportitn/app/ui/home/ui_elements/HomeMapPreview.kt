package tn.transportitn.app.ui.home.ui_elements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.City
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.ui.map.ui_elements.MapLibreMapView
import tn.transportitn.app.ui.map.ui_elements.rememberMapViewState

/** Mini-carte non interactive : un toucher ouvre la carte complète. */
@Composable
fun HomeMapPreview(
    stations: List<Station>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mapState = rememberMapViewState()
    val description = stringResource(R.string.home_map_preview_cd)

    LaunchedEffect(Unit) {
        mapState.focusOn(City.TUNIS.latitude, City.TUNIS.longitude, 10.5)
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .semantics { contentDescription = description }
    ) {
        MapLibreMapView(
            state = mapState,
            stations = stations,
            interactive = false,
            modifier = Modifier.matchParentSize()
        )
        Box(Modifier.matchParentSize().clickable(onClick = onClick))
    }
}
