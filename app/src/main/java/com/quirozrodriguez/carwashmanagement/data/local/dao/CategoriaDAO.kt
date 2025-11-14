package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.*
import com.quirozrodriguez.carwashmanagement.data.local.entities.CategoriaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoria(categoria: CategoriaEntity)

    @Query("SELECT * FROM categorias WHERE groupId = :groupId")
    fun getAllCategorias(groupId: String): Flow<List<CategoriaEntity>>

    @Query("SELECT * FROM categorias WHERE id = :id")
    fun getCategoriaById(id: Int): Flow<CategoriaEntity>

    @Update
    suspend fun updateCategoria(categoria: CategoriaEntity)

    @Delete
    suspend fun deleteCategoria(categoria: CategoriaEntity)
}