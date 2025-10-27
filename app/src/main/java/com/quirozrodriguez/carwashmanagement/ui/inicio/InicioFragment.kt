package com.quirozrodriguez.carwashmanagement.ui.inicio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.quirozrodriguez.carwashmanagement.CarwashApp
import com.quirozrodriguez.carwashmanagement.R

class InicioFragment : Fragment() {

    private lateinit var viewModel: InicioViewModel
    private lateinit var viewHolder: InicioViewHolder

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_inicio, container, false)
        viewHolder = InicioViewHolder(view)

        // Inicializar ViewModel
        val citaRepo = (requireActivity().application as CarwashApp).appContainer.citaRepository
        viewModel = ViewModelProvider(this, InicioViewModelFactory(citaRepo))
            .get(InicioViewModel::class.java)

        // Observamos los datos
        viewModel.totalLavados.observe(viewLifecycleOwner) { updateUI() }
        viewModel.lavadosHoy.observe(viewLifecycleOwner) { updateUI() }
        viewModel.lavadosCompletados.observe(viewLifecycleOwner) { updateUI() }
        viewModel.lavadosPendientes.observe(viewLifecycleOwner) { updateUI() }
        viewModel.ingresosTotales.observe(viewLifecycleOwner) { updateUI() }

        // 🔹 Configura botones
        view.findViewById<MaterialButton>(R.id.btnNuevaCita).setOnClickListener {
            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigationView)
            bottomNav.selectedItemId = R.id.citasFragment
        }



        return view
    }

    private fun updateUI() {
        viewHolder.bind(
            total = viewModel.totalLavados.value,
            hoy = viewModel.lavadosHoy.value,
            completados = viewModel.lavadosCompletados.value,
            pendientes = viewModel.lavadosPendientes.value,
            ingresos = viewModel.ingresosTotales.value
        )
    }
}
