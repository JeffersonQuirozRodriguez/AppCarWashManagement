package com.quirozrodriguez.carwashmanagement.ui.inventario

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.ProductoEntity
import com.quirozrodriguez.carwashmanagement.databinding.FragmentInventarioBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class InventarioFragment : Fragment() {

    private var _binding: FragmentInventarioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InventarioViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    private lateinit var adapter: InventarioAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = InventarioAdapter(
            productos = emptyList(),
            onEditClick = { producto -> mostrarDialogoEditar(producto) },
            onDeleteClick = { producto -> viewModel.eliminarProducto(producto) }
        )

        binding.recyclerInventario.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerInventario.adapter = adapter

        // Observa los productos
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.productos.collectLatest { lista ->
                adapter.updateData(lista)
            }
        }

        // Acción del FAB
        binding.fabAgregarProducto.setOnClickListener {
            mostrarDialogoAgregar()
        }
    }

    private fun mostrarDialogoAgregar() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_producto, null)
        val nombre = dialogView.findViewById<EditText>(R.id.etNombreProducto)
        val cantidad = dialogView.findViewById<EditText>(R.id.etCantidad)
        val unidad = dialogView.findViewById<EditText>(R.id.etUnidad)
        val stockMinimo = dialogView.findViewById<EditText>(R.id.etStockMinimo)

        AlertDialog.Builder(requireContext())
            .setTitle("Agregar Producto")
            .setView(dialogView)
            .setPositiveButton("Guardar") { dialog, _ ->
                val nuevo = ProductoEntity(
                    nombre = nombre.text.toString(),
                    cantidad = cantidad.text.toString().toIntOrNull() ?: 0,
                    unidad = unidad.text.toString(),
                    stockMinimo = stockMinimo.text.toString().toIntOrNull() ?: 5
                )
                viewModel.agregarProducto(nuevo)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogoEditar(producto: ProductoEntity) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_producto, null)
        val nombre = dialogView.findViewById<EditText>(R.id.etNombreProducto)
        val cantidad = dialogView.findViewById<EditText>(R.id.etCantidad)
        val unidad = dialogView.findViewById<EditText>(R.id.etUnidad)
        val stockMinimo = dialogView.findViewById<EditText>(R.id.etStockMinimo)

        // Rellenar con los valores actuales
        nombre.setText(producto.nombre)
        cantidad.setText(producto.cantidad.toString())
        unidad.setText(producto.unidad)
        stockMinimo.setText(producto.stockMinimo.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Editar Producto")
            .setView(dialogView)
            .setPositiveButton("Guardar") { dialog, _ ->
                val actualizado = producto.copy(
                    nombre = nombre.text.toString(),
                    cantidad = cantidad.text.toString().toIntOrNull() ?: producto.cantidad,
                    unidad = unidad.text.toString(),
                    stockMinimo = stockMinimo.text.toString().toIntOrNull() ?: producto.stockMinimo,
                    updatedAt = System.currentTimeMillis()
                )
                viewModel.actualizarProducto(actualizado)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}