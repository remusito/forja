package com.ruben.forja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.*
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PantallaSesion() {
    val s = Almacen.estado.activa
    if (s == null) { LaunchedEffect(Unit) { Nav.atras() }; return }
    val ahora = reloj()
    var terminar by remember { mutableStateOf(false) }
    var descartar by remember { mutableStateOf(false) }
    var renombrar by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = C.fondo,
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton({ Nav.atras() }) { Icon(Icons.Rounded.ExpandMore, "Minimizar") }
                Column(Modifier.weight(1f).clickable { renombrar = true }) {
                    Text(s.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1)
                    Text(Calc.formatoDuracion(ahora - s.inicio), color = C.acento, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    { terminar = true }, shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = C.verde, contentColor = Color.Black),
                ) { Text("Terminar", fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(8.dp))
            }
        },
        bottomBar = { PanelDescanso() },
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize().imePadding(), contentPadding = PaddingValues(12.dp)) {
            item {
                val pc = Almacen.estado.ajustes.pesoCorporal
                val vol = s.ejercicios.sumOf { x -> val ej = Almacen.ejercicio(x.ejercicioId); x.series.sumOf { Calc.volumenSerie(ej, it, pc) } }
                val hechas = s.ejercicios.sumOf { x -> x.series.count { it.hecha } }
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Dato(Calc.toneladas(vol), "Volumen", Modifier.weight(1f))
                    Dato("$hechas", "Series", Modifier.weight(1f))
                    Dato("${s.ejercicios.size}", "Ejercicios", Modifier.weight(1f))
                }
            }
            itemsIndexed(s.ejercicios, key = { i, x -> "$i-${x.ejercicioId}" }) { i, x ->
                TarjetaEjercicioSesion(i, x, s.ejercicios.size)
                Spacer(Modifier.height(10.dp))
            }
            item {
                if (s.ejercicios.isEmpty()) Vacio("Añade el primer ejercicio para empezar.")
                BotonPrincipal("Añadir ejercicio") { Nav.ir(Pantalla.Selector(Destino.Sesion)) }
                Spacer(Modifier.height(8.dp))
                TextButton({ descartar = true }, Modifier.fillMaxWidth()) { Text("Descartar entrenamiento", color = C.rojo) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (terminar) {
        val sinMarcar = s.ejercicios.sumOf { x -> x.series.count { !it.hecha } }
        val ninguna = s.ejercicios.none { x -> x.series.any { it.hecha } }
        AlertDialog(
            onDismissRequest = { terminar = false },
            title = { Text(if (ninguna) "No has marcado ninguna serie" else "¿Terminar entrenamiento?") },
            text = {
                Text(
                    when {
                        ninguna -> "Marca las series que hayas hecho con ✓. Si terminas así, el entrenamiento no se guardará."
                        sinMarcar > 0 -> "Hay $sinMarcar series sin marcar; no se guardarán."
                        else -> "¡Buen trabajo! Se guardará en tu historial."
                    },
                )
            },
            confirmButton = {
                TextButton({
                    terminar = false
                    val r = Almacen.terminar()
                    if (r != null && r.sesion.ejercicios.isNotEmpty()) Nav.reemplazar(Pantalla.Resumen) else Nav.atras()
                }) { Text("Terminar", color = C.verde) }
            },
            dismissButton = { TextButton({ terminar = false }) { Text("Seguir") } },
        )
    }
    if (descartar) AlertDialog(
        onDismissRequest = { descartar = false },
        title = { Text("¿Descartar entrenamiento?") },
        text = { Text("Se perderán todas las series de esta sesión.") },
        confirmButton = { TextButton({ descartar = false; Nav.atras(); Almacen.descartarActiva() }) { Text("Descartar", color = C.rojo) } },
        dismissButton = { TextButton({ descartar = false }) { Text("Cancelar") } },
    )
    if (renombrar) {
        var t by remember { mutableStateOf(s.nombre) }
        AlertDialog(
            onDismissRequest = { renombrar = false },
            title = { Text("Nombre del entrenamiento") },
            text = { OutlinedTextField(t, { t = it }, singleLine = true) },
            confirmButton = { TextButton({ Almacen.renombrarActiva(t.ifBlank { s.nombre }); renombrar = false }) { Text("Guardar") } },
            dismissButton = { TextButton({ renombrar = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun TarjetaEjercicioSesion(i: Int, x: EjercicioSesion, total: Int) {
    val ej = Almacen.ejercicio(x.ejercicioId)
    val anterior = remember(x.ejercicioId) { Almacen.anterior(x.ejercicioId) }
    var menu by remember { mutableStateOf(false) }
    var dialogoDescanso by remember { mutableStateOf(false) }
    var dialogoNotas by remember { mutableStateOf(false) }

    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoEjercicio(ej.nombre, ej.musculo, 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).clickable { Nav.ir(Pantalla.Ejercicio(ej.id)) }) {
                Text(ej.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = C.acento)
                Text("${ej.musculo.nombre} · descanso ${x.descanso} s", color = C.tenue, fontSize = 12.sp)
            }
            Box {
                IconButton({ menu = true }) { Icon(Icons.Rounded.MoreVert, "Opciones") }
                DropdownMenu(menu, { menu = false }) {
                    DropdownMenuItem({ Text("Reemplazar ejercicio") }, { menu = false; Nav.ir(Pantalla.Selector(Destino.Reemplazar(i))) }, leadingIcon = { Icon(Icons.Rounded.SwapHoriz, null) })
                    DropdownMenuItem({ Text("Tiempo de descanso") }, { menu = false; dialogoDescanso = true }, leadingIcon = { Icon(Icons.Rounded.Timer, null) })
                    DropdownMenuItem({ Text("Notas") }, { menu = false; dialogoNotas = true }, leadingIcon = { Icon(Icons.Rounded.EditNote, null) })
                    if (i > 0) DropdownMenuItem({ Text("Subir") }, { menu = false; Almacen.moverEjercicio(i, -1) }, leadingIcon = { Icon(Icons.Rounded.KeyboardArrowUp, null) })
                    if (i < total - 1) DropdownMenuItem({ Text("Bajar") }, { menu = false; Almacen.moverEjercicio(i, 1) }, leadingIcon = { Icon(Icons.Rounded.KeyboardArrowDown, null) })
                    DropdownMenuItem({ Text("Quitar", color = C.rojo) }, { menu = false; Almacen.quitarEjercicio(i) }, leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = C.rojo) })
                }
            }
        }
        if (x.notas.isNotBlank()) Text(x.notas, color = C.tenue, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(10.dp))

        // Cabecera de la tabla
        val etiquetaPeso = when (ej.tipo) { Tipo.CORPORAL -> "+KG"; Tipo.TIEMPO -> ""; else -> "KG" }
        val etiquetaReps = if (ej.tipo == Tipo.TIEMPO) "SEG" else "REPS"
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Cab("SERIE", Modifier.width(44.dp)); Cab("ANTERIOR", Modifier.weight(1.4f))
            if (ej.tipo != Tipo.TIEMPO) Cab(etiquetaPeso, Modifier.weight(1f))
            Cab(etiquetaReps, Modifier.weight(1f)); Spacer(Modifier.width(48.dp))
        }
        var normales = 0
        x.series.forEachIndexed { k, s ->
            val numero = if (s.calentamiento) "C" else (++normales).toString()
            FilaSerie(i, k, ej, s, numero, anterior.getOrNull(k))
        }
        TextButton({ Almacen.anadirSerie(i) }, Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Add, null, tint = C.texto); Text("Añadir serie", color = C.texto)
        }
    }

    if (dialogoDescanso) {
        AlertDialog(
            onDismissRequest = { dialogoDescanso = false },
            title = { Text("Descanso entre series") },
            text = {
                Column {
                    listOf(0, 30, 45, 60, 90, 120, 150, 180, 240, 300).forEach { seg ->
                        Opcion(if (seg == 0) "Sin temporizador" else if (seg < 60) "$seg s" else "${seg / 60}:${"%02d".format(seg % 60)} min", x.descanso == seg, Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Almacen.descansoEjercicio(i, seg); dialogoDescanso = false
                        }
                    }
                }
            },
            confirmButton = {},
        )
    }
    if (dialogoNotas) {
        var t by remember { mutableStateOf(x.notas) }
        AlertDialog(
            onDismissRequest = { dialogoNotas = false },
            title = { Text("Notas") },
            text = { OutlinedTextField(t, { t = it }, placeholder = { Text("Altura del asiento, agarre...") }) },
            confirmButton = { TextButton({ Almacen.notas(i, t); dialogoNotas = false }) { Text("Guardar") } },
            dismissButton = { TextButton({ dialogoNotas = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun Cab(t: String, m: Modifier) = Text(t, m, color = C.tenue, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)

@Composable
private fun FilaSerie(i: Int, k: Int, ej: Ejercicio, s: Serie, numero: String, previa: Serie?) {
    val fondo = if (s.hecha) C.verde.copy(alpha = 0.14f) else Color.Transparent
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(fondo).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(44.dp), contentAlignment = Alignment.Center) {
            Text(
                numero, fontWeight = FontWeight.Bold, color = if (s.calentamiento) Color(0xFFFFC145) else C.texto,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { menu = true }.padding(horizontal = 10.dp, vertical = 6.dp),
            )
            DropdownMenu(menu, { menu = false }) {
                DropdownMenuItem(
                    { Text(if (s.calentamiento) "Serie normal" else "Serie de calentamiento") },
                    { menu = false; Almacen.cambiarSerie(i, k) { it.copy(calentamiento = !it.calentamiento) } },
                )
                DropdownMenuItem({ Text("Borrar serie", color = C.rojo) }, { menu = false; Almacen.quitarSerie(i, k) })
            }
        }
        Text(
            previa?.let { textoSerie(ej, it) } ?: "—", Modifier.weight(1.4f).clickable(enabled = previa != null) {
                previa?.let { p -> Almacen.cambiarSerie(i, k) { it.copy(peso = p.peso, reps = p.reps, segundos = p.segundos) } }
            },
            color = C.tenue, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 1,
        )
        if (ej.tipo != Tipo.TIEMPO) {
            CampoNumero(s.peso, decimal = true, Modifier.weight(1f)) { v -> Almacen.cambiarSerie(i, k) { it.copy(peso = v) } }
            CampoNumero(s.reps.toDouble(), decimal = false, Modifier.weight(1f)) { v -> Almacen.cambiarSerie(i, k) { it.copy(reps = v.toInt()) } }
        } else {
            CampoNumero(s.segundos.toDouble(), decimal = false, Modifier.weight(1f)) { v -> Almacen.cambiarSerie(i, k) { it.copy(segundos = v.toInt()) } }
        }
        Box(
            Modifier.padding(horizontal = 6.dp).size(36.dp).clip(RoundedCornerShape(10.dp))
                .background(if (s.hecha) C.verde else C.superficie2).clickable { Almacen.alternarHecha(i, k) },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Check, "Hecha", tint = if (s.hecha) Color.Black else C.tenue, modifier = Modifier.size(20.dp)) }
    }
}

private fun formatear(v: Double, decimal: Boolean): String =
    if (v == 0.0) "" else if (decimal) Calc.kg(v) else v.toLong().toString()

private fun leer(t: String): Double = t.replace(',', '.').toDoubleOrNull() ?: 0.0

/** Campo numérico que conserva lo que escribes (p. ej. "62,") y solo se reescribe si el valor cambia desde fuera. */
@Composable
private fun CampoNumero(valor: Double, decimal: Boolean, modifier: Modifier, onCambio: (Double) -> Unit) {
    var texto by remember { mutableStateOf(formatear(valor, decimal)) }
    LaunchedEffect(valor) { if (leer(texto) != valor) texto = formatear(valor, decimal) }
    BasicTextField(
        texto,
        { t ->
            val limpio = t.filter { it.isDigit() || (decimal && (it == ',' || it == '.')) }.take(6)
            texto = limpio
            onCambio(leer(limpio))
        },
        modifier.padding(horizontal = 4.dp).clip(RoundedCornerShape(8.dp)).background(C.superficie2).padding(vertical = 9.dp),
        singleLine = true,
        textStyle = TextStyle(color = C.texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
        cursorBrush = SolidColor(C.acento),
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        decorationBox = { campo ->
            Box(contentAlignment = Alignment.Center) {
                if (texto.isEmpty()) Text("0", color = C.tenue.copy(alpha = 0.5f), fontSize = 16.sp)
                campo()
            }
        },
    )
}

@Composable
private fun PanelDescanso() {
    val fin = Almacen.descansoFin ?: return
    val ahora = reloj(250)
    val resta = (fin - ahora).coerceAtLeast(0)
    val total = Almacen.descansoTotal.coerceAtLeast(1) * 1000f
    Column(Modifier.fillMaxWidth().background(C.superficie).navigationBarsPadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Timer, null, tint = C.acento)
            Spacer(Modifier.width(8.dp))
            Text("Descanso", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(Calc.formatoDuracion(resta), fontSize = 28.sp, fontWeight = FontWeight.Black, color = C.acento)
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { resta / total }, Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = C.acento, trackColor = C.superficie2,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ Almacen.ajustarDescanso(-15) }, Modifier.weight(1f)) { Text("−15 s", color = C.texto) }
            OutlinedButton({ Almacen.ajustarDescanso(15) }, Modifier.weight(1f)) { Text("+15 s", color = C.texto) }
            Button({ Almacen.saltarDescanso() }, Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = C.acento, contentColor = Color.Black)) { Text("Saltar") }
        }
    }
}

