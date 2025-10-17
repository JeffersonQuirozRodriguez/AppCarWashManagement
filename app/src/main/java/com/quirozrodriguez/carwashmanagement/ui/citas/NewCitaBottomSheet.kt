package com.quirozrodriguez.carwashmanagement.ui.citas

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.quirozrodriguez.carwashmanagement.CarwashApp
import com.quirozrodriguez.carwashmanagement.R
import com.quirozrodriguez.carwashmanagement.data.local.entities.CitaEntity
import com.quirozrodriguez.carwashmanagement.data.local.entities.ClienteEntity
import com.quirozrodriguez.carwashmanagement.databinding.BottomsheetNewCitaBinding
import com.quirozrodriguez.carwashmanagement.ui.clientes.ClienteViewModel
import com.quirozrodriguez.carwashmanagement.ui.clientes.ClienteViewModelFactory

import java.util.Calendar

class NewCitaBottomSheet(
    private val onCitaCreada: (CitaEntity) -> Unit
) : BottomSheetDialogFragment() {

}
