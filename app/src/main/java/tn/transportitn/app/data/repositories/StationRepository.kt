package tn.transportitn.app.data.repositories

import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType

/**
 * Répertoire fournissant les stations de transport pour l'application.
 */
object StationRepository {
    fun getInitialStations(): List<Station> {
        return listOf(
            Station("m1", "Tunis Marine", 36.8008, 10.1897, TransportType.METRO, "Ligne 1"),
            Station(
                "m2",
                "Place de Barcelone",
                36.7972,
                10.1789,
                TransportType.METRO,
                "Ligne 1 & 2"
            ),
            Station("m3", "République", 36.8042, 10.1819, TransportType.METRO, "Ligne 2 & 4"),
            Station("m4", "Bab Saadoun", 36.8062, 10.1634, TransportType.METRO, "Ligne 3 & 4"),
            Station("m5", "Jardins Botaniques", 36.8220, 10.1930, TransportType.METRO, "Ligne 2"),
            Station(
                "t1",
                "Gare de Tunis (SNCFT)",
                36.7968,
                10.1775,
                TransportType.TRAIN,
                "Grandes Lignes"
            ),
            Station("t2", "Gare de Sousse", 35.8256, 10.6369, TransportType.TRAIN, "Ligne Sahel"),
            Station("t3", "Gare de Sfax", 34.7398, 10.7600, TransportType.TRAIN, "Ligne Sud"),
            Station("t4", "Gare de Gabès", 33.8815, 10.0982, TransportType.TRAIN, "Ligne Sud"),
            Station("b1", "Aéroport Tunis-Carthage", 36.8510, 10.2020, TransportType.BUS, "Bus 35"),
            Station(
                "b2",
                "Station Bab Alioua",
                36.7865,
                10.1812,
                TransportType.BUS,
                "Bus Régionaux"
            ),
            Station("b3", "Station El Menzah 6", 36.8400, 10.1550, TransportType.BUS, "Bus Urbains")
        )
    }
}