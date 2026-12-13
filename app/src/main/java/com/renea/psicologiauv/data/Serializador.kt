package com.renea.psicologiauv.data

import android.content.Context
import android.net.Uri
import android.util.AtomicFile
import android.util.Log
import com.renea.psicologiauv.academico.sira.ReglaDeporteFormativo
import com.renea.psicologiauv.academico.sira.ReglaIngles
import com.renea.psicologiauv.academico.sira.ReglaConstitucion
import com.renea.psicologiauv.academico.sira.AsignaturaConstitucionCatalogo
import com.renea.psicologiauv.academico.sira.AsignaturaInglesCatalogo
import com.renea.psicologiauv.aplicacion.AlmacenPerfil
import com.renea.psicologiauv.model.ElectivaProfesionalCatalogo
import com.renea.psicologiauv.model.Estudiante
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

/** Adaptador del formato JSON que usan el perfil local y sus copias. */
internal class Serializador(private val context: Context) : AlmacenPerfil {
    private val base = File(context.filesDir, "estudiante.json")
    private val archivo = AtomicFile(base)
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    override fun leer(): Estudiante? {
        val entrada = try {
            archivo.openRead()
        } catch (error: FileNotFoundException) {
            if (base.exists() || File("${base.path}.bak").exists()) throw error
            return null
        }
        return entrada.bufferedReader().use { json.decodeFromString<Estudiante>(it.readText()) }
    }

    override fun plantilla(): Estudiante = leerAsset("estudiante.json")

    override fun guardar(estudiante: Estudiante) {
        val datos = codificar(estudiante)
        val salida = archivo.startWrite()
        try {
            salida.write(datos)
            salida.fd.sync()
            archivo.finishWrite(salida)
        } catch (error: Exception) {
            archivo.failWrite(salida)
            throw error
        }
    }

    fun codificar(estudiante: Estudiante): ByteArray = json.encodeToString(estudiante).toByteArray()

    fun importarEstudianteDesdeUri(uri: Uri): Estudiante {
        val entrada = context.contentResolver.openInputStream(uri)
            ?: throw IOException("No se pudo abrir el respaldo.")
        return entrada.bufferedReader().use { json.decodeFromString<Estudiante>(it.readText()) }
    }

    fun cargarEstudianteDesdeAsset(nombreArchivo: String): Estudiante? =
        runCatching { leerAsset<Estudiante>(nombreArchivo) }.getOrNull()

    fun leerElectivasProfesionales(): List<ElectivaProfesionalCatalogo> =
        leerAsset("ElectivasProfesionales.json")

    fun leerAsignaturasIngles(): List<AsignaturaInglesCatalogo> =
        runCatching { leerAsset<List<AsignaturaInglesCatalogo>>("Asignaturas de inglés.json") }
            .onFailure { Log.w("PsicoRuta", "Se usa el catálogo integrado de inglés", it) }
            .getOrDefault(ReglaIngles.catalogoBase)

    fun leerAsignaturasConstitucion(): List<AsignaturaConstitucionCatalogo> =
        runCatching { leerAsset<List<AsignaturaConstitucionCatalogo>>("Asignaturas de constitución política.json") }
            .onFailure { Log.w("PsicoRuta", "Se usa el catálogo integrado de Constitución Política", it) }
            .getOrDefault(ReglaConstitucion.catalogoBase)

    fun leerDeporteFormativo(): List<String> =
        runCatching { leerAsset<List<String>>("DeporteFormativo.json") }
            .onFailure { Log.w("PsicoRuta", "Se usan las equivalencias de deporte incluidas en la app", it) }
            .getOrDefault(ReglaDeporteFormativo.CODIGOS_ALIAS)

    private inline fun <reified T> leerAsset(nombreArchivo: String): T =
        context.assets.open("data/$nombreArchivo").bufferedReader().use { json.decodeFromString(it.readText()) }
}
