package com.quirozrodriguez.carwashmanagement.di

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.CarwashDatabase
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseCitaService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseClienteService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseEmpleadoService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseProductoService
import com.quirozrodriguez.carwashmanagement.data.repository.CitaRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ClienteRepository
import com.quirozrodriguez.carwashmanagement.data.repository.EmpleadoRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ProductoRepository

class AppContainer(context: Context) {

    private val database = CarwashDatabase.getInstance(context)
    private val firestore = FirebaseFirestore.getInstance()

    // Servicios remotos
    private val firebaseClienteService = FirebaseClienteService(firestore)
    private val firebaseCitaService = FirebaseCitaService(firestore)
    private val firebaseProductoService = FirebaseProductoService(firestore)
    private val firebaseEmpleadoService = FirebaseEmpleadoService(firestore)

    //Repositorios
    val clienteRepository = ClienteRepository(database.clienteDao(), firebaseClienteService)
    val citaRepository = CitaRepository(database.citaDao(), firebaseCitaService)
    val productoRepository = ProductoRepository(database.productoDao(), firebaseProductoService)
    val empleadoRepository = EmpleadoRepository(database.empleadoDao(), firebaseEmpleadoService)
}