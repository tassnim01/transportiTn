package tn.transportitn.app.data.data_sources.local.dto

import com.google.gson.annotations.SerializedName

data class ProvenanceDto(
    @SerializedName("source_files") val sourceFiles: List<String>?,
    @SerializedName("osm_refs") val osmRefs: List<OsmRefDto>?,
    @SerializedName("source_observations") val sourceObservations: List<Any>?
)
