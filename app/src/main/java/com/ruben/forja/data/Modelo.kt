package com.ruben.forja.data

import org.json.JSONArray
import org.json.JSONObject

enum class Musculo(val nombre: String, val superior: Boolean) {
    PECHO("Pecho", true),
    DORSALES("Dorsales", true),
    ESPALDA_ALTA("Espalda alta", true),
    TRAPECIO("Trapecio", true),
    HOMBROS("Hombros", true),
    BICEPS("Bíceps", true),
    TRICEPS("Tríceps", true),
    ANTEBRAZOS("Antebrazos", true),
    ABDOMINALES("Abdominales", false),
    LUMBAR("Lumbar", false),
    GLUTEOS("Glúteos", false),
    CUADRICEPS("Cuádriceps", false),
    FEMORALES("Femorales", false),
    ADUCTORES("Aductores", false),
    GEMELOS("Gemelos", false),
}

enum class Equipo(val nombre: String) {
    BARRA("Barra"), MANCUERNAS("Mancuernas"), MAQUINA("Máquina"), POLEA("Polea"),
    PESO_CORPORAL("Peso corporal"), KETTLEBELL("Kettlebell"), BANDA("Banda elástica"), OTRO("Otro"),
}

/** PESO_REPS: kg × reps. CORPORAL: lastre opcional × reps. TIEMPO: segundos. */
enum class Tipo { PESO_REPS, CORPORAL, TIEMPO }

enum class Sexo(val nombre: String) { HOMBRE("Hombre"), MUJER("Mujer") }

enum class Objetivo(val nombre: String, val descripcion: String) {
    MUSCULO("Ganar músculo", "Más volumen para crecer"),
    FUERZA("Ganar fuerza", "Levantar más peso en los básicos"),
    GRASA("Perder grasa", "Ritmo alto y descansos cortos"),
    MANTENER("Mantenerme en forma", "Equilibrio y constancia"),
}

enum class Experiencia(val nombre: String, val descripcion: String) {
    NUNCA("Nunca he entrenado", "Empiezo de cero"),
    PRINCIPIANTE("Menos de 1 año", "Conozco lo básico"),
    INTERMEDIO("De 1 a 3 años", "Entreno con regularidad"),
    AVANZADO("Más de 3 años", "Tengo mucha experiencia"),
}

enum class Material(val nombre: String, val descripcion: String) {
    GIMNASIO("Gimnasio", "Barras, máquinas y poleas"),
    MANCUERNAS("En casa con mancuernas", "Mancuernas, kettlebell o bandas"),
    SIN_MATERIAL("Sin material", "Solo mi peso corporal"),
}

enum class Lesion(val nombre: String) {
    HOMBRO("Hombros"), CODO_MUNECA("Codos o muñecas"), ESPALDA_BAJA("Zona lumbar"), RODILLA("Rodillas"),
}

/**
 * [estandar]: para PESO_REPS/CORPORAL, 1RM estimado ÷ peso corporal que corresponde al rango "Campeón" en un hombre.
 * Para TIEMPO, segundos. [fraccion]: parte del peso corporal que se mueve (dominadas 1.0, flexiones 0.65).
 */
data class Ejercicio(
    val id: String,
    val nombre: String,
    val musculo: Musculo,
    val secundarios: List<Musculo> = emptyList(),
    val equipo: Equipo,
    val tipo: Tipo = Tipo.PESO_REPS,
    val estandar: Double = 0.0,
    val fraccion: Double = 0.0,
    val consejos: String = "",
    val propio: Boolean = false,
)

data class Serie(
    val peso: Double = 0.0,
    val reps: Int = 0,
    val segundos: Int = 0,
    val hecha: Boolean = false,
    val calentamiento: Boolean = false,
)

data class EjercicioSesion(
    val ejercicioId: String,
    val series: List<Serie>,
    val descanso: Int = 90,
    val notas: String = "",
)

data class Sesion(
    val id: Long,
    val nombre: String,
    val inicio: Long,
    val fin: Long? = null,
    val ejercicios: List<EjercicioSesion> = emptyList(),
    val planId: Long? = null,
    val dia: Int? = null,
)

data class EjercicioPlan(
    val ejercicioId: String,
    val series: Int = 3,
    val repsMin: Int = 8,
    val repsMax: Int = 12,
    val descanso: Int = 90,
)

data class DiaPlan(val nombre: String, val ejercicios: List<EjercicioPlan> = emptyList())

data class Plan(
    val id: Long,
    val nombre: String,
    val descripcion: String = "",
    val dias: List<DiaPlan> = emptyList(),
    val siguienteDia: Int = 0,
)

data class RegistroPeso(val fecha: Long, val kg: Double)

