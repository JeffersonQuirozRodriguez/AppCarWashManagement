package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.*
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServicioDAO {

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServicio(servicio: ServicioEntity): Long

    // UPDATE
    @Update
    suspend fun updateServicio(servicio: ServicioEntity)

    // DELETE
    @Delete
    suspend fun deleteServicio(servicio: ServicioEntity)

    // GET ALL
    @Query("SELECT * FROM servicios ORDER BY nombre ASC")
    fun getAllServicios(): Flow<List<ServicioEntity>>

    // GET ACTIVE
    @Query("SELECT * FROM servicios WHERE activo = 1 ORDER BY nombre ASC")
    fun getActiveServicios(): Flow<List<ServicioEntity>>

    // GET BY ID
    @Query("SELECT * FROM servicios WHERE id = :id LIMIT 1")
    fun getServicioById(id: Int): Flow<ServicioEntity>
}
