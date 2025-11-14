package com.quirozrodriguez.carwashmanagement.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.VehiculoEntity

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