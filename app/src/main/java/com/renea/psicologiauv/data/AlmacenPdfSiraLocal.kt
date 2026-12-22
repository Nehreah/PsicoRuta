package com.renea.psicologiauv.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.renea.psicologiauv.aplicacion.AlmacenPdfSira
import com.renea.psicologiauv.aplicacion.CopiaTemporalPdf
import com.renea.psicologiauv.aplicacion.ReferenciaPdfSira
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

internal class AlmacenPdfSiraLocal(
    private val context: Context,
    private val lector: ImportadorNotas,
    private val ahoraMs: () -> Long = System::currentTimeMillis
) : AlmacenPdfSira {
    private val carpetaTmp = File(context.filesDir, "sira_tmp")
    private val carpetaOriginal = File(context.filesDir, "sira_original")

    fun copiarATemporal(uri: Uri): CopiaTemporalPdf {
        asegurarDirectorio(carpetaTmp)
        val temporalId = UUID.randomUUID().toString()
        val destino = archivoTemporal(temporalId)
        try {
            val entrada = context.contentResolver.openInputStream(uri)
                ?: throw IOException("No se pudo abrir el PDF seleccionado.")
            var totalBytes = 0L
            val cabecera = ByteArray(5)
            var leidosCabecera = 0
            entrada.use { input ->
                destino.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val leidos = input.read(buffer)
                        if (leidos <= 0) break
                        if (leidosCabecera < cabecera.size) {
                            val copiar = minOf(leidos, cabecera.size - leidosCabecera)
                            System.arraycopy(buffer, 0, cabecera, leidosCabecera, copiar)
                            leidosCabecera += copiar
                        }
                        output.write(buffer, 0, leidos)
                        totalBytes += leidos
                    }
                    output.fd.sync()
                }
            }
            if (totalBytes <= 0L || leidosCabecera < 5 || String(cabecera, Charsets.US_ASCII) != "%PDF-") {
                throw IOException("El archivo seleccionado no es un PDF válido.")
            }
            return CopiaTemporalPdf(temporalId, totalBytes)
        } catch (error: Exception) {
            runCatching { destino.delete() }
            throw error
        }
    }

    override fun leerTextoTemporal(temporalId: String): String {
        val archivo = archivoTemporal(temporalId)
        if (!archivo.isFile) throw IOException("La copia temporal del PDF ya no está disponible.")
        return lector.extraerTexto(archivo)
    }

    override fun confirmarTemporal(temporalId: String, periodo: String?): ReferenciaPdfSira {
        asegurarDirectorio(carpetaOriginal)
        val temporal = archivoTemporal(temporalId)
        if (!temporal.isFile) throw IOException("No se encontró el PDF temporal para confirmar.")
        val nuevoId = UUID.randomUUID().toString()
        val definitivo = archivoConfirmado(nuevoId)
        if (!temporal.renameTo(definitivo)) {
            temporal.inputStream().use { input ->
                definitivo.outputStream().use { output ->
                    input.copyTo(output)
                    output.fd.sync()
                }
            }
            runCatching { temporal.delete() }
        }
        return ReferenciaPdfSira(
            idArchivo = nuevoId,
            tamanoBytes = definitivo.length(),
            importadoEpochMs = ahoraMs(),
            periodo = periodo
        )
    }

    override fun descartarTemporal(temporalId: String) {
        runCatching { archivoTemporal(temporalId).delete() }
    }

    override fun eliminarConfirmado(idArchivo: String) {
        runCatching { archivoConfirmado(idArchivo).delete() }
    }

    override fun existeConfirmado(idArchivo: String): Boolean =
        archivoConfirmado(idArchivo).isFile

    override fun copiarConfirmadoA(idArchivo: String, salida: OutputStream) {
        val archivo = archivoConfirmado(idArchivo)
        if (!archivo.isFile) throw IOException("No se encontró la copia local del PDF.")
        archivo.inputStream().use { it.copyTo(salida) }
    }

    fun uriParaVer(idArchivo: String): Uri {
        val archivo = archivoConfirmado(idArchivo)
        if (!archivo.isFile) throw IOException("No se encontró la copia local del PDF.")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    }

    override fun limpiarHuerfanos(idReferenciado: String?) {
        runCatching {
            carpetaTmp.listFiles()?.forEach { it.delete() }
        }.onFailure { Log.w("PsicoRuta", "No se pudieron limpiar temporales de SIRA", it) }
        runCatching {
            val esperado = idReferenciado?.let { "$it.pdf" }
            carpetaOriginal.listFiles()?.forEach { archivo ->
                if (archivo.name != esperado) archivo.delete()
            }
        }.onFailure { Log.w("PsicoRuta", "No se pudieron limpiar copias huérfanas de SIRA", it) }
    }

    private fun archivoTemporal(temporalId: String) = File(carpetaTmp, "$temporalId.pdf")

    private fun archivoConfirmado(idArchivo: String) = File(carpetaOriginal, "$idArchivo.pdf")

    private fun asegurarDirectorio(dir: File) {
        if (!dir.isDirectory && !dir.mkdirs()) {
            throw IOException("No se pudo preparar la carpeta privada de SIRA.")
        }
    }
}
