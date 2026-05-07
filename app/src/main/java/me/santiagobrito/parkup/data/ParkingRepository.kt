package me.santiagobrito.parkup.data

import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

object ParkingRepository {

    private val auth = Firebase.auth
    private val db = Firebase.firestore

    /**
     * Guarda un parqueadero en la ruta: /parkings/{uid}/parkings/{autoId}
     */
    fun addParking(parking: ParkingSpot, onResult: (Boolean) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult(false)
            return
        }

        db.collection("parkings")
            .document(user.uid)
            .collection("parkings")
            .add(parking)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    /**
     * Escucha en tiempo real TODOS los parqueaderos de la App
     * usando una Query de Grupo de Colecciones (collectionGroup)
     */
    fun listenAllParkings(onChange: (List<ParkingSpot>) -> Unit): ListenerRegistration {
        return db.collectionGroup("parkings")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    onChange(emptyList())
                    return@addSnapshotListener
                }

                if (snap == null) {
                    onChange(emptyList())
                    return@addSnapshotListener
                }

                val list = snap.documents.mapNotNull { doc ->
                    // Convierte el documento de Firestore a nuestro objeto ParkingSpot
                    doc.toObject(ParkingSpot::class.java)?.copy(id = doc.id)
                }

                onChange(list)
            }
    }
}