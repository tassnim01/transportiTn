package tn.transportitn.app.data.repositories

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observeFavoriteKeys(): Flow<List<String>>
    suspend fun toggleFavorite(stationKey: String)
    suspend fun removeFavorite(stationKey: String)
}