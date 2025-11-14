package com.quirozrodriguez.carwashmanagement.ui.citas

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConCliente
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConDetalles
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.databinding.ItemCitaBinding


class CitasAdapter(
    private var citas: List<CitaConDetalles>,
    private val onEdit: (CitaConDetalles) -> Unit,
    private val onComplete: (CitaConDetalles) -> Unit,
    private val onDelete: (CitaConDetalles) -> Unit
) : RecyclerView.Adapter<CitaViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val binding = ItemCitaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CitaViewHolder(binding, onEdit, onComplete, onDelete)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        holder.bind(citas[position])
    }

    override fun getItemCount(): Int = citas.size

    fun updateData(newCitas: List<CitaConDetalles>) {
        citas = newCitas
        notifyDataSetChanged()
    }
}