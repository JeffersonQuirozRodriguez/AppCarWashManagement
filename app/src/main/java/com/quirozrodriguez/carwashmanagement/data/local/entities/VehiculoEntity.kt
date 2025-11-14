package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.quirozrodriguez.carwashmanagement.data.local.enumclass.TipoVehiculo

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
    //NUEVO 10 de noviembre:
    val idFirebase: String? = null,    // 🔹 ID único compartido entre Firebase y Room
    //__________________________
    val clienteId: Int? = null,
    val placa: String,
    val tipoVehiculo: TipoVehiculo,
    val fechaUltimoServicio: String? = null,
    //NUEVO 10 de noviembre:
    val updatedAt: Long = System.currentTimeMillis(), // 🔹 Última modificación local
    val isSynced: Boolean = false,      // 🔹 Indica si ya se subió a Firebase
    val deletedAt: Long? = null,    // 🔹 Soft delete
    val opType: String? = null,  // 🔹 CREATE / UPDATE / DELETE (para cola de operaciones)
    val groupId: String // 🔹 Para compartir datos del mismo grupo
    //__________________________
)