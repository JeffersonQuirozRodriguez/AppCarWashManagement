package com.quirozrodriguez.carwashmanagement.data.local.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
//consultas que devuelven solo citas + empleados, sin cliente/vehículo
data class CitaConEmpleados(
    @Embedded val cita: CitaEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(CitaEmpleadoCrossRef::class)
    )
    val empleados: List<EmpleadoEntity>
)