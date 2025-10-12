package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCliente(cliente: ClienteEntity): Long

    @Update
    suspend fun updateCliente(cliente: ClienteEntity)  // ← Agregado

    @Query("SELECT * FROM clientes ORDER BY nombre ASC")
    fun getAllClientes(): Flow<List<ClienteEntity>>

    @Query("SELECT * FROM clientes WHERE id = :id")
    fun getClienteById(id: Int): Flow<ClienteEntity>

    @Transaction
    @Query("SELECT * FROM clientes WHERE id = :id")
    fun getClienteConCitas(id: Int): Flow<ClienteConCitas>

    @Query("SELECT * FROM clientes WHERE placa LIKE '%' || :placa || '%'")
    fun searchClienteByPlaca(placa: String): Flow<List<ClienteEntity>>

    @Delete
    suspend fun deleteCliente(cliente: ClienteEntity)
}