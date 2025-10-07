package com.quirozrodriguez.carwashmanagement.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.quirozrodriguez.carwashmanagement.data.local.dao.CitaDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.ClienteDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.EmpleadoDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.ProductoDAO
import com.quirozrodriguez.carwashmanagement.data.local.dao.UserDAO
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.UserEntity

@Database(
    entities = [
        UserEntity::class,
        EmpleadoEntity::class,
        ClienteEntity::class,
        ProductoEntity::class,
        CitaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CarwashDatabase: RoomDatabase() {

    abstract fun userDao(): UserDAO
    abstract fun empleadoDao(): EmpleadoDAO
    abstract fun productoDao(): ProductoDAO
    abstract fun citaDao(): CitaDAO
    abstract fun clienteDao(): ClienteDAO

    companion object{
        @Volatile
        private var INSTANCE: CarwashDatabase? = null

        fun getInstance(context: Context): CarwashDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CarwashDatabase::class.java,
                    "carwash_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }

}