package com.quirozrodriguez.carwashmanagement.ui.citas

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.*
import com.quirozrodriguez.carwashmanagement.databinding.BottomsheetNewCitaBinding
import java.text.SimpleDateFormat
import java.util.*
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class NuevaCitaBottomSheet(
    private val viewModel: CitasViewModel
) : BottomSheetDialogFragment() {

    private var _binding: BottomsheetNewCitaBinding? = null
    private val binding get() = _binding!!

    private var selectedCliente: ClienteEntity? = null
    private var selectedVehiculo: VehiculoEntity? = null
    private var selectedServicio: ServicioEntity? = null
    private var selectedEmpleado: EmpleadoEntity? = null
    private var selectedPrecio: Double? = null

    // Para Walk-In o placa manual
    private var selectedTipoVehiculoManual: String? = null

    // Lista fija de tipos de vehículo (puedes mover a constantes/global)
    private val VEHICLE_TYPES = listOf("Auto", "Camioneta", "Moto", "Bus", "Otro")

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetNewCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.skipCollapsed = true
            behavior.isFitToContents = true

            // 🔹 Aquí limitamos la altura del BottomSheet
            val displayMetrics = resources.displayMetrics
            val screenHeight = displayMetrics.heightPixels
            val desiredHeight = (screenHeight * 0.85).toInt() // 85% de la pantalla o ajusta como quieras

            it.layoutParams.height = desiredHeight
            it.requestLayout()
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupTipoVehiculoDropdown()
        setupDropdowns()
        setupDateTimePickers()
        setupListeners()
        observeAllVehiculosForWalkIn()
    }

    private fun setupTipoVehiculoDropdown() {
        val tipoAdapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, VEHICLE_TYPES)
        binding.autoTipoVehiculo.setAdapter(tipoAdapter)
        binding.autoTipoVehiculo.setOnItemClickListener { _, _, pos, _ ->
            selectedTipoVehiculoManual = VEHICLE_TYPES[pos]
            // Si ya hay servicio seleccionado, recalcular precio
            actualizarPrecio()
        }
    }

    private fun setupDropdowns() {
        // 👤 CLIENTES
        viewModel.getAllClientes().observe(viewLifecycleOwner) { clientes ->
            val nombres = clientes.map { it.nombre.orEmpty() }
            val adapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, nombres)
            binding.autoCliente.setAdapter(adapter)

            binding.autoCliente.setOnItemClickListener { _, _, position, _ ->
                selectedCliente = clientes[position]

                // Limpiamos campos previos
                binding.etPlacaManual.setText("")
                binding.autoTipoVehiculo.setText("", false)
                selectedVehiculo = null
                selectedTipoVehiculoManual = null
                //CAMBIOS
                binding.autoVehiculo.setAdapter(null)
                binding.autoVehiculo.setOnItemClickListener(null)
                //__________________________________________________
                // Cargar vehículos del cliente
                viewModel.getVehiculosByCliente(selectedCliente!!.id)
                    .observe(viewLifecycleOwner) { vehiculos ->

                        val vehiculosText = vehiculos.map { "${it.tipoVehiculo} (${it.placa})" } + "➕ Nuevo vehículo"
                        val vehiculoAdapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, vehiculosText)
                        binding.autoVehiculo.setAdapter(vehiculoAdapter)

                        // Si tiene vehículos, mostramos el último
                        if (vehiculos.isNotEmpty()) {
                            val vehiculoMasReciente = vehiculos.last()
                            selectedVehiculo = vehiculoMasReciente

                            binding.autoVehiculo.setText("${vehiculoMasReciente.tipoVehiculo} (${vehiculoMasReciente.placa})", false)
                            binding.etPlacaManual.setText(vehiculoMasReciente.placa)
                            binding.autoTipoVehiculo.setText(vehiculoMasReciente.tipoVehiculo, false)
                            selectedTipoVehiculoManual = vehiculoMasReciente.tipoVehiculo
                            binding.tilPlacaManual.visibility = View.GONE
                        } else {
                            // Cliente sin vehículos → habilitar campo manual
                            binding.tilPlacaManual.visibility = View.VISIBLE
                        }

                        // Listener para selección de vehículo o nuevo vehículo
                        binding.autoVehiculo.setOnItemClickListener { _, _, pos, _ ->
                            if (pos == vehiculos.size) {
                                // Seleccionó "Nuevo vehículo"
                                selectedVehiculo = null
                                binding.etPlacaManual.setText("")
                                binding.autoTipoVehiculo.setText("", false)
                                selectedTipoVehiculoManual = null
                                binding.tilPlacaManual.visibility = View.VISIBLE
                                Toast.makeText(requireContext(), "Escribe la placa del nuevo vehículo", Toast.LENGTH_SHORT).show()
                            } else {
                                // Seleccionó uno existente
                                selectedVehiculo = vehiculos[pos]
                                binding.etPlacaManual.setText(selectedVehiculo?.placa ?: "")
                                binding.autoTipoVehiculo.setText(selectedVehiculo?.tipoVehiculo ?: "", false)
                                selectedTipoVehiculoManual = selectedVehiculo?.tipoVehiculo
                                binding.tilPlacaManual.visibility = View.GONE
                                // recalculamos si ya hay servicio
                                if (selectedServicio != null) actualizarPrecio()
                            }
                        }
                    }
            }
            //////////////////////NUEVO
            // 🔹 Detectar escritura manual en el campo de cliente
            binding.autoCliente.doOnTextChanged { text, _, _, _ ->
                // Si el texto no coincide con el cliente seleccionado
                if (selectedCliente != null && text.toString() != selectedCliente?.nombre) {
                    // Reseteamos todo lo relacionado con cliente anterior
                    selectedCliente = null
                    selectedVehiculo = null
                    selectedTipoVehiculoManual = null

                    // Limpiamos los dropdowns dependientes
                    binding.autoVehiculo.setText("", false)
                    binding.autoTipoVehiculo.setText("", false)
                    binding.etPlacaManual.setText("")

                    // Mostramos campo de placa manual (modo Walk-In)
                    binding.tilPlacaManual.visibility = View.VISIBLE

                    // Limpiamos adaptador de vehículos para evitar confusiones
                    binding.autoVehiculo.setAdapter(null)

                    Log.d("CITA_DEBUG", "Cliente deseleccionado manualmente. Se activó modo Walk-In.")
                }
            }
        }
        //////////////////////////NUEvO

        // 🧽 SERVICIOS
        viewModel.getServiciosActivos().observe(viewLifecycleOwner) { servicios ->
            val nombres = servicios.map { it.nombre }
            val adapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, nombres)
            binding.autoServicio.setAdapter(adapter)

            binding.autoServicio.setOnItemClickListener { _, _, position, _ ->
                selectedServicio = servicios[position]
                actualizarPrecio()
            }
        }

        // 👨‍🔧 EMPLEADOS
        viewModel.getAllEmpleados().observe(viewLifecycleOwner) { empleados ->
            val nombres = empleados.map { it.nombre }
            val adapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, nombres)
            binding.autoEmpleado.setAdapter(adapter)

            binding.autoEmpleado.setOnItemClickListener { _, _, position, _ ->
                selectedEmpleado = empleados[position]
            }
        }

        // 📋 ESTADO
        val estados = listOf("Pendiente", "En proceso", "Completado", "Cancelado")
        val estadoAdapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, estados)
        binding.autoEstado.setAdapter(estadoAdapter)
    }

    /**
     * Observa todos los vehículos (LiveData) y los coloca en el dropdown solo cuando
     * no hay cliente seleccionado (caso Walk-In).
     */
    private fun observeAllVehiculosForWalkIn() {
        // getAllVehiculos() en tu ViewModel devuelve LiveData<List<VehiculoEntity>>
        viewModel.getAllVehiculos().observe(viewLifecycleOwner) { vehiculos ->
            if (selectedCliente == null) {
                val vehiculosText = vehiculos.map { "${it.tipoVehiculo} (${it.placa})" }
                val vehiculoAdapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, vehiculosText)
                binding.autoVehiculo.setAdapter(vehiculoAdapter)

                binding.autoVehiculo.setOnItemClickListener { _, _, pos, _ ->
                    selectedVehiculo = vehiculos[pos]
                    // limpia placa manual & tipo manual y recalcula precio
                    binding.etPlacaManual.setText(selectedVehiculo?.placa ?: "")
                    selectedTipoVehiculoManual = null
                    binding.autoTipoVehiculo.setText(selectedVehiculo?.tipoVehiculo ?: "", false)
                    actualizarPrecio()
                }
            }
        }
    }

    private fun actualizarPrecio() {
        lifecycleScope.launch {
            val tipo = selectedVehiculo?.tipoVehiculo ?: selectedTipoVehiculoManual
            val servicioId = selectedServicio?.id

            val precio = if (tipo != null && servicioId != null) {
                viewModel.getPrecioFor(servicioId, tipo)
            } else null

            selectedPrecio = precio?.precio ?: 0.0
            binding.etPrecio.setText(selectedPrecio.toString())
        }
    }

    private fun setupDateTimePickers() {
        val calendar = Calendar.getInstance()

        binding.etFecha.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    binding.etFecha.setText(dateFormatter.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etHora.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    binding.etHora.setText(timeFormatter.format(calendar.time))
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }
    }

    private fun setupListeners() {
        binding.btnNuevoCliente.setOnClickListener {
            val dialog = DialogNuevoCliente(viewModel) { nuevoCliente ->
                selectedCliente = nuevoCliente
                binding.autoCliente.setText(nuevoCliente.nombre ?: "", false)
                Toast.makeText(requireContext(), "Cliente ${nuevoCliente.nombre} seleccionado", Toast.LENGTH_SHORT).show()
            }
            dialog.show(parentFragmentManager, "DialogNuevoCliente")
        }

        binding.btnGuardarCita.setOnClickListener {
            guardarCita()
        }

        // Si el usuario escribe una placa manual limpiamos el selectedVehiculo para evitar conflicto
        binding.etPlacaManual.doOnTextChanged { text, _, _, _ ->
            if (!text.isNullOrBlank()) {
                selectedVehiculo = null
                // cuando se escribe placa manual, se asume que el usuario elegirá tipo manual
            }
        }
    }

    private fun guardarCita() {
        val fecha = binding.etFecha.text.toString()
        val hora = binding.etHora.text.toString()
        val observaciones = binding.etObservaciones.text.toString()
        val estado = binding.autoEstado.text.toString().ifBlank { "Pendiente" }

        if (fecha.isBlank() || hora.isBlank() || selectedServicio == null) {
            Toast.makeText(requireContext(), "Completa los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val placaManualText = binding.etPlacaManual.text?.toString()?.uppercase()?.takeIf { it.isNotBlank() }
            val tipoManual = selectedTipoVehiculoManual

            // Si hay cliente y el usuario puso placa manual -> crear/vincular VehiculoEntity al cliente
            val vehiculo: VehiculoEntity? = when {
                selectedVehiculo != null -> selectedVehiculo
                selectedCliente != null && placaManualText != null -> {
                    viewModel.findOrCreateVehiculo(
                        placaManualText,
                        tipoManual ?: "Otro",
                        selectedCliente!!.id
                    )
                }
                else -> null // Walk-In
            }

            // Validaciones: Walk-In necesita placa y tipo
            if (selectedCliente == null) {
                if (placaManualText == null) {
                    Toast.makeText(requireContext(), "Para Walk-In ingresa la placa", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                if (tipoManual == null) {
                    Toast.makeText(requireContext(), "Para Walk-In selecciona el tipo de vehículo", Toast.LENGTH_SHORT).show()
                    return@launch
                }
            }
            // 👇 Aquí colocas los logs de depuración
            Log.d("CITA_DEBUG", "Vehículo seleccionado: ${selectedVehiculo?.placa}, id=${selectedVehiculo?.id}")
            Log.d("CITA_DEBUG", "Placa manual: ${placaManualText}, tipo manual: ${tipoManual}")

            // Construir la cita rellenando campos manuales si aplica
            val cita = CitaEntity(
                clienteId = selectedCliente?.id,
                vehiculoId = vehiculo?.id,
                servicioId = selectedServicio!!.id,
                precioAplicado = selectedPrecio ?: 0.0,
                fecha = fecha,
                hora = hora,
                estado = estado,
                isWalkIn = (selectedCliente == null),
                observaciones = observaciones,
                empleadoId = selectedEmpleado?.id,
                // OJO: asegúrate de agregar estos campos en tu entidad CitaEntity:
                // placaManual: String? y tipoVehiculoManual: String?
                placaManual = placaManualText,
                tipoVehiculoManual = tipoManual
            )

            viewModel.addCita(cita)
            Toast.makeText(requireContext(), "Cita guardada exitosamente", Toast.LENGTH_SHORT).show()
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
