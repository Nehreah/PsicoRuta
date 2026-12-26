package com.renea.psicologiauv.mapa

import android.app.job.*
import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.graphics.BitmapFactory
import java.io.File
import java.io.InputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import android.database.sqlite.SQLiteDatabase

internal data class EstadoMapa(
    val archivo: File? = null, val ocupado: Boolean = false, val mensaje: String = "",
    val activo: Boolean = false, val automatico: Boolean = true
)

internal object MapasLocales {
    private const val ID = 75432
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val bloqueo = Mutex()
    val estado = MutableStateFlow(EstadoMapa())
    private fun prefs(c: Context) = c.getSharedPreferences("cartografia",Context.MODE_PRIVATE)
    private fun destino(c: Context) = File(c.filesDir, Paquete.NOMBRE)
    private fun scheduler(c: Context) = c.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
    private fun programar(c: Context) {
        val gestor = scheduler(c)
        if (gestor.getPendingJob(ID) == null) {
            gestor.schedule(JobInfo.Builder(ID, ComponentName(c,DescargaMapa::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
                .setBackoffCriteria(15*60000L, JobInfo.BACKOFF_POLICY_EXPONENTIAL).build())
        }
    }

    private fun integrado(c: Context) =
        runCatching { c.assets.list("")?.contains(Paquete.NOMBRE) == true }.getOrDefault(false)

    fun iniciar(c: Context) {
        alcance.launch {
            bloqueo.withLock {
                val p = prefs(c)
                val f = destino(c)
                val auto = p.getBoolean("auto",true)
                val incluido = integrado(c)
                var correcto = runCatching { Paquete.valido(f).also { if (it) comprobar(f) } }.getOrDefault(false)
                if (incluido && auto && !correcto) {
                    correcto = runCatching {
                        c.assets.open(Paquete.NOMBRE).use { Paquete.instalar(f,it,::comprobar) {} }
                    }.isSuccess
                }
                estado.value = EstadoMapa(f.takeIf { correcto }, activo=p.getBoolean("activo",false),
                    automatico=auto, mensaje=if (!correcto && f.exists()) "Paquete dañado. Se usa el mapa básico." else "")
                if (!incluido && !correcto && auto && System.currentTimeMillis() >= p.getLong("siguiente",0))
                    runCatching { programar(c) }
            }
        }
    }

    fun activar(c: Context, valor: Boolean) {
        prefs(c).edit().putBoolean("activo",valor).apply()
        estado.value = estado.value.copy(activo=valor)
    }

    fun automatico(c: Context, valor: Boolean) {
        prefs(c).edit().putBoolean("auto",valor).apply()
        estado.value = estado.value.copy(automatico=valor)
        if (valor && estado.value.archivo == null) {
            prefs(c).edit().remove("siguiente").apply()
            iniciar(c)
        }
        else scheduler(c).cancel(ID)
    }

    fun borrar(c: Context) {
        automatico(c,false)
        alcance.launch {
            bloqueo.withLock {
                val f = destino(c)
                if (!f.exists() || f.delete()) estado.value = EstadoMapa(automatico=false)
                else estado.value = estado.value.copy(mensaje="No se pudo eliminar el mapa.")
            }
        }
    }

    private fun comprobar(f: File) {
        SQLiteDatabase.openDatabase(f.absolutePath, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery("SELECT count(*) FROM tiles WHERE zoom_level BETWEEN 15 AND 19", null).use {
                require(it.moveToFirst() && it.getInt(0) == 499)
            }
            db.rawQuery("SELECT tile_data FROM tiles WHERE zoom_level=17 LIMIT 1", null).use {
                require(it.moveToFirst())
                val bytes = it.getBlob(0)
                val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
                require(o.outWidth == 256 && o.outHeight == 256)
            }
        }
    }

    fun importar(c: Context, uri: Uri) {
        alcance.launch { transferir(c,uri,false) }
    }
    fun descargar(c: Context) {
        alcance.launch { transferir(c,null,false) }
    }

    suspend fun transferir(c: Context, uri: Uri?, fondo: Boolean): Boolean = bloqueo.withLock {
        val p = prefs(c)
        val f = destino(c)
        if (fondo && (!p.getBoolean("auto",true) || estado.value.archivo != null))
            return@withLock true
        estado.value = estado.value.copy(ocupado=true,mensaje="")
        var conexion: HttpsURLConnection? = null
        try {
            val trabajo = currentCoroutineContext()
            require(c.filesDir.usableSpace > Paquete.TAMANO + 524288)
            val entrada: InputStream = if (uri == null && integrado(c)) {
                c.assets.open(Paquete.NOMBRE)
            } else if (uri != null) {
                require(uri.scheme == "content")
                requireNotNull(c.contentResolver.openInputStream(uri))
            } else {
                val con = URL(Paquete.URL_MAPA).openConnection() as HttpsURLConnection
                conexion = con
                con.connectTimeout = 12000
                con.readTimeout = 20000
                con.instanceFollowRedirects = false
                con.useCaches = false
                require(con.responseCode == 200)
                con.inputStream
            }
            entrada.use { Paquete.instalar(f,it,::comprobar) { trabajo.ensureActive() } }
            val mostrar = !fondo || p.getBoolean("activo",false)
            p.edit().putBoolean("activo",mostrar).remove("siguiente").apply()
            estado.value = EstadoMapa(f,activo=mostrar,automatico=p.getBoolean("auto",true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            if (fondo) p.edit().putLong("siguiente",System.currentTimeMillis()+86400000L).apply()
            estado.value = estado.value.copy(mensaje=if (uri != null)
                "Elige el archivo original ${Paquete.NOMBRE} y comprueba el espacio libre."
                else "Descarga no disponible. Puedes importar el archivo local.")
            false
        } finally {
            conexion?.disconnect()
            estado.value = estado.value.copy(ocupado=false)
        }
    }
}

class DescargaMapa : JobService() {
    private var tarea: Job? = null
    override fun onStartJob(params: JobParameters): Boolean {
        tarea = CoroutineScope(Dispatchers.Main).launch {
            withContext(Dispatchers.IO) { MapasLocales.transferir(applicationContext,null,true) }
            jobFinished(params,false)
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean {
        tarea?.cancel()
        return true
    }
}
