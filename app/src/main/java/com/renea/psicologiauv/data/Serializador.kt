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
import com.renea.psicologiauv.aplicacion.PerfilLocalVersionado
import com.renea.psicologiauv.model.ElectivaProfesionalCatalogo
import com.renea.psicologiauv.model.Estudiante
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

/** Adaptador del formato JSON que usan el perfil local y sus copias. */
internal class Serializador(private val context: Context) : AlmacenPerfil {
    private val base = File(context.filesDir, "estudiante.json")
    private val archivo = AtomicFile(base)
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    override fun leer(): Estudiante? = leerVersionado()?.estudiante

    override fun leerVersionado(): PerfilLocalVersionado? {
        val entrada = try {
            archivo.openRead()
        } catch (error: FileNotFoundException) {
            if (base.exists() || File("${base.path}.bak").exists()) throw error
            return null
        }
        val texto = entrada.bufferedReader().use { it.readText() }
        val objeto = json.parseToJsonElement(texto).jsonObject
        return if ("estudiante" in objeto) {
            json.decodeFromString<PerfilLocalVersionado>(texto)
        } else {
            PerfilLocalVersionado(estudiante = json.decodeFromString<Estudiante>(texto))
        }
    }

    override fun plantilla(): Estudiante = leerAsset("estudiante.json")

    override fun guardar(estudiante: Estudiante) {
        guardarVersionado(PerfilLocalVersionado(estudiante = estudiante))
    }

    override fun guardarVersionado(perfil: PerfilLocalVersionado) {
        val datos = json.encodeToString(perfil).toByteArray()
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
        val texto = entrada.bufferedReader().use { it.readText() }
        val estudiante = json.decodeFromString<Estudiante>(texto)
        validarEstudianteRespaldo(estudiante)
        return estudiante
    }

    internal fun validarEstudianteRespaldo(estudiante: Estudiante) {
        require(estudiante.asignaturas.isNotEmpty()) { "El respaldo no contiene asignaturas válidas." }
        require(estudiante.codigo >= 0) { "El código de estudiante del respaldo es inválido." }
        val marcasPermitidas = setOf("C.U", "E.X", "A.P")
        estudiante.asignaturas.forEach { asignatura ->
            require(asignatura.codigo.isNotBlank()) { "El respaldo contiene una asignatura sin código." }
            require(asignatura.creditos >= 0) { "Créditos inválidos en ${asignatura.codigo}." }
            require(asignatura.nota.isFinite() && asignatura.nota in 0f..5f) {
                "Nota fuera de rango en ${asignatura.codigo}."
            }
            val especial = asignatura.notaEspecial
            require(especial == null || especial in marcasPermitidas) {
                "Marca de nota desconocida en ${asignatura.codigo}."
            }
        }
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
