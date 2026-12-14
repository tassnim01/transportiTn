package tn.transportitn.app.data.data_sources.local

import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType

/** Bilan du chargement d'un fichier JSON. */
data class StationLoadReport(
    val type: TransportType,
    val fileName: String,
    val recordsRead: Int,
    val stationsLoaded: Int,
    val unnamedStations: Int,
    val skippedInvalid: Int,
    val typeMismatches: Int,
    val errorMessage: String? = null
) {
    val isSuccess: Boolean get() = errorMessage == null
}

/** Stations chargées (les trois fichiers) et un bilan par fichier. */
data class LocalStationsResult(
    val stations: List<Station>,
    val reports: List<StationLoadReport>
) {
    val hasErrors: Boolean get() = reports.any { !it.isSuccess }

    fun countOf(type: TransportType): Int = stations.count { it.type == type }
}
