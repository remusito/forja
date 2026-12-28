package com.ruben.forja.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.*

/**
 * Animaciones de los ejercicios: un muñeco de palos que la app dibuja ella misma.
 * Los datos salen de assets/animaciones.json, que genera herramientas/animaciones.py;
 * los cálculos de aquí son los mismos que los de ese script (allí está explicado el sistema de coordenadas).
 */
data class V(val x: Float, val y: Float) {
    operator fun plus(o: V) = V(x + o.x, y + o.y)
    operator fun minus(o: V) = V(x - o.x, y - o.y)
    operator fun times(k: Float) = V(x * k, y * k)
    fun largo() = hypot(x, y)
}

fun mezclar(a: V, b: V, f: Float) = V(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f)
fun dir(grados: Float): V { val r = Math.toRadians(grados.toDouble()); return V(sin(r).toFloat(), cos(r).toFloat()) }

/** DestinoPose de una mano o un pie: un punto fijo o un punto del cuerpo más un desplazamiento. */
sealed interface DestinoPose {
    data class Fijo(val p: V) : DestinoPose
    data class Relativo(val ref: String, val d: V) : DestinoPose
}

class Pose(val o: JSONObject) {
    val c = v(o.getJSONArray("c"))
    val t = o.getDouble("t").toFloat()
    fun destino(clave: String, base: String): DestinoPose = destinoDe(if (o.has(clave)) o.get(clave) else o.get(base))
    fun texto(clave: String): String? = if (o.has(clave)) o.getString(clave) else null
    fun num(clave: String, base: String, def: Float): Float =
        if (o.has(clave)) o.getDouble(clave).toFloat() else if (o.has(base)) o.getDouble(base).toFloat() else def
}

class Animacion(val o: JSONObject) {
    val poses: List<Pose> = o.getJSONArray("poses").let { a -> (0 until a.length()).map { Pose(a.getJSONObject(it)) } }
    val objetos: List<JSONObject> = o.optJSONArray("objetos").objetos()
    val carga: List<JSONObject> = o.optJSONArray("carga").objetos()
    val suelo = o.optBoolean("suelo", true)
    val duracion = o.optDouble("dur", 0.9).toFloat()
    val vuelta = o.optBoolean("vuelta", false)

    /** Orden de las posturas en un ciclo; con "vuelta" va y vuelve (0,1,2,1). */
    val secuencia: List<Int> = if (vuelta && poses.size > 2) poses.indices.toList() + (poses.size - 2 downTo 1) else poses.indices.toList()

    fun texto(clave: String): String? = if (o.has(clave)) o.getString(clave) else null
}

class Esqueleto(
    val cadera: V, val hombro: V, val cabeza: V, val refs: Map<String, V>,
    val rodilla: V, val tobillo: V, val punta: V, val rodilla2: V, val tobillo2: V, val punta2: V,
    val codo: V, val mano: V, val codo2: V, val mano2: V,
) {
    fun puntos() = listOf(cadera, hombro, cabeza, rodilla, tobillo, punta, rodilla2, tobillo2, punta2, codo, mano, codo2, mano2)
}

object Animaciones {
    const val TRONCO = 30f; const val CUELLO = 4f; const val CABEZA = 6f
    const val BRAZO = 16f; const val ANTEBRAZO = 15f; const val MUSLO = 23f; const val PIERNA = 22f; const val PIE = 8f
    const val SUELO = 98f
    const val PAUSA = 0.25f

    private var anims: Map<String, Animacion> = emptyMap()
    private var porEjercicio: Map<String, String> = emptyMap()

    fun cargar(ctx: Context) {
        if (anims.isNotEmpty()) return
        runCatching {
            val raiz = JSONObject(ctx.assets.open("animaciones.json").bufferedReader().use { it.readText() })
            val a = raiz.getJSONObject("animaciones")
            anims = a.keys().asSequence().associateWith { Animacion(a.getJSONObject(it)) }
            val e = raiz.getJSONObject("ejercicios")
            porEjercicio = e.keys().asSequence().associateWith { e.getString(it) }
        }
    }

    fun de(ejercicioId: String): Animacion? = porEjercicio[ejercicioId]?.let { anims[it] }

    private val prefs = mapOf("adelante" to V(1f, 0f), "atras" to V(-1f, 0f), "arriba" to V(0f, -1f), "abajo" to V(0f, 1f))

    /** Dos huesos de largo l1 y l2 desde [raiz] hacia [obj]; el codo/rodilla va hacia el lado de [pref]. */
    private fun ik(raiz: V, obj: V, l1: Float, l2: Float, pref: V): Pair<V, V> {
        var dif = obj - raiz
        var d = dif.largo()
        if (d < 1e-6f) { d = 1e-6f; dif = V(0f, 1e-6f) }
        val u = dif * (1f / d)
        if (d >= l1 + l2) return Pair(raiz + u * l1, raiz + u * (l1 + l2))
        d = max(d, abs(l1 - l2) + 1e-3f)
        val a = (l1 * l1 - l2 * l2 + d * d) / (2 * d)
        val h = sqrt(max(0f, l1 * l1 - a * a))
        val base = raiz + u * a
        val n = V(-u.y, u.x)
        val medio = if (n.x * pref.x + n.y * pref.y >= 0) base + n * h else base - n * h
        return Pair(medio, obj)
    }

