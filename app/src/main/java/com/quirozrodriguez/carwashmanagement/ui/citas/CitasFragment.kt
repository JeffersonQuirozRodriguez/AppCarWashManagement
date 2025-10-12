package com.quirozrodriguez.carwashmanagement.ui.citas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.quirozrodriguez.carwashmanagement.CarwashApp
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.databinding.FragmentCitasBinding

class CitasFragment: Fragment() {

    private var _binding: FragmentCitasBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: CitaViewModel
    private lateinit var adapter: CitasAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCitasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Obtener container global
        val appContainer = (requireActivity().application as CarwashApp).appContainer
        val factory = CitaViewModelFactory(appContainer.citaRepository)
        viewModel = ViewModelProvider(this, factory)[CitaViewModel::class.java]

        // Configurar RecyclerView
        adapter = CitasAdapter(
            citas = emptyList(),
            onCompletarClick = { cita -> completarCita(cita) },
            onEliminarClick = { cita -> eliminarCita(cita) }
        )

        binding.rvCitas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCitas.adapter = adapter

        // Observar datos
        viewModel.citasConClientes.observe(viewLifecycleOwner) { lista ->
            if (lista.isNullOrEmpty()) {
                binding.tvEmptyList.visibility = View.VISIBLE
            } else {
                binding.tvEmptyList.visibility = View.GONE
                adapter.updateData(lista)
            }
        }

        // Botón agregar (provisional)
        binding.fabAddCita.setOnClickListener {
            val dialog = NewCitaBottomSheet { nuevaCita ->
                viewModel.addCita(nuevaCita)
                Toast.makeText(requireContext(), "Cita agregada correctamente", Toast.LENGTH_SHORT).show()
            }
            dialog.show(parentFragmentManager, "NewCitaBottomSheet")
        }
    }

    private fun completarCita(cita: CitaEntity) {
        val actualizada = cita.copy(estado = "Completado")
        viewModel.updateCita(actualizada)
        Toast.makeText(requireContext(), "Cita completada", Toast.LENGTH_SHORT).show()
    }

    private fun eliminarCita(cita: CitaEntity) {
        viewModel.deleteCita(cita)
        Toast.makeText(requireContext(), "Cita eliminada", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}