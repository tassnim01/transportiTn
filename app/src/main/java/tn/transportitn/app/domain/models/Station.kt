package tn.transportitn.app.domain.models

data class Station(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val type: TransportType,
    val line: String? = null,
    val nameFr: String? = null,
    val nameAr: String? = null,
    val nameEn: String? = null
) {
    /** Clé stable : un même id OSM peut exister dans plusieurs types. */
    val uniqueKey: String get() = "${type.name}|$id"
}