package com.quirozrodriguez.carwashmanagement.ui.administracion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.databinding.FragmentAdministracionBinding

class AdministracionFragment : Fragment() {
    private var _binding: FragmentAdministracionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdministracionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnServicios.setOnClickListener {
            findNavController().navigate(R.id.serviciosFragment)
        }
        binding.btnProductos.setOnClickListener {
            findNavController().navigate(R.id.inventarioFragment)
        }
        binding.btnEmpleados.setOnClickListener {
            findNavController().navigate(R.id.empleadosFragment)
        }
        binding.btnPerfil.setOnClickListener {
            findNavController().navigate(R.id.perfilFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}