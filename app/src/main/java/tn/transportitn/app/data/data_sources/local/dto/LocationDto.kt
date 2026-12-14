package tn.transportitn.app.data.data_sources.local.dto

import com.google.gson.annotations.SerializedName

data class LocationDto(
    @SerializedName("source") val source: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?
)
