package tn.transportitn.app.ui.station_list.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.ui.theme.color
import tn.transportitn.app.ui.theme.labelRes
import java.util.Locale

/** Pastille colorée selon le type, avec l'initiale du libellé traduit. */
@Composable
fun TypeBadge(type: TransportType, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(type.color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(type.labelRes).take(1),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = if (size >= 40.dp) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.labelLarge
        )
    }
}

/** Nom selon la langue du téléphone ; sinon le nom principal des données ; sinon un texte de secours. */
@Composable
fun displayName(station: Station): String {
    val preferred = when (Locale.getDefault().language) {
        "ar" -> station.nameAr
        "en" -> station.nameEn ?: station.nameFr
        else -> station.nameFr
    }
    return (preferred ?: station.name).ifBlank { stringResource(R.string.station_unnamed) }
}

@Composable
fun subtitle(station: Station): String =
    listOfNotNull(
        stringResource(station.type.labelRes),
        station.line?.takeIf { it.isNotBlank() }
    ).joinToString(" · ")
