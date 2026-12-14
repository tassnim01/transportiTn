package tn.transportitn.app.ui.reservation.ui_elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R
import tn.transportitn.app.ui.theme.BrandOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Petit badge « DÉMO », affiché sur chaque réservation. */
@Composable
fun DemoBadge(modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(6.dp), color = BrandOrange, modifier = modifier) {
        Text(
            text = stringResource(R.string.reservation_demo_badge),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/** Bandeau d'avertissement : ce n'est pas un vrai billet. */
@Composable
fun DemoBanner(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BrandOrange.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, BrandOrange),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            DemoBadge()
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.reservation_demo_banner),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Le sélecteur de date renvoie des millisecondes UTC à minuit : on formate en UTC pour garder le bon jour. */
fun formatReservationDate(dateMillis: Long): String =
    SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault())
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(dateMillis))
