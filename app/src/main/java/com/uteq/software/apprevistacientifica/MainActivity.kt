package com.uteq.software.apprevistacientifica

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private companion object {
        /** Opción del menú → journal_id de la revista en revistas.uteq.edu.ec/ws/journals.php */
        val REVISTAS = mapOf(
            R.id.menu_revista_csye to "3",
            R.id.menu_revista_cyt to "2",
            R.id.menu_revista_ingenio to "1"
        )

        /** Opciones desplegables del menú: cabecera → opciones que muestra u oculta. */
        val DESPLEGABLES = mapOf(
            R.id.menu_revistas to REVISTAS.keys.toList(),
            R.id.menu_redes to listOf(R.id.menu_noticias, R.id.menu_videos, R.id.menu_tiktok)
        )
    }

    private lateinit var drawer: DrawerLayout
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ajustarBordes()

        drawer = findViewById(R.id.drawer_layout)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val navView = findViewById<NavigationView>(R.id.nav_view)
        val host = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = host.navController

        // Pantallas principales: muestran el icono del menú en vez de la flecha atrás.
        val config = AppBarConfiguration(
            setOf(
                R.id.homeFragment, R.id.clientesFragment, R.id.productosFragment,
                R.id.issuesFragment, R.id.acercaFragment
            ),
            drawer
        )
        NavigationUI.setupWithNavController(toolbar, navController, config)
        NavigationUI.setupWithNavController(navView, navController)

        // Las redes sociales abren el navegador; el resto navega en la app.
        val enlaces = mapOf(
            R.id.menu_noticias to R.string.url_noticias,
            R.id.menu_videos to R.string.url_youtube,
            R.id.menu_tiktok to R.string.url_tiktok
        )
        navView.setNavigationItemSelectedListener { item ->
            // "Revistas" y "Redes sociales" solo despliegan o pliegan sus opciones.
            if (item.itemId in DESPLEGABLES) {
                desplegar(navView.menu, item.itemId, !desplegado(navView.menu, item.itemId))
                return@setNavigationItemSelectedListener false
            }
            val revista = REVISTAS[item.itemId]
            val enlace = enlaces[item.itemId]
            val manejado = when {
                revista != null -> { abrirRevista(revista, item.title.toString()); true }
                enlace != null -> { abrirEnNavegador(getString(enlace)); false }
                else -> NavigationUI.onNavDestinationSelected(item, navController)
            }
            drawer.closeDrawer(GravityCompat.START)
            manejado
        }

        // Marca en el menú la revista que se está viendo (también en sus ediciones y artículos)
        // y deja abierto el desplegable de Revistas para que se vea cuál es.
        var revistaActual: String? = null
        navController.addOnDestinationChangedListener { _, destino, args ->
            when (destino.id) {
                R.id.issuesFragment -> revistaActual = args?.getString("journal_id")
                R.id.pubsFragment, R.id.htmlFragment -> Unit // se mantiene la revista marcada
                else -> revistaActual = null
            }
            for ((itemId, journalId) in REVISTAS) {
                navView.menu.findItem(itemId)?.isChecked = journalId == revistaActual
            }
            if (revistaActual != null) desplegar(navView.menu, R.id.menu_revistas, true)
        }

        cargarPerfil(navView.getHeaderView(0))
        cerrarMenuConAtras()
    }

    private fun desplegado(menu: Menu, cabecera: Int): Boolean =
        menu.findItem(DESPLEGABLES.getValue(cabecera).first())?.isVisible == true

    /** Muestra u oculta las opciones de un desplegable y gira su flecha. */
    private fun desplegar(menu: Menu, cabecera: Int, abrir: Boolean) {
        for (id in DESPLEGABLES.getValue(cabecera)) menu.findItem(id)?.isVisible = abrir
        menu.findItem(cabecera)?.actionView?.animate()
            ?.rotation(if (abrir) 180f else 0f)
            ?.setDuration(200)
    }

    private fun ajustarBordes() {
        // Iconos claros sobre la barra de estado verde.
        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = false

        val contenido = findViewById<View>(R.id.main_content)
        val host = findViewById<View>(R.id.nav_host_fragment)
        ViewCompat.setOnApplyWindowInsetsListener(contenido) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, 0)
            host.setPadding(0, 0, 0, bars.bottom)
            insets
        }
    }

    private fun cargarPerfil(header: View) {
        val foto = header.findViewById<ImageView>(R.id.perfil_foto)
        Glide.with(this)
            .load(getString(R.string.perfil_foto_url))
            .placeholder(R.drawable.perfil_default)
            .error(R.drawable.perfil_default)
            .dontAnimate() // CircleImageView no admite la animación de Glide
            .into(foto)
    }

    private fun cerrarMenuConAtras() {
        val cerrar = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                drawer.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, cerrar)
        drawer.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(view: View, offset: Float) {
                cerrar.isEnabled = offset > 0f
            }

            override fun onDrawerClosed(view: View) {
                cerrar.isEnabled = false
            }
        })
        cerrar.isEnabled = drawer.isDrawerVisible(GravityCompat.START)
    }

    /** Abre las ediciones de una revista; "atrás" vuelve siempre a Inicio. */
    private fun abrirRevista(journalId: String, titulo: String) {
        val args = Bundle().apply {
            putString("journal_id", journalId)
            putString("titulo", titulo)
        }
        val opciones = NavOptions.Builder()
            .setPopUpTo(R.id.homeFragment, false)
            .build()
        navController.navigate(R.id.issuesFragment, args, opciones)
    }

    private fun abrirEnNavegador(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No hay un navegador disponible", Toast.LENGTH_SHORT).show()
        }
    }
}
