package com.ruben.forja.data

import com.ruben.forja.data.Herramienta.*

enum class Categoria(val nombre: String) {
    PESO_LIBRE("Peso libre"), BANCOS_RACKS("Bancos y racks"), CALISTENIA("Calistenia"),
    POLEAS_MAQUINAS("Poleas y máquinas"), ACCESORIOS("Accesorios"),
}

/** Material que cada uno puede tener en casa o en el gimnasio. El orden es el de las listas. */
enum class Herramienta(val nombre: String, val descripcion: String, val categoria: Categoria) {
    BARRA("Barra y discos", "Barra larga olímpica o normal con discos", Categoria.PESO_LIBRE),
    BARRA_Z("Barra Z", "Barra corta ondulada para brazos", Categoria.PESO_LIBRE),
    MANCUERNAS("Mancuernas", "Fijas o ajustables", Categoria.PESO_LIBRE),
    KETTLEBELL("Kettlebell", "Pesa rusa", Categoria.PESO_LIBRE),
    RACK("Rack o jaula", "Soporte con ganchos y seguros para la barra", Categoria.BANCOS_RACKS),
    SMITH("Máquina Smith (multipower)", "Barra guiada en raíles", Categoria.BANCOS_RACKS),
    BANCO("Banco plano", "Para press, remos y apoyos", Categoria.BANCOS_RACKS),
    BANCO_INCLINABLE("Banco inclinable", "Se inclina y/o declina el respaldo", Categoria.BANCOS_RACKS),
    BANCO_SCOTT("Banco Scott", "Banco predicador para bíceps", Categoria.BANCOS_RACKS),
    SILLA_ROMANA("Silla romana", "Banco de hiperextensiones", Categoria.BANCOS_RACKS),
    DOMINADAS("Barra de dominadas", "De puerta, de pared o la del rack", Categoria.CALISTENIA),
    PARALELAS("Paralelas", "Para fondos (o el accesorio del rack)", Categoria.CALISTENIA),
    TRX("TRX o anillas", "Cintas de suspensión", Categoria.CALISTENIA),
    CUERDAS("Cuerdas de batalla", "Cuerdas gruesas para ondas", Categoria.CALISTENIA),
    POLEA("Polea alta y baja", "Una torre de polea: jalón, remo, tríceps…", Categoria.POLEAS_MAQUINAS),
    POLEA_DOBLE("Poleas cruzadas", "Dos poleas enfrentadas", Categoria.POLEAS_MAQUINAS),
    MAQUINAS("Máquinas de gimnasio", "Prensa, extensiones, curl femoral, contractora…", Categoria.POLEAS_MAQUINAS),
    BANDAS("Bandas elásticas", "Gomas de resistencia", Categoria.ACCESORIOS),
    RUEDA("Rueda abdominal", "Ab wheel", Categoria.ACCESORIOS),
}

/** Atajos del primer paso: un tipo de sitio que marca su material típico. */
enum class TipoSitio(val nombre: String, val descripcion: String, val material: Set<Herramienta>) {
    SIN_MATERIAL("Sin material", "Solo tu peso corporal", emptySet()),
    CASA("Gimnasio en casa", "Rack, barra, banco y mancuernas", setOf(
        Herramienta.RACK, Herramienta.BARRA, Herramienta.BANCO, Herramienta.BANCO_INCLINABLE,
        Herramienta.MANCUERNAS, Herramienta.DOMINADAS, Herramienta.BANDAS,
    )),
    CALISTENIA("Calistenia", "Barra, paralelas, TRX y bandas", setOf(
        Herramienta.DOMINADAS, Herramienta.PARALELAS, Herramienta.TRX, Herramienta.BANDAS, Herramienta.RUEDA,
    )),
    GIMNASIO("Gimnasio completo", "Todo: máquinas, poleas y peso libre", Herramienta.entries.toSet()),
}

object Requisitos {
    private val nada = listOf(emptySet<Herramienta>())

