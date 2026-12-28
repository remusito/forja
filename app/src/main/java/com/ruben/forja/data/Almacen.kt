package com.ruben.forja.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

data class Record(val ejercicio: Ejercicio, val antes: Double, val ahora: Double)

data class Resumen(
    val sesion: Sesion,
    val volumen: Double,
    val series: Int,
    val records: List<Record>,
    val subidas: List<Pair<Musculo, NivelRango>>,
)

/** Estado de toda la app; se guarda en un JSON en el almacenamiento interno. */
object Almacen {
    var estado by mutableStateOf(Estado())
        private set

    /** Descanso en curso: instante en que termina y duración total (no se guarda). */
    var descansoFin by mutableStateOf<Long?>(null)
    var descansoTotal by mutableStateOf(0)

    var ultimoResumen by mutableStateOf<Resumen?>(null)

    private lateinit var fichero: File
    private val ambito = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var guardado: Job? = null

    fun iniciar(ctx: Context) {
        if (::fichero.isInitialized) return
        fichero = File(ctx.filesDir, "forja.json")
        estado = runCatching { Json.estado(JSONObject(fichero.readText())) }.getOrDefault(Estado())
    }

    fun actualizar(f: (Estado) -> Estado) {
        estado = f(estado)
        guardado?.cancel()
        guardado = ambito.launch { delay(400); escribir() }
    }

    @Synchronized
    fun escribir() {
        if (!::fichero.isInitialized) return
        val tmp = File(fichero.parentFile, "forja.json.tmp")
        tmp.writeText(Json.estado(estado).toString())
        tmp.renameTo(fichero)
    }

    fun exportar(): String = Json.estado(estado).toString(2)

    fun importar(texto: String) {
        val e = Json.estado(JSONObject(texto))
        actualizar { e }
    }

    // ---------- Ejercicios ----------

    fun ejercicio(id: String): Ejercicio =
        Catalogo.buscar(id) ?: estado.propios.firstOrNull { it.id == id }
        ?: Ejercicio(id, "Ejercicio borrado", Musculo.PECHO, equipo = Equipo.OTRO)

    fun todos(): List<Ejercicio> = Catalogo.ejercicios + estado.propios

    fun crearEjercicio(nombre: String, musculo: Musculo, equipo: Equipo, tipo: Tipo): Ejercicio {
        val ej = Ejercicio("propio_${System.currentTimeMillis()}", nombre.trim(), musculo, emptyList(), equipo, tipo, propio = true)
        actualizar { it.copy(propios = it.propios + ej) }
        return ej
    }

    // ---------- Sesión activa ----------

    private fun nuevoId() = System.currentTimeMillis()

    /** Series de la última vez que se hizo el ejercicio (para la columna "Anterior"). */
    fun anterior(ejId: String): List<Serie> =
        estado.historial.asSequence().sortedByDescending { it.inicio }
            .mapNotNull { s -> s.ejercicios.firstOrNull { it.ejercicioId == ejId } }
            .firstOrNull()?.series?.filter { it.hecha } ?: emptyList()

    private fun seriesIniciales(ejId: String, n: Int): List<Serie> {
        val prev = anterior(ejId).filter { !it.calentamiento }
        return List(n) { i -> prev.getOrNull(i)?.copy(hecha = false) ?: prev.lastOrNull()?.copy(hecha = false) ?: Serie() }
    }

    fun empezarVacia() {
        if (estado.activa != null) return
        actualizar { it.copy(activa = Sesion(nuevoId(), "Entrenamiento libre", System.currentTimeMillis())) }
    }

    fun empezarDia(plan: Plan, dia: Int) {
        if (estado.activa != null) return
        val d = plan.dias.getOrNull(dia) ?: return
        val ejercicios = d.ejercicios.map { EjercicioSesion(it.ejercicioId, seriesIniciales(it.ejercicioId, it.series), it.descanso) }
        actualizar { it.copy(activa = Sesion(nuevoId(), d.nombre, System.currentTimeMillis(), null, ejercicios, plan.id, dia)) }
    }

    /** Repite una sesión pasada con los mismos ejercicios y pesos. */
    fun repetir(s: Sesion) {
        if (estado.activa != null) return
        val ejs = s.ejercicios.map { e -> e.copy(series = e.series.map { it.copy(hecha = false) }) }
        actualizar { it.copy(activa = Sesion(nuevoId(), s.nombre, System.currentTimeMillis(), null, ejs)) }
    }

    private fun cambiarActiva(f: (Sesion) -> Sesion) = actualizar { e -> e.activa?.let { e.copy(activa = f(it)) } ?: e }

    private fun cambiarEjercicio(i: Int, f: (EjercicioSesion) -> EjercicioSesion) = cambiarActiva { s ->
        s.copy(ejercicios = s.ejercicios.mapIndexed { j, e -> if (j == i) f(e) else e })
    }

