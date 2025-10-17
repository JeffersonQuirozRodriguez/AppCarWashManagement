package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.ServicioPrecioDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioPrecioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ServicioPrecioRepository(
    private val precioDao: ServicioPrecioDAO
) {
    fun getAllPrecios(): Flow<List<ServicioPrecioEntity>> = precioDao.getAllPrecios()

    fun getPreciosByServicio(servicioId: Int): Flow<List<ServicioPrecioEntity>> =
        precioDao.getPreciosByServicio(servicioId)

    suspend fun getPrecioPorTipo(servicioId: Int, tipoVehiculo: String): ServicioPrecioEntity? =
        precioDao.getPrecioPorTipo(servicioId, tipoVehiculo)

    suspend fun addPrecio(precio: ServicioPrecioEntity) {
        withContext(Dispatchers.IO) {
            precioDao.insertPrecio(precio)
        }
    }

    suspend fun updatePrecio(precio: ServicioPrecioEntity) {
        withContext(Dispatchers.IO) {
            precioDao.updatePrecio(precio)
        }
    }

    suspend fun deletePrecio(precio: ServicioPrecioEntity) {
        withContext(Dispatchers.IO) {
            precioDao.deletePrecio(precio)
        }
    }
}