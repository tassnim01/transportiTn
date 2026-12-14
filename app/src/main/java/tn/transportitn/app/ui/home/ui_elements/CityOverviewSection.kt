package tn.transportitn.app.ui.home.ui_elements

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.City
import tn.transportitn.app.domain.models.CityOverview
import androidx.compose.material3.CardDefaults

@Composable
fun CityOverviewSection(
    overviews: List<CityOverview>,
    onCityClick: (City) -> Unit,
    modifier: Modifier = Modifier
) {
    if (overviews.isEmpty()) return
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            overviews.forEach { overview ->
                val total = overview.busCount + overview.trainCount + overview.metroCount
                Card(
                    onClick = { onCityClick(overview.city) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        Modifier.padding(8.dp).fillMaxWidth(),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(overview.city.illustrationRes()),
                            contentDescription = null, // décoratif
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            stringResource(overview.city.labelRes()),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            stringResource(R.string.home_city_stations, total),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private fun City.labelRes(): Int = when (this) {
    City.TUNIS -> R.string.city_tunis
    City.SOUSSE -> R.string.city_sousse
    City.SFAX -> R.string.city_sfax
}

@DrawableRes
private fun City.illustrationRes(): Int = when (this) {
    City.TUNIS -> R.drawable.destination_tunis
    City.SOUSSE -> R.drawable.destination_sousse
    City.SFAX -> R.drawable.destination_sfax
}