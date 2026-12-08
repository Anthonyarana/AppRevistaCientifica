package com.uteq.software.apprevistacientifica

import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.uteq.software.apprevistacientifica.Models.Issue
import com.uteq.software.apprevistacientifica.adapters.IssueAdapter
import com.uteq.software.apprevistacientifica.api.Api


class IssuesActivity : AppCompatActivity() {

    private val datos = mutableListOf<Issue>()
    private val adaptador = IssueAdapter(datos)
    private lateinit var id: String

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        id = intent.getStringExtra("journal_id").orEmpty()
        if (id.isBlank()) { finish(); return }
        configurarLista("Ediciones de la revista", adaptador) { cargar() }
        cargar()
    }

    private fun cargar() {
        val estado = findViewById<TextView>(R.id.estado)
        estado.text = "Cargando ediciones…"

        Api.cancelar(this, this)
        Api.get(this, this, "issues.php?j_id=${Uri.encode(id)}", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Issue.desde(it)) }
            adaptador.notifyDataSetChanged()
            estado.text = if (datos.isEmpty()) "Sin ediciones · Reintentar"
            else "${datos.size} ediciones · Tocar para actualizar"
        }, { estado.text = "$it · Tocar para reintentar" })
    }

    override fun onDestroy() {
        Api.cancelar(this, this)
        super.onDestroy()
    }
}
