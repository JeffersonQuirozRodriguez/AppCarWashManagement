package com.quirozrodriguez.carwashmanagement.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.quirozrodriguez.carwashmanagement.data.local.entities.CategoriaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.InsumoEntity

data class CategoriaConInsumos(
    @Embedded val categoria: CategoriaEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "categoriaId"
    )
    val insumos: List<InsumoEntity>
)