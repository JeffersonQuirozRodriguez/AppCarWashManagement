package com.quirozrodriguez.carwashmanagement.ui.inicio

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.quirozrodriguez.carwashmanagement.databinding.FragmentInicioBinding
import com.quirozrodriguez.carwashmanagement.di.AppContainer

class InicioFragment: Fragment() {
    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    private lateinit var appContainer: AppContainer
    private val viewModel: InicioViewModel by viewModels {
        InicioViewModelFactory(appContainer.citaRepository)
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        appContainer = AppContainer(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("TEST", "✅ InicioFragment cargado")
        //uso it porque solo hay un solo parametro, en este caso el it es el total
        viewModel.totalLavados.observe(viewLifecycleOwner) {
            binding.tvTotalLavados.text = "Total de lavados: $it"
        }

        viewModel.lavadosCompletados.observe(viewLifecycleOwner){
            binding.tvLavadosCompletados.text = "Completados: $it"
        }
        viewModel.lavadosPendientes.observe(viewLifecycleOwner){
            binding.tvLavadosPendientes.text = "Pendientes: $it"
        }
        //Botones (de momento solo logs o placeholders)
        binding.btnNuevaCita.setOnClickListener {
            println("Nueva cita")
        }
        binding.btnVerInventario.setOnClickListener {
            println("Ver inventario")
        }
        binding.btnVerEmpleados.setOnClickListener {
            println("Ver empleados")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}