data class Ajustes(
    val nombre: String = "",
    val pesoCorporal: Double = 75.0,
    val sexo: Sexo = Sexo.HOMBRE,
    val objetivoSemanal: Int = 3,
    val descanso: Int = 90,
    val vibrar: Boolean = true,
    val sonido: Boolean = true,
    val bienvenidaVista: Boolean = false,
    val edad: Int = 0,
    val altura: Int = 0,
    val objetivo: Objetivo = Objetivo.MUSCULO,
    val experiencia: Experiencia = Experiencia.PRINCIPIANTE,
    val material: Material = Material.GIMNASIO,
    val lesiones: Set<Lesion> = emptySet(),
    val minutos: Int = 60,
    /** Material concreto que tiene el usuario (desde la 1.3). */
    val herramientas: Set<Herramienta> = Herramienta.entries.toSet(),
    /** false si falta el cuestionario completo (usuarios de la 1.0). */
    val datosCompletos: Boolean = false,
)

data class Estado(
    val ajustes: Ajustes = Ajustes(),
    val planes: List<Plan> = emptyList(),
    val planActivo: Long? = null,
    val historial: List<Sesion> = emptyList(),
    val activa: Sesion? = null,
    val pesos: List<RegistroPeso> = emptyList(),
    val propios: List<Ejercicio> = emptyList(),
)

// ---------- JSON ----------

private fun <T> JSONArray?.lista(f: (JSONObject) -> T): List<T> {
    if (this == null) return emptyList()
    return (0 until length()).map { f(getJSONObject(it)) }
}

private fun <T> List<T>.json(f: (T) -> JSONObject) = JSONArray().also { a -> forEach { a.put(f(it)) } }

private fun JSONObject.longONulo(k: String): Long? = if (has(k) && !isNull(k)) getLong(k) else null
private fun JSONObject.intONulo(k: String): Int? = if (has(k) && !isNull(k)) getInt(k) else null

private inline fun <reified E : Enum<E>> enumDe(s: String?, def: E): E =
    enumValues<E>().firstOrNull { it.name == s } ?: def

object Json {
    fun estado(e: Estado): JSONObject = JSONObject().apply {
        put("version", 1)
        put("ajustes", ajustes(e.ajustes))
        put("planes", e.planes.json(::plan))
        put("planActivo", e.planActivo ?: JSONObject.NULL)
        put("historial", e.historial.json(::sesion))
        put("activa", e.activa?.let(::sesion) ?: JSONObject.NULL)
        put("pesos", e.pesos.json { JSONObject().put("fecha", it.fecha).put("kg", it.kg) })
        put("propios", e.propios.json(::ejercicio))
    }

    fun estado(o: JSONObject): Estado = Estado(
        ajustes = o.optJSONObject("ajustes")?.let(::ajustes) ?: Ajustes(),
        planes = o.optJSONArray("planes").lista(::plan),
        planActivo = o.longONulo("planActivo"),
        historial = o.optJSONArray("historial").lista(::sesion),
        activa = o.optJSONObject("activa")?.let(::sesion),
        pesos = o.optJSONArray("pesos").lista { RegistroPeso(it.getLong("fecha"), it.getDouble("kg")) },
        propios = o.optJSONArray("propios").lista(::ejercicio),
    )

    private fun ajustes(a: Ajustes) = JSONObject().apply {
        put("nombre", a.nombre); put("pesoCorporal", a.pesoCorporal); put("sexo", a.sexo.name)
        put("objetivoSemanal", a.objetivoSemanal); put("descanso", a.descanso)
        put("vibrar", a.vibrar); put("sonido", a.sonido); put("bienvenidaVista", a.bienvenidaVista)
        put("edad", a.edad); put("altura", a.altura); put("objetivo", a.objetivo.name); put("experiencia", a.experiencia.name)
        put("material", a.material.name); put("lesiones", JSONArray(a.lesiones.map { it.name })); put("minutos", a.minutos)
        put("herramientas", JSONArray(a.herramientas.map { it.name })); put("herramientasV", 2)
        put("datosCompletos", a.datosCompletos)
    }

