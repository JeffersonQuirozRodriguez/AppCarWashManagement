package com.quirozrodriguez.carwashmanagement.ui.clientes


import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.databinding.DialogNuevoClienteBinding
import kotlinx.coroutines.launch

/**
 * Diálogo para editar un cliente existente.
 * Reutiliza el mismo layout (DialogNuevoClienteBinding) pero cambia los textos y comportamientos.
 */
class DialogEditarCliente(
    private val cliente: ClienteEntity,
    private val viewModel: ClientesViewModel,
    private val onClienteEditado: (ClienteEntity) -> Unit
) : DialogFragment() {

    private var _binding: DialogNuevoClienteBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogNuevoClienteBinding.inflate(LayoutInflater.from(context))

        val builder = AlertDialog.Builder(requireContext())
            .setView(binding.root)

        setupUI()
        setupListeners()

        return builder.create()
    }

    private fun setupUI() {
        binding.apply {
            // 🔹 Cambia el título del diálogo
            tvTituloNuevoCliente.text = "Editar cliente"

            etNombreCliente.setText(cliente.nombre)
            etTelefonoCliente.setText(cliente.telefono ?: "")
            etCorreoCliente.setText(cliente.email ?: "")
            etDireccionCliente.setText(cliente.direccion ?: "")

            btnGuardarNuevoCliente.text = "Guardar cambios"
        }
    }

    private fun setupListeners() {
        // Cancelar
        binding.btnCancelarNuevoCliente.setOnClickListener { dismiss() }

        // Guardar cambios
        binding.btnGuardarNuevoCliente.setOnClickListener {
            val nombre = binding.etNombreCliente.text?.toString()?.trim()
            val telefono = binding.etTelefonoCliente.text?.toString()?.trim()
            val correo = binding.etCorreoCliente.text?.toString()?.trim()
            val direccion = binding.etDireccionCliente.text?.toString()?.trim()

            if (nombre.isNullOrBlank()) {
                Toast.makeText(requireContext(), "Ingresa el nombre del cliente", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val clienteActualizado = cliente.copy(
                nombre = nombre,
                telefono = telefono,
                email = correo,
                direccion = direccion
            )

            lifecycleScope.launch {
                try {
                    viewModel.updateCliente(clienteActualizado)
                    Toast.makeText(requireContext(), "Cliente actualizado correctamente", Toast.LENGTH_SHORT).show()
                    onClienteEditado(clienteActualizado)
                    dismiss()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Error al actualizar cliente", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}