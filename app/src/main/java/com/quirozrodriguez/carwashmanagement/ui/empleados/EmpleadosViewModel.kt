package com.quirozrodriguez.carwashmanagement.ui.empleados
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.data.repository.EmpleadoRepository
import kotlinx.coroutines.launch

class EmpleadoViewModel(private val repository: EmpleadoRepository) : ViewModel() {

    val empleados = repository.getAllEmpleados().asLiveData()

    fun addEmpleado(empleado: EmpleadoEntity) = viewModelScope.launch {
        repository.insertEmpleado(empleado)
    }

    fun updateEmpleado(empleado: EmpleadoEntity) = viewModelScope.launch {
        repository.updateEmpleado(empleado)
    }

    fun deleteEmpleado(empleado: EmpleadoEntity) = viewModelScope.launch {
        repository.deleteEmpleado(empleado)
    }

    fun toggleActivo(empleado: EmpleadoEntity) = viewModelScope.launch {
        val actualizado = empleado.copy(activo = !empleado.activo)
        repository.updateEmpleado(actualizado)
    }
}

class EmpleadoViewModelFactory(
    private val repository: EmpleadoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EmpleadoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EmpleadoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}