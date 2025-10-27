package com.quirozrodriguez.carwashmanagement.auth

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.quirozrodriguez.carwashmanagement.R

import android.content.Intent

import android.view.View
import android.widget.*
import androidx.activity.viewModels

import androidx.lifecycle.Observer

import com.quirozrodriguez.carwashmanagement.ui.main.MainActivity

import com.quirozrodriguez.carwashmanagement.CarwashApp
import com.quirozrodriguez.carwashmanagement.ui.auth.LoginActivity
import com.quirozrodriguez.carwashmanagement.ui.auth.UserViewModel
import com.quirozrodriguez.carwashmanagement.ui.auth.UserViewModelFactory

class RegisterActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvGoToLogin: TextView
    private lateinit var progressBar: ProgressBar

    private val viewModel: UserViewModel by viewModels {
        UserViewModelFactory((application as CarwashApp).appContainer.userRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        initUI()
        setupObservers()

        btnRegister.setOnClickListener {
            val nombre = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirm = etConfirmPassword.text.toString()

            if (password != confirm) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.register(nombre, email, password)
        }

        tvGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun initUI() {
        etName = findViewById(R.id.etNameRegister)
        etEmail = findViewById(R.id.etEmailRegister)
        etPassword = findViewById(R.id.etPasswordRegister)
        etConfirmPassword = findViewById(R.id.etConfirmPasswordRegister)
        btnRegister = findViewById(R.id.btnRegister)
        tvGoToLogin = findViewById(R.id.tvGoToLogin)

        // Simple ProgressBar para indicar carga
        progressBar = ProgressBar(this).apply {
            visibility = View.GONE
        }
        (findViewById<LinearLayout>(R.id.main)).addView(progressBar)
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this, Observer { loading ->
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            btnRegister.isEnabled = !loading
        })

        viewModel.error.observe(this, Observer { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        })

        viewModel.isLoggedIn.observe(this, Observer { logged ->
            if (logged) {
                // Registro exitoso → ir al MainActivity
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        })
    }
}
