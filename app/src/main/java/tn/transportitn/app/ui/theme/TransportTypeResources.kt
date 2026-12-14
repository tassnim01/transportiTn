package tn.transportitn.app.ui.theme

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Subway
import androidx.compose.material.icons.filled.Train
import androidx.compose.ui.graphics.vector.ImageVector
import tn.transportitn.app.R
import tn.transportitn.app.domain.models.TransportType

val TransportType.labelRes: Int
    @StringRes get() = when (this) {
        TransportType.BUS -> R.string.transport_bus
        TransportType.TRAIN -> R.string.transport_train
        TransportType.METRO -> R.string.transport_metro
    }

val TransportType.descriptionRes: Int
    @StringRes get() = when (this) {
        TransportType.BUS -> R.string.transport_bus_description
        TransportType.TRAIN -> R.string.transport_train_description
        TransportType.METRO -> R.string.transport_metro_description
    }

val TransportType.icon: ImageVector
    get() = when (this) {
        TransportType.BUS -> Icons.Default.DirectionsBus
        TransportType.TRAIN -> Icons.Default.Train
        TransportType.METRO -> Icons.Default.Subway
    }

@DrawableRes
fun TransportType.illustrationRes(): Int = when (this) {
    TransportType.BUS -> R.drawable.transport_bus
    TransportType.TRAIN -> R.drawable.transport_train
    TransportType.METRO -> R.drawable.transport_metro
}
