package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.Embedded
import androidx.room.Relation
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.domain.Cliente

data class ClienteConCitas(
    @Embedded val cliente: ClienteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "clienteId"
    )
    val citas: List<CitaEntity>
)
