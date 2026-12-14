package tn.transportitn.app.data.data_sources.remote.dto

/** Un favori tel qu'il est stocké dans Firestore. */
data class RemoteFavoriteDto(
    val stationKey: String,
    val addedAt: Long
)
