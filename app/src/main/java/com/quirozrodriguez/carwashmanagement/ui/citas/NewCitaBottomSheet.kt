package com.quirozrodriguez.carwashmanagement.ui.citas

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.quirozrodriguez.carwashmanagement.CarwashApp
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.databinding.BottomsheetNewCitaBinding
import com.quirozrodriguez.carwashmanagement.ui.clientes.ClienteViewModel
import com.quirozrodriguez.carwashmanagement.ui.clientes.ClienteViewModelFactory

import java.util.Calendar

class NewCitaBottomSheet(
    private val onCitaCreada: (CitaEntity) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomsheetNewCitaBinding? = null
    private val binding get() = _binding!!

    private lateinit var clienteViewModel: ClienteViewModel
    private var clientesList: MutableList<ClienteEntity> = mutableListOf()
    private var ultimoClienteAgregado: String? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetNewCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appContainer = (requireActivity().application as CarwashApp).appContainer
        val factoryCliente = ClienteViewModelFactory(appContainer.clienteRepository)
        clienteViewModel = ViewModelProvider(this, factoryCliente)[ClienteViewModel::class.java]

        // 1️⃣ Spinner de tipo vehículo
        val tiposVehiculo = listOf("Auto", "Camioneta", "Moto", "Bus")
        binding.spinnerVehiculo.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, tiposVehiculo)

        // 2️⃣ Spinner de servicios
        val tiposServicio = listOf("Lavado básico", "Lavado completo", "Encerado", "Pulido")
        binding.spinnerServicio.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, tiposServicio)

        // 3️⃣ Cargar clientes existentes
        clienteViewModel.clientes.observe(viewLifecycleOwner) { lista ->
            clientesList.clear()
            clientesList.addAll(lista)

            val nombres = lista.map { it.nombre }
            val adapterClientes = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, nombres)
            binding.spinnerCliente.adapter = adapterClientes

            // Si hay un cliente nuevo, seleccionarlo automáticamente
            ultimoClienteAgregado?.let { nombre ->
                val index = nombres.indexOf(nombre)
                if (index != -1) {
                    binding.spinnerCliente.setSelection(index)
                }
                ultimoClienteAgregado = null // limpiamos el marcador
            }
        }
// Inicializar el estado del spinner según el switch (por si viene pre-checkeado)
        binding.spinnerCliente.isEnabled = !binding.switchWalkIn.isChecked

        binding.switchWalkIn.setOnCheckedChangeListener { _, isChecked ->
            binding.spinnerCliente.isEnabled = !isChecked

            if (isChecked) {
                // Opcional: mostrar un hint visual o seleccionar un item "(No aplica)"
                // Si quieres limpiar la selección:
                binding.spinnerCliente.setSelection(0, true) // o manejar un item "(No aplica)" en el adapter
            }
        }
        // 4️⃣ Botón para agregar cliente nuevo rápido
        binding.btnNuevoCliente.setOnClickListener {
            mostrarDialogoNuevoCliente()
        }

        // 5️⃣ Fecha y hora
        configurarFechaHora()

        // 6️⃣ Botón guardar cita
        binding.btnGuardar.setOnClickListener {
            guardarCita()
        }
    }

    private fun mostrarDialogoNuevoCliente() {
        val dialog = android.app.AlertDialog.Builder(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_nuevo_cliente, null)
        val etNombre = view.findViewById<EditText>(R.id.etNombreCliente)
        val etTelefono = view.findViewById<EditText>(R.id.etTelefonoCliente)
        val etPlaca = view.findViewById<EditText>(R.id.etPlacaCliente)
        val spinnerTipoVehiculo = view.findViewById<android.widget.Spinner>(R.id.spinnerTipoVehiculoCliente)

        val tiposVehiculo = listOf("Auto", "Camioneta", "Moto", "Bus")
        spinnerTipoVehiculo.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, tiposVehiculo)

        dialog.setView(view)
            .setTitle("Nuevo Cliente")
            .setPositiveButton("Guardar") { _, _ ->
                val nombre = etNombre.text.toString()
                val telefono = etTelefono.text.toString()
                val placa = etPlaca.text.toString()
                val tipoVehiculoSeleccionado = spinnerTipoVehiculo.selectedItem.toString()

                if (nombre.isNotBlank()) {
                    val nuevoCliente = ClienteEntity(
                        nombre = nombre,
                        telefono = telefono,
                        placa = placa,
                        tipoVehiculo = tipoVehiculoSeleccionado
                    )

                    // Guardamos el nombre temporalmente
                    ultimoClienteAgregado = nombre
                    clienteViewModel.addCliente(nuevoCliente)
                    Toast.makeText(requireContext(), "Cliente agregado", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }


    private fun configurarFechaHora() {
        val cal = Calendar.getInstance()
        binding.etFecha.setOnClickListener {
            DatePickerDialog(requireContext(),
                { _, y, m, d -> binding.etFecha.setText("$y-${m + 1}-$d") },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etHora.setOnClickListener {
            TimePickerDialog(requireContext(),
                { _, h, min -> binding.etHora.setText(String.format("%02d:%02d", h, min)) },
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
            ).show()
        }
    }

    private fun guardarCita() {
        val vehiculo = binding.spinnerVehiculo.selectedItem.toString()
        val servicio = binding.spinnerServicio.selectedItem.toString()
        val precio = binding.etPrecio.text.toString().toDoubleOrNull() ?: 0.0
        val fecha = binding.etFecha.text.toString()
        val hora = binding.etHora.text.toString()
        val esWalkIn = binding.switchWalkIn.isChecked
        val observaciones = binding.etObservaciones.text.toString().ifEmpty { null }
        val clienteSeleccionadoId = if (esWalkIn) null else clientesList.getOrNull(binding.spinnerCliente.selectedItemPosition)?.id
        Toast.makeText(requireContext(), "Cliente ID: $clienteSeleccionadoId", Toast.LENGTH_SHORT).show()

        if (fecha.isBlank() || hora.isBlank()) {
            Toast.makeText(requireContext(), "Selecciona fecha y hora", Toast.LENGTH_SHORT).show()
            return
        }

        val nuevaCita = CitaEntity(
            clienteId = clienteSeleccionadoId,
            servicio = servicio,
            tipoVehiculo = vehiculo,
            precio = precio,
            fecha = fecha,
            hora = hora,
            estado = "Pendiente",
            isWalkIn = esWalkIn,
            observaciones = observaciones
        )

        onCitaCreada(nuevaCita)
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
