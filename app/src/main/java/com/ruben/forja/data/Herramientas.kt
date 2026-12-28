package com.ruben.forja.data

import com.ruben.forja.data.Herramienta.*

/** Material que cada uno puede tener en casa o en el gimnasio. */
enum class Herramienta(val nombre: String, val descripcion: String) {
    RACK("Rack o jaula", "Soporte con ganchos y barras de seguridad para la barra"),
    BARRA("Barra y discos", "Barra larga olímpica o normal con discos"),
    BARRA_Z("Barra Z", "Barra corta ondulada para brazos"),
    BANCO("Banco", "Plano o inclinable"),
    MANCUERNAS("Mancuernas", "Fijas o ajustables"),
    KETTLEBELL("Kettlebell", "Pesa rusa"),
    DOMINADAS("Barra de dominadas", "De puerta, de pared o la del rack"),
    PARALELAS("Paralelas para fondos", "O el accesorio de fondos del rack"),
    BANDAS("Bandas elásticas", "Gomas de resistencia"),
    POLEA("Polea", "Polea alta o baja, o máquina de poleas"),
    MAQUINAS("Máquinas de gimnasio", "Prensa, extensiones, curl femoral…"),
    RUEDA("Rueda abdominal", "Ab wheel"),
}

object Requisitos {
    private val nada = listOf(emptySet<Herramienta>())

    /**
     * Para cada ejercicio, las formas de hacerlo: basta con tener TODO lo de una de las opciones.
     * Una opción vacía significa que no hace falta material.
     */
    private val mapa: Map<String, List<Set<Herramienta>>> = mapOf(
        "press_banca" to listOf(setOf(BARRA, BANCO, RACK)),
        "press_inclinado_barra" to listOf(setOf(BARRA, BANCO, RACK)),
        "press_declinado" to listOf(setOf(BARRA, BANCO, RACK)),
        "press_mancuernas" to listOf(setOf(MANCUERNAS, BANCO)),
        "press_inclinado_mancuernas" to listOf(setOf(MANCUERNAS, BANCO)),
        "aperturas" to listOf(setOf(MANCUERNAS, BANCO)),
        "cruce_poleas" to listOf(setOf(POLEA), setOf(BANDAS)),
        "contractora" to listOf(setOf(MAQUINAS)),
        "press_pecho_maquina" to listOf(setOf(MAQUINAS)),
        "flexiones" to nada,
        "fondos" to listOf(setOf(PARALELAS)),
        "dominadas" to listOf(setOf(DOMINADAS), setOf(RACK)),
        "chin_ups" to listOf(setOf(DOMINADAS), setOf(RACK)),
        "jalon" to listOf(setOf(POLEA), setOf(BANDAS, DOMINADAS), setOf(BANDAS, RACK)),
        "jalon_estrecho" to listOf(setOf(POLEA)),
        "remo_barra" to listOf(setOf(BARRA)),
        "remo_mancuerna" to listOf(setOf(MANCUERNAS, BANCO), setOf(MANCUERNAS)),
        "remo_polea" to listOf(setOf(POLEA), setOf(BANDAS)),
        "remo_t" to listOf(setOf(BARRA, RACK), setOf(BARRA)),
        "remo_maquina" to listOf(setOf(MAQUINAS)),
        "pullover_polea" to listOf(setOf(POLEA), setOf(BANDAS, RACK), setOf(BANDAS, DOMINADAS)),
        "face_pull" to listOf(setOf(POLEA), setOf(BANDAS)),
        "peso_muerto" to listOf(setOf(BARRA)),
        "rack_pull" to listOf(setOf(BARRA, RACK)),
        "remo_invertido" to listOf(setOf(BARRA, RACK)),
        "hiperextensiones" to listOf(setOf(MAQUINAS), emptySet()),
        "buenos_dias" to listOf(setOf(BARRA, RACK)),
        "encogimientos" to listOf(setOf(BARRA, RACK), setOf(BARRA)),
        "encogimientos_mancuernas" to listOf(setOf(MANCUERNAS), setOf(KETTLEBELL)),
        "press_militar" to listOf(setOf(BARRA, RACK)),
        "press_landmine" to listOf(setOf(BARRA, RACK), setOf(BARRA)),
        "press_hombro_mancuernas" to listOf(setOf(MANCUERNAS)),
        "press_hombro_maquina" to listOf(setOf(MAQUINAS)),
        "press_arnold" to listOf(setOf(MANCUERNAS)),
        "elevaciones_laterales" to listOf(setOf(MANCUERNAS), setOf(BANDAS)),
        "laterales_polea" to listOf(setOf(POLEA)),
        "elevaciones_frontales" to listOf(setOf(MANCUERNAS), setOf(BANDAS)),
        "pajaros" to listOf(setOf(MANCUERNAS), setOf(BANDAS)),
        "posterior_maquina" to listOf(setOf(MAQUINAS)),
        "remo_al_menton" to listOf(setOf(BARRA), setOf(BARRA_Z)),
        "curl_barra" to listOf(setOf(BARRA), setOf(BARRA_Z)),
        "curl_barra_z" to listOf(setOf(BARRA_Z)),
        "curl_mancuernas" to listOf(setOf(MANCUERNAS)),
        "curl_martillo" to listOf(setOf(MANCUERNAS)),
        "curl_predicador" to listOf(setOf(MAQUINAS), setOf(BARRA_Z, BANCO), setOf(MANCUERNAS, BANCO)),
        "curl_inclinado" to listOf(setOf(MANCUERNAS, BANCO)),
        "curl_polea" to listOf(setOf(POLEA), setOf(BANDAS)),
        "curl_concentrado" to listOf(setOf(MANCUERNAS)),
        "press_cerrado" to listOf(setOf(BARRA, BANCO, RACK)),
        "press_frances" to listOf(setOf(BARRA_Z, BANCO), setOf(BARRA, BANCO), setOf(MANCUERNAS, BANCO)),
        "extension_polea" to listOf(setOf(POLEA), setOf(BANDAS, RACK), setOf(BANDAS, DOMINADAS)),
        "extension_cuerda" to listOf(setOf(POLEA)),
        "extension_sobre_cabeza" to listOf(setOf(MANCUERNAS)),
        "patada_triceps" to listOf(setOf(MANCUERNAS)),
        "fondos_banco" to listOf(setOf(BANCO), emptySet()),
        "curl_muneca" to listOf(setOf(BARRA), setOf(MANCUERNAS)),
        "curl_invertido" to listOf(setOf(BARRA), setOf(BARRA_Z)),
        "paseo_granjero" to listOf(setOf(MANCUERNAS), setOf(KETTLEBELL)),
        "colgado_barra" to listOf(setOf(DOMINADAS), setOf(RACK)),
        "plancha" to nada,
        "plancha_lateral" to nada,
        "crunch" to nada,
        "crunch_polea" to listOf(setOf(POLEA)),
        "elevaciones_piernas" to listOf(setOf(DOMINADAS), setOf(RACK)),
        "rueda_abdominal" to listOf(setOf(RUEDA), setOf(BARRA)),
        "russian_twist" to nada,
        "pallof" to listOf(setOf(POLEA), setOf(BANDAS)),
        "sentadilla" to listOf(setOf(BARRA, RACK)),
        "sentadilla_frontal" to listOf(setOf(BARRA, RACK)),
        "sentadilla_goblet" to listOf(setOf(KETTLEBELL), setOf(MANCUERNAS)),
        "sentadilla_bulgara" to listOf(setOf(BANCO), emptySet()),
        "hack" to listOf(setOf(MAQUINAS)),
        "prensa" to listOf(setOf(MAQUINAS)),
        "extension_cuadriceps" to listOf(setOf(MAQUINAS)),
        "zancadas" to listOf(setOf(MANCUERNAS), emptySet()),
        "zancada_barra" to listOf(setOf(BARRA, RACK)),
        "sentadilla_aire" to nada,
        "peso_muerto_rumano" to listOf(setOf(BARRA), setOf(MANCUERNAS)),
        "curl_femoral_tumbado" to listOf(setOf(MAQUINAS)),
        "curl_femoral_sentado" to listOf(setOf(MAQUINAS)),
        "nordico" to nada,
        "hip_thrust" to listOf(setOf(BARRA, BANCO)),
        "puente_gluteo" to nada,
        "patada_gluteo" to listOf(setOf(POLEA), setOf(BANDAS)),
        "abductores" to listOf(setOf(MAQUINAS), setOf(BANDAS)),
        "aductores" to listOf(setOf(MAQUINAS)),
        "gemelos_pie" to listOf(setOf(MAQUINAS), setOf(MANCUERNAS), emptySet()),
        "gemelos_barra" to listOf(setOf(BARRA, RACK)),
        "gemelos_sentado" to listOf(setOf(MAQUINAS)),
        "gemelos_prensa" to listOf(setOf(MAQUINAS)),
        "swing_kettlebell" to listOf(setOf(KETTLEBELL)),
    )

