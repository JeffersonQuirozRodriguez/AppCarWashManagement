package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.quirozrodriguez.carwashmanagement.data.local.enumclass.EstadoCita

@Entity(
    tableName = "citas",
    foreignKeys = [
        ForeignKey(entity = ClienteEntity::class, parentColumns = ["id"], childColumns = ["clienteId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = VehiculoEntity::class, parentColumns = ["id"], childColumns = ["vehiculoId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = ServicioEntity::class, parentColumns = ["id"], childColumns = ["servicioId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("clienteId"), Index("vehiculoId"), Index("servicioId")]
)
data class CitaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clienteId: Int? = null,
    val vehiculoId: Int? = null,
    val servicioId: Int? = null,
    //NUEVO 10 de noviembre:
    // 🔹 Referencias remotas
    val clienteFirebaseId: String? = null,
    val vehiculoFirebaseId: String? = null,
    val servicioFirebaseId: String? = null,

    val idFirebase: String? = null,    // 🔹 ID único compartido entre Firebase y Room
    //__________________________
    val precioAplicado: Double? = null,
    val fecha: String,
    val hora: String,
    val estado: EstadoCita,
    val isWalkIn: Boolean = false,
    val observaciones: String? = null,
    val uploaded: Boolean = false,
    val placaManual: String? = null,
    val tipoVehiculoManual: String? = null,
    //NUEVO 10 de noviembre:
    val updatedAt: Long = System.currentTimeMillis(), // 🔹 Última modificación local
    val isSynced: Boolean = false,      // 🔹 Indica si ya se subió a Firebase
    val deletedAt: Long? = null,    // 🔹 Soft delete
    val opType: String? = null,  // 🔹 CREATE / UPDATE / DELETE (para cola de operaciones)
    val groupId: String // 🔹 Para compartir datos del mismo grupo
    //__________________________
)
//Si el cliente llama y reservan → isWalkIn = false.
//Si vino sin cita → isWalkIn = true.
//Guarda vínculo con cliente para historial.


