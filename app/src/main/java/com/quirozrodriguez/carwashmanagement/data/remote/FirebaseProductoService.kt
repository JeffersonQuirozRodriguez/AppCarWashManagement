package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import kotlinx.coroutines.tasks.await

class FirebaseProductoService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val productosRef = db.collection("productos")

    suspend fun uploadProducto(producto: ProductoEntity){
        val docRef = if (producto.id != 0) producto.id.toString() else productosRef.document().id
        productosRef.document(docRef).set(producto).await()
    }

    suspend fun getAllProductos(): List<ProductoEntity> {
        val snapshot = productosRef.get().await()
        return snapshot.toObjects(ProductoEntity::class.java)
    }

}