package com.ruben.forja.data

/**
 * Crea un plan a partir del cuestionario: reparto según los días, ejercicios según el material y las lesiones,
 * series según la experiencia, repeticiones/descanso según el objetivo, y número de ejercicios según los minutos.
 */
object Generador {
    // Cada hueco es una lista de candidatos por orden de preferencia; se usa el primero permitido y no repetido en el día.
    private val empujeH = listOf("press_banca", "press_mancuernas", "press_pecho_maquina", "flexiones")
    private val empujeInclinado = listOf("press_inclinado_mancuernas", "press_inclinado_barra", "press_pecho_maquina", "flexiones")
    private val empujeV = listOf("press_militar", "press_hombro_mancuernas", "press_hombro_maquina", "press_arnold")
    private val laterales = listOf("elevaciones_laterales", "laterales_polea")
    private val tironV = listOf("dominadas", "jalon", "chin_ups")
    private val tironH = listOf("remo_barra", "remo_polea", "remo_mancuerna", "remo_maquina", "chin_ups")
    private val tironH2 = listOf("remo_polea", "remo_mancuerna", "remo_maquina", "remo_t", "remo_barra")
    private val posterior = listOf("face_pull", "pajaros", "posterior_maquina")
    private val sentadilla = listOf("sentadilla", "hack", "prensa", "sentadilla_goblet", "sentadilla_bulgara", "sentadilla_aire")
    private val prensaPrimero = listOf("prensa", "hack", "sentadilla", "sentadilla_goblet", "sentadilla_aire")
    private val bisagra = listOf("peso_muerto_rumano", "peso_muerto", "hip_thrust", "swing_kettlebell", "puente_gluteo", "hiperextensiones")
    private val gluteo = listOf("hip_thrust", "puente_gluteo", "swing_kettlebell", "peso_muerto_rumano")
    private val unilateral = listOf("sentadilla_bulgara", "zancadas", "sentadilla_aire", "sentadilla_goblet")
    private val femoral = listOf("curl_femoral_tumbado", "curl_femoral_sentado", "nordico", "puente_gluteo")
    private val cuadriceps = listOf("extension_cuadriceps", "sentadilla_goblet", "sentadilla_aire")
    private val gemelos = listOf("gemelos_pie", "gemelos_sentado", "gemelos_prensa")
    private val biceps = listOf("curl_barra", "curl_mancuernas", "curl_polea", "curl_martillo")
    private val biceps2 = listOf("curl_martillo", "curl_inclinado", "curl_polea", "curl_mancuernas")
    private val triceps = listOf("extension_polea", "extension_cuerda", "press_frances", "extension_sobre_cabeza", "fondos_banco", "patada_triceps")
    private val triceps2 = listOf("extension_sobre_cabeza", "extension_cuerda", "patada_triceps", "fondos_banco")
    private val core = listOf("crunch_polea", "elevaciones_piernas", "rueda_abdominal", "plancha", "crunch")

    private class Dia(val nombre: String, val huecos: List<List<String>>)

    private val cuerpoA = Dia("Cuerpo completo A", listOf(sentadilla, empujeH, tironH, laterales, biceps, core))
    private val cuerpoB = Dia("Cuerpo completo B", listOf(bisagra, empujeV, tironV, unilateral, triceps, core))
    private val cuerpoC = Dia("Cuerpo completo C", listOf(prensaPrimero, empujeInclinado, tironH2, femoral, posterior, gemelos))
    private val torsoA = Dia("Torso A", listOf(empujeH, tironH, empujeV, tironV, biceps, triceps))
    private val piernaA = Dia("Pierna A", listOf(sentadilla, bisagra, unilateral, femoral, gemelos, core))
    private val torsoB = Dia("Torso B", listOf(empujeInclinado, tironV, tironH2, laterales, posterior, biceps2, triceps2))
    private val piernaB = Dia("Pierna B", listOf(gluteo, prensaPrimero, cuadriceps, femoral, gemelos, core))
    private val empuje = Dia("Empuje", listOf(empujeH, empujeInclinado, empujeV, laterales, triceps, triceps2))
    private val tiron = Dia("Tirón", listOf(tironV, tironH, tironH2, posterior, biceps, biceps2))
    private val pierna = Dia("Pierna", listOf(sentadilla, bisagra, unilateral, femoral, gemelos, core))

