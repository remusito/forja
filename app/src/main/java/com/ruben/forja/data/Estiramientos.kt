package com.ruben.forja.data

import com.ruben.forja.data.Musculo.*

/** Un estiramiento estático. Si es [porLado], se hace [segundos] con cada lado. */
data class Estiramiento(
    val id: String,
    val nombre: String,
    val musculos: List<Musculo>,
    val pasos: List<String>,
    val porLado: Boolean = false,
    val segundos: Int = 30,
) {
    val total: Int get() = if (porLado) segundos * 2 else segundos
}

object Estiramientos {
    private fun e(id: String, nombre: String, m: List<Musculo>, porLado: Boolean, vararg pasos: String) =
        Estiramiento(id, nombre, m, pasos.toList(), porLado)

    val todos: List<Estiramiento> = listOf(
        e("est_cuadriceps", "Cuádriceps de pie", listOf(CUADRICEPS), true,
            "De pie, apóyate en la pared o en el rack si lo necesitas.",
            "Dobla una rodilla y coge el tobillo con la mano del mismo lado.",
            "Lleva el talón hacia el glúteo con las rodillas juntas.",
            "Aprieta un poco el glúteo para notar más el estiramiento."),
        e("est_flexor_cadera", "Flexor de cadera en zancada", listOf(CUADRICEPS, GLUTEOS), true,
            "Arrodíllate con una pierna adelante y la rodilla de atrás en el suelo (pon algo blando).",
            "Tronco recto y glúteo de la pierna de atrás apretado.",
            "Lleva la cadera hacia delante hasta notar el estiramiento delante del muslo de atrás."),
        e("est_isquios", "Isquiotibiales sentado", listOf(FEMORALES, LUMBAR), false,
            "Siéntate en el suelo con las piernas estiradas al frente.",
            "Con la espalda lo más recta posible, inclínate hacia delante desde la cadera.",
            "Lleva las manos hacia los pies hasta notar tensión detrás de los muslos.",
            "No rebotes: aguanta y respira."),
        e("est_gluteo", "Glúteo: rodilla al pecho", listOf(GLUTEOS, LUMBAR), true,
            "Túmbate boca arriba.",
            "Abraza una rodilla y llévala hacia el pecho (o hacia el hombro contrario para más glúteo).",
            "La otra pierna, estirada en el suelo y relajada."),
        e("est_gemelo", "Gemelo en la pared", listOf(GEMELOS), true,
            "Apoya las manos en una pared o en el poste del rack.",
            "Lleva una pierna atrás, estirada y con el talón en el suelo.",
            "Dobla la rodilla de delante y echa el cuerpo hacia la pared."),
        e("est_aductores", "Aductores: mariposa", listOf(ADUCTORES), false,
            "Siéntate y junta las plantas de los pies, con las rodillas abiertas.",
            "Agárrate los pies y deja caer las rodillas hacia el suelo.",
            "Para más, inclínate un poco adelante con la espalda recta."),
        e("est_pecho", "Pecho en la pared", listOf(PECHO, HOMBROS), true,
            "Apoya la palma y el antebrazo en una pared o en el poste del rack, a la altura del hombro.",
            "Da un paso adelante y gira el cuerpo hacia el lado contrario.",
            "Nota el estiramiento en el pecho y la parte delantera del hombro."),
        e("est_dorsal", "Dorsal agarrado al rack", listOf(DORSALES, ESPALDA_ALTA), false,
            "Agárrate con las dos manos a un poste del rack (o a un mueble firme) a la altura de la cadera.",
            "Camina hacia atrás y lleva la cadera atrás con los brazos estirados.",
            "Deja caer el pecho hasta notar el estiramiento en los costados de la espalda."),
        e("est_nino", "Postura del niño", listOf(DORSALES, LUMBAR), false,
            "De rodillas, siéntate sobre los talones.",
            "Lleva los brazos estirados hacia delante y apoya la frente en el suelo.",
            "Respira despacio y deja que la espalda se relaje."),
        e("est_lumbar", "Lumbar: rodillas al pecho", listOf(LUMBAR), false,
            "Túmbate boca arriba.",
            "Abraza las dos rodillas y llévalas hacia el pecho.",
            "Puedes balancearte suavemente de lado a lado."),
        e("est_hombro", "Hombro cruzado", listOf(HOMBROS, ESPALDA_ALTA), true,
            "Lleva un brazo estirado por delante del pecho hacia el otro lado.",
            "Con la otra mano, empuja el brazo por encima del codo hacia ti.",
            "Mantén el hombro bajo, lejos de la oreja."),
        e("est_triceps", "Tríceps tras la cabeza", listOf(TRICEPS), true,
            "Sube un brazo y dobla el codo para que la mano caiga detrás de la cabeza.",
            "Con la otra mano, empuja suavemente el codo hacia abajo y atrás."),
        e("est_biceps", "Bíceps en la pared", listOf(BICEPS, ANTEBRAZOS), true,
            "Ponte de lado a una pared y apoya la palma detrás de ti, a la altura del hombro, con el brazo estirado.",
            "Gira el cuerpo despacio hacia el lado contrario hasta notar el bíceps."),
        e("est_antebrazo", "Antebrazos", listOf(ANTEBRAZOS), true,
            "Estira un brazo al frente con la palma hacia arriba.",
            "Con la otra mano, tira de los dedos hacia abajo y hacia ti.",
            "Luego gira la palma hacia abajo y tira del dorso de la mano."),
        e("est_cobra", "Cobra (abdomen)", listOf(ABDOMINALES, LUMBAR), false,
            "Túmbate boca abajo con las manos junto a los hombros.",
            "Estira los brazos y sube el pecho dejando la cadera en el suelo.",
            "Mira al frente y relaja los glúteos."),
        e("est_trapecio", "Trapecio y cuello", listOf(TRAPECIO), true,
            "Sentado o de pie, inclina la cabeza hacia un hombro.",
            "Con la mano de ese lado, ayuda suavemente desde encima de la cabeza.",
            "El otro hombro, bajo y relajado."),
    )

