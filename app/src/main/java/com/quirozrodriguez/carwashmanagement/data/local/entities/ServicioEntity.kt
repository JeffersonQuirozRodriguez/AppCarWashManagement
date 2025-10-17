package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "servicios")
data class ServicioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,                  // Lavado, Encerado, Aspirado, etc.
    val descripcion: String? = null,
    val tipoServicio: String = "Básico", // Básico, Premium, Full, etc.
    val duracionMinutos: Int = 30,       // Tiempo estimado
    val activo: Boolean = true           // Ocultar/mostrar en catálogo
)