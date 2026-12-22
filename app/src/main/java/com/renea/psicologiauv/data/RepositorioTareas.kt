package com.renea.psicologiauv.data

import android.content.Context
import com.renea.psicologiauv.aplicacion.AlmacenTareas
import com.renea.psicologiauv.model.Tarea
import kotlinx.serialization.json.Json
import java.io.IOException

internal class RepositorioTareas(context: Context) : AlmacenTareas {
    private val prefs = context.getSharedPreferences("psicoruta_tareas", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    @Volatile
    private var claveActiva: String = "tareas_v1"

    override fun cambiarPerfil(codigoEstudiante: Int) {
        claveActiva = if (codigoEstudiante > 0) "tareas_perfil_$codigoEstudiante" else "tareas_v1"
    }

    override fun leer(): List<Tarea> =
        prefs.getString(claveActiva, null)?.let { json.decodeFromString(it) } ?: emptyList()

    override fun guardar(tareas: List<Tarea>) {
        if (!prefs.edit().putString(claveActiva, json.encodeToString(tareas)).commit()) {
            throw IOException("No se pudo guardar la lista de tareas.")
        }
    }

    override fun tieneAgendaHeredada(): Boolean =
        claveActiva != "tareas_v1" &&
            !prefs.contains(claveActiva) &&
            !prefs.getString("tareas_v1", null).isNullOrBlank()

    override fun vincularAgendaHeredada(): List<Tarea> {
        val heredadas = prefs.getString("tareas_v1", null)?.let { json.decodeFromString<List<Tarea>>(it) } ?: emptyList()
        if (heredadas.isNotEmpty() && claveActiva != "tareas_v1") {
            guardar(heredadas)
        }
        return leer()
    }
}
