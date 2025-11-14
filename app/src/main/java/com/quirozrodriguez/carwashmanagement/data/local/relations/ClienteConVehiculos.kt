package com.quirozrodriguez.carwashmanagement.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.VehiculoEntity

data class ClienteConVehiculos(
    @Embedded val cliente: ClienteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "clienteId"
    )
    val vehiculos: List<VehiculoEntity>
)