    fun renombrarActiva(nombre: String) = cambiarActiva { it.copy(nombre = nombre) }

    fun anadirEjercicios(ids: List<String>) = cambiarActiva { s ->
        s.copy(ejercicios = s.ejercicios + ids.map { EjercicioSesion(it, seriesIniciales(it, 3), estado.ajustes.descanso) })
    }

    fun reemplazarEjercicio(i: Int, id: String) = cambiarEjercicio(i) { EjercicioSesion(id, seriesIniciales(id, it.series.size.coerceAtLeast(1)), it.descanso) }

    fun quitarEjercicio(i: Int) = cambiarActiva { s -> s.copy(ejercicios = s.ejercicios.filterIndexed { j, _ -> j != i }) }

    fun moverEjercicio(i: Int, d: Int) = cambiarActiva { s ->
        val j = i + d
        if (j !in s.ejercicios.indices) s else s.copy(ejercicios = s.ejercicios.toMutableList().apply { add(j, removeAt(i)) })
    }

    fun notas(i: Int, t: String) = cambiarEjercicio(i) { it.copy(notas = t) }
    fun descansoEjercicio(i: Int, seg: Int) = cambiarEjercicio(i) { it.copy(descanso = seg) }

    fun anadirSerie(i: Int) = cambiarEjercicio(i) { e ->
        e.copy(series = e.series + (e.series.lastOrNull()?.copy(hecha = false, calentamiento = false) ?: Serie()))
    }

    fun quitarSerie(i: Int, k: Int) = cambiarEjercicio(i) { e -> e.copy(series = e.series.filterIndexed { j, _ -> j != k }) }

    fun cambiarSerie(i: Int, k: Int, f: (Serie) -> Serie) = cambiarEjercicio(i) { e ->
        e.copy(series = e.series.mapIndexed { j, s -> if (j == k) f(s) else s })
    }

    /** Marca/desmarca una serie; al marcarla empieza el descanso. */
    fun alternarHecha(i: Int, k: Int) {
        val e = estado.activa?.ejercicios?.getOrNull(i) ?: return
        val s = e.series.getOrNull(k) ?: return
        cambiarSerie(i, k) { it.copy(hecha = !it.hecha) }
        if (!s.hecha && e.descanso > 0) empezarDescanso(e.descanso)
    }

    fun empezarDescanso(seg: Int) {
        descansoTotal = seg
        descansoFin = System.currentTimeMillis() + seg * 1000L
    }

    fun ajustarDescanso(delta: Int) {
        val fin = descansoFin ?: return
        val nuevo = fin + delta * 1000L
        if (nuevo <= System.currentTimeMillis()) descansoFin = null
        else { descansoFin = nuevo; descansoTotal = (descansoTotal + delta).coerceAtLeast(1) }
    }

    fun saltarDescanso() { descansoFin = null }

    fun descartarActiva() {
        descansoFin = null
        actualizar { it.copy(activa = null) }
    }

    /** Termina la sesión: guarda solo las series hechas, avanza el plan y calcula récords y subidas de rango. */
    fun terminar(): Resumen? {
        val activa = estado.activa ?: return null
        descansoFin = null
        val limpia = activa.copy(
            fin = System.currentTimeMillis(),
            ejercicios = activa.ejercicios.map { e -> e.copy(series = e.series.filter { it.hecha }) }.filter { it.series.isNotEmpty() },
        )
        val antes = estado
        val pc = antes.ajustes.pesoCorporal
        val records = limpia.ejercicios.mapNotNull { e ->
            val ej = ejercicio(e.ejercicioId)
            if (ej.tipo == Tipo.TIEMPO) return@mapNotNull null
            val ahora = e.series.filter { !it.calentamiento }.maxOfOrNull { Calc.e1rmSerie(ej, it, pc) } ?: 0.0
            val previo = mejorE1rm(antes.historial, ej, pc)
            if (ahora > 0 && ahora > previo + 0.01 && previo > 0) Record(ej, previo, ahora) else null
        }
        val rangosAntes = Musculo.entries.associateWith { nivelMusculo(antes, it) }
        actualizar { e ->
            e.copy(
                activa = null,
                historial = if (limpia.ejercicios.isEmpty()) e.historial else e.historial + limpia,
                planes = e.planes.map { p ->
                    if (p.id == limpia.planId && limpia.dia != null && p.dias.isNotEmpty())
                        p.copy(siguienteDia = (limpia.dia + 1) % p.dias.size) else p
                },
            )
        }
        val subidas = Musculo.entries.mapNotNull { m ->
            val a = rangosAntes[m]; val d = nivelMusculo(estado, m)
            if (d != null && (a == null || d.rango > a.rango)) m to d else null
        }
        val res = Resumen(
            limpia,
            limpia.ejercicios.sumOf { e -> val ej = ejercicio(e.ejercicioId); e.series.sumOf { Calc.volumenSerie(ej, it, pc) } },
            limpia.ejercicios.sumOf { it.series.size },
            records, subidas,
        )
        ultimoResumen = res
        return res
    }

