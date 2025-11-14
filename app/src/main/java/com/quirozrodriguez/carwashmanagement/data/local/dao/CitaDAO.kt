package com.quirozrodriguez.carwashmanagement.data.local.dao

import android.adservices.adid.AdId
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConCliente
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConDetalles
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConVehiculoYCliente
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConEmpleados
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaEmpleadoCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDAO {

    // 🔹 Insertar o actualizar una cita
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCita(cita: CitaEntity): Long

    // 🔹 Obtener todas las citas del grupo
    @Query("SELECT * FROM citas WHERE groupId = :groupId")
    fun getAllCitas(groupId: String): Flow<List<CitaEntity>>

    // 🔹 Obtener citas tipo "Walk-in" del grupo
    @Query("SELECT * FROM citas WHERE isWalkIn = 1 AND groupId = :groupId")
    fun getWalkInCitas(groupId: String): Flow<List<CitaEntity>>

    // 🔹 Obtener citas agendadas del grupo
    @Query("SELECT * FROM citas WHERE isWalkIn = 0 AND groupId = :groupId")
    fun getAgendadas(groupId: String): Flow<List<CitaEntity>>

    // 🔹 Citas de un cliente específico (por grupo)
    @Query("SELECT * FROM citas WHERE clienteId = :clienteId AND groupId = :groupId")
    fun getCitasByCliente(clienteId: Int, groupId: String): Flow<List<CitaEntity>>

    // 🔹 Citas con cliente (por grupo)
    @Transaction
    @Query("SELECT * FROM citas WHERE groupId = :groupId")
    fun getAllCitasConClientes(groupId: String): Flow<List<CitaConCliente>>

    // 🔹 Citas con todos los detalles (por grupo)
    @Transaction
    @Query("SELECT * FROM citas WHERE groupId = :groupId")
    fun obtenerCitasConDetalles(groupId: String): Flow<List<CitaConDetalles>>

    // 🔹 Citas con vehículo y cliente (por grupo)
    @Transaction
    @Query("SELECT * FROM citas WHERE groupId = :groupId")
    fun getAllCitasConVehiculoYCliente(groupId: String): Flow<List<CitaConVehiculoYCliente>>

    // 🔹 Actualizar cita
    @Update
    suspend fun updateCita(cita: CitaEntity)

    // 🔹 Eliminar cita
    @Delete
    suspend fun deleteCita(cita: CitaEntity)

    // ---------------------
    // 📊 Estadísticas
    // ---------------------

    @Query("SELECT COUNT(*) FROM citas WHERE estado = 'Completado' AND groupId = :groupId")
    fun getTotalCompletadas(groupId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM citas WHERE estado = 'Pendiente' AND groupId = :groupId")
    fun getTotalPendientes(groupId: String): Flow<Int>

    @Query("SELECT SUM(precioAplicado) FROM citas WHERE estado = 'Completado' AND groupId = :groupId")
    fun getTotalIngresos(groupId: String): Flow<Double?>

    @Query("SELECT COUNT(*) FROM citas WHERE fecha = :hoy AND groupId = :groupId")
    fun getCitasHoy(hoy: String, groupId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM citas WHERE groupId = :groupId")
    fun getTotalCitas(groupId: String): Flow<Int>

    // ---------------------
    // 👥 Relaciones con empleados
    // ---------------------

    // 🔹 Insertar relación entre una cita y un empleado
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCitaEmpleadoCrossRef(crossRef: CitaEmpleadoCrossRef)

    // 🔹 Eliminar relación específica entre cita y empleado
    @Query("DELETE FROM cita_empleado_cross_ref WHERE citaId = :citaId AND empleadoId = :empleadoId")
    suspend fun deleteCitaEmpleado(citaId: Int, empleadoId: Int)

    // 🔹 Obtener una cita con todos sus empleados
    @Transaction
    @Query("SELECT * FROM citas WHERE id = :citaId")
    fun getCitaConEmpleados(citaId: Int): Flow<CitaConEmpleados>

    // 🔹 Obtener una cita con todos los detalles + empleados
    @Transaction
    @Query("SELECT * FROM citas WHERE id = :citaId")
    fun getCitaConDetalles(citaId: Int): Flow<CitaConDetalles>
}