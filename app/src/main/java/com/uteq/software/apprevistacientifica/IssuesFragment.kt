package com.uteq.software.apprevistacientifica

import android.net.Uri
import com.uteq.software.apprevistacientifica.Models.Issue
import com.uteq.software.apprevistacientifica.adapters.IssueAdapter
import org.json.JSONObject

class IssuesFragment : ListaFragment<Issue>() {

    override val nombre = "ediciones"

    override val adaptador = IssueAdapter(datos) { issue ->
        navegar(
            R.id.action_issues_to_pubs,
            "issue_id" to issue.id, "titulo" to issue.titulo
        )
    }

    override fun ruta(): String {
        val id = requireArguments().getString("journal_id").orEmpty()
        return "issues.php?j_id=${Uri.encode(id)}"
    }

    override fun convertir(o: JSONObject) = Issue.desde(o)
}
