package com.quirozrodriguez.carwashmanagement.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.entities.UserEntity
import kotlinx.coroutines.tasks.await

class FirebaseUserService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersRef = db.collection("users")

    suspend fun saveUserData(uid: String, data: Map<String, Any>) {
        usersRef.document(uid).set(data).await()
    }

    suspend fun getUserData(uid: String): Map<String, Any>? {
        val doc = usersRef.document(uid).get().await()
        return if (doc.exists()) doc.data else null
    }


}

