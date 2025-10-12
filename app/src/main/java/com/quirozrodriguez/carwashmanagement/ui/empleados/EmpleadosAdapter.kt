package com.quirozrodriguez.carwashmanagement.ui.empleados

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter   // ✅ usa esta
import androidx.recyclerview.widget.RecyclerView
import com.quirozrodriguez.carwashmanagement.data.local.entities.EmpleadoEntity
import com.quirozrodriguez.carwashmanagement.databinding.ItemEmpleadoBinding

class EmpleadosAdapter ( private val onEdit: (EmpleadoEntity) -> Unit,
                         private val onDelete: (EmpleadoEntity) -> Unit
) : ListAdapter<EmpleadoEntity, EmpleadosAdapter.ViewHolder>(DiffCallback()) {

    class ViewHolder(val binding: ItemEmpleadoBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEmpleadoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val empleado = getItem(position)
        holder.binding.tvNombre.text = empleado.nombre
        holder.binding.tvRol.text = empleado.rol
        holder.binding.tvTelefono.text = empleado.telefono

        holder.binding.btnEditar.setOnClickListener { onEdit(empleado) }
        holder.binding.btnEliminar.setOnClickListener { onDelete(empleado) }
    }

    class DiffCallback : DiffUtil.ItemCallback<EmpleadoEntity>() {
        override fun areItemsTheSame(oldItem: EmpleadoEntity, newItem: EmpleadoEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: EmpleadoEntity, newItem: EmpleadoEntity): Boolean =
            oldItem == newItem
    }
}