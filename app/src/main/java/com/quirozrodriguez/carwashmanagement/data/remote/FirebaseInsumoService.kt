package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.InsumoEntity
import kotlinx.coroutines.tasks.await

class FirebaseInsumoService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val insumosRef = db.collection("insumos")

    suspend fun uploadInsumo(insumo: InsumoEntity) {
        try {
            val docRef = if (insumo.id != 0) insumo.id.toString() else insumosRef.document().id
            insumosRef.document(docRef).set(insumo).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun getAllInsumos(): List<InsumoEntity> {
        return try {
            val snapshot = insumosRef.get().await()
            snapshot.toObjects(InsumoEntity::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun deleteInsumo(insumoId: Int) {
        try {
            insumosRef.document(insumoId.toString()).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}
