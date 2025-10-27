package com.quirozrodriguez.carwashmanagement.ui.servicios

import android.view.View
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.ServicioEntity
import com.quirozrodriguez.carwashmanagement.databinding.ItemServicioBinding
import java.text.NumberFormat
import java.util.Locale

class ServiciosViewHolder(
    private val binding: ItemServicioBinding,
    private val onEdit: (ServicioEntity) -> Unit,
    private val onViewPrices: (ServicioEntity) -> Unit,
    private val onToggleActive: (ServicioEntity) -> Unit,
) : RecyclerView.ViewHolder(binding.root) {

    private val currencyFormatter: NumberFormat = NumberFormat.getCurrencyInstance(Locale("es", "PE"))

    fun bind(servicio: ServicioEntity, minPrice: Double?) {
        val ctx = binding.root.context

        // Nombre, descripción, duración
        binding.tvNombreServicio.text = servicio.nombre
        binding.tvDescripcionServicio.text = servicio.descripcion ?: ctx.getString(R.string.sin_descripcion)
        binding.tvDuracionServicio.text = ctx.getString(R.string.servicio_duracion_format, servicio.duracionMinutos)

        // Precio "Desde"
        if (minPrice != null && minPrice > 0.0) {
            // formatear a moneda local (S/ 25.00)
            binding.tvPrecioServicio.visibility = View.VISIBLE
            val formatted = currencyFormatter.format(minPrice)
            // currencyFormatter suele devolver "S/ 25.00" para Locale("es","PE")
            binding.tvPrecioServicio.text = ctx.getString(R.string.servicio_precio_desde_format, formatted)
        } else {
            // si no hay precios, ocultar o mostrar "Sin precios"
            binding.tvPrecioServicio.visibility = View.VISIBLE
            binding.tvPrecioServicio.text = ctx.getString(R.string.servicio_precio_sin_registro)
        }

        // Estado visual y botón
        if (servicio.activo) {
            binding.tvEstadoServicio.text = ctx.getString(R.string.servicio_estado_activo)
            binding.tvEstadoServicio.setBackgroundResource(R.drawable.bg_status_active)
            binding.tvEstadoServicio.setTextColor(ContextCompat.getColor(ctx, R.color.teal_700))
            binding.btnEliminarServicio.setImageResource(R.drawable.ic_delete)
            binding.btnEliminarServicio.setColorFilter(ContextCompat.getColor(ctx, R.color.red_medium))
            binding.btnEliminarServicio.contentDescription = ctx.getString(R.string.eliminar_servicio)
        } else {
            binding.tvEstadoServicio.text = ctx.getString(R.string.servicio_estado_inactivo)
            binding.tvEstadoServicio.setBackgroundResource(R.drawable.bg_status_inactive)
            binding.tvEstadoServicio.setTextColor(ContextCompat.getColor(ctx, R.color.gray_medium))
            binding.btnEliminarServicio.setImageResource(R.drawable.ic_restore)
            binding.btnEliminarServicio.setColorFilter(ContextCompat.getColor(ctx, R.color.teal_700))
            binding.btnEliminarServicio.contentDescription = ctx.getString(R.string.restaurar_servicio)
        }

        // Icono (puedes personalizar por tipo)
        binding.ivIconoServicio.setImageResource(R.drawable.ic_clean_car)

        // Listeners
        binding.btnEditarServicio.setOnClickListener { onEdit(servicio) }
        binding.btnVerPreciosServicio.setOnClickListener { onViewPrices(servicio) }
        binding.btnEliminarServicio.setOnClickListener { onToggleActive(servicio) }
    }
}