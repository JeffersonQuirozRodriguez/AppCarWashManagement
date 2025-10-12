package com.quirozrodriguez.carwashmanagement.ui.inventario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import com.quirozrodriguez.carwashmanagement.data.repository.ProductoRepository
import kotlinx.coroutines.launch

class ProductoViewModel(private val repository: ProductoRepository) : ViewModel() {

    val productos = repository.getAllProductos().asLiveData()

    fun addProducto(producto: ProductoEntity) = viewModelScope.launch {
        repository.addProducto(producto)
    }

    fun updateProducto(producto: ProductoEntity) = viewModelScope.launch {
        repository.updateProducto(producto)
    }

    fun deleteProducto(producto: ProductoEntity) = viewModelScope.launch {
        repository.deleteProducto(producto)
    }
}

class ProductoViewModelFactory(
    private val repository: ProductoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}