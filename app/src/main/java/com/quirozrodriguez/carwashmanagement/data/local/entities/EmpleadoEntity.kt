package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.quirozrodriguez.carwashmanagement.data.local.enumclass.RolUsuario

//Uso futuro: asignar quién atendió un lavado, manejar turnos, etc.
@Entity(tableName = "empleados")
data class EmpleadoEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    //NUEVO 10 de noviembre:
    val idFirebase: String? = null,    // 🔹 ID único compartido entre Firebase y Room
    //__________________________
    val nombre: String,
    val dni: String?,
    val telefono: String?,
    val rol: RolUsuario = RolUsuario.LAVADOR,
    val activo: Boolean = true,
    //NUEVO 10 de noviembre:
    val updatedAt: Long = System.currentTimeMillis(), // 🔹 Última modificación local
    val isSynced: Boolean = false,      // 🔹 Indica si ya se subió a Firebase
    val deletedAt: Long? = null,    // 🔹 Soft delete
    val opType: String? = null,  // 🔹 CREATE / UPDATE / DELETE (para cola de operaciones)
    val groupId: String // 🔹 Para compartir datos del mismo grupo
    //__________________________
)