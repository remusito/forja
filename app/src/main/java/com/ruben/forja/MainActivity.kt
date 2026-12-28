package com.ruben.forja

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import android.content.Intent
import com.ruben.forja.data.Almacen
import com.ruben.forja.data.Animaciones
import com.ruben.forja.ui.Nav
import com.ruben.forja.ui.Pantalla
import com.ruben.forja.ui.App
import com.ruben.forja.ui.C
import com.ruben.forja.ui.TemaForja

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Almacen.iniciar(applicationContext)
        Animaciones.cargar(applicationContext)
        abrirEjercicio(intent)
        setContent {
            TemaForja {
                Box(Modifier.fillMaxSize().background(C.fondo).safeDrawingPadding()) { App() }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        abrirEjercicio(intent)
    }

    /** Abre la ficha de un ejercicio si se pide (am start --es ejercicio <id>); útil para revisar animaciones. */
    private fun abrirEjercicio(intent: Intent?) {
        val id = intent?.getStringExtra("ejercicio") ?: return
        if (Almacen.todos().any { it.id == id }) Nav.ir(Pantalla.Ejercicio(id))
    }

    override fun onStop() {
        super.onStop()
        Thread { Almacen.escribir() }.start()
    }
}
