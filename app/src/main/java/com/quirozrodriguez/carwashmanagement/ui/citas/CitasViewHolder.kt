package com.quirozrodriguez.carwashmanagement.ui.citas

import androidx.recyclerview.widget.RecyclerView
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConDetalles
import com.quirozrodriguez.carwashmanagement.data.local.relations.CitaConVehiculoYCliente
import com.quirozrodriguez.carwashmanagement.databinding.ItemCitaBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*


class CitaViewHolder(
    private val binding: ItemCitaBinding,
    private val onEdit: (CitaConDetalles) -> Unit,
    private val onComplete: (CitaConDetalles) -> Unit,
    private val onDelete: (CitaConDetalles) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(data: CitaConDetalles) {
        val cita = data.cita
        val cliente = data.cliente
        val vehiculo = data.vehiculo
        val servicio = data.servicio
        val empleado = data.empleado

        val ctx = binding.root.context

        // NOMBRE / IDENTIFICADOR: prioridad -> cliente.nombre -> placaManual -> placa del vehiculo -> "Walk-In"
        val nombreDisplay = when {
            cliente?.nombre?.isNotBlank() == true -> cliente.nombre
            !cita.placaManual.isNullOrBlank() -> cita.placaManual!!
            !vehiculo?.placa.isNullOrBlank() == true -> vehiculo!!.placa
            else -> ctx.getString(R.string.unknown_client) // o "Walk-In"
        }
        binding.tvClienteNombre.text = "👤 $nombreDisplay"

        // ESTADO
        binding.tvEstado.text = cita.estado

        // TIPO y PLACA: prioridad -> vehiculo(tipo/placa) -> cita.tipoVehiculoManual / cita.placaManual -> placeholders
        val tipoDisplay = vehiculo?.tipoVehiculo
            ?: cita.tipoVehiculoManual
            ?: ctx.getString(R.string.tipo_desconocido) // pon en strings.xml "Desconocido" si prefieres

        val placaDisplay = vehiculo?.placa
            ?: cita.placaManual
            ?: "-"

        binding.tvVehiculo.text = "🚗 $tipoDisplay • $placaDisplay"

        // SERVICIO y PRECIO
        val servicioTexto = servicio?.nombre ?: ctx.getString(R.string.sin_servicio)
        val formatter = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
        val precioTexto = cita.precioAplicado?.let { formatter.format(it) } ?: "—"
        binding.tvServicio.text = "🧽 $servicioTexto — $precioTexto"

        // FECHA y HORA (formatea la hora)
        binding.tvFechaHora.text = "📅 ${cita.fecha} • ${formatHora(cita.hora)}"

        // EMPLEADO
        val empleadoTexto = when {
            empleado?.nombre?.isNotBlank() == true -> empleado.nombre
            cita.empleadoId != null -> "ID ${cita.empleadoId}"
            else -> "-"
        }
        binding.tvEmpleado.text = "👨‍🔧 $empleadoTexto"

        // OBSERVACIONES
        binding.tvObservaciones.text = cita.observaciones.orEmpty()

        // ACCIONES
        binding.btnEditarCita.setOnClickListener { onEdit(data) }
        binding.btnCompletarCita.setOnClickListener { onComplete(data) }
        binding.btnEliminarCita.setOnClickListener { onDelete(data) }
    }

    private fun formatHora(hora: String?): String {
        if (hora.isNullOrBlank()) return "-"
        return try {
            val input = SimpleDateFormat("HH:mm", Locale.getDefault())
            val output = SimpleDateFormat("h:mm a", Locale("es", "PE"))
            val date = input.parse(hora)
            // reemplazamos AM/PM por estilo local
            output.format(date!!).replace("AM", "a. m.").replace("PM", "p. m.")
        } catch (e: Exception) {
            hora
        }
    }
}