package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehiculos",
    foreignKeys = [
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("clienteId"), Index("placa", unique = true)]
)
data class VehiculoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val clienteId: Int? = null,
    val placa: String,
    val tipoVehiculo: String,
    val fechaUltimoServicio: String? = null
)