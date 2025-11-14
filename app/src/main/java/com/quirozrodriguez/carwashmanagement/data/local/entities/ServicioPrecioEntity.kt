package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.quirozrodriguez.carwashmanagement.data.local.enumclass.TipoVehiculo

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
    //NUEVO 10 de noviembre:
    val idFirebase: String? = null,    // 🔹 ID único compartido entre Firebase y Room
    //__________________________
    val tipoVehiculo: TipoVehiculo,  // Auto, Camioneta, Bus…
    val precio: Double,
    //NUEVO 10 de noviembre:
    val updatedAt: Long = System.currentTimeMillis(), // 🔹 Última modificación local
    val isSynced: Boolean = false,      // 🔹 Indica si ya se subió a Firebase
    val opType: String? = null,  // 🔹 CREATE / UPDATE / DELETE (para cola de operaciones)
    val groupId: String // 🔹 Para compartir datos del mismo grupo
    //__________________________
)