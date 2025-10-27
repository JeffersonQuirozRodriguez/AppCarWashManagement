package com.quirozrodriguez.carwashmanagement.ui.clientes

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.databinding.ItemClienteBinding
import java.text.SimpleDateFormat
import java.util.Locale

class ClientesViewHolder(
    private val binding: ItemClienteBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(
        cliente: ClienteEntity,
        onEditar: (ClienteEntity) -> Unit,
        onEliminar: (ClienteEntity) -> Unit,
        onVerDetalles: (ClienteEntity) -> Unit,
        listaVehiculos: List<Pair<String, String>> = emptyList()
    ) {
        binding.apply {
            tvNombreCliente.text = cliente.nombre ?: "Sin nombre"
            tvTelefonoCliente.text = cliente.telefono ?: "—"

            tvUltimoServicio.text = cliente.fechaUltimoServicio?.let {
                "Último servicio: $it"
            } ?: "Sin servicios aún"

            tvTipoCliente.text =
                if (cliente.fechaUltimoServicio != null) "Frecuente" else "Nuevo"

            // Vehículos asociados
            if (listaVehiculos.isNotEmpty()) {
                val primero = listaVehiculos.first()
                val restantes = listaVehiculos.size - 1
                val texto = if (restantes > 0)
                    "${primero.first} ${primero.second} + $restantes vehículos más"
                else
                    "${primero.first} ${primero.second}"

                tvVehiculosCliente.text = texto
            } else {
                tvVehiculosCliente.text = "Sin vehículos registrados"
            }

            // Botones
            btnEditarCliente.setOnClickListener { onEditar(cliente) }
            btnEliminarCliente.setOnClickListener { onEliminar(cliente) }
            btnVerDetallesCliente.setOnClickListener { onVerDetalles(cliente) }
        }
    }

    private fun formatHora(hora: String?): String {
        if (hora.isNullOrBlank()) return "-"
        return try {
            val input = SimpleDateFormat("HH:mm", Locale.getDefault())
            val output = SimpleDateFormat("h:mm a", Locale("es", "PE"))
            val date = input.parse(hora)
            output.format(date!!).replace("AM", "a. m.").replace("PM", "p. m.")
        } catch (e: Exception) {
            hora
        }
    }
}