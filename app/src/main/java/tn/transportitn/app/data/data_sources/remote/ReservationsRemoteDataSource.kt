package tn.transportitn.app.data.data_sources.remote

import android.util.Log
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import tn.transportitn.app.data.data_sources.remote.dto.RemoteReservationDto

/** Réservations de simulation dans Firestore : users/{uid}/reservations/{id}. */
class ReservationsRemoteDataSource(private val firestore: FirebaseFirestore) {

    private fun collection(uid: String): CollectionReference =
        firestore.collection("users").document(uid).collection("reservations")

    fun newId(uid: String): String = collection(uid).document().id

    /** Flux des réservations, plus récentes d'abord. Inclut les changements d'état de synchronisation. */
    fun observe(uid: String): Flow<List<RemoteReservationDto>> = callbackFlow {
        val registration = collection(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Écoute des réservations impossible", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(
                        snapshot.documents.mapNotNull { doc ->
                            RemoteReservationDto(
                                id = doc.id,
                                code = doc.getString("code") ?: return@mapNotNull null,
                                type = doc.getString("type") ?: return@mapNotNull null,
                                fromName = doc.getString("fromName").orEmpty(),
                                toName = doc.getString("toName").orEmpty(),
                                dateMillis = doc.getLong("dateMillis") ?: 0L,
                                passengers = (doc.getLong("passengers") ?: 1L).toInt(),
                                createdAt = doc.getLong("createdAt") ?: 0L,
                                status = doc.getString("status").orEmpty(),
                                pendingSync = doc.metadata.hasPendingWrites()
                            )
                        }
                    )
                }
            }
        awaitClose { registration.remove() }
    }

    /** Écriture sans attente : Firestore la met en file d'attente hors ligne. */
    fun add(uid: String, dto: RemoteReservationDto) {
        collection(uid).document(dto.id)
            .set(
                mapOf(
                    "code" to dto.code,
                    "type" to dto.type,
                    "fromName" to dto.fromName,
                    "toName" to dto.toName,
                    "dateMillis" to dto.dateMillis,
                    "passengers" to dto.passengers,
                    "createdAt" to dto.createdAt,
                    "status" to dto.status
                )
            )
            .addOnFailureListener { Log.w(TAG, "Réservation refusée", it) }
    }

    fun remove(uid: String, id: String) {
        collection(uid).document(id)
            .delete()
            .addOnFailureListener { Log.w(TAG, "Suppression refusée", it) }
    }

    private companion object {
        const val TAG = "ReservationsRemote"
    }
}
