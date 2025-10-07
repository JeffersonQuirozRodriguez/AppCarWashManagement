package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class FirebaseAuthService(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
){
    suspend fun registerUser(email: String, password: String): FirebaseUser?{
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        return result.user
    }
    suspend fun loginUser(email: String, password: String): FirebaseUser?{
        val result = auth.signInWithEmailAndPassword(email, password).await()
        return result.user
    }

    fun getCurrentUser(): FirebaseUser?{
        return auth.currentUser
    }

    fun logout(){
        auth.signOut()
    }
}

