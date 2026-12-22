package com.renea.psicologiauv.gui.horario

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.gui.*
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.HorarioAcademico
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

@Composable
internal fun HorarioInicio(
    horario: List<AsignaturaHorario>,
    abrir: (AsignaturaHorario) -> Unit,
    mapa: (String) -> Unit
) {
    val hoy by recordarDiaActual()
    val dias = HorarioAcademico.dias
    val grupos = agruparHorarioGui(horario)
    val colores = MaterialTheme.colorScheme
    var dia by rememberSaveable(hoy.codigo) { mutableStateOf(hoy.codigo) }
    var semana by rememberSaveable { mutableStateOf(false) }
    val fecha = Calendar.getInstance(TimeZone.getTimeZone("America/Bogota"))
    val sesiones = grupos.firstOrNull { it.codigo == dia }?.sesiones.orEmpty()
    val ahora by produceState(initialValue = Calendar.getInstance(TimeZone.getTimeZone("America/Bogota"))) {
        while (true) {
            value = Calendar.getInstance(TimeZone.getTimeZone("America/Bogota"))
            delay(60000L - System.currentTimeMillis() % 60000L)
        }
    }
    val minutos = ahora.get(Calendar.HOUR_OF_DAY) * 60 + ahora.get(Calendar.MINUTE)
    HorizontalDivider()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(if (semana) "Todas las clases" else (if (dia == hoy.codigo) "Hoy · " else "") +
            DiaHorarioGui(dia, sesiones).nombreCompleto, Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall)
        FilterChip(!semana, { semana = false }, { Text("Día") })
        Spacer(Modifier.width(4.dp))
        FilterChip(semana, { semana = true }, { Text("Semana") })
    }
    if (semana) {
        MatrizInicio(horario, hoy.codigo, abrir)
        return
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        dias.forEachIndexed { i, codigo ->
            val numero = (fecha.clone() as Calendar).apply {
                add(Calendar.DATE, i - dias.indexOf(hoy.codigo))
            }.get(Calendar.DAY_OF_MONTH)
            Surface(
                onClick = { dia = codigo },
                shape = RoundedCornerShape(12.dp),
                color = if (dia == codigo) colores.primary else colores.surfaceContainerLow,
                contentColor = if (dia == codigo) colores.onPrimary else colores.onSurface
            ) {
                Column(Modifier.widthIn(min = 46.dp).padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(DiaHorarioGui(codigo, emptyList()).nombreCorto, style = MaterialTheme.typography.labelMedium)
                    Text("$numero", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (sesiones.isEmpty()) Text("Sin clases registradas este día.", Modifier.padding(12.dp))
    val corte = sesiones.indexOfFirst { it.horaInicio * 60 > minutos }.let { if (it < 0) sesiones.size else it }
    for (i in 0..sesiones.size) {
        if (dia == hoy.codigo && i == corte && sesiones.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("%02d:%02d".format(minutos / 60, minutos % 60), color = colores.primary,
                    style = MaterialTheme.typography.labelLarge)
                HorizontalDivider(Modifier.padding(start = 8.dp), color = colores.primary)
            }
        }
        val clase = sesiones.getOrNull(i) ?: continue
        val valida = clase.horaFin > clase.horaInicio && clase.horaInicio in 0..23
        Row(Modifier.fillMaxWidth().clickable { abrir(clase) }.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (valida) Column {
                Text(horaHorarioGui(clase.horaInicio), style = MaterialTheme.typography.labelLarge)
                Text(horaHorarioGui(clase.horaFin), style = MaterialTheme.typography.labelMedium)
            }
            Box(Modifier.size(4.dp, 40.dp).background(if (i % 2 == 0) colores.primary else colores.tertiary, RoundedCornerShape(4.dp)))
            Column(Modifier.weight(1f)) {
                Text(clase.nombreAsignatura, style = MaterialTheme.typography.titleSmall)
                Text(clase.espacio.ifBlank { "Aula por confirmar" }, color = colores.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
                if (!valida) Text("Horario por confirmar")
                else if (dia == hoy.codigo) Text(when {
                    minutos >= clase.horaFin * 60 -> "Finalizada"
                    minutos >= clase.horaInicio * 60 -> "En curso"
                    else -> "En ${clase.horaInicio * 60 - minutos} min"
                }, color = colores.primary, style = MaterialTheme.typography.labelMedium)
            }
            com.renea.psicologiauv.mapa.codigo(clase.espacio)?.let { id ->
                IconButton(onClick = { mapa(id) }) {
                    Icon(Icons.Default.LocationOn, "Ver $id en el mapa", tint = colores.primary)
                }
            }
        }
    }
    val otras = horario.filter { it.diaClase !in dias }
    if (otras.isNotEmpty()) HorarioSemanalGui(otras, hoy.codigo, abrir)
}

@Composable
private fun MatrizInicio(horario: List<AsignaturaHorario>, hoy: String, abrir: (AsignaturaHorario) -> Unit) {
    val colores = MaterialTheme.colorScheme
    val dias = HorarioAcademico.dias.filterIndexed { i, d -> i < 5 || horario.any { it.diaClase == d } }
    val validas = horario.filter { it.diaClase in dias && it.horaInicio in 0..23 && it.horaFin in (it.horaInicio + 1)..24 }
    // Si hay cruces o datos incompletos, la lista permite consultar todas las sesiones.
    if (validas.isEmpty() || validas.size != horario.size || agruparHorarioGui(validas).any { grupo ->
        grupo.sesiones.zipWithNext().any { (a, b) -> a.horaFin > b.horaInicio }
    }) {
        HorarioSemanalGui(horario, hoy, abrir)
        return
    }
    val inicio = validas.minOf { it.horaInicio }
    val fin = validas.maxOf { it.horaFin }
    val alto = 54.dp
    Row(Modifier.horizontalScroll(rememberScrollState())) {
        Column(Modifier.width(55.dp)) {
            Spacer(Modifier.height(36.dp))
            for (h in inicio until fin) Text(horaHorarioGui(h), Modifier.height(alto), style = MaterialTheme.typography.labelSmall)
        }
        dias.forEach { d ->
            Column(Modifier.width(98.dp)) {
                Text(DiaHorarioGui(d, emptyList()).nombreCorto, Modifier.height(36.dp).padding(5.dp),
                    color = if (d == hoy) colores.primary else colores.onSurface, fontWeight = FontWeight.Bold)
                Box(Modifier.fillMaxWidth().height(alto * (fin - inicio))) {
                    for (h in inicio until fin) HorizontalDivider(Modifier.offset(y = alto * (h - inicio)))
                    validas.filter { it.diaClase == d }.forEach { clase ->
                        Surface(onClick = { abrir(clase) },
                            modifier = Modifier.offset(y = alto * (clase.horaInicio - inicio))
                                .height(alto * (clase.horaFin - clase.horaInicio)).fillMaxWidth().padding(2.dp),
                            color = lerp(colores.surface, if (clase.codigo.hashCode() % 2 == 0) colores.primary else colores.tertiary, .17f),
                            contentColor = colores.onSurface, shape = RoundedCornerShape(10.dp)) {
                            Text(clase.nombreAsignatura, Modifier.padding(5.dp), style = MaterialTheme.typography.labelMedium,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
    Text("Toca una clase para ver el aula y abrir el mapa.", style = MaterialTheme.typography.bodySmall)
}
