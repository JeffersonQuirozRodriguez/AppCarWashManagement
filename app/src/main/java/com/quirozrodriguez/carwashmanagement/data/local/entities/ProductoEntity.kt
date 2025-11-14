package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.quirozrodriguez.carwashmanagement.data.local.enumclass.UnidadMedida

//📌 Uso: mostrar inventario, alertas cuando stock < stockMinimo.
@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    //NUEVO 10 de noviembre:
    val idFirebase: String? = null,    // 🔹 ID único compartido entre Firebase y Room
    //__________________________
    val nombre: String,
    val precioVenta: Double,
    val categoriaId: Int?,
    //NUEVO 10 de noviembre:
    val updatedAt: Long = System.currentTimeMillis(), // 🔹 Última modificación local
    val isSynced: Boolean = false,      // 🔹 Indica si ya se subió a Firebase
    val deletedAt: Long? = null,    // 🔹 Soft delete
    val opType: String? = null,  // 🔹 CREATE / UPDATE / DELETE (para cola de operaciones)
    val groupId: String // 🔹 Para compartir datos del mismo grupo
    //__________________________
)
