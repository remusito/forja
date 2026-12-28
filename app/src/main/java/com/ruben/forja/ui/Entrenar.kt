package com.ruben.forja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.Almacen
import com.ruben.forja.data.Catalogo
import com.ruben.forja.data.EjercicioPlan
import com.ruben.forja.data.Plan

@Composable
fun PestanaEntrenar() {
    val e = Almacen.estado
    val activo = e.planes.firstOrNull { it.id == e.planActivo }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            Text("Entrenar", fontSize = 30.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(12.dp))
            if (e.activa != null) {
                BotonPrincipal("Continuar entrenamiento") { Nav.ir(Pantalla.Sesion) }
            } else {
                BotonPrincipal("Entrenamiento libre") { Almacen.empezarVacia(); Nav.ir(Pantalla.Sesion) }
            }
        }

        if (activo != null) {
            item {
                Seccion("Plan activo", accion = {
                    TextButton({ Nav.ir(Pantalla.Plan(activo.id)) }) { Text("Editar", color = C.acento) }
                })
                Text(activo.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                if (activo.descripcion.isNotBlank()) Text(activo.descripcion, color = C.tenue, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
            }
            itemsIndexed(activo.dias) { i, d ->
                val siguiente = i == activo.siguienteDia
                Tarjeta(Modifier.padding(vertical = 5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(d.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                if (siguiente) { Spacer(Modifier.width(8.dp)); Etiqueta("Siguiente", C.acento) }
                            }
                            Text(
                                if (d.ejercicios.isEmpty()) "Sin ejercicios"
                                else d.ejercicios.joinToString(" · ") { Almacen.ejercicio(it.ejercicioId).nombre },
                                color = C.tenue, fontSize = 13.sp, maxLines = 2,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = { Almacen.empezarDia(activo, i); Nav.ir(Pantalla.Sesion) },
                            enabled = e.activa == null && d.ejercicios.isNotEmpty(),
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (siguiente) C.acento else C.superficie2, contentColor = if (siguiente) Color.Black else C.texto),
                        ) { Icon(Icons.Rounded.PlayArrow, "Empezar") }
                    }
                }
            }
        }

        item {
            Seccion("Mis planes", accion = {
                TextButton({ val p = Almacen.crearPlanVacio(); Nav.ir(Pantalla.Plan(p.id)) }) {
                    Icon(Icons.Rounded.Add, null, tint = C.acento); Text("Nuevo", color = C.acento)
                }
            })
            if (e.planes.isEmpty()) Vacio("Todavía no tienes planes. Crea uno o empieza con una plantilla.")
        }
        itemsIndexed(e.planes) { _, p ->
            Tarjeta(Modifier.padding(vertical = 5.dp), onClick = { Nav.ir(Pantalla.Plan(p.id)) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("${p.dias.size} días · ${p.dias.sumOf { it.ejercicios.size }} ejercicios", color = C.tenue, fontSize = 13.sp)
                    }
                    if (p.id == e.planActivo) Etiqueta("Activo", C.verde)
                    else TextButton({ Almacen.activarPlan(p.id) }) { Text("Activar", color = C.acento) }
                }
            }
        }

        item {
            Seccion("Plantillas")
            Tarjeta(onClick = { Nav.ir(Pantalla.Plantillas) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = C.acento)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Planes listos para usar", fontWeight = FontWeight.Bold)
                        Text("Cuerpo completo, torso/pierna, empuje/tirón/pierna y en casa", color = C.tenue, fontSize = 13.sp)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = C.tenue)
                }
            }
            Spacer(Modifier.height(10.dp))
            Tarjeta(onClick = { Nav.ir(Pantalla.Estiramientos(null)) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SelfImprovement, null, tint = C.verde)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Estiramientos", fontWeight = FontWeight.Bold)
                        Text("Tanda guiada para todo el cuerpo · unos 6 min", color = C.tenue, fontSize = 13.sp)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = C.tenue)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun PantallaPlantillas() {
    Scaffold(containerColor = C.fondo, topBar = { Barra("Plantillas", { Nav.atras() }) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            itemsIndexed(Catalogo.plantillas) { _, p ->
                var abierta by remember { mutableStateOf(false) }
                Tarjeta(Modifier.padding(vertical = 6.dp), onClick = { abierta = !abierta }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(p.nombre, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.weight(1f))
                        Etiqueta(p.nivel, C.acento)
                    }
                    Text(p.descripcion, color = C.tenue, fontSize = 14.sp)
                    if (abierta) {
                        p.dias.forEach { d ->
                            Spacer(Modifier.height(10.dp))
                            Text(d.nombre, fontWeight = FontWeight.SemiBold)
                            d.ejercicios.forEach {
                                Text("• ${Almacen.ejercicio(it.ejercicioId).nombre}  ${it.series}×${it.repsMin}-${it.repsMax}", color = C.tenue, fontSize = 13.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    BotonPrincipal("Usar este plan") {
                        val plan = Almacen.crearPlanDesde(p)
                        Almacen.activarPlan(plan.id)
                        Nav.atras(); Nav.pestana = Pestana.ENTRENAR
                    }
                }
            }
        }
    }
}

// ---------- Editor de plan ----------

@Composable
fun PantallaPlan(id: Long) {
    val plan = Almacen.estado.planes.firstOrNull { it.id == id }
    if (plan == null) { LaunchedEffect(Unit) { Nav.atras() }; return }
    var borrar by remember { mutableStateOf(false) }
    var renombrarDia by remember { mutableStateOf<Int?>(null) }
    var editar by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    Scaffold(
        containerColor = C.fondo,
        topBar = {
            Barra("Editar plan", { Nav.atras() }) {
                IconButton({ borrar = true }) { Icon(Icons.Rounded.Delete, "Borrar plan") }
            }
        },
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize().imePadding(), contentPadding = PaddingValues(16.dp)) {
            item {
                OutlinedTextField(plan.nombre, { t -> Almacen.cambiarPlan(id) { it.copy(nombre = t) } }, Modifier.fillMaxWidth(), label = { Text("Nombre") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(plan.descripcion, { t -> Almacen.cambiarPlan(id) { it.copy(descripcion = t) } }, Modifier.fillMaxWidth(), label = { Text("Descripción") })
                if (Almacen.estado.planActivo != id) {
                    Spacer(Modifier.height(8.dp))
                    BotonSecundario("Hacer este plan el activo") { Almacen.activarPlan(id) }
                }
            }
            itemsIndexed(plan.dias) { i, d ->
                Seccion(d.nombre, accion = {
                    Row {
                        IconButton({ renombrarDia = i }) { Icon(Icons.Rounded.Edit, "Renombrar", tint = C.tenue) }
                        IconButton({
                            Almacen.cambiarPlan(id) { p -> p.copy(dias = p.dias.filterIndexed { j, _ -> j != i }, siguienteDia = 0) }
                        }) { Icon(Icons.Rounded.Delete, "Borrar día", tint = C.tenue) }
                    }
                })
                Tarjeta {
                    d.ejercicios.forEachIndexed { k, x ->
                        val ej = Almacen.ejercicio(x.ejercicioId)
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { editar = i to k }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconoEjercicio(ej.nombre, ej.musculo, 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(ej.nombre, fontWeight = FontWeight.SemiBold)
                                Text("${x.series} series × ${x.repsMin}-${x.repsMax} reps · descanso ${x.descanso} s", color = C.tenue, fontSize = 12.sp)
                            }
                            Column {
                                Icon(Icons.Rounded.KeyboardArrowUp, "Subir", tint = C.tenue, modifier = Modifier.clickable {
                                    if (k > 0) Almacen.cambiarDia(id, i) { dd -> dd.copy(ejercicios = dd.ejercicios.toMutableList().apply { add(k - 1, removeAt(k)) }) }
                                })
                                Icon(Icons.Rounded.KeyboardArrowDown, "Bajar", tint = C.tenue, modifier = Modifier.clickable {
                                    if (k < d.ejercicios.lastIndex) Almacen.cambiarDia(id, i) { dd -> dd.copy(ejercicios = dd.ejercicios.toMutableList().apply { add(k + 1, removeAt(k)) }) }
                                })
                            }
                        }
                    }
                    TextButton({ Nav.ir(Pantalla.Selector(Destino.Dia(id, i))) }) {
                        Icon(Icons.Rounded.Add, null, tint = C.acento); Text("Añadir ejercicios", color = C.acento)
                    }
                }
            }
            item {
                Spacer(Modifier.height(16.dp))
                BotonSecundario("Añadir día") {
                    Almacen.cambiarPlan(id) { it.copy(dias = it.dias + com.ruben.forja.data.DiaPlan("Día ${it.dias.size + 1}")) }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (borrar) AlertDialog(
        onDismissRequest = { borrar = false },
        title = { Text("¿Borrar \"${plan.nombre}\"?") },
        text = { Text("El historial de entrenamientos no se borra.") },
        confirmButton = { TextButton({ borrar = false; Nav.atras(); Almacen.borrarPlan(id) }) { Text("Borrar", color = C.rojo) } },
        dismissButton = { TextButton({ borrar = false }) { Text("Cancelar") } },
    )

    renombrarDia?.let { i ->
        var t by remember { mutableStateOf(plan.dias.getOrNull(i)?.nombre ?: "") }
        AlertDialog(
            onDismissRequest = { renombrarDia = null },
            title = { Text("Nombre del día") },
            text = { OutlinedTextField(t, { t = it }, singleLine = true) },
            confirmButton = { TextButton({ Almacen.cambiarDia(id, i) { it.copy(nombre = t.ifBlank { it.nombre }) }; renombrarDia = null }) { Text("Guardar") } },
            dismissButton = { TextButton({ renombrarDia = null }) { Text("Cancelar") } },
        )
    }

    editar?.let { (i, k) ->
        val x = plan.dias.getOrNull(i)?.ejercicios?.getOrNull(k)
        if (x == null) editar = null else DialogoEjercicioPlan(
            x,
            onGuardar = { nuevo -> Almacen.cambiarDia(id, i) { d -> d.copy(ejercicios = d.ejercicios.mapIndexed { j, e -> if (j == k) nuevo else e }) }; editar = null },
            onBorrar = { Almacen.cambiarDia(id, i) { d -> d.copy(ejercicios = d.ejercicios.filterIndexed { j, _ -> j != k }) }; editar = null },
            onCerrar = { editar = null },
        )
    }
}

@Composable
private fun DialogoEjercicioPlan(x: EjercicioPlan, onGuardar: (EjercicioPlan) -> Unit, onBorrar: () -> Unit, onCerrar: () -> Unit) {
    var series by remember { mutableStateOf(x.series.toString()) }
    var min by remember { mutableStateOf(x.repsMin.toString()) }
    var max by remember { mutableStateOf(x.repsMax.toString()) }
    var descanso by remember { mutableStateOf(x.descanso.toString()) }
    val num = KeyboardOptions(keyboardType = KeyboardType.Number)
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(Almacen.ejercicio(x.ejercicioId).nombre) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(series, { series = it.filter(Char::isDigit) }, label = { Text("Series") }, keyboardOptions = num, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(min, { min = it.filter(Char::isDigit) }, Modifier.weight(1f), label = { Text("Reps mín.") }, keyboardOptions = num, singleLine = true)
                    OutlinedTextField(max, { max = it.filter(Char::isDigit) }, Modifier.weight(1f), label = { Text("Reps máx.") }, keyboardOptions = num, singleLine = true)
                }
                OutlinedTextField(descanso, { descanso = it.filter(Char::isDigit) }, label = { Text("Descanso (s)") }, keyboardOptions = num, singleLine = true)
                TextButton(onBorrar) { Icon(Icons.Rounded.Delete, null, tint = C.rojo); Text("Quitar del día", color = C.rojo) }
            }
        },
        confirmButton = {
            TextButton({
                val mn = min.toIntOrNull() ?: x.repsMin
                onGuardar(x.copy(
                    series = (series.toIntOrNull() ?: x.series).coerceIn(1, 20), repsMin = mn,
                    repsMax = (max.toIntOrNull() ?: x.repsMax).coerceAtLeast(mn), descanso = descanso.toIntOrNull() ?: x.descanso,
                ))
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onCerrar) { Text("Cancelar") } },
    )
}

@Suppress("unused")
private fun resumenPlan(p: Plan) = "${p.dias.size} días"
