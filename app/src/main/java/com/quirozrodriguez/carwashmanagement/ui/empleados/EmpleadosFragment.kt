package com.quirozrodriguez.carwashmanagement.ui.empleados

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirozrodriguez.carwashmanagement.CarwashApp
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.databinding.FragmentEmpleadosBinding

class EmpleadosFragment : Fragment() {

    private var _binding: FragmentEmpleadosBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: EmpleadosViewModel
    private lateinit var adapter: EmpleadosAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEmpleadosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appContainer = (requireActivity().application as CarwashApp).appContainer
        val factory = EmpleadosViewModelFactory(appContainer.empleadoRepository)
        viewModel = ViewModelProvider(this, factory)[EmpleadosViewModel::class.java]

        adapter = EmpleadosAdapter(
            onEdit = { mostrarBottomSheet(it) },
            onDelete = { viewModel.deleteEmpleado(it) }
        )

        binding.recyclerEmpleados.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerEmpleados.adapter = adapter

        viewModel.empleados.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
        }

        binding.fabAgregarEmpleado.setOnClickListener {
            mostrarBottomSheet(null)
        }
    }

    private fun mostrarBottomSheet(empleado: EmpleadoEntity?) {
        val bottomSheet = NewEmpleadoBottomSheet { nuevo ->
            if (empleado == null)
                viewModel.addEmpleado(nuevo)
            else
                viewModel.updateEmpleado(nuevo.copy(id = empleado.id))
        }
        bottomSheet.show(parentFragmentManager, "NewEmpleadoBottomSheet")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}