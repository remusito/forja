package com.ruben.forja.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.Musculo
import com.ruben.forja.data.NivelRango
import kotlin.math.cos
import kotlin.math.sin

object C {
    val fondo = Color(0xFF0F0F10)
    val superficie = Color(0xFF1A1A1C)
    val superficie2 = Color(0xFF242427)
    val borde = Color(0xFF2E2E32)
    val texto = Color(0xFFF5F5F5)
    val tenue = Color(0xFF9A9AA0)
    val acento = Color(0xFFFF7A1A)
    val verde = Color(0xFF3DDC84)
    val rojo = Color(0xFFFF5A5F)
}

private val esquema = darkColorScheme(
    primary = C.acento, onPrimary = Color.Black,
    secondary = C.acento, onSecondary = Color.Black,
    background = C.fondo, onBackground = C.texto,
    surface = C.superficie, onSurface = C.texto,
    surfaceVariant = C.superficie2, onSurfaceVariant = C.tenue,
    surfaceContainer = C.superficie, surfaceContainerHigh = C.superficie2, surfaceContainerHighest = C.superficie2,
    surfaceContainerLow = C.superficie, surfaceContainerLowest = C.fondo,
    outline = C.borde, outlineVariant = C.borde, error = C.rojo,
)

@Composable
fun TemaForja(contenido: @Composable () -> Unit) = MaterialTheme(colorScheme = esquema, content = contenido)

@Composable
fun Tarjeta(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(C.superficie)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(16.dp),
        content = contenido,
    )
}

@Composable
fun Seccion(texto: String, modifier: Modifier = Modifier, accion: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(texto.uppercase(), color = C.tenue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
        accion?.invoke()
    }
}

@Composable
fun Dato(valor: String, etiqueta: String, modifier: Modifier = Modifier, color: Color = C.texto) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        Text(etiqueta, fontSize = 12.sp, color = C.tenue, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Barra(titulo: String, atras: (() -> Unit)?, acciones: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(titulo, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (atras != null) IconButton(onClick = atras) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Atrás") }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = C.fondo),
    )
}

@Composable
fun BotonPrincipal(texto: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick, modifier.fillMaxWidth().height(54.dp), enabled = enabled, shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = C.acento, contentColor = Color.Black),
    ) { Text(texto.uppercase(), fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 0.5.sp) }
}

@Composable
fun BotonSecundario(texto: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick, modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp)) {
        Text(texto, color = C.texto, fontWeight = FontWeight.SemiBold)
    }
}

/** Color propio de cada grupo muscular para los iconos de la biblioteca. */
fun colorMusculo(m: Musculo): Color = when (m) {
    Musculo.PECHO -> Color(0xFFFF7A59)
    Musculo.DORSALES, Musculo.ESPALDA_ALTA, Musculo.TRAPECIO, Musculo.LUMBAR -> Color(0xFF5B9CFF)
    Musculo.HOMBROS -> Color(0xFFFFC145)
    Musculo.BICEPS, Musculo.TRICEPS, Musculo.ANTEBRAZOS -> Color(0xFFB98BFF)
    Musculo.ABDOMINALES -> Color(0xFF4FD1C5)
    else -> Color(0xFF7BD96B)
}

