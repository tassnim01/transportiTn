package tn.transportitn.app.data.data_sources.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.data.data_sources.local.dto.FavoriteStationEntity

@Dao
interface FavoriteStationDao {
    @Query("SELECT stationKey FROM favorite_stations ORDER BY addedAt DESC")
    fun observeKeys(): Flow<List<String>>

    @Query("SELECT * FROM favorite_stations")
    suspend fun getAll(): List<FavoriteStationEntity>

    @Query("DELETE FROM favorite_stations")
    suspend fun deleteAll()

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_stations WHERE stationKey = :key)")
    suspend fun exists(key: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteStationEntity)

    @Query("DELETE FROM favorite_stations WHERE stationKey = :key")
    suspend fun delete(key: String)
}
