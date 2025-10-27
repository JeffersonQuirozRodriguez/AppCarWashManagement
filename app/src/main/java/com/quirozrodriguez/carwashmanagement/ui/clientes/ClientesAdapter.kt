package com.quirozrodriguez.carwashmanagement.ui.clientes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.databinding.ItemClienteBinding

class ClientesAdapter(
    private val onEditar: (ClienteEntity) -> Unit,
    private val onEliminar: (ClienteEntity) -> Unit,
    private val onVerDetalles: (ClienteEntity) -> Unit
) : ListAdapter<ClienteEntity, ClientesViewHolder>(DiffCallback) {

    // Mapa: idCliente → Lista de pares (tipoVehiculo, placa)
    private var mapVehiculosPorCliente: Map<Int, List<Pair<String, String>>> = emptyMap()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientesViewHolder {
        val binding = ItemClienteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ClientesViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ClientesViewHolder, position: Int) {
        val cliente = getItem(position)
        val vehiculos = mapVehiculosPorCliente[cliente.id] ?: emptyList()
        holder.bind(cliente, onEditar, onEliminar, onVerDetalles, vehiculos)
    }

    fun updateVehiculos(map: Map<Int, List<Pair<String, String>>>) {
        this.mapVehiculosPorCliente = map
        notifyDataSetChanged()
    }

    companion object DiffCallback : DiffUtil.ItemCallback<ClienteEntity>() {
        override fun areItemsTheSame(oldItem: ClienteEntity, newItem: ClienteEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ClienteEntity, newItem: ClienteEntity): Boolean =
            oldItem == newItem
    }
}