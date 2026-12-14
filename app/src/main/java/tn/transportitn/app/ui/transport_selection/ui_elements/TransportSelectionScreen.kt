
package tn.transportitn.app.ui.transport_selection.ui_elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.ui.theme.color
import tn.transportitn.app.ui.theme.descriptionRes
import tn.transportitn.app.ui.theme.illustrationRes
import tn.transportitn.app.ui.theme.labelRes

@Composable
fun TransportSelectionScreen(
    onTransportClick: (TransportType) -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
            }

            Text(
                text = stringResource(R.string.transport_selection_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(
                    vertical = 12.dp,
                    horizontal = 4.dp
                )
            )
        }

        Spacer(Modifier.height(12.dp))

        TransportType.entries.forEach { type ->
            TransportModeCard(
                title = stringResource(type.labelRes),
                description = stringResource(type.descriptionRes),
                accent = type.color,
                image = type.illustrationRes(),
                onClick = {
                    onTransportClick(type)
                }
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
