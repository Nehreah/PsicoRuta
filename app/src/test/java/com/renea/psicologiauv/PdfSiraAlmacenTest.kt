package com.renea.psicologiauv

import com.renea.psicologiauv.academico.sira.prepararImportacionSira
import com.renea.psicologiauv.aplicacion.AlmacenPdfSira
import com.renea.psicologiauv.aplicacion.AlmacenPerfil
import com.renea.psicologiauv.aplicacion.EstadoPerfil
import com.renea.psicologiauv.aplicacion.PerfilAcademico
import com.renea.psicologiauv.aplicacion.PerfilLocalVersionado
import com.renea.psicologiauv.aplicacion.ReferenciaPdfSira
import com.renea.psicologiauv.model.Estudiante
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream

class PdfSiraAlmacenTest {

    @Test
    fun aplicarSiraConNotasIdenticasActualizaReferenciaPdfYEliminaAnterior() = runBlocking {
        val base = crearEstudiante(crearAsignatura("402101M", nota = 4.0f))
        val almacen = AlmacenVersionadoMemoria(
            PerfilLocalVersionado(
                versionRevision = 1L,
                estudiante = base,
                pdfSira = ReferenciaPdfSira("pdf-viejo", 1024L, 1000L)
            )
        )
        val pdfs = AlmacenPdfMemoria().apply {
            confirmados["pdf-viejo"] = "%PDF-1.4 viejo".toByteArray()
        }
        val perfil = PerfilAcademico(almacen, pdfs) { _, _ -> emptyList() }
        perfil.cargar()
        pdfs.temporales["tmp-nuevo"] = "%PDF-1.4 nuevo".toByteArray()

        val disponible = perfil.disponible()!!
        val textoSira = "402101M MATERIA 01 4.0 3"
        val propuesta = requireNotNull(prepararImportacionSira(textoSira, disponible.programa, emptyList(), emptyList()))
        perfil.aplicarSira(propuesta, emptyMap(), emptyMap(), temporalPdfId = "tmp-nuevo")

        val actual = perfil.disponible()!!
        assertNotNull(actual.pdfSira)
        assertEquals("pdf-1", actual.pdfSira!!.idArchivo)
        assertEquals(2L, actual.versionRevision)
        assertFalse(pdfs.existeConfirmado("pdf-viejo"))
        assertTrue(pdfs.existeConfirmado("pdf-1"))
    }

    @Test
    fun falloAlGuardarConservaPerfilYCopiaAnterior() = runBlocking {
        val base = crearEstudiante(crearAsignatura("402101M", nota = 4.0f))
        val refAnterior = ReferenciaPdfSira("pdf-viejo", 1024L, 1000L)
        val almacen = AlmacenVersionadoMemoria(
            PerfilLocalVersionado(versionRevision = 1L, estudiante = base, pdfSira = refAnterior)
        )
        val pdfs = AlmacenPdfMemoria().apply {
            confirmados["pdf-viejo"] = "%PDF-1.4 viejo".toByteArray()
        }
        val perfil = PerfilAcademico(almacen, pdfs) { _, _ -> emptyList() }
        perfil.cargar()
        pdfs.temporales["tmp-nuevo"] = "%PDF-1.4 nuevo".toByteArray()

        almacen.fallarAlGuardar = true
        val disponible = perfil.disponible()!!
        val textoSira = "402101M MATERIA 01 4.5 3"
        val propuesta = requireNotNull(prepararImportacionSira(textoSira, disponible.programa, emptyList(), emptyList()))
        val fallo = runCatching {
            perfil.aplicarSira(propuesta, emptyMap(), emptyMap(), temporalPdfId = "tmp-nuevo")
        }

        assertTrue(fallo.isFailure)
        val actual = perfil.disponible()!!
        assertEquals(refAnterior, actual.pdfSira)
        assertEquals(4.0f, actual.estudiante.asignaturas.single().nota, 0.001f)
        assertTrue(pdfs.existeConfirmado("pdf-viejo"))
        assertFalse(pdfs.existeConfirmado("pdf-1"))
    }

    @Test
    fun eliminarCopiaLocalNoModificaNotasYBorraArchivo() = runBlocking {
        val base = crearEstudiante(crearAsignatura("402101M", nota = 4.2f))
        val almacen = AlmacenVersionadoMemoria(
            PerfilLocalVersionado(
                versionRevision = 1L,
                estudiante = base,
                pdfSira = ReferenciaPdfSira("pdf-1", 512L, 2000L)
            )
        )
        val pdfs = AlmacenPdfMemoria().apply {
            confirmados["pdf-1"] = "%PDF-1.4 datos".toByteArray()
        }
        val perfil = PerfilAcademico(almacen, pdfs) { _, _ -> emptyList() }
        perfil.cargar()

        perfil.eliminarPdfSira()

        val actual = perfil.disponible()!!
        assertNull(actual.pdfSira)
        assertEquals(4.2f, actual.estudiante.asignaturas.single().nota, 0.001f)
        assertFalse(pdfs.existeConfirmado("pdf-1"))
    }

