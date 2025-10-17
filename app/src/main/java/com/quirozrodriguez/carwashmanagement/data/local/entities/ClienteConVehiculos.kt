package com.quirozrodriguez.carwashmanagement.data.local.entities


import androidx.room.Embedded
import androidx.room.Relation

data class ClienteConVehiculos(
    @Embedded val cliente: ClienteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "clienteId"
    )
    val vehiculos: List<VehiculoEntity>
)