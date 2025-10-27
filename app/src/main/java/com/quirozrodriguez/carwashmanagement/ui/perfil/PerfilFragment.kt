package com.quirozrodriguez.carwashmanagement.ui.perfil

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.quirozrodriguez.carwashmanagement.CarwashApp
import com.quirozrodriguez.carwashmanagement.databinding.FragmentPerfilBinding
import com.quirozrodriguez.carwashmanagement.ui.auth.LoginActivity

class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: PerfilViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appContainer = (requireActivity().application as CarwashApp).appContainer
        val factory = PerfilViewModelFactory(appContainer.userRepository)
        viewModel = ViewModelProvider(this, factory)[PerfilViewModel::class.java]

        setupObservers()
        setupListeners()
        viewModel.loadUser()
    }

    private fun setupObservers() {
        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                binding.tvNombre.text = it.nombre
                binding.tvEmail.text = it.email
                binding.tvRol.text = it.rol ?: "Usuario"
            }
        }

        viewModel.isLoggingOut.observe(viewLifecycleOwner) { loading ->
            binding.btnLogout.isEnabled = !loading
            binding.progressLogout.visibility = if (loading) View.VISIBLE else View.GONE
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Cerrar sesión")
                .setMessage("¿Deseas cerrar tu sesión?")
                .setPositiveButton("Sí") { _, _ ->
                    viewModel.logout()
                    navigateToLogin()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}