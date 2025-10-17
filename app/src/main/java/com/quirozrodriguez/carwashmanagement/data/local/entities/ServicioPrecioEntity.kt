package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "servicio_precios",
    foreignKeys = [
        ForeignKey(
            entity = ServicioEntity::class,
            parentColumns = ["id"],
            childColumns = ["servicioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("servicioId"), Index("tipoVehiculo")]
)
data class ServicioPrecioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val servicioId: Int,
    val tipoVehiculo: String,  // Auto, Camioneta, Bus…
    val precio: Double
)