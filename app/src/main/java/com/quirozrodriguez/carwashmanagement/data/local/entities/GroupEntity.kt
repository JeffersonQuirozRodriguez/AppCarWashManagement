package com.quirozrodriguez.carwashmanagement.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey
    val groupId: String,                     // 🔑 ID único del grupo (también en Firebase)
    val idFirebase: String? = null,          // 🔹 En caso de que uses otro ID remoto, aunque suele ser igual a groupId

    // Información principal
    val name: String,
    val createdBy: String,                   // UID del creador
    val createdAt: Long = System.currentTimeMillis(),

    // Campos opcionales / temporales
    val codigoInvitacion: String? = null,    // Código para invitar usuarios
    val meta: String? = null,                // Datos adicionales (meta del negocio, descripción, etc.)

    // Sincronización
    val updatedAt: Long = System.currentTimeMillis(),  // 🔹 Última modificación local o remota
    val isSynced: Boolean = false,                     // 🔹 Si ya fue sincronizado con Firebase
    val deletedAt: Long? = null,                       // 🔹 Soft delete (para baja lógica)
    val opType: String? = null,                        // 🔹 CREATE / UPDATE / DELETE
    val lastSyncedAt: Long = 0                         // 🔹 Última sincronización de subcolecciones
)
