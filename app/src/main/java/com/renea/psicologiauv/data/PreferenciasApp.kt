package com.renea.psicologiauv.data

import android.content.Context
import android.content.SharedPreferences
import com.renea.psicologiauv.diseno.PaletaDiseno
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class ModoTema(val id: String, val etiqueta: String) {
    SISTEMA("sistema", "Sistema"),
    CLARO("claro", "Claro"),
    OSCURO("oscuro", "Oscuro");

    companion object {
        fun desdeId(id: String?): ModoTema? =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) }
    }
}

internal sealed interface PreferenciaPaleta {
    data object SeguirLinea : PreferenciaPaleta
    data class Fija(val paleta: PaletaDiseno) : PreferenciaPaleta
}

internal data class AjustesApp(
    val avisoAceptado: Boolean,
    val bienvenidaPendiente: Boolean,
    val tema: ModoTema,
    val temaNeutro: Boolean,
    val paleta: PreferenciaPaleta = PreferenciaPaleta.SeguirLinea
)

internal class PreferenciasApp(context: Context) {
    private val prefs = context.getSharedPreferences("psicoruta_ajustes", Context.MODE_PRIVATE)
    private val mutable: MutableStateFlow<AjustesApp>

    init {
        migrarSiHaceFalta(prefs)
        mutable = MutableStateFlow(leer())
    }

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
        aplicarApariencia(tema, leer().paleta)
    }

    fun temaNeutro(neutro: Boolean) {
        val nuevaPaleta = if (neutro) PreferenciaPaleta.Fija(PaletaDiseno.INSTITUCIONAL) else PreferenciaPaleta.SeguirLinea
        aplicarApariencia(leer().tema, nuevaPaleta)
    }

    fun aplicarApariencia(tema: ModoTema, paleta: PreferenciaPaleta) {
        val cambio = prefs.edit()
        cambio.putInt(CLAVE_VERSION_APARIENCIA, VERSION_APARIENCIA_ACTUAL)
        cambio.putString(CLAVE_MODO_APARIENCIA, tema.id)
        when (paleta) {
            PreferenciaPaleta.SeguirLinea -> {
                cambio.putString(CLAVE_PALETA_APARIENCIA, VALOR_SEGUIR_LINEA)
                cambio.putBoolean("tema_neutro", false)
            }
            is PreferenciaPaleta.Fija -> {
                cambio.putString(CLAVE_PALETA_APARIENCIA, paleta.paleta.id)
                cambio.putBoolean("tema_neutro", paleta.paleta == PaletaDiseno.INSTITUCIONAL)
            }
        }
        if (tema == ModoTema.SISTEMA) cambio.remove("tema_oscuro")
        else cambio.putBoolean("tema_oscuro", tema == ModoTema.OSCURO)
        cambio.apply()
        mutable.value = leer()
    }

    private fun leer(): AjustesApp {
        val tema = ModoTema.desdeId(prefs.getString(CLAVE_MODO_APARIENCIA, null)) ?: when {
            !prefs.contains("tema_oscuro") -> ModoTema.SISTEMA
            prefs.getBoolean("tema_oscuro", false) -> ModoTema.OSCURO
            else -> ModoTema.CLARO
        }
        val paletaCruda = prefs.getString(CLAVE_PALETA_APARIENCIA, null)
        val paleta = when {
            paletaCruda == VALOR_SEGUIR_LINEA -> PreferenciaPaleta.SeguirLinea
            paletaCruda != null -> PaletaDiseno.desdeId(paletaCruda)?.let { PreferenciaPaleta.Fija(it) }
                ?: PreferenciaPaleta.SeguirLinea
            prefs.getBoolean("tema_neutro", false) -> PreferenciaPaleta.Fija(PaletaDiseno.INSTITUCIONAL)
            else -> PreferenciaPaleta.SeguirLinea
        }
        return AjustesApp(
            avisoAceptado = prefs.getBoolean("aviso_uso_aceptado", false),
            bienvenidaPendiente = prefs.getBoolean("bienvenida_pendiente", false),
            tema = tema,
            temaNeutro = (paleta as? PreferenciaPaleta.Fija)?.paleta == PaletaDiseno.INSTITUCIONAL,
            paleta = paleta
        )
    }

    companion object {
        private const val CLAVE_VERSION_APARIENCIA = "apariencia_version"
        private const val CLAVE_MODO_APARIENCIA = "apariencia_modo"
        private const val CLAVE_PALETA_APARIENCIA = "apariencia_paleta"
        private const val VALOR_SEGUIR_LINEA = "seguir_linea"
        private const val VERSION_APARIENCIA_ACTUAL = 1

        internal fun migrarSiHaceFalta(prefs: SharedPreferences) {
            if (prefs.getInt(CLAVE_VERSION_APARIENCIA, 0) >= VERSION_APARIENCIA_ACTUAL) return
            val temaMigrado = when {
                !prefs.contains("tema_oscuro") -> ModoTema.SISTEMA
                prefs.getBoolean("tema_oscuro", false) -> ModoTema.OSCURO
                else -> ModoTema.CLARO
            }
            val paletaMigrada = if (prefs.getBoolean("tema_neutro", false)) {
                PaletaDiseno.INSTITUCIONAL.id
            } else {
                VALOR_SEGUIR_LINEA
            }
            prefs.edit()
                .putInt(CLAVE_VERSION_APARIENCIA, VERSION_APARIENCIA_ACTUAL)
                .putString(CLAVE_MODO_APARIENCIA, temaMigrado.id)
                .putString(CLAVE_PALETA_APARIENCIA, paletaMigrada)
                .apply()
        }
    }
}
