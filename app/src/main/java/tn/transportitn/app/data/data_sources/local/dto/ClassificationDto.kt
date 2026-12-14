package tn.transportitn.app.data.data_sources.local.dto

import com.google.gson.annotations.SerializedName

data class ClassificationDto(
    @SerializedName("transport_type") val transportType: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("group") val group: String?,
    @SerializedName("reason") val reason: String?
)