    fun refs(c: V, t: Float): Map<String, V> {
        val hombro = c + dir(t) * TRONCO
        return mapOf(
            "hombro" to hombro,
            "cadera" to c,
            "espalda" to hombro + dir(t + 180) * 2f + dir(t + 90) * 3f,
            "pecho" to hombro + dir(t + 180) * 3f + dir(t - 90) * 4f,
            "cabeza" to hombro + dir(t) * (CUELLO + CABEZA),
            "sobrecadera" to c + dir(t - 90) * 4f,
        )
    }

    private fun resolver(d: DestinoPose, refs: Map<String, V>): V = when (d) {
        is DestinoPose.Fijo -> d.p
        is DestinoPose.Relativo -> (refs[d.ref] ?: refs.getValue("hombro")) + d.d
    }

    private fun nombrePref(pose: Pose, anim: Animacion, clave: String, def: String): String {
        val claves = if (clave.endsWith("2")) listOf(clave, clave.dropLast(1)) else listOf(clave)
        for (k in claves) {
            pose.texto(k)?.let { return it }
            anim.texto(k)?.let { return it }
        }
        return def
    }

    fun esqueleto(anim: Animacion, pa: Pose, pb: Pose, f: Float): Esqueleto {
        val c = mezclar(pa.c, pb.c, f)
        val t = pa.t + (pb.t - pa.t) * f
        val refs = refs(c, t)
        val hombro = refs.getValue("hombro")
        fun pref(clave: String, def: String) = mezclar(
            prefs[nombrePref(pa, anim, clave, def)] ?: V(0f, 1f), prefs[nombrePref(pb, anim, clave, def)] ?: V(0f, 1f), f,
        )
        fun obj(clave: String, base: String) = mezclar(resolver(pa.destino(clave, base), refs), resolver(pb.destino(clave, base), refs), f)

        val (rodilla, tobillo) = ik(c, obj("p", "p"), MUSLO, PIERNA, pref("rod", "adelante"))
        val (rodilla2, tobillo2) = ik(c, obj("p2", "p"), MUSLO, PIERNA, pref("rod2", "adelante"))
        val (codo, mano) = ik(hombro, obj("m", "m"), BRAZO, ANTEBRAZO, pref("codo", "abajo"))
        val (codo2, mano2) = ik(hombro, obj("m2", "m"), BRAZO, ANTEBRAZO, pref("codo2", "abajo"))
        val pt = pa.num("pt", "pt", 90f) + (pb.num("pt", "pt", 90f) - pa.num("pt", "pt", 90f)) * f
        val pt2 = pa.num("pt2", "pt", 90f) + (pb.num("pt2", "pt", 90f) - pa.num("pt2", "pt", 90f)) * f
        return Esqueleto(
            c, hombro, refs.getValue("cabeza"), refs,
            rodilla, tobillo, tobillo + dir(pt) * PIE, rodilla2, tobillo2, tobillo2 + dir(pt2) * PIE,
            codo, mano, codo2, mano2,
        )
    }

    /** Duración de un ciclo completo en segundos. */
    fun ciclo(a: Animacion) = a.secuencia.size * (a.duracion + PAUSA)

    /** Postura en el instante [s] (segundos) del ciclo, con pausa en cada postura y movimiento suave. */
    fun enInstante(a: Animacion, s: Float): Esqueleto {
        val tramo = a.duracion + PAUSA
        val n = a.secuencia.size
        val pos = ((s % ciclo(a)) + ciclo(a)) % ciclo(a)
        val i = min((pos / tramo).toInt(), n - 1)
        val dentro = pos - i * tramo
        val f = if (dentro < PAUSA) 0f else ((dentro - PAUSA) / a.duracion).coerceIn(0f, 1f)
        val suave = f * f * (3 - 2 * f)
        return esqueleto(a, a.poses[a.secuencia[i]], a.poses[a.secuencia[(i + 1) % n]], suave)
    }
}

private fun v(a: JSONArray) = V(a.getDouble(0).toFloat(), a.getDouble(1).toFloat())

private fun JSONArray?.objetos(): List<JSONObject> = if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }

private fun destinoDe(x: Any): DestinoPose = when (x) {
    is JSONArray -> DestinoPose.Fijo(v(x))
    is JSONObject -> DestinoPose.Relativo(x.getString("a"), x.optJSONArray("d")?.let(::v) ?: V(0f, 0f))
    else -> DestinoPose.Fijo(V(0f, 0f))
}
