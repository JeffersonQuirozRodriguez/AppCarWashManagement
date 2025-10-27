package com.quirozrodriguez.carwashmanagement.ui.clientes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.repository.ClienteRepository
import kotlinx.coroutines.launch

class ClientesViewModel(private val repository: ClienteRepository) : ViewModel() {

    // Lista general de clientes
    val clientes: LiveData<List<ClienteEntity>> = repository.getAllClientes().asLiveData()

    // Cliente seleccionado (para mostrar detalles o editar)
    private val _clienteSeleccionado = MutableLiveData<ClienteEntity?>()
    val clienteSeleccionado: LiveData<ClienteEntity?> get() = _clienteSeleccionado

    // --- CRUD básico ---
    suspend fun addCliente(cliente: ClienteEntity): Long {
        return repository.addCliente(cliente)
    }


    fun updateCliente(cliente: ClienteEntity) = viewModelScope.launch {
        repository.updateCliente(cliente)
    }

    fun deleteCliente(cliente: ClienteEntity) = viewModelScope.launch {
        repository.deleteCliente(cliente)
    }

    // --- Control local ---
    fun seleccionarCliente(cliente: ClienteEntity) {
        _clienteSeleccionado.value = cliente
    }

    fun limpiarSeleccion() {
        _clienteSeleccionado.value = null
    }

    // --- Sincronización remota ---
    fun syncAll() = viewModelScope.launch {
        repository.syncAllToFirebase()
    }
}

class ClientesViewModelFactory(
    private val repository: ClienteRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClientesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClientesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