    @Test
    fun restaurarYRestablecerDesvinculanYBorranCopiaPrivada() = runBlocking {
        val base = crearEstudiante(crearAsignatura("402101M", nota = 4.2f))
        val almacen = AlmacenVersionadoMemoria(
            PerfilLocalVersionado(
                versionRevision = 1L,
                estudiante = base,
                pdfSira = ReferenciaPdfSira("pdf-1", 512L, 2000L)
            )
        )
        val pdfs = AlmacenPdfMemoria().apply {
            confirmados["pdf-1"] = "%PDF-1.4 datos".toByteArray()
        }
        val perfil = PerfilAcademico(almacen, pdfs) { _, _ -> emptyList() }
        perfil.cargar()

        perfil.restaurar(crearEstudiante(crearAsignatura("402102M", nota = 3.5f)))

        val trasRestaurar = perfil.disponible()!!
        assertNull(trasRestaurar.pdfSira)
        assertFalse(pdfs.existeConfirmado("pdf-1"))
        assertEquals("402102M", trasRestaurar.estudiante.asignaturas.single().codigo)
    }

    @Test
    fun cargarLimpiaTemporalesHuerfanosYDesvinculaReferenciaInexistente() = runBlocking {
        val base = crearEstudiante(crearAsignatura("402101M"))
        val almacen = AlmacenVersionadoMemoria(
            PerfilLocalVersionado(
                versionRevision = 1L,
                estudiante = base,
                pdfSira = ReferenciaPdfSira("pdf-faltante", 512L, 2000L)
            )
        )
        val pdfs = AlmacenPdfMemoria().apply {
            temporales["tmp-viejo"] = "%PDF-1.4".toByteArray()
            confirmados["pdf-huerfano"] = "%PDF-1.4".toByteArray()
        }
        val perfil = PerfilAcademico(almacen, pdfs) { _, _ -> emptyList() }
        perfil.cargar()

        val actual = perfil.estado.value as EstadoPerfil.Disponible
        assertNull(actual.pdfSira)
        assertTrue(pdfs.temporales.isEmpty())
        assertFalse(pdfs.existeConfirmado("pdf-huerfano"))
    }

    @Test
    fun jsonVersionadoYClasicoSonCompatiblesYExportacionNoIncluyePdf() {
        val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
        val est = crearEstudiante(crearAsignatura("402101M", nota = 4.0f))

        // Exportación de respaldo: solo Estudiante, sin pdfSira.
        val exportado = json.encodeToString(est)
        assertFalse(exportado.contains("pdfSira"))

        // Lectura de formato clásico.
        val objClasico = json.parseToJsonElement(exportado).jsonObject
        assertFalse("versionEsquema" in objClasico)
        val decodificadoClasico = json.decodeFromString<Estudiante>(exportado)
        assertEquals(est.codigo, decodificadoClasico.codigo)

        // Lectura de formato versionado.
        val versionado = PerfilLocalVersionado(
            versionRevision = 3L,
            estudiante = est,
            pdfSira = ReferenciaPdfSira("pdf-abc", 2048L, 9999L)
        )
        val textoVersionado = json.encodeToString(versionado)
        val objVersionado = json.parseToJsonElement(textoVersionado).jsonObject
        assertTrue("estudiante" in objVersionado)
        val decodificadoVersionado = json.decodeFromString<PerfilLocalVersionado>(textoVersionado)
        assertEquals("pdf-abc", decodificadoVersionado.pdfSira?.idArchivo)
    }

    private class AlmacenVersionadoMemoria(
        var actual: PerfilLocalVersionado?
    ) : AlmacenPerfil {
        var fallarAlGuardar = false
        override fun leer(): Estudiante? = actual?.estudiante
        override fun plantilla(): Estudiante = crearEstudiante(crearAsignatura("PLANTILLA"))
        override fun guardar(estudiante: Estudiante) {
            guardarVersionado(PerfilLocalVersionado(estudiante = estudiante))
        }
        override fun leerVersionado(): PerfilLocalVersionado? = actual
        override fun guardarVersionado(perfil: PerfilLocalVersionado) {
            if (fallarAlGuardar) throw IOException("Fallo simulado de escritura")
            actual = perfil
        }
    }

    private class AlmacenPdfMemoria : AlmacenPdfSira {
        val temporales = mutableMapOf<String, ByteArray>()
        val confirmados = mutableMapOf<String, ByteArray>()
        private var contador = 0

        override fun leerTextoTemporal(temporalId: String): String =
            temporales[temporalId]?.decodeToString() ?: throw IOException("Sin temporal")

        override fun confirmarTemporal(temporalId: String, periodo: String?): ReferenciaPdfSira {
            val bytes = temporales.remove(temporalId) ?: throw IOException("Sin temporal")
            val id = "pdf-${++contador}"
            confirmados[id] = bytes
            return ReferenciaPdfSira(id, bytes.size.toLong(), 123456L, periodo)
        }

        override fun descartarTemporal(temporalId: String) {
            temporales.remove(temporalId)
        }

        override fun eliminarConfirmado(idArchivo: String) {
            confirmados.remove(idArchivo)
        }

        override fun existeConfirmado(idArchivo: String): Boolean = idArchivo in confirmados

        override fun copiarConfirmadoA(idArchivo: String, salida: OutputStream) {
            val bytes = confirmados[idArchivo] ?: throw IOException("No existe")
            ByteArrayOutputStream().use {
                salida.write(bytes)
            }
        }

        override fun limpiarHuerfanos(idReferenciado: String?) {
            temporales.clear()
            confirmados.keys.retainAll(setOfNotNull(idReferenciado))
        }
    }
}
