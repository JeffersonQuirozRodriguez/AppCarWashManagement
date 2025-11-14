package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.SessionManager
import com.quirozrodriguez.carwashmanagement.data.local.dao.ClienteDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseClienteService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ClienteRepository(
    private val clienteDao: ClienteDAO,
    private val firebaseService: FirebaseClienteService,
    private val sessionManager: SessionManager // ⬅ de aquí sacas el groupId actual
) {
    private fun currentGroupId(): String = sessionManager.getCurrentGroupId()

    //READ
    fun getAllClientes(): Flow<List<ClienteEntity>> {
        return clienteDao.getAllClientes(currentGroupId())
    }//TAmbien podría ser :     fun getAllClientes(): Flow<List<ClienteEntity>> = clienteDao.getAllClientes()

    fun getClienteById(id: Int): Flow<ClienteEntity?> {
        return clienteDao.getClienteById(id, currentGroupId())
    }

    fun getClienteConVehiculos(id: Int) =
        clienteDao.getClienteConVehiculos(id, currentGroupId())

    fun getClienteConCitasYVehiculos(id: Int) =
        clienteDao.getClienteConCitasYVehiculos(id, currentGroupId())

    // CREATE
    suspend fun addCliente(cliente: ClienteEntity): Long {
        return withContext(Dispatchers.IO) {

            val clienteConGrupo = cliente.copy(
                groupId = currentGroupId(),
                updatedAt = System.currentTimeMillis(),
                isSynced = false,
                opType = "CREATE"
            )

            val id = clienteDao.insertCliente(clienteConGrupo)

            syncClienteToFirebase(clienteConGrupo.copy(id = id.toInt()))

            id
        }
    }

    // UPDATE
    suspend fun updateCliente(cliente: ClienteEntity) {
        withContext(Dispatchers.IO) {
            val clienteActualizado = cliente.copy(
                groupId = currentGroupId(),
                updatedAt = System.currentTimeMillis(),
                isSynced = false,
                opType = "UPDATE"
            )

            clienteDao.updateCliente(clienteActualizado)
            syncClienteToFirebase(clienteActualizado)
        }
    }

    // DELETE
    suspend fun deleteCliente(cliente: ClienteEntity) {
        withContext(Dispatchers.IO) {

            val clienteEliminado = cliente.copy(
                deletedAt = System.currentTimeMillis(),
                opType = "DELETE",
                groupId = currentGroupId()
            )

            clienteDao.deleteCliente(clienteEliminado)

            firebaseService.deleteCliente(clienteEliminado.id, currentGroupId())
        }
    }

    // Sincroniza un cliente individual con Firebase
    private suspend fun syncClienteToFirebase(cliente: ClienteEntity) {
        try {
            firebaseService.uploadCliente(cliente)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Descarga todos los clientes desde Firebase y los guarda localmente
    /*suspend fun syncAllToFirebase() {
        withContext(Dispatchers.IO) {
            try {
                val clientesFirebase = firebaseService.getAllClientes()
                clientesFirebase.forEach { clienteDao.insertCliente(it) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

     */
}



