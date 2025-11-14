package com.quirozrodriguez.carwashmanagement

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quirozrodriguez.carwashmanagement.data.local.CarwashDatabase
import com.quirozrodriguez.carwashmanagement.data.local.dao.ClienteDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
/*
@RunWith(AndroidJUnit4::class)
class CarwashDatabaseTest {

    private lateinit var db: CarwashDatabase
    private lateinit var clienteDao: ClienteDAO

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, CarwashDatabase::class.java)
            .allowMainThreadQueries() // Solo para pruebas
            .build()
        clienteDao = db.clienteDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    // 🧪 1. Insertar y leer cliente
    @Test
    fun insertarYLeerCliente() = runBlocking {
        val cliente = ClienteEntity(
            id = 1,
            nombre = "Jefferson",
            placa = "ABC-123",
            telefono = "999888777",
            tipoVehiculo = "Auto",
            fechaUltimoServicio = "06/06/2025"
        )

        clienteDao.insertCliente(cliente)
        val clienteObtenido = clienteDao.getClienteById(1).first()

        assertEquals("Jefferson", clienteObtenido.nombre)
        assertEquals("ABC-123", clienteObtenido.placa)
    }

    // 🧪 2. Actualizar cliente
    @Test
    fun actualizarCliente() = runBlocking {
        val cliente = ClienteEntity(
            id = 2,
            nombre = "Luis",
            placa = "XYZ-999",
            telefono = "900111222",
            tipoVehiculo = "Camioneta",
            fechaUltimoServicio = "01/01/2025"
        )
        clienteDao.insertCliente(cliente)

        val clienteActualizado = cliente.copy(nombre = "Luis Actualizado")
        clienteDao.updateCliente(clienteActualizado)

        val clienteObtenido = clienteDao.getClienteById(2).first()
        assertEquals("Luis Actualizado", clienteObtenido.nombre)
    }

    // 🧪 3. Buscar por placa
    @Test
    fun buscarPorPlaca() = runBlocking {
        val cliente = ClienteEntity(
            id = 3,
            nombre = "Maria",
            placa = "AAA-333",
            telefono = "955444333",
            tipoVehiculo = "Moto",
            fechaUltimoServicio = "03/03/2025"
        )
        clienteDao.insertCliente(cliente)

        val resultado = clienteDao.searchClienteByPlaca("AAA").first()
        assertTrue(resultado.isNotEmpty())
        assertEquals("Maria", resultado[0].nombre)
    }

    // 🧪 4. Eliminar cliente
    @Test
    fun eliminarCliente() = runBlocking {
        val cliente = ClienteEntity(
            id = 4,
            nombre = "Carlos",
            placa = "DEL-444",
            telefono = "911222333",
            tipoVehiculo = "Auto",
            fechaUltimoServicio = "05/05/2025"
        )
        clienteDao.insertCliente(cliente)

        clienteDao.deleteCliente(cliente)

        val clientes = clienteDao.getAllClientes().first()
        assertTrue(clientes.none { it.id == 4 })
    }
}
*/