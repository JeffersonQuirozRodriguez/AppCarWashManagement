package com.quirozrodriguez.carwashmanagement

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quirozrodriguez.carwashmanagement.data.local.CarwashDatabase
import com.quirozrodriguez.carwashmanagement.data.local.dao.ProductoDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class ProductoLocalDBTest {
    private lateinit var db: CarwashDatabase
    private lateinit var productoDao: ProductoDAO

    @Before
    fun createBd(){
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, CarwashDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        //Inicializando el DAO
        productoDao = db.productoDao()
    }

    @After
    fun closeDb(){
        db.close()
    }

    @Test
    //Insertar y leer producto:
    fun insertarYLeerProducto() = runBlocking{
        val producto = ProductoEntity(
            id = 1,
            nombre = "Producto 1",
            cantidad = 10,
            unidad = "unidades",
            stockMinimo = 5,
            precioCompra = 10.0
        )
        productoDao.insertProducto(producto)
        //Obtener el producto
        val productoObtenido = productoDao.getProductoById(1).first()
        //Verificar que los datos sean correctos
        assertEquals("Producto 1", productoObtenido.nombre)
        assertEquals(10, productoObtenido.cantidad)
    }
    //Actualizar Producto
    @Test
    fun actualizarProducto() = runBlocking {
        val producto = ProductoEntity(
            id = 2,
            nombre = "Producto 2",
            cantidad = 20,
            unidad = "unidades",
            stockMinimo = 5,
            precioCompra = 20.0
        )
        productoDao.insertProducto(producto)
        //Actualizar el producto
        val productoActualizado = producto.copy(nombre = "Producto Actualizado")
        productoDao.updateProducto(productoActualizado)
        //Obtener el producto
        val productoObtenido = productoDao.getProductoById(2).first()
        //Verificar que los datos sean correctos
        assertEquals("Producto Actualizado", productoObtenido.nombre)
    }
    //Eliminar producto
    @Test
    fun eliminarProducto() = runBlocking {
        val producto = ProductoEntity(
            id = 3,
            nombre = "Producto 3",
            cantidad = 30,
            unidad = "unidades",
            stockMinimo = 5,
            precioCompra = 30.0
        )
        productoDao.insertProducto(producto)
        //Eliminar el producto
        productoDao.deleteProducto(producto)
        //Verificar que el producto no esté en la base de datos
        val productos = productoDao.getAllProductos().first()
        assertTrue { productos.none { it.id == 3 } }
    }
}