package com.quirozrodriguez.carwashmanagement.ui.vehiculos


import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.VehiculoEntity
import com.quirozrodriguez.carwashmanagement.data.repository.VehiculoRepository
import kotlinx.coroutines.launch

class VehiculoViewModel(private val repository: VehiculoRepository) : ViewModel() {

    // 🔹 Lista general de vehículos
    val vehiculos: LiveData<List<VehiculoEntity>> = repository.getAllVehiculos().asLiveData()

    // --- CRUD básico ---
    fun addVehiculo(vehiculo: VehiculoEntity) = viewModelScope.launch {
        repository.addVehiculo(vehiculo)
    }

    fun updateVehiculo(vehiculo: VehiculoEntity) = viewModelScope.launch {
        repository.updateVehiculo(vehiculo)
    }

    fun deleteVehiculo(vehiculo: VehiculoEntity) = viewModelScope.launch {
        repository.deleteVehiculo(vehiculo)
    }

    // --- Filtrado por cliente ---
    fun getVehiculosByCliente(idCliente: Int): LiveData<List<VehiculoEntity>> {
        return repository.getVehiculosByCliente(idCliente).asLiveData()
    }
}

class VehiculoViewModelFactory(
    private val repository: VehiculoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VehiculoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VehiculoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
