package com.quirozrodriguez.carwashmanagement.ui.inventario

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity

class InventarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    private val imgProducto: ImageView = view.findViewById(R.id.imgProducto)
    private val tvNombre: TextView = view.findViewById(R.id.tvNombreProducto)
    private val tvCantidad: TextView = view.findViewById(R.id.tvCantidadProducto)
    private val tvStockMinimo: TextView = view.findViewById(R.id.tvStockMinimo)
    private val btnEditar: ImageButton = view.findViewById(R.id.btnEditarProducto)
    private val btnEliminar: ImageButton = view.findViewById(R.id.btnEliminarProducto)

    fun bind(
        producto: ProductoEntity,
        onEdit: (ProductoEntity) -> Unit,
        onDelete: (ProductoEntity) -> Unit
    ) {
        imgProducto.setImageResource(R.drawable.ic_product_carwash)
        tvNombre.text = producto.nombre
        tvCantidad.text = "Cantidad: ${producto.cantidad} ${producto.unidad}"
        tvStockMinimo.text = "Stock mínimo: ${producto.stockMinimo}"

        btnEditar.setOnClickListener { onEdit(producto) }
        btnEliminar.setOnClickListener { onDelete(producto) }
    }
}