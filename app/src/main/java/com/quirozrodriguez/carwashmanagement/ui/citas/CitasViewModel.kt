package com.quirozrodriguez.carwashmanagement.ui.citas

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaConCliente
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.repository.CitaRepository
import kotlinx.coroutines.launch

class CitaViewModel(private val repository: CitaRepository) : ViewModel() {

    val citas = repository.getAllCitas().asLiveData()
    val citasConClientes: LiveData<List<CitaConCliente>> =
        repository.getAllCitasConClientes().asLiveData()

    val walkIns = repository.getWalkIns().asLiveData()
    val agendadas = repository.getAgendadas().asLiveData()

    fun addCita(cita: CitaEntity) = viewModelScope.launch {
        repository.addCita(cita)
    }

    fun updateCita(cita: CitaEntity) = viewModelScope.launch {
        repository.updateCita(cita)
    }

    fun deleteCita(cita: CitaEntity) = viewModelScope.launch {
        repository.deleteCita(cita)
    }
}

class CitaViewModelFactory(
    private val repository: CitaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CitaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CitaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}