package com.uteq.software.apprevistacientifica

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment

/** Pantalla de solo texto: el título y el mensaje vienen del nav_graph (Clientes, Productos). */
class SeccionFragment : Fragment(R.layout.fragment_seccion) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = requireArguments()
        view.findViewById<TextView>(R.id.seccion_titulo).text = args.getString("titulo")
        view.findViewById<TextView>(R.id.seccion_mensaje).text = args.getString("mensaje")
    }
}
