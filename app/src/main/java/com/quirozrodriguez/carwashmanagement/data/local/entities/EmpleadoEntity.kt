package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
//Uso futuro: asignar quién atendió un lavado, manejar turnos, etc.
@Entity(tableName = "empleados")
data class EmpleadoEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val dni: String?,
    val telefono: String?,
    val rol: String = "Lavador",  // o "Administrador"
    val activo: Boolean = true
)