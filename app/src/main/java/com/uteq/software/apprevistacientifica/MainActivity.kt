package com.uteq.software.apprevistacientifica

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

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
            setOf(R.id.revistasFragment, R.id.acercaFragment),
            drawer
        )
        NavigationUI.setupWithNavController(toolbar, navController, config)
        NavigationUI.setupWithNavController(navView, navController)

        // Las opciones de "UTEQ en línea" abren el navegador; el resto navega en la app.
        val enlaces = mapOf(
            R.id.menu_noticias to R.string.url_noticias,
            R.id.menu_videos to R.string.url_youtube,
            R.id.menu_tiktok to R.string.url_tiktok
        )
        navView.setNavigationItemSelectedListener { item ->
            val enlace = enlaces[item.itemId]
            val manejado = if (enlace != null) {
                abrirEnNavegador(getString(enlace))
                false
            } else {
                NavigationUI.onNavDestinationSelected(item, navController)
            }
            drawer.closeDrawer(GravityCompat.START)
            manejado
        }

        cargarPerfil(navView.getHeaderView(0))
        cerrarMenuConAtras()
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

    private fun abrirEnNavegador(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No hay un navegador disponible", Toast.LENGTH_SHORT).show()
        }
    }
}
