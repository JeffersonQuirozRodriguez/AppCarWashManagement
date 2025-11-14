package com.quirozrodriguez.carwashmanagement.data.local.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.VehiculoEntity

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

    // 🔹 Múltiples empleados asociados a la cita
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = CitaEmpleadoCrossRef::class,
            parentColumn = "citaId",
            entityColumn = "empleadoId"
        )
    )
    val empleados: List<EmpleadoEntity>
)