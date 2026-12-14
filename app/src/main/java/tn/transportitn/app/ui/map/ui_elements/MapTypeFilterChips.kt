package tn.transportitn.app.ui.map.ui_elements

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.ui.theme.color
import tn.transportitn.app.ui.theme.labelRes

/** Puces « Tous / Bus / Train / Métro » superposées à la carte. */
@Composable
fun MapTypeFilterChips(
    selectedType: TransportType?,
    onTypeSelected: (TransportType?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedType == null,
            onClick = { onTypeSelected(null) },
            label = { Text(stringResource(R.string.filter_all)) },
            colors = chipColors(MaterialTheme.colorScheme.primary)
        )
        TransportType.entries.forEach { type ->
            FilterChip(
                selected = selectedType == type,
                onClick = { onTypeSelected(if (selectedType == type) null else type) },
                label = { Text(stringResource(type.labelRes)) },
                colors = chipColors(type.color)
            )
        }
    }
}

@Composable
private fun chipColors(accent: Color) = FilterChipDefaults.filterChipColors(
    containerColor = MaterialTheme.colorScheme.surface,
    selectedContainerColor = accent,
    selectedLabelColor = Color.White
)
