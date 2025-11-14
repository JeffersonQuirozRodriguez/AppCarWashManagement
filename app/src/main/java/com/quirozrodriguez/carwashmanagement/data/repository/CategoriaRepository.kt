package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.CategoriaDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.CategoriaEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseCategoriaService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CategoriaRepository(
    private val categoriaDao: CategoriaDAO,
    private val firebaseService: FirebaseCategoriaService
) {
    fun getAllCategorias(): Flow<List<CategoriaEntity>> {
        return categoriaDao.getAllCategorias()
    }

    suspend fun addCategoria(categoria: CategoriaEntity) {
        categoriaDao.insertCategoria(categoria)
        syncCategoriaToFirebase(categoria)
    }

    suspend fun updateCategoria(categoria: CategoriaEntity) {
        withContext(Dispatchers.IO) {
            categoriaDao.updateCategoria(categoria)
            try {
                firebaseService.uploadCategoria(categoria)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun deleteCategoria(categoria: CategoriaEntity) {
        withContext(Dispatchers.IO) {
            categoriaDao.deleteCategoria(categoria)
            try {
                firebaseService.deleteCategoria(categoria.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncCategoriaToFirebase(categoria: CategoriaEntity) {
        withContext(Dispatchers.IO) {
            try {
                firebaseService.uploadCategoria(categoria)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}