package com.quirozrodriguez.carwashmanagement.ui.inventario


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity

class InventarioAdapter(
    private var productos: List<ProductoEntity>,
    private val onEditClick: (ProductoEntity) -> Unit,
    private val onDeleteClick: (ProductoEntity) -> Unit
) : RecyclerView.Adapter<InventarioViewHolder>() {

    private var productosOriginales: List<ProductoEntity> = productos

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return InventarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: InventarioViewHolder, position: Int) {
        val producto = productos[position]
        holder.bind(producto, onEditClick, onDeleteClick)
    }

    override fun getItemCount(): Int = productos.size

    fun filter(query: String, unidadFiltro: String?) {
        val listaFiltrada = productosOriginales.filter {
            val coincideNombre = it.nombre.contains(query, ignoreCase = true)
            val coincideUnidad = unidadFiltro == "Todos" || unidadFiltro == null || it.unidad.contains(unidadFiltro, ignoreCase = true)
            coincideNombre && coincideUnidad
        }
        updateData(listaFiltrada)
    }

    fun updateData(newList: List<ProductoEntity>) {
        productos = newList
        productosOriginales = newList // 🔥 ahora actualiza también la lista base
        notifyDataSetChanged()
    }
}
