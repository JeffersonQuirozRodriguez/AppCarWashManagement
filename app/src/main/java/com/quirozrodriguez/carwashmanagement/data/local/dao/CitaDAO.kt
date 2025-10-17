package com.quirozrodriguez.carwashmanagement.data.local.dao

import android.adservices.adid.AdId
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaConCliente
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaConDetalles
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaConVehiculoYCliente
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCita(cita: CitaEntity): Long

    @Query("SELECT * FROM citas")
    fun getAllCitas(): Flow<List<CitaEntity>>

    @Query("SELECT * FROM citas WHERE isWalkIn = 1")
    fun getWalkInCitas(): Flow<List<CitaEntity>>

    @Query("SELECT * FROM citas WHERE isWalkIn = 0")
    fun getAgendadas(): Flow<List<CitaEntity>>

    @Query("SELECT * FROM citas WHERE clienteId = :clienteId")
    fun getCitasByCliente(clienteId: Int): Flow<List<CitaEntity>>
    @Transaction
    @Query("SELECT * FROM citas")
    fun getAllCitasConClientes(): Flow<List<CitaConCliente>>
    @Update
    suspend fun updateCita(cita: CitaEntity)

    @Transaction
    @Query("SELECT * FROM citas")
    fun obtenerCitasConDetalles(): Flow<List<CitaConDetalles>>
    @Transaction
    @Query("SELECT * FROM citas")
    fun getAllCitasConVehiculoYCliente(): Flow<List<CitaConVehiculoYCliente>>

    @Delete
    suspend fun deleteCita(cita: CitaEntity)
}