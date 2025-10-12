package com.quirozrodriguez.carwashmanagement.ui.clientes

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.repository.ClienteRepository
import kotlinx.coroutines.launch

class ClienteViewModel(private val repository: ClienteRepository) : ViewModel() {
    val clientes: LiveData<List<ClienteEntity>> = repository.getAllClientes().asLiveData()

    fun addCliente(cliente: ClienteEntity) = viewModelScope.launch {
        repository.addCliente(cliente)
    }


    fun updateCliente(cliente: ClienteEntity) = viewModelScope.launch {
        repository.updateCliente(cliente)
    }
    fun deleteCliente(cliente: ClienteEntity) = viewModelScope.launch {
        repository.deleteCliente(cliente)
    }
    //Sincronizar con el Firebase
    fun syncAll() = viewModelScope.launch {
        repository.syncAllToFirebase()
    }
}

class ClienteViewModelFactory(
    private val repository: ClienteRepository
) : ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(ClienteViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
            return ClienteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
