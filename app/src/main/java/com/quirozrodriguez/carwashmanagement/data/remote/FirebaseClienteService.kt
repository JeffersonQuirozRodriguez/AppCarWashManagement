package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import kotlinx.coroutines.tasks.await

class FirebaseClienteService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val clientesRef = db.collection("clientes")

    suspend fun uploadCliente(cliente: ClienteEntity) {
        val docRef = if (cliente.id != 0) cliente.id.toString() else clientesRef.document().id
        clientesRef.document(docRef).set(cliente).await()
    }

    suspend fun getAllClientes(): List<ClienteEntity> {
        val snapshot = clientesRef.get().await()
        return snapshot.toObjects(ClienteEntity::class.java)
    }
}