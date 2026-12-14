package tn.transportitn.app.ui.theme

import androidx.compose.ui.graphics.Color
import tn.transportitn.app.domain.models.TransportType

// Palette du gabarit Transporti TN
val BrandNavy = Color(0xFF073266)
val BrandBlue = Color(0xFF1B71EF)
val BrandOrange = Color(0xFFFD8C02)
val BrandIce = Color(0xFFE6EEFA)
val BrandMist = Color(0xFFB6C8E5)

val TransportBusColor = Color(0xFF156BEE)
val TransportTrainColor = Color(0xFFFE8E06)
val TransportMetroColor = Color(0xFF7544CD)

/** Couleur d'un mode de transport : une affaire d'interface, donc hors du domain. */
val TransportType.color: Color
    get() = when (this) {
        TransportType.BUS -> TransportBusColor
        TransportType.TRAIN -> TransportTrainColor
        TransportType.METRO -> TransportMetroColor
    }