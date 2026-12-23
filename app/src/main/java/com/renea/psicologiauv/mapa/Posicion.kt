package com.renea.psicologiauv.mapa

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.*
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

internal fun permiso(context: Context) = ContextCompat.checkSelfPermission(
    context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
@Composable
internal fun posicion(
    campus: Campus, activo: Boolean, sesion: String, destino: Punto?, alLlegar: () -> Unit
): Lectura? {
    val context = LocalContext.current
    val llegada by rememberUpdatedState(alLlegar)
    val control = remember(activo, sesion, destino) { Seguimiento(campus) }
    val filtro by rememberUpdatedState(control)
    val objetivo by rememberUpdatedState(destino)
    var lectura by remember(activo, campus) { mutableStateOf<Lectura?>(null) }
    if (!activo) return null
    LaunchedEffect(lectura) {
        val instante = lectura?.instante ?: return@LaunchedEffect
        delay((instante + 25000L - SystemClock.elapsedRealtime()).coerceAtLeast(0))
        if (lectura?.instante == instante) lectura = null
    }
    DisposableEffect(context, campus, sesion, destino) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var vigente = true
        val listener = object : LocationListener {
            override fun onLocationChanged(l: Location) {
                if (!vigente || !l.hasAccuracy()) return
                val ahora = SystemClock.elapsedRealtime()
                val dato = Lectura(Punto.gps(l.latitude, l.longitude), l.accuracy, l.elapsedRealtimeNanos / 1000000L)
                if (!lecturaValida(dato, lectura, ahora)) return
                if (dato.precision <= 25f && !filtro.registrar(dato.punto,dato.precision,dato.instante,ahora)) return
                lectura = dato
                objetivo?.let {
                    if (dato.precision <= 25f && filtro.llegada(it,dato.precision,dato.instante)) llegada()
                }
            }
            @Deprecated("Android anterior a 29")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
        if (permiso(context)) {
            val fuentes = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            fuentes.mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
                .sortedBy { it.accuracy }.forEach(listener::onLocationChanged)
            fuentes.forEach { proveedor ->
                runCatching {
                    manager.requestLocationUpdates(proveedor, if (destino == null) 4000L else 1800L,
                        0f,listener,Looper.getMainLooper())
                }
            }
        }
        onDispose {
            vigente = false
            runCatching { manager.removeUpdates(listener) }
        }
    }
    return lectura
}
