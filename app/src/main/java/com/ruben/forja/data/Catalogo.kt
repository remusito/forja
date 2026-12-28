package com.ruben.forja.data

import com.ruben.forja.data.Equipo.*
import com.ruben.forja.data.Musculo.*
import com.ruben.forja.data.Tipo.*

object Catalogo {
    private fun e(
        id: String, nombre: String, m: Musculo, eq: Equipo, estandar: Double,
        sec: List<Musculo> = emptyList(), tipo: Tipo = PESO_REPS, fraccion: Double = 0.0, consejos: String = "",
    ) = Ejercicio(id, nombre, m, sec, eq, tipo, estandar, fraccion, consejos)

    val ejercicios: List<Ejercicio> = listOf(
        // Pecho
        e("press_banca", "Press de banca", PECHO, BARRA, 1.5, listOf(TRICEPS, HOMBROS),
            consejos = "Escápulas juntas y hacia abajo, pies firmes. Baja la barra a la parte baja del pecho y empuja en línea recta."),
        e("press_inclinado_barra", "Press inclinado con barra", PECHO, BARRA, 1.3, listOf(HOMBROS, TRICEPS),
            consejos = "Banco a 30°. Baja la barra hacia la clavícula sin despegar los glúteos."),
        e("press_declinado", "Press declinado", PECHO, BARRA, 1.5, listOf(TRICEPS)),
        e("press_mancuernas", "Press con mancuernas", PECHO, MANCUERNAS, 0.6, listOf(TRICEPS, HOMBROS),
            consejos = "Anota el peso de UNA mancuerna. Codos a unos 45° del cuerpo."),
        e("press_inclinado_mancuernas", "Press inclinado con mancuernas", PECHO, MANCUERNAS, 0.5, listOf(HOMBROS, TRICEPS),
            consejos = "Anota el peso de una mancuerna."),
        e("aperturas", "Aperturas con mancuernas", PECHO, MANCUERNAS, 0.35,
            consejos = "Codos ligeramente flexionados y fijos; siente el estiramiento abajo."),
        e("cruce_poleas", "Cruce de poleas", PECHO, POLEA, 0.45),
        e("contractora", "Contractora (pec deck)", PECHO, MAQUINA, 1.1),
        e("press_pecho_maquina", "Press de pecho en máquina", PECHO, MAQUINA, 1.4, listOf(TRICEPS)),
        e("flexiones", "Flexiones", PECHO, PESO_CORPORAL, 1.4, listOf(TRICEPS, HOMBROS), CORPORAL, 0.65,
            consejos = "Cuerpo en línea recta. Si llevas chaleco o disco, anótalo como lastre."),
        e("fondos", "Fondos en paralelas", PECHO, PESO_CORPORAL, 1.7, listOf(TRICEPS, HOMBROS), CORPORAL, 1.0,
            consejos = "Inclina el torso adelante para más pecho; vertical para más tríceps."),

        // Espalda
        e("dominadas", "Dominadas", DORSALES, PESO_CORPORAL, 1.75, listOf(BICEPS, ESPALDA_ALTA), CORPORAL, 1.0,
            consejos = "Desde brazos estirados hasta barbilla sobre la barra. Lastre opcional."),
        e("chin_ups", "Dominadas supinas", DORSALES, PESO_CORPORAL, 1.8, listOf(BICEPS), CORPORAL, 1.0),
        e("jalon", "Jalón al pecho", DORSALES, POLEA, 1.15, listOf(BICEPS),
            consejos = "Lleva la barra a la parte alta del pecho tirando con los codos."),
        e("jalon_estrecho", "Jalón agarre estrecho", DORSALES, POLEA, 1.1, listOf(BICEPS)),
        e("remo_barra", "Remo con barra", ESPALDA_ALTA, BARRA, 1.25, listOf(DORSALES, BICEPS, LUMBAR),
            consejos = "Torso a unos 45°, espalda neutra. Tira hacia el ombligo."),
        e("remo_mancuerna", "Remo con mancuerna", DORSALES, MANCUERNAS, 0.65, listOf(ESPALDA_ALTA, BICEPS)),
        e("remo_polea", "Remo en polea baja", ESPALDA_ALTA, POLEA, 1.15, listOf(DORSALES, BICEPS)),
        e("remo_t", "Remo en T", ESPALDA_ALTA, BARRA, 1.3, listOf(DORSALES, BICEPS)),
        e("remo_maquina", "Remo en máquina", ESPALDA_ALTA, MAQUINA, 1.2, listOf(DORSALES)),
        e("pullover_polea", "Pullover en polea", DORSALES, POLEA, 0.6),
        e("face_pull", "Face pull", ESPALDA_ALTA, POLEA, 0.55, listOf(HOMBROS),
            consejos = "Cuerda a la altura de la cara, separa las manos al final."),
        e("peso_muerto", "Peso muerto", LUMBAR, BARRA, 2.5, listOf(GLUTEOS, FEMORALES, ESPALDA_ALTA, TRAPECIO, ANTEBRAZOS),
            consejos = "Barra pegada a las piernas, espalda neutra, empuja el suelo con los pies."),
        e("hiperextensiones", "Hiperextensiones", LUMBAR, PESO_CORPORAL, 1.3, listOf(GLUTEOS, FEMORALES), CORPORAL, 0.5),
        e("buenos_dias", "Buenos días", LUMBAR, BARRA, 1.2, listOf(FEMORALES, GLUTEOS)),
        e("encogimientos", "Encogimientos con barra", TRAPECIO, BARRA, 2.0, listOf(ANTEBRAZOS)),
        e("encogimientos_mancuernas", "Encogimientos con mancuernas", TRAPECIO, MANCUERNAS, 0.9),

        // Hombros
        e("press_militar", "Press militar", HOMBROS, BARRA, 1.0, listOf(TRICEPS, TRAPECIO),
            consejos = "De pie, glúteos y abdomen apretados. La cabeza pasa por delante al subir."),
        e("press_hombro_mancuernas", "Press de hombro con mancuernas", HOMBROS, MANCUERNAS, 0.45, listOf(TRICEPS)),
        e("press_hombro_maquina", "Press de hombro en máquina", HOMBROS, MAQUINA, 1.0, listOf(TRICEPS)),
        e("press_arnold", "Press Arnold", HOMBROS, MANCUERNAS, 0.4, listOf(TRICEPS)),
        e("elevaciones_laterales", "Elevaciones laterales", HOMBROS, MANCUERNAS, 0.22,
            consejos = "Sube hasta la altura de los hombros, sin balanceo."),
        e("laterales_polea", "Elevaciones laterales en polea", HOMBROS, POLEA, 0.18),
        e("elevaciones_frontales", "Elevaciones frontales", HOMBROS, MANCUERNAS, 0.25),
        e("pajaros", "Pájaros (deltoides posterior)", HOMBROS, MANCUERNAS, 0.2, listOf(ESPALDA_ALTA)),
        e("posterior_maquina", "Deltoides posterior en máquina", HOMBROS, MAQUINA, 0.7, listOf(ESPALDA_ALTA)),
        e("remo_al_menton", "Remo al mentón", HOMBROS, BARRA, 0.75, listOf(TRAPECIO)),

        // Bíceps
        e("curl_barra", "Curl con barra", BICEPS, BARRA, 0.75, listOf(ANTEBRAZOS),
            consejos = "Codos pegados al cuerpo, sin balancear el tronco."),
        e("curl_barra_z", "Curl con barra Z", BICEPS, BARRA, 0.75, listOf(ANTEBRAZOS)),
        e("curl_mancuernas", "Curl con mancuernas", BICEPS, MANCUERNAS, 0.35, listOf(ANTEBRAZOS)),
        e("curl_martillo", "Curl martillo", BICEPS, MANCUERNAS, 0.4, listOf(ANTEBRAZOS)),
        e("curl_predicador", "Curl predicador", BICEPS, BARRA, 0.6),
        e("curl_inclinado", "Curl inclinado", BICEPS, MANCUERNAS, 0.28),
        e("curl_polea", "Curl en polea", BICEPS, POLEA, 0.65),
        e("curl_concentrado", "Curl concentrado", BICEPS, MANCUERNAS, 0.3),

        // Tríceps
        e("press_cerrado", "Press de banca agarre cerrado", TRICEPS, BARRA, 1.3, listOf(PECHO)),
        e("press_frances", "Press francés", TRICEPS, BARRA, 0.7),
        e("extension_polea", "Extensión de tríceps en polea", TRICEPS, POLEA, 0.75,
            consejos = "Codos quietos junto al cuerpo; extiende del todo abajo."),
        e("extension_cuerda", "Extensión con cuerda", TRICEPS, POLEA, 0.65),
        e("extension_sobre_cabeza", "Extensión sobre la cabeza", TRICEPS, MANCUERNAS, 0.5),
        e("patada_triceps", "Patada de tríceps", TRICEPS, MANCUERNAS, 0.2),
        e("fondos_banco", "Fondos en banco", TRICEPS, PESO_CORPORAL, 1.6, tipo = CORPORAL, fraccion = 0.7),

        // Antebrazos
        e("curl_muneca", "Curl de muñeca", ANTEBRAZOS, BARRA, 0.65),
        e("curl_invertido", "Curl invertido", ANTEBRAZOS, BARRA, 0.55, listOf(BICEPS)),
        e("paseo_granjero", "Paseo del granjero", ANTEBRAZOS, MANCUERNAS, 0.0, listOf(TRAPECIO), TIEMPO,
            consejos = "Anota los segundos. Hombros atrás, pasos cortos."),
        e("colgado_barra", "Colgado en barra", ANTEBRAZOS, PESO_CORPORAL, 120.0, tipo = TIEMPO),

        // Abdominales
        e("plancha", "Plancha", ABDOMINALES, PESO_CORPORAL, 240.0, tipo = TIEMPO,
            consejos = "Glúteos apretados, no dejes caer la cadera."),
        e("plancha_lateral", "Plancha lateral", ABDOMINALES, PESO_CORPORAL, 150.0, tipo = TIEMPO),
        e("crunch", "Crunch", ABDOMINALES, PESO_CORPORAL, 1.4, tipo = CORPORAL, fraccion = 0.3),
        e("crunch_polea", "Crunch en polea", ABDOMINALES, POLEA, 1.1),
        e("elevaciones_piernas", "Elevación de piernas colgado", ABDOMINALES, PESO_CORPORAL, 1.0, tipo = CORPORAL, fraccion = 0.35),
        e("rueda_abdominal", "Rueda abdominal", ABDOMINALES, OTRO, 1.4, tipo = CORPORAL, fraccion = 0.5),
        e("russian_twist", "Giros rusos", ABDOMINALES, PESO_CORPORAL, 1.0, tipo = CORPORAL, fraccion = 0.25),
        e("pallof", "Press Pallof", ABDOMINALES, POLEA, 0.4),

        // Piernas
        e("sentadilla", "Sentadilla", CUADRICEPS, BARRA, 2.0, listOf(GLUTEOS, ADUCTORES, LUMBAR),
            consejos = "Rodillas en la dirección de los pies, baja al menos hasta que la cadera llegue a la rodilla."),
        e("sentadilla_frontal", "Sentadilla frontal", CUADRICEPS, BARRA, 1.6, listOf(GLUTEOS, ABDOMINALES)),
        e("sentadilla_goblet", "Sentadilla goblet", CUADRICEPS, KETTLEBELL, 0.8, listOf(GLUTEOS)),
        e("sentadilla_bulgara", "Sentadilla búlgara", CUADRICEPS, MANCUERNAS, 0.6, listOf(GLUTEOS),
            consejos = "Anota el peso de una mancuerna y las reps de cada pierna."),
        e("hack", "Sentadilla hack", CUADRICEPS, MAQUINA, 2.4, listOf(GLUTEOS)),
        e("prensa", "Prensa de piernas", CUADRICEPS, MAQUINA, 3.6, listOf(GLUTEOS, ADUCTORES)),
        e("extension_cuadriceps", "Extensión de cuádriceps", CUADRICEPS, MAQUINA, 1.2),
        e("zancadas", "Zancadas con mancuernas", CUADRICEPS, MANCUERNAS, 0.5, listOf(GLUTEOS)),
        e("sentadilla_aire", "Sentadilla sin peso", CUADRICEPS, PESO_CORPORAL, 1.9, listOf(GLUTEOS), CORPORAL, 0.75),
        e("peso_muerto_rumano", "Peso muerto rumano", FEMORALES, BARRA, 1.8, listOf(GLUTEOS, LUMBAR),
            consejos = "Rodillas casi rectas, lleva la cadera atrás hasta notar el estiramiento."),
        e("curl_femoral_tumbado", "Curl femoral tumbado", FEMORALES, MAQUINA, 0.95),
        e("curl_femoral_sentado", "Curl femoral sentado", FEMORALES, MAQUINA, 1.0),
        e("nordico", "Curl nórdico", FEMORALES, PESO_CORPORAL, 1.3, tipo = CORPORAL, fraccion = 0.6),
        e("hip_thrust", "Hip thrust", GLUTEOS, BARRA, 2.3, listOf(FEMORALES),
            consejos = "Barbilla al pecho, aprieta los glúteos arriba un segundo."),
        e("puente_gluteo", "Puente de glúteo", GLUTEOS, PESO_CORPORAL, 1.6, tipo = CORPORAL, fraccion = 0.5),
        e("patada_gluteo", "Patada de glúteo en polea", GLUTEOS, POLEA, 0.5),
        e("abductores", "Máquina de abductores", GLUTEOS, MAQUINA, 1.5),
        e("aductores", "Máquina de aductores", ADUCTORES, MAQUINA, 1.5),
        e("gemelos_pie", "Gemelos de pie", GEMELOS, MAQUINA, 2.2),
        e("gemelos_sentado", "Gemelos sentado", GEMELOS, MAQUINA, 1.5),
        e("gemelos_prensa", "Gemelos en prensa", GEMELOS, MAQUINA, 3.0),
        e("swing_kettlebell", "Swing con kettlebell", GLUTEOS, KETTLEBELL, 0.7, listOf(FEMORALES, LUMBAR)),

        // Más usos del rack
        e("rack_pull", "Peso muerto desde el rack (rack pull)", LUMBAR, BARRA, 2.2, listOf(ESPALDA_ALTA, TRAPECIO, GLUTEOS),
            consejos = "Barra apoyada en los seguros a la altura de la rodilla. Recorrido corto: ideal para aprender el peso muerto."),
        e("remo_invertido", "Remo invertido en el rack", ESPALDA_ALTA, PESO_CORPORAL, 1.3, listOf(DORSALES, BICEPS), CORPORAL, 0.6,
            consejos = "Cuanto más horizontal el cuerpo, más difícil. Barra más alta = más fácil."),
        e("press_landmine", "Press landmine", HOMBROS, BARRA, 0.6, listOf(PECHO, TRICEPS),
            consejos = "Un extremo de la barra en la esquina del rack o del suelo. Anota solo los discos que pones."),
        e("zancada_barra", "Zancada atrás con barra", CUADRICEPS, BARRA, 0.9, listOf(GLUTEOS, FEMORALES),
            consejos = "Saca la barra del rack como en la sentadilla y da el paso atrás."),
        e("remo_trx", "Remo con TRX", ESPALDA_ALTA, PESO_CORPORAL, 1.1, listOf(DORSALES, BICEPS), CORPORAL, 0.5,
            consejos = "Cuanto más tumbado el cuerpo (pies más adelante), más difícil."),
        e("cuerdas_batalla", "Cuerdas de batalla", HOMBROS, OTRO, 0.0, listOf(ABDOMINALES, ANTEBRAZOS), TIEMPO,
            consejos = "Series por tiempo: 20-40 segundos de ondas rápidas y descanso."),
        e("gemelos_barra", "Gemelos de pie con barra", GEMELOS, BARRA, 1.5,
            consejos = "Saca la barra del rack; si tienes un disco o escalón, pon la punta de los pies encima."),
    )

