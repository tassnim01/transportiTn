package tn.transportitn.app.data.data_sources.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import tn.transportitn.app.common.Constants
import tn.transportitn.app.domain.models.Station
import java.io.File

class StationsCacheLocalDataSource(context: Context) {

    private val gson = Gson()
    private val file = File(context.filesDir, Constants.STATIONS_CACHE_FILE)

    private data class CacheFile(val savedAt: Long, val stations: List<Station>)

    /** Cache valide (récent), sinon null. */
    fun readFresh(): List<Station>? = read()
        ?.takeIf { System.currentTimeMillis() - it.savedAt <= Constants.STATIONS_CACHE_MAX_AGE_MILLIS }
        ?.stations

    fun isFresh(): Boolean = readFresh() != null

    fun write(stations: List<Station>) {
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(gson.toJson(CacheFile(System.currentTimeMillis(), stations)))
        if (!tmp.renameTo(file)) {
            file.delete()
            tmp.renameTo(file)
        }
    }

    private fun read(): CacheFile? = try {
        if (!file.exists()) null
        else gson.fromJson(file.readText(), object : TypeToken<CacheFile>() {}.type)
    } catch (e: Exception) {
        null // fichier corrompu : on l'ignore
    }
}