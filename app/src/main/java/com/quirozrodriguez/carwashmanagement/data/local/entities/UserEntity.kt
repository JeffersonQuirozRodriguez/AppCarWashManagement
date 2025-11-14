package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.quirozrodriguez.carwashmanagement.data.local.enumclass.RolUsuario

@Entity("users")
data class UserEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    //NUEVO 10 de noviembre:
    val firebaseUid: String,
    val lastLoginAt: Long = System.currentTimeMillis(), // 🔹Es como el password
    //__________________________
    val nombre: String,
    val email: String,
    val rol: RolUsuario,
    //NUEVO 10 de noviembre:
    val updatedAt: Long = System.currentTimeMillis(), // 🔹 Última modificación local
    val isSynced: Boolean = false,      // 🔹 Indica si ya se subió a Firebase
    val deletedAt: Long? = null,    // 🔹 Soft delete
    val opType: String? = null,  // 🔹 CREATE / UPDATE / DELETE (para cola de operaciones)
    val groupId: String // 🔹 Para compartir datos del mismo grupo
    //__________________________
)
