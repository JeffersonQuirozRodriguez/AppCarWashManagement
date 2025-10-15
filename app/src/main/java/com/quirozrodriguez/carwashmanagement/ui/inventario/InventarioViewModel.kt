package com.quirozrodriguez.carwashmanagement.ui.inventario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import com.quirozrodriguez.carwashmanagement.data.repository.ProductoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class InventarioViewModel(
    private val repository: ProductoRepository
) : ViewModel() {

    val productos: StateFlow<List<ProductoEntity>> =
        repository.getAllProductos()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun agregarProducto(producto: ProductoEntity) {
        viewModelScope.launch {
            repository.addProducto(producto)
        }
    }

    fun actualizarProducto(producto: ProductoEntity) {
        viewModelScope.launch {
            repository.updateProducto(producto)
        }
    }

    fun eliminarProducto(producto: ProductoEntity) {
        viewModelScope.launch {
            repository.deleteProducto(producto)
        }
    }
}