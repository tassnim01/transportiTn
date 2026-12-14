package tn.transportitn.app.data.data_sources.local

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.transportitn.app.data.data_sources.local.dto.StationRecordDto
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import java.io.IOException

/**
 * Lit BUS.json, TRAIN.json et METRO.json depuis les assets (UTF-8) et les convertit en Station.
 * Un fichier illisible n'empêche pas de lire les autres : l'erreur est notée dans le bilan.
 * audit.json n'est jamais lu.
 */
class TransportLocalDataSource(
    context: Context,
    private val gson: Gson = Gson()
) {
    private val appContext = context.applicationContext

    suspend fun loadStations(): LocalStationsResult = withContext(Dispatchers.IO) {
        val stations = mutableListOf<Station>()
        val reports = mutableListOf<StationLoadReport>()
        TransportType.entries.forEach { type ->
            val load = loadFile(type)
            stations += load.stations
            reports += load.report
        }
        LocalStationsResult(stations, reports)
    }

    private class FileLoad(val stations: List<Station>, val report: StationLoadReport)

    private fun loadFile(type: TransportType): FileLoad {
        val fileName = "${type.name}.json"
        return try {
            readFile(type, fileName)
        } catch (e: IOException) {
            failure(type, fileName, "Lecture impossible : ${e.message}", e)
        } catch (e: JsonParseException) {
            failure(type, fileName, "JSON invalide : ${e.message}", e)
        } catch (e: Exception) {
            failure(type, fileName, "Erreur inattendue : ${e.message}", e)
        }
    }

    private fun readFile(type: TransportType, fileName: String): FileLoad {
        val root = appContext.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { reader ->
            gson.fromJson(reader, JsonObject::class.java)
        } ?: throw JsonParseException("fichier vide")

        val records = root.get("records")
        if (records == null || !records.isJsonArray) {
            throw JsonParseException("champ \"records\" absent ou invalide")
        }

        val stations = mutableListOf<Station>()
        var skippedInvalid = 0
        var unnamed = 0
        var typeMismatches = 0
        val array = records.asJsonArray

        for (element in array) {
            if (!element.isJsonObject) {
                skippedInvalid++
                continue
            }
            val record = element.asJsonObject
            val outcome = try {
                val dto = gson.fromJson(record, StationRecordDto::class.java)
                if (dto == null) StationRecordMapper.Outcome.Invalid
                else StationRecordMapper.map(record, dto, type)
            } catch (e: JsonParseException) {
                StationRecordMapper.Outcome.Invalid
            }

            when (outcome) {
                is StationRecordMapper.Outcome.Mapped -> {
                    stations += outcome.station
                    if (outcome.isUnnamed) unnamed++
                    if (outcome.typeMismatch) typeMismatches++
                }
                StationRecordMapper.Outcome.Invalid -> skippedInvalid++
            }
        }

        val report = StationLoadReport(
            type = type,
            fileName = fileName,
            recordsRead = array.size(),
            stationsLoaded = stations.size,
            unnamedStations = unnamed,
            skippedInvalid = skippedInvalid,
            typeMismatches = typeMismatches
        )
        return FileLoad(stations, report)
    }

    private fun failure(type: TransportType, fileName: String, message: String, e: Exception): FileLoad {
        Log.e(TAG, "$fileName : $message", e)
        val report = StationLoadReport(
            type = type,
            fileName = fileName,
            recordsRead = 0,
            stationsLoaded = 0,
            unnamedStations = 0,
            skippedInvalid = 0,
            typeMismatches = 0,
            errorMessage = message
        )
        return FileLoad(emptyList(), report)
    }

    private companion object {
        const val TAG = "StationLoad"
    }
}
