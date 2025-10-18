package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.ClienteDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseClienteService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ClienteRepository(
    private val clienteDao: ClienteDAO,
    private val firebaseService: FirebaseClienteService
) {
    fun getAllClientes(): Flow<List<ClienteEntity>> {
        return clienteDao.getAllClientes()
    }//TAmbien podría ser :     fun getAllClientes(): Flow<List<ClienteEntity>> = clienteDao.getAllClientes()


    // CREATE
    suspend fun addCliente(cliente: ClienteEntity): Long {
        return withContext(Dispatchers.IO) {
            val id = clienteDao.insertCliente(cliente)
            syncClienteToFirebase(cliente.copy(id = id.toInt()))
            id
        }
    }

    // UPDATE
    suspend fun updateCliente(cliente: ClienteEntity) {
        withContext(Dispatchers.IO) {
            clienteDao.updateCliente(cliente)
            syncClienteToFirebase(cliente)
        }
    }

    // DELETE
    suspend fun deleteCliente(cliente: ClienteEntity) {
        withContext(Dispatchers.IO) {
            clienteDao.deleteCliente(cliente)
            try {
                firebaseService.deleteCliente(cliente.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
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
    suspend fun syncAllToFirebase() {
        withContext(Dispatchers.IO) {
            try {
                val clientesFirebase = firebaseService.getAllClientes()
                clientesFirebase.forEach { clienteDao.insertCliente(it) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}



