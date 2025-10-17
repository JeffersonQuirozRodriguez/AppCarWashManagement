package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.*
import com.quirozrodriguez.carwashmanagement.data.local.entities.VehiculoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehiculoDAO {

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehiculo(vehiculo: VehiculoEntity): Long

    // UPDATE
    @Update
    suspend fun updateVehiculo(vehiculo: VehiculoEntity)

    // DELETE
    @Delete
    suspend fun deleteVehiculo(vehiculo: VehiculoEntity)

    // GET ALL
    @Query("SELECT * FROM vehiculos ORDER BY placa ASC")
    fun getAllVehiculos(): Flow<List<VehiculoEntity>>

    // GET BY ID
    @Query("SELECT * FROM vehiculos WHERE id = :id")
    fun getVehiculoById(id: Int): Flow<VehiculoEntity>

    // SEARCH BY PLACA
    @Query("SELECT * FROM vehiculos WHERE placa = :placa LIMIT 1")
    suspend fun getVehiculoByPlaca(placa: String): VehiculoEntity?

    // VEHÍCULOS DE UN CLIENTE
    @Query("SELECT * FROM vehiculos WHERE clienteId = :clienteId")
    fun getVehiculosByCliente(clienteId: Int): Flow<List<VehiculoEntity>>
}