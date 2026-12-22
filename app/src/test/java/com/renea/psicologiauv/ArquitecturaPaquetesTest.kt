package com.renea.psicologiauv

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ArquitecturaPaquetesTest {

    private fun raizProyecto(): File {
        var actual = File(System.getProperty("user.dir") ?: ".")
        if (actual.name == "app") actual = actual.parentFile ?: actual
        return actual
    }

    private fun archivosKotlin(rutaRelativa: String): List<File> {
        val dir = File(raizProyecto(), rutaRelativa)
        if (!dir.isDirectory) return emptyList()
        return dir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
    }

    @Test
    fun coreAcademicoNoImportaPlataformaNiDisenoNiGui() {
        val prohibidos = listOf(
            "import android.",
            "import androidx.",
            "import com.renea.psicologiauv.diseno",
            "import com.renea.psicologiauv.gui",
            "import com.renea.psicologiauv.aplicacion"
        )
        val archivos = archivosKotlin("core/academico/src/main")
        assertTrue("No se encontraron archivos en :core:academico", archivos.isNotEmpty())
        archivos.forEach { archivo ->
            val contenido = archivo.readText()
            prohibidos.forEach { regla ->
                assertTrue(
                    "${archivo.name} no debe contener '$regla'",
                    !contenido.contains(regla)
                )
            }
        }
    }

    @Test
    fun coreDisenoEsIndependienteDeAcademicoYApp() {
        val prohibidos = listOf(
            "import com.renea.psicologiauv.academico",
            "import com.renea.psicologiauv.model",
            "import com.renea.psicologiauv.aplicacion",
            "import com.renea.psicologiauv.data",
            "import com.renea.psicologiauv.gui"
        )
        val archivos = archivosKotlin("core/diseno/src/main")
        assertTrue("No se encontraron archivos en :core:diseno", archivos.isNotEmpty())
        archivos.forEach { archivo ->
            val contenido = archivo.readText()
            prohibidos.forEach { regla ->
                assertTrue(
                    "${archivo.name} no debe contener '$regla'",
                    !contenido.contains(regla)
                )
            }
        }
    }

    @Test
    fun horarioNoDependeDirectamenteDeAgenda() {
        val prohibidos = listOf(
            "ModuloTareas",
            "AgendaLocal",
            "AgendaViewModel",
            "RepositorioTareas"
        )
        val archivos = archivosKotlin("app/src/main/java/com/renea/psicologiauv/gui/horario")
        assertTrue("No se encontraron archivos en gui/horario", archivos.isNotEmpty())
        archivos.forEach { archivo ->
            val contenido = archivo.readText()
            prohibidos.forEach { regla ->
                assertTrue(
                    "${archivo.name} no debe acoplarse a '$regla'",
                    !contenido.contains(regla)
                )
            }
        }
    }
}
