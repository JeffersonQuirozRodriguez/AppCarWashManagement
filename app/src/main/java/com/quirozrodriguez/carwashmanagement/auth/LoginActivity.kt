package com.quirozrodriguez.carwashmanagement.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.quirozrodriguez.carwashmanagement.CarwashApp
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.auth.RegisterActivity
import com.quirozrodriguez.carwashmanagement.databinding.ActivityLoginBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

/**
 * Activity de login. Usa UserViewModel para la lógica.
 * Si necesita redirigir al MainActivity (dashboard), se hace al hacer login exitoso.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Obtener repositorio desde AppContainer
        val appContainer = (application as CarwashApp).appContainer
        val factory = UserViewModelFactory(appContainer.userRepository)
        viewModel = ViewModelProvider(this, factory).get(UserViewModel::class.java)

        // Si ya hay usuario local logueado -> abrir MainActivity
        // (esto es rápido y síncrono porque getCurrentUserLocal es suspend; usamos runBlocking corto)
        runBlocking(Dispatchers.IO) {
            val local = appContainer.userRepository.getCurrentUserLocal()
            if (local != null) {
                runOnUiThread {
                    navigateToMain()
                }
            }
        }

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { loading ->
            binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = !loading
        }

        viewModel.error.observe(this) { err ->
            err?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.isLoggedIn.observe(this) { logged ->
            if (logged == true) {
                Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show()
                navigateToMain()
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text?.toString() ?: ""
            val pass = binding.etPassword.text?.toString() ?: ""
            viewModel.login(email, pass)
        }

        binding.tvCreateAccount.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
            // Opcionalmente cerrar LoginActivity para que no vuelva atrás con “atrás”
            // finish()
        }
    }



    private fun navigateToMain() {
        // Reemplaza MainActivity por el activity real donde arranca tu app
        val intent = Intent(this, com.quirozrodriguez.carwashmanagement.ui.main.MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
