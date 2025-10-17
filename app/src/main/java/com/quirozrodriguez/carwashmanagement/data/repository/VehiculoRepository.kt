package com.quirozrodriguez.carwashmanagement.data.repository
import com.quirozrodriguez.carwashmanagement.data.local.dao.VehiculoDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.VehiculoEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseVehiculoService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class VehiculoRepository(
    private val vehiculoDao: VehiculoDAO,
    private val firebaseService: FirebaseVehiculoService
) {
    // Obtener todos los vehículos
    fun getAllVehiculos(): Flow<List<VehiculoEntity>> = vehiculoDao.getAllVehiculos()

    // Obtener vehículos por cliente
    fun getVehiculosByCliente(clienteId: Int): Flow<List<VehiculoEntity>> =
        vehiculoDao.getVehiculosByCliente(clienteId)

    // Buscar vehículo por placa
    suspend fun getVehiculoByPlacaSuspend(placa: String): VehiculoEntity? =
        vehiculoDao.getVehiculoByPlaca(placa)

    // Agregar un nuevo vehículo
    suspend fun addVehiculo(vehiculo: VehiculoEntity) {
        withContext(Dispatchers.IO) {
            vehiculoDao.insertVehiculo(vehiculo)
            syncVehiculoToFirebase(vehiculo)
        }
    }

    // Actualizar un vehículo existente
    suspend fun updateVehiculo(vehiculo: VehiculoEntity) {
        withContext(Dispatchers.IO) {
            vehiculoDao.updateVehiculo(vehiculo)
            syncVehiculoToFirebase(vehiculo)
        }
    }

    // Eliminar un vehículo
    suspend fun deleteVehiculo(vehiculo: VehiculoEntity) {
        withContext(Dispatchers.IO) {
            vehiculoDao.deleteVehiculo(vehiculo)
            try {
                firebaseService.deleteVehiculo(vehiculo.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 🔁 Sincronizar un vehículo individual con Firebase
    private suspend fun syncVehiculoToFirebase(vehiculo: VehiculoEntity) {
        try {
            firebaseService.uploadVehiculo(vehiculo)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // 🔄 Descargar todos los vehículos desde Firebase y guardarlos localmente
    suspend fun syncAllToFirebase() {
        withContext(Dispatchers.IO) {
            try {
                val vehiculosFirebase = firebaseService.getAllVehiculos()
                vehiculosFirebase.forEach { vehiculoDao.insertVehiculo(it) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}