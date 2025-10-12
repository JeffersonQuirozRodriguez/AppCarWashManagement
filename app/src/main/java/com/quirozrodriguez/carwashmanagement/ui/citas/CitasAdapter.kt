package com.quirozrodriguez.carwashmanagement.ui.citas

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaConCliente
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.databinding.ItemCitaBinding


class CitasAdapter(
    private var citas: List<CitaConCliente>,
    private val onCompletarClick: (CitaEntity) -> Unit,
    private val onEliminarClick: (CitaEntity) -> Unit
) : RecyclerView.Adapter<CitasAdapter.CitasViewHolder>() {
    inner class CitasViewHolder(private val binding: ItemCitaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CitaConCliente) {
            val cita = item.cita
            val cliente = item.cliente

            val clienteText = when {
                cita.isWalkIn -> "Walk-In"
                cliente?.nombre.isNullOrBlank() -> "Sin registrar"
                else -> cliente.nombre
            }

            binding.tvCliente.text = "Cliente: $clienteText"
            binding.tvVehiculo.text = "Vehículo: ${cita.tipoVehiculo}"
            binding.tvServicio.text = "Servicio: ${cita.servicio}"
            binding.tvEstado.text = "Estado: ${cita.estado}"

            binding.btnCompletar.setOnClickListener { onCompletarClick(cita) }
            binding.btnEliminar.setOnClickListener { onEliminarClick(cita) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitasViewHolder {
        val binding = ItemCitaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CitasViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CitasViewHolder, position: Int) {
        holder.bind(citas[position]) // ✅ AHORA ES CORRECTO
    }

    override fun getItemCount(): Int = citas.size

    fun updateData(newCitas: List<CitaConCliente>) { // <-- Recibe CitaConCliente
        citas = newCitas // ERROR: Intentas asignar List<CitaConCliente> a List<CitaEntity>
        notifyDataSetChanged()
    }
}