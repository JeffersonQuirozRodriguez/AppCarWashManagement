package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import kotlinx.coroutines.tasks.await

class FirebaseCitaService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val citasRef = db.collection("citas")

    suspend fun uploadCita(cita: CitaEntity){
        val docRef = if (cita.id != 0) cita.id.toString() else citasRef.document().id
        citasRef.document(docRef).set(cita).await()
    }
    suspend fun getAllCitas(): List<CitaEntity> {
        val snapshot = citasRef.get().await()
        return snapshot.toObjects(CitaEntity::class.java)
    }
    suspend fun deleteCita(id: String) {
        citasRef.document(id).delete().await()
    }
}


