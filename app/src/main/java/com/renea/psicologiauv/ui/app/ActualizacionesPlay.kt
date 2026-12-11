package com.renea.psicologiauv.ui.app

import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.runtime.*
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

internal class ActualizacionesPlay(
    contexto: Context,
    private val lanzador: ActivityResultLauncher<IntentSenderRequest>
) {
    private val manager = AppUpdateManagerFactory.create(contexto)
    private var registrado = true
    var lista by mutableStateOf(false)
        private set
    var error by mutableStateOf(false)
        private set

    private val oyente = InstallStateUpdatedListener { estado ->
        if (estado.installStatus() == InstallStatus.DOWNLOADED) lista = true
    }

    init { manager.registerListener(oyente) }

    fun consultar() {
        runCatching {
            manager.appUpdateInfo.addOnSuccessListener { info ->
                if (!registrado) return@addOnSuccessListener
                if (info.installStatus() == InstallStatus.DOWNLOADED) lista = true
                else if (!ofertaMostrada && info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                    ofertaMostrada = true
                    runCatching {
                        manager.startUpdateFlowForResult(
                            info, lanzador, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                        )
                    }.onFailure { Log.w("PsicoRuta", "No se pudo ofrecer la actualización", it) }
                }
            }.addOnFailureListener { Log.w("PsicoRuta", "No se pudo consultar Google Play", it) }
        }.onFailure { Log.w("PsicoRuta", "No se pudo consultar Google Play", it) }
    }

    fun reiniciar() {
        error = false
        manager.completeUpdate().addOnFailureListener { error = true }
    }

    fun cerrar() {
        registrado = false
        manager.unregisterListener(oyente)
    }

    private companion object {
        var ofertaMostrada = false
    }
}
