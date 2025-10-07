package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.domain.Empleado
import kotlinx.coroutines.flow.Flow

@Dao
interface EmpleadoDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmpleado(empleado: EmpleadoEntity)

    @Query("SELECt * FROM empleados")
    suspend fun getAllEmpleados(): Flow<List<EmpleadoEntity>>

    @Update
    suspend fun updateEmpleado(empleado: EmpleadoEntity)

    @Delete
    suspend fun deleteEmpleado(empleado: EmpleadoEntity)
}