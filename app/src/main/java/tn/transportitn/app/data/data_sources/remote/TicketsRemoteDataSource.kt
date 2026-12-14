package tn.transportitn.app.data.data_sources.remote

import android.util.Log
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import tn.transportitn.app.data.data_sources.remote.dto.RemoteTicketDto

class TicketsRemoteDataSource(private val firestore: FirebaseFirestore) {

    private fun userTicketsCollection(uid: String): CollectionReference =
        firestore.collection("users").document(uid).collection("tickets")

    private val globalTicketsCollection: CollectionReference =
        firestore.collection("tickets")

    fun newId(uid: String): String = userTicketsCollection(uid).document().id

    fun observeMyTickets(uid: String): Flow<List<RemoteTicketDto>> = callbackFlow {
        val registration = userTicketsCollection(uid)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Écoute des tickets impossible", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(RemoteTicketDto::class.java)?.copy(ticketId = doc.id)
                    }.sortedByDescending { it.createdAt }
                    trySend(list)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { registration.remove() }
    }

    fun observeAllTickets(): Flow<List<RemoteTicketDto>> = callbackFlow {
        val registration = globalTicketsCollection
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Écoute globale des tickets impossible", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(RemoteTicketDto::class.java)?.copy(ticketId = doc.id)
                    }.sortedByDescending { it.createdAt }
                    trySend(list)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { registration.remove() }
    }

    fun saveTicket(uid: String, dto: RemoteTicketDto) {
        userTicketsCollection(uid).document(dto.ticketId)
            .set(dto)
            .addOnFailureListener { Log.w(TAG, "Sauvegarde du ticket utilisateur refusée", it) }
        globalTicketsCollection.document(dto.ticketId)
            .set(dto)
            .addOnFailureListener { Log.w(TAG, "Sauvegarde globale du ticket refusée", it) }
    }

    suspend fun getTicketByToken(token: String): RemoteTicketDto? {
        val query = globalTicketsCollection.whereEqualTo("verificationToken", token).get().await()
        return query.documents.firstOrNull()?.let { doc ->
            doc.toObject(RemoteTicketDto::class.java)?.copy(ticketId = doc.id)
        }
    }

    fun updateTicketStatus(uid: String, ticketId: String, updates: Map<String, Any>) {
        userTicketsCollection(uid).document(ticketId)
            .update(updates)
            .addOnFailureListener { Log.w(TAG, "Mise à jour du ticket utilisateur refusée", it) }
        globalTicketsCollection.document(ticketId)
            .update(updates)
            .addOnFailureListener { Log.w(TAG, "Mise à jour globale du ticket refusée", it) }
    }

    private companion object {
        const val TAG = "TicketsRemote"
    }
}
