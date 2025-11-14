package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import kotlinx.coroutines.tasks.await

class FirebaseClienteService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun clientesRef(groupId: String) =
        db.collection("groups").document(groupId).collection("clientes")

    // CREATE / UPDATE
    suspend fun uploadCliente(cliente: ClienteEntity) {
        val groupId = cliente.groupId
        val docId = cliente.idFirebase ?: cliente.id.toString()

        clientesRef(groupId)
            .document(docId)
            .set(cliente.copy(idFirebase = docId))
            .await()
    }

    // READ
    suspend fun getAllClientes(groupId: String): List<ClienteEntity> {
        return clientesRef(groupId)
            .get()
            .await()
            .toObjects(ClienteEntity::class.java)
    }

    // DELETE
    suspend fun deleteCliente(id: Int, groupId: String) {
        try {
        clientesRef(groupId)
            .document(id.toString())
            .delete()
            .await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}