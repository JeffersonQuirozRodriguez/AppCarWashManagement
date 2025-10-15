package com.quirozrodriguez.carwashmanagement.ui.inventario


import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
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
    private var listaOriginal = listOf<ProductoEntity>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        // ✅ Inicializamos el Adapter antes de usarlo
        adapter = InventarioAdapter(
            productos = emptyList(),
            onEditClick = { producto -> mostrarDialogoEditar(producto) },
            onDeleteClick = { producto -> viewModel.eliminarProducto(producto) }
        )

        binding.recyclerInventario.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerInventario.adapter = adapter

        // 🔽 Filtro por unidad
        val opcionesUnidad = listOf("Todos", "Litros (L)", "Unidades (u)", "Mililitros (ml)")
        val unidadAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, opcionesUnidad)
        binding.autoFiltroUnidad.setAdapter(unidadAdapter)

        var unidadSeleccionada = "Todos"

        // 🎚️ Escucha los cambios del filtro de unidad
        binding.autoFiltroUnidad.setOnItemClickListener { _, _, position, _ ->
            unidadSeleccionada = opcionesUnidad[position]
            filtrarProductos(binding.searchProducto.query.toString(), unidadSeleccionada)
        }

        // 🔍 Escucha los cambios del texto del buscador
        binding.searchProducto.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filtrarProductos(newText, unidadSeleccionada)
                return true
            }
        })

        // 🧾 Observa los productos desde el ViewModel
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.productos.collectLatest { lista ->
                listaOriginal = lista
                filtrarProductos(binding.searchProducto.query.toString(), unidadSeleccionada)
            }
        }

        // ➕ Acción del FAB
        binding.fabAgregarProducto.setOnClickListener { mostrarDialogoAgregar() }
    }

    private fun filtrarProductos(texto: String?, unidad: String) {
        val textoFiltro = texto.orEmpty().trim()
        var listaFiltrada = listaOriginal

        // Filtra por texto
        if (textoFiltro.isNotEmpty()) {
            listaFiltrada = listaFiltrada.filter {
                it.nombre.contains(textoFiltro, ignoreCase = true)
            }
        }

        // Filtra por unidad (si no es "Todos")
        if (unidad != "Todos") {
            listaFiltrada = listaFiltrada.filter {
                it.unidad.equals(unidad, ignoreCase = true)
            }
        }

        adapter.updateData(listaFiltrada)
    }

    private fun mostrarDialogoAgregar() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_producto, null)
        val nombre = dialogView.findViewById<EditText>(R.id.etNombreProducto)
        val cantidad = dialogView.findViewById<EditText>(R.id.etCantidad)
        val unidadDropdown = dialogView.findViewById<AutoCompleteTextView>(R.id.etUnidad)
        val stockMinimo = dialogView.findViewById<EditText>(R.id.etStockMinimo)

        val unidades = listOf("Litros (L)", "Unidades (u)", "Mililitros (ml)")
        val adapterUnidad = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, unidades)
        unidadDropdown.setAdapter(adapterUnidad)

        AlertDialog.Builder(requireContext())
            .setTitle("Agregar Producto")
            .setView(dialogView)
            .setPositiveButton("Guardar") { dialog, _ ->
                val nuevo = ProductoEntity(
                    nombre = nombre.text.toString(),
                    cantidad = cantidad.text.toString().toIntOrNull() ?: 0,
                    unidad = unidadDropdown.text.toString(),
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
        val unidadDropdown = dialogView.findViewById<AutoCompleteTextView>(R.id.etUnidad)
        val stockMinimo = dialogView.findViewById<EditText>(R.id.etStockMinimo)

        val unidades = listOf("Litros (L)", "Unidades (u)", "Mililitros (ml)")
        val adapterUnidad = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, unidades)
        unidadDropdown.setAdapter(adapterUnidad)

        nombre.setText(producto.nombre)
        cantidad.setText(producto.cantidad.toString())
        unidadDropdown.setText(producto.unidad, false)
        stockMinimo.setText(producto.stockMinimo.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Editar Producto")
            .setView(dialogView)
            .setPositiveButton("Guardar") { dialog, _ ->
                val actualizado = producto.copy(
                    nombre = nombre.text.toString(),
                    cantidad = cantidad.text.toString().toIntOrNull() ?: producto.cantidad,
                    unidad = unidadDropdown.text.toString(),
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

