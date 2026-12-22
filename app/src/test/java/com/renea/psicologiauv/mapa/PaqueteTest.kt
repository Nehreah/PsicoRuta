package com.renea.psicologiauv.mapa

import java.io.File
import org.junit.Assert.*
import org.junit.Test
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class PaqueteTest {
    @get:Rule val temporal = TemporaryFolder()
    private val fuente = File("../docs/mapa", Paquete.NOMBRE)

    @Test fun instalaYComprueba() {
        val destino = File(temporal.root,Paquete.NOMBRE)
        fuente.inputStream().use {
            Paquete.instalar(destino,it,{ f -> assertTrue(Paquete.valido(f)) },{})
        }
        assertTrue(Paquete.valido(destino))
    }

    @Test fun rechazaIncompletoAlteradoYExcesivo() {
        val f = fuente.copyTo(File(temporal.root,"vigente"))
        val datos = fuente.readBytes()
        for (muestra in listOf(datos.copyOf(100), datos.copyOf().apply { this[0]=0 }, datos+0.toByte())) {
            assertThrows(IllegalArgumentException::class.java) {
                Paquete.instalar(f,muestra.inputStream(),{ fail("No debe abrir SQLite") },{})
            }
            assertTrue(Paquete.valido(f))
        }
        assertEquals(1,temporal.root.listFiles()!!.size)
    }

    @Test fun cancelacionYErrorDeLecturaPreservanLaCopia() {
        val f = fuente.copyTo(File(temporal.root,"vigente"))
        for (cancelar in listOf(true,false)) {
            assertThrows(IllegalStateException::class.java) {
                fuente.inputStream().use {
                    Paquete.instalar(f,it,{ error("Sin imagen") },{ check(!cancelar) })
                }
            }
            assertTrue(Paquete.valido(f))
            assertEquals(1,temporal.root.listFiles()!!.size)
        }
    }

    @Test fun conversionMercatorYLimiteDeMemoria() {
        val punto = Punto.gps(3.37667,-76.53268)
        for (z in 15..19) {
            val (x,y) = coordenada(punto,z)
            val desde = esquina(x.toInt(),y.toInt(),z)
            val hasta = esquina(x.toInt()+1,y.toInt()+1,z)
            assertTrue(punto.x in desde.x..hasta.x && punto.y in desde.y..hasta.y)
        }
        val c = cobertura(Punto(-1000.0,-1000.0),Punto(3000.0,3000.0),10f)
        assertTrue(c.columnas.count()*c.filas.count() in 1..36)
    }
}