    private val porId = ejercicios.associateBy { it.id }
    fun buscar(id: String): Ejercicio? = porId[id]

    // ---------- Plantillas de planes ----------

    private fun ep(id: String, series: Int = 3, min: Int = 8, max: Int = 12, descanso: Int = 90) =
        EjercicioPlan(id, series, min, max, descanso)

    data class Plantilla(val nombre: String, val descripcion: String, val nivel: String, val dias: List<DiaPlan>)

    val plantillas = listOf(
        Plantilla(
            "Cuerpo completo", "3 días por semana. Ideal para empezar o con poco tiempo.", "Principiante",
            listOf(
                DiaPlan("Día A", listOf(ep("sentadilla", 3, 5, 8, 150), ep("press_banca", 3, 5, 8, 150), ep("remo_barra", 3, 6, 10, 120), ep("elevaciones_laterales", 3, 12, 15, 60), ep("plancha", 3))),
                DiaPlan("Día B", listOf(ep("peso_muerto", 3, 3, 6, 180), ep("press_militar", 3, 5, 8, 120), ep("jalon", 3, 8, 12), ep("curl_mancuernas", 3, 10, 12, 60), ep("extension_polea", 3, 10, 12, 60))),
                DiaPlan("Día C", listOf(ep("prensa", 3, 8, 12, 120), ep("press_inclinado_mancuernas", 3, 8, 12), ep("remo_polea", 3, 8, 12), ep("hip_thrust", 3, 8, 12), ep("crunch_polea", 3, 10, 15, 60))),
            ),
        ),
        Plantilla(
            "Torso / Pierna", "4 días: dos de torso y dos de pierna.", "Intermedio",
            listOf(
                DiaPlan("Torso fuerza", listOf(ep("press_banca", 4, 4, 6, 180), ep("remo_barra", 4, 5, 8, 150), ep("press_militar", 3, 6, 8, 120), ep("dominadas", 3, 6, 10, 120), ep("curl_barra", 2, 8, 10, 60), ep("press_frances", 2, 8, 10, 60))),
                DiaPlan("Pierna fuerza", listOf(ep("sentadilla", 4, 4, 6, 180), ep("peso_muerto_rumano", 3, 6, 8, 150), ep("prensa", 3, 8, 10, 120), ep("curl_femoral_tumbado", 3, 8, 12), ep("gemelos_pie", 4, 8, 12, 60))),
                DiaPlan("Torso volumen", listOf(ep("press_inclinado_mancuernas", 4, 8, 12), ep("jalon", 4, 8, 12), ep("cruce_poleas", 3, 12, 15, 60), ep("remo_polea", 3, 10, 12), ep("elevaciones_laterales", 4, 12, 20, 60), ep("curl_martillo", 3, 10, 12, 60), ep("extension_cuerda", 3, 10, 15, 60))),
                DiaPlan("Pierna volumen", listOf(ep("hack", 4, 8, 12, 120), ep("hip_thrust", 4, 8, 12), ep("sentadilla_bulgara", 3, 8, 12), ep("extension_cuadriceps", 3, 12, 15, 60), ep("curl_femoral_sentado", 3, 10, 15, 60), ep("elevaciones_piernas", 3, 10, 15, 60))),
            ),
        ),
        Plantilla(
            "Empuje / Tirón / Pierna", "6 días (o 3 repitiendo). Mucho volumen por músculo.", "Avanzado",
            listOf(
                DiaPlan("Empuje", listOf(ep("press_banca", 4, 5, 8, 150), ep("press_hombro_mancuernas", 3, 8, 10), ep("press_inclinado_mancuernas", 3, 8, 12), ep("elevaciones_laterales", 4, 12, 20, 60), ep("extension_polea", 3, 10, 12, 60), ep("extension_sobre_cabeza", 3, 10, 12, 60))),
                DiaPlan("Tirón", listOf(ep("dominadas", 4, 6, 10, 120), ep("remo_barra", 3, 6, 10, 120), ep("remo_polea", 3, 10, 12), ep("face_pull", 3, 12, 15, 60), ep("curl_barra", 3, 8, 12, 60), ep("curl_martillo", 3, 10, 12, 60))),
                DiaPlan("Pierna", listOf(ep("sentadilla", 4, 5, 8, 180), ep("peso_muerto_rumano", 3, 8, 10, 120), ep("prensa", 3, 10, 12, 120), ep("curl_femoral_tumbado", 3, 10, 12), ep("gemelos_pie", 4, 10, 15, 60), ep("crunch_polea", 3, 12, 15, 60))),
            ),
        ),
        Plantilla(
            "En casa sin material", "3 días solo con tu peso corporal.", "Principiante",
            listOf(
                DiaPlan("Circuito 1", listOf(ep("flexiones", 3, 8, 20, 60), ep("sentadilla_aire", 3, 15, 25, 60), ep("fondos_banco", 3, 8, 15, 60), ep("puente_gluteo", 3, 12, 20, 60), ep("plancha", 3, 1, 1, 45))),
                DiaPlan("Circuito 2", listOf(ep("dominadas", 3, 3, 10, 90), ep("zancadas", 3, 10, 15, 60), ep("hiperextensiones", 3, 12, 20, 60), ep("crunch", 3, 15, 25, 45), ep("plancha_lateral", 2, 1, 1, 45))),
                DiaPlan("Circuito 3", listOf(ep("flexiones", 4, 8, 20, 60), ep("sentadilla_bulgara", 3, 8, 12, 60), ep("nordico", 3, 3, 8, 90), ep("elevaciones_piernas", 3, 8, 15, 60), ep("russian_twist", 3, 20, 30, 45))),
            ),
        ),
    )
}
