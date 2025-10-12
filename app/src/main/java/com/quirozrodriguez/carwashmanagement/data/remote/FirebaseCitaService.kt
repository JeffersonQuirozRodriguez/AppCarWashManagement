package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import kotlinx.coroutines.tasks.await

class FirebaseCitaService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val citasRef = db.collection("citas")

    // CREATE / UPDATE
    suspend fun uploadCita(cita: CitaEntity) {
        try {
            val docRef = if (cita.id != 0) cita.id.toString() else citasRef.document().id
            citasRef.document(docRef).set(cita).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // READ
    suspend fun getAllCitas(): List<CitaEntity> {
        return try {
            val snapshot = citasRef.get().await()
            snapshot.toObjects(CitaEntity::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // DELETE
    suspend fun deleteCita(id: Int) {
        try {
            citasRef.document(id.toString()).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}

