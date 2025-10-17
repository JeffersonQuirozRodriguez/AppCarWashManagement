package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation

data class CitaConDetalles(
    @Embedded val cita: CitaEntity,

    @Relation(
        parentColumn = "clienteId",
        entityColumn = "id"
    )
    val cliente: ClienteEntity?,

    @Relation(
        parentColumn = "vehiculoId",
        entityColumn = "id"
    )
    val vehiculo: VehiculoEntity?,

    @Relation(
        parentColumn = "servicioId",
        entityColumn = "id"
    )
    val servicio: ServicioEntity?,

    @Relation(
        parentColumn = "empleadoId",
        entityColumn = "id"
    )
    val empleado: EmpleadoEntity?
)