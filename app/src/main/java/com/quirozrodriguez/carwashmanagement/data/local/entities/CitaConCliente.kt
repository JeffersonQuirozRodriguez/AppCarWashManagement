package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation

data class CitaConCliente(
    @Embedded val cita: CitaEntity,

    @Relation(
        parentColumn = "clienteId",
        entityColumn = "id"
    )
    val cliente: ClienteEntity?
)
