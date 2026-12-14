package tn.transportitn.app.data.data_sources.local.dto

import com.google.gson.annotations.SerializedName

data class NamesDto(
    @SerializedName("name") val name: String?,
    @SerializedName("name:fr") val nameFr: String?,
    @SerializedName("name:ar") val nameAr: String?,
    @SerializedName("name:en") val nameEn: String?
)
