package com.quirozrodriguez.carwashmanagement.data.local.entities
//obtener todas las citas asociadas a un cliente directamente desde el cliente,
import androidx.room.Embedded
import androidx.room.Relation

data class ClienteConCitasYVehiculos(
    @Embedded val cliente: ClienteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "clienteId"
    )
    val vehiculos: List<VehiculoEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "clienteId"
    )
    val citas: List<CitaEntity>
)