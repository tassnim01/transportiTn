package tn.transportitn.app.data.repositories

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import tn.transportitn.app.data.data_sources.local.FavoriteStationDao
import tn.transportitn.app.data.data_sources.local.dto.FavoriteStationEntity
import tn.transportitn.app.data.data_sources.remote.FavoritesRemoteDataSource
import tn.transportitn.app.data.data_sources.remote.FirebaseAuthDataSource
import tn.transportitn.app.data.data_sources.remote.dto.RemoteFavoriteDto

/**
 * Garde Room et Firestore d'accord :
 * - à la connexion : les favoris locaux sont envoyés au compte (fusion), puis Room suit Firestore ;
 * - à la déconnexion : les favoris locaux sont effacés, pour ne pas mélanger deux comptes.
 */
class FavoritesSyncManager(
    private val auth: FirebaseAuthDataSource,
    private val remote: FavoritesRemoteDataSource,
    private val dao: FavoriteStationDao
) {
    fun start(scope: CoroutineScope) {
        scope.launch {
            var previousUid: String? = null
            auth.uid.collectLatest { uid ->
                val wasLoggedIn = previousUid != null
                previousUid = uid

                if (uid == null) {
                    if (wasLoggedIn) dao.deleteAll()
                    return@collectLatest
                }

                // 1. Fusion : les favoris faits avant la connexion rejoignent le compte
                remote.addAll(uid, dao.getAll().map { RemoteFavoriteDto(it.stationKey, it.addedAt) })

                // 2. Miroir : Room reflète Firestore en direct
                remote.observe(uid).collect { favorites -> mirror(favorites) }
            }
        }
    }

    private suspend fun mirror(remoteFavorites: List<RemoteFavoriteDto>) {
        val remoteKeys = remoteFavorites.map { it.stationKey }.toSet()
        val local = dao.getAll()
        local.filter { it.stationKey !in remoteKeys }.forEach { dao.delete(it.stationKey) }
        val localKeys = local.map { it.stationKey }.toSet()
        remoteFavorites
            .filter { it.stationKey !in localKeys }
            .forEach { dao.insert(FavoriteStationEntity(it.stationKey, it.addedAt)) }
    }
}
