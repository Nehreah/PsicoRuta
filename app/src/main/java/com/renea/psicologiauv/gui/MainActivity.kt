package com.renea.psicologiauv.gui

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renea.psicologiauv.aplicacion.EstadoPerfil
import com.renea.psicologiauv.aplicacion.SesionApp
import com.renea.psicologiauv.data.ModoTema
import com.renea.psicologiauv.ui.app.ActualizacionesPlay
import com.renea.psicologiauv.ui.app.PsicoRutaApp
import com.renea.psicologiauv.ui.theme.PsicologiaUVTheme

class MainActivity : ComponentActivity() {
    private val sesion: SesionApp by viewModels { SesionApp.Factory(applicationContext) }
    private lateinit var actualizaciones: ActualizacionesPlay
    private val lanzarActualizacion =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        actualizaciones = ActualizacionesPlay(applicationContext, lanzarActualizacion)
        setContent {
            val ajustes by sesion.preferencias.estado.collectAsStateWithLifecycle()
            val perfil by sesion.perfil.estado.collectAsStateWithLifecycle()
            val oscuro = when (ajustes.tema) {
                ModoTema.SISTEMA -> isSystemInDarkTheme()
                ModoTema.CLARO -> false
                ModoTema.OSCURO -> true
            }
            val linea = (perfil as? EstadoPerfil.Disponible)?.estudiante?.linea.takeUnless { ajustes.temaNeutro }
            LaunchedEffect(oscuro) {
                val estilo = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { oscuro }
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
            }
            PsicologiaUVTheme(linea, oscuro) {
                PsicoRutaApp(sesion, ajustes, perfil, oscuro, actualizaciones)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        actualizaciones.consultar()
    }

    override fun onDestroy() {
        actualizaciones.cerrar()
        super.onDestroy()
    }
}
