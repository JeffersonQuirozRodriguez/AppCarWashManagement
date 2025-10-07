package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
//📌 Uso: mostrar inventario, alertas cuando stock < stockMinimo.
@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val cantidad: Int,
    val unidad: String,          // "L", "unidades", etc.
    val stockMinimo: Int = 5,
    val precioCompra: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis()
)
