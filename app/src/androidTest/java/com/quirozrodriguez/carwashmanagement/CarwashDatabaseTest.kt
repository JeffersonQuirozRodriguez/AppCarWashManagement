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
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CarwashDatabaseTest {

    private lateinit var db: CarwashDatabase
    private lateinit var clienteDao: ClienteDAO

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, CarwashDatabase::class.java)
            .allowMainThreadQueries() // solo para pruebas
            .build()
        clienteDao = db.clienteDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertarYLeerCliente() = runBlocking {
        val cliente = ClienteEntity(
            id = 1,
            nombre = "Jefferson",
            placa = "ABC-123",
            telefono = "999888777",
            tipoVehiculo = "ss",
            fechaUltimoServicio = "06/06/2025"
        )

        clienteDao.insertCliente(cliente)
        val clienteObtenido = clienteDao.getClientesById(1).first()

        Assert.assertEquals("Jefferson", clienteObtenido.nombre)
        Assert.assertEquals("ABC-123", clienteObtenido.placa)
    }
}