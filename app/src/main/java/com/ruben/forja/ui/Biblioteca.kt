package com.ruben.forja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.*
import java.text.Normalizer

private fun normalizar(s: String) = Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")

/** Lista filtrable de ejercicios; con [seleccion] permite marcar varios. */
@Composable
private fun ListaEjercicios(
    seleccion: SnapshotStateList<String>?,
    unico: Boolean,
    modifier: Modifier = Modifier,
    onElegir: (Ejercicio) -> Unit,
) {
    var buscar by remember { mutableStateOf("") }
    var musculo by remember { mutableStateOf<Musculo?>(null) }
    var equipo by remember { mutableStateOf<Equipo?>(null) }
    var crear by remember { mutableStateOf(false) }
    val e = Almacen.estado
    val tengo = e.ajustes.herramientas
    val todoElMaterial = tengo.containsAll(Herramienta.entries)
    var conMiMaterial by remember { mutableStateOf(!todoElMaterial) }
    // Los más usados primero cuando no se busca nada
    val usos = remember(e.historial) {
        e.historial.flatMap { s -> s.ejercicios.map { it.ejercicioId } }.groupingBy { it }.eachCount()
    }
    val lista = Almacen.todos().filter {
        (musculo == null || it.musculo == musculo || musculo in it.secundarios) &&
            (equipo == null || it.equipo == equipo) &&
            (!conMiMaterial || todoElMaterial || Requisitos.puede(it, tengo)) &&
            (buscar.isBlank() || normalizar(it.nombre).contains(normalizar(buscar.trim())))
    }.sortedWith(compareByDescending<Ejercicio> { usos[it.id] ?: 0 }.thenBy { it.nombre })

    Column(modifier) {
        OutlinedTextField(
            buscar, { buscar = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Buscar ejercicio") }, singleLine = true, shape = RoundedCornerShape(14.dp),
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = { if (buscar.isNotEmpty()) IconButton({ buscar = "" }) { Icon(Icons.Rounded.Close, "Borrar") } },
        )
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(musculo == null, { musculo = null }, { Text("Todos") }) }
            items(Musculo.entries) { m -> FilterChip(musculo == m, { musculo = if (musculo == m) null else m }, { Text(m.nombre) }) }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!todoElMaterial) item {
                FilterChip(conMiMaterial, { conMiMaterial = !conMiMaterial }, { Text("Con mi material") },
                    leadingIcon = { Icon(Icons.Rounded.Home, null, Modifier.size(18.dp)) })
            }
            items(Equipo.entries) { q -> FilterChip(equipo == q, { equipo = if (equipo == q) null else q }, { Text(q.nombre) }) }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
            item {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { crear = true }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(C.superficie2), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, null, tint = C.acento)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Crear ejercicio propio", color = C.acento, fontWeight = FontWeight.SemiBold)
                }
            }
            if (lista.isEmpty()) item { Vacio("No hay ejercicios con esos filtros.") }
            items(lista, key = { it.id }) { ej ->
                val marcado = seleccion?.contains(ej.id) == true
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(if (marcado) C.acento.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { onElegir(ej) }.padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconoEjercicio(ej.nombre, ej.musculo)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ej.nombre, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text("${ej.musculo.nombre} · ${ej.equipo.nombre}" + (usos[ej.id]?.let { " · $it veces" } ?: ""), color = C.tenue, fontSize = 13.sp)
                    }
                    if (seleccion != null && !unico) {
                        Box(
                            Modifier.size(26.dp).clip(CircleShape).background(if (marcado) C.acento else C.superficie2),
                            contentAlignment = Alignment.Center,
                        ) { if (marcado) Icon(Icons.Rounded.Check, null, tint = Color.Black, modifier = Modifier.size(16.dp)) }
                    } else if (seleccion == null) {
                        Almacen.nivelEjercicio(e, ej)?.let { Insignia(it, 30.dp, false) }
                    }
                }
            }
        }
    }
    if (crear) DialogoCrearEjercicio({ crear = false }) { ej -> crear = false; onElegir(ej) }
}

@Composable
fun PestanaBiblioteca() {
    Column(Modifier.fillMaxSize()) {
        Text("Ejercicios", fontSize = 30.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(16.dp))
        Tarjeta(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp), onClick = { Nav.ir(Pantalla.Material) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Home, null, tint = C.acento)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Qué puedo hacer con mi material", fontWeight = FontWeight.SemiBold)
                    Text(Requisitos.resumen(Almacen.estado.ajustes.herramientas) + " · ejercicios por zona y cómo se hacen", color = C.tenue, fontSize = 13.sp)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = C.tenue)
            }
        }
        ListaEjercicios(null, false, Modifier.weight(1f)) { Nav.ir(Pantalla.Ejercicio(it.id)) }
    }
}

