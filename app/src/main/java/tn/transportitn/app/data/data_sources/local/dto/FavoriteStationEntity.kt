package tn.transportitn.app.data.data_sources.local.dto

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_stations")
data class FavoriteStationEntity(
    @PrimaryKey val stationKey: String,
    val addedAt: Long
)