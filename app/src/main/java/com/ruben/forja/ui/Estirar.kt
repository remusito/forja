package com.ruben.forja.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val PREPARACION = 5

private fun minutos(lista: List<Estiramiento>): String {
    val s = lista.sumOf { it.total } + lista.size * PREPARACION
    return "${(s + 30) / 60} min"
}

/** Lista de estiramientos (según el entrenamiento [sesionId], o una tanda general) y modo guiado. */
@Composable
fun PantallaEstiramientos(sesionId: Long?) {
    val sesion = remember(sesionId) { Almacen.estado.historial.firstOrNull { it.id == sesionId } }
    val lista = remember { mutableStateListOf<Estiramiento>().apply { addAll(Estiramientos.para(sesion)) } }
    var guiado by remember { mutableStateOf(false) }
    var anadir by remember { mutableStateOf(false) }

    if (guiado && lista.isNotEmpty()) { Guiado(lista) { guiado = false }; return }

    Scaffold(
        containerColor = C.fondo,
        topBar = { Barra("Estiramientos", { Nav.atras() }) },
        bottomBar = {
            if (lista.isNotEmpty()) Box(Modifier.navigationBarsPadding().padding(16.dp)) {
                BotonPrincipal("Empezar · ${minutos(lista)}") { guiado = true }
            }
        },
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            item {
                Text(
                    if (sesion != null) "Para los músculos que has trabajado hoy. Mantén cada postura sin rebotes y respira despacio."
                    else "Una tanda para todo el cuerpo. Mantén cada postura sin rebotes y respira despacio.",
                    color = C.tenue, fontSize = 14.sp,
                )
                Spacer(Modifier.height(8.dp))
            }
            itemsIndexed(lista, key = { _, e -> e.id }) { i, est ->
                Tarjeta(Modifier.padding(vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(32.dp).clip(CircleShape).background(C.superficie2), contentAlignment = Alignment.Center) {
                            Text("${i + 1}", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(est.nombre, fontWeight = FontWeight.SemiBold)
                            Text(
                                nombreMusculos(est.musculos) + " · " + if (est.porLado) "${est.segundos} s cada lado" else "${est.segundos} s",
                                color = C.tenue, fontSize = 13.sp,
                            )
                        }
                        IconButton({ lista.remove(est) }) { Icon(Icons.Rounded.Close, "Quitar", tint = C.tenue) }
                    }
                }
            }
            item {
                TextButton({ anadir = true }) {
                    Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(6.dp)); Text("Añadir estiramiento")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (anadir) {
        AlertDialog(
            onDismissRequest = { anadir = false },
            title = { Text("Añadir estiramiento") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Estiramientos.todos.filter { it !in lista }.forEach { est ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { lista.add(est); anadir = false }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                        ) {
                            Column {
                                Text(est.nombre, fontWeight = FontWeight.SemiBold)
                                Text(nombreMusculos(est.musculos), color = C.tenue, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton({ anadir = false }) { Text("Cerrar") } },
        )
    }
}

/** Un estiramiento detrás de otro: 5 s para colocarse, cuenta atrás, cambio de lado y paso al siguiente solos. */
@Composable
private fun Guiado(lista: List<Estiramiento>, onSalir: () -> Unit) {
    val ctx = LocalContext.current
    val ambito = rememberCoroutineScope()
    fun aviso(corto: Boolean) { ambito.launch { avisar(ctx, corto) } }
    var indice by remember { mutableIntStateOf(0) }
    var lado by remember { mutableIntStateOf(0) }        // 0 = primer lado, 1 = segundo
    var preparando by remember { mutableStateOf(true) }
    var restante by remember { mutableIntStateOf(PREPARACION * 10) } // décimas de segundo
    var pausa by remember { mutableStateOf(false) }
    var terminado by remember { mutableStateOf(false) }

    BackHandler { onSalir() }

    fun siguiente() {
        if (indice + 1 >= lista.size) { terminado = true; return }
        indice++; lado = 0; preparando = true; restante = PREPARACION * 10
    }

    LaunchedEffect(indice, lado, preparando, pausa, terminado) {
        if (pausa || terminado) return@LaunchedEffect
        while (restante > 0) { delay(100); restante-- }
        val est = lista[indice]
        when {
            preparando -> { preparando = false; restante = est.segundos * 10; aviso(true) }
            est.porLado && lado == 0 -> { lado = 1; restante = est.segundos * 10; aviso(false) }
            else -> { aviso(false); siguiente() }
        }
    }

    Surface(Modifier.fillMaxSize(), color = C.fondo) {
        if (terminado) {
            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(Modifier.size(96.dp).clip(CircleShape).background(C.verde.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.SelfImprovement, null, tint = C.verde, modifier = Modifier.size(56.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("¡Estiramientos hechos!", fontSize = 26.sp, fontWeight = FontWeight.Black)
                Text("Buen trabajo. A descansar.", color = C.tenue)
                Spacer(Modifier.height(32.dp))
                BotonPrincipal("Listo") { Nav.atras() }
            }
            return@Surface
        }
        val est = lista[indice]
        val total = if (preparando) PREPARACION * 10 else est.segundos * 10
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).verticalScroll(rememberScrollState())) {
            Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onSalir) { Icon(Icons.Rounded.Close, "Salir") }
                LinearProgressIndicator(
                    progress = { (indice + if (preparando) 0f else 0.5f) / lista.size }, modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = C.verde, trackColor = C.superficie2,
                )
                Text("  ${indice + 1}/${lista.size}", color = C.tenue)
            }
            Text(est.nombre, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                when {
                    preparando -> "Colócate…"
                    est.porLado -> if (lado == 0) "Primer lado" else "Cambia de lado"
                    else -> "Mantén la postura"
                },
                color = if (preparando) C.tenue else C.verde, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
            )
            if (Animaciones.de(est.id) != null) {
                Spacer(Modifier.height(8.dp))
                Tarjeta { MunecoEjercicio(est.id) }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Anillo(restante / total.toFloat(), 150.dp, 10.dp, if (preparando) C.tenue else C.verde) {
                    Text("${(restante + 9) / 10}", fontSize = 44.sp, fontWeight = FontWeight.Black)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                IconButton({ if (indice > 0) { indice--; lado = 0; preparando = true; restante = PREPARACION * 10 } }, enabled = indice > 0) {
                    Icon(Icons.Rounded.SkipPrevious, "Anterior", Modifier.size(32.dp))
                }
                FilledIconButton({ pausa = !pausa }, Modifier.size(64.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = C.verde)) {
                    Icon(if (pausa) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, if (pausa) "Seguir" else "Pausa", tint = Color.Black, modifier = Modifier.size(36.dp))
                }
                IconButton({ siguiente() }) { Icon(Icons.Rounded.SkipNext, "Siguiente", Modifier.size(32.dp)) }
            }
            Spacer(Modifier.height(16.dp))
            Tarjeta {
                est.pasos.forEachIndexed { i, p ->
                    Row(Modifier.padding(vertical = 4.dp)) {
                        Text("${i + 1}.", color = C.verde, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
                        Text(p, fontSize = 14.sp)
                    }
                }
            }
            lista.getOrNull(indice + 1)?.let {
                Spacer(Modifier.height(10.dp))
                Text("Siguiente: ${it.nombre}", color = C.tenue, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
