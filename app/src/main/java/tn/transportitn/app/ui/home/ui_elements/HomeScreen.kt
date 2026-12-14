package tn.transportitn.app.ui.home.ui_elements

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.cos
import kotlin.math.sin
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.City
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.ui.home.state_holder.HomeViewModel
import tn.transportitn.app.ui.theme.BrandBlue
import tn.transportitn.app.ui.theme.BrandNavy
import tn.transportitn.app.ui.theme.BrandOrange
import tn.transportitn.app.ui.theme.color
import tn.transportitn.app.ui.theme.icon
import tn.transportitn.app.ui.theme.labelRes

@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onTransportClick: (TransportType) -> Unit,
    onSeeAllTransportClick: () -> Unit,
    onCityClick: (City) -> Unit,
    onOpenMapClick: () -> Unit,
    onJourneyClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HomeHeader(onJourneyClick = onJourneyClick)

        // Raccourcis Bus, Train et Métro
        SectionHeader(
            titleRes = R.string.home_transport_modes,
            actionLabelRes = R.string.home_see_all,
            onActionClick = onSeeAllTransportClick
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TransportType.entries.forEach { type ->
                TransportTile(
                    type = type,
                    onClick = { onTransportClick(type) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Villes (nombres réels de stations)
        SectionHeader(titleRes = R.string.home_cities_title)
        CityOverviewSection(
            overviews = state.cityOverviews,
            onCityClick = onCityClick,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        // Aperçu de la carte
        SectionHeader(titleRes = R.string.home_map_preview_title)
        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
            HomeMapPreview(
                stations = state.previewStations,
                onClick = onOpenMapClick
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun HomeHeader(onJourneyClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(listOf(BrandNavy, BrandBlue)),
                shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TunisianFlagBadge()
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.home_greeting),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = stringResource(R.string.home_question),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.9f)
        )

        Spacer(Modifier.height(24.dp))

        // Carte de recherche : ouvre l'écran Trajet
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onJourneyClick),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    JourneyHintRow(
                        label = stringResource(R.string.journey_origin),
                        tint = BrandBlue
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 34.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    JourneyHintRow(
                        label = stringResource(R.string.journey_destination),
                        tint = BrandOrange
                    )
                }

                Spacer(Modifier.width(16.dp))

                Surface(shape = CircleShape, color = BrandBlue, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JourneyHintRow(label: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.journey_choose_station),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** Drapeau tunisien dessiné en vectoriel : disque rouge, disque blanc, croissant et étoile. */
@Composable
private fun TunisianFlagBadge(modifier: Modifier = Modifier) {
    val red = Color(0xFFE70013)
    Canvas(modifier.size(36.dp).clearAndSetSemantics { }) {
        val r = size.minDimension / 2f
        val c = center
        drawCircle(red, radius = r, center = c)
        drawCircle(Color.White, radius = r * 0.58f, center = c)
        drawCircle(red, radius = r * 0.40f, center = c)
        drawCircle(Color.White, radius = r * 0.32f, center = Offset(c.x + r * 0.09f, c.y))

        val starCenter = Offset(c.x + r * 0.04f, c.y)
        val outer = r * 0.2f
        val inner = outer * 0.4f
        val star = Path()
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outer else inner
            val angle = Math.toRadians(-90.0 + i * 36.0)
            val x = starCenter.x + (radius * cos(angle)).toFloat()
            val y = starCenter.y + (radius * sin(angle)).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        drawPath(star, red)
    }
}

@Composable
private fun SectionHeader(
    @StringRes titleRes: Int,
    modifier: Modifier = Modifier,
    @StringRes actionLabelRes: Int? = null,
    onActionClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 24.dp,
                bottom = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        if (actionLabelRes != null) {
            TextButton(onClick = onActionClick) {
                Text(stringResource(actionLabelRes))
            }
        }
    }
}

@Composable
private fun TransportTile(
    type: TransportType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(type.color)
            .clickable(onClick = onClick)
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = type.icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(36.dp)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(type.labelRes),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