    fun buscar(id: String) = todos.firstOrNull { it.id == id }

    /** Tanda variada para cuando no viene de un entrenamiento (unos 6-7 minutos). */
    private val general = listOf("est_cuadriceps", "est_isquios", "est_gluteo", "est_pecho", "est_dorsal", "est_hombro", "est_nino")

    /**
     * Estiramientos para lo que se ha entrenado: primero los músculos principales (por número de series),
     * luego los secundarios, sin repetir y sin pasar de [maxMinutos].
     */
    fun para(sesion: Sesion?, maxMinutos: Int = 6): List<Estiramiento> {
        if (sesion == null || sesion.ejercicios.isEmpty()) return general.mapNotNull(::buscar)
        val peso = mutableMapOf<Musculo, Double>()
        sesion.ejercicios.forEach { x ->
            val ej = Almacen.ejercicio(x.ejercicioId)
            val n = x.series.count { it.hecha }.coerceAtLeast(1).toDouble()
            peso[ej.musculo] = (peso[ej.musculo] ?: 0.0) + n
            ej.secundarios.forEach { peso[it] = (peso[it] ?: 0.0) + n * 0.4 }
        }
        val elegidos = mutableListOf<Estiramiento>()
        var segundos = 0
        for (m in peso.entries.sortedByDescending { it.value }.map { it.key }) {
            if (elegidos.any { m in it.musculos }) continue
            val est = todos.firstOrNull { it.musculos.first() == m && it !in elegidos }
                ?: todos.firstOrNull { m in it.musculos && it !in elegidos } ?: continue
            if (elegidos.size >= 3 && segundos + est.total > maxMinutos * 60) break
            elegidos += est; segundos += est.total
        }
        return elegidos
    }
}
