package com.quirozrodriguez.carwashmanagement.ui.empleados

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.databinding.BottomsheetNewEmpleadoBinding

class NewEmpleadoBottomSheet(
    private val onEmpleadoGuardado: (EmpleadoEntity) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomsheetNewEmpleadoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetNewEmpleadoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val roles = listOf("Lavador", "Administrador", "Supervisor")
        binding.spinnerRol.adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, roles)

        binding.btnGuardarEmpleado.setOnClickListener {
            val nombre = binding.etNombreEmpleado.text.toString()
            val dni = binding.etDniEmpleado.text.toString().ifEmpty { null }
            val telefono = binding.etTelefonoEmpleado.text.toString().ifEmpty { null }
            val rol = binding.spinnerRol.selectedItem.toString()

            if (nombre.isBlank()) {
                Toast.makeText(requireContext(), "El nombre es obligatorio", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nuevoEmpleado = EmpleadoEntity(
                nombre = nombre,
                dni = dni,
                telefono = telefono,
                rol = rol,
                activo = true
            )

            onEmpleadoGuardado(nuevoEmpleado)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}