package com.renea.psicologiauv.data

import android.content.Context
import com.renea.psicologiauv.aplicacion.AlmacenTareas
import com.renea.psicologiauv.model.Tarea
import kotlinx.serialization.json.Json
import java.io.IOException

internal class RepositorioTareas(context: Context) : AlmacenTareas {
    private val prefs = context.getSharedPreferences("psicoruta_tareas", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    override fun leer(): List<Tarea> =
        prefs.getString("tareas_v1", null)?.let { json.decodeFromString(it) } ?: emptyList()

    override fun guardar(tareas: List<Tarea>) {
        if (!prefs.edit().putString("tareas_v1", json.encodeToString(tareas)).commit()) {
            throw IOException("No se pudo guardar la lista de tareas.")
        }
    }
}
