package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.quirozrodriguez.carwashmanagement.data.local.enumclass.UnidadMedida

@Entity(tableName = "insumos")
data class InsumoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    //NUEVO 10 de noviembre:
    val idFirebase: String? = null,    // 🔹 ID único compartido entre Firebase y Room
    //__________________________
    val nombre: String,
    val cantidad: Int,
    val unidad: UnidadMedida,
    val stockMinimo: Int = 5,
    val precioCompra: Double = 0.0,
    val categoriaId: Int?,
    //NUEVO 10 de noviembre:
    val updatedAt: Long = System.currentTimeMillis(), // 🔹 Última modificación local
    val isSynced: Boolean = false,      // 🔹 Indica si ya se subió a Firebase
    val deletedAt: Long? = null,    // 🔹 Soft delete
    val opType: String? = null,  // 🔹 CREATE / UPDATE / DELETE (para cola de operaciones)
    val groupId: String // 🔹 Para compartir datos del mismo grupo
    //__________________________
)