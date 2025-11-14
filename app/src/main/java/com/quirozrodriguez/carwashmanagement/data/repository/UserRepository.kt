package com.quirozrodriguez.carwashmanagement.data.repository

import com.quirozrodriguez.carwashmanagement.data.local.dao.UserDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.UserEntity
import com.quirozrodriguez.carwashmanagement.data.local.enumclass.RolUsuario
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseAuthService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseUserService

class UserRepository(
    private val userDao: UserDAO,
    private val authService: FirebaseAuthService,
    private val userService: FirebaseUserService

    ) {
    suspend fun registerUser(nombre: String, email: String, password: String): Boolean {
        val user = authService.registerUser(email, password)
        user?.let {
            val data = mapOf(
                "uid" to it.uid,
                "nombre" to nombre,
                "email" to email,
                "rol" to "Administrador"
            )
            userService.saveUserData(it.uid, data)
            userDao.insertUser(UserEntity(nombre = nombre, email = email, password = password, rol = RolUsuario.ADMINISTRADOR))
            return true
        }
        return false
    }
    suspend fun loginUser(email: String, password: String): Boolean {
        val user = authService.loginUser(email, password)
        user?.let {
            val info = userService.getUserData(it.uid)
            userDao.insertUser(
                UserEntity(
                    nombre = info?.get("nombre") as? String ?: "Admin",
                    email = email,
                    password = password,
                    rol = RolUsuario.valueOf((info?.get("rol") as? String)?.uppercase() ?: "ADMINISTRADOR")
                )
            )
            return true
        }
        return false
    }

    suspend fun getCurrentUserLocal() = userDao.getUser()

    suspend fun logout() {
        authService.logout()   // 🔹 Cierra sesión en Firebase
        userDao.clearUser()   // 🔹 Limpia el usuario guardado localmente en Room
    }


}
