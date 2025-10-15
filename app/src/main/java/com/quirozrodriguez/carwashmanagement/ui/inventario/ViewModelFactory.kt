package com.quirozrodriguez.carwashmanagement.ui.inventario

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.quirozrodriguez.carwashmanagement.data.local.CarwashDatabase
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseProductoService
import com.quirozrodriguez.carwashmanagement.data.repository.ProductoRepository
import com.quirozrodriguez.carwashmanagement.ui.inventario.InventarioViewModel

@Suppress("UNCHECKED_CAST")
class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val productoDao = CarwashDatabase.getInstance(context).productoDao()
        val firebaseService = FirebaseProductoService()
        val repository = ProductoRepository(productoDao, firebaseService)

        return when (modelClass) {
            InventarioViewModel::class.java -> InventarioViewModel(repository) as T
            else -> throw IllegalArgumentException("ViewModel no encontrado")
        }
    }
}