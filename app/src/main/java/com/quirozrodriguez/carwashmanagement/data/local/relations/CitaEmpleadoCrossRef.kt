package com.quirozrodriguez.carwashmanagement.data.local.relations

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity

@Entity(
    tableName = "cita_empleado_cross_ref",
    primaryKeys = ["citaId", "empleadoId"],
    foreignKeys = [
        ForeignKey(
            entity = CitaEntity::class,
            parentColumns = ["id"],
            childColumns = ["citaId"],
            onDelete = ForeignKey.Companion.CASCADE
        ),
        ForeignKey(
            entity = EmpleadoEntity::class,
            parentColumns = ["id"],
            childColumns = ["empleadoId"],
            onDelete = ForeignKey.Companion.CASCADE
        )
    ],
    indices = [Index("citaId"), Index("empleadoId")]
)
data class CitaEmpleadoCrossRef(
    val citaId: Int,
    val empleadoId: Int
)