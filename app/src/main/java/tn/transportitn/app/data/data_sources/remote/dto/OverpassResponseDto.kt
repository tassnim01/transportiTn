package tn.transportitn.app.data.data_sources.remote.dto

import tn.transportitn.app.common.Constants
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType

data class OverpassResponseDto(
    val elements: List<OverpassElementDto> = emptyList()
)

data class OverpassElementDto(
    val type: String? = null,
    val id: Long = 0L,
    val lat: Double? = null,
    val lon: Double? = null,
    val tags: Map<String, String>? = null
)

/** Convertit un nœud OSM en station ; null si le nœud est inutilisable ou hors périmètre. */
fun OverpassElementDto.toStationOrNull(): Station? {
    val latitude = lat ?: return null
    val longitude = lon ?: return null
    val t = tags.orEmpty()
    val transportType = t.toTransportType() ?: return null

    if (transportType == TransportType.METRO && !isInTunis(latitude, longitude)) return null

    return Station(
        id = id.toString(),
        name = t["name"] ?: t["name:fr"] ?: t["name:ar"] ?: "",
        latitude = latitude,
        longitude = longitude,
        type = transportType,
        line = t["network"] ?: t["operator"],
        nameFr = t["name:fr"],
        nameAr = t["name:ar"] ?: t["name"]?.takeIf { it.any { c -> c in '\u0600'..'\u06FF' } },
        nameEn = t["name:en"]
    )
}

private fun Map<String, String>.toTransportType(): TransportType? = when {
    this["highway"] == "bus_stop" -> TransportType.BUS
    this["railway"] == "tram_stop" || this["station"] == "light_rail" || isMetroNetwork() -> TransportType.METRO
    this["railway"] == "station" || this["railway"] == "halt" -> TransportType.TRAIN
    else -> null
}

private fun Map<String, String>.isMetroNetwork(): Boolean =
    listOf("network", "operator").any { key ->
        val v = this[key]?.lowercase().orEmpty()
        "métro" in v || "metro" in v || "مترو" in v
    }

private fun isInTunis(lat: Double, lon: Double): Boolean =
    lat in Constants.TUNIS_METRO_MIN_LAT..Constants.TUNIS_METRO_MAX_LAT &&
            lon in Constants.TUNIS_METRO_MIN_LON..Constants.TUNIS_METRO_MAX_LON