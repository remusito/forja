package com.ruben.forja.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ruben.forja.data.*
import com.ruben.forja.data.Animaciones.CABEZA
import com.ruben.forja.data.Animaciones.SUELO
import kotlinx.coroutines.isActive

/** Encuadre común a todo el ciclo para que el muñeco no cambie de tamaño al moverse. */
private data class Encuadre(val minX: Float, val minY: Float, val ancho: Float, val alto: Float)

private fun encuadre(a: Animacion): Encuadre {
    val pts = mutableListOf<V>()
    val ciclo = Animaciones.ciclo(a)
    for (i in 0 until 48) pts += Animaciones.enInstante(a, ciclo * i / 48f).puntos()
    a.objetos.forEach { o ->
        when (o.getString("t")) {
            "rack" -> { pts += V(o.f("x"), o.f("arriba")); pts += V(o.f("x2"), SUELO) }
            "banco" -> { pts += V(o.f("x"), o.f("y")); pts += V(o.f("x2"), SUELO) }
            "linea" -> { pts += o.v("a"); pts += o.v("b") }
            "rect" -> { pts += V(o.f("x"), o.f("y")); pts += V(o.f("x") + o.f("w"), o.f("y") + o.f("h")) }
        }
    }
    if (a.suelo) pts += V(pts.first().x, SUELO)
    val minX = pts.minOf { it.x } - 12; val maxX = pts.maxOf { it.x } + 12
    val minY = pts.minOf { it.y } - 12; val maxY = pts.maxOf { it.y } + 6
    return Encuadre(minX, minY, maxX - minX, maxY - minY)
}

private fun org.json.JSONObject.f(k: String) = getDouble(k).toFloat()
private fun org.json.JSONObject.v(k: String) = getJSONArray(k).let { V(it.getDouble(0).toFloat(), it.getDouble(1).toFloat()) }

/** Animación del ejercicio en bucle. No dibuja nada si el ejercicio no tiene animación. */
@Composable
fun MunecoEjercicio(ejercicioId: String, modifier: Modifier = Modifier) {
    val anim = remember(ejercicioId) { Animaciones.de(ejercicioId) } ?: return
    val enc = remember(anim) { encuadre(anim) }
    var segundos by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(anim) {
        val inicio = withFrameNanos { it }
        while (isActive) withFrameNanos { segundos = (it - inicio) / 1e9f }
    }
    val e = Animaciones.enInstante(anim, segundos)
    Canvas(modifier.fillMaxWidth().aspectRatio(1.25f)) { dibujar(anim, e, enc) }
}

private fun DrawScope.dibujar(a: Animacion, e: Esqueleto, enc: Encuadre) {
    val esc = minOf(size.width / enc.ancho, size.height / enc.alto)
    val ox = (size.width - enc.ancho * esc) / 2
    val oy = (size.height - enc.alto * esc) / 2
    fun T(p: V) = Offset(ox + (p.x - enc.minX) * esc, oy + (p.y - enc.minY) * esc)
    fun L(p: V, q: V, col: Color, g: Float) = drawLine(col, T(p), T(q), g * esc, StrokeCap.Round)
    fun disco(p: V, r: Float, col: Color) = drawCircle(col, r * esc, T(p))
    fun aro(p: V, r: Float, col: Color, g: Float) = drawCircle(col, r * esc, T(p), style = Stroke(g * esc))

    val gris = Color(0xFF55555E); val claro = Color(0xFF8E8E98)
    val fondo = Color(0xFF7A7A84); val cuerpo = C.texto; val naranja = C.acento

    if (a.suelo) L(V(enc.minX, SUELO), V(enc.minX + enc.ancho, SUELO), gris, 1f)
    a.objetos.forEach { o ->
        when (o.getString("t")) {
            "rack" -> {
                val x = o.f("x"); val x2 = o.f("x2"); val arriba = o.f("arriba")
                L(V(x, arriba), V(x, SUELO), gris, 2.2f); L(V(x2, arriba), V(x2, SUELO), gris, 2.2f)
                L(V(x, arriba), V(x2, arriba), gris, 2.2f)
                if (o.has("gancho")) { val g = o.f("gancho"); L(V(x2 - 4, g), V(x2, g), claro, 2f); L(V(x, g), V(x + 4, g), claro, 2f) }
                if (o.has("seguro")) { val s = o.f("seguro"); L(V(x, s), V(x2, s), claro, 1.6f) }
            }
            "banco" -> {
                val x = o.f("x"); val x2 = o.f("x2"); val y = o.f("y")
                L(V(x, y), V(x2, y), gris, 4f); L(V(x + 4, y), V(x + 4, SUELO), gris, 2.5f); L(V(x2 - 4, y), V(x2 - 4, SUELO), gris, 2.5f)
            }
            "linea" -> L(o.v("a"), o.v("b"), gris, o.optDouble("g", 3.0).toFloat())
            "rect" -> drawRect(gris, T(V(o.f("x"), o.f("y"))), Size(o.f("w") * esc, o.f("h") * esc))
            "barrafija" -> disco(V(o.f("x"), o.f("y")), 1.6f, claro)
        }
    }
    // Extremidades del lado de atrás, más tenues
    L(e.cadera, e.rodilla2, fondo, 3.2f); L(e.rodilla2, e.tobillo2, fondo, 3.2f); L(e.tobillo2, e.punta2, fondo, 2.6f)
    L(e.hombro, e.codo2, fondo, 3f); L(e.codo2, e.mano2, fondo, 3f)
    a.carga.forEach { c -> if (c.getString("t") == "mancuerna" && !c.has("solo")) disco(e.mano2, 3.2f, naranja.copy(alpha = 0.55f)) }
    // Tronco, cabeza y pierna de delante
    L(e.cadera, e.hombro, cuerpo, 3.6f); L(e.hombro, e.cabeza, cuerpo, 2.6f); disco(e.cabeza, CABEZA, cuerpo)
    L(e.cadera, e.rodilla, cuerpo, 3.4f); L(e.rodilla, e.tobillo, cuerpo, 3.4f); L(e.tobillo, e.punta, cuerpo, 2.8f)
    // Material que se mueve con el cuerpo
    a.carga.forEach { c ->
        when (c.getString("t")) {
            "barra" -> {
                val p = if (c.getString("en") == "mano") e.mano else e.refs[c.getString("en")] ?: e.mano
                aro(p, 8f, naranja, 2.2f); disco(p, 1.6f, naranja)
            }
            "mancuerna" -> disco(e.mano, 3.2f, naranja)
            "kettlebell" -> disco(e.mano + V(0f, 4f), 4f, naranja)
            "cable" -> { val de = c.v("de"); L(de, e.mano, naranja, 0.9f); disco(de, 2.4f, gris) }
            "palanca" -> { val de = c.v("de"); L(de, e.mano, naranja, 2.2f); aro(mezclar(de, e.mano, 0.85f), 7f, naranja, 2f) }
            "rueda" -> aro(e.mano + V(0f, 3f), 4f, naranja, 2f)
            "rodillo" -> disco(e.tobillo, 3.4f, claro)
            "plataforma" -> { val u = dir(c.f("ang")); L(e.punta - u * 9f, e.punta + u * 9f, naranja, 3f) }
        }
    }
    // Brazo de delante, por encima de todo
    L(e.hombro, e.codo, cuerpo, 3.2f); L(e.codo, e.mano, cuerpo, 3.2f)
}
