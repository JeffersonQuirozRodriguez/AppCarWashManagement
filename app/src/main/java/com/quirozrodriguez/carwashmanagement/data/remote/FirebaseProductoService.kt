package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import kotlinx.coroutines.tasks.await

class FirebaseProductoService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val productosRef = db.collection("productos")

    // CREATE o UPDATE (usa el mismo método)
    suspend fun uploadProducto(producto: ProductoEntity) {
        try {
            val docRef = if (producto.id != 0) producto.id.toString() else productosRef.document().id
            productosRef.document(docRef).set(producto).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // READ (todos los productos)
    suspend fun getAllProductos(): List<ProductoEntity> {
        return try {
            val snapshot = productosRef.get().await()
            snapshot.toObjects(ProductoEntity::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // DELETE
    suspend fun deleteProducto(productoId: Int) {
        try {
            productosRef.document(productoId.toString()).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}