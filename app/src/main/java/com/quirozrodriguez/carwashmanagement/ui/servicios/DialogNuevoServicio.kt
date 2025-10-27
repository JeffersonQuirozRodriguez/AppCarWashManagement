package com.quirozrodriguez.carwashmanagement.ui.servicios

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.CarwashDatabase
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioPrecioEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseServicioService
import com.quirozrodriguez.carwashmanagement.data.repository.ServicioPrecioRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ServicioRepository
import com.quirozrodriguez.carwashmanagement.databinding.DialogNewServicioBinding
import kotlinx.coroutines.launch
/**
 * Diálogo para registrar un nuevo servicio.
 * Recibe un callback [onServicioCreado] para devolver el servicio creado al fragment principal.
 */
class DialogNuevoServicio(
    private val servicioExistente: ServicioEntity? = null,
    private val onServicioGuardado: ((ServicioEntity) -> Unit)? = null
) : DialogFragment() {

    private var _binding: DialogNewServicioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ServiciosViewModel by viewModels {
        val db = CarwashDatabase.getInstance(requireContext())
        val firebaseService = FirebaseServicioService() // <-- agregado
        ServiciosViewModelFactory(
            ServicioRepository(db.servicioDao(), firebaseService),
            ServicioPrecioRepository(db.servicioPrecioDao())
        )
    }
    private val precioViews = mutableListOf<View>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogNewServicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Si es edición, cargar datos
        servicioExistente?.let { servicio ->
            binding.tvTituloServicio.text = "Editar Servicio"
            binding.etNombreServicio.setText(servicio.nombre)
            binding.etTipoServicio.setText(servicio.tipoServicio)
            binding.etDuracionServicio.setText(servicio.duracionMinutos.toString())
            binding.etDescripcionServicio.setText(servicio.descripcion)
            binding.switchActivoServicio.isChecked = servicio.activo

            // Cargar precios existentes
            viewModel.getPreciosByServicio(servicio.id).observe(viewLifecycleOwner) { precios ->
                precios.forEach { agregarPrecioView(it.tipoVehiculo, it.precio) }
            }
        }

        // Botón agregar precio
        binding.btnAgregarPrecio.setOnClickListener {
            agregarPrecioView()
        }

        // Botones cancelar/guardar
        binding.btnCancelarServicio.setOnClickListener { dismiss() }
        binding.btnGuardarServicio.setOnClickListener { guardarServicio() }
    }
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(), // 90% del ancho de la pantalla
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    private fun agregarPrecioView(tipoVehiculo: String? = null, precio: Double? = null) {
        val inflater = LayoutInflater.from(requireContext())
        val itemView = inflater.inflate(R.layout.item_precio_vehiculo, binding.containerPrecios, false)

        val etTipoVehiculo = itemView.findViewById<TextInputEditText>(R.id.etTipoVehiculo)
        val etPrecioVehiculo = itemView.findViewById<TextInputEditText>(R.id.etPrecioVehiculo)
        val btnEliminar = itemView.findViewById<ImageButton>(R.id.btnEliminarPrecio)

        etTipoVehiculo.setText(tipoVehiculo ?: "")
        etPrecioVehiculo.setText(precio?.toString() ?: "")

        btnEliminar.setOnClickListener {
            binding.containerPrecios.removeView(itemView)
            precioViews.remove(itemView)
        }

        binding.containerPrecios.addView(itemView)
        precioViews.add(itemView)
    }

    private fun guardarServicio() {
        val nombre = binding.etNombreServicio.text.toString().trim()
        val tipo = binding.etTipoServicio.text.toString().trim().ifBlank { "Básico" }
        val duracion = binding.etDuracionServicio.text.toString().toIntOrNull() ?: 30
        val descripcion = binding.etDescripcionServicio.text.toString().trim()
        val activo = binding.switchActivoServicio.isChecked

        if (nombre.isBlank()) {
            binding.etNombreServicio.error = "Nombre requerido"
            return
        }

        val servicio = ServicioEntity(
            id = servicioExistente?.id ?: 0,
            nombre = nombre,
            tipoServicio = tipo,
            duracionMinutos = duracion,
            descripcion = descripcion,
            activo = activo
        )

        val precios = precioViews.mapNotNull { view ->
            val tipoVehiculo = view.findViewById<TextInputEditText>(R.id.etTipoVehiculo).text.toString().trim()
            val precio = view.findViewById<TextInputEditText>(R.id.etPrecioVehiculo).text.toString().toDoubleOrNull()
            if (tipoVehiculo.isNotBlank() && precio != null) {
                ServicioPrecioEntity(servicioId = servicio.id, tipoVehiculo = tipoVehiculo, precio = precio)
            } else null
        }

        // Crear servicio + precios
        lifecycleScope.launch {
            viewModel.createServicioWithPrecios(servicio, precios) { success, _ ->
                if (success) {
                    onServicioGuardado?.invoke(servicio)
                    dismiss()
                } else {
                    // Mostrar error
                    binding.etNombreServicio.error = "No se pudo guardar"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        precioViews.clear()
    }
}