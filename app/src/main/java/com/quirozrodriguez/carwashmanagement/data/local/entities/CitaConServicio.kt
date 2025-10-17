package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation

data class CitaConServicio(
    @Embedded val cita: CitaEntity,
    @Relation(
        parentColumn = "servicioId",
        entityColumn = "id"
    )
    val servicio: ServicioEntity?
)

data class CitaCompleta(
    @Embedded val cita: CitaEntity,
    @Relation(parentColumn = "servicioId", entityColumn = "id")
    val servicio: ServicioEntity?,
    @Relation(parentColumn = "vehiculoId", entityColumn = "id")
    val vehiculo: VehiculoEntity?,
    @Relation(parentColumn = "clienteId", entityColumn = "id")
    val cliente: ClienteEntity?
)