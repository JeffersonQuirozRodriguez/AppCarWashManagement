package com.quirozrodriguez.carwashmanagement.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import com.quirozrodriguez.carwashmanagement.data.repository.CitaRepository

class InicioViewModel(private val citaRepository: CitaRepository) : ViewModel() {

    // Declarar tipo explícito
    val citas = citaRepository.getAllCitas().asLiveData()
    // Transformaciones
    val totalLavados = citas.map { it.size }

    val lavadosPendientes = citas.map { lista ->
        lista.count { it.estado == "Pendiente" }
    }

    val lavadosCompletados = citas.map { lista ->
        lista.count { it.estado == "Completado" }
    }
}

class InicioViewModelFactory(
    private val citaRepository: CitaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InicioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InicioViewModel(citaRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
