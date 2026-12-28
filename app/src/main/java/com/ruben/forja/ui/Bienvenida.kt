package com.ruben.forja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.ruben.forja.data.*

private const val PASOS = 11

/** Cuestionario inicial. Los usuarios que ya pasaron la bienvenida de la 1.0 empiezan en el paso 1 con sus datos puestos. */
@Composable
fun Bienvenida() {
    val inicial = Almacen.estado.ajustes
    var paso by remember { mutableIntStateOf(if (inicial.bienvenidaVista) 1 else 0) }
    var a by remember { mutableStateOf(inicial) }
    var sitio by remember { mutableStateOf(Requisitos.sitio(inicial.herramientas)) }
    var edad by remember { mutableStateOf(if (inicial.edad > 0) inicial.edad.toString() else "") }
    var altura by remember { mutableStateOf(if (inicial.altura > 0) inicial.altura.toString() else "") }
    var peso by remember { mutableStateOf(Calc.kg(inicial.pesoCorporal)) }

    val edadOk = edad.toIntOrNull()?.let { it in 12..99 } == true
    val alturaOk = altura.toIntOrNull()?.let { it in 120..230 } == true
    val pesoOk = peso.replace(',', '.').toDoubleOrNull()?.let { it in 25.0..300.0 } == true
    val puedeSeguir = when (paso) { 2 -> edadOk && alturaOk; 3 -> pesoOk; 6 -> sitio != null || inicial.bienvenidaVista; else -> true }

    fun conDatos() = a.copy(
        edad = edad.toIntOrNull() ?: 0, altura = altura.toIntOrNull() ?: 0,
        pesoCorporal = peso.replace(',', '.').toDoubleOrNull() ?: a.pesoCorporal,
    )

    fun terminar(usarPlan: Boolean) {
        val fin = conDatos().copy(bienvenidaVista = true, datosCompletos = true)
        val pesoCambio = Almacen.estado.pesos.isEmpty() || Almacen.estado.pesos.last().kg != fin.pesoCorporal
        Almacen.ajustes { fin }
        if (pesoCambio) Almacen.registrarPeso(fin.pesoCorporal)
        if (usarPlan) Almacen.usarPlan(Generador.generar(fin))
        Nav.pestana = Pestana.INICIO
    }

    Surface(Modifier.fillMaxSize(), color = C.fondo) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (paso > (if (inicial.bienvenidaVista) 1 else 0)) {
                    IconButton({ paso-- }) { Icon(Icons.Rounded.ChevronLeft, "Atrás") }
                }
                LinearProgressIndicator(
                    progress = { (paso + 1) / PASOS.toFloat() }, modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = C.acento, trackColor = C.superficie2,
                )
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 28.dp)) {
                when (paso) {
                    0 -> Intro()
                    1 -> {
                        if (inicial.bienvenidaVista) {
                            Etiqueta("Novedad", C.acento); Spacer(Modifier.height(10.dp))
                            Text("Completa tu perfil para que Forja te prepare un plan a tu medida.", color = C.tenue, fontSize = 15.sp)
                            Spacer(Modifier.height(20.dp))
                        }
                        Titulo("¿Cómo te llamas?")
                        OutlinedTextField(a.nombre, { a = a.copy(nombre = it) }, Modifier.fillMaxWidth(), placeholder = { Text("Tu nombre") }, singleLine = true)
                        Spacer(Modifier.height(24.dp))
                        Text("Sexo", color = C.tenue); Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Sexo.entries.forEach { s -> Opcion(s.nombre, a.sexo == s, Modifier.weight(1f)) { a = a.copy(sexo = s) } }
                        }
                    }
                    2 -> {
                        Titulo("¿Qué edad y altura tienes?")
                        Subtitulo("Ajustamos el volumen de entrenamiento a tu edad.")
                        CampoGrande(edad, { edad = it.filter(Char::isDigit).take(2) }, "años", KeyboardType.Number, "Edad")
                        Spacer(Modifier.height(16.dp))
                        CampoGrande(altura, { altura = it.filter(Char::isDigit).take(3) }, "cm", KeyboardType.Number, "Altura")
                        if (edad.isNotEmpty() && !edadOk) Aviso("La edad debe estar entre 12 y 99 años")
                        if (altura.isNotEmpty() && !alturaOk) Aviso("La altura debe estar entre 120 y 230 cm")
                    }
                    3 -> {
                        Titulo("¿Cuánto pesas?")
                        Subtitulo("Los rangos comparan lo que levantas con tu peso corporal.")
                        CampoGrande(peso, { peso = it.filter { c -> c.isDigit() || c == ',' || c == '.' }.take(5) }, "kg", KeyboardType.Decimal, "Peso")
                        val h = altura.toIntOrNull()
                        val kg = peso.replace(',', '.').toDoubleOrNull()
                        if (h != null && alturaOk && kg != null && pesoOk) {
                            Spacer(Modifier.height(12.dp))
                            Text("IMC: ${"%.1f".format(kg / ((h / 100.0) * (h / 100.0))).replace('.', ',')}", color = C.tenue)
                        }
                    }
                    4 -> {
                        Titulo("¿Cuál es tu objetivo principal?")
                        Objetivo.entries.forEach { o ->
                            OpcionDetalle(o.nombre, o.descripcion, iconoObjetivo(o), a.objetivo == o) { a = a.copy(objetivo = o) }
                        }
                    }
                    5 -> {
                        Titulo("¿Cuánta experiencia tienes entrenando?")
                        Experiencia.entries.forEach { x ->
                            OpcionDetalle(x.nombre, x.descripcion, Icons.Rounded.School, a.experiencia == x) { a = a.copy(experiencia = x) }
                        }
                    }
                    6 -> {
                        Titulo("¿Dónde vas a entrenar?")
                        Subtitulo("Elige lo que más se parezca; en el siguiente paso lo ajustas.")
                        TarjetasSitio(sitio) { t -> sitio = t; a = a.copy(herramientas = t.material) }
                    }
                    7 -> {
                        Titulo("¿Es este tu material?")
                        Subtitulo("Marca lo que tienes. Puedes cambiarlo más adelante en Perfil.")
                        ListaMaterial(a.herramientas) { a = a.copy(herramientas = it) }
                    }
                    8 -> {
                        Titulo("¿Tienes alguna molestia o lesión?")
                        Subtitulo("Evitaremos los ejercicios que más cargan esa zona. Puedes marcar varias.")
                        OpcionDetalle("Ninguna", "Puedo hacer todos los ejercicios", Icons.Rounded.CheckCircle, a.lesiones.isEmpty()) { a = a.copy(lesiones = emptySet()) }
                        Lesion.entries.forEach { l ->
                            OpcionDetalle(l.nombre, null, Icons.Rounded.Healing, l in a.lesiones) {
                                a = a.copy(lesiones = if (l in a.lesiones) a.lesiones - l else a.lesiones + l)
                            }
                        }
                    }
                    9 -> {
                        Titulo("¿Cuánto vas a entrenar?")
                        Text("Días a la semana", color = C.tenue); Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (2..6).forEach { n -> Opcion("$n", a.objetivoSemanal == n, Modifier.weight(1f)) { a = a.copy(objetivoSemanal = n) } }
                        }
                        Text("Cada semana que lo cumplas, tu racha sube.", color = C.tenue, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                        Spacer(Modifier.height(24.dp))
                        Text("Tiempo por sesión", color = C.tenue); Spacer(Modifier.height(8.dp))
                        listOf(30, 45, 60, 75, 90).chunked(3).forEach { fila ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                                fila.forEach { m -> Opcion("$m min", a.minutos == m, Modifier.weight(1f)) { a = a.copy(minutos = m) } }
                                repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    else -> PlanPropuesto(Generador.generar(conDatos()))
                }
            }
            if (paso < PASOS - 1) {
                BotonPrincipal(if (paso == 0) "Empezar" else "Continuar", enabled = puedeSeguir) { paso++ }
            } else {
                BotonPrincipal("Usar este plan") { terminar(true) }
                TextButton({ terminar(false) }, Modifier.align(Alignment.CenterHorizontally)) { Text("Prefiero elegirlo yo", color = C.tenue) }
            }
        }
    }
}

