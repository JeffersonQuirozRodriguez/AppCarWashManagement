package com.quirozrodriguez.carwashmanagement.ui.empleados

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SearchView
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

    private var listaEmpleados: List<EmpleadoEntity> = emptyList()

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

        // 👇 Cargar lista completa desde ViewModel
        viewModel.empleados.observe(viewLifecycleOwner) { lista ->
            listaEmpleados = lista
            adapter.submitList(lista)
        }

        // ➕ Botón agregar
        binding.fabAgregarEmpleado.setOnClickListener {
            mostrarBottomSheet(null)
        }

        // 🎯 Configurar filtro de roles
        configurarFiltroRoles()

        // 🔍 Configurar buscador
        configurarBuscador()
    }

    private fun configurarFiltroRoles() {
        val roles = listOf("Todos", "Lavador", "Administrador", "Supervisor")
        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            roles
        )
        binding.spinnerFiltroRol.adapter = spinnerAdapter

        binding.spinnerFiltroRol.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                filtrarEmpleados()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun configurarBuscador() {
        binding.searchEmpleado.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filtrarEmpleados()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filtrarEmpleados()
                return true
            }
        })
    }

    private fun filtrarEmpleados() {
        val query = binding.searchEmpleado.query.toString().lowercase()
        val rolSeleccionado = binding.spinnerFiltroRol.selectedItem?.toString() ?: "Todos"

        val listaFiltrada = listaEmpleados.filter { empleado ->
            val coincideNombre = empleado.nombre.lowercase().contains(query)
            val coincideRol = (rolSeleccionado == "Todos" || empleado.rol == rolSeleccionado)
            coincideNombre && coincideRol
        }

        adapter.submitList(listaFiltrada)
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