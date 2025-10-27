package com.quirozrodriguez.carwashmanagement.ui.inicio

import android.view.View
import android.widget.TextView
import com.quirozrodriguez.carwashmanagement.R

class InicioViewHolder(view: View) {
    val tvTotalLavados: TextView = view.findViewById(R.id.tvTotalLavados)
    val tvLavadosHoy: TextView = view.findViewById(R.id.tvLavadosHoy)
    val tvLavadosCompletados: TextView = view.findViewById(R.id.tvLavadosCompletados)
    val tvLavadosPendientes: TextView = view.findViewById(R.id.tvLavadosPendientes)
    val tvIngresosTotales: TextView = view.findViewById(R.id.tvIngresosTotales)

    fun bind(
        total: Int?,
        hoy: Int?,
        completados: Int?,
        pendientes: Int?,
        ingresos: Double?
    ) {
        tvTotalLavados.text = "Total de lavados: ${total ?: 0}"
        tvLavadosHoy.text = "Hoy: ${hoy ?: 0}"
        tvLavadosCompletados.text = "Completados: ${completados ?: 0}"
        tvLavadosPendientes.text = "Pendientes: ${pendientes ?: 0}"
        tvIngresosTotales.text = String.format("$%.2f", ingresos ?: 0.0)
    }
}
