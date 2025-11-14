package com.quirozrodriguez.carwashmanagement.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.quirozrodriguez.carwashmanagement.data.local.entities.CategoriaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity

data class CategoriaConProductos(
    @Embedded val categoria: CategoriaEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "categoriaId"
    )
    val productos: List<ProductoEntity>
)