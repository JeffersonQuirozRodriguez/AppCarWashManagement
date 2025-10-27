package com.quirozrodriguez.carwashmanagement.ui.perfil

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quirozrodriguez.carwashmanagement.data.local.entities.UserEntity
import com.quirozrodriguez.carwashmanagement.data.repository.UserRepository
import kotlinx.coroutines.launch

class PerfilViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _user = MutableLiveData<UserEntity?>()
    val user: LiveData<UserEntity?> get() = _user

    private val _isLoggingOut = MutableLiveData(false)
    val isLoggingOut: LiveData<Boolean> get() = _isLoggingOut

    fun loadUser() {
        viewModelScope.launch {
            _user.value = userRepository.getCurrentUserLocal()
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isLoggingOut.value = true
            userRepository.logout()
            _isLoggingOut.value = false
            _user.value = null
        }
    }
}
class PerfilViewModelFactory(private val userRepository: UserRepository) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PerfilViewModel::class.java)) {
            return PerfilViewModel(userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
