package tn.transportitn.app.domain.models

data class CityOverview(
    val city: City,
    val busCount: Int,
    val trainCount: Int,
    val metroCount: Int
)