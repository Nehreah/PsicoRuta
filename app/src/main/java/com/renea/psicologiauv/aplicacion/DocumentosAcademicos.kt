package com.renea.psicologiauv.aplicacion

import android.content.Context
import android.net.Uri
import com.renea.psicologiauv.academico.sira.PropuestaSira
import com.renea.psicologiauv.academico.sira.prepararImportacionSira
import com.renea.psicologiauv.data.AlmacenPdfSiraLocal
import com.renea.psicologiauv.data.Descargas
import com.renea.psicologiauv.data.DocumentoGuardado
import com.renea.psicologiauv.data.ImportadorNotas
import com.renea.psicologiauv.data.ImprimirPDF
import com.renea.psicologiauv.data.Serializador
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class TabuladoTemporal(
    val temporalId: String,
    val propuesta: PropuestaSira?
)

internal class DocumentosAcademicos(
    private val json: Serializador,
    private val lector: ImportadorNotas,
    private val descargas: Descargas,
    private val informe: ImprimirPDF,
    private val almacenPdf: AlmacenPdfSiraLocal? = null,
    private val context: Context? = null
) {
    fun carpetaInicial(): Uri? = descargas.uriInicial()

    suspend fun leerTabulado(uri: Uri, programa: ProgramaM): PropuestaSira? {
        val texto = withContext(Dispatchers.IO) { lector.extraerTexto(uri) }
        return prepararPropuesta(texto, programa)
    }

    suspend fun prepararTabuladoTemporal(uri: Uri, programa: ProgramaM): TabuladoTemporal {
        val pdfLocal = almacenPdf ?: return TabuladoTemporal("", leerTabulado(uri, programa))
        val copia = withContext(Dispatchers.IO) { pdfLocal.copiarATemporal(uri) }
        return try {
            val texto = withContext(Dispatchers.IO) { pdfLocal.leerTextoTemporal(copia.temporalId) }
            val propuesta = prepararPropuesta(texto, programa)
            if (propuesta == null) pdfLocal.descartarTemporal(copia.temporalId)
            TabuladoTemporal(copia.temporalId, propuesta)
        } catch (error: Exception) {
            pdfLocal.descartarTemporal(copia.temporalId)
            throw error
        }
    }

    fun descartarTemporalPdf(temporalId: String) {
        if (temporalId.isNotBlank()) almacenPdf?.descartarTemporal(temporalId)
    }

    suspend fun descargarOriginalSira(referencia: ReferenciaPdfSira): DocumentoGuardado =
        withContext(Dispatchers.IO) {
            val pdfLocal = checkNotNull(almacenPdf) { "Almacenamiento de PDF no disponible." }
            val nombre = nombreSugeridoSira(referencia.importadoEpochMs)
            descargas.escribir(nombre, "application/pdf") { salida ->
                pdfLocal.copiarConfirmadoA(referencia.idArchivo, salida)
            }
        }

    suspend fun exportarOriginalSiraA(referencia: ReferenciaPdfSira, destino: Uri) =
        withContext(Dispatchers.IO) {
            val pdfLocal = checkNotNull(almacenPdf) { "Almacenamiento de PDF no disponible." }
            val resolver = checkNotNull(context?.contentResolver) { "ContentResolver no disponible." }
            val salida = resolver.openOutputStream(destino)
                ?: throw IOException("No se pudo abrir el archivo de destino.")
            salida.use { pdfLocal.copiarConfirmadoA(referencia.idArchivo, it) }
        }

    fun uriVerPdfSira(referencia: ReferenciaPdfSira): Uri? =
        almacenPdf?.uriParaVer(referencia.idArchivo)

    fun nombreSugeridoSira(epochMs: Long): String {
        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(epochMs))
        return "SIRA_$fecha.pdf"
    }

    suspend fun leerRespaldo(uri: Uri): Estudiante =
        withContext(Dispatchers.IO) { json.importarEstudianteDesdeUri(uri) }

    suspend fun exportarRespaldo(estudiante: Estudiante): DocumentoGuardado = withContext(Dispatchers.IO) {
        val datos = json.codificar(estudiante)
        descargas.escribir("estudiante_${estudiante.codigo}.json", "application/json") { it.write(datos) }
    }

    suspend fun generarInforme(programa: ProgramaM): DocumentoGuardado =
        withContext(Dispatchers.IO) { informe.generarYGuardar(programa) }

    private suspend fun prepararPropuesta(texto: String, programa: ProgramaM): PropuestaSira? {
        val (electivas, deporte, ingles) = withContext(Dispatchers.IO) {
            Triple(json.leerElectivasProfesionales(), json.leerDeporteFormativo(), json.leerAsignaturasIngles())
        }
        val constitucion = withContext(Dispatchers.IO) { json.leerAsignaturasConstitucion() }
        return withContext(Dispatchers.Default) {
            prepararImportacionSira(texto, programa, electivas, deporte, ingles, constitucion)
        }
    }
}
