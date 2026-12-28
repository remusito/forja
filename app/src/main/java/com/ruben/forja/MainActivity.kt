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
import com.ruben.forja.data.Almacen
import com.ruben.forja.ui.App
import com.ruben.forja.ui.C
import com.ruben.forja.ui.TemaForja

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Almacen.iniciar(applicationContext)
        setContent {
            TemaForja {
                Box(Modifier.fillMaxSize().background(C.fondo).safeDrawingPadding()) { App() }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        Thread { Almacen.escribir() }.start()
    }
}
