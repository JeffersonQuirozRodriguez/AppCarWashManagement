package com.quirozrodriguez.carwashmanagement.ui.servicios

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
import com.google.android.material.snackbar.Snackbar
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.CarwashDatabase
import com.quirozrodriguez.carwashmanagement.data.repository.ServicioPrecioRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ServicioRepository
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseServicioService
import com.quirozrodriguez.carwashmanagement.databinding.FragmentServiciosBinding
import kotlinx.coroutines.launch

class ServiciosFragment : Fragment() {

    private var _binding: FragmentServiciosBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ServiciosAdapter

    private val viewModel: ServiciosViewModel by viewModels {
        val db = CarwashDatabase.getInstance(requireContext())
        val firebaseService = FirebaseServicioService() // <-- aquí
        ServiciosViewModelFactory(
            ServicioRepository(db.servicioDao(), firebaseService), // <-- ahora sí
            ServicioPrecioRepository(db.servicioPrecioDao())
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServiciosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchView()
        setupFilters()
        setupFab()

        viewModel.filteredServicios.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
            binding.emptyStateServicios.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun setupRecyclerView() {
        adapter = ServiciosAdapter(
            onEdit = { showEditDialog(it) },
            onViewPrices = { showPricesDialog(it) },
            onToggleActive = { confirmToggle(it) }
        )

        binding.recyclerServicios.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ServiciosFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupSearchView() {
        val searchView = binding.searchServicio
        val searchEditTextId = searchView.context.resources.getIdentifier("android:id/search_src_text", null, null)
        val searchEditText = searchView.findViewById<View>(searchEditTextId) as? android.widget.EditText
        searchEditText?.addTextChangedListener { query ->
            viewModel.setSearchQuery(query.toString())
        }
    }

    private fun setupFilters() {
        val tipos = listOf("Básico", "Premium", "Full")
        val estados = listOf("Todos", "Activo", "Inactivo")

        binding.autoFiltroTipo.setAdapter(ArrayAdapter(requireContext(), R.layout.list_item_dropdown, tipos))
        binding.autoFiltroEstado.setAdapter(ArrayAdapter(requireContext(), R.layout.list_item_dropdown, estados))

        binding.autoFiltroTipo.setOnItemClickListener { _, _, pos, _ ->
            viewModel.setFilterTipo(if (pos == -1) null else tipos[pos])
        }

        binding.autoFiltroEstado.setOnItemClickListener { _, _, pos, _ ->
            val estadoSeleccionado = estados[pos]
            viewModel.setFilterEstado(if (estadoSeleccionado == "Todos") null else estadoSeleccionado)
        }
    }

    private fun setupFab() {
        binding.fabAgregarServicio.setOnClickListener { showAddDialog() }
    }

    private fun showAddDialog() {
        val dialog = DialogNuevoServicio(
            servicioExistente = null, // null porque es nuevo
            onServicioGuardado = { servicio ->
                // Opcional: actualizar lista si es necesario
                Snackbar.make(binding.root, "Servicio agregado: ${servicio.nombre}", Snackbar.LENGTH_SHORT).show()
            }
        )
        dialog.show(parentFragmentManager, "DialogNuevoServicio")
    }

    private fun showEditDialog(servicio: ServicioEntity) {
        val dialog = DialogNuevoServicio(
            servicioExistente = servicio,
            onServicioGuardado = { actualizado ->
                Snackbar.make(binding.root, "Servicio actualizado: ${actualizado.nombre}", Snackbar.LENGTH_SHORT).show()
            }
        )
        dialog.show(parentFragmentManager, "DialogNuevoServicio")
    }

    private fun showPricesDialog(servicio: ServicioEntity) {
        Snackbar.make(binding.root, "Ver precios de ${servicio.nombre}", Snackbar.LENGTH_SHORT).show()
    }

    private fun confirmToggle(servicio: ServicioEntity) {
        val mensaje = if (servicio.activo) "¿Deseas desactivar este servicio?" else "¿Deseas restaurar este servicio?"
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Confirmar")
            .setMessage(mensaje)
            .setPositiveButton("Sí") { _, _ ->
                viewModel.toggleServicioActivo(servicio)
                val texto = if (servicio.activo) "Servicio desactivado" else "Servicio restaurado"
                Snackbar.make(binding.root, texto, Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
