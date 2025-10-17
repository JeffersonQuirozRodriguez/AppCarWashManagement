package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.*
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioPrecioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServicioPrecioDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrecio(precio: ServicioPrecioEntity): Long

    @Update
    suspend fun updatePrecio(precio: ServicioPrecioEntity)

    @Delete
    suspend fun deletePrecio(precio: ServicioPrecioEntity)

    @Query("SELECT * FROM servicio_precios WHERE servicioId = :servicioId")
    fun getPreciosByServicio(servicioId: Int): Flow<List<ServicioPrecioEntity>>

    @Query("SELECT * FROM servicio_precios WHERE servicioId = :servicioId AND tipoVehiculo = :tipoVehiculo LIMIT 1")
    suspend fun getPrecioPorTipo(servicioId: Int, tipoVehiculo: String): ServicioPrecioEntity?

    @Query("SELECT * FROM servicio_precios")
    fun getAllPrecios(): Flow<List<ServicioPrecioEntity>>
}