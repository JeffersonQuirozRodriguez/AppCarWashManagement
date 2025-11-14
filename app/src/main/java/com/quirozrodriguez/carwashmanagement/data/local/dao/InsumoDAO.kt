package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.quirozrodriguez.carwashmanagement.data.local.entities.InsumoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InsumoDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInsumo(insumo: InsumoEntity)

    @Query("SELECT * FROM insumos")
    fun getAllInsumos(): Flow<List<InsumoEntity>>

    @Query("SELECT * FROM insumos WHERE id = :id")
    fun getInsumoById(id: Int): Flow<InsumoEntity>

    @Query("SELECT * FROM insumos WHERE cantidad <= stockMinimo")
    fun getInsumosBajoStock(): Flow<List<InsumoEntity>>

    @Update
    suspend fun updateInsumo(insumo: InsumoEntity)

    @Delete
    suspend fun deleteInsumo(insumo: InsumoEntity)
}