package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.InsumoDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.InsumoEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseInsumoService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class InsumoRepository(
    private val insumoDao: InsumoDAO,
    private val firebaseService: FirebaseInsumoService
) {
    fun getAllInsumos(): Flow<List<InsumoEntity>> {
        return insumoDao.getAllInsumos()
    }

    suspend fun addInsumo(insumo: InsumoEntity) {
        insumoDao.insertInsumo(insumo)
        syncInsumoToFirebase(insumo)
    }

    suspend fun updateInsumo(insumo: InsumoEntity) {
        withContext(Dispatchers.IO) {
            insumoDao.updateInsumo(insumo)
            try {
                firebaseService.uploadInsumo(insumo)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun deleteInsumo(insumo: InsumoEntity) {
        withContext(Dispatchers.IO) {
            insumoDao.deleteInsumo(insumo)
            try {
                firebaseService.deleteInsumo(insumo.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncInsumoToFirebase(insumo: InsumoEntity) {
        withContext(Dispatchers.IO) {
            try {
                firebaseService.uploadInsumo(insumo)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
