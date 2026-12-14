package tn.transportitn.app.data.data_sources.local.dto

import com.google.gson.annotations.SerializedName

data class StationRecordDto(
    @SerializedName("id") val id: String?,
    @SerializedName("osm_type") val osmType: String?,
    @SerializedName("names") val names: NamesDto?,
    @SerializedName("location") val location: LocationDto?,
    @SerializedName("data_quality") val dataQuality: String?,
    @SerializedName("transport_type") val transportType: String?,
    @SerializedName("network") val network: String?,
    @SerializedName("lines") val lines: List<LineDto>?,
    @SerializedName("feature_kinds") val featureKinds: List<String>?,
    @SerializedName("tags") val tags: Map<String, String>?,
    @SerializedName("provenance") val provenance: ProvenanceDto?,
    @SerializedName("status") val status: String?,
    @SerializedName("status_reason") val statusReason: String?,
    @SerializedName("classifications") val classifications: List<ClassificationDto>?,
    @SerializedName("classification_group") val classificationGroup: String?
)
