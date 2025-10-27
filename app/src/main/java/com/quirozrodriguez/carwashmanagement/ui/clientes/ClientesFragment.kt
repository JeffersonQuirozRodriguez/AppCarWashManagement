package com.quirozrodriguez.carwashmanagement.ui.clientes


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.SearchView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.databinding.FragmentClientesBinding
import com.quirozrodriguez.carwashmanagement.ui.citas.DialogNuevoCliente
import com.quirozrodriguez.carwashmanagement.ui.vehiculos.VehiculoViewModel
import com.quirozrodriguez.carwashmanagement.ui.vehiculos.VehiculoViewModelFactory
import kotlinx.coroutines.launch

class ClientesFragment : Fragment() {

    private var _binding: FragmentClientesBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ClientesAdapter

    private val viewModel: ClientesViewModel by viewModels {
        val appContainer = (requireActivity().application as com.quirozrodriguez.carwashmanagement.CarwashApp).appContainer
        ClientesViewModelFactory(appContainer.clienteRepository)
    }

    private val vehiculoViewModel: VehiculoViewModel by viewModels {
        val appContainer = (requireActivity().application as com.quirozrodriguez.carwashmanagement.CarwashApp).appContainer
        VehiculoViewModelFactory(appContainer.vehiculoRepository)
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClientesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupRecycler()
        setupObservers()
        setupSearchAndFilters()
        setupFab()
    }

    private fun setupRecycler() {
        adapter = ClientesAdapter(
            onEditar = { editarCliente(it) },
            onEliminar = { eliminarCliente(it) },
            onVerDetalles = { verDetalles(it) }
        )
        binding.recyclerClientes.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerClientes.adapter = adapter
    }
    private fun setupObservers() {
        viewModel.clientes.observe(viewLifecycleOwner) { clientes ->
            adapter.submitList(clientes)
            binding.recyclerClientes.visibility = if (clientes.isEmpty()) View.GONE else View.VISIBLE
            binding.emptyStateClientes.visibility = if (clientes.isEmpty()) View.VISIBLE else View.GONE
        }

        vehiculoViewModel.vehiculos.observe(viewLifecycleOwner) { vehiculos ->
            val map = vehiculos
                .filter { it.clienteId != null }
                .groupBy { it.clienteId!! }
                .mapValues { entry ->
                    entry.value.map { it.tipoVehiculo to it.placa }
                }
            adapter.updateVehiculos(map)
        }
    }

    private fun setupFab() {
        binding.fabAgregarCliente.setOnClickListener {
            val dialog = DialogNuevoCliente(
                clientesViewModel = viewModel,
                onClienteCreado = { /* no guardamos aquí, ya se guarda en el diálogo */ }
            )
            dialog.show(parentFragmentManager, "DialogNuevoCliente")
        }
    }
    private fun verDetalles(cliente: ClienteEntity) {
        val vehiculosCliente = vehiculoViewModel.vehiculos.value
            ?.filter { it.clienteId == cliente.id }
            ?.joinToString("\n") { "• ${it.tipoVehiculo}: ${it.placa}" }
            ?: "Sin vehículos registrados"

        val mensaje = """
            👤 Nombre: ${cliente.nombre ?: "-"}
            📞 Teléfono: ${cliente.telefono ?: "-"}
            ✉️ Correo: ${cliente.email ?: "-"}
            🏠 Dirección: ${cliente.direccion ?: "-"}
            🗓️ Último servicio: ${cliente.fechaUltimoServicio ?: "Sin registro"}
            
            🚗 Vehículos:
            $vehiculosCliente
        """.trimIndent()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Detalles del cliente")
            .setMessage(mensaje)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun editarCliente(cliente: ClienteEntity) {
        val dialog = DialogEditarCliente(cliente, viewModel) { clienteEditado ->
            // Este callback existe si quisieras forzar alguna acción adicional
            // Pero en realidad no es necesario refrescar manualmente
        }
        dialog.show(parentFragmentManager, "DialogEditarCliente")
    }

    private fun eliminarCliente(cliente: ClienteEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar cliente")
            .setMessage("¿Seguro que deseas eliminar a ${cliente.nombre}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteCliente(cliente)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }


    // --- Buscador + Filtros ---
    private fun setupSearchAndFilters() {
        // Filtro por frecuencia
        val frecuencias = listOf("Todos", "Frecuentes", "Nuevos")
        val frecuenciaAdapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, frecuencias)
        binding.autoFiltroFrecuencia.setAdapter(frecuenciaAdapter)

        binding.autoFiltroFrecuencia.setOnItemClickListener { _, _, pos, _ ->
            val filtro = when (frecuencias[pos]) {
                "Frecuentes" -> "Frecuente"
                "Nuevos" -> "Nuevo"
                else -> null
            }
            filtrarPorFrecuencia(filtro)
        }

        // Buscador por nombre o teléfono
        binding.searchCliente.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val lista = viewModel.clientes.value ?: return true
                val filtrada = lista.filter {
                    it.nombre?.contains(newText ?: "", ignoreCase = true) == true ||
                            it.telefono?.contains(newText ?: "", ignoreCase = true) == true
                }
                adapter.submitList(filtrada)
                return true
            }
        })
    }

    private fun filtrarPorFrecuencia(frecuencia: String?) {
        val lista = viewModel.clientes.value ?: return
        val filtrada = when (frecuencia) {
            "Frecuente" -> lista.filter { it.fechaUltimoServicio != null }
            "Nuevo" -> lista.filter { it.fechaUltimoServicio == null }
            else -> lista
        }
        adapter.submitList(filtrada)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}