package tn.transportitn.app.ui.map.ui_elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R

/** Bouton rond blanc posé sur la carte (retour, localisation, recherche). */
@Composable
fun MapCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        modifier = modifier.size(48.dp)
    ) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = contentDescription)
        }
    }
}

/** Barre du haut : bouton retour (optionnel) à gauche, bouton de localisation (optionnel) à droite. */
@Composable
fun MapTopBar(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onLocateClick: (() -> Unit)? = null
) {
    Box(modifier = modifier.fillMaxWidth()) {
        if (onBackClick != null) {
            MapCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
        if (onLocateClick != null) {
            MapCircleButton(
                icon = Icons.Default.MyLocation,
                contentDescription = stringResource(R.string.map_my_location),
                onClick = onLocateClick,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}
