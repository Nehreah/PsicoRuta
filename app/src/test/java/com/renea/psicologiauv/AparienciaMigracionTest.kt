package com.renea.psicologiauv

import android.content.SharedPreferences
import com.renea.psicologiauv.data.ModoTema
import com.renea.psicologiauv.data.PreferenciaPaleta
import com.renea.psicologiauv.data.PreferenciasApp
import com.renea.psicologiauv.diseno.PaletaDiseno
import com.renea.psicologiauv.gui.resumenApariencia
import org.junit.Assert.assertEquals
import org.junit.Test

class AparienciaMigracionTest {
    @Test
    fun cadaLineaConservaSuPaletaAlCambiarDeModo() {
        val casos = mapOf(
            "Clínica" to PaletaDiseno.CLINICA,
            "NeuroClínica" to PaletaDiseno.NEUROCLINICA,
            "Organizacional" to PaletaDiseno.ORGANIZACIONAL,
            "Educativa" to PaletaDiseno.EDUCATIVA,
            "Social" to PaletaDiseno.SOCIAL,
            "Ninguna" to PaletaDiseno.INSTITUCIONAL
        )
        for ((linea, esperada) in casos) for (modo in ModoTema.entries) {
            assertEquals(esperada, resumenApariencia(modo, PreferenciaPaleta.SeguirLinea, linea).second)
            for (fija in PaletaDiseno.entries) {
                assertEquals(fija, resumenApariencia(modo, PreferenciaPaleta.Fija(fija), linea).second)
            }
        }
    }


    @Test
    fun resumenAparienciaResuelveSeguirLineaYFijaSinMutarLinea() {
        val (textoLinea, paletaLinea) = resumenApariencia(
            modo = ModoTema.SISTEMA,
            paleta = PreferenciaPaleta.SeguirLinea,
            lineaEstudiante = "Organizacional"
        )
        assertEquals("Sistema · Organizacional", textoLinea)
        assertEquals(PaletaDiseno.ORGANIZACIONAL, paletaLinea)

        val (textoFija, paletaFija) = resumenApariencia(
            modo = ModoTema.OSCURO,
            paleta = PreferenciaPaleta.Fija(PaletaDiseno.INSTITUCIONAL),
            lineaEstudiante = "Organizacional"
        )
        assertEquals("Oscuro · Institucional", textoFija)
        assertEquals(PaletaDiseno.INSTITUCIONAL, paletaFija)
    }

    @Test
    fun migracionDesdeClavesAntiguasEsIdempotente() {
        val prefs = PreferenciasEnMemoria(
            mutableMapOf("tema_oscuro" to true, "tema_neutro" to true)
        )
        PreferenciasApp.migrarSiHaceFalta(prefs)
        assertEquals(1, prefs.datos["apariencia_version"])
        assertEquals("oscuro", prefs.datos["apariencia_modo"])
        assertEquals("institucional", prefs.datos["apariencia_paleta"])

        // Cambiar elección luego no debe ser sobrescrito por una segunda migración.
        prefs.datos["apariencia_modo"] = "sistema"
        prefs.datos["apariencia_paleta"] = "clinica"
        PreferenciasApp.migrarSiHaceFalta(prefs)
        assertEquals("sistema", prefs.datos["apariencia_modo"])
        assertEquals("clinica", prefs.datos["apariencia_paleta"])
    }

    private class PreferenciasEnMemoria(
        val datos: MutableMap<String, Any?> = mutableMapOf()
    ) : SharedPreferences {
        override fun getAll(): MutableMap<String, *> = datos
        override fun getString(key: String?, defValue: String?): String? = datos[key] as? String ?: defValue
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            datos[key] as? MutableSet<String> ?: defValues
        override fun getInt(key: String?, defValue: Int): Int = datos[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = datos[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = datos[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = datos[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = key in datos
        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val cambios = mutableMapOf<String, Any?>()
            private val eliminados = mutableSetOf<String>()
            override fun putString(key: String?, value: String?) = apply { if (key != null) cambios[key] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { if (key != null) cambios[key] = values }
            override fun putInt(key: String?, value: Int) = apply { if (key != null) cambios[key] = value }
            override fun putLong(key: String?, value: Long) = apply { if (key != null) cambios[key] = value }
            override fun putFloat(key: String?, value: Float) = apply { if (key != null) cambios[key] = value }
            override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) cambios[key] = value }
            override fun remove(key: String?) = apply { if (key != null) eliminados.add(key) }
            override fun clear() = apply { datos.clear() }
            override fun commit(): Boolean { apply(); return true }
            override fun apply() {
                eliminados.forEach { datos.remove(it) }
                datos.putAll(cambios)
            }
        }
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    }
}
