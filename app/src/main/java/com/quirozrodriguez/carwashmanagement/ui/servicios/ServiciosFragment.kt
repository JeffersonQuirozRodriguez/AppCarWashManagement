package com.quirozrodriguez.carwashmanagement.ui.servicios

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.quirozrodriguez.carwashmanagement.R

class ServiciosFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Conecta con tu layout
        return inflater.inflate(R.layout.fragment_servicios, container, false)
    }
}