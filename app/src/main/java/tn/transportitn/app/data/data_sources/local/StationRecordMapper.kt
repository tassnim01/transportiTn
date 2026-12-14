package tn.transportitn.app.data.data_sources.local

import com.google.gson.JsonObject
import tn.transportitn.app.data.data_sources.local.dto.StationRecordDto
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType

/**
 * Convertit un enregistrement JSON en Station du domaine.
 * Aucun nom n'est inventé : une station sans nom garde un nom vide.
 */
internal object StationRecordMapper {

    // Ordre de priorité du nom affiché
    private val NAME_KEYS = listOf("name", "name:fr", "name:ar", "name:en")

    sealed interface Outcome {
        data class Mapped(
            val station: Station,
            val isUnnamed: Boolean,
            val typeMismatch: Boolean
        ) : Outcome

        data object Invalid : Outcome
    }

    fun map(record: JsonObject, dto: StationRecordDto, fileType: TransportType): Outcome {
        val rawId = dto.id?.trim().orEmpty()
        if (rawId.isEmpty()) return Outcome.Invalid

        val location = record.objectOrNull("location") ?: return Outcome.Invalid
        val latitude = location.doubleOrNull("latitude") ?: return Outcome.Invalid
        val longitude = location.doubleOrNull("longitude") ?: return Outcome.Invalid
        if (!latitude.isFinite() || !longitude.isFinite()) return Outcome.Invalid
        if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return Outcome.Invalid

        // Identifiant OSM conservé, préfixé par le type d'objet (node, way, relation)
        // Identifiant OSM conservé exactement comme dans le JSON
        val id = rawId
        val names = record.objectOrNull("names")
        val name = NAME_KEYS.firstNotNullOfOrNull { key -> names?.stringOrNull(key) }.orEmpty()
        val nameFr = names?.stringOrNull("name:fr")
        val nameAr = names?.stringOrNull("name:ar")
        val nameEn = names?.stringOrNull("name:en")
        val declaredType = dto.transportType?.trim()?.uppercase()
        val typeMismatch = declaredType != null && declaredType != fileType.name

        val station = Station(
            id = id,
            name = name,
            latitude = latitude,
            longitude = longitude,
            type = fileType, // le type vient du fichier lu
            line = dto.network?.trim()?.takeIf { it.isNotEmpty() },
            nameFr = nameFr,
            nameAr = nameAr,
            nameEn = nameEn
        )
        return Outcome.Mapped(station, isUnnamed = name.isEmpty(), typeMismatch = typeMismatch)
    }

    private fun JsonObject.objectOrNull(key: String): JsonObject? =
        get(key)?.takeIf { it.isJsonObject }?.asJsonObject

    private fun JsonObject.stringOrNull(key: String): String? =
        get(key)?.takeIf { it.isJsonPrimitive }?.asString?.trim()?.takeIf { it.isNotEmpty() }

    private fun JsonObject.doubleOrNull(key: String): Double? =
        get(key)?.takeIf { it.isJsonPrimitive }
            ?.let { runCatching { it.asDouble }.getOrNull() }
}