    /**
     * Para cada ejercicio, las formas de hacerlo: basta con tener TODO lo de una de las opciones.
     * Una opción vacía significa que no hace falta material.
     */
    private val mapa: Map<String, List<Set<Herramienta>>> = mapOf(
        "press_banca" to listOf(setOf(BARRA, BANCO, RACK), setOf(SMITH, BANCO)),
        "press_inclinado_barra" to listOf(setOf(BARRA, BANCO_INCLINABLE, RACK), setOf(SMITH, BANCO_INCLINABLE)),
        "press_declinado" to listOf(setOf(BARRA, BANCO_INCLINABLE, RACK), setOf(SMITH, BANCO_INCLINABLE)),
        "press_mancuernas" to listOf(setOf(MANCUERNAS, BANCO)),
        "press_inclinado_mancuernas" to listOf(setOf(MANCUERNAS, BANCO_INCLINABLE)),
        "aperturas" to listOf(setOf(MANCUERNAS, BANCO)),
        "cruce_poleas" to listOf(setOf(POLEA_DOBLE), setOf(BANDAS)),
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
        "rack_pull" to listOf(setOf(BARRA, RACK), setOf(SMITH)),
        "remo_invertido" to listOf(setOf(BARRA, RACK), setOf(SMITH)),
        "remo_trx" to listOf(setOf(TRX)),
        "cuerdas_batalla" to listOf(setOf(CUERDAS)),
        "hiperextensiones" to listOf(setOf(SILLA_ROMANA), setOf(MAQUINAS), emptySet()),
        "buenos_dias" to listOf(setOf(BARRA, RACK), setOf(SMITH)),
        "encogimientos" to listOf(setOf(BARRA, RACK), setOf(BARRA)),
        "encogimientos_mancuernas" to listOf(setOf(MANCUERNAS), setOf(KETTLEBELL)),
        "press_militar" to listOf(setOf(BARRA, RACK), setOf(SMITH)),
        "press_landmine" to listOf(setOf(BARRA, RACK), setOf(BARRA)),
        "press_hombro_mancuernas" to listOf(setOf(MANCUERNAS)),
        "press_hombro_maquina" to listOf(setOf(MAQUINAS)),
        "press_arnold" to listOf(setOf(MANCUERNAS)),
        "elevaciones_laterales" to listOf(setOf(MANCUERNAS), setOf(BANDAS)),
        "laterales_polea" to listOf(setOf(POLEA)),
        "elevaciones_frontales" to listOf(setOf(MANCUERNAS), setOf(BANDAS)),
        "pajaros" to listOf(setOf(MANCUERNAS), setOf(POLEA_DOBLE), setOf(BANDAS)),
        "posterior_maquina" to listOf(setOf(MAQUINAS)),
        "remo_al_menton" to listOf(setOf(BARRA), setOf(BARRA_Z)),
        "curl_barra" to listOf(setOf(BARRA), setOf(BARRA_Z)),
        "curl_barra_z" to listOf(setOf(BARRA_Z)),
        "curl_mancuernas" to listOf(setOf(MANCUERNAS)),
        "curl_martillo" to listOf(setOf(MANCUERNAS)),
        "curl_predicador" to listOf(setOf(BANCO_SCOTT, BARRA_Z), setOf(BANCO_SCOTT, MANCUERNAS), setOf(MAQUINAS), setOf(MANCUERNAS, BANCO_INCLINABLE)),
        "curl_inclinado" to listOf(setOf(MANCUERNAS, BANCO_INCLINABLE)),
        "curl_polea" to listOf(setOf(POLEA), setOf(BANDAS)),
        "curl_concentrado" to listOf(setOf(MANCUERNAS)),
        "press_cerrado" to listOf(setOf(BARRA, BANCO, RACK), setOf(SMITH, BANCO)),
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
        "sentadilla" to listOf(setOf(BARRA, RACK), setOf(SMITH)),
        "sentadilla_frontal" to listOf(setOf(BARRA, RACK)),
        "sentadilla_goblet" to listOf(setOf(KETTLEBELL), setOf(MANCUERNAS)),
        "sentadilla_bulgara" to listOf(setOf(BANCO), emptySet()),
        "hack" to listOf(setOf(MAQUINAS)),
        "prensa" to listOf(setOf(MAQUINAS)),
        "extension_cuadriceps" to listOf(setOf(MAQUINAS)),
        "zancadas" to listOf(setOf(MANCUERNAS), emptySet()),
        "zancada_barra" to listOf(setOf(BARRA, RACK), setOf(SMITH)),
        "sentadilla_aire" to nada,
        "peso_muerto_rumano" to listOf(setOf(BARRA), setOf(MANCUERNAS)),
        "curl_femoral_tumbado" to listOf(setOf(MAQUINAS)),
        "curl_femoral_sentado" to listOf(setOf(MAQUINAS)),
        "nordico" to nada,
        "hip_thrust" to listOf(setOf(BARRA, BANCO), setOf(SMITH, BANCO)),
        "puente_gluteo" to nada,
        "patada_gluteo" to listOf(setOf(POLEA), setOf(BANDAS)),
        "abductores" to listOf(setOf(MAQUINAS), setOf(BANDAS)),
        "aductores" to listOf(setOf(MAQUINAS)),
        "gemelos_pie" to listOf(setOf(MAQUINAS), setOf(MANCUERNAS), emptySet()),
        "gemelos_barra" to listOf(setOf(BARRA, RACK), setOf(SMITH)),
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
        Material.MANCUERNAS -> setOf(MANCUERNAS, KETTLEBELL, BANDAS, BANCO, BANCO_INCLINABLE)
        Material.SIN_MATERIAL -> emptySet()
    }

    /** Material guardado por la 1.3, que tenía menos opciones: se completa con lo equivalente. */
    fun migrar13(viejo: Set<Herramienta>): Set<Herramienta> {
        val antiguos = setOf(RACK, BARRA, BARRA_Z, BANCO, MANCUERNAS, KETTLEBELL, DOMINADAS, PARALELAS, BANDAS, POLEA, MAQUINAS, RUEDA)
        if (viejo.containsAll(antiguos)) return Herramienta.entries.toSet()
        val r = viejo.toMutableSet()
        if (BANCO in viejo) r += BANCO_INCLINABLE // antes "Banco: plano o inclinable"
        if (POLEA in viejo) r += POLEA_DOBLE
        return r
    }

    fun sitio(tengo: Set<Herramienta>): TipoSitio? = TipoSitio.entries.firstOrNull { it.material == tengo }

    fun resumen(tengo: Set<Herramienta>): String = when {
        tengo.containsAll(Herramienta.entries) -> "Gimnasio completo"
        tengo.isEmpty() -> "Sin material"
        else -> "${tengo.size} tipos de material"
    }
}
