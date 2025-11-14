package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.ProductoDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseProductoService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ProductoRepository(
    private val productoDao: ProductoDAO,
    private val firebaseService: FirebaseProductoService
) {
    fun getAllProductos(): Flow<List<ProductoEntity>> {
        return productoDao.getAllProductos()
    }

    suspend fun addProducto(producto: ProductoEntity) {
        productoDao.insertProducto(producto)
        syncProductoToFirebase(producto)
    }
    suspend fun updateProducto(producto: ProductoEntity) {
        withContext(Dispatchers.IO) {
            productoDao.updateProducto(producto)
            try {
                firebaseService.uploadProducto(producto)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun deleteProducto(producto: ProductoEntity) {
        withContext(Dispatchers.IO) {
            productoDao.deleteProducto(producto)
            try {
                firebaseService.deleteProducto(producto.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    private suspend fun syncProductoToFirebase(producto: ProductoEntity) {
        withContext(Dispatchers.IO) {
            try {
                firebaseService.uploadProducto(producto)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}