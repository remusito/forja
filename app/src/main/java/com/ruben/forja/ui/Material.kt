package com.ruben.forja.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.*

fun iconoHerramienta(h: Herramienta): ImageVector = when (h) {
    Herramienta.RACK -> Icons.Rounded.ViewColumn
    Herramienta.SMITH -> Icons.Rounded.ViewWeek
    Herramienta.BARRA -> Icons.Rounded.HorizontalRule
    Herramienta.BARRA_Z -> Icons.Rounded.Waves
    Herramienta.BANCO -> Icons.Rounded.AirlineSeatFlat
    Herramienta.BANCO_INCLINABLE -> Icons.Rounded.AirlineSeatReclineNormal
    Herramienta.BANCO_SCOTT -> Icons.Rounded.Chair
    Herramienta.SILLA_ROMANA -> Icons.Rounded.AirlineSeatLegroomReduced
    Herramienta.MANCUERNAS, Herramienta.KETTLEBELL -> Icons.Rounded.FitnessCenter
    Herramienta.DOMINADAS -> Icons.Rounded.SportsGymnastics
    Herramienta.PARALELAS -> Icons.Rounded.AccessibilityNew
    Herramienta.TRX -> Icons.Rounded.Link
    Herramienta.CUERDAS -> Icons.Rounded.Timeline
    Herramienta.BANDAS -> Icons.Rounded.Gesture
    Herramienta.POLEA -> Icons.Rounded.Cable
    Herramienta.POLEA_DOBLE -> Icons.Rounded.Hub
    Herramienta.MAQUINAS -> Icons.Rounded.PrecisionManufacturing
    Herramienta.RUEDA -> Icons.Rounded.TripOrigin
}

fun iconoSitio(t: TipoSitio): ImageVector = when (t) {
    TipoSitio.SIN_MATERIAL -> Icons.Rounded.Home
    TipoSitio.CASA -> Icons.Rounded.FitnessCenter
    TipoSitio.CALISTENIA -> Icons.Rounded.SportsGymnastics
    TipoSitio.GIMNASIO -> Icons.Rounded.Apartment
}

private fun colorSitio(t: TipoSitio): Color = when (t) {
    TipoSitio.SIN_MATERIAL -> Color(0xFF3DDC84)
    TipoSitio.CASA -> Color(0xFF4F8DFF)
    TipoSitio.CALISTENIA -> Color(0xFFFFC53D)
    TipoSitio.GIMNASIO -> C.acento
}

/** Paso 1: cuatro tarjetas grandes con el tipo de sitio. */
@Composable
fun TarjetasSitio(elegido: TipoSitio?, onElegir: (TipoSitio) -> Unit) {
    TipoSitio.entries.chunked(2).forEach { fila ->
        Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            fila.forEach { t ->
                val si = t == elegido
                Column(
                    Modifier.weight(1f).height(170.dp).clip(RoundedCornerShape(18.dp))
                        .background(if (si) colorSitio(t).copy(alpha = 0.18f) else C.superficie)
                        .then(if (si) Modifier.border(2.dp, colorSitio(t), RoundedCornerShape(18.dp)) else Modifier)
                        .clickable { onElegir(t) }.padding(14.dp),
                ) {
                    Text(t.nombre, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 21.sp)
                    Text(t.descripcion, color = C.tenue, fontSize = 12.sp, lineHeight = 15.sp)
                    Spacer(Modifier.weight(1f))
                    Icon(iconoSitio(t), null, tint = colorSitio(t), modifier = Modifier.size(54.dp).align(Alignment.End))
                }
            }
        }
    }
}

/** Paso 2: todo el material por categorías; la casilla de la categoría marca o desmarca el grupo entero. */
@Composable
fun ListaMaterial(tengo: Set<Herramienta>, onCambio: (Set<Herramienta>) -> Unit) {
    Categoria.entries.forEach { cat ->
        val deCat = Herramienta.entries.filter { it.categoria == cat }
        val todas = tengo.containsAll(deCat)
        Row(
            Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp).clip(RoundedCornerShape(10.dp))
                .clickable { onCambio(if (todas) tengo - deCat.toSet() else tengo + deCat) }.padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(cat.nombre, fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.weight(1f))
            Marca(todas, parcial = !todas && deCat.any { it in tengo })
        }
        deCat.forEach { h ->
            val si = h in tengo
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (si) C.superficie2 else C.superficie)
                    .clickable { onCambio(if (si) tengo - h else tengo + h) }.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(if (si) C.acento.copy(alpha = 0.2f) else C.fondo), contentAlignment = Alignment.Center) {
                    Icon(iconoHerramienta(h), null, tint = if (si) C.acento else C.tenue, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(h.nombre, fontWeight = FontWeight.SemiBold, color = if (si) C.texto else C.tenue)
                    Text(h.descripcion, color = C.tenue, fontSize = 12.sp)
                }
                Marca(si)
            }
        }
    }
}

