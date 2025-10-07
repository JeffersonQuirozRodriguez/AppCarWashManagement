package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "citas",
    foreignKeys = [
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("clienteId")])
data class CitaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val clienteId: Int? = null,
    val servicio: String,         // Básico, Premium, Encerado, etc.
    val tipoVehiculo: String,     // auto, combi, bus...
    val precio: Double,
    val fecha: String,            // "2025-10-07"
    val hora: String,             // "14:30"
    val estado: String = "Pendiente", // Pendiente, En Progreso, Completado, Pagado
    val isWalkIn: Boolean = false, // true si vino sin cita
    val observaciones: String? = null,
    val empleadoId: Int? = null,  // si lo agregas luego
    val uploaded: Boolean = false
)
///Si el cliente llama y reservan → isWalkIn = false.
//
//Si vino sin cita → isWalkIn = true.
//
//Guarda vínculo con cliente para historial.