@Composable
fun PantallaSelector(destino: Destino) {
    val seleccion = remember { mutableStateListOf<String>() }
    val unico = destino is Destino.Reemplazar
    fun confirmar() {
        when (destino) {
            Destino.Sesion -> Almacen.anadirEjercicios(seleccion.toList())
            is Destino.Reemplazar -> seleccion.firstOrNull()?.let { Almacen.reemplazarEjercicio(destino.indice, it) }
            is Destino.Dia -> Almacen.anadirAlDia(destino.planId, destino.dia, seleccion.toList())
        }
        Nav.atras()
    }
    Scaffold(
        containerColor = C.fondo,
        topBar = { Barra(if (unico) "Reemplazar por…" else "Añadir ejercicios", { Nav.atras() }) },
        bottomBar = {
            if (!unico && seleccion.isNotEmpty()) Box(Modifier.navigationBarsPadding().padding(16.dp)) {
                BotonPrincipal("Añadir ${seleccion.size}") { confirmar() }
            }
        },
    ) { pad ->
        ListaEjercicios(seleccion, unico, Modifier.padding(pad).fillMaxSize()) { ej ->
            if (unico) { seleccion.clear(); seleccion.add(ej.id); confirmar() }
            else if (ej.id in seleccion) seleccion.remove(ej.id) else seleccion.add(ej.id)
        }
    }
}

