package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.CitaDAO
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConCliente
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConDetalles
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConVehiculoYCliente
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseCitaService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
class CitaRepository(
    private val citaDao: CitaDAO,
    private val firebaseService: FirebaseCitaService
) {
    // 🔹 Consultas básicas
    fun getAllCitas(): Flow<List<CitaEntity>> = citaDao.getAllCitas()

    fun getWalkIns(): Flow<List<CitaEntity>> = citaDao.getWalkInCitas()

    fun getAgendadas(): Flow<List<CitaEntity>> = citaDao.getAgendadas()

    fun getAllCitasConClientes(): Flow<List<CitaConCliente>> = citaDao.getAllCitasConClientes()

    // 🔹 Consultas adicionales del DAO
    fun getCitasByCliente(clienteId: Int): Flow<List<CitaEntity>> =
        citaDao.getCitasByCliente(clienteId)

    fun getAllCitasConVehiculoYCliente(): Flow<List<CitaConVehiculoYCliente>> =
        citaDao.getAllCitasConVehiculoYCliente()

    fun getAllCitasConDetalles(): Flow<List<CitaConDetalles>> =
        citaDao.obtenerCitasConDetalles()
    // CREATE
    suspend fun addCita(cita: CitaEntity) {
        withContext(Dispatchers.IO) {
            val id: Long = citaDao.insertCita(cita)
            val nuevaCita = cita.copy(id = id.toInt())
            syncCitaToFirebase(nuevaCita)
        }
    }


    // UPDATE
    suspend fun updateCita(cita: CitaEntity) {
        withContext(Dispatchers.IO) {
            citaDao.updateCita(cita)
            syncCitaToFirebase(cita)
        }
    }

    // DELETE
    suspend fun deleteCita(cita: CitaEntity) {
        withContext(Dispatchers.IO) {
            citaDao.deleteCita(cita)
            try {
                firebaseService.deleteCita(cita.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Sincroniza una cita individual con Firebase
    private suspend fun syncCitaToFirebase(cita: CitaEntity) {
        try {
            firebaseService.uploadCita(cita)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // 📊 Funciones estadísticas
    fun getTotalCitas(): Flow<Int> = citaDao.getTotalCitas()

    fun getCitasHoy(hoy: String): Flow<Int> = citaDao.getCitasHoy(hoy)

    fun getTotalCompletadas(): Flow<Int> = citaDao.getTotalCompletadas()

    fun getTotalPendientes(): Flow<Int> = citaDao.getTotalPendientes()

    fun getTotalIngresos(): Flow<Double?> = citaDao.getTotalIngresos()
    // Descarga todas las citas desde Firebase y las guarda localmente
    suspend fun syncAllToFirebase() {
        withContext(Dispatchers.IO) {
            try {
                val citasFirebase = firebaseService.getAllCitas()
                citasFirebase.forEach { citaDao.insertCita(it) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}