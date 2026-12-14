package tn.transportitn.app.data.repositories

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import tn.transportitn.app.common.Resource
import tn.transportitn.app.data.data_sources.local.LocalStationsResult
import tn.transportitn.app.data.data_sources.local.TransportLocalDataSource
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import java.text.Normalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TransportRepositoryImpl(
    private val localDataSource: TransportLocalDataSource,
    private val stationsProvider: StationsProvider
) : TransportRepository {

    private val mutex = Mutex()
    private var cached: LocalStationsResult? = null

    override suspend fun getStations(): Resource<List<Station>> =
        toResource(load()) { it }

    override suspend fun getStationsByType(type: TransportType): Resource<List<Station>> =
        toResource(load()) { stations -> stations.filter { it.type == type } }

    override suspend fun searchStations(query: String): Resource<List<Station>> {
        val needle = normalize(query)
        if (needle.isEmpty()) return Resource.Success(emptyList())

        val result = load()
        val matches = withContext(Dispatchers.Default) {
            result.stations.filter { station ->
                station.searchableNames().any { normalize(it).contains(needle) }
            }
        }
        return toResource(result) { matches }
    }

    private fun Station.searchableNames(): List<String> =
        listOfNotNull(name.takeIf { it.isNotBlank() }, nameFr, nameAr, nameEn)

    private suspend fun load(): LocalStationsResult = mutex.withLock {
        cached ?: run {
            val localResult = localDataSource.loadStations()
            val stations = stationsProvider.load { localResult.stations }
            LocalStationsResult(stations, localResult.reports).also { result ->
                if (!result.hasErrors) cached = result
            }
        }
    }

    private fun toResource(
        result: LocalStationsResult,
        select: (List<Station>) -> List<Station>
    ): Resource<List<Station>> {
        val selected = select(result.stations)
        if (!result.hasErrors) return Resource.Success(selected)

        val message = result.reports
            .filter { !it.isSuccess }
            .joinToString("; ") { "${it.fileName} : ${it.errorMessage}" }
        val partial = if (result.stations.isEmpty()) null else selected
        return Resource.Error(message, partial)
    }

    private fun normalize(text: String): String =
        Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
            .replace(DIACRITICS, "")
            .lowercase()

    private companion object {
        val DIACRITICS = Regex("\\p{Mn}+")
    }
}
