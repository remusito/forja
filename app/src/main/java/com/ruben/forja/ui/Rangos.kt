package com.ruben.forja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.*

@Composable
fun PestanaRangos() {
    val e = Almacen.estado
    val global = Almacen.nivelGlobal(e)
    val niveles = Musculo.entries.map { it to Almacen.nivelMusculo(e, it) }
    var info by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Rangos", fontSize = 30.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                IconButton({ info = true }) { Icon(Icons.Rounded.Info, "Cómo funcionan", tint = C.tenue) }
            }
            Spacer(Modifier.height(8.dp))
            Tarjeta {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Insignia(global, 120.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(global?.texto ?: "Sin rango", fontSize = 26.sp, fontWeight = FontWeight.Black, color = global?.let { Color(it.rango.color) } ?: C.tenue)
                    Text("Rango general", color = C.tenue)
                    if (global != null && global.rango != Rango.LEYENDA) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { global.progreso }, Modifier.fillMaxWidth(0.7f).height(6.dp).clip(CircleShape),
                            color = Color(global.rango.color), trackColor = C.superficie2,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    val entrenados = niveles.count { it.second != null }
                    Text("$entrenados de ${Musculo.entries.size} grupos musculares con rango", color = C.tenue, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            }
            Seccion("Por grupo muscular")
        }
        items(niveles.chunked(3)) { fila ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                fila.forEach { (m, n) ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(C.superficie)
                            .clickable { Nav.ir(Pantalla.Musculo(m)) }.padding(vertical = 14.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Insignia(n, 56.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(m.nombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                        Text(n?.texto ?: "—", color = n?.let { Color(it.rango.color) } ?: C.tenue, fontSize = 12.sp, maxLines = 1)
                    }
                }
                repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        item {
            Seccion("Escala")
            Tarjeta {
                Rango.entries.forEach { r ->
                    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(14.dp).clip(CircleShape).background(Color(r.color)))
                        Spacer(Modifier.width(10.dp))
                        Text(r.nombre, Modifier.weight(1f))
                        Text(if (r == Rango.LEYENDA) "1 división" else "III · II · I", color = C.tenue, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (info) AlertDialog(
        onDismissRequest = { info = false },
        title = { Text("¿Cómo se calculan?") },
        text = {
            Text(
                "Cada serie se convierte en un 1RM estimado (fórmula de Epley) y se compara con tu peso corporal y con un " +
                    "estándar de fuerza propio de cada ejercicio.\n\n" +
                    "El rango de un músculo es el de tu mejor ejercicio para ese músculo. El rango general es la media de " +
                    "todos los grupos, así que entrenar todo el cuerpo sube más que especializarse.\n\n" +
                    "Mantén tu peso corporal al día en Perfil para que sean justos.",
            )
        },
        confirmButton = { TextButton({ info = false }) { Text("Entendido") } },
    )
}

@Composable
fun PantallaMusculo(m: Musculo) {
    val e = Almacen.estado
    val nivel = Almacen.nivelMusculo(e, m)
    val ejs = Almacen.todos().filter { it.musculo == m && it.estandar > 0 }
        .map { it to Almacen.nivelEjercicio(e, it) }
        .sortedWith(compareByDescending<Pair<Ejercicio, NivelRango?>> { it.second?.puntuacion ?: -1.0 }.thenBy { it.first.nombre })

    Scaffold(containerColor = C.fondo, topBar = { Barra(m.nombre, { Nav.atras() }) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Insignia(nivel, 100.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(nivel?.texto ?: "Sin rango", fontSize = 24.sp, fontWeight = FontWeight.Black, color = nivel?.let { Color(it.rango.color) } ?: C.tenue)
                    if (nivel == null) Text("Haz cualquier ejercicio de la lista para conseguir tu rango.", color = C.tenue, textAlign = TextAlign.Center)
                }
                Seccion("Ejercicios")
            }
            items(ejs, key = { it.first.id }) { (ej, n) ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { Nav.ir(Pantalla.Ejercicio(ej.id)) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconoEjercicio(ej.nombre, ej.musculo)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ej.nombre, fontWeight = FontWeight.SemiBold)
                        Text(n?.texto ?: "Sin hacer", color = n?.let { Color(it.rango.color) } ?: C.tenue, fontSize = 13.sp)
                    }
                    Insignia(n, 36.dp, false)
                }
            }
        }
    }
}