// ---------- Resumen al terminar ----------

@Composable
fun PantallaResumen() {
    val r = Almacen.ultimoResumen
    if (r == null) { LaunchedEffect(Unit) { Nav.atras() }; return }
    val total = Almacen.estado.historial.size
    Scaffold(containerColor = C.fondo, bottomBar = {
        Column(Modifier.navigationBarsPadding().padding(16.dp)) {
            val estiramientos = remember(r.sesion.id) { Estiramientos.para(r.sesion) }
            Button(
                { Nav.reemplazar(Pantalla.Estiramientos(r.sesion.id)) }, Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = C.verde, contentColor = Color.Black),
            ) {
                Icon(Icons.Rounded.SelfImprovement, null); Spacer(Modifier.width(8.dp))
                Text("Estirar ahora · ${estiramientos.size} estiramientos", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            BotonSecundario("Ahora no") { Nav.atras() }
        }
    }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                Spacer(Modifier.height(24.dp))
                Box(Modifier.size(96.dp).clip(CircleShape).background(C.acento.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.EmojiEvents, null, tint = C.acento, modifier = Modifier.size(56.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("¡Entrenamiento completado!", fontSize = 26.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                Text("Es tu entrenamiento número $total", color = C.tenue)
                Spacer(Modifier.height(20.dp))
                Tarjeta {
                    Row {
                        Dato(Calc.formatoDuracion(Calc.duracion(r.sesion)), "Duración", Modifier.weight(1f))
                        Dato(Calc.toneladas(r.volumen), "Volumen", Modifier.weight(1f))
                        Dato("${r.series}", "Series", Modifier.weight(1f))
                    }
                }
                val racha = Calc.racha(Almacen.estado.historial, Almacen.estado.ajustes.objetivoSemanal)
                if (racha > 0) {
                    Spacer(Modifier.height(10.dp))
                    Tarjeta {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocalFireDepartment, null, tint = C.acento, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Racha de $racha ${if (racha == 1) "semana" else "semanas"}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
            }
            if (r.subidas.isNotEmpty()) {
                item { Seccion("Subidas de rango") }
                items(r.subidas) { (m, n) ->
                    Tarjeta(Modifier.padding(vertical = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Insignia(n, 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(m.nombre, fontWeight = FontWeight.Bold)
                                Text("Nuevo rango: ${n.texto}", color = Color(n.rango.color))
                            }
                        }
                    }
                }
            }
            if (r.records.isNotEmpty()) {
                item { Seccion("Nuevos récords") }
                items(r.records) { rec ->
                    Tarjeta(Modifier.padding(vertical = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, null, tint = Color(0xFFF2C14E))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(rec.ejercicio.nombre, fontWeight = FontWeight.Bold)
                                Text("1RM estimado: ${Calc.kg(rec.antes)} → ${Calc.kg(Math.round(rec.ahora * 10) / 10.0)} kg", color = C.tenue, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
            item { Seccion("Ejercicios") }
            items(r.sesion.ejercicios) { x ->
                val ej = Almacen.ejercicio(x.ejercicioId)
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconoEjercicio(ej.nombre, ej.musculo, 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(ej.nombre, Modifier.weight(1f))
                    Text("${x.series.size} series", color = C.tenue)
                }
            }
        }
    }
}

// ---------- Historial ----------

private val formatoMes = SimpleDateFormat("MMMM yyyy", Locale("es", "ES"))
private val formatoHora = SimpleDateFormat("HH:mm", Locale("es", "ES"))

@Composable
fun PantallaHistorial() {
    val h = Almacen.estado.historial.sortedByDescending { it.inicio }
    Scaffold(containerColor = C.fondo, topBar = { Barra("Historial", { Nav.atras() }) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            if (h.isEmpty()) item { Vacio("Aún no has terminado ningún entrenamiento.") }
            h.groupBy { formatoMes.format(it.inicio).replaceFirstChar { c -> c.uppercase() } }.forEach { (mes, ss) ->
                item { Seccion("$mes · ${ss.size}") }
                items(ss, key = { it.id }) { s -> Box(Modifier.padding(vertical = 5.dp)) { TarjetaSesion(s) } }
            }
        }
    }
}

@Composable
fun PantallaDetalleSesion(id: Long) {
    val s = Almacen.estado.historial.firstOrNull { it.id == id }
    if (s == null) { LaunchedEffect(Unit) { Nav.atras() }; return }
    var borrar by remember { mutableStateOf(false) }
    val pc = Almacen.estado.ajustes.pesoCorporal
    Scaffold(containerColor = C.fondo, topBar = {
        Barra(s.nombre, { Nav.atras() }) { IconButton({ borrar = true }) { Icon(Icons.Rounded.Delete, "Borrar") } }
    }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            item {
                Text("${fechaLarga(s.inicio)} · ${formatoHora.format(s.inicio)}", color = C.tenue)
                Spacer(Modifier.height(12.dp))
                Tarjeta {
                    Row {
                        val vol = s.ejercicios.sumOf { x -> val ej = Almacen.ejercicio(x.ejercicioId); x.series.sumOf { Calc.volumenSerie(ej, it, pc) } }
                        Dato(Calc.formatoMin(Calc.duracion(s)), "Duración", Modifier.weight(1f))
                        Dato(Calc.toneladas(vol), "Volumen", Modifier.weight(1f))
                        Dato("${s.ejercicios.sumOf { it.series.size }}", "Series", Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(12.dp))
                BotonSecundario("Repetir este entrenamiento") {
                    if (Almacen.estado.activa == null) { Almacen.repetir(s); Nav.reemplazar(Pantalla.Sesion) }
                }
            }
            items(s.ejercicios) { x ->
                val ej = Almacen.ejercicio(x.ejercicioId)
                Spacer(Modifier.height(10.dp))
                Tarjeta(onClick = { Nav.ir(Pantalla.Ejercicio(ej.id)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEjercicio(ej.nombre, ej.musculo, 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(ej.nombre, fontWeight = FontWeight.Bold, color = C.acento)
                    }
                    if (x.notas.isNotBlank()) Text(x.notas, color = C.tenue, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    var n = 0
                    x.series.forEach { se ->
                        Row(Modifier.padding(vertical = 2.dp)) {
                            Text(if (se.calentamiento) "C" else "${++n}", Modifier.width(28.dp), color = C.tenue)
                            Text(textoSerie(ej, se), Modifier.weight(1f))
                            val e1 = Calc.e1rmSerie(ej, se, pc)
                            if (e1 > 0 && se.reps > 1) Text("1RM ≈ ${Calc.kg(Math.round(e1 * 10) / 10.0)}", color = C.tenue, fontSize = 13.sp)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
    if (borrar) AlertDialog(
        onDismissRequest = { borrar = false },
        title = { Text("¿Borrar este entrenamiento?") },
        text = { Text("Se quitará del historial, las estadísticas y los rangos.") },
        confirmButton = { TextButton({ borrar = false; Nav.atras(); Almacen.borrarSesion(id) }) { Text("Borrar", color = C.rojo) } },
        dismissButton = { TextButton({ borrar = false }) { Text("Cancelar") } },
    )
}