    private fun ajustes(o: JSONObject) = Ajustes(
        nombre = o.optString("nombre"),
        pesoCorporal = o.optDouble("pesoCorporal", 75.0),
        sexo = enumDe(o.optString("sexo"), Sexo.HOMBRE),
        objetivoSemanal = o.optInt("objetivoSemanal", 3),
        descanso = o.optInt("descanso", 90),
        vibrar = o.optBoolean("vibrar", true),
        sonido = o.optBoolean("sonido", true),
        bienvenidaVista = o.optBoolean("bienvenidaVista", false),
        edad = o.optInt("edad", 0),
        altura = o.optInt("altura", 0),
        objetivo = enumDe(o.optString("objetivo"), Objetivo.MUSCULO),
        experiencia = enumDe(o.optString("experiencia"), Experiencia.PRINCIPIANTE),
        material = enumDe(o.optString("material"), Material.GIMNASIO),
        lesiones = o.optJSONArray("lesiones")?.let { a -> (0 until a.length()).mapNotNull { i -> Lesion.entries.firstOrNull { it.name == a.getString(i) } }.toSet() } ?: emptySet(),
        minutos = o.optInt("minutos", 60),
        herramientas = o.optJSONArray("herramientas")?.let { a -> (0 until a.length()).mapNotNull { i -> Herramienta.entries.firstOrNull { it.name == a.getString(i) } }.toSet() }
            ?.let { if (o.optInt("herramientasV", 1) < 2) Requisitos.migrar13(it) else it }
            ?: Requisitos.desde(enumDe(o.optString("material"), Material.GIMNASIO)),
        datosCompletos = o.optBoolean("datosCompletos", false),
    )

    private fun serie(s: Serie) = JSONObject().apply {
        put("p", s.peso); put("r", s.reps); put("s", s.segundos); put("h", s.hecha); put("c", s.calentamiento)
    }

    private fun serie(o: JSONObject) = Serie(
        o.optDouble("p", 0.0), o.optInt("r"), o.optInt("s"), o.optBoolean("h"), o.optBoolean("c"),
    )

    private fun sesion(s: Sesion) = JSONObject().apply {
        put("id", s.id); put("nombre", s.nombre); put("inicio", s.inicio)
        put("fin", s.fin ?: JSONObject.NULL); put("planId", s.planId ?: JSONObject.NULL); put("dia", s.dia ?: JSONObject.NULL)
        put("ejercicios", s.ejercicios.json { e ->
            JSONObject().put("id", e.ejercicioId).put("descanso", e.descanso).put("notas", e.notas)
                .put("series", e.series.json(::serie))
        })
    }

    private fun sesion(o: JSONObject) = Sesion(
        id = o.getLong("id"),
        nombre = o.optString("nombre"),
        inicio = o.getLong("inicio"),
        fin = o.longONulo("fin"),
        planId = o.longONulo("planId"),
        dia = o.intONulo("dia"),
        ejercicios = o.optJSONArray("ejercicios").lista {
            EjercicioSesion(it.getString("id"), it.optJSONArray("series").lista(::serie), it.optInt("descanso", 90), it.optString("notas"))
        },
    )

    private fun plan(p: Plan) = JSONObject().apply {
        put("id", p.id); put("nombre", p.nombre); put("descripcion", p.descripcion); put("siguienteDia", p.siguienteDia)
        put("dias", p.dias.json { d ->
            JSONObject().put("nombre", d.nombre).put("ejercicios", d.ejercicios.json { e ->
                JSONObject().put("id", e.ejercicioId).put("series", e.series).put("min", e.repsMin)
                    .put("max", e.repsMax).put("descanso", e.descanso)
            })
        })
    }

    private fun plan(o: JSONObject) = Plan(
        id = o.getLong("id"),
        nombre = o.optString("nombre"),
        descripcion = o.optString("descripcion"),
        siguienteDia = o.optInt("siguienteDia"),
        dias = o.optJSONArray("dias").lista { d ->
            DiaPlan(d.optString("nombre"), d.optJSONArray("ejercicios").lista {
                EjercicioPlan(it.getString("id"), it.optInt("series", 3), it.optInt("min", 8), it.optInt("max", 12), it.optInt("descanso", 90))
            })
        },
    )

    private fun ejercicio(e: Ejercicio) = JSONObject().apply {
        put("id", e.id); put("nombre", e.nombre); put("musculo", e.musculo.name)
        put("secundarios", JSONArray(e.secundarios.map { it.name })); put("equipo", e.equipo.name)
        put("tipo", e.tipo.name); put("estandar", e.estandar); put("fraccion", e.fraccion); put("consejos", e.consejos)
    }

    private fun ejercicio(o: JSONObject): Ejercicio {
        val sec = o.optJSONArray("secundarios")
        return Ejercicio(
            id = o.getString("id"),
            nombre = o.optString("nombre"),
            musculo = enumDe(o.optString("musculo"), Musculo.PECHO),
            secundarios = if (sec == null) emptyList() else (0 until sec.length()).map { enumDe(sec.getString(it), Musculo.PECHO) },
            equipo = enumDe(o.optString("equipo"), Equipo.OTRO),
            tipo = enumDe(o.optString("tipo"), Tipo.PESO_REPS),
            estandar = o.optDouble("estandar", 0.0),
            fraccion = o.optDouble("fraccion", 0.0),
            consejos = o.optString("consejos"),
            propio = true,
        )
    }
}
