package com.quirozrodriguez.carwashmanagement.ui.empleados
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.data.repository.EmpleadoRepository
import kotlinx.coroutines.launch

class EmpleadosViewModel(private val repository: EmpleadoRepository) : ViewModel() {

    val empleados = repository.getAllEmpleados().asLiveData()

    fun addEmpleado(empleado: EmpleadoEntity) {
        viewModelScope.launch { repository.insertEmpleado(empleado) }
    }

    fun updateEmpleado(empleado: EmpleadoEntity) {
        viewModelScope.launch { repository.updateEmpleado(empleado) }
    }

    fun deleteEmpleado(empleado: EmpleadoEntity) {
        viewModelScope.launch { repository.deleteEmpleado(empleado) }
    }

    fun syncEmpleados() {
        viewModelScope.launch { repository.syncAllToFirebase() }
    }
}

class EmpleadosViewModelFactory(
    private val repository: EmpleadoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EmpleadosViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EmpleadosViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}