package com.quirozrodriguez.carwashmanagement.data.local.entities


import androidx.room.Embedded
import androidx.room.Relation

data class CitaConVehiculoYCliente(
    @Embedded val cita: CitaEntity,

    @Relation(
        parentColumn = "vehiculoId",
        entityColumn = "id"
    )
    val vehiculo: VehiculoEntity?,

    @Relation(
        parentColumn = "clienteId",
        entityColumn = "id"
    )
    val cliente: ClienteEntity?
)