package com.quirozrodriguez.carwashmanagement

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import com.quirozrodriguez.carwashmanagement.data.remote.FirebaseProductoService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FirebaseProductoTest {
    private val firebaseService = FirebaseProductoService()
    @Test
    fun probarSubidaYLectura(){
        CoroutineScope(Dispatchers.IO).launch{
            val producto = ProductoEntity(
                id = 1,
                nombre = "Producto 1",
                cantidad = 10,
                unidad = "unidades",
                stockMinimo = 5,
                precioCompra = 10.0
            )

            //Subir a firebase
            firebaseService.uploadProducto(producto)
            //Leer todos los productos
            val productosFirebase  = firebaseService.getAllProductos()

            Log.d("FirebaseProductoTest", "Productos en Firebase: ${productosFirebase.size}")
            productosFirebase.forEach {
                Log.d("🔥 FIREBASE_TEST", "→ ${it.nombre} - ${it.cantidad}")
            }
        }
    }


}


