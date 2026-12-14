package tn.transportitn.app.data.data_sources.local.dto

import com.google.gson.annotations.SerializedName

data class TransportResponseDto(
    @SerializedName("schema_version") val schemaVersion: String?,
    @SerializedName("collection_type") val collectionType: String?,
    @SerializedName("records") val records: List<StationRecordDto>?
)
