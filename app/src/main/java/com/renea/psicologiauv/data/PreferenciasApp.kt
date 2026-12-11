package com.renea.psicologiauv.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class ModoTema(val etiqueta: String) {
    SISTEMA("Sistema"), CLARO("Claro"), OSCURO("Oscuro")
}

internal data class AjustesApp(
    val avisoAceptado: Boolean,
    val bienvenidaPendiente: Boolean,
    val tema: ModoTema,
    val temaNeutro: Boolean
)

internal class PreferenciasApp(context: Context) {
    private val prefs = context.getSharedPreferences("psicoruta_ajustes", Context.MODE_PRIVATE)
    private val mutable = MutableStateFlow(leer())
    val estado = mutable.asStateFlow()

    fun aceptarAviso() {
        prefs.edit().putBoolean("aviso_uso_aceptado", true).putBoolean("bienvenida_pendiente", true).apply()
        mutable.value = leer()
    }

    fun finalizarBienvenida() {
        prefs.edit().putBoolean("bienvenida_pendiente", false).apply()
        mutable.value = leer()
    }

    fun elegirTema(tema: ModoTema) {
        val cambio = prefs.edit()
        if (tema == ModoTema.SISTEMA) cambio.remove("tema_oscuro")
        else cambio.putBoolean("tema_oscuro", tema == ModoTema.OSCURO)
        cambio.apply()
        mutable.value = leer()
    }

    fun temaNeutro(neutro: Boolean) {
        prefs.edit().putBoolean("tema_neutro", neutro).apply()
        mutable.value = leer()
    }

    private fun leer() = AjustesApp(
        avisoAceptado = prefs.getBoolean("aviso_uso_aceptado", false),
        bienvenidaPendiente = prefs.getBoolean("bienvenida_pendiente", false),
        tema = when {
            !prefs.contains("tema_oscuro") -> ModoTema.SISTEMA
            prefs.getBoolean("tema_oscuro", false) -> ModoTema.OSCURO
            else -> ModoTema.CLARO
        },
        temaNeutro = prefs.getBoolean("tema_neutro", false)
    )
}
