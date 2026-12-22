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
): Punto? {
    val context = LocalContext.current
    val llegada by rememberUpdatedState(alLlegar)
    val control = remember(activo,sesion,destino) { Seguimiento(campus) }
    var punto by remember(control) { mutableStateOf<Punto?>(null) }
    var espera by remember(control) { mutableLongStateOf(0L) }
    var lectura by remember(control) { mutableLongStateOf(0L) }

    // Durante las pausas no hay listener registrado. Nunca consultar en segundo plano.
    LaunchedEffect(control, espera, lectura) {
        if (!activo) return@LaunchedEffect
        if (espera > 0L) {
            delay(espera)
            espera = 0L
        } else {
            delay(45000)
            punto = null
            espera = 60000L
        }
    }
    if (!activo || espera > 0L) return punto
    DisposableEffect(control) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var vigente = true
        val listener = object : LocationListener {
            override fun onLocationChanged(l: Location) {
                if (!vigente || !l.hasAccuracy() || espera > 0L) return
                val instante = l.elapsedRealtimeNanos / 1000000L
                val p = Punto.gps(l.latitude, l.longitude)
                if (!control.registrar(p,l.accuracy,instante,SystemClock.elapsedRealtime())) return
                punto = p
                lectura = instante
                espera = control.pausaExterior()
                if (destino != null && control.llegada(destino,l.accuracy,instante)) llegada()
            }
            @Deprecated("Android anterior a 29")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) { if (vigente) punto = null }
        }
        if (permiso(context)) {
            runCatching {
                manager.requestLocationUpdates(LocationManager.GPS_PROVIDER,5000L,0f,listener,Looper.getMainLooper())
            }
        }
        onDispose {
            vigente = false
            runCatching { manager.removeUpdates(listener) }
        }
    }
    return punto
}
