package com.ruben.forja.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.Actualizador
import kotlinx.coroutines.launch

/** Comprueba al abrir la app y muestra el aviso cuando hay versión nueva. */
@Composable
fun AvisoActualizacion() {
    val ctx = LocalContext.current
    val ambito = rememberCoroutineScope()
    LaunchedEffect(Unit) { Actualizador.comprobarSiToca(ctx) }
    val v = Actualizador.disponible ?: return
    if (!Actualizador.mostrar) return
    val descargando = Actualizador.progreso != null

    AlertDialog(
        onDismissRequest = { if (!descargando) Actualizador.mostrar = false },
        title = { Text("Nueva versión ${v.nombre}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Tienes la ${Actualizador.actual}.", color = C.tenue, fontSize = 13.sp)
                if (v.notas.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text("Novedades", fontWeight = FontWeight.Bold)
                    Text(v.notas, fontSize = 14.sp)
                }
                Actualizador.progreso?.let { p ->
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(progress = { p }, Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = C.acento, trackColor = C.superficie2)
                    Text("Descargando… ${(p * 100).toInt()} %", color = C.tenue, fontSize = 13.sp)
                }
                Actualizador.error?.let { Spacer(Modifier.height(10.dp)); Text(it, color = C.rojo, fontSize = 13.sp) }
                Spacer(Modifier.height(10.dp))
                Text("Tus entrenamientos se conservan al actualizar.", color = C.tenue, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton({ ambito.launch { Actualizador.descargarEInstalar(ctx) } }, enabled = !descargando) {
                Text("Actualizar", color = C.acento, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            if (!descargando) Row {
                TextButton({ Actualizador.ignorar(ctx) }) { Text("Omitir versión", color = C.tenue) }
                TextButton({ Actualizador.mostrar = false }) { Text("Más tarde") }
            }
        },
    )
}

@Composable
fun FilaActualizaciones() {
    val ctx = LocalContext.current
    val ambito = rememberCoroutineScope()
    var buscando by remember { mutableStateOf(false) }
    Tarjeta {
        Text("Forja ${Actualizador.actual}", fontWeight = FontWeight.Bold)
        Text("La app avisa sola cuando hay una versión nueva.", color = C.tenue, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        BotonSecundario(if (buscando) "Buscando…" else "Buscar actualizaciones") {
            if (buscando) return@BotonSecundario
            buscando = true
            ambito.launch {
                runCatching { Actualizador.buscar() }
                    .onSuccess { v ->
                        if (v == null) Toast.makeText(ctx, "Ya tienes la última versión", Toast.LENGTH_SHORT).show()
                        else { Actualizador.disponible = v; Actualizador.error = null; Actualizador.mostrar = true }
                    }
                    .onFailure { Toast.makeText(ctx, "Sin conexión con el servidor de actualizaciones", Toast.LENGTH_LONG).show() }
                buscando = false
            }
        }
    }
}
