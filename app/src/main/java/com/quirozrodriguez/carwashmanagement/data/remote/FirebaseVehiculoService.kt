package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.VehiculoEntity
import kotlinx.coroutines.tasks.await

class FirebaseVehiculoService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val vehiculosRef = db.collection("vehiculos")

    // CREATE / UPDATE
    suspend fun uploadVehiculo(vehiculo: VehiculoEntity) {
        try {
            val docId = if (vehiculo.id != 0) vehiculo.id.toString() else vehiculosRef.document().id
            vehiculosRef.document(docId).set(vehiculo).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // READ
    suspend fun getAllVehiculos(): List<VehiculoEntity> {
        return try {
            val snapshot = vehiculosRef.get().await()
            snapshot.toObjects(VehiculoEntity::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // DELETE
    suspend fun deleteVehiculo(id: Int) {
        try {
            vehiculosRef.document(id.toString()).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}