@Composable
fun IconoEjercicio(nombre: String, m: Musculo, tam: Dp = 44.dp) {
    val c = colorMusculo(m)
    Box(Modifier.size(tam).clip(RoundedCornerShape(12.dp)).background(c.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
        val iniciales = nombre.split(" ").filter { it.length > 2 || it == nombre }.take(2).joinToString("") { it.first().uppercase() }
        Text(iniciales.ifEmpty { nombre.take(1) }, color = c, fontWeight = FontWeight.Bold, fontSize = (tam.value * 0.36f).sp)
    }
}

private fun hexagono(cx: Float, cy: Float, r: Float) = Path().apply {
    for (i in 0..5) {
        val a = Math.toRadians((60.0 * i) - 90.0)
        val x = cx + r * cos(a).toFloat(); val y = cy + r * sin(a).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Insignia hexagonal del rango con un anillo de progreso hacia la siguiente división. */
@Composable
fun Insignia(nivel: NivelRango?, tam: Dp = 64.dp, mostrarProgreso: Boolean = true) {
    val color = nivel?.let { Color(it.rango.color) } ?: C.borde
    Box(Modifier.size(tam), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2
            val c = center
            drawPath(hexagono(c.x, c.y, r * 0.98f), color.copy(alpha = 0.18f))
            drawPath(hexagono(c.x, c.y, r * 0.98f), color, style = Stroke(r * 0.07f))
            drawPath(hexagono(c.x, c.y, r * 0.62f), color.copy(alpha = if (nivel == null) 0.25f else 0.9f))
            if (mostrarProgreso && nivel != null && nivel.rango.ordinal < 7) {
                // Puntos de división debajo
                val n = 4 - nivel.division
                for (i in 0 until 3) {
                    val x = c.x + (i - 1) * r * 0.28f
                    drawCircle(if (i < n) Color.White else Color.White.copy(alpha = 0.25f), r * 0.07f, Offset(x, c.y + r * 0.82f))
                }
            }
        }
        Text(
            nivel?.rango?.nombre?.first()?.toString() ?: "?",
            color = if (nivel == null) C.tenue else Color.Black.copy(alpha = 0.8f),
            fontWeight = FontWeight.Black, fontSize = (tam.value * 0.26f).sp,
        )
    }
}

@Composable
fun Anillo(progreso: Float, tam: Dp, grosor: Dp = 10.dp, color: Color = C.acento, contenido: @Composable BoxScope.() -> Unit) {
    Box(Modifier.size(tam), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(grosor / 2)) {
            drawArc(C.superficie2, 0f, 360f, false, style = Stroke(grosor.toPx()))
            drawArc(color, -90f, 360f * progreso.coerceIn(0f, 1f), false, style = Stroke(grosor.toPx(), cap = StrokeCap.Round))
        }
        contenido()
    }
}

/** Gráfica de barras sencilla con etiquetas debajo. */
@Composable
fun GraficaBarras(valores: List<Float>, etiquetas: List<String>, modifier: Modifier = Modifier, alto: Dp = 140.dp, resaltarUltima: Boolean = true) {
    val maximo = (valores.maxOrNull() ?: 0f).coerceAtLeast(1f)
    Column(modifier) {
        Row(Modifier.fillMaxWidth().height(alto), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            valores.forEachIndexed { i, v ->
                val ultima = resaltarUltima && i == valores.lastIndex
                Box(
                    Modifier.weight(1f).fillMaxHeight((v / maximo).coerceAtLeast(0.02f))
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(if (ultima) C.acento else C.acento.copy(alpha = 0.45f)),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            etiquetas.forEach { Text(it, Modifier.weight(1f), fontSize = 10.sp, color = C.tenue, textAlign = TextAlign.Center, maxLines = 1) }
        }
    }
}

/** Gráfica de línea con puntos (progreso de 1RM, peso corporal...). */
@Composable
fun GraficaLinea(valores: List<Float>, modifier: Modifier = Modifier, alto: Dp = 150.dp, color: Color = C.acento) {
    if (valores.size < 2) {
        Box(modifier.fillMaxWidth().height(alto), contentAlignment = Alignment.Center) {
            Text("Necesitas al menos 2 registros para ver la gráfica", color = C.tenue, fontSize = 13.sp)
        }
        return
    }
    val mn = valores.min(); val mx = valores.max()
    val rango = (mx - mn).takeIf { it > 0f } ?: 1f
    Canvas(modifier.fillMaxWidth().height(alto)) {
        val pad = 8.dp.toPx()
        val w = size.width - pad * 2; val h = size.height - pad * 2
        fun p(i: Int) = Offset(pad + w * i / (valores.size - 1), pad + h * (1 - (valores[i] - mn) / rango))
        for (k in 0..3) {
            val y = pad + h * k / 3
            drawLine(C.borde, Offset(pad, y), Offset(pad + w, y), 1.dp.toPx())
        }
        val area = Path().apply {
            moveTo(p(0).x, pad + h)
            valores.indices.forEach { lineTo(p(it).x, p(it).y) }
            lineTo(p(valores.lastIndex).x, pad + h); close()
        }
        drawPath(area, color.copy(alpha = 0.12f))
        for (i in 1 until valores.size) drawLine(color, p(i - 1), p(i), 3.dp.toPx(), StrokeCap.Round)
        valores.indices.forEach { drawCircle(color, 4.dp.toPx(), p(it)) }
    }
}

@Composable
fun Etiqueta(texto: String, color: Color = C.tenue) {
    Text(
        texto, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(CircleShape).background(color.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun Vacio(texto: String, modifier: Modifier = Modifier) {
    Text(texto, color = C.tenue, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = modifier.fillMaxWidth().padding(24.dp))
}
