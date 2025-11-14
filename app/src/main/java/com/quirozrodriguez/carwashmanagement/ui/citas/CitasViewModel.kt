package com.quirozrodriguez.carwashmanagement.ui.citas

import androidx.lifecycle.*
import com.quirozrodriguez.carwashmanagement.data.local.entities.*
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConDetalles
import com.quirozrodriguez.carwashmanagement.data.repository.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CitasViewModel(
    private val citaRepository: CitaRepository,
    private val clienteRepository: ClienteRepository,
    private val vehiculoRepository: VehiculoRepository,
    private val servicioRepository: ServicioRepository,
    private val servicioPrecioRepository: ServicioPrecioRepository,
    private val empleadoRepository: EmpleadoRepository
) : ViewModel() {

    // -------------------------------------------------------
    // LiveData principal con todos los datos combinados
    // -------------------------------------------------------
    // ✅ Usamos CitaConDetalles (cliente + vehículo + servicio + empleado)
    val citasConDetalles: LiveData<List<CitaConDetalles>> =
        citaRepository.getAllCitasConDetalles().asLiveData()

    // -------------------------------------------------------
    // Estados internos para filtros y búsqueda
    // -------------------------------------------------------
    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> get() = _searchQuery

    private val _filterTipo = MutableLiveData<String?>(null)
    val filterTipo: LiveData<String?> get() = _filterTipo

    private val _filterFecha = MutableLiveData<String?>(null)
    val filterFecha: LiveData<String?> get() = _filterFecha

    // -------------------------------------------------------
    // Lista filtrada expuesta al fragment
    // -------------------------------------------------------
    val filteredCitas: LiveData<List<CitaConDetalles>> =
        MediatorLiveData<List<CitaConDetalles>>().apply {
            var currentList: List<CitaConDetalles> = emptyList()

            fun update() {
                val q = _searchQuery.value?.trim()?.lowercase() ?: ""
                val fTipo = _filterTipo.value
                val fFecha = _filterFecha.value

                val out = currentList.filter { item ->
                    val clienteNombre = item.cliente?.nombre?.lowercase() ?: ""
                    val placa = (item.vehiculo?.placa ?: item.cita.placaManual ?: "").lowercase()
                    val servicioNombre = item.servicio?.nombre?.lowercase() ?: ""
                    val empleadoNombre = item.empleado?.nombre?.lowercase() ?: ""
                    val tipoVehiculo = (item.vehiculo?.tipoVehiculo ?: item.cita.tipoVehiculoManual ?: "").lowercase()

                    val matchesQuery = q.isBlank() ||
                            clienteNombre.contains(q) ||
                            placa.contains(q) ||
                            servicioNombre.contains(q) ||
                            empleadoNombre.contains(q) ||
                            tipoVehiculo.contains(q)

                    val matchesTipo = when (fTipo) {
                        "WalkIn" -> item.cita.isWalkIn
                        "Con cliente" -> !item.cita.isWalkIn
                        else -> true
                    }

                    val matchesFecha = fFecha.isNullOrBlank() || item.cita.fecha == fFecha
                    matchesQuery && matchesTipo && matchesFecha
                }

                (this as MediatorLiveData).value = out
            }

            addSource(citasConDetalles) { list ->
                currentList = list ?: emptyList()
                update()
            }
            addSource(_searchQuery) { update() }
            addSource(_filterTipo) { update() }
            addSource(_filterFecha) { update() }
        }

    // -------------------------------------------------------
    // CRUD básico
    // -------------------------------------------------------
    fun addCita(cita: CitaEntity) = viewModelScope.launch {
        citaRepository.addCita(cita)
    }

    fun updateCita(cita: CitaEntity) = viewModelScope.launch {
        citaRepository.updateCita(cita)
    }

    fun deleteCita(cita: CitaEntity) = viewModelScope.launch {
        citaRepository.deleteCita(cita)
    }

    fun markCompleted(cita: CitaEntity) = viewModelScope.launch {
        val updated = cita.copy(estado = "Completado")
        citaRepository.updateCita(updated)
    }

    //Eliminar esto despues:
    fun addServicio(servicio: ServicioEntity) = viewModelScope.launch {
        servicioRepository.addServicio(servicio)
    }

    fun addPrecio(precio: ServicioPrecioEntity) = viewModelScope.launch {
        servicioPrecioRepository.addPrecio(precio)
    }

    fun addVehiculo(vehiculo: VehiculoEntity) = viewModelScope.launch {
        vehiculoRepository.addVehiculo(vehiculo)
    }
    suspend fun addCliente(cliente: ClienteEntity): Long {
        return clienteRepository.addCliente(cliente)
    }

    // -------------------------------------------------------
    // Filtros desde el fragment
    // -------------------------------------------------------
    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setFilterTipo(tipo: String?) {
        _filterTipo.value = tipo
    }

    fun setFilterFecha(fecha: String?) {
        _filterFecha.value = fecha
    }

    // -------------------------------------------------------
    // Métodos auxiliares
    // -------------------------------------------------------
    suspend fun getPrecioFor(servicioId: Int, tipoVehiculo: String): ServicioPrecioEntity? {
        return servicioPrecioRepository.getPrecioPorTipo(servicioId, tipoVehiculo)
    }

    suspend fun findOrCreateVehiculo(
        placa: String,
        tipoVehiculo: String,
        clienteId: Int?
    ): VehiculoEntity? = withContext(Dispatchers.IO) {
        val existing = vehiculoRepository.getVehiculoByPlacaSuspend(placa)
        if (existing != null) existing
        else {
            val nuevo = VehiculoEntity(
                clienteId = clienteId,
                placa = placa,
                tipoVehiculo = tipoVehiculo
            )
            vehiculoRepository.addVehiculo(nuevo)
            vehiculoRepository.getVehiculoByPlacaSuspend(placa)
        }
    }

    // -------------------------------------------------------
    // Listas para dropdowns / formularios
    // -------------------------------------------------------
    fun getServiciosActivos(): LiveData<List<ServicioEntity>> =
        servicioRepository.getAllServicios().asLiveData()

    fun getAllClientes(): LiveData<List<ClienteEntity>> =
        clienteRepository.getAllClientes().asLiveData()

    fun getVehiculosByCliente(clienteId: Int): LiveData<List<VehiculoEntity>> =
        vehiculoRepository.getVehiculosByCliente(clienteId).asLiveData()

    fun getAllEmpleados(): LiveData<List<EmpleadoEntity>> =
        empleadoRepository.getAllEmpleados().asLiveData()

    // TODOS los vehículos (para Walk-In)
    fun getAllVehiculos(): LiveData<List<VehiculoEntity>> =
        vehiculoRepository.getAllVehiculos().asLiveData()

}

/**
 * Factory del ViewModel
 */
class CitasViewModelFactory(
    private val citaRepository: CitaRepository,
    private val clienteRepository: ClienteRepository,
    private val vehiculoRepository: VehiculoRepository,
    private val servicioRepository: ServicioRepository,
    private val servicioPrecioRepository: ServicioPrecioRepository,
    private val empleadoRepository: EmpleadoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CitasViewModel::class.java)) {
            return CitasViewModel(
                citaRepository,
                clienteRepository,
                vehiculoRepository,
                servicioRepository,
                servicioPrecioRepository,
                empleadoRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
