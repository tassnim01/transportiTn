package tn.transportitn.app.data.data_sources.local.dto

import com.google.gson.annotations.SerializedName

data class OsmRefDto(
    @SerializedName("type") val type: String?,
    @SerializedName("id") val id: String?,
    @SerializedName("role") val role: String?
)
