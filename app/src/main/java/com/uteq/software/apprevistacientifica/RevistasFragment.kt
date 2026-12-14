package com.uteq.software.apprevistacientifica

import com.uteq.software.apprevistacientifica.Models.Revista
import com.uteq.software.apprevistacientifica.adapters.RevistaAdapter
import org.json.JSONObject

class RevistasFragment : ListaFragment<Revista>() {

    override val nombre = "revistas"

    override val adaptador = RevistaAdapter(datos) { revista ->
        navegar(
            R.id.action_revistas_to_issues,
            "journal_id" to revista.id, "titulo" to revista.nombre
        )
    }

    override fun ruta() = "journals.php"

    override fun convertir(o: JSONObject) = Revista.desde(o)
}
