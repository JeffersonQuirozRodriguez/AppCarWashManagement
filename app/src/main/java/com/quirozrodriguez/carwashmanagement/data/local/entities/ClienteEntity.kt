package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clientes")
data class ClienteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String?,
    val telefono: String?,
    val fechaUltimoServicio: String? = null,
    val email: String? = null,       // nuevo campo opcional
    val direccion: String? = null    // nuevo campo opcional
)
//al registrar una cita o atención rápida, se vincula el cliente por clienteId.
//También permite mostrar “clientes frecuentes”.