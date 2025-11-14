package com.quirozrodriguez.carwashmanagement.data.local.dao

import androidx.room.*
import com.quirozrodriguez.carwashmanagement.data.local.entities.GroupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GroupEntity)

    @Update
    suspend fun updateGroup(group: GroupEntity)

    @Delete
    suspend fun deleteGroup(group: GroupEntity)

    @Query("SELECT * FROM `groups` WHERE groupId = :groupId LIMIT 1")
    suspend fun getGroupById(groupId: String): GroupEntity?

    @Query("SELECT * FROM `groups`")
    fun getAllGroups(): Flow<List<GroupEntity>>

    // 🔹 Obtener el grupo actual del usuario
    @Query("SELECT * FROM `groups` WHERE groupId = :currentGroupId LIMIT 1")
    fun getCurrentGroup(currentGroupId: String): Flow<GroupEntity>

    // 🔹 Obtener el código de invitación (para compartir)
    @Query("SELECT codigoInvitacion FROM `groups` WHERE groupId = :groupId")
    suspend fun getCodigoInvitacion(groupId: String): String?

    // 🔹 Actualizar solo el campo de sincronización
    @Query("UPDATE `groups` SET isSynced = :isSynced WHERE groupId = :groupId")
    suspend fun updateSyncStatus(groupId: String, isSynced: Boolean)
}
