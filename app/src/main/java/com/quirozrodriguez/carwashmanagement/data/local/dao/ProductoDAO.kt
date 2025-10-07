package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducto(producto: ProductoEntity)

    @Query("SELECT * FROM productos")
    fun getAllProducto(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE id = :id ")
    fun getProductoById(id: Int): Flow<ProductoEntity>

    @Query("SELECT * FROM productos WHERE cantidad <=stockMinimo")
    fun getProductosBajoStock(): Flow<List<ProductoEntity>>

    @Update
    suspend fun updateProducto(producto: ProductoEntity)

    @Delete
    suspend fun deleteProducto(producto: ProductoEntity)
}