@Composable
private fun Intro() {
    Insignia(null, 84.dp, false)
    Spacer(Modifier.height(24.dp))
    Text("Forja", fontSize = 44.sp, fontWeight = FontWeight.Black)
    Text("Registra cada serie, sigue tu plan y sube de rango en cada músculo.", fontSize = 20.sp, color = C.tenue)
    Spacer(Modifier.height(32.dp))
    listOf(
        Icons.Rounded.AutoAwesome to "Un plan hecho a tu medida",
        Icons.Rounded.Timer to "Temporizador de descanso automático",
        Icons.Rounded.EmojiEvents to "Rangos de fuerza por grupo muscular",
        Icons.Rounded.LocalFireDepartment to "Rachas semanales y estadísticas",
    ).forEach { (i, t) ->
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(i, null, tint = C.acento); Spacer(Modifier.width(14.dp)); Text(t, fontSize = 16.sp)
        }
    }
}

@Composable
private fun PlanPropuesto(plan: Plan) {
    Titulo("Tu plan está listo")
    Subtitulo(plan.descripcion)
    plan.dias.forEach { d ->
        Spacer(Modifier.height(10.dp))
        Tarjeta {
            Text(d.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(6.dp))
            d.ejercicios.forEach { x ->
                val ej = Almacen.ejercicio(x.ejercicioId)
                Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconoEjercicio(ej.nombre, ej.musculo, 30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(ej.nombre, Modifier.weight(1f), fontSize = 14.sp)
                    Text(
                        if (ej.tipo == Tipo.TIEMPO) "${x.series} series" else "${x.series} × ${x.repsMin}-${x.repsMax}",
                        color = C.tenue, fontSize = 13.sp,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text("Podrás cambiar ejercicios, series y días cuando quieras en Entrenar.", color = C.tenue, fontSize = 13.sp)
}

private fun iconoObjetivo(o: Objetivo) = when (o) {
    Objetivo.MUSCULO -> Icons.Rounded.FitnessCenter
    Objetivo.FUERZA -> Icons.Rounded.EmojiEvents
    Objetivo.GRASA -> Icons.Rounded.LocalFireDepartment
    Objetivo.MANTENER -> Icons.Rounded.Favorite
}

@Composable
private fun Titulo(t: String) {
    Text(t, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp)
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun Subtitulo(t: String) {
    Text(t, color = C.tenue, fontSize = 15.sp)
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun Aviso(t: String) = Text(t, color = C.rojo, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))

@Composable
private fun CampoGrande(valor: String, onCambio: (String) -> Unit, sufijo: String, teclado: KeyboardType, etiqueta: String) {
    OutlinedTextField(
        valor, onCambio, Modifier.fillMaxWidth(), singleLine = true, label = { Text(etiqueta) },
        suffix = { Text(sufijo) }, keyboardOptions = KeyboardOptions(keyboardType = teclado),
        textStyle = LocalTextStyle.current.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun OpcionDetalle(titulo: String, detalle: String?, icono: androidx.compose.ui.graphics.vector.ImageVector, elegida: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(16.dp))
            .background(if (elegida) C.acento.copy(alpha = 0.18f) else C.superficie)
            .clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(if (elegida) C.acento else C.superficie2),
            contentAlignment = Alignment.Center,
        ) { Icon(icono, null, tint = if (elegida) Color.Black else C.tenue) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = if (elegida) C.acento else C.texto)
            if (detalle != null) Text(detalle, color = C.tenue, fontSize = 13.sp)
        }
    }
}