@Composable
private fun Marca(si: Boolean, parcial: Boolean = false) {
    Box(
        Modifier.size(26.dp).clip(CircleShape)
            .background(if (si) C.acento else Color.Transparent)
            .border(2.dp, if (si || parcial) C.acento else C.tenue.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (si) Icon(Icons.Rounded.Check, null, tint = Color.Black, modifier = Modifier.size(16.dp))
        else if (parcial) Box(Modifier.size(10.dp, 2.dp).background(C.acento))
    }
}

/** Zonas del cuerpo para la tabla, agrupando músculos. */
enum class Zona(val nombre: String, val musculos: Set<Musculo>) {
    PIERNAS("Piernas", setOf(Musculo.CUADRICEPS, Musculo.FEMORALES, Musculo.GLUTEOS, Musculo.GEMELOS, Musculo.ADUCTORES)),
    PECHO("Pecho", setOf(Musculo.PECHO)),
    ESPALDA("Espalda", setOf(Musculo.DORSALES, Musculo.ESPALDA_ALTA, Musculo.LUMBAR, Musculo.TRAPECIO)),
    HOMBROS("Hombros", setOf(Musculo.HOMBROS)),
    BRAZOS("Brazos", setOf(Musculo.BICEPS, Musculo.TRICEPS, Musculo.ANTEBRAZOS)),
    ABDOMEN("Abdomen", setOf(Musculo.ABDOMINALES)),
}

/** Atajos por tipo de sitio y la lista completa, para la pantalla "Mi material". */
@Composable
fun SelectorMaterial(tengo: Set<Herramienta>, onCambio: (Set<Herramienta>) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(TipoSitio.entries) { t ->
            FilterChip(Requisitos.sitio(tengo) == t, { onCambio(t.material) }, { Text(t.nombre) },
                leadingIcon = { Icon(iconoSitio(t), null, Modifier.size(18.dp)) })
        }
    }
    ListaMaterial(tengo, onCambio)
}

