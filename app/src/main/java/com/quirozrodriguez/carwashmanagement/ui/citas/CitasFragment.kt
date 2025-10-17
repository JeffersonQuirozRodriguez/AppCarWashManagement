package com.quirozrodriguez.carwashmanagement.ui.citas


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaConDetalles
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity

import com.quirozrodriguez.carwashmanagement.databinding.FragmentCitasBinding


import kotlinx.coroutines.launch

class CitasFragment : Fragment() {

    private var _binding: FragmentCitasBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: CitasAdapter
    private val viewModel: CitasViewModel by viewModels {
        val appContainer = (requireActivity().application as com.quirozrodriguez.carwashmanagement.CarwashApp).appContainer
        CitasViewModelFactory(
            appContainer.citaRepository,
            appContainer.clienteRepository,
            appContainer.vehiculoRepository,
            appContainer.servicioRepository,
            appContainer.servicioPrecioRepository,
            appContainer.empleadoRepository
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCitasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupRecycler()
        setupSearchAndFilters()
        setupObservers()
        setupFab()
    }

    private fun setupRecycler() {
        adapter = CitasAdapter(
            citas = emptyList(),
            onEdit = { cita -> onEditCita(cita) },
            onComplete = { cita -> onCompleteCita(cita) },
            onDelete = { cita -> onDeleteCita(cita) }
        )

        binding.recyclerCitas.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCitas.adapter = adapter
    }

    private fun setupSearchAndFilters() {
        // 🔍 Búsqueda
        val searchView = binding.searchCita
        searchView.queryHint = "Buscar cliente o placa"
        searchView.setOnQueryTextListener(object : android.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query ?: "")
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText ?: "")
                return true
            }
        })

        // 📅 Filtro por fecha
        val fechas = mutableListOf("Todas")
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.citasConDetalles.observe(viewLifecycleOwner) { lista ->
                fechas.clear()
                fechas.add("Todas")
                fechas.addAll(lista.map { it.cita.fecha }.distinct())
                (binding.autoFiltroFecha.adapter as? ArrayAdapter<String>)?.notifyDataSetChanged()
            }
        }

        val fechaAdapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, fechas)
        binding.autoFiltroFecha.setAdapter(fechaAdapter)
        binding.autoFiltroFecha.setOnItemClickListener { _, _, position, _ ->
            val selected = if (position == 0) null else fechas[position]
            viewModel.setFilterFecha(selected)
        }

        // 👥 Filtro tipo cita
        val tipos = listOf("Todos", "Con cliente", "WalkIn")
        val tipoAdapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, tipos)
        binding.autoFiltroTipo.setAdapter(tipoAdapter)
        binding.autoFiltroTipo.setOnItemClickListener { _, _, position, _ ->
            val selected = when (tipos[position]) {
                "Con cliente" -> "Con cliente"
                "WalkIn" -> "WalkIn"
                else -> null
            }
            viewModel.setFilterTipo(selected)
        }
    }

    private fun setupObservers() {
        viewModel.filteredCitas.observe(viewLifecycleOwner) { lista ->
            adapter.updateData(lista)
            binding.recyclerCitas.visibility = if (lista.isEmpty()) View.GONE else View.VISIBLE
            binding.emptyState.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun setupFab() {
        binding.fabAgregarCita.setOnClickListener {
            val bottomSheet = NuevaCitaBottomSheet(viewModel)
            bottomSheet.show(parentFragmentManager, "NuevaCitaBottomSheet")
        }
    }

    private fun onEditCita(cita: CitaConDetalles) {
        showPlaceholderDialog("Editar cita", "Aquí se podrá editar la cita de ${cita.cliente?.nombre ?: cita.vehiculo?.placa}.")
    }

    private fun onCompleteCita(cita: CitaConDetalles) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Marcar como completada")
            .setMessage("¿Deseas marcar esta cita como completada?")
            .setPositiveButton("Sí") { _, _ ->
                viewModel.markCompleted(cita.cita)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun onDeleteCita(cita: CitaConDetalles) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar cita")
            .setMessage("¿Deseas eliminar la cita de ${cita.cliente?.nombre ?: cita.vehiculo?.placa}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteCita(cita.cita)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showPlaceholderDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}