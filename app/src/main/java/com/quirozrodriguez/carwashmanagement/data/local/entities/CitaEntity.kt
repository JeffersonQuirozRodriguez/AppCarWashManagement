package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "citas",
    foreignKeys = [
        ForeignKey(entity = ClienteEntity::class, parentColumns = ["id"], childColumns = ["clienteId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = VehiculoEntity::class, parentColumns = ["id"], childColumns = ["vehiculoId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = ServicioEntity::class, parentColumns = ["id"], childColumns = ["servicioId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = EmpleadoEntity::class, parentColumns = ["id"], childColumns = ["empleadoId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [ Index("clienteId"), Index("vehiculoId"), Index("servicioId"), Index("empleadoId") ]
)
data class CitaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clienteId: Int? = null,
    val vehiculoId: Int? = null,      // cuando se referencia a un VehiculoEntity real
    val servicioId: Int? = null,
    val precioAplicado: Double? = null,
    val fecha: String,
    val hora: String,
    val estado: String = "Pendiente",
    val isWalkIn: Boolean = false,
    val observaciones: String? = null,
    val empleadoId: Int? = null,
    val uploaded: Boolean = false,

    // NUEVOS campos para Walk-In / cuando no queremos crear un VehiculoEntity
    val placaManual: String? = null,
    val tipoVehiculoManual: String? = null
)
///Si el cliente llama y reservan → isWalkIn = false.
//
//Si vino sin cita → isWalkIn = true.
//
//Guarda vínculo con cliente para historial.


