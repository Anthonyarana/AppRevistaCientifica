package com.uteq.software.apprevistacientifica

import android.net.Uri
import android.widget.Toast
import com.uteq.software.apprevistacientifica.Models.Publicacion
import com.uteq.software.apprevistacientifica.adapters.PublicacionAdapter
import com.uteq.software.apprevistacientifica.utils.Enlaces
import org.json.JSONObject

class PubsFragment : ListaFragment<Publicacion>() {

    override val nombre = "artículos"

    override val adaptador = PublicacionAdapter(datos) { pub ->
        if (!Enlaces.seguro(pub.html)) {
            Toast.makeText(requireContext(), "Enlace HTML no válido", Toast.LENGTH_SHORT).show()
            return@PublicacionAdapter
        }
        navegar(
            R.id.action_pubs_to_html,
            "url" to pub.html, "titulo" to pub.titulo
        )
    }

    override fun ruta(): String {
        val id = requireArguments().getString("issue_id").orEmpty()
        return "pubs.php?i_id=${Uri.encode(id)}"
    }

    override fun convertir(o: JSONObject) = Publicacion.desde(o)
}
