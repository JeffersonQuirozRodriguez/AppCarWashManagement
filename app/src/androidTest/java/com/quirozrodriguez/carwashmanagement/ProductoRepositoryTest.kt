package com.quirozrodriguez.carwashmanagement

import android.util.Log
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quirozrodriguez.carwashmanagement.data.local.CarwashDatabase
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseProductoService
import com.quirozrodriguez.carwashmanagement.data.repository.ProductoRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductoRepositoryTest {

    private lateinit var db: CarwashDatabase
    private lateinit var productoRepository: ProductoRepository

    @Before
    fun setup() {
        // Base de datos en memoria para pruebas
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CarwashDatabase::class.java
        ).build()

        val productoDao = db.productoDao()
        productoRepository = ProductoRepository(productoDao, FirebaseProductoService())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun probarSyncConFirebase() = runBlocking {
        val nuevoProducto = ProductoEntity(
            id = 1,
            nombre = "Espuma activa",
            cantidad = 20,
            unidad = "litros",
            stockMinimo = 4,
            precioCompra = 40.0
        )

        // Se guardará localmente (Room) y se subirá a Firebase
        productoRepository.addProducto(nuevoProducto)

        // Consultamos productos desde Firebase
        val productosRemotos = FirebaseProductoService().getAllProductos()

        Log.d("SYNC_TEST", "Productos subidos: ${productosRemotos.size}")
        productosRemotos.forEach {
            Log.d("SYNC_TEST", "→ ${it.nombre} - ${it.cantidad}")
        }

        assert(productosRemotos.any { it.id == 1 })
    }
}