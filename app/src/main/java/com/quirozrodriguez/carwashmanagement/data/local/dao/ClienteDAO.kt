package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.quirozrodriguez.carwashmanagement.data.local.relations.ClienteConCitasYVehiculos
import com.quirozrodriguez.carwashmanagement.data.local.relations.ClienteConVehiculos
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity

import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDAO {
    // 🔹 Insertar cliente
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCliente(cliente: ClienteEntity): Long

    // 🔹 Actualizar cliente
    @Update
    suspend fun updateCliente(cliente: ClienteEntity)

    // 🔹 Obtener todos los clientes de un grupo
    @Query("SELECT * FROM clientes WHERE groupId = :groupId ORDER BY nombre ASC")
    fun getAllClientes(groupId: String): Flow<List<ClienteEntity>>

    //ACTUALIZACIÓN IMPORTANTE, AHORA SE AGREGÓ GROUP A LOS PARAMETROS
    // 🔹 Obtener cliente por id (si pertenece al grupo)
    @Query("""
        SELECT * FROM clientes 
        WHERE id = :id AND groupId = :groupId
    """)
    fun getClienteById(id: Int, groupId: String): Flow<ClienteEntity?>

    // 🔹 Cliente con citas y vehículos
    @Transaction
    @Query("""
        SELECT * FROM clientes 
        WHERE id = :id AND groupId = :groupId
    """)
    fun getClienteConCitasYVehiculos(id: Int, groupId: String): Flow<ClienteConCitasYVehiculos?>

    // 🔹 Cliente con vehículos
    @Transaction
    @Query("""
        SELECT * FROM clientes 
        WHERE id = :clienteId AND groupId = :groupId
    """)
    fun getClienteConVehiculos(clienteId: Int, groupId: String): Flow<ClienteConVehiculos?>
    @Delete
    suspend fun deleteCliente(cliente: ClienteEntity)
}