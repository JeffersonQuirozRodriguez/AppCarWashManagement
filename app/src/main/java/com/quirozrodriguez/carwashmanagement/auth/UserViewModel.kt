package com.quirozrodriguez.carwashmanagement.ui.auth

import androidx.lifecycle.*
import com.quirozrodriguez.carwashmanagement.data.local.entities.UserEntity
import com.quirozrodriguez.carwashmanagement.data.repository.UserRepository
import kotlinx.coroutines.launch

/**
 * ViewModel para manejar login / register / logout usando UserRepository.
 * Expone LiveData para la UI: isLoading, isLoggedIn, errorMessage y currentUser.
 */
class UserViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isLoggedIn = MutableLiveData(false)
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _currentUser = MutableLiveData<UserEntity?>(null)
    val currentUser: LiveData<UserEntity?> = _currentUser

    // 🔹 Añadimos estos nuevos estados para el logout
    private val _isLoggingOut = MutableLiveData(false)
    val isLoggingOut: LiveData<Boolean> = _isLoggingOut

    private val _logoutCompleted = MutableLiveData<Boolean>()
    val logoutCompleted: LiveData<Boolean> get() = _logoutCompleted

    init {
        // comprobar si hay usuario local al iniciar ViewModel
        viewModelScope.launch {
            try {
                val local = userRepository.getCurrentUserLocal()
                _currentUser.value = local
                _isLoggedIn.value = local != null
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al leer usuario local"
            }
        }
    }

    /** Login con Firebase + guardado local */
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Email y contraseña son requeridos"
            return
        }

        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val success = userRepository.loginUser(email.trim(), password)
                if (success) {
                    val userLocal = userRepository.getCurrentUserLocal()
                    _currentUser.value = userLocal
                    _isLoggedIn.value = true
                } else {
                    _error.value = "Credenciales inválidas"
                    _isLoggedIn.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error en el login"
                _isLoggedIn.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Registro simple */
    fun register(nombre: String, email: String, password: String) {
        if (nombre.isBlank() || email.isBlank() || password.isBlank()) {
            _error.value = "Todos los campos son requeridos"
            return
        }

        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val success = userRepository.registerUser(nombre.trim(), email.trim(), password)
                if (success) {
                    val userLocal = userRepository.getCurrentUserLocal()
                    _currentUser.value = userLocal
                    _isLoggedIn.value = true
                } else {
                    _error.value = "No se pudo registrar el usuario"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al registrar"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Logout: limpia datos remotos y locales */
    fun logout() {
        viewModelScope.launch {
            _isLoggingOut.value = true
            try {
                userRepository.logout()
                _currentUser.value = null
                _isLoggedIn.value = false
                _logoutCompleted.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al cerrar sesión"
            } finally {
                _isLoggingOut.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}

/** Factory para crear UserViewModel pasando el UserRepository desde AppContainer. */
class UserViewModelFactory(private val userRepository: UserRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            return UserViewModel(userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