    // ---------- Historial y estadísticas ----------

    fun borrarSesion(id: Long) = actualizar { e -> e.copy(historial = e.historial.filter { it.id != id }) }

    fun mejorE1rm(h: List<Sesion>, ej: Ejercicio, pc: Double): Double =
        h.flatMap { s -> s.ejercicios.filter { it.ejercicioId == ej.id }.flatMap { it.series } }
            .filter { it.hecha && !it.calentamiento }.maxOfOrNull { Calc.e1rmSerie(ej, it, pc) } ?: 0.0

    /** Mejor puntuación de rango del ejercicio en todo el historial (null si nunca se ha hecho). */
    fun puntuacionEjercicio(e: Estado, ej: Ejercicio): Double? {
        val series = e.historial.flatMap { s -> s.ejercicios.filter { it.ejercicioId == ej.id }.flatMap { it.series } }
            .filter { it.hecha && !it.calentamiento }
        if (series.isEmpty() || ej.estandar <= 0) return null
        return series.maxOf { Calc.puntuacion(ej, it, e.ajustes) }
    }

    fun nivelEjercicio(e: Estado, ej: Ejercicio): NivelRango? = puntuacionEjercicio(e, ej)?.let { NivelRango.de(it) }

    /** El rango de un músculo es el del mejor ejercicio que lo trabaja como músculo principal. */
    fun nivelMusculo(e: Estado, m: Musculo): NivelRango? {
        val ejs = (Catalogo.ejercicios + e.propios).filter { it.musculo == m }
        return ejs.mapNotNull { puntuacionEjercicio(e, it) }.maxOrNull()?.let { NivelRango.de(it) }
    }

    fun nivelGlobal(e: Estado): NivelRango? {
        val niveles = Musculo.entries.mapNotNull { nivelMusculo(e, it) }
        if (niveles.isEmpty()) return null
        // Músculos sin entrenar cuentan como 0 para premiar el equilibrio
        return NivelRango.de(niveles.sumOf { it.puntuacion.coerceAtMost(1.3) } / Musculo.entries.size)
    }

    // ---------- Planes ----------

    fun crearPlanDesde(p: Catalogo.Plantilla): Plan {
        val plan = Plan(nuevoId(), p.nombre, p.descripcion, p.dias)
        actualizar { it.copy(planes = it.planes + plan, planActivo = it.planActivo ?: plan.id) }
        return plan
    }

    fun usarPlan(plan: Plan) = actualizar { it.copy(planes = it.planes + plan, planActivo = plan.id) }

    fun crearPlanVacio(): Plan {
        val plan = Plan(nuevoId(), "Mi plan", "", listOf(DiaPlan("Día 1")))
        actualizar { it.copy(planes = it.planes + plan, planActivo = it.planActivo ?: plan.id) }
        return plan
    }

    fun cambiarPlan(id: Long, f: (Plan) -> Plan) = actualizar { e -> e.copy(planes = e.planes.map { if (it.id == id) f(it) else it }) }

    fun cambiarDia(id: Long, dia: Int, f: (DiaPlan) -> DiaPlan) = cambiarPlan(id) { p ->
        p.copy(dias = p.dias.mapIndexed { i, d -> if (i == dia) f(d) else d })
    }

    fun borrarPlan(id: Long) = actualizar { e ->
        val resto = e.planes.filter { it.id != id }
        e.copy(planes = resto, planActivo = if (e.planActivo == id) resto.firstOrNull()?.id else e.planActivo)
    }

    fun activarPlan(id: Long) = actualizar { it.copy(planActivo = id) }

    fun anadirAlDia(planId: Long, dia: Int, ids: List<String>) = cambiarDia(planId, dia) { d ->
        d.copy(ejercicios = d.ejercicios + ids.map { EjercicioPlan(it, 3, 8, 12, estado.ajustes.descanso) })
    }

    // ---------- Ajustes y peso ----------

    fun ajustes(f: (Ajustes) -> Ajustes) = actualizar { it.copy(ajustes = f(it.ajustes)) }

    fun registrarPeso(kg: Double) = actualizar { e ->
        val hoy = Calc.inicioDia(System.currentTimeMillis())
        e.copy(
            pesos = (e.pesos.filter { Calc.inicioDia(it.fecha) != hoy } + RegistroPeso(System.currentTimeMillis(), kg)).sortedBy { it.fecha },
            ajustes = e.ajustes.copy(pesoCorporal = kg),
        )
    }

    fun borrarPeso(r: RegistroPeso) = actualizar { e -> e.copy(pesos = e.pesos - r) }
}
