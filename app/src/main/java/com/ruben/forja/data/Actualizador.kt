package com.ruben.forja.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import com.ruben.forja.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Busca la última versión publicada en GitHub Releases, la descarga y abre el instalador de Android. */
object Actualizador {
    const val REPO = "remusito/forja"
    private const val CADA = 6L * 3600 * 1000

    data class Version(val nombre: String, val notas: String, val url: String)

    var disponible by mutableStateOf<Version?>(null)
    var progreso by mutableStateOf<Float?>(null)
    var error by mutableStateOf<String?>(null)
    var mostrar by mutableStateOf(false)

    val actual: String get() = BuildConfig.VERSION_NAME

    fun esMayor(a: String, b: String): Boolean {
        val x = a.split('.').map { it.toIntOrNull() ?: 0 }
        val y = b.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(x.size, y.size)) {
            val d = x.getOrElse(i) { 0 } - y.getOrElse(i) { 0 }
            if (d != 0) return d > 0
        }
        return false
    }

    /** Comprobación automática al abrir la app, como mucho cada 6 horas. */
    suspend fun comprobarSiToca(ctx: Context) {
        val prefs = ctx.getSharedPreferences("actualizador", Context.MODE_PRIVATE)
        val ultima = prefs.getLong("ultima", 0)
        if (System.currentTimeMillis() - ultima < CADA) return
        val v = runCatching { buscar() }.getOrNull() ?: return
        prefs.edit().putLong("ultima", System.currentTimeMillis()).apply()
        if (v.nombre != prefs.getString("ignorada", null)) { disponible = v; mostrar = true }
    }

    fun ignorar(ctx: Context) {
        disponible?.let { ctx.getSharedPreferences("actualizador", Context.MODE_PRIVATE).edit().putString("ignorada", it.nombre).apply() }
        mostrar = false
    }

    /** Devuelve la versión nueva o null si ya tienes la última. Lanza excepción si no hay conexión. */
    suspend fun buscar(): Version? = withContext(Dispatchers.IO) {
        val c = URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection
        c.connectTimeout = 10000; c.readTimeout = 10000
        c.setRequestProperty("Accept", "application/vnd.github+json")
        try {
            if (c.responseCode == 404) return@withContext null
            if (c.responseCode != 200) error("GitHub respondió ${c.responseCode}")
            val o = JSONObject(c.inputStream.bufferedReader().readText())
            val nombre = o.getString("tag_name").removePrefix("v")
            val assets = o.optJSONArray("assets")
            val apk = (0 until (assets?.length() ?: 0)).map { assets!!.getJSONObject(it) }
                .firstOrNull { it.getString("name").endsWith(".apk") }?.getString("browser_download_url")
            if (apk != null && esMayor(nombre, actual)) Version(nombre, o.optString("body"), apk) else null
        } finally { c.disconnect() }
    }

    suspend fun descargarEInstalar(ctx: Context) {
        val v = disponible ?: return
        error = null; progreso = 0f
        try {
            val f = withContext(Dispatchers.IO) {
                val dir = File(ctx.cacheDir, "actualizaciones").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
                val destino = File(dir, "Forja-${v.nombre}.apk")
                var url = URL(v.url)
                var c: HttpURLConnection
                // GitHub redirige a otro dominio: seguir las redirecciones a mano
                while (true) {
                    c = url.openConnection() as HttpURLConnection
                    c.instanceFollowRedirects = false
                    c.connectTimeout = 15000; c.readTimeout = 30000
                    if (c.responseCode in 300..399) { url = URL(url, c.getHeaderField("Location")); c.disconnect(); continue }
                    break
                }
                if (c.responseCode != 200) error("Descarga fallida (${c.responseCode})")
                val total = c.contentLengthLong
                c.inputStream.use { ent ->
                    destino.outputStream().use { sal ->
                        val buf = ByteArray(64 * 1024); var leido = 0L
                        while (true) {
                            val n = ent.read(buf); if (n < 0) break
                            sal.write(buf, 0, n); leido += n
                            if (total > 0) progreso = leido / total.toFloat()
                        }
                    }
                }
                c.disconnect()
                destino
            }
            progreso = null
            instalar(ctx, f)
        } catch (e: Exception) {
            progreso = null
            error = "No se pudo descargar: ${e.message}"
        }
    }

    private fun instalar(ctx: Context, f: File) {
        if (Build.VERSION.SDK_INT >= 26 && !ctx.packageManager.canRequestPackageInstalls()) {
            error = "Permite a Forja instalar apps y vuelve a pulsar Actualizar."
            ctx.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${ctx.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return
        }
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.archivos", f)
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
