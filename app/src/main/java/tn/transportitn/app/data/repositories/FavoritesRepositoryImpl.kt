package tn.transportitn.app.data.repositories

import kotlinx.coroutines.flow.Flow
import tn.transportitn.app.data.data_sources.local.FavoriteStationDao
import tn.transportitn.app.data.data_sources.local.dto.FavoriteStationEntity
import tn.transportitn.app.data.data_sources.remote.FavoritesRemoteDataSource
import tn.transportitn.app.data.data_sources.remote.FirebaseAuthDataSource
import tn.transportitn.app.data.data_sources.remote.dto.RemoteFavoriteDto

/**
 * Déconnecté : les favoris vivent dans Room seul.
 * Connecté : Firestore reçoit les changements ; [FavoritesSyncManager] les recopie dans Room,
 * qui reste la source d'affichage (donc fonctionnelle hors ligne).
 */
class FavoritesRepositoryImpl(
    private val dao: FavoriteStationDao,
    private val remote: FavoritesRemoteDataSource,
    private val auth: FirebaseAuthDataSource
) : FavoritesRepository {

    override fun observeFavoriteKeys(): Flow<List<String>> = dao.observeKeys()

    override suspend fun toggleFavorite(stationKey: String) {
        if (dao.exists(stationKey)) removeFavorite(stationKey) else addFavorite(stationKey)
    }

    override suspend fun removeFavorite(stationKey: String) {
        val uid = auth.uid.value
        if (uid == null) dao.delete(stationKey) else remote.remove(uid, stationKey)
    }

    private suspend fun addFavorite(stationKey: String) {
        val now = System.currentTimeMillis()
        val uid = auth.uid.value
        if (uid == null) {
            dao.insert(FavoriteStationEntity(stationKey, now))
        } else {
            remote.add(uid, RemoteFavoriteDto(stationKey, now))
        }
    }
}
