package com.quirozrodriguez.carwashmanagement.data.remote
import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.CategoriaEntity
import kotlinx.coroutines.tasks.await

class FirebaseCategoriaService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val categoriasRef = db.collection("categorias")

    suspend fun uploadCategoria(categoria: CategoriaEntity) {
        try {
            val docRef = if (categoria.id != 0) categoria.id.toString() else categoriasRef.document().id
            categoriasRef.document(docRef).set(categoria).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun getAllCategorias(): List<CategoriaEntity> {
        return try {
            val snapshot = categoriasRef.get().await()
            snapshot.toObjects(CategoriaEntity::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun deleteCategoria(categoriaId: Int) {
        try {
            categoriasRef.document(categoriaId.toString()).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}