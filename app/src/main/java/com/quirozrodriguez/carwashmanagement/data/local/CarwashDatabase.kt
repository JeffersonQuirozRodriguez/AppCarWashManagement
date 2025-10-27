package com.quirozrodriguez.carwashmanagement.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.quirozrodriguez.carwashmanagement.data.local.dao.CitaDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.ClienteDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.EmpleadoDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.ProductoDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.ServicioDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.ServicioPrecioDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.UserDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.VehiculoDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioPrecioEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.UserEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.VehiculoEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        EmpleadoEntity::class,
        ClienteEntity::class,
        ProductoEntity::class,
        VehiculoEntity::class,
        ServicioEntity::class,
        ServicioPrecioEntity::class,
        CitaEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class CarwashDatabase: RoomDatabase() {

    abstract fun userDao(): UserDAO
    abstract fun empleadoDao(): EmpleadoDAO
    abstract fun productoDao(): ProductoDAO
    abstract fun citaDao(): CitaDAO
    abstract fun clienteDao(): ClienteDAO

    abstract fun vehiculoDao(): VehiculoDAO
    abstract fun servicioDao(): ServicioDAO
    abstract fun servicioPrecioDao(): ServicioPrecioDAO

    companion object {
        @Volatile
        private var INSTANCE: CarwashDatabase? = null
        // ✅ Aquí defines la migración
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Agregar nuevas columnas a la tabla clientes
                database.execSQL("ALTER TABLE clientes ADD COLUMN email TEXT")
                database.execSQL("ALTER TABLE clientes ADD COLUMN direccion TEXT")
            }
        }
        fun getInstance(context: Context): CarwashDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CarwashDatabase::class.java,
                    "carwash_db"
                )
                    .addMigrations(MIGRATION_3_4) // solo migraciones seguras
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { prepopulateDatabase(it) }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }




        // ✅ Mueve aquí la función para que sea accesible
        private suspend fun prepopulateDatabase(db: CarwashDatabase) {
            val servicioDao = db.servicioDao()
            val precioDao = db.servicioPrecioDao()

            val servicios = listOf(
                ServicioEntity(nombre = "Lavado exterior", descripcion = "Limpieza completa de carrocería con champú especializado.", tipoServicio = "Básico", duracionMinutos = 30, activo = true),
                ServicioEntity(nombre = "Encerado y abrillantado", descripcion = "Aplicación de cera y pulido para mantener el brillo del vehículo.", tipoServicio = "Premium", duracionMinutos = 45, activo = true),
                ServicioEntity(nombre = "Aspirado interior", descripcion = "Limpieza interna de asientos, alfombrillas y maletera.", tipoServicio = "Básico", duracionMinutos = 25, activo = true)
            )

            val insertedIds = servicios.map { servicioDao.insertServicio(it) }

            val precios = listOf(
                ServicioPrecioEntity(servicioId = insertedIds[0].toInt(), tipoVehiculo = "Auto", precio = 20.0),
                ServicioPrecioEntity(servicioId = insertedIds[0].toInt(), tipoVehiculo = "Camioneta", precio = 25.0),
                ServicioPrecioEntity(servicioId = insertedIds[0].toInt(), tipoVehiculo = "Moto", precio = 10.0),

                ServicioPrecioEntity(servicioId = insertedIds[1].toInt(), tipoVehiculo = "Auto", precio = 35.0),
                ServicioPrecioEntity(servicioId = insertedIds[1].toInt(), tipoVehiculo = "Camioneta", precio = 45.0),
                ServicioPrecioEntity(servicioId = insertedIds[1].toInt(), tipoVehiculo = "Moto", precio = 25.0),

                ServicioPrecioEntity(servicioId = insertedIds[2].toInt(), tipoVehiculo = "Auto", precio = 15.0),
                ServicioPrecioEntity(servicioId = insertedIds[2].toInt(), tipoVehiculo = "Camioneta", precio = 20.0),
                ServicioPrecioEntity(servicioId = insertedIds[2].toInt(), tipoVehiculo = "Moto", precio = 10.0)
            )

            precios.forEach { precioDao.insertPrecio(it) }
        }
    }




}