    private fun reparto(dias: Int): List<Dia> = when {
        dias <= 1 -> listOf(cuerpoA)
        dias == 2 -> listOf(cuerpoA, cuerpoB)
        dias == 3 -> listOf(cuerpoA, cuerpoB, cuerpoC)
        dias == 4 -> listOf(torsoA, piernaA, torsoB, piernaB)
        dias == 5 -> listOf(empuje, tiron, pierna, torsoB, piernaB)
        else -> listOf(empuje, tiron, pierna, empuje, tiron, pierna).mapIndexed { i, d -> Dia(d.nombre + if (i < 3) " A" else " B", d.huecos) }
    }

    private val evitar: Map<Lesion, Set<String>> = mapOf(
        Lesion.HOMBRO to setOf("press_militar", "press_arnold", "press_hombro_mancuernas", "press_hombro_maquina", "press_banca", "press_declinado", "fondos", "fondos_banco", "remo_al_menton", "extension_sobre_cabeza", "elevaciones_frontales"),
        Lesion.CODO_MUNECA to setOf("press_frances", "extension_sobre_cabeza", "curl_barra", "curl_predicador", "chin_ups", "fondos", "fondos_banco", "rueda_abdominal", "press_cerrado"),
        Lesion.ESPALDA_BAJA to setOf("peso_muerto", "buenos_dias", "remo_barra", "remo_t", "sentadilla", "sentadilla_frontal", "peso_muerto_rumano", "hiperextensiones", "swing_kettlebell", "press_militar"),
        Lesion.RODILLA to setOf("sentadilla", "sentadilla_frontal", "hack", "sentadilla_bulgara", "zancadas", "extension_cuadriceps", "sentadilla_aire", "nordico"),
    )

    private fun materialPermite(m: Material, e: Ejercicio): Boolean = when (m) {
        Material.GIMNASIO -> true
        Material.MANCUERNAS -> e.equipo in setOf(Equipo.MANCUERNAS, Equipo.PESO_CORPORAL, Equipo.KETTLEBELL, Equipo.BANDA)
        Material.SIN_MATERIAL -> e.equipo == Equipo.PESO_CORPORAL
    }

    /** Repeticiones y descanso para el ejercicio principal (true) o accesorio (false). */
    private fun dosis(o: Objetivo, principal: Boolean): Triple<Int, Int, Int> = when (o) {
        Objetivo.FUERZA -> if (principal) Triple(3, 6, 180) else Triple(6, 10, 90)
        Objetivo.MUSCULO -> if (principal) Triple(6, 10, 120) else Triple(10, 15, 75)
        Objetivo.GRASA -> if (principal) Triple(10, 12, 75) else Triple(12, 15, 45)
        Objetivo.MANTENER -> if (principal) Triple(8, 10, 90) else Triple(10, 12, 60)
    }

    private fun series(a: Ajustes, principal: Boolean): Int {
        val base = when (a.experiencia) {
            Experiencia.NUNCA -> if (principal) 3 else 2
            Experiencia.PRINCIPIANTE -> 3
            Experiencia.INTERMEDIO -> if (principal) 4 else 3
            Experiencia.AVANZADO -> 4
        }
        return if (a.edad >= 55) base.coerceAtMost(3) else base
    }

    fun generar(a: Ajustes, id: Long = System.currentTimeMillis()): Plan {
        val dias = reparto(a.objetivoSemanal).map { d ->
            val usados = mutableSetOf<String>()
            val elegidos = d.huecos.mapNotNull { candidatos ->
                candidatos.firstOrNull { cid ->
                    val ej = Catalogo.buscar(cid) ?: return@firstOrNull false
                    cid !in usados && materialPermite(a.material, ej) && a.lesiones.none { cid in (evitar[it] ?: emptySet()) }
                }?.also { usados += it }
            }
            // Ajustar al tiempo disponible: cada serie ≈ 45 s de trabajo + el descanso
            var segundos = 5 * 60 // calentamiento
            val ejercicios = mutableListOf<EjercicioPlan>()
            elegidos.forEachIndexed { i, cid ->
                val principal = i < 2
                val (min, max, descanso) = dosis(a.objetivo, principal)
                val n = series(a, principal)
                val coste = n * (45 + descanso)
                if (ejercicios.size >= 3 && segundos + coste > a.minutos * 60) return@forEachIndexed
                segundos += coste
                ejercicios += EjercicioPlan(cid, n, min, max, descanso)
            }
            DiaPlan(d.nombre, ejercicios)
        }
        val desc = listOf(a.objetivo.nombre, "${a.objetivoSemanal} días", a.material.nombre, "~${a.minutos} min").joinToString(" · ")
        return Plan(id, "Mi plan personalizado", desc, dias)
    }
}
