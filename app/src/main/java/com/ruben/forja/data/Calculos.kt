package com.ruben.forja.data

import java.util.Calendar
import kotlin.math.max

enum class Rango(val nombre: String, val desde: Double, val color: Long) {
    HIERRO("Hierro", 0.0, 0xFF8A8F98),
    BRONCE("Bronce", 0.30, 0xFFC77B45),
    PLATA("Plata", 0.45, 0xFFC9D1D9),
    ORO("Oro", 0.60, 0xFFF2C14E),
    PLATINO("Platino", 0.75, 0xFF5ED3C4),
    DIAMANTE("Diamante", 0.90, 0xFF6EA8FF),
    CAMPEON("Campeón", 1.05, 0xFFB57CFF),
    LEYENDA("Leyenda", 1.20, 0xFFFF5A5F),
}

/** Rango con su división (III, II, I) y el progreso hasta la siguiente división. */
data class NivelRango(val rango: Rango, val division: Int, val progreso: Float, val puntuacion: Double) {
    val texto: String get() = if (rango == Rango.LEYENDA) rango.nombre else "${rango.nombre} ${romano(division)}"

    companion object {
        private fun romano(d: Int) = when (d) { 1 -> "I"; 2 -> "II"; else -> "III" }

        fun de(p: Double): NivelRango {
            val r = Rango.entries.last { p >= it.desde }
            if (r == Rango.LEYENDA) return NivelRango(r, 1, 1f, p)
            val sig = Rango.entries[r.ordinal + 1].desde
            val tramo = (sig - r.desde) / 3
            val pasos = ((p - r.desde) / tramo).toInt().coerceIn(0, 2)
            val prog = ((p - r.desde - pasos * tramo) / tramo).toFloat().coerceIn(0f, 1f)
            return NivelRango(r, 3 - pasos, prog, p)
        }
    }
}

object Calc {
    fun e1rm(carga: Double, reps: Int): Double = when {
        reps <= 0 || carga <= 0 -> 0.0
        reps == 1 -> carga
        else -> carga * (1 + minOf(reps, 30) / 30.0)
    }

    fun carga(ej: Ejercicio, s: Serie, pesoCorporal: Double): Double =
        if (ej.tipo == Tipo.CORPORAL) s.peso + ej.fraccion * pesoCorporal else s.peso

    fun e1rmSerie(ej: Ejercicio, s: Serie, pc: Double): Double =
        if (ej.tipo == Tipo.TIEMPO) 0.0 else e1rm(carga(ej, s, pc), s.reps)

    fun volumenSerie(ej: Ejercicio, s: Serie, pc: Double): Double =
        if (!s.hecha || ej.tipo == Tipo.TIEMPO) 0.0 else carga(ej, s, pc) * s.reps

    /** Puntuación de fuerza: 1.0 = umbral de "Campeón" para ese ejercicio. */
    fun puntuacion(ej: Ejercicio, s: Serie, a: Ajustes): Double {
        if (!s.hecha || ej.estandar <= 0) return 0.0
        if (ej.tipo == Tipo.TIEMPO) return s.segundos / ej.estandar * 1.05
        val ajusteSexo = if (a.sexo == Sexo.MUJER) (if (ej.musculo.superior) 0.6 else 0.75) else 1.0
        return e1rmSerie(ej, s, a.pesoCorporal) / a.pesoCorporal / (ej.estandar * ajusteSexo) * 1.05
    }

    fun inicioSemana(t: Long): Long = Calendar.getInstance().apply {
        timeInMillis = t
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        if (timeInMillis > t) add(Calendar.WEEK_OF_YEAR, -1)
    }.timeInMillis

    fun inicioDia(t: Long): Long = Calendar.getInstance().apply {
        timeInMillis = t
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private const val SEMANA = 7L * 24 * 3600 * 1000

    fun sesionesEnSemana(h: List<Sesion>, inicio: Long) = h.count { it.inicio >= inicio && it.inicio < inicio + SEMANA }

    /** Semanas seguidas cumpliendo el objetivo. La semana actual cuenta si ya se cumplió; si no, no rompe la racha. */
    fun racha(h: List<Sesion>, objetivo: Int, ahora: Long = System.currentTimeMillis()): Int {
        var semana = inicioSemana(ahora)
        var n = 0
        if (sesionesEnSemana(h, semana) >= objetivo) n++
        semana -= SEMANA
        while (sesionesEnSemana(h, semana) >= objetivo) {
            n++; semana -= SEMANA
        }
        return n
    }

    fun mejorRacha(h: List<Sesion>, objetivo: Int): Int {
        if (h.isEmpty()) return 0
        var semana = inicioSemana(h.minOf { it.inicio })
        val fin = inicioSemana(System.currentTimeMillis())
        var mejor = 0; var actual = 0
        while (semana <= fin) {
            if (sesionesEnSemana(h, semana) >= objetivo) { actual++; mejor = max(mejor, actual) } else if (semana != fin) actual = 0
            semana += SEMANA
        }
        return mejor
    }

    fun duracion(s: Sesion): Long = ((s.fin ?: System.currentTimeMillis()) - s.inicio).coerceAtLeast(0)

    fun formatoDuracion(ms: Long): String {
        val t = ms / 1000
        val h = t / 3600; val m = (t % 3600) / 60; val s = t % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    fun formatoMin(ms: Long): String {
        val m = ms / 60000
        return if (m >= 60) "${m / 60} h ${m % 60} min" else "$m min"
    }

    fun kg(v: Double): String = if (v == Math.floor(v)) v.toLong().toString() else "%.1f".format(v).replace('.', ',')

    fun toneladas(kg: Double): String = if (kg >= 1000) "%.1f t".format(kg / 1000).replace('.', ',') else "${kg.toLong()} kg"
}
