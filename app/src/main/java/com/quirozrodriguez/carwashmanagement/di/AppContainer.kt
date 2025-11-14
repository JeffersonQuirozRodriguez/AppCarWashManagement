package com.quirozrodriguez.carwashmanagement.di

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.quirozrodriguez.carwashmanagement.data.local.CarwashDatabase

// 🔹 Servicios remotos (Firebase)
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseAuthService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseCategoriaService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseCitaService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseClienteService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseEmpleadoService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseInsumoService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseProductoService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseServicioService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseUserService
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseVehiculoService


// 🔹 Repositorios
import com.quirozrodriguez.carwashmanagement.data.repository.CitaRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ClienteRepository
import com.quirozrodriguez.carwashmanagement.data.repository.EmpleadoRepository
import com.quirozrodriguez.carwashmanagement.data.repository.InsumoRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ProductoRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ServicioRepository
import com.quirozrodriguez.carwashmanagement.data.repository.ServicioPrecioRepository
import com.quirozrodriguez.carwashmanagement.data.repository.UserRepository
import com.quirozrodriguez.carwashmanagement.data.repository.VehiculoRepository
import com.quirozrodriguez.carwashmanagement.data.repository.CategoriaRepository
class AppContainer(context: Context) {

    // Base de datos local
    private val database: CarwashDatabase = CarwashDatabase.getInstance(context)

    // Firestore (solo para los servicios remotos que sí existen)
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    // Remote services (los que listaste)
    private val firebaseAuthService = FirebaseAuthService()
    private val firebaseUserService = FirebaseUserService(firestore)
    private val firebaseClienteService = FirebaseClienteService(firestore)
    private val firebaseEmpleadoService = FirebaseEmpleadoService(firestore)
    private val firebaseProductoService = FirebaseProductoService(firestore)
    private val firebaseCitaService = FirebaseCitaService(firestore)
    private val firebaseServicioService = FirebaseServicioService(firestore)
    private val firebaseVehiculoService = FirebaseVehiculoService(firestore)

    // 🔹 NUEVOS servicios remotos
    private val firebaseInsumoService = FirebaseInsumoService(firestore)
    private val firebaseCategoriaService = FirebaseCategoriaService(firestore)

    // 🧩 Repositorios
    val userRepository = UserRepository(
        database.userDao(),
        firebaseAuthService,     // ✅ AuthService (2do parámetro)
        firebaseUserService      // ✅ UserService (3er parámetro)
    )
    val clienteRepository: ClienteRepository = ClienteRepository(
        database.clienteDao(),
        firebaseClienteService
    )

    val empleadoRepository: EmpleadoRepository = EmpleadoRepository(
        database.empleadoDao(),
        firebaseEmpleadoService
    )

    val productoRepository: ProductoRepository = ProductoRepository(
        database.productoDao(),
        firebaseProductoService
    )

    val citaRepository: CitaRepository = CitaRepository(
        database.citaDao(),
        firebaseCitaService
    )

    val servicioRepository: ServicioRepository = ServicioRepository(
        database.servicioDao(),
        firebaseServicioService
    )

    // ServicioPrecioRepository solo local (no remote service disponible)
    val servicioPrecioRepository: ServicioPrecioRepository = ServicioPrecioRepository(
        database.servicioPrecioDao()
    )

    val vehiculoRepository: VehiculoRepository = VehiculoRepository(
        database.vehiculoDao(),
        firebaseVehiculoService
    )

    // 🧾 Nuevos repositorios agregados ✅
    val insumoRepository = InsumoRepository(
        database.insumoDao(),
        firebaseInsumoService
    )

    val categoriaRepository = CategoriaRepository(
        database.categoriaDao(),
        firebaseCategoriaService
    )
}