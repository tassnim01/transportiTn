package tn.transportitn.app.data.data_sources.local.dto

import com.google.gson.annotations.SerializedName

data class LineDto(
    @SerializedName("route_relation_id") val routeRelationId: String?,
    @SerializedName("route_master_id") val routeMasterId: String?,
    @SerializedName("role") val role: String?
)
