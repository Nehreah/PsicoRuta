package com.renea.psicologiauv.aplicacion

import android.net.Uri
import com.renea.psicologiauv.academico.sira.PropuestaSira
import com.renea.psicologiauv.academico.sira.prepararImportacionSira
import com.renea.psicologiauv.data.Descargas
import com.renea.psicologiauv.data.DocumentoGuardado
import com.renea.psicologiauv.data.ImportadorNotas
import com.renea.psicologiauv.data.ImprimirPDF
import com.renea.psicologiauv.data.Serializador
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class DocumentosAcademicos(
    private val json: Serializador,
    private val lector: ImportadorNotas,
    private val descargas: Descargas,
    private val informe: ImprimirPDF
) {
    fun carpetaInicial(): Uri? = descargas.uriInicial()

    suspend fun leerTabulado(uri: Uri, programa: ProgramaM): PropuestaSira? {
        val texto = withContext(Dispatchers.IO) { lector.extraerTexto(uri) }
        val (electivas, deporte, ingles) = withContext(Dispatchers.IO) {
            Triple(json.leerElectivasProfesionales(), json.leerDeporteFormativo(), json.leerAsignaturasIngles())
        }
        val constitucion = withContext(Dispatchers.IO) { json.leerAsignaturasConstitucion() }
        return withContext(Dispatchers.Default) { prepararImportacionSira(texto, programa, electivas, deporte, ingles, constitucion) }
    }

    suspend fun leerRespaldo(uri: Uri): Estudiante =
        withContext(Dispatchers.IO) { json.importarEstudianteDesdeUri(uri) }

    suspend fun exportarRespaldo(estudiante: Estudiante): DocumentoGuardado = withContext(Dispatchers.IO) {
        val datos = json.codificar(estudiante)
        descargas.escribir("estudiante_${estudiante.codigo}.json", "application/json") { it.write(datos) }
    }

    suspend fun generarInforme(programa: ProgramaM): DocumentoGuardado =
        withContext(Dispatchers.IO) { informe.generarYGuardar(programa) }
}
