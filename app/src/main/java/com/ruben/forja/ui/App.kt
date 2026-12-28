package com.ruben.forja.ui

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruben.forja.data.Almacen
import com.ruben.forja.data.Calc
import com.ruben.forja.data.Musculo
import com.ruben.forja.data.Sexo
import kotlinx.coroutines.delay

sealed interface Destino {
    data object Sesion : Destino
    data class Reemplazar(val indice: Int) : Destino
    data class Dia(val planId: Long, val dia: Int) : Destino
}

sealed interface Pantalla {
    data object Sesion : Pantalla
    data object Resumen : Pantalla
    data class Ejercicio(val id: String) : Pantalla
    data class Plan(val id: Long) : Pantalla
    data class Selector(val destino: Destino) : Pantalla
    data class DetalleSesion(val id: Long) : Pantalla
    data class Musculo(val m: com.ruben.forja.data.Musculo) : Pantalla
    data object Ajustes : Pantalla
    data object Peso : Pantalla
    data object Plantillas : Pantalla
    data object Historial : Pantalla
    data object Material : Pantalla
    data class Estiramientos(val sesionId: Long?) : Pantalla
}

enum class Pestana(val titulo: String, val icono: ImageVector) {
    INICIO("Inicio", Icons.Rounded.Home),
    ENTRENAR("Entrenar", Icons.Rounded.FitnessCenter),
    BIBLIOTECA("Ejercicios", Icons.AutoMirrored.Rounded.MenuBook),
    RANGOS("Rangos", Icons.Rounded.EmojiEvents),
    PERFIL("Perfil", Icons.Rounded.Person),
}

object Nav {
    val pila = mutableStateListOf<Pantalla>()
    var pestana by mutableStateOf(Pestana.INICIO)
    fun ir(p: Pantalla) { pila.add(p) }
    fun atras() { if (pila.isNotEmpty()) pila.removeAt(pila.lastIndex) }
    fun reemplazar(p: Pantalla) { atras(); ir(p) }
}

@Composable
fun App() {
    val estado = Almacen.estado
    AvisoFinDescanso()
    AvisoActualizacion()

    if (!estado.ajustes.bienvenidaVista || !estado.ajustes.datosCompletos) {
        Bienvenida()
        return
    }

    BackHandler(enabled = Nav.pila.isNotEmpty()) { Nav.atras() }
    val arriba = Nav.pila.lastOrNull()

    Surface(Modifier.fillMaxSize(), color = C.fondo) {
        when (arriba) {
            null -> Pestanas()
            Pantalla.Sesion -> PantallaSesion()
            Pantalla.Resumen -> PantallaResumen()
            is Pantalla.Ejercicio -> PantallaEjercicio(arriba.id)
            is Pantalla.Plan -> PantallaPlan(arriba.id)
            is Pantalla.Selector -> PantallaSelector(arriba.destino)
            is Pantalla.DetalleSesion -> PantallaDetalleSesion(arriba.id)
            is Pantalla.Musculo -> PantallaMusculo(arriba.m)
            Pantalla.Ajustes -> PantallaAjustes()
            Pantalla.Peso -> PantallaPeso()
            Pantalla.Material -> PantallaMaterial()
            is Pantalla.Estiramientos -> PantallaEstiramientos(arriba.sesionId)
            Pantalla.Plantillas -> PantallaPlantillas()
            Pantalla.Historial -> PantallaHistorial()
        }
    }
}

@Composable
private fun Pestanas() {
    Scaffold(
        containerColor = C.fondo,
        bottomBar = {
            Column {
                if (Almacen.estado.activa != null) BarraSesionActiva()
                NavigationBar(containerColor = C.fondo, tonalElevation = 0.dp) {
                    Pestana.entries.forEach { p ->
                        NavigationBarItem(
                            selected = Nav.pestana == p,
                            onClick = { Nav.pestana = p },
                            icon = { Icon(p.icono, p.titulo) },
                            label = { Text(p.titulo, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Black, indicatorColor = C.acento,
                                selectedTextColor = C.texto, unselectedIconColor = C.tenue, unselectedTextColor = C.tenue,
                            ),
                        )
                    }
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad)) {
            when (Nav.pestana) {
                Pestana.INICIO -> PestanaInicio()
                Pestana.ENTRENAR -> PestanaEntrenar()
                Pestana.BIBLIOTECA -> PestanaBiblioteca()
                Pestana.RANGOS -> PestanaRangos()
                Pestana.PERFIL -> PestanaPerfil()
            }
        }
    }
}

@Composable
fun reloj(intervalo: Long = 1000): Long {
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(intervalo) { while (true) { ahora = System.currentTimeMillis(); delay(intervalo) } }
    return ahora
}

/** Barra fija encima de las pestañas mientras hay un entrenamiento empezado. */
@Composable
private fun BarraSesionActiva() {
    val s = Almacen.estado.activa ?: return
    val ahora = reloj()
    val fin = Almacen.descansoFin
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).clip(RoundedCornerShape(16.dp))
            .background(C.superficie2).clickable { Nav.ir(Pantalla.Sesion) }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(C.acento))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(s.nombre, fontWeight = FontWeight.Bold, maxLines = 1)
            val hechas = s.ejercicios.sumOf { e -> e.series.count { it.hecha } }
            val total = s.ejercicios.sumOf { it.series.size }
            Text("$hechas/$total series", color = C.tenue, fontSize = 12.sp)
        }
        if (fin != null && fin > ahora) {
            Icon(Icons.Rounded.Timer, null, tint = C.acento, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(Calc.formatoDuracion(fin - ahora), color = C.acento, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(12.dp))
        }
        Text(Calc.formatoDuracion(ahora - s.inicio), fontWeight = FontWeight.Bold)
        Icon(Icons.Rounded.ExpandLess, null, tint = C.tenue)
    }
}

/** Vibra y pita cuando termina el descanso, esté donde esté el usuario dentro de la app. */
@Composable
private fun AvisoFinDescanso() {
    val ctx = LocalContext.current
    val fin = Almacen.descansoFin
    LaunchedEffect(fin) {
        if (fin == null) return@LaunchedEffect
        val espera = fin - System.currentTimeMillis()
        if (espera > 0) delay(espera)
        if (Almacen.descansoFin != fin) return@LaunchedEffect
        Almacen.descansoFin = null
        avisar(ctx, corto = false)
    }
}

/** Vibración y pitido según los ajustes; [corto] para avisos suaves (empieza a contar). */
suspend fun avisar(ctx: android.content.Context, corto: Boolean) {
    val aj = Almacen.estado.ajustes
    if (aj.vibrar) runCatching {
        val vib: Vibrator = if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(VibratorManager::class.java).defaultVibrator
        else @Suppress("DEPRECATION") ctx.getSystemService(Vibrator::class.java)
        vib.vibrate(if (corto) VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE)
        else VibrationEffect.createWaveform(longArrayOf(0, 250, 120, 250), -1))
    }
    if (aj.sonido) runCatching {
        val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
        try {
            tg.startTone(if (corto) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_BEEP2, if (corto) 150 else 400)
            delay(600)
        } finally { tg.release() }
    }
}

@Composable
fun Opcion(texto: String, elegida: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(14.dp))
            .background(if (elegida) C.acento.copy(alpha = 0.18f) else C.superficie)
            .clickable(onClick = onClick).padding(vertical = 16.dp, horizontal = 18.dp),
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = if (elegida) C.acento else C.texto)
    }
}

fun nombreMusculos(ms: Collection<Musculo>) = ms.joinToString(", ") { it.nombre }
