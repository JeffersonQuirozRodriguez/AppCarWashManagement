package com.quirozrodriguez.carwashmanagement.ui.servicios

import androidx.lifecycle.*
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioPrecioEntity
import com.quirozrodriguez.carwashmanagement.data.repository.ServicioPrecioRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ServicioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel para la pantalla de Servicios.
 * - filteredServicios: lista filtrada por búsqueda / tipo / estado
 * - minPriceByServicio: mapa servicioId -> precio mínimo (para mostrar "Desde: S/ XX")
 *
 * También incluye helper createServicioWithPrecios(...) que añade el servicio y luego sus precios.
 */
class ServiciosViewModel(
    private val servicioRepository: ServicioRepository,
    private val servicioPrecioRepository: ServicioPrecioRepository
) : ViewModel() {

    // ------------------------------
    // Fuentes
    // ------------------------------
    private val allServicios = servicioRepository.getAllServicios().asLiveData()
    private val allPrecios = servicioPrecioRepository.getAllPrecios().asLiveData()

    // ------------------------------
    // Filtros y búsqueda
    // ------------------------------
    private val _searchQuery = MutableLiveData("")
    private val _filterTipo = MutableLiveData<String?>(null)
    private val _filterEstado = MutableLiveData<String?>(null)

    // ------------------------------
    // Lista filtrada
    // ------------------------------
    val filteredServicios: LiveData<List<ServicioEntity>> =
        MediatorLiveData<List<ServicioEntity>>().apply {
            var currentList: List<ServicioEntity> = emptyList()

            fun update() {
                val q = _searchQuery.value?.trim()?.lowercase() ?: ""
                val tipo = _filterTipo.value?.lowercase()
                val estado = _filterEstado.value

                val out = currentList.filter { s ->
                    val matchQuery = q.isBlank() ||
                            s.nombre.lowercase().contains(q) ||
                            (s.descripcion?.lowercase()?.contains(q) == true) ||
                            (s.tipoServicio?.lowercase()?.contains(q) == true)

                    val matchTipo = tipo.isNullOrBlank() || (s.tipoServicio?.lowercase() == tipo)

                    val matchEstado = when (estado) {
                        "Activo" -> s.activo
                        "Inactivo" -> !s.activo
                        else -> true
                    }

                    matchQuery && matchTipo && matchEstado
                }

                (this as MediatorLiveData).value = out
            }

            addSource(allServicios) {
                currentList = it ?: emptyList()
                update()
            }
            addSource(_searchQuery) { update() }
            addSource(_filterTipo) { update() }
            addSource(_filterEstado) { update() }
        }

    // ------------------------------
    // Mapa: servicioId -> precio mínimo disponible
    // (útil para mostrar "Desde: S/ XX")
    // ------------------------------
    val minPriceByServicio: LiveData<Map<Int, Double>> =
        allPrecios.map { precios ->
            precios
                .groupBy { it.servicioId }
                .mapValues { entry -> entry.value.minOfOrNull { it.precio } ?: 0.0 }
        }

    // ------------------------------
    // Acciones UI: setters
    // ------------------------------
    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setFilterTipo(tipo: String?) { _filterTipo.value = tipo }
    fun setFilterEstado(estado: String?) { _filterEstado.value = estado }

    // ------------------------------
    // CRUD servicios
    // ------------------------------
    fun addServicio(servicio: ServicioEntity) = viewModelScope.launch {
        servicioRepository.addServicio(servicio)
    }

    fun updateServicio(servicio: ServicioEntity) = viewModelScope.launch {
        servicioRepository.updateServicio(servicio)
    }

    fun toggleServicioActivo(servicio: ServicioEntity) = viewModelScope.launch {
        val actualizado = servicio.copy(activo = !servicio.activo)
        servicioRepository.updateServicio(actualizado)
    }

    // ------------------------------
    // CRUD precios
    // ------------------------------
    fun addPrecio(precio: ServicioPrecioEntity) = viewModelScope.launch {
        servicioPrecioRepository.addPrecio(precio)
    }

    fun updatePrecio(precio: ServicioPrecioEntity) = viewModelScope.launch {
        servicioPrecioRepository.updatePrecio(precio)
    }

    fun deletePrecio(precio: ServicioPrecioEntity) = viewModelScope.launch {
        servicioPrecioRepository.deletePrecio(precio)
    }

    fun getPreciosByServicio(servicioId: Int): LiveData<List<ServicioPrecioEntity>> {
        return servicioPrecioRepository.getPreciosByServicio(servicioId).asLiveData()
    }

    // ------------------------------
    // Crear servicio + precios en una operación desde el diálogo.
    // - Intenta agregar el servicio.
    // - Busca el id del servicio insertado (estrategia de respaldo si repo no retorna id).
    // - Inserta cada precio con servicioId correcto.
    //
    // Nota: si tu `ServicioRepository.addServicio` devuelve Long (id) sería más simple:
    //    val id = servicioRepository.addServicio(servicio)
    // y usar ese id directamente.
    // Aquí hacemos una versión que funciona con repositorios que no retornan id.
    // ------------------------------
    fun createServicioWithPrecios(
        servicio: ServicioEntity,
        precios: List<ServicioPrecioEntity>,
        onComplete: (success: Boolean, servicioId: Int?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            try {
                // 1) Añadir servicio (repositorio actual puede no devolver id)
                servicioRepository.addServicio(servicio)

                // 2) Esperar/recuperar lista actualizada de servicios y buscar el añadido.
                //    Usamos Flow.first() para obtener snapshot actual desde el repo.
                val serviciosSnapshot = withContext(Dispatchers.IO) {
                    servicioRepository.getAllServicios().first()
                }

                // Estrategia para identificar el servicio recién insertado:
                //  - buscar coincidencia por nombre + tipoServicio + duracion (podrías agregar más heurísticas)
                val matched = serviciosSnapshot.find {
                    it.nombre == servicio.nombre &&
                            (servicio.descripcion.isNullOrBlank() || it.descripcion == servicio.descripcion) &&
                            it.tipoServicio == servicio.tipoServicio &&
                            it.duracionMinutos == servicio.duracionMinutos
                }

                if (matched == null) {
                    // No podemos determinar id confiablemente → devolvemos false
                    onComplete(false, null)
                    return@launch
                }

                val servicioId = matched.id

                // 3) Insertar precios (asegurándonos de usar servicioId correcto)
                precios.forEach { precio ->
                    val precioToInsert = precio.copy(servicioId = servicioId)
                    servicioPrecioRepository.addPrecio(precioToInsert)
                }

                onComplete(true, servicioId)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(false, null)
            }
        }
    }

    // ------------------------------
    // Auxiliares
    // ------------------------------
    fun getAllServicios(): LiveData<List<ServicioEntity>> = allServicios

    fun getActiveServicios(): LiveData<List<ServicioEntity>> =
        servicioRepository.getActiveServicios().asLiveData()
}

/**
 * Factory para inyectar repositorios en el ViewModel desde el Fragment/Activity.
 */
class ServiciosViewModelFactory(
    private val servicioRepository: ServicioRepository,
    private val servicioPrecioRepository: ServicioPrecioRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ServiciosViewModel::class.java)) {
            return ServiciosViewModel(servicioRepository, servicioPrecioRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}