package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import kotlinx.coroutines.tasks.await

class FirebaseClienteService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val clientesRef = db.collection("clientes")

    // CREATE / UPDATE
    suspend fun uploadCliente(cliente: ClienteEntity) {
        try {
            val docRef = if (cliente.id != 0) cliente.id.toString() else clientesRef.document().id
            clientesRef.document(docRef).set(cliente).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // READ
    suspend fun getAllClientes(): List<ClienteEntity> {
        return try {
            val snapshot = clientesRef.get().await()
            snapshot.toObjects(ClienteEntity::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // DELETE
    suspend fun deleteCliente(id: Int) {
        try {
            clientesRef.document(id.toString()).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}