@Composable
private fun DialogoCrearEjercicio(onCerrar: () -> Unit, onCreado: (Ejercicio) -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var musculo by remember { mutableStateOf(Musculo.PECHO) }
    var equipo by remember { mutableStateOf(Equipo.MANCUERNAS) }
    var tipo by remember { mutableStateOf(Tipo.PESO_REPS) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Nuevo ejercicio") },
        text = {
            LazyColumn {
                item {
                    OutlinedTextField(nombre, { nombre = it }, Modifier.fillMaxWidth(), label = { Text("Nombre") }, singleLine = true)
                    Text("Músculo principal", color = C.tenue, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                    FlowRowSimple(Musculo.entries, { it.nombre }, musculo) { musculo = it }
                    Text("Material", color = C.tenue, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                    FlowRowSimple(Equipo.entries, { it.nombre }, equipo) { equipo = it }
                    Text("Se registra con", color = C.tenue, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                    FlowRowSimple(Tipo.entries, { when (it) { Tipo.PESO_REPS -> "Peso y reps"; Tipo.CORPORAL -> "Reps (lastre opcional)"; Tipo.TIEMPO -> "Tiempo" } }, tipo) { tipo = it }
                }
            }
        },
        confirmButton = {
            TextButton({ onCreado(Almacen.crearEjercicio(nombre, musculo, equipo, tipo)) }, enabled = nombre.isNotBlank()) { Text("Crear") }
        },
        dismissButton = { TextButton(onCerrar) { Text("Cancelar") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FlowRowSimple(opciones: List<T>, texto: (T) -> String, elegido: T, onElegir: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        opciones.forEach { o -> FilterChip(o == elegido, { onElegir(o) }, { Text(texto(o)) }) }
    }
}

// ---------- Ficha de ejercicio ----------

@Composable
fun PantallaEjercicio(id: String) {
    val e = Almacen.estado
    val ej = Almacen.ejercicio(id)
    val pc = e.ajustes.pesoCorporal
    val sesiones = e.historial.filter { s -> s.ejercicios.any { it.ejercicioId == id } }.sortedBy { it.inicio }
    val nivel = Almacen.nivelEjercicio(e, ej)

    Scaffold(containerColor = C.fondo, topBar = { Barra(ej.nombre, { Nav.atras() }) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEjercicio(ej.nombre, ej.musculo, 64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(ej.musculo.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colorMusculo(ej.musculo))
                        if (ej.secundarios.isNotEmpty()) Text("También: " + nombreMusculos(ej.secundarios), color = C.tenue, fontSize = 13.sp)
                        Text(ej.equipo.nombre, color = C.tenue, fontSize = 13.sp)
                    }
                }
                if (ej.consejos.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Tarjeta {
                        Row {
                            Icon(Icons.Rounded.Lightbulb, null, tint = C.acento)
                            Spacer(Modifier.width(10.dp))
                            Text(ej.consejos, fontSize = 14.sp)
                        }
                    }
                }
                ComoSeHace(ej)
            }

            if (ej.estandar > 0) item {
                Seccion("Rango")
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Insignia(nivel, 64.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(nivel?.texto ?: "Sin rango", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = nivel?.let { Color(it.rango.color) } ?: C.tenue)
                            Text(objetivoSiguiente(ej, nivel, e.ajustes), color = C.tenue, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (sesiones.isEmpty()) {
                item { Seccion("Historial"); Vacio("Todavía no has hecho este ejercicio.") }
            } else {
                item {
                    val todas = sesiones.flatMap { s -> s.ejercicios.filter { it.ejercicioId == id }.flatMap { it.series } }.filter { !it.calentamiento }
                    Seccion("Marcas")
                    Tarjeta {
                        Row {
                            when (ej.tipo) {
                                Tipo.TIEMPO -> Dato("${todas.maxOf { it.segundos }} s", "Mejor tiempo", Modifier.weight(1f))
                                else -> {
                                    val e1 = todas.maxOf { Calc.e1rmSerie(ej, it, pc) }
                                    Dato(Calc.kg(Math.round(e1 * 10) / 10.0) + " kg", "1RM estimado", Modifier.weight(1f))
                                    if (ej.tipo == Tipo.PESO_REPS) Dato(Calc.kg(todas.maxOf { it.peso }) + " kg", "Peso máximo", Modifier.weight(1f))
                                    else Dato("${todas.maxOf { it.reps }}", "Máx. reps", Modifier.weight(1f))
                                }
                            }
                            Dato("${sesiones.size}", "Sesiones", Modifier.weight(1f))
                        }
                    }
                    Seccion(if (ej.tipo == Tipo.TIEMPO) "Progreso (mejor tiempo)" else "Progreso (1RM estimado)")
                    Tarjeta {
                        val puntos = sesiones.takeLast(20).map { s ->
                            val ss = s.ejercicios.filter { it.ejercicioId == id }.flatMap { it.series }.filter { !it.calentamiento }
                            (if (ej.tipo == Tipo.TIEMPO) ss.maxOfOrNull { it.segundos.toDouble() } else ss.maxOfOrNull { Calc.e1rmSerie(ej, it, pc) } ?: 0.0)?.toFloat() ?: 0f
                        }
                        GraficaLinea(puntos)
                    }
                    Seccion("Historial")
                }
                items(sesiones.reversed().take(30), key = { it.id }) { s ->
                    Tarjeta(Modifier.padding(vertical = 4.dp), onClick = { Nav.ir(Pantalla.DetalleSesion(s.id)) }) {
                        Text(fechaLarga(s.inicio), fontWeight = FontWeight.SemiBold)
                        s.ejercicios.filter { it.ejercicioId == id }.flatMap { it.series }.forEach {
                            Text((if (it.calentamiento) "C  " else "") + textoSerie(ej, it), color = C.tenue, fontSize = 14.sp)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

/** Qué hace falta para la siguiente división del rango, en kg × reps. */
private fun objetivoSiguiente(ej: Ejercicio, nivel: NivelRango?, a: Ajustes): String {
    val actual = nivel?.puntuacion ?: 0.0
    val siguiente = Rango.entries.flatMap { r ->
        if (r == Rango.LEYENDA) listOf(r.desde) else {
            val sig = Rango.entries[r.ordinal + 1].desde
            val t = (sig - r.desde) / 3
            listOf(r.desde, r.desde + t, r.desde + 2 * t)
        }
    }.firstOrNull { it > actual + 1e-6 } ?: return "Has llegado al rango máximo."
    if (ej.tipo == Tipo.TIEMPO) return "Siguiente división: aguanta ${Math.ceil(siguiente / 1.05 * ej.estandar).toInt()} s"
    val ajusteSexo = if (a.sexo == Sexo.MUJER) (if (ej.musculo.superior) 0.6 else 0.75) else 1.0
    val e1 = siguiente / 1.05 * ej.estandar * ajusteSexo * a.pesoCorporal
    val carga8 = e1 / (1 + 8 / 30.0)
    return if (ej.tipo == Tipo.CORPORAL) {
        val extra = carga8 - ej.fraccion * a.pesoCorporal
        if (extra <= 0) {
            val reps = Math.ceil((e1 / (ej.fraccion * a.pesoCorporal) - 1) * 30).toInt().coerceAtLeast(1)
            "Siguiente división: $reps repeticiones sin lastre"
        } else "Siguiente división: 8 reps con +${Calc.kg(Math.ceil(extra * 2) / 2)} kg"
    } else "Siguiente división: ${Calc.kg(Math.ceil(carga8 * 2) / 2)} kg × 8 (o ${Calc.kg(Math.ceil(e1 * 2) / 2)} kg × 1)"
}