/** Chips con el material de una forma de hacer el ejercicio; marca en rojo lo que falta. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChipsMaterial(opcion: Set<Herramienta>, tengo: Set<Herramienta>?) {
    if (opcion.isEmpty()) { Etiqueta("Sin material", C.verde); return }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        opcion.sortedBy { it.ordinal }.forEach { h ->
            val falta = tengo != null && h !in tengo
            Etiqueta((if (falta) "✗ " else "") + h.nombre, if (falta) C.rojo else C.tenue)
        }
    }
}

private const val GUIA_RACK =
    "El rack sirve para coger y dejar la barra a la altura buena sin levantarla del suelo, y para entrenar solo con seguridad.\n\n" +
        "• Ganchos: donde apoyas la barra antes y después de la serie. Para sentadilla, a la altura de la parte alta del pecho; para banca, al alcance de tus brazos tumbado.\n" +
        "• Seguros (las barras largas de los lados): ponlos un poco por debajo del punto más bajo del ejercicio. Si no puedes con la última repetición, bajas y dejas la barra en ellos.\n" +
        "• La barra de arriba sirve para dominadas, colgarte y elevaciones de piernas.\n" +
        "• Las esquinas de la base sirven para el remo en T y el press landmine.\n\n" +
        "En cada ejercicio del rack verás dónde poner los ganchos y los seguros."

@Composable
fun PantallaMaterial() {
    val aj = Almacen.estado.ajustes
    val tengo = aj.herramientas
    var vista by remember { mutableIntStateOf(0) }
    var zona by remember { mutableStateOf(Zona.PIERNAS) }
    var editar by remember { mutableStateOf(tengo.isEmpty() || tengo.containsAll(Herramienta.entries)) }
    val todos = Almacen.todos()

    Scaffold(containerColor = C.fondo, topBar = { Barra("Mi material", { Nav.atras() }) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            item {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Lo que tengo", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(
                                if (tengo.isEmpty()) "Sin material" else tengo.sortedBy { it.ordinal }.joinToString(", ") { it.nombre },
                                color = C.tenue, fontSize = 13.sp,
                            )
                        }
                        TextButton({ editar = !editar }) { Text(if (editar) "Listo" else "Cambiar") }
                    }
                }
                if (editar) {
                    Spacer(Modifier.height(10.dp))
                    SelectorMaterial(tengo) { nuevo -> Almacen.ajustes { it.copy(herramientas = nuevo) } }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Opcion("Por zona", vista == 0, Modifier.weight(1f)) { vista = 0 }
                    Opcion("Por material", vista == 1, Modifier.weight(1f)) { vista = 1 }
                }
            }

            if (vista == 0) {
                item {
                    LazyRow(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(Zona.entries) { z -> FilterChip(zona == z, { zona = z }, { Text(z.nombre) }) }
                    }
                }
                val deZona = todos.filter { it.musculo in zona.musculos }
                val puedo = deZona.filter { Requisitos.puede(it, tengo) }.sortedBy { it.musculo.ordinal }
                val noPuedo = deZona.filterNot { Requisitos.puede(it, tengo) }
                item { Seccion("Puedes hacer ${puedo.size} ejercicios de ${zona.nombre.lowercase()}") }
                if (puedo.isEmpty()) item { Vacio("Con tu material no hay ejercicios de esta zona. Mira abajo qué te haría falta.") }
                items(puedo, key = { "si_" + it.id }) { ej -> FilaMaterial(ej, Requisitos.mejorOpcion(ej, tengo), null) }
                if (noPuedo.isNotEmpty()) {
                    item { Seccion("Te falta material para") }
                    items(noPuedo, key = { "no_" + it.id }) { ej -> FilaMaterial(ej, Requisitos.mejorOpcion(ej, tengo), tengo) }
                }
            } else {
                if (Herramienta.RACK in tengo) item {
                    Spacer(Modifier.height(12.dp))
                    Tarjeta {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ViewColumn, null, tint = C.acento)
                            Spacer(Modifier.width(8.dp))
                            Text("Cómo se usa el rack", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(GUIA_RACK, fontSize = 14.sp)
                    }
                }
                val conAlgo = Herramienta.entries.filter { it in tengo }
                if (conAlgo.isEmpty()) item { Vacio("Marca arriba el material que tienes.") }
                conAlgo.forEach { h ->
                    val ejs = todos.filter { Requisitos.puede(it, tengo) && h in Requisitos.mejorOpcion(it, tengo) }
                    item(key = "h_" + h.name) {
                        Seccion("${h.nombre} · ${ejs.size}")
                        if (ejs.isEmpty()) Text("Con lo que tienes aún no hay ejercicios que lo usen.", color = C.tenue, fontSize = 13.sp)
                    }
                    items(ejs, key = { h.name + it.id }) { ej -> FilaMaterial(ej, Requisitos.mejorOpcion(ej, tengo), null) }
                }
                item {
                    val libres = todos.filter { Requisitos.puede(it, tengo) && Requisitos.mejorOpcion(it, tengo).isEmpty() }
                    Seccion("Sin material · ${libres.size}")
                    libres.forEach { ej -> FilaMaterial(ej, emptySet(), null) }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun FilaMaterial(ej: Ejercicio, opcion: Set<Herramienta>, tengo: Set<Herramienta>?) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { Nav.ir(Pantalla.Ejercicio(ej.id)) }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconoEjercicio(ej.nombre, ej.musculo)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(ej.nombre, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(ej.musculo.nombre, color = colorMusculo(ej.musculo), fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            ChipsMaterial(opcion, tengo)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = C.tenue)
    }
}

/** Sección "Cómo se hace" de la ficha del ejercicio. */
@Composable
fun ComoSeHace(ej: Ejercicio) {
    val ctx = LocalContext.current
    val tengo = Almacen.estado.ajustes.herramientas
    val opciones = Requisitos.opciones(ej)
    val tec = Tecnicas.de(ej.id)

    Seccion("Qué necesitas")
    Tarjeta {
        if (opciones.any { it.isEmpty() } && opciones.size == 1) {
            Text("No necesitas material.", fontWeight = FontWeight.SemiBold, color = C.verde)
        } else {
            val puedo = Requisitos.puede(ej, tengo)
            Text(
                if (puedo) "Puedes hacerlo con tu material" else "Te falta material",
                fontWeight = FontWeight.SemiBold, color = if (puedo) C.verde else C.rojo,
            )
            opciones.forEachIndexed { i, o ->
                Spacer(Modifier.height(8.dp))
                if (opciones.size > 1) Text(if (i == 0) "Con:" else "O con:", color = C.tenue, fontSize = 12.sp)
                ChipsMaterial(o, tengo)
            }
        }
    }

    if (tec != null) {
        Seccion("Cómo se hace")
        if (Animaciones.de(ej.id) != null) {
            Tarjeta(Modifier.padding(bottom = 8.dp)) { MunecoEjercicio(ej.id) }
        }
        if (tec.rack != null) {
            Tarjeta(Modifier.padding(bottom = 8.dp)) {
                Row {
                    Icon(Icons.Rounded.ViewColumn, null, tint = C.acento)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Preparación", fontWeight = FontWeight.Bold, color = C.acento)
                        Text(tec.rack, fontSize = 14.sp)
                    }
                }
            }
        }
        Tarjeta {
            tec.pasos.forEachIndexed { i, p ->
                Row(Modifier.padding(vertical = 5.dp)) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(C.acento), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(p, fontSize = 14.sp, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row {
                Icon(Icons.Rounded.Warning, null, tint = C.rojo, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Evita: " + tec.evita, fontSize = 14.sp, color = C.tenue)
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        fun abrir(url: String) = runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        val q = Uri.encode("${ej.nombre} técnica correcta")
        OutlinedButton({ abrir("https://www.youtube.com/results?search_query=$q") }, Modifier.weight(1f)) {
            Icon(Icons.Rounded.PlayCircle, null); Spacer(Modifier.width(6.dp)); Text("Ver vídeos")
        }
        OutlinedButton({ abrir("https://www.google.com/search?tbm=isch&q=" + Uri.encode("${ej.nombre} ejercicio")) }, Modifier.weight(1f)) {
            Icon(Icons.Rounded.Image, null); Spacer(Modifier.width(6.dp)); Text("Ver imágenes")
        }
    }
}
