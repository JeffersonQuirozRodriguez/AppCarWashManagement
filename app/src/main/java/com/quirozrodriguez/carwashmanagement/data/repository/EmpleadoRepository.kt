package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.EmpleadoDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseEmpleadoService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class EmpleadoRepository(
    private val empleadoDao: EmpleadoDAO,
    private val firebaseService: FirebaseEmpleadoService
) {
    fun getAllEmpleados(): Flow<List<EmpleadoEntity>> = empleadoDao.getAllEmpleados()

    suspend fun insertEmpleado(empleado: EmpleadoEntity) {
        withContext(Dispatchers.IO) {
            empleadoDao.insertEmpleado(empleado)
            try {
                firebaseService.uploadEmpleado(empleado)
            } catch (e: Exception) {
                e.printStackTrace() // puedes mostrar un mensaje en UI si falla
            }
        }
    }
    suspend fun updateEmpleado(empleado: EmpleadoEntity) {
        withContext(Dispatchers.IO) {
            empleadoDao.updateEmpleado(empleado)
            try {
                firebaseService.uploadEmpleado(empleado)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun deleteEmpleado(empleado: EmpleadoEntity) {
        withContext(Dispatchers.IO) {
            empleadoDao.deleteEmpleado(empleado)
            try {
                firebaseService.deleteEmpleado(empleado.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun syncAllToFirebase() {
        withContext(Dispatchers.IO) {
            val empleados = firebaseService.getAllEmpleados()
            empleados.forEach { firebaseEmpleado ->
                empleadoDao.insertEmpleado(firebaseEmpleado)
            }
        }
    }
}