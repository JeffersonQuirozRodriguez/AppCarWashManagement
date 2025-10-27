package com.quirozrodriguez.carwashmanagement.ui.citas

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.databinding.DialogNuevoClienteBinding
import com.quirozrodriguez.carwashmanagement.ui.clientes.ClientesViewModel
import kotlinx.coroutines.launch



/**
 * Diálogo tradicional para registrar un nuevo cliente.
 * Recibe un callback onClienteCreado para devolver el resultado al BottomSheet.
 */
class DialogNuevoCliente(
    private val citasViewModel: CitasViewModel? = null,
    private val clientesViewModel: ClientesViewModel? = null,
    private val onClienteCreado: (ClienteEntity) -> Unit
) : DialogFragment() {

    private var _binding: DialogNuevoClienteBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogNuevoClienteBinding.inflate(LayoutInflater.from(context))

        val builder = AlertDialog.Builder(requireContext())
            .setView(binding.root)

        setupListeners()

        return builder.create()
    }

    private fun setupListeners() {
        // Cancelar
        binding.btnCancelarNuevoCliente.setOnClickListener {
            dismiss()
        }

        // Guardar
        binding.btnGuardarNuevoCliente.setOnClickListener {
            val nombre = binding.etNombreCliente.text?.toString()?.trim()
            val telefono = binding.etTelefonoCliente.text?.toString()?.trim()
            val correo = binding.etCorreoCliente.text?.toString()?.trim()
            val direccion = binding.etDireccionCliente.text?.toString()?.trim()

            if (nombre.isNullOrBlank()) {
                Toast.makeText(requireContext(), "Ingresa el nombre del cliente", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nuevoCliente = ClienteEntity(
                nombre = nombre,
                telefono = telefono,
                fechaUltimoServicio = null,
                email = correo,       // opcional
                direccion =direccion // opcional
            )

            lifecycleScope.launch {
                try {
                    // Si se llamó desde Citas o desde Clientes, usa el ViewModel correcto
                    val id = when {
                        citasViewModel != null -> citasViewModel.addCliente(nuevoCliente)
                        clientesViewModel != null -> clientesViewModel.addCliente(nuevoCliente)
                        else -> throw Exception("ViewModel no disponible")
                    }

                    val clienteConId = nuevoCliente.copy(id = id.toInt())  // ✅ CORREGIDO
                    Toast.makeText(requireContext(), "Cliente agregado correctamente", Toast.LENGTH_SHORT).show()
                    onClienteCreado(clienteConId)
                    dismiss()

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Error al guardar cliente", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}