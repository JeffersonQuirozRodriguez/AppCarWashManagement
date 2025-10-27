package com.quirozrodriguez.carwashmanagement.ui.servicios

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import com.quirozrodriguez.carwashmanagement.databinding.ItemServicioBinding
class ServiciosAdapter(
    private val onEdit: (ServicioEntity) -> Unit,
    private val onViewPrices: (ServicioEntity) -> Unit,
    private val onToggleActive: (ServicioEntity) -> Unit,
    private val minPriceMap: Map<Int, Double> = emptyMap()  // <-- nuevo
) : ListAdapter<ServicioEntity, ServiciosViewHolder>(DiffCallback) {

    companion object DiffCallback : DiffUtil.ItemCallback<ServicioEntity>() {
        override fun areItemsTheSame(oldItem: ServicioEntity, newItem: ServicioEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ServicioEntity, newItem: ServicioEntity) = oldItem == newItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiciosViewHolder {
        val binding = ItemServicioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServiciosViewHolder(binding, onEdit, onViewPrices, onToggleActive)
    }

    override fun onBindViewHolder(holder: ServiciosViewHolder, position: Int) {
        val servicio = getItem(position)
        val minPrice = minPriceMap[servicio.id]
        holder.bind(servicio, minPrice)
    }
}