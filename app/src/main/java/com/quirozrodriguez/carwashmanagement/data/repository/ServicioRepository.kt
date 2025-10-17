package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.ServicioDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseServicioService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ServicioRepository(
    private val servicioDao: ServicioDAO,
    private val firebaseService: FirebaseServicioService
) {
    fun getAllServicios(): Flow<List<ServicioEntity>> = servicioDao.getAllServicios()

    fun getActiveServicios(): Flow<List<ServicioEntity>> = servicioDao.getActiveServicios()

    suspend fun addServicio(servicio: ServicioEntity) {
        withContext(Dispatchers.IO) {
            servicioDao.insertServicio(servicio)
            syncToFirebase(servicio)
        }
    }

    suspend fun updateServicio(servicio: ServicioEntity) {
        withContext(Dispatchers.IO) {
            servicioDao.updateServicio(servicio)
            syncToFirebase(servicio)
        }
    }

    suspend fun deleteServicio(servicio: ServicioEntity) {
        withContext(Dispatchers.IO) {
            servicioDao.deleteServicio(servicio)
            try {
                firebaseService.deleteServicio(servicio.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncToFirebase(servicio: ServicioEntity) {
        try {
            firebaseService.uploadServicio(servicio)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncAllFromFirebase() {
        withContext(Dispatchers.IO) {
            try {
                val serviciosFirebase = firebaseService.getAllServicios()
                serviciosFirebase.forEach { servicioDao.insertServicio(it) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}