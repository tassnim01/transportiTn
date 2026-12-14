package tn.transportitn.app.data.data_sources.remote

import android.util.Log
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import tn.transportitn.app.data.data_sources.remote.dto.RemoteFavoriteDto

/**
 * Favoris dans Cloud Firestore : users/{uid}/favorites/{stationKey}.
 * Les écritures ne sont pas attendues : Firestore les garde en file d'attente hors ligne
 * et les envoie au retour du réseau ; l'écoute ci-dessous reflète aussitôt le changement local.
 */
class FavoritesRemoteDataSource(private val firestore: FirebaseFirestore) {

    private fun collection(uid: String): CollectionReference =
        firestore.collection(USERS).document(uid).collection(FAVORITES)

    /** Flux de tous les favoris du compte, mis à jour en direct. */
    fun observe(uid: String): Flow<List<RemoteFavoriteDto>> = callbackFlow {
        val registration = collection(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Écoute des favoris impossible", error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                trySend(
                    snapshot.documents.mapNotNull { doc ->
                        val key = doc.getString(FIELD_KEY) ?: return@mapNotNull null
                        RemoteFavoriteDto(key, doc.getLong(FIELD_ADDED_AT) ?: 0L)
                    }
                )
            }
        }
        awaitClose { registration.remove() }
    }

    fun add(uid: String, favorite: RemoteFavoriteDto) {
        collection(uid).document(docId(favorite.stationKey))
            .set(favorite.toMap())
            .addOnFailureListener { Log.w(TAG, "Ajout du favori refusé", it) }
    }

    fun remove(uid: String, stationKey: String) {
        collection(uid).document(docId(stationKey))
            .delete()
            .addOnFailureListener { Log.w(TAG, "Suppression du favori refusée", it) }
    }

    /** Envoie plusieurs favoris d'un coup (fusion à la connexion). */
    fun addAll(uid: String, favorites: List<RemoteFavoriteDto>) {
        favorites.chunked(BATCH_SIZE).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { batch.set(collection(uid).document(docId(it.stationKey)), it.toMap()) }
            batch.commit().addOnFailureListener { Log.w(TAG, "Envoi des favoris refusé", it) }
        }
    }

    private fun docId(stationKey: String): String = stationKey.replace('|', '_').replace('/', '_')

    private fun RemoteFavoriteDto.toMap(): Map<String, Any> =
        mapOf(FIELD_KEY to stationKey, FIELD_ADDED_AT to addedAt)

    private companion object {
        const val TAG = "FavoritesRemote"
        const val USERS = "users"
        const val FAVORITES = "favorites"
        const val FIELD_KEY = "stationKey"
        const val FIELD_ADDED_AT = "addedAt"
        const val BATCH_SIZE = 400
    }
}
