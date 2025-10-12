package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import kotlinx.coroutines.tasks.await

class FirebaseEmpleadoService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val empleadosCollection = firestore.collection("empleados")

    suspend fun uploadEmpleado(empleado: EmpleadoEntity) {
        try {
            empleadosCollection.document(empleado.id.toString()).set(empleado).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
    suspend fun deleteEmpleado(empleadoId: Int) {
        try {
            empleadosCollection.document(empleadoId.toString()).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun getAllEmpleados(): List<EmpleadoEntity> {
        return try {
            val snapshot = empleadosCollection.get().await()
            snapshot.toObjects(EmpleadoEntity::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}