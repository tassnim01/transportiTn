package tn.transportitn.app.ui.map.ui_elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R

/**
 * Boutons de zoom dans une pastille blanche. La largeur est fixée à 48 dp :
 * sans cela, le séparateur étirerait la pastille sur toute la largeur de l'écran.
 */
@Composable
fun MapZoomControls(
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        modifier = modifier.width(48.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onZoomIn) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.map_zoom_in))
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
            IconButton(onClick = onZoomOut) {
                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.map_zoom_out))
            }
        }
    }
}
