package com.renea.psicologiauv.gui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import com.renea.psicologiauv.aplicacion.fechaIso
import com.renea.psicologiauv.model.HorarioAcademico
import kotlinx.coroutines.delay
import java.util.Calendar

internal data class DiaActual(val codigo: String, val fecha: String)

@Composable
internal fun recordarDiaActual(): State<DiaActual> {
    fun calcular(): DiaActual {
        val calendario = Calendar.getInstance(java.util.TimeZone.getTimeZone("America/Bogota"))
        val dia = (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7
        return DiaActual(HorarioAcademico.dias[dia], fechaIso(calendario.time))
    }
    return produceState(calcular()) {
        while (true) {
            value = calcular()
            delay(30_000)
        }
    }
}
