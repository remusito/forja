package com.ruben.forja.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.*
import java.text.SimpleDateFormat
import java.util.Locale

private const val SEMANA = 7L * 24 * 3600 * 1000

@Composable
fun PestanaPerfil() {
    val e = Almacen.estado
    val aj = e.ajustes
    val pc = aj.pesoCorporal
    val h = e.historial
    val global = Almacen.nivelGlobal(e)
    var periodo by remember { mutableIntStateOf(0) } // 0 volumen, 1 sesiones, 2 tiempo

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(C.acento), contentAlignment = Alignment.Center) {
                    Text(aj.nombre.firstOrNull()?.uppercase() ?: "F", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.Black)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(aj.nombre.ifBlank { "Atleta" }, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text(listOfNotNull(aj.edad.takeIf { it > 0 }?.let { "$it años" }, "${Calc.kg(pc)} kg", global?.texto ?: "sin rango").joinToString(" · "), color = C.tenue)
                }
                IconButton({ Nav.ir(Pantalla.Ajustes) }) { Icon(Icons.Rounded.Settings, "Ajustes") }
            }
            Spacer(Modifier.height(16.dp))
            Tarjeta {
                val vol = h.sumOf { s -> s.ejercicios.sumOf { x -> val ej = Almacen.ejercicio(x.ejercicioId); x.series.sumOf { Calc.volumenSerie(ej, it, pc) } } }
                Row {
                    Dato("${h.size}", "Entrenos", Modifier.weight(1f))
                    Dato(Calc.toneladas(vol), "Levantado", Modifier.weight(1f))
                    Dato("${h.sumOf { Calc.duracion(it) } / 3600000} h", "Entrenando", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row {
                    Dato("${Calc.racha(h, aj.objetivoSemanal)}", "Racha actual", Modifier.weight(1f), C.acento)
                    Dato("${Calc.mejorRacha(h, aj.objetivoSemanal)}", "Mejor racha", Modifier.weight(1f))
                    Dato("${aj.objetivoSemanal}/sem", "Objetivo", Modifier.weight(1f))
                }
            }
        }

        item {
            Seccion("Últimas 12 semanas")
            Tarjeta {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Volumen", "Sesiones", "Tiempo").forEachIndexed { i, t -> FilterChip(periodo == i, { periodo = i }, { Text(t) }) }
                }
                Spacer(Modifier.height(12.dp))
                val actual = Calc.inicioSemana(System.currentTimeMillis())
                val semanas = (11 downTo 0).map { actual - it * SEMANA }
                val valores = semanas.map { ini ->
                    val ss = h.filter { it.inicio >= ini && it.inicio < ini + SEMANA }
                    when (periodo) {
                        0 -> ss.sumOf { s -> s.ejercicios.sumOf { x -> val ej = Almacen.ejercicio(x.ejercicioId); x.series.sumOf { Calc.volumenSerie(ej, it, pc) } } }.toFloat()
                        1 -> ss.size.toFloat()
                        else -> ss.sumOf { Calc.duracion(it) } / 60000f
                    }
                }
                val fmt = SimpleDateFormat("d/M", Locale("es", "ES"))
                GraficaBarras(valores, semanas.mapIndexed { i, t -> if (i % 2 == 1) fmt.format(t) else "" })
                Text(
                    when (periodo) {
                        0 -> "Esta semana: ${Calc.toneladas(valores.last().toDouble())}"
                        1 -> "Esta semana: ${valores.last().toInt()} sesiones"
                        else -> "Esta semana: ${valores.last().toInt()} min"
                    },
                    color = C.tenue, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        item {
            Seccion("Series por músculo (30 días)")
            Tarjeta {
                val desde = System.currentTimeMillis() - 30L * 24 * 3600 * 1000
                val porMusculo = h.filter { it.inicio >= desde }
                    .flatMap { s -> s.ejercicios.map { Almacen.ejercicio(it.ejercicioId).musculo to it.series.count { x -> !x.calentamiento } } }
                    .groupBy({ it.first }, { it.second }).mapValues { it.value.sum() }
                if (porMusculo.isEmpty()) Vacio("Sin entrenamientos en los últimos 30 días.")
                else {
                    val max = porMusculo.values.max()
                    Musculo.entries.sortedByDescending { porMusculo[it] ?: 0 }.forEach { m -> BarraMusculo(m, porMusculo[m] ?: 0, max) }
                }
            }
        }

        item {
            Seccion("Más")
            Tarjeta {
                FilaMenu(Icons.Rounded.History, "Historial de entrenamientos", "${h.size} sesiones") { Nav.ir(Pantalla.Historial) }
                FilaMenu(Icons.Rounded.MonitorWeight, "Peso corporal", "${Calc.kg(pc)} kg") { Nav.ir(Pantalla.Peso) }
                FilaMenu(Icons.Rounded.Settings, "Ajustes y copia de seguridad", null) { Nav.ir(Pantalla.Ajustes) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FilaMenu(icono: ImageVector, texto: String, valor: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icono, null, tint = C.acento)
        Spacer(Modifier.width(14.dp))
        Text(texto, Modifier.weight(1f))
        if (valor != null) Text(valor, color = C.tenue)
        Icon(Icons.Rounded.ChevronRight, null, tint = C.tenue)
    }
}

// ---------- Peso corporal ----------

@Composable
fun PantallaPeso() {
    val e = Almacen.estado
    var nuevo by remember { mutableStateOf(Calc.kg(e.ajustes.pesoCorporal)) }
    val fmt = SimpleDateFormat("d MMM yyyy", Locale("es", "ES"))
    Scaffold(containerColor = C.fondo, topBar = { Barra("Peso corporal", { Nav.atras() }) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize().imePadding(), contentPadding = PaddingValues(16.dp)) {
            item {
                Tarjeta {
                    Text("Registrar el peso de hoy", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            nuevo, { nuevo = it }, Modifier.weight(1f), singleLine = true, suffix = { Text("kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        )
                        Spacer(Modifier.width(10.dp))
                        val kg = nuevo.replace(',', '.').toDoubleOrNull()
                        Button({ kg?.let { Almacen.registrarPeso(it) } }, enabled = kg != null && kg in 25.0..300.0,
                            colors = ButtonDefaults.buttonColors(containerColor = C.acento, contentColor = Color.Black)) { Text("Guardar") }
                    }
                }
                if (e.ajustes.altura > 0) {
                    val m = e.ajustes.altura / 100.0
                    val imc = e.ajustes.pesoCorporal / (m * m)
                    val tipo = when { imc < 18.5 -> "bajo peso"; imc < 25 -> "normal"; imc < 30 -> "sobrepeso"; else -> "obesidad" }
                    Text("IMC: ${"%.1f".format(imc).replace('.', ',')} ($tipo) · el IMC no distingue músculo de grasa", color = C.tenue, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                }
                Seccion("Evolución")
                Tarjeta { GraficaLinea(e.pesos.takeLast(30).map { it.kg.toFloat() }) }
                if (e.pesos.size >= 2) {
                    val dif = e.pesos.last().kg - e.pesos.first().kg
                    Text(
                        "${if (dif >= 0) "+" else ""}${Calc.kg(Math.round(dif * 10) / 10.0)} kg desde el ${fmt.format(e.pesos.first().fecha)}",
                        color = C.tenue, modifier = Modifier.padding(top = 8.dp),
                    )
                }
                Seccion("Registros")
            }
            items(e.pesos.reversed()) { r ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(fmt.format(r.fecha), Modifier.weight(1f))
                    Text("${Calc.kg(r.kg)} kg", fontWeight = FontWeight.Bold)
                    IconButton({ Almacen.borrarPeso(r) }) { Icon(Icons.Rounded.Close, "Borrar", tint = C.tenue) }
                }
            }
        }
    }
}

// ---------- Ajustes ----------

@Composable
fun PantallaAjustes() {
    val ctx = LocalContext.current
    val aj = Almacen.estado.ajustes
    var nombre by remember { mutableStateOf(aj.nombre) }
    var confirmarImportar by remember { mutableStateOf<String?>(null) }

    val exportar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) runCatching {
            ctx.contentResolver.openOutputStream(uri)!!.use { it.write(Almacen.exportar().toByteArray()) }
        }.onSuccess { Toast.makeText(ctx, "Copia guardada", Toast.LENGTH_SHORT).show() }
            .onFailure { Toast.makeText(ctx, "No se pudo guardar: ${it.message}", Toast.LENGTH_LONG).show() }
    }
    val importar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching { ctx.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() } }
            .onSuccess { confirmarImportar = it }
            .onFailure { Toast.makeText(ctx, "No se pudo leer el archivo", Toast.LENGTH_LONG).show() }
    }

    Scaffold(containerColor = C.fondo, topBar = { Barra("Ajustes", { Nav.atras() }) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize().imePadding(), contentPadding = PaddingValues(16.dp)) {
            item {
                Seccion("Perfil")
                OutlinedTextField(nombre, { nombre = it; Almacen.ajustes { a -> a.copy(nombre = it.trim()) } }, Modifier.fillMaxWidth(), label = { Text("Nombre") }, singleLine = true)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Sexo.entries.forEach { s -> Opcion(s.nombre, aj.sexo == s, Modifier.weight(1f)) { Almacen.ajustes { it.copy(sexo = s) } } }
                }

                Seccion("Tus datos")
                Tarjeta {
                    val partes = listOfNotNull(
                        aj.edad.takeIf { it > 0 }?.let { "$it años" }, aj.altura.takeIf { it > 0 }?.let { "$it cm" },
                        "${Calc.kg(aj.pesoCorporal)} kg",
                    )
                    Text(partes.joinToString(" · "), fontWeight = FontWeight.SemiBold)
                    Text(
                        listOf(aj.objetivo.nombre, aj.experiencia.nombre.lowercase(), Requisitos.resumen(aj.herramientas).lowercase(), "${aj.minutos} min por sesión").joinToString(" · "),
                        color = C.tenue, fontSize = 13.sp,
                    )
                    if (aj.lesiones.isNotEmpty()) Text("Evitar: " + aj.lesiones.joinToString(", ") { it.nombre.lowercase() }, color = C.tenue, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    BotonSecundario("Repetir cuestionario y crear plan nuevo") {
                        Nav.pila.clear(); Almacen.ajustes { it.copy(datosCompletos = false) }
                    }
                }

                Seccion("Mi material")
                Tarjeta(onClick = { Nav.ir(Pantalla.Material) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(Requisitos.resumen(aj.herramientas), fontWeight = FontWeight.SemiBold)
                            Text("Cambia lo que tienes y mira qué ejercicios puedes hacer", color = C.tenue, fontSize = 13.sp)
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = C.tenue)
                    }
                }

                Seccion("Objetivo semanal")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..7).forEach { n -> Opcion("$n", aj.objetivoSemanal == n, Modifier.weight(1f)) { Almacen.ajustes { it.copy(objetivoSemanal = n) } } }
                }

                Seccion("Descanso por defecto")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(60, 90, 120, 180).forEach { s -> Opcion("${s}s", aj.descanso == s, Modifier.weight(1f)) { Almacen.ajustes { it.copy(descanso = s) } } }
                }

                Seccion("Al terminar el descanso")
                Tarjeta {
                    Interruptor("Vibrar", aj.vibrar) { v -> Almacen.ajustes { it.copy(vibrar = v) } }
                    Interruptor("Sonido", aj.sonido) { v -> Almacen.ajustes { it.copy(sonido = v) } }
                }

                Seccion("Copia de seguridad")
                Text("Todo se guarda solo en este móvil. Exporta una copia para no perder tu historial.", color = C.tenue, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                BotonSecundario("Exportar copia (.json)") {
                    val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(System.currentTimeMillis())
                    exportar.launch("forja-$fecha.json")
                }
                Spacer(Modifier.height(8.dp))
                BotonSecundario("Importar copia") { importar.launch(arrayOf("application/json", "text/plain", "*/*")) }
                Spacer(Modifier.height(24.dp))
                Seccion("Actualizaciones")
                FilaActualizaciones()
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    confirmarImportar?.let { texto ->
        AlertDialog(
            onDismissRequest = { confirmarImportar = null },
            title = { Text("¿Reemplazar los datos?") },
            text = { Text("Se sustituirán tu historial, planes y ajustes por los de la copia.") },
            confirmButton = {
                TextButton({
                    confirmarImportar = null
                    runCatching { Almacen.importar(texto) }
                        .onSuccess { Toast.makeText(ctx, "Copia importada", Toast.LENGTH_SHORT).show() }
                        .onFailure { Toast.makeText(ctx, "El archivo no es una copia válida", Toast.LENGTH_LONG).show() }
                }) { Text("Importar", color = C.rojo) }
            },
            dismissButton = { TextButton({ confirmarImportar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun Interruptor(texto: String, valor: Boolean, onCambio: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(texto, Modifier.weight(1f))
        Switch(valor, onCambio, colors = SwitchDefaults.colors(checkedTrackColor = C.acento, checkedThumbColor = Color.Black))
    }
}
