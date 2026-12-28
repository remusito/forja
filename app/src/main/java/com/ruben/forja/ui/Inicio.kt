package com.ruben.forja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.Almacen
import com.ruben.forja.data.Calc
import com.ruben.forja.data.Musculo
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val DIA = 24L * 3600 * 1000

private fun saludo(): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when { h < 6 -> "Buenas noches"; h < 13 -> "Buenos días"; h < 21 -> "Buenas tardes"; else -> "Buenas noches" }
}

@Composable
fun PestanaInicio() {
    val e = Almacen.estado
    val aj = e.ajustes
    val ahora = System.currentTimeMillis()
    val semana = Calc.inicioSemana(ahora)
    val estaSemana = e.historial.filter { it.inicio >= semana }
    val racha = Calc.racha(e.historial, aj.objetivoSemanal)
    val plan = e.planes.firstOrNull { it.id == e.planActivo }
    val pc = aj.pesoCorporal

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(saludo() + if (aj.nombre.isNotBlank()) "," else "", color = C.tenue, fontSize = 16.sp)
                    if (aj.nombre.isNotBlank()) Text(aj.nombre, fontSize = 30.sp, fontWeight = FontWeight.Black)
                }
                Row(
                    Modifier.clip(CircleShape).background(C.superficie).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = if (racha > 0) C.acento else C.tenue)
                    Spacer(Modifier.width(4.dp))
                    Text("$racha", fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Objetivo semanal
        item {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Anillo(estaSemana.size / aj.objetivoSemanal.toFloat(), 96.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${estaSemana.size}/${aj.objetivoSemanal}", fontWeight = FontWeight.Black, fontSize = 22.sp)
                            Text("sesiones", fontSize = 11.sp, color = C.tenue)
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Objetivo semanal", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        val faltan = aj.objetivoSemanal - estaSemana.size
                        Text(
                            when {
                                faltan <= 0 -> "¡Cumplido! Tu racha es de $racha ${if (racha == 1) "semana" else "semanas"}."
                                racha > 0 -> "Te faltan $faltan para mantener tu racha de $racha."
                                else -> "Te faltan $faltan para empezar una racha."
                            },
                            color = C.tenue, fontSize = 14.sp,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                // Días de la semana
                val letras = listOf("L", "M", "X", "J", "V", "S", "D")
                val hoy = Calc.inicioDia(ahora)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    letras.forEachIndexed { i, l ->
                        val dia = Calc.inicioDia(semana + i * DIA + DIA / 2)
                        val entreno = estaSemana.any { Calc.inicioDia(it.inicio) == dia }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(l, color = if (dia == hoy) C.texto else C.tenue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Box(
                                Modifier.size(34.dp).clip(CircleShape).background(
                                    when { entreno -> C.acento; dia == hoy -> C.superficie2; else -> C.fondo },
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (entreno) Icon(Icons.Rounded.Check, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Siguiente entrenamiento
        item {
            Seccion("Siguiente entrenamiento")
            if (e.activa != null) {
                Tarjeta(onClick = { Nav.ir(Pantalla.Sesion) }) {
                    Text("Entrenamiento en curso", color = C.acento, fontWeight = FontWeight.Bold)
                    Text(e.activa.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    BotonPrincipal("Continuar") { Nav.ir(Pantalla.Sesion) }
                }
            } else if (plan != null && plan.dias.isNotEmpty()) {
                val i = plan.siguienteDia.coerceIn(0, plan.dias.lastIndex)
                val d = plan.dias[i]
                Tarjeta {
                    Text(plan.nombre, color = C.tenue, fontSize = 13.sp)
                    Text(d.nombre, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    val musc = d.ejercicios.map { Almacen.ejercicio(it.ejercicioId).musculo }.distinct()
                    Text(
                        "${d.ejercicios.size} ejercicios · ${d.ejercicios.sumOf { it.series }} series" +
                            if (musc.isNotEmpty()) " · " + nombreMusculos(musc.take(4)) else "",
                        color = C.tenue, fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    d.ejercicios.take(5).forEach {
                        val ej = Almacen.ejercicio(it.ejercicioId)
                        Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoEjercicio(ej.nombre, ej.musculo, 32.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(ej.nombre, Modifier.weight(1f), fontSize = 15.sp)
                            Text("${it.series} × ${it.repsMin}-${it.repsMax}", color = C.tenue, fontSize = 13.sp)
                        }
                    }
                    if (d.ejercicios.size > 5) Text("+${d.ejercicios.size - 5} más", color = C.tenue, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    BotonPrincipal("Empezar", enabled = d.ejercicios.isNotEmpty()) {
                        Almacen.empezarDia(plan, i); Nav.ir(Pantalla.Sesion)
                    }
                }
            } else {
                Tarjeta {
                    Text("Aún no tienes un plan", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Elige una plantilla o crea tu propio plan de entrenamiento.", color = C.tenue)
                    Spacer(Modifier.height(12.dp))
                    BotonPrincipal("Elegir plan") { Nav.ir(Pantalla.Plantillas) }
                    Spacer(Modifier.height(8.dp))
                    BotonSecundario("Entrenamiento libre") { Almacen.empezarVacia(); Nav.ir(Pantalla.Sesion) }
                }
            }
        }

        // Resumen de la semana
        item {
            Seccion("Esta semana")
            Tarjeta {
                val vol = estaSemana.sumOf { s -> s.ejercicios.sumOf { x -> val ej = Almacen.ejercicio(x.ejercicioId); x.series.sumOf { Calc.volumenSerie(ej, it, pc) } } }
                val series = estaSemana.sumOf { s -> s.ejercicios.sumOf { it.series.size } }
                val tiempo = estaSemana.sumOf { Calc.duracion(it) }
                Row {
                    Dato(Calc.toneladas(vol), "Volumen", Modifier.weight(1f))
                    Dato("$series", "Series", Modifier.weight(1f))
                    Dato(Calc.formatoMin(tiempo), "Tiempo", Modifier.weight(1f))
                }
                // Series por músculo
                val porMusculo = estaSemana.flatMap { s -> s.ejercicios.map { Almacen.ejercicio(it.ejercicioId).musculo to it.series.count { x -> !x.calentamiento } } }
                    .groupBy({ it.first }, { it.second }).mapValues { it.value.sum() }.toList().sortedByDescending { it.second }
                if (porMusculo.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("Series por músculo", color = C.tenue, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    val max = porMusculo.first().second.coerceAtLeast(1)
                    porMusculo.take(8).forEach { (m, n) -> BarraMusculo(m, n, max) }
                }
            }
        }

        // Última sesión
        val ultima = e.historial.maxByOrNull { it.inicio }
        if (ultima != null) item {
            Seccion("Último entrenamiento")
            TarjetaSesion(ultima)
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun BarraMusculo(m: Musculo, n: Int, max: Int) {
    Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(m.nombre, Modifier.width(96.dp), fontSize = 13.sp)
        Box(Modifier.weight(1f).height(10.dp).clip(CircleShape).background(C.superficie2)) {
            Box(Modifier.fillMaxWidth(n / max.toFloat()).fillMaxHeight().clip(CircleShape).background(colorMusculo(m)))
        }
        Text("$n", Modifier.width(32.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

private val formatoFecha = SimpleDateFormat("EEEE d 'de' MMMM", Locale("es", "ES"))

fun fechaLarga(t: Long): String = formatoFecha.format(t).replaceFirstChar { it.uppercase() }

@Composable
fun TarjetaSesion(s: com.ruben.forja.data.Sesion) {
    val pc = Almacen.estado.ajustes.pesoCorporal
    Tarjeta(onClick = { Nav.ir(Pantalla.DetalleSesion(s.id)) }) {
        Text(s.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(fechaLarga(s.inicio), color = C.tenue, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Row {
            val vol = s.ejercicios.sumOf { x -> val ej = Almacen.ejercicio(x.ejercicioId); x.series.sumOf { Calc.volumenSerie(ej, it, pc) } }
            Etiqueta(Calc.formatoMin(Calc.duracion(s)))
            Spacer(Modifier.width(8.dp))
            Etiqueta(Calc.toneladas(vol))
            Spacer(Modifier.width(8.dp))
            Etiqueta("${s.ejercicios.sumOf { it.series.size }} series")
        }
        Spacer(Modifier.height(10.dp))
        s.ejercicios.take(4).forEach { x ->
            val ej = Almacen.ejercicio(x.ejercicioId)
            val mejor = x.series.maxByOrNull { Calc.e1rmSerie(ej, it, pc) }
            Row(Modifier.padding(vertical = 2.dp)) {
                Text("${x.series.size} × ${ej.nombre}", Modifier.weight(1f), fontSize = 14.sp, color = C.tenue)
                if (mejor != null) Text(textoSerie(ej, mejor), fontSize = 14.sp)
            }
        }
        if (s.ejercicios.size > 4) Text("+${s.ejercicios.size - 4} más", color = C.tenue, fontSize = 13.sp)
    }
}

fun textoSerie(ej: com.ruben.forja.data.Ejercicio, s: com.ruben.forja.data.Serie): String = when (ej.tipo) {
    com.ruben.forja.data.Tipo.TIEMPO -> "${s.segundos} s"
    com.ruben.forja.data.Tipo.CORPORAL -> if (s.peso > 0) "+${Calc.kg(s.peso)} kg × ${s.reps}" else "${s.reps} reps"
    else -> "${Calc.kg(s.peso)} kg × ${s.reps}"
}
