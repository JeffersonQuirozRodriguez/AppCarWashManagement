package com.quirozrodriguez.carwashmanagement.ui.inicio


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import com.quirozrodriguez.carwashmanagement.data.repository.CitaRepository


class InicioViewModel(private val citaRepository: CitaRepository) : ViewModel() {

    // 🔹 Observa métricas del panel en tiempo real
    val totalLavados = citaRepository.getTotalCitas().asLiveData()
    val lavadosHoy = citaRepository.getCitasHoy(getFechaHoy()).asLiveData()
    val lavadosCompletados = citaRepository.getTotalCompletadas().asLiveData()
    val lavadosPendientes = citaRepository.getTotalPendientes().asLiveData()
    val ingresosTotales = citaRepository.getTotalIngresos().asLiveData()

    // 🔹 Función utilitaria para la fecha de hoy (formato YYYY-MM-DD)
    private fun getFechaHoy(): String {
        val today = java.time.LocalDate.now()
        return today.toString()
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