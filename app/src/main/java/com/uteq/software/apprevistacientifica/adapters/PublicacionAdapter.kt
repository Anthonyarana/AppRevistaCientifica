package com.uteq.software.apprevistacientifica.adapters

import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.uteq.software.apprevistacientifica.HtmlActivity
import com.uteq.software.apprevistacientifica.Models.Publicacion
import com.uteq.software.apprevistacientifica.R
import com.uteq.software.apprevistacientifica.utils.Enlaces


class PublicacionAdapter(private val datos: List<Publicacion>) :
    RecyclerView.Adapter<PublicacionAdapter.Holder>() {

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val seccion: TextView = p.findViewById(R.id.seccion)
        val autores: TextView = p.findViewById(R.id.autores)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val pdf: MaterialButton = p.findViewById(R.id.pdf)
        val html: MaterialButton = p.findViewById(R.id.html)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_pub, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.titulo
        h.seccion.text = x.seccion
        h.autores.text = x.autores
        h.fecha.text = x.fecha
        h.doi.text = x.doi

        h.pdf.isEnabled = x.pdf.isNotBlank()
        h.html.isEnabled = x.html.isNotBlank()

        h.pdf.setOnClickListener { Enlaces.descargar(it.context, x.pdf) }
        h.html.setOnClickListener {
            val i = Intent(it.context, HtmlActivity::class.java)
            i.putExtra("url", x.html)
            it.context.startActivity(i)
        }

        h.itemView.setOnClickListener {
            AlertDialog.Builder(it.context)
                .setTitle(x.titulo)
                .setMessage(
                    HtmlCompat.fromHtml(x.resumen, HtmlCompat.FROM_HTML_MODE_LEGACY)
                )
                .setPositiveButton("Cerrar", null)
                .show()
        }
    }
}