    /** Para ejercicios propios o sin entrada: se deduce del tipo de equipo. */
    private fun porEquipo(e: Equipo): List<Set<Herramienta>> = when (e) {
        Equipo.BARRA -> listOf(setOf(BARRA))
        Equipo.MANCUERNAS -> listOf(setOf(MANCUERNAS))
        Equipo.MAQUINA -> listOf(setOf(MAQUINAS))
        Equipo.POLEA -> listOf(setOf(POLEA))
        Equipo.KETTLEBELL -> listOf(setOf(KETTLEBELL))
        Equipo.BANDA -> listOf(setOf(BANDAS))
        Equipo.PESO_CORPORAL, Equipo.OTRO -> nada
    }

    fun opciones(e: Ejercicio): List<Set<Herramienta>> = mapa[e.id] ?: porEquipo(e.equipo)

    fun puede(e: Ejercicio, tengo: Set<Herramienta>): Boolean = opciones(e).any { tengo.containsAll(it) }

    /** La opción que puedes hacer con lo que tienes (o la primera, si ninguna). */
    fun mejorOpcion(e: Ejercicio, tengo: Set<Herramienta>): Set<Herramienta> =
        opciones(e).firstOrNull { tengo.containsAll(it) } ?: opciones(e).first()

    /** Todo el material que aparece en alguna forma de hacer el ejercicio. */
    fun usa(e: Ejercicio): Set<Herramienta> = opciones(e).flatten().toSet()

    /** Para quien venía de la versión con tres opciones. */
    fun desde(m: Material): Set<Herramienta> = when (m) {
        Material.GIMNASIO -> Herramienta.entries.toSet()
        Material.MANCUERNAS -> setOf(MANCUERNAS, KETTLEBELL, BANDAS, BANCO)
        Material.SIN_MATERIAL -> emptySet()
    }

    fun resumen(tengo: Set<Herramienta>): String = when {
        tengo.containsAll(Herramienta.entries) -> "Gimnasio completo"
        tengo.isEmpty() -> "Sin material"
        else -> "${tengo.size} tipos de material"
    }
}
