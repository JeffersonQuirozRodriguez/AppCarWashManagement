package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import kotlinx.coroutines.tasks.await

class FirebaseServicioService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collection = firestore.collection("servicios")

    suspend fun uploadServicio(servicio: ServicioEntity) {
        collection.document(servicio.id.toString()).set(servicio).await()
    }

    suspend fun deleteServicio(id: Int) {
        collection.document(id.toString()).delete().await()
    }

    suspend fun getAllServicios(): List<ServicioEntity> {
        return collection.get().await().toObjects(ServicioEntity::class.java)
    }
}
