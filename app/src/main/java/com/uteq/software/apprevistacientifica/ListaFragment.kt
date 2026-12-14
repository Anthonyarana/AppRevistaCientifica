package com.uteq.software.apprevistacientifica

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.uteq.software.apprevistacientifica.api.Api
import org.json.JSONObject

/**
 * Pantalla base para las listas (revistas, ediciones y artículos):
 * consulta el servicio, llena el RecyclerView y muestra el estado.
 * Al volver atrás conserva los datos y no vuelve a descargarlos.
 */
abstract class ListaFragment<T> : Fragment(R.layout.fragment_lista) {

    protected val datos = mutableListOf<T>()
    protected abstract val adaptador: RecyclerView.Adapter<*>

    /** Nombre en plural para los mensajes, por ejemplo "revistas". */
    protected abstract val nombre: String

    /** Ruta del servicio, por ejemplo "journals.php". */
    protected abstract fun ruta(): String

    protected abstract fun convertir(o: JSONObject): T

    private var mensaje: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<RecyclerView>(R.id.lista).apply {
            layoutManager = LinearLayoutManager(context)
            adapter = adaptador
        }
        view.findViewById<TextView>(R.id.estado).setOnClickListener { cargar() }

        if (datos.isEmpty()) cargar() else mostrar(mensaje)
    }

    private fun cargar() {
        mostrar("Cargando $nombre…")
        Api.cancelar(requireContext(), this)
        Api.get(requireContext(), this, ruta(), { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(convertir(it)) }
            adaptador.notifyDataSetChanged()
            mensaje = if (datos.isEmpty()) "Sin $nombre · Tocar para actualizar"
            else "${datos.size} $nombre · Tocar para actualizar"
            mostrar(mensaje)
        }, {
            mensaje = "$it · Tocar para reintentar"
            mostrar(mensaje)
        })
    }

    private fun mostrar(texto: String?) {
        view?.findViewById<TextView>(R.id.estado)?.text = texto
    }

    /** Navega solo si la acción existe desde la pantalla actual (evita fallos por doble toque). */
    protected fun navegar(accion: Int, vararg args: Pair<String, String>) {
        val nav = findNavController()
        if (nav.currentDestination?.getAction(accion) == null) return
        val bundle = Bundle()
        for ((clave, valor) in args) bundle.putString(clave, valor)
        nav.navigate(accion, bundle)
    }

    override fun onDestroyView() {
        Api.cancelar(requireContext(), this)
        super.onDestroyView()
    }
}
