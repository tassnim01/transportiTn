package tn.transportitn.app.data.repositories

import android.util.Log
import kotlinx.coroutines.CancellationException
import tn.transportitn.app.common.Constants
import tn.transportitn.app.data.data_sources.local.StationsCacheLocalDataSource
import tn.transportitn.app.data.data_sources.remote.TransportRemoteDataSource
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType

class StationsProvider(
    private val remote: TransportRemoteDataSource,
    private val cache: StationsCacheLocalDataSource
) {
    /** Cache récent si disponible, sinon les stations embarquées. Jamais d'attente réseau. */
    suspend fun load(bundled: suspend () -> List<Station>): List<Station> =
        cache.readFresh() ?: bundled()

    /** À appeler en arrière-plan : met à jour le cache si nécessaire, sans jamais lever d'exception. */
    suspend fun refreshIfStale() {
        if (cache.isFresh()) return
        try {
            val stations = remote.fetchStations()
            val counts = stations.groupingBy { it.type }.eachCount()
            Log.d(TAG, "Overpass : $counts")
            if (isComplete(counts)) {
                cache.write(stations)
            } else {
                Log.w(TAG, "Résultat distant incomplet, ignoré : $counts")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Mise à jour distante impossible", e)
        }
    }

    private fun isComplete(counts: Map<TransportType, Int>): Boolean =
        (counts[TransportType.BUS] ?: 0) >= Constants.MIN_REMOTE_BUS &&
                (counts[TransportType.TRAIN] ?: 0) >= Constants.MIN_REMOTE_TRAIN &&
                (counts[TransportType.METRO] ?: 0) >= Constants.MIN_REMOTE_METRO

    private companion object {
        const val TAG = "StationsProvider"
    }
}